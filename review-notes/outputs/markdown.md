### Diff Summary

**16 files changed**: **-189** deletions, **+673** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `crates/diffuse-core/src/git.rs` | `36kB +372B` | -0 | +8 |
| `crates/diffuse-core/src/notes.rs` | `30kB +3kB` | -46 | +130 |
| `crates/diffuse-core/src/parse.rs` | `28kB +9B` | -1 | +1 |
| `crates/diffuse-core/src/pipeline.rs` | `54kB +284B` | -1 | +8 |
| `crates/diffuse-core/src/wire.rs` | `42kB +19B` | -0 | +1 |
| `crates/diffuse-tui/tests/app_integration.rs` | `25kB +72B` | -3 | +5 |
| `crates/diffuse/src/notes_cli.rs` | `24kB −51B` | -4 | +3 |
| `crates/diffuse-core/src/notes/tests.rs` | `34kB +4.2kB` | -0 | +126 |
| `crates/diffuse-core/src/pipeline/tests.rs` | `70kB +2.7kB` | -11 | +87 |
| `crates/diffuse-tui/src/app/notes.rs` | `27kB −1.9kB` | -93 | +52 |
| `crates/diffuse-tui/src/app/render.rs` | `46kB −39B` | -6 | +2 |
| `crates/diffuse-tui/src/app/tests.rs` | `150kB +72B` | -3 | +5 |
| `crates/diffuse-tui/src/view/diff_grid.rs` | `19kB +99B` | -8 | +12 |
| `crates/diffuse-tui/src/app/navigation/tests.rs` | `44kB +72B` | -3 | +5 |
| `crates/diffuse-tui/src/app/notes/tests.rs` | `46kB +6kB` | -9 | +195 |
| `crates/diffuse-tui/src/view/diff_grid/tests.rs` | `28kB +0.9kB` | -1 | +33 |

<details open>
<summary><b>crates/diffuse-core/src/git.rs</b> <code>(36kB +372B: -0 +8)</code></summary>

```diff
@@ -606,8 +606,16 @@
                 get_blob_data(old_tree_ref, &file_path)
             };
 
             if let Some(c) = content {
+                let file_lines = crate::pipeline::split_content_lines(&c);
+                let file_notes = crate::notes::query_notes_for_file(db, repo, &file_path);
+                if !file_notes
+                    .iter()
+                    .any(|n| crate::notes::note_anchors_in_file(n, &file_lines))
+                {
+                    continue;
+                }
                 let mut f = crate::parse::DiffFile::new(&file_path);
                 f.status = crate::parse::FileStatus::Unmodified;
                 f.new_bytes = size;
                 f.old_bytes = size;
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/notes.rs</b> <code>(30kB +3kB: -46 +130)</code></summary>

```diff
@@ -28,9 +28,9 @@
         match self {
             Side::New => Side::Old,
             Side::Old => Side::New,
         }
     }
 }
 
 /// Lifecycle status of a review note.
 #[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize, Deserialize, Default)]

@@ -338,16 +338,34 @@
 pub struct LineHash(pub NonZero<u32>);
 
 impl LineHash {
     /// Compute a deterministic line hash from trimmed line content.
-    ///
-    /// Uses FNV-1a 32-bit over `content.trim().as_bytes()`. If the hash
-    /// evaluates to 0, wraps to 1 to maintain the non-zero niche invariant.
     pub fn from_content(content: &str) -> Self {
+        Self::from_lines([content])
+    }
+
+    /// Compute a deterministic compound hash across all lines in an iterator.
+    ///
+    /// Trims each line individually before hashing with FNV-1a. Between lines,
+    /// a newline byte delimiter is mixed in so distinct line boundaries cannot
+    /// accidentally collide. If the hash evaluates to 0, wraps to 1 to maintain
+    /// the non-zero niche invariant.
+    pub fn from_lines<'a, I>(lines: I) -> Self
+    where
+        I: IntoIterator<Item = &'a str>,
+    {
         let mut hash: u32 = 0x811c9dc5;
-        for byte in content.trim().as_bytes() {
-            hash ^= *byte as u32;
-            hash = hash.wrapping_mul(0x01000193);
+        let mut first = true;
+        for line in lines {
+            if !first {
+                hash ^= b'\n' as u32;
+                hash = hash.wrapping_mul(0x01000193);
+            }
+            first = false;
+            for byte in line.trim().as_bytes() {
+                hash ^= *byte as u32;
+                hash = hash.wrapping_mul(0x01000193);
+            }
         }
         let val = if hash == 0 { 1 } else { hash };
         // SAFETY: val is guaranteed non-zero.
         Self(unsafe { NonZero::new_unchecked(val) })

@@ -355,102 +373,152 @@
 
     /// Parse a line hash from a hexadecimal string (up to 8 hex chars).
     pub fn from_hex(hex: &str) -> Result<Self, ParseIntError> {
         let val = u32::from_str_radix(hex.trim(), 16)?;
         let val = if val == 0 { 1 } else { val };
         // SAFETY: val is guaranteed non-zero.
         Ok(Self(unsafe { NonZero::new_unchecked(val) }))
     }
 
     /// The raw non-zero integer representation.
     pub const fn get(self) -> u32 {
         self.0.get()
     }
 
     /// Check if this hash matches the trimmed content of a line.
     pub fn matches_content(self, content: &str) -> bool {
         Self::from_content(content) == self
     }
 
     /// Return the formatted 8-character hexadecimal string.
     pub fn to_hex(self) -> String {
         format!("{:08x}", self.0.get())
     }
 }
 
 impl fmt::Display for LineHash {
     fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
         write!(f, "{:08x}", self.0.get())
     }
 }
 
 impl fmt::LowerHex for LineHash {
     fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
         write!(f, "{:08x}", self.0.get())
     }
 }
 
 impl Serialize for LineHash {
     fn serialize<S>(&self, serializer: S) -> Result<S::Ok, S::Error>
     where
         S: Serializer,
     {
         serializer.serialize_str(&self.to_string())
     }
 }
 
 impl<'de> Deserialize<'de> for LineHash {
     fn deserialize<D>(deserializer: D) -> Result<Self, D::Error>
     where
         D: Deserializer<'de>,
     {
         struct LineHashVisitor;
 
         impl<'de> serde::de::Visitor<'de> for LineHashVisitor {
             type Value = LineHash;
 
             fn expecting(&self, formatter: &mut fmt::Formatter) -> fmt::Result {
                 formatter.write_str("a 1-8 character hexadecimal string or u32 integer")
             }
 
             fn visit_str<E>(self, v: &str) -> Result<LineHash, E>
             where
                 E: serde::de::Error,
             {
                 LineHash::from_hex(v).map_err(serde::de::Error::custom)
             }
 
             fn visit_u64<E>(self, v: u64) -> Result<LineHash, E>
             where
                 E: serde::de::Error,
             {
                 let val = if (v as u32) == 0 { 1 } else { v as u32 };
                 // SAFETY: val is guaranteed non-zero.
                 Ok(LineHash(unsafe { NonZero::new_unchecked(val) }))
             }
         }
 
         deserializer.deserialize_any(LineHashVisitor)
     }
 }
 
 /// Convenience alias: compute the deterministic line hash from line content.
 pub fn hash_line_content(content: &str) -> LineHash {
     LineHash::from_content(content)
 }
 
-/// Check whether a note anchors cleanly against the content of its target line.
+/// Check whether a note anchors cleanly against a single line of content.
 ///
-/// If the note has a recorded `line_hash`, returns `true` only if the hash
-/// of `line_content` matches. Notes without a hash (legacy) always anchor
-/// by line number.
+/// If the note has a recorded `line_hash` or `source_lines`, verifies that the
+/// line matches. Notes without a hash or source lines always return true.
 pub fn note_anchors_cleanly(note: &ReviewNote, line_content: &str) -> bool {
-    match note.line_hash {
-        Some(expected) => expected.matches_content(line_content),
-        None => true,
+    note_anchors_cleanly_lines(note, [line_content])
+}
+
+/// Check whether a note anchors cleanly against all selected lines.
+pub fn note_anchors_cleanly_lines<'a, I>(note: &ReviewNote, lines: I) -> bool
+where
+    I: IntoIterator<Item = &'a str>,
+{
+    if let Some(expected) = note.line_hash {
+        LineHash::from_lines(lines) == expected
+    } else if let Some(ref src) = note.source_lines {
+        LineHash::from_lines(lines) == LineHash::from_lines(src.lines())
+    } else {
+        true
     }
 }
 
+/// Check whether a note anchors cleanly in a file's content lines.
+///
+/// Returns true only if:
+/// 1. The note has a recorded compound hash or source lines to verify against.
+/// 2. The note's target range `[start..=end]` is valid and within bounds.
+/// 3. All lines in that range match the note's recorded compound hash (or
+///    source lines).
+/// 4. The matching text chunk is unique across the entire file (appears exactly
+///    once).
+pub fn note_anchors_in_file<S: AsRef<str>>(note: &ReviewNote, file_lines: &[S]) -> bool {
+    if note.line_hash.is_none() && note.source_lines.is_none() {
+        return false;
+    }
+    let (start, end) = (note.start.min(note.end), note.start.max(note.end));
+    if start == 0 {
+        return false;
+    }
+    let start_idx = (start - 1) as usize;
+    let end_idx = end as usize;
+    if end_idx > file_lines.len() || start_idx >= end_idx {
+        return false;
+    }
+    let slice = &file_lines[start_idx..end_idx];
+    let len = (end - start + 1) as usize;
+    if !note_anchors_cleanly_lines(note, slice.iter().map(|s| s.as_ref())) {
+        return false;
+    }
+
+    let mut match_count = 0;
+    for window in file_lines.windows(len) {
+        if note_anchors_cleanly_lines(note, window.iter().map(|s| s.as_ref())) {
+            match_count += 1;
+            if match_count > 1 {
+                return false;
+            }
+        }
+    }
+    match_count == 1
+}
+
 /// Load notes from disk. Returns an empty DB if the file does not exist or
 /// fails to parse.
 pub fn load_notes(path: &Path) -> NotesDB {
     fs::read_to_string(path)

@@ -479,15 +547,17 @@
         .into_iter()
         .flatten()
 }
 
-/// Query notes for a file from `db`.
+/// Query notes for a specific file path.
 ///
-/// If `repo` is provided:
-/// - First checks an exact match on `repo`.
-/// - If not found or empty, checks commit-scoped keys matching `{repo}@`.
+/// Priority resolution order:
+/// - Exact match on bucket `repo` (e.g. `repo@commit` or bare `repo`).
+/// - If `repo` is commit-scoped (`repo@commit`), matches buckets with
+///   compatible commit prefix.
+/// - If `repo` is bare (`repo`), matches `{repo}@` buckets.
 ///
-/// If still not found or `repo` is `None`:
+/// If `repo` is `None` (standalone review):
 /// - Searches all buckets in `db` for notes matching `file`.
 pub fn query_notes_for_file<'a>(
     db: &'a NotesDB,
     repo: Option<&str>,

@@ -499,17 +569,30 @@
             && !notes.is_empty()
         {
             return notes.iter().collect();
         }
-        let prefix = format!("{r}@");
-        let matching: Vec<&'a ReviewNote> = db
-            .iter()
-            .filter(|(k, _)| k.starts_with(&prefix))
-            .filter_map(|(_, repo_map)| repo_map.get(file))
-            .flatten()
-            .collect();
-        if !matching.is_empty() {
-            return matching;
+        if let Some((repo_name, commit)) = r.split_once('@') {
+            let prefix = format!("{repo_name}@");
+            return db
+                .iter()
+                .filter(|(k, _)| {
+                    if let Some(hash) = k.strip_prefix(&prefix) {
+                        commit.starts_with(hash) || hash.starts_with(commit)
+                    } else {
+                        false
+                    }
+                })
+                .filter_map(|(_, repo_map)| repo_map.get(file))
+                .flatten()
+                .collect();
+        } else {
+            let prefix = format!("{r}@");
+            return db
+                .iter()
+                .filter(|(k, _)| k.as_str() == r || k.starts_with(&prefix))
+                .filter_map(|(_, repo_map)| repo_map.get(file))
+                .flatten()
+                .collect();
         }
     }
     db.values()
         .filter_map(|repo_map| repo_map.get(file))

@@ -528,33 +611,34 @@
                     files.insert(f.clone());
                 }
             }
         }
-        let prefix = format!("{r}@");
-        for (k, repo_map) in db {
-            if k.starts_with(&prefix) {
-                for (f, notes) in repo_map {
-                    if !notes.is_empty() {
-                        files.insert(f.clone());
+        if let Some((repo_name, commit)) = r.split_once('@') {
+            let prefix = format!("{repo_name}@");
+            for (k, repo_map) in db {
+                if let Some(hash) = k.strip_prefix(&prefix)
+                    && (commit.starts_with(hash) || hash.starts_with(commit))
+                {
+                    for (f, notes) in repo_map {
+                        if !notes.is_empty() {
+                            files.insert(f.clone());
+                        }
                     }
                 }
             }
-        }
-        if files.is_empty() {
-            let base_r = r.split('@').next().unwrap_or(r);
-            let base_prefix = format!("{base_r}@");
+        } else {
+            let prefix = format!("{r}@");
             for (k, repo_map) in db {
-                if k == base_r || k.starts_with(&base_prefix) {
+                if k.starts_with(&prefix) {
                     for (f, notes) in repo_map {
                         if !notes.is_empty() {
                             files.insert(f.clone());
                         }
                     }
                 }
             }
         }
-    }
-    if files.is_empty() {
+    } else {
         for repo_map in db.values() {
             for (f, notes) in repo_map {
                 if !notes.is_empty() {
                     files.insert(f.clone());
```

> [!NOTE]
> 💬 **Line 50**: SHOULD NOT APPEAR: Another note from commit 0000000000000000000000000000000000000000.
>
> [!NOTE]
> 💬 **Line 32**: Ambiguity guard test: line content matches (    }), but chunk is not unique across the file. The uniqueness check prevents false re-anchoring and safely places the note onto the file header banner.
>
> [!NOTE]
> 💬 **Lines 365-465**: Cross-hunk span test: selection spans across Hunk 1 and Hunk 2, bridging the unmodified gap between them to verify automatic hunk merging.
>

</details>

<details open>
<summary><b>crates/diffuse-core/src/parse.rs</b> <code>(28kB +9B: -1 +1)</code></summary>

```diff
@@ -382,9 +382,9 @@
     }
 }
 
 /// A hunk: the `@@ -old +new @@` region of a diff.
-#[derive(Clone, PartialEq, Eq, Debug, Serialize)]
+#[derive(Clone, PartialEq, Eq, Debug, Serialize, Default)]
 pub struct Hunk {
     pub old_start: u32,
     pub old_count: u32,
     pub new_start: u32,
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/pipeline.rs</b> <code>(54kB +284B: -1 +8)</code></summary>

```diff
@@ -281,9 +281,9 @@
         untracked_skipped: Vec::new(),
     }
 }
 
-fn split_content_lines(s: &str) -> Vec<&str> {
+pub(crate) fn split_content_lines(s: &str) -> Vec<&str> {
     let stripped = s.strip_suffix('\r').unwrap_or(s);
     let stripped = stripped.strip_suffix('\n').unwrap_or(stripped);
     let stripped = stripped.strip_suffix('\r').unwrap_or(stripped);
     stripped

@@ -1296,8 +1296,15 @@
     //    diff hunks.
     let uncovered: Vec<&ReviewNote> = notes
         .into_iter()
         .filter(|note| {
+            let content_lines = match note.side {
+                Side::New => &f.new_content,
+                Side::Old => &f.old_content,
+            };
+            if !crate::notes::note_anchors_in_file(note, content_lines) {
+                return false;
+            }
             !f.hunks.iter().any(|h| match note.side {
                 Side::New => {
                     let h_start = h.new_start;
                     let h_end = h.new_start + h.new_count.saturating_sub(1);
```

> [!NOTE]
> 💬 **Line 10**: SHOULD NOT APPEAR: This note belongs to commit 0000000000000000000000000000000000000000.
>
> [!NOTE]
> 💬 **Line 285**: Stale note test: created when function was private (fn split_content_lines). Content was modified to pub(crate), so hash mismatch safely forces placement onto the file header banner.
>

</details>

<details open>
<summary><b>crates/diffuse-core/src/wire.rs</b> <code>(42kB +19B: -0 +1)</code></summary>

```diff
@@ -693,8 +693,9 @@
 
 /// A hunk in the wire contract: change coordinates and its collapsed rows.
 #[derive(Clone, PartialEq, Eq, Debug, Serialize, Deserialize)]
 #[serde(rename_all = "camelCase")]
+#[derive(Default)]
 pub struct OutputHunk {
     pub old_start: u32,
     pub old_count: u32,
     pub new_start: u32,
```

*✅ 1 resolved note omitted (use --resolved or --all to show)*

</details>

<details open>
<summary><b>crates/diffuse-tui/tests/app_integration.rs</b> <code>(25kB +72B: -3 +5)</code></summary>

```diff
@@ -30,18 +30,20 @@
 +    // new comment — em dash updated
 +    let y = 2;
  }
 "#;
+    let prefix: String = (1..1025).map(|i| format!("line {i}\n")).collect();
     let new_content = [(
         "filesystem.rs".to_string(),
-        "fn test() {\n    let x = 1;\n    // new comment — em dash updated\n    let y = 2;\n}\n"
-            .to_string(),
+        format!(
+            "{prefix}    let x = 1;\n    // new comment — em dash updated\n    let y = 2;\n}}\n"
+        ),
     )]
     .into_iter()
     .collect();
     let old_content = [(
         "filesystem.rs".to_string(),
-        "fn test() {\n    let x = 1;\n    // old comment — em dash\n}\n".to_string(),
+        format!("{prefix}    let x = 1;\n    // old comment — em dash\n}}\n"),
     )]
     .into_iter()
     .collect();
     run_pipeline_full(
```

</details>

<details open>
<summary><b>crates/diffuse/src/notes_cli.rs</b> <code>(24kB −51B: -4 +3)</code></summary>

```diff
@@ -9,9 +9,9 @@
 
 use diffuse::{
     git::is_inside_work_tree,
     notes::{
-        find_note_in_db, generate_note_id, hash_line_content, now_millis, reply_to_note_text,
+        LineHash, find_note_in_db, generate_note_id, now_millis, reply_to_note_text,
         synthesize_source_lines, update_note_in_db,
     },
     prelude::*,
 };

@@ -385,13 +385,12 @@
                 };
                 synthesize_source_lines(repo_root, &file_path, side_val, start_line, end_line)
             };
 
-            // 6. Calculate line hash from the last line of the source range (anchoring
-            //    point)
+            // 6. Calculate compound line hash across all lines of the source range
             let line_hash_val = source_lines_val
                 .as_ref()
-                .and_then(|s| s.lines().last().map(hash_line_content));
+                .map(|s| LineHash::from_lines(s.lines()));
 
             // 7. Generate note ID
             let note_id = generate_note_id();
 
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/notes/tests.rs</b> <code>(34kB +4.2kB: -0 +126)</code></summary>

```diff
@@ -598,8 +598,124 @@
         line_hash: None,
         ..Default::default()
     };
     assert!(note_anchors_cleanly(&legacy_note, "any changed content"));
+
+    // Note with source_lines (no line_hash) -> matches source lines
+    let note_with_source = ReviewNote {
+        id: "n3".into(),
+        file: "src/lib.rs".into(),
+        side: Side::New,
+        start: 10,
+        end: 10,
+        text: "source note".into(),
+        line_hash: None,
+        source_lines: Some("fn foo() {}".into()),
+        ..Default::default()
+    };
+    assert!(note_anchors_cleanly(&note_with_source, "fn foo() {}"));
+    assert!(!note_anchors_cleanly(&note_with_source, "fn bar() {}"));
+}
+
+#[test]
+fn test_compound_line_hash_and_note_anchors_in_file() {
+    use crate::notes::note_anchors_in_file;
+
+    // 1. Single-line equivalence
+    let single = LineHash::from_lines(["fn foo() {}"]);
+    assert_eq!(single, LineHash::from_content("fn foo() {}"));
+
+    // 2. Multi-line compound hash
+    let multi1 = LineHash::from_lines(["fn foo() {", "    let x = 42;", "}"]);
+    let multi2 = LineHash::from_lines(["  fn foo() {\n", "let x = 42;", "  }\t"]);
+    assert_eq!(multi1, multi2);
+
+    let multi_diff = LineHash::from_lines(["fn foo() {", "    let x = 43;", "}"]);
+    assert_ne!(multi1, multi_diff);
+
+    // 3. note_anchors_in_file with multi-line note
+    let file_lines = vec![
+        "// header".to_string(),
+        "fn foo() {".to_string(),
+        "    let x = 42;".to_string(),
+        "}".to_string(),
+        "// footer".to_string(),
+    ];
+
+    let note_multi = ReviewNote {
+        id: "n_multi".into(),
+        file: "foo.rs".into(),
+        side: Side::New,
+        start: 2,
+        end: 4,
+        text: "check function".into(),
+        line_hash: Some(multi1),
+        ..Default::default()
+    };
+
+    assert!(note_anchors_in_file(&note_multi, &file_lines));
+
+    // Modified one line in the middle -> must fail to anchor
+    let file_lines_modified = vec![
+        "// header".to_string(),
+        "fn foo() {".to_string(),
+        "    let x = 43;".to_string(),
+        "}".to_string(),
+        "// footer".to_string(),
+    ];
+    assert!(!note_anchors_in_file(&note_multi, &file_lines_modified));
+
+    // Out of bounds -> must fail to anchor
+    let short_file = vec!["// header".to_string(), "fn foo() {".to_string()];
+    assert!(!note_anchors_in_file(&note_multi, &short_file));
+
+    // Note without hash or source_lines cannot reanchor
+    let legacy_in_bounds = ReviewNote {
+        id: "n_leg".into(),
+        file: "foo.rs".into(),
+        side: Side::New,
+        start: 2,
+        end: 4,
+        text: "legacy note".into(),
+        line_hash: None,
+        ..Default::default()
+    };
+    assert!(!note_anchors_in_file(&legacy_in_bounds, &file_lines));
+    assert!(!note_anchors_in_file(&legacy_in_bounds, &short_file));
+
+    // Note with source_lines (no line_hash) -> succeeds when matching, fails when
+    // modified
+    let note_source = ReviewNote {
+        id: "n_src".into(),
+        file: "foo.rs".into(),
+        side: Side::New,
+        start: 2,
+        end: 4,
+        text: "source lines note".into(),
+        line_hash: None,
+        source_lines: Some("fn foo() {\n    let x = 42;\n}".into()),
+        ..Default::default()
+    };
+    assert!(note_anchors_in_file(&note_source, &file_lines));
+    assert!(!note_anchors_in_file(&note_source, &file_lines_modified));
+
+    // 4. Uniqueness check across the file:
+    // If the selected chunk appears more than once anywhere in the file,
+    // reanchoring fails.
+    let file_with_duplicate = vec![
+        "// header".to_string(),
+        "fn foo() {".to_string(),
+        "    let x = 42;".to_string(),
+        "}".to_string(),
+        "// duplicate below".to_string(),
+        "fn foo() {".to_string(),
+        "    let x = 42;".to_string(),
+        "}".to_string(),
+    ];
+    assert!(
+        !note_anchors_in_file(&note_multi, &file_with_duplicate),
+        "chunk is not unique across the file, must fail to anchor"
+    );
 }
 
 #[test]
 fn test_note_serialization_with_line_hash() {

@@ -679,8 +795,18 @@
 
     // 4. Missing file returns empty vec
     let missing = query_notes_for_file(&db, None, "src/nonexistent.rs");
     assert!(missing.is_empty());
+
+    // 5. Querying scoped commit does not leak notes from other commits
+    let mut db_multi = NotesDB::new();
+    add_note(&mut db_multi, "myrepo@commit123", note1.clone());
+    add_note(&mut db_multi, "myrepo@commit456", note2.clone());
+    let leaked = query_notes_for_file(&db_multi, Some("myrepo@commit123"), "src/other.rs");
+    assert!(
+        leaked.is_empty(),
+        "Notes from commit456 must not leak when querying commit123"
+    );
 }
 
 #[test]
 fn test_note_files_for_repo() {
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/pipeline/tests.rs</b> <code>(70kB +2.7kB: -11 +87)</code></summary>

```diff
@@ -1716,9 +1716,9 @@
 }
 
 #[test]
 fn test_isolated_note_hunk_synthesis() {
-    use crate::notes::{ReviewNote, Side, add_note};
+    use crate::notes::{LineHash, ReviewNote, Side, add_note};
 
     let mut lines = Vec::new();
     for i in 1..=100 {
         lines.push(format!("line {i}"));

@@ -1746,9 +1746,9 @@
         start: 80,
         end: 80,
         text: "isolated review note".into(),
         created_at: 1000,
-        line_hash: None,
+        line_hash: Some(LineHash::from_content("line 80")),
         ..Default::default()
     };
     add_note(&mut db, "repo", note);
 

@@ -1777,9 +1777,9 @@
 }
 
 #[test]
 fn test_boundary_adjacent_note_merging() {
-    use crate::notes::{ReviewNote, Side, add_note};
+    use crate::notes::{LineHash, ReviewNote, Side, add_note};
 
     let mut lines = Vec::new();
     for i in 1..=100 {
         lines.push(format!("line {i}"));

@@ -1809,9 +1809,9 @@
         start: 20,
         end: 20,
         text: "boundary adjacent note".into(),
         created_at: 1000,
-        line_hash: None,
+        line_hash: Some(LineHash::from_content("line 20")),
         ..Default::default()
     };
     add_note(&mut db, "repo", note);
 

@@ -1843,9 +1843,9 @@
 }
 
 #[test]
 fn test_multi_note_clustering_in_gap() {
-    use crate::notes::{ReviewNote, Side, add_note};
+    use crate::notes::{LineHash, ReviewNote, Side, add_note};
 
     let mut lines = Vec::new();
     for i in 1..=100 {
         lines.push(format!("line {i}"));

@@ -1875,9 +1875,9 @@
         start: 60,
         end: 60,
         text: "cluster 1".into(),
         created_at: 1000,
-        line_hash: None,
+        line_hash: Some(LineHash::from_content("line 60")),
         ..Default::default()
     };
     let note2 = ReviewNote {
         id: "note-cluster-2".into(),

@@ -1886,9 +1886,9 @@
         start: 65,
         end: 65,
         text: "cluster 2".into(),
         created_at: 1001,
-        line_hash: None,
+        line_hash: Some(LineHash::from_content("line 65")),
         ..Default::default()
     };
     add_note(&mut db, "repo", note1);
     add_note(&mut db, "repo", note2);

@@ -1919,9 +1919,9 @@
 }
 
 #[test]
 fn test_missing_snapshot_content_fallback() {
-    use crate::notes::{ReviewNote, Side, add_note};
+    use crate::notes::{LineHash, ReviewNote, Side, add_note};
 
     let diff = "\
 diff --git a/test.rs b/test.rs
 --- a/test.rs

@@ -1940,9 +1940,9 @@
         start: 80,
         end: 80,
         text: "note without snapshot".into(),
         created_at: 1000,
-        line_hash: None,
+        line_hash: Some(LineHash::from_content("line 80")),
         ..Default::default()
     };
     add_note(&mut db, "repo", note);
 

@@ -1961,9 +1961,9 @@
 }
 
 #[test]
 fn test_note_on_old_side_gap_line_mapping() {
-    use crate::notes::{ReviewNote, Side, add_note};
+    use crate::notes::{LineHash, ReviewNote, Side, add_note};
 
     // Old file: 100 lines
     let mut old_lines = Vec::new();
     for i in 1..=100 {

@@ -2011,9 +2011,9 @@
         start: 50,
         end: 50,
         text: "old side note".into(),
         created_at: 1000,
-        line_hash: None,
+        line_hash: Some(LineHash::from_content("old line 50")),
         ..Default::default()
     };
     add_note(&mut db, "repo", note);
 

@@ -2050,4 +2050,80 @@
         "Context row for old line 50 must exist"
     );
     assert_eq!(matching_row.unwrap().new_line, Some(53));
 }
+
+#[test]
+fn test_synthetic_note_hunk_anchoring() {
+    let diff = "diff --git a/test.rs b/test.rs\n--- a/test.rs\n+++ b/test.rs\n@@ -1,3 +1,3 @@\n ctx1\n-old\n+new\n ctx2\n";
+    let new_content: String = (1..=100).map(|i| format!("line {i}\n")).collect();
+    let old_content: String = (1..=100).map(|i| format!("line {i}\n")).collect();
+
+    let mut new_map = HashMap::new();
+    new_map.insert("test.rs".to_string(), new_content);
+    let mut old_map = HashMap::new();
+    old_map.insert("test.rs".to_string(), old_content);
+
+    // Note 1: multi-line note (lines 50..=52) that matches cleanly and is unique.
+    let hash = crate::notes::LineHash::from_lines(["line 50", "line 51", "line 52"]);
+    let note_matching = ReviewNote {
+        id: "note-unique".into(),
+        file: "test.rs".into(),
+        side: Side::New,
+        start: 50,
+        end: 52,
+        text: "clean match".into(),
+        line_hash: Some(hash),
+        ..Default::default()
+    };
+
+    let mut db = HashMap::new();
+    crate::notes::add_note(&mut db, "repo", note_matching);
+
+    let opts = PipelineOptions::default()
+        .with_notes(Some(db), Some("repo".to_string()))
+        .with_visual_context(4);
+
+    let output = PipelineInput::new(diff)
+        .with_new_content(new_map.clone())
+        .with_old_content(old_map.clone())
+        .with_options(opts)
+        .run();
+
+    assert_eq!(output.files.len(), 1);
+    let f = &output.files[0];
+    assert_eq!(
+        f.hunks.len(),
+        2,
+        "Hunk must be synthesized for cleanly anchored note"
+    );
+
+    // Note 2: line_hash does NOT match -> no hunk synthesized!
+    let wrong_hash = crate::notes::LineHash::from_lines(["changed 50", "changed 51", "changed 52"]);
+    let note_mismatched = ReviewNote {
+        id: "note-mismatched".into(),
+        file: "test.rs".into(),
+        side: Side::New,
+        start: 50,
+        end: 52,
+        text: "mismatch".into(),
+        line_hash: Some(wrong_hash),
+        ..Default::default()
+    };
+    let mut db2 = HashMap::new();
+    crate::notes::add_note(&mut db2, "repo", note_mismatched);
+    let opts2 = PipelineOptions::default()
+        .with_notes(Some(db2), Some("repo".to_string()))
+        .with_visual_context(4);
+
+    let output2 = PipelineInput::new(diff)
+        .with_new_content(new_map)
+        .with_old_content(old_map)
+        .with_options(opts2)
+        .run();
+
+    assert_eq!(
+        output2.files[0].hunks.len(),
+        1,
+        "Mismatched note must not synthesize a hunk"
+    );
+}
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/notes.rs</b> <code>(27kB −1.9kB: -93 +52)</code></summary>

```diff
@@ -4,9 +4,9 @@
 
 use crate::{render::ColorExt, types::FlatRowKind};
 
 use crate::core::notes::{
-    ReviewNote, Side, add_note, hash_line_content, note_anchors_cleanly, note_runs, notes_for_file,
+    LineHash, ReviewNote, Side, add_note, note_anchors_in_file, note_runs, notes_for_file,
     now_millis, remove_note_by_id, remove_notes, save_notes, update_note_text,
 };
 
 use super::AppState;

@@ -154,30 +154,15 @@
                 }
             }
             return;
         }
-        let (file, start, end, is_new, line_content, source_lines) =
+        let (file, start, end, is_new, selected_lines, source_lines) =
             if let Some(sel) = self.compute_selection() {
                 let file = self
                     .output
                     .files
                     .get(sel.file_idx)
                     .expect("selection file_idx out of bounds in output.files");
-                let pos = if sel.side_is_new {
-                    self.flat_pos_of_coord(sel.file_idx, Some(sel.end), None)
-                } else {
-                    self.flat_pos_of_coord(sel.file_idx, None, Some(sel.end))
-                };
-                let content = pos
-                    .and_then(|p| self.flat.get(p))
-                    .and_then(|fr| self.row_of(fr))
-                    .map(|r| {
-                        if sel.side_is_new {
-                            r.new_text()
-                        } else {
-                            r.old_text()
-                        }
-                    });
                 let mut selected_lines = Vec::new();
                 for fr in &self.flat {
                     if fr.file_idx != sel.file_idx {
                         continue;

@@ -200,19 +185,15 @@
                             selected_lines.push(text);
                         }
                     }
                 }
-                let source = if selected_lines.is_empty() {
-                    content.clone()
-                } else {
-                    Some(selected_lines.join("\n"))
-                };
+                let source = (!selected_lines.is_empty()).then(|| selected_lines.join("\n"));
                 (
                     file.path.clone(),
                     sel.start,
                     sel.end,
                     sel.side_is_new,
-                    content,
+                    selected_lines,
                     source,
                 )
             } else {
                 let Some(file) = self.current_file() else {

@@ -233,15 +214,21 @@
                     file.path.clone(),
                     c,
                     c,
                     is_new,
-                    Some(text.clone()),
+                    vec![text.clone()],
                     Some(text),
                 )
             };
         self.note_id_counter += 1;
         let created_at = now_millis();
-        let line_hash = line_content.as_deref().map(hash_line_content);
+        let line_hash = if !selected_lines.is_empty() {
+            Some(LineHash::from_lines(
+                selected_lines.iter().map(|s| s.as_str()),
+            ))
+        } else {
+            None
+        };
         let note_file = file.clone();
         let note = ReviewNote {
             id: format!(
                 "{:x}-{:x}-{:x}",

@@ -491,13 +478,49 @@
             self.sync_file_notes(fi);
         }
     }
 
+    /// Determine which flat row a note anchors to.
+    ///
+    /// If the note anchors cleanly against the file's content lines, returns
+    /// the row index corresponding to `note.end`. Otherwise, falls back to
+    /// the file header banner row.
+    pub fn note_target_row(&self, file_idx: usize, note: &ReviewNote) -> usize {
+        let banner_idx = self.first_row_of_file(file_idx);
+        let Some(f) = self.output.files.get(file_idx) else {
+            return banner_idx;
+        };
+        let content_lines = match note.side {
+            Side::New => &f.new_content,
+            Side::Old => &f.old_content,
+        };
+        if !note_anchors_in_file(note, content_lines) {
+            return banner_idx;
+        }
+        let target_coord = note.start.max(note.end);
+        for (i, item) in self.flat.iter().enumerate() {
+            if item.file_idx != file_idx {
+                continue;
+            }
+            let Some(r) = self.row_of(item) else {
+                continue;
+            };
+            let coord = match note.side {
+                Side::New => r.new_line,
+                Side::Old => r.old_line,
+            };
+            if coord == Some(target_coord) {
+                return i;
+            }
+        }
+        banner_idx
+    }
+
     /// Map of flat-row index → pre-rendered note callout lines (`💬
     /// <markdown>`). Notes that have a line hash and anchor cleanly to
     /// their target line display inline on the last row in their coordinate
-    /// range. Notes that do not anchor cleanly, or do not have a line hash,
-    /// display attached to the file banner.
+    /// range. Notes that do not anchor cleanly display attached to the file
+    /// banner.
     pub(crate) fn note_callouts(&self, content_width: usize) -> HashMap<usize, Vec<String>> {
         let mut out: HashMap<usize, Vec<String>> = HashMap::new();
         let gutter_fg = crate::render::Color::Rgb(220, 220, 20).fg_code();
         let glyph_fg = crate::render::Color::Fixed(255).fg_code();

@@ -506,45 +529,13 @@
         const STRIPE_LEFT: &str = "\u{258C}";
         const BAND_BLOCK: &str = "\u{2588}";
         let text_cols = content_width.saturating_sub(8).max(1);
         for (file_idx, f) in self.output.files.iter().enumerate() {
-            let banner_idx = self.first_row_of_file(file_idx);
             for n in notes_for_file(&self.notes, &self.notes_key, &f.path) {
                 if !self.show_resolved_notes && n.status.is_resolved() {
                     continue;
                 }
-                let mut at: Option<usize> = None;
-                let mut anchor_line_content: Option<String> = None;
-                for (i, item) in self.flat.iter().enumerate() {
-                    if item.file_idx != file_idx {
-                        continue;
-                    }
-                    let Some(r) = self.row_of(item) else {
-                        continue;
-                    };
-                    let (line_num, text) = match n.side {
-                        Side::New => (r.new_line, r.new_text()),
-                        Side::Old => (r.old_line, r.old_text()),
-                    };
-                    if let Some(c) = line_num {
-                        if c == n.end {
-                            anchor_line_content = Some(text);
-                        }
-                        if c >= n.start && c <= n.end {
-                            at = Some(i);
-                        }
-                    }
-                }
-
-                let target_row = if n.line_hash.is_some()
-                    && let Some(ref content) = anchor_line_content
-                    && note_anchors_cleanly(n, content)
-                    && let Some(inline_idx) = at
-                {
-                    inline_idx
-                } else {
-                    banner_idx
-                };
+                let target_row = self.note_target_row(file_idx, n);
 
                 let (stripe_color, glyph) = match n.status {
                     diffuse_core::notes::NoteStatus::Open => {
                         (crate::render::Color::Rgb(250, 75, 40), "💬")

@@ -619,45 +610,13 @@
     ) -> Vec<(&ReviewNote, usize)> {
         let text_cols = content_width.saturating_sub(8).max(1);
         let mut results = Vec::new();
         for (file_idx, f) in self.output.files.iter().enumerate() {
-            let banner_idx = self.first_row_of_file(file_idx);
             for n in notes_for_file(&self.notes, &self.notes_key, &f.path) {
                 if !self.show_resolved_notes && n.status.is_resolved() {
                     continue;
                 }
-                let mut at: Option<usize> = None;
-                let mut anchor_line_content: Option<String> = None;
-                for (i, item) in self.flat.iter().enumerate() {
-                    if item.file_idx != file_idx {
-                        continue;
-                    }
-                    let Some(r) = self.row_of(item) else {
-                        continue;
-                    };
-                    let (line_num, text) = match n.side {
-                        Side::New => (r.new_line, r.new_text()),
-                        Side::Old => (r.old_line, r.old_text()),
-                    };
-                    if let Some(c) = line_num {
-                        if c == n.end {
-                            anchor_line_content = Some(text);
-                        }
-                        if c >= n.start && c <= n.end {
-                            at = Some(i);
-                        }
-                    }
-                }
-
-                let target_row = if n.line_hash.is_some()
-                    && let Some(ref content) = anchor_line_content
-                    && note_anchors_cleanly(n, content)
-                    && let Some(inline_idx) = at
-                {
-                    inline_idx
-                } else {
-                    banner_idx
-                };
+                let target_row = self.note_target_row(file_idx, n);
 
                 if target_row == row_idx {
                     let full_text = if self.show_source_lines
                         && let Some(ref src) = n.source_lines
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/render.rs</b> <code>(46kB −39B: -6 +2)</code></summary>

```diff
@@ -889,13 +889,8 @@
             }
             if vis_i >= content_end_vis {
                 break;
             }
-            if sticky.is_some_and(|s| s.banner_row == idx) {
-                vis_i += count;
-                continue;
-            }
-
             let in_band = band[idx];
             let in_hunk_extent = !in_band && hunk_extent[idx];
 
             let div_segs = if let Some(&(div_fi, div_hi)) = div_at.get(&idx) {

@@ -935,10 +930,11 @@
                     let file_obj = &self.output.files[item.file_idx];
                     let is_collapsed = self.collapsed_files.contains(&item.file_idx);
                     let seg_count = seg_counts[idx];
                     let common_prefix = self.output.common_directory_prefix();
+                    let is_sticky = sticky.is_some_and(|s| s.banner_row == idx);
                     for s_idx in 0..seg_count {
-                        if vis_i >= content_start_vis && vis_i < content_end_vis {
+                        if !is_sticky && vis_i >= content_start_vis && vis_i < content_end_vis {
                             let is_selected = idx == self.row_idx && self.vis_line == s_idx;
                             let is_current = item.file_idx == self.current_file_idx();
                             let text_cols = content_width.max(1);
                             let seg_start = s_idx * text_cols;
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/tests.rs</b> <code>(150kB +72B: -3 +5)</code></summary>

```diff
@@ -32,18 +32,20 @@
 +    // new comment — em dash updated
 +    let y = 2;
  }
 "#;
+    let prefix: String = (1..1025).map(|i| format!("line {i}\n")).collect();
     let new_content = [(
         "filesystem.rs".to_string(),
-        "fn test() {\n    let x = 1;\n    // new comment — em dash updated\n    let y = 2;\n}\n"
-            .to_string(),
+        format!(
+            "{prefix}    let x = 1;\n    // new comment — em dash updated\n    let y = 2;\n}}\n"
+        ),
     )]
     .into_iter()
     .collect();
     let old_content = [(
         "filesystem.rs".to_string(),
-        "fn test() {\n    let x = 1;\n    // old comment — em dash\n}\n".to_string(),
+        format!("{prefix}    let x = 1;\n    // old comment — em dash\n}}\n"),
     )]
     .into_iter()
     .collect();
     run_pipeline_full(
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/diff_grid.rs</b> <code>(19kB +99B: -8 +12)</code></summary>

```diff
@@ -59,10 +59,10 @@
         None
     }
 }
 
 /// Char column of the collapse/expand triangle in [`file_header_text`].
 pub const FILE_HEADER_INDICATOR_COL: usize = 5;
 
 /// Indicator prefix (with file position badge) and collapse tag of a file
 /// header banner row: `════ ▼ F3/17 · ` or `════ F3/17 · ` for binaries.
 fn file_header_indicator(file: &OutputFile, badge: Badge, is_collapsed: bool) -> (String, String) {

@@ -340,15 +340,19 @@
 
     let counts = hunk.counts();
     let (dels, adds, mods, movs) = (counts.dels, counts.adds, counts.mods, counts.movs);
     let total = dels + adds + mods + movs;
-    let unit = if total == 1 { "line" } else { "lines" };
-    let summary = format!("{} {unit}", total);
-    let counts_str = format_counts_plain(&counts);
-    let summary = if counts_str.is_empty() {
-        summary
+    let summary_part = if total > 0 {
+        let unit = if total == 1 { "line" } else { "lines" };
+        let s = format!("{total} {unit}");
+        let counts_str = format_counts_plain(&counts);
+        if counts_str.is_empty() {
+            format!(" · {s}")
+        } else {
+            format!(" · {s}: {counts_str}")
+        }
     } else {
-        format!("{summary}: {counts_str}")
+        String::new()
     };
 
     let gap_part = if hidden_gap > 0 {
         let gap_unit = if hidden_gap == 1 { "line" } else { "lines" };

@@ -360,9 +364,9 @@
         format!(" · {hidden_gap} more {gap_unit}: {arrows}")
     } else {
         String::new()
     };
-    format!("──── {} · {summary}{gap_part} ────", badge.hunk_text())
+    format!("──── {}{summary_part}{gap_part} ────", badge.hunk_text())
 }
 
 /// Visual segment count for a divider text: ceiling division, except a
 /// trailing segment holding only bar dashes (no salient content) never
```

> [!NOTE]
> 💬 **Lines 344-355**: Multi-line selection covering summary_part: verifies that zero totals produce an empty string so the count badge is omitted cleanly.
>
> [!NOTE]
> 💬 **Lines 63-64**: Synthetic hunk test: isolated context hunk synthesized in an otherwise unmodified region of a modified file. Exercises zero-count hunk divider without count badge.
>
> [!NOTE]
> 🔄 **Lines 344-351**: Old implementation formatted unit and count directly here; replaced by summary_part logic.
>

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/navigation/tests.rs</b> <code>(44kB +72B: -3 +5)</code></summary>

```diff
@@ -19,18 +19,20 @@
 +    // new comment — em dash updated
 +    let y = 2;
  }
 "#;
+    let prefix: String = (1..1025).map(|i| format!("line {i}\n")).collect();
     let new_content = [(
         "filesystem.rs".to_string(),
-        "fn test() {\n    let x = 1;\n    // new comment — em dash updated\n    let y = 2;\n}\n"
-            .to_string(),
+        format!(
+            "{prefix}    let x = 1;\n    // new comment — em dash updated\n    let y = 2;\n}}\n"
+        ),
     )]
     .into_iter()
     .collect();
     let old_content = [(
         "filesystem.rs".to_string(),
-        "fn test() {\n    let x = 1;\n    // old comment — em dash\n}\n".to_string(),
+        format!("{prefix}    let x = 1;\n    // old comment — em dash\n}}\n"),
     )]
     .into_iter()
     .collect();
     run_pipeline_full(
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/notes/tests.rs</b> <code>(46kB +6kB: -9 +195)</code></summary>

```diff
@@ -1,4 +1,6 @@
+use std::collections::HashMap;
+
 use crate::{
     app::{AppState, temp_notes_path},
     core::{
         PipelineOptions,

@@ -23,18 +25,20 @@
 +    // new comment — em dash updated
 +    let y = 2;
  }
 "#;
+    let prefix: String = (1..1025).map(|i| format!("line {i}\n")).collect();
     let new_content = [(
         "filesystem.rs".to_string(),
-        "fn test() {\n    let x = 1;\n    // new comment — em dash updated\n    let y = 2;\n}\n"
-            .to_string(),
+        format!(
+            "{prefix}    let x = 1;\n    // new comment — em dash updated\n    let y = 2;\n}}\n"
+        ),
     )]
     .into_iter()
     .collect();
     let old_content = [(
         "filesystem.rs".to_string(),
-        "fn test() {\n    let x = 1;\n    // old comment — em dash\n}\n".to_string(),
+        format!("{prefix}    let x = 1;\n    // old comment — em dash\n}}\n"),
     )]
     .into_iter()
     .collect();
     run_pipeline_full(

@@ -303,19 +307,23 @@
     );
     let file = state.current_file().unwrap().path.clone();
     let banner_idx = state.first_row_of_file(state.current_file_idx());
 
-    // Multi-line range 1025..=1027: last line is 1027 ("    let y = 2;")
-    let last_line_hash = hash_line_content("    let y = 2;");
+    // Multi-line range 1025..=1027: compound hash across all selected lines
+    let compound_hash = LineHash::from_lines([
+        "    let x = 1;",
+        "    // new comment — em dash updated",
+        "    let y = 2;",
+    ]);
     let valid_multiline = ReviewNote {
         id: "multi-valid".into(),
         file: file.clone(),
         side: Side::New,
         start: 1025,
         end: 1027,
         text: "multiline note".into(),
         created_at: 100,
-        line_hash: Some(last_line_hash),
+        line_hash: Some(compound_hash),
         ..Default::default()
     };
     add_note(&mut state.notes, &state.notes_key, valid_multiline);
     let callouts = state.note_callouts(80);

@@ -328,10 +336,10 @@
         !callouts.contains_key(&banner_idx),
         "multiline note anchored to last line must anchor inline, not on file banner"
     );
 
-    // If line_hash was for first line ("    let x = 1;"), it should NOT match when
-    // anchoring against last line
+    // If line_hash was for first line only ("    let x = 1;"), it should NOT match
+    // when compound-anchoring across the 3-line range
     state.notes.clear();
     let first_line_hash = hash_line_content("    let x = 1;");
     let mismatch_multiline = ReviewNote {
         id: "multi-mismatch".into(),

@@ -347,9 +355,9 @@
     add_note(&mut state.notes, &state.notes_key, mismatch_multiline);
     let callouts_mismatch = state.note_callouts(80);
     assert!(
         callouts_mismatch.contains_key(&banner_idx),
-        "note with first-line hash must fail anchor against last line and be placed on file banner"
+        "note with single-line hash must fail compound anchor across 3 lines and be placed on file banner"
     );
 }
 
 #[test]

@@ -1265,4 +1273,182 @@
         KeyEvent::new(KeyCode::Char('S'), KeyModifiers::SHIFT),
     );
     assert!(state.show_source_lines);
 }
+
+#[test]
+fn test_sticky_banner_note_scrolls_line_by_line_beneath_sticky_header() {
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
+    let banner_idx = state.first_row_of_file(state.current_file_idx());
+    let file = state.output.files[state.current_file_idx()].path.clone();
+
+    // Add a multi-line note on the banner (unanchored)
+    let note = ReviewNote {
+        id: "banner-multi".into(),
+        file: file.clone(),
+        side: Side::New,
+        start: 9999, // out of range -> unanchored, on file banner
+        end: 9999,
+        text: "Ambiguity guard test: line content matches but chunk is not unique across the file. The uniqueness check prevents false re-anchoring and safely places the note onto the file header banner.".into(),
+        created_at: 100,
+        ..Default::default()
+    };
+    add_note(&mut state.notes, &state.notes_key, note);
+    state.bump_notes();
+
+    let callouts = state.note_callouts(80);
+    assert!(callouts.contains_key(&banner_idx));
+    let note_lines = callouts.get(&banner_idx).unwrap();
+    assert!(
+        note_lines.len() >= 3,
+        "must render into multiple callout lines: got {}",
+        note_lines.len()
+    );
+
+    // At scroll = 0, screen row 0 is the file banner.
+    // Screen row 1 is line 0 of the note ("Ambiguity guard test").
+    // Screen row 2 is line 1 of the note ("uniqueness check").
+    state.scroll = 0;
+    let (lines_0, _, _, _, _) = state.render_diff_viewport_lines(80, 10, 10);
+    assert!(lines_0[0].contains("════"), "row 0 must be file banner");
+    assert!(
+        lines_0[1].contains("Ambiguity guard test"),
+        "row 1 must be note line 0, got: {:?}",
+        lines_0[1]
+    );
+    assert!(
+        lines_0[2].contains("uniqueness check"),
+        "row 2 must be note line 1, got: {:?}",
+        lines_0[2]
+    );
+
+    // Now scroll down by 1 line (scroll = 1):
+    // Sticky banner activates on row 0.
+    // Note line 0 scrolls under the sticky banner.
+    // Screen row 1 must smoothly show note line 1 ("uniqueness check")!
+    state.scroll = 1;
+    let (lines_1, _, _, _, _) = state.render_diff_viewport_lines(80, 10, 10);
+    assert!(lines_1[0].contains("════"), "row 0 must be sticky banner");
+    assert!(
+        lines_1[1].contains("uniqueness check"),
+        "row 1 must smoothly show note line 1 beneath the sticky header, got: {:?}",
+        lines_1[1]
+    );
+
+    // Scroll down by 2 lines (scroll = 2):
+    // Screen row 1 must smoothly show note line 2 ("places the note")!
+    state.scroll = 2;
+    let (lines_2, _, _, _, _) = state.render_diff_viewport_lines(80, 10, 10);
+    assert!(lines_2[0].contains("════"), "row 0 must be sticky banner");
+    assert!(
+        lines_2[1].contains("places the note"),
+        "row 1 must smoothly show note line 2 beneath the sticky header, got: {:?}",
+        lines_2[1]
+    );
+}
+
+#[test]
+fn test_cross_hunk_selection_bridges_and_merges_hunks() {
+    let diff = "\
+diff --git a/test.rs b/test.rs
+--- a/test.rs
++++ b/test.rs
+@@ -10,3 +10,3 @@
+ line 10
+-line 11 old
++line 11 new
+ line 12
+@@ -30,3 +30,3 @@
+ line 30
+-line 31 old
++line 31 new
+ line 32
+";
+    let file_lines: Vec<String> = (1..=50)
+        .map(|i| {
+            if i == 11 {
+                "line 11 new".to_string()
+            } else if i == 31 {
+                "line 31 new".to_string()
+            } else {
+                format!("line {i}")
+            }
+        })
+        .collect();
+    let content = file_lines.join("\n") + "\n";
+    let mut new_map = HashMap::new();
+    new_map.insert("test.rs".to_string(), content.clone());
+
+    // Without notes, pipeline produces 2 hunks: @@ -10,3 @@ and @@ -30,3 @@
+    let base_out = run_pipeline_full(
+        diff,
+        Some(new_map.clone()),
+        None,
+        PipelineOptions::default(),
+    );
+    assert_eq!(
+        base_out.files[0].hunks.len(),
+        2,
+        "must initially have 2 hunks"
+    );
+
+    // Add note spanning lines 11 to 31 (spans both hunks and the gap between them!)
+    let sel_lines: Vec<&str> = file_lines[10..=30].iter().map(|s| s.as_str()).collect();
+    let hash = LineHash::from_lines(sel_lines);
+    let note = ReviewNote {
+        id: "cross-hunk".into(),
+        file: "test.rs".into(),
+        side: Side::New,
+        start: 11,
+        end: 31,
+        text: "Spans across hunk 1 and hunk 2".into(),
+        line_hash: Some(hash),
+        ..Default::default()
+    };
+
+    let mut db = HashMap::new();
+    add_note(&mut db, "test_repo", note);
+
+    let opts = PipelineOptions::default()
+        .with_notes(Some(db.clone()), Some("test_repo".to_string()))
+        .with_visual_context(4);
+
+    let out = run_pipeline_full(diff, Some(new_map), None, opts);
+    // The synthetic context bridges the gap, causing merge_adjacent_hunks to merge
+    // them into 1!
+    assert_eq!(
+        out.files[0].hunks.len(),
+        1,
+        "bridged hunks must merge into a single hunk"
+    );
+
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
+    state.notes = db;
+
+    // The note must anchor inline to line 31, not on the file banner!
+    let banner_idx = state.first_row_of_file(0);
+    let callouts = state.note_callouts(80);
+    assert!(
+        !callouts.contains_key(&banner_idx),
+        "must not be on file banner"
+    );
+
+    let target_row = state.note_target_row(0, &state.notes["test_repo"]["test.rs"][0]);
+    assert_ne!(
+        target_row, banner_idx,
+        "target row must be inside the merged hunk"
+    );
+    assert!(
+        callouts.contains_key(&target_row),
+        "callout must be placed at target row"
+    );
+}
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/diff_grid/tests.rs</b> <code>(28kB +0.9kB: -1 +33)</code></summary>

```diff
@@ -335,9 +335,10 @@
         false,
         80,
         &DiffuseTheme::DEFAULT,
     );
-    assert!(contiguous.contains("H2/2 · 0 lines ────"));
+    assert!(contiguous.contains("H2/2 ────"));
+    assert!(!contiguous.contains("0 lines"));
     assert!(!contiguous.contains("hidden"));
 
     // With content: 2 ctx, 1 del, 4 adds, 1 mod → 6 modified lines (2 context
     // lines excluded)

@@ -371,8 +372,39 @@
         &DiffuseTheme::DEFAULT,
     );
     assert!(expanded.contains("H2/2 · 6 lines: −1 +4 ~1 · 8 more lines: ⬍ · ▲ · ▼ ────"));
 
+    // Zero-change hunk (e.g. synthetic note hunk) -> count badge is omitted
+    let zero_hunk = OutputHunk {
+        old_start: 10,
+        old_count: 5,
+        new_start: 10,
+        new_count: 5,
+        rows: vec![mk(RowKind::Ctx)],
+    };
+    let zero_div = render_hunk_divider(
+        Badge { idx: 0, total: 1 },
+        &zero_hunk,
+        0,
+        false,
+        80,
+        &DiffuseTheme::DEFAULT,
+    );
+    assert!(zero_div.contains("H1/1 ────"));
+    assert!(!zero_div.contains("0 lines"));
+
+    // Zero-change hunk with hidden gap -> shows gap without count badge
+    let zero_gap_div = render_hunk_divider(
+        Badge { idx: 0, total: 1 },
+        &zero_hunk,
+        30,
+        false,
+        80,
+        &DiffuseTheme::DEFAULT,
+    );
+    assert!(zero_gap_div.contains("H1/1 · 30 more lines: ▼ ────"));
+    assert!(!zero_gap_div.contains("0 lines"));
+
     // With movs (both source and target count towards modified lines)
     h.rows.push(mk(RowKind::Mov));
     let with_movs = render_hunk_divider(
         Badge { idx: 1, total: 2 },
```

</details>
