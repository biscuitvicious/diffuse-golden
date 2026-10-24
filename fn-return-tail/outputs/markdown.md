### Diff Summary

**4 files changed**: **-48** deletions, **+376** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `crates/diffuse-core/src/cluster.rs` | `8kB ➞ 9kB` | -0 | +6 |
| `crates/diffuse-core/src/cluster/dp.rs` | `115kB ➞ 117kB` | -0 | +37 |
| `crates/diffuse-core/src/cluster/pairing.rs` | `17kB ➞ 20kB` | -41 | +112 |
| `crates/diffuse-core/src/cluster/tests.rs` | `85kB ➞ 92kB` | -7 | +221 |

<details open>
<summary><b>crates/diffuse-core/src/cluster.rs</b> <code>(8kB ➞ 9kB: -0 +6)</code></summary>

```diff
@@ -5,8 +5,9 @@
 pub mod pairing;
 pub mod render;
 
 use diffuse_syntax::profile::LangProfile;
+use rustc_hash::FxHashSet;
 
 use crate::parse::{Hunk, Row};
 
 /// Classification of syntactic construct for change runs.

@@ -92,8 +93,12 @@
     pub new_rows: Vec<Row>,
     /// Following context lines immediately after this cluster (for brace/syntax
     /// anchor proximity).
     pub following_ctx: Vec<&'a str>,
+    /// Old line numbers with surplus verbatim survival elsewhere: pairing
+    /// one as `Mod` pays `Weights::survives_elsewhere_penalty` instead of
+    /// being vetoed. Filled by `dp_pairing`; empty by default.
+    pub del_survival: FxHashSet<u32>,
     pub section: SyntaxSectionKind,
 }
 
 impl<'a> ChangeCluster<'a> {

@@ -253,8 +258,9 @@
                 preceding_ctx,
                 old_rows,
                 new_rows,
                 following_ctx,
+                del_survival: FxHashSet::default(),
                 section: first_kind,
             }));
         }
     }
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/cluster/dp.rs</b> <code>(115kB ➞ 117kB: -0 +37)</code></summary>

```diff
@@ -226,8 +226,18 @@
     /// mods; higher absorbs content-anchored mods into `Expand` blocks and
     /// breaks true inline edits for keyword-coincidence rival pairings
     /// (review-notes `{r}` → `{repo_name}`). Keep unless the grid is rerun.
     pub boundary_proximity_bonus: f64,
+    /// Penalty for pairing a del whose text survives elsewhere with
+    /// multiplicity intact (a twin copy remains, so the del instance is
+    /// redundant rather than transformed): the successor to the old
+    /// `guarded_dels` veto. A veto blocked genuine high-similarity
+    /// modifications along with the garbage; a penalty lets content decide.
+    /// Sized at 150.0: below the ~200-point margin of a genuine
+    /// high-similarity modification (which must keep pairing), while any
+    /// positive value keeps already content-negative garbage pairs
+    /// unpaired. Golden review gates any change.
+    pub survives_elsewhere_penalty: f64,
     /// Bonus for statement head keyword agreement when similarity is
     /// sufficient.
     pub head_agree_bonus: f64,
     /// Bonus for matching compound block closing delimiters (e.g. `};` or `}`).

@@ -263,8 +273,9 @@
             row_cost: 5.0,
             sprawl_penalty: 2.0,
             slot_continuity_bonus: 250.0,
             boundary_proximity_bonus: 500.0,
+            survives_elsewhere_penalty: 150.0,
             head_agree_bonus: 80.0,
             close_agree_bonus: 250.0,
             indent_penalty_factor: 5.0,
             min_containment_len: DEFAULT_MIN_CONTAINMENT_LEN,

@@ -1456,8 +1467,11 @@
     pub property_key: Option<u32>,
     pub close_tail: CloseDelimiter,
     pub exact_close: CloseDelimiter,
     pub is_terminal_return: bool,
+    /// Verbatim twin survives elsewhere with multiplicity intact: pairing
+    /// this del as `Mod` pays `Weights::survives_elsewhere_penalty`.
+    pub survives_in_new: bool,
 }
 
 /// Scratch arena for DP cluster solving to reuse memory across clusters.
 #[derive(Default)]

@@ -1766,8 +1780,9 @@
                 preceding_ctx,
                 old_rows: cluster.old_rows[curr_i..ai].to_vec(),
                 new_rows: cluster.new_rows[curr_j..aj].to_vec(),
                 following_ctx,
+                del_survival: cluster.del_survival.clone(),
                 section: cluster.section,
             };
             let sub_sol = solve_cluster_with_arena(&sub_cluster, profile, w, arena);
             total_rows.extend(sub_sol.rows);

@@ -1810,8 +1825,9 @@
                 preceding_ctx,
                 old_rows: vec![cluster.old_rows[ai].clone()],
                 new_rows: vec![cluster.new_rows[aj].clone()],
                 following_ctx,
+                del_survival: cluster.del_survival.clone(),
                 section: cluster.section,
             };
             let sub_sol = solve_cluster_with_arena(&sub_cluster, profile, w, arena);
             total_rows.extend(sub_sol.rows);

@@ -1834,8 +1850,9 @@
             preceding_ctx,
             old_rows: cluster.old_rows[curr_i..m].to_vec(),
             new_rows: cluster.new_rows[curr_j..n].to_vec(),
             following_ctx,
+            del_survival: cluster.del_survival.clone(),
             section: cluster.section,
         };
         let sub_sol = solve_cluster_with_arena(&sub_cluster, profile, w, arena);
         total_rows.extend(sub_sol.rows);

@@ -2084,8 +2101,11 @@
             property_key,
             close_tail,
             exact_close,
             is_terminal_return,
+            survives_in_new: r
+                .old_line()
+                .is_some_and(|n| cluster.del_survival.contains(&n)),
         });
     }
 
     for (j, r) in cluster.new_rows.iter().enumerate() {

@@ -2152,8 +2172,9 @@
             property_key,
             close_tail,
             exact_close,
             is_terminal_return,
+            survives_in_new: false,
         });
     }
 
     // Full matrix solve with the given corridor bounds, reporting whether

@@ -2522,8 +2543,13 @@
                         let max_possible_mod_s = base + w.matched_char_reward * max_matched as f64
                             - w.sprawl_penalty * (total - max_matched) as f64
                             - w.row_cost
                             - indent_penalty
+                            - if om.survives_in_new {
+                                w.survives_elsewhere_penalty
+                            } else {
+                                0.0
+                            }
                             + max_syn_bonus
                             + max_close
                             + max_open;
                         let next_diag_score = target_diag.score;

@@ -2691,12 +2717,23 @@
                         } else {
                             0.0
                         };
 
+                        // Verbatim twins surviving elsewhere pay the survival
+                        // penalty instead of being vetoed: clear content
+                        // wins still form, slot-coincidence pairings fall
+                        // back to `Del` + `Add`.
+                        let survives_penalty = if om.survives_in_new {
+                            w.survives_elsewhere_penalty
+                        } else {
+                            0.0
+                        };
+
                         let s = base + w.matched_char_reward * matched as f64
                             - penalty
                             - w.row_cost
                             - indent_penalty
+                            - survives_penalty
                             + syntax
                             + (effective_close_bonus + open_bonus) * proximity_gate;
                         if let Some(target) = grid.get_mut(i + 1, j + 1)
                             && s > target.score
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/cluster/pairing.rs</b> <code>(17kB ➞ 20kB: -41 +112)</code></summary>

```diff
@@ -90,28 +90,100 @@
     cache.insert((old_side, line), computed);
     computed
 }
 
-/// The dels the legacy `pass_pairing` refuses to pair (its top-of-loop
-/// guards), computed identically — the DP's pairs over these dels are
-/// dropped so both engines leave the same rows standalone.
-pub(crate) fn guarded_dels<'a>(
+/// Per-del pairing guards for one hunk: hard vetoes plus soft survival
+/// signals. Relocated lines (`is_moved`) stay hard-guarded — moves.rs owns
+/// relocations. Verbatim twins surviving elsewhere are *not* vetoed: they
+/// are reported as soft signals carrying multiplicity accounting, and the
+/// DP penalizes (rather than forbids) pairing them, so high-similarity
+/// modifications still form while slot-coincidence pairings fall back to
+/// `Del` + `Add`.
+#[derive(Default)]
+pub(crate) struct DelGuards {
+    /// Global row indices that must never pair.
+    pub hard: FxHashSet<usize>,
+    /// Old line numbers with surplus verbatim survival elsewhere
+    /// (`count_new >= count_old` in the resolved scope): pairing one as
+    /// `Mod` pays `Weights::survives_elsewhere_penalty`.
+    pub soft: FxHashSet<u32>,
+}
+
+/// True when `trim` survives with multiplicity intact in the resolved
+/// scope: the new count covers a non-zero old count, so this del instance
+/// is redundant (a surviving twin) rather than transformed. A modified
+/// instance always drops the new count below the old one and is exempt.
+/// The non-zero old count also keeps synthetic contents (which may omit
+/// the del text entirely) from ever penalizing. Scope mirrors the old
+/// veto: the enclosing function when both bodies resolve, otherwise the
+/// whole file; unavailable content never penalizes.
+fn surplus_survival<'a>(
+    trim: &str,
+    del_fn: Option<&str>,
+    old_content: Option<&'a [&'a str]>,
+    new_content: Option<&'a [&'a str]>,
+    profile: Option<&LangProfile>,
+    old_counts: &mut Option<FxHashMap<&'a str, usize>>,
+    new_counts: &mut Option<FxHashMap<&'a str, usize>>,
+) -> bool {
+    // Count occurrences of one trimmed line.
+    fn count_in(lines: &[&str], trim: &str) -> usize {
+        lines.iter().filter(|l| l.trim() == trim).count()
+    }
+    if let Some(dfn) = del_fn
+        && let (Some(old_body), Some(new_body)) = (
+            crate::scope::fn_body_lines(old_content, dfn, profile),
+            crate::scope::fn_body_lines(new_content, dfn, profile),
+        )
+    {
+        // Surplus needs a non-zero baseline: a twin can only remain
+        // where one existed.
+        return count_in(new_body, trim) >= count_in(old_body, trim).max(1);
+    }
+    match (old_content, new_content) {
+        (Some(old), Some(new)) => {
+            let old_map = old_counts.get_or_insert_with(|| {
+                let mut m = FxHashMap::default();
+                for l in old.iter() {
+                    let s: &'a str = l;
+                    *m.entry(s.trim()).or_insert(0) += 1;
+                }
+                m
+            });
+            let new_map = new_counts.get_or_insert_with(|| {
+                let mut m = FxHashMap::default();
+                for l in new.iter() {
+                    let s: &'a str = l;
+                    *m.entry(s.trim()).or_insert(0) += 1;
+                }
+                m
+            });
+            new_map.get(trim).copied().unwrap_or(0)
+                >= old_map.get(trim).copied().unwrap_or(0).max(1)
+        }
+        _ => false,
+    }
+}
+
+pub(crate) fn classify_dels<'a>(
     h: &Hunk,
     old_content: Option<&'a [&'a str]>,
     new_content: Option<&'a [&'a str]>,
     profile: Option<&LangProfile>,
     fn_cache: &mut FnScopeCache<'a>,
-) -> FxHashSet<usize> {
+) -> DelGuards {
     if !h
         .rows
         .iter()
         .any(|r| matches!(r, Row::Del(_) | Row::MovSrc(_)))
     {
-        return FxHashSet::default();
+        return DelGuards::default();
     }
 
-    let mut skip = FxHashSet::default();
-    let mut new_trimmed_set: Option<FxHashSet<&str>> = None;
+    let mut hard = FxHashSet::default();
+    let mut soft = FxHashSet::default();
+    let mut new_counts: Option<FxHashMap<&str, usize>> = None;
+    let mut old_counts: Option<FxHashMap<&str, usize>> = None;
     let has_any_moved = h.rows.iter().any(|a| a.is_moved());
 
     let same_hunk_add_trimmed: FxHashSet<&str> = h
         .rows

@@ -172,13 +244,18 @@
         }
     }
 
     for (ri, r) in h.rows.iter().enumerate() {
-        if !matches!(r, Row::Del(_) | Row::MovSrc(_)) {
+        // Del and moved-source rows carry old line numbers by construction;
+        // everything else skips classification entirely.
+        let Some(line_num) = (match r {
+            Row::Del(d) | Row::MovSrc(d) => Some(d.num.get()),
+            _ => None,
+        }) else {
             continue;
-        }
+        };
         if r.is_moved() {
-            skip.insert(ri);
+            hard.insert(ri);
             continue;
         }
         let r_trim = r.text().trim();
         let was_moved = has_any_moved

@@ -187,9 +264,9 @@
                 .old_line()
                 .is_some_and(|num| moved_old_lines.contains(&num))
                 || moved_trimmed.contains(r_trim));
         if was_moved {
-            skip.insert(ri);
+            hard.insert(ri);
             continue;
         }
         let has_same_hunk_add = same_hunk_add_trimmed.contains(r_trim);
         let has_same_hunk_property_add = profile.is_some_and(|p| {

@@ -213,31 +290,22 @@
         if !r_trim.is_empty()
             && !tail_candidate
             && !has_same_hunk_add
             && !has_same_hunk_property_add
+            && surplus_survival(
+                r_trim,
+                del_fn,
+                old_content,
+                new_content,
+                profile,
+                &mut old_counts,
+                &mut new_counts,
+            )
         {
-            let in_new = if let Some(dfn) = del_fn {
-                // If function scope is known, check whether the line survives
-                // within the SAME function in the new file,
-                // rather than an unrelated scope.
-                if let Some(body) = crate::scope::fn_body_lines(new_content, dfn, profile) {
-                    body.iter().any(|l| l.trim() == r_trim)
-                } else {
-                    false
-                }
-            } else if let Some(nc) = new_content {
-                let set =
-                    new_trimmed_set.get_or_insert_with(|| nc.iter().map(|l| l.trim()).collect());
-                set.contains(r_trim)
-            } else {
-                false
-            };
-            if in_new {
-                skip.insert(ri);
+            soft.insert(line_num);
-            }
+        }
-        }
+    }
-    }
-    skip
+    DelGuards { hard, soft }
 }
 
 fn is_fragment_pair_rejected<'a>(
     gd: usize,

@@ -266,9 +334,9 @@
 /// DP pairing: partition the hunk's change runs into clusters, solve each
 /// with the DP, and convert the transitions into the legacy `pair_of` map
 /// (global add row index -> global del row index). 1-to-1 `Mod`/`Mov`
 /// transitions pair directly; block transitions contribute their anchor
-/// pair; guarded dels never pair.
+/// pair; hard-guarded (relocated) dels never pair.
 pub static T_DP: [AtomicU64; 6] = [const { AtomicU64::new(0) }; 6];
 
 pub fn dp_pairing(
     h: &Hunk,

@@ -284,9 +352,9 @@
         atomic::Ordering::Relaxed,
     );
 
     let mut fn_cache: FnScopeCache = FxHashMap::default();
-    let guards = guarded_dels(h, old_content, new_content, profile, &mut fn_cache);
+    let guards = classify_dels(h, old_content, new_content, profile, &mut fn_cache);
     let t2 = Instant::now();
     T_DP[1].fetch_add(
         t2.duration_since(t1).as_micros() as u64,
         atomic::Ordering::Relaxed,

@@ -332,9 +400,12 @@
     // capacity instead of regrowing from zero per hunk.
     super::dp::with_tls_arena(|arena| {
         for seg in segments {
             let cluster = match seg {
-                HunkSegment::Cluster(c) => c,
+                HunkSegment::Cluster(mut c) => {
+                    c.del_survival = guards.soft.clone();
+                    c
+                }
                 HunkSegment::Context(_) => continue,
             };
             let t_s0 = Instant::now();
             let sol = super::dp::solve_cluster_with_arena(

@@ -376,9 +447,9 @@
                         ni += 1;
                     }
                     dp::DpOp::Mod { .. } | dp::DpOp::Mov => {
                         if let (Some(gd), Some(ga)) = (global_del(oi), global_add(ni))
-                            && !guards.contains(&gd)
+                            && !guards.hard.contains(&gd)
                             && !h.rows[gd].is_moved()
                             && !h.rows[ga].is_moved()
                             && !pair_of.contains_key(&ga)
                             && !is_fragment_pair_rejected(

@@ -397,9 +468,9 @@
                         ni += 1;
                     }
                     dp::DpOp::Expand { anchor, k, .. } => {
                         if let (Some(gd), Some(ga)) = (global_del(oi), global_add(ni + anchor))
-                            && !guards.contains(&gd)
+                            && !guards.hard.contains(&gd)
                             && !h.rows[gd].is_moved()
                             && !h.rows[ga].is_moved()
                             && !pair_of.contains_key(&ga)
                             && !is_fragment_pair_rejected(

@@ -435,9 +506,9 @@
                         ni += k;
                     }
                     dp::DpOp::Collapse { anchor, k, .. } => {
                         if let (Some(gd), Some(ga)) = (global_del(oi + anchor), global_add(ni))
-                            && !guards.contains(&gd)
+                            && !guards.hard.contains(&gd)
                             && !h.rows[gd].is_moved()
                             && !h.rows[ga].is_moved()
                             && !pair_of.contains_key(&ga)
                             && !is_fragment_pair_rejected(

@@ -454,9 +525,9 @@
                             let mut block_dels = Vec::with_capacity(*k);
                             let mut all_valid = true;
                             for offset in 0..*k {
                                 if let Some(d) = global_del(oi + offset) {
-                                    if guards.contains(&d) || h.rows[d].is_moved() {
+                                    if guards.hard.contains(&d) || h.rows[d].is_moved() {
                                         all_valid = false;
                                         break;
                                     }
                                     block_dels.push(d);
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/cluster/tests.rs</b> <code>(85kB ➞ 92kB: -7 +221)</code></summary>

```diff
@@ -139,8 +139,9 @@
         preceding_ctx: Vec::new(),
         old_rows: old,
         new_rows: new,
         following_ctx: Vec::new(),
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     }
 }
 

@@ -600,8 +601,9 @@
         preceding_ctx: Vec::new(),
         old_rows,
         new_rows,
         following_ctx: Vec::new(),
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
     let rs = lang_profile("rs");
     let sol = dp::solve_cluster(&cluster, rs);

@@ -693,8 +695,9 @@
         preceding_ctx: vec!["        if !fingerprint.is_valid() {"],
         old_rows,
         new_rows,
         following_ctx: vec!["    }"],
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
     let rs = lang_profile("rs");
     let sol = dp::solve_cluster(&cluster, rs);

@@ -737,8 +740,9 @@
         preceding_ctx: vec!["//! Header"],
         old_rows,
         new_rows,
         following_ctx: vec!["//!"],
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::DocComment,
     };
     let sol = dp::solve_cluster(&cluster, rs);
     assert_eq!(sol.rows.len(), 3);

@@ -817,8 +821,9 @@
         preceding_ctx: vec!["fn test() {"],
         old_rows,
         new_rows,
         following_ctx: vec!["}"],
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
 
     // Default weights (min_containment_len = 8) pairs as Mod

@@ -910,8 +915,9 @@
         preceding_ctx: vec!["    }"],
         old_rows,
         new_rows,
         following_ctx: vec!["    let mut unmark_positions: Vec<RowPos> = Vec::new();"],
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::LineComment,
     };
     let sol = dp::solve_cluster(&cluster, rs);
     assert!(

@@ -950,8 +956,9 @@
         preceding_ctx: vec!["fn transform() {"],
         old_rows: old_rows_expand,
         new_rows: new_rows_expand,
         following_ctx: vec!["}"],
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
     let sol_expand = dp::solve_cluster(&cluster_expand, rs);
     assert!(

@@ -981,8 +988,9 @@
         preceding_ctx: vec!["fn transform() {"],
         old_rows: old_rows_collapse,
         new_rows: new_rows_collapse,
         following_ctx: vec!["}"],
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
     let sol_collapse = dp::solve_cluster(&cluster_collapse, rs);
     assert!(

@@ -1016,8 +1024,9 @@
         preceding_ctx: vec!["fn transform() {"],
         old_rows,
         new_rows,
         following_ctx: vec!["}"],
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
     let sol = dp::solve_cluster(&cluster, rs);
     assert!(

@@ -1055,8 +1064,9 @@
         preceding_ctx: vec!["fn setup() {"],
         old_rows,
         new_rows,
         following_ctx: vec!["}"],
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
     let sol = dp::solve_cluster(&cluster, rs);
     // 2 out of 3 lines match content (coverage 66.7% >= min_block_line_coverage

@@ -1097,8 +1107,9 @@
         preceding_ctx: vec!["fn setup() {"],
         old_rows,
         new_rows,
         following_ctx: vec!["}"],
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
     let sol = dp::solve_cluster(&cluster, rs);
     assert!(

@@ -1127,8 +1138,9 @@
         preceding_ctx: vec!["fn process() {"],
         old_rows,
         new_rows,
         following_ctx: vec!["}"],
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
     let sol = dp::solve_cluster(&cluster, rs);
     assert!(

@@ -1157,8 +1169,9 @@
         preceding_ctx: vec!["fn process() {"],
         old_rows,
         new_rows,
         following_ctx: vec!["}"],
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
     let sol = dp::solve_cluster(&cluster, rs);
     assert!(

@@ -1186,8 +1199,9 @@
         preceding_ctx: vec!["fn process() {"],
         old_rows,
         new_rows,
         following_ctx: vec!["}"],
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
     let sol = dp::solve_cluster(&cluster, rs);
     assert!(

@@ -1215,8 +1229,9 @@
         preceding_ctx: vec!["fn process() {"],
         old_rows,
         new_rows,
         following_ctx: vec!["}"],
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
     let sol = dp::solve_cluster(&cluster, rs);
     assert!(

@@ -1243,8 +1258,9 @@
         preceding_ctx: vec!["fn process() {"],
         old_rows,
         new_rows,
         following_ctx: vec!["}"],
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
     let sol = dp::solve_cluster(&cluster, rs);
     assert!(

@@ -1275,8 +1291,9 @@
         preceding_ctx: vec!["fn process() {"],
         old_rows,
         new_rows,
         following_ctx: vec!["}"],
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
     let sol = dp::solve_cluster(&cluster, rs);
     assert!(

@@ -1430,8 +1447,9 @@
         preceding_ctx: vec![],
         old_rows: h.rows[..4].to_vec(),
         new_rows: h.rows[4..].to_vec(),
         following_ctx: vec![],
+        del_survival: rustc_hash::FxHashSet::default(),
         section: crate::cluster::SyntaxSectionKind::Code,
     };
     let mut arena = crate::cluster::dp::DpScratchArena::default();
     let sol = crate::cluster::dp::solve_cluster_with_arena(

@@ -1690,8 +1708,9 @@
         old_rows,
         new_rows,
         preceding_ctx: vec![],
         following_ctx: vec![],
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
 
     // Cap at 100: 20 * 20 = 400 > 100, falls back to wholesale (20 dels + 20

@@ -1767,8 +1786,9 @@
         preceding_ctx: Vec::new(),
         old_rows,
         new_rows,
         following_ctx: Vec::new(),
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
 
     let sol = dp::solve_cluster_with(&cluster, None, &dp::Weights::default());

@@ -1829,8 +1849,9 @@
         preceding_ctx: Vec::new(),
         old_rows,
         new_rows,
         following_ctx: Vec::new(),
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
 
     let sol = dp::solve_cluster_with(&cluster, None, &dp::Weights::default());

@@ -1902,8 +1923,9 @@
         preceding_ctx: Vec::new(),
         old_rows,
         new_rows,
         following_ctx: Vec::new(),
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
 
     let sol = dp::solve_cluster_with(&cluster, None, &dp::Weights::default());

@@ -2007,8 +2029,9 @@
                 ))
             })
             .collect(),
         following_ctx: Vec::new(),
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
     ScoringFixture {
         cluster,

@@ -2089,8 +2112,9 @@
             LineNum::new(1).unwrap(),
             new_text.to_string(),
         ))],
         following_ctx: Vec::new(),
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
 
     let needed = mod_pair_needs_scoring(

@@ -2219,8 +2243,9 @@
         preceding_ctx: Vec::new(),
         old_rows,
         new_rows,
         following_ctx: Vec::new(),
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
 
     let mut arena = dp::DpScratchArena::default();

@@ -2258,8 +2283,9 @@
                 ))
             })
             .collect(),
         following_ctx: Vec::new(),
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
     assert!(
         dp::solve_cluster_with_anchors(&all_diff_cluster, rs, &Weights::default(), &mut arena)

@@ -2309,8 +2335,9 @@
         preceding_ctx: Vec::new(),
         old_rows,
         new_rows,
         following_ctx: Vec::new(),
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
 
     let mut arena = dp::DpScratchArena::default();

@@ -2402,13 +2429,14 @@
         above_ctx: 0,
         below_ctx: 0,
     };
     let mut fn_cache = rustc_hash::FxHashMap::default();
-    let guarded = super::pairing::guarded_dels(&h, None, None, rs, &mut fn_cache);
+    let guards = super::pairing::classify_dels(&h, None, None, rs, &mut fn_cache);
     // Since neither del survives in new_content and neither is identical,
-    // guarded should not skip them
-    assert!(!guarded.contains(&0));
-    assert!(!guarded.contains(&1));
+    // classification must guard nothing neither hard nor soft
+    assert!(!guards.hard.contains(&0));
+    assert!(!guards.hard.contains(&1));
+    assert!(guards.soft.is_empty());
 }
 
 #[test]
 fn test_mod_pair_precomputed_invariants_and_prefix_containment() {

@@ -2454,8 +2482,9 @@
             )),
             Row::Add(AddLine::new(LineNum::new(2).unwrap(), new_text.to_string())),
         ],
         following_ctx: Vec::new(),
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::LineComment,
     };
 
     // (0, 1) has offset_diff = 1 > 0 and comment = true, so min_ratio is 0.65.

@@ -2555,8 +2584,9 @@
         preceding_ctx: vec!["    assert_eq!(", "        pfx_line.to_string(),"],
         old_rows,
         new_rows,
         following_ctx: vec!["    );"],
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
     let sol = dp::solve_cluster(&cluster, rs);
     assert_eq!(signature(&sol), ["mod", "add"]);

@@ -2573,10 +2603,12 @@
 }
 
 /// The terminal-return/common-indent tail path still needs token evidence:
 /// zero word overlap at close_dist 1 must not pair, even with the bonus.
+/// Dissimilar lines stay unpaired at the solve level even with identical
+/// surroundings: guards this against regressing into a forced pairing.
 #[test]
-fn test_tail_pair_requires_matched_floor() {
+fn test_dissimilar_pair_stays_unpaired() {
     let rs = lang_profile("rs");
     let old_rows = vec![Row::Del(DelLine::new(
         LineNum::new(3).unwrap(),
         "        \" diffuse \u{2212}5 +20 ~3 \u{b7} crates/diffuse-tui/src/\"",

@@ -2589,16 +2621,17 @@
         preceding_ctx: vec![],
         old_rows,
         new_rows,
         following_ctx: vec!["    );"],
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
     let sol = dp::solve_cluster(&cluster, rs);
     assert_eq!(signature(&sol), ["del", "add"]);
 }
 
-/// Short closers still pair on content alone: the cap must not break the
-/// rule's namesake case.
+/// Short closers still pair on content alone: the δ sizing must not break
+/// the rule's namesake case.
 #[test]
 fn test_short_closer_pairs_without_tail_bonus() {
     let rs = lang_profile("rs");
     let old_rows = vec![Row::Del(DelLine::new(LineNum::new(10).unwrap(), "    }"))];

@@ -2607,8 +2640,9 @@
         preceding_ctx: vec!["    foo();"],
         old_rows,
         new_rows,
         following_ctx: vec!["    bar();"],
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
     let sol = dp::solve_cluster(&cluster, rs);
     assert_eq!(signature(&sol), ["mod"]);

@@ -2636,8 +2670,9 @@
         preceding_ctx: vec!["    fn f() {"],
         old_rows,
         new_rows,
         following_ctx: vec![],
+        del_survival: rustc_hash::FxHashSet::default(),
         section: SyntaxSectionKind::Code,
     };
     let sol = dp::solve_cluster(&cluster, rs);
     assert_eq!(signature(&sol), ["add", "mod"]);

@@ -2651,4 +2686,183 @@
         }
         other => panic!("expected [add, mod], got: {other:?}"),
     }
 }
+
+/// Surplus survival must not veto a high-similarity modification: the del
+/// text has a verbatim twin elsewhere in the new file, but the nearby add
+/// is its obvious 95%-overlap counterpart. Must pair as Mod.
+#[test]
+fn test_surviving_duplicate_high_similarity_pairs_as_mod() {
+    let rows = vec![
+        Row::Del(DelLine::new(
+            LineNum::new(10).unwrap(),
+            "        let x = 1;",
+        )),
+        Row::Add(AddLine::new(
+            LineNum::new(10).unwrap(),
+            "        let x = 2;",
+        )),
+    ];
+    let h = Hunk {
+        old_start: 10,
+        old_count: 1,
+        new_start: 10,
+        new_count: 1,
+        section: String::new(),
+        rows,
+        above_ctx: 0,
+        below_ctx: 0,
+    };
+    let old = ["fn f() {", "        let x = 1;", "}"];
+    let new = [
+        "fn f() {",
+        "        let x = 2;",
+        "}",
+        "fn g() {",
+        "        let x = 1;",
+        "}",
+    ];
+    let res = super::pairing::dp_pairing(&h, Some(&old[..]), Some(&new[..]), None);
+    assert_eq!(
+        res.pair_of.get(&1),
+        Some(&0),
+        "surviving twin elsewhere must not veto the modification pair"
+    );
+}
+
+/// Surplus survival with no content behind the rival: stays unpaired even
+/// once the veto becomes a penalty.
+#[test]
+fn test_surviving_duplicate_dissimilar_stays_unpaired() {
+    let rows = vec![
+        Row::Del(DelLine::new(
+            LineNum::new(10).unwrap(),
+            "        \" diffuse \u{2212}5 +20 ~3 \u{b7} crates/diffuse-tui/src/\"",
+        )),
+        Row::Add(AddLine::new(
+            LineNum::new(10).unwrap(),
+            "        \"header must omit the directory prefix\"",
+        )),
+    ];
+    let h = Hunk {
+        old_start: 10,
+        old_count: 1,
+        new_start: 10,
+        new_count: 1,
+        section: String::new(),
+        rows,
+        above_ctx: 0,
+        below_ctx: 0,
+    };
+    let old = [
+        "fn f() {",
+        "        \" diffuse \u{2212}5 +20 ~3 \u{b7} crates/diffuse-tui/src/\"",
+        "    );",
+    ];
+    let new = [
+        "fn f() {",
+        "        \"header must omit the directory prefix\"",
+        "    );",
+        "fn g() {",
+        "        \" diffuse \u{2212}5 +20 ~3 \u{b7} crates/diffuse-tui/src/\"",
+        "}",
+    ];
+    let res = super::pairing::dp_pairing(&h, Some(&old[..]), Some(&new[..]), None);
+    assert!(
+        res.pair_of.is_empty(),
+        "dissimilar rival must stay unpaired, got: {:?}",
+        res.pair_of
+    );
+}
+
+/// Same-function twin: fn-scoped survival still pairs high-similarity mods.
+#[test]
+fn test_same_function_twin_pairs_as_mod() {
+    let rs = lang_profile("rs");
+    let rows = vec![
+        Row::Del(DelLine::new(LineNum::new(2).unwrap(), "        let x = 1;")),
+        Row::Add(AddLine::new(LineNum::new(2).unwrap(), "        let x = 2;")),
+    ];
+    let h = Hunk {
+        old_start: 1,
+        old_count: 3,
+        new_start: 1,
+        new_count: 4,
+        section: String::new(),
+        rows,
+        above_ctx: 0,
+        below_ctx: 0,
+    };
+    let old = ["fn f() {", "        let x = 1;", "}"];
+    let new = ["fn f() {", "        let x = 2;", "        let x = 1;", "}"];
+    let res = super::pairing::dp_pairing(&h, Some(&old[..]), Some(&new[..]), rs);
+    assert_eq!(
+        res.pair_of.get(&1),
+        Some(&0),
+        "same-function twin must not veto the modification pair"
+    );
+}
+
+/// Twin in a different function: scope-narrowed survival never penalizes.
+#[test]
+fn test_different_function_twin_pairs_as_mod() {
+    let rs = lang_profile("rs");
+    let rows = vec![
+        Row::Del(DelLine::new(LineNum::new(2).unwrap(), "        let x = 1;")),
+        Row::Add(AddLine::new(LineNum::new(2).unwrap(), "        let x = 2;")),
+    ];
+    let h = Hunk {
+        old_start: 1,
+        old_count: 3,
+        new_start: 1,
+        new_count: 3,
+        section: String::new(),
+        rows,
+        above_ctx: 0,
+        below_ctx: 0,
+    };
+    let old = ["fn f() {", "        let x = 1;", "}"];
+    let new = [
+        "fn f() {",
+        "        let x = 2;",
+        "}",
+        "fn g() {",
+        "        let x = 1;",
+        "}",
+    ];
+    let res = super::pairing::dp_pairing(&h, Some(&old[..]), Some(&new[..]), rs);
+    assert_eq!(
+        res.pair_of.get(&1),
+        Some(&0),
+        "different-function twin is out of scope and must not affect pairing"
+    );
+}
+
+/// Deleted function: the del's fn resolves on the old side but has no new
+/// body, so survival falls back to whole-file counts rather than skipping.
+#[test]
+fn test_deleted_function_falls_back_to_file_counts() {
+    let rs = lang_profile("rs");
+    let rows = vec![
+        Row::Del(DelLine::new(LineNum::new(2).unwrap(), "        let x = 1;")),
+        Row::Add(AddLine::new(LineNum::new(2).unwrap(), "        let x = 2;")),
+    ];
+    let h = Hunk {
+        old_start: 1,
+        old_count: 3,
+        new_start: 1,
+        new_count: 3,
+        section: String::new(),
+        rows,
+        above_ctx: 0,
+        below_ctx: 0,
+    };
+    let old = ["fn f() {", "        let x = 1;", "}"];
+    let new = ["fn g() {", "        let x = 2;", "}"];
+    let res = super::pairing::dp_pairing(&h, Some(&old[..]), Some(&new[..]), rs);
+    assert_eq!(
+        res.pair_of.get(&1),
+        Some(&0),
+        "unresolvable new scope must fall back to file counts, not skip"
+    );
+}
```

</details>
