use std::{
    cell::RefCell,
    num::NonZeroUsize,
    os::unix::fs::MetadataExt,
    path::PathBuf,
    sync::atomic::{AtomicU64, Ordering},
};

use lru::LruCache;

use super::{Intent, Links, ResolutionResult};

// ── Cache Key
// ─────────────────────────────────────────────────────────────────

/// Cache key: uniquely identifies a resolution request.
/// The combination of guest path, operation mode, and symlink policy
/// determines the resolved host path.
#[derive(Debug, Clone, PartialEq, Eq, Hash)]
pub(super) struct CacheKey {
    pub guest_path: PathBuf,
    pub op: Intent,
    pub symlinks: Links,
}

// ── Resolution Fingerprint ───────────────────────────────────────────────────

/// Records filesystem metadata observed during path resolution.
/// On cache lookup, each recorded path is re-stat'd. If any mtime
/// differs (or the path no longer exists), the cache entry is invalidated.
#[derive(Debug, Clone)]
pub(super) struct ResolutionFingerprint {
    /// (host_path, (mtime_sec, mtime_nsec)) for each path stat'd during
    /// resolution.
    entries: Vec<(PathBuf, (i64, i64))>,
}

impl Default for ResolutionFingerprint {
    fn default() -> Self {
        Self::new()
    }
}

impl ResolutionFingerprint {
    pub fn new() -> Self {
        Self {
            entries: Vec::with_capacity(8),
        }
    }

    /// Record the mtime of a host path that was stat'd during resolution.
    /// If the path doesn't exist, still record it (existence is part of the
    /// fingerprint).
    pub fn record(&mut self, path: &PathBuf) {
        match std::fs::symlink_metadata(path) {
            Ok(meta) => self
                .entries
                .push((path.clone(), (meta.mtime(), meta.mtime_nsec()))),
            Err(_) => {
                self.entries.push((path.clone(), (0, 0)));
            }
        }
    }

    /// Record the mtime of a path using already-obtained metadata.
    /// Avoids a redundant symlink_metadata syscall.
    pub fn record_with_meta(&mut self, path: &std::path::Path, meta: &std::fs::Metadata) {
        self.entries
            .push((path.to_path_buf(), (meta.mtime(), meta.mtime_nsec())));
    }

    /// Validate that all recorded mtimes still match the filesystem.
    /// Returns true if the fingerprint is still valid (cache hit).
    fn is_valid(&self) -> bool {
        self.entries.iter().all(
            |(path, (cached_sec, cached_nsec))| match std::fs::symlink_metadata(path) {
                Ok(meta) => meta.mtime() == *cached_sec && meta.mtime_nsec() == *cached_nsec,
                Err(_) => *cached_sec == 0 && *cached_nsec == 0,
            },
        )
    }
}

// ── Resolution Cache ────────────────────────────────────────────────────────

const DEFAULT_CAPACITY: usize = 2048;

/// LRU cache for path resolution results with modtime validation and
/// **epoch-based invalidation**.
///
/// Every entry is tagged with the epoch snapshot taken when its resolution
/// *started* (`VFS::resolve` reads the epoch before lookup). A mode flip /
/// mount mutation bumps the epoch atomically:
///
/// - `lookup` rejects any entry whose tag differs from the caller's snapshot
///   — a result computed under a pre-flip mount state is never served.
/// - `insert` drops any entry whose tag is stale *at insert time* — a
///   resolution that started before a flip but finishes its (possibly
///   copy-up) computation after the bump cannot re-populate the cache with a
///   pre-flip result (the in-flight-insert race). The epoch read at resolve
///   start is the coherence anchor: an insert under an old epoch means the
///   computation spanned a flip, so the result is discarded.
///
/// The epoch is a single `AtomicU64` — when the VFS becomes shared
/// (multi-threaded multi-guest, plan/TOKIO_MULTITHREADED_HYPERVISOR.md) the
/// bump stays a single atomic store; the `set_mode` + bump pair must then sit
/// in one critical section (the per-guest `Mutex` from phase M2).
#[derive(Debug)]
pub(super) struct ResolutionCache {
    cache: RefCell<LruCache<CacheKey, ResolutionFingerprint>>,
    results: RefCell<LruCache<CacheKey, (u64, ResolutionResult)>>,
    epoch: AtomicU64,
}

impl Clone for ResolutionCache {
    fn clone(&self) -> Self {
        Self {
            cache: RefCell::new(LruCache::new(NonZeroUsize::new(DEFAULT_CAPACITY).unwrap())),
            results: RefCell::new(LruCache::new(NonZeroUsize::new(DEFAULT_CAPACITY).unwrap())),
            epoch: AtomicU64::new(self.epoch.load(Ordering::Relaxed)),
        }
    }
}

impl ResolutionCache {
    pub fn new() -> Self {
        Self {
            cache: RefCell::new(LruCache::new(NonZeroUsize::new(DEFAULT_CAPACITY).unwrap())),
            results: RefCell::new(LruCache::new(NonZeroUsize::new(DEFAULT_CAPACITY).unwrap())),
            epoch: AtomicU64::new(0),
        }
    }

    /// Current epoch. A resolution must snapshot this *before* its first
    /// lookup and pass it to both `lookup` and `insert`.
    pub fn epoch(&self) -> u64 {
        self.epoch.load(Ordering::Relaxed)
    }

    pub fn lookup(&self, key: &CacheKey, epoch: u64) -> Option<ResolutionResult> {
        let fingerprint = self.cache.borrow().peek(key)?.clone();
        if !fingerprint.is_valid() {
            self.cache.borrow_mut().pop(key);
            self.results.borrow_mut().pop(key);
            return None;
        }
        let (entry_epoch, result) = self.results.borrow_mut().get(key)?.clone();
        if entry_epoch != epoch {
            // Computed under an older mount state: the epoch bump (mode flip,
            // mount mutation) invalidated it.
            self.cache.borrow_mut().pop(key);
            self.results.borrow_mut().pop(key);
            return None;
        }
        Some(result)
    }

    pub fn insert(
        &self,
        key: CacheKey,
        result: ResolutionResult,
        fingerprint: ResolutionFingerprint,
        epoch: u64,
    ) {
        // The epoch read at resolve start is the coherence anchor. If it is
        // already stale, the computation spanned a mode flip / mount change —
        // discard the result rather than cache a mixed-state entry.
        if self.epoch.load(Ordering::Relaxed) != epoch {
            return;
        }
        self.cache.borrow_mut().put(key.clone(), fingerprint);
        self.results.borrow_mut().put(key, (epoch, result));
    }

    /// Invalidate every cached entry. Epoch-based: a single atomic bump makes
    /// all entries computed under an older epoch stale at lookup — race-free
    /// even against an in-flight resolution inserting after this call (the
    /// insert carries the pre-bump epoch and is dropped or never served).
    /// The physical clear additionally bounds memory.
    pub fn clear(&self) {
        self.epoch.fetch_add(1, Ordering::Relaxed);
        self.cache.borrow_mut().clear();
        self.results.borrow_mut().clear();
    }
}
