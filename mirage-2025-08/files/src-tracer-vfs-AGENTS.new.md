# VFS (Virtual Filesystem)

> Mirage's virtual filesystem implementation: ptrace/seccomp path resolution, mount stack shadowing, Copy-on-Write (CoW) overlays, whiteouts, and readdir remapping.

## Structure

```
vfs/
├── mod.rs             # VFS struct entrypoint, FsOp, VfsMutation, ResolutionResult
├── mount.rs           # Mount enum (Identity, Bind, Overlay), AnchoredPath, MountStack, OverlayLayer, AccessMode, ResolvedLayer
├── filesystem.rs      # Filesystem trait, concrete backends (IdentityFilesystem, BindFilesystem, OverlayFilesystem, EmptyFilesystem)
├── resolve.rs         # Path resolution logic, symlink traversal, lower/upper layer matching
├── masking.rs         # ⚠️ Bootstrap-only backwards host→guest mapping ("here be dragons" — see module docs)
├── ops.rs             # VFS operations (CoW copy-up, rename, rmdir_virtual, commit)
├── readdir.rs         # Virtual directory reading, session tracking, inode remapping
├── cache.rs           # Resolution LRU cache and fingerprinting
└── tests/             # Comprehensive unit and integration test suites
    ├── assault.rs     # Extreme path, depth, shadowing, and stress tests
    ├── general.rs     # Core VFS operation tests
    ├── idempotency.rs # Stat and path resolution idempotency tests
    ├── mount.rs       # MountStack and argument parsing tests
    ├── overlay.rs     # OverlayFS CoW and whiteout tests
    ├── overlay_layers.rs # Layer stack permutation tests (L, H, LL, LH, LLH, LLLLLLH, LLHLH)
    ├── resurrection.rs # Whiteout resurrection tests
    └── security.rs    # Jailbreak prevention and path traversal security tests
```

## Key Types

| Type | File | Role |
|------|------|------|
| `VFS` | `mod.rs` | Main VFS container. Holds `mount_stack: MountStack`, resolution cache, and readdir sessions. |
| `MountStack` | `mount.rs` | Encapsulates `Vec<Mount>` and `ancestors: HashSet<PathBuf>`. Implements `push_last`, `remove_last`, `find_mount`, and ancestor caching. |
| `Mount` | `mount.rs` | Enum representing a mount specification (`Identity`, `Bind`, `Overlay`). Used for CLI parsing, round-trip serialization, and as the `origin` embedded in each `Filesystem`. |
| `AnchoredPath` | `mount.rs` | A host `PathBuf` paired with an optional `Arc<fs::File>` anchor for TOCTOU protection. Implements `Deref<Target=Path>`. |
| `OverlayLayer` | `mount.rs` | Individual layer in an `Overlay` mount (`Lower` = read-only, `Upper` = read-write). |
| `AccessMode` | `mount.rs` | Explicit read/write permissions (`ReadOnly`, `ReadWrite`). Stored as `Option<AccessMode>` in `Mount` (`None` = default `ReadWrite`). |
| `ResolvedLayer` | `mount.rs` | Zero-copy view of a single resolved layer (guest prefix, host prefix, mode, work dir, anchors). |
| `Filesystem` | `filesystem.rs` | Trait for mountable filesystem backends. Exposes `mount_point`, `origin`, `has_writable_layer`, `resolve_layers`, `to_os_string`, and `prepare`. |
| `IdentityFilesystem` | `filesystem.rs` | Wraps a `Mount::Identity` origin. Host path == guest path. |
| `BindFilesystem` | `filesystem.rs` | Wraps a `Mount::Bind` origin. Maps guest prefix to a different host prefix. |
| `OverlayFilesystem` | `filesystem.rs` | Wraps a `Mount::Overlay` origin. Multi-layer CoW stack using `OverlayLayerKind` natively. |
| `EmptyFilesystem` | `filesystem.rs` | Programmatically constructed; no `Mount` origin. Presents an empty read-only directory. `origin()` returns `None`. |
| `ResolutionResult` | `mod.rs` | Resolved host path, planned mutations, and virtual flags returned by `vfs.resolve()`. |
| `VfsMutation` | `mod.rs` | Planned host filesystem modifications (`CopyUp`, `CreateDir`, `RemoveWhiteout`). |

## Mount vs Filesystem

`Mount` is the **CLI/serialization type**: it is parsed from command-line arguments via `FromStr`, round-tripped via `to_os_string()`, and stored in `MountStack`. It owns host paths and TOCTOU anchors.

`Filesystem` is the **runtime dispatch type**: `Mount::into_filesystem()` converts a `Mount` into a `Box<dyn Filesystem>`, embedding the original `Mount` as `origin`. All concrete implementations delegate their methods to `origin`, so `origin()` always reflects the post-`prepare()` canonical state. `EmptyFilesystem` is the exception — it has no `Mount` origin.

`mount.rs` is intentionally separate from `filesystem.rs` to keep CLI-level concerns (parsing, serialization) apart from runtime-dispatch concerns (path resolution, layer enumeration).

## Critical Invariants

1. **Reverse-Lookup Priority**: Mount stack lookup (`find_mount`) scans the `MountStack` from newest to oldest (`.iter().rev()`). Most recently pushed mounts shadow older ones. Backwards host→guest mapping (`vfs::masking`, bootstrap-only) scans the same way; see `masking.rs` for its "here be dragons" invariants (static mount table, round-trip closure).
2. **Side-Effect Free Resolution**: `vfs.resolve()` computes planned mutations (`VfsMutation`) without modifying disk state. Host state mutations are applied via `vfs.commit(&res.mutations)`.
3. **Symlink Boundary**: Symlinks are followed iteratively (limit: 40 hops). Symlinks must never escape mount roots or break out of virtualized paths (`ELOOP` / `EPERM`).
4. **Symlink Payloads Are Guest-Namespace**: `symlink`/`symlinkat` stores the target payload verbatim (guest path). VFS resolution and `readlink` therefore interpret payloads as guest-namespace strings (relative targets resolve against the link's guest parent; absolute targets are guest paths) — never backwards-resolved from host paths. `vfs::masking` (bootstrap-only backwards mapping: guest cwd, inherited FDs) lives in `masking.rs`, re-exported as `pub(in crate::tracer)` free functions; everywhere else guest paths are tracked forward (`fd_paths` at open/dup/creat, `exe_guest_path` at exec).
5. **Whiteout & Opaque Directory Semantics**: Lower layer deletion creates `.wh.<name>` in upper. Opaque directories (`.wh..wh..opq`) mask all lower layers. Markers are honored at **any depth**, including frozen layers from previous sessions.
6. **Segment Rule (all overlay precedence)**: Each upper captures the contiguous run of read-only layers directly beneath it until the next upper (0+ lowers) and is the CoW (copy-up) target for that segment. Reads shadow top-down across *all* layers — including **non-top uppers** (a file in a live non-top upper is writable in place; the resolve walk checks the top upper's subtree first, then every other layer top→bottom). A read-only layer with no live upper above it is *uncaptured*: writes EROFS. See `doc/Overlay Filesystem.md` for the full layer-combination table.
7. **Access mode = layer kind**: `freeze`/`thaw`/`mode` reclassify `Upper↔Lower` — nothing else changes, so the kind-driven resolve composes with any layer combination. Setting the mode a layer/mount already has is a no-op. Mode flips change no host mtimes: cached resolutions (incl. copy-up plans) go stale — use `VFS::freeze_mount`/`thaw_mount`/`set_mount_mode` (cache-safe) or clear the cache after raw `Filesystem::mode` calls.
8. **TOCTOU Anchor Protection**: Every `AnchoredPath` opens an `O_PATH` file descriptor at `prepare()` time. `validate_anchor()` compares `fstat(anchor_fd)` `(dev, ino)` against current `symlink_metadata(host_path)` to detect host path substitution between registration and use.
9. **`Filesystem::mount_point` is immutable**: A filesystem's mount point is fixed at construction time. Relative-path resolution during `push_mount` uses `Mount::set_mount_point` (internal, `pub(super)`) before `into_filesystem()` is called; the trait exposes no setter.
