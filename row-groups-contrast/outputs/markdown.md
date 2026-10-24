### Diff Summary

**29 files changed**: **-118** deletions, **+694** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `crates/diffuse-core/src/cluster/render.rs` | `15kB` | -0 | +1 |
| `crates/diffuse-core/src/collapse.rs` | `27kB ➞ 28kB` | -12 | +31 |
| `crates/diffuse-core/src/collapse/tests.rs` | `61kB ➞ 62kB` | -0 | +46 |
| `crates/diffuse-core/src/lcs/tests.rs` | `30kB` | -0 | +21 |
| `crates/diffuse-core/src/lib.rs` | `0.9kB` | -0 | +1 |
| `crates/diffuse-core/src/parse.rs` | `25kB ➞ 27kB` | -24 | +86 |
| `crates/diffuse-core/src/pipeline.rs` | `45kB` | -0 | +2 |
| `crates/diffuse-core/src/token.rs` | `21kB ➞ 23kB` | -0 | +60 |
| `crates/diffuse-core/src/wire.rs` | `31kB` | -11 | +25 |
| `crates/diffuse-core/src/wire/jsonl/tests.rs` | `17kB ➞ 20kB` | -1 | +84 |
| `crates/diffuse-render/src/diff.rs` | `7kB` | -3 | +3 |
| `crates/diffuse-render/src/markdown/tests.rs` | `32kB ➞ 33kB` | -0 | +20 |
| `crates/diffuse-render/src/row.rs` | `24kB ➞ 26kB` | -56 | +104 |
| `crates/diffuse-render/src/row/tests.rs` | `17kB ➞ 19kB` | -4 | +104 |
| `crates/diffuse-render/src/theme/palette.rs` | `21kB` | -1 | +1 |
| `crates/diffuse-render/src/theme/tests.rs` | `18kB` | -0 | +2 |
| `crates/diffuse-tui/src/app/context.rs` | `28kB` | -0 | +5 |
| `crates/diffuse-tui/src/app/dispatch.rs` | `21kB` | -1 | +3 |
| `crates/diffuse-tui/src/app/flat/tests.rs` | `18kB` | -0 | +4 |
| `crates/diffuse-tui/src/app/navigation/tests.rs` | `37kB` | -0 | +1 |
| `crates/diffuse-tui/src/app/render.rs` | `41kB` | -1 | +2 |
| `crates/diffuse-tui/src/event.rs` | `13kB ➞ 14kB` | -2 | +16 |
| `crates/diffuse-tui/src/event/tests.rs` | `26kB ➞ 28kB` | -0 | +57 |
| `crates/diffuse-tui/src/view/diff_grid/tests.rs` | `27kB` | -0 | +2 |
| `crates/diffuse-tui/src/view/header/tests.rs` | `48kB ➞ 49kB` | -0 | +1 |
| `crates/diffuse-tui/src/view/modals.rs` | `32kB` | -2 | +2 |
| `crates/diffuse-tui/src/view/modals/tests.rs` | `24kB` | -0 | +1 |
| `crates/diffuse/src/main_tests.rs` | `4kB ➞ 4.3kB` | -0 | +6 |
| `crates/diffuse/tests/golden.rs` | `51kB` | -0 | +3 |

<details open>
<summary><b>crates/diffuse-core/src/cluster/render.rs</b> <code>(15kB: -0 +1)</code></summary>

```diff
@@ -355,8 +355,9 @@
         num,
         text: add_text.to_string(),
         del_text: Some(old_text.to_string()),
         spans: spans_out.clone(),
+        group: None,
         cached_runs: Vec::new(),
     };
     RenderedRow {
         row: Row::Add(add_line),
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/collapse.rs</b> <code>(27kB ➞ 28kB: -12 +31)</code></summary>

```diff
@@ -14,9 +14,9 @@
 
 use crate::{
     lcs::{tokenize_line, word_spans_and_runs_with_profile, word_spans_with_profile},
     merge::RunKind,
-    parse::{AddLine, DelLine, Hunk, Row, Spans},
+    parse::{AddLine, DelLine, Hunk, Row, RowGroup, Spans},
     shift::pass_shift_hunk,
     syntax::profile::LangProfile,
 };
 

@@ -35,8 +35,9 @@
     pub out: Vec<Row>,
     pub kept_dels: Vec<usize>,
     pub pure_adds: Vec<usize>,
     pub add_spans: FxHashMap<usize, (Spans, String)>,
+    pub add_groups: FxHashMap<usize, RowGroup>,
 }
 
 /// Per paired del row: donor text, first del number, word spans, and the
 /// profiled-tape merged runs handed from assemble to render.

@@ -129,8 +130,9 @@
         p2.out,
         &p3.meaningful_dels,
         &p3.kept_adds,
         &p2.add_spans,
+        &p2.add_groups,
         p3.reflow_ctx,
     );
     let t5 = std::time::Instant::now();
     T_COLLAPSE[4].fetch_add(

@@ -233,8 +235,9 @@
     let mut out: Vec<Row> = Vec::new();
     let mut kept_dels: Vec<usize> = Vec::new();
     let mut pure_adds: Vec<usize> = Vec::new();
     let mut add_spans: FxHashMap<usize, (Spans, String)> = FxHashMap::default();
+    let mut add_groups: FxHashMap<usize, RowGroup> = FxHashMap::default();
 
     let mut collapse_absorbed_dels: FxHashSet<usize> = FxHashSet::default();
     for dels in ctx.collapse_blocks.values() {
         for &d in dels {

@@ -398,10 +401,14 @@
             // struck content reflows into the continuation adds below
             // (where the donor distribution shows where it went).  The
             // source strike is what connects the two; suppressing it made
             // wrapped tails silently vanish from the diff.
+            let mut anchor_group = None;
             if !next_adds.is_empty() {
+                let anchor_num = add.new_line_num().unwrap().get();
+                anchor_group = Some(RowGroup::Anchor);
                 for &nxt_i in &next_adds {
+                    add_groups.insert(nxt_i, RowGroup::Aux { anchor: anchor_num });
                     let add_nxt = &h.rows[nxt_i];
                     let mut donor_spans =
                         word_spans_with_profile(&del_text, add_nxt.text(), profile);
                     let tok_count = tokenize_line(add_nxt.text())

@@ -482,13 +489,14 @@
                     }
                 }
             }
 
-            let mod_row = Row::Mod {
-                old_line: DelLine::new(first_old_num, del_text),
-                new_line: AddLine::with_spans(add.new_line_num().unwrap(), add.text(), spans)
-                    .with_cached_runs(runs),
-            };
+            let mut old_line = DelLine::new(first_old_num, del_text);
+            old_line.group = anchor_group;
+            let mut new_line = AddLine::with_spans(add.new_line_num().unwrap(), add.text(), spans)
+                .with_cached_runs(runs);
+            new_line.group = anchor_group;
+            let mod_row = Row::Mod { old_line, new_line };
             out.push(mod_row);
         } else if collapse_absorbed_dels.contains(&ri) {
             continue;
         } else {

@@ -500,8 +508,9 @@
         out,
         kept_dels,
         pure_adds,
         add_spans,
+        add_groups,
     }
 }
 
 /// Reflow filter product.

@@ -652,8 +661,9 @@
     out: Vec<Row>,
     meaningful_dels: &[usize],
     kept_adds: &[usize],
     add_spans: &FxHashMap<usize, (Spans, String)>,
+    add_groups: &FxHashMap<usize, RowGroup>,
     reflow_ctx: Vec<Row>,
 ) -> Vec<Row> {
     let mut anchor_of: FxHashMap<usize, usize> = FxHashMap::default();
     for &di in meaningful_dels {

@@ -700,29 +710,33 @@
     }
     for &ai in kept_adds {
         let a = match &h.rows[ai] {
             Row::Add(add_line) => {
-                if let Some((spans, del_text)) = add_spans.get(&ai) {
-                    Row::Add(AddLine::with_donor(
+                let mut line = if let Some((spans, del_text)) = add_spans.get(&ai) {
+                    AddLine::with_donor(
                         add_line.num,
                         add_line.text.clone(),
                         del_text.clone(),
                         spans.clone(),
-                    ))
+                    )
                 } else {
-                    Row::Add(add_line.clone())
+                    add_line.clone()
+                };
+                if let Some(&grp) = add_groups.get(&ai) {
+                    line.group = Some(grp);
                 }
+                Row::Add(line)
             }
             Row::MovTgt(new_line) => {
-                if let Some((spans, _)) = add_spans.get(&ai) {
-                    Row::MovTgt(AddLine::with_spans(
-                        new_line.num,
-                        new_line.text.clone(),
-                        spans.clone(),
-                    ))
+                let mut line = if let Some((spans, _)) = add_spans.get(&ai) {
+                    AddLine::with_spans(new_line.num, new_line.text.clone(), spans.clone())
                 } else {
-                    Row::MovTgt(new_line.clone())
+                    new_line.clone()
+                };
+                if let Some(&grp) = add_groups.get(&ai) {
+                    line.group = Some(grp);
                 }
+                Row::MovTgt(line)
             }
             _ => h.rows[ai].clone(),
         };
         let key = (h.rows[ai].new_line().unwrap_or(0), 1.0);
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/collapse/tests.rs</b> <code>(61kB ➞ 62kB: -0 +46)</code></summary>

```diff
@@ -1795,4 +1795,50 @@
             _ => panic!("Expected Row::Mod at index {idx}, got {r:?}"),
         }
     }
 }
+
+#[test]
+fn test_expansion_group_anchor_and_aux_tagging() {
+    use crate::parse::RowGroup;
+    let h = hunk(vec![
+        row(
+            RowKind::Del,
+            "use std::{cell::RefCell, num::NonZeroUsize, os::unix::fs::MetadataExt, path::PathBuf};",
+            None,
+            Some(1),
+        ),
+        row(RowKind::Add, "use std::{", Some(1), None),
+        row(RowKind::Add, "    cell::RefCell,", Some(2), None),
+        row(RowKind::Add, "    num::NonZeroUsize,", Some(3), None),
+        row(
+            RowKind::Add,
+            "    os::unix::fs::MetadataExt,",
+            Some(4),
+            None,
+        ),
+        row(RowKind::Add, "    path::PathBuf,", Some(5), None),
+        row(
+            RowKind::Add,
+            "    sync::atomic::{AtomicU64, Ordering},",
+            Some(6),
+            None,
+        ),
+        row(RowKind::Add, "};", Some(7), None),
+    ]);
+    let rs = lang_profile("rs");
+    let c = collapse_hunk_rows(&h, None, None, rs);
+    assert_eq!(c[0].kind(), RowKind::Mod);
+    assert_eq!(
+        c[0].group(),
+        Some(RowGroup::Anchor),
+        "Expansion anchor row must have RowGroup::Anchor"
+    );
+    for (idx, r) in c[1..].iter().enumerate() {
+        assert_eq!(r.kind(), RowKind::Add);
+        assert_eq!(
+            r.group(),
+            Some(RowGroup::Aux { anchor: 1 }),
+            "Expansion auxiliary add row at index {idx} must have RowGroup::Aux with anchor 1"
+        );
+    }
+}
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/lcs/tests.rs</b> <code>(30kB: -0 +21)</code></summary>

```diff
@@ -516,8 +516,9 @@
     let r = crate::parse::Row::Mod {
         old_line: crate::parse::DelLine {
             num: crate::parse::LineNum::new(90).unwrap(),
             text: old_line.to_string(),
+            group: None,
         },
         new_line: crate::parse::AddLine::with_spans(
             crate::parse::LineNum::new(90).unwrap(),
             new_line.to_string(),

@@ -751,4 +752,24 @@
         formatted,
         "        && [-token_is_alnum-]{+is_subword_token+}(t1)"
     );
 }
+
+#[test]
+fn test_prefix_gutter_comment_alignment() {
+    let old = "/// Generate plain 6-character prefix gutter (` 123 + `, ` 123≈+`, ` 123≈-`).";
+    let new = "/// Generate plain 6-character prefix gutter (` 123 +`, ` 123 -`, ` 123 ~`, `";
+    let (_, runs) = word_spans_and_runs_with_profile(old, new, None);
+    let formatted: String = runs
+        .iter()
+        .map(|(kind, text)| match kind {
+            RunKind::Common | RunKind::Ctx => text.clone(),
+            RunKind::Del => format!("[-{text}-]"),
+            RunKind::Add => format!("{{+{text}+}}"),
+            RunKind::Mov => format!("[~{text}~]"),
+        })
+        .collect();
+    assert_eq!(
+        formatted,
+        "/// Generate plain 6-character prefix gutter (` 123 +[- -]`, ` 123[-≈+-]{+ -+}`, ` 123[-≈--]{+ ~`, +}`[-).-]"
+    );
+}
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/lib.rs</b> <code>(0.9kB: -0 +1)</code></summary>

```diff
@@ -8,8 +8,9 @@
 pub use diffuse_syntax as syntax;
 pub use git::{DEFAULT_CONTEXT_LINES, DEFAULT_EXPAND_LINES, ENGINE_CONTEXT};
 pub use lcs::DEFAULT_TOKEN_PRODUCT_CAP;
 pub use notes::LineHash;
+pub use parse::RowGroup;
 pub use pipeline::{PipelineInput, PipelineOptions};
 pub use repo::{Repo, ReviewTarget, RevisionRange};
 pub use token::{TokenClass, WhitespaceKind};
 pub mod apply;
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/parse.rs</b> <code>(25kB ➞ 27kB: -24 +86)</code></summary>

```diff
@@ -37,22 +37,39 @@
         }
     }
 }
 
+/// Identifies the expansion/collapse group role of a diff row.
+#[derive(Clone, Copy, PartialEq, Eq, Debug, Serialize, Deserialize)]
+#[serde(tag = "role", rename_all = "lowercase")]
+pub enum RowGroup {
+    Anchor,
+    Aux { anchor: u32 },
+}
+
 /// A line deletion: (`line_num`, text, moved).
 #[derive(Clone, PartialEq, Eq, Debug, Serialize, Deserialize)]
 pub struct DelLine {
     pub num: LineNum,
     pub text: String,
+    #[serde(default, skip_serializing_if = "Option::is_none")]
+    pub group: Option<RowGroup>,
 }
 
 impl DelLine {
     #[inline]
     pub fn new(num: LineNum, text: impl Into<String>) -> Self {
         Self {
             num,
             text: text.into(),
+            group: None,
+        }
-        }
+    }
+
+    #[inline]
+    pub fn with_group(mut self, group: Option<RowGroup>) -> Self {
+        self.group = group;
+        self
     }
 }
 
 /// A line addition: (`line_num`, text, spans, optional donor `del_text`).

@@ -63,8 +80,10 @@
     #[serde(default, skip_serializing_if = "Option::is_none")]
     pub del_text: Option<String>,
     #[serde(default, skip_serializing_if = "Spans::is_empty")]
     pub spans: Spans,
+    #[serde(default, skip_serializing_if = "Option::is_none")]
+    pub group: Option<RowGroup>,
     /// Merged runs from the same profiled tape as `spans` (render
     /// unification: render consumes these instead of rebuilding its own
     /// unprofiled tape, so runs can never contradict the spans' tape).
     /// Never serialized: the wire contract carries spans only, and empty

@@ -80,8 +99,9 @@
             num,
             text: text.into(),
             del_text: None,
             spans: Spans::default(),
+            group: None,
             cached_runs: Vec::new(),
         }
     }
 

@@ -91,8 +111,9 @@
             num,
             text: text.into(),
             del_text: None,
             spans,
+            group: None,
             cached_runs: Vec::new(),
         }
     }
 

@@ -107,12 +128,19 @@
             num,
             text: text.into(),
             del_text: Some(del_text.into()),
             spans,
+            group: None,
             cached_runs: Vec::new(),
         }
     }
 
+    #[inline]
+    pub fn with_group(mut self, group: Option<RowGroup>) -> Self {
+        self.group = group;
+        self
+    }
+
     /// Attach the profiled-tape merged runs (see `cached_runs`).
     #[inline]
     pub fn with_cached_runs(mut self, runs: Vec<(RunKind, String)>) -> Self {
         self.cached_runs = runs;

@@ -281,41 +309,75 @@
             _ => &[],
         }
     }
 
+    /// Group role (anchor or auxiliary) if this row belongs to an
+    /// expansion/collapse group.
+    #[inline]
+    pub fn group(&self) -> Option<RowGroup> {
+        match self {
+            Row::Add(add_line) | Row::MovTgt(add_line) => add_line.group,
+            Row::Mod { new_line, .. } => new_line.group,
+            Row::Del(del_line) | Row::MovSrc(del_line) => del_line.group,
+            Row::Ctx(_) | Row::Sep(_) => None,
+        }
+    }
+
     pub fn reverse(&self) -> Self {
         match self {
             Row::Ctx(ctx_line) => Row::Ctx(CtxLine {
                 old_pos: ctx_line.new_pos,
                 new_pos: ctx_line.old_pos,
                 text: ctx_line.text.clone(),
             }),
-            Row::Del(del_line) => Row::Add(AddLine::new(del_line.num, del_line.text.clone())),
-            Row::Add(add_line) => Row::Del(DelLine::new(
+            Row::Del(del_line) => {
+                let mut add = AddLine::new(del_line.num, del_line.text.clone());
+                add.group = del_line.group;
+                Row::Add(add)
+            }
+            Row::Add(add_line) => {
+                let mut del = DelLine::new(
-                add_line.num,
+                    add_line.num,
-                add_line
+                    add_line
-                    .del_text
+                        .del_text
-                    .as_deref()
+                        .as_deref()
-                    .unwrap_or(&add_line.text)
+                        .unwrap_or(&add_line.text)
-                    .to_string(),
+                        .to_string(),
-            )),
-            Row::Mod { old_line, new_line } => Row::Mod {
-                old_line: DelLine::new(new_line.num, new_line.text.clone()),
-                new_line: AddLine::with_spans(
+                );
+                del.group = add_line.group;
+                Row::Del(del)
+            }
+            Row::Mod { old_line, new_line } => {
+                let mut old = DelLine::new(new_line.num, new_line.text.clone());
+                old.group = new_line.group;
+                let mut new = AddLine::with_spans(
                     old_line.num,
                     old_line.text.clone(),
                     new_line.spans.reverse(),
-                ),
-            },
-            Row::MovSrc(del_line) => Row::MovTgt(AddLine::new(del_line.num, del_line.text.clone())),
-            Row::MovTgt(add_line) => Row::MovSrc(DelLine::new(
+                );
+                new.group = old_line.group;
+                Row::Mod {
+                    old_line: old,
+                    new_line: new,
+                }
+            }
+            Row::MovSrc(del_line) => {
+                let mut add = AddLine::new(del_line.num, del_line.text.clone());
+                add.group = del_line.group;
+                Row::MovTgt(add)
+            }
+            Row::MovTgt(add_line) => {
+                let mut del = DelLine::new(
-                add_line.num,
+                    add_line.num,
-                add_line
+                    add_line
-                    .del_text
+                        .del_text
-                    .as_deref()
+                        .as_deref()
-                    .unwrap_or(&add_line.text)
+                        .unwrap_or(&add_line.text)
-                    .to_string(),
+                        .to_string(),
-            )),
+                );
+                del.group = add_line.group;
+                Row::MovSrc(del)
+            }
             Row::Sep(s) => Row::Sep(s.clone()),
         }
     }
 }
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/pipeline.rs</b> <code>(45kB: -0 +2)</code></summary>

```diff
@@ -656,8 +656,9 @@
                 del_text: r.del_text().map(String::from),
                 spans: r.spans().cloned().unwrap_or_default(),
                 runs: Vec::new(),
                 wholesale: false,
+                group: r.group(),
             });
         }
         raw_hunks_out.push(OutputHunk {
             old_start: h.old_start,

@@ -1239,8 +1240,9 @@
         del_text,
         spans,
         runs: colored_runs_with_next(r, next_line, profile, regions),
         wholesale: matches!(r, Row::Mod { .. }) && is_wholesale_mod(r),
+        group: r.group(),
     }
 }
 
 /// Synthesizes a plain common context hunk from line strings.
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/token.rs</b> <code>(21kB ➞ 23kB: -0 +60)</code></summary>

```diff
@@ -378,8 +378,11 @@
     if a.len() < 2 || b.len() < 2 {
         return Vec::new();
     }
 
+    let a_containers = compute_token_containers(a);
+    let b_containers = compute_token_containers(b);
+
     #[derive(Clone, Copy, Debug)]
     struct PhraseCandidate {
         a_start: usize,
         b_start: usize,

@@ -437,8 +440,65 @@
             let b_start = j + start;
             let a_end = a_start + trimmed_len;
             let b_end = b_start + trimmed_len;
 
+            // Invariant 1: A phrase cannot start or end on a dangling operator
+            // or separator.
+            if matches!(
+                a[a_start],
+                "+" | "-"
+                    | "*"
+                    | "/"
+                    | "%"
+                    | "^"
+                    | "&"
+                    | "|"
+                    | "="
+                    | "≈"
+                    | "~"
+                    | ","
+                    | ";"
+                    | ":"
+                    | "."
+                    | ")"
+                    | "]"
+                    | "}"
+            ) || matches!(
+                a[a_end - 1],
+                "+" | "-"
+                    | "*"
+                    | "/"
+                    | "%"
+                    | "^"
+                    | "&"
+                    | "|"
+                    | "="
+                    | "≈"
+                    | "~"
+                    | ","
+                    | ";"
+                    | ":"
+                    | "("
+                    | "["
+                    | "{"
+            ) {
+                continue;
+            }
+
+            // Invariant 2: A phrase that starts inside a syntactic container
+            // (e.g. string literal or backtick code span) must not cross out
+            // of that container into the outer scope or adjacent containers.
+            if let Some(c_a) = a_containers[a_start]
+                && a_containers[a_start..a_end].iter().any(|&c| c != Some(c_a))
+            {
+                continue;
+            }
+            if let Some(c_b) = b_containers[b_start]
+                && b_containers[b_start..b_end].iter().any(|&c| c != Some(c_b))
+            {
+                continue;
+            }
+
             let starts_inside_word = (a_start > 0
                 && crate::lcs::is_subword_token(a[a_start - 1])
                 && crate::lcs::is_subword_token(a[a_start]))
                 || (b_start > 0
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/wire.rs</b> <code>(31kB: -11 +25)</code></summary>

```diff
@@ -14,8 +14,10 @@
     notes::{LineHash, Side as NoteSide},
     parse::{AddLine, CtxLine, DelLine, DiffFile, FileStatus, Hunk, LineNum, Row, RowKind, Spans},
 };
 
+pub use crate::parse::RowGroup;
+
 pub mod jsonl;
 
 /// Identifies which side of a moved line an `OutputRow` represents.
 #[derive(Clone, Copy, PartialEq, Eq, Debug, Serialize, Deserialize)]

@@ -728,8 +730,10 @@
     /// separate blocks, never merged) — the renderer's old isWholesaleMod
     /// decision, baked by the engine so the TS merge machinery can go.
     #[serde(default, skip_serializing_if = "std::ops::Not::not")]
     pub wholesale: bool,
+    #[serde(default, skip_serializing_if = "Option::is_none")]
+    pub group: Option<RowGroup>,
 }
 
 impl From<&OutputRow> for Row {
     fn from(r: &OutputRow) -> Self {

@@ -740,41 +744,45 @@
                 Row::Ctx(CtxLine::new(old_pos, new_pos, &r.text))
             }
             RowKind::Del => {
                 let num = r.old_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
-                Row::Del(DelLine::new(num, &r.text))
+                let mut del = DelLine::new(num, &r.text);
+                del.group = r.group;
+                Row::Del(del)
             }
             RowKind::Add => {
                 let num = r.new_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
-                if let Some(ref dt) = r.del_text {
-                    Row::Add(AddLine::with_donor(num, &r.text, dt, r.spans.clone()))
+                let mut add = if let Some(ref dt) = r.del_text {
+                    AddLine::with_donor(num, &r.text, dt, r.spans.clone())
                 } else {
-                    Row::Add(AddLine::with_spans(num, &r.text, r.spans.clone()))
-                }
+                    AddLine::with_spans(num, &r.text, r.spans.clone())
+                };
+                add.group = r.group;
+                Row::Add(add)
             }
             RowKind::Mod => {
                 let old_num = r.old_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
                 let new_num = r.new_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
                 let del_text = r.del_text.as_deref().unwrap_or(&r.text);
-                Row::Mod {
-                    old_line: DelLine::new(old_num, del_text),
-                    new_line: AddLine::with_spans(new_num, &r.text, r.spans.clone()),
-                }
+                let mut old_line = DelLine::new(old_num, del_text);
+                old_line.group = r.group;
+                let mut new_line = AddLine::with_spans(new_num, &r.text, r.spans.clone());
+                new_line.group = r.group;
+                Row::Mod { old_line, new_line }
             }
             RowKind::Mov => match r.mov_side {
                 Some(MovSide::Src) => {
                     let old_num = r.old_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
-                    Row::MovSrc(DelLine::new(old_num, &r.text))
+                    let mut del = DelLine::new(old_num, &r.text);
+                    del.group = r.group;
+                    Row::MovSrc(del)
                 }
                 Some(MovSide::Tgt) | None => {
                     let new_num = r.new_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
                     let del_text = r.del_text.as_deref().unwrap_or(&r.text);
-                    Row::MovTgt(AddLine::with_donor(
-                        new_num,
-                        &r.text,
-                        del_text,
-                        r.spans.clone(),
-                    ))
+                    let mut add = AddLine::with_donor(new_num, &r.text, del_text, r.spans.clone());
+                    add.group = r.group;
+                    Row::MovTgt(add)
                 }
             },
             RowKind::File | RowKind::Sep => {
                 Row::Ctx(CtxLine::new(LineNum::MIN, LineNum::MIN, r.text.clone()))

@@ -801,8 +809,9 @@
             },
             spans: self.spans.reverse(),
             runs: self.runs.iter().map(OutputRun::reverse).collect(),
             wholesale: self.wholesale,
+            group: self.group,
         }
     }
 
     #[inline]
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/wire/jsonl/tests.rs</b> <code>(17kB ➞ 20kB: -1 +84)</code></summary>

```diff
@@ -1,9 +1,9 @@
 use super::*;
 use crate::{
     counts::FileCounts,
     merge::RunKind,
-    parse::{RowKind, Spans},
+    parse::{RowGroup, RowKind, Spans},
     wire::{OutputFile, OutputHunk, OutputRow, OutputRun, PipelineOutput},
 };
 
 fn sample_output_file() -> OutputFile {

@@ -37,8 +37,9 @@
                         sgr: None,
                         text: "fn main() {".into(),
                     }],
                     wholesale: false,
+                    group: None,
                 },
                 OutputRow {
                     kind: RowKind::Mod,
                     mov_side: None,

@@ -53,8 +54,9 @@
                         sgr: None,
                         text: "    println!(\"hello\");".into(),
                     }],
                     wholesale: false,
+                    group: None,
                 },
                 OutputRow {
                     kind: RowKind::Ctx,
                     mov_side: None,

@@ -69,8 +71,9 @@
                         sgr: None,
                         text: "}".into(),
                     }],
                     wholesale: false,
+                    group: None,
                 },
             ],
         }],
         raw_hunks: vec![],

@@ -446,8 +449,9 @@
         del_text: None,
         spans: Default::default(),
         runs: Vec::new(),
         wholesale: false,
+        group: None,
     });
     file.new_content = vec!["line".to_string()];
     file.hunks = vec![crate::wire::OutputHunk {
         old_start: 1,

@@ -525,8 +529,9 @@
         del_text: None,
         spans: Spans::default(),
         runs: vec![],
         wholesale: false,
+        group: None,
     };
     let hunk = OutputHunk {
         old_start: 1,
         old_count: 4,

@@ -548,4 +553,82 @@
     assert_eq!(counts.mods, 1);
     assert_eq!(counts.movs, 2);
     assert_eq!(counts.notes, 0);
 }
+
+#[test]
+fn test_row_group_wire_serialization() {
+    let anchor = RowGroup::Anchor;
+    let anchor_json = serde_json::to_string(&anchor).unwrap();
+    assert_eq!(anchor_json, r#"{"role":"anchor"}"#);
+    let de_anchor: RowGroup = serde_json::from_str(&anchor_json).unwrap();
+    assert_eq!(de_anchor, RowGroup::Anchor);
+
+    let aux = RowGroup::Aux { anchor: 141 };
+    let aux_json = serde_json::to_string(&aux).unwrap();
+    assert_eq!(aux_json, r#"{"role":"aux","anchor":141}"#);
+    let de_aux: RowGroup = serde_json::from_str(&aux_json).unwrap();
+    assert_eq!(de_aux, RowGroup::Aux { anchor: 141 });
+
+    // OutputRow with anchor group
+    let row_anchor = OutputRow {
+        kind: RowKind::Mod,
+        mov_side: None,
+        new_line: Some(141),
+        old_line: Some(140),
+        text: "mod text".into(),
+        del_text: Some("old text".into()),
+        spans: Spans::default(),
+        runs: vec![],
+        wholesale: false,
+        group: Some(RowGroup::Anchor),
+    };
+    let json_anchor = serde_json::to_string(&row_anchor).unwrap();
+    assert!(
+        json_anchor.contains(r#""group":{"role":"anchor"}"#),
+        "serialized OutputRow must contain group with anchor role: {json_anchor}"
+    );
+    let de_row_anchor: OutputRow = serde_json::from_str(&json_anchor).unwrap();
+    assert_eq!(de_row_anchor.group, Some(RowGroup::Anchor));
+
+    // OutputRow with aux group
+    let row_aux = OutputRow {
+        kind: RowKind::Add,
+        mov_side: None,
+        new_line: Some(142),
+        old_line: None,
+        text: "add text".into(),
+        del_text: None,
+        spans: Spans::default(),
+        runs: vec![],
+        wholesale: false,
+        group: Some(RowGroup::Aux { anchor: 141 }),
+    };
+    let json_aux = serde_json::to_string(&row_aux).unwrap();
+    assert!(
+        json_aux.contains(r#""group":{"role":"aux","anchor":141}"#),
+        "serialized OutputRow must contain group with aux role and anchor num: {json_aux}"
+    );
+    let de_row_aux: OutputRow = serde_json::from_str(&json_aux).unwrap();
+    assert_eq!(de_row_aux.group, Some(RowGroup::Aux { anchor: 141 }));
+
+    // OutputRow without group: group field is omitted from JSON
+    let row_none = OutputRow {
+        kind: RowKind::Add,
+        mov_side: None,
+        new_line: Some(1),
+        old_line: None,
+        text: "add text".into(),
+        del_text: None,
+        spans: Spans::default(),
+        runs: vec![],
+        wholesale: false,
+        group: None,
+    };
+    let json_none = serde_json::to_string(&row_none).unwrap();
+    assert!(
+        !json_none.contains("group"),
+        "OutputRow with None group must omit group key entirely: {json_none}"
+    );
+    let de_row_none: OutputRow = serde_json::from_str(&json_none).unwrap();
+    assert_eq!(de_row_none.group, None);
+}
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/diff.rs</b> <code>(7kB: -3 +3)</code></summary>

```diff
@@ -137,12 +137,12 @@
 
     let render_row = |r: &OutputRow, out: &mut String| {
         let pfx = if styled_prefixes {
             styled_prefix(
-                r.kind, r.mov_side, r.new_line, r.old_line, &r.runs, false, theme,
+                r.kind, r.mov_side, r.group, r.new_line, r.old_line, &r.runs, false, theme,
             )
         } else {
-            let plain = prefix_of(r.kind, r.mov_side, r.new_line, r.old_line, &r.runs);
+            let plain = prefix_of(r.kind, r.mov_side, r.group, r.new_line, r.old_line, &r.runs);
             format!("{plain} ")
         };
 
         let _ = write_row_segment(

@@ -234,9 +234,9 @@
         out.push('\n');
 
         for r in &h.rows {
             let pfx = styled_prefix(
-                r.kind, r.mov_side, r.new_line, r.old_line, &r.runs, true, theme,
+                r.kind, r.mov_side, r.group, r.new_line, r.old_line, &r.runs, true, theme,
             );
             let _ = write_raw_row(&mut out, r.kind, &pfx, &r.text, false, false, true, theme);
             out.push('\n');
         }
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/markdown/tests.rs</b> <code>(32kB ➞ 33kB: -0 +20)</code></summary>

```diff
@@ -45,8 +45,9 @@
                                 text: "fn main() {".into(),
                             }],
                             del_text: None,
                             wholesale: false,
+                            group: None,
                         },
                         OutputRow {
                             kind: RowKind::Mod,
                             mov_side: None,

@@ -61,8 +62,9 @@
                                 text: "    println!(\"Hello diffuse!\");".into(),
                             }],
                             del_text: Some("    println!(\"Hello World!\");".to_string()),
                             wholesale: false,
+                            group: None,
                         },
                         OutputRow {
                             kind: RowKind::Ctx,
                             mov_side: None,

@@ -77,8 +79,9 @@
                                 text: "}".into(),
                             }],
                             del_text: None,
                             wholesale: false,
+                            group: None,
                         },
                     ],
                 }],
                 raw_hunks: vec![],

@@ -138,8 +141,9 @@
                                 text: "# Diffuse".into(),
                             }],
                             del_text: None,
                             wholesale: false,
+                            group: None,
                         },
                         OutputRow {
                             kind: RowKind::Add,
                             mov_side: None,

@@ -154,8 +158,9 @@
                                 text: "Next gen diffs.".into(),
                             }],
                             del_text: None,
                             wholesale: false,
+                            group: None,
                         },
                     ],
                 }],
                 raw_hunks: vec![],

@@ -316,8 +321,9 @@
                             spans: Spans::default(),
                             runs: vec![],
                             del_text: None,
                             wholesale: false,
+                            group: None,
                         },
                         OutputRow {
                             kind: RowKind::Del,
                             mov_side: None,

@@ -327,8 +333,9 @@
                             spans: Spans::default(),
                             runs: vec![],
                             del_text: None,
                             wholesale: false,
+                            group: None,
                         },
                         OutputRow {
                             kind: RowKind::Sep,
                             mov_side: None,

@@ -338,8 +345,9 @@
                             spans: Spans::default(),
                             runs: vec![],
                             del_text: None,
                             wholesale: false,
+                            group: None,
                         },
                     ],
                 }],
                 raw_hunks: vec![],

@@ -448,8 +456,9 @@
                     spans: Spans::default(),
                     runs: vec![], // Empty runs triggers syntax profile classify_tokens fallback
                     del_text: Some("pub fn old_algo() -> bool { false }".to_string()),
                     wholesale: false,
+                    group: None,
                 }],
             }],
             raw_hunks: vec![],
             counts: FileCounts {

@@ -610,8 +619,9 @@
                     del_text: None,
                     spans: Spans::default(),
                     runs: vec![],
                     wholesale: false,
+                    group: None,
                 }],
             }],
             raw_hunks: vec![],
             counts: FileCounts {

@@ -662,8 +672,9 @@
                         spans: Spans::default(),
                         runs: vec![],
                         del_text: None,
                         wholesale: false,
+                        group: None,
                     },
                     OutputRow {
                         kind: RowKind::Del,
                         mov_side: None,

@@ -673,8 +684,9 @@
                         spans: Spans::default(),
                         runs: vec![],
                         del_text: None,
                         wholesale: false,
+                        group: None,
                     },
                     OutputRow {
                         kind: RowKind::Del,
                         mov_side: None,

@@ -684,8 +696,9 @@
                         spans: Spans::default(),
                         runs: vec![],
                         del_text: None,
                         wholesale: false,
+                        group: None,
                     },
                     OutputRow {
                         kind: RowKind::Del,
                         mov_side: None,

@@ -695,8 +708,9 @@
                         spans: Spans::default(),
                         runs: vec![],
                         del_text: None,
                         wholesale: false,
+                        group: None,
                     },
                 ],
             }],
             raw_hunks: vec![],

@@ -757,8 +771,9 @@
                     spans: Spans::default(),
                     runs: vec![],
                     del_text: None,
                     wholesale: false,
+                    group: None,
                 }],
             }],
             raw_hunks: vec![],
             counts: FileCounts::default(),

@@ -816,8 +831,9 @@
                         spans: Spans::default(),
                         runs: vec![],
                         del_text: None,
                         wholesale: false,
+                        group: None,
                     },
                     OutputRow {
                         kind: RowKind::Del,
                         mov_side: None,

@@ -827,8 +843,9 @@
                         spans: Spans::default(),
                         runs: vec![],
                         del_text: None,
                         wholesale: false,
+                        group: None,
                     },
                     OutputRow {
                         kind: RowKind::Add,
                         mov_side: None,

@@ -838,8 +855,9 @@
                         spans: Spans::default(),
                         runs: vec![],
                         del_text: None,
                         wholesale: false,
+                        group: None,
                     },
                     OutputRow {
                         kind: RowKind::Add,
                         mov_side: None,

@@ -849,8 +867,9 @@
                         spans: Spans::default(),
                         runs: vec![],
                         del_text: None,
                         wholesale: false,
+                        group: None,
                     },
                     OutputRow {
                         kind: RowKind::Add,
                         mov_side: None,

@@ -860,8 +879,9 @@
                         spans: Spans::default(),
                         runs: vec![],
                         del_text: None,
                         wholesale: false,
+                        group: None,
                     },
                 ],
             }],
             counts: FileCounts::default(),
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/row.rs</b> <code>(24kB ➞ 26kB: -56 +104)</code></summary>

```diff
@@ -11,9 +11,9 @@
     ansi::{Color, ColorExt},
     core::{
         lcs::char_slice,
         merge::RunKind,
-        parse::{RowKind, Spans},
+        parse::{RowGroup, RowKind, Spans},
         wire::OutputRun,
     },
 };
 

@@ -67,21 +67,32 @@
     let mut buf = [b' '; 4];
     pad4_bytes(num, &mut buf).to_string()
 }
 
-/// Generate plain 6-character prefix gutter (` 123 + `, ` 123≈+`, ` 123≈-`).
+/// Generate plain 6-character prefix gutter (` 123 +`, ` 123 -`, ` 123 ~`, `
+/// 123~ `, ` 123~+`, ` 123~-`, ` 123≈+`, ` 123≈-`).
 pub fn prefix_of(
     kind: RowKind,
     mov_side: Option<crate::core::wire::MovSide>,
+    group: Option<RowGroup>,
     new_line: Option<u32>,
     old_line: Option<u32>,
     runs: &[OutputRun],
 ) -> String {
     let mut buf = [b' '; 4];
     if is_common_only_row(kind, runs) {
         return format!("{}  ", pad4_bytes(new_line, &mut buf));
     }
-    match kind {
+    match group {
+        Some(RowGroup::Anchor) if kind == RowKind::Mod => {
+            format!("{}~ ", pad4_bytes(new_line, &mut buf))
+        }
+        Some(RowGroup::Aux { .. }) => match kind {
+            RowKind::Add => format!("{}~+", pad4_bytes(new_line, &mut buf)),
+            RowKind::Del => format!("{}~-", pad4_bytes(old_line, &mut buf)),
+            _ => format!("{}  ", pad4_bytes(new_line.or(old_line), &mut buf)),
+        },
+        _ => match kind {
-        RowKind::Add => format!("{} +", pad4_bytes(new_line, &mut buf)),
+            RowKind::Add => format!("{} +", pad4_bytes(new_line, &mut buf)),
-        RowKind::Del => format!("{} -", pad4_bytes(old_line, &mut buf)),
+            RowKind::Del => format!("{} -", pad4_bytes(old_line, &mut buf)),
-        RowKind::Mod => format!("{} ~", pad4_bytes(new_line, &mut buf)),
+            RowKind::Mod => format!("{} ~", pad4_bytes(new_line, &mut buf)),
-        RowKind::Mov => {
+            RowKind::Mov => {

@@ -88,3 +99,3 @@
-            if mov_side == Some(crate::core::wire::MovSide::Src) {
-                format!("{}≈-", pad4_bytes(old_line, &mut buf))
-            } else {
+                if mov_side == Some(crate::core::wire::MovSide::Src) {
+                    format!("{}≈-", pad4_bytes(old_line, &mut buf))
+                } else {

@@ -91,16 +102,19 @@
-                format!("{}≈+", pad4_bytes(new_line, &mut buf))
+                    format!("{}≈+", pad4_bytes(new_line, &mut buf))
-            }
+                }
-        }
+            }
-        _ => format!("{}  ", pad4_bytes(new_line.or(old_line), &mut buf)),
+            _ => format!("{}  ", pad4_bytes(new_line.or(old_line), &mut buf)),
+        },
     }
 }
 
 /// Generate styled ANSI 6-character prefix gutter with color highlights and
 /// theme support.
+#[allow(clippy::too_many_arguments)]
 pub fn styled_prefix(
     kind: RowKind,
     mov_side: Option<crate::core::wire::MovSide>,
+    group: Option<RowGroup>,
     new_line: Option<u32>,
     old_line: Option<u32>,
     runs: &[OutputRun],
     in_hunk: bool,

@@ -116,9 +130,42 @@
         };
         let color_fg = color.fg_code();
         return format!("{color_fg}{pad}  {FG_RESET}\x1b[23m");
     }
-    match kind {
+    match group {
+        Some(RowGroup::Anchor) if kind == RowKind::Mod => {
+            let pad = pad4_bytes(new_line, &mut buf);
+            let num_fg = theme.palette.mod_gutter_num.fg_code();
+            let mod_fg = theme.palette.mod_gutter_icon.fg_code();
+            format!("{num_fg}{pad}{mod_fg}~ {FG_RESET}\x1b[23m")
+        }
+        Some(RowGroup::Aux { .. }) => match kind {
+            RowKind::Add => {
+                let pad = pad4_bytes(new_line, &mut buf);
+                let num_fg = theme.palette.add_gutter_num.fg_code();
+                let mod_fg = theme.palette.mod_gutter_icon.fg_code();
+                let add_fg = theme.palette.add_gutter_icon.fg_code();
+                format!("{num_fg}{pad}{mod_fg}~{add_fg}+{FG_RESET}\x1b[23m")
+            }
+            RowKind::Del => {
+                let pad = pad4_bytes(old_line, &mut buf);
+                let num_fg = theme.palette.del_gutter_num.italic_fg_code();
+                let mod_fg = theme.palette.mod_gutter_icon.fg_code();
+                let del_fg = theme.palette.del_gutter_icon.fg_code();
+                format!("{num_fg}{pad}\x1b[23m{mod_fg}~{del_fg}-{FG_RESET}\x1b[23m")
+            }
+            _ => {
+                let pad = pad4_bytes(new_line.or(old_line), &mut buf);
+                let color = if in_hunk {
+                    theme.palette.ctx_gutter_in_hunk
+                } else {
+                    theme.palette.ctx_gutter_out_hunk
+                };
+                let color_fg = color.fg_code();
+                format!("{color_fg}{pad}  {FG_RESET}\x1b[23m")
+            }
+        },
+        _ => match kind {
-        RowKind::Del => {
+            RowKind::Del => {
-            let pad = pad4_bytes(old_line, &mut buf);
+                let pad = pad4_bytes(old_line, &mut buf);
-            let num_fg = theme.palette.del_gutter_num.italic_fg_code();
+                let num_fg = theme.palette.del_gutter_num.italic_fg_code();
-            let icon_fg = theme.palette.del_gutter_icon.fg_code();
+                let icon_fg = theme.palette.del_gutter_icon.fg_code();

@@ -125,7 +172,7 @@
-            format!("{num_fg}{pad}\x1b[23m {icon_fg}-{FG_RESET}\x1b[23m")
-        }
-        RowKind::Add => {
-            let pad = pad4_bytes(new_line, &mut buf);
-            let num_fg = theme.palette.add_gutter_num.fg_code();
-            let icon_fg = theme.palette.add_gutter_icon.fg_code();
-            format!("{num_fg}{pad} {icon_fg}+{FG_RESET}\x1b[23m")
+                format!("{num_fg}{pad}\x1b[23m {icon_fg}-{FG_RESET}\x1b[23m")
+            }
+            RowKind::Add => {
+                let pad = pad4_bytes(new_line, &mut buf);
+                let num_fg = theme.palette.add_gutter_num.fg_code();
+                let icon_fg = theme.palette.add_gutter_icon.fg_code();
+                format!("{num_fg}{pad} {icon_fg}+{FG_RESET}\x1b[23m")

@@ -132,10 +179,10 @@
-        }
+            }
-        RowKind::Mod => {
+            RowKind::Mod => {
-            let pad = pad4_bytes(new_line, &mut buf);
+                let pad = pad4_bytes(new_line, &mut buf);
-            let num_fg = theme.palette.mod_gutter_num.fg_code();
+                let num_fg = theme.palette.mod_gutter_num.fg_code();
-            let icon_fg = theme.palette.mod_gutter_icon.fg_code();
-            format!("{num_fg}{pad} {icon_fg}~{FG_RESET}\x1b[23m")
+                let mod_fg = theme.palette.mod_gutter_icon.fg_code();
+                format!("{num_fg}{pad} {mod_fg}~{FG_RESET}\x1b[23m")
-        }
+            }
-        RowKind::Mov => {
+            RowKind::Mov => {
-            let num_fg = theme.palette.mov_gutter_num.fg_code();
+                let num_fg = theme.palette.mov_gutter_num.fg_code();
-            let mov_fg = theme.palette.mov_gutter_icon.fg_code();
+                let mov_fg = theme.palette.mov_gutter_icon.fg_code();

@@ -142,16 +189,16 @@
-            if mov_side == Some(crate::core::wire::MovSide::Src) {
-                let pad = pad4_bytes(old_line, &mut buf);
-                let del_fg = theme.palette.del_gutter_icon.fg_code();
-                format!("{num_fg}{pad}{mov_fg}≈{del_fg}-{FG_RESET}\x1b[23m")
-            } else {
-                let pad = pad4_bytes(new_line, &mut buf);
-                let add_fg = theme.palette.add_gutter_icon.fg_code();
-                format!("{num_fg}{pad}{mov_fg}≈{add_fg}+{FG_RESET}\x1b[23m")
-            }
-        }
-        _ => {
-            let pad = pad4_bytes(new_line.or(old_line), &mut buf);
-            let color = if in_hunk {
-                theme.palette.ctx_gutter_in_hunk
-            } else {
-                theme.palette.ctx_gutter_out_hunk
+                if mov_side == Some(crate::core::wire::MovSide::Src) {
+                    let pad = pad4_bytes(old_line, &mut buf);
+                    let del_fg = theme.palette.del_gutter_icon.fg_code();
+                    format!("{num_fg}{pad}{mov_fg}≈{del_fg}-{FG_RESET}\x1b[23m")
+                } else {
+                    let pad = pad4_bytes(new_line, &mut buf);
+                    let add_fg = theme.palette.add_gutter_icon.fg_code();
+                    format!("{num_fg}{pad}{mov_fg}≈{add_fg}+{FG_RESET}\x1b[23m")
+                }
+            }
+            _ => {
+                let pad = pad4_bytes(new_line.or(old_line), &mut buf);
+                let color = if in_hunk {
+                    theme.palette.ctx_gutter_in_hunk
+                } else {
+                    theme.palette.ctx_gutter_out_hunk

@@ -158,8 +205,9 @@
-            };
+                };
-            let color_fg = color.fg_code();
+                let color_fg = color.fg_code();
-            format!("{color_fg}{pad}  {FG_RESET}\x1b[23m")
+                format!("{color_fg}{pad}  {FG_RESET}\x1b[23m")
-        }
+            }
+        },
     }
 }
 
 /// Extract display text of a row considering word diff and column offset.
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/row/tests.rs</b> <code>(17kB ➞ 19kB: -4 +104)</code></summary>

```diff
@@ -2,27 +2,127 @@
 use crate::core::{merge::RunKind, wire::OutputRun};
 
 #[test]
 fn test_prefix_gutters() {
-    let r_add = prefix_of(RowKind::Add, None, Some(42), None, &[]);
+    let r_add = prefix_of(RowKind::Add, None, None, Some(42), None, &[]);
     assert_eq!(r_add, "  42 +");
 
-    let r_del = prefix_of(RowKind::Del, None, None, Some(10), &[]);
+    let r_del = prefix_of(RowKind::Del, None, None, None, Some(10), &[]);
     assert_eq!(r_del, "  10 -");
 
-    let r_mod = prefix_of(RowKind::Mod, None, Some(55), Some(54), &[]);
+    // Non-group 1-to-1 mod row styles with right-aligned ~ ("  55 ~")
+    let r_mod = prefix_of(RowKind::Mod, None, None, Some(55), Some(54), &[]);
     assert_eq!(r_mod, "  55 ~");
 }
 
+#[test]
+fn test_prefix_group_gutters() {
+    // Group anchor row has single left-aligned ~ (" 141~ ")
+    let r_anchor = prefix_of(
+        RowKind::Mod,
+        None,
+        Some(RowGroup::Anchor),
+        Some(141),
+        Some(140),
+        &[],
+    );
+    assert_eq!(r_anchor, " 141~ ");
+
+    // Group aux add row has ~+
+    let r_aux_add = prefix_of(
+        RowKind::Add,
+        None,
+        Some(RowGroup::Aux { anchor: 141 }),
+        Some(140),
+        None,
+        &[],
+    );
+    assert_eq!(r_aux_add, " 140~+");
+
+    // Group aux del row has ~-
+    let r_aux_del = prefix_of(
+        RowKind::Del,
+        None,
+        Some(RowGroup::Aux { anchor: 141 }),
+        None,
+        Some(140),
+        &[],
+    );
+    assert_eq!(r_aux_del, " 140~-");
+}
+
+#[test]
+fn test_styled_prefix_group_and_non_group() {
+    let theme = DiffuseTheme::DEFAULT;
+
+    // Non-group mod row has right-aligned ~ ("  55 ~")
+    let s_mod = styled_prefix(
+        RowKind::Mod,
+        None,
+        None,
+        Some(55),
+        Some(54),
+        &[],
+        true,
+        &theme,
+    );
+    assert_eq!(crate::ansi::strip_ansi(&s_mod), "  55 ~");
+    assert!(s_mod.contains(&theme.palette.mod_gutter_icon.fg_code()));
+
+    // Group anchor row has left-aligned ~ (" 141~ ")
+    let s_anchor = styled_prefix(
+        RowKind::Mod,
+        None,
+        Some(RowGroup::Anchor),
+        Some(141),
+        Some(140),
+        &[],
+        true,
+        &theme,
+    );
+    assert_eq!(crate::ansi::strip_ansi(&s_anchor), " 141~ ");
+    assert!(s_anchor.contains(&theme.palette.mod_gutter_icon.fg_code()));
+
+    // Group aux add row has ~+ (" 140~+")
+    let s_aux_add = styled_prefix(
+        RowKind::Add,
+        None,
+        Some(RowGroup::Aux { anchor: 141 }),
+        Some(140),
+        None,
+        &[],
+        true,
+        &theme,
+    );
+    assert_eq!(crate::ansi::strip_ansi(&s_aux_add), " 140~+");
+    assert!(s_aux_add.contains(&theme.palette.mod_gutter_icon.fg_code()));
+    assert!(s_aux_add.contains(&theme.palette.add_gutter_icon.fg_code()));
+
+    // Group aux del row has ~- (" 140~-")
+    let s_aux_del = styled_prefix(
+        RowKind::Del,
+        None,
+        Some(RowGroup::Aux { anchor: 141 }),
+        None,
+        Some(140),
+        &[],
+        true,
+        &theme,
+    );
+    assert_eq!(crate::ansi::strip_ansi(&s_aux_del), " 140~-");
+    assert!(s_aux_del.contains(&theme.palette.mod_gutter_icon.fg_code()));
+    assert!(s_aux_del.contains(&theme.palette.del_gutter_icon.fg_code()));
+}
+
 #[test]
 fn test_addition_row_with_all_common_runs_preserves_plus_gutter() {
     let runs = vec![OutputRun {
         kind: RunKind::Common,
         color: None,
         sgr: None,
         text: "    syntax::{".into(),
     }];
-    let r_add = prefix_of(RowKind::Add, None, Some(53), None, &runs);
+    let r_add = prefix_of(RowKind::Add, None, None, Some(53), None, &runs);
     assert_eq!(
         r_add, "  53 +",
         "Leading add row must keep '+' in gutter even if runs are common"
     );
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/theme/palette.rs</b> <code>(21kB: -1 +1)</code></summary>

```diff
@@ -176,9 +176,9 @@
             muted: Color::Fixed(243),
 
             ctx_tint_bg: Color::Fixed(233),
             ctx_cursor_bg: Color::Fixed(237),
-            ctx_fg: Color::Fixed(245),
+            ctx_fg: Color::Primary,
             band_bg: Color::Fixed(235),
 
             add_tint_bg: Color::Rgb(28, 50, 30),
             add_cursor_bg: Color::Rgb(46, 74, 48),
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/theme/tests.rs</b> <code>(18kB: -0 +2)</code></summary>

```diff
@@ -93,8 +93,10 @@
     assert_eq!(palette.mod_tint_bg, Color::Rgb(38, 38, 38));
     assert_eq!(palette.mod_cursor_bg, Color::Rgb(66, 66, 66));
     assert_eq!(palette.note_tint_bg, Color::Rgb(76, 64, 20));
     assert_eq!(palette.ctx_cursor_bg, Color::Fixed(237));
+    assert_eq!(palette.ctx_fg, Color::Primary);
+    assert_eq!(palette.syntax_text, Color::Primary);
 
     let theme = DiffuseTheme::DEFAULT;
     assert_eq!(theme.name, "default");
 }
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/context.rs</b> <code>(28kB: -0 +5)</code></summary>

```diff
@@ -305,8 +305,9 @@
                     del_text: None,
                     spans: Spans::default(),
                     runs,
                     wholesale: false,
+                    group: None,
                 });
             }
 
             let mut new_h0_rows = down_rows.clone();

@@ -377,8 +378,9 @@
                     del_text: None,
                     spans: Spans::default(),
                     runs,
                     wholesale: false,
+                    group: None,
                 });
             }
 
             if remaining_gap == 0 {

@@ -505,8 +507,9 @@
                     del_text: None,
                     spans: Spans::default(),
                     runs,
                     wholesale: false,
+                    group: None,
                 });
             }
 
             f.hunks[hi].rows.extend(up_rows.clone());

@@ -572,8 +575,9 @@
                     del_text: None,
                     spans: Spans::default(),
                     runs,
                     wholesale: false,
+                    group: None,
                 });
             }
 
             if remaining_gap == 0 {

@@ -673,8 +677,9 @@
                 del_text: None,
                 spans: Spans::default(),
                 runs,
                 wholesale: false,
+                group: None,
             }
         };
 
         // Upward side: rows appended to the END of hunk `hi`.
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/dispatch.rs</b> <code>(21kB: -1 +3)</code></summary>

```diff
@@ -20,9 +20,11 @@
         }
         match cmd {
             TuiCommand::Quit => self.should_quit = true,
             TuiCommand::Dismiss => {
-                if self.file_finder.is_some() {
+                if !self.num_buffer.is_empty() {
+                    self.num_buffer.clear();
+                } else if self.file_finder.is_some() {
                     self.cancel_file_finder();
                 } else if self.note_draft.is_some() || self.note_editor.is_some() {
                     self.note_draft = None;
                     self.note_editor = None;
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/flat/tests.rs</b> <code>(18kB: -0 +4)</code></summary>

```diff
@@ -129,8 +129,9 @@
                 del_text: None,
                 spans: Default::default(),
                 runs: Vec::new(),
                 wholesale: false,
+                group: None,
             }],
         }],
         raw_hunks: Vec::new(),
         counts: FileCounts {

@@ -481,8 +482,9 @@
             del_text: None,
             spans: Default::default(),
             runs: vec![],
             wholesale: false,
+            group: None,
         });
     }
     for old in 107..=111 {
         h0_rows.push(OutputRow {

@@ -494,8 +496,9 @@
             del_text: None,
             spans: Default::default(),
             runs: vec![],
             wholesale: false,
+            group: None,
         });
     }
     let h0 = OutputHunk {
         old_start: 1,

@@ -517,8 +520,9 @@
             del_text: None,
             spans: Default::default(),
             runs: vec![],
             wholesale: false,
+            group: None,
         });
     }
     let h1 = OutputHunk {
         old_start: 283,
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/navigation/tests.rs</b> <code>(37kB: -0 +1)</code></summary>

```diff
@@ -951,8 +951,9 @@
                     del_text: None,
                     spans: Default::default(),
                     runs: Vec::new(),
                     wholesale: false,
+                    group: None,
                 }],
             }],
             raw_hunks: Vec::new(),
             counts: FileCounts {
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/render.rs</b> <code>(41kB: -1 +2)</code></summary>

```diff
@@ -557,9 +557,9 @@
             .into_iter()
             .map(|l| crate::view::ansi_to_ratatui_line(&l))
             .collect();
         let diff_bg = crate::view::to_color(self.theme.palette.bg_base);
-        let diff_fg = crate::view::to_color(self.theme.palette.ctx_fg);
+        let diff_fg = crate::view::to_color(self.theme.palette.syntax_text);
         f.render_widget(
             Paragraph::new(paragraph_lines).style(Style::default().fg(diff_fg).bg(diff_bg)),
             diff_area,
         );

@@ -881,8 +881,9 @@
                         let pfx = if s_idx == 0 {
                             crate::render::styled_prefix(
                                 r.kind,
                                 r.mov_side,
+                                r.group,
                                 r.new_line,
                                 r.old_line,
                                 &r.runs,
                                 in_hunk_extent,
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/event.rs</b> <code>(13kB ➞ 14kB: -2 +16)</code></summary>

```diff
@@ -162,10 +162,24 @@
         | (KeyModifiers::CONTROL, KeyCode::Char('b')) => {
             state.execute(TuiCommand::PageUp);
         }
         (KeyModifiers::NONE, KeyCode::Char(c @ '0'..='9')) => {
+            if c == '0' && state.num_buffer.is_empty() {
+                state.col_offset = 0;
+            } else {
-            state.num_buffer.push(c);
+                state.num_buffer.push(c);
-        }
+            }
+        }
+        (KeyModifiers::NONE, KeyCode::Backspace) => {
+            if !state.num_buffer.is_empty() {
+                state.num_buffer.pop();
+                if state.num_buffer.is_empty() {
+                    state.execute(TuiCommand::Dismiss);
+                }
+            } else {
+                state.execute(TuiCommand::Dismiss);
+            }
+        }
         (KeyModifiers::NONE, KeyCode::Home) | (KeyModifiers::NONE, KeyCode::Char('g')) => {
             if !state.num_buffer.is_empty() {
                 let line = state.num_buffer.parse::<u32>().ok();
                 state.num_buffer.clear();
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/event/tests.rs</b> <code>(26kB ➞ 28kB: -0 +57)</code></summary>

```diff
@@ -460,8 +460,65 @@
     );
     assert_eq!(s.num_buffer, "");
     let cur_row = s.current_flat_row().expect("cur row");
     assert_eq!(s.flat_row_coord(cur_row), Some(1026));
+
+    // '0' with empty buffer resets col_offset to 0 without buffering
+    s.col_offset = 12;
+    handle_event(
+        &mut s,
+        Event::Key(KeyEvent::new(KeyCode::Char('0'), KeyModifiers::NONE)),
+    );
+    assert_eq!(s.col_offset, 0);
+    assert_eq!(s.num_buffer, "");
+
+    // Backspace removes trailing digits from num_buffer
+    handle_event(
+        &mut s,
+        Event::Key(KeyEvent::new(KeyCode::Char('4'), KeyModifiers::NONE)),
+    );
+    handle_event(
+        &mut s,
+        Event::Key(KeyEvent::new(KeyCode::Char('2'), KeyModifiers::NONE)),
+    );
+    assert_eq!(s.num_buffer, "42");
+    handle_event(
+        &mut s,
+        Event::Key(KeyEvent::new(KeyCode::Backspace, KeyModifiers::NONE)),
+    );
+    assert_eq!(s.num_buffer, "4");
+
+    // Backspace on last digit empties buffer and triggers Dismiss
+    handle_event(
+        &mut s,
+        Event::Key(KeyEvent::new(KeyCode::Backspace, KeyModifiers::NONE)),
+    );
+    assert_eq!(s.num_buffer, "");
+
+    // Esc clears the buffer
+    handle_event(
+        &mut s,
+        Event::Key(KeyEvent::new(KeyCode::Char('9'), KeyModifiers::NONE)),
+    );
+    assert_eq!(s.num_buffer, "9");
+    handle_event(
+        &mut s,
+        Event::Key(KeyEvent::new(KeyCode::Esc, KeyModifiers::NONE)),
+    );
+    assert_eq!(s.num_buffer, "");
+
+    // Backspace with empty buffer acts as Dismiss (e.g. cancels active
+    // selection)
+    s.start_or_confirm_selection();
+    assert!(s.anchor.is_some());
+    handle_event(
+        &mut s,
+        Event::Key(KeyEvent::new(KeyCode::Backspace, KeyModifiers::NONE)),
+    );
+    assert!(
+        s.anchor.is_none(),
+        "Backspace on empty buffer must dismiss selection"
+    );
 }
 
 #[test]
 fn test_tab_and_backtab_file_navigation() {
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/diff_grid/tests.rs</b> <code>(27kB: -0 +2)</code></summary>

```diff
@@ -319,8 +319,9 @@
         del_text: None,
         spans: Default::default(),
         runs: Vec::new(),
         wholesale: false,
+        group: None,
     };
     let mut h = OutputHunk {
         old_start: 85,
         old_count: 3,

@@ -454,8 +455,9 @@
         del_text: None,
         spans: Default::default(),
         runs: Vec::new(),
         wholesale: false,
+        group: None,
     };
     let h = OutputHunk {
         old_start: 1,
         old_count: 5,
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/header/tests.rs</b> <code>(48kB ➞ 49kB: -0 +1)</code></summary>

```diff
@@ -1387,8 +1387,9 @@
         del_text: None,
         spans: Default::default(),
         runs: vec![],
         wholesale: false,
+        group: None,
     };
     let _ = MovSide::Tgt;
     let file = OutputFile {
         path: "AGENTS.md".to_string(),
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/modals.rs</b> <code>(32kB: -2 +2)</code></summary>

```diff
@@ -375,9 +375,9 @@
         } else {
             let text_cols = width.saturating_sub(6).max(1);
             for r in f.rows.iter().take(remaining) {
                 let pfx = styled_prefix(
-                    r.kind, r.mov_side, r.new_line, r.old_line, &r.runs, true, theme,
+                    r.kind, r.mov_side, r.group, r.new_line, r.old_line, &r.runs, true, theme,
                 );
                 let rendered_row = render_row_segment(
                     &r.text,
                     r.del_text.as_deref(),

@@ -591,9 +591,9 @@
             )));
         } else {
             for r in file.rows.iter().take(max_preview_rows) {
                 let pfx = styled_prefix(
-                    r.kind, r.mov_side, r.new_line, r.old_line, &r.runs, true, theme,
+                    r.kind, r.mov_side, r.group, r.new_line, r.old_line, &r.runs, true, theme,
                 );
                 let rendered_row = render_row_segment(
                     &r.text,
                     r.del_text.as_deref(),
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/modals/tests.rs</b> <code>(24kB: -0 +1)</code></summary>

```diff
@@ -121,8 +121,9 @@
         del_text: None,
         spans: crate::core::parse::Spans::default(),
         runs: vec![],
         wholesale: false,
+        group: None,
     }
 }
 
 fn sample_finder_output() -> PipelineOutput {
```

</details>

<details open>
<summary><b>crates/diffuse/src/main_tests.rs</b> <code>(4kB ➞ 4.3kB: -0 +6)</code></summary>

```diff
@@ -92,18 +92,22 @@
     assert!(!enabled);
     assert!(!yansi::is_enabled());
 }
 
+static ENV_MUTEX: std::sync::Mutex<()> = std::sync::Mutex::new(());
+
 #[test]
 fn test_init_color_mode_auto_default() {
+    let _guard = ENV_MUTEX.lock().unwrap();
     unsafe { env::remove_var("NO_COLOR") };
     let enabled = super::init_color_mode("auto", false);
     assert!(enabled);
     assert!(yansi::is_enabled());
 }
 
 #[test]
 fn test_init_color_mode_auto_with_no_color_env() {
+    let _guard = ENV_MUTEX.lock().unwrap();
     unsafe { env::set_var("NO_COLOR", "1") };
     let enabled = super::init_color_mode("auto", false);
     assert!(!enabled);
     assert!(!yansi::is_enabled());

@@ -124,8 +128,9 @@
 }
 
 #[test]
 fn test_resolve_theme_prefers_cli_flag() {
+    let _guard = ENV_MUTEX.lock().unwrap();
     unsafe { env::remove_var("DIFFUSE_THEME") };
     assert_eq!(super::resolve_theme(Some("dark")), DiffuseTheme::DEFAULT);
     assert_eq!(super::resolve_theme(Some("light")), DiffuseTheme::LIGHT);
     let auto_theme = super::resolve_theme(Some("auto"));

@@ -134,8 +139,9 @@
 }
 
 #[test]
 fn test_resolve_theme_falls_back_on_unknown_name() {
+    let _guard = ENV_MUTEX.lock().unwrap();
     unsafe { env::remove_var("DIFFUSE_THEME") };
     assert_eq!(
         super::resolve_theme(Some("bogus-theme")),
         DiffuseTheme::DEFAULT
```

</details>

<details open>
<summary><b>crates/diffuse/tests/golden.rs</b> <code>(51kB: -0 +3)</code></summary>

```diff
@@ -1037,8 +1037,11 @@
     (fixture, output)
 }
 
 fn run_bin_leg(name: &str, min: usize) {
+    if std::env::var("GEN_GOLDEN").is_ok() || std::env::var("UPDATE_WIRE").is_ok() {
+        return;
+    }
     let fixture = load_fixture(name);
     let input = serde_json::to_vec(fixture.as_ref()).expect("serialize fixture");
     let mut child = Command::new(env!("CARGO_BIN_EXE_diffuse"))
         .arg("--jsonl")
```

</details>
