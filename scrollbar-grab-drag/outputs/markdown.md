### Diff Summary

**7 files changed**: **-221** deletions, **+726** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `crates/diffuse-tui/src/app.rs` | `16kB` | -0 | +2 |
| `crates/diffuse-tui/src/app/dispatch.rs` | `21kB ➞ 24kB` | -172 | +259 |
| `crates/diffuse-tui/src/app/geometry.rs` | `19kB ➞ 22kB` | -22 | +106 |
| `crates/diffuse-tui/src/app/geometry/tests.rs` | `15kB ➞ 21kB` | -9 | +172 |
| `crates/diffuse-tui/src/app/tests.rs` | `169kB ➞ 174kB` | -14 | +173 |
| `crates/diffuse-tui/src/command.rs` | `1.6kB ➞ 1.8kB` | -2 | +10 |
| `crates/diffuse-tui/src/event.rs` | `14kB` | -2 | +4 |

<details open>
<summary><b>crates/diffuse-tui/src/app.rs</b> <code>(16kB: -0 +2)</code></summary>

```diff
@@ -84,8 +84,9 @@
     pub on_demand_rx: Option<mpsc::Receiver<(usize, OutputFile)>>,
     pub last_content_width: usize,
     pub terminal_width: usize,
     pub is_dragging_scrollbar: bool,
+    pub scrollbar_drag_grab: Option<usize>,
     pub last_viewport_start: usize,
     pub is_streaming: bool,
     pub commit_range: Option<String>,
     pub last_stream_activity: Option<Instant>,

@@ -185,8 +186,9 @@
             on_demand_rx: None,
             last_content_width: 80,
             terminal_width: 80,
             is_dragging_scrollbar: false,
+            scrollbar_drag_grab: None,
             last_viewport_start: 2,
             is_streaming: false,
             commit_range: None,
             last_stream_activity: None,
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/dispatch.rs</b> <code>(21kB ➞ 24kB: -172 +259)</code></summary>

```diff
@@ -41,18 +41,18 @@
                 for _ in 0..n {
                     self.move_up_wrap();
                 }
             }
-            TuiCommand::MouseScrollUp(n) => {
-                self.scroll_to_visual(self.scroll.saturating_sub(n));
+            TuiCommand::MouseScrollUp { n, row, col } => {
+                self.on_mouse_scroll(true, n, row, col);
             }
             TuiCommand::MoveDown(n) => {
                 for _ in 0..n {
                     self.move_down_wrap();
                 }
             }
-            TuiCommand::MouseScrollDown(n) => {
-                self.scroll_to_visual(self.scroll + n);
+            TuiCommand::MouseScrollDown { n, row, col } => {
+                self.on_mouse_scroll(false, n, row, col);
             }
             TuiCommand::PageUp => self.page_up(),
             TuiCommand::PageDown => self.page_down(),
             TuiCommand::HalfPageUp => {

@@ -221,31 +221,26 @@
                 // including alongside the header and ribbon rows.
                 let track_h = self.screen_height;
                 let is_on_scrollbar = col >= cw && row < track_h;
                 let in_viewport = row >= header_offset && row < header_offset + vh;
+                tracing::debug!(
+                    row,
+                    col,
+                    shift,
+                    cw,
+                    track_h,
+                    is_on_scrollbar,
+                    in_viewport,
+                    "MouseClick"
+                );
                 // Divider arrows stay clickable across the row's content
                 // columns via the divider hit-test below.
-                let scrollbar_seek = is_on_scrollbar;
-                if scrollbar_seek {
-                    // Click and drag share one exact mapping from pointer
-                    // row to scroll position.
-                    //
-                    // The scrollbar widget spans the full terminal height
-                    // (screen_height), but the viewport it represents is
-                    // only `vh` rows tall. The mapping must therefore use
-                    // the viewport-relative row and the viewport height so
-                    // the pointer position on the track corresponds to the
-                    // visible content area, not the full screen.
-                    self.is_dragging_scrollbar = true;
-                    let (_starts, _counts, _seg, total_vis) =
-                        self.cached_geometry_tuple(self.last_content_width);
-                    let max_scroll = total_vis.saturating_sub(vh);
-                    let row_relative = row.saturating_sub(header_offset);
-                    let target_vis = Self::scrollbar_scroll_for_row(vh, max_scroll, row_relative);
-                    tracing::debug!(row, col, target_vis, max_scroll, "scrollbar mousedown");
-                    self.scroll_to_visual(target_vis);
-                } else if in_viewport {
+                if is_on_scrollbar {
+                    self.on_scrollbar_click(row, col);
+                } else {
                     self.is_dragging_scrollbar = false;
+                    self.scrollbar_drag_grab = None;
+                    if in_viewport {
-                    let row_in_viewport = row - header_offset;
+                        let row_in_viewport = row - header_offset;
-                    let target_vis = self.viewport_row_to_visual(row_in_viewport);
+                        let target_vis = self.viewport_row_to_visual(row_in_viewport);
-                    let geo = self.cached_geometry(self.last_content_width);
+                        let geo = self.cached_geometry(self.last_content_width);
-                    let starts = &geo.starts;
+                        let starts = &geo.starts;

@@ -252,37 +247,37 @@
-                    let counts = &geo.counts;
-                    let nav_counts = &geo.nav_counts;
-                    let div_at: HashMap<usize, (usize, usize)> = if self.raw_diff {
-                        HashMap::new()
-                    } else {
-                        self.hunk_starts
-                            .iter()
-                            .map(|h| (h.flat, (h.file, h.hunk)))
-                            .collect()
-                    };
+                        let counts = &geo.counts;
+                        let nav_counts = &geo.nav_counts;
+                        let div_at: HashMap<usize, (usize, usize)> = if self.raw_diff {
+                            HashMap::new()
+                        } else {
+                            self.hunk_starts
+                                .iter()
+                                .map(|h| (h.flat, (h.file, h.hunk)))
+                                .collect()
+                        };
 
-                    for (i, &s) in starts.iter().enumerate() {
-                        if target_vis >= s && target_vis < s + counts[i] {
-                            let div_lines = if let Some(&(div_fi, div_hi)) = div_at.get(&i) {
-                                self.hunk_div_seg_count(div_fi, div_hi, cw)
-                            } else {
-                                0
-                            };
+                        for (i, &s) in starts.iter().enumerate() {
+                            if target_vis >= s && target_vis < s + counts[i] {
+                                let div_lines = if let Some(&(div_fi, div_hi)) = div_at.get(&i) {
+                                    self.hunk_div_seg_count(div_fi, div_hi, cw)
+                                } else {
+                                    0
+                                };
 
-                            if target_vis < s + div_lines
-                                && let Some(&(div_fi, div_hi)) = div_at.get(&i)
-                                && let Some(f) = self.output.files.get(div_fi)
-                                && let Some(hunk) = f.hunks.get(div_hi)
-                            {
-                                let hidden_gap = self.hunk_leading_gap(div_fi, div_hi);
-                                if hidden_gap > 0 {
-                                    // The divider may wrap across several
-                                    // visual segments on narrow screens;
-                                    // the
-                                    // hit area is the glyph's screen cells
-                                    // after wrapping.
-                                    let seg_off = target_vis - s;
-                                    let txt = hunk_divider_text(
-                                        crate::render::Badge {
-                                            idx: div_hi,
-                                            total: f.hunks.len(),
-                                        },
+                                if target_vis < s + div_lines
+                                    && let Some(&(div_fi, div_hi)) = div_at.get(&i)
+                                    && let Some(f) = self.output.files.get(div_fi)
+                                    && let Some(hunk) = f.hunks.get(div_hi)
+                                {
+                                    let hidden_gap = self.hunk_leading_gap(div_fi, div_hi);
+                                    if hidden_gap > 0 {
+                                        // The divider may wrap across several
+                                        // visual segments on narrow screens;
+                                        // the
+                                        // hit area is the glyph's screen cells
+                                        // after wrapping.
+                                        let seg_off = target_vis - s;
+                                        let txt = hunk_divider_text(
+                                            crate::render::Badge {
+                                                idx: div_hi,
+                                                total: f.hunks.len(),
+                                            },

@@ -289,10 +284,11 @@
-                                        hunk,
+                                            hunk,
-                                        hidden_gap,
+                                            hidden_gap,
-                                    );
+                                        );
 
-                                    let hit =
-                                        |pat: &str| wrapped_glyph_hit(&txt, pat, seg_off, col, cw);
+                                        let hit = |pat: &str| {
+                                            wrapped_glyph_hit(&txt, pat, seg_off, col, cw)
+                                        };
 
-                                    let mut handled = true;
+                                        let mut handled = true;
-                                    if div_hi == 0 && hit("▼") {
+                                        if div_hi == 0 && hit("▼") {
-                                        self.expand_hunk_above(div_fi, 0);
+                                            self.expand_hunk_above(div_fi, 0);

@@ -299,52 +295,52 @@
-                                    } else if div_hi > 0 && hit("⬍") {
-                                        self.expand_hunk_both(div_fi, div_hi - 1);
-                                    } else if div_hi > 0 && hit("▲") {
-                                        self.expand_hunk_below(div_fi, div_hi - 1);
-                                    } else if div_hi > 0 && hit("▼") {
-                                        self.expand_hunk_above(div_fi, div_hi);
-                                    } else {
-                                        handled = false;
-                                    }
-                                    if handled {
-                                        break;
-                                    }
-                                }
-                            }
+                                        } else if div_hi > 0 && hit("⬍") {
+                                            self.expand_hunk_both(div_fi, div_hi - 1);
+                                        } else if div_hi > 0 && hit("▲") {
+                                            self.expand_hunk_below(div_fi, div_hi - 1);
+                                        } else if div_hi > 0 && hit("▼") {
+                                            self.expand_hunk_above(div_fi, div_hi);
+                                        } else {
+                                            handled = false;
+                                        }
+                                        if handled {
+                                            break;
+                                        }
+                                    }
+                                }
 
-                            // Clicking the collapse/expand triangle on a file
-                            // header toggles the file — the click is swallowed
-                            // and does not select the row.
-                            if let Some(item) = self.flat.get(i)
-                                && item.is_file_header()
-                            {
-                                let is_binary = self
-                                    .output
-                                    .files
-                                    .get(item.file_idx)
-                                    .is_some_and(|f| f.is_binary);
-                                if !is_binary {
-                                    let seg_off = target_vis - s;
-                                    let eff_col = seg_off * cw + col;
-                                    let c = crate::view::diff_grid::FILE_HEADER_INDICATOR_COL;
-                                    let hit_indicator =
-                                        eff_col >= c.saturating_sub(1) && eff_col <= c + 1;
-                                    if hit_indicator {
-                                        let fi = item.file_idx;
-                                        self.execute(TuiCommand::ToggleCollapseFile(Some(fi)));
-                                        break;
-                                    }
-                                }
-                            }
+                                // Clicking the collapse/expand triangle on a file
+                                // header toggles the file — the click is swallowed
+                                // and does not select the row.
+                                if let Some(item) = self.flat.get(i)
+                                    && item.is_file_header()
+                                {
+                                    let is_binary = self
+                                        .output
+                                        .files
+                                        .get(item.file_idx)
+                                        .is_some_and(|f| f.is_binary);
+                                    if !is_binary {
+                                        let seg_off = target_vis - s;
+                                        let eff_col = seg_off * cw + col;
+                                        let c = crate::view::diff_grid::FILE_HEADER_INDICATOR_COL;
+                                        let hit_indicator =
+                                            eff_col >= c.saturating_sub(1) && eff_col <= c + 1;
+                                        if hit_indicator {
+                                            let fi = item.file_idx;
+                                            self.execute(TuiCommand::ToggleCollapseFile(Some(fi)));
+                                            break;
+                                        }
+                                    }
+                                }
 
-                            if let Some(item) = self.flat.get(i)
-                                && !self.raw_diff
-                                && item.is_bottom_gap_divider()
-                            {
-                                let seg_off = target_vis - s;
-                                let gap = self.hunk_trailing_gap(item.file_idx);
-                                let txt = crate::view::diff_grid::bottom_gap_divider_text(gap);
-                                if wrapped_glyph_hit(&txt, "▲", seg_off, col, cw) {
-                                    let last_hi = item.hunk_idx().unwrap_or(0);
-                                    self.expand_hunk_below(item.file_idx, last_hi);
-                                    break;
-                                }
+                                if let Some(item) = self.flat.get(i)
+                                    && !self.raw_diff
+                                    && item.is_bottom_gap_divider()
+                                {
+                                    let seg_off = target_vis - s;
+                                    let gap = self.hunk_trailing_gap(item.file_idx);
+                                    let txt = crate::view::diff_grid::bottom_gap_divider_text(gap);
+                                    if wrapped_glyph_hit(&txt, "▲", seg_off, col, cw) {
+                                        let last_hi = item.hunk_idx().unwrap_or(0);
+                                        self.expand_hunk_below(item.file_idx, last_hi);
+                                        break;
+                                    }

@@ -351,9 +347,10 @@
-                            }
+                                }
 
-                            let prev_row = self.row_idx;
+                                let prev_row = self.row_idx;
-                            self.row_idx = i;
+                                self.row_idx = i;
-                            self.vis_line = (target_vis - s).min(nav_counts[i].saturating_sub(1));
+                                self.vis_line =
+                                    (target_vis - s).min(nav_counts[i].saturating_sub(1));
 
-                            if shift {
+                                if shift {
-                                let pivot = self.sel_pivot.unwrap_or(prev_row);
+                                    let pivot = self.sel_pivot.unwrap_or(prev_row);
-                                self.anchor = Some(pivot);
+                                    self.anchor = Some(pivot);

@@ -360,8 +357,8 @@
-                                self.confirmed_sel = self.compute_selection();
-                                self.anchor = None;
-                            } else {
-                                self.anchor = None;
-                                self.confirmed_sel = None;
-                                self.sel_pivot = Some(i);
-                            }
-                            break;
+                                    self.confirmed_sel = self.compute_selection();
+                                    self.anchor = None;
+                                } else {
+                                    self.anchor = None;
+                                    self.confirmed_sel = None;
+                                    self.sel_pivot = Some(i);
+                                }
+                                break;

@@ -368,33 +365,20 @@
-                        }
+                            }
-                    }
+                        }
-                }
+                    }
-            }
+                }
+            }
             TuiCommand::MouseDrag { row, col: _, shift } => {
                 let header_offset = self.last_viewport_start;
                 let vh = self.viewport_height;
-                if self.is_dragging_scrollbar {
-                    // Same exact mapping as click-seek: pointer row to
-                    // scroll, no special cases.
-                    //
-                    // The scrollbar widget spans the full terminal height
-                    // (screen_height), but the viewport it represents is
-                    // only `vh` rows tall. The mapping must therefore use
-                    // the viewport-relative row and the viewport height so
-                    // the pointer position on the track corresponds to the
-                    // visible content area, not the full screen.
-                    let (_, _, _, total_vis) = self.cached_geometry_tuple(self.last_content_width);
-                    let max_scroll = total_vis.saturating_sub(vh);
-                    let row_relative = row.saturating_sub(header_offset);
-                    let target_vis = Self::scrollbar_scroll_for_row(vh, max_scroll, row_relative);
-                    tracing::debug!(
+                tracing::debug!(
-                        row,
+                    row,
-                        target_vis,
-                        max_scroll,
-                        prev_scroll = self.scroll,
-                        "scrollbar drag"
+                    shift,
+                    is_dragging_scrollbar = self.is_dragging_scrollbar,
+                    "MouseDrag"
-                    );
+                );
-                    self.scroll_to_visual(target_vis);
+                if self.is_dragging_scrollbar {
+                    self.on_scrollbar_drag(row);
                 } else if row >= header_offset && row < header_offset + vh {
                     let prev_row = self.row_idx;
                     if self.anchor.is_none() {
                         let pivot = if shift {

@@ -418,16 +402,119 @@
                         }
                     }
                 }
             }
-            TuiCommand::EndMouseDrag => {
+            TuiCommand::EndMouseDrag => self.on_mouse_drag_end(),
+        }
+    }
+
+    fn on_mouse_scroll(&mut self, up: bool, n: usize, row: usize, col: usize) {
+        let cw = self.last_content_width;
+        let track_h = self.screen_height;
+        let vh = self.viewport_height;
+        tracing::debug!(
+            up,
+            row,
+            col,
+            n,
+            is_dragging_scrollbar = self.is_dragging_scrollbar,
+            "on_mouse_scroll"
+        );
+        let (_, _, _, total_vis) = self.cached_geometry_tuple(cw);
+        let has_scrollbar = !self.raw_diff && total_vis > vh && vh > 2;
+        if has_scrollbar && col >= cw.saturating_sub(1) && row < track_h {
+            let step = Self::scrollbar_step(track_h, vh, total_vis, n);
+            if up {
+                self.scroll_to_visual(self.scroll + step);
+            } else {
+                self.scroll_to_visual(self.scroll.saturating_sub(step));
+            }
+        } else if up {
+            self.scroll_to_visual(self.scroll.saturating_sub(n));
+        } else {
+            self.scroll_to_visual(self.scroll + n);
+        }
+    }
+
+    fn on_scrollbar_click(&mut self, row: usize, col: usize) {
+        let cw = self.last_content_width;
+        let track_h = self.screen_height;
+        let vh = self.viewport_height;
+        self.is_dragging_scrollbar = true;
+        let (_starts, counts, _seg, total_vis) = self.cached_geometry_tuple(cw);
+        let header_vis = counts.first().copied().unwrap_or(1);
+        if let Some((thumb_off, thumb_size)) =
+            Self::scrollbar_thumb_for(track_h, vh, total_vis, self.scroll, header_vis)
+        {
+            if row >= thumb_off && row < thumb_off + thumb_size {
+                // Clicked directly on the thumb: preserve current scroll position
+                // and record the relative grab offset within the thumb.
+                self.scrollbar_drag_grab = Some(row - thumb_off);
+                tracing::debug!(
+                    row,
+                    col,
+                    thumb_off,
+                    thumb_size,
+                    grab = row - thumb_off,
+                    "scrollbar thumb grab (no snap)"
+                );
+            } else {
+                // Clicked on the track outside the thumb: snap immediately.
+                let target_vis =
+                    Self::scrollbar_scroll_for_row(track_h, vh, total_vis, header_vis, row);
+                tracing::debug!(row, col, target_vis, "scrollbar track seek");
+                self.scroll_to_visual(target_vis);
+                if let Some((new_off, new_size)) =
+                    Self::scrollbar_thumb_for(track_h, vh, total_vis, target_vis, header_vis)
+                {
+                    let grab = row.saturating_sub(new_off).min(new_size.saturating_sub(1));
+                    self.scrollbar_drag_grab = Some(grab);
+                } else {
+                    self.scrollbar_drag_grab = None;
+                }
+            }
+        } else {
+            let target_vis =
+                Self::scrollbar_scroll_for_row(track_h, vh, total_vis, header_vis, row);
+            tracing::debug!(row, col, target_vis, "scrollbar mousedown");
+            self.scroll_to_visual(target_vis);
+            self.scrollbar_drag_grab = None;
+        }
+    }
+
+    fn on_scrollbar_drag(&mut self, row: usize) {
+        let cw = self.last_content_width;
+        let track_h = self.screen_height;
+        let vh = self.viewport_height;
+        let (_, counts, _, total_vis) = self.cached_geometry_tuple(cw);
+        let header_vis = counts.first().copied().unwrap_or(1);
+        let target_vis = if let Some(grab) = self.scrollbar_drag_grab {
+            let target_offset = row.saturating_sub(grab);
+            Self::scrollbar_scroll_for_offset(track_h, vh, total_vis, header_vis, target_offset)
+        } else {
+            Self::scrollbar_scroll_for_row(track_h, vh, total_vis, header_vis, row)
+        };
+        tracing::debug!(
+            row,
+            target_vis,
+            grab = self.scrollbar_drag_grab,
+            prev_scroll = self.scroll,
+            "scrollbar drag"
+        );
+        self.scroll_to_visual(target_vis);
+    }
+
+    fn on_mouse_drag_end(&mut self) {
+        tracing::debug!(
+            is_dragging_scrollbar = self.is_dragging_scrollbar,
+            "EndMouseDrag"
+        );
-                self.is_dragging_scrollbar = false;
+        self.is_dragging_scrollbar = false;
+        self.scrollbar_drag_grab = None;
-                if let Some(anchor) = self.anchor {
+        if let Some(anchor) = self.anchor {
-                    if anchor != self.row_idx {
+            if anchor != self.row_idx {
-                        self.confirmed_sel = self.compute_selection();
+                self.confirmed_sel = self.compute_selection();
-                    }
+            }
-                    self.anchor = None;
+            self.anchor = None;
-                }
+        }
-            }
+    }
-        }
+}
-    }
-}
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/geometry.rs</b> <code>(19kB ➞ 22kB: -22 +106)</code></summary>

```diff
@@ -215,25 +215,59 @@
         let (starts, _, _, _) = self.visual_geometry(content_width);
         starts.get(hs.flat).copied()
     }
 
+    /// Minimum scrollbar thumb height as a fraction of track height.
+    pub const SCROLLBAR_MIN_PERCENT: f64 = 0.12;
+    /// Absolute floor for scrollbar thumb height in visual lines.
+    pub const SCROLLBAR_MIN_THUMB_LINES: usize = 2;
+
     /// Scrollbar thumb height for a track of height `track_h` over
     /// `total_vis_lines` visual lines with a `vh`-high viewport, or `None`
-    /// when no scrollbar applies. Minimum 2 rows.
+    /// when no scrollbar applies. Clamped to at least
+    /// [`Self::SCROLLBAR_MIN_PERCENT`] of the track height and at least
+    /// [`Self::SCROLLBAR_MIN_THUMB_LINES`].
     pub(crate) fn scrollbar_thumb_size(
         track_h: usize,
         vh: usize,
         total_vis_lines: usize,
     ) -> Option<usize> {
-        if track_h <= 2 || total_vis_lines <= vh {
+        if total_vis_lines <= vh {
+            return None;
+        }
+        let max_thumb = track_h.saturating_sub(1);
+        if max_thumb < Self::SCROLLBAR_MIN_THUMB_LINES {
             return None;
         }
-        let max_thumb = track_h.saturating_sub(1).max(2);
-        Some(
-            ((vh as f64 / total_vis_lines as f64) * track_h as f64)
-                .round()
-                .clamp(2.0, max_thumb as f64) as usize,
-        )
+        let min_thumb = ((track_h as f64 * Self::SCROLLBAR_MIN_PERCENT).round() as usize)
+            .clamp(Self::SCROLLBAR_MIN_THUMB_LINES, max_thumb);
+        let prop_thumb = ((vh as f64 / total_vis_lines as f64) * track_h as f64).round() as usize;
+        Some(prop_thumb.clamp(min_thumb, max_thumb))
+    }
+
+    /// Scroll delta per touch / wheel step on the scrollbar track.
+    ///
+    /// Computes the kinematic slope of the thumb travel range:
+    /// each event moves by `max_scroll / span`, so traversing the track
+    /// height in finger gestures navigates through the entire file at 1:1
+    /// physical speed. Clamped to at least `min_step`.
+    pub(crate) fn scrollbar_step(
+        track_h: usize,
+        vh: usize,
+        total_vis_lines: usize,
+        min_step: usize,
+    ) -> usize {
+        let max_scroll = total_vis_lines.saturating_sub(vh);
+        if max_scroll == 0 || track_h <= 1 {
+            return min_step;
+        }
+        let span =
+            if let Some(thumb_size) = Self::scrollbar_thumb_size(track_h, vh, total_vis_lines) {
+                track_h.saturating_sub(thumb_size).max(1)
+            } else {
+                track_h.max(1)
+            };
+        ((max_scroll + span / 2) / span).max(min_step)
     }
 
     /// Thumb `(offset, size)` for a scrollbar track of height `track_h`
     /// over `total_vis_lines` visual lines with a `vh`-high viewport at

@@ -266,9 +300,11 @@
             let interior_max = max_scroll.saturating_sub(1);
             if interior_max > interior_min {
                 let t = (scroll.saturating_sub(interior_min) as f64)
                     / ((interior_max - interior_min) as f64);
-                1 + (t * (span - 2) as f64).round() as usize
+                let num_buckets = span - 1;
+                let bucket = ((t * num_buckets as f64).floor() as usize).min(span - 2);
+                1 + bucket
             } else {
                 1
             }
         } else {

@@ -277,31 +313,77 @@
         .min(span);
         Some((thumb_offset, thumb_size))
     }
 
-    /// Scroll position for a scrollbar pointer at track row `row`: one
-    /// exact mapping used identically by click-seek and drag —
-    /// proportional throughout:
-    ///
-    /// ```text
-    /// scroll = round(clamp(row, 0, H−1) · max_scroll / (H−1))
-    /// ```
+    /// Scroll position for a target thumb offset in `0..=span`.
+    pub(crate) fn scrollbar_scroll_for_offset(
+        track_h: usize,
+        vh: usize,
+        total_vis_lines: usize,
+        header_vis: usize,
+        target_offset: usize,
+    ) -> usize {
+        let max_scroll = total_vis_lines.saturating_sub(vh);
+        if max_scroll == 0 || track_h <= 1 {
+            return 0;
+        }
+        let Some(thumb_size) = Self::scrollbar_thumb_size(track_h, vh, total_vis_lines) else {
+            return 0;
+        };
+        let span = track_h.saturating_sub(thumb_size);
+        if span == 0 || target_offset == 0 {
+            return 0;
+        }
+        if target_offset >= span {
+            return max_scroll;
+        }
+        let header_vis = header_vis.max(1);
+        let interior_min = header_vis;
+        let interior_max = max_scroll.saturating_sub(1);
+        if interior_max > interior_min {
+            let bucket = target_offset - 1;
+            let num_buckets = span - 1;
+            let t = (bucket as f64 + 0.5) / num_buckets as f64;
+            interior_min + (t * (interior_max - interior_min) as f64).round() as usize
+        } else {
+            interior_min
+        }
+    }
+
+    /// Scroll position for a scrollbar pointer at track row `row`: exact
+    /// invertible mapping used identically by click-seek and drag.
     ///
-    /// Pointer row 0 always yields scroll 0 and the last track row always
-    /// yields `max_scroll`; everything between is proportional with no
-    /// flats, so the thumb moves on every pointer row and never sticks or
-    /// snaps. The thumb follows through [`Self::scrollbar_thumb_for`],
-    /// whose endpoint pins make pointer extremes, scroll extremes, and
-    /// thumb extremes coincide exactly.
-    pub(crate) fn scrollbar_scroll_for_row(track_h: usize, max_scroll: usize, row: usize) -> usize {
+    /// Respects the physical travel range `span = track_h - thumb_size`,
+    /// ensuring that pointer row 0 yields scroll 0 (top of thumb at row 0),
+    /// pointer row 1 yields thumb offset 1, the penultimate row yields
+    /// `span - 1` (bottom of thumb at `track_h - 2`), and the last row
+    /// yields `max_scroll` (bottom of thumb at `track_h - 1`). The thumb
+    /// follows smoothly through [`Self::scrollbar_thumb_for`] with zero
+    /// edge snapping.
+    pub(crate) fn scrollbar_scroll_for_row(
+        track_h: usize,
+        vh: usize,
+        total_vis_lines: usize,
+        header_vis: usize,
+        row: usize,
+    ) -> usize {
+        let max_scroll = total_vis_lines.saturating_sub(vh);
         if max_scroll == 0 || track_h <= 1 {
             return 0;
         }
         if max_scroll == 1 {
+            return if row >= track_h / 2 { 1 } else { 0 };
+        }
+        let Some(thumb_size) = Self::scrollbar_thumb_size(track_h, vh, total_vis_lines) else {
+            return 0;
+        };
+        let span = track_h.saturating_sub(thumb_size);
+        if span == 0 {
             return 0;
         }
         let r = row.min(track_h - 1);
-        ((r as f64 / (track_h - 1) as f64) * max_scroll as f64).round() as usize
+        let target_offset = ((r as f64 / (track_h - 1) as f64) * span as f64).round() as usize;
+        Self::scrollbar_scroll_for_offset(track_h, vh, total_vis_lines, header_vis, target_offset)
     }
 
     /// Computes full visual layout mapping: starts, counts, `seg_counts`, and
     /// total visual lines. Always freshly computed; frame rendering should
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/geometry/tests.rs</b> <code>(15kB ➞ 21kB: -9 +172)</code></summary>

```diff
@@ -378,32 +378,172 @@
         "scrolling 1 line up in large file must move thumb by exactly 1 row, got jump from {off_bottom} to {off_prev}"
     );
 }
 
+#[test]
+fn test_scrollbar_thumb_minimum_twelve_percent() {
+    // Large document where proportional thumb would be < 1 row:
+    // thumb must occupy at least 12% of track height.
+    let size = AppState::scrollbar_thumb_size(25, 20, 4000).expect("scrollbar must apply");
+    assert_eq!(size, 3, "25-row track must have at least 3-row thumb (12%)");
+
+    let size_50 = AppState::scrollbar_thumb_size(50, 40, 10000).expect("scrollbar must apply");
+    assert_eq!(
+        size_50, 6,
+        "50-row track must have at least 6-row thumb (12%)"
+    );
+
+    // Short track clamps to at least 2 rows:
+    let size_short = AppState::scrollbar_thumb_size(8, 6, 1000).expect("scrollbar must apply");
+    assert!(
+        size_short >= 2,
+        "short track must have at least 2-row thumb"
+    );
+
+    // When content is small, proportional thumb > 12% is preserved:
+    let size_prop = AppState::scrollbar_thumb_size(25, 20, 25).expect("scrollbar must apply");
+    assert_eq!(
+        size_prop, 20,
+        "small document preserves proportional thumb size"
+    );
+
+    // Track too short to fit the minimum thumb plus 1 line of travel returns None:
+    assert!(AppState::scrollbar_thumb_size(2, 1, 10).is_none());
+
+    // Track of height 3 gives thumb of 2 rows (leaving 1 row room to travel):
+    assert_eq!(AppState::scrollbar_thumb_size(3, 2, 10), Some(2));
+}
+
 #[test]
 fn test_scrollbar_scroll_for_row_formula() {
     // Proportional core: row 0 yields 0, the last row yields max_scroll,
     // everything between is exact. Live-log scale: 2672-line content on
     // a 74-row track.
-    assert_eq!(AppState::scrollbar_scroll_for_row(74, 2672, 0), 0);
-    assert_eq!(AppState::scrollbar_scroll_for_row(74, 2672, 73), 2672);
-    assert_eq!(AppState::scrollbar_scroll_for_row(74, 2672, 1), 37);
-    assert_eq!(AppState::scrollbar_scroll_for_row(74, 2672, 72), 2672 - 37);
-    assert_eq!(AppState::scrollbar_scroll_for_row(74, 2672, 2), 73);
+    let (track_h, vh, total, header_vis) = (74, 50, 2722, 1);
+    let max_scroll = total - vh;
+    assert_eq!(
+        AppState::scrollbar_scroll_for_row(track_h, vh, total, header_vis, 0),
+        0
+    );
+    assert_eq!(
+        AppState::scrollbar_scroll_for_row(track_h, vh, total, header_vis, 73),
+        max_scroll
+    );
     // Pointer past the end clamps to the last row.
-    assert_eq!(AppState::scrollbar_scroll_for_row(74, 2672, 1000), 2672);
+    assert_eq!(
+        AppState::scrollbar_scroll_for_row(track_h, vh, total, header_vis, 1000),
+        max_scroll
+    );
     // Degenerate inputs yield 0, never divide by zero.
-    assert_eq!(AppState::scrollbar_scroll_for_row(74, 0, 5), 0);
-    assert_eq!(AppState::scrollbar_scroll_for_row(1, 100, 0), 0);
+    assert_eq!(AppState::scrollbar_scroll_for_row(74, 50, 50, 1, 5), 0);
+    assert_eq!(AppState::scrollbar_scroll_for_row(1, 1, 100, 1, 0), 0);
     // Monotone across the track.
     let mut prev = 0;
     for r in 1..74 {
-        let s = AppState::scrollbar_scroll_for_row(74, 2672, r);
+        let s = AppState::scrollbar_scroll_for_row(track_h, vh, total, header_vis, r);
         assert!(s >= prev, "mapping must not go backwards at row {r}");
         prev = s;
     }
 }
 
+#[test]
+fn test_scrollbar_scroll_for_row_no_edge_snapping() {
+    // 25-row screen, 20-row viewport, 1000 lines content.
+    let (track_h, vh, total, header_vis) = (25, 20, 1000, 1);
+    let max_scroll = total - vh;
+    let thumb_size = AppState::scrollbar_thumb_size(track_h, vh, total).unwrap();
+    let span = track_h - thumb_size;
+
+    // Row 0 (top track line) -> thumb at 0:
+    let s0 = AppState::scrollbar_scroll_for_row(track_h, vh, total, header_vis, 0);
+    assert_eq!(s0, 0);
+    let (off0, _) = AppState::scrollbar_thumb_for(track_h, vh, total, s0, header_vis).unwrap();
+    assert_eq!(off0, 0);
+
+    // Row 1 (one line down from top) -> thumb moves down by exactly 1 line to
+    // offset 1:
+    let s1 = AppState::scrollbar_scroll_for_row(track_h, vh, total, header_vis, 1);
+    let (off1, _) = AppState::scrollbar_thumb_for(track_h, vh, total, s1, header_vis).unwrap();
+    assert_eq!(
+        off1, 1,
+        "clicking 1 line down from top must yield offset 1, not 2"
+    );
+
+    // Penultimate row (one line up from bottom) -> thumb moves up by exactly 1
+    // line:
+    let s_pen = AppState::scrollbar_scroll_for_row(track_h, vh, total, header_vis, track_h - 2);
+    let (off_pen, _) =
+        AppState::scrollbar_thumb_for(track_h, vh, total, s_pen, header_vis).unwrap();
+    assert_eq!(
+        off_pen,
+        span - 1,
+        "clicking 1 line up from bottom must yield offset span - 1"
+    );
+
+    // Last row (bottom track line) -> thumb at bottom:
+    let s_last = AppState::scrollbar_scroll_for_row(track_h, vh, total, header_vis, track_h - 1);
+    assert_eq!(s_last, max_scroll);
+    let (off_last, _) =
+        AppState::scrollbar_thumb_for(track_h, vh, total, s_last, header_vis).unwrap();
+    assert_eq!(off_last, span);
+
+    // Every pointer row maps monotonically to thumb offsets with step at most 1:
+    let mut prev_off = 0;
+    for r in 0..track_h {
+        let s = AppState::scrollbar_scroll_for_row(track_h, vh, total, header_vis, r);
+        let (off, _) = AppState::scrollbar_thumb_for(track_h, vh, total, s, header_vis).unwrap();
+        assert!(off >= prev_off, "thumb must move monotonically, row {r}");
+        assert!(
+            off - prev_off <= 1,
+            "thumb step must never exceed 1 row, got jump from {prev_off} to {off} at row {r}"
+        );
+        prev_off = off;
+    }
+}
+
+#[test]
+fn test_scrollbar_scroll_wheel_smooth_on_small_screen() {
+    // Phone-sized terminal viewport (e.g. 25-row screen, 20-row viewport)
+    // with typical medium diff (e.g. 80 visual lines).
+    let (track_h, vh, total, header_vis) = (25, 20, 80, 1);
+    let max_scroll = total - vh;
+
+    // Scrolling down by 3 lines (standard mouse wheel tick):
+    let mut prev_off = 0;
+    for scroll in (0..=max_scroll).step_by(3) {
+        let (off, _) =
+            AppState::scrollbar_thumb_for(track_h, vh, total, scroll, header_vis).unwrap();
+        assert!(
+            off >= prev_off,
+            "thumb must move monotonically down, scroll {scroll}"
+        );
+        assert!(
+            off - prev_off <= 1,
+            "wheel tick must never jump by 2, got jump from {prev_off} to {off} at scroll {scroll}"
+        );
+        prev_off = off;
+    }
+
+    // Scrolling up by 3 lines from the bottom:
+    let (mut prev_up_off, _) =
+        AppState::scrollbar_thumb_for(track_h, vh, total, max_scroll, header_vis).unwrap();
+    let mut cur_scroll = max_scroll;
+    while cur_scroll > 0 {
+        cur_scroll = cur_scroll.saturating_sub(3);
+        let (off, _) =
+            AppState::scrollbar_thumb_for(track_h, vh, total, cur_scroll, header_vis).unwrap();
+        assert!(
+            off <= prev_up_off,
+            "thumb must move monotonically up, scroll {cur_scroll}"
+        );
+        assert!(
+            prev_up_off - off <= 1,
+            "wheel tick up must never jump by 2, got jump from {prev_up_off} to {off} at scroll {cur_scroll}"
+        );
+        prev_up_off = off;
+    }
+}
+
 #[test]
 fn test_wrapped_line_never_overflows_scrollbar_gutter() {
     let diff = r#"diff --git a/render.txt b/render.txt
 --- a/render.txt

@@ -459,4 +599,27 @@
             "frame row {i} must never exceed terminal width 50"
         );
     }
 }
+
+#[test]
+fn test_scrollbar_step_kinematic_scaling() {
+    // 1. Zero max scroll returns min_step
+    assert_eq!(AppState::scrollbar_step(24, 20, 20, 3), 3);
+    assert_eq!(AppState::scrollbar_step(24, 20, 15, 3), 3);
+
+    // 2. track_h <= 1 returns min_step
+    assert_eq!(AppState::scrollbar_step(1, 20, 100, 3), 3);
+    assert_eq!(AppState::scrollbar_step(0, 20, 100, 3), 3);
+
+    // 3. Medium diff: track_h=24, vh=20, total=100 -> thumb_size=3, span=21,
+    //    max_scroll=80 round(80 / 21) = 4
+    assert_eq!(AppState::scrollbar_step(24, 20, 100, 3), 4);
+
+    // 4. Large diff: track_h=24, vh=20, total=500 -> thumb_size=3, span=21,
+    //    max_scroll=480 round(480 / 21) = 23
+    assert_eq!(AppState::scrollbar_step(24, 20, 500, 3), 23);
+
+    // 5. Short diff with small max_scroll clamps to min_step: track_h=24, vh=20,
+    //    total=25 -> max_scroll=5, span=21, round(5/21)=0 -> clamped to 3
+    assert_eq!(AppState::scrollbar_step(24, 20, 25, 3), 3);
+}
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/tests.rs</b> <code>(169kB ➞ 174kB: -14 +173)</code></summary>

```diff
@@ -2133,27 +2133,28 @@
     );
     state.render_frame(80, 30);
     let vh = state.viewport_height;
     let track_h = state.screen_height;
-    let header_offset = state.last_viewport_start;
     state.scroll_to_visual(20);
     state.render_frame(80, 30);
     let scrolled = state.scroll;
     assert!(
         scrolled > 0,
         "must be scrolled into the interior, got {scrolled}"
     );
     let cw = state.last_content_width;
-    let (_, _, _, total) = state.visual_geometry(cw);
+    let (counts, _, _, total) = state.visual_geometry(cw);
+    let header_vis = counts.first().copied().unwrap_or(1);
     let max_scroll = total.saturating_sub(vh);
 
-    // Clicking the thumb row seeks exactly like a track click: the mapping
-    // uses the viewport-relative row and viewport height.
-    let thumb_row = header_offset + vh / 2;
-    let row_relative = thumb_row.saturating_sub(header_offset);
-    let want = AppState::scrollbar_scroll_for_row(vh, max_scroll, row_relative);
+    // Clicking the track seeks exactly according to the formula: the mapping
+    // uses the pointer row on the full-height scrollbar track.
+    let (thumb_off, _) = AppState::scrollbar_thumb_for(track_h, vh, total, scrolled, header_vis)
+        .expect("scrollbar must apply");
+    let track_row = if thumb_off > 2 { 1 } else { track_h - 2 };
+    let want = AppState::scrollbar_scroll_for_row(track_h, vh, total, header_vis, track_row);
     state.execute(TuiCommand::MouseClick {
-        row: thumb_row,
+        row: track_row,
         col: cw,
         shift: false,
     });
     assert!(

@@ -2161,9 +2162,9 @@
         "bar-column click must start a drag"
     );
     assert_eq!(
         state.scroll, want,
-        "bar-column click must seek to the pointer row"
+        "bar-column click on empty track must seek to the pointer row"
     );
 
     state.execute(TuiCommand::MouseClick {
         row: 0,

@@ -2182,8 +2183,89 @@
         "last row click must seek to max scroll"
     );
 }
 
+#[test]
+fn test_scrollbar_click_on_thumb_does_not_snap() {
+    let mut diff =
+        String::from("diff --git a/a.rs b/a.rs\n--- a/a.rs\n+++ b/a.rs\n@@ -1,1 +1,60 @@\n-old\n");
+    for i in 1..=60 {
+        diff.push_str(&format!("+line {i}\n"));
+    }
+    let out = run_pipeline_full(&diff, None, None, PipelineOptions::default());
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
+    state.render_frame(80, 30);
+    let vh = state.viewport_height;
+    let track_h = state.screen_height;
+    state.scroll_to_visual(20);
+    state.render_frame(80, 30);
+    let scrolled = state.scroll;
+    assert_eq!(scrolled, 20);
+    let cw = state.last_content_width;
+    let (counts, _, _, total) = state.visual_geometry(cw);
+    let header_vis = counts.first().copied().unwrap_or(1);
+    let (thumb_off, thumb_size) =
+        AppState::scrollbar_thumb_for(track_h, vh, total, scrolled, header_vis)
+            .expect("scrollbar must apply");
+    assert!(thumb_size >= 3, "need thumb size of at least 3 rows");
+
+    // Click near the bottom of the thumb (low on the thumb)
+    let click_row = thumb_off + thumb_size - 1;
+    state.execute(TuiCommand::MouseClick {
+        row: click_row,
+        col: cw,
+        shift: false,
+    });
+
+    assert!(
+        state.is_dragging_scrollbar,
+        "click must start scrollbar drag"
+    );
+    assert_eq!(
+        state.scrollbar_drag_grab,
+        Some(thumb_size - 1),
+        "grab offset must record distance from thumb top"
+    );
+    assert_eq!(
+        state.scroll, 20,
+        "clicking on the thumb must not adjust scroll position (no snap)"
+    );
+
+    // Dragging down by 1 row moves thumb by 1 offset
+    state.execute(TuiCommand::MouseDrag {
+        row: click_row + 1,
+        col: cw,
+        shift: false,
+    });
+    let want_offset = thumb_off + 1;
+    let want_scroll =
+        AppState::scrollbar_scroll_for_offset(track_h, vh, total, header_vis, want_offset);
+    assert_eq!(
+        state.scroll, want_scroll,
+        "dragging must move relative to grab offset"
+    );
+
+    // Releasing clears drag and grab state
+    state.execute(TuiCommand::EndMouseDrag);
+    assert!(!state.is_dragging_scrollbar);
+    assert_eq!(state.scrollbar_drag_grab, None);
+
+    // Clicking outside the thumb on the track (at top row 0) MUST snap immediately
+    assert!(thumb_off > 0);
+    state.execute(TuiCommand::MouseClick {
+        row: 0,
+        col: cw,
+        shift: false,
+    });
+    assert!(state.is_dragging_scrollbar);
+    assert_eq!(state.scroll, 0, "clicking on empty track must snap");
+}
+
 #[test]
 fn test_scrollbar_drag_follows_formula_monotonically() {
     // Dragging maps pointer rows to scrolls exactly, monotonically, with
     // exact extremes — no flats, no jumps.

@@ -2201,23 +2283,27 @@
     );
     state.render_frame(80, 24);
     let vh = state.viewport_height;
     let track_h = state.screen_height;
-    let header_offset = state.last_viewport_start;
     state.scroll_to_visual(20);
     state.render_frame(80, 24);
     assert!(state.scroll > 0, "must be scrolled into the interior");
     let cw = state.last_content_width;
-    let (_, _, _, total) = state.visual_geometry(cw);
+    let (counts, _, _, total) = state.visual_geometry(cw);
+    let header_vis = counts.first().copied().unwrap_or(1);
     let max_scroll = total.saturating_sub(vh);
     assert!(max_scroll >= track_h, "need room for a strict sweep");
 
+    let (thumb_off, _) =
+        AppState::scrollbar_thumb_for(track_h, vh, total, state.scroll, header_vis)
+            .expect("scrollbar must apply");
     state.execute(TuiCommand::MouseClick {
-        row: track_h / 2,
+        row: thumb_off,
         col: cw,
         shift: false,
     });
     assert!(state.is_dragging_scrollbar);
+    assert_eq!(state.scrollbar_drag_grab, Some(0));
 
     let mut prev = usize::MAX;
     let mut first = true;
     for r in 0..track_h {

@@ -2225,10 +2311,9 @@
             row: r,
             col: cw,
             shift: false,
         });
-        let row_relative = r.saturating_sub(header_offset);
-        let want = AppState::scrollbar_scroll_for_row(vh, max_scroll, row_relative);
+        let want = AppState::scrollbar_scroll_for_offset(track_h, vh, total, header_vis, r);
         assert_eq!(
             state.scroll, want,
             "drag to row {r} must follow the formula"
         );

@@ -2301,8 +2386,82 @@
         "last row must yield max scroll from any grab"
     );
 }
 
+#[test]
+fn test_scrollbar_touch_scroll_inverts_and_scales_speed() {
+    let mut diff =
+        String::from("diff --git a/a.rs b/a.rs\n--- a/a.rs\n+++ b/a.rs\n@@ -1,1 +1,100 @@\n-old\n");
+    for i in 1..=100 {
+        diff.push_str(&format!("+line {i}\n"));
+    }
+    let out = run_pipeline_full(&diff, None, None, PipelineOptions::default());
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
+    state.render_frame(50, 20);
+    let cw = state.last_content_width;
+    let track_h = state.screen_height;
+    let vh = state.viewport_height;
+    let (_, _, _, total_vis) = state.cached_geometry_tuple(cw);
+    let expected_step = AppState::scrollbar_step(track_h, vh, total_vis, 3);
+
+    assert_eq!(state.scroll, 0);
+
+    // In scrollbar column (col >= cw), MouseScrollUp (finger moving down on mobile
+    // touch) scrolls DOWN by the scaled track step:
+    state.execute(TuiCommand::MouseScrollUp {
+        n: 3,
+        row: 10,
+        col: cw,
+    });
+    assert_eq!(state.scroll, expected_step);
+
+    // In penultimate column (col == cw - 1), MouseScrollDown also operates the
+    // scrollbar during drag gestures:
+    state.execute(TuiCommand::MouseScrollDown {
+        n: 3,
+        row: 10,
+        col: cw.saturating_sub(1),
+    });
+    assert_eq!(state.scroll, 0);
+
+    // In content area further in (col < cw - 1), normal viewport scrolling applies:
+    state.execute(TuiCommand::MouseScrollDown {
+        n: 3,
+        row: 10,
+        col: cw.saturating_sub(2),
+    });
+    assert_eq!(state.scroll, 3);
+
+    // Tapping / clicking in the penultimate column (col == cw - 1) must NOT
+    // activate scrollbar dragging:
+    state.execute(TuiCommand::MouseClick {
+        row: 10,
+        col: cw.saturating_sub(1),
+        shift: false,
+    });
+    assert!(
+        !state.is_dragging_scrollbar,
+        "clicking penultimate column must not be treated as scrollbar"
+    );
+
+    // Tapping / clicking in the scrollbar column (col >= cw) DOES activate
+    // scrollbar:
+    state.execute(TuiCommand::MouseClick {
+        row: 10,
+        col: cw,
+        shift: false,
+    });
+    assert!(
+        state.is_dragging_scrollbar,
+        "clicking scrollbar column must activate scrollbar"
+    );
+}
+
 #[test]
 fn test_scrollbar_column_spans_full_height() {
     // The bar column must run the whole terminal height, including the
     // header and ribbon rows — not just the viewport.
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/command.rs</b> <code>(1.6kB ➞ 1.8kB: -2 +10)</code></summary>

```diff
@@ -70,10 +70,18 @@
         row: usize,
         col: usize,
         shift: bool,
     },
-    MouseScrollUp(usize),
-    MouseScrollDown(usize),
+    MouseScrollUp {
+        n: usize,
+        row: usize,
+        col: usize,
+    },
+    MouseScrollDown {
+        n: usize,
+        row: usize,
+        col: usize,
+    },
     MouseDrag {
         row: usize,
         col: usize,
         shift: bool,
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/event.rs</b> <code>(14kB: -2 +4)</code></summary>

```diff
@@ -324,14 +324,16 @@
     let col = mouse.column as usize;
     let row = mouse.row as usize;
     let shift = mouse.modifiers.contains(KeyModifiers::SHIFT);
 
+    tracing::debug!(kind = ?mouse.kind, row, col, shift, "tui raw mouse event");
+
     match mouse.kind {
         MouseEventKind::ScrollDown => {
-            state.execute(TuiCommand::MouseScrollDown(3));
+            state.execute(TuiCommand::MouseScrollDown { n: 3, row, col });
         }
         MouseEventKind::ScrollUp => {
-            state.execute(TuiCommand::MouseScrollUp(3));
+            state.execute(TuiCommand::MouseScrollUp { n: 3, row, col });
         }
         MouseEventKind::Down(MouseButton::Left) => {
             state.execute(TuiCommand::MouseClick { row, col, shift });
         }
```

</details>
