# Tokio Multi-Threaded Hypervisor

**Status: deferred / not started.** A major rewrite — see "Why this is a rewrite" below. Do **not** start until an actual async-embedding throughput use case exists and the Phase 9 multiplexed loop is stable in production.

Companion to [PROCESS_API_AND_IPC.md](PROCESS_API_AND_IPC.md) (Phase 14; the Phase 9 event loop and Phase 11 `pump()` are its foundation).

## Goal

Extreme-throughput embedding: drive the hypervisor from a tokio runtime, with **multiple tracer tasks** handling different guests concurrently — the opposite of the current single-threaded-tracer contract.

The current architecture (Phases 6–11) is deliberately single-threaded: one tracer thread per hypervisor, all ptrace/VFS/stats access confined to it, and the concurrency types (`Shared<T>`, `VfsRef`) are safe *only because* of that confinement. This plan is the rewrite that lifts the confinement.

## Why this is a rewrite (not an extension)

1. **`Shared<T>` is `Arc<RefCell<T>>` with `unsafe impl Send + Sync`.** `RefCell` is unsound to touch from two threads; the `unsafe` impls are justified solely by "the tracer is strictly single-threaded". Multiple tracer tasks break that justification — the inner cell must become `Arc<Mutex<T>>`/`Arc<RwLock<T>>`.
2. **`VfsRef` is `*mut VFS`.** A raw pointer re-pointed per thread in `Hypervisor::run`. It is safe only because one thread owns the VFS. Auto-`&mut` through a `Send + Sync` wrapper would be an invisible UB source — this is why `VfsRef` was deliberately **not** folded into `Shared`.
3. **ptrace thread binding is subtle.** The Phase 11 benchmark investigation produced a hard empirical constraint: *a SIGCHLD handler + a spawned (non-leader) thread's blocking `wait4` breaks the ptrace-stop wakeup on current kernels* (minimal repro hangs; the mirage process degrades to ~330µs/stop). Multi-threaded tracers must therefore use the **pump path** (poll + SIGCHLD-pipe), not `wait4` — the pump's wakeup is thread-agnostic (measured 16–22µs on main *and* spawned threads).
4. **The SIGCHLD handler is process-global and already `Once`-installed.** Every tracer task's pump wakes on any guest's stop; each task sweeps **only its own tracked pids** (the no-`waitpid(-1)` rule from Phase 9), so cross-guest wakeups are spurious-but-safe. The multi-threaded design inherits this for free.

## Design

### 1. Concurrency types

**`Shared<T>` → `Arc<Mutex<T>>`** (or `Arc<RwLock<T>>` where reads dominate — e.g. `ProcessEnvironment` under `&` access).

The migration is deliberately **compiler-enforced**: `Shared` exposes explicit `borrow()`/`borrow_mut()` (never auto-`DerefMut`), so every call site is a visible rewrite — no silent aliasing UB. The swap changes the guard types (`Ref`/`RefMut` → `MutexGuard`), keeping the call-site *shape* identical.

Migration mechanics (in the mirage crate only; the `Shared` type is internal):

- Replace the `unsafe impl Send + Sync for Shared<T>` with a real `Mutex`/`RwLock` inner.
- Sweep `borrow()` → `lock().unwrap()` (or a `borrow()`-style helper on the new type returning the guard) — the compiler lists every site.
- Keep the single-threaded path on `RefCell` **until** tokio lands? No — measure the `Mutex` overhead on the single-threaded path first (the per-stop hot paths touch `ProcessEnvironment`/`ProgramStats`); if it matters, gate on a `std::sync` vs `std::cell` feature until the multi-threaded path is real. Decision gate in Phase M2 below.

**Per-guest ownership, not global sharing:** each guest (or guest tree) is owned by **one** tracer task. Guest state (`VFS`, `ProgramStats`, the root `ProcessEnvironment`) is per-guest, so the `Mutex` is contended only within a single task — cheap.

### 2. `VfsRef` redesign

The `*mut VFS` pointer must go. Options, in preference order:

1. **Per-guest VFS owned by the guest's task state**, with `TracedThread` holding a typed reference (`Arc<Mutex<VFS>>` or, if the task never moves threads, `Rc<RefCell<VFS>>` — but tokio multi-threaded runtimes move tasks between workers, so `Send` is required: `Arc<Mutex<VFS>>`).
2. Keep the pointer but make the invariant explicit and checked (a `PhantomData`-guarded wrapper + debug assertion that the task hasn't migrated) — unsafe, fragile; not preferred.

The Phase 9 refactor already made `VFS` per-root (`RootState.vfs`), which is the precondition for option 1.

### 3. tokio integration

- **One task per guest:** `tokio::spawn(guest_task(hypervisor))`, where `guest_task` drives the loop:
  ```rust
  loop {
      if hypervisor.pump(Duration::ZERO)? { break; }
      tokio::task::yield_now().await;
  }
  ```
- **Reactor wiring:** a waker is scheduled when the task's wakeup fds (the process-global SIGCHLD pipe read end + the guest's serviced pipes) are readable — register them with the runtime's reactor (`tokio::io::unix::AsyncFd`) instead of the pump's internal `poll`. `pump(ZERO)` then returns immediately when nothing is ready; the reactor wakes the task on fd readiness.
- **`Mirage::spawn_async`** — a tokio-friendly sibling of `start_many`: N guests, N tasks, one runtime. The thread-per-guest and multiplexed-single-thread paths remain as-is (the single-guest path keeps `wait4` — measured faster per stop; multi-threaded tracers use the pump per the Phase 11 constraint above).

### 4. What stays unchanged

- The syscall-handling logic (`handle_syscall_entry`/`exit`, the seccomp filter, the VFS overlay stack, path rewrites, scratch/mmap injection) — only the access *concurrency* changes.
- The no-`waitpid(-1)` rule; the per-guest tracked-pid sweep.
- The `mirage_entries` in-guest closure registry, pipelines, `Child` handles (they already send results over channels — `Child::wait` is executor-friendly).

### 5. Resolution-cache epoch invalidation — ✅ DONE

The stale-cache hazard for live mount mutations (mode flips, `push_last`/`remove_last`) is **already implemented**: `ResolutionCache` tags every entry with an epoch snapshot taken when the resolution starts; `clear()` bumps an atomic epoch (`AtomicU64`, single store) in addition to the physical clear. Consequences:

- A result computed under a pre-flip mount state is never served (`lookup` rejects tag mismatches).
- The **in-flight-insert race** — a resolution that started before a flip but inserts its result after the bump — is neutralized: `insert` drops any entry whose tag is stale at insert time, so the cache cannot be re-polluted with a pre-flip copy-up plan that would commit into a frozen layer.
- The flip + bump must still sit in **one critical section** once the VFS is shared — that is phase M2's per-guest `Mutex` (the epoch alone cannot make a mid-compute flip atomic against the resolve's mode reads). The single-threaded path is already atomic by construction (`&mut self`).

This removes the *eager* `clear_cache` timing sensitivity from the multithreaded design: `VFS::set_mount_mode` stays the single cache-safe entry point, and the epoch makes the invalidation itself race-free.

## Migration phases

- **M1 — `Shared` → `Mutex` (landable alone).** Compiler-enforced rewrite; unit + e2e suites must stay green. Measure the single-threaded per-stop overhead; decide the feature-gate question (above). This is the safety prerequisite and can land before any tokio code.
- **M2 — per-guest VFS ownership.** Remove `VfsRef`'s raw pointer; `TracedThread` holds the guest's `Arc<Mutex<VFS>>`. The single-threaded path should be unchanged in behavior (the mutex is uncontended). The resolution-cache epoch invalidation (Design §5) is already in place — M2 only needs to put the `set_mount_mode` flip + epoch bump inside the mutex.
- **M3 — `pump` reactor wiring.** `AsyncFd` integration for the wakeup fds; `pump(ZERO)` driven by the runtime; a standalone (non-tokio) driver remains for tests.
- **M4 — multi-tracer tasks.** `Mirage::spawn_async`; N guests on a tokio runtime; the single-guest and single-thread-multiplex paths untouched.
- **M5 — scaling validation.** Fan-out tests (8–16+ guests across runtime workers), mixed I/O, and the benchmark suite extended with a multi-worker comparison vs the single-loop path (the Phase 11 bench: one loop won ~10× over thread-per-guest at N=4 — the multi-threaded payoff must beat *that*, not just the old path).

## Risks & open questions

- **Mutex overhead on the single-threaded path** (RefCell → Mutex is not free). Decision gate in M1: feature-gate or accept; the single-guest wait4 path must not regress its ~10µs/stop.
- **`VFS` contention within one guest** — a single task owns it, so the lock is uncontended in practice; verify with the fan-out bench.
- **The SIGCHLD handler + N pump tasks**: every task wakes on every guest's stop (spurious), each sweeps its own pids — acceptable, but N-tasks × sweep-per-byte is O(N) work per stop; consider per-task wake fds (signalfd with per-task masks) if it shows up in the benchmarks.
- **Android**: the pump path is validated on-device; the multi-threaded design must not rely on anything unavailable there (signalfd, `pidfd` — already known constraints from Phase 9).
- **The Phase 11 wait4+handler kernel bug** — document in code: multi-threaded tracers must use the pump, never `wait4`+handler.

## Tests

- Unit: the `Shared` migration compiles clean (the explicit-borrow design makes it mechanical); per-guest VFS ownership; `pump(ZERO)` driven from a waker.
- e2e: N concurrent guests on a tokio runtime (statuses, captured output, mixed I/O); fan-out 8–16; a single-guest path regression (must stay on `wait4`).
- Bench: multi-worker vs the single-loop path (the Phase 11 `test_many_guests_one_loop_vs_threads` baseline: one loop 0.74s vs 4 threads 7.68s for N=4 io_loop under seccomp-on).
