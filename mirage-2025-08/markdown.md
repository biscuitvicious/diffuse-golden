### Diff Summary

**9 files changed**: **-48** deletions, **+608** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `plan/TOKIO_MULTITHREADED_HYPERVISOR.md` | `modified` | -1 | +11 |
| `src/tracer/guest.rs` | `modified` | -2 | +2 |
| `src/tracer/vfs/AGENTS.md` | `modified` | -3 | +5 |
| `src/tracer/vfs/cache.rs` | `modified` | -8 | +65 |
| `src/tracer/vfs/filesystem.rs` | `modified` | -27 | +241 |
| `src/tracer/vfs/mount.rs` | `modified` | -5 | +87 |
| `src/tracer/vfs/resolve.rs` | `modified` | -2 | +6 |
| `src/tracer/vfs/tests/mod.rs` | `modified` | -0 | +1 |
| `src/tracer/vfs/tests/overlay_layers.rs` | `modified` | -0 | +190 |

<details open>
<summary><b>plan/TOKIO_MULTITHREADED_HYPERVISOR.md</b> <code>(modified: -1 +11)</code></summary>

```diff
@@ -59,12 +59,22 @@
 - The syscall-handling logic (`handle_syscall_entry`/`exit`, the seccomp filter, the VFS overlay stack, path rewrites, scratch/mmap injection) — only the access *concurrency* changes.
 - The no-`waitpid(-1)` rule; the per-guest tracked-pid sweep.
 - The `mirage_entries` in-guest closure registry, pipelines, `Child` handles (they already send results over channels — `Child::wait` is executor-friendly).
 
+### 5. Resolution-cache epoch invalidation — ✅ DONE
+
+The stale-cache hazard for live mount mutations (mode flips, `push_last`/`remove_last`) is **already implemented**: `ResolutionCache` tags every entry with an epoch snapshot taken when the resolution starts; `clear()` bumps an atomic epoch (`AtomicU64`, single store) in addition to the physical clear. Consequences:
+
+- A result computed under a pre-flip mount state is never served (`lookup` rejects tag mismatches).
+- The **in-flight-insert race** — a resolution that started before a flip but inserts its result after the bump — is neutralized: `insert` drops any entry whose tag is stale at insert time, so the cache cannot be re-polluted with a pre-flip copy-up plan that would commit into a frozen layer.
+- The flip + bump must still sit in **one critical section** once the VFS is shared — that is phase M2's per-guest `Mutex` (the epoch alone cannot make a mid-compute flip atomic against the resolve's mode reads). The single-threaded path is already atomic by construction (`&mut self`).
+
+This removes the *eager* `clear_cache` timing sensitivity from the multithreaded design: `VFS::set_mount_mode` stays the single cache-safe entry point, and the epoch makes the invalidation itself race-free.
+
 ## Migration phases
 
 - **M1 — `Shared` → `Mutex` (landable alone).** Compiler-enforced rewrite; unit + e2e suites must stay green. Measure the single-threaded per-stop overhead; decide the feature-gate question (above). This is the safety prerequisite and can land before any tokio code.
-- **M2 — per-guest VFS ownership.** Remove `VfsRef`'s raw pointer; `TracedThread` holds the guest's `Arc<Mutex<VFS>>`. The single-threaded path should be unchanged in behavior (the mutex is uncontended).
+- **M2 — per-guest VFS ownership.** Remove `VfsRef`'s raw pointer; `TracedThread` holds the guest's `Arc<Mutex<VFS>>`. The single-threaded path should be unchanged in behavior (the mutex is uncontended). The resolution-cache epoch invalidation (Design §5) is already in place — M2 only needs to put the `set_mount_mode` flip + epoch bump inside the mutex.
 - **M3 — `pump` reactor wiring.** `AsyncFd` integration for the wakeup fds; `pump(ZERO)` driven by the runtime; a standalone (non-tokio) driver remains for tests.
 - **M4 — multi-tracer tasks.** `Mirage::spawn_async`; N guests on a tokio runtime; the single-guest and single-thread-multiplex paths untouched.
 - **M5 — scaling validation.** Fan-out tests (8–16+ guests across runtime workers), mixed I/O, and the benchmark suite extended with a multi-worker comparison vs the single-loop path (the Phase 11 bench: one loop won ~10× over thread-per-guest at N=4 — the multi-threaded payoff must beat *that*, not just the old path).
 
```

</details>

<details open>
<summary><b>src/tracer/guest.rs</b> <code>(modified: -2 +2)</code></summary>

```diff
@@ -381,18 +381,18 @@
 ///     |x: f64, y: f64| -> GuestResult<f64, String> { Ok(x + y) }
 /// );
 /// let sum = add(1.0, 2.0)?;
 /// ```
-/// 
+///
 /// **Closure / `fn` item (typed handle)** — a single serialized payload in,
 /// the [`GuestEntrypoint`] handle out, carrying the mirage reference and the
 /// invoke/result/error types; `entry.run(payload)` (blocking) /
 /// `entry.spawn(payload)` (non-blocking, join later):
 /// ```ignore
 /// let double = register_guest_entrypoint!(&mirage, double_impl); // fn item
 /// let out = double.run(DoublePayload { value: 21 })?;
 /// ```
-/// 
+///
 /// The entrypoint is the guest's main: lazy statics, helper functions, and
 /// threads all work; it runs in a fresh exec of this binary. The error is
 /// typed (`GuestResult<R, E>`) — the embedder receives `GuestError::Entry(e)`.
 /// No names appear anywhere: the section registration key is generated from
```

</details>

<details open>
<summary><b>src/tracer/vfs/AGENTS.md</b> <code>(modified: -3 +5)</code></summary>

```diff
@@ -57,7 +57,9 @@
 1. **Reverse-Lookup Priority**: Mount stack lookup (`find_mount`) scans the `MountStack` from newest to oldest (`.iter().rev()`). Most recently pushed mounts shadow older ones. Backwards host→guest mapping (`vfs::masking`, bootstrap-only) scans the same way; see `masking.rs` for its "here be dragons" invariants (static mount table, round-trip closure).
 2. **Side-Effect Free Resolution**: `vfs.resolve()` computes planned mutations (`VfsMutation`) without modifying disk state. Host state mutations are applied via `vfs.commit(&res.mutations)`.
 3. **Symlink Boundary**: Symlinks are followed iteratively (limit: 40 hops). Symlinks must never escape mount roots or break out of virtualized paths (`ELOOP` / `EPERM`).
 4. **Symlink Payloads Are Guest-Namespace**: `symlink`/`symlinkat` stores the target payload verbatim (guest path). VFS resolution and `readlink` therefore interpret payloads as guest-namespace strings (relative targets resolve against the link's guest parent; absolute targets are guest paths) — never backwards-resolved from host paths. `vfs::masking` (bootstrap-only backwards mapping: guest cwd, inherited FDs) lives in `masking.rs`, re-exported as `pub(in crate::tracer)` free functions; everywhere else guest paths are tracked forward (`fd_paths` at open/dup/creat, `exe_guest_path` at exec).
-5. **Whiteout & Opaque Directory Semantics**: Lower layer deletion creates `.wh.<name>` in upper. Opaque directories (`.wh..wh..opq`) mask all lower layers.
-6. **TOCTOU Anchor Protection**: Every `AnchoredPath` opens an `O_PATH` file descriptor at `prepare()` time. `validate_anchor()` compares `fstat(anchor_fd)` `(dev, ino)` against current `symlink_metadata(host_path)` to detect host path substitution between registration and use.
-7. **`Filesystem::mount_point` is immutable**: A filesystem's mount point is fixed at construction time. Relative-path resolution during `push_mount` uses `Mount::set_mount_point` (internal, `pub(super)`) before `into_filesystem()` is called; the trait exposes no setter.
+5. **Whiteout & Opaque Directory Semantics**: Lower layer deletion creates `.wh.<name>` in upper. Opaque directories (`.wh..wh..opq`) mask all lower layers. Markers are honored at **any depth**, including frozen layers from previous sessions.
+6. **Segment Rule (all overlay precedence)**: Each upper captures the contiguous run of read-only layers directly beneath it until the next upper (0+ lowers) and is the CoW (copy-up) target for that segment. Reads shadow top-down across *all* layers — including **non-top uppers** (a file in a live non-top upper is writable in place; the resolve walk checks the top upper's subtree first, then every other layer top→bottom). A read-only layer with no live upper above it is *uncaptured*: writes EROFS. See `doc/Overlay Filesystem.md` for the full layer-combination table.
+7. **Access mode = layer kind**: `freeze`/`thaw`/`mode` reclassify `Upper↔Lower` — nothing else changes, so the kind-driven resolve composes with any layer combination. Setting the mode a layer/mount already has is a no-op. Mode flips change no host mtimes: cached resolutions (incl. copy-up plans) go stale — use `VFS::freeze_mount`/`thaw_mount`/`set_mount_mode` (cache-safe) or clear the cache after raw `Filesystem::mode` calls.
+8. **TOCTOU Anchor Protection**: Every `AnchoredPath` opens an `O_PATH` file descriptor at `prepare()` time. `validate_anchor()` compares `fstat(anchor_fd)` `(dev, ino)` against current `symlink_metadata(host_path)` to detect host path substitution between registration and use.
+9. **`Filesystem::mount_point` is immutable**: A filesystem's mount point is fixed at construction time. Relative-path resolution during `push_mount` uses `Mount::set_mount_point` (internal, `pub(super)`) before `into_filesystem()` is called; the trait exposes no setter.
```

</details>

<details open>
<summary><b>src/tracer/vfs/cache.rs</b> <code>(modified: -8 +65)</code></summary>

```diff
@@ -1,5 +1,11 @@
-use std::{cell::RefCell, num::NonZeroUsize, os::unix::fs::MetadataExt, path::PathBuf};
+use std::{
+    cell::RefCell,
+    num::NonZeroUsize,
+    os::unix::fs::MetadataExt,
+    path::PathBuf,
+    sync::atomic::{AtomicU64, Ordering},
+};
 
 use lru::LruCache;
 
 use super::{Intent, Links, ResolutionResult};

@@ -78,20 +84,41 @@
 // ── Resolution Cache ────────────────────────────────────────────────────────
 
 const DEFAULT_CAPACITY: usize = 2048;
 
-/// LRU cache for path resolution results with modtime validation.
+/// LRU cache for path resolution results with modtime validation and
+/// **epoch-based invalidation**.
+///
+/// Every entry is tagged with the epoch snapshot taken when its resolution
+/// *started* (`VFS::resolve` reads the epoch before lookup). A mode flip /
+/// mount mutation bumps the epoch atomically:
+///
+/// - `lookup` rejects any entry whose tag differs from the caller's snapshot
+///   — a result computed under a pre-flip mount state is never served.
+/// - `insert` drops any entry whose tag is stale *at insert time* — a
+///   resolution that started before a flip but finishes its (possibly
+///   copy-up) computation after the bump cannot re-populate the cache with a
+///   pre-flip result (the in-flight-insert race). The epoch read at resolve
+///   start is the coherence anchor: an insert under an old epoch means the
+///   computation spanned a flip, so the result is discarded.
+///
+/// The epoch is a single `AtomicU64` — when the VFS becomes shared
+/// (multi-threaded multi-guest, plan/TOKIO_MULTITHREADED_HYPERVISOR.md) the
+/// bump stays a single atomic store; the `set_mode` + bump pair must then sit
+/// in one critical section (the per-guest `Mutex` from phase M2).
 #[derive(Debug)]
 pub(super) struct ResolutionCache {
     cache: RefCell<LruCache<CacheKey, ResolutionFingerprint>>,
-    results: RefCell<LruCache<CacheKey, ResolutionResult>>,
+    results: RefCell<LruCache<CacheKey, (u64, ResolutionResult)>>,
+    epoch: AtomicU64,
 }
 
 impl Clone for ResolutionCache {
     fn clone(&self) -> Self {
         Self {
             cache: RefCell::new(LruCache::new(NonZeroUsize::new(DEFAULT_CAPACITY).unwrap())),
             results: RefCell::new(LruCache::new(NonZeroUsize::new(DEFAULT_CAPACITY).unwrap())),
+            epoch: AtomicU64::new(self.epoch.load(Ordering::Relaxed)),
         }
     }
 }
 

@@ -99,32 +126,60 @@
     pub fn new() -> Self {
         Self {
             cache: RefCell::new(LruCache::new(NonZeroUsize::new(DEFAULT_CAPACITY).unwrap())),
             results: RefCell::new(LruCache::new(NonZeroUsize::new(DEFAULT_CAPACITY).unwrap())),
+            epoch: AtomicU64::new(0),
         }
     }
 
-    pub fn lookup(&self, key: &CacheKey) -> Option<ResolutionResult> {
+    /// Current epoch. A resolution must snapshot this *before* its first
+    /// lookup and pass it to both `lookup` and `insert`.
+    pub fn epoch(&self) -> u64 {
+        self.epoch.load(Ordering::Relaxed)
+    }
+
+    pub fn lookup(&self, key: &CacheKey, epoch: u64) -> Option<ResolutionResult> {
         let fingerprint = self.cache.borrow().peek(key)?.clone();
-        if fingerprint.is_valid() {
-            return self.results.borrow_mut().get(key).cloned();
+        if !fingerprint.is_valid() {
+            self.cache.borrow_mut().pop(key);
+            self.results.borrow_mut().pop(key);
+            return None;
         }
-        self.cache.borrow_mut().pop(key);
-        self.results.borrow_mut().pop(key);
-        None
+        let (entry_epoch, result) = self.results.borrow_mut().get(key)?.clone();
+        if entry_epoch != epoch {
+            // Computed under an older mount state: the epoch bump (mode flip,
+            // mount mutation) invalidated it.
+            self.cache.borrow_mut().pop(key);
+            self.results.borrow_mut().pop(key);
+            return None;
+        }
+        Some(result)
     }
 
     pub fn insert(
         &self,
         key: CacheKey,
         result: ResolutionResult,
         fingerprint: ResolutionFingerprint,
+        epoch: u64,
     ) {
+        // The epoch read at resolve start is the coherence anchor. If it is
+        // already stale, the computation spanned a mode flip / mount change —
+        // discard the result rather than cache a mixed-state entry.
+        if self.epoch.load(Ordering::Relaxed) != epoch {
+            return;
+        }
         self.cache.borrow_mut().put(key.clone(), fingerprint);
-        self.results.borrow_mut().put(key, result);
+        self.results.borrow_mut().put(key, (epoch, result));
     }
 
+    /// Invalidate every cached entry. Epoch-based: a single atomic bump makes
+    /// all entries computed under an older epoch stale at lookup — race-free
+    /// even against an in-flight resolution inserting after this call (the
+    /// insert carries the pre-bump epoch and is dropped or never served).
+    /// The physical clear additionally bounds memory.
     pub fn clear(&self) {
+        self.epoch.fetch_add(1, Ordering::Relaxed);
         self.cache.borrow_mut().clear();
         self.results.borrow_mut().clear();
     }
 }
```

</details>

<details open>
<summary><b>src/tracer/vfs/filesystem.rs</b> <code>(modified: -27 +241)</code></summary>

```diff
@@ -11,8 +11,9 @@
 
 #![allow(clippy::too_many_arguments)]
 
 use std::{
+    any::Any,
     ffi::OsString,
     fmt, fs, io,
     os::unix::fs::MetadataExt,
     path::{Path, PathBuf},

@@ -38,8 +39,16 @@
 pub trait Filesystem: fmt::Debug + Send + Sync {
     /// Returns a heap-allocated clone of this filesystem.
     fn clone_box(&self) -> Box<dyn Filesystem>;
 
+    /// Downcast support: lets callers `match` on the concrete filesystem type
+    /// (e.g. `fs.as_any_mut().downcast_mut::<OverlayFilesystem>()`) to reach
+    /// per-layer state such as `OverlayFilesystem::layers`.
+    fn as_any(&self) -> &dyn Any;
+
+    /// Mutable variant of [`Self::as_any`].
+    fn as_any_mut(&mut self) -> &mut dyn Any;
+
     /// Returns the `Mount` that originally produced this filesystem, if any.
     ///
     /// The origin is mutated in-place by [`prepare`](Self::prepare), so it
     /// reflects the post-canonicalization state rather than the raw CLI spec.

@@ -62,8 +71,47 @@
 
     /// Returns `true` if this filesystem has at least one writable layer.
     fn has_writable_layer(&self) -> bool;
 
+    // ── access mode control ────────────────────────────────────────────────
+
+    /// Sets the access mode of this filesystem — and only that.
+    /// [`freeze`](Self::freeze)/[`thaw`](Self::thaw) are sugar for
+    /// `set_mode(ReadOnly)` / `set_mode(ReadWrite)`.
+    ///
+    /// For overlays the mode is applied to *every* layer (the filesystem is
+    /// writable iff any layer is); per-layer control is available by drilling
+    /// into [`OverlayFilesystem::layers`].
+    ///
+    /// **Atomicity**: the hypervisor is strictly single-threaded, so
+    /// `&mut self` guarantees the flip can never interleave with an in-flight
+    /// resolution. The mode is a single field — when the VFS becomes shared
+    /// (multi-threaded multi-guest), the flip becomes a single atomic store;
+    /// this contract is unchanged.
+    ///
+    /// ⚠️ Does **not** clear the VFS resolution cache (a mode flip changes no
+    /// host mtimes, so cached resolutions — including copy-up plans — stay
+    /// valid by fingerprint but stale in semantics). Callers must call
+    /// `VFS::clear_cache` after a mode change — the cache-safe accessors
+    /// [`VFS::set_mount_mode`] / [`VFS::freeze_mount`] / [`VFS::thaw_mount`]
+    /// do this for you.
+    fn set_mode(&mut self, mode: AccessMode);
+
+    /// Freeze: seal this filesystem against mutations
+    /// (`set_mode(ReadOnly)`).
+    fn freeze(&mut self) {
+        self.set_mode(AccessMode::ReadOnly);
+    }
+
+    /// Thaw: re-open this filesystem for mutations
+    /// (`set_mode(ReadWrite)`).
+    fn thaw(&mut self) {
+        self.set_mode(AccessMode::ReadWrite);
+    }
+
+    /// Returns the current access mode of this filesystem.
+    fn mode(&self) -> AccessMode;
+
     /// Formats this filesystem as an `OsString` for display or serialization.
     ///
     /// For origin-backed filesystems this delegates to `Mount::to_os_string`,
     /// giving a round-trip representation of the original CLI spec (with

@@ -250,9 +298,9 @@
                     origin: Mount::Overlay {
                         mount_point,
                         layers,
                     },
-                    resolved_layers: unresolved,
+                    layers: unresolved,
                 })
             }
         }
     }

@@ -299,8 +347,16 @@
     fn clone_box(&self) -> Box<dyn Filesystem> {
         Box::new(self.clone())
     }
 
+    fn as_any(&self) -> &dyn Any {
+        self
+    }
+
+    fn as_any_mut(&mut self) -> &mut dyn Any {
+        self
+    }
+
     fn origin(&self) -> Option<&Mount> {
         Some(&self.origin)
     }
 

@@ -320,8 +376,16 @@
     fn has_writable_layer(&self) -> bool {
         self.resolved_mode.is_writable()
     }
 
+    fn set_mode(&mut self, mode: AccessMode) {
+        self.resolved_mode = mode;
+    }
+
+    fn mode(&self) -> AccessMode {
+        self.resolved_mode
+    }
+
     fn to_os_string(&self) -> OsString {
         self.origin.to_os_string()
     }
 

@@ -411,8 +475,16 @@
     fn clone_box(&self) -> Box<dyn Filesystem> {
         Box::new(self.clone())
     }
 
+    fn as_any(&self) -> &dyn Any {
+        self
+    }
+
+    fn as_any_mut(&mut self) -> &mut dyn Any {
+        self
+    }
+
     fn origin(&self) -> Option<&Mount> {
         Some(&self.origin)
     }
 

@@ -431,8 +503,16 @@
     fn has_writable_layer(&self) -> bool {
         self.resolved_mode.is_writable()
     }
 
+    fn set_mode(&mut self, mode: AccessMode) {
+        self.resolved_mode = mode;
+    }
+
+    fn mode(&self) -> AccessMode {
+        self.resolved_mode
+    }
+
     fn to_os_string(&self) -> OsString {
         self.origin.to_os_string()
     }
 

@@ -491,21 +571,63 @@
 
 // ── ResolvedOverlayLayer ───────────────────────────────────────────────────
 
 /// A single overlay layer with resolved (canonicalized, anchored) host paths.
+///
+/// The layer's `kind` *is* its access mode: `Lower` is frozen (read-only),
+/// `Upper` is live (read-write). `freeze()`/`thaw()`/`mode()` reclassify the
+/// kind — no other state changes. The **segment rule** determines all
+/// precedence: each upper is the CoW (copy-up) target for the contiguous run
+/// of lowers directly beneath it until the next upper (0+ lowers). Freezing
+/// an upper absorbs its segment into the segment of the next upper above (or
+/// leaves it uncaptured → writes EROFS).
 #[derive(Clone, Debug)]
-pub(super) struct ResolvedOverlayLayer {
+pub struct ResolvedOverlayLayer {
     pub(super) path: AnchoredPath,
     #[allow(dead_code)]
     pub(super) work: Option<AnchoredPath>,
     pub(super) kind: OverlayLayerKind,
 }
 
 impl ResolvedOverlayLayer {
-    pub(super) fn path(&self) -> &Path {
+    /// Host path of this layer (canonicalized, TOCTOU-anchored).
+    pub fn path(&self) -> &Path {
         &self.path
     }
 
+    /// Structural kind of this layer — also its access mode
+    /// (`Lower` = frozen / read-only, `Upper` = live / read-write).
+    pub fn kind(&self) -> OverlayLayerKind {
+        self.kind
+    }
+
+    /// Sets this layer's access mode: `ReadOnly` reclassifies to `Lower`
+    /// (frozen), `ReadWrite` to `Upper` (live). Setting the mode it already
+    /// has is a no-op (no reclassification, no state change).
+    pub fn set_mode(&mut self, mode: AccessMode) {
+        if self.mode() == mode {
+            return;
+        }
+        self.kind = mode.into();
+    }
+
+    /// Freeze this layer: reclassify to `Lower` (read-only) — it stops
+    /// capturing writes; its segment joins the next upper above it.
+    pub fn freeze(&mut self) {
+        self.set_mode(AccessMode::ReadOnly);
+    }
+
+    /// Thaw this layer: reclassify to `Upper` (read-write) — it starts a new
+    /// segment capturing the lowers directly beneath it.
+    pub fn thaw(&mut self) {
+        self.set_mode(AccessMode::ReadWrite);
+    }
+
+    /// Current access mode of this layer (`kind` as `AccessMode`).
+    pub fn mode(&self) -> AccessMode {
+        self.kind.into()
+    }
+
     #[allow(dead_code)]
     pub(super) fn work(&self) -> Option<&Path> {
         self.work.as_deref()
     }

@@ -558,30 +680,46 @@
 /// A filesystem that stacks multiple lower (read-only) and upper (read-write)
 /// layers at a single guest path.
 ///
 /// `origin` is the immutable pre-resolve `Mount::Overlay` spec.
-/// `resolved_layers` is populated during [`prepare`](Filesystem::prepare).
+/// `layers` is populated during [`prepare`](Filesystem::prepare).
+///
+/// **Segment rule** (all precedence): each upper captures the contiguous run
+/// of lowers directly beneath it until the next upper (0+ lowers) — the CoW
+/// (copy-up) target for that segment. `freeze()`/`thaw()`/`mode()` on the
+/// filesystem apply to every layer; drill into `layers` for per-layer
+/// control.
 #[derive(Clone, Debug)]
 pub struct OverlayFilesystem {
     /// The immutable `Mount::Overlay` that produced this filesystem
     /// (pre-resolve).
     pub origin: Mount,
-    /// Resolved overlay layers (canonicalized, with TOCTOU anchors).
-    resolved_layers: Vec<ResolvedOverlayLayer>,
+    /// Resolved overlay layers (canonicalized, with TOCTOU anchors),
+    /// topmost last. Each layer's `kind` doubles as its access mode
+    /// (`Lower` = frozen, `Upper` = live).
+    pub layers: Vec<ResolvedOverlayLayer>,
 }
 
 impl Filesystem for OverlayFilesystem {
     fn clone_box(&self) -> Box<dyn Filesystem> {
         Box::new(self.clone())
     }
 
+    fn as_any(&self) -> &dyn Any {
+        self
+    }
+
+    fn as_any_mut(&mut self) -> &mut dyn Any {
+        self
+    }
+
     fn origin(&self) -> Option<&Mount> {
         Some(&self.origin)
     }
 
     fn try_unmap_host_path(&self, host_path: &Path) -> Option<PathBuf> {
         let mount_point = self.origin.mount_point();
-        for layer in self.resolved_layers.iter().rev() {
+        for layer in self.layers.iter().rev() {
             if let Ok(suffix) = host_path.strip_prefix(layer.path()) {
                 return Some(super::normalize_path(mount_point.join(suffix)));
             }
         }

@@ -592,9 +730,29 @@
         self.origin.mount_point()
     }
 
     fn has_writable_layer(&self) -> bool {
-        self.resolved_layers.iter().any(|l| l.is_upper())
+        self.layers.iter().any(|l| l.is_upper())
+    }
+
+    fn set_mode(&mut self, mode: AccessMode) {
+        // No-op when every layer already has this mode (e.g. freezing an
+        // already-frozen mount) — per-layer, not aggregate: on a mixed stack
+        // `set_mode(ReadWrite)` must still flip the frozen layers.
+        if self.layers.iter().all(|l| l.mode() == mode) {
+            return;
+        }
+        for layer in &mut self.layers {
+            layer.set_mode(mode);
+        }
+    }
+
+    fn mode(&self) -> AccessMode {
+        if self.layers.iter().any(|l| l.is_upper()) {
+            AccessMode::ReadWrite
+        } else {
+            AccessMode::ReadOnly
+        }
     }
 
     fn to_os_string(&self) -> OsString {
         self.origin.to_os_string()

@@ -608,9 +766,9 @@
         let resolved: Vec<ResolvedOverlayLayer> = layers
             .iter()
             .map(|spec| ResolvedOverlayLayer::prepare_from(spec, host_cwd, mkdir))
             .collect::<io::Result<_>>()?;
-        self.resolved_layers = resolved;
+        self.layers = resolved;
         Ok(())
     }
 
     fn resolve(

@@ -624,9 +782,9 @@
         ctx: &mut ResolveContext,
     ) -> io::Result<ResolutionResult> {
         resolve_layer_stack(
             vfs,
-            &self.resolved_layers,
+            &self.layers,
             mount_point,
             sub_path,
             original_path,
             op,

@@ -634,9 +792,9 @@
         )
     }
 
     fn writable_host_for(&self, sub_path: &Path) -> Option<PathBuf> {
-        let upper = self.resolved_layers.iter().rfind(|l| l.is_upper())?;
+        let upper = self.layers.iter().rfind(|l| l.is_upper())?;
         Some(upper.path().join(sub_path))
     }
 
     fn inject_readdir(

@@ -646,9 +804,9 @@
         whiteouts: &mut HashSet<OsString>,
         get_inode: &dyn Fn(u64, u64) -> u64,
     ) {
         use std::os::unix::ffi::OsStrExt;
-        for layer in &self.resolved_layers {
+        for layer in &self.layers {
             let layer_path = layer.path().join(sub_path);
             if let Ok(dir) = std::fs::read_dir(&layer_path) {
                 let entry_dir_path = layer_path.clone();
                 if layer_path.join(WH_WH_OPQ).exists() {

@@ -703,9 +861,9 @@
         }
     }
 
     fn lower_dir_exists(&self, sub_path: &Path) -> bool {
-        self.resolved_layers
+        self.layers
             .iter()
             .filter(|l| l.is_lower())
             .any(|l| l.path().join(sub_path).is_dir())
     }

@@ -715,9 +873,9 @@
         sub_path: &Path,
         unwhiteouted: &HashSet<Vec<u8>>,
     ) -> bool {
         use std::os::unix::ffi::OsStrExt;
-        for layer in self.resolved_layers.iter().filter(|l| l.is_lower()) {
+        for layer in self.layers.iter().filter(|l| l.is_lower()) {
             let lower_dir = layer.path().join(sub_path);
             if lower_dir.is_dir()
                 && let Ok(dir) = std::fs::read_dir(&lower_dir)
             {

@@ -737,26 +895,22 @@
     }
 
     fn whiteout_host_for_rename(&self, sub_path: &Path, _source_host: &Path) -> Option<PathBuf> {
         let ro_match = self
-            .resolved_layers
+            .layers
             .iter()
             .rposition(|l| l.is_lower() && l.path().join(sub_path).symlink_metadata().is_ok())?;
 
-        let up = self.resolved_layers[ro_match + 1..]
-            .iter()
-            .find(|l| l.is_upper())?;
+        let up = self.layers[ro_match + 1..].iter().find(|l| l.is_upper())?;
 
         let upper_host = up.path().join(sub_path);
         let parent = upper_host.parent()?;
         let name = upper_host.file_name()?;
         Some(wh_path(parent, name))
     }
 
     fn dir_exists_at(&self, sub_path: &Path) -> bool {
-        self.resolved_layers
-            .iter()
-            .any(|l| l.path().join(sub_path).is_dir())
+        self.layers.iter().any(|l| l.path().join(sub_path).is_dir())
     }
 }
 
 /// Implements the core OverlayFS behavior: searching from top (RW) to

@@ -821,8 +975,24 @@
     );
 
     let upper = uppers.last().copied();
 
+    // All layers *except the top upper*, top → bottom. The top upper's
+    // subtree is walked with priority (`current_upper_dir`); everything else
+    // — lowers, frozen (snapshotted) layers, and **non-top uppers** — is
+    // walked here. A file found in a live non-top upper is writable in place;
+    // a file found in a read-only layer copies up to the first upper
+    // at-or-above it (the segment rule: each upper captures the contiguous
+    // run of read-only layers directly beneath it until the next upper).
+    let below: Vec<&ResolvedOverlayLayer> = match upper {
+        Some(up) => layers
+            .iter()
+            .filter(|l| !std::ptr::eq(*l, up))
+            .rev()
+            .collect(),
+        None => layers.iter().rev().collect(),
+    };
+
     let mut current_upper_dir = if let Some(up) = upper {
         up.path().to_path_buf()
     } else {
         PathBuf::new()

@@ -837,14 +1007,19 @@
             .path()
             .to_path_buf()
     };
     let mut is_in_lower = false;
+    // True when the below-walk found the candidate in a live (non-top) upper:
+    // the file is writable in place — no copy-up, no EROFS.
+    let mut found_below_upper = false;
     let mut found_lower_path = PathBuf::new();
     let mut lower_blocked = false;
-    // The lowest layer the lower-walk may descend to: a directory found with
+    // The deepest layer the below-walk may descend to: a directory found with
     // an opaque marker in a *frozen* (recycled) layer blocks everything below
-    // it — the walk may check that layer and above, not below.
-    let mut floor: usize = 0;
+    // it — the walk may check that layer and above, not below. Index into the
+    // top→bottom `below` list (the opaque layer itself is allowed; deeper
+    // layers — higher indices — are not).
+    let mut floor: Option<usize> = None;
     let mut final_file_type: Option<fs::FileType> = None;
 
     let mut current_guest_path = mount_point.to_path_buf();
     let mut found_lower_path_meta: Option<fs::Metadata> = None;

@@ -899,13 +1074,15 @@
 
         let mut next_lower = PathBuf::new();
         let mut next_lower_meta: Option<fs::Metadata> = None;
         if !is_resurrection && !lower_blocked {
-            // Walk the lowers top → bottom, honoring each layer's markers —
-            // a frozen (snapshotted) upper carries whiteouts and opaque dirs
-            // that must mask everything below them.
-            for (k, low) in lowers.iter().enumerate().rev() {
-                if k < floor {
+            // Walk the non-top-upper layers top → bottom, honoring each
+            // layer's markers — a frozen (snapshotted) layer carries
+            // whiteouts and opaque dirs that must mask everything below it.
+            for (k, low) in below.iter().enumerate() {
+                if let Some(floor) = floor
+                    && k > floor
+                {
                     // A higher layer's opaque directory blocks the layers
                     // below it (frozen-upper snapshot semantics).
                     break;
                 }

@@ -937,14 +1114,15 @@
                 if let Ok(meta) = candidate.symlink_metadata() {
                     next_lower = candidate.clone();
                     next_lower_meta = Some(meta.clone());
                     found_lower_path_meta = Some(meta.clone());
+                    found_below_upper = low.is_upper();
                     ctx.fingerprint.record_with_meta(&candidate, &meta);
-                    trace!(host_path = ?next_lower, "Found in lower layer");
+                    trace!(host_path = ?next_lower, "Found in layer below the top upper");
                     if meta.is_dir() && candidate.join(WH_WH_OPQ).exists() {
                         // The found dir is a frozen upper's opaque dir: deeper
                         // resolution must not descend below this layer.
-                        floor = k;
+                        floor = Some(k);
                     }
                     break;
                 }
             }

@@ -1129,8 +1307,23 @@
         }
     }
 
     if is_in_lower {
+        if found_below_upper {
+            // The file lives in a live (non-top) upper: every intent resolves
+            // in place — the layer is already writable, so no copy-up is
+            // planned and nothing is read-only.
+            return Ok(ResolutionResult {
+                mutations: Vec::new(),
+                guest_path: original_path.to_path_buf(),
+                host_path: found_lower_path,
+                suppress_syscall: false,
+                is_virtual: false,
+                is_mount_transformed: true,
+                file_type: final_file_type,
+            });
+        }
+
         let target_low = layers
             .iter()
             .filter(|l| l.is_lower())
             .rfind(|l| found_lower_path.starts_with(l.path()));

@@ -1571,8 +1764,16 @@
     fn clone_box(&self) -> Box<dyn Filesystem> {
         Box::new(self.clone())
     }
 
+    fn as_any(&self) -> &dyn Any {
+        self
+    }
+
+    fn as_any_mut(&mut self) -> &mut dyn Any {
+        self
+    }
+
     fn origin(&self) -> Option<&Mount> {
         None
     }
 

@@ -1587,8 +1788,17 @@
     fn has_writable_layer(&self) -> bool {
         false
     }
 
+    fn set_mode(&mut self, _mode: AccessMode) {
+        // Empty filesystems present an empty read-only directory; the mode is
+        // always ReadOnly — no state to flip.
+    }
+
+    fn mode(&self) -> AccessMode {
+        AccessMode::ReadOnly
+    }
+
     fn to_os_string(&self) -> OsString {
         let mut s = OsString::from(self.mount_point.as_os_str());
         s.push(":empty");
         s
```

</details>

<details open>
<summary><b>src/tracer/vfs/mount.rs</b> <code>(modified: -5 +87)</code></summary>

```diff
@@ -37,8 +37,31 @@
         matches!(self, Self::ReadOnly)
     }
 }
 
+// An overlay layer's kind *is* its access mode: `Lower` is frozen
+// (read-only), `Upper` is live (read-write). `freeze()`/`thaw()` on a layer
+// reclassify its kind — no other state changes, so the kind-driven resolve
+// (segment rule: each upper captures the contiguous run of lowers beneath it
+// until the next upper, 0+) composes with any layer combination.
+impl From<AccessMode> for OverlayLayerKind {
+    fn from(mode: AccessMode) -> Self {
+        match mode {
+            AccessMode::ReadOnly => OverlayLayerKind::Lower,
+            AccessMode::ReadWrite => OverlayLayerKind::Upper,
+        }
+    }
+}
+
+impl From<OverlayLayerKind> for AccessMode {
+    fn from(kind: OverlayLayerKind) -> Self {
+        match kind {
+            OverlayLayerKind::Lower => AccessMode::ReadOnly,
+            OverlayLayerKind::Upper => AccessMode::ReadWrite,
+        }
+    }
+}
+
 /// Specifies the operational type of an overlay layer.
 #[derive(Clone, Copy, Debug, PartialEq, Eq, Hash)]
 pub enum OverlayLayerKind {
     /// Read-only base layer that cannot receive mutations.

@@ -742,8 +765,26 @@
     pub fn iter(&self) -> impl Iterator<Item = &Box<dyn Filesystem>> {
         self.filesystems.iter()
     }
 
+    /// Returns the filesystem whose mount point captures `guest_path`
+    /// (most recently pushed wins — reverse-lookup priority).
+    pub fn get(&self, guest_path: &Path) -> Option<&dyn Filesystem> {
+        self.filesystems
+            .iter()
+            .rfind(|fs| guest_path.starts_with(fs.mount_point()))
+            .map(|fs| fs.as_ref() as &dyn Filesystem)
+    }
+
+    /// Mutable variant of [`Self::get`] — for live mode changes
+    /// (`freeze`/`thaw`/`mode`).
+    pub fn get_mut(&mut self, guest_path: &Path) -> Option<&mut dyn Filesystem> {
+        self.filesystems
+            .iter_mut()
+            .rfind(|fs| guest_path.starts_with(fs.mount_point()))
+            .map(|fs| fs.as_mut() as &mut dyn Filesystem)
+    }
+
     pub fn len(&self) -> usize {
         self.filesystems.len()
     }
 

@@ -1015,13 +1056,54 @@
     }
 
     #[tracing::instrument(level = tracing::Level::TRACE, skip(self))]
     pub fn find_mount(&self, guest_path: &Path) -> Option<&dyn Filesystem> {
-        self.mount_stack
-            .filesystems
-            .iter()
-            .rfind(|fs| guest_path.starts_with(fs.mount_point()))
-            .map(|fs| fs.as_ref() as &dyn Filesystem)
+        self.mount_stack.get(guest_path)
+    }
+
+    /// Mutable variant of [`Self::find_mount`] — for live mode changes
+    /// (`freeze`/`thaw`/`mode`).
+    pub fn find_mount_mut(&mut self, guest_path: &Path) -> Option<&mut dyn Filesystem> {
+        self.mount_stack.get_mut(guest_path)
+    }
+
+    /// Set the access mode of the mount capturing `guest_path` — and only
+    /// that. Invalidates the resolution cache: a mode flip changes no host
+    /// mtimes, so cached resolutions (including copy-up plans) would stay
+    /// valid by fingerprint but stale in semantics — a stale copy-up could
+    /// commit *into a frozen layer*. The invalidation is epoch-based
+    /// (`ResolutionCache::clear` bumps an atomic epoch), so it is race-free
+    /// even against an in-flight resolution: its insert carries the
+    /// pre-bump epoch and is dropped or never served. When the VFS becomes
+    /// shared, the flip + epoch bump must sit in one critical section (the
+    /// per-guest `Mutex`, phase M2 of plan/TOKIO_MULTITHREADED_HYPERVISOR.md).
+    pub fn set_mount_mode(&mut self, guest_path: &Path, mode: AccessMode) -> io::Result<()> {
+        let Some(fs) = self.find_mount_mut(guest_path) else {
+            return Err(io::Error::new(
+                io::ErrorKind::NotFound,
+                format!("no mount captures {}", guest_path.display()),
+            ));
+        };
+        // Setting the same mode is a no-op — in particular it must NOT
+        // invalidate the resolution cache (nothing changed).
+        if fs.mode() == mode {
+            return Ok(());
+        }
+        fs.set_mode(mode);
+        self.clear_cache();
+        Ok(())
+    }
+
+    /// Freeze the mount capturing `guest_path`: seal it against mutations
+    /// (ReadOnly). Cache-safe wrapper over `Filesystem::freeze`.
+    pub fn freeze_mount(&mut self, guest_path: &Path) -> io::Result<()> {
+        self.set_mount_mode(guest_path, AccessMode::ReadOnly)
+    }
+
+    /// Thaw the mount capturing `guest_path`: re-open it for mutations
+    /// (ReadWrite). Cache-safe wrapper over `Filesystem::thaw`.
+    pub fn thaw_mount(&mut self, guest_path: &Path) -> io::Result<()> {
+        self.set_mount_mode(guest_path, AccessMode::ReadWrite)
     }
 
     /// Checks if there's a writable mount point at or below the given guest
     /// path. This is used to determine if writes to virtual ancestors
```

</details>

<details open>
<summary><b>src/tracer/vfs/resolve.rs</b> <code>(modified: -2 +6)</code></summary>

```diff
@@ -172,9 +172,13 @@
             op,
             symlinks,
         };
 
-        let result = if let Some(result) = self.resolution_cache.lookup(&key) {
+        // Snapshot the epoch before the first lookup: the result is only
+        // valid while the mount state is unchanged. `insert` re-checks it —
+        // a result computed across a mode flip / mount mutation is dropped.
+        let epoch = self.resolution_cache.epoch();
+        let result = if let Some(result) = self.resolution_cache.lookup(&key, epoch) {
             trace!(path = %normalized.display(), "Cache HIT");
             self.stats.borrow_mut().vfs.record_cache_hit();
             Ok(result)
         } else {

@@ -186,9 +190,9 @@
                 // Move accumulated mutations from context to the final result
                 res.mutations = ctx.mutations.clone();
 
                 self.resolution_cache
-                    .insert(key, res.clone(), ctx.fingerprint);
+                    .insert(key, res.clone(), ctx.fingerprint, epoch);
                 trace!(path = %normalized.display(), "Cache MISS");
                 Ok(res)
             } else {
                 result
```

</details>

<details open>
<summary><b>src/tracer/vfs/tests/mod.rs</b> <code>(modified: -0 +1)</code></summary>

```diff
@@ -1,8 +1,9 @@
 pub mod assault;
 pub mod file_bind;
 pub mod general;
 pub mod idempotency;
+pub mod mode;
 pub mod mount;
 pub mod overlay;
 pub mod overlay_layers;
 pub mod resurrection;
```

</details>

<details open>
<summary><b>src/tracer/vfs/tests/overlay_layers.rs</b> <code>(modified: -0 +190)</code></summary>

```diff
@@ -409,4 +409,194 @@
     assert_eq!(fs::read_to_string(upper2.path().join("file.txt"))?, "l3");
 
     Ok(())
 }
+
+/// Scenario 8: `HL` - Upper Below a Lower (segment with 0 captured lowers).
+/// The lower is *uncaptured* (no upper above it): writes to lower-resident
+/// files EROFS. The bottom upper still takes in-place writes to its own
+/// files and new files.
+#[test]
+fn test_layer_stack_hl_upper_below_lower() -> io::Result<()> {
+    let mut vfs = VFS::default();
+    let h = TempDir::new()?;
+    let l = TempDir::new()?;
+    fs::write(h.path().join("in_h.txt"), "h")?;
+    fs::write(l.path().join("in_l.txt"), "l")?;
+
+    vfs.mount_stack.push_last(Mount::Overlay {
+        mount_point: PathBuf::from("/work"),
+        layers: vec![
+            OverlayLayer::Upper {
+                path: h.path().to_path_buf(),
+                work: None,
+            },
+            OverlayLayer::Lower {
+                path: l.path().to_path_buf(),
+            },
+        ],
+    });
+
+    // 1. Lower-resident file is uncaptured: write EROFS.
+    let write_l = vfs.resolve(
+        Path::new("/work/in_l.txt"),
+        Intent::Write,
+        Links::Follow,
+        Path::new("/"),
+    );
+    assert_eq!(
+        write_l.unwrap_err().kind(),
+        io::ErrorKind::ReadOnlyFilesystem
+    );
+    // Read of the lower-resident file still resolves to the lower.
+    let read_l = vfs.resolve(
+        Path::new("/work/in_l.txt"),
+        Intent::Read,
+        Links::Follow,
+        Path::new("/"),
+    )?;
+    assert_eq!(read_l.host_path, l.path().join("in_l.txt"));
+
+    // 2. Upper-resident file writes in place.
+    let write_h = vfs.resolve(
+        Path::new("/work/in_h.txt"),
+        Intent::Write,
+        Links::Follow,
+        Path::new("/"),
+    )?;
+    assert_eq!(write_h.host_path, h.path().join("in_h.txt"));
+
+    // 3. New file lands in the bottom upper.
+    let new = vfs.resolve(
+        Path::new("/work/new.txt"),
+        Intent::Write,
+        Links::Follow,
+        Path::new("/"),
+    )?;
+    assert_eq!(new.host_path, h.path().join("new.txt"));
+    Ok(())
+}
+
+/// Scenario 9: `HLH` - Upper, Lower, Upper (segment boundary).
+/// The middle lower belongs to the *top* upper's segment (copy-up goes there,
+/// not to the bottom upper). The bottom upper's own files are visible and
+/// writable in place.
+#[test]
+fn test_layer_stack_hlh_segment_boundary() -> io::Result<()> {
+    let mut vfs = VFS::default();
+    let h_bottom = TempDir::new()?;
+    let l = TempDir::new()?;
+    let h_top = TempDir::new()?;
+    fs::write(h_bottom.path().join("own.txt"), "bottom")?;
+    fs::write(l.path().join("mid.txt"), "middle")?;
+
+    vfs.mount_stack.push_last(Mount::Overlay {
+        mount_point: PathBuf::from("/work"),
+        layers: vec![
+            OverlayLayer::Upper {
+                path: h_bottom.path().to_path_buf(),
+                work: None,
+            },
+            OverlayLayer::Lower {
+                path: l.path().to_path_buf(),
+            },
+            OverlayLayer::Upper {
+                path: h_top.path().to_path_buf(),
+                work: None,
+            },
+        ],
+    });
+
+    // 1. Middle-lower file copies up to the TOP upper (its segment's upper).
+    let mid = vfs.resolve(
+        Path::new("/work/mid.txt"),
+        Intent::Write,
+        Links::Follow,
+        Path::new("/"),
+    )?;
+    vfs.commit(&mid.mutations)?;
+    assert_eq!(mid.host_path, h_top.path().join("mid.txt"));
+
+    // 2. Bottom-upper file is visible and writable in place (not shadowed).
+    let own = vfs.resolve(
+        Path::new("/work/own.txt"),
+        Intent::Write,
+        Links::Follow,
+        Path::new("/"),
+    )?;
+    assert_eq!(own.host_path, h_bottom.path().join("own.txt"));
+
+    // 3. New file lands in the topmost upper.
+    let new = vfs.resolve(
+        Path::new("/work/new.txt"),
+        Intent::Write,
+        Links::Follow,
+        Path::new("/"),
+    )?;
+    assert_eq!(new.host_path, h_top.path().join("new.txt"));
+    Ok(())
+}
+
+/// Scenario 10: `LLLHLH` - 3 lowers, upper, lower, upper (deep interleave).
+/// U1 captures L1..L3; U2 captures the middle lower. Copy-up from the middle
+/// lower goes to U2; from any L1..L3 to U1.
+#[test]
+fn test_layer_stack_lllhlh_deep_interleave() -> io::Result<()> {
+    let mut vfs = VFS::default();
+    let l1 = TempDir::new()?;
+    let l2 = TempDir::new()?;
+    let l3 = TempDir::new()?;
+    let u1 = TempDir::new()?;
+    let l4 = TempDir::new()?;
+    let u2 = TempDir::new()?;
+
+    fs::write(l2.path().join("l2.txt"), "l2")?;
+    fs::write(l4.path().join("l4.txt"), "l4")?;
+
+    vfs.mount_stack.push_last(Mount::Overlay {
+        mount_point: PathBuf::from("/work"),
+        layers: vec![
+            OverlayLayer::Lower {
+                path: l1.path().to_path_buf(),
+            },
+            OverlayLayer::Lower {
+                path: l2.path().to_path_buf(),
+            },
+            OverlayLayer::Lower {
+                path: l3.path().to_path_buf(),
+            },
+            OverlayLayer::Upper {
+                path: u1.path().to_path_buf(),
+                work: None,
+            },
+            OverlayLayer::Lower {
+                path: l4.path().to_path_buf(),
+            },
+            OverlayLayer::Upper {
+                path: u2.path().to_path_buf(),
+                work: None,
+            },
+        ],
+    });
+
+    // 1. l2.txt (segment of U1) copies up to U1.
+    let l2w = vfs.resolve(
+        Path::new("/work/l2.txt"),
+        Intent::Write,
+        Links::Follow,
+        Path::new("/"),
+    )?;
+    vfs.commit(&l2w.mutations)?;
+    assert_eq!(l2w.host_path, u1.path().join("l2.txt"));
+
+    // 2. l4.txt (segment of U2) copies up to U2.
+    let l4w = vfs.resolve(
+        Path::new("/work/l4.txt"),
+        Intent::Write,
+        Links::Follow,
+        Path::new("/"),
+    )?;
+    vfs.commit(&l4w.mutations)?;
+    assert_eq!(l4w.host_path, u2.path().join("l4.txt"));
+
+    Ok(())
+}
```

</details>
