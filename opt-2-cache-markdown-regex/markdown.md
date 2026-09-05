### Diff Summary

**2 files changed**: **-6** deletions, **+14** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `src/collapse/mod.rs` | `36.2kB` | -1 | +1 |
| `src/syntax/mod.rs` | `20.1kB -> 20.5kB` | -5 | +13 |

<details open>
<summary><b>src/collapse/mod.rs</b> <code>(36.2kB: -1 +1)</code></summary>

```diff
@@ -367,10 +367,9 @@
                     // The old per-window LineTokens set `trimmed: ""`
                     // otherwise; replicate that (and skip the per-window
                     // String allocation in the common case).
                     let nt_trimmed = if nt_ids.is_empty() {
-                        win
-                            .iter()
+                        win.iter()
                             .map(|&ai| h.rows[ai].text.trim())
                             .collect::<Vec<_>>()
                             .join("\n")
                             .trim()
```

</details>

<details open>
<summary><b>src/syntax/mod.rs</b> <code>(20.1kB -> 20.5kB: -5 +13)</code></summary>

```diff
@@ -423,9 +423,15 @@
 /// `markdownTokens` ported): `#`-headings (the marker muted, the title
 /// accent + bold), inline code (syntax-string), `**bold**`, `*italic*`,
 /// `~~strike~~`, `[text](url)` — the SGR rides the token.
 pub fn markdown_tokens(text: &str) -> Vec<ClassifiedToken> {
-    let heading = Regex::new(r"^(#{1,6})(\s+)(.*)$").expect("the md heading");
+    // The md regexes are FIXED — compile ONCE (the classify runs per row /
+    // per merged fragment; a recompile per call was the classify's cost for
+    // the markdown corpus).
+    static HEADING: OnceLock<Regex> = OnceLock::new();
+    static MD_INLINE: OnceLock<Regex> = OnceLock::new();
+    let heading =
+        HEADING.get_or_init(|| Regex::new(r"^(#{1,6})(\s+)(.*)$").expect("the md heading"));
     if let Some(h) = heading.captures(text) {
         return vec![
             ClassifiedToken {
                 color: "muted".into(),

@@ -438,12 +444,14 @@
                 text: h[3].to_string(),
             },
         ];
     }
-    let re = Regex::new(
-        r"(`[^`\n]+`|~~[^~\n]+~~|\*\*[^*\n]+\*\*|\*[^*\s\n][^*\n]*\*|\[[^\]\n]+\]\([^)\n]+\))",
-    )
-    .expect("the md inline");
+    let re = MD_INLINE.get_or_init(|| {
+        Regex::new(
+            r"(`[^`\n]+`|~~[^~\n]+~~|\*\*[^*\n]+\*\*|\*[^*\s\n][^*\n]*\*|\[[^\]\n]+\]\([^)\n]+\))",
+        )
+        .expect("the md inline")
+    });
     let mut out: Vec<ClassifiedToken> = Vec::new();
     let mut last = 0usize;
     for m in re.find_iter(text) {
         if m.start() > last {
```

</details>
