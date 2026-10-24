### Diff Summary

**9 files changed**: **-113** deletions, **+304** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `tests/golden` | `59B` | -1 | +1 |
| `crates/diffuse-algo/src/dyck.rs` | `25kB ➞ 27kB` | -51 | +115 |
| `crates/diffuse-algo/src/lib.rs` | `8kB` | -2 | +2 |
| `crates/diffuse-core/src/collapse.rs` | `110kB` | -12 | +15 |
| `crates/diffuse-core/src/lcs.rs` | `50kB ➞ 51kB` | -0 | +28 |
| `crates/diffuse-core/src/tape.rs` | `31kB ➞ 32kB` | -1 | +16 |
| `crates/diffuse-core/src/token.rs` | `25kB` | -32 | +46 |
| `crates/diffuse-core/src/collapse/tests.rs` | `96kB ➞ 95kB` | -14 | +2 |
| `crates/diffuse-core/src/tape/tests.rs` | `22kB ➞ 24kB` | -0 | +79 |

<details open>
<summary><b>tests/golden</b> <code>(59B: -1 +1)</code></summary>

```diff
@@ -1,1 +1,1 @@
-Subproject commit cbdd570e91d7813bc58ca22745461732b1e568ce
+Subproject commit 3a4fdeb0901bea61ae96407f374bb88c47840993
```

</details>

<details open>
<summary><b>crates/diffuse-algo/src/dyck.rs</b> <code>(25kB ➞ 27kB: -51 +115)</code></summary>

```diff
@@ -295,50 +295,102 @@
 
     (start, best_end)
 }
 
+/// Computes enclosing container IDs for each item in `items`, continuing
+/// from the delimiter state established by `prev_items`. Writes into `out`.
+///
+/// Returns 0 for items outside any container, or the delimiter ID of the active
+/// enclosing container (e.g. 1 for `()`, 2 for `[]`, 3 for `{}`).
+pub fn track_enclosing_containers_into<T, C>(
+    prev_items: &[T],
+    items: &[T],
+    classifier: &C,
+    out: &mut [u8],
+) where
+    C: DelimiterClassifier<T>,
+{
+    debug_assert_eq!(items.len(), out.len());
+    let mut stack: SmallStack<(u8, bool), 32> = SmallStack::new();
+
+    for item in prev_items {
+        let cat = classifier.classify(item);
+        if let Some(&(top_id, true)) = stack.last() {
+            if let Some(DelimiterCategory::Symmetric(id)) = cat
+                && id == top_id
+            {
+                stack.pop();
+            }
+            continue;
+        }
+
+        match cat {
+            Some(DelimiterCategory::Open(id)) => {
+                stack.push((id, false));
+            }
+            Some(DelimiterCategory::Close(id)) => {
+                if stack.last() == Some(&(id, false)) {
+                    stack.pop();
+                }
+            }
+            Some(DelimiterCategory::Symmetric(id)) => {
+                stack.push((id, true));
+            }
+            _ => {}
+        }
+    }
+
+    for (item, slot) in items.iter().zip(out.iter_mut()) {
+        let cat = classifier.classify(item);
+        if let Some(&(top_id, true)) = stack.last() {
+            if let Some(DelimiterCategory::Symmetric(id)) = cat
+                && id == top_id
+            {
+                stack.pop();
+                *slot = id;
+            } else {
+                *slot = top_id;
+            }
+            continue;
+        }
+
+        match cat {
+            Some(DelimiterCategory::Open(id)) => {
+                stack.push((id, false));
+                *slot = id;
+            }
+            Some(DelimiterCategory::Close(id)) => {
+                if stack.last() == Some(&(id, false)) {
+                    stack.pop();
+                    *slot = id;
+                } else {
+                    *slot = stack.last().map(|&(id, _)| id).unwrap_or(0);
+                }
+            }
+            Some(DelimiterCategory::Symmetric(id)) => {
+                stack.push((id, true));
+                *slot = id;
+            }
+            _ => {
+                *slot = stack.last().map(|&(id, _)| id).unwrap_or(0);
+            }
+        }
+    }
+}
+
 /// Computes the active enclosing container ID for each item in a sequence.
 ///
 /// Returns `None` for items at depth 0, or `Some(id)` representing the top
 /// of the delimiter stack.
 pub fn track_enclosing_containers<T, C>(items: &[T], classifier: &C) -> Vec<Option<u8>>
 where
     C: DelimiterClassifier<T>,
 {
-    let mut result = Vec::with_capacity(items.len());
-    let mut stack: SmallStack<u8, 32> = SmallStack::new();
-
-    for item in items {
-        let cat = classifier.classify(item);
-        match cat {
-            Some(DelimiterCategory::Open(id)) => {
-                stack.push(id);
-                result.push(stack.last().copied());
-            }
-            Some(DelimiterCategory::Close(id)) => {
-                if stack.last() == Some(&id) {
-                    let top = stack.pop();
-                    result.push(top);
-                } else {
-                    result.push(stack.last().copied());
-                }
-            }
-            Some(DelimiterCategory::Symmetric(id)) => {
-                if stack.last() == Some(&id) {
-                    let top = stack.pop();
-                    result.push(top);
-                } else {
-                    stack.push(id);
-                    result.push(stack.last().copied());
-                }
-            }
-            _ => {
-                result.push(stack.last().copied());
-            }
-        }
-    }
-
-    result
+    let mut out = vec![0u8; items.len()];
+    track_enclosing_containers_into(&[], items, classifier, &mut out);
+    out.into_iter()
+        .map(|id| if id == 0 { None } else { Some(id) })
+        .collect()
 }
 
 /// Computes delimiter nesting depths for each item in `items`, continuing
 /// from the delimiter state established by `prev_items`. Writes into `out`.

@@ -358,55 +410,67 @@
 ) where
     C: DelimiterClassifier<T>,
 {
     debug_assert_eq!(items.len(), out.len());
-    let mut stack: SmallStack<u8, 32> = SmallStack::new();
+    let mut stack: SmallStack<(u8, bool), 32> = SmallStack::new();
 
     for item in prev_items {
         let cat = classifier.classify(item);
+        if let Some(&(top_id, true)) = stack.last() {
+            if let Some(DelimiterCategory::Symmetric(id)) = cat
+                && id == top_id
+            {
+                stack.pop();
+            }
+            continue;
+        }
+
         match cat {
             Some(DelimiterCategory::Open(id)) => {
-                stack.push(id);
+                stack.push((id, false));
             }
             Some(DelimiterCategory::Close(id)) => {
-                if stack.last() == Some(&id) {
+                if stack.last() == Some(&(id, false)) {
                     stack.pop();
                 }
             }
             Some(DelimiterCategory::Symmetric(id)) => {
-                if stack.last() == Some(&id) {
-                    stack.pop();
-                } else {
-                    stack.push(id);
-                }
+                stack.push((id, true));
             }
             _ => {}
         }
     }
 
     for (item, slot) in items.iter().zip(out.iter_mut()) {
         let cat = classifier.classify(item);
+        if let Some(&(top_id, true)) = stack.last() {
+            if let Some(DelimiterCategory::Symmetric(id)) = cat
+                && id == top_id
+            {
+                stack.pop();
+                *slot = stack.len() as u16;
+            } else {
+                *slot = stack.len() as u16;
+            }
+            continue;
+        }
+
         match cat {
             Some(DelimiterCategory::Open(id)) => {
                 *slot = stack.len() as u16;
-                stack.push(id);
+                stack.push((id, false));
             }
             Some(DelimiterCategory::Close(id)) => {
-                if stack.last() == Some(&id) {
+                if stack.last() == Some(&(id, false)) {
                     stack.pop();
                     *slot = stack.len() as u16;
                 } else {
                     *slot = stack.len() as u16;
                 }
             }
             Some(DelimiterCategory::Symmetric(id)) => {
-                if stack.last() == Some(&id) {
-                    stack.pop();
-                    *slot = stack.len() as u16;
-                } else {
-                    *slot = stack.len() as u16;
-                    stack.push(id);
-                }
+                *slot = stack.len() as u16;
+                stack.push((id, true));
             }
             _ => {
                 *slot = stack.len() as u16;
             }
```

</details>

<details open>
<summary><b>crates/diffuse-algo/src/lib.rs</b> <code>(8kB: -2 +2)</code></summary>

```diff
@@ -47,10 +47,10 @@
 };
 pub use bounded_dp::BoundedDpLcs;
 pub use dyck::{
     AsciiDelimiterClassifier, DelimiterCategory, DelimiterClassifier, DiffuseDyckExt, DyckBalanced,
-    SmallStack, track_enclosing_containers, track_nesting_depths_into,
-    track_nesting_depths_with_prev, trim_balanced_boundaries,
+    SmallStack, track_enclosing_containers, track_enclosing_containers_into,
+    track_nesting_depths_into, track_nesting_depths_with_prev, trim_balanced_boundaries,
 };
 pub use entropy::{DiffuseEntropyExt, EntropyFiltered, FrequencyRanker};
 pub use hirschberg::HirschbergLcs;
 pub use hunt_szymanski::HuntSzymanskiLcs;
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/collapse.rs</b> <code>(110kB: -12 +15)</code></summary>

```diff
@@ -2451,12 +2451,13 @@
                     ctx_intervened = true;
                     break;
                 }
                 if let Some(ol) = prev.old_line()
-                    && ol <= prev_old {
-                        // Found a non-context row at or before prev_old in the same change cluster.
-                        break;
-                    }
+                    && ol <= prev_old
+                {
+                    // Found a non-context row at or before prev_old in the same change cluster.
+                    break;
+                }
             }
             if ctx_intervened {
                 let prev_was_del_in_hunk = h
                     .rows

@@ -2584,16 +2585,18 @@
 
                     for (vj, prev) in res[..vi].iter().enumerate() {
                         if let Some(nl) = prev.new_line()
                             && cluster_adds.contains(&nl)
-                            && matches!(prev, Row::Add(_)) && nl > d_anchor_new {
-                                return Err(format!(
-                                    "Topological del/add inversion: unpaired deletion at visual row {vi} (old line {}, anchor new {d_anchor_new}) appears after pure addition at visual row {vj} (new line {nl}): deletion {:?} after addition {:?}",
-                                    d.num,
-                                    d.text.trim(),
-                                    prev.text().trim()
-                                ));
-                            }
+                            && matches!(prev, Row::Add(_))
+                            && nl > d_anchor_new
+                        {
+                            return Err(format!(
+                                "Topological del/add inversion: unpaired deletion at visual row {vi} (old line {}, anchor new {d_anchor_new}) appears after pure addition at visual row {vj} (new line {nl}): deletion {:?} after addition {:?}",
+                                d.num,
+                                d.text.trim(),
+                                prev.text().trim()
+                            ));
+                        }
                     }
                 }
             }
         }
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/lcs.rs</b> <code>(50kB ➞ 51kB: -0 +28)</code></summary>

```diff
@@ -857,8 +857,10 @@
     tb_x: Vec<u8>,
     tb_y: Vec<u8>,
     depth_a: Vec<u16>,
     depth_b: Vec<u16>,
+    container_a: Vec<u8>,
+    container_b: Vec<u8>,
 }
 
 impl LcsScratchArena {
     /// Create a new scratch arena.

@@ -884,8 +886,14 @@
         }
         if self.depth_b.len() < m {
             self.depth_b.resize(m, 0);
         }
+        if self.container_a.len() < n {
+            self.container_a.resize(n, 0);
+        }
+        if self.container_b.len() < m {
+            self.container_b.resize(m, 0);
+        }
         self.m_matrix[..total_cells].fill(NEG_INF);
         self.x_matrix[..total_cells].fill(NEG_INF);
         self.y_matrix[..total_cells].fill(NEG_INF);
         self.run_len[..total_cells].fill(0);

@@ -960,8 +968,23 @@
     );
     let depth_a = &arena.depth_a[..n];
     let depth_b = &arena.depth_b[..m];
 
+    diffuse_algo::track_enclosing_containers_into(
+        prev_a,
+        a,
+        &diffuse_algo::AsciiDelimiterClassifier,
+        &mut arena.container_a[..n],
+    );
+    diffuse_algo::track_enclosing_containers_into(
+        prev_b,
+        b,
+        &diffuse_algo::AsciiDelimiterClassifier,
+        &mut arena.container_b[..m],
+    );
+    let container_a = &arena.container_a[..n];
+    let container_b = &arena.container_b[..m];
+
     let m_matrix = &mut arena.m_matrix[..total_cells];
     let x_matrix = &mut arena.x_matrix[..total_cells];
     let y_matrix = &mut arena.y_matrix[..total_cells];
     let run_len = &mut arena.run_len[..total_cells];

@@ -1013,8 +1036,13 @@
             tb_y[idx(i, j)] = to_y;
 
             // State M: match a[i] with b[j]
             if tokens_can_match(a, b, prev_a, prev_b, next_a, next_b, i, j) {
+                let ca = crate::token::ContainerKind::from_id(container_a[i]);
+                let cb = crate::token::ContainerKind::from_id(container_b[j]);
+                if !crate::token::ContainerKind::is_compatible_with(ca, cb) {
+                    continue;
+                }
                 let is_ws = token_is_ws(a[i]);
                 let depth_matched = depth_a[i] == depth_b[j];
                 let next_rl = if is_ws { 0 } else { run_len[idx(i + 1, j + 1)] };
                 let is_subword_pair = i + 1 < n
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/tape.rs</b> <code>(31kB ➞ 32kB: -1 +16)</code></summary>

```diff
@@ -654,9 +654,9 @@
         // common path.
         let mut anchors: Option<Vec<(usize, usize)>> = None;
 
         let span = tracing::Span::current();
-        let sorted_pairs = if is_unambiguous_prefix {
+        let mut sorted_pairs = if is_unambiguous_prefix {
             span.record("strategy", "pure_prefix");
             let mut pairs = Vec::with_capacity(prefix);
             for i in 0..prefix {
                 pairs.push((i, i));

@@ -733,8 +733,23 @@
                 return tape;
             }
         }
 
+        // Level B defense-in-depth: Delimiter Container Invariance.
+        // Purge any matched pair where both tokens sit inside active but
+        // mismatched delimiter containers (e.g. `()` vs `{}` or `[]` vs `()`).
+        // Matching them across mismatched containers would slice the containers
+        // open and interleave their delimiters in the emitted tape.
+        let c_old =
+            diffuse_algo::track_enclosing_containers(&ot, &diffuse_algo::AsciiDelimiterClassifier);
+        let c_new =
+            diffuse_algo::track_enclosing_containers(&nt, &diffuse_algo::AsciiDelimiterClassifier);
+        sorted_pairs.retain(|&(oi, ni)| {
+            let ca = c_old[oi].and_then(crate::token::ContainerKind::from_id);
+            let cb = c_new[ni].and_then(crate::token::ContainerKind::from_id);
+            crate::token::ContainerKind::is_compatible_with(ca, cb)
+        });
+
         let mut old_tok_idx = 0usize;
         let mut new_tok_idx = 0usize;
 
         let emit_gap = |tape: &mut AlignmentTape<'a>,
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/token.rs</b> <code>(25kB: -32 +46)</code></summary>

```diff
@@ -395,9 +395,9 @@
 ) -> Vec<usize> {
     let mut result = Vec::with_capacity(tokens.len());
     let mut depth = 0usize;
     for (idx, &t) in tokens.iter().enumerate() {
-        if containers[idx].is_none() {
+        if !containers[idx].is_some_and(|c| c.is_quoted()) {
             if t == ")" {
                 depth = depth.saturating_sub(1);
                 result.push(depth);
             } else if t == "(" {

@@ -666,48 +666,62 @@
 
     result
 }
 
-/// Syntactic container enclosing a token (string literal or code span).
+/// Syntactic container enclosing a token (paired bracket, string literal, or
+/// code span).
 #[derive(Clone, Copy, Debug, PartialEq, Eq, Default)]
 pub enum ContainerKind {
+    Paren,
+    Bracket,
+    Brace,
+    DoubleQuote,
+    SingleQuote,
     #[default]
     Backtick,
-    DoubleQuote,
+}
+
+impl ContainerKind {
+    #[inline]
+    pub fn is_quoted(&self) -> bool {
+        matches!(self, Self::DoubleQuote | Self::SingleQuote | Self::Backtick)
+    }
+
+    /// Whether two container contexts are structurally compatible for token
+    /// matching. Containers of different bracket types (e.g. `()` vs `{}`)
+    /// or between quoted strings and unquoted code are incompatible. Code
+    /// tokens at top-level (`None`) may match code tokens wrapped in an
+    /// unquoted code container (e.g. `Paren`, `Bracket`, `Brace`).
+    #[inline]
+    pub fn is_compatible_with(a: Option<Self>, b: Option<Self>) -> bool {
+        match (a, b) {
+            (Some(ca), Some(cb)) => ca == cb,
+            (Some(c), None) | (None, Some(c)) => !c.is_quoted(),
+            (None, None) => true,
+        }
+    }
+
+    #[inline]
+    pub fn from_id(id: u8) -> Option<Self> {
+        match id {
+            1 => Some(Self::Paren),
+            2 => Some(Self::Bracket),
+            3 => Some(Self::Brace),
+            10 => Some(Self::DoubleQuote),
+            11 => Some(Self::SingleQuote),
+            12 => Some(Self::Backtick),
+            _ => None,
+        }
+    }
 }
 
 /// Computes the active enclosing container (if any) for each token in a
 /// sequence.
 pub fn compute_token_containers(tokens: &[&str]) -> Vec<Option<ContainerKind>> {
-    let mut result = Vec::with_capacity(tokens.len());
-    let mut stack: diffuse_algo::SmallStack<ContainerKind, 8> = diffuse_algo::SmallStack::new();
-
-    for &t in tokens {
-        match t {
-            "`" => {
-                if stack.last() == Some(&ContainerKind::Backtick) {
-                    let top = stack.pop();
-                    result.push(top);
-                } else {
-                    stack.push(ContainerKind::Backtick);
-                    result.push(stack.last().copied());
-                }
-            }
-            "\"" => {
-                if stack.last() == Some(&ContainerKind::DoubleQuote) {
-                    let top = stack.pop();
-                    result.push(top);
-                } else {
-                    stack.push(ContainerKind::DoubleQuote);
-                    result.push(stack.last().copied());
-                }
-            }
-            _ => {
-                result.push(stack.last().copied());
-            }
-        }
-    }
-    result
+    diffuse_algo::track_enclosing_containers(tokens, &diffuse_algo::AsciiDelimiterClassifier)
+        .into_iter()
+        .map(|opt| opt.and_then(ContainerKind::from_id))
+        .collect()
 }
 
 /// Computes entropy-weighted anchors combining multi-token phrase landmarks
 /// and high-information single tokens.

@@ -760,9 +774,9 @@
             let is_alnum = crate::lcs::token_is_alnum(t);
             if (is_alnum || is_op)
                 && !is_function_word(t)
                 && is_compatible_with_phrases(idx_a, idx_b)
-                && a_containers[idx_a] == b_containers[idx_b]
+                && ContainerKind::is_compatible_with(a_containers[idx_a], b_containers[idx_b])
             {
                 if is_alnum {
                     let left_sub_a = idx_a > 0 && crate::lcs::is_subword_token(a[idx_a - 1]);
                     let left_sub_b = idx_b > 0 && crate::lcs::is_subword_token(b[idx_b - 1]);
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/collapse/tests.rs</b> <code>(96kB ➞ 95kB: -14 +2)</code></summary>

```diff
@@ -2667,27 +2667,15 @@
             crate::merge::Run {
                 kind: RunKind::MovedTgt,
                 text: "| Row::MovTgt",
             },
-            crate::merge::Run {
-                kind: RunKind::Add,
-                text: " { line: ",
-            },
             crate::merge::Run {
                 kind: RunKind::Del,
-                text: "(",
-            },
-            crate::merge::Run {
-                kind: RunKind::MovedTgt,
-                text: "add_line",
-            },
-            crate::merge::Run {
-                kind: RunKind::Del,
-                text: ")",
+                text: "(add_line)",
             },
             crate::merge::Run {
                 kind: RunKind::Add,
-                text: ", .. }",
+                text: " { line: add_line, .. }",
             },
         ]
     );
 
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/tape/tests.rs</b> <code>(22kB ➞ 24kB: -0 +79)</code></summary>

```diff
@@ -611,4 +611,83 @@
         runs[4].text,
         " crate::lcs::lcs_pairs_ids(&ot.ids, nt_ids, ws, alnum);"
     );
 }
+
+#[test]
+fn test_tuple_call_to_struct_literal_not_interleaved() {
+    let profile = diffuse_syntax::registry::lang_profile("rs");
+
+    // Case 1: tuple variant constructor call with literal 3
+    let old = "            state.execute(TuiCommand::MouseScrollDown(3));";
+    let new = "            state.execute(TuiCommand::MouseScrollDown { n: 3, row, col });";
+
+    let tape = AlignmentTape::from_texts(old, new, profile);
+    assert_eq!(tape.project_old(), old);
+    assert_eq!(tape.project_new(), new);
+    let runs = tape.to_merged_runs();
+
+    let del_runs: Vec<&str> = runs
+        .iter()
+        .filter(|r| r.kind == RunKind::Del)
+        .map(|r| r.text)
+        .collect();
+    let add_runs: Vec<&str> = runs
+        .iter()
+        .filter(|r| r.kind == RunKind::Add)
+        .map(|r| r.text)
+        .collect();
+
+    assert_eq!(del_runs, vec!["(3)"]);
+    assert_eq!(add_runs, vec![" { n: 3, row, col }"]);
+
+    // Case 2: tuple pattern match with identifier `n`
+    let old2 = "            TuiCommand::MouseScrollDown(n) => {";
+    let new2 = "            TuiCommand::MouseScrollDown { n, row, col } => {";
+
+    let tape2 = AlignmentTape::from_texts(old2, new2, profile);
+    assert_eq!(tape2.project_old(), old2);
+    assert_eq!(tape2.project_new(), new2);
+    let runs2 = tape2.to_merged_runs();
+
+    let del_runs2: Vec<&str> = runs2
+        .iter()
+        .filter(|r| r.kind == RunKind::Del)
+        .map(|r| r.text)
+        .collect();
+    let add_runs2: Vec<&str> = runs2
+        .iter()
+        .filter(|r| r.kind == RunKind::Add)
+        .map(|r| r.text)
+        .collect();
+
+    assert_eq!(del_runs2, vec!["(n)"]);
+    assert_eq!(add_runs2, vec![" { n, row, col }"]);
+}
+
+#[test]
+fn test_tape_uncrosses_interleaved_delimiter_chunks() {
+    let profile = diffuse_syntax::registry::lang_profile("rs");
+    let old = "    let val = compute(foo[idx]);";
+    let new = "    let val = compute(foo(idx));";
+
+    let tape = AlignmentTape::from_texts(old, new, profile);
+    assert_eq!(tape.project_old(), old);
+    assert_eq!(tape.project_new(), new);
+    let runs = tape.to_merged_runs();
+
+    // `[idx]` to `(idx)` must be replaced atomically as `-[idx]+(idx)`
+    // without interleaving `[` and `(`.
+    let del_runs: Vec<&str> = runs
+        .iter()
+        .filter(|r| r.kind == RunKind::Del)
+        .map(|r| r.text)
+        .collect();
+    let add_runs: Vec<&str> = runs
+        .iter()
+        .filter(|r| r.kind == RunKind::Add)
+        .map(|r| r.text)
+        .collect();
+
+    assert_eq!(del_runs, vec!["[idx]"]);
+    assert_eq!(add_runs, vec!["(idx)"]);
+}
```

</details>
