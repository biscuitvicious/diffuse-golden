### Diff Summary

**6 files changed**: **-11** deletions, **+139** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `crates/diffuse-tui/src/app/dispatch.rs` | `21kB` | -6 | +2 |
| `crates/diffuse-tui/src/app/geometry.rs` | `18kB ➞ 19kB` | -3 | +11 |
| `crates/diffuse-tui/src/app/geometry/tests.rs` | `14kB ➞ 15kB` | -0 | +26 |
| `crates/diffuse-tui/src/app/navigation.rs` | `18kB ➞ 19kB` | -2 | +8 |
| `crates/diffuse-tui/src/app/navigation/tests.rs` | `44kB ➞ 46kB` | -0 | +42 |
| `crates/diffuse-tui/src/event/tests.rs` | `28kB ➞ 29kB` | -0 | +50 |

<details open>
<summary><b>crates/diffuse-tui/src/app/dispatch.rs</b> <code>(21kB: -6 +2)</code></summary>

```diff
@@ -42,21 +42,17 @@
                     self.move_up_wrap();
                 }
             }
             TuiCommand::MouseScrollUp(n) => {
-                for _ in 0..n {
-                    self.move_up();
-                }
+                self.scroll_to_visual(self.scroll.saturating_sub(n));
             }
             TuiCommand::MoveDown(n) => {
                 for _ in 0..n {
                     self.move_down_wrap();
                 }
             }
             TuiCommand::MouseScrollDown(n) => {
-                for _ in 0..n {
-                    self.move_down();
-                }
+                self.scroll_to_visual(self.scroll + n);
             }
             TuiCommand::PageUp => self.page_up(),
             TuiCommand::PageDown => self.page_down(),
             TuiCommand::HalfPageUp => {
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/geometry.rs</b> <code>(18kB ➞ 19kB: -3 +11)</code></summary>

```diff
@@ -261,12 +261,19 @@
             span
         } else if scroll < header_vis {
             0
         } else if span >= 2 {
-            (1.0 + ((scroll - 1) as f64 / (max_scroll - 1) as f64) * (span - 2) as f64).floor()
-                as usize
+            let interior_min = header_vis;
+            let interior_max = max_scroll.saturating_sub(1);
+            if interior_max > interior_min {
+                let t = (scroll.saturating_sub(interior_min) as f64)
+                    / ((interior_max - interior_min) as f64);
+                1 + (t * (span - 2) as f64).round() as usize
-        } else {
+            } else {
-            ((scroll as f64 / max_scroll as f64) * span as f64).floor() as usize
+                1
+            }
+        } else {
+            0
         }
         .min(span);
         Some((thumb_offset, thumb_size))
     }
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/geometry/tests.rs</b> <code>(14kB ➞ 15kB: -0 +26)</code></summary>

```diff
@@ -350,8 +350,34 @@
         off_bottom + size_bottom,
         track_h,
         "final line in view must put thumb at the bottom"
     );
+    assert_eq!(
+        off_bottom - off_low,
+        1,
+        "scrolling 1 line up from bottom must move thumb by exactly 1 row, got jump from {off_bottom} to {off_low}"
+    );
+}
+
+#[test]
+fn test_scrollbar_thumb_large_content_smooth_at_bottom() {
+    let (track_h, vh, total) = (25, 20, 4000);
+    let max_scroll = total - vh;
+    let header_vis = 1;
+    let geom = |scroll: usize| {
+        AppState::scrollbar_thumb_for(track_h, vh, total, scroll, header_vis)
+            .expect("scrollbar must apply")
+    };
+
+    let (off_bottom, size) = geom(max_scroll);
+    assert_eq!(off_bottom + size, track_h);
+
+    let (off_prev, _) = geom(max_scroll - 1);
+    assert_eq!(
+        off_bottom - off_prev,
+        1,
+        "scrolling 1 line up in large file must move thumb by exactly 1 row, got jump from {off_bottom} to {off_prev}"
+    );
 }
 
 #[test]
 fn test_scrollbar_scroll_for_row_formula() {
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/navigation.rs</b> <code>(18kB ➞ 19kB: -2 +8)</code></summary>

```diff
@@ -387,9 +387,12 @@
         let geo = self.cached_geometry(self.last_content_width);
         let starts = geo.starts;
         let counts = geo.counts;
         let nav_counts = geo.nav_counts;
-        let top_vis = self.scroll;
+        let sticky =
+            self.sticky_header_info_from_layout(&starts, &geo.seg_counts, geo.content_width);
+        let sticky_count = sticky.map_or(0, |s| s.total_sticky_lines());
+        let top_vis = self.scroll + sticky_count;
 
         let mut target_row = self.row_idx;
         let mut target_vis_line = 0;
         for (i, &s) in starts.iter().enumerate() {

@@ -406,9 +409,12 @@
             // new top
             let max_rows = self.viewport_height.max(4);
             let step = ((max_rows * 2 + 3) / 6).max(1);
             self.scroll_to_visual(self.scroll.saturating_sub(step));
-            let new_top_vis = self.scroll;
+            let new_sticky =
+                self.sticky_header_info_from_layout(&starts, &geo.seg_counts, geo.content_width);
+            let new_sticky_count = new_sticky.map_or(0, |s| s.total_sticky_lines());
+            let new_top_vis = self.scroll + new_sticky_count;
             let mut new_target_row = self.row_idx;
             let mut new_target_vis_line = 0;
             for (i, &s) in starts.iter().enumerate() {
                 if s + counts[i] > new_top_vis {
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/navigation/tests.rs</b> <code>(44kB ➞ 46kB: -0 +42)</code></summary>

```diff
@@ -198,8 +198,50 @@
     state.page_up(); // scroll 1/3
     assert_eq!(state.scroll, raw_scroll);
 }
 
+#[test]
+fn test_page_up_with_sticky_header_scrolls_one_third() {
+    let mut lines = String::new();
+    let mut diff_lines = String::new();
+    for i in 1..=100 {
+        lines.push_str(&format!("line {i}\n"));
+        diff_lines.push_str(&format!("+line {i}\n"));
+    }
+    let diff = format!(
+        "diff --git a/a.rs b/a.rs\nindex 000..111 100644\n--- a/a.rs\n+++ b/a.rs\n@@ -0,0 +1,100 @@\n{diff_lines}"
+    );
+    let new_content = [("a.rs".to_string(), lines)].into_iter().collect();
+    let mut state = AppState::new(
+        run_pipeline_full(&diff, Some(new_content), None, PipelineOptions::default()),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
+    state.viewport_height = 20;
+    state.last_content_width = 80;
+
+    // Scroll down into content so sticky header is active (scroll = 30)
+    state.scroll_to_visual(30);
+    state.render_diff_viewport_lines(80, 20, 20);
+    assert_eq!(state.scroll, 30);
+
+    // Place cursor at the bottom of the viewport
+    state.page_down();
+    state.render_diff_viewport_lines(80, 20, 20);
+    assert_eq!(state.scroll, 30);
+
+    // 1st page_up moves cursor to first visible content line (under sticky headers)
+    state.page_up();
+    state.render_diff_viewport_lines(80, 20, 20);
+    assert_eq!(state.scroll, 30, "first page_up must not shift scroll");
+
+    // 2nd page_up must scroll 1/3 viewport (~7 lines), NOT just 1-2 lines
+    state.page_up();
+    state.render_diff_viewport_lines(80, 20, 20);
+    assert_eq!(state.scroll, 23, "second page_up must scroll 1/3 viewport");
+}
+
 #[test]
 fn test_goto_file_lands_on_banner_with_viewport_margin() {
     let mut lines1 = String::new();
     let mut lines2 = String::new();
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/event/tests.rs</b> <code>(28kB ➞ 29kB: -0 +50)</code></summary>

```diff
@@ -987,4 +987,54 @@
         Event::Key(KeyEvent::new(KeyCode::Char('T'), KeyModifiers::SHIFT)),
     );
     assert_eq!(s.theme, crate::render::DiffuseTheme::DEFAULT);
 }
+
+#[test]
+fn test_mouse_wheel_scroll_moves_viewport() {
+    let mut lines = String::new();
+    let mut diff_lines = String::new();
+    for i in 1..=50 {
+        lines.push_str(&format!("line {i}\n"));
+        diff_lines.push_str(&format!("+line {i}\n"));
+    }
+    let diff = format!(
+        "diff --git a/a.rs b/a.rs\nindex 000..111 100644\n--- a/a.rs\n+++ b/a.rs\n@@ -0,0 +1,50 @@\n{diff_lines}"
+    );
+    let new_content = [("a.rs".to_string(), lines)].into_iter().collect();
+    let mut s = AppState::new(
+        run_pipeline_full(&diff, Some(new_content), None, PipelineOptions::default()),
+        "test".into(),
+        unique_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
+    s.viewport_height = 10;
+    s.last_content_width = 80;
+    s.render_diff_viewport_lines(80, 10, 10);
+    assert_eq!(s.scroll, 0);
+
+    // ScrollDown should scroll viewport down by 3 lines
+    handle_event(
+        &mut s,
+        Event::Mouse(MouseEvent {
+            kind: MouseEventKind::ScrollDown,
+            column: 10,
+            row: 5,
+            modifiers: KeyModifiers::NONE,
+        }),
+    );
+    s.render_diff_viewport_lines(80, 10, 10);
+    assert_eq!(s.scroll, 3);
+
+    // ScrollUp should scroll viewport back up by 3 lines
+    handle_event(
+        &mut s,
+        Event::Mouse(MouseEvent {
+            kind: MouseEventKind::ScrollUp,
+            column: 10,
+            row: 5,
+            modifiers: KeyModifiers::NONE,
+        }),
+    );
+    s.render_diff_viewport_lines(80, 10, 10);
+    assert_eq!(s.scroll, 0);
+}
```

</details>
