### Diff Summary

**5 files changed**: **-48** deletions, **+392** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `Cargo.toml` | `66B -> 1.4kB` | -0 | +22 |
| `src/collapse/mod.rs` | `31.3kB -> 36.2kB` | -42 | +149 |
| `src/lcs/mod.rs` | `9.6kB -> 12.7kB` | -2 | +76 |
| `src/similarity/mod.rs` | `382B -> 7.6kB` | -0 | +128 |
| `src/syntax/mod.rs` | `19.6kB -> 20.1kB` | -4 | +17 |

<details open>
<summary><b>Cargo.toml</b> <code>(66B -> 1.4kB: -0 +22)</code></summary>

```diff
@@ -19,4 +19,26 @@
 serde_json = "1"
 regex = "1"
 
 [dev-dependencies]
+
+# The regex crate is ~20-50x slower in an unoptimized dev build (the automata
+# matching), and the engine's hot loops (the parse, the tokenizer, the syntax)
+# are regex-bound. Optimize it (and its dep) even in dev, so `cargo test`'s
+# golden acceptance — the validation farm — runs fast without a release build.
+[profile.dev.package.regex]
+opt-level = 3
+
+[profile.dev.package.regex-automata]
+opt-level = 3
+
+[profile.dev.package.regex-syntax]
+opt-level = 3
+
+# The validation farm runs the engine in the DEV profile (cargo test). The
+# dev builds are unoptimized (~8x slower than release) — the golden
+# acceptance and the growing corpus farm would crawl. Optimize the dev
+# profile itself (the compile time grows a bit; the tests run fast).
+[profile.dev]
+opt-level = 1
+# compile was ~2.5x slower than opt-level 1 for little gain — 1 is the
+# sweet spot (fast enough tests, fast builds).
```

</details>

<details open>
<summary><b>src/collapse/mod.rs</b> <code>(31.3kB -> 36.2kB: -42 +149)</code></summary>

```diff
@@ -10,9 +10,12 @@
 
 use crate::lcs::{char_slice, word_spans};
 use crate::merge::wholesale_pair;
 use crate::parse::{Hunk, Row, RowKind};
-use crate::similarity::{content_char_len, is_comment_line, line_similarity_parts};
+use crate::similarity::{
+    LineTokens, TokenInterner, content_char_len, is_comment_line, line_similarity_parts_tokens,
+    sim_window,
+};
 use crate::tail::{fn_of, is_tail_before_closing};
 use std::collections::{HashMap, HashSet};
 
 /// Collapse each FIFO del→add pair into a single "mod" row: the new line

@@ -79,10 +82,43 @@
     // content-char prefix makes a window's length O(1) (the eager scan
     // re-tokenized every window's join) and gives the 4× bound below.
     struct AddRun {
         adds: Vec<usize>,           // pending_adds' row ids
-        content_prefix: Vec<usize>, // prefix sums of the lines' content chars
+        content_prefix: Vec<usize>, // prefix sums of the lines' content chars (the 4× bound)
+        // The run's content tokens CONCATENATED once — each window is a
+        // slice into these (no per-window clone). `tok_prefix[i]` is the
+        // token offset where add `i` begins; window `[k, k+w)` →
+        // ids/tok_chars over `[tok_prefix[k], tok_prefix[k+w])`.
+        ids: Vec<u32>,
+        tok_chars: Vec<usize>,
+        tok_prefix: Vec<usize>,
+        chars_prefix: Vec<usize>, // prefix sums of the lines' (all-token) chars
     }
+    // The dels' row ids, in order — the TS iterates `h.rows`.
+    let del_ids: Vec<usize> = h
+        .rows
+        .iter()
+        .enumerate()
+        .filter(|(_, r)| r.kind == RowKind::Del)
+        .map(|(i, _)| i)
+        .collect();
+    // The pairing compares every del against every candidate add — the same
+    // lines re-tokenized for each pair. Tokenize each row ONCE: the dels
+    // (by row id) and the adds (by row id — the rows' texts are fixed even
+    // as pending_adds is consumed). The window scan's joined text is the
+    // concatenation of its lines' content tokens, so the cached add tokens
+    // also serve the stretch windows — the run's concatenated ids/tok_chars
+    // live in the AddRun (no per-window clone).
+    let mut interner = TokenInterner::new();
+    let mut del_tokens: HashMap<usize, LineTokens> = HashMap::new();
+    let mut add_tokens: HashMap<usize, LineTokens> = HashMap::new();
+    for &ri in &del_ids {
+        del_tokens.insert(ri, interner.line_tokens(&h.rows[ri].text));
+    }
+    for &ai in &pending_adds {
+        add_tokens.insert(ai, interner.line_tokens(&h.rows[ai].text));
+    }
+
     let mut add_runs: Vec<AddRun> = Vec::new();
     let mut i = 0;
     while i < pending_adds.len() {
         let mut run = vec![pending_adds[i]];

@@ -96,16 +132,31 @@
             i += 1;
             run.push(pending_adds[i]);
         }
         let mut content_prefix = Vec::with_capacity(run.len() + 1);
+        let mut chars_prefix = Vec::with_capacity(run.len() + 1);
+        let mut tok_prefix = Vec::with_capacity(run.len() + 1);
+        let mut ids = Vec::new();
+        let mut tok_chars = Vec::new();
         content_prefix.push(0);
+        chars_prefix.push(0);
+        tok_prefix.push(0);
         for &ai in &run {
-            let last = *content_prefix.last().unwrap();
-            content_prefix.push(last + content_char_len(&h.rows[ai].text));
+            let at = add_tokens.get(&ai).unwrap();
+            content_prefix
+                .push(*content_prefix.last().unwrap() + content_char_len(&h.rows[ai].text));
+            chars_prefix.push(*chars_prefix.last().unwrap() + at.chars);
+            ids.extend_from_slice(&at.ids);
+            tok_chars.extend_from_slice(&at.token_chars);
+            tok_prefix.push(ids.len());
         }
         add_runs.push(AddRun {
             adds: run,
             content_prefix,
+            ids,
+            tok_chars,
+            tok_prefix,
+            chars_prefix,
         });
         i += 1;
     }
     let mut pair_of: HashMap<usize, usize> = HashMap::new(); // add row id -> del row id

@@ -123,17 +174,8 @@
     // the add fills — instead of the first del pairing while the rest
     // floats as `-` rows after the closed method.
     let mut reverse_stretch_of: HashMap<usize, Vec<usize>> = HashMap::new(); // del row id -> the run
 
-    // The dels' row ids, in order — the TS iterates `h.rows`.
-    let del_ids: Vec<usize> = h
-        .rows
-        .iter()
-        .enumerate()
-        .filter(|(_, r)| r.kind == RowKind::Del)
-        .map(|(i, _)| i)
-        .collect();
-
     for &ri in &del_ids {
         let r = &h.rows[ri];
         if r.moved {
             continue;

@@ -165,10 +207,16 @@
             && new_content.is_some_and(|c| c.iter().any(|l| l.trim() == r_trim))
         {
             continue;
         }
+        // The del's tail-ness and fn are FIXED per del — hoisted out of the
+        // candidate loop (the brace bonus needs them; recomputing the
+        // backward fn scan per candidate cost as much as the LCS it bounds).
+        let del_is_tail = is_tail_before_closing(r.old_line, true, old_content, new_content);
+        let del_fn = fn_of(old_content, r.old_line);
         let mut best: Option<usize> = None; // add row id
         let mut best_score = 0.15; // threshold: meaningful replacements only
+        let del_set: std::collections::HashSet<u32> = del_tokens[&ri].ids.iter().copied().collect();
         let mut best_run: Option<Vec<usize>> = None;
         let mut best_run_score = 0.25; // the stretch threshold: the run must read
         // as "the same line" restructured across the added rows.
         for &ai in &pending_adds {

@@ -182,29 +230,8 @@
                 {
                     continue; // a reflow del — its text is verbatim inside the add
                 }
             }
-            // A fragment pair: the add's content is (almost) entirely matched
-            // inside the del with weak overall similarity — the one-line `use`
-            // statement split into a 7-line block, and this add is one
-            // arbitrary fragment of it. Pairing it as "the" replacement
-            // renders the mod as the whole old line struck against one new
-            // fragment — misleading. Large-overlap pairs (`resolved_layers` →
-            // `layers`, a shortened line) keep the add-fraction high but score
-            // well above this band; a growth pair (`None` → `return None;`)
-            // matches only part of the add and is unaffected. A ONE-TO-ONE
-            // rename (`.resolved_layers` → `.layers` — the del has a single
-            // candidate add) is never a split: the rejection applies only
-            // when the old line's content could be spread across several
-            // additions.
-            let parts = line_similarity_parts(&r.text, &a.text);
-            if parts.add_total > 0
-                && parts.add_matched as f64 >= parts.add_total as f64 * 0.8
-                && parts.sim < 0.5
-                && pending_adds.len() > 1
-            {
-                continue;
-            }
             // A `return` pairs with a `return` — the old `return
             // self.results…` must match the new `return None;` (`return ` +
             // struck expr + fill + `;`), not a nearby pop line that merely
             // shares `self.`/`borrow_mut()`/`key` fragments. Definitive:

@@ -214,23 +241,70 @@
             // before the `}` (`~~None~~Some(result)`), not a mid-block
             // `return None;` that merely shares the word. When several tails
             // tie, the one anchored in the same surrounding context wins
             // (the pops before both `None` and `Some(result)`).
-            let brace_tail = is_tail_before_closing(r.old_line, true, old_content, new_content)
-                && is_tail_before_closing(a.new_line, false, old_content, new_content);
-            // The tail's fn must match the del's fn — the blank line between
-            // fn bodies is the section boundary (`Some(result)` is in
-            // `lookup`, the same fn as the old `None`; the `epoch` fn's
-            // tail is a different fn).
-            let same_fn = fn_of(old_content, r.old_line) == fn_of(new_content, a.new_line);
-            let score = if r.text.trim_start().starts_with("return ")
+            // The bonuses are computed BEFORE the LCS: the sim's upper bound
+            // (matched ≤ min(ot, nt) chars → sim ≤ min/max) plus the bonuses
+            // decides whether the LCS can beat the current best at all — the
+            // pairing's D×A LCS runs collapse to the candidates that could
+            // actually win.
+            let return_bonus = if r.text.trim_start().starts_with("return ")
                 && a.text.trim_start().starts_with("return ")
             {
                 1.0
             } else {
                 0.0
-            } + if brace_tail && same_fn { 1.0 } else { 0.0 }
-                + parts.sim;
+            };
+            let dt = &del_tokens[&ri];
+            let at = &add_tokens[&ai];
+            let brace_bonus = if del_is_tail
+                && is_tail_before_closing(a.new_line, false, old_content, new_content)
+                && del_fn == fn_of(new_content, a.new_line)
+            {
+                1.0
+            } else {
+                0.0
+            };
+            let bonus = return_bonus + brace_bonus;
+            let sim_max = if dt.tokens.is_empty() && at.tokens.is_empty() {
+                1.0 // two blank-ish lines: sim is 1.0 when the trims match
+            } else if dt.chars == 0 || at.chars == 0 {
+                0.0
+            } else {
+                // The TOKEN-PRESENCE upper bound: the LCS pairs EQUAL tokens,
+                // so the matched chars ≤ the add's tokens whose ids appear in
+                // the del (and vice versa). Tighter than min/max — the
+                // pairing's LCS runs collapse to the candidates that share
+                // actual tokens.
+                let add_common: usize = at
+                    .ids
+                    .iter()
+                    .enumerate()
+                    .filter(|(_, id)| del_set.contains(id))
+                    .map(|(i, _)| at.token_chars[i])
+                    .sum();
+                let add_set: std::collections::HashSet<u32> = at.ids.iter().copied().collect();
+                let del_common: usize = dt
+                    .ids
+                    .iter()
+                    .enumerate()
+                    .filter(|(_, id)| add_set.contains(id))
+                    .map(|(i, _)| dt.token_chars[i])
+                    .sum();
+                add_common.min(del_common) as f64 / dt.chars.max(at.chars) as f64
+            };
+            if bonus + sim_max <= best_score {
+                continue; // can never beat the current best
+            }
+            let parts = line_similarity_parts_tokens(dt, at, &interner.ws, &interner.alnum);
+            if parts.add_total > 0
+                && parts.add_matched as f64 >= parts.add_total as f64 * 0.8
+                && parts.sim < 0.5
+                && pending_adds.len() > 1
+            {
+                continue;
+            }
+            let score = return_bonus + brace_bonus + parts.sim;
             if score > best_score {
                 best_score = score;
                 best = Some(ai);
             }

@@ -273,14 +347,47 @@
                         || win.iter().all(|a| !consumed_adds.contains(a));
                     if !live {
                         continue;
                     }
-                    let text = win
-                        .iter()
-                        .map(|&ai| h.rows[ai].text.as_str())
-                        .collect::<Vec<_>>()
-                        .join("\n");
-                    let sim = line_similarity_parts(&r.text, &text).sim;
+                    // The window's joined text tokenizes to the concatenation
+                    // of its lines' cached content tokens (the join is "\n" —
+                    // a whitespace token, filtered by the content pass). The
+                    // run's concatenated ids/tok_chars live ONCE in the
+                    // AddRun; this window is a SLICE into them — no per-window
+                    // LineTokens clone (move the data, don't reclone it per
+                    // window: the O(dels × windows) clones were the scan's
+                    // whole cost).
+                    let tok_lo = sr.tok_prefix[k];
+                    let tok_hi = sr.tok_prefix[k + w];
+                    let nt_ids = &sr.ids[tok_lo..tok_hi];
+                    let nt_tok_chars = &sr.tok_chars[tok_lo..tok_hi];
+                    let nt_chars = sr.chars_prefix[k + w] - sr.chars_prefix[k];
+                    // The trimmed join is only needed when the window is
+                    // all-blank (nt_ids empty ⟺ every add's content-token
+                    // list is empty) — the empty-token tie-break branch.
+                    // The old per-window LineTokens set `trimmed: ""`
+                    // otherwise; replicate that (and skip the per-window
+                    // String allocation in the common case).
+                    let nt_trimmed = if nt_ids.is_empty() {
+                        win
+                            .iter()
+                            .map(|&ai| h.rows[ai].text.trim())
+                            .collect::<Vec<_>>()
+                            .join("\n")
+                            .trim()
+                            .to_string()
+                    } else {
+                        String::new()
+                    };
+                    let sim = sim_window(
+                        &del_tokens[&ri],
+                        nt_ids,
+                        nt_tok_chars,
+                        nt_chars,
+                        &nt_trimmed,
+                        &interner.ws,
+                        &interner.alnum,
+                    );
                     if sim >= 0.25 {
                         best_run = Some(win.to_vec());
                         best_run_len = w;
                         best_run_score = sim;
```

</details>

<details open>
<summary><b>src/lcs/mod.rs</b> <code>(9.6kB -> 12.7kB: -2 +76)</code></summary>

```diff
@@ -84,14 +84,14 @@
 
 /// The TS `/\s/` test — ASCII whitespace (JS `\s` without the `u` flag),
 /// NOT Unicode whitespace. Tokens from `tokenize_line` are single-class, so
 /// `any` over the token is equivalent to the JS regex test.
-fn token_is_ws(t: &str) -> bool {
+pub fn token_is_ws(t: &str) -> bool {
     t.chars().any(|c| c.is_ascii_whitespace())
 }
 
 /// The TS `/[A-Za-z0-9]/` test — any ASCII alphanumeric char.
-fn token_is_alnum(t: &str) -> bool {
+pub fn token_is_alnum(t: &str) -> bool {
     t.chars().any(|c| c.is_ascii_alphanumeric())
 }
 
 /// LCS backtrace: map of old-token index → matched new-token index.

@@ -157,8 +157,82 @@
     }
     pairs
 }
 
+/// The LCS over INTERNED token ids — the pairing's hot inner loop (D×A
+/// runs per hunk). The String equality becomes a u32 compare; the tie-break
+/// ladder's `token_is_ws`/`token_is_alnum` become array lookups (the
+/// interner assigns one flag per id). Behavior-identical to `lcs_pairs`.
+pub fn lcs_pairs_ids(
+    a: &[u32],
+    b: &[u32],
+    id_ws: &[bool],
+    id_alnum: &[bool],
+) -> std::collections::HashMap<usize, usize> {
+    let n = a.len();
+    let m = b.len();
+    if n == 0 || m == 0 {
+        return std::collections::HashMap::new();
+    }
+    let mut dp = vec![0u32; (n + 1) * (m + 1)];
+    for i in (0..n).rev() {
+        let row = i * (m + 1);
+        let next = row + m + 1;
+        let ai = a[i];
+        for j in (0..m).rev() {
+            dp[row + j] = if ai == b[j] {
+                dp[next + j + 1] + 1
+            } else {
+                dp[next + j].max(dp[row + j + 1])
+            };
+        }
+    }
+    let mut pairs = std::collections::HashMap::new();
+    let mut i = 0;
+    let mut j = 0;
+    while i < n && j < m {
+        if a[i] == b[j] {
+            pairs.insert(i, j);
+            i += 1;
+            j += 1;
+        } else if dp[(i + 1) * (m + 1) + j] > dp[i * (m + 1) + j + 1] {
+            i += 1;
+        } else if dp[(i + 1) * (m + 1) + j] < dp[i * (m + 1) + j + 1] {
+            j += 1;
+        } else if id_ws[a[i] as usize] && !id_ws[b[j] as usize] {
+            // A space on the del side: when the del's NEXT token pairs with
+            // the add's word, the space yields — the word pair survives
+            // (`"Found in lower layer"` → `"Found in layer below …"` keeps
+            // the old `layer` matched to the new `layer` instead of the old
+            // ` ` pairing ahead of it and the `layer` striking alone).
+            if i + 1 < n && a[i + 1] == b[j] {
+                i += 1;
+            } else {
+                j += 1; // otherwise the add may pair later
+            }
+        } else if id_ws[b[j] as usize] && !id_ws[a[i] as usize] {
+            j += 1; // a space on the add side yields: keep the del — a WORD del
+        // must survive to pair with its counterpart further along
+        // (`k` survives the intervening `let Some(floor) = floor`
+        // span to pair with the later `k`), never be skipped for a space
+        } else if !b[j + 1..].iter().any(|t| *t == a[i]) {
+            i += 1; // the del token has no counterpart anywhere later in the
+        // add (`resolved` in `resolved_layers` → `layers`) — dropping it
+        // lets the following `layers` pair with the add's `layers`
+        // (the meaningful `self.` + `layers` run survives, the
+        // coincidental `_`-of-`sub_path` tie-break does not steal it)
+        } else if !id_alnum[a[i] as usize] && id_alnum[b[j] as usize] {
+            i += 1; // the del's punctuation (`_` after `resolved`) has no word
+        // counterpart at this spot — a later word (`layers`) pairs
+        // with the add's `layers`, not with a stray underscore
+        } else {
+            j += 1; // both meaningful: keep the del — it pairs with its own
+            // counterpart later, or becomes a standalone del span
+        }
+    }
+    pairs
+}
+
 /// Char-offset spans of the UNMATCHED (changed) tokens in `toks`.
 pub fn spans_from(
     text: &str,
     toks: &[String],
```

</details>

<details open>
<summary><b>src/similarity/mod.rs</b> <code>(382B -> 7.6kB: -0 +128)</code></summary>

```diff
@@ -70,8 +70,136 @@
         .map(|t| char_len(&t))
         .sum()
 }
 
+/// The content-filtered tokens + the char sum — the PRECOMPUTED form of a
+/// line's similarity inputs. The collapse's pairing compares every del
+/// against every candidate add; tokenizing each row ONCE per hunk (instead
+/// of once per pair) is the difference between O(dels×adds) tokenizations
+/// and O(dels+adds). The tokens are INTERNED (the LCS compares u32 ids, not
+/// Strings — the pairing's hot inner loop).
+pub struct LineTokens {
+    pub tokens: Vec<String>,
+    /// The interned ids (one per content token) — the LCS input.
+    pub ids: Vec<u32>,
+    /// Each token's char length (the token-presence bound's sums).
+    pub token_chars: Vec<usize>,
+    pub chars: usize,
+    /// The whitespace-trimmed original (the empty-token case's tie-break:
+    /// two blank-ish lines score 1.0 when their trims match).
+    pub trimmed: String,
+}
+
+/// The token interner: assigns one u32 id per distinct token + records the
+/// tie-break ladder's per-token flags (ws/alnum). Shared across a hunk's
+/// rows, so identical tokens in different lines compare by id.
+#[derive(Default)]
+pub struct TokenInterner {
+    map: std::collections::HashMap<String, u32>,
+    pub ws: Vec<bool>,
+    pub alnum: Vec<bool>,
+}
+
+impl TokenInterner {
+    pub fn new() -> Self {
+        Self::default()
+    }
+
+    fn intern(&mut self, token: &str) -> u32 {
+        if let Some(&id) = self.map.get(token) {
+            return id;
+        }
+        let id = self.map.len() as u32;
+        self.map.insert(token.to_string(), id);
+        self.ws.push(crate::lcs::token_is_ws(token));
+        self.alnum.push(crate::lcs::token_is_alnum(token));
+        id
+    }
+
+    /// Tokenize + filter + intern a line once.
+    pub fn line_tokens(&mut self, text: &str) -> LineTokens {
+        let tokens = tokenize_line(text)
+            .into_iter()
+            .filter(|t| !t.trim().is_empty())
+            .collect::<Vec<_>>();
+        let ids = tokens.iter().map(|t| self.intern(t)).collect::<Vec<_>>();
+        let token_chars = tokens.iter().map(|t| char_len(t)).collect::<Vec<_>>();
+        let chars = token_chars.iter().sum();
+        LineTokens {
+            trimmed: text.trim().to_string(),
+            tokens,
+            ids,
+            token_chars,
+            chars,
+        }
+    }
+}
+
+/// The similarity over PRETOKENIZED lines (`line_similarity` on cached
+/// tokens — identical results, no re-tokenization). `ws`/`alnum` are the
+/// interner's per-id flags (the LCS tie-break ladder).
+pub fn line_similarity_parts_tokens(
+    ot: &LineTokens,
+    nt: &LineTokens,
+    ws: &[bool],
+    alnum: &[bool],
+) -> SimilarityParts {
+    if ot.tokens.is_empty() || nt.tokens.is_empty() {
+        return SimilarityParts {
+            sim: if ot.trimmed == nt.trimmed { 1.0 } else { 0.0 },
+            add_matched: 0,
+            add_total: 0,
+        };
+    }
+    let pairs = crate::lcs::lcs_pairs_ids(&ot.ids, &nt.ids, ws, alnum);
+    let mut matched: usize = 0;
+    for j in pairs.values() {
+        matched += char_len(&nt.tokens[*j]);
+    }
+    let total = ot.chars.max(nt.chars);
+    SimilarityParts {
+        sim: if total > 0 {
+            matched as f64 / total as f64
+        } else {
+            0.0
+        },
+        add_matched: matched,
+        add_total: nt.chars,
+    }
+}
+
+/// The similarity of a del (`ot`) against a stretch WINDOW whose content
+/// tokens are a contiguous slice `nt_ids` of some add-run's concatenated
+/// ids (with the matching `nt_token_chars` and the window's total `nt_chars`).
+/// Behavior-identical to `line_similarity_parts_tokens(…).sim` — the
+/// window scan builds NO per-window `LineTokens`: the run's ids/chars are
+/// precomputed once and each window is a slice into them (move the data,
+/// don't clone it per window).
+pub fn sim_window(
+    ot: &LineTokens,
+    nt_ids: &[u32],
+    nt_token_chars: &[usize],
+    nt_chars: usize,
+    nt_trimmed: &str,
+    ws: &[bool],
+    alnum: &[bool],
+) -> f64 {
+    if ot.tokens.is_empty() || nt_ids.is_empty() {
+        return if ot.trimmed == nt_trimmed { 1.0 } else { 0.0 };
+    }
+    let pairs = crate::lcs::lcs_pairs_ids(&ot.ids, nt_ids, ws, alnum);
+    let mut matched: usize = 0;
+    for j in pairs.values() {
+        matched += nt_token_chars[*j];
+    }
+    let total = ot.chars.max(nt_chars);
+    if total > 0 {
+        matched as f64 / total as f64
+    } else {
+        0.0
+    }
+}
+
 /// A line that starts a comment (per-language): `///`, `//`, `/*`, `*`
 /// continuations, and `#` for hash-comment languages. A comment run is its
 /// own section — the mod's tail stops at one instead of gluing an unrelated
 /// doc block onto the changed lines.
```

</details>

<details open>
<summary><b>src/syntax/mod.rs</b> <code>(19.6kB -> 20.1kB: -4 +17)</code></summary>

```diff
@@ -199,11 +199,22 @@
 /// alternation in the TS's fixed order.
 pub fn token_re_for(profile: &LangProfile) -> Regex {
     static CACHE: OnceLock<std::sync::Mutex<std::collections::HashMap<u8, Regex>>> =
         OnceLock::new();
-    // (The TS caches per profile; the profile set is small and fixed — a
-    // per-lang code key works the same.)
-    let _ = CACHE.get_or_init(|| std::sync::Mutex::new(std::collections::HashMap::new()));
+    // The key: the profile's feature flags (the regex depends on them —
+    // comment kinds). The TS caches per profile; a per-flags code works the
+    // same. THE CACHE MUST BE USED — the regex compile is expensive and the
+    // classify runs per row (and per merged fragment).
+    let key = (u8::from(profile.hash_comment))
+        | (u8::from(profile.line_comment) << 1)
+        | (u8::from(profile.block_comment) << 2);
+    let cache = CACHE.get_or_init(|| std::sync::Mutex::new(std::collections::HashMap::new()));
+    {
+        let guard = cache.lock().unwrap();
+        if let Some(re) = guard.get(&key) {
+            return re.clone();
+        }
+    }
     let parts: Vec<&str> = [
         if profile.hash_comment {
             Some(RE_HASH)
         } else {

@@ -231,9 +242,11 @@
     ]
     .into_iter()
     .flatten()
     .collect();
-    Regex::new(&format!("({})", parts.join("|"))).expect("token regex")
+    let re = Regex::new(&format!("({})", parts.join("|"))).expect("token regex");
+    cache.lock().unwrap().insert(key, re.clone());
+    re
 }
 
 /// A classified token: the semantic color name + its text (+ an optional
 /// SGR attribute — the markdown emphasis: bold/italic/underline/strike).
```

</details>
