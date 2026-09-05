### Diff Summary

**4 files changed**: **-13** deletions, **+361** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `src/collapse/mod.rs` | `1.7kB -> 38kB` | -0 | +32 |
| `src/lcs/mod.rs` | `371B -> 15kB` | -0 | +69 |
| `src/similarity/mod.rs` | `7.6kB` | -5 | +4 |
| `src/syntax/mod.rs` | `21.3kB -> 29.7kB` | -8 | +256 |

<details open>
<summary><b>src/collapse/mod.rs</b> <code>(1.7kB -> 38kB: -0 +32)</code></summary>

```diff
@@ -319,13 +319,36 @@
         // broken by the first in the eager order (the smallest k at the
         // winning length).
         let ot_chars = content_char_len(&r.text);
         let mut best_run_len = 0;
+        // One scratch DP buffer reused across every window of this del — the
+        // 42k per-window `vec![]` allocs (across the whole hunk) collapse to
+        // a single grow-once buffer (move the data down the call chain,
+        // don't reallocate per call).
+        let mut lcs_scratch: Vec<u32> = Vec::new();
         for sr in &add_runs {
             let n = sr.adds.len();
             if n < 2 {
                 continue;
             }
+            // The TOKEN-PRESENCE pre-filter (O(1) per window): the LCS's
+            // matched chars ≤ the window's add-tokens whose ids are in the
+            // del's id-set (`add_common`). Build a prefix sum over the run's
+            // concatenated ids once (per del, per run); each window's
+            // add_common is a prefix difference. If it can't reach 0.25 of
+            // max(del, window) chars, the DP is SKIPPED — the 42k window
+            // DP calls collapse to the few that share real tokens with the
+            // del.
+            let mut add_common_prefix: Vec<usize> = Vec::with_capacity(sr.ids.len() + 1);
+            add_common_prefix.push(0);
+            for t in 0..sr.ids.len() {
+                let add = if del_set.contains(&sr.ids[t]) {
+                    sr.tok_chars[t]
+                } else {
+                    0
+                };
+                add_common_prefix.push(*add_common_prefix.last().unwrap() + add);
+            }
             for k in 0..n {
                 for w in 2..=(n - k) {
                     if w <= best_run_len {
                         continue; // cannot be STRICTLY longer than the best

@@ -360,8 +383,16 @@
                     let tok_hi = sr.tok_prefix[k + w];
                     let nt_ids = &sr.ids[tok_lo..tok_hi];
                     let nt_tok_chars = &sr.tok_chars[tok_lo..tok_hi];
                     let nt_chars = sr.chars_prefix[k + w] - sr.chars_prefix[k];
+                    // The O(1) skip: the matched ≤ add_common (prefix diff);
+                    // if it can't reach 0.25 of max(del, window) chars, the
+                    // DP is pointless. Cuts the 42k DP calls to the windows
+                    // that share real tokens with this del.
+                    let add_common = add_common_prefix[tok_hi] - add_common_prefix[tok_lo];
+                    if (add_common as f64) < 0.25 * (ot_chars.max(nt_chars)) as f64 {
+                        continue;
+                    }
                     // The trimmed join is only needed when the window is
                     // all-blank (nt_ids empty ⟺ every add's content-token
                     // list is empty) — the empty-token tie-break branch.
                     // The old per-window LineTokens set `trimmed: ""`

@@ -384,8 +415,9 @@
                         nt_chars,
                         &nt_trimmed,
                         &interner.ws,
                         &interner.alnum,
+                        &mut lcs_scratch,
                     );
                     if sim >= 0.25 {
                         best_run = Some(win.to_vec());
                         best_run_len = w;
```

</details>

<details open>
<summary><b>src/lcs/mod.rs</b> <code>(371B -> 15kB: -0 +69)</code></summary>

```diff
@@ -231,8 +231,77 @@
     }
     pairs
 }
 
+/// The matched CHAR count of the LCS over interned ids — the window
+/// scan's `sim` needs only this (NOT the pairs themselves). Same DP + the
+/// SAME tie-break ladder as `lcs_pairs_ids`, but accumulates `b_token_chars[j]`
+/// on each match instead of building a HashMap — the window scan's 42k
+/// per-call HashMaps (alloc + per-pair inserts) were the remaining scan
+/// cost. Behavior-identical to `lcs_pairs_ids(...).values().map(char).sum`.
+pub fn lcs_matched_chars_ids(
+    a: &[u32],
+    b: &[u32],
+    id_ws: &[bool],
+    id_alnum: &[bool],
+    b_token_chars: &[usize],
+    scratch: &mut Vec<u32>,
+) -> usize {
+    let n = a.len();
+    let m = b.len();
+    if n == 0 || m == 0 {
+        return 0;
+    }
+    // Reuse a single caller-supplied buffer across ALL window scans — the
+    // 42k per-call `vec![(n+1)*(m+1)]` allocs (132MB zeroed) were the
+    // scan's remaining cost. clear+resize reuses the backing allocation
+    // when it's already big enough (no realloc after the first big window).
+    scratch.clear();
+    scratch.resize((n + 1) * (m + 1), 0);
+    let dp = scratch.as_mut_slice();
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
+    let mut matched = 0usize;
+    let mut i = 0;
+    let mut j = 0;
+    while i < n && j < m {
+        if a[i] == b[j] {
+            matched += b_token_chars[j];
+            i += 1;
+            j += 1;
+        } else if dp[(i + 1) * (m + 1) + j] > dp[i * (m + 1) + j + 1] {
+            i += 1;
+        } else if dp[(i + 1) * (m + 1) + j] < dp[i * (m + 1) + j + 1] {
+            j += 1;
+        } else if id_ws[a[i] as usize] && !id_ws[b[j] as usize] {
+            if i + 1 < n && a[i + 1] == b[j] {
+                i += 1;
+            } else {
+                j += 1;
+            }
+        } else if id_ws[b[j] as usize] && !id_ws[a[i] as usize] {
+            j += 1;
+        } else if !b[j + 1..].iter().any(|t| *t == a[i])
+            || (!id_alnum[a[i] as usize] && id_alnum[b[j] as usize])
+        {
+            i += 1;
+        } else {
+            j += 1;
+        }
+    }
+    matched
+}
+
 /// Char-offset spans of the UNMATCHED (changed) tokens in `toks`.
 pub fn spans_from(
     text: &str,
     toks: &[String],
```

</details>

<details open>
<summary><b>src/similarity/mod.rs</b> <code>(7.6kB: -5 +4)</code></summary>

```diff
@@ -173,25 +173,24 @@
 /// Behavior-identical to `line_similarity_parts_tokens(…).sim` — the
 /// window scan builds NO per-window `LineTokens`: the run's ids/chars are
 /// precomputed once and each window is a slice into them (move the data,
 /// don't clone it per window).
+#[allow(clippy::too_many_arguments)]
 pub fn sim_window(
     ot: &LineTokens,
     nt_ids: &[u32],
     nt_token_chars: &[usize],
     nt_chars: usize,
     nt_trimmed: &str,
     ws: &[bool],
     alnum: &[bool],
+    scratch: &mut Vec<u32>,
 ) -> f64 {
     if ot.tokens.is_empty() || nt_ids.is_empty() {
         return if ot.trimmed == nt_trimmed { 1.0 } else { 0.0 };
     }
-    let pairs = crate::lcs::lcs_pairs_ids(&ot.ids, nt_ids, ws, alnum);
-    let mut matched: usize = 0;
-    for j in pairs.values() {
-        matched += nt_token_chars[*j];
-    }
+    let matched =
+        crate::lcs::lcs_matched_chars_ids(&ot.ids, nt_ids, ws, alnum, nt_token_chars, scratch);
     let total = ot.chars.max(nt_chars);
     if total > 0 {
         matched as f64 / total as f64
     } else {
```

</details>

<details open>
<summary><b>src/syntax/mod.rs</b> <code>(21.3kB -> 29.7kB: -8 +256)</code></summary>

```diff
@@ -280,8 +280,253 @@
 pub const MD_SGR_STRIKE: u32 = 9;
 
 /// Classify a run of text into semantic tokens (plain `text` when there is
 /// no profile).
+/// The token spans of the syntax regex's `find_iter` — a hand-rolled
+/// char-class scanner that produces the SAME byte-offset spans as
+/// `token_re_for(profile).find_iter(text)`, in the same alternation order
+/// (first match wins). The regex crate takes the SLOW NFA path on this
+/// alternation (the `\b` word boundaries + non-greedy block comments +
+/// ~12 alternatives defeat the DFA) — ~47µs/call, the whole classify cost.
+/// This scanner is ~ns/char: a ~50× cut. The color logic in
+/// `classify_tokens` runs unchanged on these spans (behavior-identical,
+/// golden-gated).
+fn syntax_token_spans(text: &str, profile: &LangProfile) -> Vec<(usize, usize)> {
+    let chars: Vec<(usize, char)> = text.char_indices().collect();
+    let n = chars.len();
+    let end_off = |i: usize| if i < n { chars[i].0 } else { text.len() };
+    let mut out = Vec::new();
+    let mut i = 0;
+    while i < n {
+        let start_off = chars[i].0;
+        let c = chars[i].1;
+        // Try the alternation in the TS's fixed order; first match wins.
+        // The `#`-comment and `/`-comment both scan to EOL — one merged arm.
+        let next = if (profile.hash_comment && c == '#')
+            || (profile.line_comment && c == '/' && i + 1 < n && chars[i + 1].1 == '/')
+        {
+            scan_to_eol(&chars, i)
+        } else if profile.block_comment && c == '/' && i + 1 < n && chars[i + 1].1 == '*' {
+            scan_block(&chars, i).unwrap_or(i + 1)
+        } else if c == 'r' {
+            scan_raw(&chars, i).unwrap_or_else(|| scan_ident(&chars, i))
+        } else if c == '"' {
+            scan_dstr(&chars, i)
+        } else if c == '\'' {
+            scan_sstr(&chars, i)
+        } else if c == '`' {
+            scan_bt(&chars, i)
+        } else if c == '0' && i + 1 < n && chars[i + 1].1 == 'x' {
+            // \b0x[0-9a-fA-F_]+\b. The leading \b is satisfied (a '0'
+            // start never follows a word char — idents consume those).
+            scan_hex(&chars, i + 2).unwrap_or_else(|| scan_num_or_other(&chars, i))
+        } else if c.is_ascii_digit() {
+            scan_num_or_other(&chars, i)
+        } else if c.is_ascii_alphabetic() || c == '_' {
+            scan_ident(&chars, i)
+        } else if c.is_whitespace() {
+            scan_ws(&chars, i)
+        } else {
+            i + 1 // RE_OTHER: one char (. does not match \n, but \n is ws)
+        };
+        out.push((start_off, end_off(next)));
+        i = next;
+    }
+    out
+}
+
+// `#[^\n]*` / `//[^\n]*` — to end of line (the char before the next `\n`).
+fn scan_to_eol(chars: &[(usize, char)], i: usize) -> usize {
+    let n = chars.len();
+    let mut j = i + 1;
+    while j < n && chars[j].1 != '\n' {
+        j += 1;
+    }
+    j
+}
+
+// `/*[\s\S]*?*/` — the FIRST `*/` (non-greedy). None if unterminated
+// (the regex requires the closing `*/`; unterminated → no block match).
+fn scan_block(chars: &[(usize, char)], i: usize) -> Option<usize> {
+    let n = chars.len();
+    let mut j = i + 2;
+    while j < n {
+        if chars[j].1 == '*' && j + 1 < n && chars[j + 1].1 == '/' {
+            return Some(j + 2);
+        }
+        j += 1;
+    }
+    None
+}
+
+// `r#*"(?:[^"\\]|\\.)*"#*` — the raw string. Opening `#*` is the run before
+// the `"`; trailing `#*` is an independent run after the closing `"`
+// (the regex does NOT tie the counts). None if malformed.
+fn scan_raw(chars: &[(usize, char)], i: usize) -> Option<usize> {
+    let n = chars.len();
+    let mut j = i + 1;
+    while j < n && chars[j].1 == '#' {
+        j += 1;
+    }
+    if j >= n || chars[j].1 != '"' {
+        return None;
+    }
+    j += 1;
+    while j < n && chars[j].1 != '"' {
+        // `\\.` skips one escaped char.
+        j += if chars[j].1 == '\\' { 2 } else { 1 };
+    }
+    if j >= n {
+        return None;
+    }
+    j += 1;
+    while j < n && chars[j].1 == '#' {
+        j += 1;
+    }
+    Some(j)
+}
+
+// `"(?:[^"\\\n]|\\.)*"` / `'...'` / `` `...` `` — to the closing quote,
+// no raw newline. The string ends at EOF if no closing quote (the regex
+// `*` allows no close — the `[...]*` matches to end and the `"` is…
+// actually required: the pattern is `"(?:[^"\\\n]|\\.)*"` — the trailing
+// `"` IS required. No close → no match → `.` for the quote char.
+fn scan_quoted(chars: &[(usize, char)], i: usize, quote: char) -> Option<usize> {
+    let n = chars.len();
+    let mut j = i + 1;
+    while j < n {
+        let c = chars[j].1;
+        if c == '\\' {
+            j += 2;
+        } else if c == quote {
+            return Some(j + 1);
+        } else if c == '\n' {
+            return None;
+        } else {
+            j += 1;
+        }
+    }
+    None
+}
+
+fn scan_dstr(chars: &[(usize, char)], i: usize) -> usize {
+    scan_quoted(chars, i, '"').unwrap_or(i + 1)
+}
+fn scan_sstr(chars: &[(usize, char)], i: usize) -> usize {
+    scan_quoted(chars, i, '\'').unwrap_or(i + 1)
+}
+fn scan_bt(chars: &[(usize, char)], i: usize) -> usize {
+    scan_quoted(chars, i, '`').unwrap_or(i + 1)
+}
+
+// `[0-9a-fA-F_]+` then `\b`: trailing word boundary. None if no hex digit
+// or the trailing char is a word char (the `+` needs ≥1 hex digit, and the
+// `\b` needs a non-word after — a trailing word char fails the whole hex).
+fn scan_hex(chars: &[(usize, char)], i: usize) -> Option<usize> {
+    let n = chars.len();
+    let mut j = i;
+    while j < n {
+        let c = chars[j].1;
+        if c.is_ascii_hexdigit() || c == '_' {
+            j += 1;
+        } else {
+            break;
+        }
+    }
+    if j == i {
+        return None; // `+` needs ≥1 hex digit
+    }
+    // trailing \b: next char non-word (or EOF).
+    if j < n && is_word_char(chars[j].1) {
+        return None;
+    }
+    Some(j)
+}
+
+// `\b\d[\d_]*(?:\.[\d_]+)?(?:[eE][+-]?\d+)?\b`. Scan the full greedy num
+// (digits, optional decimal, optional exponent), then verify the trailing
+// `\b`. If it fails, the regex backtracks: drop the exponent, then the
+// decimal, down to the bare digit run — the first drop whose end sits
+// before a non-word char wins. If even the bare digit run fails the
+// trailing `\b` (a word char immediately follows, e.g. `5x`), the whole
+// num fails → the single digit is `.` (RE_OTHER).
+fn scan_num_or_other(chars: &[(usize, char)], i: usize) -> usize {
+    let n = chars.len();
+    // bare digit run `\d[\d_]*`
+    let mut digits_end = i;
+    while digits_end < n {
+        let c = chars[digits_end].1;
+        if c.is_ascii_digit() || c == '_' {
+            digits_end += 1;
+        } else {
+            break;
+        }
+    }
+    // optional decimal `\.[\d_]+`
+    let mut after_dec = digits_end;
+    if digits_end < n && chars[digits_end].1 == '.' {
+        let mut j = digits_end + 1;
+        while j < n && (chars[j].1.is_ascii_digit() || chars[j].1 == '_') {
+            j += 1;
+        }
+        if j > digits_end + 1 {
+            after_dec = j;
+        }
+    }
+    // optional exponent `[eE][+-]?\d+`
+    let mut after_exp = after_dec;
+    if after_dec < n && (chars[after_dec].1 == 'e' || chars[after_dec].1 == 'E') {
+        let mut j = after_dec + 1;
+        if j < n && (chars[j].1 == '+' || chars[j].1 == '-') {
+            j += 1;
+        }
+        let start_digits = j;
+        while j < n && (chars[j].1.is_ascii_digit() || chars[j].1 == '_') {
+            j += 1;
+        }
+        if j > start_digits {
+            after_exp = j;
+        }
+    }
+    // Backtrack ladder (longest first): full, without exp, without decimal.
+    for &end in &[after_exp, after_dec, digits_end] {
+        let tail_ok = end >= n || !is_word_char(chars[end].1);
+        if tail_ok {
+            return end;
+        }
+    }
+    i + 1 // bare digit run followed by a word char → num fails → RE_OTHER `.`
+}
+
+// `[A-Za-z_][A-Za-z0-9_]*`
+fn scan_ident(chars: &[(usize, char)], i: usize) -> usize {
+    let n = chars.len();
+    let mut j = i + 1;
+    while j < n {
+        let c = chars[j].1;
+        if c.is_ascii_alphanumeric() || c == '_' {
+            j += 1;
+        } else {
+            break;
+        }
+    }
+    j
+}
+
+// `\s+` (Unicode whitespace, like the regex crate's `\s`).
+fn scan_ws(chars: &[(usize, char)], i: usize) -> usize {
+    let n = chars.len();
+    let mut j = i + 1;
+    while j < n && chars[j].1.is_whitespace() {
+        j += 1;
+    }
+    j
+}
+
+fn is_word_char(c: char) -> bool {
+    c.is_ascii_alphanumeric() || c == '_'
+}
+
 pub fn classify_tokens(text: &str, profile: Option<&LangProfile>) -> Vec<ClassifiedToken> {
     let Some(profile) = profile else {
         return vec![ClassifiedToken {
             color: "text".into(),

@@ -295,21 +540,24 @@
             sgr: None,
             text: text.into(),
         }];
     }
-    let re = token_re_for(profile);
-    let mut out: Vec<ClassifiedToken> = Vec::new();
+    // The hand-rolled scanner produces the same spans as the regex's
+    // find_iter (see `syntax_token_spans`) — the regex crate's NFA path
+    // on this alternation was the whole classify cost (~50× slower).
+    let spans = syntax_token_spans(text, profile);
+    let mut out: Vec<ClassifiedToken> = Vec::with_capacity(spans.len());
     let mut last = 0usize;
-    for m in re.find_iter(text) {
-        if m.start() > last {
+    for (start, end) in spans {
+        if start > last {
             out.push(ClassifiedToken {
                 color: "text".into(),
                 sgr: None,
-                text: text[last..m.start()].into(),
+                text: text[last..start].into(),
             });
         }
-        let tok = m.as_str();
-        let next = text[m.end()..].chars().next();
+        let tok = &text[start..end];
+        let next = text[end..].chars().next();
         let color = if (profile.hash_comment && tok.starts_with('#'))
             || tok.starts_with("//")
             || tok.starts_with("/*")
         {

@@ -350,9 +598,9 @@
             color: color.into(),
             sgr: None,
             text: tok.into(),
         });
-        last = m.end();
+        last = end;
     }
     if last < text.len() {
         out.push(ClassifiedToken {
             color: "text".into(),
```

</details>
