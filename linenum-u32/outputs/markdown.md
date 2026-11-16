### Diff Summary

**26 files changed**: **-1220** deletions, **+1108** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `CODE_STYLE.md` | `9kB +156B` | -1 | +1 |
| `crates/diffuse-core/src/apply.rs` | `10kB +384B` | -6 | +18 |
| `crates/diffuse-core/src/cluster.rs` | `9kB +90B` | -3 | +5 |
| `crates/diffuse-core/src/collapse.rs` | `86kB −0.7kB` | -114 | +103 |
| `crates/diffuse-core/src/counts.rs` | `6kB +50B` | -4 | +4 |
| `crates/diffuse-core/src/merge.rs` | `17kB +193B` | -11 | +20 |
| `crates/diffuse-core/src/moves.rs` | `5kB −11B` | -16 | +18 |
| `crates/diffuse-core/src/old_content.rs` | `7kB +66B` | -6 | +8 |
| `crates/diffuse-core/src/parse.rs` | `32kB +3kB` | -188 | +305 |
| `crates/diffuse-core/src/pipeline.rs` | `54kB +17B` | -41 | +52 |
| `crates/diffuse-core/src/shift.rs` | `16kB −163B` | -18 | +18 |
| `crates/diffuse-core/src/visible.rs` | `1.3kB +57B` | -3 | +6 |
| `crates/diffuse-core/src/wire.rs` | `59kB +265B` | -42 | +60 |
| `crates/diffuse-core/src/apply/tests.rs` | `2.4kB −268B` | -13 | +7 |
| `crates/diffuse-core/src/cluster/dp.rs` | `125kB +72B` | -27 | +28 |
| `crates/diffuse-core/src/cluster/pairing.rs` | `29kB +49B` | -10 | +10 |
| `crates/diffuse-core/src/cluster/tests.rs` | `105kB −7kB` | -416 | +204 |
| `crates/diffuse-core/src/collapse/tests.rs` | `88kB −337B` | -59 | +50 |
| `crates/diffuse-core/src/counts/tests.rs` | `4.3kB −55B` | -3 | +3 |
| `crates/diffuse-core/src/lcs/tests.rs` | `37kB −221B` | -12 | +5 |
| `crates/diffuse-core/src/merge/tests.rs` | `27kB −0.6kB` | -53 | +37 |
| `crates/diffuse-core/src/moves/tests.rs` | `11kB −55B` | -3 | +3 |
| `crates/diffuse-core/src/parse/tests.rs` | `9kB +1.9kB` | -5 | +68 |
| `crates/diffuse-core/src/pipeline/tests.rs` | `88kB −398B` | -25 | +13 |
| `crates/diffuse-core/src/shift/tests.rs` | `11kB −2.4kB` | -126 | +58 |
| `crates/diffuse-core/src/visible/tests.rs` | `1kB −337B` | -15 | +4 |

<details open>
<summary><b>CODE_STYLE.md</b> <code>(9kB +156B: -1 +1)</code></summary>

```diff
@@ -135,9 +135,9 @@
 - `Row::MovTgt(add_line)`
 
 ### Safe coordinate and line types
 
-`LineNum = NonZero<u32>` represents 1-based source file line numbers.
+1-based source file line numbers are represented as primitive `u32` with Design-by-Contract non-zero preconditions enforced at row constructors (`DelLine::new`, `AddLine::new`, `CtxLine::new`, `Row::aux_add`, `Row::aux_del`).
 
 ### Struct constructors and initialization
 
 - Provide `Type::new(...)` for primary constructors and `Type::with_<feature>(...)` for specialized variants (for example, `AddLine::with_donor(...)`, `AddLine::with_spans(...)`).
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/apply.rs</b> <code>(10kB +384B: -6 +18)</code></summary>

```diff
@@ -132,12 +132,16 @@
                     }
                     new_lines.push(ctx_line.text.clone());
                     cursor += 1;
                 }
-                Row::Add(add_line) | Row::MovTgt(add_line) => {
+                Row::Add(add_line)
+                | Row::MovTgt { line: add_line, .. }
+                | Row::AuxAdd { line: add_line, .. } => {
                     new_lines.push(add_line.text.clone());
                 }
-                Row::Del(del_line) | Row::MovSrc(del_line) => {
+                Row::Del(del_line)
+                | Row::MovSrc { line: del_line, .. }
+                | Row::AuxDel { line: del_line, .. } => {
                     if cursor < out.len() {
                         assert_eq!(
                             &out[cursor],
                             &del_line.text,

@@ -148,9 +152,11 @@
                         );
                     }
                     cursor += 1;
                 }
-                Row::Mod { old_line, new_line } => {
+                Row::Mod {
+                    old_line, new_line, ..
+                } => {
                     if cursor < out.len() {
                         assert_eq!(
                             &out[cursor],
                             &old_line.text,

@@ -201,12 +207,16 @@
                 }
                 out.push(ctx_line.text.clone());
                 cursor += 1;
             }
-            Row::Add(add_line) | Row::MovTgt(add_line) => {
+            Row::Add(add_line)
+            | Row::MovTgt { line: add_line, .. }
+            | Row::AuxAdd { line: add_line, .. } => {
                 out.push(add_line.text.clone());
             }
-            Row::Del(del_line) | Row::MovSrc(del_line) => {
+            Row::Del(del_line)
+            | Row::MovSrc { line: del_line, .. }
+            | Row::AuxDel { line: del_line, .. } => {
                 if cursor < old.len() {
                     assert_eq!(
                         &old[cursor],
                         &del_line.text,

@@ -215,9 +225,11 @@
                     );
                 }
                 cursor += 1;
             }
-            Row::Mod { old_line, new_line } => {
+            Row::Mod {
+                old_line, new_line, ..
+            } => {
                 if cursor < old.len() {
                     assert_eq!(
                         &old[cursor],
                         &old_line.text,
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/cluster.rs</b> <code>(9kB +90B: -3 +5)</code></summary>

```diff
@@ -172,11 +172,13 @@
             }
             let row = &hunk.rows[i];
 
             match row {
-                Row::Del(_) | Row::MovSrc(_) => old_rows.push(row.clone()),
-                Row::Add(_) | Row::MovTgt(_) => new_rows.push(row.clone()),
-                Row::Mod { old_line, new_line } => {
+                Row::Del(_) | Row::MovSrc { .. } | Row::AuxDel { .. } => old_rows.push(row.clone()),
+                Row::Add(_) | Row::MovTgt { .. } | Row::AuxAdd { .. } => new_rows.push(row.clone()),
+                Row::Mod {
+                    old_line, new_line, ..
+                } => {
                     old_rows.push(Row::Del(old_line.clone()));
                     new_rows.push(Row::Add(new_line.clone()));
                 }
                 Row::Ctx(_) | Row::Sep(_) => {}
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/collapse.rs</b> <code>(86kB −0.7kB: -114 +103)</code></summary>

```diff
@@ -281,16 +281,16 @@
 pub struct AssembledMods {
     pub out: Vec<Row>,
     pub kept_dels: Vec<usize>,
     pub pure_adds: Vec<usize>,
-    pub add_spans: FxHashMap<usize, (Spans, String)>,
+    pub add_spans: FxHashMap<usize, Spans>,
     pub add_groups: FxHashMap<usize, RowGroup>,
     pub add_runs: FxHashMap<usize, Vec<(RunKind, String)>>,
 }
 
 /// Per paired del row: donor text, first del number, word spans, and the
 /// profiled-tape merged runs handed from assemble to render.
-type PrecomputedPair = (String, crate::parse::LineNum, Spans, Vec<(RunKind, String)>);
+type PrecomputedPair = (String, u32, Spans, Vec<(RunKind, String)>);
 
 /// Context holding all pairing maps and sets for assembly.
 pub struct PairingContext<'a> {
     pub pair_of: &'a FxHashMap<usize, usize>,

@@ -375,14 +375,16 @@
     crate::ensure!(
         res.iter().all(|r| match r {
             Row::Mod {
                 old_line, new_line, ..
-            } => old_line.num.get() > 0 && new_line.num.get() > 0,
-            Row::Ctx(c) => c.old_pos.get() > 0 && c.new_pos.get() > 0,
-            Row::Add(a) => a.num.get() > 0,
-            Row::Del(d) => d.num.get() > 0,
-            Row::MovSrc(d) => d.num.get() > 0,
-            Row::MovTgt(a) => a.num.get() > 0,
+            } => old_line.num > 0 && new_line.num > 0,
+            Row::Ctx(c) => c.old_pos > 0 && c.new_pos > 0,
+            Row::Add(a) => a.num > 0,
+            Row::Del(d) => d.num > 0,
+            Row::MovSrc { line, .. } => line.num > 0,
+            Row::MovTgt { line, .. } => line.num > 0,
+            Row::AuxDel { line, .. } => line.num > 0,
+            Row::AuxAdd { line, .. } => line.num > 0,
             Row::Sep(_) => true,
         }),
         "All collapsed rows must have valid, non-zero line coordinates"
     );

@@ -567,9 +569,9 @@
 ) -> AssembledMods {
     let mut out: Vec<Row> = Vec::new();
     let mut kept_dels: Vec<usize> = Vec::new();
     let mut pure_adds: Vec<usize> = Vec::new();
-    let mut add_spans: FxHashMap<usize, (Spans, String)> = FxHashMap::default();
+    let mut add_spans: FxHashMap<usize, Spans> = FxHashMap::default();
     let mut add_groups: FxHashMap<usize, RowGroup> = FxHashMap::default();
     let mut add_runs: FxHashMap<usize, Vec<(RunKind, String)>> = FxHashMap::default();
 
     let mut collapse_absorbed_dels: FxHashSet<usize> = FxHashSet::default();

@@ -612,11 +614,11 @@
         FxHashMap::default()
     };
 
     for (ri, r) in h.rows.iter().enumerate() {
-        if matches!(r, Row::MovTgt(_)) {
+        if matches!(r, Row::MovTgt { .. }) {
             out.push(r.clone());
-        } else if matches!(r, Row::MovSrc(_)) {
+        } else if matches!(r, Row::MovSrc { .. }) {
             kept_dels.push(ri);
         } else if matches!(r, Row::Add(_)) {
             if ctx.pair_of.contains_key(&ri) {
                 continue;

@@ -866,9 +868,9 @@
                 (moved, full_adds, full_runs)
             };
             let mut anchor_group = None;
             let actually_moved = if !next_adds.is_empty() {
-                let anchor_num = add.new_line_num().unwrap().get();
+                let anchor_num = add.new_line_num().unwrap();
                 anchor_group = Some(RowGroup::Anchor);
 
                 if let Some(full_adds) = full_adds {
                     let full_add_texts: Vec<&str> =

@@ -903,9 +905,9 @@
                             del: Vec::new(),
                             add: add_ranges,
                         };
                         add_runs.insert(nxt_i, line_runs);
-                        add_spans.insert(nxt_i, (donor, del_text.clone()));
+                        add_spans.insert(nxt_i, donor);
                     }
                     runs = anchor_runs;
                     aux_moved_ranges
                 } else {

@@ -972,15 +974,15 @@
                             has_content
                         };
                         if is_opening_row && !del_text.trim_end().ends_with(nxt_trim) {
                             let text_len = add_nxt.text().chars().count();
-                            if text_len > 0 {
-                                let spans = Spans {
-                                    del: Vec::new(),
-                                    add: vec![(0, text_len)],
-                                };
-                                add_spans.insert(nxt_i, (spans, del_text.clone()));
-                            }
+                            let spans = Spans {
+                                del: Vec::new(),
+                                add: vec![(0, text_len)],
+                            };
+                            add_spans.insert(nxt_i, spans);
+                            add_runs
+                                .insert(nxt_i, vec![(RunKind::Add, add_nxt.text().to_string())]);
                         } else if has_common_tokens || is_closing_row || is_opening_row {
                             let indent_len = add_nxt
                                 .text()
                                 .chars()

@@ -1069,15 +1071,15 @@
                                 claims,
                             });
                         } else {
                             let text_len = add_nxt.text().chars().count();
-                            if text_len > 0 {
-                                let spans = Spans {
-                                    del: Vec::new(),
-                                    add: vec![(0, text_len)],
-                                };
-                                add_spans.insert(nxt_i, (spans, del_text.clone()));
-                            }
+                            let spans = Spans {
+                                del: Vec::new(),
+                                add: vec![(0, text_len)],
+                            };
+                            add_spans.insert(nxt_i, spans);
+                            add_runs
+                                .insert(nxt_i, vec![(RunKind::Add, add_nxt.text().to_string())]);
                         }
                     }
 
                     // Verbatim-block demotion (profiled display only — the

@@ -1517,22 +1519,25 @@
                         }
                         let dels = attached_dels.remove(&p.nxt_i).unwrap_or_default();
                         let aux_runs = build_aux_runs(&p.aux_chars, &p.donor.add, &dels);
                         add_runs.insert(p.nxt_i, aux_runs);
-                        add_spans.insert(p.nxt_i, (p.donor, del_text.clone()));
+                        add_spans.insert(p.nxt_i, p.donor);
                     }
                     actually_consumed
                 }
             } else {
                 moved
             };
 
-            let mut old_line = DelLine::new(first_old_num, del_text);
-            old_line.group = anchor_group;
-            let mut new_line = AddLine::with_spans(add.new_line_num().unwrap(), add.text(), spans)
-                .with_cached_runs(relabel_moved_runs(runs, &actually_moved));
-            new_line.group = anchor_group;
-            let mod_row = Row::Mod { old_line, new_line };
+            let old_line = DelLine::new(first_old_num, del_text);
+            let new_line = AddLine::new(add.new_line_num().unwrap(), add.text());
+            let mod_row = Row::Mod {
+                old_line,
+                new_line,
+                spans,
+                cached_runs: relabel_moved_runs(runs, &actually_moved),
+                is_anchor: anchor_group == Some(RowGroup::Anchor),
+            };
             out.push(mod_row);
         } else if collapse_absorbed_dels.contains(&ri) {
             continue;
         } else {

@@ -1559,9 +1564,9 @@
     /// keeping the visible row stream contiguous.
     pub reflow_ctx: Vec<Row>,
 }
 
-use crate::parse::{CtxLine, LineNum};
+use crate::parse::CtxLine;
 
 /// Pass 3: Filter verbatim reflow dels and adds.
 pub fn pass_filter_reflows(
     h: &Hunk,

@@ -1608,28 +1613,33 @@
             if h.rows[di].text() == a.text() {
                 used_dels.insert(di);
                 used_adds.insert(ai);
                 reflow_ctx.push(Row::Ctx(CtxLine::new(
-                    h.rows[di].old_line_num().unwrap_or(LineNum::MIN),
-                    a.new_line_num().unwrap_or(LineNum::MIN),
+                    h.rows[di].old_line().expect("old line must be present"),
+                    a.new_line().expect("new line must be present"),
                     a.text().to_string(),
                 )));
                 break;
             } else if h.rows[di].text().trim() == at {
                 used_dels.insert(di);
                 used_adds.insert(ai);
-                let spans =
-                    crate::lcs::word_spans_with_profile(h.rows[di].text(), a.text(), profile);
+                let (spans, runs) = crate::lcs::word_spans_and_runs_with_profile(
+                    h.rows[di].text(),
+                    a.text(),
+                    profile,
+                );
                 reflow_ctx.push(Row::Mod {
                     old_line: crate::parse::DelLine::new(
-                        h.rows[di].old_line_num().unwrap_or(LineNum::MIN),
+                        h.rows[di].old_line().expect("old line must be present"),
                         h.rows[di].text().to_string(),
                     ),
-                    new_line: crate::parse::AddLine::with_spans(
-                        a.new_line_num().unwrap_or(LineNum::MIN),
+                    new_line: crate::parse::AddLine::new(
+                        a.new_line().expect("new line must be present"),
                         a.text(),
-                        spans,
                     ),
+                    spans,
+                    cached_runs: runs,
+                    is_anchor: false,
                 });
                 break;
             }
         }

@@ -1650,17 +1660,8 @@
         .copied()
         .filter(|ai| {
             let a = &h.rows[*ai];
             if a.is_moved() {
-                if a.del_text().is_some_and(|dt| dt != a.text()) {
-                    return true;
-                }
-                // A local same-position move (old line == new line) is an
-                // invisible reshuffle; true moves across
-                // different line numbers survive as Row::Mov.
-                if a.old_line().is_some() && a.old_line() == a.new_line() {
-                    return false;
-                }
                 return true;
             }
             !used_adds.contains(ai)
         })

@@ -1677,9 +1678,9 @@
 pub fn pass_sort_ordered_walk(
     h: &Hunk,
     out: Vec<Row>,
     reflow: ReflowFilter,
-    add_spans: &FxHashMap<usize, (Spans, String)>,
+    add_spans: &FxHashMap<usize, Spans>,
     add_groups: &FxHashMap<usize, RowGroup>,
     add_runs: &FxHashMap<usize, Vec<(RunKind, String)>>,
 ) -> Vec<Row> {
     let mut anchor_of: FxHashMap<usize, usize> = FxHashMap::default();

@@ -1748,65 +1749,50 @@
             }
         };
         let row = match d {
             Row::Del(del_line) => {
-                let mut line = del_line.clone();
-                if line.group.is_none()
-                    && let Some(grp) = anchor_group
-                {
-                    line.group = Some(grp);
+                if let Some(RowGroup::Aux { anchor }) = anchor_group {
+                    Row::AuxDel {
+                        anchor,
+                        line: del_line.clone(),
+                        spans: Spans::default(),
+                        cached_runs: vec![(RunKind::Del, del_line.text.clone())],
+                    }
+                } else {
+                    Row::Del(del_line.clone())
                 }
-                Row::Del(line)
             }
             other => other.clone(),
         };
         keyed.push((row, key));
     }
     for &ai in &reflow.kept_adds {
         let a = match &h.rows[ai] {
             Row::Add(add_line) => {
-                let mut line = if let Some((spans, del_text)) = add_spans.get(&ai) {
-                    let mut a = AddLine::with_donor(
-                        add_line.num,
-                        add_line.text.clone(),
-                        del_text.clone(),
-                        spans.clone(),
-                    );
-                    if let Some(runs) = add_runs.get(&ai) {
-                        a.cached_runs = runs.clone();
+                if let Some(&RowGroup::Aux { anchor }) = add_groups.get(&ai) {
+                    let spans = add_spans.get(&ai).cloned().unwrap_or_else(|| {
+                        if add_line.text.is_empty() {
+                            Spans {
+                                del: Vec::new(),
+                                add: vec![(0, 0)],
+                            }
+                        } else {
+                            Spans::default()
+                        }
+                    });
+                    let runs = add_runs
+                        .get(&ai)
+                        .cloned()
+                        .unwrap_or_else(|| vec![(RunKind::Add, add_line.text.clone())]);
+                    Row::AuxAdd {
+                        anchor,
+                        line: add_line.clone(),
+                        spans,
+                        cached_runs: runs,
                     }
-                    a
                 } else {
-                    let mut a = add_line.clone();
-                    if let Some(runs) = add_runs.get(&ai) {
-                        a.cached_runs = runs.clone();
-                    }
-                    a
-                };
-                if let Some(&grp) = add_groups.get(&ai) {
-                    line.group = Some(grp);
+                    Row::Add(add_line.clone())
                 }
-                Row::Add(line)
-            }
-            Row::MovTgt(new_line) => {
-                let mut line = if let Some((spans, _)) = add_spans.get(&ai) {
-                    let mut a =
-                        AddLine::with_spans(new_line.num, new_line.text.clone(), spans.clone());
-                    if let Some(runs) = add_runs.get(&ai) {
-                        a.cached_runs = runs.clone();
-                    }
-                    a
-                } else {
-                    let mut a = new_line.clone();
-                    if let Some(runs) = add_runs.get(&ai) {
-                        a.cached_runs = runs.clone();
-                    }
-                    a
-                };
-                if let Some(&grp) = add_groups.get(&ai) {
-                    line.group = Some(grp);
-                }
-                Row::MovTgt(line)
             }
             _ => h.rows[ai].clone(),
         };
         let key = (h.rows[ai].new_line().unwrap_or(0), 1.0);

@@ -1899,9 +1885,9 @@
     }
 
     for (&anchor_num, &anchor_idx) in &anchors {
         let anchor_row = &rows[anchor_idx];
-        if anchor_row.del_text().is_none() {
+        if anchor_row.old_text().is_none() {
             continue;
         }
 
         let mut group_rows: Vec<&Row> = Vec::new();

@@ -1919,18 +1905,18 @@
         }
 
         let aux_adds: Vec<&&Row> = group_rows
             .iter()
-            .filter(|r| matches!(r, Row::Add(_)))
+            .filter(|r| matches!(r, Row::AuxAdd { .. }))
             .collect();
         let has_aux_dels = group_rows
             .iter()
-            .any(|r| matches!(r, Row::Del(_) | Row::MovSrc(_)));
+            .any(|r| matches!(r, Row::AuxDel { .. } | Row::MovSrc { .. }));
 
         if !aux_adds.is_empty() && !has_aux_dels {
             let is_import = profile.is_some_and(|p| {
                 anchor_row
-                    .del_text()
+                    .old_text()
                     .is_some_and(|dt| p.is_import_statement(dt))
             });
 
             let anchor_moved_src: String = merged_runs(anchor_row)

@@ -1960,9 +1946,9 @@
                                 .into_iter()
                                 .filter(|run| run.kind == RunKind::Ctx)
                                 .map(|run| run.text),
                         );
-                    } else if matches!(r, Row::Add(_)) {
+                    } else if matches!(r, Row::AuxAdd { .. }) {
                         reconstructed_old.extend(
                             merged_runs(r)
                                 .into_iter()
                                 .filter(|run| {

@@ -2000,9 +1986,12 @@
             }
 
             // 3. Suffix aux add line numbers strictly ascending
             let mut last_aux_line = None;
-            for aux in group_rows.iter().filter(|r| matches!(r, Row::Add(_))) {
+            for aux in group_rows
+                .iter()
+                .filter(|r| matches!(r, Row::AuxAdd { .. }))
+            {
                 if let Some(nl) = aux.new_line() {
                     if let Some(prev) = last_aux_line
                         && nl <= prev
                     {

@@ -2022,9 +2011,9 @@
             .iter()
             .enumerate()
             .filter(|(_, r)| {
                 matches!(r.group(), Some(RowGroup::Aux { anchor }) if anchor == anchor_num)
-                    && matches!(r, Row::Add(_) | Row::MovTgt(_))
+                    && matches!(r, Row::AuxAdd { .. } | Row::MovTgt { .. })
             })
             .map(|(i, _)| i)
             .collect();
 
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/counts.rs</b> <code>(6kB +50B: -4 +4)</code></summary>

```diff
@@ -165,13 +165,13 @@
     let mut movs = 0usize;
     for h in &f.hunks {
         for r in &h.rows {
             match r {
-                Row::Add(_) => adds += 1,
-                Row::Del(_) => dels += 1,
+                Row::Add(_) | Row::AuxAdd { .. } => adds += 1,
+                Row::Del(_) | Row::AuxDel { .. } => dels += 1,
                 Row::Mod { .. } => mods += 1,
-                Row::MovTgt(_) => movs += 1,
-                Row::MovSrc(_) | Row::Ctx(_) | Row::Sep(_) => {}
+                Row::MovTgt { .. } => movs += 1,
+                Row::MovSrc { .. } | Row::Ctx(_) | Row::Sep(_) => {}
             }
         }
     }
     let counts = FileCounts {
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/merge.rs</b> <code>(17kB +193B: -11 +20)</code></summary>

```diff
@@ -6,9 +6,9 @@
 use std::{slice, str};
 
 use crate::{
     lcs::char_slice,
-    parse::{Row, RowGroup, Spans},
+    parse::{Row, Spans},
 };
 
 /// The semantic classification of a token run in a diff row.
 #[derive(Clone, Copy, PartialEq, Eq, Debug)]

@@ -155,17 +155,17 @@
 
 /// True when a Row::Mod is a wholesale replacement (completely struck out and
 /// re-added).
 pub fn is_wholesale_replacement(r: &Row) -> bool {
-    let Some(del_text) = r.del_text() else {
+    let Some(del_text) = r.old_text() else {
         return false;
     };
     let computed_spans;
     let spans = match r.spans() {
         Some(s)
             if !s.is_empty()
                 || del_text == r.text()
-                || matches!(r, Row::Add(_) | Row::MovTgt(_)) =>
+                || matches!(r, Row::Add(_) | Row::MovTgt { .. } | Row::AuxAdd { .. }) =>
         {
             s
         }
         _ => {

@@ -218,17 +218,29 @@
                 text: text.as_str(),
             })
             .collect();
     }
-    let Some(del_text) = r.del_text() else {
+    if matches!(r, Row::AuxAdd { .. }) {
+        return vec![Run {
+            kind: RunKind::Add,
+            text: r.text(),
+        }];
+    }
+    if matches!(r, Row::AuxDel { .. }) {
+        return vec![Run {
+            kind: RunKind::Del,
+            text: r.text(),
+        }];
+    }
+    let Some(del_text) = r.old_text() else {
         return Vec::new();
     };
     let computed_spans;
     let spans = match r.spans() {
         Some(s)
             if !s.is_empty()
                 || del_text == r.text()
-                || matches!(r, Row::Add(_) | Row::MovTgt(_)) =>
+                || matches!(r, Row::Add(_) | Row::MovTgt { .. } | Row::AuxAdd { .. }) =>
         {
             s
         }
         _ => {

@@ -249,9 +261,9 @@
     // the anchor donor moved in — mark it target. (Plain context would be
     // equally truthful; the mark lets renderers tell moved-in from merely
     // common, and completes the wire's account of the move whose source
     // half the anchor marks moved-out.) Genuine fills keep Add.
-    if matches!(r.group(), Some(RowGroup::Aux { .. })) && matches!(r, Row::Add(_)) {
+    if matches!(r, Row::AuxAdd { .. }) {
         return runs
             .into_iter()
             .map(|run| {
                 if run.kind == RunKind::Ctx {

@@ -393,17 +405,14 @@
 pub fn display_text_with_profile(
     r: &Row,
     profile: Option<&diffuse_syntax::profile::LangProfile>,
 ) -> String {
-    let use_merged = (matches!(r, Row::Mod { .. })
-        || r.is_moved()
-        || (matches!(r, Row::Add(_)) && r.del_text().is_some()))
-        && r.del_text().is_some();
+    let use_merged = matches!(r, Row::Mod { .. }) || !r.cached_runs().is_empty();
     if !use_merged {
         return r.text().to_string();
     }
     if is_wholesale_mod(r) {
-        return format!("{}{}", r.del_text().unwrap_or_default(), r.text());
+        return format!("{}{}", r.old_text().unwrap_or_default(), r.text());
     }
     merged_runs_with_profile(r, profile)
         .iter()
         .map(|x| x.text)
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/moves.rs</b> <code>(5kB −11B: -16 +18)</code></summary>

```diff
@@ -6,9 +6,12 @@
 use std::mem;
 
 use diffuse_algo::bipartite_matching::{BipartiteMatcher, HunkGridNeighborhood};
 
-use crate::parse::{AddLine, DiffFile, Row};
+use crate::{
+    lcs::word_spans_and_runs_with_profile,
+    parse::{DiffFile, Row, Spans},
+};
 
 /// Mark exact-content del/add pairs as *moved*: the same line at a new
 /// position (e.g. renumbered sections) — rendered muted and excluded from
 /// the change counts. Matching is greedy per file (a multiset of add texts).

@@ -123,34 +126,33 @@
         let add_line = match &f.hunks[ah].rows[ar] {
             Row::Add(a) => a.clone(),
             _ => continue,
         };
-        f.hunks[ah].rows[ar] = Row::MovTgt(AddLine::with_donor(
-            add_line.num,
-            &add_line.text,
-            &del_line.text,
-            add_line.spans.clone(),
-        ));
-        f.hunks[hi].rows[ri] = Row::MovSrc(del_line);
+        let (spans, cached_runs) = if del_line.text != add_line.text {
+            word_spans_and_runs_with_profile(&del_line.text, &add_line.text, profile)
+        } else {
+            (Spans::default(), Vec::new())
+        };
+        f.hunks[ah].rows[ar] = Row::MovTgt {
+            line: add_line,
+            spans,
+            cached_runs,
+        };
+        f.hunks[hi].rows[ri] = Row::mov_src(del_line);
         move_count += 1;
     }
 
     tracing::debug!(moves_count = move_count, "Moves marked");
 
     crate::ensure!(
         f.hunks.iter().flat_map(|h| &h.rows).all(|r| {
-            if let Row::MovTgt(a) = r {
-                // Verify any MovTgt with del_text has matching trimmed text.
-                if let Some(dt) = a.del_text.as_deref() {
-                    key(dt) == key(&a.text)
-                } else {
-                    true
-                }
+            if let Row::MovTgt { line, .. } = r {
+                r.text() == line.text
             } else {
                 true
             }
         }),
-        "Every Row::MovTgt must have matching trimmed text on old and new sides"
+        "Every Row::MovTgt must have matching line text"
     );
 }
 
 #[cfg(test)]
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/old_content.rs</b> <code>(7kB +66B: -6 +8)</code></summary>

```diff
@@ -96,18 +96,18 @@
         }
         for r in &h.rows {
             match r {
                 crate::parse::Row::Del(del) => {
-                    let num = del.num.get() as usize;
+                    let num = del.num as usize;
                     if num > 0 {
                         while out.len() < num {
                             out.push(String::new());
                         }
                         out[num - 1] = del.text.clone();
                     }
                 }
                 crate::parse::Row::Ctx(ctx) => {
-                    let num = ctx.old_pos.get() as usize;
+                    let num = ctx.old_pos as usize;
                     if num > 0 {
                         while out.len() < num {
                             out.push(String::new());
                         }

@@ -136,18 +136,18 @@
         }
         for r in &h.rows {
             match r {
                 crate::parse::Row::Add(add) => {
-                    let num = add.num.get() as usize;
+                    let num = add.num as usize;
                     if num > 0 {
                         while out.len() < num {
                             out.push(String::new());
                         }
                         out[num - 1] = add.text.clone();
                     }
                 }
                 crate::parse::Row::Ctx(ctx) => {
-                    let num = ctx.new_pos.get() as usize;
+                    let num = ctx.new_pos as usize;
                     if num > 0 {
                         while out.len() < num {
                             out.push(String::new());
                         }

@@ -155,10 +155,12 @@
                             out[num - 1] = ctx.text.clone();
                         }
                     }
                 }
-                crate::parse::Row::Mod { new_line, .. } | crate::parse::Row::MovTgt(new_line) => {
-                    let num = new_line.num.get() as usize;
+                crate::parse::Row::Mod { new_line, .. }
+                | crate::parse::Row::MovTgt { line: new_line, .. }
+                | crate::parse::Row::AuxAdd { line: new_line, .. } => {
+                    let num = new_line.num as usize;
                     if num > 0 {
                         while out.len() < num {
                             out.push(String::new());
                         }
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/parse.rs</b> <code>(32kB +3kB: -188 +305)</code></summary>

```diff
@@ -1,17 +1,12 @@
 //! Unified diff parsing and core AST data structures.
 //!
 //! Models the diff hierarchy: `DiffFile` -> `Hunk` -> `Row`.
 
-use std::num::NonZero;
-
 use serde::{Deserialize, Serialize};
 
 use crate::merge::RunKind;
 
-/// A 1-based source line number.
-pub type LineNum = NonZero<u32>;
-
 /// A diff row kind.
 #[derive(Clone, Copy, PartialEq, Eq, Debug, Serialize, Deserialize)]
 #[serde(rename_all = "lowercase")]
 pub enum RowKind {

@@ -48,118 +43,60 @@
 
 /// A line deletion: (`line_num`, text, moved).
 #[derive(Clone, PartialEq, Eq, Debug, Serialize, Deserialize)]
 pub struct DelLine {
-    pub num: LineNum,
+    pub num: u32,
     pub text: String,
-    #[serde(default, skip_serializing_if = "Option::is_none")]
-    pub group: Option<RowGroup>,
 }
 
 impl DelLine {
     #[inline]
-    pub fn new(num: LineNum, text: impl Into<String>) -> Self {
+    pub fn new(num: u32, text: impl Into<String>) -> Self {
+        crate::require!(num > 0, "line number must be non-zero (1-based)");
         Self {
             num,
             text: text.into(),
-            group: None,
         }
     }
-
-    #[inline]
-    pub fn with_group(mut self, group: Option<RowGroup>) -> Self {
-        self.group = group;
-        self
-    }
 }
 
-/// A line addition: (`line_num`, text, spans, optional donor `del_text`).
+/// A line addition: (`line_num`, text).
 #[derive(Clone, PartialEq, Eq, Debug, Serialize, Deserialize)]
 pub struct AddLine {
-    pub num: LineNum,
+    pub num: u32,
     pub text: String,
-    #[serde(default, skip_serializing_if = "Option::is_none")]
-    pub del_text: Option<String>,
-    #[serde(default, skip_serializing_if = "Spans::is_empty")]
-    pub spans: Spans,
-    #[serde(default, skip_serializing_if = "Option::is_none")]
-    pub group: Option<RowGroup>,
-    /// Merged runs from the same profiled tape as `spans` (render
-    /// unification: render consumes these instead of rebuilding its own
-    /// unprofiled tape, so runs can never contradict the spans' tape).
-    /// Never serialized: the wire contract carries spans only, and empty
-    /// means "legacy recompute on demand".
-    #[serde(skip)]
-    pub cached_runs: Vec<(RunKind, String)>,
 }
 
 impl AddLine {
     #[inline]
-    pub fn new(num: LineNum, text: impl Into<String>) -> Self {
+    pub fn new(num: u32, text: impl Into<String>) -> Self {
+        crate::require!(num > 0, "line number must be non-zero (1-based)");
         Self {
             num,
             text: text.into(),
-            del_text: None,
-            spans: Spans::default(),
-            group: None,
-            cached_runs: Vec::new(),
         }
     }
-
-    #[inline]
-    pub fn with_spans(num: LineNum, text: impl Into<String>, spans: Spans) -> Self {
-        Self {
-            num,
-            text: text.into(),
-            del_text: None,
-            spans,
-            group: None,
-            cached_runs: Vec::new(),
-        }
-    }
-
-    #[inline]
-    pub fn with_donor(
-        num: LineNum,
-        text: impl Into<String>,
-        del_text: impl Into<String>,
-        spans: Spans,
-    ) -> Self {
-        Self {
-            num,
-            text: text.into(),
-            del_text: Some(del_text.into()),
-            spans,
-            group: None,
-            cached_runs: Vec::new(),
-        }
-    }
-
-    #[inline]
-    pub fn with_group(mut self, group: Option<RowGroup>) -> Self {
-        self.group = group;
-        self
-    }
-
-    /// Attach the profiled-tape merged runs (see `cached_runs`).
-    #[inline]
-    pub fn with_cached_runs(mut self, runs: Vec<(RunKind, String)>) -> Self {
-        self.cached_runs = runs;
-        self
-    }
 }
 
 /// A context line: (`old_pos`, `new_pos`, text).
 #[derive(Clone, PartialEq, Eq, Debug, Serialize, Deserialize)]
 pub struct CtxLine {
-    pub old_pos: LineNum,
-    pub new_pos: LineNum,
+    pub old_pos: u32,
+    pub new_pos: u32,
     pub text: String,
 }
 
 impl CtxLine {
     #[inline]
-    pub fn new(old_pos: LineNum, new_pos: LineNum, text: impl Into<String>) -> Self {
+    pub fn new(old_pos: u32, new_pos: u32, text: impl Into<String>) -> Self {
+        crate::require!(
+            old_pos > 0,
+            "old_pos line number must be non-zero (1-based)"
+        );
+        crate::require!(
+            new_pos > 0,
+            "new_pos line number must be non-zero (1-based)"
+        );
         Self {
             old_pos,
             new_pos,
             text: text.into(),

@@ -176,11 +113,45 @@
     Add(AddLine),
     Mod {
         old_line: DelLine,
         new_line: AddLine,
+        #[serde(default, skip_serializing_if = "Spans::is_empty")]
+        spans: Spans,
+        #[serde(skip)]
+        cached_runs: Vec<(RunKind, String)>,
+        #[serde(default, skip_serializing_if = "std::ops::Not::not")]
+        is_anchor: bool,
+    },
+    MovSrc {
+        line: DelLine,
+        #[serde(default, skip_serializing_if = "Spans::is_empty")]
+        spans: Spans,
+        #[serde(skip)]
+        cached_runs: Vec<(RunKind, String)>,
+    },
+    MovTgt {
+        line: AddLine,
+        #[serde(default, skip_serializing_if = "Spans::is_empty")]
+        spans: Spans,
+        #[serde(skip)]
+        cached_runs: Vec<(RunKind, String)>,
+    },
+    AuxDel {
+        anchor: u32,
+        line: DelLine,
+        #[serde(default, skip_serializing_if = "Spans::is_empty")]
+        spans: Spans,
+        #[serde(skip)]
+        cached_runs: Vec<(RunKind, String)>,
+    },
+    AuxAdd {
+        anchor: u32,
+        line: AddLine,
+        #[serde(default, skip_serializing_if = "Spans::is_empty")]
+        spans: Spans,
+        #[serde(skip)]
+        cached_runs: Vec<(RunKind, String)>,
     },
-    MovSrc(DelLine),
-    MovTgt(AddLine),
     #[serde(skip_serializing)]
     Sep(String),
 }
 

@@ -215,98 +186,222 @@
     }
 }
 
 impl Row {
+    #[inline]
+    pub fn mod_row(old_line: DelLine, new_line: AddLine) -> Self {
+        Self::Mod {
+            old_line,
+            new_line,
+            spans: Spans::default(),
+            cached_runs: Vec::new(),
+            is_anchor: false,
+        }
+    }
+
+    #[inline]
+    pub fn mod_with_spans(old_line: DelLine, new_line: AddLine, spans: Spans) -> Self {
+        Self::Mod {
+            old_line,
+            new_line,
+            spans,
+            cached_runs: Vec::new(),
+            is_anchor: false,
+        }
+    }
+
+    #[inline]
+    pub fn mod_with_alignment(
+        old_line: DelLine,
+        new_line: AddLine,
+        spans: Spans,
+        cached_runs: Vec<(RunKind, String)>,
+    ) -> Self {
+        Self::Mod {
+            old_line,
+            new_line,
+            spans,
+            cached_runs,
+            is_anchor: false,
+        }
+    }
+
+    #[inline]
+    pub fn anchor_mod(
+        old_line: DelLine,
+        new_line: AddLine,
+        spans: Spans,
+        cached_runs: Vec<(RunKind, String)>,
+    ) -> Self {
+        Self::Mod {
+            old_line,
+            new_line,
+            spans,
+            cached_runs,
+            is_anchor: true,
+        }
+    }
+
+    #[inline]
+    pub fn mov_src(line: DelLine) -> Self {
+        Self::MovSrc {
+            line,
+            spans: Spans::default(),
+            cached_runs: Vec::new(),
+        }
+    }
+
+    #[inline]
+    pub fn mov_tgt(line: AddLine) -> Self {
+        Self::MovTgt {
+            line,
+            spans: Spans::default(),
+            cached_runs: Vec::new(),
+        }
+    }
+
+    #[inline]
+    pub fn aux_add(
+        anchor: u32,
+        line: AddLine,
+        spans: Spans,
+        cached_runs: Vec<(RunKind, String)>,
+    ) -> Self {
+        crate::require!(anchor > 0, "anchor line number must be non-zero (1-based)");
+        Self::AuxAdd {
+            anchor,
+            line,
+            spans,
+            cached_runs,
+        }
+    }
+
+    #[inline]
+    pub fn aux_del(
+        anchor: u32,
+        line: DelLine,
+        spans: Spans,
+        cached_runs: Vec<(RunKind, String)>,
+    ) -> Self {
+        crate::require!(anchor > 0, "anchor line number must be non-zero (1-based)");
+        Self::AuxDel {
+            anchor,
+            line,
+            spans,
+            cached_runs,
+        }
+    }
+
     #[inline]
     pub fn kind(&self) -> RowKind {
         match self {
             Row::Ctx(_) | Row::Sep(_) => RowKind::Ctx,
-            Row::Del(_) => RowKind::Del,
-            Row::Add(_) => RowKind::Add,
+            Row::Del(_) | Row::AuxDel { .. } => RowKind::Del,
+            Row::Add(_) | Row::AuxAdd { .. } => RowKind::Add,
             Row::Mod { .. } => RowKind::Mod,
-            Row::MovSrc(_) | Row::MovTgt(_) => RowKind::Mov,
+            Row::MovSrc { .. } | Row::MovTgt { .. } => RowKind::Mov,
         }
     }
 
     #[inline]
     pub fn text(&self) -> &str {
         match self {
             Row::Ctx(ctx_line) => &ctx_line.text,
-            Row::Del(del_line) | Row::MovSrc(del_line) => &del_line.text,
-            Row::Add(add_line) | Row::MovTgt(add_line) => &add_line.text,
+            Row::Del(del_line) => &del_line.text,
+            Row::Add(add_line) => &add_line.text,
             Row::Mod { new_line, .. } => &new_line.text,
+            Row::MovSrc { line, .. } => &line.text,
+            Row::MovTgt { line, .. } => &line.text,
+            Row::AuxDel { line, .. } => &line.text,
+            Row::AuxAdd { line, .. } => &line.text,
             Row::Sep(s) => s.as_str(),
         }
     }
 
     #[inline]
-    pub fn del_text(&self) -> Option<&str> {
+    pub fn old_text(&self) -> Option<&str> {
         match self {
             Row::Ctx(ctx_line) => Some(&ctx_line.text),
-            Row::Del(del_line) | Row::MovSrc(del_line) => Some(&del_line.text),
-            Row::Add(add_line) | Row::MovTgt(add_line) => add_line.del_text.as_deref(),
+            Row::Del(del_line) => Some(&del_line.text),
             Row::Mod { old_line, .. } => Some(&old_line.text),
-            Row::Sep(_) => None,
+            Row::MovSrc { line, .. } => Some(&line.text),
+            Row::AuxDel { line, .. } => Some(&line.text),
+            Row::Add(_) | Row::MovTgt { .. } | Row::AuxAdd { .. } | Row::Sep(_) => None,
         }
     }
 
     #[inline]
-    pub fn old_line_num(&self) -> Option<LineNum> {
+    pub fn new_text(&self) -> Option<&str> {
         match self {
-            Row::Ctx(ctx_line) => Some(ctx_line.old_pos),
-            Row::Del(del_line) | Row::MovSrc(del_line) => Some(del_line.num),
-            Row::Mod { old_line, .. } => Some(old_line.num),
-            Row::Add(_) | Row::MovTgt(_) | Row::Sep(_) => None,
-        }
-    }
-
-    #[inline]
-    pub fn new_line_num(&self) -> Option<LineNum> {
-        match self {
-            Row::Ctx(ctx_line) => Some(ctx_line.new_pos),
-            Row::Add(add_line) | Row::MovTgt(add_line) => Some(add_line.num),
-            Row::Mod { new_line, .. } => Some(new_line.num),
-            Row::Del(_) | Row::MovSrc(_) | Row::Sep(_) => None,
+            Row::Ctx(ctx_line) => Some(&ctx_line.text),
+            Row::Add(add_line) => Some(&add_line.text),
+            Row::Mod { new_line, .. } => Some(&new_line.text),
+            Row::MovTgt { line, .. } => Some(&line.text),
+            Row::AuxAdd { line, .. } => Some(&line.text),
+            Row::Del(_) | Row::MovSrc { .. } | Row::AuxDel { .. } | Row::Sep(_) => None,
         }
     }
 
     #[inline]
     pub fn old_line(&self) -> Option<u32> {
-        self.old_line_num().map(NonZero::get)
+        match self {
+            Row::Ctx(ctx_line) => Some(ctx_line.old_pos),
+            Row::Del(del_line) => Some(del_line.num),
+            Row::Mod { old_line, .. } => Some(old_line.num),
+            Row::MovSrc { line, .. } => Some(line.num),
+            Row::AuxDel { line, .. } => Some(line.num),
+            Row::Add(_) | Row::MovTgt { .. } | Row::AuxAdd { .. } | Row::Sep(_) => None,
+        }
     }
 
     #[inline]
     pub fn new_line(&self) -> Option<u32> {
-        self.new_line_num().map(NonZero::get)
+        match self {
+            Row::Ctx(ctx_line) => Some(ctx_line.new_pos),
+            Row::Add(add_line) => Some(add_line.num),
+            Row::Mod { new_line, .. } => Some(new_line.num),
+            Row::MovTgt { line, .. } => Some(line.num),
+            Row::AuxAdd { line, .. } => Some(line.num),
+            Row::Del(_) | Row::MovSrc { .. } | Row::AuxDel { .. } | Row::Sep(_) => None,
+        }
+    }
+
+    #[inline]
+    pub fn old_line_num(&self) -> Option<u32> {
+        self.old_line()
+    }
+
+    #[inline]
+    pub fn new_line_num(&self) -> Option<u32> {
+        self.new_line()
     }
 
     #[inline]
     pub fn spans(&self) -> Option<&Spans> {
         match self {
-            Row::Add(add_line) | Row::MovTgt(add_line) => {
-                if !add_line.spans.is_empty() || add_line.del_text.is_some() {
-                    Some(&add_line.spans)
-                } else {
-                    None
-                }
-            }
-            Row::Mod { new_line, .. } => Some(&new_line.spans),
+            Row::Mod { spans, .. } => Some(spans),
+            Row::MovTgt { spans, .. } if !spans.is_empty() => Some(spans),
+            Row::MovSrc { spans, .. } if !spans.is_empty() => Some(spans),
+            Row::AuxAdd { spans, .. } if !spans.is_empty() => Some(spans),
+            Row::AuxDel { spans, .. } if !spans.is_empty() => Some(spans),
             _ => None,
         }
     }
 
     #[inline]
     pub fn is_moved(&self) -> bool {
-        matches!(self, Row::MovSrc(_) | Row::MovTgt(_))
+        matches!(self, Row::MovSrc { .. } | Row::MovTgt { .. })
     }
 
-    /// Profiled-tape merged runs handed from assemble (`AddLine::cached_runs`);
-    /// empty when absent (render falls back to its legacy recompute).
+    /// Profiled-tape merged runs handed from assemble (`cached_runs`).
     #[inline]
     pub fn cached_runs(&self) -> &[(RunKind, String)] {
         match self {
-            Row::Add(add_line) | Row::MovTgt(add_line) => &add_line.cached_runs,
-            Row::Mod { new_line, .. } => &new_line.cached_runs,
+            Row::Mod { cached_runs, .. } => cached_runs,
+            Row::MovTgt { cached_runs, .. } => cached_runs,
+            Row::MovSrc { cached_runs, .. } => cached_runs,
+            Row::AuxAdd { cached_runs, .. } => cached_runs,
+            Row::AuxDel { cached_runs, .. } => cached_runs,
             _ => &[],
         }
     }
 

@@ -314,19 +409,21 @@
     /// expansion/collapse group.
     #[inline]
     pub fn group(&self) -> Option<RowGroup> {
         match self {
-            Row::Add(add_line) | Row::MovTgt(add_line) => add_line.group,
-            Row::Mod { new_line, .. } => new_line.group,
-            Row::Del(del_line) | Row::MovSrc(del_line) => del_line.group,
-            Row::Ctx(_) | Row::Sep(_) => None,
+            Row::Mod {
+                is_anchor: true, ..
+            } => Some(RowGroup::Anchor),
+            Row::AuxAdd { anchor, .. } => Some(RowGroup::Aux { anchor: *anchor }),
+            Row::AuxDel { anchor, .. } => Some(RowGroup::Aux { anchor: *anchor }),
+            _ => None,
         }
     }
 
     /// Whether this row is an auxiliary row within a multiline cluster.
     #[inline]
     pub fn is_aux(&self) -> bool {
-        matches!(self.group(), Some(RowGroup::Aux { .. }))
+        matches!(self, Row::AuxAdd { .. } | Row::AuxDel { .. })
     }
 
     pub fn reverse(&self) -> Self {
         match self {

@@ -334,56 +431,78 @@
                 old_pos: ctx_line.new_pos,
                 new_pos: ctx_line.old_pos,
                 text: ctx_line.text.clone(),
             }),
-            Row::Del(del_line) => {
-                let mut add = AddLine::new(del_line.num, del_line.text.clone());
-                add.group = del_line.group;
-                Row::Add(add)
-            }
-            Row::Add(add_line) => {
-                let mut del = DelLine::new(
-                    add_line.num,
-                    add_line
-                        .del_text
-                        .as_deref()
-                        .unwrap_or(&add_line.text)
-                        .to_string(),
-                );
-                del.group = add_line.group;
-                Row::Del(del)
-            }
-            Row::Mod { old_line, new_line } => {
-                let mut old = DelLine::new(new_line.num, new_line.text.clone());
-                old.group = new_line.group;
-                let mut new = AddLine::with_spans(
-                    old_line.num,
-                    old_line.text.clone(),
-                    new_line.spans.reverse(),
-                );
-                new.group = old_line.group;
-                Row::Mod {
-                    old_line: old,
-                    new_line: new,
-                }
-            }
-            Row::MovSrc(del_line) => {
-                let mut add = AddLine::new(del_line.num, del_line.text.clone());
-                add.group = del_line.group;
-                Row::MovTgt(add)
-            }
-            Row::MovTgt(add_line) => {
-                let mut del = DelLine::new(
-                    add_line.num,
-                    add_line
-                        .del_text
-                        .as_deref()
-                        .unwrap_or(&add_line.text)
-                        .to_string(),
-                );
-                del.group = add_line.group;
-                Row::MovSrc(del)
-            }
+            Row::Del(del_line) => Row::Add(AddLine::new(del_line.num, del_line.text.clone())),
+            Row::Add(add_line) => Row::Del(DelLine::new(add_line.num, add_line.text.clone())),
+            Row::Mod {
+                old_line,
+                new_line,
+                spans,
+                cached_runs,
+                is_anchor,
+            } => Row::Mod {
+                old_line: DelLine::new(new_line.num, new_line.text.clone()),
+                new_line: AddLine::new(old_line.num, old_line.text.clone()),
+                spans: spans.reverse(),
+                cached_runs: cached_runs
+                    .iter()
+                    .map(|(k, t)| (k.reverse(), t.clone()))
+                    .collect(),
+                is_anchor: *is_anchor,
+            },
+            Row::MovSrc {
+                line,
+                spans,
+                cached_runs,
+            } => Row::MovTgt {
+                line: AddLine::new(line.num, line.text.clone()),
+                spans: spans.reverse(),
+                cached_runs: cached_runs
+                    .iter()
+                    .map(|(k, t)| (k.reverse(), t.clone()))
+                    .collect(),
+            },
+            Row::MovTgt {
+                line,
+                spans,
+                cached_runs,
+            } => Row::MovSrc {
+                line: DelLine::new(line.num, line.text.clone()),
+                spans: spans.reverse(),
+                cached_runs: cached_runs
+                    .iter()
+                    .map(|(k, t)| (k.reverse(), t.clone()))
+                    .collect(),
+            },
+            Row::AuxDel {
+                anchor,
+                line,
+                spans,
+                cached_runs,
+            } => Row::AuxAdd {
+                anchor: *anchor,
+                line: AddLine::new(line.num, line.text.clone()),
+                spans: spans.reverse(),
+                cached_runs: cached_runs
+                    .iter()
+                    .map(|(k, t)| (k.reverse(), t.clone()))
+                    .collect(),
+            },
+            Row::AuxAdd {
+                anchor,
+                line,
+                spans,
+                cached_runs,
+            } => Row::AuxDel {
+                anchor: *anchor,
+                line: DelLine::new(line.num, line.text.clone()),
+                spans: spans.reverse(),
+                cached_runs: cached_runs
+                    .iter()
+                    .map(|(k, t)| (k.reverse(), t.clone()))
+                    .collect(),
+            },
             Row::Sep(s) => Row::Sep(s.clone()),
         }
     }
 }

@@ -423,16 +542,18 @@
     let mut max_new = h.new_start;
     let mut has_new = false;
     for r in &h.rows {
         match r {
-            Row::Add(add_line) | Row::MovTgt(add_line) => {
+            Row::Add(add_line)
+            | Row::MovTgt { line: add_line, .. }
+            | Row::AuxAdd { line: add_line, .. } => {
                 let lines = add_line.text.matches('\n').count() as u32;
-                max_new = max_new.max(add_line.num.get() + lines);
+                max_new = max_new.max(add_line.num + lines);
                 has_new = true;
             }
             Row::Mod { new_line, .. } => {
                 let lines = new_line.text.matches('\n').count() as u32;
-                max_new = max_new.max(new_line.num.get() + lines);
+                max_new = max_new.max(new_line.num + lines);
                 has_new = true;
             }
             _ => {}
         }

@@ -836,27 +957,23 @@
                 Some(h) => h,
                 None => continue,
             };
             if let Some(rest) = line.strip_prefix('+') {
-                let num = LineNum::new(ni).unwrap_or(LineNum::MIN);
-                let row = Row::Add(AddLine::new(num, rest));
+                let row = Row::Add(AddLine::new(ni, rest));
                 hunk.rows.push(row.clone());
                 raw_hunk.rows.push(row);
                 ni += 1;
                 hunk.new_count = hunk.new_count.max(ni.saturating_sub(hunk.new_start));
                 raw_hunk.new_count = hunk.new_count;
             } else if let Some(rest) = line.strip_prefix('-') {
-                let num = LineNum::new(oi).unwrap_or(LineNum::MIN);
-                let row = Row::Del(DelLine::new(num, rest));
+                let row = Row::Del(DelLine::new(oi, rest));
                 hunk.rows.push(row.clone());
                 raw_hunk.rows.push(row);
                 oi += 1;
                 hunk.old_count = hunk.old_count.max(oi.saturating_sub(hunk.old_start));
                 raw_hunk.old_count = hunk.old_count;
             } else if let Some(rest) = line.strip_prefix(' ') {
-                let old_num = LineNum::new(oi).unwrap_or(LineNum::MIN);
-                let new_num = LineNum::new(ni).unwrap_or(LineNum::MIN);
-                let row = Row::Ctx(CtxLine::new(old_num, new_num, rest));
+                let row = Row::Ctx(CtxLine::new(oi, ni, rest));
                 hunk.rows.push(row.clone());
                 raw_hunk.rows.push(row);
                 oi += 1;
                 ni += 1;

@@ -867,10 +984,10 @@
             } else if line.is_empty()
                 && ni < hunk.new_start + hunk.new_count
                 && oi < hunk.old_start + hunk.old_count
             {
-                let old_num = LineNum::new(oi).unwrap_or(LineNum::MIN);
-                let new_num = LineNum::new(ni).unwrap_or(LineNum::MIN);
+                let old_num = oi.max(1);
+                let new_num = ni.max(1);
                 let row = Row::Ctx(CtxLine::new(old_num, new_num, ""));
                 hunk.rows.push(row.clone());
                 raw_hunk.rows.push(row);
                 oi += 1;
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/pipeline.rs</b> <code>(54kB +17B: -41 +52)</code></summary>

```diff
@@ -23,9 +23,8 @@
 use std::{
     borrow::Cow,
     collections::HashMap,
     fs, mem,
-    num::NonZero,
     path::Path,
     sync::{
         Arc,
         atomic::{self, AtomicU64},

@@ -51,9 +50,9 @@
     lcs::word_spans_and_runs_with_profile,
     merge::{RunKind, is_wholesale_mod, is_wholesale_replacement, merged_runs_with_profile},
     moves::mark_moves_with_profile,
     notes::{NoteStatus, NotesDB, ReviewNote, Side, query_notes_for_file},
-    parse::{CtxLine, DiffFile, Hunk, LineNum, Row, RowKind},
+    parse::{CtxLine, DiffFile, Hunk, Row, RowKind},
     visible::Side as VisibleSide,
     wire::{
         MovSide, OutputFence, OutputFile, OutputHunk, OutputNote, OutputRow, OutputRun,
         PipelineOutput,

@@ -497,27 +496,25 @@
         t3.duration_since(t2).as_micros() as u64,
         atomic::Ordering::Relaxed,
     );
 
-    // Span-fill for Mov rows that need subword diff spans.
+    // Span-fill for Mod rows that need subword diff spans.
     let fill_spans = |h: &mut crate::parse::Hunk| {
         for r in &mut h.rows {
-            if let Row::MovTgt(a) = r
-                && let Some(ref dt) = a.del_text
-                && dt.as_str() != a.text
-                && a.spans.is_empty()
-            {
-                let (spans, runs) = word_spans_and_runs_with_profile(dt, &a.text, profile);
-                a.spans = spans;
-                a.cached_runs = runs;
-            } else if let Row::Mod { old_line, new_line } = r
+            if let Row::Mod {
+                old_line,
+                new_line,
+                spans,
+                cached_runs,
+                ..
+            } = r
                 && old_line.text != new_line.text
-                && new_line.spans.is_empty()
+                && spans.is_empty()
             {
-                let (spans, runs) =
+                let (s, runs) =
                     word_spans_and_runs_with_profile(&old_line.text, &new_line.text, profile);
-                new_line.spans = spans;
-                new_line.cached_runs = runs;
+                *spans = s;
+                *cached_runs = runs;
             }
         }
     };
     if f.hunks.len() > 1 {

@@ -566,13 +563,12 @@
         && !old_lines.is_empty()
     {
         let mut del_rows = Vec::with_capacity(old_lines.len());
         for (i, line) in old_lines.iter().enumerate() {
-            if let Some(pos) = NonZero::new((i + 1) as u32) {
-                del_rows.push(crate::parse::Row::Del(crate::parse::DelLine::new(
-                    pos, *line,
-                )));
-            }
+            let pos = (i + 1) as u32;
+            del_rows.push(crate::parse::Row::Del(crate::parse::DelLine::new(
+                pos, *line,
+            )));
         }
         let count = del_rows.len() as u32;
         let hunk = crate::parse::Hunk {
             old_start: 1,

@@ -667,9 +663,9 @@
                 RowKind::Add => vec![OutputRun::new(RunKind::Add, r.text().to_string())],
                 RowKind::Del => vec![OutputRun::new(RunKind::Del, r.text().to_string())],
                 RowKind::Mod => {
                     let mut runs = Vec::new();
-                    if let Some(del) = r.del_text() {
+                    if let Some(del) = r.old_text() {
                         runs.push(OutputRun::new(RunKind::Del, del.to_string()));
                     }
                     runs.push(OutputRun::new(RunKind::Add, r.text().to_string()));
                     runs

@@ -748,9 +744,9 @@
         for (h, h_out) in f.hunks.iter().zip(&hunks_out) {
             let hunk_has_dels = h
                 .rows
                 .iter()
-                .any(|r| matches!(r, Row::Del(_) | Row::MovSrc(_)));
+                .any(|r| matches!(r, Row::Del(_) | Row::MovSrc { .. } | Row::AuxDel { .. }));
             let hunk_has_adds = crate::visible::hunk_has_adds(h);
             let is_pure_context = !hunk_has_adds && !hunk_has_dels;
             let side = if hunk_has_adds || is_pure_context {
                 VisibleSide::New

@@ -1004,16 +1000,17 @@
     let mut out = Vec::new();
     let new_line = r.new_line();
     let region = new_line.and_then(|n| region_at(regions, n));
 
-    let use_merged = (matches!(r, Row::Mod { .. })
-        || (r.is_moved() && r.del_text() != Some(r.text()))
-        || (matches!(r, Row::Add(_)) && r.del_text().is_some()))
-        && r.del_text().is_some();
+    let use_merged =
+        matches!(r, Row::Mod { .. } | Row::AuxAdd { .. }) || !r.cached_runs().is_empty();
 
     if !use_merged {
-        if matches!(r, Row::Add(_) | Row::MovTgt(_) | Row::Ctx(_)) {
-            let kind = if matches!(r, Row::Add(_) | Row::MovTgt(_)) {
+        if matches!(
+            r,
+            Row::Add(_) | Row::MovTgt { .. } | Row::AuxAdd { .. } | Row::Ctx(_)
+        ) {
+            let kind = if matches!(r, Row::Add(_) | Row::MovTgt { .. } | Row::AuxAdd { .. }) {
                 RunKind::Add
             } else {
                 RunKind::Ctx
             };

@@ -1136,8 +1133,25 @@
             }
         }
         full_tokens.clear();
     });
+    if out.is_empty() && r.text().is_empty() {
+        if matches!(r, Row::AuxAdd { .. }) {
+            out.push(OutputRun {
+                kind: RunKind::Add,
+                color: TokenColor::Default,
+                sgr: None,
+                text: token_cow(""),
+            });
+        } else if matches!(r, Row::AuxDel { .. }) {
+            out.push(OutputRun {
+                kind: RunKind::Del,
+                color: TokenColor::Default,
+                sgr: None,
+                text: token_cow(""),
+            });
+        }
+    }
     out
 }
 
 #[inline(always)]

@@ -1277,10 +1291,10 @@
     profile: Option<&LangProfile>,
     regions: &[FenceRegion],
 ) -> OutputRow {
     let (kind, mov_side, new_line, old_line) = match r {
-        Row::MovSrc(del) => (RowKind::Mov, Some(MovSide::Src), None, Some(del.num.get())),
-        Row::MovTgt(add) => (RowKind::Mov, Some(MovSide::Tgt), Some(add.num.get()), None),
+        Row::MovSrc { line, .. } => (RowKind::Mov, Some(MovSide::Src), None, Some(line.num)),
+        Row::MovTgt { line, .. } => (RowKind::Mov, Some(MovSide::Tgt), Some(line.num), None),
         _ => (r.kind(), None, r.new_line(), r.old_line()),
     };
     OutputRow {
         kind,

@@ -1503,11 +1517,9 @@
                     line.clone()
                 } else {
                     String::new()
                 };
-                let old_pos = LineNum::new(ol).unwrap_or(LineNum::MIN);
-                let new_pos = LineNum::new(nl).unwrap_or(LineNum::MIN);
-                rows.push(Row::Ctx(CtxLine::new(old_pos, new_pos, text)));
+                rows.push(Row::Ctx(CtxLine::new(ol, nl, text)));
             }
 
             let hunk = Hunk {
                 old_start: synth_old_start,

@@ -1540,13 +1552,12 @@
 /// content is presented as common context rows.
 pub fn synthesize_plain_common_context_hunk(lines: &[&str]) -> crate::parse::Hunk {
     let mut ctx_rows = Vec::with_capacity(lines.len());
     for (i, line) in lines.iter().enumerate() {
-        if let Some(pos) = NonZero::new((i + 1) as u32) {
-            ctx_rows.push(crate::parse::Row::Ctx(crate::parse::CtxLine::new(
-                pos, pos, *line,
-            )));
-        }
+        let pos = (i + 1) as u32;
+        ctx_rows.push(crate::parse::Row::Ctx(crate::parse::CtxLine::new(
+            pos, pos, *line,
+        )));
     }
     let count = ctx_rows.len() as u32;
     crate::parse::Hunk {
         old_start: 1,
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/shift.rs</b> <code>(16kB −163B: -18 +18)</code></summary>

```diff
@@ -9,9 +9,9 @@
 use std::mem;
 
 use diffuse_syntax::profile::LangProfile;
 
-use crate::parse::{AddLine, CtxLine, DiffFile, Hunk, LineNum, Row};
+use crate::parse::{AddLine, CtxLine, DiffFile, Hunk, Row};
 
 /// Evaluates the semantic quality of a boundary between `prev_line` and
 /// `next_line`.
 ///

@@ -201,12 +201,14 @@
 /// Normalizes leading and trailing context lines for all hunks in a `DiffFile`
 /// to the target `budget` (e.g. standard $N=6$).
 pub fn normalize_file_context_budget(file: &mut DiffFile, budget: usize) {
     for h in &mut file.hunks {
-        let new_side = h
-            .rows
-            .iter()
-            .any(|r| matches!(r, Row::Add(_) | Row::MovTgt(_) | Row::Mod { .. }));
+        let new_side = h.rows.iter().any(|r| {
+            matches!(
+                r,
+                Row::Add(_) | Row::MovTgt { .. } | Row::AuxAdd { .. } | Row::Mod { .. }
+            )
+        });
 
         // Expand leading context if needed
         if (h.above_ctx as usize) < budget && h.old_start > 1 && h.new_start > 1 {
             let needed = (budget - (h.above_ctx as usize))

@@ -227,13 +229,9 @@
                             .get((old_ln as usize).saturating_sub(1))
                             .cloned()
                             .unwrap_or_default()
                     };
-                    leading.push(Row::Ctx(CtxLine::new(
-                        LineNum::new(old_ln).unwrap_or(LineNum::MIN),
-                        LineNum::new(new_ln).unwrap_or(LineNum::MIN),
-                        text,
-                    )));
+                    leading.push(Row::Ctx(CtxLine::new(old_ln, new_ln, text)));
                 }
                 leading.extend(mem::take(&mut h.rows));
                 h.rows = leading;
                 h.old_start -= needed as u32;

@@ -269,13 +267,9 @@
                             .get((old_ln as usize).saturating_sub(1))
                             .cloned()
                             .unwrap_or_default()
                     };
-                    h.rows.push(Row::Ctx(CtxLine::new(
-                        LineNum::new(old_ln).unwrap_or(LineNum::MIN),
-                        LineNum::new(new_ln).unwrap_or(LineNum::MIN),
-                        text,
-                    )));
+                    h.rows.push(Row::Ctx(CtxLine::new(old_ln, new_ln, text)));
                 }
                 h.old_count += needed as u32;
                 h.new_count += needed as u32;
                 h.below_ctx += needed as u32;

@@ -388,11 +382,17 @@
     let mut swaps = Vec::with_capacity(count * 2);
     for offset in 0..count {
         let released = &hunk.rows[split_idx + offset];
         let absorbed = &hunk.rows[end_idx + offset];
-        let add_nl = released.new_line_num().unwrap_or(LineNum::MIN);
-        let ctx_old = absorbed.old_line_num().unwrap_or(LineNum::MIN);
-        let ctx_new = absorbed.new_line_num().unwrap_or(LineNum::MIN);
+        let add_nl = released
+            .new_line_num()
+            .expect("new line number must be present");
+        let ctx_old = absorbed
+            .old_line_num()
+            .expect("old line number must be present");
+        let ctx_new = absorbed
+            .new_line_num()
+            .expect("new line number must be present");
         swaps.push((
             split_idx + offset,
             Row::Ctx(CtxLine::new(ctx_old, add_nl, released.text().to_string())),
         ));
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/visible.rs</b> <code>(1.3kB +57B: -3 +6)</code></summary>

```diff
@@ -42,11 +42,14 @@
 
 /// Whether the hunk carries any added (new-side) rows — decides which side's
 /// line numbers the context rows display against.
 pub fn hunk_has_adds(h: &Hunk) -> bool {
-    h.rows
-        .iter()
-        .any(|r| matches!(r, Row::Add(_) | Row::Mod { .. } | Row::MovTgt(_)))
+    h.rows.iter().any(|r| {
+        matches!(
+            r,
+            Row::Add(_) | Row::Mod { .. } | Row::MovTgt { .. } | Row::AuxAdd { .. }
+        )
+    })
 }
 
 #[cfg(test)]
 mod tests;
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/wire.rs</b> <code>(59kB +265B: -42 +60)</code></summary>

```diff
@@ -16,9 +16,9 @@
 use crate::{
     counts::FileCounts,
     merge::RunKind,
     notes::{LineHash, NoteStatus, Side as NoteSide},
-    parse::{AddLine, CtxLine, DelLine, DiffFile, FileStatus, Hunk, LineNum, Row, RowKind, Spans},
+    parse::{AddLine, CtxLine, DelLine, DiffFile, FileStatus, Hunk, Row, RowKind, Spans},
 };
 
 pub use crate::parse::RowGroup;
 

@@ -1263,60 +1263,78 @@
             .runs
             .iter()
             .map(|run| (run.kind, run.text.to_string()))
             .collect();
+        let spans = r.spans();
         match r.kind {
             RowKind::Ctx => {
-                let old_pos = r.old_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
-                let new_pos = r.new_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
+                let old_pos = r.old_line.expect("Ctx row must have old line");
+                let new_pos = r.new_line.expect("Ctx row must have new line");
                 Row::Ctx(CtxLine::new(old_pos, new_pos, r.new_text()))
             }
             RowKind::Del => {
-                let num = r.old_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
-                let mut del = DelLine::new(num, r.old_text());
-                del.group = r.group;
-                Row::Del(del)
+                let num = r.old_line.expect("Del row must have old line");
+                let del = DelLine::new(num, r.old_text());
+                if let Some(RowGroup::Aux { anchor }) = r.group {
+                    Row::AuxDel {
+                        anchor,
+                        line: del,
+                        spans,
+                        cached_runs,
+                    }
+                } else {
+                    Row::Del(del)
+                }
             }
             RowKind::Add => {
-                let num = r.new_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
-                let mut add = if r.is_aux() {
-                    AddLine::with_donor(num, r.new_text(), r.old_text(), r.spans())
+                let num = r.new_line.expect("Add row must have new line");
+                let add = AddLine::new(num, r.new_text());
+                if let Some(RowGroup::Aux { anchor }) = r.group {
+                    Row::AuxAdd {
+                        anchor,
+                        line: add,
+                        spans,
+                        cached_runs,
+                    }
                 } else {
-                    AddLine::with_spans(num, r.new_text(), r.spans())
-                };
-                add.group = r.group;
-                add.cached_runs = cached_runs;
-                Row::Add(add)
+                    Row::Add(add)
+                }
             }
             RowKind::Mod => {
-                let old_num = r.old_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
-                let new_num = r.new_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
-                let mut old_line = DelLine::new(old_num, r.old_text());
-                old_line.group = r.group;
-                let mut new_line = AddLine::with_spans(new_num, r.new_text(), r.spans());
-                new_line.group = r.group;
-                new_line.cached_runs = cached_runs;
-                Row::Mod { old_line, new_line }
+                let old_num = r.old_line.expect("Mod row must have old line");
+                let new_num = r.new_line.expect("Mod row must have new line");
+                let old_line = DelLine::new(old_num, r.old_text());
+                let new_line = AddLine::new(new_num, r.new_text());
+                let is_anchor = r.group == Some(RowGroup::Anchor);
+                Row::Mod {
+                    old_line,
+                    new_line,
+                    spans,
+                    cached_runs,
+                    is_anchor,
+                }
             }
             RowKind::Mov => match r.mov_side {
                 Some(MovSide::Src) => {
-                    let old_num = r.old_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
-                    let mut del = DelLine::new(old_num, r.old_text());
-                    del.group = r.group;
-                    Row::MovSrc(del)
+                    let old_num = r.old_line.expect("MovSrc row must have old line");
+                    let line = DelLine::new(old_num, r.old_text());
+                    Row::MovSrc {
+                        line,
+                        spans,
+                        cached_runs,
+                    }
                 }
                 Some(MovSide::Tgt) | None => {
-                    let new_num = r.new_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
-                    let mut add =
-                        AddLine::with_donor(new_num, r.new_text(), r.old_text(), r.spans());
-                    add.group = r.group;
-                    add.cached_runs = cached_runs;
-                    Row::MovTgt(add)
+                    let new_num = r.new_line.expect("MovTgt row must have new line");
+                    let line = AddLine::new(new_num, r.new_text());
+                    Row::MovTgt {
+                        line,
+                        spans,
+                        cached_runs,
+                    }
                 }
             },
-            RowKind::File | RowKind::Sep => {
-                Row::Ctx(CtxLine::new(LineNum::MIN, LineNum::MIN, r.new_text()))
-            }
+            RowKind::File | RowKind::Sep => Row::Sep(r.new_text()),
         }
     }
 }
 
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/apply/tests.rs</b> <code>(2.4kB −268B: -13 +7)</code></summary>

```diff
@@ -1,8 +1,8 @@
 use std::string::ToString;
 
 use super::{apply_file_diff, apply_hunk_rows, apply_stream};
-use crate::parse::{AddLine, DelLine, Hunk, LineNum, Row};
+use crate::parse::{AddLine, DelLine, Hunk, Row};
 
 fn s(lines: &[&str]) -> Vec<String> {
     lines.iter().map(ToString::to_string).collect()
 }

@@ -57,12 +57,12 @@
         new_count: 1,
         section: String::new(),
         above_ctx: 0,
         below_ctx: 0,
-        rows: vec![Row::Mod {
-            old_line: DelLine::new(LineNum::new(2).unwrap(), "bar"),
-            new_line: AddLine::new(LineNum::new(2).unwrap(), "bar_modified"),
-        }],
+        rows: vec![Row::mod_row(
+            DelLine::new(2, "bar"),
+            AddLine::new(2, "bar_modified"),
+        )],
     };
     assert_eq!(
         apply_hunk_rows(&[hunk], &old),
         s(&["foo", "bar_modified", "baz"])

@@ -72,15 +72,9 @@
 #[test]
 fn apply_stream_with_mod() {
     let old = s(&["hello", "world"]);
     let rows = vec![
-        Row::Mod {
-            old_line: DelLine::new(LineNum::new(1).unwrap(), "hello"),
-            new_line: AddLine::new(LineNum::new(1).unwrap(), "hello,"),
-        },
-        Row::Mod {
-            old_line: DelLine::new(LineNum::new(2).unwrap(), "world"),
-            new_line: AddLine::new(LineNum::new(2).unwrap(), "world!"),
-        },
+        Row::mod_row(DelLine::new(1, "hello"), AddLine::new(1, "hello,")),
+        Row::mod_row(DelLine::new(2, "world"), AddLine::new(2, "world!")),
     ];
     assert_eq!(apply_stream(&rows, &old), s(&["hello,", "world!"]));
 }
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/cluster/dp.rs</b> <code>(125kB +72B: -27 +28)</code></summary>

```diff
@@ -1861,18 +1861,18 @@
         }
 
         if cluster.old_rows[ai].text().trim() == cluster.new_rows[aj].text().trim() {
             let old_line = match &cluster.old_rows[ai] {
-                Row::Del(d) | Row::MovSrc(d) => d.clone(),
+                Row::Del(d) | Row::MovSrc { line: d, .. } => d.clone(),
                 other => panic!("cluster old row is not a Del: {other:?}"),
             };
             let new_line = match &cluster.new_rows[aj] {
-                Row::Add(a) | Row::MovTgt(a) => a.clone(),
+                Row::Add(a) | Row::MovTgt { line: a, .. } => a.clone(),
                 other => panic!("cluster new row is not an Add: {other:?}"),
             };
 
-            total_rows.push(Row::MovSrc(old_line));
-            total_rows.push(Row::MovTgt(new_line));
+            total_rows.push(Row::mov_src(old_line));
+            total_rows.push(Row::mov_tgt(new_line));
             total_transitions.push(DpOp::Mov);
 
             let old_chars = cluster.old_rows[ai].text().chars().count();
             let new_chars = cluster.new_rows[aj].text().chars().count();

@@ -1957,18 +1957,18 @@
         let mut rows = Vec::with_capacity(m + n);
         let mut transitions = Vec::with_capacity(m + n);
         for r in &cluster.old_rows {
             match r {
-                Row::Del(d) | Row::MovSrc(d) => {
+                Row::Del(d) | Row::MovSrc { line: d, .. } => {
                     rows.push(Row::Del(d.clone()));
                     transitions.push(DpOp::Del);
                 }
                 _ => {}
             }
         }
         for r in &cluster.new_rows {
             match r {
-                Row::Add(a) | Row::MovTgt(a) => {
+                Row::Add(a) | Row::MovTgt { line: a, .. } => {
                     rows.push(Row::Add(a.clone()));
                     transitions.push(DpOp::Add);
                 }
                 _ => {}

@@ -3118,18 +3118,18 @@
             let mut rows = Vec::with_capacity(m + n);
             let mut transitions = Vec::with_capacity(m + n);
             for r in &cluster.old_rows {
                 match r {
-                    Row::Del(d) | Row::MovSrc(d) => {
+                    Row::Del(d) | Row::MovSrc { line: d, .. } => {
                         rows.push(Row::Del(d.clone()));
                         transitions.push(DpOp::Del);
                     }
                     _ => {}
                 }
             }
             for r in &cluster.new_rows {
                 match r {
-                    Row::Add(a) | Row::MovTgt(a) => {
+                    Row::Add(a) | Row::MovTgt { line: a, .. } => {
                         rows.push(Row::Add(a.clone()));
                         transitions.push(DpOp::Add);
                     }
                     _ => {}

@@ -3153,13 +3153,13 @@
         let new = new_tokens;
 
         // Emit rows + transitions in path order.
         let old_line_of = |idx: usize| match &cluster.old_rows[idx] {
-            Row::Del(d) | Row::MovSrc(d) => d.clone(),
+            Row::Del(d) | Row::MovSrc { line: d, .. } => d.clone(),
             other => panic!("cluster old row is not a Del: {other:?}"),
         };
         let new_line_of = |idx: usize| match &cluster.new_rows[idx] {
-            Row::Add(a) | Row::MovTgt(a) => a.clone(),
+            Row::Add(a) | Row::MovTgt { line: a, .. } => a.clone(),
             other => panic!("cluster new row is not an Add: {other:?}"),
         };
 
         let mut rows: Vec<Row> = Vec::new();

@@ -3174,17 +3174,14 @@
                     rows.push(Row::Add(new_line_of(pj)));
                     transitions.push(DpOp::Add);
                 }
                 OpKind::Mov => {
-                    rows.push(Row::MovSrc(old_line_of(pi)));
-                    rows.push(Row::MovTgt(new_line_of(pj)));
+                    rows.push(Row::mov_src(old_line_of(pi)));
+                    rows.push(Row::mov_tgt(new_line_of(pj)));
                     transitions.push(DpOp::Mov);
                 }
                 OpKind::Mod => {
-                    rows.push(Row::Mod {
-                        old_line: old_line_of(pi),
-                        new_line: new_line_of(pj),
-                    });
+                    rows.push(Row::mod_row(old_line_of(pi), new_line_of(pj)));
                     transitions.push(DpOp::Mod { matched: 0 });
                 }
                 OpKind::Expand => {
                     let bm = block_lcs(&old[pi], &new[pj..pj + k], interner);

@@ -3192,12 +3189,9 @@
 
                     for idx in 0..k {
                         let nl = new_line_of(pj + idx);
                         if idx == anchor {
-                            rows.push(Row::Mod {
-                                old_line: old_line_of(pi),
-                                new_line: nl,
-                            });
+                            rows.push(Row::mod_row(old_line_of(pi), nl));
                         } else {
                             rows.push(Row::Add(nl));
                         }
                     }

@@ -3213,12 +3207,9 @@
 
                     for idx in 0..k {
                         let ol = old_line_of(pi + idx);
                         if idx == anchor {
-                            rows.push(Row::Mod {
-                                old_line: ol,
-                                new_line: new_line_of(pj),
-                            });
+                            rows.push(Row::mod_row(ol, new_line_of(pj)));
                         } else {
                             rows.push(Row::Del(ol));
                         }
                     }

@@ -3271,11 +3262,21 @@
     let side = |old_side: bool| -> Vec<String> {
         sol.rows
             .iter()
             .filter_map(|r| match r {
-                Row::Del(d) | Row::MovSrc(d) if old_side => Some(d.text.clone()),
-                Row::Add(a) | Row::MovTgt(a) if !old_side => Some(a.text.clone()),
-                Row::Mod { old_line, new_line } => {
+                Row::Del(d) | Row::MovSrc { line: d, .. } | Row::AuxDel { line: d, .. }
+                    if old_side =>
+                {
+                    Some(d.text.clone())
+                }
+                Row::Add(a) | Row::MovTgt { line: a, .. } | Row::AuxAdd { line: a, .. }
+                    if !old_side =>
+                {
+                    Some(a.text.clone())
+                }
+                Row::Mod {
+                    old_line, new_line, ..
+                } => {
                     if old_side {
                         Some(old_line.text.clone())
                     } else {
                         Some(new_line.text.clone())
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/cluster/pairing.rs</b> <code>(29kB +49B: -10 +10)</code></summary>

```diff
@@ -41,14 +41,14 @@
 fn legacy_index_maps(h: &Hunk) -> LegacyIndexMaps {
     let mut del_runs: Vec<Vec<usize>> = Vec::new();
     let mut i = 0;
     while i < h.rows.len() {
-        if !matches!(h.rows[i], Row::Del(_) | Row::MovSrc(_)) {
+        if !matches!(h.rows[i], Row::Del(_) | Row::MovSrc { .. }) {
             i += 1;
             continue;
         }
         let mut run = vec![i];
-        while i + 1 < h.rows.len() && matches!(h.rows[i + 1], Row::Del(_) | Row::MovSrc(_)) {
+        while i + 1 < h.rows.len() && matches!(h.rows[i + 1], Row::Del(_) | Row::MovSrc { .. }) {
             i += 1;
             run.push(i);
         }
         del_runs.push(run);

@@ -63,9 +63,9 @@
     let del_ids: Vec<usize> = h
         .rows
         .iter()
         .enumerate()
-        .filter(|(_, r)| matches!(r, Row::Del(_) | Row::MovSrc(_)))
+        .filter(|(_, r)| matches!(r, Row::Del(_) | Row::MovSrc { .. }))
         .map(|(i, _)| i)
         .collect();
     (del_runs, run_of, del_ids)
 }

@@ -337,9 +337,9 @@
 ) -> DelGuards {
     if !h
         .rows
         .iter()
-        .any(|r| matches!(r, Row::Del(_) | Row::MovSrc(_)))
+        .any(|r| matches!(r, Row::Del(_) | Row::MovSrc { .. }))
     {
         return DelGuards::default();
     }
 

@@ -352,18 +352,18 @@
     let same_hunk_add_trimmed: FxHashSet<&str> = h
         .rows
         .iter()
         .filter_map(|a| match a {
-            Row::Add(_) | Row::MovTgt(_) => Some(a.text().trim()),
+            Row::Add(_) | Row::MovTgt { .. } => Some(a.text().trim()),
             _ => None,
         })
         .collect();
 
     let same_hunk_property_keys: FxHashSet<&str> = if let Some(p) = profile {
         h.rows
             .iter()
             .filter_map(|a| match a {
-                Row::Add(_) | Row::MovTgt(_) => p.extract_property_key(a.text()),
+                Row::Add(_) | Row::MovTgt { .. } => p.extract_property_key(a.text()),
                 _ => None,
             })
             .collect()
     } else {

@@ -397,9 +397,9 @@
     // deletion loop.
     let mut has_any_add_tail = false;
     let mut add_tail_fns: FxHashSet<&str> = FxHashSet::default();
     for a in &h.rows {
-        if matches!(a, Row::Add(_) | Row::MovTgt(_))
+        if matches!(a, Row::Add(_) | Row::MovTgt { .. })
             && is_tail_before_closing(a.new_line(), false, old_content, new_content, profile)
         {
             has_any_add_tail = true;
             if let Some(afn) = memo_fn_of_str(fn_cache, false, new_content, a.new_line(), profile) {

@@ -411,9 +411,9 @@
     for (ri, r) in h.rows.iter().enumerate() {
         // Del and moved-source rows carry old line numbers by construction;
         // everything else skips classification entirely.
         let Some(line_num) = (match r {
-            Row::Del(d) | Row::MovSrc(d) => Some(d.num.get()),
+            Row::Del(d) | Row::MovSrc { line: d, .. } => Some(d.num),
             _ => None,
         }) else {
             continue;
         };

@@ -528,17 +528,17 @@
     // at most one entry per row, so these maps never rehash.
     let del_by_num: FxHashMap<u32, usize> = {
         let mut m = FxHashMap::with_capacity_and_hasher(h.rows.len(), Default::default());
         m.extend(h.rows.iter().enumerate().filter_map(|(i, r)| match r {
-            Row::Del(d) | Row::MovSrc(d) => Some((d.num.get(), i)),
+            Row::Del(d) | Row::MovSrc { line: d, .. } => Some((d.num, i)),
             _ => None,
         }));
         m
     };
     let add_by_num: FxHashMap<u32, usize> = {
         let mut m = FxHashMap::with_capacity_and_hasher(h.rows.len(), Default::default());
         m.extend(h.rows.iter().enumerate().filter_map(|(i, r)| match r {
-            Row::Add(a) | Row::MovTgt(a) => Some((a.num.get(), i)),
+            Row::Add(a) | Row::MovTgt { line: a, .. } => Some((a.num, i)),
             _ => None,
         }));
         m
     };
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/cluster/tests.rs</b> <code>(105kB −7kB: -416 +204)</code></summary>

```diff
@@ -8,9 +8,9 @@
 
 use super::*;
 use diffuse_syntax::registry::lang_profile;
 
-use crate::parse::{AddLine, CtxLine, DelLine, Hunk, LineNum, Row};
+use crate::parse::{AddLine, CtxLine, DelLine, Hunk, Row};
 
 #[test]
 fn test_classify_syntax_section() {
     let rs = lang_profile("rs");

@@ -66,15 +66,11 @@
         new_start: 1,
         new_count: 5,
         section: String::new(),
         rows: vec![
-            Row::Del(DelLine::new(LineNum::new(1).unwrap(), "/// Obsolete doc")),
-            Row::Ctx(CtxLine::new(
-                LineNum::new(2).unwrap(),
-                LineNum::new(2).unwrap(),
-                "pub fn existing() {",
-            )),
-            Row::Add(AddLine::new(LineNum::new(3).unwrap(), "    let x = 10;")),
+            Row::Del(DelLine::new(1, "/// Obsolete doc")),
+            Row::Ctx(CtxLine::new(2, 2, "pub fn existing() {")),
+            Row::Add(AddLine::new(3, "    let x = 10;")),
         ],
         above_ctx: 0,
         below_ctx: 0,
     };

@@ -123,16 +119,16 @@
     dp_tokens, mod_pair_needs_scoring, score_lcs_candidates_par, score_lcs_candidates_seq,
     solve_cluster, verify_projection,
 };
 use diffuse_syntax::prelude::CloseDelimiter;
-// (Row, DelLine, AddLine, LineNum already imported at the top of this file)
+// (Row, DelLine, AddLine already imported at the top of this file)
 
 fn del_row(n: u32, text: &str) -> Row {
-    Row::Del(DelLine::new(LineNum::new(n).unwrap(), text))
+    Row::Del(DelLine::new(n, text))
 }
 
 fn add_row(n: u32, text: &str) -> Row {
-    Row::Add(AddLine::new(LineNum::new(n).unwrap(), text))
+    Row::Add(AddLine::new(n, text))
 }
 
 fn code_cluster(old: Vec<Row>, new: Vec<Row>) -> ChangeCluster<'static> {
     ChangeCluster {

@@ -150,10 +146,10 @@
     sol.rows
         .iter()
         .map(|r| match r {
             Row::Mod { .. } => "mod",
-            Row::MovSrc(_) => "mov_src",
-            Row::MovTgt(_) => "mov_tgt",
+            Row::MovSrc { .. } => "mov_src",
+            Row::MovTgt { .. } => "mov_tgt",
             Row::Del(_) => "del",
             Row::Add(_) => "add",
             other => panic!("unexpected row in DP output: {other:?}"),
         })

@@ -310,9 +306,12 @@
     // The comment must NOT pair with code (syntax-section compat is the
     // cluster partitioner's job; within a mixed cluster the DP's own
     // comment/code guard must keep them apart).
     for r in &sol.rows {
-        if let Row::Mod { old_line, new_line } = r {
+        if let Row::Mod {
+            old_line, new_line, ..
+        } = r
+        {
             let comment = |t: &str| t.trim_start().starts_with("//");
             assert!(
                 !(comment(&old_line.text) ^ comment(&new_line.text)),
                 "comment paired with code: {old_line:?} <-> {new_line:?}"

@@ -580,16 +579,16 @@
     ];
 
     use crate::{
         cluster::{ChangeCluster, dp},
-        parse::{AddLine, DelLine, LineNum},
+        parse::{AddLine, DelLine},
     };
 
-    let old_rows = vec![Row::Del(DelLine::new(LineNum::new(1).unwrap(), old))];
+    let old_rows = vec![Row::Del(DelLine::new(1, old))];
     let new_rows = new_lines
         .iter()
         .enumerate()
-        .map(|(i, &s)| Row::Add(AddLine::new(LineNum::new(i as u32 + 1).unwrap(), s)))
+        .map(|(i, &s)| Row::Add(AddLine::new(i as u32 + 1, s)))
         .collect();
 
     let cluster = ChangeCluster {
         preceding_ctx: Vec::new(),

@@ -634,16 +633,16 @@
     ];
 
     use crate::{
         cluster::{ChangeCluster, dp},
-        parse::{AddLine, DelLine, LineNum, RowKind},
+        parse::{AddLine, DelLine, RowKind},
     };
 
-    let old_rows = vec![Row::Del(DelLine::new(LineNum::new(23).unwrap(), old))];
+    let old_rows = vec![Row::Del(DelLine::new(23, old))];
     let new_rows = new_lines
         .iter()
         .enumerate()
-        .map(|(i, &s)| Row::Add(AddLine::new(LineNum::new(i as u32 + 23).unwrap(), s)))
+        .map(|(i, &s)| Row::Add(AddLine::new(i as u32 + 23, s)))
         .collect();
 
     let cluster = ChangeCluster {
         preceding_ctx: Vec::new(),

@@ -670,72 +669,60 @@
 #[test]
 fn test_mirage_lookup_cluster() {
     use crate::{
         cluster::{ChangeCluster, dp},
-        parse::{AddLine, DelLine, LineNum},
+        parse::{AddLine, DelLine},
     };
 
     let old_rows = vec![
         Row::Del(DelLine::new(
-            LineNum::new(109).unwrap(),
+            109,
             "            return self.results.borrow_mut().get(key).cloned();",
         )),
         Row::Del(DelLine::new(
-            LineNum::new(111).unwrap(),
+            111,
             "        self.cache.borrow_mut().pop(key);",
         )),
         Row::Del(DelLine::new(
-            LineNum::new(112).unwrap(),
+            112,
             "        self.results.borrow_mut().pop(key);",
         )),
-        Row::Del(DelLine::new(LineNum::new(113).unwrap(), "        None")),
+        Row::Del(DelLine::new(113, "        None")),
     ];
     let new_rows = vec![
         Row::Add(AddLine::new(
-            LineNum::new(143).unwrap(),
+            143,
             "            self.cache.borrow_mut().pop(key);",
         )),
         Row::Add(AddLine::new(
-            LineNum::new(144).unwrap(),
+            144,
             "            self.results.borrow_mut().pop(key);",
         )),
+        Row::Add(AddLine::new(145, "            return None;")),
         Row::Add(AddLine::new(
-            LineNum::new(145).unwrap(),
-            "            return None;",
-        )),
-        Row::Add(AddLine::new(
-            LineNum::new(147).unwrap(),
+            147,
             "        let (entry_epoch, result) = self.results.borrow_mut().get(key)?.clone();",
         )),
+        Row::Add(AddLine::new(148, "        if entry_epoch != epoch {")),
         Row::Add(AddLine::new(
-            LineNum::new(148).unwrap(),
-            "        if entry_epoch != epoch {",
-        )),
-        Row::Add(AddLine::new(
-            LineNum::new(149).unwrap(),
+            149,
             "            // Computed under an older mount state: the epoch bump (mode flip,",
         )),
         Row::Add(AddLine::new(
-            LineNum::new(150).unwrap(),
+            150,
             "            // mount mutation) invalidated it.",
         )),
         Row::Add(AddLine::new(
-            LineNum::new(151).unwrap(),
+            151,
             "            self.cache.borrow_mut().pop(key);",
         )),
         Row::Add(AddLine::new(
-            LineNum::new(152).unwrap(),
+            152,
             "            self.results.borrow_mut().pop(key);",
         )),
-        Row::Add(AddLine::new(
-            LineNum::new(153).unwrap(),
-            "            return None;",
-        )),
-        Row::Add(AddLine::new(LineNum::new(154).unwrap(), "        }")),
-        Row::Add(AddLine::new(
-            LineNum::new(155).unwrap(),
-            "        Some(result)",
-        )),
+        Row::Add(AddLine::new(153, "            return None;")),
+        Row::Add(AddLine::new(154, "        }")),
+        Row::Add(AddLine::new(155, "        Some(result)")),
     ];
 
     let cluster = ChangeCluster {
         preceding_ctx: vec!["        if !fingerprint.is_valid() {"],

@@ -765,24 +752,18 @@
 fn test_doc_comment_partial_truncation_pairs_as_mod() {
     let rs = lang_profile("rs");
     let old_rows = vec![
         Row::Del(DelLine::new(
-            LineNum::new(4).unwrap(),
+            4,
             "//! run UNCHANGED on top. The target: the frozen `mirage-2025-08` wire,",
         )),
         Row::Del(DelLine::new(
-            LineNum::new(5).unwrap(),
+            5,
             "//! byte-identical; other corpora are allowed drift while the DP replaces",
         )),
-        Row::Del(DelLine::new(
-            LineNum::new(6).unwrap(),
-            "//! the greedy heuristics.",
-        )),
+        Row::Del(DelLine::new(6, "//! the greedy heuristics.")),
     ];
-    let new_rows = vec![Row::Add(AddLine::new(
-        LineNum::new(4).unwrap(),
-        "//! run UNCHANGED on top.",
-    ))];
+    let new_rows = vec![Row::Add(AddLine::new(4, "//! run UNCHANGED on top."))];
     let cluster = ChangeCluster {
         preceding_ctx: vec!["//! Header"],
         old_rows,
         new_rows,

@@ -811,34 +792,20 @@
         section: String::new(),
         above_ctx: 1,
         below_ctx: 1,
         rows: vec![
-            Row::Ctx(CtxLine::new(
-                LineNum::new(3).unwrap(),
-                LineNum::new(3).unwrap(),
-                "//! Context above",
-            )),
+            Row::Ctx(CtxLine::new(3, 3, "//! Context above")),
             Row::Del(DelLine::new(
-                LineNum::new(4).unwrap(),
+                4,
                 "//! run UNCHANGED on top. The target: the frozen `mirage-2025-08` wire,",
             )),
             Row::Del(DelLine::new(
-                LineNum::new(5).unwrap(),
+                5,
                 "//! byte-identical; other corpora are allowed drift while the DP replaces",
             )),
-            Row::Del(DelLine::new(
-                LineNum::new(6).unwrap(),
-                "//! the greedy heuristics.",
-            )),
-            Row::Add(AddLine::new(
-                LineNum::new(4).unwrap(),
-                "//! run UNCHANGED on top.",
-            )),
-            Row::Ctx(CtxLine::new(
-                LineNum::new(7).unwrap(),
-                LineNum::new(5).unwrap(),
-                "//! Context below",
-            )),
+            Row::Del(DelLine::new(6, "//! the greedy heuristics.")),
+            Row::Add(AddLine::new(4, "//! run UNCHANGED on top.")),
+            Row::Ctx(CtxLine::new(7, 5, "//! Context below")),
         ],
     };
     let collapsed = crate::collapse::collapse_hunk_rows(&h, None, None, rs);
     assert_eq!(collapsed.len(), 5);

@@ -854,14 +821,11 @@
 
 #[test]
 fn test_weights_min_containment_len_tuning() {
     let rs = lang_profile("rs");
-    let old_rows = vec![Row::Del(DelLine::new(
-        LineNum::new(1).unwrap(),
-        "let result = foo();",
-    ))];
+    let old_rows = vec![Row::Del(DelLine::new(1, "let result = foo();"))];
     let new_rows = vec![Row::Add(AddLine::new(
-        LineNum::new(1).unwrap(),
+        1,
         "let result = foo(); // suffix comment",
     ))];
     let cluster = ChangeCluster {
         preceding_ctx: vec!["fn test() {"],

@@ -889,72 +853,66 @@
 fn test_rewritten_comment_block_does_not_pair_across_offset_drift() {
     let rs = lang_profile("rs");
     let old_rows = vec![
         Row::Del(DelLine::new(
-            LineNum::new(132).unwrap(),
+            132,
             "    // A del run whose FIRST line did not move is a deleted block, not a",
         )),
         Row::Del(DelLine::new(
-            LineNum::new(133).unwrap(),
+            133,
             "    // relocation — the interior \"moved\" lines are coincidental same-text",
         )),
         Row::Del(DelLine::new(
-            LineNum::new(134).unwrap(),
+            134,
             "    // matches (the old `find_mount`'s `.iter()/.rfind()/.map()` chain",
         )),
         Row::Del(DelLine::new(
-            LineNum::new(135).unwrap(),
+            135,
             "    // verbatim-matching lines inside the NEW `get` method). The move would",
         )),
         Row::Del(DelLine::new(
-            LineNum::new(136).unwrap(),
+            136,
             "    // render the new method's chain as ≈ inside a clearly-added block —",
         )),
         Row::Del(DelLine::new(
-            LineNum::new(137).unwrap(),
+            137,
             "    // \"`self.filesystems` added, the rest moved?\" — misleading. The whole",
         )),
         Row::Del(DelLine::new(
-            LineNum::new(138).unwrap(),
+            138,
             "    // deleted block reads as deleted; the new method reads as added.",
         )),
     ];
     let new_rows = vec![
+        Row::Add(AddLine::new(133, "    // Block Move Cohesion Rule:")),
         Row::Add(AddLine::new(
-            LineNum::new(133).unwrap(),
-            "    // Block Move Cohesion Rule:",
-        )),
-        Row::Add(AddLine::new(
-            LineNum::new(134).unwrap(),
+            134,
             "    // In a multi-line deletion run (e.g. deleting a function), isolated matches",
         )),
         Row::Add(AddLine::new(
-            LineNum::new(135).unwrap(),
+            135,
             "    // (e.g. single-line attributes like `#[test]`, closing braces `}`, or",
         )),
         Row::Add(AddLine::new(
-            LineNum::new(136).unwrap(),
+            136,
             "    // interior method calls) are coincidental boilerplate, NOT code",
         )),
+        Row::Add(AddLine::new(137, "    // relocations.")),
+        Row::Add(AddLine::new(138, "    //")),
         Row::Add(AddLine::new(
-            LineNum::new(137).unwrap(),
-            "    // relocations.",
-        )),
-        Row::Add(AddLine::new(LineNum::new(138).unwrap(), "    //")),
-        Row::Add(AddLine::new(
-            LineNum::new(139).unwrap(),
+            139,
             "    // A deletion run is only marked moved if:",
         )),
         Row::Add(AddLine::new(
-            LineNum::new(140).unwrap(),
+            140,
             "    // - The ENTIRE deletion run moved, OR",
         )),
         Row::Add(AddLine::new(
-            LineNum::new(141).unwrap(),
+            141,
             "    // - A contiguous prefix block of >= 2 lines starting at run[0] moved.",
         )),
         Row::Add(AddLine::new(
-            LineNum::new(142).unwrap(),
+            142,
             "    // Otherwise, all lines in the deletion run remain normal deletions.",
         )),
     ];
     let cluster = ChangeCluster {

@@ -984,20 +942,14 @@
 fn test_symmetrical_block_reflow_involution() {
     let rs = lang_profile("rs");
     // Expand (1-to-2): statement head indentation matches (4 spaces)
     let old_rows_expand = vec![Row::Del(DelLine::new(
-        LineNum::new(10).unwrap(),
+        10,
         "    let result = compute_transform(alpha, beta);",
     ))];
     let new_rows_expand = vec![
-        Row::Add(AddLine::new(
-            LineNum::new(20).unwrap(),
-            "    let result = compute_transform(",
-        )),
-        Row::Add(AddLine::new(
-            LineNum::new(21).unwrap(),
-            "        alpha, beta);",
-        )),
+        Row::Add(AddLine::new(20, "    let result = compute_transform(")),
+        Row::Add(AddLine::new(21, "        alpha, beta);")),
     ];
     let cluster_expand = ChangeCluster {
         preceding_ctx: vec!["fn transform() {"],
         old_rows: old_rows_expand,

@@ -1016,19 +968,13 @@
     );
 
     // Collapse (2-to-1): exact inverse under diff reversal
     let old_rows_collapse = vec![
-        Row::Del(DelLine::new(
-            LineNum::new(20).unwrap(),
-            "    let result = compute_transform(",
-        )),
-        Row::Del(DelLine::new(
-            LineNum::new(21).unwrap(),
-            "        alpha, beta);",
-        )),
+        Row::Del(DelLine::new(20, "    let result = compute_transform(")),
+        Row::Del(DelLine::new(21, "        alpha, beta);")),
     ];
     let new_rows_collapse = vec![Row::Add(AddLine::new(
-        LineNum::new(10).unwrap(),
+        10,
         "    let result = compute_transform(alpha, beta);",
     ))];
     let cluster_collapse = ChangeCluster {
         preceding_ctx: vec!["fn transform() {"],

@@ -1052,20 +998,14 @@
 fn test_block_reflow_disqualified_on_head_indent_mismatch() {
     let rs = lang_profile("rs");
     // 1-to-2 candidate with mismatched head indentation (0 vs 4 spaces)
     let old_rows = vec![Row::Del(DelLine::new(
-        LineNum::new(10).unwrap(),
+        10,
         "let result = compute_transform(alpha, beta);",
     ))];
     let new_rows = vec![
-        Row::Add(AddLine::new(
-            LineNum::new(20).unwrap(),
-            "    let result = compute_transform(",
-        )),
-        Row::Add(AddLine::new(
-            LineNum::new(21).unwrap(),
-            "        alpha, beta);",
-        )),
+        Row::Add(AddLine::new(20, "    let result = compute_transform(")),
+        Row::Add(AddLine::new(21, "        alpha, beta);")),
     ];
     let cluster = ChangeCluster {
         preceding_ctx: vec!["fn transform() {"],
         old_rows,

@@ -1088,24 +1028,15 @@
     let rs = lang_profile("rs");
     // 1-to-3 expand where 2 lines match content tokens but 1 line has an
     // unmatched parameter
     let old_rows = vec![Row::Del(DelLine::new(
-        LineNum::new(10).unwrap(),
+        10,
         "let config = ClientConfigBuilder::new().with_timeout(30).build();",
     ))];
     let new_rows = vec![
-        Row::Add(AddLine::new(
-            LineNum::new(20).unwrap(),
-            "let config = ClientConfigBuilder::new()",
-        )),
-        Row::Add(AddLine::new(
-            LineNum::new(21).unwrap(),
-            "    .with_debug_payload()",
-        )),
-        Row::Add(AddLine::new(
-            LineNum::new(22).unwrap(),
-            "    .with_timeout(30).build();",
-        )),
+        Row::Add(AddLine::new(20, "let config = ClientConfigBuilder::new()")),
+        Row::Add(AddLine::new(21, "    .with_debug_payload()")),
+        Row::Add(AddLine::new(22, "    .with_timeout(30).build();")),
     ];
     let cluster = ChangeCluster {
         preceding_ctx: vec!["fn setup() {"],
         old_rows,

@@ -1131,24 +1062,18 @@
     let rs = lang_profile("rs");
     // 1-to-3 candidate where only 1 line matches content tokens (1/3 = 33% <
     // 50% threshold)
     let old_rows = vec![Row::Del(DelLine::new(
-        LineNum::new(10).unwrap(),
+        10,
         "let config = ClientConfigBuilder::new();",
     ))];
     let new_rows = vec![
+        Row::Add(AddLine::new(20, "let config = ClientConfigBuilder::new();")),
         Row::Add(AddLine::new(
-            LineNum::new(20).unwrap(),
-            "let config = ClientConfigBuilder::new();",
-        )),
-        Row::Add(AddLine::new(
-            LineNum::new(21).unwrap(),
+            21,
             "    let completely_unrelated = other_call();",
         )),
-        Row::Add(AddLine::new(
-            LineNum::new(22).unwrap(),
-            "    another_statement();",
-        )),
+        Row::Add(AddLine::new(22, "    another_statement();")),
     ];
     let cluster = ChangeCluster {
         preceding_ctx: vec!["fn setup() {"],
         old_rows,

@@ -1171,14 +1096,11 @@
     let rs = lang_profile("rs");
     // Indentation shift of 8 spaces (within max_indent_shift = 16)
     // similarity_ratio = 16 / 102 = 0.156 (< 0.25 threshold), so this ONLY
     // pairs as Mod if prefix containment succeeds.
-    let old_rows = vec![Row::Del(DelLine::new(
-        LineNum::new(10).unwrap(),
-        "    unmark_positions",
-    ))];
+    let old_rows = vec![Row::Del(DelLine::new(10, "    unmark_positions"))];
     let new_rows = vec![Row::Add(AddLine::new(
-        LineNum::new(20).unwrap(),
+        20,
         "            unmark_positions.extend(run.iter().copied().filter(|pos| moved_dels.contains(pos)));",
     ))];
     let cluster = ChangeCluster {
         preceding_ctx: vec!["fn process() {"],

@@ -1202,14 +1124,11 @@
     let rs = lang_profile("rs");
     // Indentation shift of 24 spaces (exceeds max_indent_shift = 16)
     // similarity_ratio = 16 / 102 = 0.156 (< 0.25 threshold), so with prefix
     // containment rejected, it must NOT pair as Mod.
-    let old_rows = vec![Row::Del(DelLine::new(
-        LineNum::new(10).unwrap(),
-        "unmark_positions",
-    ))];
+    let old_rows = vec![Row::Del(DelLine::new(10, "unmark_positions"))];
     let new_rows = vec![Row::Add(AddLine::new(
-        LineNum::new(20).unwrap(),
+        20,
         "                        unmark_positions.extend(run.iter().copied().filter(|pos| moved_dels.contains(pos)));",
     ))];
     let cluster = ChangeCluster {
         preceding_ctx: vec!["fn process() {"],

@@ -1233,15 +1152,12 @@
     let rs = lang_profile("rs");
     // Reverse direction: old row is the longer line, new row is the prefix
     // receiver
     let old_rows = vec![Row::Del(DelLine::new(
-        LineNum::new(10).unwrap(),
+        10,
         "            unmark_positions.extend(run.iter().copied().filter(|pos| moved_dels.contains(pos)));",
     ))];
-    let new_rows = vec![Row::Add(AddLine::new(
-        LineNum::new(20).unwrap(),
-        "    unmark_positions",
-    ))];
+    let new_rows = vec![Row::Add(AddLine::new(20, "    unmark_positions"))];
     let cluster = ChangeCluster {
         preceding_ctx: vec!["fn process() {"],
         old_rows,
         new_rows,

@@ -1262,14 +1178,11 @@
 fn test_prefix_containment_non_boundary_subword_rejected() {
     let rs = lang_profile("rs");
     // New line has unmark_positions as a prefix substring, but not at a token
     // boundary ('_' continues the identifier).
-    let old_rows = vec![Row::Del(DelLine::new(
-        LineNum::new(10).unwrap(),
-        "    unmark_positions",
-    ))];
+    let old_rows = vec![Row::Del(DelLine::new(10, "    unmark_positions"))];
     let new_rows = vec![Row::Add(AddLine::new(
-        LineNum::new(20).unwrap(),
+        20,
         "            unmark_positions_different_call(run.iter().copied().filter(|p| moved_dels.contains(p)));",
     ))];
     let cluster = ChangeCluster {
         preceding_ctx: vec!["fn process() {"],

@@ -1291,14 +1204,11 @@
 #[test]
 fn test_prefix_containment_comment_mismatch_rejected() {
     let rs = lang_profile("rs");
     // Old row is a comment, new row is code
-    let old_rows = vec![Row::Del(DelLine::new(
-        LineNum::new(10).unwrap(),
-        "    // unmark_positions",
-    ))];
+    let old_rows = vec![Row::Del(DelLine::new(10, "    // unmark_positions"))];
     let new_rows = vec![Row::Add(AddLine::new(
-        LineNum::new(20).unwrap(),
+        20,
         "            unmark_positions.extend(run.iter().copied().filter(|pos| moved_dels.contains(pos)));",
     ))];
     let cluster = ChangeCluster {
         preceding_ctx: vec!["fn process() {"],

@@ -1324,16 +1234,10 @@
     // Old: alpha();
     // New: zzzzz = 42;
     // Both followed by "}" (close_dist == 1). Indent diff == 0.0.
     // They share 0 tokens and should NOT be paired as Mod!
-    let old_rows = vec![Row::Del(DelLine::new(
-        LineNum::new(10).unwrap(),
-        "    alpha();",
-    ))];
-    let new_rows = vec![Row::Add(AddLine::new(
-        LineNum::new(20).unwrap(),
-        "    zzzzz = 42;",
-    ))];
+    let old_rows = vec![Row::Del(DelLine::new(10, "    alpha();"))];
+    let new_rows = vec![Row::Add(AddLine::new(20, "    zzzzz = 42;"))];
     let cluster = ChangeCluster {
         preceding_ctx: vec!["fn process() {"],
         old_rows,
         new_rows,

@@ -1369,9 +1273,9 @@
 #[test]
 fn test_scope_restricted_deletion_pairing() {
     use crate::{
         cluster::pairing::dp_pairing,
-        parse::{AddLine, CtxLine, DelLine, Hunk, LineNum},
+        parse::{AddLine, CtxLine, DelLine, Hunk},
     };
 
     let rs = lang_profile("rs");
     let old_content: &[&str] = &[

@@ -1403,25 +1307,13 @@
         new_start: 1,
         new_count: 4,
         section: String::new(),
         rows: vec![
-            Row::Ctx(CtxLine::new(
-                LineNum::new(1).unwrap(),
-                LineNum::new(1).unwrap(),
-                "fn alpha() {",
-            )),
-            Row::Del(DelLine::new(LineNum::new(2).unwrap(), "    let count = 0;")),
-            Row::Add(AddLine::new(LineNum::new(2).unwrap(), "    let total = 0;")),
-            Row::Ctx(CtxLine::new(
-                LineNum::new(3).unwrap(),
-                LineNum::new(3).unwrap(),
-                "    process();",
-            )),
-            Row::Ctx(CtxLine::new(
-                LineNum::new(4).unwrap(),
-                LineNum::new(4).unwrap(),
-                "}",
-            )),
+            Row::Ctx(CtxLine::new(1, 1, "fn alpha() {")),
+            Row::Del(DelLine::new(2, "    let count = 0;")),
+            Row::Add(AddLine::new(2, "    let total = 0;")),
+            Row::Ctx(CtxLine::new(3, 3, "    process();")),
+            Row::Ctx(CtxLine::new(4, 4, "}")),
         ],
         above_ctx: 0,
         below_ctx: 0,
     };

@@ -1441,10 +1333,10 @@
         new_start: 1,
         new_count: 2,
         section: String::new(),
         rows: vec![
-            Row::Del(DelLine::new(LineNum::new(1).unwrap(), "alpha")),
-            Row::Add(AddLine::new(LineNum::new(1).unwrap(), "omega")),
+            Row::Del(DelLine::new(1, "alpha")),
+            Row::Add(AddLine::new(1, "omega")),
         ],
         above_ctx: 0,
         below_ctx: 0,
     };

@@ -1469,20 +1361,17 @@
         new_start: 515,
         new_count: 1,
         section: String::new(),
         rows: vec![
+            Row::Del(DelLine::new(512, "pub(crate) fn is_statement_start(")),
+            Row::Del(DelLine::new(513, "    text: &str,")),
             Row::Del(DelLine::new(
-                LineNum::new(512).unwrap(),
-                "pub(crate) fn is_statement_start(",
-            )),
-            Row::Del(DelLine::new(LineNum::new(513).unwrap(), "    text: &str,")),
-            Row::Del(DelLine::new(
-                LineNum::new(514).unwrap(),
+                514,
                 "    profile: Option<&crate::syntax::profile::LangProfile>,",
             )),
-            Row::Del(DelLine::new(LineNum::new(515).unwrap(), ") -> bool {")),
+            Row::Del(DelLine::new(515, ") -> bool {")),
             Row::Add(AddLine::new(
-                LineNum::new(515).unwrap(),
+                515,
                 "pub(crate) fn is_statement_start(text: &str, profile: Option<&LangProfile>) -> bool {",
             )),
         ],
         above_ctx: 0,

@@ -1613,21 +1502,18 @@
         new_count: 4,
         section: String::new(),
         rows: vec![
             Row::Del(DelLine::new(
-                LineNum::new(9).unwrap(),
+                9,
                 "use crate::core::counts::{CountKind, FileCounts};",
             )),
-            Row::Add(AddLine::new(LineNum::new(8).unwrap(), "use crate::{")),
+            Row::Add(AddLine::new(8, "use crate::{")),
             Row::Add(AddLine::new(
-                LineNum::new(9).unwrap(),
+                9,
                 "    core::counts::{CountKind, FileCounts},",
             )),
-            Row::Add(AddLine::new(
-                LineNum::new(10).unwrap(),
-                "    theme::ThemePalette,",
-            )),
-            Row::Add(AddLine::new(LineNum::new(11).unwrap(), "};")),
+            Row::Add(AddLine::new(10, "    theme::ThemePalette,")),
+            Row::Add(AddLine::new(11, "};")),
         ],
         above_ctx: 0,
         below_ctx: 0,
     };

@@ -1651,21 +1537,18 @@
         new_count: 4,
         section: String::new(),
         rows: vec![
             Row::Del(DelLine::new(
-                LineNum::new(53).unwrap(),
+                53,
                 "    syntax::prelude::{CloseDelimiter, first_ascii_word},",
             )),
-            Row::Add(AddLine::new(LineNum::new(53).unwrap(), "    syntax::{")),
+            Row::Add(AddLine::new(53, "    syntax::{")),
             Row::Add(AddLine::new(
-                LineNum::new(54).unwrap(),
+                54,
                 "        prelude::{CloseDelimiter, first_ascii_word},",
             )),
-            Row::Add(AddLine::new(
-                LineNum::new(55).unwrap(),
-                "        profile::LangProfile,",
-            )),
-            Row::Add(AddLine::new(LineNum::new(56).unwrap(), "    },")),
+            Row::Add(AddLine::new(55, "        profile::LangProfile,")),
+            Row::Add(AddLine::new(56, "    },")),
         ],
         above_ctx: 0,
         below_ctx: 0,
     };

@@ -1694,21 +1577,21 @@
         new_count: 3,
         section: String::new(),
         rows: vec![
             Row::Del(DelLine::new(
-                LineNum::new(263).unwrap(),
+                263,
                 "    /// Falls back to `DiffuseTheme::DEFAULT` when detection is unavailable.",
             )),
             Row::Add(AddLine::new(
-                LineNum::new(263).unwrap(),
+                263,
                 "    /// Environment indicators only — never queries the terminal, so this is",
             )),
             Row::Add(AddLine::new(
-                LineNum::new(264).unwrap(),
+                264,
                 "    /// safe in one-shot (pager/pipe) modes. Falls back to",
             )),
             Row::Add(AddLine::new(
-                LineNum::new(265).unwrap(),
+                265,
                 "    /// `DiffuseTheme::DEFAULT` when detection is unavailable.",
             )),
         ],
         above_ctx: 0,

@@ -1729,62 +1612,44 @@
         new_count: 4,
         section: String::new(),
         rows: vec![
             Row::Del(DelLine::new(
-                LineNum::new(53).unwrap(),
+                53,
                 "    syntax::prelude::{CloseDelimiter, first_ascii_word},",
             )),
-            Row::Add(AddLine::new(LineNum::new(53).unwrap(), "    syntax::{")),
+            Row::Add(AddLine::new(53, "    syntax::{")),
             Row::Add(AddLine::new(
-                LineNum::new(54).unwrap(),
+                54,
                 "        prelude::{CloseDelimiter, first_ascii_word},",
             )),
-            Row::Add(AddLine::new(
-                LineNum::new(55).unwrap(),
-                "        profile::LangProfile,",
-            )),
-            Row::Add(AddLine::new(LineNum::new(56).unwrap(), "    },")),
+            Row::Add(AddLine::new(55, "        profile::LangProfile,")),
+            Row::Add(AddLine::new(56, "    },")),
         ],
         above_ctx: 0,
         below_ctx: 0,
     };
 
     let collapsed = crate::collapse::collapse_hunk_rows(&h, None, None, rs);
     assert_eq!(collapsed.len(), 4);
     match &collapsed[0] {
-        Row::Add(add_line) => {
-            assert_eq!(add_line.text, "    syntax::{");
-            assert_eq!(
-                add_line.del_text.as_deref(),
-                Some("    syntax::prelude::{CloseDelimiter, first_ascii_word},"),
-                "Companion prefix addition must link to the donor line"
-            );
+        Row::AuxAdd { line, spans, .. } => {
+            assert_eq!(line.text, "    syntax::{");
             assert!(
-                !add_line.spans.add.contains(&(0, add_line.text.len())),
+                !spans.add.contains(&(0, line.text.len())),
                 "Companion prefix addition must not be marked as a wholesale addition"
             );
         }
-        other => panic!("Expected Row::Add for prefix row, got {:?}", other),
+        other => panic!("Expected Row::AuxAdd for prefix row, got {:?}", other),
     }
 }
 
 #[test]
 fn test_cluster_product_cap_falls_back_to_wholesale() {
     let old_rows: Vec<Row> = (1..=20)
-        .map(|i| {
-            Row::Del(DelLine::new(
-                LineNum::new(i).unwrap(),
-                format!("let a{i} = {i};"),
-            ))
-        })
+        .map(|i| Row::Del(DelLine::new(i, format!("let a{i} = {i};"))))
         .collect();
     let new_rows: Vec<Row> = (1..=20)
-        .map(|i| {
-            Row::Add(AddLine::new(
-                LineNum::new(i).unwrap(),
-                format!("let a{i} = {i} + 1;"),
-            ))
-        })
+        .map(|i| Row::Add(AddLine::new(i, format!("let a{i} = {i} + 1;"))))
         .collect();
     let cluster = ChangeCluster {
         old_rows,
         new_rows,

@@ -1830,9 +1695,9 @@
 #[test]
 fn test_skyline_dp_2000_line_wholesale_replacement_pairs_into_mods() {
     use crate::{
         cluster::{ChangeCluster, dp},
-        parse::{AddLine, DelLine, LineNum},
+        parse::{AddLine, DelLine},
     };
 
     let count = 2000;
     let old_strings: Vec<String> = (0..count)

@@ -1844,24 +1709,14 @@
 
     let old_rows: Vec<Row> = old_strings
         .iter()
         .enumerate()
-        .map(|(i, s)| {
-            Row::Del(DelLine::new(
-                LineNum::new(i as u32 + 1).unwrap(),
-                s.as_str(),
-            ))
-        })
+        .map(|(i, s)| Row::Del(DelLine::new(i as u32 + 1, s.as_str())))
         .collect();
     let new_rows: Vec<Row> = new_strings
         .iter()
         .enumerate()
-        .map(|(i, s)| {
-            Row::Add(AddLine::new(
-                LineNum::new(i as u32 + 1).unwrap(),
-                s.as_str(),
-            ))
-        })
+        .map(|(i, s)| Row::Add(AddLine::new(i as u32 + 1, s.as_str())))
         .collect();
 
     let cluster = ChangeCluster {
         preceding_ctx: Vec::new(),

@@ -1893,9 +1748,9 @@
 #[test]
 fn test_skyline_dp_7000_line_wholesale_replacement_pairs_into_mods() {
     use crate::{
         cluster::{ChangeCluster, dp},
-        parse::{AddLine, DelLine, LineNum},
+        parse::{AddLine, DelLine},
     };
 
     let count = 7183;
     let old_strings: Vec<String> = (0..count)

@@ -1907,24 +1762,14 @@
 
     let old_rows: Vec<Row> = old_strings
         .iter()
         .enumerate()
-        .map(|(i, s)| {
-            Row::Del(DelLine::new(
-                LineNum::new(i as u32 + 1).unwrap(),
-                s.as_str(),
-            ))
-        })
+        .map(|(i, s)| Row::Del(DelLine::new(i as u32 + 1, s.as_str())))
         .collect();
     let new_rows: Vec<Row> = new_strings
         .iter()
         .enumerate()
-        .map(|(i, s)| {
-            Row::Add(AddLine::new(
-                LineNum::new(i as u32 + 1).unwrap(),
-                s.as_str(),
-            ))
-        })
+        .map(|(i, s)| Row::Add(AddLine::new(i as u32 + 1, s.as_str())))
         .collect();
 
     let cluster = ChangeCluster {
         preceding_ctx: Vec::new(),

@@ -1956,9 +1801,9 @@
 #[test]
 fn test_skyline_dp_asymmetric_burst_preserves_alignment() {
     use crate::{
         cluster::{ChangeCluster, dp},
-        parse::{AddLine, DelLine, LineNum},
+        parse::{AddLine, DelLine},
     };
 
     // 50 lines modified before burst, 40 lines added (asymmetric burst), 50
     // lines modified after burst

@@ -1981,24 +1826,14 @@
 
     let old_rows: Vec<Row> = old_strings
         .iter()
         .enumerate()
-        .map(|(i, s)| {
-            Row::Del(DelLine::new(
-                LineNum::new(i as u32 + 1).unwrap(),
-                s.as_str(),
-            ))
-        })
+        .map(|(i, s)| Row::Del(DelLine::new(i as u32 + 1, s.as_str())))
         .collect();
     let new_rows: Vec<Row> = new_strings
         .iter()
         .enumerate()
-        .map(|(i, s)| {
-            Row::Add(AddLine::new(
-                LineNum::new(i as u32 + 1).unwrap(),
-                s.as_str(),
-            ))
-        })
+        .map(|(i, s)| Row::Add(AddLine::new(i as u32 + 1, s.as_str())))
         .collect();
 
     let cluster = ChangeCluster {
         preceding_ctx: Vec::new(),

@@ -2092,24 +1927,14 @@
         preceding_ctx: Vec::new(),
         old_rows: old_texts
             .iter()
             .enumerate()
-            .map(|(i, t)| {
-                Row::Del(DelLine::new(
-                    LineNum::new(i as u32 + 1).unwrap(),
-                    (*t).to_string(),
-                ))
-            })
+            .map(|(i, t)| Row::Del(DelLine::new(i as u32 + 1, (*t).to_string())))
             .collect(),
         new_rows: new_texts
             .iter()
             .enumerate()
-            .map(|(i, t)| {
-                Row::Add(AddLine::new(
-                    LineNum::new(i as u32 + 1).unwrap(),
-                    (*t).to_string(),
-                ))
-            })
+            .map(|(i, t)| Row::Add(AddLine::new(i as u32 + 1, (*t).to_string())))
             .collect(),
         following_ctx: Vec::new(),
         del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,

@@ -2184,16 +2009,10 @@
     };
 
     let cluster = ChangeCluster {
         preceding_ctx: Vec::new(),
-        old_rows: vec![Row::Del(DelLine::new(
-            LineNum::new(1).unwrap(),
-            old_text.to_string(),
-        ))],
-        new_rows: vec![Row::Add(AddLine::new(
-            LineNum::new(1).unwrap(),
-            new_text.to_string(),
-        ))],
+        old_rows: vec![Row::Del(DelLine::new(1, old_text.to_string()))],
+        new_rows: vec![Row::Add(AddLine::new(1, new_text.to_string()))],
         following_ctx: Vec::new(),
         del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };

@@ -2311,14 +2130,14 @@
 
     let old_rows: Vec<Row> = old_lines
         .iter()
         .enumerate()
-        .map(|(i, s)| Row::Del(DelLine::new(LineNum::new(i as u32 + 1).unwrap(), s.clone())))
+        .map(|(i, s)| Row::Del(DelLine::new(i as u32 + 1, s.clone())))
         .collect();
     let new_rows: Vec<Row> = new_lines
         .iter()
         .enumerate()
-        .map(|(i, s)| Row::Add(AddLine::new(LineNum::new(i as u32 + 1).unwrap(), s.clone())))
+        .map(|(i, s)| Row::Add(AddLine::new(i as u32 + 1, s.clone())))
         .collect();
 
     let cluster = ChangeCluster {
         preceding_ctx: Vec::new(),

@@ -2358,9 +2177,9 @@
         old_rows: cluster.old_rows,
         new_rows: (0..300)
             .map(|i| {
                 Row::Add(AddLine::new(
-                    LineNum::new(i as u32 + 1).unwrap(),
+                    i as u32 + 1,
                     format!("    let totally_different_{i} = 999;"),
                 ))
             })
             .collect(),

@@ -2392,9 +2211,9 @@
     let old_rows: Vec<Row> = (0..300)
         .map(|i| {
             let t = tag(i);
             Row::Del(DelLine::new(
-                LineNum::new(i as u32 + 1).unwrap(),
+                i as u32 + 1,
                 format!(
                     "{{48;5;233}}{{38;5;238}}  {i}  fn process_item_unique_tag_{t}() {{ {i} }} {{0}}"
                 ),
             ))

@@ -2403,9 +2222,9 @@
     let new_rows: Vec<Row> = (0..300)
         .map(|i| {
             let t = tag(i);
             Row::Add(AddLine::new(
-                LineNum::new(i as u32 + 1).unwrap(),
+                i as u32 + 1,
                 format!(
                     "{{48;5;234}}\x1b[38;5;239m  {i}  fn process_item_unique_tag_{t}() {{ {i} }} {{0}}"
                 ),
             ))

@@ -2462,17 +2281,17 @@
     // attempt end to end (projection invariant + determinism).
     let old_rows: Vec<Row> = (1..=1100)
         .map(|i| {
             Row::Del(DelLine::new(
-                LineNum::new(i).unwrap(),
+                i,
                 format!("old line {i} with some content here"),
             ))
         })
         .collect();
     let new_rows: Vec<Row> = (1..=1100)
         .map(|i| {
             Row::Add(AddLine::new(
-                LineNum::new(i).unwrap(),
+                i,
                 format!("old line {i} with some content here!"),
             ))
         })
         .collect();

@@ -2494,12 +2313,12 @@
 fn test_guarded_dels_tail_candidates_parity() {
     let rs = lang_profile("rs");
     // Hunk with del and add lines
     let rows = vec![
-        Row::Del(DelLine::new(LineNum::new(1).unwrap(), "    let a = 1;")),
-        Row::Del(DelLine::new(LineNum::new(2).unwrap(), "    let b = 2;")),
-        Row::Add(AddLine::new(LineNum::new(1).unwrap(), "    let a = 10;")),
-        Row::Add(AddLine::new(LineNum::new(2).unwrap(), "    let b = 20;")),
+        Row::Del(DelLine::new(1, "    let a = 1;")),
+        Row::Del(DelLine::new(2, "    let b = 2;")),
+        Row::Add(AddLine::new(1, "    let a = 10;")),
+        Row::Add(AddLine::new(2, "    let b = 20;")),
     ];
     let h = Hunk {
         old_start: 1,
         old_count: 2,

@@ -2551,18 +2370,12 @@
     let dummy_nm = DpRowMeta::default();
 
     let cluster = ChangeCluster {
         preceding_ctx: Vec::new(),
-        old_rows: vec![Row::Del(DelLine::new(
-            LineNum::new(1).unwrap(),
-            old_text.to_string(),
-        ))],
+        old_rows: vec![Row::Del(DelLine::new(1, old_text.to_string()))],
         new_rows: vec![
-            Row::Add(AddLine::new(
-                LineNum::new(1).unwrap(),
-                "dummy row for offset".to_string(),
-            )),
-            Row::Add(AddLine::new(LineNum::new(2).unwrap(), new_text.to_string())),
+            Row::Add(AddLine::new(1, "dummy row for offset".to_string())),
+            Row::Add(AddLine::new(2, new_text.to_string())),
         ],
         following_ctx: Vec::new(),
         del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::LineComment,

@@ -2623,12 +2436,14 @@
         (
             Row::Mod {
                 old_line: d1,
                 new_line: a1,
+                ..
             },
             Row::Mod {
                 old_line: d2,
                 new_line: a2,
+                ..
             },
         ) => {
             assert!(d1.text.contains("вычисление_1"));
             assert!(a1.text.contains("вычисление_2"));

@@ -2647,18 +2462,15 @@
 #[test]
 fn test_slot_continuity_bonus_sized_to_evidence() {
     let rs = lang_profile("rs");
     let old_rows = vec![Row::Del(DelLine::new(
-        LineNum::new(3).unwrap(),
+        3,
         "        \" diffuse \u{2212}5 +20 ~3 \u{b7} crates/diffuse-tui/src/\"",
     ))];
     let new_rows = vec![
+        Row::Add(AddLine::new(3, "        \" diffuse \u{2212}5 +20 ~3\",")),
         Row::Add(AddLine::new(
-            LineNum::new(3).unwrap(),
-            "        \" diffuse \u{2212}5 +20 ~3\",",
-        )),
-        Row::Add(AddLine::new(
-            LineNum::new(4).unwrap(),
+            4,
             "        \"header must omit the directory prefix\"",
         )),
     ];
     let cluster = ChangeCluster {

@@ -2690,13 +2502,13 @@
 #[test]
 fn test_dissimilar_pair_stays_unpaired() {
     let rs = lang_profile("rs");
     let old_rows = vec![Row::Del(DelLine::new(
-        LineNum::new(3).unwrap(),
+        3,
         "        \" diffuse \u{2212}5 +20 ~3 \u{b7} crates/diffuse-tui/src/\"",
     ))];
     let new_rows = vec![Row::Add(AddLine::new(
-        LineNum::new(4).unwrap(),
+        4,
         "        \"header must omit the directory prefix\"",
     ))];
     let cluster = ChangeCluster {
         preceding_ctx: vec![],

@@ -2714,10 +2526,10 @@
 /// the rule's namesake case.
 #[test]
 fn test_short_closer_pairs_without_tail_bonus() {
     let rs = lang_profile("rs");
-    let old_rows = vec![Row::Del(DelLine::new(LineNum::new(10).unwrap(), "    }"))];
-    let new_rows = vec![Row::Add(AddLine::new(LineNum::new(20).unwrap(), "    };"))];
+    let old_rows = vec![Row::Del(DelLine::new(10, "    }"))];
+    let new_rows = vec![Row::Add(AddLine::new(20, "    };"))];
     let cluster = ChangeCluster {
         preceding_ctx: vec!["    foo();"],
         old_rows,
         new_rows,

@@ -2736,17 +2548,14 @@
 #[test]
 fn test_open_proximity_prefers_content_twin() {
     let rs = lang_profile("rs");
     let old_rows = vec![Row::Del(DelLine::new(
-        LineNum::new(3).unwrap(),
+        3,
         "        if alpha_condition_here {",
     ))];
     let new_rows = vec![
-        Row::Add(AddLine::new(LineNum::new(3).unwrap(), "        if x {")),
-        Row::Add(AddLine::new(
-            LineNum::new(4).unwrap(),
-            "        if alpha_condition_there {",
-        )),
+        Row::Add(AddLine::new(3, "        if x {")),
+        Row::Add(AddLine::new(4, "        if alpha_condition_there {")),
     ];
     let cluster = ChangeCluster {
         preceding_ctx: vec!["    fn f() {"],
         old_rows,

@@ -2774,16 +2583,10 @@
 /// is its obvious 95%-overlap counterpart. Must pair as Mod.
 #[test]
 fn test_surviving_duplicate_high_similarity_pairs_as_mod() {
     let rows = vec![
-        Row::Del(DelLine::new(
-            LineNum::new(10).unwrap(),
-            "        let x = 1;",
-        )),
-        Row::Add(AddLine::new(
-            LineNum::new(10).unwrap(),
-            "        let x = 2;",
-        )),
+        Row::Del(DelLine::new(10, "        let x = 1;")),
+        Row::Add(AddLine::new(10, "        let x = 2;")),
     ];
     let h = Hunk {
         old_start: 10,
         old_count: 1,

@@ -2816,13 +2619,13 @@
 #[test]
 fn test_surviving_duplicate_dissimilar_stays_unpaired() {
     let rows = vec![
         Row::Del(DelLine::new(
-            LineNum::new(10).unwrap(),
+            10,
             "        \" diffuse \u{2212}5 +20 ~3 \u{b7} crates/diffuse-tui/src/\"",
         )),
         Row::Add(AddLine::new(
-            LineNum::new(10).unwrap(),
+            10,
             "        \"header must omit the directory prefix\"",
         )),
     ];
     let h = Hunk {

@@ -2860,10 +2663,10 @@
 #[test]
 fn test_same_function_twin_pairs_as_mod() {
     let rs = lang_profile("rs");
     let rows = vec![
-        Row::Del(DelLine::new(LineNum::new(2).unwrap(), "        let x = 1;")),
-        Row::Add(AddLine::new(LineNum::new(2).unwrap(), "        let x = 2;")),
+        Row::Del(DelLine::new(2, "        let x = 1;")),
+        Row::Add(AddLine::new(2, "        let x = 2;")),
     ];
     let h = Hunk {
         old_start: 1,
         old_count: 3,

@@ -2888,10 +2691,10 @@
 #[test]
 fn test_different_function_twin_pairs_as_mod() {
     let rs = lang_profile("rs");
     let rows = vec![
-        Row::Del(DelLine::new(LineNum::new(2).unwrap(), "        let x = 1;")),
-        Row::Add(AddLine::new(LineNum::new(2).unwrap(), "        let x = 2;")),
+        Row::Del(DelLine::new(2, "        let x = 1;")),
+        Row::Add(AddLine::new(2, "        let x = 2;")),
     ];
     let h = Hunk {
         old_start: 1,
         old_count: 3,

@@ -2924,10 +2727,10 @@
 #[test]
 fn test_deleted_function_falls_back_to_file_counts() {
     let rs = lang_profile("rs");
     let rows = vec![
-        Row::Del(DelLine::new(LineNum::new(2).unwrap(), "        let x = 1;")),
-        Row::Add(AddLine::new(LineNum::new(2).unwrap(), "        let x = 2;")),
+        Row::Del(DelLine::new(2, "        let x = 1;")),
+        Row::Add(AddLine::new(2, "        let x = 2;")),
     ];
     let h = Hunk {
         old_start: 1,
         old_count: 3,

@@ -2950,13 +2753,13 @@
 
 fn return_cluster(dels: Vec<(&str, u32)>, adds: Vec<(&str, u32)>) -> ChangeCluster<'static> {
     let old_rows = dels
         .into_iter()
-        .map(|(t, n)| Row::Del(DelLine::new(LineNum::new(n).unwrap(), t)))
+        .map(|(t, n)| Row::Del(DelLine::new(n, t)))
         .collect();
     let new_rows = adds
         .into_iter()
-        .map(|(t, n)| Row::Add(AddLine::new(LineNum::new(n).unwrap(), t)))
+        .map(|(t, n)| Row::Add(AddLine::new(n, t)))
         .collect();
     ChangeCluster {
         preceding_ctx: vec![],
         old_rows,

@@ -3047,28 +2850,19 @@
         new_start: 1,
         new_count: 3,
         section: String::new(),
         rows: vec![
-            Row::Del(DelLine::new(
-                LineNum::new(1).unwrap(),
-                "        let prefix = format!(\"{r}@\");",
-            )),
-            Row::Del(DelLine::new(
-                LineNum::new(2).unwrap(),
-                "        let other = 1;",
-            )),
+            Row::Del(DelLine::new(1, "        let prefix = format!(\"{r}@\");")),
+            Row::Del(DelLine::new(2, "        let other = 1;")),
             Row::Add(AddLine::new(
-                LineNum::new(1).unwrap(),
+                1,
                 "            let prefix = format!(\"{repo_name}@\");",
             )),
             Row::Add(AddLine::new(
-                LineNum::new(2).unwrap(),
+                2,
                 "            let prefix = format!(\"{r}@\");",
             )),
-            Row::Add(AddLine::new(
-                LineNum::new(3).unwrap(),
-                "            let other = 1;",
-            )),
+            Row::Add(AddLine::new(3, "            let other = 1;")),
         ],
         above_ctx: 0,
         below_ctx: 0,
     };

@@ -3112,11 +2906,11 @@
         new_start: 1,
         new_count: 1,
         section: String::new(),
         rows: vec![
-            Row::Del(DelLine::new(LineNum::new(1).unwrap(), "        x();")),
-            Row::Del(DelLine::new(LineNum::new(2).unwrap(), "        x();")),
-            Row::Add(AddLine::new(LineNum::new(1).unwrap(), "        x();")),
+            Row::Del(DelLine::new(1, "        x();")),
+            Row::Del(DelLine::new(2, "        x();")),
+            Row::Add(AddLine::new(1, "        x();")),
         ],
         above_ctx: 0,
         below_ctx: 0,
     };

@@ -3158,12 +2952,12 @@
         new_start: 1,
         new_count: 2,
         section: String::new(),
         rows: vec![
-            Row::MovSrc(DelLine::new(LineNum::new(1).unwrap(), "        moved();")),
-            Row::Del(DelLine::new(LineNum::new(2).unwrap(), "        guarded();")),
-            Row::Add(AddLine::new(LineNum::new(1).unwrap(), "        moved();")),
-            Row::Add(AddLine::new(LineNum::new(2).unwrap(), "        guarded();")),
+            Row::mov_src(DelLine::new(1, "        moved();")),
+            Row::Del(DelLine::new(2, "        guarded();")),
+            Row::Add(AddLine::new(1, "        moved();")),
+            Row::Add(AddLine::new(2, "        guarded();")),
         ],
         above_ctx: 0,
         below_ctx: 0,
     };

@@ -3206,10 +3000,10 @@
         new_start: 1,
         new_count: 1,
         section: String::new(),
         rows: vec![
-            Row::Del(DelLine::new(LineNum::new(1).unwrap(), "   ")),
-            Row::Add(AddLine::new(LineNum::new(1).unwrap(), "   ")),
+            Row::Del(DelLine::new(1, "   ")),
+            Row::Add(AddLine::new(1, "   ")),
         ],
         above_ctx: 0,
         below_ctx: 0,
     };

@@ -3249,13 +3043,10 @@
         new_start: 4,
         new_count: 3,
         section: String::new(),
         rows: vec![
-            Row::Del(DelLine::new(LineNum::new(2).unwrap(), "        let x = 1;")),
-            Row::Add(AddLine::new(
-                LineNum::new(5).unwrap(),
-                "            let x = 1;",
-            )),
+            Row::Del(DelLine::new(2, "        let x = 1;")),
+            Row::Add(AddLine::new(5, "            let x = 1;")),
         ],
         above_ctx: 0,
         below_ctx: 0,
     };

@@ -3318,14 +3109,11 @@
         new_start: 1,
         new_count: 2,
         section: String::new(),
         rows: vec![
-            Row::Del(DelLine::new(LineNum::new(2).unwrap(), "        let x = 1;")),
-            Row::Add(AddLine::new(LineNum::new(2).unwrap(), "        let x = 2;")),
-            Row::Add(AddLine::new(
-                LineNum::new(5).unwrap(),
-                "            let x = 1;",
-            )),
+            Row::Del(DelLine::new(2, "        let x = 1;")),
+            Row::Add(AddLine::new(2, "        let x = 2;")),
+            Row::Add(AddLine::new(5, "            let x = 1;")),
         ],
         above_ctx: 0,
         below_ctx: 0,
     };

@@ -3367,10 +3155,10 @@
         new_start: 1,
         new_count: 1,
         section: String::new(),
         rows: vec![
-            Row::Del(DelLine::new(LineNum::new(1).unwrap(), "    x();")),
-            Row::Add(AddLine::new(LineNum::new(1).unwrap(), "    x();")),
+            Row::Del(DelLine::new(1, "    x();")),
+            Row::Add(AddLine::new(1, "    x();")),
         ],
         above_ctx: 0,
         below_ctx: 0,
     };
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/collapse/tests.rs</b> <code>(88kB −337B: -59 +50)</code></summary>

```diff
@@ -7,53 +7,55 @@
 use crate::{
     collapse::collapse_hunk_rows,
     merge::{RunKind, merged_runs},
     moves::mark_moves,
-    parse::{AddLine, CtxLine, DelLine, DiffFile, FileStatus, Hunk, LineNum, Row, RowKind},
+    parse::{AddLine, CtxLine, DelLine, DiffFile, FileStatus, Hunk, Row, RowKind},
 };
 use diffuse_syntax::registry::lang_profile;
 
 fn row(kind: RowKind, text: &str, new_line: Option<u32>, old_line: Option<u32>) -> Row {
     match kind {
         RowKind::Del => {
-            let num = old_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
+            let num = old_line.expect("Del row requires old_line in test helper");
             Row::Del(DelLine::new(num, text))
         }
         RowKind::Add => {
-            let num = new_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
+            let num = new_line.expect("Add row requires new_line in test helper");
             Row::Add(AddLine::new(num, text))
         }
         RowKind::Mod => {
-            let old_num = old_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
-            let new_num = new_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
-            Row::Mod {
-                old_line: DelLine::new(old_num, text),
-                new_line: AddLine::new(new_num, text),
-            }
+            let old_num = old_line.expect("Mod row requires old_line in test helper");
+            let new_num = new_line.expect("Mod row requires new_line in test helper");
+            Row::mod_row(DelLine::new(old_num, text), AddLine::new(new_num, text))
         }
         RowKind::Ctx => {
-            let old_num = old_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
-            let new_num = new_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
+            let old_num = old_line.expect("Ctx row requires old_line in test helper");
+            let new_num = new_line.expect("Ctx row requires new_line in test helper");
             Row::Ctx(CtxLine::new(old_num, new_num, text))
         }
         RowKind::Mov => {
-            if let Some(old) = old_line.and_then(LineNum::new) {
-                Row::MovSrc(DelLine::new(old, text))
+            if let Some(old) = old_line {
+                Row::mov_src(DelLine::new(old, text))
             } else {
-                let new_num = new_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
-                Row::MovTgt(AddLine::new(new_num, text))
+                let new_num =
+                    new_line.expect("Mov row requires new_line when not old_line in test helper");
+                Row::mov_tgt(AddLine::new(new_num, text))
             }
         }
-        RowKind::File | RowKind::Sep => Row::Ctx(CtxLine::new(LineNum::MIN, LineNum::MIN, text)),
+        RowKind::File | RowKind::Sep => Row::Sep(text.to_string()),
     }
 }
 
 fn moved_row(kind: RowKind, text: &str, new_line: Option<u32>, old_line: Option<u32>) -> Row {
-    let old_num = old_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
-    let new_num = new_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
     match kind {
-        RowKind::Del => Row::MovSrc(DelLine::new(old_num, text)),
-        _ => Row::MovTgt(AddLine::new(new_num, text)),
+        RowKind::Del => Row::mov_src(DelLine::new(
+            old_line.expect("old_line required in test helper"),
+            text,
+        )),
+        _ => Row::mov_tgt(AddLine::new(
+            new_line.expect("new_line required in test helper"),
+            text,
+        )),
     }
 }
 
 fn hunk(rows: Vec<Row>) -> Hunk {

@@ -204,9 +206,9 @@
     let profile = lang_profile("rs");
     let c = collapse_hunk_rows(&h, Some(&old_content), Some(&new_content), profile);
     let none_mod = c
         .iter()
-        .find(|r| r.kind() == RowKind::Mod && r.del_text() == Some("        None"))
+        .find(|r| r.kind() == RowKind::Mod && r.old_text() == Some("        None"))
         .expect("the None mod");
     assert_eq!(
         none_mod.new_line(),
         Some(155),

@@ -240,9 +242,9 @@
     let py = lang_profile("py");
     let c = collapse_hunk_rows(&h, Some(&old_content), Some(&new_content), py);
     let none_mod = c
         .iter()
-        .find(|r| r.kind() == RowKind::Mod && r.del_text() == Some("    return None"))
+        .find(|r| r.kind() == RowKind::Mod && r.old_text() == Some("    return None"))
         .expect("the None mod in python");
     assert_eq!(
         none_mod.new_line(),
         Some(155),

@@ -279,9 +281,9 @@
     assert_eq!(c.len(), 1, "one mod");
     let m = &c[0];
     assert_eq!(m.kind(), RowKind::Mod);
     assert_eq!(
-        m.del_text(),
+        m.old_text(),
         Some("        self.resolved_layers.iter().any(|l| l.path().join(sub_path).is_dir())"),
         "the collapsed del lines pair into unified old text"
     );
     let spans = m.spans().expect("spans");

@@ -291,9 +293,9 @@
         Vec::<(usize, usize)>::new(),
         "pure deletion mod: resolved_ strike only, method chain is shared context"
     );
     let runs = crate::merge::merged_runs(m);
-    assert_eq!(crate::merge::project_reverse(&runs), m.del_text().unwrap());
+    assert_eq!(crate::merge::project_reverse(&runs), m.old_text().unwrap());
     assert_eq!(crate::merge::project_forward(&runs), m.text());
 
     // The `let up` one-liner's reflowed tail: the `.find(…)` content of the
     // dropped del feeds back as common, so the `?;` reads common, not added.

@@ -330,9 +332,9 @@
     );
     let runs2 = crate::merge::merged_runs(m2);
     assert_eq!(
         crate::merge::project_reverse(&runs2),
-        m2.del_text().unwrap()
+        m2.old_text().unwrap()
     );
     assert_eq!(crate::merge::project_forward(&runs2), m2.text());
 }
 

@@ -604,9 +606,9 @@
         mod3.new_line(),
         Some(155),
         "pairs old None with Some(result)"
     );
-    assert_eq!(mod3.del_text(), Some("        None"));
+    assert_eq!(mod3.old_text(), Some("        None"));
     assert!(
         c.iter()
             .any(|r| r.kind() == RowKind::Add && r.new_line() == Some(151)),
         "the duplicate pop pair survives (not reflow-absorbed)"

@@ -1029,11 +1031,11 @@
         .iter()
         .find(|r| r.kind() == RowKind::Mod)
         .expect("the 1-to-1 mod row");
     assert_eq!(
-        rmod.del_text(),
+        rmod.old_text(),
         Some("        self.mount_stack"),
-        "the mod row's del_text is strictly single-line"
+        "the mod row's old_text is strictly single-line"
     );
     assert_eq!(rmod.new_line(), Some(1060));
     assert_eq!(
         c.iter().filter(|r| r.kind() == RowKind::Del).count(),

@@ -1183,16 +1185,16 @@
     let h = hunk(vec![
         row(
             RowKind::Del,
             "        self.resolved_layers = resolved;",
-            Some(612),
             None,
+            Some(612),
         ),
         row(
             RowKind::Add,
             "        self.layers = resolved;",
-            None,
             Some(770),
+            None,
         ),
     ]);
     let collapsed = collapse_hunk_rows(&h, None, None, None);
     println!("COLLAPSED: {:#?}", collapsed);

@@ -1501,9 +1503,9 @@
         .expect("row 81");
     let del_spans_81 = row_81.spans().map(|s| &s.del).cloned().unwrap_or_default();
     let del_texts_81: Vec<&str> = del_spans_81
         .iter()
-        .map(|&(s, e)| &row_81.del_text().unwrap()[s..e])
+        .map(|&(s, e)| &row_81.old_text().unwrap()[s..e])
         .collect();
     assert!(
         !del_texts_81.iter().any(|t| t.contains(");")),
         "row 81 must not delete `);` because `);` is on line 83: del_spans={del_texts_81:?}"

@@ -1626,25 +1628,18 @@
     ];
 
     let h = hunk(vec![
         Row::Ctx(CtxLine::new(
-            LineNum::new(2027).unwrap(),
-            LineNum::new(2028).unwrap(),
+            2027,
+            2028,
             "                  \"color\": \"text\",",
         )),
         Row::Del(DelLine::new(
-            LineNum::new(2028).unwrap(),
+            2028,
             "                  \"text\": \"        \"",
         )),
-        Row::Add(AddLine::new(
-            LineNum::new(2029).unwrap(),
-            "                  \"text\": \"    \"",
-        )),
-        Row::Ctx(CtxLine::new(
-            LineNum::new(2029).unwrap(),
-            LineNum::new(2030).unwrap(),
-            "                },",
-        )),
+        Row::Add(AddLine::new(2029, "                  \"text\": \"    \"")),
+        Row::Ctx(CtxLine::new(2029, 2030, "                },")),
     ]);
 
     let profile = lang_profile("json");
     let c = collapse_hunk_rows(&h, Some(&old_content), Some(&new_content), profile);

@@ -1658,9 +1653,9 @@
     let m = mod_row.unwrap();
     assert_eq!(m.old_line(), Some(2028));
     assert_eq!(m.new_line(), Some(2029));
     assert_eq!(
-        m.del_text(),
+        m.old_text(),
         Some("                  \"text\": \"        \"")
     );
     assert_eq!(m.text(), "                  \"text\": \"    \"");
 }

@@ -1776,23 +1771,25 @@
     assert_eq!(collapsed.len(), 32, "Expected 32 Mod rows");
     for (idx, r) in collapsed.iter().enumerate() {
         let i = idx + 1;
         match r {
-            Row::Mod { old_line, new_line } => {
-                assert_eq!(old_line.num.get(), i as u32);
-                assert_eq!(new_line.num.get(), i as u32);
+            Row::Mod {
+                old_line,
+                new_line,
+                spans,
+                ..
+            } => {
+                assert_eq!(old_line.num, i as u32);
+                assert_eq!(new_line.num, i as u32);
                 assert_eq!(
                     old_line.text,
                     format!("    let count_{i} = calculate_value(param_{i});")
                 );
                 assert_eq!(
                     new_line.text,
                     format!("    let count_{i} = calculate_value(param_{i}, extra_flag);")
                 );
-                assert!(
-                    !new_line.spans.is_empty(),
-                    "Mod row must have subword spans"
-                );
+                assert!(!spans.is_empty(), "Mod row must have subword spans");
             }
             _ => panic!("Expected Row::Mod at index {idx}, got {r:?}"),
         }
     }

@@ -2439,9 +2436,9 @@
         .iter()
         .enumerate()
         .filter(|(_, r)| {
             matches!(r.group(), Some(RowGroup::Aux { anchor }) if anchor == 191)
-                && matches!(r, Row::Add(_) | Row::MovTgt(_))
+                && matches!(r, Row::AuxAdd { .. } | Row::MovTgt { .. })
         })
         .collect();
 
     assert!(

@@ -2575,12 +2572,9 @@
     ]);
     let rs = lang_profile("rs");
     let c = collapse_hunk_rows(&h, None, None, rs);
 
-    let anchor = c
-        .iter()
-        .find(|r| r.old_line_num().map(|n| n.get()) == Some(134))
-        .unwrap();
+    let anchor = c.iter().find(|r| r.old_line_num() == Some(134)).unwrap();
     let anchor_runs = merged_runs(anchor);
     // Anchor row assert_eq!( must not contain any deleted paren
     let has_paren_del = anchor_runs
         .iter()

@@ -2592,12 +2586,9 @@
     );
 
     // Continuation row 1 carries super::resolve_theme call, added arguments,
     // closing delimiters, and deleted space
-    let aux1 = c
-        .iter()
-        .find(|r| r.new_line_num().map(|n| n.get()) == Some(135))
-        .unwrap();
+    let aux1 = c.iter().find(|r| r.new_line_num() == Some(135)).unwrap();
     let aux1_runs = merged_runs(aux1);
     assert_eq!(
         aux1_runs,
         vec![
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/counts/tests.rs</b> <code>(4.3kB −55B: -3 +3)</code></summary>

```diff
@@ -3,17 +3,17 @@
 use crate::{
     collapse::collapse_hunk_rows,
     counts::{CountKind, FileCounts, file_counts},
     moves::mark_moves,
-    parse::{AddLine, DelLine, DiffFile, FileStatus, Hunk, LineNum, Row},
+    parse::{AddLine, DelLine, DiffFile, FileStatus, Hunk, Row},
 };
 
 fn del(num: u32, text: &str) -> Row {
-    Row::Del(DelLine::new(LineNum::new(num).unwrap(), text))
+    Row::Del(DelLine::new(num, text))
 }
 
 fn add(num: u32, text: &str) -> Row {
-    Row::Add(AddLine::new(LineNum::new(num).unwrap(), text))
+    Row::Add(AddLine::new(num, text))
 }
 
 fn hunk(rows: Vec<Row>) -> Hunk {
     Hunk {
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/lcs/tests.rs</b> <code>(37kB −221B: -12 +5)</code></summary>

```diff
@@ -513,20 +513,13 @@
     let new_line = r#"{"t":"line","kind":"mod","newLine":111,"oldLine":86,"text":"  run with the extension).","delText":"  and expectations).","spans":{"del":[[0,20]],"add":[[0,26]]},"runs":[{"kind":"common","color":"text","text":"  "},{"kind":"del","text":"and expectations)."},{"kind":"add","color":"text","text":"run with the extension)."}]}"#;
     let profile = diffuse_syntax::registry::lang_profile("json");
     let ws = word_spans_with_profile(old_line, new_line, profile);
 
-    let r = crate::parse::Row::Mod {
-        old_line: crate::parse::DelLine {
-            num: crate::parse::LineNum::new(90).unwrap(),
-            text: old_line.to_string(),
-            group: None,
-        },
-        new_line: crate::parse::AddLine::with_spans(
-            crate::parse::LineNum::new(90).unwrap(),
-            new_line.to_string(),
-            ws,
-        ),
-    };
+    let r = crate::parse::Row::mod_with_spans(
+        crate::parse::DelLine::new(90, old_line),
+        crate::parse::AddLine::new(90, new_line),
+        ws,
+    );
     let runs = merged_runs(&r);
     // Find the run that adds the new object: it must start cleanly with
     // {"kind":"common" rather than splitting "kind" from its value.
     let add_run = runs
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/merge/tests.rs</b> <code>(27kB −0.6kB: -53 +37)</code></summary>

```diff
@@ -2,18 +2,19 @@
 
 use crate::{
     lcs::{char_slice, word_spans, word_spans_with_profile},
     merge::*,
-    parse::{AddLine, DelLine, LineNum, Row},
+    parse::{AddLine, DelLine, Row},
     tape::AlignmentTape,
 };
 use diffuse_syntax::registry::lang_profile;
 
 fn mk(del: &str, add: &str) -> Row {
-    Row::Mod {
-        old_line: DelLine::new(LineNum::new(1).unwrap(), del),
-        new_line: AddLine::with_spans(LineNum::new(1).unwrap(), add, word_spans(del, add)),
-    }
+    Row::mod_with_spans(
+        DelLine::new(1, del),
+        AddLine::new(1, add),
+        word_spans(del, add),
+    )
 }
 
 // Subword inline mod: an identifier modification (prefix_middle_suffix ->
 // prefix_suffix) renders cleanly inline with common context and struck middle_,

@@ -203,14 +204,13 @@
         ("\u{200b}self.x", " self.x"),
         ("\u{3000}self.x", "   self.x"),
     ];
     for (del, add) in cases {
-        let r = Row::MovTgt(AddLine::with_donor(
-            LineNum::new(1).unwrap(),
-            add,
-            del,
+        let r = Row::mod_with_spans(
+            DelLine::new(1, del),
+            AddLine::new(1, add),
             word_spans(del, add),
-        ));
+        );
         let runs = merged_runs(&r);
         let kinds: Vec<RunKind> = runs.iter().map(|x| x.kind).collect();
         assert!(
             kinds.contains(&RunKind::Del) && kinds.contains(&RunKind::Add),

@@ -542,12 +542,9 @@
     let new =
         "│        ├── package.json   builds the extension bundle (native diffuse TUI wrapper)";
     let profile = diffuse_syntax::registry::lang_profile("md");
     let ws = crate::lcs::word_spans_with_profile(old, new, profile);
-    let r = Row::Mod {
-        old_line: DelLine::new(LineNum::new(1).unwrap(), old),
-        new_line: AddLine::with_spans(LineNum::new(1).unwrap(), new, ws),
-    };
+    let r = Row::mod_with_spans(DelLine::new(1, old), AddLine::new(1, new), ws);
     let runs = merged_runs(&r);
     assert_eq!(project_reverse(&runs), old);
     assert_eq!(project_forward(&runs), new);
 }

@@ -569,58 +566,45 @@
         parse::{CtxLine, Spans},
     };
 
     // Non-mod row returns false
-    let ctx = Row::Ctx(CtxLine::new(
-        LineNum::new(1).unwrap(),
-        LineNum::new(1).unwrap(),
-        "hello",
-    ));
+    let ctx = Row::Ctx(CtxLine::new(1, 1, "hello"));
     assert!(!is_wholesale_replacement(&ctx));
 
     // Both empty returns false
     assert!(!is_wholesale_replacement_spans("", "", &Spans::default()));
 
     // Partial mod row returns false
-    let r_partial = Row::Mod {
-        old_line: DelLine::new(LineNum::new(1).unwrap(), "hello world"),
-        new_line: AddLine::with_spans(
-            LineNum::new(1).unwrap(),
-            "hello rust",
-            Spans {
-                del: vec![(6, 11)],
-                add: vec![(6, 10)],
-            },
-        ),
-    };
+    let r_partial = Row::mod_with_spans(
+        DelLine::new(1, "hello world"),
+        AddLine::new(1, "hello rust"),
+        Spans {
+            del: vec![(6, 11)],
+            add: vec![(6, 10)],
+        },
+    );
     assert!(!is_wholesale_replacement(&r_partial));
 
     // Common indent returns false
-    let r_indent = Row::Mod {
-        old_line: DelLine::new(LineNum::new(1).unwrap(), "  foo"),
-        new_line: AddLine::with_spans(
-            LineNum::new(1).unwrap(),
-            "  bar",
-            Spans {
-                del: vec![(0, 5)],
-                add: vec![(0, 5)],
-            },
-        ),
-    };
+    let r_indent = Row::mod_with_spans(
+        DelLine::new(1, "  foo"),
+        AddLine::new(1, "  bar"),
+        Spans {
+            del: vec![(0, 5)],
+            add: vec![(0, 5)],
+        },
+    );
     assert!(!is_wholesale_replacement(&r_indent));
 
     // Completely struck out and added returns true
-    let r_wholesale = Row::Mod {
-        old_line: DelLine::new(LineNum::new(1).unwrap(), "alpha"),
-        new_line: AddLine::with_spans(
-            LineNum::new(1).unwrap(),
-            "beta",
-            Spans {
-                del: vec![(0, 5)],
-                add: vec![(0, 4)],
-            },
-        ),
-    };
+    let r_wholesale = Row::mod_with_spans(
+        DelLine::new(1, "alpha"),
+        AddLine::new(1, "beta"),
+        Spans {
+            del: vec![(0, 5)],
+            add: vec![(0, 4)],
+        },
+    );
     assert!(is_wholesale_replacement(&r_wholesale));
 }
 
 // The render path historically rebuilt its own unprofiled tape while
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/moves/tests.rs</b> <code>(11kB −55B: -3 +3)</code></summary>

```diff
@@ -1,15 +1,15 @@
 //! Unit tests for exact move detection and block move rules.
 
 use super::*;
-use crate::parse::{AddLine, DelLine, FileStatus, Hunk, LineNum, Row};
+use crate::parse::{AddLine, DelLine, FileStatus, Hunk, Row};
 
 fn del(num: u32, text: &str) -> Row {
-    Row::Del(DelLine::new(LineNum::new(num).unwrap(), text))
+    Row::Del(DelLine::new(num, text))
 }
 
 fn add(num: u32, text: &str) -> Row {
-    Row::Add(AddLine::new(LineNum::new(num).unwrap(), text))
+    Row::Add(AddLine::new(num, text))
 }
 
 fn file(hunks: Vec<Hunk>) -> DiffFile {
     DiffFile {
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/parse/tests.rs</b> <code>(9kB +1.9kB: -5 +68)</code></summary>

```diff
@@ -132,19 +132,46 @@
     assert_eq!(rev_spans.add, spans.del);
     assert_eq!(rev_spans.reverse(), spans);
 
     // Mod row reverse
-    let mod_row = Row::Mod {
-        old_line: DelLine::new(LineNum::new(38).unwrap(), "old line text"),
-        new_line: AddLine::with_spans(LineNum::new(42).unwrap(), "new line text", spans.clone()),
-    };
+    let mod_row = Row::mod_with_spans(
+        DelLine::new(38, "old line text"),
+        AddLine::new(42, "new line text"),
+        spans.clone(),
+    );
     let rev_mod = mod_row.reverse();
     assert_eq!(rev_mod.kind(), RowKind::Mod);
     assert_eq!(rev_mod.text(), "old line text");
-    assert_eq!(rev_mod.del_text(), Some("new line text"));
+    assert_eq!(rev_mod.old_text(), Some("new line text"));
     assert_eq!(rev_mod.new_line(), Some(38));
     assert_eq!(rev_mod.old_line(), Some(42));
     assert_eq!(rev_mod.reverse(), mod_row);
+
+    // MovSrc <-> MovTgt reverse
+    let mov_src = Row::MovSrc {
+        line: DelLine::new(10, "moved text"),
+        spans: spans.clone(),
+        cached_runs: vec![(crate::merge::RunKind::MovedSrc, "moved text".to_string())],
+    };
+    let rev_mov = mov_src.reverse();
+    assert_eq!(rev_mov.kind(), RowKind::Mov);
+    assert_eq!(rev_mov.new_line(), Some(10));
+    assert_eq!(rev_mov.reverse(), mov_src);
+
+    // AuxAdd <-> AuxDel reverse
+    let aux_add = Row::AuxAdd {
+        anchor: 100,
+        line: AddLine::new(105, "aux text"),
+        spans: spans.clone(),
+        cached_runs: vec![(crate::merge::RunKind::MovedTgt, "aux text".to_string())],
+    };
+    let rev_aux = aux_add.reverse();
+    assert_eq!(
+        rev_aux.group(),
+        Some(crate::parse::RowGroup::Aux { anchor: 100 })
+    );
+    assert_eq!(rev_aux.old_line(), Some(105));
+    assert_eq!(rev_aux.reverse(), aux_add);
 }
 
 #[test]
 fn test_parse_diff_tab_terminated_paths() {

@@ -250,4 +277,40 @@
     assert_eq!(files[0].status, FileStatus::Unmodified);
     assert!(is_valid_diff_file(&files[0]));
     assert_eq!(files[0].status.reverse(), FileStatus::Unmodified);
 }
+
+#[test]
+#[should_panic(expected = "line number must be non-zero (1-based)")]
+fn test_del_line_zero_precondition() {
+    let _ = DelLine::new(0, "deleted text");
+}
+
+#[test]
+#[should_panic(expected = "line number must be non-zero (1-based)")]
+fn test_add_line_zero_precondition() {
+    let _ = AddLine::new(0, "added text");
+}
+
+#[test]
+#[should_panic(expected = "old_pos line number must be non-zero (1-based)")]
+fn test_ctx_line_zero_old_pos_precondition() {
+    let _ = CtxLine::new(0, 1, "context text");
+}
+
+#[test]
+#[should_panic(expected = "new_pos line number must be non-zero (1-based)")]
+fn test_ctx_line_zero_new_pos_precondition() {
+    let _ = CtxLine::new(1, 0, "context text");
+}
+
+#[test]
+#[should_panic(expected = "anchor line number must be non-zero (1-based)")]
+fn test_row_aux_add_zero_anchor_precondition() {
+    let _ = Row::aux_add(0, AddLine::new(1, "text"), Spans::default(), Vec::new());
+}
+
+#[test]
+#[should_panic(expected = "anchor line number must be non-zero (1-based)")]
+fn test_row_aux_del_zero_anchor_precondition() {
+    let _ = Row::aux_del(0, DelLine::new(1, "text"), Spans::default(), Vec::new());
+}
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/pipeline/tests.rs</b> <code>(88kB −398B: -25 +13)</code></summary>

```diff
@@ -5,9 +5,9 @@
 use super::*;
 use crate::{
     lcs::word_spans,
     merge::{RunKind, display_text},
-    parse::{AddLine, DelLine, DiffFile, LineNum, Row, RowKind},
+    parse::{AddLine, DelLine, DiffFile, Row, RowKind},
 };
 
 #[test]
 fn test_fence_delimiter_line_preserves_comment_prefix_color() {

@@ -57,16 +57,13 @@
     // Row 1078: `lowers` is deleted before `non-top-upper layers` is added, and
     // trailing `layer's markers —` lands at the end
     let old_1078 = "// Walk the lowers top → bottom, honoring each layer's markers —";
     let new_1078 = "// Walk the non-top-upper layers top → bottom, honoring each";
-    let r_1078 = Row::Mod {
-        old_line: DelLine::new(LineNum::new(1078).unwrap(), old_1078),
-        new_line: AddLine::with_spans(
-            LineNum::new(1078).unwrap(),
-            new_1078,
-            word_spans(old_1078, new_1078),
-        ),
-    };
+    let r_1078 = Row::mod_with_spans(
+        DelLine::new(1078, old_1078),
+        AddLine::new(1078, new_1078),
+        word_spans(old_1078, new_1078),
+    );
     let runs_1078 = crate::merge::merged_runs(&r_1078);
     let non_common_1078: Vec<(RunKind, &str)> = runs_1078
         .iter()
         .filter(|r| r.kind != RunKind::Ctx)

@@ -85,16 +82,13 @@
     // Row 1079: `layer's markers — ` adds at start, `upper`->`layer` pairs,
     // `whiteouts...` strikes at end of `carries` (not inside `ca...rries`)
     let old_1079 = "// a frozen (snapshotted) upper carries whiteouts and opaque dirs";
     let new_1079 = "// layer's markers — a frozen (snapshotted) layer carries";
-    let r_1079 = Row::Mod {
-        old_line: DelLine::new(LineNum::new(1079).unwrap(), old_1079),
-        new_line: AddLine::with_spans(
-            LineNum::new(1079).unwrap(),
-            new_1079,
-            word_spans(old_1079, new_1079),
-        ),
-    };
+    let r_1079 = Row::mod_with_spans(
+        DelLine::new(1079, old_1079),
+        AddLine::new(1079, new_1079),
+        word_spans(old_1079, new_1079),
+    );
     let runs_1079 = crate::merge::merged_runs(&r_1079);
     let non_common_1079: Vec<(RunKind, &str)> = runs_1079
         .iter()
         .filter(|r| r.kind != RunKind::Ctx)

@@ -1432,12 +1426,9 @@
     let profile = diffuse_syntax::registry::lang_profile("rs");
     let del = "    assert_eq!(f.hunks[0].rows.len(), 8); // lines 10..=17";
     let add = "    assert_eq!(f.hunks[0].rows.len(), 18); // lines 5..=22 (6 above + mod11 + ctx12..15 + mod16 + 6 below)";
     let spans = word_spans_with_profile(del, add, profile);
-    let plain = Row::Mod {
-        old_line: DelLine::new(LineNum::new(1).unwrap(), del),
-        new_line: AddLine::with_spans(LineNum::new(1).unwrap(), add, spans.clone()),
-    };
+    let plain = Row::mod_with_spans(DelLine::new(1, del), AddLine::new(1, add), spans.clone());
     let kinds = |runs: &[OutputRun]| {
         runs.iter()
             .map(|r| (format!("{:?}", r.kind), r.text.to_string()))
             .collect::<Vec<_>>()

@@ -1448,12 +1439,9 @@
         "uncached row keeps the legacy wholesale render"
     );
 
     let (_, runs) = word_spans_and_runs_with_profile(del, add, profile);
-    let stored = Row::Mod {
-        old_line: DelLine::new(LineNum::new(1).unwrap(), del),
-        new_line: AddLine::with_spans(LineNum::new(1).unwrap(), add, spans).with_cached_runs(runs),
-    };
+    let stored = Row::mod_with_alignment(DelLine::new(1, del), AddLine::new(1, add), spans, runs);
     let rendered = kinds(&colored_runs(&stored, None, &[]));
     for want in [("Del", "10"), ("Add", "5"), ("Ctx", "..="), ("Del", "17")] {
         assert!(
             rendered.contains(&(want.0.to_string(), want.1.to_string())),
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/shift/tests.rs</b> <code>(11kB −2.4kB: -126 +58)</code></summary>

```diff
@@ -1,8 +1,8 @@
 //! Unit tests for diff identity shift transformations.
 
 use super::*;
-use crate::parse::{AddLine, CtxLine, DelLine, Hunk, LineNum, Row};
+use crate::parse::{AddLine, CtxLine, DelLine, Hunk, Row};
 use diffuse_syntax::registry::lang_profile;
 
 fn hunk(rows: Vec<Row>) -> Hunk {
     Hunk {

@@ -19,27 +19,16 @@
 
 #[test]
 fn test_max_shift_down_rows() {
     let h = hunk(vec![
-        Row::Del(DelLine::new(LineNum::new(10).unwrap(), "old line")),
-        Row::Add(AddLine::new(LineNum::new(20).unwrap(), "line 1")),
-        Row::Add(AddLine::new(LineNum::new(21).unwrap(), "    }")),
-        Row::Add(AddLine::new(LineNum::new(22).unwrap(), "")),
-        Row::Add(AddLine::new(
-            LineNum::new(23).unwrap(),
-            "    pub fn next() {}",
-        )),
-        Row::Add(AddLine::new(LineNum::new(24).unwrap(), "    }")),
-        Row::Ctx(CtxLine::new(
-            LineNum::new(15).unwrap(),
-            LineNum::new(25).unwrap(),
-            "    }",
-        )),
-        Row::Ctx(CtxLine::new(
-            LineNum::new(16).unwrap(),
-            LineNum::new(26).unwrap(),
-            "",
-        )),
+        Row::Del(DelLine::new(10, "old line")),
+        Row::Add(AddLine::new(20, "line 1")),
+        Row::Add(AddLine::new(21, "    }")),
+        Row::Add(AddLine::new(22, "")),
+        Row::Add(AddLine::new(23, "    pub fn next() {}")),
+        Row::Add(AddLine::new(24, "    }")),
+        Row::Ctx(CtxLine::new(15, 25, "    }")),
+        Row::Ctx(CtxLine::new(16, 26, "")),
     ]);
 
     let max_rows = max_shift_down_rows(&h, 2, 6);
     assert_eq!(

@@ -50,26 +39,15 @@
 
 #[test]
 fn test_apply_shift_down_identity() {
     let mut h = hunk(vec![
-        Row::Del(DelLine::new(LineNum::new(10).unwrap(), "old line")),
-        Row::Add(AddLine::new(LineNum::new(20).unwrap(), "line 1")),
-        Row::Add(AddLine::new(LineNum::new(21).unwrap(), "    }")),
-        Row::Add(AddLine::new(LineNum::new(22).unwrap(), "")),
-        Row::Add(AddLine::new(
-            LineNum::new(23).unwrap(),
-            "    pub fn next() {}",
-        )),
-        Row::Ctx(CtxLine::new(
-            LineNum::new(12).unwrap(),
-            LineNum::new(24).unwrap(),
-            "    }",
-        )),
-        Row::Ctx(CtxLine::new(
-            LineNum::new(13).unwrap(),
-            LineNum::new(25).unwrap(),
-            "",
-        )),
+        Row::Del(DelLine::new(10, "old line")),
+        Row::Add(AddLine::new(20, "line 1")),
+        Row::Add(AddLine::new(21, "    }")),
+        Row::Add(AddLine::new(22, "")),
+        Row::Add(AddLine::new(23, "    pub fn next() {}")),
+        Row::Ctx(CtxLine::new(12, 24, "    }")),
+        Row::Ctx(CtxLine::new(13, 25, "")),
     ]);
 
     apply_shift_down_identity(&mut h, 2, 5, 2);
 

@@ -135,22 +113,14 @@
                 new_start: 10,
                 new_count: 3,
                 section: String::new(),
                 rows: vec![
-                    Row::Ctx(CtxLine::new(
-                        LineNum::new(10).unwrap(),
-                        LineNum::new(10).unwrap(),
-                        "line 10",
-                    )),
-                    Row::Mod {
-                        old_line: DelLine::new(LineNum::new(11).unwrap(), "line 11"),
-                        new_line: AddLine::new(LineNum::new(11).unwrap(), "line 11 modified"),
-                    },
-                    Row::Ctx(CtxLine::new(
-                        LineNum::new(12).unwrap(),
-                        LineNum::new(12).unwrap(),
-                        "line 12",
-                    )),
+                    Row::Ctx(CtxLine::new(10, 10, "line 10")),
+                    Row::mod_row(
+                        DelLine::new(11, "line 11"),
+                        AddLine::new(11, "line 11 modified"),
+                    ),
+                    Row::Ctx(CtxLine::new(12, 12, "line 12")),
                 ],
                 above_ctx: 1,
                 below_ctx: 1,
             },

@@ -160,22 +130,14 @@
                 new_start: 15,
                 new_count: 3,
                 section: String::new(),
                 rows: vec![
-                    Row::Ctx(CtxLine::new(
-                        LineNum::new(15).unwrap(),
-                        LineNum::new(15).unwrap(),
-                        "line 15",
-                    )),
-                    Row::Mod {
-                        old_line: DelLine::new(LineNum::new(16).unwrap(), "line 16"),
-                        new_line: AddLine::new(LineNum::new(16).unwrap(), "line 16 modified"),
-                    },
-                    Row::Ctx(CtxLine::new(
-                        LineNum::new(17).unwrap(),
-                        LineNum::new(17).unwrap(),
-                        "line 17",
-                    )),
+                    Row::Ctx(CtxLine::new(15, 15, "line 15")),
+                    Row::mod_row(
+                        DelLine::new(16, "line 16"),
+                        AddLine::new(16, "line 16 modified"),
+                    ),
+                    Row::Ctx(CtxLine::new(17, 17, "line 17")),
                 ],
                 above_ctx: 1,
                 below_ctx: 1,
             },

@@ -215,12 +177,12 @@
             old_count: 1,
             new_start: 10,
             new_count: 1,
             section: String::new(),
-            rows: vec![Row::Mod {
-                old_line: DelLine::new(LineNum::new(10).unwrap(), "line 10"),
-                new_line: AddLine::new(LineNum::new(10).unwrap(), "line 10 mod"),
-            }],
+            rows: vec![Row::mod_row(
+                DelLine::new(10, "line 10"),
+                AddLine::new(10, "line 10 mod"),
+            )],
             above_ctx: 0,
             below_ctx: 0,
         }],
     };

@@ -236,25 +198,14 @@
 
 #[test]
 fn test_semantic_slide_addition_to_function_header() {
     let h = hunk(vec![
-        Row::Add(AddLine::new(LineNum::new(21).unwrap(), "    }")),
-        Row::Add(AddLine::new(LineNum::new(22).unwrap(), "")),
-        Row::Add(AddLine::new(
-            LineNum::new(23).unwrap(),
-            "    pub fn new_func() {",
-        )),
-        Row::Add(AddLine::new(LineNum::new(24).unwrap(), "        step();")),
-        Row::Ctx(CtxLine::new(
-            LineNum::new(18).unwrap(),
-            LineNum::new(25).unwrap(),
-            "    }",
-        )),
-        Row::Ctx(CtxLine::new(
-            LineNum::new(19).unwrap(),
-            LineNum::new(26).unwrap(),
-            "",
-        )),
+        Row::Add(AddLine::new(21, "    }")),
+        Row::Add(AddLine::new(22, "")),
+        Row::Add(AddLine::new(23, "    pub fn new_func() {")),
+        Row::Add(AddLine::new(24, "        step();")),
+        Row::Ctx(CtxLine::new(18, 25, "    }")),
+        Row::Ctx(CtxLine::new(19, 26, "")),
     ]);
 
     let profile = lang_profile("rs");
     let shifted = pass_shift_hunk(&h, profile);

@@ -305,12 +256,12 @@
                 old_count: 1,
                 new_start: 10,
                 new_count: 1,
                 section: String::new(),
-                rows: vec![Row::Mod {
-                    old_line: DelLine::new(LineNum::new(10).unwrap(), "line 10"),
-                    new_line: AddLine::new(LineNum::new(10).unwrap(), "line 10 mod"),
-                }],
+                rows: vec![Row::mod_row(
+                    DelLine::new(10, "line 10"),
+                    AddLine::new(10, "line 10 mod"),
+                )],
                 above_ctx: 0,
                 below_ctx: 0,
             },
             Hunk {

@@ -318,12 +269,12 @@
                 old_count: 1,
                 new_start: 20,
                 new_count: 1,
                 section: String::new(),
-                rows: vec![Row::Mod {
-                    old_line: DelLine::new(LineNum::new(20).unwrap(), "line 20"),
-                    new_line: AddLine::new(LineNum::new(20).unwrap(), "line 20 mod"),
-                }],
+                rows: vec![Row::mod_row(
+                    DelLine::new(20, "line 20"),
+                    AddLine::new(20, "line 20 mod"),
+                )],
                 above_ctx: 0,
                 below_ctx: 0,
             },
         ],

@@ -349,36 +300,17 @@
 #[test]
 fn test_semantic_slide_json_object_closing_delimiter() {
     let h = hunk(vec![
         Row::Del(DelLine::new(
-            LineNum::new(2028).unwrap(),
+            2028,
             "                  \"text\": \"        \"",
         )),
-        Row::Add(AddLine::new(
-            LineNum::new(2029).unwrap(),
-            "                  \"text\": \"    \"",
-        )),
-        Row::Add(AddLine::new(
-            LineNum::new(2030).unwrap(),
-            "                },",
-        )),
-        Row::Add(AddLine::new(
-            LineNum::new(2031).unwrap(),
-            "                {",
-        )),
-        Row::Add(AddLine::new(
-            LineNum::new(2032).unwrap(),
-            "                  \"kind\": \"del\",",
-        )),
-        Row::Add(AddLine::new(
-            LineNum::new(2033).unwrap(),
-            "                  \"text\": \")\"",
-        )),
-        Row::Ctx(CtxLine::new(
-            LineNum::new(2029).unwrap(),
-            LineNum::new(2034).unwrap(),
-            "                },",
-        )),
+        Row::Add(AddLine::new(2029, "                  \"text\": \"    \"")),
+        Row::Add(AddLine::new(2030, "                },")),
+        Row::Add(AddLine::new(2031, "                {")),
+        Row::Add(AddLine::new(2032, "                  \"kind\": \"del\",")),
+        Row::Add(AddLine::new(2033, "                  \"text\": \")\"")),
+        Row::Ctx(CtxLine::new(2029, 2034, "                },")),
     ]);
 
     let profile = lang_profile("json");
     let shifted = pass_shift_hunk(&h, profile);

@@ -403,13 +335,13 @@
 #[test]
 fn test_shift_down_recognizes_python_decorator_boundary() {
     let py = lang_profile("py");
     let h = hunk(vec![
-        Row::Del(DelLine::new(LineNum::new(10).unwrap(), "old line")),
-        Row::Add(AddLine::new(LineNum::new(20).unwrap(), "    pass")),
-        Row::Add(AddLine::new(LineNum::new(21).unwrap(), "    )")),
-        Row::Add(AddLine::new(LineNum::new(22).unwrap(), "@dataclass")),
-        Row::Add(AddLine::new(LineNum::new(23).unwrap(), "class Foo:")),
+        Row::Del(DelLine::new(10, "old line")),
+        Row::Add(AddLine::new(20, "    pass")),
+        Row::Add(AddLine::new(21, "    )")),
+        Row::Add(AddLine::new(22, "@dataclass")),
+        Row::Add(AddLine::new(23, "class Foo:")),
     ]);
     let shift_rows = calculate_needed_shift_down(&h, 1, 5, 2, py);
     assert_eq!(
         shift_rows, 1,
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/visible/tests.rs</b> <code>(1kB −337B: -15 +4)</code></summary>

```diff
@@ -1,6 +1,6 @@
 use super::*;
-use crate::parse::{AddLine, CtxLine, DelLine, LineNum};
+use crate::parse::{AddLine, CtxLine, DelLine};
 
 fn hunk(rows: Vec<Row>, old_start: u32, old_count: u32, new_start: u32, new_count: u32) -> Hunk {
     Hunk {
         old_start,

@@ -18,22 +18,11 @@
 fn test_build_visible_walks_carried_context() {
     // A single hunk whose rows already carry leading + trailing context.
     let h = hunk(
         vec![
-            Row::Ctx(CtxLine::new(
-                LineNum::new(1).unwrap(),
-                LineNum::new(1).unwrap(),
-                "fn foo() {",
-            )),
-            Row::Mod {
-                old_line: DelLine::new(LineNum::new(2).unwrap(), "let x = 1;"),
-                new_line: AddLine::new(LineNum::new(2).unwrap(), "let x = 2;"),
-            },
-            Row::Ctx(CtxLine::new(
-                LineNum::new(3).unwrap(),
-                LineNum::new(3).unwrap(),
-                "}",
-            )),
+            Row::Ctx(CtxLine::new(1, 1, "fn foo() {")),
+            Row::mod_row(DelLine::new(2, "let x = 1;"), AddLine::new(2, "let x = 2;")),
+            Row::Ctx(CtxLine::new(3, 3, "}")),
         ],
         1,
         3,
         1,
```

</details>
