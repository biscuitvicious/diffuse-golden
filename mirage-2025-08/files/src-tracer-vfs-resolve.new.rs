use std::{
    collections::HashMap,
    ffi::{OsStr, OsString},
    fs, io,
    path::{Path, PathBuf},
    sync::{
        LazyLock,
        atomic::{AtomicU64, Ordering},
    },
};

/// A temporary empty directory used as backing for mounts with no layers.
/// The directory is created once and persists for the lifetime of the process
/// (cleaned up by the OS on reboot). This lets empty overlays behave as a
/// valid, empty, unwritable filesystem at the mount point.
pub(super) static EMPTY_MOUNT_DIR: LazyLock<PathBuf> = LazyLock::new(|| {
    let dir = std::env::temp_dir().join(format!(
        "mirage-empty-{}-{}",
        std::process::id(),
        std::time::SystemTime::now()
            .duration_since(std::time::UNIX_EPOCH)
            .map(|d| d.as_nanos())
            .unwrap_or(0)
    ));
    fs::create_dir_all(&dir).expect("failed to create empty mount temp dir");
    dir
});

use tracing::{Level, instrument, trace, warn};

use super::{
    Intent, Links, ResolutionResult, VFS, WH_WH_OPQ,
    cache::{CacheKey, ResolutionFingerprint},
};

/// Bundles mutable state threaded through the recursive resolution loop.
/// Keeps function signatures manageable while allowing the resolver to
/// track symlink depth, total depth, and the fingerprint for caching.
///
/// Shared with `Filesystem::resolve` implementations (notably
/// `OverlayFilesystem`) that need to accumulate mutations and track
/// virtual-upper state across the recursive component loop. The type itself
/// is `pub` (matching `Filesystem::resolve`'s trait-level visibility), but
/// its fields stay `pub(super)` — only VFS-internal code constructs or reads
/// them directly.
#[derive(Default, Clone)]
pub struct ResolveContext {
    pub(super) symlink_count: usize,
    pub(super) total_depth_count: usize,
    pub(super) fingerprint: ResolutionFingerprint,
    /// Tracks directories that we have planned to create in the upper layer
    /// but haven't physically created yet. Key is the host path.
    /// Boolean value indicates if it's an opaque directory.
    pub(super) virtual_upper: HashMap<PathBuf, bool>,
    /// Accumulated plan of mutations required to prepare the filesystem.
    pub(super) mutations: Vec<super::VfsMutation>,
}

static STAGING_COUNTER: AtomicU64 = AtomicU64::new(0);

pub(super) fn next_staging_id() -> u64 {
    STAGING_COUNTER.fetch_add(1, Ordering::Relaxed)
}

/// Checks if a path exists in the upper layer, either physically or planned.
///
/// Free function (not a `VFS` method) — depends only on `ctx` and the host
/// filesystem, so it's shared between `VFS::resolve_prefix` and
/// `Filesystem::resolve` implementations (notably `OverlayFilesystem`).
pub(super) fn is_in_upper(host_path: &Path, ctx: &ResolveContext) -> bool {
    ctx.virtual_upper.contains_key(host_path) || host_path.symlink_metadata().is_ok()
}

/// Checks if a path is an opaque directory in the upper layer, either
/// physically or planned.
pub(super) fn is_opaque_in_upper(host_path: &Path, ctx: &ResolveContext) -> bool {
    if let Some(&opaque) = ctx.virtual_upper.get(host_path) {
        opaque
    } else if let Ok(meta) = host_path.symlink_metadata() {
        meta.is_dir() && host_path.join(WH_WH_OPQ).exists()
    } else {
        false
    }
}

impl VFS {
    fn generate_staging_name(prefix: &str, name: &OsStr, pid: &str) -> OsString {
        let mut staging = OsString::from(prefix);
        staging.push(name);
        staging.push(".");
        staging.push(pid);
        staging
    }

    pub(super) fn atomic_install(staging_path: &Path, target_path: &Path) -> io::Result<()> {
        if let Err(e) = fs::rename(staging_path, target_path) {
            if e.raw_os_error() == Some(libc::EXDEV) {
                // EXDEV: Fallback to copy-and-delete for files
                if staging_path.is_dir() {
                    return Err(e);
                }
                let copy_result = fs::copy(staging_path, target_path);
                if let Err(e) = fs::remove_file(staging_path) {
                    warn!("Cleanup failed: {}", e);
                }
                copy_result?;
            } else {
                // Check if target exists now (race condition)
                if !target_path.exists() {
                    return Err(e);
                }
                // Cleanup
                if staging_path.is_dir() {
                    if let Err(e) = fs::remove_dir_all(staging_path) {
                        warn!("Cleanup failed: {}", e);
                    }
                } else if let Err(e) = fs::remove_file(staging_path) {
                    warn!("Cleanup failed: {}", e);
                }
            }
        }
        Ok(())
    }

    pub(super) fn atomic_create_in_upper<F>(
        upper_dir: &Path,
        name: &OsStr,
        pid_str: &str,
        create_fn: F,
    ) -> io::Result<PathBuf>
    where
        F: FnOnce(&Path) -> io::Result<()>,
    {
        let target_path = upper_dir.join(name);
        let staging_name = Self::generate_staging_name(".mirage_staging.", name, pid_str);
        let staging_path = upper_dir.join(staging_name);

        create_fn(&staging_path)?;
        if let Err(e) = Self::atomic_install(&staging_path, &target_path) {
            if let Err(e) = fs::remove_file(&staging_path) {
                warn!("Cleanup failed: {}", e);
            }
            return Err(e);
        }
        Ok(target_path)
    }

    /// Resolves the path component-by-component to strictly enforce jail
    /// boundaries. This prevents "wormhole" attacks where a symlink in the
    /// middle of a path points outside the jail. Resolves a guest path to a
    /// host path, handling layering, copy-up, and whiteouts.
    ///
    /// This function is side-effect free; it does not perform filesystem
    /// mutations (like CoW or whiteout creation). Instead, it returns any
    /// required mutations in the `ResolutionResult.mutations` vector, which
    /// must be committed via `VFS::commit` before the host operation is
    /// performed.
    #[instrument(level = Level::DEBUG, skip(self))]
    pub fn resolve(
        &self,
        guest_path: &Path,
        op: Intent,
        symlinks: Links,
        cwd: &Path,
    ) -> io::Result<ResolutionResult> {
        let start = std::time::Instant::now();

        let normalized = super::normalize_path(cwd.join(guest_path));

        let key = CacheKey {
            guest_path: normalized.clone(),
            op,
            symlinks,
        };

        // Snapshot the epoch before the first lookup: the result is only
        // valid while the mount state is unchanged. `insert` re-checks it —
        // a result computed across a mode flip / mount mutation is dropped.
        let epoch = self.resolution_cache.epoch();
        let result = if let Some(result) = self.resolution_cache.lookup(&key, epoch) {
            trace!(path = %normalized.display(), "Cache HIT");
            self.stats.borrow_mut().vfs.record_cache_hit();
            Ok(result)
        } else {
            let mut ctx = ResolveContext::default();
            let result = self.resolve_impl(&normalized, op, symlinks, &mut ctx);

            if let Ok(mut res) = result {
                self.stats.borrow_mut().vfs.record_cache_miss();
                // Move accumulated mutations from context to the final result
                res.mutations = ctx.mutations.clone();

                self.resolution_cache
                    .insert(key, res.clone(), ctx.fingerprint, epoch);
                trace!(path = %normalized.display(), "Cache MISS");
                Ok(res)
            } else {
                result
            }
        };

        self.stats.borrow_mut().vfs.resolve.record(result, start)
    }

    fn resolve_impl(
        &self,
        guest_path: &Path,
        op: Intent,
        symlinks: Links,
        ctx: &mut ResolveContext,
    ) -> io::Result<ResolutionResult> {
        let span = tracing::debug_span!("resolve", path = %guest_path.display(), op = ?op, symlinks = ?symlinks);
        let _enter = span.enter();

        if guest_path.as_os_str().len() + 1 > 4096 {
            return Err(io::Error::from_raw_os_error(libc::ENAMETOOLONG));
        }

        let current_guest = guest_path.to_path_buf();

        const MAX_SYMLINKS: usize = 40;
        const MAX_DEPTH: usize = 255;

        // We resolve the path component by component to handle intermediate symlinks
        // correctly. This is the only way to prevent "wormhole" escapes where
        // an intermediate component is a symlink pointing outside the jail.
        let mut resolved_guest = PathBuf::from("/");
        let components: Vec<_> = current_guest
            .components()
            .filter(|c| matches!(c, std::path::Component::Normal(_)))
            .collect();

        for (i, comp) in components.iter().enumerate() {
            ctx.total_depth_count += 1;
            if ctx.total_depth_count > MAX_DEPTH {
                return Err(io::Error::from_raw_os_error(libc::ELOOP));
            }

            let is_last = i == components.len() - 1;
            resolved_guest.push(comp);

            trace!(?resolved_guest, ?comp, "Resolving component");
            // Resolve the current prefix
            // Strategy: Use Read first to avoid side effects (copy-up) on symlinks if we
            // are following them. If it turns out to be a non-symlink (or
            // doesn't exist) and we needed Write, we re-resolve.
            let first_op = if is_last && symlinks == Links::Stop {
                op
            } else {
                Intent::Read
            };

            let mut res = self.resolve_prefix(&resolved_guest, guest_path, first_op, ctx);

            // If we used Read but needed Write/Delete/etc, check if we need to upgrade.
            let mut cached_file_type: Option<fs::FileType> =
                res.as_ref().ok().and_then(|r| r.file_type);
            if is_last && symlinks == Links::Follow && op != Intent::Read {
                let needs_upgrade = match &res {
                    Ok(r) => match cached_file_type {
                        Some(ft) => !ft.is_symlink(),
                        None => match fs::symlink_metadata(&r.host_path) {
                            Ok(meta) => {
                                cached_file_type = Some(meta.file_type());
                                !meta.file_type().is_symlink()
                            }
                            Err(_) => true,
                        },
                    },
                    Err(e) if e.kind() == io::ErrorKind::NotFound => true,
                    _ => false,
                };

                if needs_upgrade {
                    cached_file_type = None;
                    res = self.resolve_prefix(&resolved_guest, guest_path, op, ctx);
                }
            }

            let res = res?;
            trace!(?res, "Component resolved");

            let file_type = cached_file_type.or(res.file_type).or_else(|| {
                fs::symlink_metadata(&res.host_path)
                    .ok()
                    .map(|m| m.file_type())
            });

            if res.is_virtual || res.host_path.as_os_str().is_empty() || file_type.is_none() {
                if is_last {
                    return Ok(res);
                }
                continue;
            }
            ctx.fingerprint.record(&res.host_path);

            let file_type = file_type.unwrap();
            if file_type.is_symlink() {
                ctx.symlink_count += 1;
                if ctx.symlink_count > MAX_SYMLINKS {
                    return Err(io::Error::from_raw_os_error(libc::ELOOP));
                }

                // If we are at the last component and Symlinks::Leave is requested, we are
                // done.
                if is_last && symlinks == Links::Stop {
                    return Ok(res);
                }

                // Read the link target. If it's a planned CopyUp, read from the source.
                let target = if let Some(super::VfsMutation::CopyUp { from, .. }) = ctx.mutations.iter().rev().find(|m| {
                    matches!(m, super::VfsMutation::CopyUp { to, .. } if to == &res.host_path)
                }) {
                    fs::read_link(from)?
                } else {
                    fs::read_link(&res.host_path)?
                };

                // Symlink payloads are guest-namespace strings: symlink/symlinkat
                // passes the payload verbatim, and layers provisioned for mounting
                // contain guest-relative paths. Construct the new guest path
                // directly — no host round-trip, no backwards resolution.
                let mut new_path = if target.is_absolute() {
                    super::normalize_path(&target)
                } else {
                    let parent = resolved_guest.parent().unwrap_or(Path::new("/"));
                    super::normalize_path(parent.join(&target))
                };

                // Append remaining components
                for next_comp in &components[i + 1..] {
                    new_path.push(next_comp);
                }

                // Tail call optimization: restart the whole resolve with the new path.
                // We keep the same ctx to accumulate mutations and track depth/symlink counts
                // globally.
                return self.resolve_impl(&new_path, op, symlinks, ctx);
            } else {
                // Not a symlink, proceed to next component
                if is_last {
                    return Ok(res);
                }
            }
        }

        // Final resolution of the fully expanded path
        self.resolve_prefix(&resolved_guest, guest_path, op, ctx)
    }

    /// Internal helper to resolve a path prefix without symlink following
    fn resolve_prefix(
        &self,
        guest_path: &Path,
        original_path: &Path,
        op: Intent,
        ctx: &mut ResolveContext,
    ) -> io::Result<ResolutionResult> {
        if let Some(entry) = self.find_mount(guest_path) {
            let prefix = entry.mount_point();
            let sub_path = guest_path.strip_prefix(prefix).unwrap();
            entry.resolve(self, guest_path, prefix, sub_path, original_path, op, ctx)
        } else if self.is_ancestor_of_mount(guest_path) {
            if op == Intent::Read {
                let host_path = guest_path.to_path_buf();
                if host_path.is_dir() {
                    return Ok(ResolutionResult {
                        mutations: Vec::new(),
                        guest_path: original_path.to_path_buf(),
                        host_path,
                        suppress_syscall: false,
                        is_virtual: false,
                        is_mount_transformed: true,
                        file_type: None,
                    });
                }
                return Ok(ResolutionResult {
                    mutations: Vec::new(),
                    guest_path: original_path.to_path_buf(),
                    host_path,
                    suppress_syscall: true,
                    is_virtual: true,
                    is_mount_transformed: true,
                    file_type: None,
                });
            }

            // For writes, "mkdir on demand": create ancestor directories in the host
            if self.has_writable_mount_below(guest_path) {
                // Find the most recently pushed writable mount below this ancestor
                let best = self.mount_stack.filesystems.iter().rev().find_map(|m| {
                    let mp = m.mount_point();
                    if mp.starts_with(guest_path) && mp != guest_path {
                        let mount_relative = mp.strip_prefix(guest_path).unwrap();
                        let host_root = m.writable_host_for(Path::new(""))?;
                        let host_ancestor = Self::strip_suffix_path(&host_root, mount_relative);
                        let target_relative = original_path
                            .strip_prefix(guest_path)
                            .unwrap_or(std::path::Path::new(""));
                        Some(host_ancestor.join(target_relative))
                    } else {
                        None
                    }
                });

                if let Some(host_path) = best {
                    // Plan directory creation instead of doing it immediately
                    if !is_in_upper(&host_path, ctx) {
                        ctx.mutations.push(super::VfsMutation::CreateDir {
                            path: host_path.clone(),
                            is_opaque: false,
                        });
                        ctx.virtual_upper.insert(host_path.clone(), false);
                    }

                    return Ok(ResolutionResult {
                        mutations: Vec::new(), // Mutations are in ctx
                        guest_path: original_path.to_path_buf(),
                        host_path,
                        suppress_syscall: false,
                        is_virtual: true,
                        is_mount_transformed: true,
                        file_type: None,
                    });
                }
            }

            // Read-only virtual ancestor - deny write
            Err(io::Error::from_raw_os_error(libc::EROFS))
        } else {
            // Transparent fallback
            Ok(ResolutionResult {
                mutations: Vec::new(),
                guest_path: original_path.to_path_buf(),
                host_path: guest_path.to_path_buf(),
                suppress_syscall: false,
                is_virtual: false,
                is_mount_transformed: false,
                file_type: None,
            })
        }
    }
}
