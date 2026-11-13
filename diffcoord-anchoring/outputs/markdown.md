### Diff Summary

**38 files changed**: **-1666** deletions, **+3153** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `crates/diffuse-core/src/git.rs` | `19kB` | -2 | +2 |
| `crates/diffuse-core/src/lib.rs` | `1kB` | -1 | +1 |
| `crates/diffuse-core/src/notes.rs` | `33kB ➞ 42kB` | -249 | +486 |
| `crates/diffuse-core/src/pipeline.rs` | `54kB ➞ 55kB` | -14 | +16 |
| `crates/diffuse-core/src/wire.rs` | `58kB ➞ 59kB` | -10 | +16 |
| `crates/diffuse-parse/src/lib.rs` | `37kB` | -3 | +3 |
| `crates/diffuse-render/src/diff.rs` | `20kB ➞ 21kB` | -134 | +161 |
| `crates/diffuse-render/src/markdown.rs` | `17kB` | -31 | +38 |
| `crates/diffuse-render/src/notes.rs` | `9kB` | -102 | +89 |
| `crates/diffuse-tui/src/app.rs` | `17kB` | -4 | +5 |
| `crates/diffuse-tui/src/command.rs` | `1.8kB` | -1 | +1 |
| `crates/diffuse-tui/src/event.rs` | `14kB` | -1 | +1 |
| `crates/diffuse-tui/src/lib.rs` | `17kB` | -1 | +1 |
| `crates/diffuse-tui/src/types.rs` | `4.6kB ➞ 5kB` | -4 | +30 |
| `crates/diffuse-tui/tests/app_integration.rs` | `25kB` | -4 | +8 |
| `crates/diffuse/src/lib.rs` | `4.5kB` | -3 | +3 |
| `crates/diffuse/src/main.rs` | `71kB ➞ 69kB` | -118 | +45 |
| `crates/diffuse/src/main_tests.rs` | `26kB ➞ 28kB` | -16 | +70 |
| `crates/diffuse/src/notes_cli.rs` | `24kB ➞ 34kB` | -188 | +473 |
| `crates/diffuse/src/tests.rs` | `1.7kB` | -1 | +0 |
| `crates/diffuse/tests/cli.rs` | `54kB ➞ 56kB` | -48 | +130 |
| `crates/diffuse-core/src/git/tests.rs` | `15kB` | -2 | +2 |
| `crates/diffuse-core/src/notes/tests.rs` | `34kB ➞ 43kB` | -215 | +490 |
| `crates/diffuse-core/src/pipeline/tests.rs` | `88kB` | -108 | +140 |
| `crates/diffuse-core/src/repo/tests.rs` | `10kB` | -1 | +1 |
| `crates/diffuse-render/src/diff/tests.rs` | `26kB ➞ 29kB` | -14 | +73 |
| `crates/diffuse-render/src/markdown/tests.rs` | `41kB ➞ 43kB` | -43 | +114 |
| `crates/diffuse-tui/src/app/dispatch.rs` | `24kB ➞ 25kB` | -6 | +7 |
| `crates/diffuse-tui/src/app/notes.rs` | `32kB ➞ 34kB` | -150 | +163 |
| `crates/diffuse-tui/src/app/render.rs` | `54kB` | -16 | +12 |
| `crates/diffuse-tui/src/app/selection.rs` | `3.7kB` | -9 | +12 |
| `crates/diffuse-tui/src/app/tests.rs` | `176kB` | -12 | +27 |
| `crates/diffuse-tui/src/event/tests.rs` | `30kB` | -8 | +17 |
| `crates/diffuse-tui/src/view/modals.rs` | `32kB` | -1 | +1 |
| `crates/diffuse-tui/src/app/navigation/tests.rs` | `46kB ➞ 47kB` | -2 | +2 |
| `crates/diffuse-tui/src/app/notes/tests.rs` | `55kB ➞ 65kB` | -124 | +413 |
| `crates/diffuse-tui/src/app/selection/tests.rs` | `4.3kB ➞ 6kB` | -9 | +89 |
| `crates/diffuse-tui/src/view/header/tests.rs` | `49kB` | -11 | +11 |

<details open>
<summary><b>crates/diffuse-core/src/git.rs</b> <code>(19kB: -2 +2)</code></summary>

```diff
@@ -215,9 +215,9 @@
                     continue;
                 }
                 let has_anchor = file_notes
                     .iter()
-                    .any(|n| crate::notes::note_anchors_in_file(n, &file_lines));
+                    .any(|n| crate::notes::note_anchors_in_context_lines(n, &file_lines));
 
                 if !has_anchor {
                     // No anchoring notes: show the file header and any
                     // unanchored notes, but do not load the file contents as

@@ -367,9 +367,9 @@
                     continue;
                 }
                 let has_anchor = file_notes
                     .iter()
-                    .any(|n| crate::notes::note_anchors_in_file(n, &file_lines));
+                    .any(|n| crate::notes::note_anchors_in_context_lines(n, &file_lines));
                 if !diff.is_empty() && !diff.ends_with('\n') {
                     diff.push('\n');
                 }
                 diff.push_str(&synthetic_unmodified_diff(&file_path));
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/lib.rs</b> <code>(1kB: -1 +1)</code></summary>

```diff
@@ -6,9 +6,9 @@
 };
 pub use diffuse_git;
 pub use git::{DEFAULT_CONTEXT_LINES, DEFAULT_EXPAND_LINES, ENGINE_CONTEXT};
 pub use lcs::DEFAULT_TOKEN_PRODUCT_CAP;
-pub use notes::{LineHash, NoteStatus, NotesDB, ReviewNote, Side};
+pub use notes::{LineHash, NoteStatus, NotesDB, ReviewNote};
 pub use parse::{FileStatus, RowGroup};
 pub use pipeline::{PipelineInput, PipelineOptions};
 pub use repo::{
     Repo, ReviewTarget, ReviewTargetNotesExt, RevisionRange, parse_git_rev_and_pathspecs,
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/notes.rs</b> <code>(33kB ➞ 42kB: -249 +486)</code></summary>

```diff
@@ -5,120 +5,175 @@
     collections::HashMap,
     env,
     ffi::OsString,
     fmt, fs, io,
-    num::{NonZero, ParseIntError},
+    num::{NonZero, NonZeroU32, ParseIntError},
     path::{Path, PathBuf},
     process,
     time::{SystemTime, UNIX_EPOCH},
 };
 
 use serde::{Deserialize, Deserializer, Serialize, Serializer};
+use std::hash::{Hash, Hasher};
 
 pub use crate::pipeline::note_runs;
 
+/// Line number, 1-indexed, optional.
+pub type LineNum = Option<std::num::NonZeroU32>;
+
+/// Coordinate in a diff row identified by optional old/new line numbers.
 #[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize, Deserialize)]
-#[serde(rename_all = "lowercase")]
-pub enum Side {
-    New,
-    Old,
+#[serde(rename_all = "camelCase")]
+pub struct DiffCoord {
+    #[serde(skip_serializing_if = "Option::is_none")]
+    pub old_line_num: LineNum,
+    #[serde(skip_serializing_if = "Option::is_none")]
+    pub new_line_num: LineNum,
 }
 
-impl Side {
+impl DiffCoord {
+    /// Construct a coordinate directly from `LineNum` values.
+    ///
+    /// # Preconditions
+    /// At least one of `old` or `new` must be `Some` (DbC fail-fast
+    /// precondition).
     #[inline]
-    pub const fn reverse(self) -> Side {
-        match self {
-            Side::New => Side::Old,
-            Side::Old => Side::New,
+    #[must_use]
+    pub fn new(old: LineNum, new: LineNum) -> Self {
+        crate::require!(
+            old.is_some() || new.is_some(),
+            "DiffCoord requires at least one line number (old, new) = ({old:?}, {new:?})"
+        );
+        Self {
+            old_line_num: old,
+            new_line_num: new,
         }
     }
+
+    /// Construct a coordinate on the new side.
+    #[inline]
+    #[must_use]
+    pub fn new_side(new: u32) -> Self {
+        Self::from_numbers(None, Some(new)).expect("new line number must be non-zero")
+    }
+
+    /// Construct a coordinate on the old side.
+    #[inline]
+    #[must_use]
+    pub fn old_side(old: u32) -> Self {
+        Self::from_numbers(Some(old), None).expect("old line number must be non-zero")
+    }
+
+    /// Construct a coordinate on both sides.
+    #[inline]
+    #[must_use]
+    pub fn both(old: u32, new: u32) -> Self {
+        Self::from_numbers(Some(old), Some(new)).expect("line numbers must be non-zero")
+    }
+
+    /// Construct a coordinate from raw line numbers, capturing both sides
+    /// when available. Zero (0-indexed sentinel) values are dropped. Returns
+    /// `None` when both sides are absent — the not-both-`None` invariant is
+    /// upheld by construction.
+    #[inline]
+    #[must_use]
+    pub fn from_numbers(old: Option<u32>, new: Option<u32>) -> Option<Self> {
+        fn nz(v: Option<u32>) -> LineNum {
+            v.filter(|v| *v > 0).and_then(NonZeroU32::new)
+        }
+        let (old, new) = (nz(old), nz(new));
+        (old.is_some() || new.is_some()).then_some(Self {
+            old_line_num: old,
+            new_line_num: new,
+        })
+    }
 }
 
 /// Where a review note is anchored.
 ///
 /// File notes attach to the file as a whole and render on the file header
-/// banner; line notes attach to a 1-indexed line range on one side of the
-/// diff and re-anchor by content hash across reloads.
+/// banner; line notes attach to a diff row coordinate and re-anchor by content
+/// hash across reloads.
 #[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize, Deserialize)]
-#[serde(
-    tag = "kind",
-    rename_all = "camelCase",
-    rename_all_fields = "camelCase"
-)]
+#[serde(tag = "kind", rename_all = "camelCase")]
+#[derive(Default)]
 pub enum NoteLocation {
     /// The file as a whole; rendered on the file header banner.
+    #[default]
     File,
-    /// A line range `[start..=end]` on one side of the diff.
-    Line {
-        /// Diff side the line numbers belong to.
-        side: Side,
-        /// First line of the range (1-indexed).
-        start: u32,
-        /// Last line of the range (1-indexed, inclusive).
-        end: u32,
-    },
-}
-
-impl Default for NoteLocation {
-    fn default() -> Self {
-        Self::line(Side::New, 1, 1)
-    }
+    /// Single diff row anchor.
+    Line { coord: DiffCoord },
+    /// Multi-row range anchor.
+    Range { start: DiffCoord, end: DiffCoord },
 }
 
 impl NoteLocation {
-    /// Construct a line location covering `[start..=end]` on `side`.
-    ///
-    /// Reversed input is normalized, so `start <= end` always holds for
-    /// stored line locations.
+    /// Construct a single-row line location from a coordinate.
     #[inline]
-    pub const fn line(side: Side, start: u32, end: u32) -> Self {
-        Self::Line {
-            side,
-            start: if start <= end { start } else { end },
-            end: if start <= end { end } else { start },
-        }
+    #[must_use]
+    pub const fn line(coord: DiffCoord) -> Self {
+        Self::Line { coord }
+    }
+
+    /// Construct a multi-row range location from start and end coordinates.
+    #[inline]
+    #[must_use]
+    pub const fn range(start: DiffCoord, end: DiffCoord) -> Self {
+        Self::Range { start, end }
     }
 
     /// Whether this note targets the file as a whole.
     #[inline]
     pub const fn is_file(&self) -> bool {
         matches!(self, Self::File)
     }
 
-    /// The `(side, normalized start, normalized end)` coordinates of a line
-    /// location; `None` for file notes.
+    /// The coordinate anchoring this location on its primary side: the line
+    /// coordinate, or the range start for ranges.
     #[inline]
-    pub fn as_line(&self) -> Option<(Side, u32, u32)> {
-        match *self {
-            Self::Line { side, start, end } => Some((side, start.min(end), start.max(end))),
-            Self::File => None,
-        }
-    }
-
-    /// The line range of a line location on the new-side numbering, or `None`.
-    ///
-    /// Line notes on the old side translate their range by the diff delta of
-    /// an output row (see `reverse`); this helper is only meaningful for
-    /// new-side line locations and file-level counting.
-    #[inline]
-    pub fn as_line_range(&self) -> Option<(u32, u32)> {
-        match *self {
-            Self::Line {
-                side: Side::New,
-                start,
-                end,
-            } => Some((start.min(end), start.max(end))),
-            _ => None,
-        }
-    }
-
-    /// The location of the same side-swapped note context (delta-free
-    /// standalone line translation).
-    #[inline]
-    pub const fn reverse(self) -> Self {
+    #[must_use]
+    pub const fn primary_coord(&self) -> Option<DiffCoord> {
+        match self {
+            Self::File => None,
+            Self::Line { coord } | Self::Range { start: coord, .. } => Some(*coord),
+        }
+    }
+
+    /// Reverse old/new line numbers for the location.
+    #[inline]
+    pub fn reverse(self) -> Self {
         match self {
-            Self::Line { side, start, end } => Self::line(side.reverse(), start, end),
             Self::File => Self::File,
+            Self::Line { coord } => Self::Line {
+                coord: DiffCoord {
+                    old_line_num: coord.new_line_num,
+                    new_line_num: coord.old_line_num,
+                },
+            },
+            Self::Range { start, end } => Self::Range {
+                start: DiffCoord {
+                    old_line_num: start.new_line_num,
+                    new_line_num: start.old_line_num,
+                },
+                end: DiffCoord {
+                    old_line_num: end.new_line_num,
+                    new_line_num: end.old_line_num,
+                },
+            },
+        }
+    }
+
+    /// Human-readable location label: `old 12` for a pre-image-only line,
+    /// plain `12` or `1-3` for post-image numbers, or `12-old 15`
+    /// spanning a cross-side coordinate pair. File-level notes label as
+    /// `file`.
+    #[inline]
+    #[must_use]
+    pub fn label(&self) -> String {
+        match self {
+            Self::File => "file".to_string(),
+            Self::Line { coord } => coord.label(),
+            Self::Range { start, end } => format!("{}-{}", start.label(), end.label()),
         }
     }
 }
 

@@ -187,15 +242,17 @@
     pub location: NoteLocation,
     pub text: String,
     pub created_at: u64,
     #[serde(default, skip_serializing_if = "Option::is_none")]
-    pub line_hash: Option<LineHash>,
+    pub content_hash: Option<LineHash>,
     /// Note lifecycle status: Open (default), InProgress, or Resolved.
     #[serde(default, skip_serializing_if = "NoteStatus::is_open")]
     pub status: NoteStatus,
-    /// Exact original source lines selected when the note was created.
-    #[serde(default, skip_serializing_if = "Option::is_none")]
-    pub source_lines: Option<String>,
+    /// The output rows captured at note creation time — the original source
+    /// the note was written against, preserved for display and hashed into
+    /// the content hash.
+    #[serde(default, skip_serializing_if = "Vec::is_empty")]
+    pub original_source_rows: Vec<crate::wire::OutputRow>,
 }
 
 impl Default for ReviewNote {
     fn default() -> Self {

@@ -204,27 +261,74 @@
             file: String::new(),
             location: NoteLocation::default(),
             text: String::new(),
             created_at: 0,
-            line_hash: None,
+            content_hash: None,
             status: NoteStatus::Open,
-            source_lines: None,
+            original_source_rows: Vec::new(),
         }
     }
 }
 
 impl ReviewNote {
-    #[inline]
-    pub fn side(&self) -> Option<Side> {
-        self.location.as_line().map(|(s, _, _)| s)
-    }
+    /// First line number of the location (preferring the new side), 0 for
+    /// file notes or empty coordinates.
     #[inline]
     pub fn start(&self) -> u32 {
-        self.location.as_line().map(|(_, s, _)| s).unwrap_or(0)
+        match &self.location {
+            NoteLocation::Line { coord } => coord
+                .new_line_num
+                .or(coord.old_line_num)
+                .map_or(0, NonZeroU32::get),
+            NoteLocation::Range { start, .. } => start
+                .new_line_num
+                .or(start.old_line_num)
+                .map_or(0, NonZeroU32::get),
+            NoteLocation::File => 0,
+        }
     }
+
+    /// Last line number of the location (preferring the new side), 0 for
+    /// file notes or empty coordinates.
     #[inline]
     pub fn end(&self) -> u32 {
-        self.location.as_line().map(|(_, _, e)| e).unwrap_or(0)
+        match &self.location {
+            NoteLocation::Line { coord } => coord
+                .new_line_num
+                .or(coord.old_line_num)
+                .map_or(0, NonZeroU32::get),
+            NoteLocation::Range { end, .. } => end
+                .new_line_num
+                .or(end.old_line_num)
+                .map_or(0, NonZeroU32::get),
+            NoteLocation::File => 0,
+        }
+    }
+}
+
+/// Resolve the `(side, start, end)` line span of a note location for hunk
+/// synthesis and row targeting. Prefers new-side numbering when a new line
+/// number exists on the coordinate; falls back to old-side numbering.
+/// `None` for file notes or coordinates with no line number at all.
+pub fn note_line_span(location: &NoteLocation) -> Option<(crate::visible::Side, u32, u32)> {
+    let coord_num = |c: &DiffCoord| -> Option<(crate::visible::Side, u32)> {
+        if let Some(n) = c.new_line_num {
+            Some((crate::visible::Side::New, n.get()))
+        } else {
+            c.old_line_num.map(|n| (crate::visible::Side::Old, n.get()))
+        }
+    };
+    match *location {
+        NoteLocation::File => None,
+        NoteLocation::Line { coord } => coord_num(&coord).map(|(side, n)| (side, n, n)),
+        NoteLocation::Range { start, end } => {
+            let (side_a, n_a) = coord_num(&start)?;
+            let (side_b, n_b) = coord_num(&end)?;
+            if side_a != side_b {
+                return None;
+            }
+            Some((side_a, n_a.min(n_b), n_a.max(n_b)))
+        }
     }
 }
 
 /// The notes database: repo -> (`file_path` -> list of notes).

@@ -284,68 +388,8 @@
     let count = COUNTER.fetch_add(1, Ordering::Relaxed);
     format!("{:x}-{:x}-{:x}", now_millis(), process::id(), count)
 }
 
-/// Extract a 1-indexed line range `[start, end]` from text content.
-/// Returns `None` if `start == 0`, `start > end`, or the range is out of
-/// bounds.
-pub fn extract_source_lines(content: &str, start: u32, end: u32) -> Option<String> {
-    if start == 0 || end < start {
-        return None;
-    }
-    let lines: Vec<&str> = content.lines().collect();
-    let s = (start as usize).saturating_sub(1);
-    let e = (end as usize).min(lines.len());
-    if s >= lines.len() || s >= e {
-        return None;
-    }
-    Some(lines[s..e].join("\n"))
-}
-
-/// Synthesize source lines for a given file and coordinate range.
-///
-/// For [`Side::New`], attempts to read the file directly on disk (or relative
-/// to `repo_root`). For [`Side::Old`], queries git for `HEAD:<file_path>` if
-/// inside a repository, falling back to disk. Returns `None` if the file cannot
-/// be accessed or the range is invalid.
-pub fn synthesize_source_lines(
-    repo_root: Option<&Path>,
-    file_path: &str,
-    side: Side,
-    start: u32,
-    end: u32,
-) -> Option<String> {
-    match side {
-        Side::New => {
-            let path = Path::new(file_path);
-            let content = if path.is_file() {
-                fs::read_to_string(path).ok()
-            } else if let Some(root) = repo_root {
-                let candidate = root.join(file_path);
-                if candidate.is_file() {
-                    fs::read_to_string(candidate).ok()
-                } else {
-                    None
-                }
-            } else {
-                None
-            };
-            content.and_then(|c| extract_source_lines(&c, start, end))
-        }
-        Side::Old => {
-            if let Some(root) = repo_root
-                && let Ok(repo) = diffuse_git::Repository::open(root)
-                && let Some(blob) = repo.load_blob("HEAD", file_path)
-                && let Ok(git_out) = std::str::from_utf8(&blob.data)
-            {
-                extract_source_lines(git_out, start, end)
-            } else {
-                synthesize_source_lines(repo_root, file_path, Side::New, start, end)
-            }
-        }
-    }
-}
-
 /// Resolve the HEAD commit hash of the repository containing `repo_root`.
 /// Returns `None` outside a work tree or when the repo has no commits yet.
 pub fn head_commit(repo_root: &Path) -> Option<String> {
     diffuse_git::Repository::open(repo_root)

@@ -400,60 +444,132 @@
 #[derive(Clone, Copy, PartialEq, Eq, PartialOrd, Ord, Hash, Debug)]
 #[repr(transparent)]
 pub struct LineHash(pub NonZero<u32>);
 
-impl LineHash {
-    /// Compute a deterministic line hash from trimmed line content.
-    pub fn from_content(content: &str) -> Self {
-        Self::from_lines([content])
+/// A stable FNV-1a 64-bit [`std::hash::Hasher`].
+///
+/// std's `DefaultHasher` (SipHash-1-3) carries no cross-compiler-version
+/// stability guarantee; persisted content hashes must remain valid across
+/// toolchain updates, so derived [`Hash`] streams are folded through this
+/// fixed implementation instead. Integer writes use fixed little-endian
+/// encodings for platform independence.
+#[derive(Default)]
+struct StableHasher(u64);
+
+impl Hasher for StableHasher {
+    #[inline]
+    fn finish(&self) -> u64 {
+        self.0
     }
 
-    /// Compute a deterministic compound hash across all lines in an iterator.
-    ///
-    /// Trims each line individually before hashing with FNV-1a. Between lines,
-    /// a newline byte delimiter is mixed in so distinct line boundaries cannot
-    /// accidentally collide. If the hash evaluates to 0, wraps to 1 to maintain
-    /// the non-zero niche invariant.
-    pub fn from_lines<'a, I>(lines: I) -> Self
-    where
-        I: IntoIterator<Item = &'a str>,
-    {
-        let mut hash: u32 = 0x811c9dc5;
-        let mut first = true;
-        for line in lines {
-            if !first {
-                hash ^= b'\n' as u32;
-                hash = hash.wrapping_mul(0x01000193);
-            }
-            first = false;
-            for byte in line.trim().as_bytes() {
-                hash ^= *byte as u32;
-                hash = hash.wrapping_mul(0x01000193);
-            }
+    #[inline]
+    fn write(&mut self, bytes: &[u8]) {
+        for &b in bytes {
+            self.0 ^= u64::from(b);
+            self.0 = self.0.wrapping_mul(0x0000_0100_0000_01b3);
         }
-        let val = if hash == 0 { 1 } else { hash };
-        // SAFETY: val is guaranteed non-zero.
-        Self(unsafe { NonZero::new_unchecked(val) })
     }
 
+    #[inline]
+    fn write_u8(&mut self, i: u8) {
+        self.write(&[i]);
+    }
+
+    #[inline]
+    fn write_u16(&mut self, i: u16) {
+        self.write(&i.to_le_bytes());
+    }
+
+    #[inline]
+    fn write_u32(&mut self, i: u32) {
+        self.write(&i.to_le_bytes());
+    }
+
+    #[inline]
+    fn write_u64(&mut self, i: u64) {
+        self.write(&i.to_le_bytes());
+    }
+
+    #[inline]
+    fn write_u128(&mut self, i: u128) {
+        self.write(&i.to_le_bytes());
+    }
+
+    #[inline]
+    fn write_usize(&mut self, i: usize) {
+        self.write(&(i as u64).to_le_bytes());
+    }
+
+    #[inline]
+    fn write_i8(&mut self, i: i8) {
+        self.write(&i.to_le_bytes());
+    }
+
+    #[inline]
+    fn write_i16(&mut self, i: i16) {
+        self.write(&i.to_le_bytes());
+    }
+
+    #[inline]
+    fn write_i32(&mut self, i: i32) {
+        self.write(&i.to_le_bytes());
+    }
+
+    #[inline]
+    fn write_i64(&mut self, i: i64) {
+        self.write(&i.to_le_bytes());
+    }
+
+    #[inline]
+    fn write_i128(&mut self, i: i128) {
+        self.write(&i.to_le_bytes());
+    }
+
+    #[inline]
+    fn write_isize(&mut self, i: isize) {
+        self.write(&(i as i64).to_le_bytes());
+    }
+}
+
+impl LineHash {
     /// Parse a line hash from a hexadecimal string (up to 8 hex chars).
     pub fn from_hex(hex: &str) -> Result<Self, ParseIntError> {
         let val = u32::from_str_radix(hex.trim(), 16)?;
         let val = if val == 0 { 1 } else { val };
         // SAFETY: val is guaranteed non-zero.
         Ok(Self(unsafe { NonZero::new_unchecked(val) }))
     }
 
+    /// Complete structural content hash over a value's derived [`Hash`]
+    /// stream.
+    ///
+    /// Every field, enum discriminant, and sequence length prefix of the
+    /// value participates, so structurally distinct values cannot collide
+    /// by encoding ambiguity. The stream is folded through a
+    /// [`StableHasher`], whose digest is identical across compiler versions
+    /// and platforms, keeping persisted hashes valid across toolchain
+    /// updates.
+    pub fn of_hashable<H: Hash>(value: &H) -> Self {
+        let mut hasher = StableHasher::default();
+        value.hash(&mut hasher);
+        let full = hasher.finish();
+        let folded = (full ^ (full >> 32)) as u32;
+        let val = if folded == 0 { 1 } else { folded };
+        // SAFETY: val is guaranteed non-zero.
+        Self(unsafe { NonZero::new_unchecked(val) })
+    }
+
+    /// Content hash over original source rows: the complete structural hash
+    /// of the row slice. `None` when there are no rows.
+    pub fn of_rows(rows: &[crate::wire::OutputRow]) -> Option<Self> {
+        (!rows.is_empty()).then(|| Self::of_hashable(&rows))
+    }
+
     /// The raw non-zero integer representation.
     pub const fn get(self) -> u32 {
         self.0.get()
     }
 
-    /// Check if this hash matches the trimmed content of a line.
-    pub fn matches_content(self, content: &str) -> bool {
-        Self::from_content(content) == self
-    }
-
     /// Return the formatted 8-character hexadecimal string.
     pub fn to_hex(self) -> String {
         format!("{:08x}", self.0.get())
     }

@@ -490,102 +606,203 @@
         impl<'de> serde::de::Visitor<'de> for LineHashVisitor {
             type Value = LineHash;
 
             fn expecting(&self, formatter: &mut fmt::Formatter) -> fmt::Result {
-                formatter.write_str("a 1-8 character hexadecimal string or u32 integer")
+                formatter.write_str("a 1-8 character hexadecimal string")
             }
 
             fn visit_str<E>(self, v: &str) -> Result<LineHash, E>
             where
                 E: serde::de::Error,
             {
                 LineHash::from_hex(v).map_err(serde::de::Error::custom)
             }
-
-            fn visit_u64<E>(self, v: u64) -> Result<LineHash, E>
-            where
-                E: serde::de::Error,
-            {
-                let val = if (v as u32) == 0 { 1 } else { v as u32 };
-                // SAFETY: val is guaranteed non-zero.
-                Ok(LineHash(unsafe { NonZero::new_unchecked(val) }))
-            }
         }
 
-        deserializer.deserialize_any(LineHashVisitor)
+        deserializer.deserialize_str(LineHashVisitor)
     }
 }
 
-/// Convenience alias: compute the deterministic line hash from line content.
-pub fn hash_line_content(content: &str) -> LineHash {
-    LineHash::from_content(content)
-}
+impl DiffCoord {
+    /// Whether the row's coordinates lie within the span `start..=end` on a
+    /// side both bounds share. Mirrors the reviewer selection semantics: a
+    /// row qualifies through a side it shares with fully bounded span
+    /// bounds; rows without a number on any fully bounded side are outside.
+    #[must_use]
+    pub fn row_in_span(row: &crate::wire::OutputRow, start: Self, end: Self) -> bool {
+        let within = |n: u32, lo: LineNum, hi: LineNum| match (lo, hi) {
+            (Some(lo), Some(hi)) => {
+                let (lo, hi) = (lo.get().min(hi.get()), lo.get().max(hi.get()));
+                n >= lo && n <= hi
+            }
+            _ => false,
+        };
+        row.old_line
+            .is_some_and(|n| within(n, start.old_line_num, end.old_line_num))
+            || row
+                .new_line
+                .is_some_and(|n| within(n, start.new_line_num, end.new_line_num))
+    }
 
-/// Check whether a note anchors cleanly against a single line of content.
-///
-/// If the note has a recorded `line_hash` or `source_lines`, verifies that the
-/// line matches. Notes without a hash or source lines always return true.
-pub fn note_anchors_cleanly(note: &ReviewNote, line_content: &str) -> bool {
-    note_anchors_cleanly_lines(note, [line_content])
-}
+    /// Construct a coordinate from an output row, capturing both old and new
+    /// line numbers when available (mod/ctx rows carry both). `None` when the
+    /// row has no line numbers at all.
+    #[inline]
+    #[must_use]
+    pub fn from_row(row: &crate::wire::OutputRow) -> Option<Self> {
+        Self::from_numbers(row.old_line, row.new_line)
+    }
 
-/// Check whether a note anchors cleanly against all selected lines.
-pub fn note_anchors_cleanly_lines<'a, I>(note: &ReviewNote, lines: I) -> bool
-where
-    I: IntoIterator<Item = &'a str>,
-{
-    if let Some(expected) = note.line_hash {
-        LineHash::from_lines(lines) == expected
-    } else if let Some(ref src) = note.source_lines {
-        LineHash::from_lines(lines) == LineHash::from_lines(src.lines())
-    } else {
-        true
+    /// Human-readable coordinate label: `old 12` for a pre-image-only
+    /// coordinate (when there is no post-image line), or plain `12` when
+    /// a post-image line number is present (defaulting to showing the
+    /// post-image line without labelling it).
+    #[inline]
+    #[must_use]
+    pub fn label(self) -> String {
+        match (self.old_line_num, self.new_line_num) {
+            (_, Some(n)) => format!("{}", n.get()),
+            (Some(o), None) => format!("old {}", o.get()),
+            (None, None) => String::new(),
+        }
     }
 }
 
-/// Check whether a note anchors cleanly in a file's content lines.
+/// Whether a row's line numbers exactly match a coordinate on both sides.
+fn coord_matches(row: &crate::wire::OutputRow, coord: &DiffCoord) -> bool {
+    row.old_line == coord.old_line_num.map(|n| n.get())
+        && row.new_line == coord.new_line_num.map(|n| n.get())
+}
+
+/// Check whether a note anchors against a row slice. Anchoring semantics:
 ///
-/// Returns true only if:
-/// 1. The note has a recorded compound hash or source lines to verify against.
-/// 2. The note's target range `[start..=end]` is valid and within bounds.
-/// 3. All lines in that range match the note's recorded compound hash (or
-///    source lines).
-/// 4. The matching text chunk is unique across the entire file (appears exactly
-///    once).
-pub fn note_anchors_in_file<S: AsRef<str>>(note: &ReviewNote, file_lines: &[S]) -> bool {
-    let Some((_, start, end)) = note.location.as_line() else {
+/// 1. `File` -> unanchored.
+/// 2. `Line(coord)` -> the first row whose old AND new line numbers both
+///    exactly match `coord` locates the anchor; the hash is computed over that
+///    single row afterwards.
+/// 3. `Range(start, end)` -> the first row matching `start` opens the window;
+///    scanning forward, every row is included until (and including) the first
+///    row matching `end`; the hash is computed over the whole window
+///    afterwards.
+///
+/// Notes never re-anchor at different lines. The window-located rows are
+/// hashed with [`LineHash::of_rows`] after the coordinates are found, and
+/// the computed hash must equal the note's stored `content_hash`. Any
+/// failure (missing hash, missing coordinates, hash mismatch) leaves the
+/// note unanchored.
+fn anchors_by_coord(note: &ReviewNote, rows: &[&crate::wire::OutputRow]) -> bool {
+    let Some(expected) = note.content_hash else {
         return false;
     };
-    if start == 0 || end == 0 {
-        return false;
-    }
-    let start_idx = (start - 1) as usize;
-    let end_idx = end as usize;
-    if end_idx == 0 || end_idx > file_lines.len() || start_idx >= end_idx {
-        return false;
-    }
-    let slice = &file_lines[start_idx..end_idx];
-    // Anchor by direct coordinate lookup. If the note carries a hash, the
-    // hash of the current file content at the recorded coordinate must match.
-    // If the note carries source_lines, the literal source must match.
-    if let Some(hash) = note.line_hash {
-        let current_hash = LineHash::from_lines(slice.iter().map(|s| s.as_ref()));
-        if current_hash != hash {
-            return false;
-        }
-    } else if let Some(source) = &note.source_lines {
-        let joined = slice
+    let located: Option<Vec<&crate::wire::OutputRow>> = match &note.location {
+        NoteLocation::File => None,
+        NoteLocation::Line { coord } => rows
             .iter()
-            .map(|s| s.as_ref())
-            .collect::<Vec<_>>()
-            .join("\n");
-        if joined != *source {
-            return false;
-        }
-    } else {
+            .position(|r| coord_matches(r, coord))
+            .map(|i| vec![rows[i]]),
+        NoteLocation::Range { start, end } => rows
+            .iter()
+            .position(|r| coord_matches(r, start))
+            .and_then(|first| {
+                rows[first..]
+                    .iter()
+                    .position(|r| coord_matches(r, end))
+                    .map(|len| (first, first + len))
+            })
+            .map(|(first, last)| {
+                // The window is the span's visible rows: everything between
+                // the boundary matches that the span's sides contain, exactly
+                // as a reviewer selection captures them. Hidden rows without
+                // a number on a bounded side are not part of the capture.
+                rows[first..=last]
+                    .iter()
+                    .copied()
+                    .filter(|r| DiffCoord::row_in_span(r, *start, *end))
+                    .collect()
+            }),
+    };
+    let Some(window) = located.as_deref() else {
+        return false;
+    };
+    LineHash::of_hashable(&window) == expected
+}
+
+/// Check whether a note anchors in the current output rows of a file.
+pub fn note_anchors_in_rows<'r>(
+    note: &ReviewNote,
+    rows: impl IntoIterator<Item = &'r crate::wire::OutputRow>,
+) -> bool {
+    let rows: Vec<&crate::wire::OutputRow> = rows.into_iter().collect();
+    anchors_by_coord(note, &rows)
+}
+
+/// Gap-note content gate: whether the note's stored original source rows
+/// still reproduce the plain file content at the location's exact primary
+/// coordinates (one stored row per line, primary-side text equal).
+///
+/// Used as a pre-filter before synthesizing context hunks for notes outside
+/// the diff (pipeline gap synthesis, unmodified-file inclusion), so stale
+/// notes no longer resurrect hunks. The authoritative coordinate + hash
+/// anchor check runs later over the real output rows via
+/// [`note_anchors_in_rows`].
+pub fn note_anchors_in_context_lines<S: AsRef<str>>(note: &ReviewNote, file_lines: &[S]) -> bool {
+    let primary = |c: &DiffCoord| c.new_line_num.or(c.old_line_num).map(|n| n.get());
+    let (start, end) = match &note.location {
+        NoteLocation::File => return false,
+        NoteLocation::Line { coord } => match primary(coord) {
+            Some(n) => (n, n),
+            None => return false,
+        },
+        NoteLocation::Range { start, end } => match (primary(start), primary(end)) {
+            (Some(s), Some(e)) => (s.min(e), e.max(s)),
+            _ => return false,
+        },
+    };
+    if start == 0 || end == 0 || end as usize > file_lines.len() {
         return false;
     }
-    true
+    if note.original_source_rows.is_empty() {
+        return false;
+    }
+    let new_side = note
+        .location
+        .primary_coord()
+        .is_some_and(|c| c.new_line_num.is_some());
+    let row_num = |row: &crate::wire::OutputRow| {
+        if new_side { row.new_line } else { row.old_line }
+    };
+    // The captured rows must cover the recorded span boundaries on the
+    // primary side.
+    let covers_span = note
+        .original_source_rows
+        .first()
+        .is_some_and(|r| row_num(r) == Some(start))
+        && note
+            .original_source_rows
+            .last()
+            .is_some_and(|r| row_num(r) == Some(end));
+    if !covers_span {
+        return false;
+    }
+    // Every stored row must match the content line at its own primary-side
+    // coordinate. Rows without a primary-side number are malformed captures
+    // and fail the gate; interleaved hidden rows (deletions inside a
+    // selected range) legitimately leave gaps in the numbering.
+    note.original_source_rows.iter().all(|row| {
+        let num = if new_side { row.new_line } else { row.old_line };
+        let Some(num) = num else {
+            return false;
+        };
+        if num == 0 || num as usize > file_lines.len() {
+            return false;
+        }
+        let text = if new_side {
+            row.new_text()
+        } else {
+            row.old_text()
+        };
+        text == file_lines[(num - 1) as usize].as_ref()
+    })
 }
 
 /// Load notes from disk. Returns an empty DB if the file does not exist or
 /// fails to parse.

@@ -770,11 +987,28 @@
         return 0;
     };
     let before = list.len();
     list.retain(|n| {
-        n.location
-            .as_line()
-            .is_none_or(|(_, n_start, n_end)| n_end < start || n_start > end)
+        let note_range = match &n.location {
+            NoteLocation::File => return true,
+            NoteLocation::Line { coord } => {
+                let num = coord.new_line_num.or(coord.old_line_num);
+                match num {
+                    Some(n) => (n.get(), n.get()),
+                    None => return true,
+                }
+            }
+            NoteLocation::Range { start: s, end: e } => {
+                let s_num = s.new_line_num.or(s.old_line_num);
+                let e_num = e.new_line_num.or(e.old_line_num);
+                match (s_num, e_num) {
+                    (Some(sn), Some(en)) => (sn.get(), en.get()),
+                    _ => return true,
+                }
+            }
+        };
+        let (n_start, n_end) = note_range;
+        n_end < start || n_start > end
     });
     let removed = before - list.len();
     if list.is_empty() {
         repo_map.remove(file);
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/pipeline.rs</b> <code>(54kB ➞ 55kB: -14 +16)</code></summary>

```diff
@@ -49,9 +49,9 @@
     counts::file_counts,
     lcs::word_spans_and_runs_with_profile,
     merge::{RunKind, is_wholesale_mod, is_wholesale_replacement, merged_runs_with_profile},
     moves::mark_moves_with_profile,
-    notes::{NoteStatus, NotesDB, ReviewNote, Side, query_notes_for_file},
+    notes::{NoteStatus, NotesDB, ReviewNote, query_notes_for_file},
     parse::{CtxLine, DiffFile, Hunk, Row, RowKind},
     visible::Side as VisibleSide,
     wire::{
         MovSide, OutputFence, OutputFile, OutputHunk, OutputNote, OutputRow, OutputRun,

@@ -726,11 +726,11 @@
             location: n.location,
             text: n.text.clone(),
             created_at: n.created_at,
             runs: note_runs(&n.text),
-            line_hash: n.line_hash,
+            content_hash: n.content_hash,
             status: n.status,
-            source_lines: n.source_lines.clone(),
+            original_source_rows: n.original_source_rows.clone(),
         })
         .collect();
 
     let status = f.status;

@@ -1329,26 +1329,28 @@
     let n = visual_context as u32;
 
     // 1. Identify line notes whose target span [start..=end] is uncovered by
     //    existing diff hunks (file notes never anchor to hunk spans).
-    let uncovered: Vec<(&ReviewNote, Side, u32, u32)> = notes
+    // A coordinate resolves to the new side when a new line number exists,
+    // otherwise to the old side.
+    let uncovered: Vec<(&ReviewNote, VisibleSide, u32, u32)> = notes
         .into_iter()
         .filter_map(|note| {
-            let (side, start, end) = note.location.as_line()?;
+            let (side, start, end) = crate::notes::note_line_span(&note.location)?;
             let content_lines = match side {
-                Side::New => &f.new_content,
-                Side::Old => &f.old_content,
+                VisibleSide::New => &f.new_content,
+                VisibleSide::Old => &f.old_content,
             };
-            if !crate::notes::note_anchors_in_file(note, content_lines) {
+            if !crate::notes::note_anchors_in_context_lines(note, content_lines) {
                 return None;
             }
             let covered = f.hunks.iter().any(|h| match side {
-                Side::New => {
+                VisibleSide::New => {
                     let h_start = h.new_start;
                     let h_end = h.new_start + h.new_count.saturating_sub(1);
                     h.new_count > 0 && start >= h_start && end <= h_end
                 }
-                Side::Old => {
+                VisibleSide::Old => {
                     let h_start = h.old_start;
                     let h_end = h.old_start + h.old_count.saturating_sub(1);
                     h.old_count > 0 && start >= h_start && end <= h_end
                 }

@@ -1387,9 +1389,9 @@
         let gap_idx = if m == 0 {
             0
         } else {
             match note_side {
-                Side::New => {
+                VisibleSide::New => {
                     let mut found = m;
                     for (i, h) in f.hunks.iter().enumerate() {
                         if n_start < h.new_start {
                             found = i;

@@ -1397,9 +1399,9 @@
                         }
                     }
                     found
                 }
-                Side::Old => {
+                VisibleSide::Old => {
                     let mut found = m;
                     for (i, h) in f.hunks.iter().enumerate() {
                         if n_start < h.old_start {
                             found = i;

@@ -1413,10 +1415,10 @@
 
         let delta = gap_delta(gap_idx);
 
         let (new_s, new_e) = match note_side {
-            Side::New => (n_start, n_end),
-            Side::Old => {
+            VisibleSide::New => (n_start, n_end),
+            VisibleSide::Old => {
                 let ns = ((n_start as i64) + delta).max(1) as u32;
                 let ne = ((n_end as i64) + delta).max(1) as u32;
                 (ns, ne)
             }
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/wire.rs</b> <code>(58kB ➞ 59kB: -10 +16)</code></summary>

```diff
@@ -28,9 +28,9 @@
 #[cfg(test)]
 mod tests;
 
 /// Identifies which side of a moved line an `OutputRow` represents.
-#[derive(Clone, Copy, PartialEq, Eq, Debug, Serialize, Deserialize)]
+#[derive(Clone, Copy, PartialEq, Eq, Debug, Serialize, Deserialize, Hash)]
 #[serde(rename_all = "lowercase")]
 pub enum MovSide {
     Src,
     Tgt,

@@ -1123,9 +1123,9 @@
 /// A row in the wire-contract output: the collapse row + its merged token runs.
 ///
 /// Serialized as a positional tuple: `[kind, old_line, new_line, runs,
 /// flags?]`.
-#[derive(Clone, PartialEq, Eq, Debug)]
+#[derive(Clone, PartialEq, Eq, Debug, Hash)]
 pub struct OutputRow {
     pub kind: RowKind,
     pub mov_side: Option<MovSide>,
     pub new_line: Option<u32>,

@@ -1446,9 +1446,9 @@
 /// - 1 element: `"+text"` for unstyled runs (`TokenColor::Default`, no SGR).
 /// - 2 elements: `["+text", "kwd"]` for styled runs without SGR.
 /// - 3 elements: `["+text", null, 4]` or `["+text", "kwd", 1]` when SGR is
 ///   present.
-#[derive(Clone, PartialEq, Eq, Debug)]
+#[derive(Clone, PartialEq, Eq, Debug, Hash)]
 pub struct OutputRun {
     pub kind: RunKind,
     pub color: TokenColor,
     /// The SGR attribute (the markdown emphasis — bold/italic/strike/

@@ -1608,13 +1608,15 @@
     pub text: String,
     pub created_at: u64,
     pub runs: Vec<OutputRun>,
     #[serde(default, skip_serializing_if = "Option::is_none")]
-    pub line_hash: Option<LineHash>,
+    pub content_hash: Option<LineHash>,
     #[serde(default, skip_serializing_if = "NoteStatus::is_open")]
     pub status: NoteStatus,
-    #[serde(default, skip_serializing_if = "Option::is_none")]
-    pub source_lines: Option<String>,
+    /// The output rows captured at note creation time — the original source
+    /// the note was written against, preserved for display.
+    #[serde(default, skip_serializing_if = "Vec::is_empty")]
+    pub original_source_rows: Vec<OutputRow>,
 }
 
 impl OutputNote {
     pub fn reverse(&self) -> Self {

@@ -1624,11 +1626,15 @@
             location: self.location.reverse(),
             text: self.text.clone(),
             created_at: self.created_at,
             runs: self.runs.iter().map(OutputRun::reverse).collect(),
-            line_hash: self.line_hash,
+            content_hash: self.content_hash,
             status: self.status,
-            source_lines: self.source_lines.clone(),
+            original_source_rows: self
+                .original_source_rows
+                .iter()
+                .map(OutputRow::reverse)
+                .collect(),
         }
     }
 }
 

@@ -1639,11 +1645,11 @@
             file: n.file.clone(),
             location: n.location,
             text: n.text.clone(),
             created_at: n.created_at,
-            line_hash: n.line_hash,
+            content_hash: n.content_hash,
             status: n.status,
-            source_lines: n.source_lines.clone(),
+            original_source_rows: n.original_source_rows.clone(),
         }
     }
 }
 
```

> [!NOTE]
> 💬 **Line 32**: Two-sided single line on mod row
>
> [!NOTE]
> 💬 **Lines 1617-1618**: Two-sided range over modification pair
>
*✅ 1 resolved note omitted (use --resolved or --all to show)*

</details>

<details open>
<summary><b>crates/diffuse-parse/src/lib.rs</b> <code>(37kB: -3 +3)</code></summary>

```diff
@@ -5,9 +5,9 @@
 use diffuse_algo::require;
 use serde::{Deserialize, Serialize};
 
 /// The semantic classification of a token run in a diff row.
-#[derive(Clone, Copy, PartialEq, Eq, Debug)]
+#[derive(Clone, Copy, PartialEq, Eq, Hash, Debug)]
 pub enum RunKind {
     Ctx,
     Del,
     Add,

@@ -77,9 +77,9 @@
     }
 }
 
 /// A diff row kind.
-#[derive(Clone, Copy, PartialEq, Eq, Debug, Serialize, Deserialize)]
+#[derive(Clone, Copy, PartialEq, Eq, Debug, Serialize, Deserialize, Hash)]
 #[serde(rename_all = "lowercase")]
 pub enum RowKind {
     Add,
     Del,

@@ -104,9 +104,9 @@
     }
 }
 
 /// Identifies the expansion/collapse group role of a diff row.
-#[derive(Clone, Copy, PartialEq, Eq, Debug, Serialize, Deserialize)]
+#[derive(Clone, Copy, PartialEq, Eq, Debug, Serialize, Deserialize, Hash)]
 #[serde(tag = "role", rename_all = "lowercase")]
 pub enum RowGroup {
     Anchor,
     Aux { anchor: u32 },
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/diff.rs</b> <code>(20kB ➞ 21kB: -134 +161)</code></summary>

```diff
@@ -11,9 +11,9 @@
 use crate::{
     Badge,
     ansi::{ColorExt, FG_RESET, SGR_RESET, optimize_ansi, strip_ansi},
     core::{
-        notes::{ReviewNote, Side, note_anchors_in_file},
+        notes::{ReviewNote, note_anchors_in_rows},
         parse::RowKind,
         wire::{OutputFile, OutputHunk, OutputNote, OutputRow, PipelineOutput},
     },
     counts::{count_cells, format_counts_plain},

@@ -178,24 +178,24 @@
     let mut banner_notes = Vec::new();
     let mut row_notes: HashMap<usize, Vec<&'a OutputNote>> = HashMap::new();
 
     for note in &file.notes {
-        let Some((side, _start, end)) = note.location.as_line() else {
+        // `File` and unresolvable coordinates never bind to a row.
+        let line_coords = match &note.location {
+            crate::core::notes::NoteLocation::File => None,
+            crate::core::notes::NoteLocation::Line { coord } => Some((*coord, *coord)),
+            crate::core::notes::NoteLocation::Range { start, end } => Some((*start, *end)),
+        };
+        let Some((_start_coord, end_coord)) = line_coords else {
             banner_notes.push(note);
             continue;
         };
-        let content_lines = match side {
-            Side::New => &file.new_content,
-            Side::Old => &file.old_content,
-        };
         let rn = ReviewNote::from(note);
-        if !content_lines.is_empty() && note_anchors_in_file(&rn, content_lines) {
+        if note_anchors_in_rows(&rn, rows.iter().copied()) {
+            // Precise row pair matching: both line numbers must agree.
             let target_row = rows.iter().position(|r| {
-                let coord = match side {
-                    Side::New => r.new_line,
-                    Side::Old => r.old_line,
-                };
-                coord == Some(end)
+                r.old_line == end_coord.old_line_num.map(|n| n.get())
+                    && r.new_line == end_coord.new_line_num.map(|n| n.get())
             });
             if let Some(idx) = target_row {
                 row_notes.entry(idx).or_default().push(note);
                 continue;

@@ -319,8 +319,153 @@
 ) -> String {
     render_file_diff_with_width(file, badge, theme, styled_prefixes, DEFAULT_CALLOUT_WIDTH)
 }
 
+/// Render one diff row (gutter prefix, run coloring, wrapping, padding)
+/// exactly as `render_file_diff` does, appending complete lines to `out`.
+fn render_row_line(
+    out: &mut String,
+    r: &OutputRow,
+    theme: &DiffuseTheme,
+    width: usize,
+    styled_prefixes: bool,
+) {
+    let pfx = if styled_prefixes {
+        styled_prefix(
+            r.kind, r.mov_side, r.group, r.new_line, r.old_line, &r.runs, false, theme,
+        )
+    } else {
+        let plain = prefix_of(r.kind, r.mov_side, r.group, r.new_line, r.old_line, &r.runs);
+        format!("{plain} ")
+    };
+
+    let cont_pfx = if styled_prefixes {
+        "\x1b[38;5;242m      \x1b[39m".to_string()
+    } else {
+        "      ".to_string()
+    };
+
+    let text = r.text();
+
+    if width == 0 {
+        let mut row_buf = String::with_capacity(text.len() + 64);
+        let _ = write_row_segment(
+            &mut row_buf,
+            &text,
+            r.is_aux(),
+            r.kind,
+            r.mov_side,
+            &r.runs,
+            0,
+            usize::MAX,
+            &pfx,
+            false,
+            false,
+            0,
+            true,
+            true,
+            theme,
+        );
+        out.push_str(&row_buf);
+        out.push_str(SGR_RESET);
+        out.push('\n');
+        return;
+    }
+
+    let text_cols = width.saturating_sub(6).max(1);
+    let disp = display_text(&text, r.is_aux(), r.kind, &r.runs, 0, true);
+    let exp = expand_tabs(&disp, 4);
+    let len = display_width(&exp);
+    let seg_count = if len == 0 { 1 } else { len.div_ceil(text_cols) };
+
+    if seg_count == 1 {
+        let mut row_buf = String::with_capacity(text.len() + 64);
+        let _ = write_row_segment(
+            &mut row_buf,
+            &text,
+            r.is_aux(),
+            r.kind,
+            r.mov_side,
+            &r.runs,
+            0,
+            usize::MAX,
+            &pfx,
+            false,
+            false,
+            0,
+            true,
+            true,
+            theme,
+        );
+        let plain = strip_ansi(&row_buf);
+        let exp = expand_tabs(&plain, 4);
+        let vis_w = display_width(&exp);
+        out.push_str(&row_buf);
+        if vis_w < width {
+            for _ in 0..(width - vis_w) {
+                out.push(' ');
+            }
+        }
+        out.push_str(SGR_RESET);
+        out.push('\n');
+        return;
+    }
+
+    for s_idx in 0..seg_count {
+        let seg_pfx = if s_idx == 0 { &pfx } else { &cont_pfx };
+        let seg_start = s_idx * text_cols;
+        let seg_end = seg_start + text_cols;
+        let mut row_buf = String::with_capacity(text_cols + 64);
+        let _ = write_row_segment(
+            &mut row_buf,
+            &text,
+            r.is_aux(),
+            r.kind,
+            r.mov_side,
+            &r.runs,
+            seg_start,
+            seg_end,
+            seg_pfx,
+            false,
+            false,
+            0,
+            true,
+            true,
+            theme,
+        );
+        let plain = strip_ansi(&row_buf);
+        let exp = expand_tabs(&plain, 4);
+        let vis_w = display_width(&exp);
+        out.push_str(&row_buf);
+        if vis_w < width {
+            for _ in 0..(width - vis_w) {
+                out.push(' ');
+            }
+        }
+        out.push_str(SGR_RESET);
+        out.push('\n');
+    }
+}
+
+/// Render original source rows with the standard diff row coloring for
+/// their kind and language-derived token runs — the presentation used for
+/// note `original_source_rows` snapshots.
+pub fn render_source_rows(
+    rows: &[OutputRow],
+    theme: &DiffuseTheme,
+    width: usize,
+    styled_prefixes: bool,
+) -> Vec<String> {
+    let mut out = String::with_capacity(rows.len() * 128);
+    for r in rows {
+        render_row_line(&mut out, r, theme, width, styled_prefixes);
+    }
+    out.trim_end_matches('\n')
+        .split('\n')
+        .map(str::to_string)
+        .collect()
+}
+
 /// Render a single file's header bar and colored hunks with a custom note
 /// wrapping width.
 pub fn render_file_diff_with_width(
     file: &OutputFile,

@@ -366,134 +511,16 @@
     for note in &banner_notes {
         emit_note(note, &mut out);
     }
 
-    let render_row = |r: &OutputRow, out: &mut String| {
-        let pfx = if styled_prefixes {
-            styled_prefix(
-                r.kind, r.mov_side, r.group, r.new_line, r.old_line, &r.runs, false, theme,
-            )
-        } else {
-            let plain = prefix_of(r.kind, r.mov_side, r.group, r.new_line, r.old_line, &r.runs);
-            format!("{plain} ")
-        };
-
-        let cont_pfx = if styled_prefixes {
-            "\x1b[38;5;242m      \x1b[39m".to_string()
-        } else {
-            "      ".to_string()
-        };
-
-        let text = r.text();
-
-        if width == 0 {
-            let mut row_buf = String::with_capacity(text.len() + 64);
-            let _ = write_row_segment(
-                &mut row_buf,
-                &text,
-                r.is_aux(),
-                r.kind,
-                r.mov_side,
-                &r.runs,
-                0,
-                usize::MAX,
-                &pfx,
-                false,
-                false,
-                0,
-                true,
-                true,
-                theme,
-            );
-            out.push_str(&row_buf);
-            out.push_str(SGR_RESET);
-            out.push('\n');
-            return;
-        }
-
-        let text_cols = width.saturating_sub(6).max(1);
-        let disp = display_text(&text, r.is_aux(), r.kind, &r.runs, 0, true);
-        let exp = expand_tabs(&disp, 4);
-        let len = display_width(&exp);
-        let seg_count = if len == 0 { 1 } else { len.div_ceil(text_cols) };
-
-        if seg_count == 1 {
-            let mut row_buf = String::with_capacity(text.len() + 64);
-            let _ = write_row_segment(
-                &mut row_buf,
-                &text,
-                r.is_aux(),
-                r.kind,
-                r.mov_side,
-                &r.runs,
-                0,
-                usize::MAX,
-                &pfx,
-                false,
-                false,
-                0,
-                true,
-                true,
-                theme,
-            );
-            let plain = strip_ansi(&row_buf);
-            let exp = expand_tabs(&plain, 4);
-            let vis_w = display_width(&exp);
-            out.push_str(&row_buf);
-            if vis_w < width {
-                for _ in 0..(width - vis_w) {
-                    out.push(' ');
-                }
-            }
-            out.push_str(SGR_RESET);
-            out.push('\n');
-            return;
-        }
-
-        for s_idx in 0..seg_count {
-            let seg_pfx = if s_idx == 0 { &pfx } else { &cont_pfx };
-            let seg_start = s_idx * text_cols;
-            let seg_end = seg_start + text_cols;
-            let mut row_buf = String::with_capacity(text_cols + 64);
-            let _ = write_row_segment(
-                &mut row_buf,
-                &text,
-                r.is_aux(),
-                r.kind,
-                r.mov_side,
-                &r.runs,
-                seg_start,
-                seg_end,
-                seg_pfx,
-                false,
-                false,
-                0,
-                true,
-                true,
-                theme,
-            );
-            let plain = strip_ansi(&row_buf);
-            let exp = expand_tabs(&plain, 4);
-            let vis_w = display_width(&exp);
-            out.push_str(&row_buf);
-            if vis_w < width {
-                for _ in 0..(width - vis_w) {
-                    out.push(' ');
-                }
-            }
-            out.push_str(SGR_RESET);
-            out.push('\n');
-        }
-    };
-
     let mut row_idx = 0;
     if !file.rows.is_empty() && !file.hunks.is_empty() {
         for (hi, h) in file.hunks.iter().enumerate() {
             emit_hunk_divider(hi, h, &mut out);
             for _ in 0..h.rows.len() {
                 if row_idx < file.rows.len() {
                     let r = &file.rows[row_idx];
-                    render_row(r, &mut out);
+                    render_row_line(&mut out, r, theme, width, styled_prefixes);
                     if let Some(notes) = row_notes.get(&row_idx) {
                         for note in notes {
                             emit_note(note, &mut out);
                         }

@@ -503,9 +530,9 @@
             }
         }
         while row_idx < file.rows.len() {
             let r = &file.rows[row_idx];
-            render_row(r, &mut out);
+            render_row_line(&mut out, r, theme, width, styled_prefixes);
             if let Some(notes) = row_notes.get(&row_idx) {
                 for note in notes {
                     emit_note(note, &mut out);
                 }

@@ -513,9 +540,9 @@
             row_idx += 1;
         }
     } else if !file.rows.is_empty() {
         for r in &file.rows {
-            render_row(r, &mut out);
+            render_row_line(&mut out, r, theme, width, styled_prefixes);
             if let Some(notes) = row_notes.get(&row_idx) {
                 for note in notes {
                     emit_note(note, &mut out);
                 }

@@ -525,9 +552,9 @@
     } else {
         for (hi, h) in file.hunks.iter().enumerate() {
             emit_hunk_divider(hi, h, &mut out);
             for r in &h.rows {
-                render_row(r, &mut out);
+                render_row_line(&mut out, r, theme, width, styled_prefixes);
                 if let Some(notes) = row_notes.get(&row_idx) {
                     for note in notes {
                         emit_note(note, &mut out);
                     }
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/markdown.rs</b> <code>(17kB: -31 +38)</code></summary>

```diff
@@ -31,10 +31,11 @@
     pub include_notes: bool,
     /// Include resolved review notes in the markdown output (default: show
     /// active only).
     pub show_resolved_notes: bool,
-    /// Render original source lines captured when review notes were created.
-    pub show_source_lines: bool,
+    /// Render original source rows under review notes as a nested diff code
+    /// block.
+    pub show_source: bool,
     /// Whether to colorize the Markdown output with ANSI escape sequences.
     pub colorize: bool,
     /// Theme used for token colors when `colorize` is enabled.
     pub theme: DiffuseTheme,

@@ -47,9 +48,9 @@
             collapsible: true,
             default_open: true,
             include_notes: true,
             show_resolved_notes: false,
-            show_source_lines: false,
+            show_source: false,
             colorize: false,
             theme: DiffuseTheme::DEFAULT,
         }
     }

@@ -296,43 +297,16 @@
             if rendered_notes == 0 {
                 out.push('\n');
             }
             rendered_notes += 1;
-            let line_info = match note.location.as_line() {
+            let line_info = match crate::core::notes::note_line_span(&note.location) {
                 Some((_, start, end)) if start == end => format!("**Line {}**", start),
                 Some((_, start, end)) => format!("**Lines {}-{}**", start, end),
                 None => "**File**".to_string(),
             };
             let glyph = note.status.glyph();
             push_md_line(&mut out, "> [!NOTE]", options.colorize, &theme);
-            if options.show_source_lines
-                && let Some(ref src) = note.source_lines
             {
-                push_md_line(
-                    &mut out,
-                    &format!("> {glyph} {line_info}:"),
-                    options.colorize,
-                    &theme,
-                );
-                push_md_line(&mut out, &format!("> ```{ext}"), options.colorize, &theme);
-                for src_line in src.lines() {
-                    push_md_line(&mut out, &format!("> {src_line}"), options.colorize, &theme);
-                }
-                push_md_line(&mut out, "> ```", options.colorize, &theme);
-                push_md_line(&mut out, ">", options.colorize, &theme);
-                for text_line in note.text.lines() {
-                    if text_line.is_empty() {
-                        push_md_line(&mut out, ">", options.colorize, &theme);
-                    } else {
-                        push_md_line(
-                            &mut out,
-                            &format!("> {text_line}"),
-                            options.colorize,
-                            &theme,
-                        );
-                    }
-                }
-            } else {
                 let mut lines = note.text.lines();
                 if let Some(first_line) = lines.next() {
                     push_md_line(
                         &mut out,

@@ -360,8 +334,23 @@
                         &theme,
                     );
                 }
             }
+            if options.show_source && !note.original_source_rows.is_empty() {
+                push_md_line(&mut out, ">", options.colorize, &theme);
+                push_md_line(&mut out, "> ```diff", options.colorize, &theme);
+                for row in &note.original_source_rows {
+                    for_each_diff_line(row, |prefix, text| {
+                        push_md_line(
+                            &mut out,
+                            &format!("> {prefix}{text}"),
+                            options.colorize,
+                            &theme,
+                        );
+                    });
+                }
+                push_md_line(&mut out, "> ```", options.colorize, &theme);
+            }
             push_md_line(&mut out, ">", options.colorize, &theme);
         }
 
         // Summary count of resolved notes omitted

@@ -399,8 +388,26 @@
     theme: &'a DiffuseTheme,
     profile: Option<&'a crate::syntax::profile::LangProfile>,
 }
 
+fn for_each_diff_line(row: &crate::core::wire::OutputRow, mut f: impl FnMut(char, String)) {
+    match row.kind {
+        RowKind::Ctx => f(' ', row.new_text()),
+        RowKind::Add => f('+', row.new_text()),
+        RowKind::Del => f('-', row.old_text()),
+        RowKind::Mod => {
+            f('-', row.old_text());
+            f('+', row.new_text());
+        }
+        RowKind::Mov => match row.mov_side {
+            Some(MovSide::Src) => f('-', row.old_text()),
+            Some(MovSide::Tgt) => f('+', row.new_text()),
+            None => {}
+        },
+        RowKind::File | RowKind::Sep => {}
+    }
+}
+
 fn push_md_line(out: &mut String, line: &str, colorize: bool, theme: &DiffuseTheme) {
     if colorize {
         for_each_markdown_token(line, |tok| {
             theme.write_token(tok.color, tok.text, "ctx", None, tok.sgr, out);
```

> [!NOTE]
> 🔄 **Lines 392-398**: Diff row formatter helper function
>

</details>

<details open>
<summary><b>crates/diffuse-render/src/notes.rs</b> <code>(9kB: -102 +89)</code></summary>

```diff
@@ -2,12 +2,16 @@
 //!
 //! Formats inline boxed bubble callouts (`▌███ 💬`, `│`, `╰`) for review
 //! notes attached to code rows or file banners.
 
-use diffuse_core::{notes::NoteStatus, wire::OutputNote};
+use diffuse_core::{
+    notes::NoteStatus,
+    wire::{OutputNote, OutputRow},
+};
 
 use crate::{
     ansi::{Color, ColorExt, FG_RESET, strip_ansi},
+    diff::render_source_rows,
     markdown::{MarkdownLine, markdown_lines, render_markdown_line},
     row::expand_tabs,
     theme::DiffuseTheme,
     width::display_width,

@@ -16,13 +20,19 @@
 /// Default line wrap width for review note callout formatting.
 pub const DEFAULT_CALLOUT_WIDTH: usize = 80;
 
 /// Render the formatted ANSI lines of a single review note callout box.
+///
+/// When `show_source` is set and the note carries `original_source_rows`,
+/// the captured source snapshot is prepended above the callout box, rendered
+/// with the standard diff row coloring for each row's kind and language
+/// token runs, mimicking the original selected text placement when the note was
+/// created.
 pub fn render_note_callout_lines(
     status: NoteStatus,
     text: &str,
-    source_lines: Option<&str>,
-    show_source_lines: bool,
+    source_rows: &[OutputRow],
+    show_source: bool,
     syntax_on: bool,
     theme: &DiffuseTheme,
     width: usize,
 ) -> Vec<String> {

@@ -49,73 +59,62 @@
     let final_prefix = format!(
         "{note_bg}{stripe_fg}{STRIPE_LEFT}{gutter_fg}{BAND_BLOCK}{BAND_BLOCK}{BAND_BLOCK}{fg_reset} {glyph_fg}╰  {fg_reset}"
     );
 
-    let full_text = if show_source_lines && let Some(src) = source_lines {
-        let mut s = String::new();
-        s.push_str("```\n");
-        s.push_str(src);
-        if !src.ends_with('\n') {
-            s.push('\n');
-        }
-        s.push_str("```\n\n");
-        s.push_str(text);
-        s
-    } else {
-        text.to_string()
-    };
-
-    let lines = markdown_lines(&full_text, text_cols);
+    let lines = markdown_lines(text, text_cols);
     let lines = if lines.is_empty() {
         vec![MarkdownLine { runs: Vec::new() }]
     } else {
         lines
     };
 
+    let mut rendered = Vec::new();
+    if show_source && !source_rows.is_empty() {
+        rendered.extend(render_source_rows(source_rows, theme, width, true));
+    }
+
     let total = lines.len();
-    lines
-        .iter()
-        .enumerate()
-        .map(|(visual_idx, line)| {
-            let is_last = visual_idx + 1 == total;
-            let prefix = match visual_idx {
-                0 => first_prefix.as_str(),
-                _ if total > 1 && is_last => final_prefix.as_str(),
-                _ => line_prefix.as_str(),
+    rendered.extend(lines.iter().enumerate().map(|(visual_idx, line)| {
+        let is_last = visual_idx + 1 == total;
+        let prefix = match visual_idx {
+            0 => first_prefix.as_str(),
+            _ if total > 1 && is_last => final_prefix.as_str(),
+            _ => line_prefix.as_str(),
+        };
+        let mut rendered = render_markdown_line(line, prefix, syntax_on, theme);
+        if is_last && width > 0 {
+            let plain = strip_ansi(&rendered);
+            let exp = expand_tabs(&plain, 4);
+            let vis_w = display_width(&exp);
+            let rem = vis_w % width;
+            let pad = if rem == 0 && vis_w > 0 {
+                0
+            } else {
+                width - rem
             };
-            let mut rendered = render_markdown_line(line, prefix, syntax_on, theme);
-            if is_last && width > 0 {
-                let plain = strip_ansi(&rendered);
-                let exp = expand_tabs(&plain, 4);
-                let vis_w = display_width(&exp);
-                let rem = vis_w % width;
-                let pad = if rem == 0 && vis_w > 0 {
-                    0
-                } else {
-                    width - rem
-                };
-                for _ in 0..pad {
-                    rendered.push(' ');
-                }
+            for _ in 0..pad {
+                rendered.push(' ');
             }
-            rendered
-        })
-        .collect()
+        }
+        rendered
+    }));
+
+    rendered
 }
 
 /// Render the formatted ANSI lines of an [`OutputNote`].
 pub fn render_output_note_callout(
     note: &OutputNote,
-    show_source_lines: bool,
+    show_source: bool,
     syntax_on: bool,
     theme: &DiffuseTheme,
     width: usize,
 ) -> Vec<String> {
     render_note_callout_lines(
         note.status,
         &note.text,
-        note.source_lines.as_deref(),
-        show_source_lines,
+        &note.original_source_rows,
+        show_source,
         syntax_on,
         theme,
         width,
     )

@@ -130,16 +129,16 @@
     fn test_render_note_callout_statuses() {
         let theme = DiffuseTheme::DEFAULT;
 
         let open =
-            render_note_callout_lines(NoteStatus::Open, "open note", None, false, true, &theme, 80);
+            render_note_callout_lines(NoteStatus::Open, "open note", &[], false, true, &theme, 80);
         assert_eq!(open.len(), 1);
         assert!(strip_ansi(&open[0]).contains("▌███ 💬 open note"));
 
         let in_progress = render_note_callout_lines(
             NoteStatus::InProgress,
             "working on it",
-            None,
+            &[],
             false,
             true,
             &theme,
             80,

@@ -149,9 +148,9 @@
 
         let resolved = render_note_callout_lines(
             NoteStatus::Resolved,
             "fixed now",
-            None,
+            &[],
             false,
             true,
             &theme,
             80,

@@ -163,10 +162,9 @@
     #[test]
     fn test_render_note_callout_multiline_prefixes() {
         let theme = DiffuseTheme::DEFAULT;
         let note = "- line one\n- line two\n- line three";
-        let lines =
-            render_note_callout_lines(NoteStatus::Open, note, None, false, true, &theme, 80);
+        let lines = render_note_callout_lines(NoteStatus::Open, note, &[], false, true, &theme, 80);
         assert_eq!(lines.len(), 3);
         let plain: Vec<_> = lines.iter().map(|l| strip_ansi(l).to_string()).collect();
         assert!(plain[0].starts_with("▌███ 💬 • line one"));
         assert!(plain[1].starts_with("▌███ │  • line two"));

@@ -175,99 +173,84 @@
 
     #[test]
     fn test_render_note_callout_empty_text() {
         let theme = DiffuseTheme::DEFAULT;
-        let lines = render_note_callout_lines(NoteStatus::Open, "", None, false, true, &theme, 80);
+        let lines = render_note_callout_lines(NoteStatus::Open, "", &[], false, true, &theme, 80);
         assert_eq!(lines.len(), 1);
         let plain = strip_ansi(&lines[0]);
         assert!(plain.starts_with("▌███ 💬 "));
         assert_eq!(crate::width::display_width(&plain), 80);
     }
 
-    #[test]
-    fn test_render_note_callout_show_source_lines() {
-        let theme = DiffuseTheme::DEFAULT;
-        // Without trailing newline
-        let lines_no_nl = render_note_callout_lines(
-            NoteStatus::Open,
-            "note text",
-            Some("let a = 1;"),
-            true,
-            true,
-            &theme,
-            80,
-        );
-        let plain_no_nl = lines_no_nl
-            .iter()
-            .map(|l| strip_ansi(l).to_string())
-            .collect::<Vec<_>>()
-            .join("\n");
-        assert!(plain_no_nl.contains("let a = 1;"));
-        assert!(plain_no_nl.contains("note text"));
-
-        // With trailing newline
-        let lines_nl = render_note_callout_lines(
-            NoteStatus::Open,
-            "note text",
-            Some("let a = 1;\n"),
-            true,
-            true,
-            &theme,
-            80,
-        );
-        let plain_nl = lines_nl
-            .iter()
-            .map(|l| strip_ansi(l).to_string())
-            .collect::<Vec<_>>()
-            .join("\n");
-        assert!(plain_nl.contains("let a = 1;"));
-        assert!(plain_nl.contains("note text"));
-
-        // With show_source_lines = false
-        let lines_hidden = render_note_callout_lines(
-            NoteStatus::Open,
-            "note text",
-            Some("let a = 1;"),
-            false,
-            true,
-            &theme,
-            80,
-        );
-        let plain_hidden = lines_hidden
-            .iter()
-            .map(|l| strip_ansi(l).to_string())
-            .collect::<Vec<_>>()
-            .join("\n");
-        assert!(!plain_hidden.contains("let a = 1;"));
-        assert!(plain_hidden.contains("note text"));
-    }
-
     #[test]
     fn test_render_output_note_callout() {
         let theme = DiffuseTheme::DEFAULT;
         let out_note = OutputNote {
             id: "test-note".to_string(),
             file: "foo.rs".to_string(),
-            location: diffuse_core::notes::NoteLocation::line(diffuse_core::notes::Side::New, 1, 1),
+            location: diffuse_core::notes::NoteLocation::line(
+                diffuse_core::notes::DiffCoord::new_side(1),
+            ),
             text: "test note content".to_string(),
             created_at: 100,
             runs: vec![],
-            line_hash: None,
+            content_hash: None,
             status: NoteStatus::Open,
-            source_lines: None,
+            original_source_rows: Vec::new(),
         };
         let lines = render_output_note_callout(&out_note, false, true, &theme, 80);
         assert_eq!(lines.len(), 1);
         assert!(strip_ansi(&lines[0]).contains("▌███ 💬 test note content"));
     }
 
+    #[test]
+    fn test_render_note_callout_prepends_source_rows() {
+        let theme = DiffuseTheme::DEFAULT;
+        let rows = vec![diffuse_core::wire::OutputRow {
+            kind: diffuse_core::parse::RowKind::Add,
+            mov_side: None,
+            new_line: Some(2),
+            old_line: None,
+            runs: vec![diffuse_core::wire::OutputRun::new(
+                diffuse_core::merge::RunKind::Add,
+                "let x = 42;".to_string(),
+            )],
+            wholesale: false,
+            group: None,
+        }];
+
+        // Hidden: only the callout box.
+        let hidden =
+            render_note_callout_lines(NoteStatus::Open, "note", &rows, false, true, &theme, 80);
+        assert_eq!(hidden.len(), 1);
+        assert!(!strip_ansi(&hidden[0]).contains("let x = 42;"));
+
+        // Shown: snapshot rows appear *above* the callout box mimicking original code
+        // placement.
+        let shown =
+            render_note_callout_lines(NoteStatus::Open, "note", &rows, true, true, &theme, 80);
+        assert_eq!(shown.len(), 2);
+        let src_plain = strip_ansi(&shown[0]);
+        assert!(
+            src_plain.contains('+'),
+            "add row renders with its sign: {src_plain:?}"
+        );
+        assert!(src_plain.contains("let x = 42;"));
+
+        let note_plain = strip_ansi(&shown[1]);
+        assert!(
+            note_plain.contains("💬 note"),
+            "callout box follows beneath the original source lines: {note_plain:?}"
+        );
+    }
+
     #[test]
     fn test_render_note_callout_multiline_pads_last_line_to_width() {
         let theme = DiffuseTheme::DEFAULT;
         let note = "- line one\n- line two";
         let width = 80;
         let lines =
-            render_note_callout_lines(NoteStatus::Open, note, None, false, true, &theme, width);
+            render_note_callout_lines(NoteStatus::Open, note, &[], false, true, &theme, width);
         assert_eq!(lines.len(), 2);
 
         let first_plain = strip_ansi(&lines[0]);
         assert!(crate::width::display_width(&first_plain) < width);

@@ -281,9 +264,9 @@
         let theme = DiffuseTheme::DEFAULT;
         let note = "single line";
         let width = 80;
         let lines =
-            render_note_callout_lines(NoteStatus::Open, note, None, false, true, &theme, width);
+            render_note_callout_lines(NoteStatus::Open, note, &[], false, true, &theme, width);
         assert_eq!(lines.len(), 1);
 
         let plain = strip_ansi(&lines[0]);
         assert_eq!(crate::width::display_width(&plain), width);
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app.rs</b> <code>(17kB: -4 +5)</code></summary>

```diff
@@ -67,9 +67,10 @@
     pub status_message: Option<(String, bool, Instant)>,
     pub viewport_height: usize,
     pub screen_height: usize,
     pub show_resolved_notes: bool,
-    pub show_source_lines: bool,
+    /// Whether note callouts display the note's original source snapshot.
+    pub show_note_source: bool,
     pub notes: NotesDB,
     pub notes_path: PathBuf,
     pub hunk_starts: Vec<HunkStart>,
     hunk_meta: Vec<Vec<HunkMeta>>,

@@ -175,9 +176,9 @@
             status_message: None,
             viewport_height: 20,
             screen_height: 24,
             show_resolved_notes: false,
-            show_source_lines: false,
+            show_note_source: false,
             notes: loaded_notes,
             notes_path,
             hunk_starts,
             hunk_meta,

@@ -229,10 +230,10 @@
         self.show_resolved_notes = show_resolved;
         self
     }
 
-    pub fn with_show_source_lines(mut self, show_source: bool) -> Self {
-        self.show_source_lines = show_source;
+    pub fn with_show_note_source(mut self, show_source: bool) -> Self {
+        self.show_note_source = show_source;
         self
     }
 
     /// Set the review target, synchronizing repo, notes_key, repo_root,
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/command.rs</b> <code>(1.8kB: -1 +1)</code></summary>

```diff
@@ -63,9 +63,9 @@
     CancelNoteDraft,
     DeleteNote,
     CycleNoteStatus,
     ToggleShowResolvedNotes,
-    ToggleShowSourceLines,
+    ToggleShowNoteSource,
 
     // --- Mouse & Layout Interaction ---
     MouseClick {
         row: usize,
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/event.rs</b> <code>(14kB: -1 +1)</code></summary>

```diff
@@ -281,9 +281,9 @@
             state.execute(TuiCommand::ToggleTheme);
         }
 
         (KeyModifiers::SHIFT, KeyCode::Char('S')) => {
-            state.execute(TuiCommand::ToggleShowSourceLines);
+            state.execute(TuiCommand::ToggleShowNoteSource);
         }
         (KeyModifiers::NONE, KeyCode::Char('u')) => {
             state.execute(TuiCommand::Unstage);
         }
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/lib.rs</b> <code>(17kB: -1 +1)</code></summary>

```diff
@@ -167,9 +167,9 @@
         .with_target(target)
         .with_repo_context(repo_root.clone(), git_revs, staged)
         .with_expand_lines(expand_lines)
         .with_show_resolved_notes(show_resolved)
-        .with_show_source_lines(show_source);
+        .with_show_note_source(show_source);
     state.enable_async_on_demand();
 
     let (fs_tx, fs_rx) = mpsc::channel();
     let watch_repo = !state.target.is_range() && !repo_root.as_os_str().is_empty();
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/types.rs</b> <code>(4.6kB ➞ 5kB: -4 +30)</code></summary>

```diff
@@ -1,14 +1,40 @@
 //! TUI Domain Types — selection, navigation coordinates, and flat visual row
 //! models.
 
-/// A contiguous line selection within a file.
+use diffuse_core::{notes::DiffCoord, wire::OutputRow};
+
+/// A contiguous line selection within a file, bounded by diff-row
+/// coordinates in display order. Each bound carries both the old and new
+/// line numbers when the selected rows provide them.
 #[derive(Clone, Copy, Debug, PartialEq, Eq)]
 pub struct Selection {
     pub file_idx: usize,
-    pub start: u32,
-    pub end: u32,
-    pub side_is_new: bool,
+    pub start: DiffCoord,
+    pub end: DiffCoord,
+}
+
+impl Selection {
+    /// Whether a row lies within this selection span.
+    ///
+    /// Delegates to [`DiffCoord::row_in_span`].
+    #[inline]
+    #[must_use]
+    pub fn contains_row(&self, row: &OutputRow) -> bool {
+        DiffCoord::row_in_span(row, self.start, self.end)
+    }
+
+    /// `file:old 12-new 15`-style location label for the selection span
+    /// (plain numbers on the new side, `old` prefix only for pre-image
+    /// coordinates).
+    #[must_use]
+    pub fn loc_label(&self, file_path: &str) -> String {
+        if self.start == self.end {
+            format!("{file_path}:{}", self.start.label())
+        } else {
+            format!("{file_path}:{}-{}", self.start.label(), self.end.label())
+        }
+    }
 }
 
 /// Snapshot of cursor position, coordinate anchor, and vertical screen offset
 /// used to retain exact viewport position across full or granular diff reloads.
```

> [!NOTE]
> 💬 **File**: Deletion range: legacy start/end u32 fields removed (edited)
>

</details>

<details open>
<summary><b>crates/diffuse-tui/tests/app_integration.rs</b> <code>(25kB: -4 +8)</code></summary>

```diff
@@ -266,9 +266,13 @@
     state.move_down();
     let sel = state
         .compute_selection()
         .expect("anchor over coordinate rows must yield selection");
-    assert!(sel.start < sel.end);
+    assert!(
+        sel.start.new_line_num.map(|n| n.get()) < sel.end.new_line_num.map(|n| n.get())
+            || sel.start.old_line_num.map(|n| n.get()) < sel.end.old_line_num.map(|n| n.get()),
+        "range must span two rows"
+    );
 
     let frame = state.render_frame(100, 30);
     assert!(
         frame.contains("\x1b[48;5;235m"),

@@ -302,9 +306,9 @@
     );
 
     let file = state.current_file().unwrap().path.clone();
     state.note_draft = Some("review this".into());
-    state.commit_note_draft();
+    state.commit_note_draft().expect("note commit must succeed");
     assert!(state.note_draft.is_none());
     assert_eq!(notes_for_file(&state.notes, "test_repo", &file).count(), 1);
     let frame = state.render_frame(100, 30);
     assert!(frame.contains("💬"), "committed note must show callout");

@@ -328,9 +332,9 @@
     .with_notes_key("test_repo@abc123".into());
 
     let file = state.current_file().unwrap().path.clone();
     state.note_draft = Some("head-scoped note".into());
-    state.commit_note_draft();
+    state.commit_note_draft().expect("note commit must succeed");
 
     // Visible under the scoped key, invisible under the bare repo name or
     // any other head; the display name stays human-readable.
     assert_eq!(

@@ -733,9 +737,9 @@
     );
     state.note_draft = Some(
         "renders the identical golden (the extension's golden walk's rust leg \u{2014} \u{2705} passed); A/B on the real repo with a fairly long trailing tail to push past the edge".into(),
     );
-    state.commit_note_draft();
+    state.commit_note_draft().expect("note commit must succeed");
     let frame = state.render_frame(100, 30);
     assert!(frame.contains("\u{2705}"));
     for (i, line) in frame.lines().enumerate() {
         let vw = visible_width(line);
```

</details>

<details open>
<summary><b>crates/diffuse/src/lib.rs</b> <code>(4.5kB: -3 +3)</code></summary>

```diff
@@ -55,9 +55,9 @@
 pub use diffuse_core::{
     DEFAULT_CLUSTER_BANDWIDTH_MIN, DEFAULT_CLUSTER_BANDWIDTH_SLACK, DEFAULT_CLUSTER_BUDGET,
     DEFAULT_CLUSTER_PRODUCT_CAP, DEFAULT_CONTEXT_LINES, DEFAULT_EXPAND_LINES,
     DEFAULT_TOKEN_PRODUCT_CAP, ENGINE_CONTEXT, LineHash, NoteStatus, NotesDB, PipelineInput,
-    PipelineOptions, Repo, ReviewNote, ReviewTarget, ReviewTargetNotesExt, RevisionRange, Side,
+    PipelineOptions, Repo, ReviewNote, ReviewTarget, ReviewTargetNotesExt, RevisionRange,
     notes::{add_note, default_notes_path, load_notes, save_notes},
     parse::{Hunk, Row, RowKind},
     pipeline::{run_pipeline, run_pipeline_full},
     wire::{OutputFile, OutputHunk, OutputRow, OutputRun, PipelineOutput},

@@ -79,9 +79,9 @@
     pub use diffuse_core::{
         DEFAULT_CLUSTER_BANDWIDTH_MIN, DEFAULT_CLUSTER_BANDWIDTH_SLACK, DEFAULT_CLUSTER_BUDGET,
         DEFAULT_CLUSTER_PRODUCT_CAP, DEFAULT_CONTEXT_LINES, DEFAULT_EXPAND_LINES,
         DEFAULT_TOKEN_PRODUCT_CAP, ENGINE_CONTEXT, LineHash, NoteStatus, NotesDB, PipelineInput,
-        PipelineOptions, Repo, ReviewNote, ReviewTarget, ReviewTargetNotesExt, RevisionRange, Side,
+        PipelineOptions, Repo, ReviewNote, ReviewTarget, ReviewTargetNotesExt, RevisionRange,
         merge::RunKind,
         notes::{add_note, default_notes_path, load_notes, save_notes},
         parse::{Hunk, Row, RowKind},
         pipeline::{run_pipeline, run_pipeline_full},

@@ -92,9 +92,9 @@
         ansi::{SGR_RESET, strip_ansi},
         default_theme, detect_terminal_width, render_file_diff, render_file_diff_with_width,
         render_file_markdown, render_markdown_output, render_pipeline_output,
         render_pipeline_output_with_width, render_raw_file_diff, render_raw_file_diff_with_width,
-        render_raw_pipeline_output, render_raw_pipeline_output_with_width,
+        render_raw_pipeline_output, render_raw_pipeline_output_with_width, render_source_rows,
     };
     pub use diffuse_syntax::{TokenColor, profile::LangProfile, registry::lang_profile};
     pub use diffuse_tui::{run_interactive_tui, run_tui};
 }
```

</details>

<details open>
<summary><b>crates/diffuse/src/main.rs</b> <code>(71kB ➞ 69kB: -118 +45)</code></summary>

```diff
@@ -136,16 +136,16 @@
 Markdown output."
     )]
     all: bool,
 
-    /// Show original source lines captured when creating notes in diff, JSON,
+    /// Show original source rows captured when creating notes in diff, JSON,
     /// or Markdown output.
     #[arg(
         long,
         global = true,
         help_heading = "Review Notes",
-        help = "Show original captured source lines alongside notes",
-        long_help = "Display the original source lines snapshot captured when each review \
+        help = "Show each note's original source rows alongside notes",
+        long_help = "Display the original source rows snapshot captured when each review \
 note was created, preserving original context across code refactors."
     )]
     show_source: bool,
 

@@ -522,14 +522,14 @@
             long_help = "Include all notes (open, in-progress, and resolved) in output."
         )]
         all: bool,
 
-        /// Show original source lines captured when creating notes.
+        /// Show original source rows captured when creating notes.
         #[arg(
             long,
             help_heading = "Review Notes",
-            help = "Display original source lines snapshot alongside notes",
-            long_help = "Display the original source lines captured when each review note was created."
+            help = "Display original source rows snapshot alongside notes",
+            long_help = "Display the original source rows captured when each review note was created."
         )]
         show_source: bool,
     },
 

@@ -541,9 +541,9 @@
   💬 Open        Standard pending review feedback
   🔄 InProgress  Feedback currently being addressed (counts as active)
   ✅ Resolved    Completed feedback (hidden by default)
 
-Notes also capture original source line snapshots, support threaded \
+Notes also capture original source row snapshots, support threaded \
 quoted replies, and can be inspected in terminal, JSON, or Markdown formats.",
         after_help = "TYPICAL USAGE & EXAMPLES:
     diffuse notes                          List active (open & in-progress) notes
     diffuse notes --all                    List all notes including resolved

@@ -566,9 +566,9 @@
   💬 Open        Standard pending review feedback
   🔄 InProgress  Feedback currently being addressed (counts as active)
   ✅ Resolved    Completed feedback (hidden by default)
 
-Notes also capture original source line snapshots, support threaded \
+Notes also capture original source row snapshots, support threaded \
 quoted replies, and can be inspected in terminal, JSON, or Markdown formats.",
     after_help = "TYPICAL USAGE & EXAMPLES:
     diffuse notes                          List active (open & in-progress) notes
     diffuse notes --all                    List all notes including resolved

@@ -701,10 +701,10 @@
         /// Show original source lines captured when creating the notes
         #[arg(
             long,
             help_heading = "Display Options",
-            help = "Show original source lines captured when creating the notes",
-            long_help = "Print the exact original source code snippet captured when each review note was created."
+            help = "Show the original source rows captured when creating the notes",
+            long_help = "Print the exact original source rows captured when each review note was created, rendered with standard diff coloring."
         )]
         show_source: bool,
 
         /// Emit notes as JSON

@@ -731,111 +731,60 @@
     #[command(
         alias = "create",
         alias = "new",
         about = "Create a new review note",
-        long_about = "Create a new review note anchored to a specific file and line range. \
-Original source code under the selection is automatically captured from disk \
-(for post-image changes) or git HEAD (for pre-image changes), or can be supplied \
-explicitly via --source.\n\n\
-Coordinates can be specified in standard syntax:
-  - 'path/file.rs:42' (single line 42)
-  - 'path/file.rs:10-25' (lines 10 through 25)
-  - 'path/file.rs 10 25' (positional start and end)
-  - '-f path/file.rs -l 10 -e 25' (explicit flags)",
+        long_about = "Create a new review note anchored to diff coordinates on a file. \
+Coordinates may be given as a target (`file.rs:17` on the new side), via `--new` \
+(post-image line or range; alias `--line`), or via `--old` (pre-image line or \
+range). When both `--old` and `--new` are given, they must locate the same diff \
+row(s).\n\n\
+The note stores the exact diff rows it was created against, so it re-anchors to \
+those rows and never drifts when the diff changes.",
         after_help = "TYPICAL USAGE & EXAMPLES:
-    diffuse notes add src/lib.rs:42 \"Fix typo in doc comment\"
-    diffuse notes add src/lib.rs:10-25 \"Refactor into helper method\"
-    diffuse notes add src/lib.rs 10 25 \"Positional range syntax\"
-    diffuse notes add -f src/lib.rs -l 10 -e 25 -m \"Flag-based syntax\"
-    diffuse notes add src/lib.rs:42 --side old \"Comment on pre-image deletion\"
-    diffuse notes add src/lib.rs:42 --old \"Shorthand for pre-image\"
-    diffuse notes add src/lib.rs:42 --source \"let x = 1;\" -m \"Explicit source lines\"
-    diffuse notes add src/lib.rs:42 --no-source -m \"Omit source capture\"
-    diffuse notes add src/lib.rs:42 --status in-progress -m \"Start as in-progress\"
-    echo \"Detailed comment\" | diffuse notes add src/lib.rs:42"
+    diffuse notes create src/lib.rs:42 \"Fix typo in doc comment\"
+    diffuse notes create src/lib.rs:10-25 \"Refactor into helper method\"
+    diffuse notes create src/lib.rs --new 12 \"New-side line 12\"
+    diffuse notes create src/lib.rs --line 12 \"--line is an alias for --new\"
+    diffuse notes create src/lib.rs --old 15 \"Pre-image line 15 (deletion)\"
+    diffuse notes create src/lib.rs --old 14 --new 15 \"Both sides of a modification\"
+    diffuse notes create src/lib.rs --new 10-25 \"Range on the new side\"
+    diffuse notes create src/lib.rs:42 --status in-progress -m \"Start as in-progress\"
+    echo \"Detailed comment\" | diffuse notes create src/lib.rs:42"
     )]
     Add {
-        /// Target file path, optionally with line range (e.g. `src/lib.rs`,
-        /// `src/lib.rs:42`, `src/lib.rs:42-45`)
+        /// Target file path, optionally with new-side coordinates (e.g.
+        /// `src/lib.rs`, `src/lib.rs:42`, `src/lib.rs:10-25`)
         #[arg(
             value_name = "TARGET",
             value_hint = clap::ValueHint::AnyPath,
             help_heading = "Target & Coordinates",
-            help = "Target file path or coordinate (e.g. 'src/lib.rs:42', 'src/lib.rs:10-25')"
+            help = "Target file path or new-side coordinate (e.g. 'src/lib.rs:42', 'src/lib.rs:10-25')"
         )]
         target: Option<String>,
 
-        /// Starting line number (if not given in target, e.g. `diffuse notes
-        /// add file.rs 42`)
-        #[arg(
-            short = 'l',
-            long = "line",
-            alias = "start",
-            value_name = "LINE",
-            help_heading = "Target & Coordinates",
-            help = "Starting line number (1-indexed)",
-            long_help = "Starting line number of the note range (1-indexed)."
-        )]
-        line: Option<u32>,
-
-        /// Ending line number (defaults to starting line number)
-        #[arg(
-            short = 'e',
-            long = "end",
-            value_name = "LINE",
-            help_heading = "Target & Coordinates",
-            help = "Ending line number (defaults to starting line)",
-            long_help = "Ending line number of the note range (1-indexed, inclusive). Defaults to starting line."
-        )]
-        end: Option<u32>,
-
-        /// Optional second positional argument: starting line number or note
-        /// message
-        #[arg(
-            value_name = "LINE_OR_MESSAGE",
-            help_heading = "Target & Coordinates",
-            help = "Second positional argument (starting line number or note message)"
-        )]
-        pos2: Option<String>,
-
-        /// Optional third positional argument: ending line number or note
-        /// message
-        #[arg(
-            value_name = "END_LINE_OR_MESSAGE",
-            help_heading = "Target & Coordinates",
-            help = "Third positional argument (ending line number or note message)"
-        )]
-        pos3: Option<String>,
-
-        /// Target file path via flag
-        #[arg(
-            short = 'f',
-            long = "file",
-            value_name = "FILE",
-            value_hint = clap::ValueHint::FilePath,
-            help_heading = "Target & Coordinates",
-            help = "Target file path (alternative to positional TARGET)"
-        )]
-        file: Option<String>,
-
-        /// Side of the diff: 'new' (default, post-image) or 'old' (pre-image)
+        /// Pre-image (old-side) line or range: `N` or `N-M`
         #[arg(
             long,
-            value_name = "SIDE",
-            default_value = "new",
+            value_name = "OLD",
             help_heading = "Target & Coordinates",
-            help = "Side of the diff: 'new' (post-image) or 'old' (pre-image)",
-            long_help = "Side of the diff to attach the note to: 'new' (default, post-image) or 'old' (pre-image deletion)."
+            help = "Pre-image (old-side) line or range: 'N' or 'N-M'",
+            long_help = "Pre-image (old-side) coordinates the note anchors to. Either a single line \
+number or an inclusive range 'N-M'. May be combined with --new only when both locate the same diff rows."
         )]
-        side: String,
+        old: Option<String>,
 
-        /// Shorthand for `--side old`
+        /// Post-image (new-side) line or range: `N` or `N-M`
         #[arg(
             long,
+            alias = "line",
+            value_name = "NEW",
             help_heading = "Target & Coordinates",
-            help = "Shorthand for '--side old' (pre-image deletion side)"
+            help = "Post-image (new-side) line or range: 'N' or 'N-M' (alias: --line)",
+            long_help = "Post-image (new-side) coordinates the note anchors to. Either a single line \
+number or an inclusive range 'N-M'. Alias: --line. May be combined with --old only when both locate \
+the same diff rows."
         )]
-        old: bool,
+        new: Option<String>,
 
         /// Note text message (if omitted, reads from stdin)
         #[arg(
             short = 'm',

@@ -854,28 +803,8 @@
             help = "Trailing note text message argument"
         )]
         text: Option<String>,
 
-        /// Explicitly provide the original source lines
-        #[arg(
-            long = "source",
-            alias = "source-lines",
-            value_name = "CODE",
-            help_heading = "Message Content",
-            help = "Explicit original source lines to record with note",
-            long_help = "Explicit source code text to snapshot with the note. Overrides disk synthesis."
-        )]
-        source: Option<String>,
-
-        /// Do not capture or synthesize original source lines
-        #[arg(
-            long,
-            help_heading = "Message Content",
-            help = "Do not capture or synthesize original source lines",
-            long_help = "Suppress capturing or synthesizing source lines for this review note."
-        )]
-        no_source: bool,
-
         /// Initial status of the note: 'open' (default), 'in-progress', or
         /// 'resolved'
         #[arg(
             long,

@@ -1091,10 +1020,8 @@
     note: Option<ReviewNote>,
     #[serde(default)]
     file: Option<String>,
     #[serde(default)]
-    side: Option<Side>,
-    #[serde(default)]
     start: Option<u32>,
     #[serde(default)]
     end: Option<u32>,
     #[serde(default)]

@@ -1605,9 +1532,9 @@
             let md_opts = MarkdownOptions {
                 colorize: md_colorize,
                 theme,
                 show_resolved_notes: show_resolved,
-                show_source_lines: show_source,
+                show_source,
                 ..MarkdownOptions::default()
             };
             let md = render_markdown_output(&out, &md_opts);
             let mut stdout = io::stdout().lock();

@@ -1792,9 +1719,9 @@
     let md_opts = MarkdownOptions {
         colorize: md_colorize,
         theme,
         show_resolved_notes: show_resolved,
-        show_source_lines: show_source,
+        show_source,
         ..MarkdownOptions::default()
     };
 
     match payload {
```

</details>

<details open>
<summary><b>crates/diffuse/src/main_tests.rs</b> <code>(26kB ➞ 28kB: -16 +70)</code></summary>

```diff
@@ -5,9 +5,9 @@
 use diffuse::prelude::*;
 
 use super::{Args, SubCommand, route_mode};
 
-use diffuse::core::notes::{NoteLocation, Side};
+use diffuse::core::notes::NoteLocation;
 
 #[test]
 fn extension_json_payload_is_json_mode() {
     // The pi extension pipes a JSON payload with no git args.

@@ -262,12 +262,11 @@
     let mut db = std::collections::HashMap::new();
     let note = ReviewNote {
         id: "note-1".into(),
         file: "test.rs".into(),
-        location: NoteLocation::line(Side::New, 2, 2),
+        location: NoteLocation::line(diffuse::core::notes::DiffCoord::new_side(2)),
         text: "piped note".into(),
         created_at: 1000,
-        line_hash: None,
         ..Default::default()
     };
     add_note(&mut db, "some_repo@commit", note);
     save_notes(&notes_path, &db).unwrap();

@@ -299,12 +298,11 @@
     // 3. addNote in standalone mode without notes_file is a no-op
     let new_note = ReviewNote {
         id: "note-2".into(),
         file: "test.rs".into(),
-        location: NoteLocation::line(Side::New, 3, 3),
+        location: NoteLocation::line(diffuse::core::notes::DiffCoord::new_side(3)),
         text: "another note".into(),
         created_at: 1002,
-        line_hash: None,
         ..Default::default()
     };
     let input_add_no_file = super::Input {
         action: Some("addNote".into()),

@@ -349,23 +347,22 @@
 }
 
 #[test]
 fn test_json_protocol_note_status_and_reply_actions() {
-    use diffuse::core::notes::{NoteStatus, ReviewNote, Side, load_notes, save_notes};
+    use diffuse::core::notes::{NoteStatus, ReviewNote, load_notes, save_notes};
 
     let tmp = tempfile::NamedTempFile::new().unwrap();
     let notes_path = tmp.path().to_path_buf();
 
     let mut db = std::collections::HashMap::new();
     let note = ReviewNote {
         id: "note-abc".into(),
         file: "src/main.rs".into(),
-        location: NoteLocation::line(Side::New, 5, 5),
+        location: NoteLocation::line(diffuse::core::notes::DiffCoord::new_side(5)),
         text: "Please refactor".into(),
         created_at: 1000,
-        line_hash: None,
         status: NoteStatus::Open,
-        source_lines: None,
+        ..Default::default()
     };
     diffuse::core::notes::add_note(&mut db, "repo1", note);
     save_notes(&notes_path, &db).unwrap();
 

@@ -373,9 +370,8 @@
     let base_input = super::Input {
         action: None,
         note: None,
         file: None,
-        side: None,
         start: None,
         end: None,
         diff: "diff --git a/src/main.rs b/src/main.rs\n--- a/src/main.rs\n+++ b/src/main.rs\n@@ -1,1 +1,1 @@\n-old\n+new\n".into(),
         new_content: None,

@@ -532,21 +528,22 @@
         "add",
         "src/lib.rs:10-20",
         "-m",
         "hello",
-        "--source",
-        "code",
+        "--old",
+        "9-19",
     ])
     .unwrap();
     if let Some(SubCommand::Notes(notes)) = args.command {
         assert!(matches!(
             notes.action,
             Some(NotesAction::Add {
                 target: Some(ref t),
                 message: Some(ref msg),
-                source: Some(ref src),
+                old: Some(ref old),
+                new: None,
                 ..
-            }) if t == "src/lib.rs:10-20" && msg == "hello" && src == "code"
+            }) if t == "src/lib.rs:10-20" && msg == "hello" && old == "9-19"
         ));
     } else {
         panic!("expected Notes subcommand");
     }

@@ -555,8 +552,9 @@
         "diffuse",
         "notes",
         "create",
         "src/lib.rs",
+        "--line",
         "15",
         "-m",
         "hello",
     ])

@@ -565,11 +563,11 @@
         assert!(matches!(
             notes.action,
             Some(NotesAction::Add {
                 target: Some(ref t),
-                pos2: Some(ref p2),
+                new: Some(ref new),
                 ..
-            }) if t == "src/lib.rs" && p2 == "15"
+            }) if t == "src/lib.rs" && new == "15"
         ));
     } else {
         panic!("expected Notes subcommand");
     }

@@ -813,4 +811,60 @@
 
     let args_no_watch = Args::try_parse_from(["diffuse", "--no-watch"]).unwrap();
     assert!(args_no_watch.no_watch);
 }
+
+#[test]
+fn test_relocate_span_interleaved_rows() {
+    use diffuse::core::{
+        parse::{RowKind, RunKind},
+        wire::{OutputRow, OutputRun},
+    };
+
+    let mk_row = |kind: RowKind, old: Option<u32>, new: Option<u32>, text: &str| OutputRow {
+        kind,
+        mov_side: None,
+        old_line: old,
+        new_line: new,
+        runs: vec![OutputRun::new(RunKind::Ctx, text.to_string())],
+        wholesale: false,
+        group: None,
+    };
+
+    let rows = [
+        mk_row(RowKind::Ctx, Some(10), Some(10), "common line 10"),
+        mk_row(RowKind::Del, Some(11), None, "deleted line 11"),
+        mk_row(RowKind::Add, None, Some(11), "added line 11"),
+        mk_row(RowKind::Ctx, Some(12), Some(12), "common line 12"),
+    ];
+
+    let row_refs: Vec<&OutputRow> = rows.iter().collect();
+    let relocated = crate::notes_cli::relocate_span(&row_refs, None, Some((10, 12)))
+        .expect("should relocate span spanning 10-12");
+
+    assert_eq!(
+        relocated.len(),
+        4,
+        "interleaved deletion row must be included in the relocation window"
+    );
+    assert_eq!(relocated[1].kind, RowKind::Del);
+    assert_eq!(relocated[2].kind, RowKind::Add);
+
+    // Old-side relocation also captures interleaved additions
+    let relocated_old = crate::notes_cli::relocate_span(&row_refs, Some((10, 12)), None)
+        .expect("should relocate old span 10-12");
+    assert_eq!(relocated_old.len(), 4);
+
+    // Both spans given
+    let relocated_both = crate::notes_cli::relocate_span(&row_refs, Some((10, 12)), Some((10, 12)))
+        .expect("should relocate matching both spans");
+    assert_eq!(relocated_both.len(), 4);
+
+    // Inverted span returns None
+    assert!(crate::notes_cli::relocate_span(&row_refs, None, Some((12, 10))).is_none());
+
+    // Single row
+    let single = crate::notes_cli::relocate_span(&row_refs, None, Some((10, 10)))
+        .expect("single row relocation");
+    assert_eq!(single.len(), 1);
+    assert_eq!(single[0].new_line, Some(10));
+}
```

</details>

<details open>
<summary><b>crates/diffuse/src/notes_cli.rs</b> <code>(24kB ➞ 34kB: -188 +473)</code></summary>

```diff
@@ -7,18 +7,193 @@
     process,
 };
 
 use diffuse::{
-    git::is_inside_work_tree,
+    git::{ENGINE_CONTEXT, is_inside_work_tree, load_git_repo_with_notes},
     notes::{
-        LineHash, NoteLocation, find_note_in_db, generate_note_id, now_millis, reply_to_note_text,
-        synthesize_source_lines, update_note_in_db,
+        DiffCoord, LineHash, NoteLocation, find_note_in_db, generate_note_id, now_millis,
+        reply_to_note_text, update_note_in_db,
     },
     prelude::*,
 };
 
 use crate::{Args, NotesAction, NotesArgs, RevisionArgs, init_color_mode};
 
+/// Parse a line or inclusive range `N` or `N-M` into a `(start, end)` span.
+pub fn parse_line_span(spec: &str, ctx: &str) -> (u32, u32) {
+    let (s_str, e_str) = match spec.split_once('-') {
+        Some((a, b)) => (a, b),
+        None => (spec, spec),
+    };
+    let s: u32 = s_str.parse().unwrap_or_else(|_| {
+        eprintln!("diffuse: bad line number '{s_str}' in {ctx}");
+        process::exit(1);
+    });
+    let e: u32 = e_str.parse().unwrap_or_else(|_| {
+        eprintln!("diffuse: bad line number '{e_str}' in {ctx}");
+        process::exit(1);
+    });
+    if s == 0 || e == 0 {
+        eprintln!("diffuse: line coordinates must be 1 or greater in {ctx}");
+        process::exit(1);
+    }
+    (s.min(e), s.max(e))
+}
+
+/// A plain synthetic context row used as a note's provisional stored row
+/// while the definitive rows are located in the pipeline output.
+fn provisional_ctx_row(old: Option<u32>, new: Option<u32>, text: &str) -> OutputRow {
+    OutputRow {
+        kind: RowKind::Ctx,
+        mov_side: None,
+        old_line: old,
+        new_line: new,
+        runs: vec![OutputRun::new(RunKind::Ctx, text.to_string())],
+        wholesale: false,
+        group: None,
+    }
+}
+
+/// Relocate a coordinate span onto actual output rows: the window of rows
+/// whose numbers cover `old_span` and `new_span`. The two spans must be
+/// equally long (validated by the caller). Returns `None` when the rows do
+/// not cover the span (count or boundary mismatch).
+///
+/// The span is located on its key side: the new side when `new_span` is
+/// given, otherwise the old side. When both spans are given they act as a
+/// two-sided exact coordinate match: the located boundary rows must carry
+/// the requested old numbers.
+pub(crate) fn relocate_span(
+    rows: &[&OutputRow],
+    old_span: Option<(u32, u32)>,
+    new_span: Option<(u32, u32)>,
+) -> Option<Vec<OutputRow>> {
+    let (key_is_old, span, both) = match (old_span, new_span) {
+        (Some(_), Some(new)) => (false, new, true),
+        (None, Some(new)) => (false, new, false),
+        (Some(old), None) => (true, old, false),
+        (None, None) => return None,
+    };
+    let (start, end) = span;
+    if start > end {
+        return None;
+    }
+
+    let first_idx = if both {
+        let (os, _) = old_span.unwrap();
+        rows.iter()
+            .position(|r| r.old_line == Some(os) && r.new_line == Some(start))?
+    } else if key_is_old {
+        rows.iter().position(|r| r.old_line == Some(start))?
+    } else {
+        rows.iter().position(|r| r.new_line == Some(start))?
+    };
+
+    let last_idx = if both {
+        let (_, oe) = old_span.unwrap();
+        rows[first_idx..]
+            .iter()
+            .position(|r| r.old_line == Some(oe) && r.new_line == Some(end))
+            .map(|offset| first_idx + offset)?
+    } else if key_is_old {
+        rows[first_idx..]
+            .iter()
+            .position(|r| r.old_line == Some(end))
+            .map(|offset| first_idx + offset)?
+    } else {
+        rows[first_idx..]
+            .iter()
+            .position(|r| r.new_line == Some(end))
+            .map(|offset| first_idx + offset)?
+    };
+
+    let start_coord = DiffCoord::from_row(rows[first_idx])?;
+    let end_coord = DiffCoord::from_row(rows[last_idx])?;
+
+    let window: Vec<&OutputRow> = rows[first_idx..=last_idx]
+        .iter()
+        .copied()
+        .filter(|r| DiffCoord::row_in_span(r, start_coord, end_coord))
+        .collect();
+
+    // Verify all requested lines on the key side (or both sides) are present and in
+    // order
+    if key_is_old {
+        let old_lines: Vec<u32> = window.iter().filter_map(|r| r.old_line).collect();
+        if old_lines != (start..=end).collect::<Vec<_>>() {
+            return None;
+        }
+    } else {
+        let new_lines: Vec<u32> = window.iter().filter_map(|r| r.new_line).collect();
+        if new_lines != (start..=end).collect::<Vec<_>>() {
+            return None;
+        }
+        if both {
+            let (os, oe) = old_span.unwrap();
+            let old_lines: Vec<u32> = window.iter().filter_map(|r| r.old_line).collect();
+            if old_lines != (os..=oe).collect::<Vec<_>>() {
+                return None;
+            }
+        }
+    }
+
+    Some(window.into_iter().cloned().collect())
+}
+
+/// Exit when a file is not present in the reviewed content snapshots.
+pub fn missing_file_exit(path: &str) -> ! {
+    eprintln!("diffuse: file '{path}' is not part of the current diff");
+    process::exit(1);
+}
+
+/// Reject spans running past the tracked content lines.
+pub fn check_span_bounds(sp: (u32, u32), lines: &[&str], path: &str) {
+    if sp.0 as usize > lines.len() || sp.1 as usize > lines.len() {
+        eprintln!(
+            "diffuse: target range {}-{} exceeds the {} lines of '{path}'",
+            sp.0,
+            sp.1,
+            lines.len()
+        );
+        process::exit(1);
+    }
+}
+
+/// The stored original source rows as plain text lines (Markdown fences).
+pub fn plain_row_texts(rows: &[OutputRow]) -> String {
+    rows.iter()
+        .map(OutputRow::text)
+        .collect::<Vec<String>>()
+        .join("\n")
+}
+
+/// Format a note's stored original source rows for CLI display wrapped at
+/// terminal width, with standard diff row coloring (or plain text when color is
+/// disabled), without extra line-prefix indentation.
+pub fn format_rows_with_context(rows: &[OutputRow], use_color: bool, width: usize) -> Vec<String> {
+    let theme = DiffuseTheme::DEFAULT;
+    let rendered = render_source_rows(rows, &theme, width, true);
+    rendered
+        .into_iter()
+        .map(|l| {
+            if use_color {
+                l
+            } else {
+                strip_ansi(&l).to_string()
+            }
+        })
+        .collect()
+}
+
+/// Print a note's stored original source rows wrapped at terminal width,
+/// stripping ANSI when color is disabled.
+fn print_rows_with_context(rows: &[OutputRow], use_color: bool) {
+    let width = detect_terminal_width();
+    for l in format_rows_with_context(rows, use_color, width) {
+        println!("{l}");
+    }
+}
+
 pub fn run_notes_command(notes_args: &NotesArgs, args: &Args) -> io::Result<()> {
     let notes_path = args
         .notes_file
         .as_ref()

@@ -140,16 +315,15 @@
                 }
 
                 for (file, note) in &filtered {
                     let glyph = note.status.glyph();
-                    let lines = match note.location.as_line() {
-                        Some((_, start, end)) if start == end => format!("{}", start),
-                        Some((_, start, end)) => format!("{}-{}", start, end),
-                        None => "file".to_string(),
-                    };
+                    let lines = note.location.label();
                     println!("### {glyph} `{file}:{lines}` (`{}`)\n", note.id);
-                    if show_source && let Some(ref src) = note.source_lines {
-                        println!("```\n{src}\n```\n");
+                    if show_source && !note.original_source_rows.is_empty() {
+                        println!(
+                            "```\n{}\n```\n",
+                            plain_row_texts(&note.original_source_rows)
+                        );
                     }
                     println!("{}\n", note.text);
                 }
                 if total_resolved > 0 && !resolved && !all {

@@ -169,13 +343,9 @@
                 return Ok(());
             }
 
             for (file, note) in &filtered {
-                let lines = match note.location.as_line() {
-                    Some((_, start, end)) if start == end => format!("{}", start),
-                    Some((_, start, end)) => format!("{}-{}", start, end),
-                    None => "file".to_string(),
-                };
+                let lines = note.location.label();
                 if use_color {
                     let glyph_color = match note.status {
                         NoteStatus::Open => "\x1b[38;5;214m",
                         NoteStatus::InProgress => "\x1b[38;5;75m",

@@ -189,16 +359,10 @@
                 } else {
                     println!("{} {file}:{lines} [{}]", note.status.glyph(), note.id);
                 }
 
-                if show_source && let Some(ref src) = note.source_lines {
-                    for l in src.lines() {
-                        if use_color {
-                            println!("  \x1b[2m│ \x1b[0m\x1b[38;5;248m{l}\x1b[0m");
-                        } else {
-                            println!("  │ {l}");
-                        }
-                    }
+                if show_source && !note.original_source_rows.is_empty() {
+                    print_rows_with_context(&note.original_source_rows, use_color);
                 }
 
                 for l in note.text.lines() {
                     println!("  {l}");

@@ -217,127 +381,65 @@
             }
         }
         Some(NotesAction::Add {
             target,
-            line,
-            end,
-            pos2,
-            pos3,
-            file,
-            side,
             old,
+            new,
             message,
             text,
-            source,
-            no_source,
             status,
             json,
         }) => {
-            // 1. Resolve file path and line coordinates
-            let mut resolved_file = file.clone();
-            let mut resolved_start: Option<u32> = *line;
-            let mut resolved_end: Option<u32> = *end;
-            let mut positional_msg: Option<String> = None;
-
+            // 1. Resolve the target file and coordinate spans.
+            let mut file_path: Option<String> = None;
+            let mut target_span: Option<(u32, u32)> = None;
             if let Some(t) = target {
-                if let Some((f, range)) = t.split_once(':') {
-                    resolved_file = Some(f.to_string());
-                    if let Some((s_str, e_str)) = range.split_once('-') {
-                        let s: u32 = s_str.parse().unwrap_or_else(|_| {
-                            eprintln!("diffuse: invalid start line '{s_str}' in target '{t}'");
-                            process::exit(1);
-                        });
-                        let e: u32 = e_str.parse().unwrap_or_else(|_| {
-                            eprintln!("diffuse: invalid end line '{e_str}' in target '{t}'");
-                            process::exit(1);
-                        });
-                        resolved_start = Some(s);
-                        resolved_end = Some(e);
-                    } else {
-                        let s: u32 = range.parse().unwrap_or_else(|_| {
-                            eprintln!("diffuse: invalid line '{range}' in target '{t}'");
-                            process::exit(1);
-                        });
-                        resolved_start = Some(s);
-                        resolved_end = resolved_end.or(Some(s));
-                    }
-                    if let Some(p2) = pos2 {
-                        positional_msg = Some(p2.clone());
-                    } else if let Some(p3) = pos3 {
-                        positional_msg = Some(p3.clone());
-                    }
-                } else {
-                    resolved_file = Some(t.clone());
-                    if resolved_start.is_none() {
-                        if let Some(p2) = pos2 {
-                            if let Ok(s) = p2.parse::<u32>() {
-                                resolved_start = Some(s);
-                                if let Some(p3) = pos3 {
-                                    if let Ok(e) = p3.parse::<u32>() {
-                                        resolved_end = Some(e);
-                                    } else {
-                                        positional_msg = Some(p3.clone());
-                                    }
-                                }
-                            } else {
-                                eprintln!(
-                                    "diffuse: missing line number for file '{t}' (expected e.g. '{t}:<line>' or '{t} <line>')"
-                                );
-                                process::exit(1);
-                            }
-                        } else {
-                            eprintln!(
-                                "diffuse: missing line number for file '{t}' (expected e.g. '{t}:<line>' or '{t} <line>')"
-                            );
-                            process::exit(1);
-                        }
-                    } else if let Some(p2) = pos2 {
-                        positional_msg = Some(p2.clone());
+                match t.split_once(':') {
+                    Some((f, range)) => {
+                        file_path = Some(f.to_string());
+                        target_span = Some(parse_line_span(range, &format!("'{t}'")));
                     }
+                    None => file_path = Some(t.clone()),
                 }
-            } else if resolved_file.is_some() {
-                if resolved_start.is_none() {
-                    if let Some(p2) = pos2 {
-                        if let Ok(s) = p2.parse::<u32>() {
-                            resolved_start = Some(s);
-                            if let Some(p3) = pos3 {
-                                if let Ok(e) = p3.parse::<u32>() {
-                                    resolved_end = Some(e);
-                                } else {
-                                    positional_msg = Some(p3.clone());
-                                }
-                            }
-                        } else {
-                            eprintln!(
-                                "diffuse: missing line number (use --line or provide line number)"
-                            );
-                            process::exit(1);
-                        }
-                    } else {
+            }
+            let Some(file_path) = file_path else {
+                eprintln!(
+                    "diffuse: missing target file (e.g. diffuse notes create <file>:<line> -m \"...\")"
+                );
+                process::exit(1);
+            };
+
+            let old_span = old.as_deref().map(|spec| parse_line_span(spec, "--old"));
+            let mut new_span = new.as_deref().map(|spec| parse_line_span(spec, "--new"));
+            if let Some(sp) = target_span {
+                match new_span {
+                    Some(existing) if existing != sp => {
                         eprintln!(
-                            "diffuse: missing line number (use --line or provide line number)"
+                            "diffuse: conflicting new-side coordinates between the target and --new {new}",
+                            new = new.as_deref().unwrap_or_default()
                         );
                         process::exit(1);
                     }
+                    Some(_) => {}
+                    None => new_span = Some(sp),
                 }
-            } else {
+            }
+            if new_span.is_none() && old_span.is_none() {
                 eprintln!(
-                    "diffuse: missing target file (e.g. diffuse notes add <file>:<line> -m \"...\")"
+                    "diffuse: missing line coordinates (provide {file}:<line>, --new N, or --old N)",
+                    file = file_path
                 );
                 process::exit(1);
             }
-
-            let file_path = resolved_file.expect("file_path resolved");
-            let start_line = resolved_start.unwrap_or(1);
-            let end_line = resolved_end.unwrap_or(start_line);
-
-            if start_line == 0 {
-                eprintln!("diffuse: line numbers must be 1 or greater");
-                process::exit(1);
-            }
-            if end_line < start_line {
+            // A both-side anchor locates one set of rows: the spans must be
+            // equally long.
+            let span_len = |sp: (u32, u32)| sp.1 - sp.0 + 1;
+            if let (Some(os), Some(ns)) = (old_span, new_span)
+                && span_len(os) != span_len(ns)
+            {
                 eprintln!(
-                    "diffuse: end line ({end_line}) cannot be less than start line ({start_line})"
+                    "diffuse: --old range {}-{} and --new range {}-{} must cover the same number of lines",
+                    os.0, os.1, ns.0, ns.1
                 );
                 process::exit(1);
             }
 

@@ -345,10 +447,8 @@
             let msg = if let Some(m) = message {
                 m.clone()
             } else if let Some(t) = text {
                 t.clone()
-            } else if let Some(p) = positional_msg {
-                p
             } else if !io::stdin().is_terminal() {
                 let mut buf = String::new();
                 io::stdin().read_to_string(&mut buf)?;
                 buf.trim().to_string()

@@ -361,74 +461,209 @@
                 eprintln!("diffuse: note message cannot be empty");
                 process::exit(1);
             }
 
-            // 3. Resolve side
-            let side_val = if *old || side.eq_ignore_ascii_case("old") {
-                Side::Old
-            } else {
-                Side::New
-            };
-
-            // 4. Resolve status
+            // 3. Resolve status
             let status_val = match status.to_lowercase().as_str() {
                 "in-progress" | "progress" | "inprogress" => NoteStatus::InProgress,
                 "resolved" | "resolve" => NoteStatus::Resolved,
                 _ => NoteStatus::Open,
             };
 
-            // 5. Resolve source lines
-            let source_lines_val = if *no_source {
-                None
-            } else if let Some(s) = source {
-                Some(s.clone())
+            // 4. The note stores the diff rows it was created against. When the file is
+            //    part of the reviewed diff, the pipeline runs with the provisional note
+            //    registered (so gap synthesis includes its span) and the note is relocated
+            //    onto the produced rows. Files outside the reviewed diff fall back to plain
+            //    rows read from the working-tree content; the note then displays on the
+            //    file banner.
+            let reviewed = if is_inside_work_tree(&current_dir) {
+                Some(
+                    load_git_repo_with_notes(
+                        &current_dir,
+                        &args.revision.git_revs,
+                        std::slice::from_ref(&file_path),
+                        args.staged,
+                        ENGINE_CONTEXT,
+                        None,
+                        None,
+                    )
+                    .unwrap_or_else(|e| {
+                        eprintln!("diffuse: cannot load diff: {e}");
+                        process::exit(1);
+                    }),
+                )
             } else {
-                let repo_root = if is_inside_work_tree(&current_dir) {
-                    Some(current_dir.as_path())
+                None
+            };
+            if reviewed.is_none() && new_span.is_none() {
+                eprintln!(
+                    "diffuse: --old coordinates require the file to be part of a reviewed git diff"
+                );
+                process::exit(1);
+            }
+            let reviewed_content = reviewed.as_ref().map(|g| {
+                if new_span.is_some() {
+                    g.new_content.get(&file_path)
                 } else {
-                    None
-                };
-                synthesize_source_lines(repo_root, &file_path, side_val, start_line, end_line)
+                    g.old_content.get(&file_path)
+                }
+            });
+
+            // Provisional rows: plain context rows read from the tracked
+            // content at the given coordinates, on the span's primary side
+            // (new side when given, else the old side).
+            let (content, side_new) = match (reviewed_content, new_span, old_span) {
+                (Some(Some(c)), _, _) => (c.clone(), new_span.is_some()),
+                (Some(None), _, Some(_)) => {
+                    // Reviewed file where the requested content side has no
+                    // snapshot (e.g. a new-side span on a deleted file).
+                    missing_file_exit(&file_path);
+                }
+                (_, _, _) => {
+                    // Not part of the reviewed diff: fall back to the
+                    // working-tree content (new side only).
+                    match std::fs::read_to_string(current_dir.join(&file_path)) {
+                        Ok(c) => (c, true),
+                        Err(_) => missing_file_exit(&file_path),
+                    }
+                }
+            };
+            let (start, end) = new_span.or(old_span).expect("coordinates validated above");
+            let lines: Vec<&str> = content.lines().collect();
+            check_span_bounds((start, end), &lines, &file_path);
+            let provisional_rows: Vec<OutputRow> = (start..=end)
+                .map(|n| {
+                    if side_new {
+                        provisional_ctx_row(None, Some(n), lines[(n - 1) as usize])
+                    } else {
+                        provisional_ctx_row(Some(n), None, lines[(n - 1) as usize])
+                    }
+                })
+                .collect();
+            let span_coord = |n: u32| {
+                if side_new {
+                    DiffCoord::from_numbers(None, Some(n))
+                } else {
+                    DiffCoord::from_numbers(Some(n), None)
+                }
+                .expect("provisional coordinates carry a line number")
+            };
+            let provisional_location = if start == end {
+                NoteLocation::Line {
+                    coord: span_coord(start),
+                }
+            } else {
+                NoteLocation::Range {
+                    start: span_coord(start),
+                    end: span_coord(end),
+                }
             };
 
-            // 6. Calculate compound line hash across all lines of the source range
-            let line_hash_val = source_lines_val
-                .as_ref()
-                .map(|s| LineHash::from_lines(s.lines()));
-
-            // 7. Generate note ID
+            let fallback_rows = provisional_rows.clone();
             let note_id = generate_note_id();
-
-            // 8. Create note and persist
-            let note = ReviewNote {
+            let provisional_note = ReviewNote {
                 id: note_id.clone(),
                 file: file_path.clone(),
-                location: NoteLocation::line(side_val, start_line, end_line),
-                text: msg,
+                location: provisional_location,
+                text: msg.clone(),
                 created_at: now_millis(),
-                line_hash: line_hash_val,
+                content_hash: None,
                 status: status_val,
-                source_lines: source_lines_val,
+                original_source_rows: provisional_rows,
             };
 
-            add_note(&mut db, &notes_key, note.clone());
+            // The pipeline runs with the provisional note registered so gap
+            // synthesis includes its span; afterwards the note is finalized
+            // from the produced rows. The provisional note lives only in a
+            // scratch database: the persistent database receives the finalized
+            // note exclusively.
+            let window: Vec<OutputRow> = if let Some(git_res) =
+                reviewed_content.is_some().then_some(reviewed).flatten()
+            {
+                let mut prov_db = db.clone();
+                add_note(&mut prov_db, &notes_key, provisional_note);
+                let opts =
+                    PipelineOptions::default().with_notes(Some(prov_db), Some(notes_key.clone()));
+                let out = run_pipeline_full(
+                    &git_res.diff,
+                    Some(git_res.new_content),
+                    Some(git_res.old_content),
+                    opts,
+                );
+
+                let Some(f) = out.files.iter().find(|f| f.path == file_path) else {
+                    missing_file_exit(&file_path);
+                };
+                let rows: Vec<&OutputRow> = if f.rows.is_empty() {
+                    f.hunks.iter().flat_map(|h| h.rows.iter()).collect()
+                } else {
+                    f.rows.iter().collect()
+                };
+                match relocate_span(&rows, old_span, new_span) {
+                    Some(window) => window,
+                    None => {
+                        if let (Some(os), Some(ns)) = (old_span, new_span) {
+                            eprintln!(
+                                "diffuse: --old {}-{} and --new {}-{} do not locate the same diff rows in '{file_path}'",
+                                os.0, os.1, ns.0, ns.1,
+                            );
+                            process::exit(1);
+                        }
+                        // Spans the pipeline did not materialize degrade to
+                        // the provisional rows: the note persists unanchored
+                        // and displays on the file banner.
+                        fallback_rows
+                    }
+                }
+            } else {
+                fallback_rows
+            };
+
+            // 5. Finalize: coordinates come from the located rows (fixing provisional
+            //    single-side coordinates), the stored rows are the actual output rows, and
+            //    the hash covers them completely.
+            let final_note = ReviewNote {
+                id: note_id.clone(),
+                file: file_path.clone(),
+                location: if window.len() == 1 {
+                    NoteLocation::Line {
+                        coord: DiffCoord::from_row(&window[0])
+                            .expect("relocated row carries coordinates"),
+                    }
+                } else {
+                    NoteLocation::Range {
+                        start: DiffCoord::from_row(
+                            window.first().expect("non-empty relocation window"),
+                        )
+                        .expect("relocated row carries coordinates"),
+                        end: DiffCoord::from_row(
+                            window.last().expect("non-empty relocation window"),
+                        )
+                        .expect("relocated row carries coordinates"),
+                    }
+                },
+                text: msg,
+                created_at: now_millis(),
+                content_hash: LineHash::of_rows(&window),
+                status: status_val,
+                original_source_rows: window,
+            };
+
+            // 6. Persist and output.
+            add_note(&mut db, &notes_key, final_note.clone());
             save_notes(&notes_path, &db)?;
 
-            // 9. Output
             if *json {
-                println!("{}", serde_json::to_string(&note).expect("serialize note"));
-            } else {
-                let range_str = if start_line == end_line {
-                    format!("{start_line}")
-                } else {
-                    format!("{start_line}-{end_line}")
-                };
-                let side_str = match side_val {
-                    Side::New => "new",
-                    Side::Old => "old",
-                };
                 println!(
-                    "Created note {note_id} on {file_path}:{range_str} ({side_str}) [{:?}] {}",
+                    "{}",
+                    serde_json::to_string(&final_note).expect("serialize note")
+                );
+            } else {
+                println!(
+                    "Created note {} on {}:{} [{:?}] {}",
+                    note_id,
+                    final_note.file,
+                    final_note.location.label(),
                     status_val,
                     status_val.glyph()
                 );
             }

@@ -454,38 +689,32 @@
             }
 
             if *markdown {
                 let glyph = note.status.glyph();
-                let lines = match note.location.as_line() {
-                    Some((_, start, end)) if start == end => format!("{}", start),
-                    Some((_, start, end)) => format!("{}-{}", start, end),
-                    None => "file".to_string(),
-                };
+                let lines = note.location.label();
                 println!("### {glyph} `{file}:{lines}` (`{}`)\n", note.id);
                 println!("- **Status**: {glyph} {:?}", note.status);
-                println!("- **Location**: {:?}", note.location);
+                println!("- **Location**: {}", note.location.label());
                 println!("- **Created**: {}", note.created_at);
-                if *show_source && let Some(ref src) = note.source_lines {
-                    println!("\n```\n{src}\n```\n");
+                if *show_source && !note.original_source_rows.is_empty() {
+                    println!(
+                        "\n```\n{}\n```\n",
+                        plain_row_texts(&note.original_source_rows)
+                    );
                 }
                 println!("\n{}", note.text);
                 return Ok(());
             }
 
-            let lines = match note.location.as_line() {
-                Some((_, start, end)) if start == end => format!("{}", start),
-                Some((_, start, end)) => format!("{}-{}", start, end),
-                None => "file".to_string(),
-            };
+            let lines = note.location.label();
             println!("Note:     {}", note.id);
             println!("Status:   {} {:?}", note.status.glyph(), note.status);
-            println!("File:     {file}:{lines} ({:?})", note.location);
+            println!("File:     {file}:{lines}");
             println!("Created:  {}", note.created_at);
-            if *show_source && let Some(ref src) = note.source_lines {
+            if *show_source && !note.original_source_rows.is_empty() {
                 println!("Source:");
-                for l in src.lines() {
-                    println!("  │ {l}");
-                }
+                let use_color = init_color_mode(&args.color, args.no_color);
+                print_rows_with_context(&note.original_source_rows, use_color);
             }
             println!("Text:");
             for l in note.text.lines() {
                 println!("  {l}");

@@ -622,4 +851,60 @@
     }
 
     Ok(())
 }
+
+#[cfg(test)]
+mod tests {
+    use super::*;
+    use diffuse_core::{
+        merge::RunKind,
+        parse::RowKind,
+        wire::{OutputRow, OutputRun},
+    };
+
+    #[test]
+    fn test_format_rows_with_context_no_bar_and_wraps_at_width() {
+        let rows = vec![OutputRow {
+            kind: RowKind::Add,
+            mov_side: None,
+            new_line: Some(392),
+            old_line: None,
+            runs: vec![OutputRun::new(
+                RunKind::Add,
+                "fn for_each_diff_line(row: &crate::core::wire::OutputRow, mut f: impl FnMut(char, String)) {".to_string(),
+            )],
+            wholesale: false,
+            group: None,
+        }];
+
+        // Test at width 60: must wrap and must NOT contain indentation '│'
+        let formatted_60 = format_rows_with_context(&rows, false, 60);
+        assert!(
+            formatted_60.len() >= 2,
+            "must wrap at 60 columns: got {:?}",
+            formatted_60
+        );
+        assert!(
+            formatted_60[0].contains(" 392 +"),
+            "first line has diff gutter prefix: {:?}",
+            formatted_60[0]
+        );
+        for line in &formatted_60 {
+            assert!(
+                !line.contains('│'),
+                "must remove the indentation '│' for source lines: got {line:?}"
+            );
+        }
+
+        // Test at width 120: fits on a single line without wrapping
+        let formatted_120 = format_rows_with_context(&rows, false, 120);
+        assert_eq!(
+            formatted_120.len(),
+            1,
+            "must fit on single line at width 120: got {:?}",
+            formatted_120
+        );
+        assert!(!formatted_120[0].contains('│'));
+        assert!(formatted_120[0].contains(" 392 +"));
+    }
+}
```

> [!NOTE]
> 💬 **Lines 22-26**: ## Coordinate Span Verification
>
> Reviewing **coordinate parsing** with *rigorous validation* and ~~deprecated syntax~~.
>
> - Key invariant: ensures `start <= end` across all inputs
> - [x] Reject zero values (`s == 0 || e == 0`)
> - [ ] Support optional column bounds like `10:5-20:15`
> - See [Rust Standard Library](https://doc.rust-lang.org/std/process/fn.exit.html) for exit details
>
> ```rust
> let (start, end) = parse_line_span("10-25", "CLI target");
> assert!(start <= end);
> ```
>
> > Important: Never panic on invalid user input from CLI args.
>

</details>

<details open>
<summary><b>crates/diffuse/src/tests.rs</b> <code>(1.7kB: -1 +0)</code></summary>

```diff
@@ -44,9 +44,8 @@
     let stripped = strip_ansi("\x1b[31mhello\x1b[0m");
     assert_eq!(stripped, "hello");
     assert!(!SGR_RESET.is_empty());
 
-    let _side = Side::Old;
     let _status = NoteStatus::Open;
 
     let prof: Option<&LangProfile> = lang_profile("rs");
     assert!(prof.is_some());
```

</details>

<details open>
<summary><b>crates/diffuse/tests/cli.rs</b> <code>(54kB ➞ 56kB: -48 +130)</code></summary>

```diff
@@ -962,43 +962,63 @@
 }
 
 #[test]
 fn test_cli_notes_subcommand_suite() {
-    use diffuse::core::notes::{NoteStatus, NotesDB, ReviewNote, add_note, load_notes, save_notes};
+    use diffuse::core::{
+        merge::RunKind,
+        notes::{NoteStatus, NotesDB, ReviewNote, add_note, load_notes, save_notes},
+        parse::RowKind,
+        wire::{OutputRow, OutputRun},
+    };
 
     let dir = tempfile::tempdir().unwrap();
     let notes_path = dir.path().join("notes.json");
     let mut db = NotesDB::new();
+    let source_row = OutputRow {
+        kind: RowKind::Ctx,
+        mov_side: None,
+        old_line: None,
+        new_line: Some(10),
+        runs: vec![OutputRun::new(RunKind::Ctx, "fn original() {}".to_string())],
+        wholesale: false,
+        group: None,
+    };
 
     let note_open = ReviewNote {
         id: "note-open".into(),
         file: "src/lib.rs".into(),
-        location: diffuse::core::notes::NoteLocation::line(diffuse::core::notes::Side::New, 10, 10),
+        location: diffuse::core::notes::NoteLocation::line(
+            diffuse::core::notes::DiffCoord::new_side(10),
+        ),
         text: "Fix this issue".into(),
         created_at: 1000,
-        line_hash: None,
+        content_hash: None,
         status: NoteStatus::Open,
-        source_lines: Some("fn original() {}".into()),
+        original_source_rows: vec![source_row],
     };
     let note_prog = ReviewNote {
         id: "note-prog".into(),
         file: "src/lib.rs".into(),
-        location: diffuse::core::notes::NoteLocation::line(diffuse::core::notes::Side::New, 20, 20),
+        location: diffuse::core::notes::NoteLocation::line(
+            diffuse::core::notes::DiffCoord::new_side(20),
+        ),
         text: "Working on refactor".into(),
         created_at: 1001,
-        line_hash: None,
+        content_hash: None,
         status: NoteStatus::InProgress,
-        source_lines: None,
+        original_source_rows: Vec::new(),
     };
     let note_res = ReviewNote {
         id: "note-res".into(),
         file: "src/main.rs".into(),
-        location: diffuse::core::notes::NoteLocation::line(diffuse::core::notes::Side::New, 30, 30),
+        location: diffuse::core::notes::NoteLocation::line(
+            diffuse::core::notes::DiffCoord::new_side(30),
+        ),
         text: "Already resolved".into(),
         created_at: 1002,
-        line_hash: None,
+        content_hash: None,
         status: NoteStatus::Resolved,
-        source_lines: None,
+        original_source_rows: Vec::new(),
     };
 
     add_note(&mut db, "repo1", note_open);
     add_note(&mut db, "repo1", note_prog);

@@ -1110,8 +1130,12 @@
     assert_eq!(out_show.status.code(), Some(0));
     let stdout_show = String::from_utf8_lossy(&out_show.stdout);
     assert!(stdout_show.contains("Note:     note-open"));
     assert!(stdout_show.contains("fn original() {}"));
+    assert!(
+        !stdout_show.contains('│'),
+        "source lines must not have indentation '│': {stdout_show}"
+    );
     assert!(stdout_show.contains("Fix this issue"));
 
     // 7. Reply with --resolve
     let out_reply = Command::new(env!("CARGO_BIN_EXE_diffuse"))

@@ -1222,16 +1246,28 @@
     let tmp = tempfile::tempdir().unwrap();
     let notes_path = tmp.path().join("notes.json");
     let notes_file_arg = notes_path.to_str().unwrap();
 
-    let foo_path = tmp.path().join("foo.rs");
-    fs::write(
-        &foo_path,
-        "fn first() {}\nfn second() {}\nfn third() {}\nfn fourth() {}\n",
+    // A real repository with an uncommitted modification: the create flow
+    // anchors notes against the reviewed diff rows.
+    let repo = init_repo(tmp.path()).unwrap();
+    let _ = commit_files(
+        &repo,
+        "commit 1",
+        &[(
+            "foo.rs",
+            "fn first() {}\nfn second() {}\nfn third() {}\nfn fourth() {}\n",
+        )],
+    )
+    .unwrap();
+    std::fs::write(
+        tmp.path().join("foo.rs"),
+        "fn first() {}\nfn second() renamed() {}\nfn third() {}\n",
     )
     .unwrap();
 
-    // 1. Add note with coordinates in target string and synthesized source lines
+    // 1. Create a note with coordinates in the target string: the stored rows are
+    //    the actual diff rows the note was created against.
     let out1 = Command::new(env!("CARGO_BIN_EXE_diffuse"))
         .current_dir(tmp.path())
         .arg("--notes-file")
         .arg(notes_file_arg)

@@ -1250,22 +1286,30 @@
         "stderr: {}",
         String::from_utf8_lossy(&out1.stderr)
     );
     let db = load_notes(&notes_path);
-    let notes = db.get("test-repo").unwrap().get("foo.rs").unwrap();
+    let key = db.keys().find(|k| k.starts_with("test-repo")).unwrap();
+    let notes = db.get(key).unwrap().get("foo.rs").unwrap();
     assert_eq!(notes.len(), 1);
     let n1 = &notes[0];
     assert_eq!(n1.file, "foo.rs");
     assert_eq!(n1.start(), 1);
     assert_eq!(n1.end(), 2);
     assert_eq!(n1.status, NoteStatus::Open);
     assert_eq!(n1.text, "First two functions");
+    assert_eq!(n1.original_source_rows.len(), 2);
+    assert_eq!(n1.original_source_rows[0].text(), "fn first() {}");
     assert_eq!(
-        n1.source_lines,
-        Some("fn first() {}\nfn second() {}".to_string())
+        n1.original_source_rows[1].text(),
+        "fn second() renamed() {}"
     );
+    // The context row keeps only its new-side number; the modification row
+    // carries both sides.
+    assert!(n1.original_source_rows[0].old_line.is_none());
+    assert_eq!(n1.original_source_rows[1].old_line, Some(2));
+    assert!(n1.content_hash.is_some());
 
-    // 2. Add note with positional start/end and explicit source lines
+    // 2. Create a note with explicit --new and --status
     let out2 = Command::new(env!("CARGO_BIN_EXE_diffuse"))
         .current_dir(tmp.path())
         .arg("--notes-file")
         .arg(notes_file_arg)

@@ -1273,52 +1317,84 @@
         .arg("test-repo")
         .arg("notes")
         .arg("add")
         .arg("foo.rs")
+        .arg("--new")
         .arg("3")
-        .arg("4")
         .arg("-m")
-        .arg("Explicit source lines")
-        .arg("--source")
-        .arg("custom source lines")
+        .arg("Third function")
         .arg("--status")
         .arg("in-progress")
         .output()
         .unwrap();
     assert_eq!(out2.status.code(), Some(0));
     let db = load_notes(&notes_path);
-    let notes = db.get("test-repo").unwrap().get("foo.rs").unwrap();
+    let key = db.keys().find(|k| k.starts_with("test-repo")).unwrap();
+    let notes = db.get(key).unwrap().get("foo.rs").unwrap();
     assert_eq!(notes.len(), 2);
     let n2 = &notes[1];
     assert_eq!(n2.start(), 3);
-    assert_eq!(n2.end(), 4);
+    assert_eq!(n2.end(), 3);
     assert_eq!(n2.status, NoteStatus::InProgress);
-    assert_eq!(n2.source_lines, Some("custom source lines".to_string()));
 
-    // 3. Add note with --no-source
+    // 3. Create a note on the pre-image side of a deletion
+    std::fs::write(
+        tmp.path().join("foo.rs"),
+        "fn first() {}\nfn second() renamed() {}\n",
+    )
+    .unwrap();
     let out3 = Command::new(env!("CARGO_BIN_EXE_diffuse"))
         .current_dir(tmp.path())
         .arg("--notes-file")
         .arg(notes_file_arg)
         .arg("--repo")
         .arg("test-repo")
         .arg("notes")
         .arg("add")
-        .arg("foo.rs:2")
+        .arg("foo.rs")
+        .arg("--old")
+        .arg("3")
         .arg("-m")
-        .arg("Without source")
-        .arg("--no-source")
+        .arg("Deleted third function")
         .output()
         .unwrap();
-    assert_eq!(out3.status.code(), Some(0));
+    assert_eq!(
+        out3.status.code(),
+        Some(0),
+        "stderr: {}",
+        String::from_utf8_lossy(&out3.stderr)
+    );
     let db = load_notes(&notes_path);
-    let notes = db.get("test-repo").unwrap().get("foo.rs").unwrap();
+    let key = db.keys().find(|k| k.starts_with("test-repo")).unwrap();
+    let notes = db.get(key).unwrap().get("foo.rs").unwrap();
     assert_eq!(notes.len(), 3);
     let n3 = &notes[2];
-    assert_eq!(n3.source_lines, None);
+    assert_eq!(n3.start(), 3);
+    assert!(n3.original_source_rows[0].old_line.is_some());
+    assert_eq!(n3.original_source_rows[0].text(), "fn third() {}");
 
-    // 4. Add note on missing file (source lines not possible -> None)
+    // 4. A both-side anchor must locate the same diff rows
     let out4 = Command::new(env!("CARGO_BIN_EXE_diffuse"))
+        .current_dir(tmp.path())
+        .arg("--notes-file")
+        .arg(notes_file_arg)
+        .arg("--repo")
+        .arg("test-repo")
+        .arg("notes")
+        .arg("add")
+        .arg("foo.rs")
+        .arg("--old")
+        .arg("7")
+        .arg("--new")
+        .arg("1")
+        .arg("-m")
+        .arg("Conflicting sides")
+        .output()
+        .unwrap();
+    assert_eq!(out4.status.code(), Some(1));
+
+    // 5. Missing files are rejected
+    let out5 = Command::new(env!("CARGO_BIN_EXE_diffuse"))
         .current_dir(tmp.path())
         .arg("--notes-file")
         .arg(notes_file_arg)
         .arg("--repo")

@@ -1329,16 +1405,12 @@
         .arg("-m")
         .arg("Missing file note")
         .output()
         .unwrap();
-    assert_eq!(out4.status.code(), Some(0));
-    let db = load_notes(&notes_path);
-    let notes_missing = db.get("test-repo").unwrap().get("missing.rs").unwrap();
-    assert_eq!(notes_missing.len(), 1);
-    assert_eq!(notes_missing[0].source_lines, None);
+    assert_eq!(out5.status.code(), Some(1));
 
-    // 5. Using alias 'create' and --json
-    let out5 = Command::new(env!("CARGO_BIN_EXE_diffuse"))
+    // 6. Using alias 'create' and --json
+    let out6 = Command::new(env!("CARGO_BIN_EXE_diffuse"))
         .current_dir(tmp.path())
         .arg("--notes-file")
         .arg(notes_file_arg)
         .arg("--repo")

@@ -1350,13 +1422,15 @@
         .arg("JSON create")
         .arg("--json")
         .output()
         .unwrap();
-    assert_eq!(out5.status.code(), Some(0));
-    let v: serde_json::Value = serde_json::from_slice(&out5.stdout).unwrap();
+    assert_eq!(out6.status.code(), Some(0));
+    let v: serde_json::Value = serde_json::from_slice(&out6.stdout).unwrap();
     assert_eq!(v["file"], "foo.rs");
-    assert_eq!(v["location"]["start"], 1);
     assert_eq!(v["text"], "JSON create");
+    assert!(v["location"]["coord"].is_object());
+    assert!(v["contentHash"].is_string());
+    assert!(!v["originalSourceRows"].as_array().unwrap().is_empty());
 }
 
 #[test]
 fn test_notes_list_revisions_and_pathspecs() {

@@ -1393,18 +1467,22 @@
     // Notes on c1
     let note_c1_a = ReviewNote {
         id: "c1-a".into(),
         file: "src/a.txt".into(),
-        location: diffuse::core::notes::NoteLocation::line(diffuse::core::notes::Side::New, 1, 1),
+        location: diffuse::core::notes::NoteLocation::line(
+            diffuse::core::notes::DiffCoord::new_side(1),
+        ),
         text: "Note on c1 file a".into(),
         created_at: 100,
         status: NoteStatus::Open,
         ..Default::default()
     };
     let note_c1_b = ReviewNote {
         id: "c1-b".into(),
         file: "src/b.txt".into(),
-        location: diffuse::core::notes::NoteLocation::line(diffuse::core::notes::Side::New, 1, 1),
+        location: diffuse::core::notes::NoteLocation::line(
+            diffuse::core::notes::DiffCoord::new_side(1),
+        ),
         text: "Note on c1 file b".into(),
         created_at: 101,
         status: NoteStatus::Open,
         ..Default::default()

@@ -1415,18 +1493,22 @@
     // Notes on c2
     let note_c2_a = ReviewNote {
         id: "c2-a".into(),
         file: "src/a.txt".into(),
-        location: diffuse::core::notes::NoteLocation::line(diffuse::core::notes::Side::New, 1, 1),
+        location: diffuse::core::notes::NoteLocation::line(
+            diffuse::core::notes::DiffCoord::new_side(1),
+        ),
         text: "Note on c2 file a".into(),
         created_at: 200,
         status: NoteStatus::Open,
         ..Default::default()
     };
     let note_c2_doc = ReviewNote {
         id: "c2-doc".into(),
         file: "doc/readme.txt".into(),
-        location: diffuse::core::notes::NoteLocation::line(diffuse::core::notes::Side::New, 1, 1),
+        location: diffuse::core::notes::NoteLocation::line(
+            diffuse::core::notes::DiffCoord::new_side(1),
+        ),
         text: "Note on c2 doc".into(),
         created_at: 201,
         status: NoteStatus::Open,
         ..Default::default()
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/git/tests.rs</b> <code>(15kB: -2 +2)</code></summary>

```diff
@@ -337,12 +337,12 @@
     let head = crate::notes::head_commit(dir).unwrap();
     let note = crate::notes::ReviewNote {
         id: "n1".into(),
         file: "untouched.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 2, 2),
+        location: crate::notes::NoteLocation::line(crate::notes::DiffCoord::new_side(2)),
         text: "note on untouched file".into(),
         created_at: 1000,
-        line_hash: None,
+        content_hash: None,
         ..Default::default()
     };
     crate::notes::add_note(&mut db, &format!("myrepo@{head}"), note);
 
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/notes/tests.rs</b> <code>(34kB ➞ 43kB: -215 +490)</code></summary>

```diff
@@ -1,7 +1,7 @@
 //! Unit tests for note persistence, markdown formatting, and querying.
 
-use std::{ffi::OsString, fs, mem, path::PathBuf};
+use std::{ffi::OsString, mem, path::PathBuf};
 
 use diffuse_syntax::color::TokenColor;
 
 use super::*;

@@ -36,18 +36,50 @@
     assert_eq!(default_notes_path(), dir.join("notes.json"));
     assert_eq!(default_state_path(), dir.join("state.json"));
 }
 
+#[test]
+fn test_diff_coord_helpers_and_note_location_constructors() {
+    let c_new = DiffCoord::new_side(42);
+    assert_eq!(c_new.new_line_num.map(|n| n.get()), Some(42));
+    assert_eq!(c_new.old_line_num, None);
+
+    let c_old = DiffCoord::old_side(17);
+    assert_eq!(c_old.old_line_num.map(|n| n.get()), Some(17));
+    assert_eq!(c_old.new_line_num, None);
+
+    let c_both = DiffCoord::both(17, 42);
+    assert_eq!(c_both.old_line_num.map(|n| n.get()), Some(17));
+    assert_eq!(c_both.new_line_num.map(|n| n.get()), Some(42));
+
+    let loc_line = NoteLocation::line(c_both);
+    assert_eq!(loc_line, NoteLocation::Line { coord: c_both });
+    assert_eq!(loc_line.primary_coord(), Some(c_both));
+
+    let loc_range = NoteLocation::range(c_old, c_new);
+    assert_eq!(
+        loc_range,
+        NoteLocation::Range {
+            start: c_old,
+            end: c_new
+        }
+    );
+    assert_eq!(loc_range.primary_coord(), Some(c_old));
+
+    let loc_file = NoteLocation::File;
+    assert_eq!(loc_file.primary_coord(), None);
+}
+
 #[test]
 fn test_notes_add_and_query() {
     let mut db = NotesDB::new();
     let note = ReviewNote {
         id: "n1".into(),
         file: "src/main.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 10, 15),
+        location: NoteLocation::range(DiffCoord::new_side(10), DiffCoord::new_side(15)),
         text: "Check `this` out".into(),
         created_at: 1000,
-        line_hash: None,
+        content_hash: None,
         ..Default::default()
     };
 
     add_note(&mut db, "myrepo", note.clone());

@@ -65,21 +97,21 @@
     let mut db = NotesDB::new();
     let note1 = ReviewNote {
         id: "n1".into(),
         file: "src/main.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 10, 15),
+        location: NoteLocation::range(DiffCoord::new_side(10), DiffCoord::new_side(15)),
         text: "First".into(),
         created_at: 1000,
-        line_hash: None,
+        content_hash: None,
         ..Default::default()
     };
     let note2 = ReviewNote {
         id: "n2".into(),
         file: "src/main.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 20, 25),
+        location: NoteLocation::range(DiffCoord::new_side(20), DiffCoord::new_side(25)),
         text: "Second".into(),
         created_at: 1001,
-        line_hash: None,
+        content_hash: None,
         ..Default::default()
     };
 
     add_note(&mut db, "myrepo", note1);

@@ -98,21 +130,21 @@
     let mut db = NotesDB::new();
     let note1 = ReviewNote {
         id: "n1".into(),
         file: "src/main.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 10, 15),
+        location: NoteLocation::range(DiffCoord::new_side(10), DiffCoord::new_side(15)),
         text: "First".into(),
         created_at: 1000,
-        line_hash: None,
+        content_hash: None,
         ..Default::default()
     };
     let note2 = ReviewNote {
         id: "n2".into(),
         file: "src/main.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 10, 15),
+        location: NoteLocation::range(DiffCoord::new_side(10), DiffCoord::new_side(15)),
         text: "Second (same line)".into(),
         created_at: 1001,
-        line_hash: None,
+        content_hash: None,
         ..Default::default()
     };
 
     add_note(&mut db, "myrepo", note1);

@@ -156,12 +188,12 @@
     let mut db = NotesDB::new();
     let note = ReviewNote {
         id: "n1".into(),
         file: "src/main.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 10, 15),
+        location: NoteLocation::range(DiffCoord::new_side(10), DiffCoord::new_side(15)),
         text: "Initial text".into(),
         created_at: 1000,
-        line_hash: None,
+        content_hash: None,
         ..Default::default()
     };
     add_note(&mut db, "myrepo", note);
 

@@ -217,12 +249,12 @@
     let mut db = NotesDB::new();
     let note = ReviewNote {
         id: "n1".into(),
         file: "lib.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 1, 1),
+        location: NoteLocation::line(DiffCoord::new_side(1)),
         text: "head-scoped".into(),
         created_at: 1,
-        line_hash: None,
+        content_hash: None,
         ..Default::default()
     };
     let key = notes_key("myrepo", Some("h1"));
     add_note(&mut db, &key, note);

@@ -333,12 +365,12 @@
         "repo1",
         ReviewNote {
             id: "n1".into(),
             file: "lib.rs".into(),
-            location: crate::notes::NoteLocation::line(crate::notes::Side::Old, 1, 1),
+            location: NoteLocation::line(DiffCoord::old_side(1)),
             text: "**important**".into(),
             created_at: 500,
-            line_hash: None,
+            content_hash: None,
             ..Default::default()
         },
     );
 

@@ -466,28 +498,8 @@
     let full_rendered: String = runs.iter().map(|r| r.text.as_ref()).collect();
     assert_eq!(full_rendered, "Hello `world` and **bold text**");
 }
 
-#[test]
-fn test_hash_line_content() {
-    // 1. Same content, different indentation -> identical hash
-    let h1 = hash_line_content("    let x = 42;");
-    let h2 = hash_line_content("let x = 42;");
-    let h3 = hash_line_content("\t\tlet x = 42;\n");
-    assert_eq!(h1, h2);
-    assert_eq!(h1, h3);
-
-    // 2. Different content -> different hash
-    let h4 = hash_line_content("let x = 43;");
-    assert_ne!(h1, h4);
-
-    // 3. Exact 8 hex chars (short hash)
-    let s = h1.to_hex();
-    assert_eq!(s.len(), 8);
-    assert!(s.chars().all(|c| c.is_ascii_hexdigit()));
-    assert_eq!(format!("{h1}"), s);
-}
-
 #[test]
 fn test_line_hash_zero_cost_option_representation() {
     // Zero-cost representation: Option<LineHash> occupies 4 bytes with no
     // discriminant overhead

@@ -497,14 +509,10 @@
 }
 
 #[test]
 fn test_line_hash_encapsulation_behaviour() {
-    let hash = LineHash::from_content("fn compute_sum(a: i32, b: i32) -> i32 {");
-    assert!(hash.matches_content("fn compute_sum(a: i32, b: i32) -> i32 {"));
-    assert!(hash.matches_content("    fn compute_sum(a: i32, b: i32) -> i32 {\n"));
-    assert!(!hash.matches_content("fn compute_sum(a: i64, b: i64) -> i64 {"));
-
-    // Parsing from hex
+    // Parsing from hex roundtrip
+    let hash = LineHash::from_hex("deadbeef").unwrap();
     let hex_str = hash.to_hex();
     let parsed = LineHash::from_hex(&hex_str).unwrap();
     assert_eq!(hash, parsed);
     assert_eq!(hash.get(), parsed.get());

@@ -514,132 +522,122 @@
     assert_eq!(zero_hash.get(), 1);
 }
 
 #[test]
-fn test_note_anchors_cleanly_predicate() {
-    let hash = hash_line_content("fn foo() {}");
-    let note_with_hash = ReviewNote {
-        id: "n1".into(),
-        file: "src/lib.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 10, 10),
-        text: "my note".into(),
-        created_at: 1000,
-        line_hash: Some(hash),
-        ..Default::default()
+fn test_row_aware_hash_and_anchoring() {
+    let run = |kind: crate::merge::RunKind, text: &str| crate::wire::OutputRun {
+        kind,
+        color: TokenColor::Default,
+        sgr: None,
+        text: text.to_owned().into(),
+    };
+    let row = |kind: crate::parse::RowKind, old: Option<u32>, new: Option<u32>, text: &str| {
+        crate::wire::OutputRow {
+            kind,
+            mov_side: None,
+            old_line: old,
+            new_line: new,
+            runs: vec![run(crate::merge::RunKind::Ctx, text)],
+            wholesale: false,
+            group: None,
+        }
     };
 
-    // Clean match on line content
-    assert!(note_anchors_cleanly(&note_with_hash, "fn foo() {}"));
-    assert!(note_anchors_cleanly(&note_with_hash, "    fn foo() {}\n"));
-
-    // Mismatched content on that line -> dropped
-    assert!(!note_anchors_cleanly(&note_with_hash, "fn bar() {}"));
-
-    // Legacy note without line_hash -> anchors cleanly by line number
-    let legacy_note = ReviewNote {
-        id: "n2".into(),
-        file: "src/lib.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 10, 10),
-        text: "legacy note".into(),
-        created_at: 1000,
-        line_hash: None,
-        ..Default::default()
-    };
-    assert!(note_anchors_cleanly(&legacy_note, "any changed content"));
-
-    // Note with source_lines (no line_hash) -> matches source lines
-    let note_with_source = ReviewNote {
-        id: "n3".into(),
-        file: "src/lib.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 10, 10),
-        text: "source note".into(),
-        line_hash: None,
-        source_lines: Some("fn foo() {}".into()),
-        ..Default::default()
-    };
-    assert!(note_anchors_cleanly(&note_with_source, "fn foo() {}"));
-    assert!(!note_anchors_cleanly(&note_with_source, "fn bar() {}"));
-}
-
-#[test]
-fn test_compound_line_hash_and_note_anchors_in_file() {
-    use crate::notes::note_anchors_in_file;
-
-    // 1. Single-line equivalence
-    let single = LineHash::from_lines(["fn foo() {}"]);
-    assert_eq!(single, LineHash::from_content("fn foo() {}"));
-
-    // 2. Multi-line compound hash
-    let multi1 = LineHash::from_lines(["fn foo() {", "    let x = 42;", "}"]);
-    let multi2 = LineHash::from_lines(["  fn foo() {\n", "let x = 42;", "  }\t"]);
-    assert_eq!(multi1, multi2);
-
-    let multi_diff = LineHash::from_lines(["fn foo() {", "    let x = 43;", "}"]);
-    assert_ne!(multi1, multi_diff);
-
-    // 3. note_anchors_in_file with multi-line note
+    // 1. Context-line gate (gap notes): the stored rows must reproduce the file
+    //    content at the location's exact primary coordinates.
     let file_lines = vec![
         "// header".to_string(),
         "fn foo() {".to_string(),
         "    let x = 42;".to_string(),
         "}".to_string(),
         "// footer".to_string(),
     ];
+    let ctx2 = row(crate::parse::RowKind::Ctx, Some(2), Some(2), "fn foo() {");
+    let ctx3 = row(
+        crate::parse::RowKind::Ctx,
+        Some(3),
+        Some(3),
+        "    let x = 42;",
+    );
+    let ctx4 = row(crate::parse::RowKind::Ctx, Some(4), Some(4), "}");
 
     let note_multi = ReviewNote {
         id: "n_multi".into(),
         file: "foo.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 2, 4),
+        location: crate::notes::NoteLocation::Range {
+            start: DiffCoord::from_row(&ctx2).unwrap(),
+            end: DiffCoord::from_row(&ctx4).unwrap(),
+        },
         text: "check function".into(),
-        line_hash: Some(multi1),
+        original_source_rows: vec![ctx2.clone(), ctx3.clone(), ctx4.clone()],
+        content_hash: LineHash::of_rows(&[ctx2.clone(), ctx3.clone(), ctx4.clone()]),
         ..Default::default()
     };
 
-    assert!(note_anchors_in_file(&note_multi, &file_lines));
+    assert!(note_anchors_in_context_lines(&note_multi, &file_lines));
 
-    // Modified one line in the middle -> must fail to anchor
+    // Modified one line in the middle -> gate fails
     let file_lines_modified = vec![
         "// header".to_string(),
         "fn foo() {".to_string(),
         "    let x = 43;".to_string(),
         "}".to_string(),
         "// footer".to_string(),
     ];
-    assert!(!note_anchors_in_file(&note_multi, &file_lines_modified));
+    assert!(!note_anchors_in_context_lines(
+        &note_multi,
+        &file_lines_modified
+    ));
 
-    // Out of bounds -> must fail to anchor
+    // Out of bounds -> gate fails
     let short_file = vec!["// header".to_string(), "fn foo() {".to_string()];
-    assert!(!note_anchors_in_file(&note_multi, &short_file));
+    assert!(!note_anchors_in_context_lines(&note_multi, &short_file));
 
-    // Note without hash or source_lines cannot reanchor
-    let legacy_in_bounds = ReviewNote {
-        id: "n_leg".into(),
+    // A stored row whose text contradicts its own coordinate -> gate fails
+    let note_wrong_text = ReviewNote {
+        original_source_rows: vec![row(
+            crate::parse::RowKind::Ctx,
+            Some(3),
+            Some(3),
+            "    let x = 43;",
+        )],
+        ..note_multi.clone()
+    };
+    assert!(!note_anchors_in_context_lines(
+        &note_wrong_text,
+        &file_lines
+    ));
+
+    // Out of bounds -> gate fails
+    let short_file = vec!["// header".to_string(), "fn foo() {".to_string()];
+    assert!(!note_anchors_in_context_lines(&note_multi, &short_file));
+
+    // Rows without a primary-side number cannot be verified -> gate fails
+    let note_unverifiable = ReviewNote {
+        original_source_rows: vec![row(crate::parse::RowKind::Ctx, None, None, "fn foo() {")],
+        ..note_multi.clone()
+    };
+    assert!(!note_anchors_in_context_lines(
+        &note_unverifiable,
+        &file_lines
+    ));
+
+    // Note without stored rows cannot anchor
+    let note_without_rows = ReviewNote {
+        id: "n_no_rows".into(),
         file: "foo.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 2, 4),
-        text: "legacy note".into(),
-        line_hash: None,
+        location: NoteLocation::range(DiffCoord::new_side(2), DiffCoord::new_side(4)),
+        text: "note without rows".into(),
+        content_hash: None,
         ..Default::default()
     };
-    assert!(!note_anchors_in_file(&legacy_in_bounds, &file_lines));
-    assert!(!note_anchors_in_file(&legacy_in_bounds, &short_file));
+    assert!(!note_anchors_in_context_lines(
+        &note_without_rows,
+        &file_lines
+    ));
 
-    // Note with source_lines (no line_hash) -> succeeds when matching, fails when
-    // modified
-    let note_source = ReviewNote {
-        id: "n_src".into(),
-        file: "foo.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 2, 4),
-        text: "source lines note".into(),
-        line_hash: None,
-        source_lines: Some("fn foo() {\n    let x = 42;\n}".into()),
-        ..Default::default()
-    };
-    assert!(note_anchors_in_file(&note_source, &file_lines));
-    assert!(!note_anchors_in_file(&note_source, &file_lines_modified));
-
-    // 4. Uniqueness check across the file:
-    // If the selected chunk appears more than once anywhere in the file,
-    // reanchoring still succeeds by coordinate lookup.
+    // Coordinates still gate the lookup: duplicated chunks elsewhere in the
+    // file do not re-anchor the note at a different line.
     let file_with_duplicate = vec![
         "// header".to_string(),
         "fn foo() {".to_string(),
         "    let x = 42;".to_string(),

@@ -648,58 +646,326 @@
         "fn foo() {".to_string(),
         "    let x = 42;".to_string(),
         "}".to_string(),
     ];
+    let shifted = ReviewNote {
+        location: crate::notes::NoteLocation::Range {
+            start: DiffCoord::from_row(&ctx2).unwrap(),
+            end: DiffCoord {
+                old_line_num: NonZeroU32::new(7),
+                new_line_num: NonZeroU32::new(7),
+            },
+        },
+        ..note_multi.clone()
+    };
     assert!(
-        note_anchors_in_file(&note_multi, &file_with_duplicate),
-        "anchor by coordinate should succeed even if chunk is duplicated"
+        !note_anchors_in_context_lines(&shifted, &file_with_duplicate),
+        "the gate checks the exact recorded span, not a content search"
+    );
+    assert!(note_anchors_in_context_lines(
+        &note_multi,
+        &file_with_duplicate
+    ));
+
+    // 2. Output-row anchoring: exact both-side coordinate match first, then a
+    //    complete structural hash comparison over the located window.
+
+    // A mod row pairs old and new content.
+    let mod_row = crate::wire::OutputRow {
+        kind: crate::parse::RowKind::Mod,
+        mov_side: None,
+        old_line: Some(12),
+        new_line: Some(15),
+        runs: vec![
+            run(crate::merge::RunKind::Ctx, "fn foo("),
+            run(crate::merge::RunKind::Del, "old"),
+            run(crate::merge::RunKind::Add, "new"),
+            run(crate::merge::RunKind::Ctx, ") {}"),
+        ],
+        wholesale: false,
+        group: None,
+    };
+    let old_only_row = row(crate::parse::RowKind::Del, Some(3), None, "old debt");
+    let rows = vec![old_only_row.clone(), mod_row.clone()];
+
+    // Note anchored to the mod row's full coordinate: both sides must match.
+    let note_mod = ReviewNote {
+        id: "n_mod".into(),
+        file: "foo.rs".into(),
+        location: crate::notes::NoteLocation::Line {
+            coord: DiffCoord::from_row(&mod_row).unwrap(),
+        },
+        text: "mod note".into(),
+        original_source_rows: vec![mod_row.clone()],
+        content_hash: LineHash::of_rows(std::slice::from_ref(&mod_row)),
+        ..Default::default()
+    };
+    assert!(
+        note_anchors_in_rows(&note_mod, &rows),
+        "mod row anchors via exact (old, new) pair"
+    );
+
+    // Same new line number but different old side -> no anchor.
+    let mismatched_side_row = crate::wire::OutputRow {
+        kind: crate::parse::RowKind::Ctx,
+        old_line: Some(9),
+        ..mod_row.clone()
+    };
+    assert!(
+        !note_anchors_in_rows(&note_mod, &[mismatched_side_row]),
+        "coordinates must match on both sides"
+    );
+
+    // Same coordinates but recolored presentation -> the complete hash
+    // detects the difference.
+    let mut recolored = mod_row.clone();
+    recolored.runs[1].color = diffuse_syntax::color::TokenColor::Keyword;
+    assert!(!note_anchors_in_rows(&note_mod, &[recolored]));
+
+    // Old-side note anchors on single-side rows by exact pair.
+    let note_old = ReviewNote {
+        id: "n_old".into(),
+        file: "foo.rs".into(),
+        location: crate::notes::NoteLocation::Line {
+            coord: DiffCoord::from_row(&old_only_row).unwrap(),
+        },
+        text: "old note".into(),
+        original_source_rows: vec![old_only_row.clone()],
+        content_hash: LineHash::of_rows(std::slice::from_ref(&old_only_row)),
+        ..Default::default()
+    };
+    assert!(note_anchors_in_rows(&note_old, &rows));
+
+    // Cross-side range: start row then scan forward until the end row.
+    let second_del = row(crate::parse::RowKind::Del, Some(4), None, "old debt two");
+    let range_rows = vec![old_only_row.clone(), second_del.clone()];
+    let range_note = ReviewNote {
+        id: "n_range".into(),
+        file: "foo.rs".into(),
+        location: crate::notes::NoteLocation::Range {
+            start: DiffCoord::from_row(&old_only_row).unwrap(),
+            end: DiffCoord::from_row(&second_del).unwrap(),
+        },
+        text: "range note".into(),
+        original_source_rows: range_rows.clone(),
+        content_hash: LineHash::of_rows(&range_rows),
+        ..Default::default()
+    };
+    assert!(
+        note_anchors_in_rows(&range_note, &range_rows),
+        "range anchors when the window hash matches"
+    );
+
+    // A note whose hash covers only the start row does not anchor over the
+    // full window.
+    let start_only_hash = ReviewNote {
+        content_hash: LineHash::of_rows(std::slice::from_ref(&old_only_row)),
+        ..range_note.clone()
+    };
+    assert!(!note_anchors_in_rows(&start_only_hash, &range_rows));
+
+    // End coord not present after start -> unanchored.
+    let missing_end = ReviewNote {
+        location: crate::notes::NoteLocation::Range {
+            start: DiffCoord::from_row(&old_only_row).unwrap(),
+            end: DiffCoord {
+                old_line_num: NonZeroU32::new(999),
+                new_line_num: None,
+            },
+        },
+        ..range_note.clone()
+    };
+    assert!(!note_anchors_in_rows(&missing_end, &range_rows));
+
+    // Hashing a window of row references equals hashing the owned rows.
+    assert_eq!(
+        LineHash::of_hashable(&rows.iter().collect::<Vec<_>>()),
+        LineHash::of_rows(&rows).unwrap(),
+        "reference and owned windows hash identically"
     );
 }
 
 #[test]
-fn test_note_serialization_with_line_hash() {
+fn test_row_hash_is_complete_and_unambiguous() {
+    use crate::{
+        merge::RunKind,
+        parse::RowKind,
+        wire::{MovSide, OutputRun},
+    };
+
+    let run = |kind: RunKind, sgr: Option<u32>, text: &str| OutputRun {
+        kind,
+        color: TokenColor::Default,
+        sgr,
+        text: text.to_owned().into(),
+    };
+    let base = crate::wire::OutputRow {
+        kind: RowKind::Mod,
+        mov_side: None,
+        old_line: Some(12),
+        new_line: Some(15),
+        runs: vec![
+            run(RunKind::Ctx, None, "fn foo("),
+            run(RunKind::Add, None, "new"),
+        ],
+        wholesale: false,
+        group: None,
+    };
+    let h = |rows: &[crate::wire::OutputRow]| LineHash::of_rows(rows).unwrap();
+    let single = std::slice::from_ref(&base).to_vec();
+    let h0 = h(&single);
+
+    // Field-for-field completeness: mutating any field changes the hash.
+    let mut m = base.clone();
+    m.kind = RowKind::Ctx;
+    assert_ne!(h(std::slice::from_ref(&m)), h0, "kind");
+    let mut m = base.clone();
+    m.mov_side = Some(MovSide::Src);
+    assert_ne!(h(std::slice::from_ref(&m)), h0, "mov_side");
+    let mut m = base.clone();
+    m.old_line = Some(13);
+    assert_ne!(h(std::slice::from_ref(&m)), h0, "old_line");
+    let mut m = base.clone();
+    m.new_line = Some(16);
+    assert_ne!(h(std::slice::from_ref(&m)), h0, "new_line");
+    let mut m = base.clone();
+    m.wholesale = true;
+    assert_ne!(h(std::slice::from_ref(&m)), h0, "wholesale");
+    let mut m = base.clone();
+    m.group = Some(crate::parse::RowGroup::Anchor);
+    assert_ne!(h(std::slice::from_ref(&m)), h0, "group");
+    let mut m = base.clone();
+    m.runs[1].kind = RunKind::Ctx;
+    assert_ne!(h(std::slice::from_ref(&m)), h0, "run kind");
+    let mut m = base.clone();
+    m.runs[0].sgr = Some(1);
+    assert_ne!(h(std::slice::from_ref(&m)), h0, "run sgr");
+    let mut m = base.clone();
+    m.runs[1].text = "older".into();
+    assert_ne!(h(std::slice::from_ref(&m)), h0, "run text");
+
+    // Run-boundary ambiguity: distinct run splits of identical concatenated
+    // text never collide.
+    let split = crate::wire::OutputRow {
+        runs: vec![
+            run(RunKind::Ctx, None, "fn foo(n"),
+            run(RunKind::Add, None, "ew"),
+        ],
+        ..base.clone()
+    };
+    assert_ne!(h(std::slice::from_ref(&split)), h0);
+
+    // Run count participates.
+    let merged = crate::wire::OutputRow {
+        runs: vec![run(RunKind::Ctx, None, "fn foo(new")],
+        ..base.clone()
+    };
+    assert_ne!(h(std::slice::from_ref(&merged)), h0);
+
+    // Row count participates.
+    let two = vec![base.clone(), base.clone()];
+    assert_ne!(h(&two), h0);
+}
+
+#[test]
+fn test_diff_coord_invariants() {
+    use std::panic::{AssertUnwindSafe, catch_unwind};
+
+    // Both sides captured when available (mod/ctx rows carry both).
+    let coord = DiffCoord::from_numbers(Some(3), Some(12)).unwrap();
+    assert_eq!(coord.old_line_num.map(|n| n.get()), Some(3));
+    assert_eq!(coord.new_line_num.map(|n| n.get()), Some(12));
+
+    // Single-side coordinates remain single-side.
+    let old_only = DiffCoord::from_numbers(Some(7), None).unwrap();
+    assert!(old_only.new_line_num.is_none());
+    assert!(old_only.old_line_num.is_some());
+    let new_only = DiffCoord::from_numbers(None, Some(15)).unwrap();
+    assert!(new_only.old_line_num.is_none());
+    assert_eq!(new_only.new_line_num.map(|n| n.get()), Some(15));
+
+    // Zero line numbers are 0-indexed sentinels and get dropped.
+    let zeroed = DiffCoord::from_numbers(Some(0), Some(5)).unwrap();
+    assert!(zeroed.old_line_num.is_none());
+    assert_eq!(zeroed.new_line_num.map(|n| n.get()), Some(5));
+
+    // Not-both-None invariant: by construction returns None...
+    assert!(DiffCoord::from_numbers(None, None).is_none());
+    // ...and `new` asserts under the DbC precondition.
+    let panics = catch_unwind(AssertUnwindSafe(|| DiffCoord::new(None, None))).is_err();
+    assert!(
+        panics,
+        "DiffCoord::new(None, None) must violate the precondition"
+    );
+
+    // `from_row` captures both sides of a mod/ctx row.
+    let row = crate::wire::OutputRow {
+        kind: crate::parse::RowKind::Ctx,
+        mov_side: None,
+        old_line: Some(4),
+        new_line: Some(18),
+        runs: vec![crate::wire::OutputRun {
+            kind: crate::merge::RunKind::Ctx,
+            color: TokenColor::Default,
+            sgr: None,
+            text: "line".into(),
+        }],
+        wholesale: false,
+        group: None,
+    };
+    let coord = DiffCoord::from_row(&row).unwrap();
+    assert_eq!(coord.old_line_num.map(|n| n.get()), Some(4));
+    assert_eq!(coord.new_line_num.map(|n| n.get()), Some(18));
+}
+
+#[test]
+fn test_note_serialization_with_content_hash() {
     let hash = LineHash::from_hex("12345678").unwrap();
     let note = ReviewNote {
         id: "n1".into(),
         file: "src/lib.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 10, 10),
+        location: NoteLocation::line(DiffCoord::new_side(10)),
         text: "my note".into(),
         created_at: 1000,
-        line_hash: Some(hash),
+        content_hash: Some(hash),
         ..Default::default()
     };
     let json = serde_json::to_string(&note).unwrap();
-    assert!(json.contains("\"lineHash\":\"12345678\""));
+    assert!(json.contains("\"contentHash\":\"12345678\""));
+    assert!(
+        json.contains("\"location\":{\"kind\":\"line\",\"coord\":{\"newLineNum\":10}}"),
+        "wire shape: {json}"
+    );
 
-    // Deserialize note with lineHash
+    // Deserialize note with contentHash
     let deserialized: ReviewNote = serde_json::from_str(&json).unwrap();
-    assert_eq!(deserialized.line_hash, Some(hash));
+    assert_eq!(deserialized.content_hash, Some(hash));
 
-    // Deserialize note without lineHash (new schema)
-    let legacy_json = r#"{"id":"n2","file":"lib.rs","location":{"kind":"line","side":"new","start":5,"end":5},"text":"hi","createdAt":500}"#;
-    let legacy_note: ReviewNote = serde_json::from_str(legacy_json).unwrap();
-    assert_eq!(legacy_note.line_hash, None);
+    // Deserialize note without contentHash
+    let plain_json = r#"{"id":"n2","file":"lib.rs","location":{"kind":"line","coord":{"newLineNum":5}},"text":"hi","createdAt":500}"#;
+    let plain_note: ReviewNote = serde_json::from_str(plain_json).unwrap();
+    assert_eq!(plain_note.content_hash, None);
 }
 
 #[test]
 fn test_query_notes_for_file_scoping_and_standalone() {
     let mut db = NotesDB::new();
     let note1 = ReviewNote {
         id: "n1".into(),
         file: "src/lib.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 10, 10),
+        location: NoteLocation::line(DiffCoord::new_side(10)),
         text: "note on scoped commit".into(),
         created_at: 1000,
-        line_hash: None,
+        content_hash: None,
         ..Default::default()
     };
     let note2 = ReviewNote {
         id: "n2".into(),
         file: "src/other.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 20, 20),
+        location: NoteLocation::line(DiffCoord::new_side(20)),
         text: "note on other file".into(),
         created_at: 1001,
-        line_hash: None,
+        content_hash: None,
         ..Default::default()
     };
     add_note(&mut db, "myrepo@commit123", note1.clone());
     add_note(&mut db, "standalone_repo", note2.clone());

@@ -744,21 +1010,21 @@
     let mut db = NotesDB::new();
     let note1 = ReviewNote {
         id: "n1".into(),
         file: "src/lib.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 10, 10),
+        location: NoteLocation::line(DiffCoord::new_side(10)),
         text: "note on lib".into(),
         created_at: 1000,
-        line_hash: None,
+        content_hash: None,
         ..Default::default()
     };
     let note2 = ReviewNote {
         id: "n2".into(),
         file: "src/untouched.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 20, 20),
+        location: NoteLocation::line(DiffCoord::new_side(20)),
         text: "note on untouched".into(),
         created_at: 1001,
-        line_hash: None,
+        content_hash: None,
         ..Default::default()
     };
     add_note(&mut db, "myrepo@commit123", note1);
     add_note(&mut db, "myrepo@commit123", note2);

@@ -817,40 +1083,40 @@
     // Serialization & backward compatibility
     let note_open = ReviewNote {
         id: "1".into(),
         file: "a.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 1, 1),
+        location: NoteLocation::line(DiffCoord::new_side(1)),
         text: "hello".into(),
         created_at: 100,
-        line_hash: None,
+        content_hash: None,
         status: NoteStatus::Open,
-        source_lines: None,
+        original_source_rows: Vec::new(),
     };
     let json_open = serde_json::to_string(&note_open).unwrap();
     assert!(!json_open.contains("\"status\""));
-    assert!(!json_open.contains("\"sourceLines\""));
+    assert!(!json_open.contains("\"contentHash\""));
 
     let note_in_progress = ReviewNote {
         status: NoteStatus::InProgress,
-        source_lines: Some("fn foo() {}".into()),
+        content_hash: Some(LineHash::from_hex("deadbeef").unwrap()),
         ..note_open.clone()
     };
     let json_ip = serde_json::to_string(&note_in_progress).unwrap();
     assert!(json_ip.contains("\"status\":\"inProgress\""));
-    assert!(json_ip.contains("\"sourceLines\":\"fn foo() {}\""));
+    assert!(json_ip.contains("\"contentHash\":"));
 
     let note_resolved = ReviewNote {
         status: NoteStatus::Resolved,
         ..note_open.clone()
     };
     let json_res = serde_json::to_string(&note_resolved).unwrap();
     assert!(json_res.contains("\"status\":\"resolved\""));
 
-    // Deserialization without status or sourceLines defaults properly
-    let raw_legacy = r#"{"id":"2","file":"b.rs","location":{"kind":"line","side":"new","start":5,"end":5},"text":"legacy","createdAt":200}"#;
-    let parsed: ReviewNote = serde_json::from_str(raw_legacy).unwrap();
+    // Deserialization without status defaults properly
+    let raw = r#"{"id":"2","file":"b.rs","location":{"kind":"line","coord":{"newLineNum":5}},"text":"plain","createdAt":200}"#;
+    let parsed: ReviewNote = serde_json::from_str(raw).unwrap();
     assert_eq!(parsed.status, NoteStatus::Open);
-    assert_eq!(parsed.source_lines, None);
+    assert_eq!(parsed.content_hash, None);
 }
 
 #[test]
 fn test_reply_to_note_text() {

@@ -870,14 +1136,14 @@
     let mut db = NotesDB::new();
     let note = ReviewNote {
         id: "n1".into(),
         file: "src/lib.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 10, 10),
+        location: NoteLocation::line(DiffCoord::new_side(10)),
         text: "initial comment".into(),
         created_at: 1000,
-        line_hash: None,
+        content_hash: None,
         status: NoteStatus::Open,
-        source_lines: Some("let x = 1;".into()),
+        original_source_rows: Vec::new(),
     };
     add_note(&mut db, "repo1", note);
 
     // set_note_status_by_id

@@ -944,24 +1210,24 @@
     let mut db = NotesDB::new();
     let note1 = ReviewNote {
         id: "abc-123".into(),
         file: "src/main.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 10, 10),
+        location: NoteLocation::line(DiffCoord::new_side(10)),
         text: "first note".into(),
         created_at: 100,
-        line_hash: None,
+        content_hash: None,
         status: NoteStatus::Open,
-        source_lines: Some("println!();".into()),
+        original_source_rows: Vec::new(),
     };
     let note2 = ReviewNote {
         id: "def-456".into(),
         file: "src/util.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::Old, 20, 20),
+        location: NoteLocation::line(DiffCoord::old_side(20)),
         text: "second note".into(),
         created_at: 200,
-        line_hash: None,
+        content_hash: None,
         status: NoteStatus::InProgress,
-        source_lines: None,
+        original_source_rows: Vec::new(),
     };
     add_note(&mut db, "myrepo@commit1", note1);
     add_note(&mut db, "other@commit2", note2);
 

@@ -999,50 +1265,59 @@
     assert_eq!(id1.split('-').count(), 3);
 }
 
 #[test]
-fn test_extract_source_lines() {
-    let content = "line 1\nline 2\nline 3\nline 4\nline 5";
-    // Single line
-    assert_eq!(extract_source_lines(content, 1, 1), Some("line 1".into()));
-    assert_eq!(extract_source_lines(content, 3, 3), Some("line 3".into()));
-    // Multi-line range
-    assert_eq!(
-        extract_source_lines(content, 2, 4),
-        Some("line 2\nline 3\nline 4".into())
-    );
-    // Full content
-    assert_eq!(extract_source_lines(content, 1, 5), Some(content.into()));
-    // End clamped to EOF
-    assert_eq!(
-        extract_source_lines(content, 4, 10),
-        Some("line 4\nline 5".into())
-    );
-    // Out of bounds
-    assert_eq!(extract_source_lines(content, 0, 1), None);
-    assert_eq!(extract_source_lines(content, 4, 2), None);
-    assert_eq!(extract_source_lines(content, 6, 10), None);
-    // Empty content
-    assert_eq!(extract_source_lines("", 1, 1), None);
-}
+fn test_coord_and_location_label_formatting() {
+    // 1. Single coordinate with new line: shows new line without labelling it
+    let new_only = DiffCoord::new_side(42);
+    assert_eq!(new_only.label(), "42");
+    assert_eq!(NoteLocation::line(new_only).label(), "42");
 
-#[test]
-fn test_synthesize_source_lines_from_disk() {
-    let tmp = tempfile::tempdir().unwrap();
-    let file_path = tmp.path().join("foo.rs");
-    fs::write(&file_path, "fn main() {\n    println!(\"hello\");\n}\n").unwrap();
+    // 2. Single coordinate with both old and new (same): shows line number without
+    //    labelling it
+    let both_same = DiffCoord::both(15, 15);
+    assert_eq!(both_same.label(), "15");
+    assert_eq!(NoteLocation::line(both_same).label(), "15");
 
-    // From direct path
-    let lines = synthesize_source_lines(None, file_path.to_str().unwrap(), Side::New, 2, 2);
-    assert_eq!(lines, Some("    println!(\"hello\");".into()));
+    // 3. Single coordinate with both old and new (different, e.g. on mod row):
+    // only shows "new" coord without labelling it
+    let both_diff = DiffCoord::both(30, 32);
+    assert_eq!(both_diff.label(), "32");
+    assert_eq!(NoteLocation::line(both_diff).label(), "32");
 
-    // From repo relative path
-    let rel_lines = synthesize_source_lines(Some(tmp.path()), "foo.rs", Side::New, 1, 2);
-    assert_eq!(
-        rel_lines,
-        Some("fn main() {\n    println!(\"hello\");".into())
-    );
+    // 4. Single coordinate with old line only (e.g. deletion row): shows "old"
+    //    coord
+    let old_only = DiffCoord::old_side(10);
+    assert_eq!(old_only.label(), "old 10");
+    assert_eq!(NoteLocation::line(old_only).label(), "old 10");
 
-    // Non-existent file
-    let missing = synthesize_source_lines(Some(tmp.path()), "nonexistent.rs", Side::New, 1, 1);
-    assert_eq!(missing, None);
+    // 5. Range over modification rows: old 1615/new 1617 to old 1616/new 1618 ->
+    //    simply "1617-1618"
+    let mod_start = DiffCoord::both(1615, 1617);
+    let mod_end = DiffCoord::both(1616, 1618);
+    let range_mod = NoteLocation::range(mod_start, mod_end);
+    assert_eq!(range_mod.label(), "1617-1618");
+
+    // 6. Range from modification row to deletion row: old 8/new 12 to old 10 ->
+    //    "12-old 10"
+    let mixed_start = DiffCoord::both(8, 12);
+    let mixed_end = DiffCoord::old_side(10);
+    let range_mixed = NoteLocation::range(mixed_start, mixed_end);
+    assert_eq!(range_mixed.label(), "12-old 10");
+
+    // 7. Range over deletion rows only: old 5 to old 9 -> "old 5-old 9"
+    let del_start = DiffCoord::old_side(5);
+    let del_end = DiffCoord::old_side(9);
+    let range_del = NoteLocation::range(del_start, del_end);
+    assert_eq!(range_del.label(), "old 5-old 9");
+
+    // 8. Range from deletion row to addition row: old 5 to new 12 -> "old 5-12"
+    let del_to_add = NoteLocation::range(DiffCoord::old_side(5), DiffCoord::new_side(12));
+    assert_eq!(del_to_add.label(), "old 5-12");
+
+    // 9. File-level note -> "file"
+    assert_eq!(NoteLocation::File.label(), "file");
+
+    // 10. Empty coordinate (both None) -> empty string
+    let empty_coord = DiffCoord::from_numbers(None, None);
+    assert_eq!(empty_coord, None);
 }
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/pipeline/tests.rs</b> <code>(88kB: -108 +140)</code></summary>

```diff
@@ -1062,9 +1062,9 @@
 }
 
 #[test]
 fn test_pipeline_notes_counts_with_resolved_repo() {
-    use crate::notes::{ReviewNote, add_note};
+    use crate::notes::add_note;
 
     let diff = "diff --git a/a.txt b/a.txt\n--- a/a.txt\n+++ b/a.txt\n@@ -1,2 +1,2 @@\n-old one\n+new one\n old two\n";
     let mut db = crate::notes::NotesDB::new();
     for (i, text) in ["note one", "note two"].iter().enumerate() {

@@ -1073,12 +1073,12 @@
             "myrepo",
             ReviewNote {
                 id: format!("n{i}"),
                 file: "a.txt".to_string(),
-                location: crate::notes::NoteLocation::line(crate::notes::Side::New, 1, 1),
+                location: crate::notes::NoteLocation::line(crate::notes::DiffCoord::new_side(1)),
                 text: text.to_string(),
                 created_at: 0,
-                line_hash: None,
+                content_hash: None,
                 ..Default::default()
             },
         );
     }

@@ -1088,12 +1088,12 @@
         "myrepo",
         ReviewNote {
             id: "other".to_string(),
             file: "unrelated.rs".to_string(),
-            location: crate::notes::NoteLocation::line(crate::notes::Side::New, 1, 1),
+            location: crate::notes::NoteLocation::line(crate::notes::DiffCoord::new_side(1)),
             text: "other".to_string(),
             created_at: 0,
-            line_hash: None,
+            content_hash: None,
             ..Default::default()
         },
     );
 

@@ -1131,12 +1131,11 @@
         "myrepo",
         ReviewNote {
             id: "n_open".to_string(),
             file: "a.txt".to_string(),
-            location: crate::notes::NoteLocation::line(crate::notes::Side::New, 1, 1),
+            location: crate::notes::NoteLocation::line(crate::notes::DiffCoord::new_side(1)),
             text: "open note".to_string(),
             status: NoteStatus::Open,
-            source_lines: Some("new one".to_string()),
             ..Default::default()
         },
     );
     add_note(

@@ -1144,9 +1143,9 @@
         "myrepo",
         ReviewNote {
             id: "n_in_progress".to_string(),
             file: "a.txt".to_string(),
-            location: crate::notes::NoteLocation::line(crate::notes::Side::New, 1, 1),
+            location: crate::notes::NoteLocation::line(crate::notes::DiffCoord::new_side(1)),
             text: "in progress note".to_string(),
             status: NoteStatus::InProgress,
             ..Default::default()
         },

@@ -1156,9 +1155,9 @@
         "myrepo",
         ReviewNote {
             id: "n_resolved".to_string(),
             file: "a.txt".to_string(),
-            location: crate::notes::NoteLocation::line(crate::notes::Side::New, 1, 1),
+            location: crate::notes::NoteLocation::line(crate::notes::DiffCoord::new_side(1)),
             text: "resolved note".to_string(),
             status: NoteStatus::Resolved,
             ..Default::default()
         },

@@ -1178,12 +1177,8 @@
         2,
         "only active notes in default output"
     );
     assert_eq!(out.files[0].notes[0].status, NoteStatus::Open);
-    assert_eq!(
-        out.files[0].notes[0].source_lines.as_deref(),
-        Some("new one")
-    );
     assert_eq!(out.files[0].notes[1].status, NoteStatus::InProgress);
 
     let total = out.total_counts();
     assert_eq!(total.notes, 1);

@@ -1204,39 +1199,39 @@
 }
 
 #[test]
 fn test_pipeline_preserves_all_notes_in_counts() {
-    use crate::notes::{LineHash, ReviewNote, add_note, hash_line_content};
+    use crate::notes::{LineHash, ReviewNote, add_note};
 
     let diff = "diff --git a/a.txt b/a.txt\n--- a/a.txt\n+++ b/a.txt\n@@ -1,2 +1,2 @@\n-old one\n+new one\n old two\n";
     let mut db = crate::notes::NotesDB::new();
 
-    // 1. Cleanly anchored note (matching line_hash) -> kept
+    // 1. Note with a content_hash -> kept
     add_note(
         &mut db,
         "myrepo",
         ReviewNote {
             id: "clean".into(),
             file: "a.txt".into(),
-            location: crate::notes::NoteLocation::line(crate::notes::Side::New, 1, 1),
+            location: crate::notes::NoteLocation::line(crate::notes::DiffCoord::new_side(1)),
             text: "clean note".into(),
             created_at: 0,
-            line_hash: Some(hash_line_content("new one")),
+            content_hash: Some(LineHash::from_hex("0000bad1").unwrap()),
             ..Default::default()
         },
     );
 
-    // 2. Mismatched line_hash note -> kept (displayed on file banner)
+    // 2. Note whose hash matches nothing -> kept (displayed on file banner)
     add_note(
         &mut db,
         "myrepo",
         ReviewNote {
             id: "mismatch".into(),
             file: "a.txt".into(),
-            location: crate::notes::NoteLocation::line(crate::notes::Side::New, 1, 1),
+            location: crate::notes::NoteLocation::line(crate::notes::DiffCoord::new_side(1)),
             text: "mismatched note".into(),
             created_at: 0,
-            line_hash: Some(LineHash::from_hex("deadbeef").unwrap()),
+            content_hash: Some(LineHash::from_hex("deadbeef").unwrap()),
             ..Default::default()
         },
     );
 

@@ -1246,28 +1241,28 @@
         "myrepo",
         ReviewNote {
             id: "orphan".into(),
             file: "a.txt".into(),
-            location: crate::notes::NoteLocation::line(crate::notes::Side::New, 9999, 9999),
+            location: crate::notes::NoteLocation::line(crate::notes::DiffCoord::new_side(9999)),
             text: "orphan note".into(),
             created_at: 0,
-            line_hash: Some(hash_line_content("some content")),
+            content_hash: Some(LineHash::from_hex("deadbeef").unwrap()),
             ..Default::default()
         },
     );
 
-    // 4. Legacy note without line_hash on an existing line -> kept (displayed on
-    //    file banner)
+    // 4. Note without a content_hash on an existing line -> kept (displayed on file
+    //    banner)
     add_note(
         &mut db,
         "myrepo",
         ReviewNote {
-            id: "legacy".into(),
+            id: "unhashed".into(),
             file: "a.txt".into(),
-            location: crate::notes::NoteLocation::line(crate::notes::Side::New, 2, 2),
-            text: "legacy note".into(),
+            location: crate::notes::NoteLocation::line(crate::notes::DiffCoord::new_side(2)),
+            text: "unhashed note".into(),
             created_at: 0,
-            line_hash: None,
+            content_hash: None,
             ..Default::default()
         },
     );
 

@@ -1275,13 +1270,13 @@
     let out = run_pipeline_full(diff, None, None, opts);
     assert_eq!(out.files.len(), 1);
     assert_eq!(
         out.files[0].counts.notes, 4,
-        "all notes (clean, mismatch, orphan, legacy) must be retained in counts"
+        "all notes (clean, mismatch, orphan, unhashed) must be retained in counts"
     );
     assert_eq!(out.files[0].notes.len(), 4);
     let note_ids: Vec<_> = out.files[0].notes.iter().map(|n| n.id.as_str()).collect();
-    assert_eq!(note_ids, vec!["clean", "mismatch", "orphan", "legacy"]);
+    assert_eq!(note_ids, vec!["clean", "mismatch", "orphan", "unhashed"]);
     assert_eq!(out.total_counts().notes, 4);
 }
 
 #[test]

@@ -1681,11 +1676,61 @@
     assert_eq!(file.fences.len(), 1);
     assert_eq!(file.fences[0].lang, "");
 }
 
+/// Build a gap-note fixture: context rows for the span `start..=end` with
+/// per-line content from `line_text`, plus the matching note whose location,
+/// stored rows, and content hash derive from those rows.
+fn gap_note(
+    id: &str,
+    text: &str,
+    start: u32,
+    end: u32,
+    new_side: bool,
+    line_text: impl Fn(u32) -> String,
+) -> crate::notes::ReviewNote {
+    let rows: Vec<crate::wire::OutputRow> = (start..=end)
+        .map(|n| crate::wire::OutputRow {
+            kind: RowKind::Ctx,
+            mov_side: None,
+            // New-side gap rows carry both coordinates (old == new in
+            // unchanged regions); old-side gap rows carry only the old one.
+            old_line: Some(n),
+            new_line: new_side.then_some(n),
+            runs: vec![crate::wire::OutputRun {
+                kind: crate::merge::RunKind::Ctx,
+                color: TokenColor::Default,
+                sgr: None,
+                text: line_text(n).into(),
+            }],
+            wholesale: false,
+            group: None,
+        })
+        .collect();
+    let first = crate::notes::DiffCoord::from_row(&rows[0]).unwrap();
+    let last = crate::notes::DiffCoord::from_row(rows.last().unwrap()).unwrap();
+    crate::notes::ReviewNote {
+        id: id.into(),
+        file: "test.rs".into(),
+        location: if start == end {
+            crate::notes::NoteLocation::Line { coord: first }
+        } else {
+            crate::notes::NoteLocation::Range {
+                start: first,
+                end: last,
+            }
+        },
+        text: text.into(),
+        created_at: 1000,
+        original_source_rows: rows.clone(),
+        content_hash: crate::notes::LineHash::of_rows(&rows),
+        ..Default::default()
+    }
+}
+
 #[test]
 fn test_isolated_note_hunk_synthesis() {
-    use crate::notes::{LineHash, ReviewNote, add_note};
+    use crate::notes::add_note;
 
     let mut lines = Vec::new();
     for i in 1..=100 {
         lines.push(format!("line {i}"));

@@ -1705,18 +1750,15 @@
     let mut new_content = HashMap::new();
     new_content.insert("test.rs".to_string(), full_content);
 
     let mut db = HashMap::new();
-    let note = ReviewNote {
-        id: "note-isolated".into(),
-        file: "test.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 80, 80),
-        text: "isolated review note".into(),
-        created_at: 1000,
-        line_hash: Some(LineHash::from_content("line 80")),
-        ..Default::default()
-    };
-    add_note(&mut db, "repo", note);
+    add_note(
+        &mut db,
+        "repo",
+        gap_note("note-isolated", "isolated review note", 80, 80, true, |n| {
+            format!("line {n}")
+        }),
+    );
 
     let opts = PipelineOptions::default()
         .with_notes(Some(db), Some("repo".to_string()))
         .with_visual_context(4);

@@ -1742,9 +1784,9 @@
 }
 
 #[test]
 fn test_boundary_adjacent_note_merging() {
-    use crate::notes::{LineHash, ReviewNote, add_note};
+    use crate::notes::add_note;
 
     let mut lines = Vec::new();
     for i in 1..=100 {
         lines.push(format!("line {i}"));

@@ -1766,18 +1808,20 @@
 
     let mut db = HashMap::new();
     // Diff hunk with visual_context=4 ends around line 12 + 4 = 16.
     // Note at line 20 is distance 4 from hunk end (<= 2*N = 8), so it merges.
-    let note = ReviewNote {
-        id: "note-adjacent".into(),
-        file: "test.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 20, 20),
-        text: "boundary adjacent note".into(),
-        created_at: 1000,
-        line_hash: Some(LineHash::from_content("line 20")),
-        ..Default::default()
-    };
-    add_note(&mut db, "repo", note);
+    add_note(
+        &mut db,
+        "repo",
+        gap_note(
+            "note-adjacent",
+            "boundary adjacent note",
+            20,
+            20,
+            true,
+            |n| format!("line {n}"),
+        ),
+    );
 
     let opts = PipelineOptions::default()
         .with_notes(Some(db), Some("repo".to_string()))
         .with_visual_context(4);

@@ -1806,9 +1850,9 @@
 }
 
 #[test]
 fn test_multi_note_clustering_in_gap() {
-    use crate::notes::{LineHash, ReviewNote, add_note};
+    use crate::notes::add_note;
 
     let mut lines = Vec::new();
     for i in 1..=100 {
         lines.push(format!("line {i}"));

@@ -1830,28 +1874,22 @@
 
     let mut db = HashMap::new();
     // Note 1 at line 60, Note 2 at line 65. Distance is 5 <= 2*N = 8, so cluster
     // together.
-    let note1 = ReviewNote {
-        id: "note-cluster-1".into(),
-        file: "test.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 60, 60),
-        text: "cluster 1".into(),
-        created_at: 1000,
-        line_hash: Some(LineHash::from_content("line 60")),
-        ..Default::default()
-    };
-    let note2 = ReviewNote {
-        id: "note-cluster-2".into(),
-        file: "test.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 65, 65),
-        text: "cluster 2".into(),
-        created_at: 1001,
-        line_hash: Some(LineHash::from_content("line 65")),
-        ..Default::default()
-    };
-    add_note(&mut db, "repo", note1);
-    add_note(&mut db, "repo", note2);
+    add_note(
+        &mut db,
+        "repo",
+        gap_note("note-cluster-1", "cluster 1", 60, 60, true, |n| {
+            format!("line {n}")
+        }),
+    );
+    add_note(
+        &mut db,
+        "repo",
+        gap_note("note-cluster-2", "cluster 2", 65, 65, true, |n| {
+            format!("line {n}")
+        }),
+    );
 
     let opts = PipelineOptions::default()
         .with_notes(Some(db), Some("repo".to_string()))
         .with_visual_context(4);

@@ -1878,9 +1916,9 @@
 }
 
 #[test]
 fn test_missing_snapshot_content_fallback() {
-    use crate::notes::{LineHash, ReviewNote, add_note};
+    use crate::notes::add_note;
 
     let diff = "\
 diff --git a/test.rs b/test.rs
 --- a/test.rs

@@ -1894,12 +1932,14 @@
     let mut db = HashMap::new();
     let note = ReviewNote {
         id: "note-no-snap".into(),
         file: "test.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 80, 80),
+        location: crate::notes::NoteLocation::line(crate::notes::DiffCoord::new_side(80)),
         text: "note without snapshot".into(),
         created_at: 1000,
-        line_hash: Some(LineHash::from_content("line 80")),
+        // No stored rows and no content hash: the note cannot anchor, so no
+        // context hunk may be synthesized for it.
+        content_hash: None,
         ..Default::default()
     };
     add_note(&mut db, "repo", note);
 

@@ -1918,9 +1958,9 @@
 }
 
 #[test]
 fn test_note_on_old_side_gap_line_mapping() {
-    use crate::notes::{LineHash, ReviewNote, add_note};
+    use crate::notes::add_note;
 
     // Old file: 100 lines
     let mut old_lines = Vec::new();
     for i in 1..=100 {

@@ -1960,18 +2000,15 @@
     old_map.insert("test.rs".to_string(), old_content);
 
     let mut db = HashMap::new();
     // Note on Old side at line 50. Delta is +3, so new line is 53.
-    let note = ReviewNote {
-        id: "note-old-side".into(),
-        file: "test.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::Old, 50, 50),
-        text: "old side note".into(),
-        created_at: 1000,
-        line_hash: Some(LineHash::from_content("old line 50")),
-        ..Default::default()
-    };
-    add_note(&mut db, "repo", note);
+    add_note(
+        &mut db,
+        "repo",
+        gap_note("note-old-side", "old side note", 50, 50, false, |n| {
+            format!("old line {n}")
+        }),
+    );
 
     let opts = PipelineOptions::default()
         .with_notes(Some(db), Some("repo".to_string()))
         .with_visual_context(4);

@@ -2018,20 +2055,16 @@
     let mut old_map = HashMap::new();
     old_map.insert("test.rs".to_string(), old_content);
 
     // Note 1: multi-line note (lines 50..=52) that matches cleanly and is unique.
-    let hash = crate::notes::LineHash::from_lines(["line 50", "line 51", "line 52"]);
-    let note_matching = ReviewNote {
-        id: "note-unique".into(),
-        file: "test.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 50, 52),
-        text: "clean match".into(),
-        line_hash: Some(hash),
-        ..Default::default()
-    };
-
     let mut db = HashMap::new();
-    crate::notes::add_note(&mut db, "repo", note_matching);
+    crate::notes::add_note(
+        &mut db,
+        "repo",
+        gap_note("note-unique", "clean match", 50, 52, true, |n| {
+            format!("line {n}")
+        }),
+    );
 
     let opts = PipelineOptions::default()
         .with_notes(Some(db), Some("repo".to_string()))
         .with_visual_context(4);

@@ -2049,20 +2082,18 @@
         2,
         "Hunk must be synthesized for cleanly anchored note"
     );
 
-    // Note 2: line_hash does NOT match -> no hunk synthesized!
-    let wrong_hash = crate::notes::LineHash::from_lines(["changed 50", "changed 51", "changed 52"]);
-    let note_mismatched = ReviewNote {
-        id: "note-mismatched".into(),
-        file: "test.rs".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 50, 52),
-        text: "mismatch".into(),
-        line_hash: Some(wrong_hash),
-        ..Default::default()
-    };
+    // Note 2: stored rows do NOT match the file content -> gate rejects the
+    // note and no hunk is synthesized!
     let mut db2 = HashMap::new();
-    crate::notes::add_note(&mut db2, "repo", note_mismatched);
+    crate::notes::add_note(
+        &mut db2,
+        "repo",
+        gap_note("note-mismatched", "mismatch", 50, 52, true, |n| {
+            format!("changed {n}")
+        }),
+    );
     let opts2 = PipelineOptions::default()
         .with_notes(Some(db2), Some("repo".to_string()))
         .with_visual_context(4);
 
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/repo/tests.rs</b> <code>(10kB: -1 +1)</code></summary>

```diff
@@ -245,9 +245,9 @@
     let mut db = crate::notes::NotesDB::new();
     let note = crate::notes::ReviewNote {
         id: "n1".into(),
         file: "file.txt".into(),
-        location: crate::notes::NoteLocation::line(crate::notes::Side::New, 1, 1),
+        location: crate::notes::NoteLocation::line(crate::notes::DiffCoord::new_side(1)),
         text: "Note".into(),
         ..Default::default()
     };
     crate::notes::add_note(&mut db, &format!("myrepo@{c1}"), note.clone());
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/diff/tests.rs</b> <code>(26kB ➞ 29kB: -14 +73)</code></summary>

```diff
@@ -163,15 +163,17 @@
         fences: vec![],
         notes: vec![OutputNote {
             id: "n1".to_string(),
             file: "src/lib.rs".to_string(),
-            location: diffuse_core::notes::NoteLocation::line(diffuse_core::notes::Side::New, 1, 1),
+            location: diffuse_core::notes::NoteLocation::line(
+                diffuse_core::notes::DiffCoord::new_side(1),
+            ),
             text: "a note".to_string(),
             created_at: 0,
             runs: vec![],
-            line_hash: None,
+            content_hash: None,
             status: diffuse_core::notes::NoteStatus::Open,
-            source_lines: None,
+            original_source_rows: Vec::new(),
         }],
         content_runs: vec![],
         rows: vec![],
         is_binary: false,

@@ -318,8 +320,20 @@
 }
 
 #[test]
 fn test_render_file_diff_renders_inline_note_callouts() {
+    // The anchored add row: the line note's hash derives from it.
+    let anchored_add_row = OutputRow {
+        kind: RowKind::Add,
+        mov_side: None,
+        new_line: Some(2),
+        old_line: None,
+        runs: vec![OutputRun::new(RunKind::Add, "line 2".to_string())],
+        wholesale: false,
+        group: None,
+    };
+    let line_note_hash =
+        diffuse_core::notes::LineHash::of_rows(std::slice::from_ref(&anchored_add_row));
     let file = OutputFile {
         path: "src/lib.rs".to_string(),
         old_path: None,
         old_mode: None,

@@ -362,33 +376,30 @@
             OutputNote {
                 id: "banner-note".to_string(),
                 file: "src/lib.rs".to_string(),
                 location: diffuse_core::notes::NoteLocation::line(
-                    diffuse_core::notes::Side::New,
-                    999,
-                    999,
+                    diffuse_core::notes::DiffCoord::new_side(999),
                 ),
                 text: "Unanchored banner note".to_string(),
                 created_at: 0,
                 runs: vec![],
-                line_hash: None,
+                content_hash: None,
                 status: diffuse_core::notes::NoteStatus::Open,
-                source_lines: None,
+                original_source_rows: Vec::new(),
             },
             OutputNote {
                 id: "line-note".to_string(),
                 file: "src/lib.rs".to_string(),
                 location: diffuse_core::notes::NoteLocation::line(
-                    diffuse_core::notes::Side::New,
-                    2,
-                    2,
+                    diffuse_core::notes::DiffCoord::new_side(2),
                 ),
                 text: "Anchored line note".to_string(),
                 created_at: 0,
                 runs: vec![],
-                line_hash: Some(diffuse_core::notes::LineHash::from_content("line 2")),
+                // Complete structural hash over the anchored add row.
+                content_hash: line_note_hash,
                 status: diffuse_core::notes::NoteStatus::InProgress,
-                source_lines: None,
+                original_source_rows: Vec::new(),
             },
         ],
         content_runs: vec![],
         rows: vec![],

@@ -445,15 +456,17 @@
         fences: vec![],
         notes: vec![OutputNote {
             id: "wrap-note".to_string(),
             file: "src/lib.rs".to_string(),
-            location: diffuse_core::notes::NoteLocation::line(diffuse_core::notes::Side::New, 1, 1),
+            location: diffuse_core::notes::NoteLocation::line(
+                diffuse_core::notes::DiffCoord::new_side(1),
+            ),
             text: "This is a long review note with enough content that it will definitely wrap differently at narrow versus wide widths.".to_string(),
             created_at: 0,
             runs: vec![],
-            line_hash: None,
+            content_hash: None,
             status: diffuse_core::notes::NoteStatus::Open,
-            source_lines: None,
+            original_source_rows: Vec::new(),
         }],
         content_runs: vec![],
         rows: vec![],
         is_binary: false,

@@ -764,4 +777,48 @@
         diff_lines[1].starts_with("\x1b[48;"),
         "continuation line must preserve row background tint"
     );
 }
+
+#[test]
+fn test_render_source_rows_mirrors_grid_rendering() {
+    let theme = DiffuseTheme::DEFAULT;
+    let rows = vec![
+        crate::core::wire::OutputRow {
+            kind: crate::core::parse::RowKind::Ctx,
+            mov_side: None,
+            old_line: Some(10),
+            new_line: Some(10),
+            runs: vec![OutputRun::new(RunKind::Ctx, "unchanged line".to_string())],
+            wholesale: false,
+            group: None,
+        },
+        crate::core::wire::OutputRow {
+            kind: crate::core::parse::RowKind::Add,
+            mov_side: None,
+            old_line: None,
+            new_line: Some(11),
+            runs: vec![OutputRun::new(RunKind::Add, "added line".to_string())],
+            wholesale: false,
+            group: None,
+        },
+    ];
+
+    // Styled prefixes: gutter line numbers and row tints match the diff grid.
+    let styled = render_source_rows(&rows, &theme, 0, true);
+    assert_eq!(styled.len(), 2, "one rendered line per row");
+    let plain_ctx = strip_ansi(&styled[0]);
+    assert!(plain_ctx.starts_with("  10  "), "ctx gutter: {plain_ctx:?}");
+    assert!(plain_ctx.contains("unchanged line"));
+    let plain_add = strip_ansi(&styled[1]);
+    assert!(
+        plain_add.starts_with("  11 +"),
+        "add row renders its number and sign: {plain_add:?}"
+    );
+    assert!(plain_add.contains("added line"));
+    assert!(styled[1].starts_with("\x1b["), "styled prefixes carry ANSI");
+
+    // Plain prefixes: bare sign gutters.
+    let plain = render_source_rows(&rows, &theme, 0, false);
+    let plain0 = strip_ansi(&plain[0]);
+    assert!(plain0.starts_with("  10 "), "plain ctx gutter: {plain0:?}");
+}
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/markdown/tests.rs</b> <code>(41kB ➞ 43kB: -43 +114)</code></summary>

```diff
@@ -97,18 +97,16 @@
                 notes: vec![OutputNote {
                     id: "n1".to_string(),
                     file: "src/main.rs".to_string(),
                     location: diffuse_core::notes::NoteLocation::line(
-                        diffuse_core::notes::Side::New,
-                        2,
-                        2,
+                        diffuse_core::notes::DiffCoord::new_side(2),
                     ),
                     text: "Great greeting update!".to_string(),
                     created_at: 123456789,
                     runs: vec![],
-                    line_hash: None,
+                    content_hash: None,
                     status: NoteStatus::Open,
-                    source_lines: None,
+                    original_source_rows: Vec::new(),
                 }],
                 content_runs: vec![],
                 rows: vec![],
                 is_binary: false,

@@ -269,9 +267,9 @@
         collapsible: false,
         default_open: false,
         include_notes: false,
         show_resolved_notes: false,
-        show_source_lines: false,
+        show_source: false,
         colorize: false,
         theme: DiffuseTheme::DEFAULT,
     };
     let md1 = render_markdown_output(&output, &opts_no_summary_no_collapse);

@@ -286,9 +284,9 @@
         collapsible: true,
         default_open: false,
         include_notes: true,
         show_resolved_notes: false,
-        show_source_lines: false,
+        show_source: false,
         colorize: false,
         theme: DiffuseTheme::DEFAULT,
     };
     let md2 = render_markdown_output(&output, &opts_closed);

@@ -362,19 +360,18 @@
                 fences: vec![],
                 notes: vec![OutputNote {
                     id: "n2".to_string(),
                     file: "src/lib.rs".to_string(),
-                    location: diffuse_core::notes::NoteLocation::line(
-                        diffuse_core::notes::Side::Old,
-                        10,
-                        15,
+                    location: diffuse_core::notes::NoteLocation::range(
+                        diffuse_core::notes::DiffCoord::old_side(10),
+                        diffuse_core::notes::DiffCoord::old_side(15),
                     ),
                     text: "Multi-line removal comment".to_string(),
                     created_at: 987654321,
                     runs: vec![],
-                    line_hash: None,
+                    content_hash: None,
                     status: NoteStatus::Open,
-                    source_lines: None,
+                    original_source_rows: Vec::new(),
                 }],
                 content_runs: vec![],
                 rows: vec![],
                 is_binary: false,

@@ -1007,37 +1004,43 @@
     output.files[0].notes = vec![
         OutputNote {
             id: "n_open".to_string(),
             file: "src/main.rs".to_string(),
-            location: diffuse_core::notes::NoteLocation::line(diffuse_core::notes::Side::New, 2, 2),
+            location: diffuse_core::notes::NoteLocation::line(
+                diffuse_core::notes::DiffCoord::new_side(2),
+            ),
             text: "Open comment".to_string(),
             created_at: 100,
             runs: vec![],
-            line_hash: None,
+            content_hash: None,
             status: NoteStatus::Open,
-            source_lines: None,
+            original_source_rows: Vec::new(),
         },
         OutputNote {
             id: "n_in_progress".to_string(),
             file: "src/main.rs".to_string(),
-            location: diffuse_core::notes::NoteLocation::line(diffuse_core::notes::Side::New, 5, 5),
+            location: diffuse_core::notes::NoteLocation::line(
+                diffuse_core::notes::DiffCoord::new_side(5),
+            ),
             text: "In progress comment".to_string(),
             created_at: 200,
             runs: vec![],
-            line_hash: None,
+            content_hash: None,
             status: NoteStatus::InProgress,
-            source_lines: None,
+            original_source_rows: Vec::new(),
         },
         OutputNote {
             id: "n_resolved".to_string(),
             file: "src/main.rs".to_string(),
-            location: diffuse_core::notes::NoteLocation::line(diffuse_core::notes::Side::New, 8, 8),
+            location: diffuse_core::notes::NoteLocation::line(
+                diffuse_core::notes::DiffCoord::new_side(8),
+            ),
             text: "Resolved comment".to_string(),
             created_at: 300,
             runs: vec![],
-            line_hash: None,
+            content_hash: None,
             status: NoteStatus::Resolved,
-            source_lines: None,
+            original_source_rows: Vec::new(),
         },
     ];
 
     // Default: active only (Open and InProgress)

@@ -1064,15 +1067,17 @@
     output.files[0].counts.resolved_notes = 2;
     output.files[0].notes = vec![OutputNote {
         id: "n_open".to_string(),
         file: "src/main.rs".to_string(),
-        location: diffuse_core::notes::NoteLocation::line(diffuse_core::notes::Side::New, 2, 2),
+        location: diffuse_core::notes::NoteLocation::line(
+            diffuse_core::notes::DiffCoord::new_side(2),
+        ),
         text: "Open comment".to_string(),
         created_at: 100,
         runs: vec![],
-        line_hash: None,
+        content_hash: None,
         status: NoteStatus::Open,
-        source_lines: None,
+        original_source_rows: Vec::new(),
     }];
 
     let opts = MarkdownOptions::default();
     let md = render_markdown_output(&output, &opts);

@@ -1087,38 +1092,31 @@
     assert!(!md_all.contains("omitted"));
 }
 
 #[test]
-fn test_render_markdown_source_lines_code_block() {
+fn test_render_markdown_multi_line_note_location() {
     let mut output = sample_output();
     output.files[0].notes = vec![OutputNote {
         id: "n_src".to_string(),
         file: "src/main.rs".to_string(),
-        location: diffuse_core::notes::NoteLocation::line(diffuse_core::notes::Side::New, 2, 3),
+        location: diffuse_core::notes::NoteLocation::range(
+            diffuse_core::notes::DiffCoord::new_side(2),
+            diffuse_core::notes::DiffCoord::new_side(3),
+        ),
         text: "Quoted review note".to_string(),
         created_at: 100,
         runs: vec![],
-        line_hash: None,
+        content_hash: None,
         status: NoteStatus::Open,
-        source_lines: Some("println!(\"Hello diffuse!\");\n}".to_string()),
+        original_source_rows: Vec::new(),
     }];
 
-    let opts = MarkdownOptions {
-        show_source_lines: true,
-        ..MarkdownOptions::default()
-    };
-    let md = render_markdown_output(&output, &opts);
-    assert!(md.contains("> 💬 **Lines 2-3**:"));
-    assert!(md.contains("> ```rs\n> println!(\"Hello diffuse!\");\n> }\n> ```"));
-    assert!(md.contains("> Quoted review note"));
-
-    let opts_no_src = MarkdownOptions {
-        show_source_lines: false,
-        ..MarkdownOptions::default()
-    };
-    let md_no_src = render_markdown_output(&output, &opts_no_src);
-    assert!(!md_no_src.contains("> ```rs"));
-    assert!(md_no_src.contains("> 💬 **Lines 2-3**: Quoted review note"));
+    let md = render_markdown_output(&output, &MarkdownOptions::default());
+    assert!(md.contains("> 💬 **Lines 2-3**: Quoted review note"));
+    assert!(
+        !md.contains("> ```rs"),
+        "source-lines code blocks no longer render"
+    );
 }
 
 #[test]
 fn test_render_markdown_mov_sides() {

@@ -1195,4 +1193,75 @@
         ..MarkdownOptions::default()
     };
     let _ = render_markdown_output(&output, &opts);
 }
+
+#[test]
+fn test_render_markdown_note_with_nested_source_diff_code_block() {
+    let mut output = sample_output();
+    output.files[0].notes = vec![OutputNote {
+        id: "note-1".to_string(),
+        file: "src/main.rs".to_string(),
+        location: diffuse_core::notes::NoteLocation::line(
+            diffuse_core::notes::DiffCoord::new_side(10),
+        ),
+        text: "Please refactor this".to_string(),
+        created_at: 123456789,
+        runs: vec![],
+        content_hash: None,
+        status: NoteStatus::Open,
+        original_source_rows: vec![
+            OutputRow {
+                kind: RowKind::Del,
+                mov_side: None,
+                old_line: Some(10),
+                new_line: None,
+                runs: vec![OutputRun {
+                    kind: RunKind::Del,
+                    color: TokenColor::Default,
+                    sgr: None,
+                    text: "old_impl();".into(),
+                }],
+                wholesale: false,
+                group: None,
+            },
+            OutputRow {
+                kind: RowKind::Add,
+                mov_side: None,
+                old_line: None,
+                new_line: Some(10),
+                runs: vec![OutputRun {
+                    kind: RunKind::Add,
+                    color: TokenColor::Default,
+                    sgr: None,
+                    text: "new_impl();".into(),
+                }],
+                wholesale: false,
+                group: None,
+            },
+        ],
+    }];
+
+    // 1. Without show_source (default), nested code block is absent
+    let opts_no_src = MarkdownOptions {
+        show_source: false,
+        summary_table: false,
+        collapsible: false,
+        ..MarkdownOptions::default()
+    };
+    let md_no_src = render_markdown_output(&output, &opts_no_src);
+    assert!(md_no_src.contains("> [!NOTE]"));
+    assert!(md_no_src.contains("> 💬 **Line 10**: Please refactor this"));
+    assert!(!md_no_src.contains("> ```diff"));
+
+    // 2. With show_source = true, nested diff code block is rendered
+    let opts_with_src = MarkdownOptions {
+        show_source: true,
+        summary_table: false,
+        collapsible: false,
+        ..MarkdownOptions::default()
+    };
+    let md_with_src = render_markdown_output(&output, &opts_with_src);
+    assert!(md_with_src.contains("> [!NOTE]"));
+    assert!(md_with_src.contains("> 💬 **Line 10**: Please refactor this"));
+    assert!(md_with_src.contains("> ```diff\n> -old_impl();\n> +new_impl();\n> ```"));
+}
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/dispatch.rs</b> <code>(24kB ➞ 25kB: -6 +7)</code></summary>

```diff
@@ -150,13 +150,14 @@
                     && let Some(row) = self.current_flat_row()
                     && let Some(c) = self.flat_row_coord(row)
                 {
                     let range = self.compute_selection().and_then(|sel| {
-                        if sel.side_is_new {
-                            Some((sel.start, sel.end))
-                        } else {
-                            None
-                        }
+                        // Editor ranges use new-side line numbers (the post-image).
+                        let s = sel.start.new_line_num.or(sel.start.old_line_num)?;
+                        let e = sel.end.new_line_num.or(sel.end.old_line_num)?;
+                        // Only pass a range if the selection is on the new side.
+                        sel.start.new_line_num?;
+                        Some((s.get(), e.get()))
                     });
                     self.pending_editor = Some(crate::editor::EditorRequest {
                         file: file.path.clone(),
                         line: c,

@@ -216,9 +217,9 @@
             TuiCommand::CycleNoteStatus => {
                 let _ = self.cycle_note_status();
             }
             TuiCommand::ToggleShowResolvedNotes => self.toggle_show_resolved_notes(),
-            TuiCommand::ToggleShowSourceLines => self.toggle_show_source_lines(),
+            TuiCommand::ToggleShowNoteSource => self.toggle_show_note_source(),
             TuiCommand::MouseClick { row, col, shift } => {
                 let header_offset = self.last_viewport_start;
                 let vh = self.viewport_height;
                 let cw = self.last_content_width;
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/notes.rs</b> <code>(32kB ➞ 34kB: -150 +163)</code></summary>

```diff
@@ -4,10 +4,11 @@
 
 use crate::{render::ColorExt, types::FlatRowKind};
 
 use crate::core::notes::{
-    LineHash, NotesDB, ReviewNote, Side, add_note, note_anchors_in_file, note_runs, notes_for_file,
-    now_millis, remove_note_by_id, remove_notes_in_range, save_notes, update_note_text,
+    DiffCoord, LineHash, NoteLocation, NotesDB, ReviewNote, add_note, note_anchors_in_rows,
+    note_runs, notes_for_file, now_millis, remove_note_by_id, remove_notes_in_range, save_notes,
+    update_note_text,
 };
 
 use super::AppState;
 

@@ -106,14 +107,14 @@
     },
 }
 
 /// Apply cursor focus highlight to a rendered note callout line: switches the
-/// left-edge stripe from amber to active cyan, and if `is_current_line` is
-/// true, highlights the line background with cursor background (`Fixed(237)`).
+/// left-edge stripe from the status color to active cyan, and if
+/// `is_current_line` is true, highlights the line background with cursor
+/// background (`Fixed(237)`).
 pub(crate) fn style_focused_note_line(nline: &str, is_current_line: bool) -> String {
     let gutter_fg = crate::render::Color::Rgb(220, 220, 20).fg_code();
     let glyph_fg = crate::render::Color::Fixed(255).fg_code();
-    let amber_fg = crate::render::Color::Rgb(250, 75, 40).fg_code();
     let cyan_fg = "\x1b[38;5;81m";
     let note_bg = crate::render::Color::Fixed(234).bg_code();
     let cursor_bg = crate::render::Color::Fixed(237).bg_code();
     let active_bg = if is_current_line {

@@ -124,37 +125,46 @@
     let fg_reset = crate::render::FG_RESET;
     const STRIPE_LEFT: &str = "\u{258C}";
     const BAND_BLOCK: &str = "\u{2588}";
 
-    let first_prefix = format!(
-        "{note_bg}{amber_fg}{STRIPE_LEFT}{gutter_fg}{BAND_BLOCK}{BAND_BLOCK}{BAND_BLOCK}{fg_reset} {glyph_fg}💬 {fg_reset}"
-    );
-    let line_prefix = format!(
-        "{note_bg}{amber_fg}{STRIPE_LEFT}{gutter_fg}{BAND_BLOCK}{BAND_BLOCK}{BAND_BLOCK}{fg_reset} {glyph_fg}│  {fg_reset}"
-    );
-    let final_prefix = format!(
-        "{note_bg}{amber_fg}{STRIPE_LEFT}{gutter_fg}{BAND_BLOCK}{BAND_BLOCK}{BAND_BLOCK}{fg_reset} {glyph_fg}╰  {fg_reset}"
-    );
+    const STATUS_PAIRS: [(crate::render::Color, &str); 3] = [
+        (crate::render::Color::Rgb(250, 75, 40), "💬"),
+        (crate::render::Color::Rgb(60, 180, 240), "🔄"),
+        (crate::render::Color::Rgb(40, 140, 60), "✅"),
+    ];
 
-    let focused_first = format!(
-        "{active_bg}{cyan_fg}{STRIPE_LEFT}{gutter_fg}{BAND_BLOCK}{BAND_BLOCK}{BAND_BLOCK}{fg_reset} {glyph_fg}💬 {fg_reset}"
-    );
-    let focused_line = format!(
-        "{active_bg}{cyan_fg}{STRIPE_LEFT}{gutter_fg}{BAND_BLOCK}{BAND_BLOCK}{BAND_BLOCK}{fg_reset} {glyph_fg}│  {fg_reset}"
-    );
-    let focused_final = format!(
-        "{active_bg}{cyan_fg}{STRIPE_LEFT}{gutter_fg}{BAND_BLOCK}{BAND_BLOCK}{BAND_BLOCK}{fg_reset} {glyph_fg}╰  {fg_reset}"
-    );
+    for (stripe_color, glyph) in STATUS_PAIRS {
+        let stripe_fg = stripe_color.fg_code();
+        let first_prefix = format!(
+            "{note_bg}{stripe_fg}{STRIPE_LEFT}{gutter_fg}{BAND_BLOCK}{BAND_BLOCK}{BAND_BLOCK}{fg_reset} {glyph_fg}{glyph} {fg_reset}"
+        );
+        let line_prefix = format!(
+            "{note_bg}{stripe_fg}{STRIPE_LEFT}{gutter_fg}{BAND_BLOCK}{BAND_BLOCK}{BAND_BLOCK}{fg_reset} {glyph_fg}│  {fg_reset}"
+        );
+        let final_prefix = format!(
+            "{note_bg}{stripe_fg}{STRIPE_LEFT}{gutter_fg}{BAND_BLOCK}{BAND_BLOCK}{BAND_BLOCK}{fg_reset} {glyph_fg}╰  {fg_reset}"
+        );
 
-    if let Some(rest) = nline.strip_prefix(&first_prefix) {
-        format!("{focused_first}{rest}")
-    } else if let Some(rest) = nline.strip_prefix(&line_prefix) {
-        format!("{focused_line}{rest}")
-    } else if let Some(rest) = nline.strip_prefix(&final_prefix) {
-        format!("{focused_final}{rest}")
-    } else {
-        nline.to_string()
+        let focused_first = format!(
+            "{active_bg}{cyan_fg}{STRIPE_LEFT}{gutter_fg}{BAND_BLOCK}{BAND_BLOCK}{BAND_BLOCK}{fg_reset} {glyph_fg}{glyph} {fg_reset}"
+        );
+        let focused_line = format!(
+            "{active_bg}{cyan_fg}{STRIPE_LEFT}{gutter_fg}{BAND_BLOCK}{BAND_BLOCK}{BAND_BLOCK}{fg_reset} {glyph_fg}│  {fg_reset}"
+        );
+        let focused_final = format!(
+            "{active_bg}{cyan_fg}{STRIPE_LEFT}{gutter_fg}{BAND_BLOCK}{BAND_BLOCK}{BAND_BLOCK}{fg_reset} {glyph_fg}╰  {fg_reset}"
+        );
+
+        if let Some(rest) = nline.strip_prefix(&first_prefix) {
+            return format!("{focused_first}{rest}");
+        } else if let Some(rest) = nline.strip_prefix(&line_prefix) {
+            return format!("{focused_line}{rest}");
+        } else if let Some(rest) = nline.strip_prefix(&final_prefix) {
+            return format!("{focused_final}{rest}");
+        }
     }
+
+    nline.to_string()
 }
 
 impl AppState {
     /// Open the note draft modal. If focused on an existing note, pre-populates

@@ -235,95 +245,67 @@
                 }
             }
             return Err("note to edit not found");
         }
-        let (file, start, end, is_new, selected_lines, source_lines) =
-            if let Some(sel) = self.compute_selection() {
-                let file = self
-                    .output
-                    .files
-                    .get(sel.file_idx)
-                    .expect("selection file_idx out of bounds in output.files");
-                let mut selected_lines = Vec::new();
-                for fr in &self.flat {
-                    if fr.file_idx != sel.file_idx {
-                        continue;
-                    }
-                    if let Some(r) = self.row_of(fr) {
-                        let coord = if sel.side_is_new {
-                            r.new_line
-                        } else {
-                            r.old_line
-                        };
-                        if let Some(c) = coord
-                            && c >= sel.start
-                            && c <= sel.end
-                        {
-                            let text = if sel.side_is_new {
-                                r.new_text()
-                            } else {
-                                r.old_text()
-                            };
-                            selected_lines.push(text);
-                        }
-                    }
-                }
-                let source = (!selected_lines.is_empty()).then(|| selected_lines.join("\n"));
-                (
-                    file.path.clone(),
-                    sel.start,
-                    sel.end,
-                    sel.side_is_new,
-                    selected_lines,
-                    source,
-                )
-            } else {
-                let Some(file) = self.current_file() else {
-                    return Err("no current file");
-                };
-                let Some(row) = self.current_flat_row() else {
-                    return Err("no current row");
-                };
-                if let crate::types::FlatRowKind::FileHeader = row.kind {
-                    // File-level note
-                    (file.path.clone(), 0, 0, true, Vec::new(), None)
-                } else {
-                    let Some(r) = self.row_of(row) else {
-                        return Err("row not found");
-                    };
-                    let Some(c) = Self::row_coord(r) else {
-                        return Err("row has no line coordinate");
-                    };
-                    let is_new = r.new_line.is_some();
-                    let text = if is_new { r.new_text() } else { r.old_text() };
-                    (
-                        file.path.clone(),
-                        c,
-                        c,
-                        is_new,
-                        vec![text.clone()],
-                        Some(text),
-                    )
-                }
+        let (file, selected_rows) = if let Some(sel) = self.compute_selection() {
+            let file = self
+                .output
+                .files
+                .get(sel.file_idx)
+                .expect("selection file_idx out of bounds in output.files");
+            let selected_rows: Vec<_> = self
+                .flat
+                .iter()
+                .filter(|fr| fr.file_idx == sel.file_idx)
+                .filter_map(|fr| self.row_of(fr))
+                .filter(|r| sel.contains_row(r))
+                .cloned()
+                .collect();
+            (file.path.clone(), selected_rows)
+        } else {
+            let Some(file) = self.current_file() else {
+                return Err("no current file");
             };
+            let Some(row) = self.current_flat_row() else {
+                return Err("no current row");
+            };
+            if let crate::types::FlatRowKind::FileHeader = row.kind {
+                // File-level note — no rows selected.
+                (file.path.clone(), Vec::new())
+            } else {
+                let Some(r) = self.row_of(row) else {
+                    return Err("row not found");
+                };
+                if crate::core::notes::DiffCoord::from_row(r).is_none() {
+                    return Err("row has no line coordinate");
+                }
+                (file.path.clone(), vec![r.clone()])
+            }
+        };
         self.note_id_counter += 1;
         let created_at = now_millis();
-        let line_hash = if !selected_lines.is_empty() {
-            Some(LineHash::from_lines(
-                selected_lines.iter().map(|s| s.as_str()),
-            ))
-        } else {
-            None
-        };
+        // The complete structural hash over the captured rows: verified at
+        // anchor time against the rows found at the note's coordinates.
+        let content_hash = LineHash::of_rows(&selected_rows);
         let note_file = file.clone();
-        let location = if start == 0 && end == 0 && selected_lines.is_empty() {
-            crate::core::notes::NoteLocation::File
-        } else {
-            crate::core::notes::NoteLocation::line(
-                if is_new { Side::New } else { Side::Old },
-                start,
-                end,
-            )
+        // Build location from the row coords: both old and new are captured
+        // where the row carries them. Single row → Line; multi-row → Range;
+        // no rows → File-level note.
+        let location = match selected_rows.as_slice() {
+            [] => NoteLocation::File,
+            [row] => match DiffCoord::from_row(row) {
+                Some(coord) => NoteLocation::Line { coord },
+                None => NoteLocation::File,
+            },
+            rows => {
+                let first = DiffCoord::from_row(&rows[0]);
+                let last = DiffCoord::from_row(rows.last().unwrap());
+                match (first, last) {
+                    (Some(start), Some(end)) => NoteLocation::Range { start, end },
+                    (Some(coord), None) | (None, Some(coord)) => NoteLocation::Line { coord },
+                    (None, None) => NoteLocation::File,
+                }
+            }
         };
         let note = ReviewNote {
             id: format!(
                 "{:x}-{:x}-{:x}",

@@ -334,11 +316,13 @@
             file,
             location,
             text,
             created_at,
-            line_hash,
+            content_hash,
             status: diffuse_core::notes::NoteStatus::Open,
-            source_lines,
+            // One-time capture of the selection's output rows: the original
+            // source the note was written against.
+            original_source_rows: selected_rows,
         };
         add_note(&mut self.notes, &self.notes_key, note);
         let _ = save_notes(&self.notes_path, &self.notes);
         if let Some(fi) = self.output.files.iter().position(|f| f.path == note_file) {

@@ -365,10 +349,16 @@
             let removed = remove_notes_in_range(
                 &mut self.notes,
                 &self.notes_key,
                 &file_path,
-                sel.start,
-                sel.end,
+                sel.start
+                    .new_line_num
+                    .or(sel.start.old_line_num)
+                    .map_or(0, |n| n.get()),
+                sel.end
+                    .new_line_num
+                    .or(sel.end.old_line_num)
+                    .map_or(0, |n| n.get()),
             );
             let _ = save_notes(&self.notes_path, &self.notes);
             if let Some(fi) = self.output.files.iter().position(|f| f.path == file_path) {
                 self.sync_file_notes(fi);

@@ -439,10 +429,20 @@
         let (file_path, note_id) = if let Some(info) = focused_note {
             info
         } else if let Some(sel) = self.compute_selection() {
             let file = &self.output.files[sel.file_idx];
+            let sel_start = sel
+                .start
+                .new_line_num
+                .or(sel.start.old_line_num)
+                .map_or(0, |n| n.get());
+            let sel_end = sel
+                .end
+                .new_line_num
+                .or(sel.end.old_line_num)
+                .map_or(0, |n| n.get());
             if let Some(n) = notes_for_file(&self.notes, &self.notes_key, &file.path)
-                .find(|n| n.start() <= sel.end && n.end() >= sel.start)
+                .find(|n| n.start() <= sel_end && n.end() >= sel_start)
             {
                 (n.file.clone(), n.id.clone())
             } else {
                 return false;

@@ -524,16 +524,16 @@
             crate::core::notes::without_resolved(&self.notes)
         }
     }
 
-    /// Toggle displaying original source lines in note callouts.
-    pub fn toggle_show_source_lines(&mut self) {
-        self.show_source_lines = !self.show_source_lines;
+    /// Toggle displaying the original source snapshot in note callouts.
+    pub fn toggle_show_note_source(&mut self) {
+        self.show_note_source = !self.show_note_source;
         self.bump_notes();
-        let msg = if self.show_source_lines {
-            "showing note source lines"
+        let msg = if self.show_note_source {
+            "showing note original source"
         } else {
-            "hiding note source lines"
+            "hiding note original source"
         };
         self.set_status_message(msg.to_string(), true);
     }
 

@@ -549,11 +549,11 @@
                         location: n.location,
                         text: n.text.clone(),
                         created_at: n.created_at,
                         runs: note_runs(&n.text),
-                        line_hash: n.line_hash,
+                        content_hash: n.content_hash,
                         status: n.status,
-                        source_lines: n.source_lines.clone(),
+                        original_source_rows: n.original_source_rows.clone(),
                     })
                     .collect();
             let mut open_notes = 0;
             let mut in_progress_notes = 0;

@@ -616,10 +616,9 @@
                     } else if old_note.status.is_in_progress() && new_note.status.is_open() {
                         summary.in_progress_delta -= 1;
                     }
                 }
-                if old_note.text != new_note.text || old_note.source_lines != new_note.source_lines
-                {
+                if old_note.text != new_note.text {
                     summary.edited += 1;
                 }
             } else {
                 summary.deleted += 1;

@@ -685,63 +684,72 @@
     }
 
     /// Determine which flat row a note anchors to.
     ///
-    /// If the note anchors cleanly against the file's content lines, returns
-    /// the row index corresponding to `note.end`. Otherwise, falls back to
-    /// the file header banner row.
+    /// Anchoring is coordinate-exact: the note must anchor against the file's
+    /// output rows (exact both-side coordinate match plus complete hash), and
+    /// the flat row whose coordinates exactly match the note's end coordinate
+    /// receives the callout. Otherwise, the note falls back to the file
+    /// header banner row.
     pub fn note_target_row(&self, file_idx: usize, note: &ReviewNote) -> usize {
         let banner_idx = self.first_row_of_file(file_idx);
         let Some(f) = self.output.files.get(file_idx) else {
             return banner_idx;
         };
-        let Some(side) = note.side() else {
-            return banner_idx;
+        // The end coordinate of the location: where the callout attaches.
+        let end_coord = match &note.location {
+            NoteLocation::File => return banner_idx,
+            NoteLocation::Line { coord } => *coord,
+            NoteLocation::Range { end, .. } => *end,
         };
-        let content_lines = match side {
-            Side::New => &f.new_content,
-            Side::Old => &f.old_content,
+        // Collect the file's visible output rows for anchor verification —
+        // the same side-projected rows the user sees and the note's rows
+        // were captured from (render's `partition_file_notes` uses the same
+        // view). Hunks are the fallback when no visible rows exist.
+        let file_rows: Vec<_> = if f.rows.is_empty() {
+            f.hunks.iter().flat_map(|h| h.rows.iter()).collect()
+        } else {
+            f.rows.iter().collect()
         };
-        if !note_anchors_in_file(note, content_lines) {
+        if !note_anchors_in_rows(note, file_rows.iter().copied()) {
             return banner_idx;
         }
-        let target_coord = note.start().max(note.end());
         for (i, item) in self.flat.iter().enumerate() {
             if item.file_idx != file_idx {
                 continue;
             }
             let Some(r) = self.row_of(item) else {
                 continue;
             };
-            let coord = match side {
-                Side::New => r.new_line,
-                Side::Old => r.old_line,
-            };
-            if coord == Some(target_coord) {
+            if r.old_line == end_coord.old_line_num.map(|n| n.get())
+                && r.new_line == end_coord.new_line_num.map(|n| n.get())
+            {
                 return i;
             }
         }
         banner_idx
     }
 
     /// Map of flat-row index → pre-rendered note callout lines (`💬
-    /// <markdown>`). Notes that have a line hash and anchor cleanly to
-    /// their target line display inline on the last row in their coordinate
-    /// range. Notes that do not anchor cleanly display attached to the file
-    /// banner.
+    /// <markdown>`). Notes that anchor cleanly to their target line display
+    /// inline on the last row in their coordinate range. Notes that do not
+    /// anchor cleanly display attached to the file banner.
     pub(crate) fn note_callouts(&self, content_width: usize) -> HashMap<usize, Vec<String>> {
         let mut out: HashMap<usize, Vec<String>> = HashMap::new();
         for (file_idx, f) in self.output.files.iter().enumerate() {
+            let banner_idx = self.first_row_of_file(file_idx);
             for n in notes_for_file(&self.notes, &self.notes_key, &f.path) {
                 if !self.show_resolved_notes && n.status.is_resolved() {
                     continue;
                 }
                 let target_row = self.note_target_row(file_idx, n);
+                let is_unanchored = target_row == banner_idx;
+                let show_source = self.show_note_source && is_unanchored;
                 let rendered_lines = crate::render::render_note_callout_lines(
                     n.status,
                     &n.text,
-                    n.source_lines.as_deref(),
-                    self.show_source_lines,
+                    &n.original_source_rows,
+                    show_source,
                     self.syntax_on,
                     &self.theme,
                     content_width,
                 );

@@ -759,19 +767,22 @@
         content_width: usize,
     ) -> Vec<(&ReviewNote, usize)> {
         let mut results = Vec::new();
         for (file_idx, f) in self.output.files.iter().enumerate() {
+            let banner_idx = self.first_row_of_file(file_idx);
             for n in notes_for_file(&self.notes, &self.notes_key, &f.path) {
                 if !self.show_resolved_notes && n.status.is_resolved() {
                     continue;
                 }
                 let target_row = self.note_target_row(file_idx, n);
                 if target_row == row_idx {
+                    let is_unanchored = target_row == banner_idx;
+                    let show_source = self.show_note_source && is_unanchored;
                     let lines = crate::render::render_note_callout_lines(
                         n.status,
                         &n.text,
-                        n.source_lines.as_deref(),
-                        self.show_source_lines,
+                        &n.original_source_rows,
+                        show_source,
                         self.syntax_on,
                         &self.theme,
                         content_width,
                     );
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/render.rs</b> <code>(54kB: -16 +12)</code></summary>

```diff
@@ -104,19 +104,16 @@
             }
             // Inline note draft if active
             if let Some(ref draft) = self.note_draft {
                 let loc = if let Some(sel) = self.compute_selection() {
-                    if sel.start == sel.end {
-                        format!("{}:{}", f.path, sel.start)
-                    } else {
-                        format!("{}:{}-{}", f.path, sel.start, sel.end)
-                    }
+                    sel.loc_label(&f.path)
                 } else {
-                    let line = self
+                    let coord = self
                         .current_flat_row()
-                        .and_then(|fr| self.flat_row_coord(fr))
-                        .unwrap_or(0);
-                    format!("{}:{}", f.path, line)
+                        .and_then(|fr| self.row_of(fr))
+                        .and_then(crate::core::notes::DiffCoord::from_row)
+                        .map_or_else(String::new, crate::core::notes::DiffCoord::label);
+                    format!("{}:{coord}", f.path)
                 };
                 lines.push(format!(
                     "\x1b[38;5;220m Note on {loc}: {draft}_  [ctrl+s save · enter newline · esc cancel]\x1b[39m"
                 ));

@@ -708,19 +705,18 @@
 
         // 8. Note Draft Modal Overlay
         if self.note_draft.is_some() || self.note_editor.is_some() {
             let loc = if let Some(sel) = self.compute_selection() {
-                if sel.start == sel.end {
-                    format!("{file_path}:{}", sel.start)
-                } else {
-                    format!("{file_path}:{}-{}", sel.start, sel.end)
-                }
+                sel.loc_label(file_path.as_str())
             } else if let Some(fr) = self.current_flat_row() {
                 if let crate::types::FlatRowKind::FileHeader = fr.kind {
                     file_path.clone()
                 } else {
-                    let line = self.flat_row_coord(fr).unwrap_or(0);
-                    format!("{file_path}:{line}")
+                    let coord = self
+                        .row_of(fr)
+                        .and_then(crate::core::notes::DiffCoord::from_row)
+                        .map_or_else(String::new, crate::core::notes::DiffCoord::label);
+                    format!("{file_path}:{coord}")
                 }
             } else {
                 file_path.clone()
             };
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/selection.rs</b> <code>(3.7kB: -9 +12)</code></summary>

```diff
@@ -8,8 +8,11 @@
     /// Line-coordinate selection over the current file, mirroring the
     /// reference `computeSelection`: anchor..cursor snapped to coordinate
     /// rows and clamped to the file. With no active anchor, the confirmed
     /// selection is returned when it lives in the current file.
+    ///
+    /// The span bounds are diff-row coordinates in display order, carrying
+    /// both line numbers whenever the selected rows provide them.
     pub fn compute_selection(&self) -> Option<Selection> {
         let Some(anchor) = self.anchor else {
             return self
                 .confirmed_sel

@@ -29,20 +32,21 @@
             hi = lo;
         }
         lo = self.next_coord_row(lo);
         hi = self.prev_coord_row(hi);
+        if lo > hi {
+            return None;
+        }
         let first = self.flat.get(lo)?;
         let last = self.flat.get(hi)?;
         let r_first = self.row_of(first)?;
         let r_last = self.row_of(last)?;
-        let side_is_new = r_first.new_line.is_some() || r_last.new_line.is_some();
-        let f = Self::row_coord(r_first)?;
-        let l = Self::row_coord(r_last)?;
+        let start = diffuse_core::notes::DiffCoord::from_row(r_first)?;
+        let end = diffuse_core::notes::DiffCoord::from_row(r_last)?;
         Some(Selection {
             file_idx: c_file,
-            start: f.min(l),
-            end: f.max(l),
-            side_is_new,
+            start,
+            end,
         })
     }
 
     /// `v`/`V`: start the anchor at the cursor, or confirm the range into a

@@ -87,11 +91,10 @@
             for (i, item) in self.flat.iter().enumerate() {
                 if item.file_idx != conf.file_idx {
                     continue;
                 }
-                if let Some(c) = self.flat_row_coord(item)
-                    && c >= conf.start
-                    && c <= conf.end
+                if let Some(r) = self.row_of(item)
+                    && conf.contains_row(r)
                 {
                     set[i] = true;
                 }
             }
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/tests.rs</b> <code>(176kB: -12 +27)</code></summary>

```diff
@@ -55,8 +55,16 @@
         PipelineOptions::default(),
     )
 }
 
+/// Primary display number of a selection bound (new side preferred).
+fn coord_num(c: diffuse_core::notes::DiffCoord) -> u32 {
+    c.new_line_num
+        .or(c.old_line_num)
+        .map(|n| n.get())
+        .unwrap_or(0)
+}
+
 #[test]
 fn test_with_theme_builder_sets_theme() {
     let state = AppState::new(
         sample_output(),

@@ -166,9 +174,9 @@
     );
 
     let file = state.current_file().unwrap().path.clone();
     state.note_draft = Some("check this **carefully**".into());
-    state.commit_note_draft();
+    state.commit_note_draft().expect("note commit must succeed");
     assert!(state.note_draft.is_none());
 
     let notes: Vec<_> = notes_for_file(&state.notes, "test_repo", &file).collect();
     assert_eq!(notes.len(), 1);

@@ -256,14 +264,17 @@
     let sel = state
         .compute_selection()
         .expect("anchor over coordinate rows must yield a selection");
     assert_eq!(sel.file_idx, 0);
-    assert!(sel.start < sel.end, "range must span two rows");
-    assert_eq!(sel.start, 1025);
-    assert_eq!(sel.end, 1027);
     assert!(
-        sel.side_is_new,
-        "a range led by a new-side row is a new-side selection"
+        coord_num(sel.start) < coord_num(sel.end),
+        "range must span two rows"
+    );
+    assert_eq!(coord_num(sel.start), 1025);
+    assert_eq!(coord_num(sel.end), 1027);
+    assert!(
+        sel.start.new_line_num.is_some() && sel.end.new_line_num.is_some(),
+        "a range led by a new-side row carries new-side numbers on both bounds"
     );
 }
 
 #[test]

@@ -291,10 +302,10 @@
     assert!(state.anchor.is_none(), "confirming clears the anchor");
     let sel = state
         .confirmed_sel
         .expect("confirm must record a selection");
-    assert_eq!(sel.start, 1025);
-    assert_eq!(sel.end, 1027);
+    assert_eq!(coord_num(sel.start), 1025);
+    assert_eq!(coord_num(sel.end), 1027);
 
     let frame2 = state.render_frame(100, 30);
     assert!(
         frame2.contains("\x1b[48;5;235m"),

@@ -334,10 +345,14 @@
     state.move_down();
     let sel = state
         .compute_selection()
         .expect("anchor over the header must snap to a coordinate row");
-    assert_eq!(sel.start, 1022, "snap to the first padded ctx row");
-    assert_eq!(sel.end, 1022);
+    assert_eq!(
+        coord_num(sel.start),
+        1022,
+        "snap to the first padded ctx row"
+    );
+    assert_eq!(coord_num(sel.end), 1022);
 }
 
 #[test]
 fn test_raw_diff_uncollapses_mod_and_renders() {

@@ -3467,9 +3482,9 @@
     );
     state.row_idx = 1;
     state.vis_line = 0;
     state.note_draft = Some("Review this line".into());
-    state.commit_note_draft();
+    state.commit_note_draft().expect("note commit must succeed");
 
     state.render_frame(120, 40);
     let (starts, _, seg_counts, _) = state.visual_geometry(state.last_content_width);
     let cw = state.last_content_width;

@@ -3513,9 +3528,9 @@
     );
     state.row_idx = 1;
     state.vis_line = 0;
     state.note_draft = Some("Line 1\n\nLine 2".into());
-    state.commit_note_draft();
+    state.commit_note_draft().expect("note commit must succeed");
 
     state.render_frame(120, 40);
     let (starts, _, seg_counts, _) = state.visual_geometry(state.last_content_width);
     let cw = state.last_content_width;
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/event/tests.rs</b> <code>(30kB: -8 +17)</code></summary>

```diff
@@ -59,8 +59,16 @@
         crate::render::DiffuseTheme::DEFAULT,
     )
 }
 
+/// Primary display number of a selection bound (new side preferred).
+fn coord_num(c: diffuse_core::notes::DiffCoord) -> u32 {
+    c.new_line_num
+        .or(c.old_line_num)
+        .map(|n| n.get())
+        .unwrap_or(0)
+}
+
 #[test]
 fn test_note_draft_enter_inserts_newline() {
     let mut s = state_with_draft();
     s.note_draft = Some("line 1".into());

@@ -347,10 +355,10 @@
         Event::Key(KeyEvent::new(KeyCode::Char('V'), KeyModifiers::NONE)),
     );
     assert!(s.anchor.is_none(), "second v confirms and clears");
     let sel = s.confirmed_sel.expect("confirmed selection recorded");
-    assert_eq!(sel.start, 1025);
-    assert_eq!(sel.end, 1027);
+    assert_eq!(coord_num(sel.start), 1025);
+    assert_eq!(coord_num(sel.end), 1027);
 }
 
 #[test]
 fn test_r_toggles_raw_diff() {

@@ -885,10 +893,10 @@
             modifiers: KeyModifiers::NONE,
         }),
     );
     let initial_sel = s.confirmed_sel.expect("confirmed selection exists");
-    assert_eq!(initial_sel.start, 1024);
-    assert_eq!(initial_sel.end, 1025);
+    assert_eq!(coord_num(initial_sel.start), 1024);
+    assert_eq!(coord_num(initial_sel.end), 1025);
     assert!(s.anchor.is_none(), "not in active drag mode");
 
     // 2. Shift-Click on row 7 (line 1027): modifies confirmed_sel in place without
     //    entering active drag

@@ -905,11 +913,12 @@
         s.anchor.is_none(),
         "Shift-click must not enter active selection mode"
     );
     let updated_sel = s.confirmed_sel.expect("confirmed selection modified");
-    assert_eq!(updated_sel.start, 1024);
+    assert_eq!(coord_num(updated_sel.start), 1024);
     assert_eq!(
-        updated_sel.end, 1027,
+        coord_num(updated_sel.end),
+        1027,
         "Shift-click extended selection end to row 7 (1027)"
     );
 
     // 3. Shift-Drag: re-enters active selection mode while dragging

@@ -949,10 +958,10 @@
     assert!(s.anchor.is_none(), "mouse up clears active anchor");
     let drag_sel = s
         .confirmed_sel
         .expect("confirmed selection updated by drag");
-    assert_eq!(drag_sel.start, 1024);
-    assert_eq!(drag_sel.end, 1027);
+    assert_eq!(coord_num(drag_sel.start), 1024);
+    assert_eq!(coord_num(drag_sel.end), 1027);
 }
 
 #[test]
 fn test_t_toggles_staged() {
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/modals.rs</b> <code>(32kB: -1 +1)</code></summary>

```diff
@@ -60,9 +60,9 @@
         ("m", "new note"),
         ("d", "delete note"),
         ("x", "cycle note status / discard"),
         ("z", "toggle resolved notes"),
-        ("S", "toggle note source lines"),
+        ("S", "toggle note original source"),
         ("?", "toggle help"),
         ("q · Ctrl+c", "quit"),
     ];
 
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/navigation/tests.rs</b> <code>(46kB ➞ 47kB: -2 +2)</code></summary>

```diff
@@ -1195,9 +1195,9 @@
     state.vis_line = 0;
 
     // Add a 2-paragraph note draft (2 rendered lines) and commit it to row 2
     state.note_draft = Some("First note line\n\nSecond note line".into());
-    state.commit_note_draft();
+    state.commit_note_draft().expect("note commit must succeed");
 
     let cur_row = state.row_idx;
     let seg_count = state.row_seg_count(cur_row, 80);
     assert_eq!(seg_count, 1);

@@ -1262,9 +1262,9 @@
         .map(|i| format!("- Note line {i}"))
         .collect::<Vec<_>>()
         .join("\n");
     state.note_draft = Some(tall_note);
-    state.commit_note_draft();
+    state.commit_note_draft().expect("note commit must succeed");
 
     // Move down 12 times into the note
     for _ in 0..12 {
         state.move_down();
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/notes/tests.rs</b> <code>(55kB ➞ 65kB: -124 +413)</code></summary>

```diff
@@ -3,18 +3,25 @@
 use crate::{
     app::{AppState, temp_notes_path},
     core::{
         PipelineOptions,
-        notes::{
-            LineHash, NoteStatus, ReviewNote, add_note, hash_line_content, load_notes,
-            notes_for_file,
-        },
+        notes::{LineHash, NoteStatus, ReviewNote, add_note, load_notes, notes_for_file},
         pipeline::run_pipeline_full,
         wire::PipelineOutput,
     },
     render::ColorExt,
 };
 
+/// The output row at a new-side line number in the given file.
+fn row_at_new(state: &AppState, file_idx: usize, n: u32) -> &crate::core::wire::OutputRow {
+    let f = &state.output.files[file_idx];
+    f.rows
+        .iter()
+        .chain(f.hunks.iter().flat_map(|h| h.rows.iter()))
+        .find(|r| r.new_line == Some(n))
+        .unwrap_or_else(|| panic!("no output row at new line {n}"))
+}
+
 fn sample_output() -> PipelineOutput {
     let diff = r#"diff --git a/filesystem.rs b/filesystem.rs
 index 1111111..2222222 100644
 --- a/filesystem.rs

@@ -113,9 +120,9 @@
     );
 
     let file = state.current_file().unwrap().path.clone();
     state.note_draft = Some("check this **carefully**".into());
-    state.commit_note_draft();
+    state.commit_note_draft().expect("note commit must succeed");
     assert!(state.note_draft.is_none());
 
     let notes: Vec<_> = notes_for_file(&state.notes, "test_repo", &file).collect();
     assert_eq!(notes.len(), 1);

@@ -156,9 +163,9 @@
     );
 }
 
 #[test]
-fn test_note_commit_records_line_hash() {
+fn test_note_commit_records_content_hash() {
     let notes_file = tempfile::NamedTempFile::new().unwrap();
     let notes_path = notes_file.path().to_path_buf();
     let mut state = AppState::new(
         sample_output(),

@@ -168,13 +175,15 @@
     );
 
     let file = state.current_file().unwrap().path.clone();
     state.note_draft = Some("note with hash".into());
-    state.commit_note_draft();
+    state.commit_note_draft().expect("note commit must succeed");
 
     let notes: Vec<_> = notes_for_file(&state.notes, "test_repo", &file).collect();
     assert_eq!(notes.len(), 1);
-    let hash = notes[0].line_hash.expect("line_hash must be recorded");
+    let hash = notes[0]
+        .content_hash
+        .expect("content_hash must be recorded");
     // Short hash: exactly 8 hex chars (max 4-8 chars)
     let hex = hash.to_hex();
     assert_eq!(hex.len(), 8);
     assert!(hex.chars().all(|c| c.is_ascii_hexdigit()));

@@ -193,17 +202,20 @@
     );
     let file = state.current_file().unwrap().path.clone();
     let banner_idx = state.first_row_of_file(state.current_file_idx());
 
-    // 1. Note with matching line_hash anchors cleanly -> inline callout produced
-    let matching_hash = hash_line_content("    let x = 1;");
+    // 1. Note whose complete row hash matches the row at its exact coordinates
+    //    anchors cleanly -> inline callout produced
+    let anchor_row = row_at_new(&state, 0, 1025);
+    let coord = crate::core::notes::DiffCoord::from_row(anchor_row).unwrap();
     let valid_note = ReviewNote {
         id: "valid".into(),
         file: file.clone(),
-        location: crate::core::notes::NoteLocation::line(crate::core::notes::Side::New, 1025, 1025),
+        location: crate::core::notes::NoteLocation::Line { coord },
         text: "valid note".into(),
         created_at: 100,
-        line_hash: Some(matching_hash),
+        content_hash: LineHash::of_rows(std::slice::from_ref(anchor_row)),
+        original_source_rows: vec![anchor_row.clone()],
         ..Default::default()
     };
     add_note(&mut state.notes, &state.notes_key, valid_note);
     let callouts = state.note_callouts(80);

@@ -216,44 +228,44 @@
         !callouts.contains_key(&banner_idx),
         "cleanly anchored note must anchor inline, not on file banner"
     );
 
-    // 2. Note with mismatching line_hash -> displayed on file banner
+    // 2. Note with mismatching content_hash -> displayed on file banner
     state.notes.clear();
     let mismatch_note = ReviewNote {
         id: "mismatch".into(),
         file: file.clone(),
-        location: crate::core::notes::NoteLocation::line(crate::core::notes::Side::New, 1025, 1025),
+        location: crate::core::notes::NoteLocation::line(crate::core::notes::DiffCoord::new_side(
+            1025,
+        )),
         text: "mismatch note".into(),
         created_at: 101,
-        line_hash: Some(LineHash::from_hex("deadbeef").unwrap()),
+        content_hash: Some(LineHash::from_hex("deadbeef").unwrap()),
         ..Default::default()
     };
     add_note(&mut state.notes, &state.notes_key, mismatch_note);
     let callouts_mismatch = state.note_callouts(80);
     assert_eq!(
         callouts_mismatch.len(),
         1,
-        "mismatched line_hash note must produce a banner callout"
+        "mismatched content_hash note must produce a banner callout"
     );
     assert!(
         callouts_mismatch.contains_key(&banner_idx),
-        "mismatched line_hash note must display attached to the file banner"
+        "mismatched content_hash note must display attached to the file banner"
     );
 
     // 3. Note on nonexistent line number -> displayed on file banner
     state.notes.clear();
     let nonexistent_line_note = ReviewNote {
         id: "nonexistent".into(),
         file: file.clone(),
-        location: crate::core::notes::NoteLocation::line(
-            crate::core::notes::Side::New,
+        location: crate::core::notes::NoteLocation::line(crate::core::notes::DiffCoord::new_side(
             99999,
-            99999,
-        ),
+        )),
         text: "orphan note".into(),
         created_at: 102,
-        line_hash: Some(LineHash::from_hex("87654321").unwrap()),
+        content_hash: Some(LineHash::from_hex("87654321").unwrap()),
         ..Default::default()
     };
     add_note(&mut state.notes, &state.notes_key, nonexistent_line_note);
     let callouts_orphan = state.note_callouts(80);

@@ -266,29 +278,31 @@
         callouts_orphan.contains_key(&banner_idx),
         "orphan note must display attached to the file banner"
     );
 
-    // 4. Note without line_hash -> displayed on file banner
+    // 4. Note without content_hash -> displayed on file banner
     state.notes.clear();
-    let legacy_note = ReviewNote {
-        id: "legacy".into(),
+    let unhashed_note = ReviewNote {
+        id: "unhashed".into(),
         file: file.clone(),
-        location: crate::core::notes::NoteLocation::line(crate::core::notes::Side::New, 1025, 1025),
-        text: "legacy note".into(),
+        location: crate::core::notes::NoteLocation::line(crate::core::notes::DiffCoord::new_side(
+            1025,
+        )),
+        text: "unhashed note".into(),
         created_at: 103,
-        line_hash: None,
+        content_hash: None,
         ..Default::default()
     };
-    add_note(&mut state.notes, &state.notes_key, legacy_note);
-    let callouts_legacy = state.note_callouts(80);
+    add_note(&mut state.notes, &state.notes_key, unhashed_note);
+    let callouts_unhashed = state.note_callouts(80);
     assert_eq!(
-        callouts_legacy.len(),
+        callouts_unhashed.len(),
         1,
-        "legacy note without hash must produce a banner callout"
+        "unhashed note must produce a banner callout"
     );
     assert!(
-        callouts_legacy.contains_key(&banner_idx),
-        "legacy note without hash must display attached to the file banner"
+        callouts_unhashed.contains_key(&banner_idx),
+        "unhashed note must display attached to the file banner"
     );
 }
 
 #[test]

@@ -303,21 +317,25 @@
     );
     let file = state.current_file().unwrap().path.clone();
     let banner_idx = state.first_row_of_file(state.current_file_idx());
 
-    // Multi-line range 1025..=1027: compound hash across all selected lines
-    let compound_hash = LineHash::from_lines([
-        "    let x = 1;",
-        "    // new comment — em dash updated",
-        "    let y = 2;",
-    ]);
+    // Multi-line range 1025..=1027: complete hash over all captured rows
+    let rows = vec![
+        row_at_new(&state, 0, 1025).clone(),
+        row_at_new(&state, 0, 1026).clone(),
+        row_at_new(&state, 0, 1027).clone(),
+    ];
     let valid_multiline = ReviewNote {
         id: "multi-valid".into(),
         file: file.clone(),
-        location: crate::core::notes::NoteLocation::line(crate::core::notes::Side::New, 1025, 1027),
+        location: crate::core::notes::NoteLocation::Range {
+            start: crate::core::notes::DiffCoord::from_row(&rows[0]).unwrap(),
+            end: crate::core::notes::DiffCoord::from_row(rows.last().unwrap()).unwrap(),
+        },
         text: "multiline note".into(),
         created_at: 100,
-        line_hash: Some(compound_hash),
+        content_hash: LineHash::of_rows(&rows),
+        original_source_rows: rows,
         ..Default::default()
     };
     add_note(&mut state.notes, &state.notes_key, valid_multiline);
     let callouts = state.note_callouts(80);

@@ -330,19 +348,21 @@
         !callouts.contains_key(&banner_idx),
         "multiline note anchored to last line must anchor inline, not on file banner"
     );
 
-    // If line_hash was for first line only ("    let x = 1;"), it should NOT match
-    // when compound-anchoring across the 3-line range
+    // A hash over only the first row does not match the 3-row window
     state.notes.clear();
-    let first_line_hash = hash_line_content("    let x = 1;");
+    let first_row = row_at_new(&state, 0, 1025).clone();
     let mismatch_multiline = ReviewNote {
         id: "multi-mismatch".into(),
         file,
-        location: crate::core::notes::NoteLocation::line(crate::core::notes::Side::New, 1025, 1027),
+        location: crate::core::notes::NoteLocation::Range {
+            start: crate::core::notes::DiffCoord::from_row(&first_row).unwrap(),
+            end: crate::core::notes::DiffCoord::from_row(row_at_new(&state, 0, 1027)).unwrap(),
+        },
         text: "first line hash note".into(),
         created_at: 101,
-        line_hash: Some(first_line_hash),
+        content_hash: LineHash::of_rows(std::slice::from_ref(&first_row)),
         ..Default::default()
     };
     add_note(&mut state.notes, &state.notes_key, mismatch_multiline);
     let callouts_mismatch = state.note_callouts(80);

@@ -371,9 +391,9 @@
 
     // Commit note via draft -> file counts and total counts dynamically update
     // to 1
     state.note_draft = Some("first dynamic note".into());
-    state.commit_note_draft();
+    state.commit_note_draft().expect("note commit must succeed");
     assert_eq!(state.output.files[0].counts.notes, 1);
     assert_eq!(state.output.total_counts().notes, 1);
     assert_eq!(state.output.files[0].notes.len(), 1);
 

@@ -384,15 +404,13 @@
         ReviewNote {
             id: "banner-note".into(),
             file: file.clone(),
             location: crate::core::notes::NoteLocation::line(
-                crate::core::notes::Side::New,
-                99999,
-                99999,
+                crate::core::notes::DiffCoord::new_side(99999),
             ),
             text: "unanchored note".into(),
             created_at: 104,
-            line_hash: None,
+            content_hash: None,
             ..Default::default()
         },
     );
     state.sync_all_notes();

@@ -440,15 +458,13 @@
         ReviewNote {
             id: "note-file-1".into(),
             file: "second.rs".into(),
             location: crate::core::notes::NoteLocation::line(
-                crate::core::notes::Side::New,
-                999,
-                999,
+                crate::core::notes::DiffCoord::new_side(999),
             ),
             text: "second file banner note".into(),
             created_at: 200,
-            line_hash: None,
+            content_hash: None,
             ..Default::default()
         },
     );
     state.sync_all_notes();

@@ -482,19 +498,21 @@
         notes_path,
         crate::render::DiffuseTheme::DEFAULT,
     );
 
-    let matching_hash = hash_line_content("    let a = 20;");
+    let anchor_row = row_at_new(&state, 1, 2).clone();
+    let coord = crate::core::notes::DiffCoord::from_row(&anchor_row).unwrap();
     add_note(
         &mut state.notes,
         &state.notes_key,
         ReviewNote {
             id: "inline-note-file-1".into(),
             file: "second.rs".into(),
-            location: crate::core::notes::NoteLocation::line(crate::core::notes::Side::New, 2, 2),
+            location: crate::core::notes::NoteLocation::Line { coord },
             text: "inline note on second.rs".into(),
             created_at: 201,
-            line_hash: Some(matching_hash),
+            content_hash: LineHash::of_rows(std::slice::from_ref(&anchor_row)),
+            original_source_rows: vec![anchor_row],
             ..Default::default()
         },
     );
     state.sync_all_notes();

@@ -544,15 +562,13 @@
         ReviewNote {
             id: "md-note".into(),
             file: "first.rs".into(),
             location: crate::core::notes::NoteLocation::line(
-                crate::core::notes::Side::New,
-                9999,
-                9999,
+                crate::core::notes::DiffCoord::new_side(9999),
             ),
             text: note_text.into(),
             created_at: 300,
-            line_hash: None,
+            content_hash: None,
             ..Default::default()
         },
     );
     state.sync_all_notes();

@@ -655,15 +671,13 @@
         ReviewNote {
             id: "gutter-note".into(),
             file: "first.rs".into(),
             location: crate::core::notes::NoteLocation::line(
-                crate::core::notes::Side::New,
-                9999,
-                9999,
+                crate::core::notes::DiffCoord::new_side(9999),
             ),
             text: "This is\na 4-line\nnote:\n`let a = 17;`".into(),
             created_at: 301,
-            line_hash: None,
+            content_hash: None,
             ..Default::default()
         },
     );
     state.sync_all_notes();

@@ -732,15 +746,13 @@
         ReviewNote {
             id: "empty-note".into(),
             file: "first.rs".into(),
             location: crate::core::notes::NoteLocation::line(
-                crate::core::notes::Side::New,
-                9999,
-                9999,
+                crate::core::notes::DiffCoord::new_side(9999),
             ),
             text: String::new(),
             created_at: 302,
-            line_hash: None,
+            content_hash: None,
             ..Default::default()
         },
     );
     state.sync_all_notes();

@@ -775,15 +787,13 @@
         ReviewNote {
             id: "wrap-test".into(),
             file: "first.rs".into(),
             location: crate::core::notes::NoteLocation::line(
-                crate::core::notes::Side::New,
-                9999,
-                9999,
+                crate::core::notes::DiffCoord::new_side(9999),
             ),
             text: note_text,
             created_at: 400,
-            line_hash: None,
+            content_hash: None,
             ..Default::default()
         },
     );
     state.sync_all_notes();

@@ -833,15 +843,13 @@
         ReviewNote {
             id: "table-note".into(),
             file: "filesystem.rs".into(),
             location: crate::core::notes::NoteLocation::line(
-                crate::core::notes::Side::New,
-                1025,
-                1025,
+                crate::core::notes::DiffCoord::new_side(1025),
             ),
             text: table.to_string(),
             created_at: 0,
-            line_hash: None,
+            content_hash: None,
             ..Default::default()
         },
     );
     state.sync_all_notes();

@@ -874,11 +882,11 @@
     let file = state.current_file().unwrap().path.clone();
 
     // Commit two notes on the first code row
     state.note_draft = Some("First note".into());
-    state.commit_note_draft();
+    state.commit_note_draft().expect("note commit must succeed");
     state.note_draft = Some("Second note".into());
-    state.commit_note_draft();
+    state.commit_note_draft().expect("note commit must succeed");
 
     let note_row = 1;
     state.row_idx = note_row;
     let layout = state.note_callout_layout_for_row(note_row, 80);

@@ -922,9 +930,9 @@
     );
     let file = state.current_file().unwrap().path.clone();
 
     state.note_draft = Some("Original comment text".into());
-    state.commit_note_draft();
+    state.commit_note_draft().expect("note commit must succeed");
 
     let note_row = 1;
     state.row_idx = note_row;
     state.vis_line = 2; // vis_line 0 = hunk div, 1 = code seg, 2 = note line

@@ -938,9 +946,9 @@
     assert_eq!(state.note_draft.as_deref(), Some("Original comment text"));
 
     // Modify the draft text
     state.note_draft = Some("Updated comment text!".into());
-    state.commit_note_draft();
+    state.commit_note_draft().expect("note commit must succeed");
 
     assert!(state.note_draft.is_none());
     assert!(state.editing_note_id.is_none());
 

@@ -962,9 +970,9 @@
     );
     let file = state.current_file().unwrap().path.clone();
 
     state.note_draft = Some("Keep me safe".into());
-    state.commit_note_draft();
+    state.commit_note_draft().expect("note commit must succeed");
 
     // Cursor is on row 1, vis_line 1 (code row, not the note)
     state.row_idx = 1;
     state.vis_line = 1;

@@ -987,9 +995,9 @@
         temp_notes_path(),
         crate::render::DiffuseTheme::DEFAULT,
     );
     state.note_draft = Some("test note".into());
-    state.commit_note_draft();
+    state.commit_note_draft().expect("note commit must succeed");
     let callouts = state.note_callouts(80);
     let note_line = callouts.values().next().unwrap().first().unwrap();
 
     // Non-current line of focused note keeps note_bg (234) with cyan stripe

@@ -1022,8 +1030,96 @@
         "must preserve original note callout glyph"
     );
 }
 
+#[test]
+fn test_style_focused_note_line_in_progress_and_resolved() {
+    use crate::app::notes::style_focused_note_line;
+    let theme = crate::render::DiffuseTheme::DEFAULT;
+
+    // Test InProgress status with 3 lines to exercise first_prefix, line_prefix,
+    // final_prefix
+    let in_progress_lines = crate::render::render_note_callout_lines(
+        NoteStatus::InProgress,
+        "- Line one\n- Line two\n- Line three",
+        &[],
+        false,
+        true,
+        &theme,
+        80,
+    );
+    assert_eq!(in_progress_lines.len(), 3);
+
+    // First line (InProgress)
+    let focused_first = style_focused_note_line(&in_progress_lines[0], true);
+    assert!(
+        focused_first.contains("\x1b[38;5;81m"),
+        "in-progress first line must switch left stripe to cyan"
+    );
+    assert!(
+        focused_first.contains("\x1b[48;5;237m"),
+        "current line receives cursor background 237"
+    );
+    assert!(
+        focused_first.contains("🔄"),
+        "must preserve InProgress 🔄 glyph"
+    );
+
+    // Middle line (InProgress, line_prefix)
+    let focused_middle = style_focused_note_line(&in_progress_lines[1], false);
+    assert!(
+        focused_middle.contains("\x1b[38;5;81m"),
+        "in-progress continuation line must switch left stripe to cyan"
+    );
+    assert!(
+        focused_middle.contains("\x1b[48;5;234m"),
+        "non-current line keeps note_bg 234"
+    );
+    assert!(focused_middle.contains('│'), "must preserve connector │");
+
+    // Final line (InProgress, final_prefix)
+    let focused_final = style_focused_note_line(&in_progress_lines[2], false);
+    assert!(
+        focused_final.contains("\x1b[38;5;81m"),
+        "in-progress final line must switch left stripe to cyan"
+    );
+    assert!(
+        focused_final.contains("\x1b[48;5;234m"),
+        "non-current line keeps note_bg 234"
+    );
+    assert!(focused_final.contains('╰'), "must preserve connector ╰");
+
+    // Test Resolved status
+    let resolved_lines = crate::render::render_note_callout_lines(
+        NoteStatus::Resolved,
+        "- Res one\n- Res two",
+        &[],
+        false,
+        true,
+        &theme,
+        80,
+    );
+    assert_eq!(resolved_lines.len(), 2);
+
+    let focused_res = style_focused_note_line(&resolved_lines[0], true);
+    assert!(
+        focused_res.contains("\x1b[38;5;81m"),
+        "resolved line must switch left stripe to cyan"
+    );
+    assert!(
+        focused_res.contains("\x1b[48;5;237m"),
+        "current line receives cursor background 237"
+    );
+    assert!(
+        focused_res.contains("✅"),
+        "must preserve Resolved ✅ glyph"
+    );
+
+    // Non-note string falls through unchanged
+    let non_note = "arbitrary line content";
+    assert_eq!(style_focused_note_line(non_note, true), non_note);
+}
+
 #[test]
 fn test_multiline_note_stripe_entirely_cyan_when_cursor_on_any_line() {
     let mut state = AppState::new(
         sample_output(),

@@ -1031,9 +1127,9 @@
         temp_notes_path(),
         crate::render::DiffuseTheme::DEFAULT,
     );
     state.note_draft = Some("- First line\n- Second line\n- Third line".into());
-    state.commit_note_draft();
+    state.commit_note_draft().expect("note commit must succeed");
 
     // Row 1 has: vis_line 0 = hunk div, vis_line 1 = code seg,
     // vis_line 2 = note line 0, 3 = note line 1, 4 = note line 2
     state.row_idx = 1;

@@ -1063,9 +1159,9 @@
         crate::render::DiffuseTheme::DEFAULT,
     );
     state.row_idx = 1;
     state.note_draft = Some("Cycle me".into());
-    state.commit_note_draft();
+    state.commit_note_draft().expect("note commit must succeed");
 
     let file_notes: Vec<_> =
         notes_for_file(&state.notes, &state.notes_key, "filesystem.rs").collect();
     assert_eq!(file_notes.len(), 1);

@@ -1154,9 +1250,9 @@
         crate::render::DiffuseTheme::DEFAULT,
     );
     state.row_idx = 1;
     state.note_draft = Some("Resolved note test".into());
-    state.commit_note_draft();
+    state.commit_note_draft().expect("note commit must succeed");
 
     // Mark resolved
     state.vis_line = 2;
     state.cycle_note_status(); // InProgress

@@ -1178,16 +1274,100 @@
     assert!(state.note_callouts(80).is_empty());
 }
 
 #[test]
-fn test_toggle_show_source_lines() {
+fn test_toggle_show_note_source() {
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
+    // Create an unanchored note on the banner (with original_source_rows)
+    let banner_idx = state.first_row_of_file(state.current_file_idx());
+    let file = state.output.files[state.current_file_idx()].path.clone();
+    let unanchored_note = ReviewNote {
+        id: "unanchored-src-1".into(),
+        file: file.clone(),
+        location: crate::core::notes::NoteLocation::line(crate::core::notes::DiffCoord::new_side(
+            9999,
+        )),
+        text: "Feedback on unanchored snippet".into(),
+        created_at: 100,
+        original_source_rows: vec![diffuse_core::wire::OutputRow {
+            kind: diffuse_core::parse::RowKind::Add,
+            mov_side: None,
+            new_line: Some(9999),
+            old_line: None,
+            runs: vec![diffuse_core::wire::OutputRun::new(
+                diffuse_core::merge::RunKind::Add,
+                "let test_var = 123;".to_string(),
+            )],
+            wholesale: false,
+            group: None,
+        }],
+        ..Default::default()
+    };
+    add_note(&mut state.notes, &state.notes_key, unanchored_note);
+    state.bump_notes();
+
+    let src = "let test_var = 123;";
+
+    assert!(!state.show_note_source);
+    let callouts_no_src = state.note_callouts(80);
+    let lines_no_src = &callouts_no_src[&banner_idx];
+    assert!(
+        !lines_no_src
+            .iter()
+            .any(|l| crate::render::strip_ansi(l).contains(src.trim()))
+    );
+    assert!(
+        lines_no_src
+            .iter()
+            .any(|l| l.contains("Feedback on unanchored snippet"))
+    );
+
+    // Toggle on
+    state.toggle_show_note_source();
+    assert!(state.show_note_source);
+    let callouts_src = state.note_callouts(80);
+    let lines_src = &callouts_src[&banner_idx];
+    assert!(
+        lines_src
+            .iter()
+            .any(|l| crate::render::strip_ansi(l).contains(src.trim()))
+    );
+    assert!(
+        lines_src
+            .iter()
+            .any(|l| l.contains("Feedback on unanchored snippet"))
+    );
+
+    // Toggle off
+    state.toggle_show_note_source();
+    assert!(!state.show_note_source);
+    let callouts_off = state.note_callouts(80);
+    let lines_off = &callouts_off[&banner_idx];
+    assert!(
+        !lines_off
+            .iter()
+            .any(|l| crate::render::strip_ansi(l).contains(src.trim()))
+    );
+    assert!(
+        lines_off
+            .iter()
+            .any(|l| l.contains("Feedback on unanchored snippet"))
+    );
+}
+
+#[test]
+fn test_show_source_only_on_unanchored_notes() {
     let mut state = AppState::new(
         sample_output(),
         "test_repo".into(),
         temp_notes_path(),
         crate::render::DiffuseTheme::DEFAULT,
     );
-    // Find first flat row that is an actual diff content row with non-empty text
     let content_row = state
         .flat
         .iter()
         .position(|r| {

@@ -1196,48 +1376,90 @@
                 .is_some_and(|row| !row.new_text().trim().is_empty())
         })
         .unwrap();
     state.row_idx = content_row;
-    state.note_draft = Some("Feedback on snippet".into());
-    state.commit_note_draft();
+    state.note_draft = Some("Anchored note".into());
+    state.commit_note_draft().expect("note commit must succeed");
 
-    let src = {
-        let n = notes_for_file(&state.notes, &state.notes_key, "filesystem.rs")
-            .next()
-            .unwrap();
-        assert!(
-            n.source_lines.is_some(),
-            "source_lines must be captured on note creation"
-        );
-        n.source_lines.clone().unwrap()
+    // Also create an unanchored note on the banner (with original_source_rows)
+    let banner_idx = state.first_row_of_file(state.current_file_idx());
+    let file = state.output.files[state.current_file_idx()].path.clone();
+    let unanchored_note = ReviewNote {
+        id: "unanchored-note-1".into(),
+        file: file.clone(),
+        location: crate::core::notes::NoteLocation::line(crate::core::notes::DiffCoord::new_side(
+            9999,
+        )),
+        text: "Unanchored note on banner".into(),
+        created_at: 200,
+        original_source_rows: vec![diffuse_core::wire::OutputRow {
+            kind: diffuse_core::parse::RowKind::Add,
+            mov_side: None,
+            new_line: Some(9999),
+            old_line: None,
+            runs: vec![diffuse_core::wire::OutputRun::new(
+                diffuse_core::merge::RunKind::Add,
+                "unanchored_original_code()".to_string(),
+            )],
+            wholesale: false,
+            group: None,
+        }],
+        ..Default::default()
     };
-    assert!(!src.is_empty(), "captured source line must not be empty");
+    add_note(&mut state.notes, &state.notes_key, unanchored_note);
+    state.bump_notes();
 
-    assert!(!state.show_source_lines);
-    let callouts_no_src = state.note_callouts(80);
-    let lines_no_src = &callouts_no_src.values().next().unwrap();
-    assert!(!lines_no_src.iter().any(|l| l.contains(src.trim())));
+    // Toggle show_note_source on
+    state.toggle_show_note_source();
+    assert!(state.show_note_source);
+    let callouts_on = state.note_callouts(80);
+
+    // Anchored note at content_row must NOT display original source rows!
+    let anchored_callout = &callouts_on[&content_row];
+    let anchored_src = {
+        let n = notes_for_file(&state.notes, &state.notes_key, &file)
+            .find(|n| n.text == "Anchored note")
+            .unwrap();
+        n.original_source_rows[0].text()
+    };
     assert!(
-        lines_no_src
+        !anchored_callout
             .iter()
-            .any(|l| l.contains("Feedback on snippet"))
+            .any(|l| crate::render::strip_ansi(l).contains(anchored_src.trim())),
+        "anchored notes must NEVER display source lines in the TUI even when show_note_source is on"
     );
 
-    // Toggle on
-    state.toggle_show_source_lines();
-    assert!(state.show_source_lines);
-    let callouts_src = state.note_callouts(80);
-    let lines_src = &callouts_src.values().next().unwrap();
-    assert!(lines_src.iter().any(|l| l.contains(src.trim())));
-    assert!(lines_src.iter().any(|l| l.contains("Feedback on snippet")));
+    // Unanchored note at banner_idx MUST display original source rows *above* the
+    // note callout!
+    let banner_callout_on = &callouts_on[&banner_idx];
+    let src_idx = banner_callout_on
+        .iter()
+        .position(|l| crate::render::strip_ansi(l).contains("unanchored_original_code()"))
+        .expect("unanchored original code must be present");
+    let note_idx = banner_callout_on
+        .iter()
+        .position(|l| l.contains("Unanchored note on banner"))
+        .expect("note text must be present");
+    assert!(
+        src_idx < note_idx,
+        "original source line (idx {src_idx}) must appear above the note callout (idx {note_idx})"
+    );
 
-    // Toggle off
-    state.toggle_show_source_lines();
-    assert!(!state.show_source_lines);
-    let callouts_off = state.note_callouts(80);
-    let lines_off = &callouts_off.values().next().unwrap();
-    assert!(!lines_off.iter().any(|l| l.contains(src.trim())));
-    assert!(lines_off.iter().any(|l| l.contains("Feedback on snippet")));
+    // Layout helper for row must also reflect this distinction
+    let anchored_layout = state.note_callout_layout_for_row(content_row, 80);
+    assert_eq!(anchored_layout.len(), 1);
+    assert_eq!(
+        anchored_layout[0].1, 1,
+        "anchored note callout line count must not include source rows"
+    );
+
+    let banner_layout = state.note_callout_layout_for_row(banner_idx, 80);
+    assert!(
+        banner_layout
+            .iter()
+            .any(|(n, lines)| n.id == "unanchored-note-1" && *lines > 1),
+        "unanchored note callout line count must include source rows when show_note_source is true"
+    );
 }
 
 #[test]
 fn test_event_keybindings_x_z_and_shift_s() {

@@ -1250,9 +1472,9 @@
         crate::render::DiffuseTheme::DEFAULT,
     );
     state.row_idx = 1;
     state.note_draft = Some("Keybinding test".into());
-    state.commit_note_draft();
+    state.commit_note_draft().expect("note commit must succeed");
 
     // Position on note
     state.vis_line = 2;
 

@@ -1274,14 +1496,14 @@
     );
     assert!(state.show_resolved_notes);
 
     // Press 'S' (Shift+S): toggle show source lines
-    assert!(!state.show_source_lines);
+    assert!(!state.show_note_source);
     crate::event::handle_key_event(
         &mut state,
         KeyEvent::new(KeyCode::Char('S'), KeyModifiers::SHIFT),
     );
-    assert!(state.show_source_lines);
+    assert!(state.show_note_source);
 }
 
 #[test]
 fn test_sticky_banner_note_scrolls_line_by_line_beneath_sticky_header() {

@@ -1297,9 +1519,11 @@
     // Add a multi-line note on the banner (unanchored)
     let note = ReviewNote {
         id: "banner-multi".into(),
         file: file.clone(),
-        location: crate::core::notes::NoteLocation::line(crate::core::notes::Side::New, 9999, 9999),
+        location: crate::core::notes::NoteLocation::line(
+            crate::core::notes::DiffCoord::new_side(9999),
+        ),
         text: "Ambiguity guard test: line content matches but chunk is not unique across the file. The uniqueness check prevents false re-anchoring and safely places the note onto the file header banner.".into(),
         created_at: 100,
         ..Default::default()
     };

@@ -1401,17 +1625,35 @@
         2,
         "must initially have 2 hunks"
     );
 
-    // Add note spanning lines 11 to 31 (spans both hunks and the gap between them!)
-    let sel_lines: Vec<&str> = file_lines[10..=30].iter().map(|s| s.as_str()).collect();
-    let hash = LineHash::from_lines(sel_lines);
+    // Add note spanning lines 11 to 31 (spans both hunks and the gap between
+    // them!). Provisional capture: plain context rows over the span, exactly
+    // as a fresh note records its selection before relocation.
+    let provisional_rows: Vec<crate::core::wire::OutputRow> = (11u32..=31)
+        .map(|n| crate::core::wire::OutputRow {
+            kind: crate::core::parse::RowKind::Ctx,
+            mov_side: None,
+            old_line: Some(n),
+            new_line: Some(n),
+            runs: vec![crate::core::wire::OutputRun::new(
+                crate::core::merge::RunKind::Ctx,
+                file_lines[(n - 1) as usize].clone(),
+            )],
+            wholesale: false,
+            group: None,
+        })
+        .collect();
     let note = ReviewNote {
         id: "cross-hunk".into(),
         file: "test.rs".into(),
-        location: crate::core::notes::NoteLocation::line(crate::core::notes::Side::New, 11, 31),
+        location: crate::core::notes::NoteLocation::Range {
+            start: crate::core::notes::DiffCoord::from_row(&provisional_rows[0]).unwrap(),
+            end: crate::core::notes::DiffCoord::from_row(provisional_rows.last().unwrap()).unwrap(),
+        },
         text: "Spans across hunk 1 and hunk 2".into(),
-        line_hash: Some(hash),
+        original_source_rows: provisional_rows,
+        content_hash: None,
         ..Default::default()
     };
 
     let mut db = HashMap::new();

@@ -1429,8 +1671,30 @@
         1,
         "bridged hunks must merge into a single hunk"
     );
 
+    // Relocation: re-anchor the note to the actual output rows (the same
+    // flow `diffuse notes create` applies after pipeline synthesis).
+    let f = &out.files[0];
+    let window: Vec<crate::core::wire::OutputRow> = f
+        .rows
+        .iter()
+        .filter(|r| matches!(r.new_line, Some(n) if (11..=31).contains(&n)))
+        .cloned()
+        .collect();
+    assert_eq!(window.len(), 21, "the merged hunk must cover the full span");
+    let relocated = ReviewNote {
+        location: crate::core::notes::NoteLocation::Range {
+            start: crate::core::notes::DiffCoord::from_row(&window[0]).unwrap(),
+            end: crate::core::notes::DiffCoord::from_row(window.last().unwrap()).unwrap(),
+        },
+        original_source_rows: window.clone(),
+        content_hash: LineHash::of_rows(&window),
+        ..db["test_repo"]["test.rs"][0].clone()
+    };
+    let mut db = HashMap::new();
+    add_note(&mut db, "test_repo", relocated);
+
     let mut state = AppState::new(
         out,
         "test_repo".into(),
         temp_notes_path(),

@@ -1462,9 +1726,11 @@
     let mut old_db = HashMap::new();
     let note1 = ReviewNote {
         id: "note-1".into(),
         file: "src/lib.rs".into(),
-        location: crate::core::notes::NoteLocation::line(crate::core::notes::Side::New, 10, 10),
+        location: crate::core::notes::NoteLocation::line(crate::core::notes::DiffCoord::new_side(
+            10,
+        )),
         text: "Please fix this".into(),
         status: NoteStatus::Open,
         ..Default::default()
     };

@@ -1503,9 +1769,11 @@
     let mut db1 = HashMap::new();
     let note1 = ReviewNote {
         id: "note-1".into(),
         file: "src/lib.rs".into(),
-        location: crate::core::notes::NoteLocation::line(crate::core::notes::Side::New, 10, 10),
+        location: crate::core::notes::NoteLocation::line(crate::core::notes::DiffCoord::new_side(
+            10,
+        )),
         text: "Original text".into(),
         status: NoteStatus::Open,
         ..Default::default()
     };

@@ -1515,9 +1783,11 @@
     let mut db2 = db1.clone();
     let note2 = ReviewNote {
         id: "note-2".into(),
         file: "src/lib.rs".into(),
-        location: crate::core::notes::NoteLocation::line(crate::core::notes::Side::New, 20, 20),
+        location: crate::core::notes::NoteLocation::line(crate::core::notes::DiffCoord::new_side(
+            20,
+        )),
         text: "New note".into(),
         status: NoteStatus::Open,
         ..Default::default()
     };

@@ -1559,9 +1829,11 @@
     let mut db = HashMap::new();
     let note = ReviewNote {
         id: "n1".into(),
         file: "filesystem.rs".into(),
-        location: crate::core::notes::NoteLocation::line(crate::core::notes::Side::New, 1025, 1025),
+        location: crate::core::notes::NoteLocation::line(crate::core::notes::DiffCoord::new_side(
+            1025,
+        )),
         text: "Review feedback".into(),
         status: NoteStatus::Open,
         ..Default::default()
     };

@@ -1638,9 +1910,11 @@
     let mut db = HashMap::new();
     let note = ReviewNote {
         id: "n1".into(),
         file: "filesystem.rs".into(),
-        location: crate::core::notes::NoteLocation::line(crate::core::notes::Side::New, 1025, 1025),
+        location: crate::core::notes::NoteLocation::line(crate::core::notes::DiffCoord::new_side(
+            1025,
+        )),
         text: "Line 1\nLine 2".into(),
         status: NoteStatus::Open,
         ..Default::default()
     };

@@ -1684,17 +1958,21 @@
     let mut db1 = HashMap::new();
     let note1 = ReviewNote {
         id: "note-1".into(),
         file: "src/lib.rs".into(),
-        location: crate::core::notes::NoteLocation::line(crate::core::notes::Side::New, 10, 10),
+        location: crate::core::notes::NoteLocation::line(crate::core::notes::DiffCoord::new_side(
+            10,
+        )),
         text: "Note 1".into(),
         status: NoteStatus::Open,
         ..Default::default()
     };
     let note2 = ReviewNote {
         id: "note-2".into(),
         file: "src/lib.rs".into(),
-        location: crate::core::notes::NoteLocation::line(crate::core::notes::Side::New, 20, 20),
+        location: crate::core::notes::NoteLocation::line(crate::core::notes::DiffCoord::new_side(
+            20,
+        )),
         text: "Note 2".into(),
         status: NoteStatus::Open,
         ..Default::default()
     };
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/selection/tests.rs</b> <code>(4.3kB ➞ 6kB: -9 +89)</code></summary>

```diff
@@ -35,8 +35,16 @@
         PipelineOptions::default(),
     )
 }
 
+/// Primary display number of a selection bound (new side preferred).
+fn coord_num(c: diffuse_core::notes::DiffCoord) -> u32 {
+    c.new_line_num
+        .or(c.old_line_num)
+        .map(|n| n.get())
+        .unwrap_or(0)
+}
+
 #[test]
 fn test_selection_anchor_span_snaps_to_coord_rows() {
     let mut state = AppState::new(
         sample_output(),

@@ -59,14 +67,17 @@
     let sel = state
         .compute_selection()
         .expect("anchor over coordinate rows must yield a selection");
     assert_eq!(sel.file_idx, 0);
-    assert!(sel.start < sel.end, "range must span two rows");
-    assert_eq!(sel.start, 1025);
-    assert_eq!(sel.end, 1027);
     assert!(
-        sel.side_is_new,
-        "a range led by a new-side row is a new-side selection"
+        coord_num(sel.start) < coord_num(sel.end),
+        "range must span two rows"
+    );
+    assert_eq!(coord_num(sel.start), 1025);
+    assert_eq!(coord_num(sel.end), 1027);
+    assert!(
+        sel.start.new_line_num.is_some() && sel.end.new_line_num.is_some(),
+        "a range led by a new-side row carries new-side numbers on both bounds"
     );
 }
 
 #[test]

@@ -94,10 +105,10 @@
     assert!(state.anchor.is_none(), "confirming clears the anchor");
     let sel = state
         .confirmed_sel
         .expect("confirm must record a selection");
-    assert_eq!(sel.start, 1025);
-    assert_eq!(sel.end, 1027);
+    assert_eq!(coord_num(sel.start), 1025);
+    assert_eq!(coord_num(sel.end), 1027);
 
     let frame2 = state.render_frame(100, 30);
     assert!(
         frame2.contains("\x1b[48;5;235m"),

@@ -137,7 +148,76 @@
     state.move_down();
     let sel = state
         .compute_selection()
         .expect("anchor over the header must snap to a coordinate row");
-    assert_eq!(sel.start, 1022, "snap to the first padded ctx row");
-    assert_eq!(sel.end, 1022);
+    assert_eq!(
+        coord_num(sel.start),
+        1022,
+        "snap to the first padded ctx row"
+    );
+    assert_eq!(coord_num(sel.end), 1022);
+}
+
+#[test]
+fn test_selection_non_coord_gap_returns_none_when_snapping_inverts() {
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
+    // Insert non-coordinate divider rows between two coordinate rows.
+    state
+        .flat
+        .insert(2, crate::types::FlatRow::hunk_divider(0, 0));
+    state
+        .flat
+        .insert(3, crate::types::FlatRow::hunk_divider(0, 0));
+
+    state.anchor = Some(2);
+    state.row_idx = 3;
+
+    assert!(
+        state.compute_selection().is_none(),
+        "selection spanning exclusively non-coordinate rows must return None when snapping crosses"
+    );
+}
+
+#[test]
+fn test_selection_loc_label_formatting() {
+    use crate::types::Selection;
+    use diffuse_core::notes::DiffCoord;
+
+    let sel_mod = Selection {
+        file_idx: 0,
+        start: DiffCoord::both(1615, 1617),
+        end: DiffCoord::both(1616, 1618),
+    };
+    assert_eq!(sel_mod.loc_label("src/wire.rs"), "src/wire.rs:1617-1618");
+
+    let sel_mixed = Selection {
+        file_idx: 0,
+        start: DiffCoord::both(8, 12),
+        end: DiffCoord::old_side(10),
+    };
+    assert_eq!(
+        sel_mixed.loc_label("src/types.rs"),
+        "src/types.rs:12-old 10"
+    );
+
+    let sel_single = Selection {
+        file_idx: 0,
+        start: DiffCoord::both(8, 12),
+        end: DiffCoord::both(8, 12),
+    };
+    assert_eq!(sel_single.loc_label("src/types.rs"), "src/types.rs:12");
+
+    let sel_old_only = Selection {
+        file_idx: 0,
+        start: DiffCoord::old_side(5),
+        end: DiffCoord::old_side(10),
+    };
+    assert_eq!(
+        sel_old_only.loc_label("src/lib.rs"),
+        "src/lib.rs:old 5-old 10"
+    );
 }
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/header/tests.rs</b> <code>(49kB: -11 +11)</code></summary>

```diff
@@ -372,33 +372,29 @@
             OutputNote {
                 id: "n1".to_string(),
                 file: "src/main.rs".to_string(),
                 location: crate::core::notes::NoteLocation::line(
-                    crate::core::notes::Side::New,
-                    1,
-                    1,
+                    crate::core::notes::DiffCoord::new_side(1),
                 ),
                 text: "note one".to_string(),
                 created_at: 0,
                 runs: vec![],
-                line_hash: None,
+                content_hash: None,
                 status: NoteStatus::Open,
-                source_lines: None,
+                original_source_rows: Vec::new(),
             },
             OutputNote {
                 id: "n2".to_string(),
                 file: "src/main.rs".to_string(),
                 location: crate::core::notes::NoteLocation::line(
-                    crate::core::notes::Side::New,
-                    2,
-                    2,
+                    crate::core::notes::DiffCoord::new_side(2),
                 ),
                 text: "note two".to_string(),
                 created_at: 0,
                 runs: vec![],
-                line_hash: None,
+                content_hash: None,
                 status: NoteStatus::Open,
-                source_lines: None,
+                original_source_rows: Vec::new(),
             },
         ],
         content_runs: vec![],
         rows: vec![],

@@ -1427,15 +1423,17 @@
         fences: vec![],
         notes: vec![OutputNote {
             id: "n1".to_string(),
             file: "AGENTS.md".to_string(),
-            location: crate::core::notes::NoteLocation::line(crate::core::notes::Side::New, 1, 1),
+            location: crate::core::notes::NoteLocation::line(
+                crate::core::notes::DiffCoord::new_side(1),
+            ),
             text: "hunk note".to_string(),
             created_at: 0,
             runs: vec![],
-            line_hash: None,
+            content_hash: None,
             status: NoteStatus::Open,
-            source_lines: None,
+            original_source_rows: Vec::new(),
         }],
         content_runs: vec![],
         rows: vec![],
         is_binary: false,
```

</details>
