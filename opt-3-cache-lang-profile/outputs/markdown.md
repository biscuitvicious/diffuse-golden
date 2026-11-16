### Diff Summary

**3 files changed**: **-8** deletions, **+24** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `src/bin_pipeline.rs` | `12kB −27B` | -3 | +3 |
| `src/syntax/mod.rs` | `21kB +0.8kB` | -3 | +19 |
| `src/syntax/tests.rs` | `2.6kB −2B` | -2 | +2 |

<details open>
<summary><b>src/bin_pipeline.rs</b> <code>(12kB −27B: -3 +3)</code></summary>

```diff
@@ -134,9 +134,9 @@
                 text: text.into(),
             }];
         }
         match region {
-            Some(rg) => classify_tokens(text, rg.lang.as_deref().and_then(lang_profile).as_ref()),
+            Some(rg) => classify_tokens(text, rg.lang.as_deref().and_then(lang_profile)),
             None => {
                 if profile.is_some_and(|p| p.markdown) {
                     markdown_tokens(text)
                 } else {

@@ -242,9 +242,9 @@
         }
         let counts = file_counts(f);
         // The fence regions: the file's syntax-region spans (generic — md's
         // ``` blocks, rust's doc-comment examples, ...).
-        let regions = fence_regions(&f.new_content, profile.as_ref());
+        let regions = fence_regions(&f.new_content, profile);
         let mut hunks_out = Vec::new();
         for h in &f.hunks {
             let mut rows_out = Vec::new();
             for r in &h.rows {

@@ -254,9 +254,9 @@
                     old_line: r.old_line,
                     text: r.text.clone(),
                     del_text: r.del_text.clone(),
                     spans: r.spans.clone().unwrap_or_default(),
-                    runs: colored_runs(r, profile.as_ref(), &regions),
+                    runs: colored_runs(r, profile, &regions),
                     wholesale: r.kind == RowKind::Mod && crate::merge::is_wholesale_mod(r),
                     moved: r.moved,
                     tail: r
                         .tail
```

</details>

<details open>
<summary><b>src/syntax/mod.rs</b> <code>(21kB +0.8kB: -3 +19)</code></summary>

```diff
@@ -51,9 +51,9 @@
 fn kw(set: &str) -> HashSet<String> {
     set.split_whitespace().map(String::from).collect()
 }
 
-pub fn lang_profile(ext: &str) -> Option<LangProfile> {
+pub fn lang_profile(ext: &str) -> Option<&'static LangProfile> {
     // Fence ids are LANGUAGE names (` ```rust `); the profiles are keyed by
     // the file EXTENSIONS (`rs`). Map the common aliases so a labeled fence
     // actually highlights.
     let ext = match ext {

@@ -176,9 +176,25 @@
             markdown: false,
         },
         _ => return None,
     };
-    Some(profile)
+    // The profile rebuilds a keyword HashSet + 2 regexes — and
+    // lang_profile is called PER ROW inside fence regions (classify_line
+    // / classify_frag resolve the region's language). Cache by the
+    // canonical ext: build once, leak the Box, hand out a 'static ref so
+    // no caller clones or rebuilds (the fence-region classify was the
+    // remaining classify cost).
+    static CACHE: std::sync::OnceLock<
+        std::sync::Mutex<std::collections::HashMap<String, &'static LangProfile>>,
+    > = std::sync::OnceLock::new();
+    let cache = CACHE.get_or_init(|| std::sync::Mutex::new(std::collections::HashMap::new()));
+    let mut guard = cache.lock().unwrap();
+    if let Some(p) = guard.get(ext) {
+        return Some(*p);
+    }
+    let boxed: &'static LangProfile = Box::leak(Box::new(profile));
+    guard.insert(ext.to_string(), boxed);
+    Some(boxed)
 }
 
 // Regex literal parts; the per-language alternation is composed from
 // `re.source` (regex escapes, no string-escaping pitfalls).

@@ -539,9 +555,9 @@
                         return out;
                     }
                     classify_tokens(text, Some(p))
                 }
-                _ => classify_tokens(text, profile.as_ref()),
+                _ => classify_tokens(text, profile),
             }
         }
         None => {
             if file_profile.is_some_and(|p| p.markdown) {
```

</details>

<details open>
<summary><b>src/syntax/tests.rs</b> <code>(2.6kB −2B: -2 +2)</code></summary>

```diff
@@ -30,9 +30,9 @@
 
 #[test]
 fn syntax_classification() {
     let rust = lang_profile("rs").unwrap();
-    let rs = Some(&rust);
+    let rs = Some(rust);
     assert!(has_color("fn main() {", rs, "31", "fn"), "fn keyword");
     assert!(
         has_color("let mut x = 42;", rs, "31", "let")
             && has_color("let mut x = 42;", rs, "31", "mut"),

@@ -62,9 +62,9 @@
         "fn still a keyword"
     );
     // Hash comments only for hashComment languages (python vs rust attrs).
     let py = lang_profile("py").unwrap();
-    let py_tokens = classify_tokens("# derive", Some(&py));
+    let py_tokens = classify_tokens("# derive", Some(py));
     assert!(
         py_tokens.iter().any(|t| t.color == "syntaxComment"),
         "py hash comment"
     );
```

</details>
