use std::{
    collections::HashSet,
    ffi::{OsStr, OsString},
    fmt, fs,
    hash::{Hash, Hasher},
    io,
    ops::Deref,
    os::unix::{ffi::OsStrExt, fs::MetadataExt},
    path::{Path, PathBuf},
    str::FromStr,
    sync::Arc,
};

use tracing::debug;

use super::{VFS, filesystem::Filesystem};

/// Specifies explicit access permissions for a VFS mount or overlay layer.
#[derive(Clone, Copy, Debug, PartialEq, Eq, Hash)]
pub enum AccessMode {
    /// Read-only access; mutations will fail with EROFS or trigger copy-up if
    /// stacked.
    ReadOnly,
    /// Read-write access; mutations are permitted and applied directly to the
    /// layer.
    ReadWrite,
}

impl AccessMode {
    /// Returns true if this mode permits file writes/mutations.
    pub fn is_writable(&self) -> bool {
        matches!(self, Self::ReadWrite)
    }

    /// Returns true if this mode is read-only.
    pub fn is_readonly(&self) -> bool {
        matches!(self, Self::ReadOnly)
    }
}

// An overlay layer's kind *is* its access mode: `Lower` is frozen
// (read-only), `Upper` is live (read-write). `freeze()`/`thaw()` on a layer
// reclassify its kind — no other state changes, so the kind-driven resolve
// (segment rule: each upper captures the contiguous run of lowers beneath it
// until the next upper, 0+) composes with any layer combination.
impl From<AccessMode> for OverlayLayerKind {
    fn from(mode: AccessMode) -> Self {
        match mode {
            AccessMode::ReadOnly => OverlayLayerKind::Lower,
            AccessMode::ReadWrite => OverlayLayerKind::Upper,
        }
    }
}

impl From<OverlayLayerKind> for AccessMode {
    fn from(kind: OverlayLayerKind) -> Self {
        match kind {
            OverlayLayerKind::Lower => AccessMode::ReadOnly,
            OverlayLayerKind::Upper => AccessMode::ReadWrite,
        }
    }
}

/// Specifies the operational type of an overlay layer.
#[derive(Clone, Copy, Debug, PartialEq, Eq, Hash)]
pub enum OverlayLayerKind {
    /// Read-only base layer that cannot receive mutations.
    Lower,
    /// Read-write layer that captures all mutations and copy-ups.
    Upper,
}

impl fmt::Display for OverlayLayerKind {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        match self {
            Self::Lower => write!(f, "lower"),
            Self::Upper => write!(f, "upper"),
        }
    }
}

/// A host filesystem path paired with an optional anchor file descriptor
/// handle. The anchor handle (`O_PATH` or `O_RDONLY | O_DIRECTORY`) prevents
/// TOCTOU attacks where the host directory moves or is swapped between
/// resolution and access.
#[derive(Clone, Debug)]
pub struct AnchoredPath {
    /// Host filesystem path.
    pub path: PathBuf,
    /// Open file handle pointing to `path`.
    pub anchor: Option<Arc<fs::File>>,
}

impl AnchoredPath {
    /// Main contract: takes a host path by value (`PathBuf`/`String` move in;
    /// `&str`/`&Path` are copied via `Into<PathBuf>`). No `_ref` variant is
    /// needed — `Into<PathBuf>` already accepts borrowed string-likes.
    pub fn new(path: impl Into<PathBuf>) -> Self {
        Self {
            path: path.into(),
            anchor: None,
        }
    }

    /// Main contract: takes a host path by value (see [`Self::new`]).
    pub fn with_anchor(path: impl Into<PathBuf>, anchor: Arc<fs::File>) -> Self {
        Self {
            path: path.into(),
            anchor: Some(anchor),
        }
    }

    pub fn open_anchor(&mut self, host_cwd: &Path) -> io::Result<()> {
        if self.anchor.is_some() {
            return Ok(());
        }
        let target = if self.path.is_relative() {
            host_cwd.join(&self.path)
        } else {
            self.path.clone()
        };
        match fs::File::open(&target) {
            Ok(file) => {
                self.anchor = Some(Arc::new(file));
                Ok(())
            }
            Err(e) => {
                debug!(path = ?target, error = %e, "Failed to open anchor file descriptor");
                Err(e)
            }
        }
    }

    pub fn anchor(&self) -> Option<&Arc<fs::File>> {
        self.anchor.as_ref()
    }

    /// Validates that `self.path` still refers to the same host inode/device
    /// pinned in `self.anchor`. Returns `Ok(())` if no anchor is set or if
    /// the current metadata matches `anchor`. Returns an `io::Error`
    /// (`PermissionDenied`) if the host path has been swapped or moved (TOCTOU
    /// violation).
    pub fn validate_anchor(&self) -> io::Result<()> {
        let Some(anchor) = self.anchor.as_ref() else {
            return Ok(());
        };
        let anchor_meta = anchor.metadata()?;
        let current_meta = fs::symlink_metadata(&self.path)?;
        if anchor_meta.dev() == current_meta.dev() && anchor_meta.ino() == current_meta.ino() {
            Ok(())
        } else {
            Err(io::Error::new(
                io::ErrorKind::PermissionDenied,
                format!(
                    "TOCTOU violation: host path {:?} inode changed (expected dev={}, ino={}, got dev={}, ino={})",
                    self.path,
                    anchor_meta.dev(),
                    anchor_meta.ino(),
                    current_meta.dev(),
                    current_meta.ino(),
                ),
            ))
        }
    }
}

impl Deref for AnchoredPath {
    type Target = Path;

    fn deref(&self) -> &Self::Target {
        &self.path
    }
}

impl AsRef<Path> for AnchoredPath {
    fn as_ref(&self) -> &Path {
        &self.path
    }
}

impl From<PathBuf> for AnchoredPath {
    fn from(path: PathBuf) -> Self {
        Self::new(path)
    }
}

impl From<&Path> for AnchoredPath {
    fn from(path: &Path) -> Self {
        Self::new(path)
    }
}

impl From<&str> for AnchoredPath {
    fn from(path: &str) -> Self {
        Self::new(PathBuf::from(path))
    }
}

impl PartialEq for AnchoredPath {
    fn eq(&self, other: &Self) -> bool {
        self.path == other.path
    }
}

impl Eq for AnchoredPath {}

impl Hash for AnchoredPath {
    fn hash<H: Hasher>(&self, state: &mut H) {
        self.path.hash(state);
    }
}

/// An individual layer configuration inside an Overlay mount spec.
///
/// Stores unresolved host paths as parsed from the CLI. Runtime resolution
/// (canonicalization, anchor opening) happens in `OverlayFilesystem`.
#[derive(Clone, Debug, PartialEq, Eq, Hash)]
pub enum OverlayLayer {
    /// A read-only base layer.
    Lower {
        /// Host path where this base layer's files reside.
        path: PathBuf,
    },
    /// A read-write layer capturing mutations.
    Upper {
        /// Host path where mutations and copy-ups are written.
        path: PathBuf,
        /// Host path of the overlay work directory (metadata staging area).
        work: Option<PathBuf>,
    },
}

impl OverlayLayer {
    pub fn path(&self) -> &Path {
        match self {
            OverlayLayer::Lower { path } | OverlayLayer::Upper { path, .. } => path.as_path(),
        }
    }

    pub fn kind(&self) -> OverlayLayerKind {
        match self {
            OverlayLayer::Lower { .. } => OverlayLayerKind::Lower,
            OverlayLayer::Upper { .. } => OverlayLayerKind::Upper,
        }
    }

    pub fn work(&self) -> Option<&Path> {
        match self {
            OverlayLayer::Lower { .. } => None,
            OverlayLayer::Upper { work, .. } => work.as_deref(),
        }
    }
}

/// A filesystem mount spec parsed from the CLI.
///
/// `Mount` is an immutable record of the original mount specification — it
/// stores unresolved (possibly relative) host paths and the unresolved
/// `Option<AccessMode>`. Runtime resolution (canonicalization, anchor opening)
/// is handled by the `Filesystem` implementations in `filesystem.rs`.
#[derive(Clone, Debug, PartialEq, Eq, Hash)]
pub enum Mount {
    /// Transparently exposes a host directory at the identical guest path.
    Identity {
        /// Guest mount point.
        mount_point: PathBuf,
        /// Optional access permissions for this identity mount (`None` =
        /// default `ReadWrite`).
        mode: Option<AccessMode>,
        /// Unresolved host path (may be relative).
        host: PathBuf,
    },
    /// Maps a guest path to a different directory or file on the host.
    Bind {
        /// Guest mount point.
        mount_point: PathBuf,
        /// Unresolved host target path (may be relative).
        host: PathBuf,
        /// Optional access permissions for this bind mount (`None` = default
        /// `ReadWrite`).
        mode: Option<AccessMode>,
    },
    /// Stacks multiple read-only base layers and read-write mutation layers at
    /// a single guest path.
    Overlay {
        /// Guest mount point.
        mount_point: PathBuf,
        /// The stack of overlay layers, ordered from bottom/oldest to
        /// top/newest. Each layer's path is unresolved.
        layers: Vec<OverlayLayer>,
    },
}

impl Mount {
    /// Returns the guest mount point path for this mount configuration.
    pub fn mount_point(&self) -> &Path {
        match self {
            Self::Identity { mount_point, .. }
            | Self::Bind { mount_point, .. }
            | Self::Overlay { mount_point, .. } => mount_point,
        }
    }

    /// Constructs a new `Mount` identical to `self` but with the guest mount
    /// point replaced by `new`.
    ///
    /// For `Identity` mounts, `host.path` is updated in tandem because the
    /// host path and mount point are always the same value.
    ///
    /// Used exclusively by [`VFS::resolve_mount_to_absolute`] during
    /// configuration-time relative mount-point resolution.
    fn with_mount_point(self, new: PathBuf) -> Self {
        match self {
            Mount::Identity { mode, .. } => Mount::Identity {
                mount_point: new.clone(),
                mode,
                host: new,
            },
            Mount::Bind { host, mode, .. } => Mount::Bind {
                mount_point: new,
                host,
                mode,
            },
            Mount::Overlay { layers, .. } => Mount::Overlay {
                mount_point: new,
                layers,
            },
        }
    }
}

// ── Percent-encoding helpers (byte-level) ──────────────────────

fn hex_val(b: u8) -> Option<u8> {
    match b {
        b'0'..=b'9' => Some(b - b'0'),
        b'a'..=b'f' => Some(b - b'a' + 10),
        b'A'..=b'F' => Some(b - b'A' + 10),
        _ => None,
    }
}

fn percent_decode_bytes(input: &[u8]) -> Vec<u8> {
    let mut out = Vec::with_capacity(input.len());
    let mut i = 0;
    while i < input.len() {
        if input[i] == b'%'
            && i + 2 < input.len()
            && let (Some(hi), Some(lo)) = (hex_val(input[i + 1]), hex_val(input[i + 2]))
        {
            out.push((hi << 4) | lo);
            i += 3;
            continue;
        }
        out.push(input[i]);
        i += 1;
    }
    out
}

fn percent_encode_os(input: &OsStr) -> OsString {
    let bytes = input.as_bytes();
    let mut out = Vec::with_capacity(bytes.len());
    for &b in bytes {
        match b {
            b'%' => out.extend_from_slice(b"%25"),
            b':' => out.extend_from_slice(b"%3A"),
            _ => out.push(b),
        }
    }
    OsStr::from_bytes(&out).to_os_string()
}

fn decoded_path(bytes: &[u8]) -> PathBuf {
    PathBuf::from(OsStr::from_bytes(&percent_decode_bytes(bytes)))
}

// ── Parse error ─────────────────────────────────────────────────

/// Error returned when parsing a `Mount` from a string fails.
#[derive(Clone, Debug, PartialEq, Eq)]
pub struct ParseMountError(pub OsString);

impl fmt::Display for ParseMountError {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        write!(f, "invalid mount spec: {}", self.0.to_string_lossy())
    }
}

impl std::error::Error for ParseMountError {}

// ── Overlay parsing helpers ─────────────────────────────────────

/// Represents one reassembled layer segment during overlay parsing.
struct OverlaySegment {
    path: OsString,
    kind: OverlayLayerKind,
    work: Option<OsString>,
}

fn join_bytes(slices: &[&[u8]], sep: u8) -> Vec<u8> {
    let mut out = Vec::new();
    for (i, s) in slices.iter().enumerate() {
        if i > 0 {
            out.push(sep);
        }
        out.extend_from_slice(s);
    }
    out
}

fn rfind_subsequence(haystack: &[u8], needle: &[u8]) -> Option<usize> {
    if needle.is_empty() || haystack.len() < needle.len() {
        return None;
    }
    let end = haystack.len() - needle.len();
    for i in (0..=end).rev() {
        if haystack[i..i + needle.len()] == *needle {
            return Some(i);
        }
    }
    None
}

fn has_overlay_tokens(input: &[u8]) -> bool {
    input
        .windows(3)
        .any(|w| w == b":lo" || w == b":up" || w == b":wk")
}

fn parse_overlay_bytes(input: &[u8], mount_point: PathBuf) -> Result<Mount, ParseMountError> {
    let pieces: Vec<&[u8]> = input.split(|&b| b == b',').collect();
    let mut segments: Vec<OverlaySegment> = Vec::new();
    let mut accum: Vec<&[u8]> = Vec::new();

    for piece in &pieces {
        if piece.ends_with(b":lo") {
            accum.push(piece);
            let full = join_bytes(&accum, b',');
            let path = &full[..full.len() - 3];
            segments.push(OverlaySegment {
                path: OsStr::from_bytes(&percent_decode_bytes(path)).to_os_string(),
                kind: OverlayLayerKind::Lower,
                work: None,
            });
            accum.clear();
        } else if piece.ends_with(b":wk") {
            accum.push(piece);
            let full = join_bytes(&accum, b',');
            let before_wk = &full[..full.len() - 3];
            if let Some(up_pos) = rfind_subsequence(before_wk, b":up:") {
                let path_part = &before_wk[..up_pos];
                let work_part = &before_wk[up_pos + 4..];
                segments.push(OverlaySegment {
                    path: OsStr::from_bytes(&percent_decode_bytes(path_part)).to_os_string(),
                    kind: OverlayLayerKind::Upper,
                    work: Some(OsStr::from_bytes(&percent_decode_bytes(work_part)).to_os_string()),
                });
            } else {
                let full_str = String::from_utf8_lossy(&full);
                return Err(ParseMountError(
                    format!(":wk without preceding :up in overlay segment: {}", full_str).into(),
                ));
            }
            accum.clear();
        } else if piece.ends_with(b":up") {
            accum.push(piece);
            let full = join_bytes(&accum, b',');
            let rest = &full[..full.len() - 3];
            segments.push(OverlaySegment {
                path: OsStr::from_bytes(&percent_decode_bytes(rest)).to_os_string(),
                kind: OverlayLayerKind::Upper,
                work: None,
            });
            accum.clear();
        } else {
            accum.push(piece);
        }
    }

    if !accum.is_empty() {
        let tail = join_bytes(&accum, b',');
        let tail_str = String::from_utf8_lossy(&tail);
        return Err(ParseMountError(
            format!(
                "incomplete overlay layer (missing :lo, :up, or :wk terminal): {}",
                tail_str
            )
            .into(),
        ));
    }

    let layers: Vec<OverlayLayer> = segments
        .into_iter()
        .map(|seg| match seg.kind {
            OverlayLayerKind::Lower => OverlayLayer::Lower {
                path: PathBuf::from(seg.path),
            },
            OverlayLayerKind::Upper => OverlayLayer::Upper {
                path: PathBuf::from(seg.path),
                work: seg.work.map(PathBuf::from),
            },
        })
        .collect();

    Ok(Mount::Overlay {
        mount_point,
        layers,
    })
}

fn classify_and_parse_os(input: &OsStr) -> Result<Mount, ParseMountError> {
    let bytes = input.as_bytes();

    // Check for overlay terminal tokens
    if has_overlay_tokens(bytes) {
        let colon = bytes
            .iter()
            .position(|&b| b == b':')
            .ok_or_else(|| ParseMountError("overlay spec missing mount point".into()))?;
        let mount_point = decoded_path(&bytes[..colon]);
        let rest = &bytes[colon + 1..];
        return parse_overlay_bytes(rest, mount_point);
    }

    // Not an overlay — split on `:` and dispatch
    let parts: Vec<&[u8]> = bytes.split(|&b| b == b':').collect();
    match parts.len() {
        1 => {
            // Identity, default mode (None)
            let path = decoded_path(parts[0]);
            Ok(Mount::Identity {
                mount_point: path.clone(),
                mode: None,
                host: path,
            })
        }
        2 => {
            let first = decoded_path(parts[0]);
            match parts[1] {
                b"ro" => Ok(Mount::Identity {
                    mount_point: first.clone(),
                    mode: Some(AccessMode::ReadOnly),
                    host: first,
                }),
                b"rw" => Ok(Mount::Identity {
                    mount_point: first.clone(),
                    mode: Some(AccessMode::ReadWrite),
                    host: first,
                }),
                other => {
                    // Bind without explicit mode (None)
                    Ok(Mount::Bind {
                        mount_point: first,
                        host: decoded_path(other),
                        mode: None,
                    })
                }
            }
        }
        3 => {
            let first = decoded_path(parts[0]);
            let second = decoded_path(parts[1]);
            match parts[2] {
                b"ro" => Ok(Mount::Bind {
                    mount_point: first,
                    host: second,
                    mode: Some(AccessMode::ReadOnly),
                }),
                b"rw" => Ok(Mount::Bind {
                    mount_point: first,
                    host: second,
                    mode: Some(AccessMode::ReadWrite),
                }),
                other => {
                    let other_str = String::from_utf8_lossy(other);
                    Err(ParseMountError(
                        format!("invalid mode token '{other_str}' — expected 'ro' or 'rw'").into(),
                    ))
                }
            }
        }
        n => {
            let input_str = String::from_utf8_lossy(bytes);
            Err(ParseMountError(
                format!(
                    "too many colon-separated parts ({n}) in mount spec. \
                 If your path contains a literal colon, encode it as %3A. \
                 Input: {input_str}"
                )
                .into(),
            ))
        }
    }
}

impl FromStr for Mount {
    type Err = ParseMountError;

    /// Parses a mount specification string into a `Mount`.
    ///
    /// This implementation guarantees that for all valid inputs,
    /// `s.parse::<Mount>().unwrap().to_string() == s` (round-trip invariant).
    fn from_str(s: &str) -> Result<Self, Self::Err> {
        if s.is_empty() {
            return Err(ParseMountError("empty mount spec".into()));
        }
        classify_and_parse_os(OsStr::new(s))
    }
}

impl TryFrom<&OsStr> for Mount {
    type Error = ParseMountError;

    fn try_from(value: &OsStr) -> Result<Self, Self::Error> {
        if value.as_bytes().is_empty() {
            return Err(ParseMountError("empty mount spec".into()));
        }
        classify_and_parse_os(value)
    }
}

impl Mount {
    /// Format this mount spec as an `OsString`.
    pub fn to_os_string(&self) -> OsString {
        match self {
            Mount::Identity {
                mount_point, mode, ..
            } => {
                let mp = percent_encode_os(mount_point.as_os_str());
                match mode {
                    None => mp,
                    Some(AccessMode::ReadOnly) => {
                        let mut s = mp;
                        s.push(":ro");
                        s
                    }
                    Some(AccessMode::ReadWrite) => {
                        let mut s = mp;
                        s.push(":rw");
                        s
                    }
                }
            }
            Mount::Bind {
                mount_point,
                host,
                mode,
            } => {
                let mut s = percent_encode_os(mount_point.as_os_str());
                s.push(":");
                s.push(percent_encode_os(host.as_os_str()));
                match mode {
                    None => s,
                    Some(AccessMode::ReadOnly) => {
                        s.push(":ro");
                        s
                    }
                    Some(AccessMode::ReadWrite) => {
                        s.push(":rw");
                        s
                    }
                }
            }
            Mount::Overlay {
                mount_point,
                layers,
            } => {
                let mut s = percent_encode_os(mount_point.as_os_str());
                s.push(":");
                for (i, layer) in layers.iter().enumerate() {
                    if i > 0 {
                        s.push(",");
                    }
                    match layer {
                        OverlayLayer::Lower { path } => {
                            s.push(percent_encode_os(path.as_os_str()));
                            s.push(":lo");
                        }
                        OverlayLayer::Upper { path, work } => {
                            s.push(percent_encode_os(path.as_os_str()));
                            s.push(":up");
                            if let Some(wk) = work {
                                s.push(":");
                                s.push(percent_encode_os(wk.as_os_str()));
                                s.push(":wk");
                            }
                        }
                    }
                }
                s
            }
        }
    }
}

impl fmt::Display for Mount {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        let os = self.to_os_string();
        write!(f, "{}", os.to_string_lossy())
    }
}

/// Encapsulates the ordered mount stack and ancestor cache.
///
/// Mounts are stored in insertion order (oldest first). The most recently
/// pushed mount shadows earlier ones at the same guest path — this is the
/// invariant that powers reverse-first-match lookups (Phase 4).
#[derive(Clone, Debug)]
pub struct MountStack {
    pub(crate) filesystems: Vec<Box<dyn Filesystem>>,
    pub(crate) ancestors: HashSet<PathBuf>,
}

impl MountStack {
    pub fn new() -> Self {
        Self {
            filesystems: Vec::new(),
            ancestors: HashSet::new(),
        }
    }

    /// Append a `Filesystem` to the end of the stack and update the ancestor
    /// cache.
    ///
    /// Accepts anything that can be converted into a `Box<dyn Filesystem>`,
    /// including `Mount` (via `Into`) and pre-constructed `Box<dyn Filesystem>`
    /// values.
    ///
    /// The caller is responsible for clearing any external resolution caches
    /// (e.g. `VFS::resolution_cache`) after calling this.
    pub fn push_last(&mut self, fs: impl Into<Box<dyn Filesystem>>) {
        let fs = fs.into();
        let mount_point = fs.mount_point().to_path_buf();
        debug!(?mount_point, "MountStack::push_last");
        self.filesystems.push(fs);
        insert_ancestors(&mut self.ancestors, &mount_point);
    }

    /// Remove the most recently pushed filesystem at `guest_mount_point`.
    ///
    /// Returns the removed `Box<dyn Filesystem>`, or `None` if no mount at
    /// that path exists. Rebuilds the ancestor cache from scratch after
    /// removal.
    ///
    /// The caller is responsible for clearing any external resolution caches.
    pub fn remove_last(&mut self, guest_mount_point: &Path) -> Option<Box<dyn Filesystem>> {
        let pos = self
            .filesystems
            .iter()
            .rposition(|fs| fs.mount_point() == guest_mount_point)?;
        let removed = self.filesystems.remove(pos);
        self.rebuild_ancestors();
        Some(removed)
    }

    /// Rebuild the ancestor cache from all current mount points.
    fn rebuild_ancestors(&mut self) {
        self.ancestors.clear();
        for fs in &self.filesystems {
            insert_ancestors(&mut self.ancestors, fs.mount_point());
        }
    }

    pub fn iter(&self) -> impl Iterator<Item = &Box<dyn Filesystem>> {
        self.filesystems.iter()
    }

    /// Returns the filesystem whose mount point captures `guest_path`
    /// (most recently pushed wins — reverse-lookup priority).
    pub fn get(&self, guest_path: &Path) -> Option<&dyn Filesystem> {
        self.filesystems
            .iter()
            .rfind(|fs| guest_path.starts_with(fs.mount_point()))
            .map(|fs| fs.as_ref() as &dyn Filesystem)
    }

    /// Mutable variant of [`Self::get`] — for live mode changes
    /// (`freeze`/`thaw`/`mode`).
    pub fn get_mut(&mut self, guest_path: &Path) -> Option<&mut dyn Filesystem> {
        self.filesystems
            .iter_mut()
            .rfind(|fs| guest_path.starts_with(fs.mount_point()))
            .map(|fs| fs.as_mut() as &mut dyn Filesystem)
    }

    pub fn len(&self) -> usize {
        self.filesystems.len()
    }

    pub fn is_empty(&self) -> bool {
        self.filesystems.is_empty()
    }
}

impl Default for MountStack {
    fn default() -> Self {
        Self::new()
    }
}

/// Insert all parent directories of `mount_point` into `ancestors`.
fn insert_ancestors(ancestors: &mut HashSet<PathBuf>, mount_point: &Path) {
    let mut ancestor = mount_point.to_path_buf();
    while ancestor.pop() && ancestor != Path::new("/") && !ancestor.as_os_str().is_empty() {
        ancestors.insert(ancestor.clone());
    }
}

impl Mount {
    /// Returns true if any layer in this mount is writable.
    pub fn has_writable_layer(&self) -> bool {
        match self {
            Mount::Identity { mode, .. } | Mount::Bind { mode, .. } => {
                mode.unwrap_or(AccessMode::ReadWrite).is_writable()
            }
            Mount::Overlay { layers, .. } => layers
                .iter()
                .any(|l| matches!(l, OverlayLayer::Upper { .. })),
        }
    }

    /// Try to map a host path back to a guest path through this mount's layers.
    pub fn try_unmap_host_path(&self, host_path: &Path) -> Option<PathBuf> {
        match self {
            Mount::Identity { mount_point, .. } => {
                // Identity: guest == host
                host_path
                    .strip_prefix(mount_point)
                    .ok()
                    .map(|_| host_path.to_path_buf())
            }
            Mount::Bind {
                mount_point, host, ..
            } => host_path
                .strip_prefix(host.as_path())
                .ok()
                .map(|suffix| super::normalize_path(mount_point.join(suffix))),
            Mount::Overlay {
                mount_point,
                layers,
            } => {
                for layer in layers.iter().rev() {
                    if let Ok(suffix) = host_path.strip_prefix(layer.path()) {
                        return Some(super::normalize_path(mount_point.join(suffix)));
                    }
                }
                None
            }
        }
    }
}

impl VFS {
    #[cfg(test)]
    pub fn add_mount(
        &mut self,
        guest_mount_point_path: PathBuf,
        host_mount_target_path: PathBuf,
        mode: AccessMode,
    ) {
        let normalized_guest = super::normalize_path(&guest_mount_point_path);
        let normalized_host = super::normalize_path(&host_mount_target_path);

        // Check for existing mount at this guest path.
        if let Some(pos) = self
            .mount_stack
            .filesystems
            .iter()
            .position(|fs| fs.mount_point() == normalized_guest)
        {
            // Remove the existing filesystem and extract its layers.
            let existing = self.mount_stack.filesystems.remove(pos);
            let mut layers: Vec<OverlayLayer> = match existing.origin() {
                Some(Mount::Identity { host, mode, .. }) => {
                    let ro = mode.unwrap_or(AccessMode::ReadWrite).is_readonly();
                    vec![if ro {
                        OverlayLayer::Lower { path: host.clone() }
                    } else {
                        OverlayLayer::Upper {
                            path: host.clone(),
                            work: None,
                        }
                    }]
                }
                Some(Mount::Bind { host, mode, .. }) => {
                    let ro = mode.unwrap_or(AccessMode::ReadWrite).is_readonly();
                    vec![if ro {
                        OverlayLayer::Lower { path: host.clone() }
                    } else {
                        OverlayLayer::Upper {
                            path: host.clone(),
                            work: None,
                        }
                    }]
                }
                Some(Mount::Overlay { layers, .. }) => layers.clone(),
                None => Vec::new(),
            };

            // Add the new layer.
            layers.push(match mode {
                AccessMode::ReadOnly => OverlayLayer::Lower {
                    path: normalized_host.clone(),
                },
                AccessMode::ReadWrite => OverlayLayer::Upper {
                    path: normalized_host,
                    work: None,
                },
            });

            // Build a new overlay mount and push it as a Filesystem.
            let mount = Mount::Overlay {
                mount_point: normalized_guest,
                layers,
            };
            self.mount_stack.push_last(mount);
        } else {
            // No existing mount — create a fresh one.
            let mount = if normalized_guest == normalized_host {
                Mount::Identity {
                    mount_point: normalized_guest,
                    mode: Some(mode),
                    host: normalized_host,
                }
            } else {
                Mount::Bind {
                    mount_point: normalized_guest,
                    host: normalized_host,
                    mode: Some(mode),
                }
            };
            self.mount_stack.push_last(mount);
        }
    }
    /// Push a `Mount` onto the mount stack.
    ///
    /// Performs host-side setup before adding the mount:
    /// 1. Resolves a relative guest mount point to absolute (if needed).
    /// 2. Converts the `Mount` into a `Box<dyn Filesystem>`.
    /// 3. Prepares the filesystem (resolves relative host paths, creates
    ///    directories, canonicalizes, opens TOCTOU anchors).
    /// 4. Pushes onto the mount stack and updates the ancestor cache.
    ///
    /// Takes ownership of `mount`.
    pub fn push_mount(&mut self, mount: Mount, host_cwd: &Path, mkdir: bool) -> io::Result<()> {
        // 1. Resolve a relative guest mount point to an absolute guest path.
        let mount = self.resolve_mount_to_absolute(mount, host_cwd)?;

        // 2. Convert Mount → Filesystem.
        let mut fs: Box<dyn Filesystem> = mount.into();

        // 3. Prepare (resolve host paths, create dirs, canonicalize, open anchors).
        fs.prepare(host_cwd, mkdir)?;

        // 4. Push and update ancestor cache.
        let mount_point = fs.mount_point().to_path_buf();
        debug!(?mount_point, "Pushing mount");
        self.mount_stack.push_last(fs);

        Ok(())
    }

    /// If `mount`'s guest mount point is relative, resolve it to an absolute
    /// guest path using the current VFS state and `host_cwd`, then return a
    /// new `Mount` with the absolute mount point.
    ///
    /// If the mount point is already absolute, returns `mount` unchanged.
    fn resolve_mount_to_absolute(&self, mount: Mount, host_cwd: &Path) -> io::Result<Mount> {
        if mount.mount_point().is_absolute() {
            return Ok(mount);
        }
        let raw_mp = mount.mount_point().to_path_buf();
        let abs_mp = self.resolve_relative_mount_point(&raw_mp, host_cwd)?;
        Ok(mount.with_mount_point(abs_mp))
    }

    /// Resolve a relative mount point against the guest CWD derived from
    /// `host_cwd` through the existing VFS.
    fn resolve_relative_mount_point(&self, raw: &Path, host_cwd: &Path) -> io::Result<PathBuf> {
        if let Some(guest_cwd) = super::masking::try_mask_host_path(self, host_cwd) {
            Ok(super::normalize_path(guest_cwd.join(raw)))
        } else {
            Ok(super::normalize_path(host_cwd.join(raw)))
        }
    }

    /// Check if a guest path is captured by any mount (i.e. it's a virtualized
    /// path).
    pub fn is_virtualized(&self, guest_path: &Path) -> bool {
        self.find_mount(guest_path).is_some()
    }

    /// Check if a guest path is on a read-only mount or layer (cannot be
    /// written to).
    pub fn is_read_only(&self, guest_path: &Path, cwd: &Path) -> io::Result<bool> {
        let abs_path = super::normalize_path(cwd.join(guest_path));
        let Some(entry) = self.find_mount(&abs_path) else {
            return Ok(false);
        };
        if !entry.has_writable_layer() {
            return Ok(true);
        }
        // Mount has writable layers — resolve the specific path
        // to determine if it shadows a writable layer.
        match self.resolve(
            &abs_path,
            super::Intent::CheckWrite,
            super::Links::Stop,
            cwd,
        ) {
            Ok(_) => Ok(false),
            Err(e) if e.kind() == io::ErrorKind::ReadOnlyFilesystem => Ok(true),
            Err(e) => Err(e),
        }
    }

    /// Check if a guest path IS an active mount point (exact match).
    pub fn is_path_mount_point(&self, guest_path: &Path) -> bool {
        self.find_mount(guest_path)
            .map(|m| m.mount_point() == guest_path)
            .unwrap_or(false)
    }

    /// Checks if a path is an ancestor of any mount point (regardless of
    /// whether the path exists). This is used to block operations like
    /// rmdir/rename on mount ancestors, matching Linux EBUSY semantics.
    ///
    /// Note: Root ("/") is handled specially - it returns true explicitly
    /// rather than being stored in the mount_ancestors set, since we don't
    /// add root to avoid polluting the cache.
    pub fn is_ancestor_of_mount(&self, guest_path: &Path) -> bool {
        // Root "/" is only a virtual ancestor if there are actual mounts defined.
        // For transparent passthrough (no mounts), "/" should pass through to host.
        if guest_path == Path::new("/") {
            return !self.mount_stack.filesystems.is_empty();
        }

        // A path is only a proper ancestor of a mount if it's strictly shorter
        // than the mount point. For example, /home is an ancestor of /home/user,
        // but /home/user is NOT an ancestor of /home/user (it's the mount point
        // itself).
        if self.mount_stack.ancestors.contains(guest_path) {
            return true;
        }

        for fs in &self.mount_stack.filesystems {
            let mp = fs.mount_point();
            if mp.starts_with(guest_path)
                && mp.components().count() > guest_path.components().count()
            {
                return true;
            }
        }
        false
    }

    #[tracing::instrument(level = tracing::Level::TRACE, skip(self))]
    pub fn find_mount(&self, guest_path: &Path) -> Option<&dyn Filesystem> {
        self.mount_stack.get(guest_path)
    }

    /// Mutable variant of [`Self::find_mount`] — for live mode changes
    /// (`freeze`/`thaw`/`mode`).
    pub fn find_mount_mut(&mut self, guest_path: &Path) -> Option<&mut dyn Filesystem> {
        self.mount_stack.get_mut(guest_path)
    }

    /// Set the access mode of the mount capturing `guest_path` — and only
    /// that. Invalidates the resolution cache: a mode flip changes no host
    /// mtimes, so cached resolutions (including copy-up plans) would stay
    /// valid by fingerprint but stale in semantics — a stale copy-up could
    /// commit *into a frozen layer*. The invalidation is epoch-based
    /// (`ResolutionCache::clear` bumps an atomic epoch), so it is race-free
    /// even against an in-flight resolution: its insert carries the
    /// pre-bump epoch and is dropped or never served. When the VFS becomes
    /// shared, the flip + epoch bump must sit in one critical section (the
    /// per-guest `Mutex`, phase M2 of plan/TOKIO_MULTITHREADED_HYPERVISOR.md).
    pub fn set_mount_mode(&mut self, guest_path: &Path, mode: AccessMode) -> io::Result<()> {
        let Some(fs) = self.find_mount_mut(guest_path) else {
            return Err(io::Error::new(
                io::ErrorKind::NotFound,
                format!("no mount captures {}", guest_path.display()),
            ));
        };
        // Setting the same mode is a no-op — in particular it must NOT
        // invalidate the resolution cache (nothing changed).
        if fs.mode() == mode {
            return Ok(());
        }
        fs.set_mode(mode);
        self.clear_cache();
        Ok(())
    }

    /// Freeze the mount capturing `guest_path`: seal it against mutations
    /// (ReadOnly). Cache-safe wrapper over `Filesystem::freeze`.
    pub fn freeze_mount(&mut self, guest_path: &Path) -> io::Result<()> {
        self.set_mount_mode(guest_path, AccessMode::ReadOnly)
    }

    /// Thaw the mount capturing `guest_path`: re-open it for mutations
    /// (ReadWrite). Cache-safe wrapper over `Filesystem::thaw`.
    pub fn thaw_mount(&mut self, guest_path: &Path) -> io::Result<()> {
        self.set_mount_mode(guest_path, AccessMode::ReadWrite)
    }

    /// Checks if there's a writable mount point at or below the given guest
    /// path. This is used to determine if writes to virtual ancestors
    /// should be allowed.
    pub fn has_writable_mount_below(&self, guest_path: &Path) -> bool {
        for fs in &self.mount_stack.filesystems {
            if fs.has_writable_layer() {
                let mp = fs.mount_point();
                if mp.starts_with(guest_path) || guest_path == Path::new("/") {
                    return true;
                }
            }
        }
        false
    }

    /// Strips a suffix path from a host path by removing the same number of
    /// Normal components from the end. Counts only Normal components (not
    /// RootDir), so both absolute and relative suffixes work correctly.
    /// Example: strip_suffix_path("/host/upper/b", "b") = "/host/upper"
    pub(crate) fn strip_suffix_path(host_path: &Path, suffix: &Path) -> PathBuf {
        use std::path::Component;
        let suffix_components = suffix
            .components()
            .filter(|c| matches!(c, Component::Normal(_)))
            .count();
        let mut result = host_path.to_path_buf();
        for _ in 0..suffix_components {
            result = result.parent().unwrap_or(&result).to_path_buf();
        }
        result
    }
}
