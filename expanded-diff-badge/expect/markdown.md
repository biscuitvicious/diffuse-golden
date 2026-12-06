### Diff Summary

**6 files changed**: **-73** deletions, **+78** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `crates/diffuse-tui/src/app/collapse.rs` | `8kB +69B` | -0 | +1 |
| `crates/diffuse-tui/src/view/status_layout.rs` | `16kB −0.7kB` | -29 | +11 |
| `crates/diffuse-tui/src/app/collapse/tests.rs` | `38kB +1.5kB` | -0 | +46 |
| `crates/diffuse-tui/src/app/render/ratatui.rs` | `15kB −288B` | -12 | +4 |
| `crates/diffuse-tui/src/view/header/status.rs` | `2.3kB −34B` | -2 | +1 |
| `crates/diffuse-tui/src/view/header/tests.rs` | `42kB −375B` | -30 | +15 |

<details open>
<summary><b>crates/diffuse-tui/src/app/collapse.rs</b> <code>(8kB +69B: -0 +1)</code></summary>

```diff
@@ -162,8 +162,9 @@
             return;
         }
         let total_mods = self.total_mod_rows();
         if total_mods == 0 {
+            self.expand_mods = Some(self.expand_mods != Some(true));
             return;
         }
 
         let cur_item = self.flat.get(self.row_idx).copied();
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/status_layout.rs</b> <code>(16kB −0.7kB: -29 +11)</code></summary>

```diff
@@ -57,17 +57,10 @@
     let mut trailing: Vec<(Cow<'_, str>, Color, bool)> = Vec::new();
 
     if ctx.raw_diff {
         trailing.push((Cow::Borrowed("raw diff"), p.status_bar_accent, true));
-    } else if !ctx.side_by_side && ctx.expanded_mods_count > 0 {
-        let label = if ctx.total_mods > 0 && ctx.expanded_mods_count == ctx.total_mods {
-            Cow::Borrowed("expanded mods")
-        } else if ctx.expanded_mods_count == 1 {
-            Cow::Borrowed("1 expanded mod")
-        } else {
-            Cow::Owned(format!("{} expanded mods", ctx.expanded_mods_count))
-        };
-        trailing.push((label, p.status_bar_accent, true));
+    } else if !ctx.side_by_side && ctx.expanded_diff {
+        trailing.push((Cow::Borrowed("expanded diff"), p.status_bar_accent, true));
     }
     if ctx.col_offset > 0 {
         trailing.push((
             Cow::Owned(format!("col {}+", ctx.col_offset)),

@@ -214,10 +207,9 @@
                 cur_hunk: 0,
                 total_hunks: 1,
                 raw_diff: false,
                 side_by_side: false,
-                expanded_mods_count: 0,
-                total_mods: 0,
+                expanded_diff: false,
                 col_offset: 0,
                 num_buffer: "",
                 common_prefix: None,
                 width,

@@ -398,34 +390,25 @@
         );
     }
 
     #[test]
-    fn test_status_bar_expanded_mods_badges() {
+    fn test_status_bar_expanded_diff_badge() {
         let (mut c, _file) = ctx(120, "short.rs");
-        c.total_mods = 3;
-        c.expanded_mods_count = 0;
+        c.expanded_diff = false;
         let layout = status_layout(&c);
-        assert!(!plain(&layout).contains("expanded mod"));
+        assert!(!plain(&layout).contains("expanded diff"));
 
-        c.expanded_mods_count = 1;
+        c.expanded_diff = true;
         let layout = status_layout(&c);
-        assert_eq!(plain(&layout), "1 expanded mod");
+        assert_eq!(plain(&layout), "expanded diff");
 
-        c.expanded_mods_count = 2;
-        let layout = status_layout(&c);
-        assert_eq!(plain(&layout), "2 expanded mods");
-
-        c.expanded_mods_count = 3;
-        let layout = status_layout(&c);
-        assert_eq!(plain(&layout), "expanded mods");
-
-        // When in raw mode, expanded mods badge is suppressed in favor of raw
+        // When in raw mode, expanded diff badge is suppressed in favor of raw
         // diff
         c.raw_diff = true;
         let layout = status_layout(&c);
         assert_eq!(plain(&layout), "raw diff");
 
-        // When in split mode, expanded mods badge is suppressed and split badge
+        // When in split mode, expanded diff badge is suppressed and split badge
         // is omitted
         c.raw_diff = false;
         c.side_by_side = true;
         let layout = status_layout(&c);

@@ -454,10 +437,9 @@
             cur_hunk: 0,
             total_hunks: 0,
             raw_diff: false,
             side_by_side: false,
-            expanded_mods_count: 0,
-            total_mods: 0,
+            expanded_diff: false,
             col_offset: 0,
             num_buffer: "",
             common_prefix: None,
             width,
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/collapse/tests.rs</b> <code>(38kB +1.5kB: -0 +46)</code></summary>

```diff
@@ -907,8 +907,54 @@
     assert_eq!(state.expanded_mods.len(), 0);
     assert_eq!(state.expand_mods, Some(false));
 }
 
+#[test]
+fn test_toggle_expand_all_mods_with_zero_mods_updates_flag_and_status_bar() {
+    // Add-only diff: zero modification rows (`total_mod_rows() == 0`).
+    let diff = "\
+diff --git a/added.rs b/added.rs
+new file mode 100644
+--- /dev/null
++++ b/added.rs
+@@ -0,0 +1,2 @@
++fn one() {}
++fn two() {}
+";
+    let mut state = AppState::new(
+        run_pipeline_full(diff, None, None, PipelineOptions::default()),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::dark(),
+    )
+    .with_side_by_side(false);
+
+    assert_eq!(state.total_mod_rows(), 0);
+    assert_eq!(state.expand_mods, Some(false));
+
+    let status_row = |s: &mut AppState| -> String {
+        let buf = s.render_to_buffer(100, 12);
+        (0..100).map(|x| buf[(x, 1)].symbol()).collect()
+    };
+
+    assert!(!status_row(&mut state).contains("expanded diff"));
+
+    // Pressing 'e' with zero mods must still enable global expand_mods and
+    // light up the status bar badge.
+    state.execute(TuiCommand::ToggleExpandAllMods);
+    assert_eq!(state.expand_mods, Some(true));
+    assert!(
+        status_row(&mut state).contains("expanded diff"),
+        "status bar must display 'expanded diff' when toggled on with zero mods: {}",
+        status_row(&mut state)
+    );
+
+    // Pressing 'e' again toggles it back off and clears the badge.
+    state.execute(TuiCommand::ToggleExpandAllMods);
+    assert_eq!(state.expand_mods, Some(false));
+    assert!(!status_row(&mut state).contains("expanded diff"));
+}
+
 #[test]
 fn test_with_expand_mods_and_raw_diff_toggle_preserves_option_bool() {
     let diff = r#"diff --git a/test.rs b/test.rs
 --- a/test.rs
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/render/ratatui.rs</b> <code>(15kB −288B: -12 +4)</code></summary>

```diff
@@ -49,11 +49,13 @@
         // never shifts diff rows. Emptiness is width-independent (see
         // `status_layout::segments_for`), so flags suffice for layout.
         // The empty state ("No diff to display.") lives in the bar itself
         // with no timeout, so zero files always shows the bar.
+        let expanded_diff = !self.is_side_by_side() && self.expand_mods == Some(true);
         let show_status = status_msg_owned.is_some()
             || self.is_streaming
             || self.raw_diff
+            || expanded_diff
             || self.col_offset > 0
             || !self.num_buffer.is_empty()
             || self.output.files.is_empty()
             || common_prefix.is_some_and(|p| !p.is_empty());

@@ -171,14 +173,9 @@
                     cur_hunk,
                     total_hunks: 0,
                     raw_diff: self.raw_diff,
                     side_by_side: self.is_side_by_side(),
-                    expanded_mods_count: if self.is_side_by_side() {
-                        0
-                    } else {
-                        self.expanded_mods.len()
-                    },
-                    total_mods: total_counts.mods,
+                    expanded_diff,
                     col_offset: self.col_offset,
                     num_buffer: &self.num_buffer,
                     common_prefix,
                     width: main_width,

@@ -310,14 +307,9 @@
                 cur_hunk,
                 total_hunks: file_ref.map_or(0, |fl| fl.hunks.len().max(1)),
                 raw_diff: self.raw_diff,
                 side_by_side: self.is_side_by_side(),
-                expanded_mods_count: if self.is_side_by_side() {
-                    0
-                } else {
-                    self.expanded_mods.len()
-                },
-                total_mods: total_counts.mods,
+                expanded_diff,
                 col_offset: self.col_offset,
                 num_buffer: &self.num_buffer,
                 common_prefix,
                 width: main_width,
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/header/status.rs</b> <code>(2.3kB −34B: -2 +1)</code></summary>

```diff
@@ -15,10 +15,9 @@
     pub cur_hunk: usize,
     pub total_hunks: usize,
     pub raw_diff: bool,
     pub side_by_side: bool,
-    pub expanded_mods_count: usize,
-    pub total_mods: usize,
+    pub expanded_diff: bool,
     pub col_offset: usize,
     pub num_buffer: &'a str,
     pub common_prefix: Option<&'a str>,
     pub width: usize,
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/header/tests.rs</b> <code>(42kB −375B: -30 +15)</code></summary>

```diff
@@ -20,10 +20,9 @@
         cur_hunk: 0,
         total_hunks: 3,
         raw_diff: false,
         side_by_side: false,
-        expanded_mods_count: 0,
-        total_mods: 0,
+        expanded_diff: false,
         col_offset: 0,
         num_buffer: "",
         common_prefix: Some("crates/diffuse-core/src/"),
         width: 100,

@@ -61,10 +60,9 @@
         cur_hunk: 0,
         total_hunks: 1,
         raw_diff: false,
         side_by_side: false,
-        expanded_mods_count: 0,
-        total_mods: 0,
+        expanded_diff: false,
         col_offset: 0,
         num_buffer: "",
         common_prefix: None,
         width: 80,

@@ -188,10 +186,9 @@
         cur_hunk: 0,
         total_hunks: 1,
         raw_diff: false,
         side_by_side: false,
-        expanded_mods_count: 0,
-        total_mods: 0,
+        expanded_diff: false,
         col_offset: 4,
         num_buffer: "12",
         common_prefix: Some("src/"),
         width: 80,

@@ -296,10 +293,9 @@
         cur_hunk: 0,
         total_hunks: 1,
         raw_diff: false,
         side_by_side: false,
-        expanded_mods_count: 0,
-        total_mods: 0,
+        expanded_diff: false,
         col_offset: 0,
         num_buffer: "",
         common_prefix: None,
         width: 80,

@@ -396,10 +392,9 @@
         cur_hunk: 0,
         total_hunks: 1,
         raw_diff: false,
         side_by_side: false,
-        expanded_mods_count: 0,
-        total_mods: 0,
+        expanded_diff: false,
         col_offset: 0,
         num_buffer: "",
         common_prefix: None,
         width: 80,

@@ -480,10 +475,9 @@
         cur_hunk: 0,
         total_hunks: 1,
         raw_diff: false,
         side_by_side: false,
-        expanded_mods_count: 0,
-        total_mods: 0,
+        expanded_diff: false,
         col_offset: 0,
         num_buffer: "",
         common_prefix: None,
         width: 80,

@@ -515,10 +509,9 @@
         cur_hunk: 0,
         total_hunks: 1,
         raw_diff: false,
         side_by_side: false,
-        expanded_mods_count: 0,
-        total_mods: 0,
+        expanded_diff: false,
         col_offset: 0,
         num_buffer: "",
         common_prefix: None,
         width: 80,

@@ -538,10 +531,9 @@
         cur_hunk: 0,
         total_hunks: 1,
         raw_diff: false,
         side_by_side: false,
-        expanded_mods_count: 0,
-        total_mods: 0,
+        expanded_diff: false,
         col_offset: 0,
         num_buffer: "",
         common_prefix: None,
         width: 80,

@@ -595,10 +587,9 @@
         cur_hunk: 0,
         total_hunks: 1,
         raw_diff: false,
         side_by_side: false,
-        expanded_mods_count: 0,
-        total_mods: 0,
+        expanded_diff: false,
         col_offset: 0,
         num_buffer: "",
         common_prefix: None,
         width: 80,

@@ -623,10 +614,9 @@
         cur_hunk: 0,
         total_hunks: 1,
         raw_diff: false,
         side_by_side: false,
-        expanded_mods_count: 0,
-        total_mods: 0,
+        expanded_diff: false,
         col_offset: 0,
         num_buffer: "",
         common_prefix: None,
         width: 80,

@@ -651,10 +641,9 @@
         cur_hunk: 0,
         total_hunks: 1,
         raw_diff: false,
         side_by_side: false,
-        expanded_mods_count: 0,
-        total_mods: 0,
+        expanded_diff: false,
         col_offset: 0,
         num_buffer: "",
         common_prefix: None,
         width: 80,

@@ -812,10 +801,9 @@
         cur_hunk: 0,
         total_hunks: 1,
         raw_diff: false,
         side_by_side: false,
-        expanded_mods_count: 0,
-        total_mods: 0,
+        expanded_diff: false,
         col_offset: 0,
         num_buffer: "",
         common_prefix: None,
         width: 120,

@@ -912,10 +900,9 @@
         cur_hunk: 0,
         total_hunks: 1,
         raw_diff: false,
         side_by_side: false,
-        expanded_mods_count: 0,
-        total_mods: 0,
+        expanded_diff: false,
         col_offset: 0,
         num_buffer: "",
         common_prefix: Some("crates/diffuse-tui/src/"),
         width: 120,

@@ -1203,10 +1190,9 @@
         cur_hunk: 0,
         total_hunks: 3,
         raw_diff: false,
         side_by_side: false,
-        expanded_mods_count: 0,
-        total_mods: 0,
+        expanded_diff: false,
         col_offset: 0,
         num_buffer: "",
         common_prefix: None,
         width: 120,

@@ -1266,10 +1252,9 @@
         cur_hunk: 0,
         total_hunks: 1,
         raw_diff: false,
         side_by_side: false,
-        expanded_mods_count: 0,
-        total_mods: 0,
+        expanded_diff: false,
         col_offset: 0,
         num_buffer: "",
         common_prefix: None,
         width,
```

</details>
