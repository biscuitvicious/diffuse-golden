use std::{cell::RefCell, num::NonZeroUsize, os::unix::fs::MetadataExt, path::PathBuf};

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

/// LRU cache for path resolution results with modtime validation.
#[derive(Debug)]
pub(super) struct ResolutionCache {
    cache: RefCell<LruCache<CacheKey, ResolutionFingerprint>>,
    results: RefCell<LruCache<CacheKey, ResolutionResult>>,
}

impl Clone for ResolutionCache {
    fn clone(&self) -> Self {
        Self {
            cache: RefCell::new(LruCache::new(NonZeroUsize::new(DEFAULT_CAPACITY).unwrap())),
            results: RefCell::new(LruCache::new(NonZeroUsize::new(DEFAULT_CAPACITY).unwrap())),
        }
    }
}

impl ResolutionCache {
    pub fn new() -> Self {
        Self {
            cache: RefCell::new(LruCache::new(NonZeroUsize::new(DEFAULT_CAPACITY).unwrap())),
            results: RefCell::new(LruCache::new(NonZeroUsize::new(DEFAULT_CAPACITY).unwrap())),
        }
    }

    pub fn lookup(&self, key: &CacheKey) -> Option<ResolutionResult> {
        let fingerprint = self.cache.borrow().peek(key)?.clone();
        if fingerprint.is_valid() {
            return self.results.borrow_mut().get(key).cloned();
        }
        self.cache.borrow_mut().pop(key);
        self.results.borrow_mut().pop(key);
        None
    }

    pub fn insert(
        &self,
        key: CacheKey,
        result: ResolutionResult,
        fingerprint: ResolutionFingerprint,
    ) {
        self.cache.borrow_mut().put(key.clone(), fingerprint);
        self.results.borrow_mut().put(key, result);
    }

    pub fn clear(&self) {
        self.cache.borrow_mut().clear();
        self.results.borrow_mut().clear();
    }
}
