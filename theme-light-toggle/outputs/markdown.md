### Diff Summary

**42 files changed**: **-769** deletions, **+3236** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `Cargo.lock` | `60kB` | -0 | +2 |
| `README.md` | `13kB` | -1 | +5 |
| `crates/diffuse-render/Cargo.toml` | `491B ➞ 0.6kB` | -0 | +5 |
| `crates/diffuse-render/src/counts.rs` | `2.1kB ➞ 2.9kB` | -27 | +51 |
| `crates/diffuse-render/src/diff.rs` | `7kB` | -14 | +27 |
| `crates/diffuse-render/src/diff/tests.rs` | `9kB ➞ 10kB` | -5 | +28 |
| `crates/diffuse-render/src/row.rs` | `25kB ➞ 24kB` | -47 | +8 |
| `crates/diffuse-render/src/row/tests.rs` | `16kB ➞ 17kB` | -5 | +48 |
| `crates/diffuse-render/src/theme.rs` | `8kB ➞ 9kB` | -15 | +24 |
| `crates/diffuse-render/src/theme/detect.rs` | `added, 6kB` | -0 | +197 |
| `crates/diffuse-render/src/theme/palette.rs` | `10kB ➞ 21kB` | -18 | +295 |
| `crates/diffuse-render/src/theme/tests.rs` | `8kB ➞ 18kB` | -8 | +309 |
| `crates/diffuse-tui/src/actions/tests.rs` | `6kB` | -15 | +21 |
| `crates/diffuse-tui/src/app.rs` | `14kB` | -2 | +7 |
| `crates/diffuse-tui/src/app/collapse/tests.rs` | `23kB` | -5 | +32 |
| `crates/diffuse-tui/src/app/dispatch.rs` | `21kB` | -0 | +11 |
| `crates/diffuse-tui/src/app/flat/tests.rs` | `18kB` | -7 | +43 |
| `crates/diffuse-tui/src/app/geometry/tests.rs` | `13kB ➞ 14kB` | -6 | +37 |
| `crates/diffuse-tui/src/app/navigation/tests.rs` | `36kB ➞ 37kB` | -7 | +54 |
| `crates/diffuse-tui/src/app/notes/tests.rs` | `29kB ➞ 30kB` | -16 | +96 |
| `crates/diffuse-tui/src/app/render.rs` | `39kB ➞ 41kB` | -37 | +73 |
| `crates/diffuse-tui/src/app/selection/tests.rs` | `4kB ➞ 4.3kB` | -4 | +24 |
| `crates/diffuse-tui/src/app/sync/tests.rs` | `3.7kB ➞ 3.9kB` | -2 | +12 |
| `crates/diffuse-tui/src/app/tests.rs` | `141kB ➞ 148kB` | -97 | +481 |
| `crates/diffuse-tui/src/command.rs` | `1.5kB ➞ 1.6kB` | -0 | +2 |
| `crates/diffuse-tui/src/editor.rs` | `32kB` | -7 | +7 |
| `crates/diffuse-tui/src/editor/tests.rs` | `15kB` | -3 | +3 |
| `crates/diffuse-tui/src/event.rs` | `13kB` | -1 | +7 |
| `crates/diffuse-tui/src/event/tests.rs` | `26kB` | -5 | +14 |
| `crates/diffuse-tui/src/lib.rs` | `5kB` | -3 | +2 |
| `crates/diffuse-tui/src/view.rs` | `3.4kB ➞ 3.3kB` | -5 | +5 |
| `crates/diffuse-tui/src/view/diff_grid.rs` | `21kB ➞ 19kB` | -121 | +18 |
| `crates/diffuse-tui/src/view/diff_grid/tests.rs` | `25kB ➞ 27kB` | -36 | +165 |
| `crates/diffuse-tui/src/view/header.rs` | `18kB ➞ 20kB` | -77 | +121 |
| `crates/diffuse-tui/src/view/header/tests.rs` | `44kB ➞ 48kB` | -32 | +231 |
| `crates/diffuse-tui/src/view/modals.rs` | `30kB ➞ 32kB` | -77 | +135 |
| `crates/diffuse-tui/src/view/modals/tests.rs` | `23kB ➞ 24kB` | -17 | +46 |
| `crates/diffuse-tui/src/view/status_layout.rs` | `9kB ➞ 10kB` | -20 | +26 |
| `crates/diffuse-tui/tests/app_integration.rs` | `24kB ➞ 25kB` | -22 | +112 |
| `crates/diffuse/src/main.rs` | `31kB` | -5 | +7 |
| `crates/diffuse/src/main_tests.rs` | `3.8kB ➞ 4kB` | -0 | +3 |
| `plan/Light Theme & Automatic Terminal Mode Detection.md` | `added, 29kB` | -0 | +442 |

<details open>
<summary><b>Cargo.lock</b> <code>(60kB: -0 +2)</code></summary>

```diff
@@ -501,10 +501,12 @@
 [[package]]
 name = "diffuse-render"
 version = "0.1.0"
 dependencies = [
+ "crossterm",
  "diffuse-core",
  "diffuse-syntax",
+ "libc",
  "regex",
  "smallvec",
  "tracing",
  "unicode-segmentation",
```

</details>

<details open>
<summary><b>README.md</b> <code>(13kB: -1 +5)</code></summary>

```diff
@@ -144,10 +144,11 @@
 | `--jsonl` | Emit the token stream as JSON Lines |
 | `-m, --markdown` | Render GitHub-Flavored Markdown |
 | `--color <WHEN>` | ANSI colorization: `always`, `never`, or `auto` (default) |
 | `--no-color` | Disable ANSI colorization |
-| `--theme <NAME>` | Color theme (`default`, `dark`, `black`) |
+| `--theme <NAME>` | Color theme (`auto`, `default`/`dark`, `light`). Defaults to `auto` |
 | `-p, --pager`, `--no-tui` | Print the rendered diff and exit |
+
 | `--raw` | Flat red/green rendering without sub-line detail |
 | `-h, --help` | Print help |
 | `-V, --version` | Print version information |
 

@@ -200,11 +201,14 @@
 | `o` | Open the current file in `$EDITOR` |
 | `s` / `S` | Stage current hunk / current file |
 | `u` / `U` | Unstage current hunk / current file |
 | `x` / `X` | Discard current hunk / current file |
+| `t` | Toggle staged versus unstaged changes |
+| `T` | Toggle light versus dark theme |
 | `?` | Keybinding reference |
 | `q`, `Ctrl-c` | Quit; `Esc` dismisses dialogs and selections |
 
+
 ### 4.3. Review notes
 
 Notes drafted with `m` are persisted to a JSON notes database and
 reattached to their file locations on subsequent invocations. By default
```

</details>

<details open>
<summary><b>crates/diffuse-render/Cargo.toml</b> <code>(491B ➞ 0.6kB: -0 +5)</code></summary>

```diff
@@ -7,10 +7,15 @@
 
 [dependencies]
 diffuse-core = { workspace = true }
 diffuse-syntax = { workspace = true }
+crossterm = { workspace = true }
 regex = { workspace = true }
 smallvec = { workspace = true }
 unicode-segmentation = { workspace = true }
 unicode-width = { workspace = true }
 tracing = { workspace = true }
 yansi = { workspace = true }
+
+[target.'cfg(unix)'.dependencies]
+libc = "0.2"
+
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/counts.rs</b> <code>(2.1kB ➞ 2.9kB: -27 +51)</code></summary>

```diff
@@ -4,39 +4,45 @@
 //! printer alike.
 
 use smallvec::SmallVec;
 
-use crate::core::counts::{CountKind, FileCounts};
+use crate::{
+    core::counts::{CountKind, FileCounts},
+    theme::ThemePalette,
+};
+use yansi::Color;
 
-/// Highlight palette for mod-count segments by bucket.
-pub fn count_color(kind: CountKind) -> u8 {
+/// Highlight color for mod-count segments resolved from a [`ThemePalette`].
+#[must_use]
+pub fn count_color(kind: CountKind, palette: &ThemePalette) -> Color {
     match kind {
-        CountKind::Dels => 203,
-        CountKind::Adds => 120,
-        CountKind::Mods => 214,
-        CountKind::Movs => 147,
-        CountKind::Notes => 220,
+        CountKind::Dels => palette.count_dels,
+        CountKind::Adds => palette.count_adds,
+        CountKind::Mods => palette.count_mods,
+        CountKind::Movs => palette.count_movs,
+        CountKind::Notes => palette.count_notes,
     }
 }
 
 /// One display cell of the shared mod-count rendering: marker glyph, value,
 /// and bucket color.
+#[derive(Clone, Copy, Debug, PartialEq, Eq)]
 pub struct CountCell {
     pub marker: &'static str,
     pub value: usize,
-    pub color: u8,
+    pub color: Color,
 }
 
 /// Shared count cells: same segments, order, and colors everywhere counts
 /// render (status bars, file banners, pretty printer).
-pub fn count_cells(counts: &FileCounts) -> SmallVec<[CountCell; 5]> {
+pub fn count_cells(counts: &FileCounts, palette: &ThemePalette) -> SmallVec<[CountCell; 5]> {
     counts
         .segments()
         .iter()
         .map(|seg| CountCell {
             marker: seg.marker,
             value: seg.value,
-            color: count_color(seg.kind),
+            color: count_color(seg.kind, palette),
         })
         .collect()
 }
 

@@ -45,34 +51,52 @@
     use super::*;
 
     #[test]
     fn test_count_cells_order_and_colors() {
-        let cells = count_cells(&FileCounts {
-            dels: 7,
-            adds: 3,
-            mods: 1,
-            movs: 2,
-            notes: 4,
-        });
+        let palette = ThemePalette::default_palette();
+        let cells = count_cells(
+            &FileCounts {
+                dels: 7,
+                adds: 3,
+                mods: 1,
+                movs: 2,
+                notes: 4,
+            },
+            &palette,
+        );
         let texts: Vec<String> = cells
             .iter()
             .map(|c| format!("{}{}", c.marker, c.value))
             .collect();
         assert_eq!(texts, vec!["−7", "+3", "~1", "≈2", "💬4"]);
-        let colors: Vec<u8> = cells.iter().map(|c| c.color).collect();
-        assert_eq!(colors, vec![203, 120, 214, 147, 220]);
+        let colors: Vec<Color> = cells.iter().map(|c| c.color).collect();
+        assert_eq!(
+            colors,
+            vec![
+                palette.count_dels,
+                palette.count_adds,
+                palette.count_mods,
+                palette.count_movs,
+                palette.count_notes,
+            ]
+        );
     }
 
     #[test]
     fn test_count_cells_zero_counts_omitted() {
-        let cells = count_cells(&FileCounts {
-            dels: 0,
-            adds: 5,
-            mods: 0,
-            movs: 0,
-            notes: 0,
-        });
+        let palette = ThemePalette::default_palette();
+        let cells = count_cells(
+            &FileCounts {
+                dels: 0,
+                adds: 5,
+                mods: 0,
+                movs: 0,
+                notes: 0,
+            },
+            &palette,
+        );
         assert_eq!(cells.len(), 1);
         assert_eq!(cells[0].marker, "+");
         assert_eq!(cells[0].value, 5);
+        assert_eq!(cells[0].color, palette.count_adds);
     }
 }
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/diff.rs</b> <code>(7kB: -14 +27)</code></summary>

```diff
@@ -15,9 +15,9 @@
     counts::count_cells,
 };
 
 use super::{
-    row::{prefix_of, styled_prefix, write_raw_row_themed, write_row_segment},
+    row::{prefix_of, styled_prefix, write_raw_row, write_row_segment},
     theme::DiffuseTheme,
 };
 
 /// Format a file's header bar directly into an output buffer without

@@ -55,16 +55,18 @@
     )?;
     // Shared count cells: the same segments, order, and colors as the
     // status bar and the TUI banners (the ≈ mov count converges on the
     // shared 147; the gutter icon keeps its own color).
-    for (i, cell) in count_cells(counts).iter().enumerate() {
+    for (i, cell) in count_cells(counts, &theme.palette).iter().enumerate() {
         let sep = if i == 0 { "" } else { " " };
+        let fg = cell.color.fg_code();
         write!(
             out,
-            "{sep}\x1b[1m\x1b[38;5;{}m{}{}{FG_RESET}",
-            cell.color, cell.marker, cell.value
+            "{sep}\x1b[1m{fg}{}{}{FG_RESET}",
+            cell.marker, cell.value
         )?;
     }
+
     if counts.movs > 0 {
         write!(out, " moved")?;
     }
     if !status_suffix.is_empty() {

@@ -134,9 +136,11 @@
     let _ = write_file_header_bar(&mut out, file, badge, theme);
 
     let render_row = |r: &OutputRow, out: &mut String| {
         let pfx = if styled_prefixes {
-            styled_prefix(r.kind, r.mov_side, r.new_line, r.old_line, &r.runs, false)
+            styled_prefix(
+                r.kind, r.mov_side, r.new_line, r.old_line, &r.runs, false, theme,
+            )
         } else {
             let plain = prefix_of(r.kind, r.mov_side, r.new_line, r.old_line, &r.runs);
             format!("{plain} ")
         };

@@ -179,54 +183,62 @@
 
 /// Render complete pipeline output in raw mode: flat green/red text with no
 /// subword highlighting and no mod rows, equivalent to the TUI's `R` (raw diff)
 /// toggle.
-pub fn render_raw_pipeline_output(output: &PipelineOutput) -> String {
+pub fn render_raw_pipeline_output(output: &PipelineOutput, theme: &DiffuseTheme) -> String {
     let mut out = String::new();
     let total = output.files.len();
     for (fi, f) in output.files.iter().enumerate() {
-        out.push_str(&render_raw_file_diff(f, Some(Badge { idx: fi, total })));
+        out.push_str(&render_raw_file_diff(
+            f,
+            Some(Badge { idx: fi, total }),
+            theme,
+        ));
     }
     out.push_str("\x1b[0m");
     out
 }
 
 /// Render a single file's diff in raw mode: flat green/red text on default
 /// black background, colorized number gutter, only - and + rows (no mod rows),
 /// and `@@` hunk headers, equivalent to the TUI's `R` toggle.
-pub fn render_raw_file_diff(file: &OutputFile, badge: Option<Badge>) -> String {
+pub fn render_raw_file_diff(
+    file: &OutputFile,
+    badge: Option<Badge>,
+    theme: &DiffuseTheme,
+) -> String {
     let hunks = if !file.raw_hunks.is_empty() {
         &file.raw_hunks
     } else {
         &file.hunks
     };
     let total_rows: usize = hunks.iter().map(|h| h.rows.len() + 1).sum();
     let mut out = String::with_capacity(total_rows * 128 + 256);
 
-    let theme = DiffuseTheme::from_env();
-    let _ = write_file_header_bar(&mut out, file, badge, &theme);
+    let _ = write_file_header_bar(&mut out, file, badge, theme);
 
     for h in hunks {
         let sep_text = format!(
             "@@ -{},{} +{},{} @@",
             h.old_start, h.old_count, h.new_start, h.new_count
         );
-        let _ = write_raw_row_themed(
+        let _ = write_raw_row(
             &mut out,
             RowKind::Ctx,
             "",
             &sep_text,
             false,
             false,
             true,
-            &theme,
+            theme,
         );
         out.push('\n');
 
         for r in &h.rows {
-            let pfx = styled_prefix(r.kind, r.mov_side, r.new_line, r.old_line, &r.runs, true);
-            let _ =
-                write_raw_row_themed(&mut out, r.kind, &pfx, &r.text, false, false, true, &theme);
+            let pfx = styled_prefix(
+                r.kind, r.mov_side, r.new_line, r.old_line, &r.runs, true, theme,
+            );
+            let _ = write_raw_row(&mut out, r.kind, &pfx, &r.text, false, false, true, theme);
             out.push('\n');
         }
     }
 
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/diff/tests.rs</b> <code>(9kB ➞ 10kB: -5 +28)</code></summary>

```diff
@@ -38,9 +38,9 @@
         Some(new_content),
         Some(old_content),
         PipelineOptions::default(),
     );
-    let rendered = render_raw_pipeline_output(&out);
+    let rendered = render_raw_pipeline_output(&out, &DiffuseTheme::DEFAULT);
     assert!(rendered.ends_with("\x1b[0m"));
     assert!(rendered.contains("a.txt"));
     // Must contain @@ hunk header
     assert!(rendered.contains("@@ -1,2 +1,2 @@"));

@@ -58,9 +58,9 @@
     let mut file_fallback = out.files[0].clone();
     file_fallback.raw_hunks.clear();
     file_fallback.counts.mods = 1;
     file_fallback.counts.movs = 1;
-    let single_raw = render_raw_file_diff(&file_fallback, None);
+    let single_raw = render_raw_file_diff(&file_fallback, None, &DiffuseTheme::DEFAULT);
     assert!(single_raw.contains("~1"));
     assert!(single_raw.contains("moved"));
     assert!(single_raw.contains("@@ -1,2 +1,2 @@"));
 }

@@ -94,9 +94,9 @@
         crate::ansi::strip_ansi(&visual).contains("src/old.rs -> new.rs (renamed, 0B)"),
         "zero counts omitted, status parens follow the path: {visual:?}"
     );
 
-    let raw = render_raw_file_diff(&file, None);
+    let raw = render_raw_file_diff(&file, None, &DiffuseTheme::DEFAULT);
     assert!(
         crate::ansi::strip_ansi(&raw).contains("src/old.rs -> new.rs (renamed, 0B)"),
         "zero counts omitted, status parens follow the path: {raw:?}"
     );

@@ -123,9 +123,9 @@
         !rendered.contains("0 note"),
         "styled render must not show '0 notes' when there are no notes"
     );
     // Raw render: same requirement.
-    let raw = render_raw_file_diff(&out.files[0], None);
+    let raw = render_raw_file_diff(&out.files[0], None, &DiffuseTheme::DEFAULT);
     assert!(
         !raw.contains("0 note"),
         "raw render must not show '0 notes' when there are no notes"
     );

@@ -169,9 +169,9 @@
     assert!(
         rendered.contains("1 note"),
         "styled render must show '1 note' when there is 1 note"
     );
-    let raw = render_raw_file_diff(&file, None);
+    let raw = render_raw_file_diff(&file, None, &DiffuseTheme::DEFAULT);
     assert!(
         raw.contains("1 note"),
         "raw render must show '1 note' when there is 1 note"
     );

@@ -261,4 +261,27 @@
             "each diff line must reset background/SGR at end of line to prevent margin color bleeding, but got: {line:?}"
         );
     }
 }
+
+#[test]
+fn test_render_file_diff_light_theme() {
+    let diff = "diff --git a/a.txt b/a.txt\n--- a/a.txt\n+++ b/a.txt\n@@ -1,2 +1,2 @@\n-old line\n+new line\n";
+    let new_content = [("a.txt".to_string(), "new line\n".to_string())]
+        .into_iter()
+        .collect();
+    let old_content = [("a.txt".to_string(), "old line\n".to_string())]
+        .into_iter()
+        .collect();
+    let out = crate::core::pipeline::run_pipeline_full(
+        diff,
+        Some(new_content),
+        Some(old_content),
+        PipelineOptions::default(),
+    );
+    let rendered_dark = render_file_diff(&out.files[0], None, &DiffuseTheme::DEFAULT, true);
+    let rendered_light = render_file_diff(&out.files[0], None, &DiffuseTheme::LIGHT, true);
+
+    assert_ne!(rendered_dark, rendered_light);
+    assert!(rendered_light.contains("48;2;"));
+    assert!(rendered_light.contains("235;238;242"));
+}
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/row.rs</b> <code>(25kB ➞ 24kB: -47 +8)</code></summary>

```diff
@@ -96,9 +96,9 @@
 }
 
 /// Generate styled ANSI 6-character prefix gutter with color highlights and
 /// theme support.
-pub fn styled_prefix_themed(
+pub fn styled_prefix(
     kind: RowKind,
     mov_side: Option<crate::core::wire::MovSide>,
     new_line: Option<u32>,
     old_line: Option<u32>,

@@ -161,28 +161,8 @@
         }
     }
 }
 
-/// Generate styled ANSI 6-character prefix gutter with color highlights.
-pub fn styled_prefix(
-    kind: RowKind,
-    mov_side: Option<crate::core::wire::MovSide>,
-    new_line: Option<u32>,
-    old_line: Option<u32>,
-    runs: &[OutputRun],
-    in_hunk: bool,
-) -> String {
-    styled_prefix_themed(
-        kind,
-        mov_side,
-        new_line,
-        old_line,
-        runs,
-        in_hunk,
-        &DiffuseTheme::from_env(),
-    )
-}
-
 /// Extract display text of a row considering word diff and column offset.
 pub fn display_text(
     text: &str,
     del_text: Option<&str>,

@@ -712,9 +692,9 @@
 
 /// Write a row in the raw unified-diff representation with theme support
 /// directly to a buffer.
 #[allow(clippy::too_many_arguments)]
-pub fn write_raw_row_themed<W: Write>(
+pub fn write_raw_row<W: Write>(
     out: &mut W,
     kind: RowKind,
     prefix: &str,
     text: &str,

@@ -786,10 +766,13 @@
     }
     out.write_str("\x1b[39m\x1b[22m")
 }
 
-/// Render a row in the raw unified-diff representation with theme support.
-pub fn render_raw_row_themed(
+/// Render a row in the raw unified-diff representation with theme support:
+/// the 6-character line-number gutter plus the line text in flat
+/// green/red/muted text color on a default black background (or cursor/band
+/// background when selected).
+pub fn render_raw_row(
     kind: RowKind,
     prefix: &str,
     text: &str,
     selected: bool,

@@ -797,9 +780,9 @@
     highlight_trailing: bool,
     theme: &DiffuseTheme,
 ) -> String {
     let mut out = String::with_capacity(text.len() + 64);
-    let _ = write_raw_row_themed(
+    let _ = write_raw_row(
         &mut out,
         kind,
         prefix,
         text,

@@ -810,28 +793,6 @@
     );
     out
 }
 
-/// Render a row in the raw unified-diff representation: the 6-character
-/// line-number gutter plus the line text in flat green/red/muted text color
-/// on a default black background (or cursor/band background when selected).
-pub fn render_raw_row(
-    kind: RowKind,
-    prefix: &str,
-    text: &str,
-    selected: bool,
-    band: bool,
-    highlight_trailing: bool,
-) -> String {
-    render_raw_row_themed(
-        kind,
-        prefix,
-        text,
-        selected,
-        band,
-        highlight_trailing,
-        &DiffuseTheme::from_env(),
-    )
-}
-
 #[cfg(test)]
 mod tests;
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/row/tests.rs</b> <code>(16kB ➞ 17kB: -5 +48)</code></summary>

```diff
@@ -233,24 +233,58 @@
 }
 
 #[test]
 fn test_render_raw_row_colors() {
-    let add = render_raw_row(RowKind::Add, "  42 + ", "added_line", false, false, true);
+    let theme = DiffuseTheme::DEFAULT;
+    let add = render_raw_row(
+        RowKind::Add,
+        "  42 + ",
+        "added_line",
+        false,
+        false,
+        true,
+        &theme,
+    );
     assert!(add.contains("  42 + "));
     assert!(add.contains("\x1b[38;5;120madded_line"));
 
-    let del = render_raw_row(RowKind::Del, "  41 - ", "deleted_line", false, false, true);
+    let del = render_raw_row(
+        RowKind::Del,
+        "  41 - ",
+        "deleted_line",
+        false,
+        false,
+        true,
+        &theme,
+    );
     assert!(del.contains("  41 - "));
     assert!(del.contains("\x1b[38;5;203mdeleted_line"));
 
-    let ctx = render_raw_row(RowKind::Ctx, "  40   ", "context_line", false, false, true);
+    let ctx = render_raw_row(
+        RowKind::Ctx,
+        "  40   ",
+        "context_line",
+        false,
+        false,
+        true,
+        &theme,
+    );
     assert!(ctx.contains("  40   "));
     assert!(ctx.contains("context_line"));
 }
 
 #[test]
 fn test_render_raw_row_trailing_whitespace() {
-    let add_trailing = render_raw_row(RowKind::Add, "  42 + ", "let x = 1;   ", false, false, true);
+    let theme = DiffuseTheme::DEFAULT;
+    let add_trailing = render_raw_row(
+        RowKind::Add,
+        "  42 + ",
+        "let x = 1;   ",
+        false,
+        false,
+        true,
+        &theme,
+    );
     assert!(add_trailing.contains("  42 + "));
     assert!(add_trailing.contains("\x1b[38;5;120mlet x = 1;"));
     // add_fill_bg is Rgb(26,84,44) and add_gutter_num is Fixed(120)
     assert!(

@@ -270,15 +304,24 @@
         "let x = 1;   ",
         false,
         false,
         false,
+        &theme,
     );
     assert!(
         !add_wrapped_intermediate.contains("\x1b[48;2;30;96;50m"),
         "intermediate wrapped segments must not highlight spaces at wrap boundary"
     );
 
-    let del_trailing = render_raw_row(RowKind::Del, "  41 - ", "foo();  ", false, false, true);
+    let del_trailing = render_raw_row(
+        RowKind::Del,
+        "  41 - ",
+        "foo();  ",
+        false,
+        false,
+        true,
+        &theme,
+    );
     assert!(del_trailing.contains("  41 - "));
     assert!(del_trailing.contains("\x1b[38;5;203mfoo();"));
     // del_cursor_bg is Rgb(68,24,26), del_gutter_num is Fixed(203)
     assert!(
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/theme.rs</b> <code>(8kB ➞ 9kB: -15 +24)</code></summary>

```diff
@@ -5,8 +5,11 @@
 
 pub mod palette;
 pub use palette::*;
 
+pub mod detect;
+pub use detect::*;
+
 pub use crate::ansi::{
     Color, ColorExt, FG_RESET, Style, decode_sgr, encode_sgr, sgr_off, sgr_on_str, strip_ansi,
 };
 

@@ -96,8 +99,13 @@
         name: "default",
         palette: ThemePalette::default_palette(),
     };
 
+    pub const LIGHT: Self = Self {
+        name: "light",
+        palette: ThemePalette::light_palette(),
+    };
+
     /// Get the row background and icon style for the specified diff row kind
     /// under this theme.
     #[must_use]
     pub fn row_style(&self, kind: diffuse_core::parse::RowKind) -> RowStyle {

@@ -251,39 +259,39 @@
     pub fn fallback_color(&self, name: &str) -> Option<Color> {
         self.palette.named_color(name)
     }
 
-    pub fn fallback_named_color(name: &str) -> Option<&'static str> {
-        match name {
-            "toolDiffAdded" => Some("\x1b[38;5;120m"),
-            "toolDiffRemoved" => Some("\x1b[38;5;203m"),
-            "toolDiffContext" | "muted" => Some("\x1b[38;5;243m"),
-            "warning" | "note" => Some("\x1b[38;5;220m"),
-            "note_tint_bg" => Some("\x1b[48;2;76;64;20m"),
-            "border" => Some("\x1b[38;5;243m"),
-            _ => None,
+    /// Automatically detect the theme based on the terminal's background mode.
+    /// Falls back to `DiffuseTheme::DEFAULT` when detection is unavailable.
+    #[must_use]
+    pub fn auto_detect() -> Self {
+        match detect_terminal_mode() {
+            Some(TerminalMode::Light) => Self::LIGHT,
+            Some(TerminalMode::Dark) | None => Self::DEFAULT,
         }
     }
 
-    /// Resolve a theme by name (`"default"`, `"dark"`, `"black"`).
+    /// Resolve a theme by name (`"default"`, `"dark"`, `"black"`, `"light"`,
+    /// `"white"`, `"auto"`).
     #[must_use]
     pub fn from_name(name: &str) -> Option<Self> {
         match name.trim().to_lowercase().as_str() {
             "default" | "dark" | "black" => Some(Self::DEFAULT),
+            "light" | "white" => Some(Self::LIGHT),
+            "auto" => Some(Self::auto_detect()),
             _ => None,
         }
     }
 
     /// Resolve the active theme from the `DIFFUSE_THEME` environment variable,
-    /// falling back to `default` if unset or invalid.
+    /// falling back to automated detection if unset or `auto`, and defaulting
+    /// to `default` if invalid.
     #[must_use]
     pub fn from_env() -> Self {
-        if let Ok(val) = std::env::var("DIFFUSE_THEME")
-            && let Some(theme) = Self::from_name(&val)
-        {
-            theme
+        if let Ok(val) = std::env::var("DIFFUSE_THEME") {
+            Self::from_name(&val).unwrap_or_else(Self::auto_detect)
         } else {
-            Self::DEFAULT
+            Self::auto_detect()
         }
     }
 }
 
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/theme/detect.rs</b> <code>(added, 6kB: -0 +197)</code></summary>

```diff
@@ -0,0 +1,197 @@
+//! Dynamic terminal mode and background luminance detection subsystem.
+
+#[derive(Clone, Copy, Debug, PartialEq, Eq)]
+pub enum TerminalMode {
+    Dark,
+    Light,
+}
+
+/// Parse `COLORFGBG` environment variable into a [`TerminalMode`].
+///
+/// Follows standard xterm conventions: `"fg;bg"` or `"fg;extra;bg"`.
+/// ANSI color numbers 0..=6 and 8 indicate dark backgrounds.
+/// ANSI color numbers 7 and 11..=15 indicate light backgrounds.
+#[must_use]
+pub fn parse_colorfgbg(val: &str) -> Option<TerminalMode> {
+    let parts: Vec<&str> = val.split(';').collect();
+    let bg_str = parts.last()?.trim();
+    let bg = bg_str.parse::<u8>().ok()?;
+    match bg {
+        0..=6 | 8 => Some(TerminalMode::Dark),
+        7 | 11..=15 => Some(TerminalMode::Light),
+        232..=243 => Some(TerminalMode::Dark),
+        244..=255 => Some(TerminalMode::Light),
+        _ => None,
+    }
+}
+
+/// Parse `TERM_BACKGROUND` environment variable into a [`TerminalMode`].
+#[must_use]
+pub fn parse_term_background(val: &str) -> Option<TerminalMode> {
+    match val.trim().to_lowercase().as_str() {
+        "light" | "white" => Some(TerminalMode::Light),
+        "dark" | "black" => Some(TerminalMode::Dark),
+        _ => None,
+    }
+}
+
+fn parse_hex_component(hex: &str) -> Option<u16> {
+    if hex.is_empty() || hex.len() > 4 {
+        return None;
+    }
+    let val = u16::from_str_radix(hex, 16).ok()?;
+    match hex.len() {
+        1 => Some(val * 0x1111),
+        2 => Some(val * 0x0101),
+        3 => Some((val << 4) | (val >> 8)),
+        4 => Some(val),
+        _ => None,
+    }
+}
+
+/// Parse an OSC 11 terminal response string (e.g.
+/// `\x1b]11;rgb:rrrr/gggg/bbbb\x1b\\` or `\x1b]11;rgb:rr/gg/bb\x07`) into
+/// 16-bit RGB components.
+#[must_use]
+pub fn parse_osc11_response(resp: &str) -> Option<(u16, u16, u16)> {
+    let rgb_idx = resp.find("rgb:")?;
+    let rest = &resp[rgb_idx + 4..];
+    let end_idx = rest.find(['\x1b', '\x07']).unwrap_or(rest.len());
+    let spec = &rest[..end_idx];
+    let parts: Vec<&str> = spec.split('/').collect();
+    if parts.len() != 3 {
+        return None;
+    }
+    let r = parse_hex_component(parts[0])?;
+    let g = parse_hex_component(parts[1])?;
+    let b = parse_hex_component(parts[2])?;
+    Some((r, g, b))
+}
+
+/// Calculate perceived relative luminance using ITU-R BT.709 formula
+/// (`Y = 0.2126R + 0.7152G + 0.0722B`) over normalized 16-bit RGB values.
+#[must_use]
+pub fn relative_luminance(r: u16, g: u16, b: u16) -> f64 {
+    let r_norm = r as f64 / 65535.0;
+    let g_norm = g as f64 / 65535.0;
+    let b_norm = b as f64 / 65535.0;
+    0.2126 * r_norm + 0.7152 * g_norm + 0.0722 * b_norm
+}
+
+/// Classify 16-bit RGB background into [`TerminalMode::Light`] or
+/// [`TerminalMode::Dark`].
+#[must_use]
+pub fn classify_luminance(r: u16, g: u16, b: u16) -> TerminalMode {
+    if relative_luminance(r, g, b) > 0.5 {
+        TerminalMode::Light
+    } else {
+        TerminalMode::Dark
+    }
+}
+
+#[cfg(unix)]
+struct RawModeGuard;
+
+#[cfg(unix)]
+impl RawModeGuard {
+    fn acquire() -> Option<Self> {
+        crossterm::terminal::enable_raw_mode().ok().map(|()| Self)
+    }
+}
+
+#[cfg(unix)]
+impl Drop for RawModeGuard {
+    fn drop(&mut self) {
+        let _ = crossterm::terminal::disable_raw_mode();
+    }
+}
+
+#[cfg(unix)]
+fn poll_stdin(timeout_ms: i32) -> bool {
+    let mut fds = [libc::pollfd {
+        fd: libc::STDIN_FILENO,
+        events: libc::POLLIN,
+        revents: 0,
+    }];
+    let ret = unsafe { libc::poll(fds.as_mut_ptr(), 1, timeout_ms) };
+    ret > 0 && (fds[0].revents & libc::POLLIN) != 0
+}
+
+#[cfg(unix)]
+fn query_terminal_mode_osc11() -> Option<TerminalMode> {
+    let _guard = RawModeGuard::acquire()?;
+
+    use std::io::{Read, Write};
+    let mut stdout = std::io::stdout().lock();
+    stdout.write_all(b"\x1b]11;?\x1b\\").ok()?;
+    stdout.flush().ok()?;
+
+    let start = std::time::Instant::now();
+    let timeout = std::time::Duration::from_millis(30);
+    let mut buf = Vec::with_capacity(64);
+    let mut byte = [0u8; 1];
+
+    while start.elapsed() < timeout {
+        let remaining_ms = timeout.saturating_sub(start.elapsed()).as_millis() as i32;
+        if remaining_ms <= 0 || !poll_stdin(remaining_ms) {
+            break;
+        }
+        if std::io::stdin().read_exact(&mut byte).is_ok() {
+            buf.push(byte[0]);
+            if byte[0] == 0x07
+                || (buf.len() >= 2 && buf[buf.len() - 2] == 0x1b && buf[buf.len() - 1] == b'\\')
+            {
+                break;
+            }
+        } else {
+            break;
+        }
+    }
+
+    let text = std::str::from_utf8(&buf).ok()?;
+    let (r, g, b) = parse_osc11_response(text)?;
+    Some(classify_luminance(r, g, b))
+}
+
+#[cfg(not(unix))]
+fn query_terminal_mode_osc11() -> Option<TerminalMode> {
+    None
+}
+
+/// Detect terminal background color mode across prioritized evaluation tiers:
+/// 1. `DIFFUSE_THEME` environment override
+/// 2. Non-TTY / dumb terminal bypass
+/// 3. `TERM_BACKGROUND` and `COLORFGBG` environment indicators
+/// 4. OSC 11 dynamic query sequence with non-blocking 30ms timeout
+#[must_use]
+pub fn detect_terminal_mode() -> Option<TerminalMode> {
+    if let Ok(val) = std::env::var("DIFFUSE_THEME") {
+        match val.trim().to_lowercase().as_str() {
+            "light" | "white" => return Some(TerminalMode::Light),
+            "dark" | "black" | "default" => return Some(TerminalMode::Dark),
+            "auto" => {}
+            _ => {}
+        }
+    }
+
+    use std::io::IsTerminal;
+    if !std::io::stdin().is_terminal() || !std::io::stdout().is_terminal() {
+        return None;
+    }
+    if std::env::var("TERM").as_deref() == Ok("dumb") {
+        return None;
+    }
+
+    if let Ok(val) = std::env::var("TERM_BACKGROUND")
+        && let Some(mode) = parse_term_background(&val)
+    {
+        return Some(mode);
+    }
+    if let Ok(val) = std::env::var("COLORFGBG")
+        && let Some(mode) = parse_colorfgbg(&val)
+    {
+        return Some(mode);
+    }
+
+    query_terminal_mode_osc11()
+}
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/theme/palette.rs</b> <code>(10kB ➞ 21kB: -18 +295)</code></summary>

```diff
@@ -91,8 +91,9 @@
     pub add_syntax_string: Color,
     pub del_syntax_string: Color,
     pub syntax_comment: Color,
     pub syntax_operator: Color,
+    pub syntax_text: Color,
 
     // Markdown
     pub md_bold: Color,
     pub md_italic: Color,

@@ -100,8 +101,65 @@
     pub md_link: Color,
     pub md_url: Color,
     pub md_delim: Color,
     pub md_rule: Color,
+
+    // UI & Status Bar
+    pub status_bar_bg: Color,
+    pub status_bar_fg: Color,
+    pub status_bar_dim: Color,
+    pub status_bar_accent: Color,
+    pub ribbon_divider: Color,
+    pub ribbon_text: Color,
+
+    // Header Bar Elements
+    pub header_repo: Color,
+    pub header_branch: Color,
+    pub header_dim: Color,
+    pub header_staged: Color,
+    pub header_prefix: Color,
+
+    // Modals & Overlays
+    pub modal_bg: Color,
+    pub modal_border: Color,
+    pub modal_title: Color,
+    pub modal_text: Color,
+    pub modal_dim: Color,
+    pub modal_selected_bg: Color,
+    pub modal_selected_fg: Color,
+
+    // Count Highlights (theme-specific)
+    pub count_dels: Color,
+    pub count_adds: Color,
+    pub count_mods: Color,
+    pub count_movs: Color,
+    pub count_notes: Color,
+
+    // Syntax Overrides for Added lines
+    pub add_syntax_keyword: Color,
+    pub add_syntax_type: Color,
+    pub add_syntax_function: Color,
+    pub add_syntax_number: Color,
+    pub add_syntax_comment: Color,
+    pub add_syntax_operator: Color,
+    pub add_syntax_text: Color,
+    pub add_md_bold: Color,
+    pub add_md_italic: Color,
+    pub add_md_link: Color,
+    pub add_md_url: Color,
+
+    // Syntax Overrides for Deleted lines
+    pub del_syntax_keyword: Color,
+    pub del_syntax_type: Color,
+    pub del_syntax_function: Color,
+    pub del_syntax_number: Color,
+    pub del_syntax_comment: Color,
+    pub del_syntax_operator: Color,
+    pub del_syntax_text: Color,
+    pub del_md_bold: Color,
+    pub del_md_italic: Color,
+    pub del_md_link: Color,
+    pub del_md_url: Color,
 }
 
 impl ThemePalette {
     /// Default Theme Palette with deeper background and muted red/green

@@ -195,15 +253,227 @@
             md_link: Color::Fixed(117),
             md_url: Color::Fixed(250),
             md_delim: Color::Fixed(51),
             md_rule: Color::Fixed(220),
+
+            // UI & Status Bar
+            status_bar_bg: Color::Fixed(234),
+            status_bar_fg: Color::Fixed(252),
+            status_bar_dim: Color::Fixed(244),
+            status_bar_accent: Color::Fixed(220),
+            ribbon_divider: Color::Fixed(244),
+            ribbon_text: Color::Fixed(244),
+
+            // Header Bar Elements
+            header_repo: Color::Fixed(117),
+            header_branch: Color::Fixed(252),
+            header_dim: Color::Fixed(244),
+            header_staged: Color::Fixed(120),
+            header_prefix: Color::Fixed(152),
+
+            // Modals & Overlays
+            modal_bg: Color::Fixed(236),
+            modal_border: Color::Fixed(240),
+            modal_title: Color::Fixed(231),
+            modal_text: Color::Fixed(250),
+            modal_dim: Color::Fixed(242),
+            modal_selected_bg: Color::Fixed(239),
+            modal_selected_fg: Color::Fixed(248),
+
+            // Count Highlights (theme-specific)
+            count_dels: Color::Fixed(203),
+            count_adds: Color::Fixed(120),
+            count_mods: Color::Fixed(214),
+            count_movs: Color::Fixed(147),
+            count_notes: Color::Fixed(220),
+
+            // Syntax Overrides for Added lines
+            add_syntax_keyword: Color::Fixed(147),
+            add_syntax_type: Color::Fixed(220),
+            add_syntax_function: Color::Fixed(123),
+            add_syntax_number: Color::Fixed(221),
+            add_syntax_comment: Color::Fixed(150),
+            add_syntax_operator: Color::Fixed(117),
+            add_md_bold: Color::Fixed(214),
+            add_md_italic: Color::Fixed(229),
+            add_md_link: Color::Fixed(117),
+            add_md_url: Color::Fixed(250),
+
+            // Syntax Overrides for Deleted lines
+            del_syntax_keyword: Color::Fixed(183),
+            del_syntax_type: Color::Fixed(215),
+            del_syntax_function: Color::Fixed(159),
+            del_syntax_number: Color::Fixed(222),
+            del_syntax_comment: Color::Fixed(224),
+            del_syntax_operator: Color::Fixed(153),
+            del_syntax_text: Color::Primary,
+            del_md_bold: Color::Fixed(222),
+            del_md_italic: Color::Fixed(224),
+            del_md_link: Color::Fixed(153),
+            del_md_url: Color::Fixed(248),
+            syntax_text: Color::Primary,
+            add_syntax_text: Color::Primary,
+        }
+    }
+
+    /// Light Theme Palette calibrated for light terminal backgrounds with
+    /// high contrast (WCAG AA >= 4.5:1 for all text tokens).
+    #[must_use]
+    pub const fn light_palette() -> Self {
+        Self {
+            bg_base: Color::Rgb(250, 250, 250),
+            bg_modal: Color::Rgb(255, 255, 255),
+            border: Color::Rgb(185, 190, 198),
+            warning: Color::Rgb(180, 80, 0),
+            note: Color::Rgb(150, 95, 0),
+            accent: Color::Rgb(9, 105, 218),
+            muted: Color::Rgb(101, 109, 118),
+
+            ctx_tint_bg: Color::Rgb(250, 250, 250),
+            ctx_cursor_bg: Color::Rgb(232, 235, 240),
+            ctx_fg: Color::Rgb(36, 41, 47),
+            band_bg: Color::Rgb(243, 245, 248),
+
+            add_tint_bg: Color::Rgb(230, 246, 236),
+            add_cursor_bg: Color::Rgb(205, 238, 215),
+            add_fill_bg: Color::Rgb(172, 224, 186),
+            add_fill_cursor_bg: Color::Rgb(145, 210, 162),
+            add_fg: Color::Rgb(26, 127, 55),
+
+            del_tint_bg: Color::Rgb(255, 235, 236),
+            del_cursor_bg: Color::Rgb(255, 212, 215),
+            del_fill_bg: Color::Rgb(255, 178, 184),
+            del_fill_cursor_bg: Color::Rgb(255, 150, 158),
+            del_fg: Color::Rgb(207, 34, 46),
+
+            mod_tint_bg: Color::Rgb(245, 245, 247),
+            mod_cursor_bg: Color::Rgb(230, 232, 236),
+            mod_fill_bg: Color::Rgb(172, 224, 186),
+            mod_fill_cursor_bg: Color::Rgb(145, 210, 162),
+            mod_fg: Color::Rgb(36, 41, 47),
+
+            mov_tint_bg: Color::Rgb(244, 240, 255),
+            mov_cursor_bg: Color::Rgb(230, 222, 252),
+            mov_fg: Color::Rgb(90, 45, 160),
+
+            note_tint_bg: Color::Rgb(254, 248, 225),
+
+            ctx_gutter_in_hunk: Color::Rgb(101, 109, 118),
+            ctx_gutter_out_hunk: Color::Rgb(175, 184, 193),
+            del_gutter_num: Color::Rgb(207, 34, 46),
+            del_gutter_icon: Color::Rgb(207, 34, 46),
+            add_gutter_num: Color::Rgb(26, 127, 55),
+            add_gutter_icon: Color::Rgb(26, 127, 55),
+            mod_gutter_num: Color::Rgb(170, 90, 0),
+            mod_gutter_icon: Color::Rgb(170, 90, 0),
+            mov_gutter_num: Color::Rgb(110, 40, 130),
+            mov_gutter_icon: Color::Rgb(110, 40, 130),
+
+            file_header_bg_selected: Color::Rgb(215, 228, 250),
+            file_header_bg_current: Color::Rgb(228, 236, 248),
+            file_header_bg_rest: Color::Rgb(240, 243, 248),
+            file_header_fg_selected: Color::Rgb(15, 60, 140),
+            file_header_fg_current: Color::Rgb(25, 75, 160),
+            file_header_fg_rest: Color::Rgb(60, 80, 110),
+            file_header_path_selected: Color::Rgb(5, 25, 65),
+            file_header_path_current: Color::Rgb(15, 35, 75),
+            file_header_path_rest: Color::Rgb(35, 50, 80),
+
+            hunk_divider_bg_selected: Color::Rgb(225, 225, 238),
+            hunk_divider_bg_current: Color::Rgb(238, 238, 246),
+            hunk_divider_bg_rest: Color::Primary,
+            hunk_divider_fg: Color::Rgb(110, 40, 130),
+            hunk_divider_fg_selected: Color::Rgb(140, 45, 165),
+
+            header_bar_bg: Color::Rgb(235, 238, 242),
+            header_bar_fg: Color::Rgb(36, 41, 47),
+
+            scrollbar_thumb: Color::Rgb(180, 185, 195),
+            scrollbar_track: Color::Rgb(240, 242, 245),
+
+            syntax_keyword: Color::Rgb(170, 20, 120),
+            syntax_type: Color::Rgb(15, 110, 130),
+            syntax_function: Color::Rgb(10, 85, 185),
+            syntax_number: Color::Rgb(165, 75, 0),
+            syntax_string: Color::Rgb(20, 115, 40),
+            add_syntax_string: Color::Rgb(20, 115, 40),
+            del_syntax_string: Color::Rgb(180, 30, 40),
+            syntax_comment: Color::Rgb(105, 115, 130),
+            syntax_operator: Color::Rgb(65, 75, 90),
+
+            md_bold: Color::Rgb(180, 75, 0),
+            md_italic: Color::Rgb(125, 60, 150),
+            md_strike: Color::Rgb(130, 135, 145),
+            md_link: Color::Rgb(10, 85, 185),
+            md_url: Color::Rgb(100, 105, 115),
+            md_delim: Color::Rgb(15, 110, 130),
+            md_rule: Color::Rgb(185, 190, 200),
+
+            // UI & Status Bar
+            status_bar_bg: Color::Rgb(235, 238, 242),
+            status_bar_fg: Color::Rgb(36, 41, 47),
+            status_bar_dim: Color::Rgb(105, 115, 130),
+            status_bar_accent: Color::Rgb(170, 90, 0),
+            ribbon_divider: Color::Rgb(185, 190, 200),
+            ribbon_text: Color::Rgb(105, 115, 130),
+
+            // Header Bar Elements
+            header_repo: Color::Rgb(10, 85, 185),
+            header_branch: Color::Rgb(36, 41, 47),
+            header_dim: Color::Rgb(105, 115, 130),
+            header_staged: Color::Rgb(26, 127, 55),
+            header_prefix: Color::Rgb(15, 110, 130),
+
+            // Modals & Overlays
+            modal_bg: Color::Rgb(255, 255, 255),
+            modal_border: Color::Rgb(185, 190, 200),
+            modal_title: Color::Rgb(36, 41, 47),
+            modal_text: Color::Rgb(36, 41, 47),
+            modal_dim: Color::Rgb(105, 115, 130),
+            modal_selected_bg: Color::Rgb(220, 232, 252),
+            modal_selected_fg: Color::Rgb(10, 85, 185),
+
+            // Count Highlights (theme-specific)
+            count_dels: Color::Rgb(207, 34, 46),
+            count_adds: Color::Rgb(26, 127, 55),
+            count_mods: Color::Rgb(170, 90, 0),
+            count_movs: Color::Rgb(110, 40, 130),
+            count_notes: Color::Rgb(150, 95, 0),
+
+            // Syntax Overrides for Added lines
+            add_syntax_keyword: Color::Rgb(170, 20, 120),
+            add_syntax_type: Color::Rgb(15, 110, 130),
+            add_syntax_function: Color::Rgb(10, 85, 185),
+            add_syntax_number: Color::Rgb(165, 75, 0),
+            add_syntax_comment: Color::Rgb(105, 115, 130),
+            add_syntax_operator: Color::Rgb(65, 75, 90),
+            add_md_bold: Color::Rgb(180, 75, 0),
+            add_md_italic: Color::Rgb(125, 60, 150),
+            add_md_link: Color::Rgb(10, 85, 185),
+            add_md_url: Color::Rgb(100, 105, 115),
+
+            // Syntax Overrides for Deleted lines
+            del_syntax_keyword: Color::Rgb(170, 20, 120),
+            del_syntax_type: Color::Rgb(15, 110, 130),
+            del_syntax_function: Color::Rgb(10, 85, 185),
+            del_syntax_number: Color::Rgb(165, 75, 0),
+            del_syntax_comment: Color::Rgb(105, 115, 130),
+            del_syntax_operator: Color::Rgb(65, 75, 90),
+            del_syntax_text: Color::Rgb(207, 34, 46),
+            del_md_bold: Color::Rgb(180, 75, 0),
+            del_md_italic: Color::Rgb(125, 60, 150),
+            del_md_link: Color::Rgb(10, 85, 185),
+            del_md_url: Color::Rgb(100, 105, 115),
+            syntax_text: Color::Rgb(36, 41, 47),
+            add_syntax_text: Color::Rgb(36, 41, 47),
         }
     }
 
     /// Resolve semantic named color token.
     #[must_use]
     pub fn named_color(&self, name: &str) -> Option<Color> {
         match name {
+            "text" => (self.syntax_text != Color::Primary).then_some(self.syntax_text),
             "toolDiffAdded" => Some(self.add_fg),
             "toolDiffRemoved" => Some(self.del_fg),
             "toolDiffContext" | "muted" => Some(self.muted),
             "warning" => Some(self.warning),

@@ -249,33 +519,39 @@
     #[must_use]
     pub fn syntax_token_color(&self, color: &str, row_kind: RowKind) -> Option<Color> {
         match row_kind {
             RowKind::Add => match color {
-                "mdBold" => Some(self.md_bold),
-                "syntaxType" => Some(self.syntax_type),
-                "syntaxNumber" => Some(Color::Fixed(221)),
-                "syntaxKeyword" => Some(Color::Fixed(147)),
-                "syntaxFunction" => Some(Color::Fixed(123)),
-                "syntaxOperator" | "mdLink" => Some(Color::Fixed(117)),
-                "syntaxComment" => Some(Color::Fixed(150)),
-                "mdItalic" => Some(Color::Fixed(229)),
+                "mdBold" => Some(self.add_md_bold),
+                "syntaxType" => Some(self.add_syntax_type),
+                "syntaxNumber" => Some(self.add_syntax_number),
+                "syntaxKeyword" => Some(self.add_syntax_keyword),
+                "syntaxFunction" => Some(self.add_syntax_function),
+                "syntaxOperator" => Some(self.add_syntax_operator),
+                "syntaxComment" => Some(self.add_syntax_comment),
+                "mdItalic" => Some(self.add_md_italic),
                 "syntaxString" => Some(self.add_syntax_string),
-                "mdUrl" => Some(Color::Fixed(250)),
+                "mdLink" => Some(self.add_md_link),
+                "mdUrl" => Some(self.add_md_url),
                 "mdStrike" => None,
-                "accent" | "mdDelim" => Some(Color::Fixed(51)),
+                "accent" | "mdDelim" => Some(self.accent),
+                "text" => (self.add_syntax_text != Color::Primary).then_some(self.add_syntax_text),
                 _ => self.named_color(color),
             },
             RowKind::Del => match color {
-                "mdBold" | "syntaxNumber" => Some(Color::Fixed(222)),
-                "syntaxType" => Some(Color::Fixed(215)),
-                "syntaxKeyword" => Some(Color::Fixed(183)),
-                "syntaxFunction" => Some(Color::Fixed(159)),
-                "syntaxOperator" | "mdLink" => Some(Color::Fixed(153)),
-                "mdItalic" | "syntaxComment" => Some(Color::Fixed(224)),
+                "mdBold" => Some(self.del_md_bold),
+                "syntaxNumber" => Some(self.del_syntax_number),
+                "syntaxType" => Some(self.del_syntax_type),
+                "syntaxKeyword" => Some(self.del_syntax_keyword),
+                "syntaxFunction" => Some(self.del_syntax_function),
+                "syntaxOperator" => Some(self.del_syntax_operator),
+                "syntaxComment" => Some(self.del_syntax_comment),
+                "mdItalic" => Some(self.del_md_italic),
                 "syntaxString" => Some(self.del_syntax_string),
-                "mdUrl" => Some(Color::Fixed(248)),
+                "mdLink" => Some(self.del_md_link),
+                "mdUrl" => Some(self.del_md_url),
                 "mdStrike" => None,
-                "accent" | "mdDelim" => Some(Color::Fixed(51)),
+                "accent" | "mdDelim" => Some(self.accent),
+                "text" => (self.del_syntax_text != Color::Primary).then_some(self.del_syntax_text),
                 _ => self.named_color(color),
             },
             _ => match color {
                 "mdBold" => Some(self.md_bold),

@@ -290,8 +566,9 @@
                 "mdStrike" => None,
                 "mdUrl" | "syntaxComment" => Some(self.syntax_comment),
                 "mdRule" => Some(self.md_rule),
                 "accent" | "mdDelim" => Some(self.accent),
+                "text" => (self.syntax_text != Color::Primary).then_some(self.syntax_text),
                 _ => self.named_color(color),
             },
         }
     }
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/theme/tests.rs</b> <code>(8kB ➞ 18kB: -8 +309)</code></summary>

```diff
@@ -180,16 +180,8 @@
     assert_eq!(p.named_color("warning"), Some(Color::Fixed(220)));
     assert_eq!(p.named_color("note"), Some(Color::Fixed(220)));
     assert_eq!(p.named_color("note_tint_bg"), Some(Color::Rgb(76, 64, 20)));
     assert_eq!(p.named_color("nonexistent"), None);
-    assert_eq!(
-        DiffuseTheme::fallback_named_color("note"),
-        Some("\x1b[38;5;220m")
-    );
-    assert_eq!(
-        DiffuseTheme::fallback_named_color("note_tint_bg"),
-        Some("\x1b[48;2;76;64;20m")
-    );
 }
 
 #[test]
 fn test_stacked_sgr_emission_order_and_reset() {

@@ -232,4 +224,313 @@
         let tok = theme.render_token("muted", "|", rk, None, None);
         assert_eq!(tok, "\x1b[38;5;243m|\x1b[39m");
     }
 }
+
+#[test]
+fn test_palette_semantic_ui_fields() {
+    let p = ThemePalette::default_palette();
+    assert_eq!(p.status_bar_fg, Color::Fixed(252));
+    assert_eq!(p.status_bar_dim, Color::Fixed(244));
+    assert_eq!(p.status_bar_accent, Color::Fixed(220));
+    assert_eq!(p.header_repo, Color::Fixed(117));
+    assert_eq!(p.header_branch, Color::Fixed(252));
+    assert_eq!(p.header_staged, Color::Fixed(120));
+    assert_eq!(p.header_prefix, Color::Fixed(152));
+    assert_eq!(p.ribbon_divider, Color::Fixed(244));
+    assert_eq!(p.ribbon_text, Color::Fixed(244));
+    assert_eq!(p.modal_bg, Color::Fixed(236));
+    assert_eq!(p.modal_border, Color::Fixed(240));
+    assert_eq!(p.modal_title, Color::Fixed(231));
+    assert_eq!(p.count_dels, Color::Fixed(203));
+    assert_eq!(p.count_adds, Color::Fixed(120));
+    assert_eq!(p.count_mods, Color::Fixed(214));
+    assert_eq!(p.count_movs, Color::Fixed(147));
+    assert_eq!(p.count_notes, Color::Fixed(220));
+}
+
+#[test]
+fn test_syntax_token_color_delegates_to_palette() {
+    use diffuse_core::parse::RowKind;
+    let mut p = ThemePalette::default_palette();
+
+    // In default palette, RowKind::Add and Del map to predefined colors
+    assert_eq!(
+        p.syntax_token_color("syntaxKeyword", RowKind::Add),
+        Some(Color::Fixed(147))
+    );
+    assert_eq!(
+        p.syntax_token_color("syntaxKeyword", RowKind::Del),
+        Some(Color::Fixed(183))
+    );
+
+    // Overriding the palette fields changes the resolved syntax color
+    p.add_syntax_keyword = Color::Rgb(10, 20, 30);
+    p.del_syntax_keyword = Color::Rgb(40, 50, 60);
+
+    assert_eq!(
+        p.syntax_token_color("syntaxKeyword", RowKind::Add),
+        Some(Color::Rgb(10, 20, 30))
+    );
+    assert_eq!(
+        p.syntax_token_color("syntaxKeyword", RowKind::Del),
+        Some(Color::Rgb(40, 50, 60))
+    );
+}
+
+#[test]
+fn test_light_theme_palette_and_resolution() {
+    let p = ThemePalette::light_palette();
+    let d = ThemePalette::default_palette();
+
+    // Verify key fields are distinct from dark palette
+    assert_ne!(p.bg_base, d.bg_base);
+    assert_ne!(p.ctx_fg, d.ctx_fg);
+    assert_ne!(p.add_tint_bg, d.add_tint_bg);
+    assert_ne!(p.add_fg, d.add_fg);
+    assert_ne!(p.del_tint_bg, d.del_tint_bg);
+    assert_ne!(p.del_fg, d.del_fg);
+    assert_ne!(p.mod_tint_bg, d.mod_tint_bg);
+    assert_ne!(p.mod_fg, d.mod_fg);
+    assert_ne!(p.mov_tint_bg, d.mov_tint_bg);
+    assert_ne!(p.mov_fg, d.mov_fg);
+
+    let light_theme = DiffuseTheme::LIGHT;
+    assert_eq!(light_theme.name, "light");
+    assert_eq!(light_theme.palette, p);
+
+    assert_eq!(DiffuseTheme::from_name("light"), Some(DiffuseTheme::LIGHT));
+    assert_eq!(DiffuseTheme::from_name("LIGHT"), Some(DiffuseTheme::LIGHT));
+    assert_eq!(DiffuseTheme::from_name("white"), Some(DiffuseTheme::LIGHT));
+
+    // Verify row styles under light theme
+    let add_style = light_theme.row_style(diffuse_core::parse::RowKind::Add);
+    assert_eq!(add_style.tint_bg, p.add_tint_bg);
+    assert_eq!(add_style.fg, p.add_fg);
+    assert_eq!(add_style.fill_bg, Some(p.add_fill_bg));
+
+    let del_style = light_theme.row_style(diffuse_core::parse::RowKind::Del);
+    assert_eq!(del_style.tint_bg, p.del_tint_bg);
+    assert_eq!(del_style.fg, p.del_fg);
+}
+
+#[test]
+fn test_syntax_text_token_colors() {
+    use diffuse_core::parse::RowKind;
+
+    // Dark theme should NOT emit foreground escape sequences for unclassified
+    // "text" tokens, preserving byte-for-byte golden fidelity.
+    let dark = DiffuseTheme::DEFAULT;
+    assert_eq!(dark.palette.syntax_token_color("text", RowKind::Ctx), None);
+    assert_eq!(dark.palette.syntax_token_color("text", RowKind::Add), None);
+    assert_eq!(dark.palette.syntax_token_color("text", RowKind::Del), None);
+    assert_eq!(dark.palette.syntax_token_color("text", RowKind::Mod), None);
+    assert_eq!(
+        dark.render_token("text", "yansi", "ctx", None, None),
+        "yansi"
+    );
+
+    // Light theme MUST resolve "text" tokens to high-contrast colors (e.g. dark
+    // charcoal #24292f) so identifiers like "yansi" in `use yansi::Color;`
+    // are clearly legible on light backgrounds.
+    let light = DiffuseTheme::LIGHT;
+    assert_eq!(
+        light.palette.syntax_token_color("text", RowKind::Ctx),
+        Some(light.palette.syntax_text)
+    );
+    assert_eq!(
+        light.palette.syntax_token_color("text", RowKind::Add),
+        Some(light.palette.add_syntax_text)
+    );
+    assert_eq!(
+        light.palette.syntax_token_color("text", RowKind::Del),
+        Some(light.palette.del_syntax_text)
+    );
+    assert_eq!(
+        light.palette.syntax_token_color("text", RowKind::Mod),
+        Some(light.palette.syntax_text)
+    );
+    let yansi_rendered = light.render_token("text", "yansi", "ctx", None, None);
+    assert!(
+        yansi_rendered.contains("\x1b[38;2;36;41;47m"),
+        "yansi in light theme must have dark charcoal fg: {yansi_rendered:?}"
+    );
+}
+
+fn srgb_to_linear(val: u8) -> f64 {
+    let c = val as f64 / 255.0;
+    if c <= 0.04045 {
+        c / 12.92
+    } else {
+        ((c + 0.055) / 1.055).powf(2.4)
+    }
+}
+
+fn color_luminance(c: Color) -> f64 {
+    match c {
+        Color::Rgb(r, g, b) => {
+            0.2126 * srgb_to_linear(r) + 0.7152 * srgb_to_linear(g) + 0.0722 * srgb_to_linear(b)
+        }
+        _ => 0.5,
+    }
+}
+
+fn contrast_ratio(c1: Color, c2: Color) -> f64 {
+    let l1 = color_luminance(c1);
+    let l2 = color_luminance(c2);
+    let (lighter, darker) = if l1 > l2 { (l1, l2) } else { (l2, l1) };
+    (lighter + 0.05) / (darker + 0.05)
+}
+
+#[test]
+fn test_light_palette_contrast_ratios() {
+    let p = ThemePalette::light_palette();
+
+    // WCAG AA requirement for normal text is >= 4.5:1
+    assert!(
+        contrast_ratio(p.ctx_fg, p.bg_base) >= 4.5,
+        "ctx_fg must have >= 4.5 contrast"
+    );
+    assert!(
+        contrast_ratio(p.add_fg, p.bg_base) >= 4.5,
+        "add_fg must have >= 4.5 contrast"
+    );
+    assert!(
+        contrast_ratio(p.del_fg, p.bg_base) >= 4.5,
+        "del_fg must have >= 4.5 contrast"
+    );
+    assert!(
+        contrast_ratio(p.syntax_keyword, p.bg_base) >= 4.5,
+        "syntax_keyword must have >= 4.5 contrast"
+    );
+    assert!(
+        contrast_ratio(p.syntax_function, p.bg_base) >= 4.5,
+        "syntax_function must have >= 4.5 contrast"
+    );
+    assert!(
+        contrast_ratio(p.syntax_string, p.bg_base) >= 4.5,
+        "syntax_string must have >= 4.5 contrast"
+    );
+    assert!(
+        contrast_ratio(p.syntax_number, p.bg_base) >= 4.5,
+        "syntax_number must have >= 4.5 contrast"
+    );
+    assert!(
+        contrast_ratio(p.syntax_type, p.bg_base) >= 4.5,
+        "syntax_type must have >= 4.5 contrast"
+    );
+    assert!(
+        contrast_ratio(p.modal_text, p.modal_bg) >= 4.5,
+        "modal_text must have >= 4.5 contrast against modal_bg"
+    );
+    assert!(
+        contrast_ratio(p.status_bar_fg, p.status_bar_bg) >= 4.5,
+        "status_bar_fg must have >= 4.5 contrast against status_bar_bg"
+    );
+    assert!(
+        contrast_ratio(p.count_adds, p.bg_base) >= 4.5,
+        "count_adds must have >= 4.5 contrast"
+    );
+    assert!(
+        contrast_ratio(p.count_dels, p.bg_base) >= 4.5,
+        "count_dels must have >= 4.5 contrast"
+    );
+    assert!(
+        contrast_ratio(p.syntax_text, p.bg_base) >= 4.5,
+        "syntax_text must have >= 4.5 contrast"
+    );
+    assert!(
+        contrast_ratio(p.add_syntax_text, p.add_tint_bg) >= 4.5,
+        "add_syntax_text must have >= 4.5 contrast against add_tint_bg"
+    );
+    assert!(
+        contrast_ratio(p.del_syntax_text, p.del_tint_bg) >= 4.5,
+        "del_syntax_text must have >= 4.5 contrast against del_tint_bg"
+    );
+}
+
+#[test]
+fn test_colorfgbg_parsing() {
+    assert_eq!(parse_colorfgbg("15;0"), Some(TerminalMode::Dark));
+    assert_eq!(parse_colorfgbg("0;15"), Some(TerminalMode::Light));
+    assert_eq!(parse_colorfgbg("15;default;0"), Some(TerminalMode::Dark));
+    assert_eq!(parse_colorfgbg("0;default;15"), Some(TerminalMode::Light));
+    assert_eq!(parse_colorfgbg("15;7"), Some(TerminalMode::Light));
+    assert_eq!(parse_colorfgbg("15;8"), Some(TerminalMode::Dark));
+    assert_eq!(parse_colorfgbg("15;232"), Some(TerminalMode::Dark));
+    assert_eq!(parse_colorfgbg("0;255"), Some(TerminalMode::Light));
+    assert_eq!(parse_colorfgbg("invalid"), None);
+    assert_eq!(parse_colorfgbg(""), None);
+    assert_eq!(parse_colorfgbg("15;"), None);
+}
+
+#[test]
+fn test_term_background_parsing() {
+    assert_eq!(parse_term_background("light"), Some(TerminalMode::Light));
+    assert_eq!(parse_term_background("LIGHT"), Some(TerminalMode::Light));
+    assert_eq!(parse_term_background("white"), Some(TerminalMode::Light));
+    assert_eq!(parse_term_background("dark"), Some(TerminalMode::Dark));
+    assert_eq!(parse_term_background("DARK"), Some(TerminalMode::Dark));
+    assert_eq!(parse_term_background("black"), Some(TerminalMode::Dark));
+    assert_eq!(parse_term_background("invalid"), None);
+}
+
+#[test]
+fn test_osc11_response_parsing() {
+    // 4-digit hex
+    assert_eq!(
+        parse_osc11_response("\x1b]11;rgb:ffff/ffff/ffff\x1b\\"),
+        Some((65535, 65535, 65535))
+    );
+    assert_eq!(
+        parse_osc11_response("\x1b]11;rgb:0000/0000/0000\x07"),
+        Some((0, 0, 0))
+    );
+    assert_eq!(
+        parse_osc11_response("\x1b]11;rgb:1234/5678/9abc\x1b\\"),
+        Some((0x1234, 0x5678, 0x9abc))
+    );
+
+    // 2-digit hex
+    assert_eq!(
+        parse_osc11_response("\x1b]11;rgb:ff/ee/dd\x1b\\"),
+        Some((0xffff, 0xeeee, 0xdddd))
+    );
+
+    // 1-digit hex
+    assert_eq!(
+        parse_osc11_response("\x1b]11;rgb:f/e/d\x1b\\"),
+        Some((0xffff, 0xeeee, 0xdddd))
+    );
+
+    // Malformed cases
+    assert_eq!(parse_osc11_response(""), None);
+    assert_eq!(parse_osc11_response("invalid"), None);
+    assert_eq!(parse_osc11_response("\x1b]11;rgb:1234/5678\x1b\\"), None);
+    assert_eq!(
+        parse_osc11_response("\x1b]11;rgb:1234/5678/9abc/def0\x1b\\"),
+        None
+    );
+    assert_eq!(
+        parse_osc11_response("\x1b]11;rgb:gggg/0000/0000\x1b\\"),
+        None
+    );
+}
+
+#[test]
+fn test_luminance_and_classification() {
+    assert_eq!(classify_luminance(0, 0, 0), TerminalMode::Dark);
+    assert_eq!(classify_luminance(65535, 65535, 65535), TerminalMode::Light);
+    // Dark gray
+    assert_eq!(classify_luminance(8000, 8000, 8000), TerminalMode::Dark);
+    // Pure white
+    assert!(relative_luminance(65535, 65535, 65535) > 0.99);
+    // Pure black
+    assert!(relative_luminance(0, 0, 0) < 0.01);
+}
+
+#[test]
+fn test_theme_auto_resolution() {
+    assert!(DiffuseTheme::from_name("auto").is_some());
+    let auto_theme = DiffuseTheme::auto_detect();
+    assert!(auto_theme == DiffuseTheme::DEFAULT || auto_theme == DiffuseTheme::LIGHT);
+}
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/actions/tests.rs</b> <code>(6kB: -15 +21)</code></summary>

```diff
@@ -57,13 +57,15 @@
         Some(git_res.old_content),
         PipelineOptions::default(),
     );
 
-    let mut state = AppState::new(out, "test".into(), notes_path).with_repo_context(
-        repo_root.clone(),
-        Vec::new(),
-        false,
-    );
+    let mut state = AppState::new(
+        out,
+        "test".into(),
+        notes_path,
+        crate::render::DiffuseTheme::DEFAULT,
+    )
+    .with_repo_context(repo_root.clone(), Vec::new(), false);
 
     assert_eq!(state.output.files.len(), 1);
 
     // Stage hunk

@@ -106,13 +108,15 @@
         Some(git_res.old_content),
         PipelineOptions::default(),
     );
 
-    let mut state = AppState::new(out, "test".into(), notes_path).with_repo_context(
-        repo_root.clone(),
-        Vec::new(),
-        false,
-    );
+    let mut state = AppState::new(
+        out,
+        "test".into(),
+        notes_path,
+        crate::render::DiffuseTheme::DEFAULT,
+    )
+    .with_repo_context(repo_root.clone(), Vec::new(), false);
 
     assert_eq!(state.output.files.len(), 1);
 
     // Discard hunk

@@ -138,13 +142,15 @@
         Some(git_res.old_content),
         PipelineOptions::default(),
     );
 
-    let mut state = AppState::new(out, "test".into(), notes_path).with_repo_context(
-        repo_root.clone(),
-        Vec::new(),
-        false,
-    );
+    let mut state = AppState::new(
+        out,
+        "test".into(),
+        notes_path,
+        crate::render::DiffuseTheme::DEFAULT,
+    )
+    .with_repo_context(repo_root.clone(), Vec::new(), false);
 
     // 1. Initially unstaged: toggle when staged has NO changes -> Err("no
     //    staged changes")
     let git_args = state.git_args.clone();
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app.rs</b> <code>(14kB: -2 +7)</code></summary>

```diff
@@ -93,9 +93,14 @@
     pub(crate) geo_cache: [Option<geometry::CachedGeometry>; 2],
 }
 
 impl AppState {
-    pub fn new(output: PipelineOutput, repo: String, notes_path: PathBuf) -> Self {
+    pub fn new(
+        output: PipelineOutput,
+        repo: String,
+        notes_path: PathBuf,
+        theme: DiffuseTheme,
+    ) -> Self {
         let mut collapsed_files = std::collections::HashSet::new();
         for (fi, f) in output.files.iter().enumerate() {
             let has_content_changes = f.counts.adds > 0 || f.counts.dels > 0 || f.counts.mods > 0;
             if f.is_binary

@@ -142,9 +147,9 @@
             editing_note_id: None,
             anchor: None,
             sel_pivot: None,
             confirmed_sel: None,
-            theme: DiffuseTheme::from_env(),
+            theme,
             repo: repo.clone(),
             notes_key: repo.clone(),
             target: diffuse_core::ReviewTarget::from_repo(diffuse_core::Repo::from_name(repo)),
             should_quit: false,
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/collapse/tests.rs</b> <code>(23kB: -5 +32)</code></summary>

```diff
@@ -38,8 +38,9 @@
             PipelineOptions::default(),
         ),
         "test_repo".into(),
         temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
     );
     state.render_frame(120, 30);
 
     assert!(!state.collapsed_files.contains(&0), "starts expanded");

@@ -141,9 +142,14 @@
         Some(old_content),
         PipelineOptions::default(),
     );
 
-    let state = AppState::new(output, "test_repo".into(), temp_notes_path());
+    let state = AppState::new(
+        output,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     // File 0: Pure rename -> collapsed by default
     assert!(
         state.collapsed_files.contains(&0),

@@ -182,9 +188,14 @@
     .collect();
 
     let output = run_pipeline_full(diff, None, Some(old_content), PipelineOptions::default());
 
-    let mut state = AppState::new(output, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        output,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     // Deleted file starts collapsed by default
     assert!(
         state.collapsed_files.contains(&0),

@@ -231,9 +242,14 @@
         Some(old_content),
         PipelineOptions::default(),
     );
 
-    let mut state = AppState::new(output, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        output,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     assert!(!state.collapsed_files.contains(&0));
     assert!(state.output.files[0].is_loaded());
     let initial_flat_len = state.flat.len();

@@ -287,9 +303,14 @@
         Some(old_content),
         PipelineOptions::default(),
     );
 
-    let mut state = AppState::new(output, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        output,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.enable_async_on_demand();
 
     // Collapse to release memory
     state.toggle_file_collapse(0);

@@ -356,9 +377,14 @@
         Some(old_map),
         PipelineOptions::default(),
     );
 
-    let mut state = AppState::new(output, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        output,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     for i in 0..file_count {
         state.collapsed_files.insert(i);
         state.output.files[i].release_rendered_memory();
     }

@@ -696,8 +722,9 @@
             PipelineOptions::default(),
         ),
         "test_repo".into(),
         temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
     );
     // Render at width 40 so the long header wraps across at least 2 lines.
     state.render_frame(40, 20);
 
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/dispatch.rs</b> <code>(21kB: -0 +11)</code></summary>

```diff
@@ -77,8 +77,19 @@
             TuiCommand::ToggleSyntax => self.syntax_on = !self.syntax_on,
             TuiCommand::ToggleWordDiff => self.word_diff = !self.word_diff,
             TuiCommand::ToggleRawDiff => self.toggle_raw_diff(),
             TuiCommand::ToggleHelp => self.show_help = !self.show_help,
+            TuiCommand::ToggleTheme => {
+                self.theme = if self.theme == crate::render::DiffuseTheme::LIGHT {
+                    crate::render::DiffuseTheme::DEFAULT
+                } else {
+                    crate::render::DiffuseTheme::LIGHT
+                };
+                if let Some(ref mut editor) = self.note_editor {
+                    editor.set_highlighter(Some(crate::editor::markdown_highlighter(self.theme)));
+                }
+                self.bump_content();
+            }
             TuiCommand::ToggleStaged => {
                 let repo_root = self.repo_root.clone();
                 let git_args = self.git_args.clone();
                 match crate::actions::toggle_staged_action(self, &repo_root, &git_args) {
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/flat/tests.rs</b> <code>(18kB: -7 +43)</code></summary>

```diff
@@ -59,8 +59,9 @@
     let mut state = AppState::new(
         sample_output_two_hunks(),
         "test_repo".into(),
         temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
     );
     assert_eq!(state.hunk_starts.len(), 2, "both hunks must be located");
     // Start from file header (row 0): the banner counts as inside hunk 1,
     // so next jumps to hunk 2's start

@@ -148,9 +149,14 @@
         new_bytes: Some(21),
         raw_source: None,
     });
 
-    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     assert!(
         state.collapsed_files.contains(&1),
         "untracked file (index 1) must be collapsed by default"

@@ -215,9 +221,14 @@
     assert_eq!(out.files[0].old_path.as_deref(), Some("src/old.rs"));
     assert_eq!(out.files[0].path, "src/new.rs");
     assert_eq!(out.files[0].rows.len(), 3);
 
-    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     assert!(
         state.collapsed_files.contains(&0),
         "renamed file (index 0) must be collapsed by default"
     );

@@ -275,9 +286,14 @@
     assert!(out.files[1].is_binary);
     assert_eq!(out.files[0].display_status(), "binary");
     assert_eq!(out.files[1].display_status(), "binary");
 
-    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     assert!(
         state.collapsed_files.contains(&0) && state.collapsed_files.contains(&1),
         "binary files must be collapsed by default"
     );

@@ -365,9 +381,14 @@
         Some(new_content),
         Some(old_content),
         PipelineOptions::default(),
     );
-    let mut state = AppState::new(output, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        output,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     assert_eq!(state.hunk_starts.len(), 2, "must find 2 hunk starts");
 
     // Jump to hunk 2

@@ -417,9 +438,14 @@
         files,
         branch: String::new(),
         untracked_skipped: vec![],
     };
-    let mut state = AppState::new(output, "diffuse".into(), temp_notes_path());
+    let mut state = AppState::new(
+        output,
+        "diffuse".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     // Find PLAN.md file index
     let fi = state
         .output

@@ -537,9 +563,14 @@
         branch: "work".into(),
         untracked_skipped: vec![],
     };
 
-    let mut state = AppState::new(output, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        output,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     assert_eq!(state.hunk_starts.len(), 2);
     assert_eq!(
         state.hunk_starts[0].flat, 1,

@@ -584,9 +615,14 @@
     let pipeline_out = run_pipeline_full(&*diff_str, None, None, PipelineOptions::default());
     if pipeline_out.files.is_empty() {
         return;
     }
-    let state = AppState::new(pipeline_out, "test_repo".into(), temp_notes_path());
+    let state = AppState::new(
+        pipeline_out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     let file = &state.output.files[0];
     assert_eq!(state.hunk_starts.len(), file.hunks.len());
     let mut expected_flat = 1;
     for (hi, hunk) in file.hunks.iter().enumerate() {
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/geometry/tests.rs</b> <code>(13kB ➞ 14kB: -6 +37)</code></summary>

```diff
@@ -83,9 +83,14 @@
 fn test_word_wrap_and_visual_subline_navigation() {
     let mut out = sample_output();
     // Add a very long line to file 0 (row 1 in diff, not the hunk divider row)
     out.files[0].rows[1].text = "A".repeat(150);
-    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.row_idx = 2;
     // content_width = 80 - 1 (sb) = 79. text_cols = 79 - 6 = 73.
     // 150 chars -> 3 segments (73 + 73 + 4).
     let seg_count = state.row_seg_count(state.row_idx, 79);

@@ -139,9 +144,14 @@
         .into_iter()
         .collect();
 
     let out = run_pipeline_full(diff, Some(new_content), None, PipelineOptions::default());
-    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.toggle_raw_diff();
     assert!(state.raw_diff);
 
     // Find addition row

@@ -175,8 +185,9 @@
     let mut state = AppState::new(
         sample_output_two_hunks(),
         "test_repo".into(),
         temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
     );
 
     let frame = state.render_frame(120, 80);
     assert!(

@@ -212,9 +223,14 @@
 }
 
 #[test]
 fn test_render_frame_lines_do_not_overflow_width() {
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     for width in [40, 60, 80, 100, 120] {
         for height in [15, 24, 30, 40] {
             let frame = state.render_frame(width, height);
             for line in frame.lines() {

@@ -229,9 +245,14 @@
 }
 
 #[test]
 fn test_current_line_highlight_covers_gutter() {
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     // Context row selected (row 1, vis_line 1 following the hunk divider at
     // vis_line 0)
     state.row_idx = 1;
     state.vis_line = 1;

@@ -252,9 +273,14 @@
 #[test]
 fn test_file_header_wrapping_seg_count() {
     let mut out = sample_output();
     out.files[0].path = "crates/diffuse-core/src/very/long/nested/path/to/my_file.rs".to_string();
-    let state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    let state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     let header_idx = 0;
     assert!(state.flat[header_idx].is_file_header);
 
     // At 120 width, fits in 1 visual line

@@ -365,9 +391,14 @@
         Some(new_content),
         Some(old_content),
         PipelineOptions::default(),
     );
-    let mut state = AppState::new(output, "repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        output,
+        "repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     let (grid_lines, has_sb, _thumb_off, _thumb_size, cw) =
         state.render_diff_viewport_lines(50, 10, 10);
     assert!(has_sb);
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/navigation/tests.rs</b> <code>(36kB ➞ 37kB: -7 +54)</code></summary>

```diff
@@ -68,9 +68,14 @@
         Some(new_content),
         Some(old_content),
         PipelineOptions::default(),
     );
-    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     // Step down through every single row and verify render_frame never panics
     for _ in 0..state.flat.len() + 5 {
         let frame = state.render_frame(100, 30);

@@ -142,9 +147,14 @@
     .into_iter()
     .collect();
 
     let out = run_pipeline_full(diff, Some(new_content), None, PipelineOptions::default());
-    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.render_frame(80, 20);
     assert_eq!(state.scroll, 0);
 
     // 1st pg down moves cursor to bottom of current visible page without

@@ -203,8 +213,9 @@
     let mut state = AppState::new(
         run_pipeline_full(&diff, Some(new_content), None, PipelineOptions::default()),
         "test_repo".into(),
         temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
     );
     state.viewport_height = 20;
 
     // Jump to file 1 (file2.rs)

@@ -243,8 +254,9 @@
     let mut state = AppState::new(
         run_pipeline_full(&diff, Some(new_content), None, PipelineOptions::default()),
         "test_repo".into(),
         temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
     );
     state.viewport_height = 20;
 
     state.goto_line(30);

@@ -272,8 +284,9 @@
     let mut state = AppState::new(
         run_pipeline_full(&diff, Some(new_content), None, PipelineOptions::default()),
         "test_repo".into(),
         temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
     );
     state.viewport_height = 20;
 
     state.move_bottom();

@@ -298,8 +311,9 @@
             untracked_skipped: Vec::new(),
         },
         "test_repo".into(),
         temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
     );
 
     state.viewport_height = 0;
     assert_eq!(state.viewport_margin(), 1, "0 -> min 1");

@@ -356,8 +370,9 @@
     let mut state = AppState::new(
         run_pipeline_full(&diff, Some(new_content), None, PipelineOptions::default()),
         "test_repo".into(),
         temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
     );
     state.viewport_height = 20;
 
     assert_eq!(state.current_file_idx(), 0, "starts on file 0 (a.rs)");

@@ -461,8 +476,9 @@
     let mut state = AppState::new(
         run_pipeline_full(&diff, Some(new_content), None, PipelineOptions::default()),
         "test_repo".into(),
         temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
     );
     state.viewport_height = 20;
     state.last_content_width = 80;
 

@@ -526,8 +542,9 @@
     let mut state = AppState::new(
         run_pipeline_full(&diff, Some(new_content), None, PipelineOptions::default()),
         "test_repo".into(),
         temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
     );
     state.viewport_height = 20;
     state.last_content_width = 80;
 

@@ -586,8 +603,9 @@
             PipelineOptions::default(),
         ),
         "test_repo".into(),
         temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
     );
     state.viewport_height = 6;
     state.last_content_width = 80;
     let first = state.hunk_starts[0].flat;

@@ -646,8 +664,9 @@
             PipelineOptions::default(),
         ),
         "test_repo".into(),
         temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
     );
     state.viewport_height = 6;
     state.last_content_width = 80;
     state.row_idx = 0;

@@ -718,8 +737,9 @@
             PipelineOptions::default(),
         ),
         "test_repo".into(),
         temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
     );
     state.last_content_width = 80;
     let last = state.flat.len() - 1;
     assert!(last > 0, "fixture must have multiple rows");

@@ -774,8 +794,9 @@
     let mut state = AppState::new(
         run_pipeline_full(&diff, Some(new_content), None, PipelineOptions::default()),
         "test_repo".into(),
         temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
     );
     state.viewport_height = 20;
     state.last_content_width = 80;
     state.row_idx = 0;

@@ -855,8 +876,9 @@
             PipelineOptions::default(),
         ),
         "test_repo".into(),
         temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
     );
     state.viewport_height = 6;
     state.last_content_width = 80;
 

@@ -950,9 +972,14 @@
             raw_source: None,
         },
     );
 
-    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.viewport_height = 20;
     state.last_content_width = 80;
     // Untracked files collapse by default: banner only, no hunk starts.
     assert!(state.collapsed_files.contains(&0));

@@ -973,9 +1000,14 @@
 
 #[test]
 fn test_sub_row_navigation_through_notes_and_wrapped_lines() {
     let out = sample_output();
-    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.last_content_width = 80;
     state.viewport_height = 20;
 
     // Position cursor on row 2 (code row without hunk divider)

@@ -1034,9 +1066,14 @@
 
 #[test]
 fn test_viewport_scrolling_through_tall_content_without_min_vis_snap() {
     let out = sample_output();
-    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.last_content_width = 80;
     state.viewport_height = 10;
 
     state.row_idx = 1;

@@ -1067,9 +1104,14 @@
 #[test]
 fn test_viewport_scrolling_through_tall_wrapped_diff_line_without_min_vis_snap() {
     let mut out = sample_output();
     out.files[0].rows[0].text = "word ".repeat(300);
-    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.last_content_width = 80;
     state.viewport_height = 10;
 
     let target_row = state.first_row_of_file(0) + 1;

@@ -1096,9 +1138,14 @@
 
 #[test]
 fn test_hunk_divider_selectable_navigation() {
     let out = sample_output();
-    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.last_content_width = 80;
     assert!(state.flat[0].is_file_header);
     state.row_idx = 0;
     state.vis_line = 0;
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/notes/tests.rs</b> <code>(29kB ➞ 30kB: -16 +96)</code></summary>

```diff
@@ -99,9 +99,14 @@
 #[test]
 fn test_note_commit_persists_and_deletes() {
     let notes_file = tempfile::NamedTempFile::new().unwrap();
     let notes_path = notes_file.path().to_path_buf();
-    let mut state = AppState::new(sample_output(), "test_repo".into(), notes_path.clone());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        notes_path.clone(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     let file = state.current_file().unwrap().path.clone();
     state.note_draft = Some("check this **carefully**".into());
     state.commit_note_draft();

@@ -149,9 +154,14 @@
 #[test]
 fn test_note_commit_records_line_hash() {
     let notes_file = tempfile::NamedTempFile::new().unwrap();
     let notes_path = notes_file.path().to_path_buf();
-    let mut state = AppState::new(sample_output(), "test_repo".into(), notes_path);
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        notes_path,
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     let file = state.current_file().unwrap().path.clone();
     state.note_draft = Some("note with hash".into());
     state.commit_note_draft();

@@ -169,9 +179,14 @@
 #[test]
 fn test_note_callout_anchoring_and_banner_placement() {
     let notes_file = tempfile::NamedTempFile::new().unwrap();
     let notes_path = notes_file.path().to_path_buf();
-    let mut state = AppState::new(sample_output(), "test_repo".into(), notes_path);
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        notes_path,
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     let file = state.current_file().unwrap().path.clone();
     let banner_idx = state.first_row_of_file(state.current_file_idx());
 
     // 1. Note with matching line_hash anchors cleanly -> inline callout

@@ -275,9 +290,14 @@
 #[test]
 fn test_notes_dynamic_sync_updates_counts_and_preserves_banner_notes() {
     let notes_file = tempfile::NamedTempFile::new().unwrap();
     let notes_path = notes_file.path().to_path_buf();
-    let mut state = AppState::new(sample_output(), "test_repo".into(), notes_path);
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        notes_path,
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     let file = state.current_file().unwrap().path.clone();
     let banner_idx = state.first_row_of_file(state.current_file_idx());
 
     // Initially zero notes

@@ -332,9 +352,14 @@
 #[test]
 fn test_note_callouts_render_across_all_files_and_banners() {
     let notes_file = tempfile::NamedTempFile::new().unwrap();
     let notes_path = notes_file.path().to_path_buf();
-    let mut state = AppState::new(multi_file_output(), "test_repo".into(), notes_path);
+    let mut state = AppState::new(
+        multi_file_output(),
+        "test_repo".into(),
+        notes_path,
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     // Initial cursor is on file 0 (first.rs)
     assert_eq!(state.current_file_idx(), 0);
 

@@ -379,9 +404,14 @@
 #[test]
 fn test_note_callouts_on_collapsed_file_render_on_banner() {
     let notes_file = tempfile::NamedTempFile::new().unwrap();
     let notes_path = notes_file.path().to_path_buf();
-    let mut state = AppState::new(multi_file_output(), "test_repo".into(), notes_path);
+    let mut state = AppState::new(
+        multi_file_output(),
+        "test_repo".into(),
+        notes_path,
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     let matching_hash = hash_line_content("    let a = 20;");
     add_note(
         &mut state.notes,

@@ -427,9 +457,14 @@
 #[test]
 fn test_note_callouts_full_markdown_multiline_and_wrap() {
     let notes_file = tempfile::NamedTempFile::new().unwrap();
     let notes_path = notes_file.path().to_path_buf();
-    let mut state = AppState::new(multi_file_output(), "test_repo".into(), notes_path);
+    let mut state = AppState::new(
+        multi_file_output(),
+        "test_repo".into(),
+        notes_path,
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     let note_text = "Test *Markdown* **formatting:**\n\n`this is a code span` with a comment.\n\n* List item one\n* List item two with a very long line that should certainly wrap when the terminal width is constrained\n\n```bash\nif [ -f hello.txt ]; then\n  cat hello.txt\nfi\n```";
 
     let banner_idx = state.first_row_of_file(0);

@@ -532,9 +567,14 @@
 #[test]
 fn test_note_callout_gutter_band_and_terminal_line() {
     let notes_file = tempfile::NamedTempFile::new().unwrap();
     let notes_path = notes_file.path().to_path_buf();
-    let mut state = AppState::new(multi_file_output(), "test_repo".into(), notes_path);
+    let mut state = AppState::new(
+        multi_file_output(),
+        "test_repo".into(),
+        notes_path,
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     let banner_idx = state.first_row_of_file(0);
 
     add_note(
         &mut state.notes,

@@ -597,9 +637,14 @@
 #[test]
 fn test_note_callout_empty_text_renders_one_line() {
     let notes_file = tempfile::NamedTempFile::new().unwrap();
     let notes_path = notes_file.path().to_path_buf();
-    let mut state = AppState::new(multi_file_output(), "test_repo".into(), notes_path);
+    let mut state = AppState::new(
+        multi_file_output(),
+        "test_repo".into(),
+        notes_path,
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     let banner_idx = state.first_row_of_file(0);
 
     add_note(
         &mut state.notes,

@@ -627,9 +672,14 @@
 #[test]
 fn test_note_callout_long_line_wrapping() {
     let notes_file = tempfile::NamedTempFile::new().unwrap();
     let notes_path = notes_file.path().to_path_buf();
-    let mut state = AppState::new(multi_file_output(), "test_repo".into(), notes_path);
+    let mut state = AppState::new(
+        multi_file_output(),
+        "test_repo".into(),
+        notes_path,
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     let banner_idx = state.first_row_of_file(0);
 
     // A very long single line that will exceed the gutter + text_cols at
     // content_width = 50

@@ -682,9 +732,14 @@
 #[test]
 fn test_table_note_width_at_narrow_content_width() {
     let notes_file = tempfile::NamedTempFile::new().unwrap();
     let notes_path = notes_file.path().to_path_buf();
-    let mut state = AppState::new(sample_output(), "test_repo".into(), notes_path);
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        notes_path,
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     let banner_idx = state.first_row_of_file(0);
     let table = "| State & Style | Alignment & Code | Metrics | Long Tokens & Wrapping |\n| :--- | :---: | ---: | :--- |\n| ✅ **Ready** | `cargo test` | 100.0% | Normal text with multiple wrapped words |\n| 🔄 *Active* | [diffuse](https://diffuse.rs) | +42 ms | Supercalifragilisticexpialidocious |\n| ⬜ Pending | ~~deprecated~~ | $1,234.56 | `diffuse::render::terminal::wrap_cell` |\n| 🦀 **Mixed** 🚀 | *italic* & **bold** | -99 | **Bold across multiple lines when squashed** |\n| ⚠️ Warning | | 0.00 | Unicode: 👩‍💻 and 🇩🇪 |";
     add_note(
         &mut state.notes,

@@ -720,9 +775,14 @@
 #[test]
 fn test_targeted_note_deletion_multiple_notes_on_same_row() {
     let notes_file = tempfile::NamedTempFile::new().unwrap();
     let notes_path = notes_file.path().to_path_buf();
-    let mut state = AppState::new(sample_output(), "test_repo".into(), notes_path.clone());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        notes_path.clone(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     let file = state.current_file().unwrap().path.clone();
 
     // Commit two notes on the first code row
     state.note_draft = Some("First note".into());

@@ -764,9 +824,14 @@
 #[test]
 fn test_targeted_note_editing_preserves_id_and_updates_text() {
     let notes_file = tempfile::NamedTempFile::new().unwrap();
     let notes_path = notes_file.path().to_path_buf();
-    let mut state = AppState::new(sample_output(), "test_repo".into(), notes_path.clone());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        notes_path.clone(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     let file = state.current_file().unwrap().path.clone();
 
     state.note_draft = Some("Original comment text".into());
     state.commit_note_draft();

@@ -799,9 +864,14 @@
 #[test]
 fn test_delete_note_disabled_on_diff_row_without_selection() {
     let notes_file = tempfile::NamedTempFile::new().unwrap();
     let notes_path = notes_file.path().to_path_buf();
-    let mut state = AppState::new(sample_output(), "test_repo".into(), notes_path.clone());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        notes_path.clone(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     let file = state.current_file().unwrap().path.clone();
 
     state.note_draft = Some("Keep me safe".into());
     state.commit_note_draft();

@@ -821,9 +891,14 @@
 
 #[test]
 fn test_style_focused_note_line() {
     use crate::app::notes::style_focused_note_line;
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.note_draft = Some("test note".into());
     state.commit_note_draft();
     let callouts = state.note_callouts(80);
     let note_line = callouts.values().next().unwrap().first().unwrap();

@@ -860,9 +935,14 @@
 }
 
 #[test]
 fn test_multiline_note_stripe_entirely_cyan_when_cursor_on_any_line() {
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.note_draft = Some("- First line\n- Second line\n- Third line".into());
     state.commit_note_draft();
 
     // Row 1 has: vis_line 0 = hunk div, vis_line 1 = code seg,
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/render.rs</b> <code>(39kB ➞ 41kB: -37 +73)</code></summary>

```diff
@@ -2,9 +2,9 @@
 
 use ratatui::{
     Frame,
     layout::{Constraint, Direction, Layout},
-    style::{Color, Style},
+    style::Style,
     widgets::Paragraph,
 };
 
 use crate::{

@@ -46,8 +46,9 @@
             Some(self.output.total_counts()),
             Some(&self.output.branch),
             self.commit_range.as_deref(),
             self.target.is_staged(),
+            &self.theme.palette,
         ));
 
         // Secondary status bar
         let total_files = self.output.files.len();

@@ -67,16 +68,19 @@
             is_streaming: self.is_streaming,
             streaming_dot: self.streaming_dot(),
             file: f,
             hunk_counts,
+            theme: &self.theme,
         }));
 
         // Ephemeral action feedback (note saved/deleted, git ops, ...)
         if let Some((msg, is_ok)) = self.status_message.clone() {
-            lines.push(format!(
-                "\x1b[{}m {msg}\x1b[39m",
-                if is_ok { "38;5;120" } else { "38;5;203" }
-            ));
+            let color = if is_ok {
+                self.theme.palette.header_staged
+            } else {
+                self.theme.palette.count_dels
+            };
+            lines.push(format!("{} {msg}\x1b[39m", color.fg_code()));
         }
 
         if let Some(f) = f {
             // Inline note draft if active

@@ -136,27 +140,30 @@
             self.last_viewport_start = viewport_start_line;
             self.viewport_height = vh;
             self.screen_height = height;
 
-            lines.push("\x1b[38;5;244m No diff to display.\x1b[0m".to_string());
+            lines.push(format!(
+                "{} No diff to display.\x1b[0m",
+                self.theme.palette.status_bar_dim.fg_code()
+            ));
             for _ in 1..vh {
                 lines.push(String::new());
             }
         }
 
-        let (divider, ribbon) = render_bottom_ribbon(width);
+        let (divider, ribbon) = render_bottom_ribbon(width, &self.theme.palette);
         lines.push(divider);
         lines.push(ribbon);
 
         // Help modal overlays the full screen when toggled on.
         if self.show_help {
-            lines = render_help_modal(width, height);
+            lines = render_help_modal(width, height, &self.theme);
         }
 
         // File finder dialog overlays the full screen with top finder + bottom
         // preview when active.
         if let Some(finder) = &self.file_finder {
-            lines = render_finder_modal(&self.output, finder, width, height);
+            lines = render_finder_modal(&self.output, finder, width, height, &self.theme);
         }
 
         lines.truncate(height);
 

@@ -434,9 +441,9 @@
         let mut chunk_idx = 0;
 
         // 1. Header Bar
         let common_prefix = self.output.common_directory_prefix();
-        let header_line = crate::view::header_bar_line_themed(
+        let header_line = crate::view::header_bar_line(
             &self.repo,
             &self.theme,
             common_prefix.as_deref(),
             Some(self.output.total_counts()),

@@ -470,21 +477,27 @@
             is_streaming: self.is_streaming,
             streaming_dot: self.streaming_dot(),
             file,
             hunk_counts,
+            theme: &self.theme,
         };
         let status_line = status_bar_line(status_ctx);
-        f.render_widget(Paragraph::new(status_line), main_chunks[chunk_idx]);
+        let status_bg = crate::view::to_color(self.theme.palette.status_bar_bg);
+        f.render_widget(
+            Paragraph::new(status_line).style(Style::default().bg(status_bg)),
+            main_chunks[chunk_idx],
+        );
         chunk_idx += 1;
 
         // 3. Status Message
         if let Some((ref msg, is_ok)) = self.status_message {
             let color = if is_ok {
-                Color::Indexed(120)
+                crate::view::to_color(self.theme.palette.header_staged)
             } else {
-                Color::Indexed(203)
+                crate::view::to_color(self.theme.palette.count_dels)
             };
-            let p = Paragraph::new(format!(" {msg}")).style(Style::default().fg(color));
+            let bg = crate::view::to_color(self.theme.palette.bg_base);
+            let p = Paragraph::new(format!(" {msg}")).style(Style::default().fg(color).bg(bg));
             f.render_widget(p, main_chunks[chunk_idx]);
             chunk_idx += 1;
         }
 

@@ -492,25 +505,32 @@
         chunk_idx += 1;
         let ribbon_area = main_chunks[chunk_idx];
 
         let Some(file) = file else {
-            let p = Paragraph::new(" No diff to display.")
-                .style(Style::default().fg(Color::Indexed(244)));
+            let bg = crate::view::to_color(self.theme.palette.bg_base);
+            let p = Paragraph::new(" No diff to display.").style(
+                Style::default()
+                    .fg(crate::view::to_color(self.theme.palette.status_bar_dim))
+                    .bg(bg),
+            );
             f.render_widget(p, diff_area);
 
-            let (div_line, rib_line) = bottom_ribbon_lines(main_width);
-            f.render_widget(Paragraph::new(vec![div_line, rib_line]), ribbon_area);
+            let (div_line, rib_line) = bottom_ribbon_lines(main_width, &self.theme.palette);
+            f.render_widget(
+                Paragraph::new(vec![div_line, rib_line]).style(Style::default().bg(bg)),
+                ribbon_area,
+            );
 
             self.last_viewport_start = diff_area.y as usize;
             self.viewport_height = diff_area.height as usize;
             self.last_content_width = main_width;
             self.screen_height = track_h;
 
             if self.show_help {
-                crate::view::render_help_modal_widget(f, area);
+                crate::view::render_help_modal_widget(f, &self.theme, area);
             }
             if let Some(ref finder) = self.file_finder {
-                crate::view::render_finder_modal_widget(f, &self.output, finder, area);
+                crate::view::render_finder_modal_widget(f, &self.output, finder, &self.theme, area);
             }
             return;
         };
 

@@ -536,9 +556,14 @@
         let paragraph_lines: Vec<ratatui::text::Line> = grid_lines
             .into_iter()
             .map(|l| crate::view::ansi_to_ratatui_line(&l))
             .collect();
-        f.render_widget(Paragraph::new(paragraph_lines), diff_area);
+        let diff_bg = crate::view::to_color(self.theme.palette.bg_base);
+        let diff_fg = crate::view::to_color(self.theme.palette.ctx_fg);
+        f.render_widget(
+            Paragraph::new(paragraph_lines).style(Style::default().fg(diff_fg).bg(diff_bg)),
+            diff_area,
+        );
 
         // 5. Full-height scrollbar column.
         if let Some(bar) = bar_area
             && has_scrollbar

@@ -559,14 +584,22 @@
             let bar_lines: Vec<ratatui::text::Line> = bar_strings
                 .iter()
                 .map(|l| crate::view::ansi_to_ratatui_line(l))
                 .collect();
-            f.render_widget(Paragraph::new(bar_lines), bar);
+            let track_bg = crate::view::to_color(self.theme.palette.scrollbar_track);
+            f.render_widget(
+                Paragraph::new(bar_lines).style(Style::default().bg(track_bg)),
+                bar,
+            );
         }
 
         // 6. Bottom Ribbon
-        let (div_line, rib_line) = bottom_ribbon_lines(main_width);
-        f.render_widget(Paragraph::new(vec![div_line, rib_line]), ribbon_area);
+        let (div_line, rib_line) = bottom_ribbon_lines(main_width, &self.theme.palette);
+        let rib_bg = crate::view::to_color(self.theme.palette.bg_base);
+        f.render_widget(
+            Paragraph::new(vec![div_line, rib_line]).style(Style::default().bg(rib_bg)),
+            ribbon_area,
+        );
 
         // Update viewport metrics for diff area
         self.last_viewport_start = diff_area.y as usize;
         self.viewport_height = diff_area.height as usize;

@@ -574,14 +607,14 @@
         self.screen_height = track_h;
 
         // 6. Help Modal Overlay
         if self.show_help {
-            crate::view::render_help_modal_widget(f, area);
+            crate::view::render_help_modal_widget(f, &self.theme, area);
         }
 
         // 7. File Finder Modal Overlay
         if let Some(ref finder) = self.file_finder {
-            crate::view::render_finder_modal_widget(f, &self.output, finder, area);
+            crate::view::render_finder_modal_widget(f, &self.output, finder, &self.theme, area);
         }
 
         // 8. Note Draft Modal Overlay
         if self.note_draft.is_some() || self.note_editor.is_some() {

@@ -608,8 +641,9 @@
                 f,
                 &loc,
                 draft,
                 self.note_editor.as_mut(),
+                &self.theme,
                 note_area,
             );
         }
     }

@@ -755,9 +789,9 @@
                     if vis_i >= self.scroll && vis_i < self.scroll + max_rows {
                         let is_selected = idx == self.row_idx && self.vis_line == s_idx;
                         let seg_start = s_idx * text_cols;
                         line_src.push(Some(idx));
-                        lines.push(crate::view::diff_grid::render_hunk_divider_segment_themed(
+                        lines.push(crate::view::diff_grid::render_hunk_divider_segment(
                             crate::render::Badge {
                                 idx: div_hi,
                                 total: self.output.files[div_fi].hunks.len(),
                             },

@@ -788,9 +822,9 @@
                         let is_current = item.file_idx == self.current_file_idx();
                         let text_cols = content_width.max(1);
                         let seg_start = s_idx * text_cols;
                         line_src.push(Some(idx));
-                        lines.push(crate::view::diff_grid::render_file_header_segment_themed(
+                        lines.push(crate::view::diff_grid::render_file_header_segment(
                             file_obj,
                             crate::render::Badge {
                                 idx: item.file_idx,
                                 total: self.output.files.len(),

@@ -833,8 +867,9 @@
                             &piece,
                             is_selected,
                             in_band && !is_selected,
                             is_last_seg,
+                            &self.theme,
                         ));
                     }
                     vis_i += 1;
                 }

@@ -843,9 +878,9 @@
                 for s_idx in 0..seg_count {
                     if vis_i >= self.scroll && vis_i < self.scroll + max_rows {
                         let is_selected = idx == self.row_idx && self.vis_line == div_segs + s_idx;
                         let pfx = if s_idx == 0 {
-                            crate::render::styled_prefix_themed(
+                            crate::render::styled_prefix(
                                 r.kind,
                                 r.mov_side,
                                 r.new_line,
                                 r.old_line,

@@ -868,8 +903,9 @@
                                 &piece,
                                 is_selected,
                                 in_band && !is_selected,
                                 is_last_seg,
+                                &self.theme,
                             )
                         } else {
                             let text_cols = content_width.saturating_sub(6).max(1);
                             let seg_start = s_idx * text_cols;

@@ -953,17 +989,16 @@
                     if vis_i >= self.scroll && vis_i < self.scroll + max_rows {
                         let is_selected =
                             idx == self.row_idx && self.vis_line == bottom_div_vis_start + s_idx;
                         let seg_start = s_idx * text_cols;
-                        let bottom_div =
-                            crate::view::diff_grid::render_bottom_gap_divider_segment_themed(
-                                gap,
-                                is_cur,
-                                is_selected,
-                                seg_start,
-                                content_width,
-                                &self.theme,
-                            );
+                        let bottom_div = crate::view::diff_grid::render_bottom_gap_divider_segment(
+                            gap,
+                            is_cur,
+                            is_selected,
+                            seg_start,
+                            content_width,
+                            &self.theme,
+                        );
                         line_src.push(Some(idx));
                         lines.push(bottom_div);
                     }
                     vis_i += 1;
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/selection/tests.rs</b> <code>(4kB ➞ 4.3kB: -4 +24)</code></summary>

```diff
@@ -37,9 +37,14 @@
 }
 
 #[test]
 fn test_selection_anchor_span_snaps_to_coord_rows() {
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     // flat[0] is the file header (no coordinate); AppState starts on the
     // first coordinate row (1020). The engine pads the hunk with empty
     // above-context rows (1022-1024), then the real rows: ctx
     // " let x = 1;" (1025), the mod pair (1026), the add (1027). Walk to

@@ -65,9 +70,14 @@
 }
 
 #[test]
 fn test_selection_v_confirm_clears_anchor_and_band_renders() {
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     for _ in 0..3 {
         state.move_down();
     }
     state.start_or_confirm_selection();

@@ -96,9 +106,14 @@
 }
 
 #[test]
 fn test_selection_requires_coord_rows() {
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     // Anchor on the file header (no coordinate) and confirm in place: the
     // range collapses onto the header which carries no line number, so
     // the reference computes no selection.
     state.row_idx = 0;

@@ -109,9 +124,14 @@
     assert!(state.confirmed_sel.is_none(), "header has no coordinate");
 
     // Anchoring on the header then walking onto a coordinate row snaps
     // the low end down to the first coordinate row of the file.
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.row_idx = 0;
     state.vis_line = 0;
     state.start_or_confirm_selection();
     state.move_down();
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/sync/tests.rs</b> <code>(3.7kB ➞ 3.9kB: -2 +12)</code></summary>

```diff
@@ -31,9 +31,14 @@
         branch: "main".into(),
         untracked_skipped: Vec::new(),
     };
 
-    let mut state = AppState::new(initial_output, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        initial_output,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.is_streaming = true;
     assert_eq!(state.output.files.len(), 0);
 
     let files: Vec<OutputFile> = consumer.collect();

@@ -77,9 +82,14 @@
 
     // Simulate streaming: start with empty AppState and append files one by one
     let mut empty_output = output.clone();
     empty_output.files.clear();
-    let mut state = AppState::new(empty_output, "diffuse".into(), temp_notes_path());
+    let mut state = AppState::new(
+        empty_output,
+        "diffuse".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     for file in output.files {
         state.append_file(file);
     }
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/tests.rs</b> <code>(141kB ➞ 148kB: -97 +481)</code></summary>

```diff
@@ -50,10 +50,15 @@
 }
 
 #[test]
 fn test_with_theme_builder_sets_theme() {
-    let state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path())
-        .with_theme(crate::render::DiffuseTheme::DEFAULT);
+    let state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    )
+    .with_theme(crate::render::DiffuseTheme::DEFAULT);
     assert_eq!(state.theme, crate::render::DiffuseTheme::DEFAULT);
 }
 
 #[test]

@@ -90,8 +95,9 @@
             PipelineOptions::default(),
         ),
         "test_repo".into(),
         temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
     );
     state.render_frame(120, 30);
 
     assert!(!state.collapsed_files.contains(&0), "starts expanded");

@@ -144,9 +150,14 @@
 #[test]
 fn test_note_commit_persists_and_deletes() {
     let notes_file = tempfile::NamedTempFile::new().unwrap();
     let notes_path = notes_file.path().to_path_buf();
-    let mut state = AppState::new(sample_output(), "test_repo".into(), notes_path.clone());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        notes_path.clone(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     let file = state.current_file().unwrap().path.clone();
     state.note_draft = Some("check this **carefully**".into());
     state.commit_note_draft();

@@ -192,9 +203,14 @@
 }
 
 #[test]
 fn test_help_modal_toggles_and_renders() {
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     let plain = state.render_frame(100, 30);
     assert!(
         !plain.contains("KEY BINDINGS"),

@@ -211,9 +227,14 @@
 }
 
 #[test]
 fn test_selection_anchor_span_snaps_to_coord_rows() {
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     // flat[0] is the file header (no coordinate); AppState starts on the
     // first coordinate row (1020). The engine pads the hunk with empty
     // above-context rows (1022-1024), then the real rows: ctx
     // " let x = 1;" (1025), the mod pair (1026), the add (1027). Walk to

@@ -239,9 +260,14 @@
 }
 
 #[test]
 fn test_selection_v_confirm_clears_anchor_and_band_renders() {
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     for _ in 0..3 {
         state.move_down();
     }
     state.start_or_confirm_selection();

@@ -270,9 +296,14 @@
 }
 
 #[test]
 fn test_selection_requires_coord_rows() {
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     // Anchor on the file header (no coordinate) and confirm in place: the
     // range collapses onto the header which carries no line number, so
     // the reference computes no selection.
     state.row_idx = 0;

@@ -283,9 +314,14 @@
     assert!(state.confirmed_sel.is_none(), "header has no coordinate");
 
     // Anchoring on the header then walking onto a coordinate row snaps
     // the low end down to the first coordinate row of the file.
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.row_idx = 0;
     state.vis_line = 0;
     state.start_or_confirm_selection();
     state.move_down();

@@ -297,9 +333,14 @@
 }
 
 #[test]
 fn test_raw_diff_uncollapses_mod_and_renders() {
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     assert!(!state.raw_diff);
     state.toggle_raw_diff();
     assert!(state.raw_diff);
 

@@ -339,9 +380,14 @@
 }
 
 #[test]
 fn test_raw_diff_toggle_anchors_cursor() {
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     // flat[5] is the mod pair (new 1026); walk onto it.
     for _ in 0..4 {
         state.move_down();
     }

@@ -389,9 +435,14 @@
         Some(new_content),
         Some(old_content),
         PipelineOptions::default(),
     );
-    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.toggle_raw_diff();
     assert!(state.raw_diff);
 
     let kinds: Vec<RowKind> = state

@@ -435,9 +486,14 @@
     let new_content = [("test.rs".to_string(), lines.join("\n") + "\n")]
         .into_iter()
         .collect();
     let out = run_pipeline_full(diff, Some(new_content), None, PipelineOptions::default());
-    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.viewport_height = 10;
     state.last_content_width = 80;
     state.render_frame(80, 10);
 

@@ -477,9 +533,14 @@
     let new_content = [("test.rs".to_string(), "let short = 2;\n".to_string())]
         .into_iter()
         .collect();
     let out = run_pipeline_full(diff, Some(new_content), None, PipelineOptions::default());
-    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.viewport_height = 20;
     state.toggle_raw_diff();
     assert!(state.raw_diff);
 

@@ -515,9 +576,14 @@
         )]
         .into_iter()
         .collect();
     let out = run_pipeline_full(diff, Some(new_content), None, PipelineOptions::default());
-    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.viewport_height = 20;
     state.toggle_raw_diff();
     assert!(state.raw_diff);
 

@@ -565,9 +631,14 @@
         Some(new_content),
         Some(old_content),
         PipelineOptions::default(),
     );
-    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.viewport_height = 20;
 
     // Switch to raw diff
     state.toggle_raw_diff();

@@ -743,9 +814,14 @@
      }
  }
 "#;
     let out = run_pipeline_full(diff, None, None, PipelineOptions::default());
-    let mut state = AppState::new(out, "mirage".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "mirage".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     // Exact reproduction test matching user's terminal geometry (74 rows, 300
     // cols) on mirage.work
     let vis_idx_115 = state

@@ -905,9 +981,15 @@
         branch: String::new(),
         untracked_skipped: vec![],
     };
 
-    let mut state = AppState::new(output, "opt_1".into(), temp_notes_path()).with_expand_lines(6);
+    let mut state = AppState::new(
+        output,
+        "opt_1".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    )
+    .with_expand_lines(6);
 
     // Find collapse/mod.rs file index
     let fi = state
         .output

@@ -1002,9 +1084,15 @@
         branch: String::new(),
         untracked_skipped: vec![],
     };
 
-    let mut state = AppState::new(output, "opt_1".into(), temp_notes_path()).with_expand_lines(6);
+    let mut state = AppState::new(
+        output,
+        "opt_1".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    )
+    .with_expand_lines(6);
 
     // Find collapse/mod.rs file index
     let fi = state
         .output

@@ -1156,9 +1244,15 @@
             .into_iter()
             .collect();
     let output = run_pipeline_full(diff, Some(new_content), None, PipelineOptions::default());
 
-    let mut state = AppState::new(output, "mirage".into(), temp_notes_path()).with_expand_lines(6);
+    let mut state = AppState::new(
+        output,
+        "mirage".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    )
+    .with_expand_lines(6);
 
     let fi = state
         .output
         .files

@@ -1228,9 +1322,14 @@
     let output = PipelineInput::new(diff)
         .with_new_content(contents)
         .with_old_content(old_contents)
         .run();
-    let mut state = AppState::new(output, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        output,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     let fi = 0;
     let gap = state.hunk_leading_gap(fi, 0);
     assert_eq!(gap, 6, "6 lines hidden before H1");

@@ -1342,10 +1441,15 @@
     let output = PipelineInput::new(diff)
         .with_new_content(contents)
         .with_old_content(old_contents)
         .run();
-    let mut state =
-        AppState::new(output, "test_repo".into(), temp_notes_path()).with_expand_lines(12);
+    let mut state = AppState::new(
+        output,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    )
+    .with_expand_lines(12);
 
     let fi = 0;
     assert_eq!(state.output.files[fi].hunks.len(), 2);
     let gap = state.hunk_leading_gap(fi, 1);

@@ -1519,10 +1623,15 @@
     let output = PipelineInput::new(diff)
         .with_new_content(contents)
         .with_old_content(old_contents)
         .run();
-    let mut state =
-        AppState::new(output, "test_repo".into(), temp_notes_path()).with_expand_lines(6);
+    let mut state = AppState::new(
+        output,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    )
+    .with_expand_lines(6);
 
     let fi = 0;
     // Narrow terminal: divider text (~60 chars) wraps across two segments
     state.render_frame(48, 30);

@@ -1643,9 +1752,14 @@
         .with_old_content(old_contents)
         .run();
     // Narrow: the divider (~60 chars with the gap tail) wraps to 2 segs.
     let (w, h) = (48, 16);
-    let mut state = AppState::new(output.clone(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        output.clone(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.render_frame(w, h);
     let vh = state.viewport_height;
     let (_, _, _, total) = state.visual_geometry(state.last_content_width);
     let max_scroll = total.saturating_sub(vh);

@@ -1659,9 +1773,14 @@
     for t in [0, 5, max_scroll / 2, max_scroll] {
         // Fresh state per target: cursor placement must not leak across
         // probes. Skip targets inside a divider's own segments (whole-
         // divider display is standing behavior there).
-        let mut probe = AppState::new(state.output.clone(), "test_repo".into(), temp_notes_path());
+        let mut probe = AppState::new(
+            state.output.clone(),
+            "test_repo".into(),
+            temp_notes_path(),
+            crate::render::DiffuseTheme::DEFAULT,
+        );
         probe.render_frame(w, h);
         let (starts, _, _, _) = probe.visual_geometry(probe.last_content_width);
         let on_div_seg = probe.hunk_starts.iter().any(|hs| {
             let s = starts[hs.flat];

@@ -1741,9 +1860,14 @@
     let output = PipelineInput::new(diff)
         .with_new_content(contents)
         .with_old_content(old_contents)
         .run();
-    let mut state = AppState::new(output, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        output,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     state.render_frame(80, 16);
     let cw = state.last_content_width;
     let ho = state.last_viewport_start;

@@ -1861,9 +1985,14 @@
 
     // Character index of the ▲ glyph in hunk 2's divider text.
     let hk = output.files[0].hunks[1].clone();
     let gap_probe = {
-        let tmp = AppState::new(output.clone(), "test_repo".into(), temp_notes_path());
+        let tmp = AppState::new(
+            output.clone(),
+            "test_repo".into(),
+            temp_notes_path(),
+            crate::render::DiffuseTheme::DEFAULT,
+        );
         tmp.hunk_leading_gap(0, 1)
     };
     assert!(gap_probe > 0, "need a hidden gap for arrow hits");
     let txt = hunk_divider_text(

@@ -1878,9 +2007,14 @@
     let c = txt[..up_idx].chars().count();
 
     // Case 1: glyph at a segment end (width c+1) is hit from the next
     // segment's first cell.
-    let mut state = AppState::new(output.clone(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        output.clone(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     let width_end = c + 1;
     state.render_frame(width_end, 40);
     assert!(
         state.last_content_width == width_end,

@@ -1912,9 +2046,14 @@
     );
 
     // Cases 2&3: glyph at a segment start (width c) is hit from the
     // previous segment's last cell.
-    let mut state = AppState::new(output, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        output,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.render_frame(c, 40);
     assert!(
         state.last_content_width == c,
         "no scrollbar may appear or the column math shifts"

@@ -1954,9 +2093,14 @@
     for i in 1..=60 {
         diff.push_str(&format!("+line {i}\n"));
     }
     let out = run_pipeline_full(&diff, None, None, PipelineOptions::default());
-    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     let frame = state.render_frame(80, 30);
     let cw = state.last_content_width;
     let ho = state.last_viewport_start;
     let vh = state.viewport_height;

@@ -1987,9 +2131,14 @@
     for i in 1..=60 {
         diff.push_str(&format!("+line {i}\n"));
     }
     let out = run_pipeline_full(&diff, None, None, PipelineOptions::default());
-    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.render_frame(80, 30);
     let vh = state.viewport_height;
     let track_h = state.screen_height;
     state.scroll_to_visual(20);

@@ -2047,9 +2196,14 @@
     for i in 1..=60 {
         diff.push_str(&format!("+line {i}\n"));
     }
     let out = run_pipeline_full(&diff, None, None, PipelineOptions::default());
-    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.render_frame(80, 24);
     let vh = state.viewport_height;
     let track_h = state.screen_height;
     let header_offset = state.last_viewport_start;

@@ -2105,9 +2259,14 @@
     for i in 1..=60 {
         diff.push_str(&format!("+line {i}\n"));
     }
     let out = run_pipeline_full(&diff, None, None, PipelineOptions::default());
-    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.render_frame(80, 24);
     let vh = state.viewport_height;
     let track_h = state.screen_height;
     state.scroll_to_visual(20);

@@ -2156,9 +2315,14 @@
     for i in 1..=60 {
         diff.push_str(&format!("+line {i}\n"));
     }
     let out = run_pipeline_full(&diff, None, None, PipelineOptions::default());
-    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     let backend = TestBackend::new(80, 20);
     let mut terminal = Terminal::new(backend).unwrap();
     terminal

@@ -2244,10 +2408,15 @@
     let output = PipelineInput::new(diff)
         .with_new_content(contents)
         .with_old_content(old_contents)
         .run();
-    let mut state =
-        AppState::new(output, "test_repo".into(), temp_notes_path()).with_expand_lines(6);
+    let mut state = AppState::new(
+        output,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    )
+    .with_expand_lines(6);
 
     let fi = 0;
 
     // Park the cursor on an EARLY row of H1 (far above the H2 divider).

@@ -2389,10 +2558,15 @@
     let output = PipelineInput::new(diff)
         .with_new_content(contents)
         .with_old_content(old_contents)
         .run();
-    let mut state =
-        AppState::new(output, "test_repo".into(), temp_notes_path()).with_expand_lines(6);
+    let mut state = AppState::new(
+        output,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    )
+    .with_expand_lines(6);
 
     let fi = 0;
     assert_eq!(state.output.files[fi].hunks.len(), 2);
     // Anchor = first content row of H2 (the line directly below divider)

@@ -2491,9 +2665,14 @@
 +    println!("new");
  }
 "#;
     let out = run_pipeline_full(diff, None, None, PipelineOptions::default());
-    let mut state = AppState::new(out, "diffuse".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "diffuse".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.status_message = Some(("Saved note".to_string(), true));
 
     let backend = TestBackend::new(80, 24);
     let mut terminal = Terminal::new(backend).unwrap();

@@ -2553,9 +2732,14 @@
 +    println!("new");
  }
 "#;
     let out = run_pipeline_full(diff, None, None, PipelineOptions::default());
-    let mut state = AppState::new(out, "diffuse".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "diffuse".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     // 1. Help Modal Active
     state.show_help = true;
     let backend = TestBackend::new(80, 24);

@@ -2614,9 +2798,14 @@
 -checksum = "1111"
 +checksum = "2222"
 "#;
     let out = run_pipeline_full(diff, None, None, PipelineOptions::default());
-    let mut state = AppState::new(out, "diffuse".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "diffuse".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     let backend = TestBackend::new(80, 24);
     let mut terminal = Terminal::new(backend).unwrap();
 

@@ -2664,9 +2853,14 @@
 +fn new_two() {}
 +fn new_three() {}
 "#;
     let out = run_pipeline_full(diff, None, None, PipelineOptions::default());
-    let mut state = AppState::new(out, "diffuse".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "diffuse".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     // Select range
     state.start_or_confirm_selection();
     state.move_down();

@@ -2712,9 +2906,14 @@
 +fn two_new() {}
  fn three() {}
 "#;
     let out = run_pipeline_full(diff, None, None, PipelineOptions::default());
-    let mut state = AppState::new(out, "diffuse".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "diffuse".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     let backend = TestBackend::new(80, 24);
     let mut terminal = Terminal::new(backend).unwrap();
 

@@ -2742,9 +2941,14 @@
 #[test]
 fn test_event_paste_into_note_modal() {
     let diff = "diff --git a/a.rs b/a.rs\n--- a/a.rs\n+++ b/a.rs\n@@ -1,1 +1,1 @@\n-old\n+new\n";
     let out = run_pipeline_full(diff, None, None, PipelineOptions::default());
-    let mut state = AppState::new(out, "diffuse".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "diffuse".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     state.execute(TuiCommand::StartNoteDraft);
     assert_eq!(state.note_draft, Some(String::new()));
 

@@ -2764,9 +2968,14 @@
 #[test]
 fn test_event_paste_into_file_finder() {
     let diff = "diff --git a/src/main.rs b/src/main.rs\n--- a/src/main.rs\n+++ b/src/main.rs\n@@ -1,1 +1,1 @@\n-old\n+new\n";
     let out = run_pipeline_full(diff, None, None, PipelineOptions::default());
-    let mut state = AppState::new(out, "diffuse".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "diffuse".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     state.execute(TuiCommand::OpenFileFinder);
     assert!(state.file_finder.is_some());
 

@@ -2787,9 +2996,14 @@
         diff.push_str(&format!("+new line {i}\n"));
     }
 
     let out = run_pipeline_full(&diff, None, None, PipelineOptions::default());
-    let mut state = AppState::new(out, "diffuse".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "diffuse".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     state.execute(TuiCommand::StartNoteDraft);
     assert!(state.note_draft.is_some());
 

@@ -2848,9 +3062,14 @@
         branch: String::new(),
         untracked_skipped: vec![],
     };
 
-    let mut state = AppState::new(output, "opt_1".into(), temp_notes_path());
+    let mut state = AppState::new(
+        output,
+        "opt_1".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     // Find collapse/mod.rs file index
     let fi = state
         .output

@@ -2922,10 +3141,15 @@
     let output = PipelineInput::new(diff)
         .with_new_content(contents.clone())
         .with_old_content(contents)
         .run();
-    let mut state =
-        AppState::new(output, "test_repo".into(), temp_notes_path()).with_expand_lines(6);
+    let mut state = AppState::new(
+        output,
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    )
+    .with_expand_lines(6);
     state.render_frame(120, 30);
     let fi = 0;
     let gap = state.hunk_leading_gap(fi, 1);
     assert_eq!(gap, 14);

@@ -2981,9 +3205,14 @@
 }
 
 #[test]
 fn test_file_header_indicator_hit_rectangle_three_chars_wide() {
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.render_frame(80, 20);
     let click_row = state.last_viewport_start;
     let c = crate::view::diff_grid::FILE_HEADER_INDICATOR_COL;
 

@@ -3033,9 +3262,14 @@
 }
 
 #[test]
 fn test_mouse_click_hunk_header_selects_hunk_divider() {
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.render_frame(120, 40);
 
     let (starts, _, _, _) = state.visual_geometry(state.last_content_width);
     let target_flat = state

@@ -3076,9 +3310,14 @@
 }
 
 #[test]
 fn test_mouse_click_note_line_selects_note() {
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.row_idx = 1;
     state.vis_line = 0;
     state.note_draft = Some("Review this line".into());
     state.commit_note_draft();

@@ -3117,9 +3356,14 @@
 }
 
 #[test]
 fn test_mouse_click_multiline_note_selects_specific_line() {
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.row_idx = 1;
     state.vis_line = 0;
     state.note_draft = Some("Line 1\n\nLine 2".into());
     state.commit_note_draft();

@@ -3158,9 +3402,14 @@
 }
 
 #[test]
 fn test_mouse_click_diff_row_with_hunk_divider_selects_code_row() {
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.render_frame(120, 40);
 
     let (starts, _, _, _) = state.visual_geometry(state.last_content_width);
     let cw = state.last_content_width;

@@ -3197,9 +3446,14 @@
         files: Vec::new(),
         branch: "main".into(),
         untracked_skipped: Vec::new(),
     };
-    let mut state = AppState::new(empty_output, "my_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        empty_output,
+        "my_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     let frame = state.render_frame(120, 20);
 
     // Header bar with repo name
     assert!(frame.contains("my_repo"), "frame must include repo name");

@@ -3232,9 +3486,14 @@
         files: Vec::new(),
         branch: "feature-branch".into(),
         untracked_skipped: Vec::new(),
     };
-    let mut state = AppState::new(empty_output, "demo_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        empty_output,
+        "demo_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     let backend = TestBackend::new(120, 20);
     let mut terminal = Terminal::new(backend).unwrap();
 
     terminal

@@ -3304,10 +3563,15 @@
         branch: "work".into(),
         untracked_skipped: vec![],
     };
 
-    let mut state = AppState::new(output, "demo_repo".into(), temp_notes_path())
-        .with_commit_range(Some("3f05a71..7e0caab".into()));
+    let mut state = AppState::new(
+        output,
+        "demo_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    )
+    .with_commit_range(Some("3f05a71..7e0caab".into()));
 
     let frame = terminal
         .draw(|f| {
             state.render_ratatui_frame(f);

@@ -3349,9 +3613,15 @@
         diffuse_core::Repo::from_name("my_repo"),
         vec![],
         true,
     );
-    let mut state = AppState::new(output, "my_repo".into(), temp_notes_path()).with_target(target);
+    let mut state = AppState::new(
+        output,
+        "my_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    )
+    .with_target(target);
     let mut terminal = ratatui::Terminal::new(ratatui::backend::TestBackend::new(80, 24)).unwrap();
     let frame = terminal
         .draw(|f| {
             state.render_ratatui_frame(f);

@@ -3374,9 +3644,14 @@
         files: vec![],
         branch: "work".into(),
         untracked_skipped: vec![],
     };
-    let mut state = AppState::new(output, "repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        output,
+        "repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     // When not streaming, dot is always "●"
     state.is_streaming = false;
     assert_eq!(state.streaming_dot(), "●");

@@ -3418,9 +3693,14 @@
 
 #[test]
 fn test_viewport_line_origin_describes_file_and_row() {
     use crate::types::FlatRow;
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     // Banner row of the only file.
     let desc = state.viewport_line_origin(Some(0));
     assert!(

@@ -3491,9 +3771,14 @@
     let diff = format!(
         "diff --git a/crates/diffuse-core/src/lib.rs b/crates/diffuse-core/src/lib.rs\n--- a/crates/diffuse-core/src/lib.rs\n+++ b/crates/diffuse-core/src/lib.rs\n{hunks}"
     );
     let out = run_pipeline_full(&diff, None, None, PipelineOptions::default());
-    let mut state = AppState::new(out, "diffuse".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "diffuse".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
 
     let backend = TestBackend::new(48, 24);
     let mut terminal = Terminal::new(backend).unwrap();
     terminal

@@ -3550,9 +3835,14 @@
 }
 
 #[test]
 fn test_mouse_click_end_of_hunks_divider_selects() {
-    let mut state = AppState::new(trailing_gap_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        trailing_gap_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     state.render_frame(120, 40);
 
     let fi = 0;
     let gap = state.hunk_trailing_gap(fi);

@@ -3601,10 +3891,15 @@
 }
 
 #[test]
 fn test_mouse_click_end_of_hunks_divider_arrow_expands() {
-    let mut state = AppState::new(trailing_gap_output(), "test_repo".into(), temp_notes_path())
-        .with_expand_lines(5);
+    let mut state = AppState::new(
+        trailing_gap_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    )
+    .with_expand_lines(5);
     state.render_frame(120, 40);
 
     let fi = 0;
     let gap_before = state.hunk_trailing_gap(fi);

@@ -3669,9 +3964,14 @@
 }
 
 #[test]
 fn test_hunk_trailing_gap_when_file_shrunk_at_eof() {
-    let state = AppState::new(shrunk_eof_output(), "test_repo".into(), temp_notes_path());
+    let state = AppState::new(
+        shrunk_eof_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     let fi = 0;
     assert_eq!(
         state.hunk_trailing_gap(fi),
         0,

@@ -3712,8 +4012,9 @@
     let mut state = AppState::new(
         shrunk_eof_context_row_output(),
         "test_repo".into(),
         temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
     );
     let fi = 0;
     assert_eq!(
         state.hunk_trailing_gap(fi),

@@ -3727,10 +4028,15 @@
 }
 
 #[test]
 fn test_is_cursor_on_bottom_divider_and_enter_key() {
-    let mut state = AppState::new(two_hunk_gap_output(), "test_repo".into(), temp_notes_path())
-        .with_expand_lines(4);
+    let mut state = AppState::new(
+        two_hunk_gap_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    )
+    .with_expand_lines(4);
     let fi = 0;
     let gap_before = state.hunk_trailing_gap(fi);
     assert!(gap_before > 0);
 

@@ -3822,10 +4128,15 @@
 }
 
 #[test]
 fn test_hunk_bar_click_pivots_and_retains_cursor_visual_position() {
-    let mut state = AppState::new(two_hunk_gap_output(), "test_repo".into(), temp_notes_path())
-        .with_expand_lines(4);
+    let mut state = AppState::new(
+        two_hunk_gap_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    )
+    .with_expand_lines(4);
     state.render_frame(120, 16);
     state.scroll = 2;
 
     let fi = 0;

@@ -3946,10 +4257,15 @@
 }
 
 #[test]
 fn test_bottom_divider_click_pivots_and_retains_cursor_visual_position() {
-    let mut state = AppState::new(trailing_gap_output(), "test_repo".into(), temp_notes_path())
-        .with_expand_lines(4);
+    let mut state = AppState::new(
+        trailing_gap_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    )
+    .with_expand_lines(4);
     state.render_frame(120, 8);
     state.scroll = 1;
 
     let fi = 0;

@@ -4011,10 +4327,15 @@
     let fi = 0;
 
     // 1. Cursor is ABOVE the screen (scrolled off top)
     {
-        let mut state = AppState::new(two_hunk_gap_output(), "test_repo".into(), temp_notes_path())
-            .with_expand_lines(4);
+        let mut state = AppState::new(
+            two_hunk_gap_output(),
+            "test_repo".into(),
+            temp_notes_path(),
+            crate::render::DiffuseTheme::DEFAULT,
+        )
+        .with_expand_lines(4);
         state.render_frame(120, 16);
         state.scroll = 6;
 
         let (starts, _, _, _) = state.visual_geometry(state.last_content_width);

@@ -4070,10 +4391,15 @@
     }
 
     // 2. Cursor is BELOW the screen (scrolled past bottom)
     {
-        let mut state = AppState::new(two_hunk_gap_output(), "test_repo".into(), temp_notes_path())
-            .with_expand_lines(4);
+        let mut state = AppState::new(
+            two_hunk_gap_output(),
+            "test_repo".into(),
+            temp_notes_path(),
+            crate::render::DiffuseTheme::DEFAULT,
+        )
+        .with_expand_lines(4);
         state.render_frame(120, 16);
         state.scroll = 2;
 
         let (starts, _, _, _) = state.visual_geometry(state.last_content_width);

@@ -4141,10 +4467,15 @@
     let fi = 0;
 
     // 1. Cursor ON SCREEN when collapsing
     {
-        let mut state = AppState::new(two_hunk_gap_output(), "test_repo".into(), temp_notes_path())
-            .with_expand_lines(8);
+        let mut state = AppState::new(
+            two_hunk_gap_output(),
+            "test_repo".into(),
+            temp_notes_path(),
+            crate::render::DiffuseTheme::DEFAULT,
+        )
+        .with_expand_lines(8);
         state.render_frame(120, 20);
         state.expand_hunk_below(fi, 0);
 
         state.scroll = 4;

@@ -4162,10 +4493,15 @@
     }
 
     // 2. Cursor ABOVE SCREEN when collapsing
     {
-        let mut state = AppState::new(two_hunk_gap_output(), "test_repo".into(), temp_notes_path())
-            .with_expand_lines(8);
+        let mut state = AppState::new(
+            two_hunk_gap_output(),
+            "test_repo".into(),
+            temp_notes_path(),
+            crate::render::DiffuseTheme::DEFAULT,
+        )
+        .with_expand_lines(8);
         state.render_frame(120, 10);
         state.expand_hunk_below(fi, 0);
 
         state.scroll = 10;

@@ -4184,10 +4520,15 @@
     }
 
     // 3. Cursor BELOW SCREEN when collapsing
     {
-        let mut state = AppState::new(two_hunk_gap_output(), "test_repo".into(), temp_notes_path())
-            .with_expand_lines(8);
+        let mut state = AppState::new(
+            two_hunk_gap_output(),
+            "test_repo".into(),
+            temp_notes_path(),
+            crate::render::DiffuseTheme::DEFAULT,
+        )
+        .with_expand_lines(8);
         state.render_frame(120, 16);
         state.expand_hunk_below(fi, 0);
 
         state.scroll = 2;

@@ -4217,11 +4558,21 @@
 fn test_expand_below_cursor_above_divider() {
     let fi = 0;
 
     // Verify cursor_visual_line exactly matches compute_geometry layout.
-    let base_state = AppState::new(two_hunk_gap_output(), "test_repo".into(), temp_notes_path());
+    let base_state = AppState::new(
+        two_hunk_gap_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
     for test_row in 0..base_state.flat.len() {
-        let mut s = AppState::new(two_hunk_gap_output(), "test_repo".into(), temp_notes_path());
+        let mut s = AppState::new(
+            two_hunk_gap_output(),
+            "test_repo".into(),
+            temp_notes_path(),
+            crate::render::DiffuseTheme::DEFAULT,
+        );
         s.render_frame(120, 25);
         s.row_idx = test_row;
         s.vis_line = 0;
         let cv = s.cursor_visual_line();

@@ -4235,11 +4586,15 @@
 
     for test_row in 0..base_state.flat.len() {
         // Test A: expand_hunk_below API retains visual cursor position
         {
-            let mut state =
-                AppState::new(two_hunk_gap_output(), "test_repo".into(), temp_notes_path())
-                    .with_expand_lines(4);
+            let mut state = AppState::new(
+                two_hunk_gap_output(),
+                "test_repo".into(),
+                temp_notes_path(),
+                crate::render::DiffuseTheme::DEFAULT,
+            )
+            .with_expand_lines(4);
             state.render_frame(120, 16);
             state.scroll = 2;
             state.row_idx = test_row;
             state.vis_line = 0;

@@ -4259,11 +4614,15 @@
 
         // Test B: click ▼ (expand context below divider) retains visual cursor
         // position
         {
-            let mut state =
-                AppState::new(two_hunk_gap_output(), "test_repo".into(), temp_notes_path())
-                    .with_expand_lines(4);
+            let mut state = AppState::new(
+                two_hunk_gap_output(),
+                "test_repo".into(),
+                temp_notes_path(),
+                crate::render::DiffuseTheme::DEFAULT,
+            )
+            .with_expand_lines(4);
             state.render_frame(120, 16);
             state.scroll = 2;
             state.row_idx = test_row;
             state.vis_line = 0;

@@ -4302,11 +4661,15 @@
         }
 
         // Test C: click ▲ on divider 1 retains visual cursor position
         {
-            let mut state =
-                AppState::new(two_hunk_gap_output(), "test_repo".into(), temp_notes_path())
-                    .with_expand_lines(4);
+            let mut state = AppState::new(
+                two_hunk_gap_output(),
+                "test_repo".into(),
+                temp_notes_path(),
+                crate::render::DiffuseTheme::DEFAULT,
+            )
+            .with_expand_lines(4);
             state.render_frame(120, 16);
             state.scroll = 2;
             state.row_idx = test_row;
             state.vis_line = 0;

@@ -4345,11 +4708,15 @@
         }
 
         // Test D: click bottom divider retains visual cursor position
         {
-            let mut state =
-                AppState::new(two_hunk_gap_output(), "test_repo".into(), temp_notes_path())
-                    .with_expand_lines(4);
+            let mut state = AppState::new(
+                two_hunk_gap_output(),
+                "test_repo".into(),
+                temp_notes_path(),
+                crate::render::DiffuseTheme::DEFAULT,
+            )
+            .with_expand_lines(4);
             state.render_frame(120, 16);
             state.scroll = 10;
             state.row_idx = test_row;
             state.vis_line = 0;

@@ -4389,4 +4756,21 @@
             );
         }
     }
 }
+
+#[test]
+fn test_app_toggle_theme_command() {
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
+    assert_eq!(state.theme, crate::render::DiffuseTheme::DEFAULT);
+
+    state.execute(TuiCommand::ToggleTheme);
+    assert_eq!(state.theme, crate::render::DiffuseTheme::LIGHT);
+
+    state.execute(TuiCommand::ToggleTheme);
+    assert_eq!(state.theme, crate::render::DiffuseTheme::DEFAULT);
+}
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/command.rs</b> <code>(1.5kB ➞ 1.6kB: -0 +2)</code></summary>

```diff
@@ -30,9 +30,11 @@
     ToggleSyntax,
     ToggleWordDiff,
     ToggleRawDiff,
     ToggleHelp,
+    ToggleTheme,
     ToggleStaged,
+
     ToggleCollapseFile(Option<usize>),
     ExpandAllHidden,
     ResetCurrentHunkContext,
     ResetAllContext,
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/editor.rs</b> <code>(32kB: -7 +7)</code></summary>

```diff
@@ -817,14 +817,12 @@
             Vec::new()
         };
 
         for (l_idx, line) in self.lines.iter().enumerate() {
-            let spans = all_spans.get(l_idx).cloned().unwrap_or_else(|| {
-                vec![Span::styled(
-                    line.to_string(),
-                    ratatui::style::Style::default().fg(ratatui::style::Color::Indexed(231)),
-                )]
-            });
+            let spans = all_spans
+                .get(l_idx)
+                .cloned()
+                .unwrap_or_else(|| vec![Span::raw(line.to_string())]);
 
             let seg_count = Self::line_seg_count(line, width);
             if l_idx == self.cursor_row {
                 let disp_col = Self::cursor_display_col(line, self.cursor_col);

@@ -886,11 +884,13 @@
         }
         while out.len() < lines.len() {
             out.push(vec![Span::styled(
                 lines[out.len()].clone(),
-                ratatui::style::Style::default().fg(ratatui::style::Color::Indexed(231)),
+                ratatui::style::Style::default()
+                    .fg(crate::view::to_color(theme.palette.modal_text)),
             )]);
         }
+
         out
     })
 }
 
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/editor/tests.rs</b> <code>(15kB: -3 +3)</code></summary>

```diff
@@ -322,9 +322,9 @@
 }
 
 #[test]
 fn test_markdown_highlighter_styles_markdown_spans() {
-    let theme = crate::render::DiffuseTheme::from_env();
+    let theme = crate::render::DiffuseTheme::DEFAULT;
     let highlighter = markdown_highlighter(theme);
     let lines = vec!["# Header".to_string()];
     let all_spans = highlighter(&lines);
     assert_eq!(all_spans.len(), 1);

@@ -341,9 +341,9 @@
 }
 
 #[test]
 fn test_markdown_highlighter_table_headers_and_borders() {
-    let theme = crate::render::DiffuseTheme::from_env();
+    let theme = crate::render::DiffuseTheme::DEFAULT;
     let highlighter = markdown_highlighter(theme);
     let lines = vec![
         "| Col A | Col B |".to_string(),
         "|---|---|".to_string(),

@@ -388,9 +388,9 @@
 }
 
 #[test]
 fn test_markdown_highlighter_table_header_style_stacking_and_spaces() {
-    let theme = crate::render::DiffuseTheme::from_env();
+    let theme = crate::render::DiffuseTheme::DEFAULT;
     let highlighter = markdown_highlighter(theme);
     let lines = vec![
         "| **Name** | `Type` | Description |".to_string(),
         "|---|---|---|".to_string(),
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/event.rs</b> <code>(13kB: -1 +7)</code></summary>

```diff
@@ -251,11 +251,17 @@
         }
         (KeyModifiers::NONE, KeyCode::Char('s')) => {
             state.execute(TuiCommand::Stage);
         }
-        (KeyModifiers::NONE, KeyCode::Char('t')) | (KeyModifiers::SHIFT, KeyCode::Char('T')) => {
+        (KeyModifiers::NONE, KeyCode::Char('t')) => {
             state.execute(TuiCommand::ToggleStaged);
         }
+        (KeyModifiers::SHIFT, KeyCode::Char('T'))
+        | (KeyModifiers::CONTROL, KeyCode::Char('t'))
+        | (KeyModifiers::NONE, KeyCode::F(2)) => {
+            state.execute(TuiCommand::ToggleTheme);
+        }
+
         (KeyModifiers::SHIFT, KeyCode::Char('S')) => {
             let repo_root = state.repo_root.clone();
             let git_args = state.git_args.clone();
             match super::actions::stage_action(state, &repo_root, &git_args, true) {
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/event/tests.rs</b> <code>(26kB: -5 +14)</code></summary>

```diff
@@ -13,8 +13,9 @@
             untracked_skipped: Vec::new(),
         },
         "test".into(),
         unique_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
     );
     s.note_draft = Some("hello".into());
     s
 }

@@ -52,8 +53,9 @@
             PipelineOptions::default(),
         ),
         "test_repo".into(),
         unique_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
     )
 }
 
 #[test]

@@ -528,8 +530,9 @@
     let mut s = AppState::new(
         run_pipeline_full(diff, Some(new_content), None, PipelineOptions::default()),
         "test_repo".into(),
         unique_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
     );
 
     assert_eq!(s.current_file_idx(), 0, "starts on file 0 (apple.rs)");
     let initial_row = s.row_idx;

@@ -906,17 +909,23 @@
     assert!(
         s.status_message.is_some(),
         "Pressing 't' on commit range must set error status message"
     );
+}
 
-    s.status_message = None;
+#[test]
+fn test_shift_t_toggles_theme() {
+    let mut s = state_with_rows();
+    assert_eq!(s.theme, crate::render::DiffuseTheme::DEFAULT);
 
-    // Shift+T also triggers ToggleStaged
     handle_event(
         &mut s,
         Event::Key(KeyEvent::new(KeyCode::Char('T'), KeyModifiers::SHIFT)),
     );
-    assert!(
-        s.status_message.is_some(),
-        "Pressing 'Shift+T' on commit range must set error status message"
+    assert_eq!(s.theme, crate::render::DiffuseTheme::LIGHT);
+
+    handle_event(
+        &mut s,
+        Event::Key(KeyEvent::new(KeyCode::Char('T'), KeyModifiers::SHIFT)),
     );
+    assert_eq!(s.theme, crate::render::DiffuseTheme::DEFAULT);
 }
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/lib.rs</b> <code>(5kB: -3 +2)</code></summary>

```diff
@@ -54,12 +54,11 @@
         diffuse_core::Repo::from_root(repo_root).with_name(repo.clone()),
         git_args,
         staged,
     );
-    let mut state = AppState::new(initial_output, repo, notes_path)
+    let mut state = AppState::new(initial_output, repo, notes_path, theme)
         .with_target(target)
-        .with_expand_lines(expand_lines)
-        .with_theme(theme);
+        .with_expand_lines(expand_lines);
     state.enable_async_on_demand();
     if streaming_rx.is_some() {
         state.is_streaming = true;
     }
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view.rs</b> <code>(3.4kB ➞ 3.3kB: -5 +5)</code></summary>

```diff
@@ -6,18 +6,17 @@
 pub mod modals;
 pub mod status_layout;
 
 pub use diff_grid::{
-    bottom_gap_divider_line, bottom_gap_divider_line_themed, bottom_gap_divider_text,
-    file_header_line, file_header_text, hunk_divider_line, hunk_divider_text,
-    render_bottom_gap_divider, render_bottom_gap_divider_segment,
-    render_bottom_gap_divider_segment_themed, render_file_header, render_file_header_segment,
+    bottom_gap_divider_line, bottom_gap_divider_text, file_header_line, file_header_text,
+    hunk_divider_line, hunk_divider_text, render_bottom_gap_divider,
+    render_bottom_gap_divider_segment, render_file_header, render_file_header_segment,
     render_hunk_divider, render_hunk_divider_segment, wrapped_glyph_hit,
 };
 pub use header::{
     StatusBarContext, bottom_ribbon_lines, clamp_or_pad_ansi, header_bar_line,
-    header_bar_line_themed, render_bottom_ribbon, render_header_bar, render_status_bar,
-    status_bar_line, truncate_pad, visible_width, wrap_text_by_visual_width,
+    render_bottom_ribbon, render_header_bar, render_status_bar, status_bar_line, truncate_pad,
+    visible_width, wrap_text_by_visual_width,
 };
 pub use modals::{
     ansi_to_ratatui_line, render_finder_modal, render_finder_modal_widget, render_help_modal,
     render_help_modal_widget, render_note_modal_widget,
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/diff_grid.rs</b> <code>(21kB ➞ 19kB: -121 +18)</code></summary>

```diff
@@ -202,9 +202,9 @@
 
 /// Render a specific visual segment of a file header banner row with theme
 /// support.
 #[allow(clippy::too_many_arguments)]
-pub fn render_file_header_segment_themed(
+pub fn render_file_header_segment(
     file: &OutputFile,
     badge: Badge,
     is_collapsed: bool,
     is_selected: bool,

@@ -256,19 +256,20 @@
     });
     col += path_w;
     if !parts.counts.is_empty() {
         col += 1;
-        for cell in count_cells(&file.counts) {
+        for cell in count_cells(&file.counts, &theme.palette) {
             let text = format!("{}{}", cell.marker, cell.value);
             let w = display_width(&text);
             runs.push(BannerStyleRun {
                 start: col,
                 end: col + w,
-                open: format!("\x1b[1m\x1b[38;5;{}m", cell.color),
+                open: format!("\x1b[1m{}", cell.color.fg_code()),
                 close: format!("\x1b[39m{fg_code}"),
             });
             col += w + 1;
         }
+
         col -= 1;
     }
     if !parts.status.is_empty() {
         let status_w = display_width(&parts.status);

@@ -301,43 +302,19 @@
 
     format!("{bg_code}\x1b[1m{fg_code}{bar_str}\x1b[0m")
 }
 
-/// Render a specific visual segment of a file header banner row.
-#[allow(clippy::too_many_arguments)]
-pub fn render_file_header_segment(
-    file: &OutputFile,
-    badge: Badge,
-    is_collapsed: bool,
-    is_selected: bool,
-    is_current: bool,
-    in_band: bool,
-    seg_start: usize,
-    content_width: usize,
-) -> String {
-    render_file_header_segment_themed(
-        file,
-        badge,
-        is_collapsed,
-        is_selected,
-        is_current,
-        in_band,
-        seg_start,
-        content_width,
-        &DiffuseTheme::from_env(),
-        None,
-    )
-}
-
 /// Render a file header banner row with collapse status indicator and counts.
+#[allow(clippy::too_many_arguments)]
 pub fn render_file_header(
     file: &OutputFile,
     badge: Badge,
     is_collapsed: bool,
     is_selected: bool,
     is_current: bool,
     in_band: bool,
     content_width: usize,
+    theme: &DiffuseTheme,
 ) -> String {
     render_file_header_segment(
         file,
         badge,

@@ -346,8 +323,10 @@
         is_current,
         in_band,
         0,
         content_width,
+        theme,
+        None,
     )
 }
 
 /// Build the raw text of a hunk header divider with format

@@ -408,9 +387,9 @@
 
 /// Render a specific visual segment of a hunk header divider with theme
 /// support.
 #[allow(clippy::too_many_arguments)]
-pub fn render_hunk_divider_segment_themed(
+pub fn render_hunk_divider_segment(
     badge: Badge,
     hunk: &OutputHunk,
     hidden_gap: usize,
     is_current: bool,

@@ -443,42 +422,31 @@
     };
     format!("{bg_code}\x1b[1m{fg_code}{bar_str}\x1b[0m")
 }
 
-/// Render a specific visual segment of a hunk header divider.
-pub fn render_hunk_divider_segment(
+/// Render a hunk header divider with format `x-y → a-b`, hidden lines gap,
+/// and context expansion buttons (`⬍ · ▲ · ▼` for interior hunks, or `▼` for H1
+/// at top of file).
+pub fn render_hunk_divider(
     badge: Badge,
     hunk: &OutputHunk,
     hidden_gap: usize,
     is_current: bool,
-    seg_start: usize,
     content_width: usize,
+    theme: &DiffuseTheme,
 ) -> String {
-    render_hunk_divider_segment_themed(
+    render_hunk_divider_segment(
         badge,
         hunk,
         hidden_gap,
         is_current,
         false,
-        seg_start,
+        0,
         content_width,
-        &DiffuseTheme::from_env(),
+        theme,
     )
 }
 
-/// Render a hunk header divider with format `x-y → a-b`, hidden lines gap,
-/// and context expansion buttons (`⬍ · ▲ · ▼` for interior hunks, or `▼` for H1
-/// at top of file).
-pub fn render_hunk_divider(
-    badge: Badge,
-    hunk: &OutputHunk,
-    hidden_gap: usize,
-    is_current: bool,
-    content_width: usize,
-) -> String {
-    render_hunk_divider_segment(badge, hunk, hidden_gap, is_current, 0, content_width)
-}
-
 /// Screen-space hit area for a divider arrow glyph: exactly the three
 /// cells holding `[' ', glyph, ' ']` after wrapping — the glyph's unwrapped
 /// strip neighbors mapped through the segment wrap. Content columns only;
 /// the scrollbar column can never match, so the bar keeps its column.

@@ -499,9 +467,9 @@
     format!("──── {hidden_gap} more {unit}: ▲ ────")
 }
 
 /// Render a specific visual segment of a bottom gap divider with theme support.
-pub fn render_bottom_gap_divider_segment_themed(
+pub fn render_bottom_gap_divider_segment(
     hidden_gap: usize,
     is_current: bool,
     is_selected: bool,
     seg_start: usize,

@@ -532,32 +500,16 @@
     };
     format!("{bg_code}\x1b[1m{fg_code}{bar_str}\x1b[0m")
 }
 
-/// Render a specific visual segment of a bottom gap divider.
-pub fn render_bottom_gap_divider_segment(
-    hidden_gap: usize,
-    is_current: bool,
-    seg_start: usize,
-    content_width: usize,
-) -> String {
-    render_bottom_gap_divider_segment_themed(
-        hidden_gap,
-        is_current,
-        false,
-        seg_start,
-        content_width,
-        &DiffuseTheme::from_env(),
-    )
-}
-
 /// Render a clean bottom divider for trailing hidden lines after the last hunk.
 pub fn render_bottom_gap_divider(
     hidden_gap: usize,
     is_current: bool,
     content_width: usize,
+    theme: &DiffuseTheme,
 ) -> String {
-    render_bottom_gap_divider_segment(hidden_gap, is_current, 0, content_width)
+    render_bottom_gap_divider_segment(hidden_gap, is_current, false, 0, content_width, theme)
 }
 
 use ratatui::{
     style::{Modifier, Style},

@@ -566,9 +518,9 @@
 
 /// Render a file header banner row as a styled Ratatui [`Line`] with theme
 /// support.
 #[allow(clippy::too_many_arguments)]
-pub fn file_header_line_themed(
+pub fn file_header_line(
     file: &OutputFile,
     badge: Badge,
     is_collapsed: bool,
     is_selected: bool,

@@ -588,33 +540,11 @@
         .add_modifier(Modifier::BOLD);
     Line::from(Span::styled(bar_str, style))
 }
 
-/// Render a file header banner row as a styled Ratatui [`Line`].
-pub fn file_header_line(
-    file: &OutputFile,
-    badge: Badge,
-    is_collapsed: bool,
-    is_selected: bool,
-    is_current: bool,
-    in_band: bool,
-    content_width: usize,
-) -> Line<'static> {
-    file_header_line_themed(
-        file,
-        badge,
-        is_collapsed,
-        is_selected,
-        is_current,
-        in_band,
-        content_width,
-        &DiffuseTheme::from_env(),
-    )
-}
-
 /// Render a hunk header divider as a styled Ratatui [`Line`] with theme
 /// support.
-pub fn hunk_divider_line_themed(
+pub fn hunk_divider_line(
     badge: Badge,
     hunk: &OutputHunk,
     hidden_gap: usize,
     is_current: bool,

@@ -638,28 +568,10 @@
     }
     Line::from(Span::styled(bar_str, style))
 }
 
-/// Render a hunk header divider as a styled Ratatui [`Line`].
-pub fn hunk_divider_line(
-    badge: Badge,
-    hunk: &OutputHunk,
-    hidden_gap: usize,
-    is_current: bool,
-    content_width: usize,
-) -> Line<'static> {
-    hunk_divider_line_themed(
-        badge,
-        hunk,
-        hidden_gap,
-        is_current,
-        content_width,
-        &DiffuseTheme::from_env(),
-    )
-}
-
 /// Render a bottom gap divider as a styled Ratatui [`Line`] with theme support.
-pub fn bottom_gap_divider_line_themed(
+pub fn bottom_gap_divider_line(
     hidden_gap: usize,
     is_current: bool,
     is_selected: bool,
     content_width: usize,

@@ -682,21 +594,6 @@
     }
     Line::from(Span::styled(bar_str, style))
 }
 
-/// Render a bottom gap divider as a styled Ratatui [`Line`].
-pub fn bottom_gap_divider_line(
-    hidden_gap: usize,
-    is_current: bool,
-    content_width: usize,
-) -> Line<'static> {
-    bottom_gap_divider_line_themed(
-        hidden_gap,
-        is_current,
-        false,
-        content_width,
-        &DiffuseTheme::from_env(),
-    )
-}
-
 #[cfg(test)]
 mod tests;
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/diff_grid/tests.rs</b> <code>(25kB ➞ 27kB: -36 +165)</code></summary>

```diff
@@ -3,9 +3,9 @@
     core::{
         counts::FileCounts,
         wire::{OutputFile, OutputHunk},
     },
-    render::{Badge, width::display_width},
+    render::{Badge, DiffuseTheme, width::display_width},
 };
 
 fn dummy_file() -> OutputFile {
     OutputFile {

@@ -42,9 +42,9 @@
     OutputHunk {
         old_start: 1,
         old_count: 5,
         new_start: 1,
-        new_count: 8,
+        new_count: 5,
         rows: vec![],
     }
 }
 

@@ -58,8 +58,9 @@
         false,
         false,
         false,
         80,
+        &DiffuseTheme::DEFAULT,
     );
     assert!(
         unselected.contains("\x1b[48;5;233m"),
         "unselected file header must have default file_header_bg_rest (233) background stripe"

@@ -80,8 +81,9 @@
         false,
         true,
         false,
         80,
+        &DiffuseTheme::DEFAULT,
     );
     assert!(
         current_file.contains("\x1b[48;5;235m"),
         "current file header must have default file_header_bg_current (235)"

@@ -90,9 +92,18 @@
         current_file.contains("\x1b[38;5;220m"),
         "current file header must have default file_header_fg_current (220)"
     );
 
-    let selected = render_file_header(&f, Badge { idx: 0, total: 1 }, false, true, true, false, 80);
+    let selected = render_file_header(
+        &f,
+        Badge { idx: 0, total: 1 },
+        false,
+        true,
+        true,
+        false,
+        80,
+        &DiffuseTheme::DEFAULT,
+    );
     assert!(
         selected.contains("\x1b[48;5;238m"),
         "selected file header must have default file_header_bg_selected (238)"
     );

@@ -114,8 +125,9 @@
         false,
         false,
         false,
         80,
+        &DiffuseTheme::DEFAULT,
     );
     assert!(
         !rendered.contains('▼'),
         "binary file must not show expanded caret ▼"

@@ -137,15 +149,29 @@
 
 #[test]
 fn test_hunk_divider_is_orange() {
     let h = dummy_hunk();
-    let regular = render_hunk_divider(Badge { idx: 0, total: 1 }, &h, 8, false, 80);
+    let regular = render_hunk_divider(
+        Badge { idx: 0, total: 1 },
+        &h,
+        8,
+        false,
+        80,
+        &DiffuseTheme::DEFAULT,
+    );
     assert!(
         regular.contains("38;5;213m"),
         "regular hunk divider must use yellow-orange 213 foreground"
     );
 
-    let current = render_hunk_divider(Badge { idx: 0, total: 1 }, &h, 8, true, 80);
+    let current = render_hunk_divider(
+        Badge { idx: 0, total: 1 },
+        &h,
+        8,
+        true,
+        80,
+        &DiffuseTheme::DEFAULT,
+    );
     assert!(
         current.contains("38;5;213m"),
         "current hunk divider must have brighter yellow-orange foreground 213"
     );

@@ -153,10 +179,10 @@
         current.contains("48;5;235m"),
         "current hunk divider must have default hunk_divider_bg_current (235)"
     );
 
-    let theme = DiffuseTheme::from_env();
-    let selected = render_hunk_divider_segment_themed(
+    let theme = DiffuseTheme::DEFAULT;
+    let selected = render_hunk_divider_segment(
         Badge { idx: 0, total: 1 },
         &h,
         8,
         false,

@@ -177,9 +203,16 @@
 
 #[test]
 fn test_hunk_divider_horizontal_rule_runs_to_end_of_line() {
     let h = dummy_hunk();
-    let rendered = render_hunk_divider(Badge { idx: 0, total: 1 }, &h, 0, false, 80);
+    let rendered = render_hunk_divider(
+        Badge { idx: 0, total: 1 },
+        &h,
+        0,
+        false,
+        80,
+        &DiffuseTheme::DEFAULT,
+    );
     let plain = crate::render::strip_ansi(&rendered);
     assert_eq!(
         plain.chars().count(),
         80,

@@ -194,23 +227,46 @@
         "hunk divider must not have trailing space padding"
     );
 
     // Segment beyond text width fills with horizontal rule dashes
-    let beyond = render_hunk_divider_segment(Badge { idx: 0, total: 1 }, &h, 0, false, 200, 20);
+    let beyond = render_hunk_divider_segment(
+        Badge { idx: 0, total: 1 },
+        &h,
+        0,
+        false,
+        false,
+        200,
+        20,
+        &DiffuseTheme::DEFAULT,
+    );
     let plain_beyond = crate::render::strip_ansi(&beyond);
     assert_eq!(plain_beyond, "─".repeat(20));
 
     // Ratatui Line renderer: text shorter than width fills with rule
-    let h_line = hunk_divider_line(Badge { idx: 0, total: 1 }, &h, 0, false, 80);
+    let h_line = hunk_divider_line(
+        Badge { idx: 0, total: 1 },
+        &h,
+        0,
+        false,
+        80,
+        &DiffuseTheme::DEFAULT,
+    );
     assert_eq!(h_line.to_string().chars().count(), 80);
     assert!(h_line.to_string().ends_with("─────"));
 
     // Ratatui Line renderer: text wider than width slices without trailing fill
-    let h_line_narrow = hunk_divider_line(Badge { idx: 0, total: 1 }, &h, 0, true, 10);
+    let h_line_narrow = hunk_divider_line(
+        Badge { idx: 0, total: 1 },
+        &h,
+        0,
+        true,
+        10,
+        &DiffuseTheme::DEFAULT,
+    );
     assert_eq!(h_line_narrow.to_string().chars().count(), 10);
 
     // Also verify bottom gap divider rule runs to the end of line
-    let bottom = render_bottom_gap_divider(10, false, 80);
+    let bottom = render_bottom_gap_divider(10, false, 80, &DiffuseTheme::DEFAULT);
     let plain_bottom = crate::render::strip_ansi(&bottom);
     assert_eq!(
         plain_bottom.chars().count(),
         80,

@@ -221,22 +277,23 @@
         "bottom gap divider horizontal rule must run to the end of the line, got: {plain_bottom:?}"
     );
 
     // Bottom gap segment beyond text width fills with horizontal rule dashes
-    let bottom_beyond = render_bottom_gap_divider_segment(10, true, 200, 20);
+    let bottom_beyond =
+        render_bottom_gap_divider_segment(10, true, false, 200, 20, &DiffuseTheme::DEFAULT);
     let plain_bottom_beyond = crate::render::strip_ansi(&bottom_beyond);
     assert_eq!(plain_bottom_beyond, "─".repeat(20));
 
     // Bottom gap Ratatui Line renderer
-    let b_line = bottom_gap_divider_line(10, false, 80);
+    let b_line = bottom_gap_divider_line(10, false, false, 80, &DiffuseTheme::DEFAULT);
     assert_eq!(b_line.to_string().chars().count(), 80);
     assert!(b_line.to_string().ends_with("─────"));
 
-    let b_line_narrow = bottom_gap_divider_line(10, true, 10);
+    let b_line_narrow = bottom_gap_divider_line(10, true, false, 10, &DiffuseTheme::DEFAULT);
     assert_eq!(b_line_narrow.to_string().chars().count(), 10);
 
-    let theme = DiffuseTheme::from_env();
-    let selected_bottom = render_bottom_gap_divider_segment_themed(10, true, true, 0, 80, &theme);
+    let theme = DiffuseTheme::DEFAULT;
+    let selected_bottom = render_bottom_gap_divider_segment(10, true, true, 0, 80, &theme);
     let (sel_bg, sel_fg) = theme.palette.hunk_divider_colors(true, true);
     assert!(
         selected_bottom.contains(&sel_bg.bg_code()),
         "selected bottom gap divider must contain selected background color"

@@ -245,9 +302,9 @@
         selected_bottom.contains(&sel_fg.fg_code()),
         "selected bottom gap divider must contain selected foreground color"
     );
 
-    let selected_line = bottom_gap_divider_line_themed(10, true, true, 80, &theme);
+    let selected_line = bottom_gap_divider_line(10, true, true, 80, &theme);
     assert_eq!(selected_line.to_string().chars().count(), 80);
 }
 
 #[test]

@@ -271,9 +328,16 @@
         new_count: 4,
         rows: vec![],
     };
     // Zero gap (e.g. contiguous diff)
-    let contiguous = render_hunk_divider(Badge { idx: 1, total: 2 }, &h, 0, false, 80);
+    let contiguous = render_hunk_divider(
+        Badge { idx: 1, total: 2 },
+        &h,
+        0,
+        false,
+        80,
+        &DiffuseTheme::DEFAULT,
+    );
     assert!(contiguous.contains("H2/2 · 0 lines ────"));
     assert!(!contiguous.contains("hidden"));
 
     // With content: 2 ctx, 1 del, 4 adds, 1 mod → 6 modified lines (2 context

@@ -287,31 +351,66 @@
         mk(RowKind::Add),
         mk(RowKind::Add),
         mk(RowKind::Mod),
     ];
-    let with_rows = render_hunk_divider(Badge { idx: 1, total: 2 }, &h, 0, false, 80);
+    let with_rows = render_hunk_divider(
+        Badge { idx: 1, total: 2 },
+        &h,
+        0,
+        false,
+        80,
+        &DiffuseTheme::DEFAULT,
+    );
     assert!(with_rows.contains("H2/2 · 6 lines: −1 +4 ~1 ────"));
 
     // Normal 8 lines hidden gap
-    let expanded = render_hunk_divider(Badge { idx: 1, total: 2 }, &h, 8, false, 80);
+    let expanded = render_hunk_divider(
+        Badge { idx: 1, total: 2 },
+        &h,
+        8,
+        false,
+        80,
+        &DiffuseTheme::DEFAULT,
+    );
     assert!(expanded.contains("H2/2 · 6 lines: −1 +4 ~1 · 8 more lines: ⬍ · ▲ · ▼ ────"));
 
     // With movs (both source and target count towards modified lines)
     h.rows.push(mk(RowKind::Mov));
-    let with_movs = render_hunk_divider(Badge { idx: 1, total: 2 }, &h, 0, false, 80);
+    let with_movs = render_hunk_divider(
+        Badge { idx: 1, total: 2 },
+        &h,
+        0,
+        false,
+        80,
+        &DiffuseTheme::DEFAULT,
+    );
     assert!(with_movs.contains("H2/2 · 7 lines: −1 +4 ~1 ≈1 ────"));
 
     // Single line hidden
-    let single = render_hunk_divider(Badge { idx: 1, total: 2 }, &h, 1, false, 80);
+    let single = render_hunk_divider(
+        Badge { idx: 1, total: 2 },
+        &h,
+        1,
+        false,
+        80,
+        &DiffuseTheme::DEFAULT,
+    );
     assert!(single.contains("· 1 more line: ⬍ · ▲ · ▼ ────"));
 
     // Top gap divider (50 lines hidden at top of file, only down arrow)
-    let top_gap = render_hunk_divider(Badge { idx: 0, total: 1 }, &h, 50, false, 80);
+    let top_gap = render_hunk_divider(
+        Badge { idx: 0, total: 1 },
+        &h,
+        50,
+        false,
+        80,
+        &DiffuseTheme::DEFAULT,
+    );
     assert!(top_gap.contains("· 50 more lines: ▼ ────"));
     assert!(!top_gap.contains("▲"));
 
     // Bottom gap divider (only up arrow) — 4-dash prefix and post
-    let bottom = render_bottom_gap_divider(80, false, 80);
+    let bottom = render_bottom_gap_divider(80, false, 80, &DiffuseTheme::DEFAULT);
     assert!(bottom.contains("──── 80 more lines: ▲ ────"));
     assert!(!bottom.contains("▼"));
 }
 

@@ -371,13 +470,31 @@
         "test setup: hunk divider text must be wider than 30, got {txt_w}"
     );
 
     // Segment 0 contains the first 30 visual columns
-    let seg0 = render_hunk_divider_segment(Badge { idx: 1, total: 2 }, &h, 400, false, 0, 30);
+    let seg0 = render_hunk_divider_segment(
+        Badge { idx: 1, total: 2 },
+        &h,
+        400,
+        false,
+        false,
+        0,
+        30,
+        &DiffuseTheme::DEFAULT,
+    );
     assert!(seg0.contains("──── H2/2 ·"));
 
     // Segment 1 contains the wrapped continuation
-    let seg1 = render_hunk_divider_segment(Badge { idx: 1, total: 2 }, &h, 400, false, 30, 30);
+    let seg1 = render_hunk_divider_segment(
+        Badge { idx: 1, total: 2 },
+        &h,
+        400,
+        false,
+        false,
+        30,
+        30,
+        &DiffuseTheme::DEFAULT,
+    );
     assert!(!seg1.is_empty());
 }
 
 #[test]

@@ -412,8 +529,9 @@
         false,
         false,
         false,
         80,
+        &DiffuseTheme::DEFAULT,
     );
     assert!(f_line.to_string().contains("src/main.rs"));
     assert!(f_line.to_string().contains("▼"));
 

@@ -423,13 +541,20 @@
         new_start: 1,
         new_count: 6,
         rows: vec![],
     };
-    let h_line = hunk_divider_line(Badge { idx: 0, total: 1 }, &hunk, 10, true, 80);
+    let h_line = hunk_divider_line(
+        Badge { idx: 0, total: 1 },
+        &hunk,
+        10,
+        true,
+        80,
+        &DiffuseTheme::DEFAULT,
+    );
     assert!(h_line.to_string().contains("H1"));
     assert!(h_line.to_string().contains("10 more lines:"));
 
-    let b_line = bottom_gap_divider_line(5, false, 80);
+    let b_line = bottom_gap_divider_line(5, false, false, 80, &DiffuseTheme::DEFAULT);
     assert!(b_line.to_string().contains("5 more lines:"));
 }
 
 #[test]

@@ -465,8 +590,10 @@
         false,
         false,
         0,
         55,
+        &DiffuseTheme::DEFAULT,
+        None,
     );
     let vw0 = crate::view::header::visible_width(&rendered_seg0);
     assert_eq!(
         vw0, 55,

@@ -486,8 +613,10 @@
         false,
         false,
         55,
         55,
+        &DiffuseTheme::DEFAULT,
+        None,
     );
     let vw1 = crate::view::header::visible_width(&rendered_seg1);
     assert_eq!(
         vw1, 55,

@@ -525,9 +654,9 @@
         new_bytes: Some(100),
         raw_source: None,
     };
 
-    let theme = DiffuseTheme::from_env();
+    let theme = DiffuseTheme::DEFAULT;
     let common_prefix = Some("crates/");
 
     // Total plain text:
     // "──── ▶ diffuse-core/src/algo/mod.rs -> algo.rs (100B) -0 +0 ~0

@@ -539,9 +668,9 @@
         "full text must keep the full un-mangled rename path without initial ellipsis: {full_text}"
     );
 
     // Render segment 0 at width 45
-    let seg0 = render_file_header_segment_themed(
+    let seg0 = render_file_header_segment(
         &file,
         Badge { idx: 0, total: 1 },
         true,
         false,

@@ -563,9 +692,9 @@
         "segment 0 must preserve underlined common prefix without initial ellipsis or shortening: {seg0:?}"
     );
 
     // Render segment 1 at width 45
-    let seg1 = render_file_header_segment_themed(
+    let seg1 = render_file_header_segment(
         &file,
         Badge { idx: 0, total: 1 },
         true,
         false,

@@ -725,10 +854,10 @@
     let mut f = dummy_file();
     f.counts.dels = 2;
     f.counts.adds = 5;
     f.counts.mods = 1;
-    let theme = DiffuseTheme::from_env();
-    let seg = render_file_header_segment_themed(
+    let theme = DiffuseTheme::DEFAULT;
+    let seg = render_file_header_segment(
         &f,
         Badge { idx: 0, total: 1 },
         false,
         false,

@@ -757,9 +886,9 @@
         seg.contains("\x1b[22m\x1b[38;5;251msrc/main.rs"),
         "rest-state filename must be muted: {seg:?}"
     );
     // Cursor states brighten the path: selected brightest, current middle.
-    let seg_cur = render_file_header_segment_themed(
+    let seg_cur = render_file_header_segment(
         &f,
         Badge { idx: 0, total: 1 },
         false,
         false,

@@ -773,9 +902,9 @@
     assert!(
         seg_cur.contains("\x1b[22m\x1b[38;5;254msrc/main.rs"),
         "current-state filename must keep mid white: {seg_cur:?}"
     );
-    let seg_sel = render_file_header_segment_themed(
+    let seg_sel = render_file_header_segment(
         &f,
         Badge { idx: 0, total: 1 },
         false,
         true,
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/header.rs</b> <code>(18kB ➞ 20kB: -77 +121)</code></summary>

```diff
@@ -2,14 +2,14 @@
 
 use crate::{
     core::{counts::FileCounts, wire::OutputFile},
     render::{
-        slice_by_visual_width,
+        ColorExt, slice_by_visual_width,
         width::{display_width, grapheme_width},
     },
 };
 use ratatui::{
-    style::{Color, Modifier, Style},
+    style::{Modifier, Style},
     text::{Line, Span},
 };
 use smallvec::SmallVec;
 use unicode_segmentation::UnicodeSegmentation;

@@ -195,27 +195,30 @@
 /// Format mod counts as a plain text string (`−dels`, `+adds`, `~mods`,
 /// `≈movs`, `💬 notes`), omitting zero counts. Returns an empty string when
 /// all counts are zero.
 pub fn format_counts_plain(counts: &FileCounts) -> String {
-    count_cells(counts)
+    counts
+        .segments()
         .iter()
-        .map(|cell| format!("{}{}", cell.marker, cell.value))
+        .map(|seg| format!("{}{}", seg.marker, seg.value))
         .collect::<Vec<_>>()
         .join(" ")
 }
 
 /// Format mod counts as an ANSI-highlighted string (`−dels`, `+adds`, `~mods`,
 /// `≈movs`, `💬 notes`), omitting zero counts. Returns an empty string when
 /// all counts are zero.
-pub fn format_counts_ansi(counts: &FileCounts) -> String {
-    count_cells(counts)
+pub fn format_counts_ansi(counts: &FileCounts, palette: &crate::render::ThemePalette) -> String {
+    count_cells(counts, palette)
         .iter()
         .enumerate()
         .map(|(i, cell)| {
             let sep = if i == 0 { "" } else { " " };
             format!(
-                "{sep}\x1b[1m\x1b[38;5;{}m{}{}\x1b[0m",
-                cell.color, cell.marker, cell.value
+                "{sep}\x1b[1m{}{}{}\x1b[0m",
+                cell.color.fg_code(),
+                cell.marker,
+                cell.value
             )
         })
         .collect::<String>()
 }

@@ -223,16 +226,19 @@
 /// Format mod counts as styled Ratatui [`Span`]s (`−dels`, `+adds`, `~mods`,
 /// `≈movs`, `💬 notes`), omitting zero counts. At most five spans are ever
 /// produced, stored inline without heap allocation. Returns an empty vec
 /// when all counts are zero.
-pub fn format_counts_spans(counts: &FileCounts) -> SmallVec<[Span<'static>; 5]> {
+pub fn format_counts_spans(
+    counts: &FileCounts,
+    palette: &crate::render::ThemePalette,
+) -> SmallVec<[Span<'static>; 5]> {
     let mut spans: SmallVec<[Span<'static>; 5]> = SmallVec::new();
-    for (i, cell) in count_cells(counts).iter().enumerate() {
+    for (i, cell) in count_cells(counts, palette).iter().enumerate() {
         let prefix = if i == 0 { "" } else { " " };
         spans.push(Span::styled(
             format!("{prefix}{}{}", cell.marker, cell.value),
             Style::default()
-                .fg(Color::Indexed(cell.color))
+                .fg(crate::view::to_color(cell.color))
                 .add_modifier(Modifier::BOLD),
         ));
     }
     spans

@@ -240,60 +246,89 @@
 
 /// Render the top review header bar: repo name, branch/commit-range glyph,
 /// global counts, and common directory prefix. Per-file path and counts live
 /// in the secondary status bar.
+#[expect(clippy::too_many_arguments)]
 pub fn render_header_bar(
     repo: &str,
     width: usize,
     common_prefix: Option<&str>,
     global_counts: Option<FileCounts>,
     branch: Option<&str>,
     commit_range: Option<&str>,
     is_staged: bool,
+    palette: &crate::render::ThemePalette,
 ) -> Vec<String> {
     let branch_seg = if let Some(range) = commit_range
         && !range.is_empty()
     {
-        format!(" \x1b[38;5;244m\u{2387}\x1b[0m\x1b[1m\x1b[38;5;252m{range}\x1b[0m")
+        format!(
+            " {}\u{2387}\x1b[0m\x1b[1m{}{range}\x1b[0m",
+            palette.header_dim.fg_code(),
+            palette.header_branch.fg_code()
+        )
     } else if let Some(b) = branch.filter(|b| !b.is_empty()) {
         let staged_badge = if is_staged {
-            " \x1b[38;5;244m(\x1b[1m\x1b[38;5;120mstaged\x1b[0m\x1b[38;5;244m)\x1b[0m"
+            format!(
+                " {}(\x1b[1m{}staged\x1b[0m{})",
+                palette.header_dim.fg_code(),
+                palette.header_staged.fg_code(),
+                palette.header_dim.fg_code()
+            )
         } else {
-            ""
+            String::new()
         };
-        format!(" \x1b[38;5;244m\u{2387}\x1b[0m\x1b[1m\x1b[38;5;252m{b}\x1b[0m{staged_badge}")
+        format!(
+            " {}\u{2387}\x1b[0m\x1b[1m{}{b}\x1b[0m{staged_badge}",
+            palette.header_dim.fg_code(),
+            palette.header_branch.fg_code()
+        )
     } else if is_staged {
-        " \x1b[38;5;244m\u{2387}(\x1b[1m\x1b[38;5;120mstaged\x1b[0m\x1b[38;5;244m)\x1b[0m"
-            .to_string()
+        format!(
+            " {}\u{2387}(\x1b[1m{}staged\x1b[0m{})",
+            palette.header_dim.fg_code(),
+            palette.header_staged.fg_code(),
+            palette.header_dim.fg_code()
+        )
     } else {
         String::new()
     };
     // No dot before the global counts: the branch glyph (or repo name)
     // already separates them.
     let global_counts_seg = match global_counts {
         Some(ref gc) if !gc.is_empty() => {
-            format!(" {}", format_counts_ansi(gc))
+            format!(" {}", format_counts_ansi(gc, palette))
         }
         _ => String::new(),
     };
 
     let prefix_seg = if let Some(pfx) = common_prefix
         && !pfx.is_empty()
     {
-        format!(" \x1b[38;5;240m·\x1b[0m \x1b[1m\x1b[38;5;152m{pfx}\x1b[0m")
+        format!(
+            " {}·\x1b[0m \x1b[1m{}{pfx}\x1b[0m",
+            palette.header_dim.fg_code(),
+            palette.header_prefix.fg_code()
+        )
     } else {
         String::new()
     };
 
-    let head_raw =
-        format!(" \x1b[1m\x1b[38;5;117m{repo}\x1b[0m{branch_seg}{global_counts_seg}{prefix_seg}");
+    let head_raw = format!(
+        " \x1b[1m{}{repo}\x1b[0m{branch_seg}{global_counts_seg}{prefix_seg}",
+        palette.header_repo.fg_code()
+    );
     let wrapped = wrap_text_by_visual_width(&head_raw, width);
     wrapped
         .into_iter()
         .map(|piece| {
             let piece_vw = visible_width(&piece);
             let pad = " ".repeat(width.saturating_sub(piece_vw));
-            format!("\x1b[48;5;237m\x1b[1m\x1b[38;5;231m{piece}{pad}\x1b[0m")
+            format!(
+                "{}\x1b[1m{}{piece}{pad}\x1b[0m",
+                palette.header_bar_bg.bg_code(),
+                palette.header_bar_fg.fg_code()
+            )
         })
         .collect()
 }
 

@@ -314,8 +349,10 @@
     /// Current file whose sub-path and counts lead the status bar.
     pub file: Option<&'a OutputFile>,
     /// Change counts of the current hunk, shown after the hunk badge.
     pub hunk_counts: Option<FileCounts>,
+    /// Active theme for status bar styling.
+    pub theme: &'a crate::render::DiffuseTheme,
 }
 
 /// Current file path stripped of the shared directory prefix, rendering
 /// renames as `old -> new`.

@@ -358,53 +395,59 @@
 /// abbreviated badges → path truncation → wrap) emitted as escape runs.
 pub fn render_status_bar(ctx: StatusBarContext<'_>) -> Vec<String> {
     use super::status_layout::{StatusSegment, status_layout};
 
+    let bg_code = ctx.theme.palette.status_bar_bg.bg_code();
+
     let seg_ansi = |seg: &StatusSegment| -> String {
         let bold = if seg.bold { "\x1b[1m" } else { "" };
         let bold_off = if seg.bold { "\x1b[22m" } else { "" };
         format!(
-            "\x1b[38;5;{}m{bold}{}{bold_off}\x1b[0m",
-            seg.color, seg.text
+            "{}{bold}{}{bold_off}\x1b[39m",
+            seg.color.fg_code(),
+            seg.text
         )
     };
+
     let layout = status_layout(&ctx);
     let line: String = layout.segments.iter().map(seg_ansi).collect();
     if !layout.wraps {
         let vw = visible_width(&line);
         return vec![format!(
-            "{line}{}\x1b[0m",
+            "{bg_code}{line}{}\x1b[0m",
             " ".repeat(ctx.width.saturating_sub(vw))
         )];
     }
     wrap_text_by_visual_width(&line, ctx.width)
         .into_iter()
         .map(|piece| {
             let piece_vw = visible_width(&piece);
             let pad = " ".repeat(ctx.width.saturating_sub(piece_vw));
-            format!("{piece}{pad}\x1b[0m")
+            format!("{bg_code}{piece}{pad}\x1b[0m")
         })
         .collect()
 }
 
 /// Render the bottom navigation key-bindings ribbon.
-pub fn render_bottom_ribbon(width: usize) -> (String, String) {
-    let divider = format!(
-        "\x1b[38;5;244m {}\x1b[39m",
-        "─".repeat(width.saturating_sub(2).min(60))
-    );
+pub fn render_bottom_ribbon(
+    width: usize,
+    palette: &crate::render::ThemePalette,
+) -> (String, String) {
+    let div_str = format!(" {}", "─".repeat(width.saturating_sub(2).min(60)));
+    let divider = format!("{}{div_str}\x1b[39m", palette.ribbon_divider.fg_code());
     let ribbon_text = truncate_pad(
-        " [?]help [q]uit [j/k]move [n/p]file [J/K]hunk [Enter]toggle [v]select [m]note [o]edit [s]tage [t]staged [x]discard",
+        " [?]help [q]uit [j/k]move [n/p]file [J/K]hunk [Enter]toggle [v]select [m]note [o]edit [s]tage [t]staged [T]theme [x]discard",
         width.saturating_sub(1),
     );
-    let ribbon = format!("\x1b[38;5;244m{ribbon_text}\x1b[39m");
+
+    let ribbon = format!("{}{ribbon_text}\x1b[39m", palette.ribbon_text.fg_code());
     (divider, ribbon)
 }
 
 /// Render the review header bar as a styled Ratatui [`Line`] with theme
 /// support: repo name, branch/commit-range glyph, global counts, and common
 /// directory prefix.
-pub fn header_bar_line_themed(
+pub fn header_bar_line(
     repo: &str,
     theme: &crate::render::DiffuseTheme,
     common_prefix: Option<&str>,
     global_counts: Option<FileCounts>,

@@ -416,9 +459,9 @@
         Span::raw(" "),
         Span::styled(
             repo.to_string(),
             Style::default()
-                .fg(Color::Indexed(117))
+                .fg(crate::view::to_color(theme.palette.header_repo))
                 .add_modifier(Modifier::BOLD),
         ),
     ];
 

@@ -426,116 +469,110 @@
         && !range.is_empty()
     {
         spans.push(Span::styled(
             " \u{2387}",
-            Style::default().fg(Color::Indexed(244)),
+            Style::default().fg(crate::view::to_color(theme.palette.header_dim)),
         ));
         spans.push(Span::styled(
             range.to_string(),
             Style::default()
-                .fg(Color::Indexed(252))
+                .fg(crate::view::to_color(theme.palette.header_branch))
                 .add_modifier(Modifier::BOLD),
         ));
     } else if let Some(b) = branch.filter(|b| !b.is_empty()) {
         spans.push(Span::styled(
             " \u{2387}",
-            Style::default().fg(Color::Indexed(244)),
+            Style::default().fg(crate::view::to_color(theme.palette.header_dim)),
         ));
         spans.push(Span::styled(
             b.to_string(),
             Style::default()
-                .fg(Color::Indexed(252))
+                .fg(crate::view::to_color(theme.palette.header_branch))
                 .add_modifier(Modifier::BOLD),
         ));
         if is_staged {
-            spans.push(Span::styled(" (", Style::default().fg(Color::Indexed(244))));
+            spans.push(Span::styled(
+                " (",
+                Style::default().fg(crate::view::to_color(theme.palette.header_dim)),
+            ));
             spans.push(Span::styled(
                 "staged",
                 Style::default()
-                    .fg(Color::Indexed(120))
+                    .fg(crate::view::to_color(theme.palette.header_staged))
                     .add_modifier(Modifier::BOLD),
             ));
-            spans.push(Span::styled(")", Style::default().fg(Color::Indexed(244))));
+            spans.push(Span::styled(
+                ")",
+                Style::default().fg(crate::view::to_color(theme.palette.header_dim)),
+            ));
         }
     } else if is_staged {
         spans.push(Span::styled(
             " \u{2387}",
-            Style::default().fg(Color::Indexed(244)),
+            Style::default().fg(crate::view::to_color(theme.palette.header_dim)),
+        ));
+        spans.push(Span::styled(
+            "(",
+            Style::default().fg(crate::view::to_color(theme.palette.header_dim)),
         ));
-        spans.push(Span::styled("(", Style::default().fg(Color::Indexed(244))));
         spans.push(Span::styled(
             "staged",
             Style::default()
-                .fg(Color::Indexed(120))
+                .fg(crate::view::to_color(theme.palette.header_staged))
                 .add_modifier(Modifier::BOLD),
         ));
-        spans.push(Span::styled(")", Style::default().fg(Color::Indexed(244))));
+        spans.push(Span::styled(
+            ")",
+            Style::default().fg(crate::view::to_color(theme.palette.header_dim)),
+        ));
     }
 
     if let Some(ref gc) = global_counts
         && !gc.is_empty()
     {
         // No dot separator: the branch glyph (or repo name) already
         // separates the global counts.
         spans.push(Span::raw(" "));
-        spans.extend(format_counts_spans(gc));
+        spans.extend(format_counts_spans(gc, &theme.palette));
     }
 
     if let Some(pfx) = common_prefix
         && !pfx.is_empty()
     {
         spans.push(Span::styled(
             " · ",
-            Style::default().fg(Color::Indexed(240)),
+            Style::default().fg(crate::view::to_color(theme.palette.header_dim)),
         ));
         spans.push(Span::styled(
             pfx.to_string(),
             Style::default()
-                .fg(Color::Indexed(152))
+                .fg(crate::view::to_color(theme.palette.header_prefix))
                 .add_modifier(Modifier::BOLD),
         ));
     }
 
     let bg = crate::view::to_color(theme.palette.header_bar_bg);
     Line::from(spans).style(Style::default().bg(bg))
 }
 
-/// Render the review header bar as a styled Ratatui [`Line`].
-pub fn header_bar_line(
-    repo: &str,
-    common_prefix: Option<&str>,
-    global_counts: Option<FileCounts>,
-    branch: Option<&str>,
-    commit_range: Option<&str>,
-    is_staged: bool,
-) -> Line<'static> {
-    header_bar_line_themed(
-        repo,
-        &crate::render::DiffuseTheme::from_env(),
-        common_prefix,
-        global_counts,
-        branch,
-        commit_range,
-        is_staged,
-    )
-}
-
 /// Render the secondary status bar as a styled Ratatui [`Line`], consuming
 /// the same shared [`status_layout`](super::status_layout) cascade as the
 /// ANSI path.
 pub fn status_bar_line(ctx: StatusBarContext<'_>) -> Line<'static> {
     use super::status_layout::{StatusSegment, status_layout};
 
     let seg_span = |seg: &StatusSegment| -> Span<'static> {
-        let mut style = Style::default().fg(Color::Indexed(seg.color));
+        let mut style = Style::default().fg(crate::view::to_color(seg.color));
         if seg.bold {
             style = style.add_modifier(Modifier::BOLD);
         }
         Span::styled(seg.text.to_string(), style)
     };
+
     let layout = status_layout(&ctx);
     let spans: Vec<Span<'static>> = layout.segments.iter().map(seg_span).collect();
-    padded_line(spans, ctx.width)
+    let bg = crate::view::to_color(ctx.theme.palette.status_bar_bg);
+    padded_line(spans, ctx.width).style(Style::default().bg(bg))
 }
 
 /// Pad spans with trailing spaces to `width` and wrap into a [`Line`].
 fn padded_line(mut spans: Vec<Span<'static>>, width: usize) -> Line<'static> {

@@ -547,25 +584,32 @@
 }
 
 /// Render the bottom navigation key-bindings ribbon as styled Ratatui
 /// [`Line`]s.
-pub fn bottom_ribbon_lines(width: usize) -> (Line<'static>, Line<'static>) {
+pub fn bottom_ribbon_lines(
+    width: usize,
+    palette: &crate::render::ThemePalette,
+) -> (Line<'static>, Line<'static>) {
+    let bg = crate::view::to_color(palette.bg_base);
     let div_str = truncate_pad(
         &format!(" {}", "─".repeat(width.saturating_sub(2).min(60))),
         width,
     );
     let divider = Line::from(Span::styled(
         div_str,
-        Style::default().fg(Color::Indexed(244)),
-    ));
+        Style::default().fg(crate::view::to_color(palette.ribbon_divider)),
+    ))
+    .style(Style::default().bg(bg));
     let ribbon_text = truncate_pad(
-        " [?]help [q]uit [j/k]move [n/p]file [J/K]hunk [Enter]toggle [v]select [m]note [o]edit [s]tage [x]discard",
+        " [?]help [q]uit [j/k]move [n/p]file [J/K]hunk [Enter]toggle [v]select [m]note [o]edit [s]tage [t]staged [T]theme [x]discard",
         width,
     );
+
     let ribbon = Line::from(Span::styled(
         ribbon_text,
-        Style::default().fg(Color::Indexed(244)),
-    ));
+        Style::default().fg(crate::view::to_color(palette.ribbon_text)),
+    ))
+    .style(Style::default().bg(bg));
     (divider, ribbon)
 }
 
 #[cfg(test)]
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/header/tests.rs</b> <code>(44kB ➞ 48kB: -32 +231)</code></summary>

```diff
@@ -1,6 +1,10 @@
 use super::*;
-use crate::core::{counts::FileCounts, notes::Side as NoteSide, wire::OutputNote};
+use crate::{
+    core::{counts::FileCounts, notes::Side as NoteSide, wire::OutputNote},
+    render::DiffuseTheme,
+};
+use ratatui::style::Color;
 
 #[test]
 fn test_render_status_bar_styling() {
     let ctx = StatusBarContext {

@@ -16,8 +20,9 @@
         is_streaming: false,
         streaming_dot: "●",
         file: None,
         hunk_counts: None,
+        theme: &crate::render::DiffuseTheme::DEFAULT,
     };
     let rendered = render_status_bar(ctx).join("\n");
     assert!(
         rendered.contains("file 1/11"),

@@ -50,8 +55,9 @@
         is_streaming: false,
         streaming_dot: "●",
         file: None,
         hunk_counts: None,
+        theme: &crate::render::DiffuseTheme::DEFAULT,
     };
     let rendered_root = render_status_bar(root_ctx).join("\n");
     assert!(
         !rendered_root.contains("prefix:"),

@@ -89,9 +95,17 @@
         new_bytes: None,
         raw_source: None,
     };
 
-    let header_line = header_bar_line("diffuse", Some("src/"), None, None, None, false);
+    let header_line = header_bar_line(
+        "diffuse",
+        &DiffuseTheme::DEFAULT,
+        Some("src/"),
+        None,
+        None,
+        None,
+        false,
+    );
     assert!(header_line.to_string().contains("diffuse"));
     assert!(header_line.to_string().contains("src/"));
     assert!(
         !header_line.to_string().contains("main.rs"),

@@ -130,9 +144,17 @@
         new_bytes: None,
         raw_source: None,
     };
 
-    let rename_header = header_bar_line("diffuse", Some("crates/"), None, None, None, false);
+    let rename_header = header_bar_line(
+        "diffuse",
+        &DiffuseTheme::DEFAULT,
+        Some("crates/"),
+        None,
+        None,
+        None,
+        false,
+    );
     assert!(rename_header.to_string().contains("crates/"));
     assert!(
         !rename_header.to_string().contains("algo.rs"),
         "top header must not show the current file"

@@ -151,8 +173,9 @@
         is_streaming: true,
         streaming_dot: "●",
         file: Some(&file),
         hunk_counts: None,
+        theme: &crate::render::DiffuseTheme::DEFAULT,
     };
     let status_line = status_bar_line(ctx);
     assert!(status_line.to_string().contains("file 1/2"));
     assert!(status_line.to_string().contains("streaming..."));

@@ -220,14 +243,14 @@
         Some(Color::Indexed(213)),
         "hunk span must use color 213"
     );
 
-    let (div, rib) = bottom_ribbon_lines(80);
+    let (div, rib) = bottom_ribbon_lines(80, &DiffuseTheme::DEFAULT.palette);
     assert!(div.to_string().contains("──"));
     assert!(rib.to_string().starts_with(" [?]help [q]uit"));
     assert!(rib.to_string().contains("[j/k]move"));
 
-    let (ansi_div, ansi_rib) = render_bottom_ribbon(80);
+    let (ansi_div, ansi_rib) = render_bottom_ribbon(80, &DiffuseTheme::DEFAULT.palette);
     assert!(ansi_div.contains("──"));
     assert!(ansi_rib.contains("[?]help [q]uit"));
 }
 

@@ -269,8 +292,9 @@
         is_streaming: false,
         streaming_dot: "●",
         file: Some(&file),
         hunk_counts: None,
+        theme: &crate::render::DiffuseTheme::DEFAULT,
     })
     .join("\n");
     assert!(
         !ansi.contains("💬"),

@@ -290,15 +314,27 @@
         is_streaming: false,
         streaming_dot: "●",
         file: Some(&file),
         hunk_counts: None,
+        theme: &crate::render::DiffuseTheme::DEFAULT,
     });
     assert!(
         !line.to_string().contains("💬"),
         "TUI status line must not show note icon when there are no notes"
     );
     // Top header with empty global counts: no note icon either.
-    let header_ansi = render_header_bar("repo", 80, None, None, None, None, false).join("\n");
+    let header_ansi = render_header_bar(
+        "repo",
+        80,
+        None,
+        None,
+        None,
+        None,
+        false,
+        &crate::render::ThemePalette::default_palette(),
+    )
+    .join("\n");
+
     assert!(
         !header_ansi.contains("💬"),
         "ANSI header must not show note icon when global counts are empty"
     );

@@ -371,8 +407,9 @@
         is_streaming: false,
         streaming_dot: "●",
         file: Some(&file),
         hunk_counts: None,
+        theme: &crate::render::DiffuseTheme::DEFAULT,
     };
     let ansi = render_status_bar(ctx).join("\n");
     assert!(
         ansi.contains("💬2"),

@@ -391,26 +428,45 @@
         mods: 0,
         movs: 0,
         notes: 2,
     };
-    let header_ansi =
-        render_header_bar("repo", 80, None, Some(global), None, None, false).join("\n");
+    let header_ansi = render_header_bar(
+        "repo",
+        80,
+        None,
+        Some(global),
+        None,
+        None,
+        false,
+        &crate::render::ThemePalette::default_palette(),
+    )
+    .join("\n");
     assert!(
         header_ansi.contains("💬2"),
         "ANSI header must show global '💬2'"
     );
 }
 
 #[test]
 fn test_header_bar_none_file_no_diffs() {
-    let ansi =
-        render_header_bar("my_repo", 80, Some("crates/"), None, None, None, false).join("\n");
+    let ansi = render_header_bar(
+        "my_repo",
+        80,
+        Some("crates/"),
+        None,
+        None,
+        None,
+        false,
+        &crate::render::ThemePalette::default_palette(),
+    )
+    .join("\n");
+
     assert!(ansi.contains("my_repo"), "must contain repo name");
     assert!(ansi.contains("crates/"), "must contain prefix");
 
-    let line = header_bar_line_themed(
+    let line = header_bar_line(
         "my_repo",
-        &crate::render::DiffuseTheme::from_env(),
+        &DiffuseTheme::DEFAULT,
         Some("crates/"),
         None,
         None,
         None,

@@ -418,9 +474,17 @@
     );
     assert!(line.to_string().contains("my_repo"));
     assert!(line.to_string().contains("crates/"));
 
-    let plain_line = header_bar_line("my_repo", None, None, None, None, false);
+    let plain_line = header_bar_line(
+        "my_repo",
+        &DiffuseTheme::DEFAULT,
+        None,
+        None,
+        None,
+        None,
+        false,
+    );
     assert!(plain_line.to_string().contains("my_repo"));
 }
 
 #[test]

@@ -438,8 +502,9 @@
         is_streaming: false,
         streaming_dot: "●",
         file: None,
         hunk_counts: None,
+        theme: &crate::render::DiffuseTheme::DEFAULT,
     };
 
     // Branch indicator (glyph and name) should not appear in the status bar
     let ansi = render_status_bar(ctx).join("\n");

@@ -468,8 +533,9 @@
         is_streaming: true,
         streaming_dot: "●",
         file: None,
         hunk_counts: None,
+        theme: &crate::render::DiffuseTheme::DEFAULT,
     };
     let ansi_on = render_status_bar(ctx_dot_on).join("\n");
     assert!(ansi_on.contains("● streaming..."));
     let line_on = status_bar_line(ctx_dot_on);

@@ -488,8 +554,9 @@
         is_streaming: true,
         streaming_dot: " ",
         file: None,
         hunk_counts: None,
+        theme: &crate::render::DiffuseTheme::DEFAULT,
     };
     let ansi_off = render_status_bar(ctx_dot_off).join("\n");
     assert!(ansi_off.contains("  streaming..."));
     let line_off = status_bar_line(ctx_dot_off);

@@ -541,8 +608,9 @@
         is_streaming: false,
         streaming_dot: "●",
         file: Some(&file),
         hunk_counts: None,
+        theme: &crate::render::DiffuseTheme::DEFAULT,
     })
     .join("\n");
     assert!(
         !ansi_mod.contains("(modified)"),

@@ -563,8 +631,9 @@
         is_streaming: false,
         streaming_dot: "●",
         file: Some(&file),
         hunk_counts: None,
+        theme: &crate::render::DiffuseTheme::DEFAULT,
     })
     .to_string();
     assert!(
         !line_mod.contains("(modified)"),

@@ -586,8 +655,9 @@
         is_streaming: false,
         streaming_dot: "●",
         file: Some(&file),
         hunk_counts: None,
+        theme: &crate::render::DiffuseTheme::DEFAULT,
     })
     .join("\n");
     assert!(
         ansi_add.contains("(added)"),

@@ -606,8 +676,9 @@
         is_streaming: false,
         streaming_dot: "●",
         file: Some(&file),
         hunk_counts: None,
+        theme: &crate::render::DiffuseTheme::DEFAULT,
     })
     .to_string();
     assert!(
         line_add.contains("(added)"),

@@ -629,8 +700,9 @@
         is_streaming: false,
         streaming_dot: "●",
         file: Some(&file),
         hunk_counts: None,
+        theme: &crate::render::DiffuseTheme::DEFAULT,
     })
     .join("\n");
     assert!(
         ansi_del.contains("(deleted)"),

@@ -649,8 +721,9 @@
         is_streaming: false,
         streaming_dot: "●",
         file: Some(&file),
         hunk_counts: None,
+        theme: &crate::render::DiffuseTheme::DEFAULT,
     })
     .to_string();
     assert!(
         line_del.contains("(deleted)"),

@@ -745,9 +818,17 @@
         movs: 0,
         notes: 0,
     };
 
-    let header_line = header_bar_line("diffuse", None, Some(global_counts), None, None, false);
+    let header_line = header_bar_line(
+        "diffuse",
+        &DiffuseTheme::DEFAULT,
+        None,
+        Some(global_counts),
+        None,
+        None,
+        false,
+    );
     let text = header_line.to_string();
     assert_eq!(
         text, " diffuse −7 +15 ~6",
         "header text must format: diffuse <global mod counts> with no dot separator"

@@ -785,10 +866,17 @@
         mods: 6,
         movs: 2,
         notes: 0,
     };
-    let mov_header_line =
-        header_bar_line("diffuse", None, Some(global_with_movs), None, None, false);
+    let mov_header_line = header_bar_line(
+        "diffuse",
+        &DiffuseTheme::DEFAULT,
+        None,
+        Some(global_with_movs),
+        None,
+        None,
+        false,
+    );
     let mov_text = mov_header_line.to_string();
     assert_eq!(
         mov_text, " diffuse −7 +15 ~6 ≈2",
         "header text must format: diffuse −7 +15 ~6 ≈2 with no dot separator"

@@ -818,8 +906,9 @@
         is_streaming: false,
         streaming_dot: "●",
         file: Some(&file_with_movs),
         hunk_counts: None,
+        theme: &crate::render::DiffuseTheme::DEFAULT,
     };
     let local_mov_text = status_bar_line(status_ctx).to_string();
     assert!(
         local_mov_text.contains("AGENTS.md"),

@@ -869,10 +958,19 @@
         movs: 2,
         notes: 0,
     };
 
-    let ansi_lines =
-        render_header_bar("diffuse", 120, None, Some(global_counts), None, None, false);
+    let ansi_lines = render_header_bar(
+        "diffuse",
+        120,
+        None,
+        Some(global_counts),
+        None,
+        None,
+        false,
+        &crate::render::ThemePalette::default_palette(),
+    );
+
     let joined = ansi_lines.join("\n");
 
     // Check highlighted global mod counts in ANSI escapes
     assert!(joined.contains("\x1b[1m\x1b[38;5;203m−7\x1b[0m"));

@@ -898,8 +996,9 @@
         is_streaming: false,
         streaming_dot: "●",
         file: Some(&file),
         hunk_counts: None,
+        theme: &crate::render::DiffuseTheme::DEFAULT,
     })
     .join("\n");
     assert!(status_ansi.contains("AGENTS.md"));
     assert!(status_ansi.contains("file 1/1"));

@@ -915,9 +1014,17 @@
         notes: 0,
     };
 
     // No file in the top header: repo, global counts, prefix only.
-    let none_line = header_bar_line("diffuse", None, Some(global_counts), None, None, false);
+    let none_line = header_bar_line(
+        "diffuse",
+        &DiffuseTheme::DEFAULT,
+        None,
+        Some(global_counts),
+        None,
+        None,
+        false,
+    );
     assert_eq!(none_line.to_string(), " diffuse −5 +20 ~3");
 
     // Common prefix + file
     let file = OutputFile {

@@ -950,8 +1057,9 @@
     };
 
     let pfx_line = header_bar_line(
         "diffuse",
+        &DiffuseTheme::DEFAULT,
         Some("crates/diffuse-tui/src/"),
         Some(global_counts),
         None,
         None,

@@ -976,8 +1084,9 @@
         is_streaming: false,
         streaming_dot: "●",
         file: Some(&file),
         hunk_counts: None,
+        theme: &crate::render::DiffuseTheme::DEFAULT,
     })
     .to_string();
     assert!(
         pfx_status.contains("main.rs"),

@@ -991,8 +1100,9 @@
 
 #[test]
 fn test_format_counts_plain_ansi_spans_identical_underlying_struct() {
     use crate::view::header::{format_counts_ansi, format_counts_plain, format_counts_spans};
+    let p = crate::render::ThemePalette::default_palette();
 
     // Test with all change types populated
     let counts = FileCounts {
         adds: 15,

@@ -1003,13 +1113,13 @@
     };
 
     assert_eq!(format_counts_plain(&counts), "−7 +15 ~6 ≈2");
     assert_eq!(
-        format_counts_ansi(&counts),
+        format_counts_ansi(&counts, &p),
         "\x1b[1m\x1b[38;5;203m−7\x1b[0m \x1b[1m\x1b[38;5;120m+15\x1b[0m \x1b[1m\x1b[38;5;214m~6\x1b[0m \x1b[1m\x1b[38;5;147m≈2\x1b[0m"
     );
 
-    let spans = format_counts_spans(&counts);
+    let spans = format_counts_spans(&counts, &p);
     assert_eq!(spans.len(), 4);
     assert_eq!(spans[0].content, "−7");
     assert_eq!(spans[0].style.fg, Some(Color::Indexed(203)));
     assert_eq!(spans[1].content, " +15");

@@ -1028,19 +1138,20 @@
         notes: 0,
     };
     assert_eq!(format_counts_plain(&del_only), "−4");
     assert_eq!(
-        format_counts_ansi(&del_only),
+        format_counts_ansi(&del_only, &p),
         "\x1b[1m\x1b[38;5;203m−4\x1b[0m"
     );
-    let del_spans = format_counts_spans(&del_only);
+    let del_spans = format_counts_spans(&del_only, &p);
     assert_eq!(del_spans.len(), 1);
     assert_eq!(del_spans[0].content, "−4");
 }
 
 #[test]
 fn test_format_counts_omit_zero_dels() {
     use crate::view::header::{format_counts_ansi, format_counts_plain, format_counts_spans};
+    let p = crate::render::ThemePalette::default_palette();
 
     // No del lines: the −0 segment must be omitted like any other zero.
     let adds_only = FileCounts {
         adds: 3,

@@ -1050,12 +1161,12 @@
         notes: 0,
     };
     assert_eq!(format_counts_plain(&adds_only), "+3 ~1");
     assert_eq!(
-        format_counts_ansi(&adds_only),
+        format_counts_ansi(&adds_only, &p),
         "\x1b[1m\x1b[38;5;120m+3\x1b[0m \x1b[1m\x1b[38;5;214m~1\x1b[0m"
     );
-    let spans = format_counts_spans(&adds_only);
+    let spans = format_counts_spans(&adds_only, &p);
     assert_eq!(spans.len(), 2);
     assert_eq!(spans[0].content, "+3");
     assert_eq!(spans[0].style.fg, Some(Color::Indexed(120)));
     assert_eq!(spans[1].content, " ~1");

@@ -1073,10 +1184,12 @@
 }
 
 #[test]
 fn test_header_bar_shows_branch_indicator() {
+    let p = crate::render::ThemePalette::default_palette();
     // ANSI header with branch
-    let ansi = render_header_bar("diffuse", 80, None, None, Some("main"), None, false).join("\n");
+    let ansi =
+        render_header_bar("diffuse", 80, None, None, Some("main"), None, false, &p).join("\n");
     assert!(
         ansi.contains("\u{2387}"),
         "ANSI header must show branch glyph"
     );

@@ -1093,16 +1206,25 @@
         "ANSI header must not place a dot between repo name and branch glyph"
     );
 
     // ANSI header without branch
-    let ansi_no_branch = render_header_bar("diffuse", 80, None, None, None, None, false).join("\n");
+    let ansi_no_branch =
+        render_header_bar("diffuse", 80, None, None, None, None, false, &p).join("\n");
     assert!(
         !ansi_no_branch.contains("\u{2387}"),
         "ANSI header must not show branch glyph when branch is None"
     );
 
     // Ratatui header with branch — verify spans contain branch
-    let line = header_bar_line("diffuse", None, None, Some("main"), None, false);
+    let line = header_bar_line(
+        "diffuse",
+        &DiffuseTheme::DEFAULT,
+        None,
+        None,
+        Some("main"),
+        None,
+        false,
+    );
     let text = line.to_string();
     assert!(
         text.contains("\u{2387}"),
         "header line must show branch glyph"

@@ -1137,17 +1259,27 @@
         "branch glyph span must directly precede the branch name span"
     );
 
     // Commit range shows the same branch glyph in header
-    let line_range = header_bar_line("diffuse", None, None, None, Some("v1.0..v2.0"), false);
+    let line_range = header_bar_line(
+        "diffuse",
+        &DiffuseTheme::DEFAULT,
+        None,
+        None,
+        None,
+        Some("v1.0..v2.0"),
+        false,
+    );
     assert!(line_range.to_string().contains("v1.0..v2.0"));
     assert!(line_range.to_string().contains("\u{2387}"));
 }
 
 #[test]
 fn test_header_bar_shows_staged_indicator() {
+    let p = crate::render::ThemePalette::default_palette();
     // When is_staged is true, the header must show `(staged)` after the branch
-    let ansi = render_header_bar("diffuse", 80, None, None, Some("work"), None, true).join("\n");
+    let ansi =
+        render_header_bar("diffuse", 80, None, None, Some("work"), None, true, &p).join("\n");
     let visible_ansi = crate::render::ansi::strip_ansi(&ansi);
     assert!(
         visible_ansi.contains("work"),
         "ANSI header must show branch name"

@@ -1161,9 +1293,17 @@
         "ANSI header must style staged in green"
     );
 
     // Ratatui line with is_staged
-    let line = header_bar_line("diffuse", None, None, Some("work"), None, true);
+    let line = header_bar_line(
+        "diffuse",
+        &DiffuseTheme::DEFAULT,
+        None,
+        None,
+        Some("work"),
+        None,
+        true,
+    );
     let text = line.to_string();
     assert!(text.contains("work"), "Ratatui line must show branch name");
     assert!(
         text.contains("(staged)"),

@@ -1181,8 +1321,9 @@
 }
 
 #[test]
 fn test_top_header_drops_file_section_and_counts_dot() {
+    let p = crate::render::ThemePalette::default_palette();
     let global = FileCounts {
         adds: 15,
         dels: 7,
         mods: 6,

@@ -1198,8 +1339,9 @@
         Some(global),
         Some("main"),
         None,
         false,
+        &p,
     )
     .join("\n");
     assert!(ansi.contains("diffuse"), "must show repo name");
     let visible = crate::render::ansi::strip_ansi(&ansi);

@@ -1213,9 +1355,17 @@
         "top header must not show the current file"
     );
 
     // Ratatui header renders the exact compact form.
-    let line = header_bar_line("diffuse", None, Some(global), Some("main"), None, false);
+    let line = header_bar_line(
+        "diffuse",
+        &DiffuseTheme::DEFAULT,
+        None,
+        Some(global),
+        Some("main"),
+        None,
+        false,
+    );
     assert_eq!(
         line.to_string(),
         " diffuse \u{2387}main −7 +15 ~6 💬2",
         "unexpected top header text"

@@ -1298,9 +1448,11 @@
         is_streaming: false,
         streaming_dot: "●",
         file: Some(&file),
         hunk_counts: Some(hunk_counts),
+        theme: &crate::render::DiffuseTheme::DEFAULT,
     };
+
     let ansi = render_status_bar(ctx).join("\n");
     let visible = crate::render::ansi::strip_ansi(&ansi);
     assert_eq!(
         visible.trim_end(),

@@ -1361,8 +1513,9 @@
         is_streaming: false,
         streaming_dot: "●",
         file,
         hunk_counts: None,
+        theme: &crate::render::DiffuseTheme::DEFAULT,
     }
 }
 
 #[test]

@@ -1502,4 +1655,50 @@
         text.starts_with(" F2/25 +3 · H1/1 · 12345678901234567890"),
         "ratatui bar matches the ANSI order: {text:?}"
     );
 }
+
+#[test]
+fn test_status_bar_background_styled() {
+    let file = status_test_file("src/main.rs");
+    let mut ctx = status_ctx(Some(&file), 80);
+
+    // Dark theme
+    ctx.theme = &crate::render::DiffuseTheme::DEFAULT;
+    let dark_line = status_bar_line(ctx);
+    assert_eq!(
+        dark_line.style.bg,
+        Some(crate::view::to_color(
+            crate::render::DiffuseTheme::DEFAULT.palette.status_bar_bg
+        ))
+    );
+    let dark_ansi = render_status_bar(ctx).join("\n");
+    assert!(
+        dark_ansi.contains(
+            &crate::render::DiffuseTheme::DEFAULT
+                .palette
+                .status_bar_bg
+                .bg_code()
+        ),
+        "ANSI status bar must include dark status_bar_bg"
+    );
+
+    // Light theme
+    ctx.theme = &crate::render::DiffuseTheme::LIGHT;
+    let light_line = status_bar_line(ctx);
+    assert_eq!(
+        light_line.style.bg,
+        Some(crate::view::to_color(
+            crate::render::DiffuseTheme::LIGHT.palette.status_bar_bg
+        ))
+    );
+    let light_ansi = render_status_bar(ctx).join("\n");
+    assert!(
+        light_ansi.contains(
+            &crate::render::DiffuseTheme::LIGHT
+                .palette
+                .status_bar_bg
+                .bg_code()
+        ),
+        "ANSI status bar must include light status_bar_bg"
+    );
+}
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/modals.rs</b> <code>(30kB ➞ 32kB: -77 +135)</code></summary>

```diff
@@ -12,9 +12,9 @@
 use crate::{
     core::wire::PipelineOutput,
     finder::FileFinderState,
     render::{
-        DiffuseTheme, render_row_segment, styled_prefix,
+        ColorExt, DiffuseTheme, render_row_segment, styled_prefix,
         width::{char_width, display_width},
     },
 };
 

@@ -30,9 +30,9 @@
     }
 }
 
 /// Render the `?` key-bindings modal as full-screen overlay lines.
-pub fn render_help_modal(width: usize, height: usize) -> Vec<String> {
+pub fn render_help_modal(width: usize, height: usize, theme: &DiffuseTheme) -> Vec<String> {
     let key_w = if width < 48 {
         16
     } else if width < 58 {
         22

@@ -52,23 +52,31 @@
         ("w", "toggle word diff"),
         ("y", "toggle syntax highlight"),
         ("R", "toggle raw diff view"),
         ("t", "toggle staged / unstaged"),
+        ("T", "toggle light / dark theme"),
         ("a · +", "expand all context lines"),
         ("c / C", "reset hunk / all context"),
         ("m", "new note"),
         ("d", "delete note"),
         ("?", "toggle help"),
         ("q · Ctrl+c", "quit"),
     ];
 
+    let p = &theme.palette;
+    let bg_code = p.modal_bg.bg_code();
+    let border_code = p.modal_border.fg_code();
+    let title_code = p.modal_title.fg_code();
+    let text_code = p.modal_text.fg_code();
+    let dim_code = p.modal_dim.fg_code();
+
     let mut lines = Vec::new();
     lines.push(format!(
-        "\x1b[48;5;236m\x1b[1m\x1b[38;5;231m{}\x1b[0m",
+        "{bg_code}\x1b[1m{title_code}{}\x1b[0m",
         truncate_pad("  KEY BINDINGS", width)
     ));
     lines.push(format!(
-        "\x1b[48;5;236m\x1b[38;5;240m{}\x1b[0m",
+        "{bg_code}{border_code}{}\x1b[0m",
         "─".repeat(width)
     ));
 
     for (key, desc) in entries {

@@ -82,21 +90,21 @@
             let d = wrapped_descs.get(i).map(|s| s.as_str()).unwrap_or("");
             let k_str = truncate_pad(k, key_w);
             let line_raw = format!("  {k_str} {d}");
             lines.push(format!(
-                "\x1b[48;5;236m\x1b[38;5;255m{}\x1b[0m",
+                "{bg_code}{text_code}{}\x1b[0m",
                 truncate_pad(&line_raw, width)
             ));
         }
     }
 
     lines.push(format!(
-        "\x1b[48;5;236m\x1b[38;5;244m{}\x1b[0m",
+        "{bg_code}{dim_code}{}\x1b[0m",
         truncate_pad("  ? · Esc to close", width)
     ));
 
     while lines.len() < height {
-        lines.push(format!("\x1b[48;5;236m{}\x1b[0m", " ".repeat(width)));
+        lines.push(format!("{bg_code}{}\x1b[0m", " ".repeat(width)));
     }
 
     lines
 }

@@ -150,9 +158,9 @@
 }
 
 /// Render the Help Modal directly as a full-screen Ratatui widget popup with
 /// rounded borders.
-pub fn render_help_modal_widget(f: &mut Frame, area: Rect) {
+pub fn render_help_modal_widget(f: &mut Frame, theme: &DiffuseTheme, area: Rect) {
     let entries: &[(&str, &str)] = &[
         ("j · ↓ / k · ↑", "next / prev line"),
         ("J · } / K · {", "next / prev hunk"),
         ("Space · PgDn · Ctrl+d · Ctrl+f", "page down"),

@@ -164,8 +172,9 @@
         ("w", "toggle word diff"),
         ("y", "toggle syntax highlight"),
         ("R", "toggle raw diff view"),
         ("t", "toggle staged / unstaged"),
+        ("T", "toggle light / dark theme"),
         ("a · +", "expand all context lines"),
         ("c / C", "reset hunk / all context"),
         ("m", "new note"),
         ("d", "delete note"),

@@ -174,22 +183,23 @@
     ];
 
     f.render_widget(Clear, area);
 
+    let p = &theme.palette;
     let block = Block::default()
         .borders(Borders::ALL)
         .border_type(BorderType::Rounded)
         .title(" KEY BINDINGS · ? / Esc close ")
         .title_style(
             Style::default()
-                .fg(Color::Indexed(231))
+                .fg(crate::view::to_color(p.modal_title))
                 .add_modifier(Modifier::BOLD),
         )
-        .border_style(Style::default().fg(Color::Indexed(240)))
+        .border_style(Style::default().fg(crate::view::to_color(p.modal_border)))
         .style(
             Style::default()
-                .bg(Color::Indexed(236))
-                .fg(Color::Indexed(252)),
+                .bg(crate::view::to_color(p.modal_bg))
+                .fg(crate::view::to_color(p.modal_text)),
         );
 
     let inner_w = area.width.saturating_sub(2) as usize;
     let key_w = if inner_w < 44 {

@@ -213,18 +223,21 @@
             lines.push(Line::from(vec![
                 Span::styled(
                     format!(" {:<key_w$} ", k),
                     Style::default()
-                        .fg(Color::Indexed(51))
+                        .fg(crate::view::to_color(p.accent))
                         .add_modifier(Modifier::BOLD),
                 ),
-                Span::styled(d.to_string(), Style::default().fg(Color::Indexed(252))),
+                Span::styled(
+                    d.to_string(),
+                    Style::default().fg(crate::view::to_color(p.modal_text)),
+                ),
             ]));
         }
     }
 
-    let p = Paragraph::new(lines).block(block);
-    f.render_widget(p, area);
+    let p_widget = Paragraph::new(lines).block(block);
+    f.render_widget(p_widget, area);
 }
 
 /// Render the fuzzy file finder popup dialog covering the full screen with a
 /// top finder list and bottom diff preview.

@@ -232,9 +245,15 @@
     output: &PipelineOutput,
     finder: &FileFinderState,
     width: usize,
     height: usize,
+    theme: &DiffuseTheme,
 ) -> Vec<String> {
+    let p = &theme.palette;
+    let bg_code = p.modal_bg.bg_code();
+    let border_code = p.modal_border.fg_code();
+    let title_code = p.modal_title.fg_code();
+
     let mut lines = Vec::new();
 
     let header_info = if width < 50 {
         format!(

@@ -257,31 +276,31 @@
             finder.matches.len()
         )
     };
     lines.push(format!(
-        "\x1b[48;5;236m\x1b[1m\x1b[38;5;231m{}\x1b[0m",
+        "{bg_code}\x1b[1m{title_code}{}\x1b[0m",
         truncate_pad(&header_info, width)
     ));
     lines.push(format!(
-        "\x1b[48;5;236m\x1b[38;5;240m{}\x1b[0m",
+        "{bg_code}{border_code}{}\x1b[0m",
         "─".repeat(width)
     ));
 
     let prompt = format!("  @ {}█", finder.query);
     lines.push(format!(
-        "\x1b[48;5;236m\x1b[1m\x1b[38;5;231m{}\x1b[0m",
+        "{bg_code}\x1b[1m{title_code}{}\x1b[0m",
         truncate_pad(&prompt, width)
     ));
     lines.push(format!(
-        "\x1b[48;5;236m\x1b[38;5;240m{}\x1b[0m",
+        "{bg_code}{border_code}{}\x1b[0m",
         "─".repeat(width)
     ));
 
     let max_visible = 6.min(height.saturating_sub(10).max(3));
     let total = finder.matches.len();
     if total == 0 {
         lines.push(format!(
-            "\x1b[48;5;236m\x1b[38;5;240m{}\x1b[0m",
+            "{bg_code}{border_code}{}\x1b[0m",
             truncate_pad("  No matching files in diff", width)
         ));
     } else {
         let start = if total <= max_visible || finder.selected_idx < max_visible {

@@ -297,46 +316,46 @@
             let f = &output.files[m.file_idx];
             let prefix = if is_sel { "▶ " } else { "  " };
             let stats = format!("+{} -{} ~{}", f.counts.adds, f.counts.dels, f.counts.mods);
 
-            let bg_code = if is_sel {
-                "\x1b[48;5;239m"
+            let row_bg_code = if is_sel {
+                p.modal_selected_bg.bg_code()
             } else {
-                "\x1b[48;5;236m"
+                p.modal_bg.bg_code()
             };
             let stats_color = if is_sel {
-                "\x1b[38;5;248m"
+                p.modal_selected_fg.fg_code()
             } else {
-                "\x1b[38;5;242m"
+                p.modal_dim.fg_code()
             };
             let prefix_color = if is_sel {
-                "\x1b[1m\x1b[38;5;120m"
+                format!("\x1b[1m{}", p.count_adds.fg_code())
             } else {
-                "\x1b[38;5;244m"
+                p.modal_dim.fg_code()
             };
 
             let prefix_w = visible_width(prefix);
             let stats_w = stats.len();
             let right_margin = 2;
             let avail_path_w = width.saturating_sub(prefix_w + 2 + stats_w + right_margin);
 
             let (path_display, path_vis_w) =
-                format_path_matches(&m.path, &m.match_indices, avail_path_w, is_sel);
+                format_path_matches(&m.path, &m.match_indices, avail_path_w, is_sel, p);
 
             let used_w = prefix_w + path_vis_w + stats_w + right_margin;
             let pad_w = width.saturating_sub(used_w);
             let padding = " ".repeat(pad_w);
 
             let line_raw = format!(
-                "{bg_code}{prefix_color}{prefix}{path_display}{bg_code}{padding}{stats_color}{stats}  \x1b[0m"
+                "{row_bg_code}{prefix_color}{prefix}{path_display}{row_bg_code}{padding}{stats_color}{stats}  \x1b[0m"
             );
             lines.push(line_raw);
         }
     }
 
     // Horizontal ruler dividing finder matches from the live diff preview
     lines.push(format!(
-        "\x1b[48;5;236m\x1b[38;5;240m{}\x1b[0m",
+        "{bg_code}{border_code}{}\x1b[0m",
         "─".repeat(width)
     ));
 
     // Bottom Preview Section (rendered exactly like a real diff, without the

@@ -346,17 +365,20 @@
 
         let remaining = height.saturating_sub(lines.len());
         if f.rows.is_empty() {
             if remaining > 0 {
+                let dim_code = p.modal_dim.fg_code();
                 lines.push(format!(
-                    "\x1b[48;5;236m\x1b[38;5;242m{}\x1b[0m",
+                    "{bg_code}{dim_code}{}\x1b[0m",
                     truncate_pad("      (No diff rows to display)", width)
                 ));
             }
         } else {
             let text_cols = width.saturating_sub(6).max(1);
             for r in f.rows.iter().take(remaining) {
-                let pfx = styled_prefix(r.kind, r.mov_side, r.new_line, r.old_line, &r.runs, true);
+                let pfx = styled_prefix(
+                    r.kind, r.mov_side, r.new_line, r.old_line, &r.runs, true, theme,
+                );
                 let rendered_row = render_row_segment(
                     &r.text,
                     r.del_text.as_deref(),
                     &r.spans,

@@ -369,9 +391,9 @@
                     false,
                     0,
                     true,
                     true,
-                    &DiffuseTheme::DEFAULT,
+                    theme,
                 );
                 let vis_w = visible_width(&rendered_row);
                 let pad_str = if vis_w < width {
                     " ".repeat(width - vis_w)

@@ -383,9 +405,9 @@
         }
     }
 
     while lines.len() < height {
-        lines.push(format!("\x1b[48;5;236m{}\x1b[0m", " ".repeat(width)));
+        lines.push(format!("{bg_code}{}\x1b[0m", " ".repeat(width)));
     }
 
     lines
 }

@@ -395,12 +417,14 @@
 pub fn render_finder_modal_widget(
     f: &mut Frame,
     output: &PipelineOutput,
     finder: &FileFinderState,
+    theme: &DiffuseTheme,
     area: Rect,
 ) {
     f.render_widget(Clear, area);
 
+    let p = &theme.palette;
     let file_list_h = (area.height / 5).max(3);
     let finder_h = (file_list_h + 4).min(area.height.saturating_sub(4)).max(4);
     let chunks = Layout::default()
         .direction(Direction::Vertical)

@@ -423,12 +447,18 @@
     let block = Block::default()
         .borders(Borders::ALL)
         .border_type(BorderType::Rounded)
         .title(title)
+        .title_style(
+            Style::default()
+                .fg(crate::view::to_color(p.modal_title))
+                .add_modifier(Modifier::BOLD),
+        )
+        .border_style(Style::default().fg(crate::view::to_color(p.modal_border)))
         .style(
             Style::default()
-                .bg(Color::Indexed(236))
-                .fg(Color::Indexed(252)),
+                .bg(crate::view::to_color(p.modal_bg))
+                .fg(crate::view::to_color(p.modal_text)),
         );
 
     let inner_w = finder_area.width.saturating_sub(2) as usize;
 

@@ -436,30 +466,30 @@
     finder_lines.push(Line::from(vec![
         Span::styled(
             "@ ",
             Style::default()
-                .fg(Color::Indexed(220))
+                .fg(crate::view::to_color(p.status_bar_accent))
                 .add_modifier(Modifier::BOLD),
         ),
         Span::styled(
             finder.query.clone(),
             Style::default()
-                .fg(Color::Indexed(231))
+                .fg(crate::view::to_color(p.modal_title))
                 .add_modifier(Modifier::BOLD),
         ),
-        Span::styled("█", Style::default().fg(Color::Indexed(51))),
+        Span::styled("█", Style::default().fg(crate::view::to_color(p.accent))),
     ]));
     finder_lines.push(Line::from(Span::styled(
         "─".repeat(inner_w),
-        Style::default().fg(Color::Indexed(240)),
+        Style::default().fg(crate::view::to_color(p.modal_border)),
     )));
 
     let max_visible = (finder_area.height.saturating_sub(4) as usize).max(1);
     let total = finder.matches.len();
     if total == 0 {
         finder_lines.push(Line::from(Span::styled(
             "  No matching files in diff",
-            Style::default().fg(Color::Indexed(240)),
+            Style::default().fg(crate::view::to_color(p.modal_dim)),
         )));
     } else {
         let start = if total <= max_visible || finder.selected_idx < max_visible {
             0

@@ -481,27 +511,27 @@
             let mut spans = vec![Span::styled(
                 prefix,
                 if is_sel {
                     Style::default()
-                        .fg(Color::Indexed(120))
+                        .fg(crate::view::to_color(p.count_adds))
                         .add_modifier(Modifier::BOLD)
                 } else {
-                    Style::default().fg(Color::Indexed(244))
+                    Style::default().fg(crate::view::to_color(p.modal_dim))
                 },
             )];
 
             let prefix_w = display_width(prefix);
             let stats_w = stats.len();
             let avail_path_w = inner_w.saturating_sub(prefix_w + 2 + stats_w);
             let path_spans =
-                format_path_matches_spans(&m.path, &m.match_indices, avail_path_w, is_sel);
+                format_path_matches_spans(&m.path, &m.match_indices, avail_path_w, is_sel, p);
             let path_len: usize = path_spans.iter().map(|s| display_width(&s.content)).sum();
             spans.extend(path_spans);
 
             let bg_color = if is_sel {
-                Color::Indexed(239)
+                crate::view::to_color(p.modal_selected_bg)
             } else {
-                Color::Indexed(236)
+                crate::view::to_color(p.modal_bg)
             };
             let pad_style = Style::default().bg(bg_color);
 
             let pad_w = inner_w.saturating_sub(prefix_w + path_len + stats_w);

@@ -509,20 +539,20 @@
             spans.push(Span::styled(
                 stats,
                 if is_sel {
                     Style::default()
-                        .fg(Color::Indexed(248))
-                        .bg(Color::Indexed(239))
+                        .fg(crate::view::to_color(p.modal_selected_fg))
+                        .bg(crate::view::to_color(p.modal_selected_bg))
                 } else {
                     Style::default()
-                        .fg(Color::Indexed(242))
-                        .bg(Color::Indexed(236))
+                        .fg(crate::view::to_color(p.modal_dim))
+                        .bg(crate::view::to_color(p.modal_bg))
                 },
             ));
 
             let mut line = Line::from(spans);
             if is_sel {
-                line = line.style(Style::default().bg(Color::Indexed(239)));
+                line = line.style(Style::default().bg(crate::view::to_color(p.modal_selected_bg)));
             }
             finder_lines.push(line);
         }
     }

@@ -534,12 +564,18 @@
     let preview_block = Block::default()
         .borders(Borders::ALL)
         .border_type(BorderType::Rounded)
         .title(" PREVIEW ")
+        .title_style(
+            Style::default()
+                .fg(crate::view::to_color(p.modal_title))
+                .add_modifier(Modifier::BOLD),
+        )
+        .border_style(Style::default().fg(crate::view::to_color(p.modal_border)))
         .style(
             Style::default()
-                .bg(Color::Indexed(236))
-                .fg(Color::Indexed(252)),
+                .bg(crate::view::to_color(p.modal_bg))
+                .fg(crate::view::to_color(p.modal_text)),
         );
 
     let mut preview_lines = Vec::new();
     if let Some(m) = finder.matches.get(finder.selected_idx) {

@@ -550,13 +586,15 @@
             .max(1);
         if file.rows.is_empty() {
             preview_lines.push(Line::from(Span::styled(
                 "  (No diff lines to preview)",
-                Style::default().fg(Color::Indexed(242)),
+                Style::default().fg(crate::view::to_color(p.modal_dim)),
             )));
         } else {
             for r in file.rows.iter().take(max_preview_rows) {
-                let pfx = styled_prefix(r.kind, r.mov_side, r.new_line, r.old_line, &r.runs, true);
+                let pfx = styled_prefix(
+                    r.kind, r.mov_side, r.new_line, r.old_line, &r.runs, true, theme,
+                );
                 let rendered_row = render_row_segment(
                     &r.text,
                     r.del_text.as_deref(),
                     &r.spans,

@@ -569,9 +607,9 @@
                     false,
                     0,
                     true,
                     true,
-                    &DiffuseTheme::DEFAULT,
+                    theme,
                 );
                 preview_lines.push(ansi_to_ratatui_line(&rendered_row));
             }
         }

@@ -587,10 +625,12 @@
     f: &mut Frame,
     loc: &str,
     draft: &str,
     editor: Option<&mut crate::editor::Editor>,
+    theme: &DiffuseTheme,
     area: Rect,
 ) {
+    let p = &theme.palette;
     let margin_w = if area.width <= 60 { 2 } else { 4 };
     let modal_w = area.width.saturating_sub(margin_w).min(88);
 
     let min_h = 7.min(area.height);

@@ -632,12 +672,18 @@
     let block = Block::default()
         .borders(Borders::ALL)
         .border_type(BorderType::Rounded)
         .title(title)
+        .title_style(
+            Style::default()
+                .fg(crate::view::to_color(p.warning))
+                .add_modifier(Modifier::BOLD),
+        )
+        .border_style(Style::default().fg(crate::view::to_color(p.modal_border)))
         .style(
             Style::default()
-                .bg(Color::Indexed(236))
-                .fg(Color::Indexed(220)),
+                .bg(crate::view::to_color(p.modal_bg))
+                .fg(crate::view::to_color(p.modal_text)),
         );
 
     let inner = block.inner(modal_area);
     f.render_widget(block, modal_area);

@@ -746,8 +792,9 @@
     path: &str,
     indices: &[usize],
     max_w: usize,
     selected: bool,
+    palette: &crate::render::ThemePalette,
 ) -> (String, usize) {
     let clean = if path.contains('\t') {
         Cow::Owned(path.replace('\t', "⇥"))
     } else {

@@ -755,15 +802,18 @@
     };
     let char_count = clean.chars().count();
     if char_count <= max_w {
         (
-            highlight_path_matches(&clean, indices, selected),
+            highlight_path_matches(&clean, indices, selected, palette),
             char_count,
         )
     } else if max_w <= 2 {
         let truncated: String = clean.chars().take(max_w).collect();
         let len = truncated.chars().count();
-        (highlight_path_matches(&truncated, indices, selected), len)
+        (
+            highlight_path_matches(&truncated, indices, selected, palette),
+            len,
+        )
     } else {
         let keep_chars = max_w - 1;
         let skip_chars = char_count - keep_chars;
         let mut actual_skip = skip_chars;

@@ -786,13 +836,13 @@
             .filter(|&idx| idx >= actual_skip)
             .map(|idx| idx - actual_skip)
             .collect();
         let default_color = if selected {
-            "\x1b[1m\x1b[38;5;231m"
+            format!("\x1b[1m{}", palette.modal_title.fg_code())
         } else {
-            "\x1b[38;5;250m"
+            palette.modal_text.fg_code()
         };
-        let tail_highlighted = highlight_path_matches(&tail, &shifted_indices, selected);
+        let tail_highlighted = highlight_path_matches(&tail, &shifted_indices, selected, palette);
         (
             format!("{default_color}…{tail_highlighted}"),
             1 + tail.chars().count(),
         )

@@ -803,20 +853,21 @@
     path: &str,
     indices: &[usize],
     max_w: usize,
     selected: bool,
+    palette: &crate::render::ThemePalette,
 ) -> Vec<Span<'static>> {
     let clean = if path.contains('\t') {
         Cow::Owned(path.replace('\t', "⇥"))
     } else {
         Cow::Borrowed(path)
     };
     let char_count = clean.chars().count();
     if char_count <= max_w {
-        highlight_path_matches_spans(&clean, indices, selected)
+        highlight_path_matches_spans(&clean, indices, selected, palette)
     } else if max_w <= 2 {
         let truncated: String = clean.chars().take(max_w).collect();
-        highlight_path_matches_spans(&truncated, indices, selected)
+        highlight_path_matches_spans(&truncated, indices, selected, palette)
     } else {
         let keep_chars = max_w - 1;
         let skip_chars = char_count - keep_chars;
         let mut actual_skip = skip_chars;

@@ -840,18 +891,19 @@
             .map(|idx| idx - actual_skip)
             .collect();
         let default_style = if selected {
             Style::default()
-                .fg(Color::Indexed(231))
+                .fg(crate::view::to_color(palette.modal_title))
                 .add_modifier(Modifier::BOLD)
         } else {
-            Style::default().fg(Color::Indexed(250))
+            Style::default().fg(crate::view::to_color(palette.modal_text))
         };
         let mut spans = vec![Span::styled("…", default_style)];
         spans.extend(highlight_path_matches_spans(
             &tail,
             &shifted_indices,
             selected,
+            palette,
         ));
         spans
     }
 }

@@ -859,19 +911,20 @@
 fn highlight_path_matches_spans(
     path: &str,
     indices: &[usize],
     selected: bool,
+    palette: &crate::render::ThemePalette,
 ) -> Vec<Span<'static>> {
     let mut spans = Vec::new();
     let default_style = if selected {
         Style::default()
-            .fg(Color::Indexed(231))
+            .fg(crate::view::to_color(palette.modal_title))
             .add_modifier(Modifier::BOLD)
     } else {
-        Style::default().fg(Color::Indexed(250))
+        Style::default().fg(crate::view::to_color(palette.modal_text))
     };
     let match_style = Style::default()
-        .fg(Color::Indexed(51))
+        .fg(crate::view::to_color(palette.accent))
         .add_modifier(Modifier::BOLD);
 
     let mut cur_text = String::new();
     let mut cur_matched = None;

@@ -899,25 +952,30 @@
     }
     spans
 }
 
-fn highlight_path_matches(path: &str, indices: &[usize], selected: bool) -> String {
+fn highlight_path_matches(
+    path: &str,
+    indices: &[usize],
+    selected: bool,
+    palette: &crate::render::ThemePalette,
+) -> String {
     let mut out = String::new();
     let default_color = if selected {
-        "\x1b[1m\x1b[38;5;231m"
+        format!("\x1b[1m{}", palette.modal_title.fg_code())
     } else {
-        "\x1b[38;5;250m"
+        palette.modal_text.fg_code()
     };
-    let match_color = "\x1b[1m\x1b[38;5;51m";
+    let match_color = format!("\x1b[1m{}", palette.accent.fg_code());
 
     let mut cur_matched = None;
     for (i, ch) in path.char_indices() {
         let is_m = indices.contains(&i);
         if Some(is_m) != cur_matched {
             if is_m {
-                out.push_str(match_color);
+                out.push_str(&match_color);
             } else {
-                out.push_str(default_color);
+                out.push_str(&default_color);
             }
             cur_matched = Some(is_m);
         }
         out.push(ch);
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/modals/tests.rs</b> <code>(23kB ➞ 24kB: -17 +46)</code></summary>

```diff
@@ -8,9 +8,9 @@
     let mut terminal = Terminal::new(backend).unwrap();
 
     terminal
         .draw(|f| {
-            render_help_modal_widget(f, f.area());
+            render_help_modal_widget(f, &DiffuseTheme::DEFAULT, f.area());
         })
         .unwrap();
 
     let buffer = terminal.backend().buffer();

@@ -32,9 +32,9 @@
     let mut terminal = Terminal::new(backend).unwrap();
 
     terminal
         .draw(|f| {
-            render_help_modal_widget(f, f.area());
+            render_help_modal_widget(f, &DiffuseTheme::DEFAULT, f.area());
         })
         .unwrap();
 
     let buffer = terminal.backend().buffer();

@@ -93,9 +93,9 @@
     let mut terminal = Terminal::new(backend).unwrap();
 
     terminal
         .draw(|f| {
-            render_finder_modal_widget(f, &output, &finder, f.area());
+            render_finder_modal_widget(f, &output, &finder, &DiffuseTheme::DEFAULT, f.area());
         })
         .unwrap();
 
     let buffer = terminal.backend().buffer();

@@ -206,9 +206,9 @@
     let mut terminal = Terminal::new(backend).unwrap();
 
     terminal
         .draw(|f| {
-            render_finder_modal_widget(f, &output, &finder, f.area());
+            render_finder_modal_widget(f, &output, &finder, &DiffuseTheme::DEFAULT, f.area());
         })
         .unwrap();
 
     let buffer = terminal.backend().buffer();

@@ -251,9 +251,9 @@
     let mut terminal = Terminal::new(backend).unwrap();
 
     terminal
         .draw(|f| {
-            render_finder_modal_widget(f, &output, &finder, f.area());
+            render_finder_modal_widget(f, &output, &finder, &DiffuseTheme::DEFAULT, f.area());
         })
         .unwrap();
 
     let buffer = terminal.backend().buffer();

@@ -281,9 +281,9 @@
 fn test_ansi_finder_modal_visual_layout() {
     let output = sample_finder_output();
     let finder = FileFinderState::new(&output.files, 0, 0);
 
-    let lines = render_finder_modal(&output, &finder, 80, 24);
+    let lines = render_finder_modal(&output, &finder, 80, 24, &DiffuseTheme::DEFAULT);
     assert_eq!(lines.len(), 24);
 
     let joined = lines.join("\n");
     assert!(joined.contains("FIND FILE (1/2)"));

@@ -298,9 +298,9 @@
 fn test_help_modal_narrow_screen_no_wrapping() {
     use crate::view::header::visible_width;
 
     // Narrow phone width (44 columns, 24 rows)
-    let lines = render_help_modal(44, 24);
+    let lines = render_help_modal(44, 24, &DiffuseTheme::DEFAULT);
     assert!(lines.len() >= 24);
     for (i, line) in lines.iter().enumerate() {
         let vw = visible_width(line);
         assert!(

@@ -313,9 +313,9 @@
     let backend = TestBackend::new(44, 32);
     let mut terminal = Terminal::new(backend).unwrap();
     terminal
         .draw(|f| {
-            render_help_modal_widget(f, f.area());
+            render_help_modal_widget(f, &DiffuseTheme::DEFAULT, f.area());
         })
         .unwrap();
 
     let buffer = terminal.backend().buffer();

@@ -384,9 +384,9 @@
     };
     let finder = FileFinderState::new(&output.files, 0, 0);
 
     // Narrow phone width (44 columns, 24 rows)
-    let lines = render_finder_modal(&output, &finder, 44, 24);
+    let lines = render_finder_modal(&output, &finder, 44, 24, &DiffuseTheme::DEFAULT);
     for (i, line) in lines.iter().enumerate() {
         let vw = visible_width(line);
         assert!(
             vw <= 44,

@@ -398,9 +398,9 @@
     let backend = TestBackend::new(44, 24);
     let mut terminal = Terminal::new(backend).unwrap();
     terminal
         .draw(|f| {
-            render_finder_modal_widget(f, &output, &finder, f.area());
+            render_finder_modal_widget(f, &output, &finder, &DiffuseTheme::DEFAULT, f.area());
         })
         .unwrap();
 
     let buffer = terminal.backend().buffer();

@@ -475,9 +475,9 @@
         for sel in 0..file_specs.len() {
             let mut finder = FileFinderState::new(&output.files, 0, 0);
             finder.selected_idx = sel;
 
-            let lines = render_finder_modal(&output, &finder, w, 24);
+            let lines = render_finder_modal(&output, &finder, w, 24, &DiffuseTheme::DEFAULT);
             assert_eq!(
                 lines.len(),
                 24,
                 "must produce exactly 24 lines for w={w}, sel={sel}"

@@ -576,9 +576,9 @@
     let backend = TestBackend::new(100, 60);
     let mut terminal = Terminal::new(backend).unwrap();
     terminal
         .draw(|f| {
-            render_finder_modal_widget(f, &output, &finder, f.area());
+            render_finder_modal_widget(f, &output, &finder, &DiffuseTheme::DEFAULT, f.area());
         })
         .unwrap();
     let buffer = terminal.backend().buffer();
     let mut text = String::new();

@@ -596,9 +596,9 @@
     let backend_constrained = TestBackend::new(80, 14);
     let mut term_constrained = Terminal::new(backend_constrained).unwrap();
     term_constrained
         .draw(|f| {
-            render_finder_modal_widget(f, &output, &finder, f.area());
+            render_finder_modal_widget(f, &output, &finder, &DiffuseTheme::DEFAULT, f.area());
         })
         .unwrap();
     let buf_constrained = term_constrained.backend().buffer();
     let mut text_constrained = String::new();

@@ -624,8 +624,9 @@
                 f,
                 "src/lib.rs:12-18",
                 "Fix potential off-by-one error\nEnsure bounds are checked",
                 None,
+                &DiffuseTheme::DEFAULT,
                 f.area(),
             );
         })
         .unwrap();

@@ -663,9 +664,16 @@
     let mut terminal = Terminal::new(backend).unwrap();
 
     terminal
         .draw(|f| {
-            render_note_modal_widget(f, "Cargo.toml:5", "", None, f.area());
+            render_note_modal_widget(
+                f,
+                "Cargo.toml:5",
+                "",
+                None,
+                &DiffuseTheme::DEFAULT,
+                f.area(),
+            );
         })
         .unwrap();
 
     let buffer = terminal.backend().buffer();

@@ -690,9 +698,16 @@
     let mut terminal = Terminal::new(backend).unwrap();
 
     terminal
         .draw(|f| {
-            render_note_modal_widget(f, "main.rs:1", "short note", None, f.area());
+            render_note_modal_widget(
+                f,
+                "main.rs:1",
+                "short note",
+                None,
+                &DiffuseTheme::DEFAULT,
+                f.area(),
+            );
         })
         .unwrap();
 
     let buffer = terminal.backend().buffer();

@@ -715,9 +730,16 @@
 
     let long_line = "This is a very long note text that exceeds the width of the modal and should wrap across multiple visual rows cleanly.";
     terminal
         .draw(|f| {
-            render_note_modal_widget(f, "long.rs:10", long_line, None, f.area());
+            render_note_modal_widget(
+                f,
+                "long.rs:10",
+                long_line,
+                None,
+                &DiffuseTheme::DEFAULT,
+                f.area(),
+            );
         })
         .unwrap();
 
     let buffer = terminal.backend().buffer();

@@ -741,9 +763,16 @@
     let mut terminal = Terminal::new(backend).unwrap();
 
     terminal
         .draw(|f| {
-            render_note_modal_widget(f, "Cargo.lock:81", "hello", None, f.area());
+            render_note_modal_widget(
+                f,
+                "Cargo.lock:81",
+                "hello",
+                None,
+                &DiffuseTheme::DEFAULT,
+                f.area(),
+            );
         })
         .unwrap();
 
     let buffer = terminal.backend().buffer();
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/status_layout.rs</b> <code>(9kB ➞ 10kB: -20 +26)</code></summary>

```diff
@@ -2,9 +2,9 @@
 //! cascade (full badges → abbreviated badges → path truncation) consumed by
 //! both renderers — the ANSI string path and the ratatui span path — so
 //! their decisions can never drift apart.
 
-use crate::core::counts::FileCounts;
+use crate::{core::counts::FileCounts, render::Color};
 
 use super::header::{
     StatusBarContext, count_color, file_status_tag, stripped_file_path, truncate_status_path,
 };

@@ -13,9 +13,9 @@
 /// One logical status-bar segment. Text is plain (no ANSI); `color` and
 /// `bold` carry the styling both renderers apply.
 pub struct StatusSegment {
     pub text: String,
-    pub color: u8,
+    pub color: Color,
     pub bold: bool,
 }
 
 impl StatusSegment {

@@ -50,9 +50,13 @@
     };
     Badges { files, hunk }
 }
 
-fn counts_segments(counts: &FileCounts, first_space: bool) -> Vec<StatusSegment> {
+fn counts_segments(
+    counts: &FileCounts,
+    first_space: bool,
+    palette: &crate::render::ThemePalette,
+) -> Vec<StatusSegment> {
     counts
         .segments()
         .iter()
         .enumerate()

@@ -65,9 +69,9 @@
                 " "
             };
             StatusSegment {
                 text: format!("{sep}{}{}", seg.marker, seg.value),
-                color: count_color(seg.kind),
+                color: count_color(seg.kind, palette),
                 bold: true,
             }
         })
         .collect()

@@ -78,12 +82,13 @@
     ctx: &StatusBarContext<'_>,
     badges: &Badges,
     path: Option<&str>,
 ) -> Vec<StatusSegment> {
+    let p = &ctx.theme.palette;
     let mut segs = Vec::new();
     segs.push(StatusSegment {
         text: format!(" {}", badges.files),
-        color: 220,
+        color: p.status_bar_accent,
         bold: true,
     });
     if ctx.is_streaming {
         let dot = if ctx.streaming_dot.is_empty() {

@@ -92,89 +97,89 @@
             ctx.streaming_dot
         };
         segs.push(StatusSegment {
             text: " \u{00b7} ".to_string(),
-            color: 240,
+            color: p.status_bar_dim,
             bold: false,
         });
         segs.push(StatusSegment {
             text: format!("{dot} streaming..."),
-            color: 117,
+            color: p.accent,
             bold: true,
         });
     }
     if let Some(f) = ctx.file
         && !f.counts.is_empty()
     {
-        segs.extend(counts_segments(&f.counts, true));
+        segs.extend(counts_segments(&f.counts, true, p));
     }
     segs.push(StatusSegment {
         text: " \u{00b7} ".to_string(),
-        color: 240,
+        color: p.status_bar_dim,
         bold: false,
     });
     segs.push(StatusSegment {
         text: badges.hunk.clone(),
-        color: 213,
+        color: p.hunk_divider_fg,
         bold: true,
     });
     if let Some(c) = ctx.hunk_counts
         && !c.is_empty()
     {
-        segs.extend(counts_segments(&c, true));
+        segs.extend(counts_segments(&c, true, p));
     }
     if ctx.raw_diff {
         segs.push(StatusSegment {
             text: " \u{00b7} ".to_string(),
-            color: 240,
+            color: p.status_bar_dim,
             bold: false,
         });
         segs.push(StatusSegment {
             text: "raw diff".to_string(),
-            color: 220,
+            color: p.status_bar_accent,
             bold: true,
         });
     }
     if ctx.col_offset > 0 {
         segs.push(StatusSegment {
             text: " \u{00b7} ".to_string(),
-            color: 240,
+            color: p.status_bar_dim,
             bold: false,
         });
         segs.push(StatusSegment {
             text: format!("col {}+", ctx.col_offset),
-            color: 244,
+            color: p.status_bar_dim,
             bold: false,
         });
     }
     if !ctx.num_buffer.is_empty() {
         segs.push(StatusSegment {
             text: " \u{00b7} ".to_string(),
-            color: 240,
+            color: p.status_bar_dim,
             bold: false,
         });
         segs.push(StatusSegment {
             text: format!("go {}", ctx.num_buffer),
-            color: 221,
+            color: p.warning,
             bold: true,
         });
     }
     if let (Some(f), Some(path)) = (ctx.file, path) {
         segs.push(StatusSegment {
             text: " \u{00b7} ".to_string(),
-            color: 240,
+            color: p.status_bar_dim,
             bold: false,
         });
         segs.push(StatusSegment {
             text: path.to_string(),
-            color: 231,
+            color: p.status_bar_fg,
             bold: true,
         });
         let status = file_status_tag(f);
         if !status.is_empty() {
             segs.push(StatusSegment {
                 text: status,
-                color: 244,
+                color: p.status_bar_dim,
                 bold: false,
             });
         }
     }

@@ -281,8 +286,9 @@
                 is_streaming: false,
                 streaming_dot: "●",
                 file: None,
                 hunk_counts: None,
+                theme: &crate::render::DiffuseTheme::DEFAULT,
             },
             file,
         )
     }
```

</details>

<details open>
<summary><b>crates/diffuse-tui/tests/app_integration.rs</b> <code>(24kB ➞ 25kB: -22 +112)</code></summary>

```diff
@@ -151,9 +151,14 @@
 
 // 1. Rendering — header, status, viewport, scrollbar agnostic to syntax
 #[test]
 fn test_render_frame_header_and_viewport() {
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        diffuse_tui::render::DiffuseTheme::DEFAULT,
+    );
     let frame = state.render_frame(120, 30);
     assert!(
         frame.contains("filesystem.rs"),
         "header must show file path"

@@ -168,9 +173,14 @@
 
 // 2. File collapse — toggle via API and via header triangle click
 #[test]
 fn test_file_collapse_toggle_and_click() {
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        diffuse_tui::render::DiffuseTheme::DEFAULT,
+    );
     state.render_frame(120, 30);
     assert!(!state.collapsed_files.contains(&0));
     let full_len = state.flat.len();
 

@@ -196,9 +206,14 @@
 
 // 3. Navigation — move, page, jump between hunks and files
 #[test]
 fn test_navigation_moves_and_hunk_jumps() {
-    let mut state = AppState::new(multi_file_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        multi_file_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        diffuse_tui::render::DiffuseTheme::DEFAULT,
+    );
     state.render_frame(80, 20);
     let start = state.row_idx;
     state.move_down();
     assert_ne!(state.row_idx, start);

@@ -228,9 +243,14 @@
 
 // 4. Selection — anchor, band, confirm, clear (black-box via render)
 #[test]
 fn test_selection_anchor_band_and_confirm() {
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        diffuse_tui::render::DiffuseTheme::DEFAULT,
+    );
     // walk to first coordinate row then anchor
     for _ in 0..3 {
         state.move_down();
     }

@@ -266,9 +286,14 @@
 #[test]
 fn test_notes_commit_and_delete_via_public_api() {
     let notes_file = tempfile::NamedTempFile::new().unwrap();
     let path = notes_file.path().to_path_buf();
-    let mut state = AppState::new(sample_output(), "test_repo".into(), path.clone());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        path.clone(),
+        diffuse_tui::render::DiffuseTheme::DEFAULT,
+    );
 
     let file = state.current_file().unwrap().path.clone();
     state.note_draft = Some("review this".into());
     state.commit_note_draft();

@@ -286,10 +311,15 @@
 #[test]
 fn test_notes_key_scopes_state_to_head() {
     let notes_file = tempfile::NamedTempFile::new().unwrap();
     let path = notes_file.path().to_path_buf();
-    let mut state = AppState::new(sample_output(), "test_repo".into(), path.clone())
-        .with_notes_key("test_repo@abc123".into());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        path.clone(),
+        diffuse_tui::render::DiffuseTheme::DEFAULT,
+    )
+    .with_notes_key("test_repo@abc123".into());
 
     let file = state.current_file().unwrap().path.clone();
     state.note_draft = Some("head-scoped note".into());
     state.commit_note_draft();

@@ -310,9 +340,14 @@
 
 // 6. Finder — open, query, confirm, cancel
 #[test]
 fn test_finder_open_query_and_confirm() {
-    let mut state = AppState::new(multi_file_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        multi_file_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        diffuse_tui::render::DiffuseTheme::DEFAULT,
+    );
     assert!(state.file_finder.is_none());
     state.open_file_finder();
     assert!(state.file_finder.is_some());
 

@@ -330,9 +365,14 @@
 
 // 7. Raw diff — toggle via execute, cursor anchoring
 #[test]
 fn test_raw_diff_toggle_and_cursor_preserved() {
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        diffuse_tui::render::DiffuseTheme::DEFAULT,
+    );
     for _ in 0..4 {
         state.move_down();
     }
     let coord_before = state.flat_row_coord(&state.flat[state.row_idx]);

@@ -350,10 +390,15 @@
 
 // 8. Context expansion via public API — below/above, gap shrinks
 #[test]
 fn test_context_expand_below_and_above_shrinks_gap() {
-    let mut state = AppState::new(two_hunk_gap_output(), "test_repo".into(), temp_notes_path())
-        .with_expand_lines(6);
+    let mut state = AppState::new(
+        two_hunk_gap_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        diffuse_tui::render::DiffuseTheme::DEFAULT,
+    )
+    .with_expand_lines(6);
     let fi = 0;
     assert_eq!(state.output.files[fi].hunks.len(), 2);
     let gap_before = state.hunk_leading_gap(fi, 1);
     assert!(gap_before > 0);

@@ -369,10 +414,15 @@
 
 // 9. Hunk divider click — expand via hit-testing, divider stays pinned
 #[test]
 fn test_hunk_divider_click_expands_and_stays_pinned() {
-    let mut state = AppState::new(two_hunk_gap_output(), "test_repo".into(), temp_notes_path())
-        .with_expand_lines(6);
+    let mut state = AppState::new(
+        two_hunk_gap_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        diffuse_tui::render::DiffuseTheme::DEFAULT,
+    )
+    .with_expand_lines(6);
     state.render_frame(140, 80);
     let fi = 0;
     let gap_before = state.hunk_leading_gap(fi, 1);
     assert!(gap_before > 0);

@@ -425,10 +475,15 @@
 
 // 10. Expand all merges and reset restores
 #[test]
 fn test_expand_all_merges_and_reset_restores() {
-    let mut state = AppState::new(two_hunk_gap_output(), "test_repo".into(), temp_notes_path())
-        .with_expand_lines(12);
+    let mut state = AppState::new(
+        two_hunk_gap_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        diffuse_tui::render::DiffuseTheme::DEFAULT,
+    )
+    .with_expand_lines(12);
     let fi = 0;
     assert_eq!(state.output.files[fi].hunks.len(), 2);
     state.expand_all_hidden();
     assert_eq!(

@@ -455,9 +510,14 @@
 
 // 11. Streaming append — live file ingestion
 #[test]
 fn test_streaming_append_new_file() {
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        diffuse_tui::render::DiffuseTheme::DEFAULT,
+    );
     let before_files = state.output.files.len();
     let diff = r#"diff --git a/new_stream.rs b/new_stream.rs
 new file mode 100644
 --- /dev/null

@@ -486,9 +546,14 @@
 
 // 12. Help modal — toggles and overlays
 #[test]
 fn test_help_modal_toggle_and_frame_contains_bindings() {
-    let mut state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        diffuse_tui::render::DiffuseTheme::DEFAULT,
+    );
     let plain = state.render_frame(100, 30);
     assert!(!plain.contains("KEY BINDINGS"));
     state.execute(TuiCommand::ToggleHelp);
     let with_help = state.render_frame(100, 30);

@@ -502,9 +567,14 @@
 #[test]
 fn test_initial_screen_rendered_visual_frame() {
     use ratatui::{Terminal, backend::TestBackend};
 
-    let mut state = AppState::new(sample_output(), "diffuse".into(), temp_notes_path());
+    let mut state = AppState::new(
+        sample_output(),
+        "diffuse".into(),
+        temp_notes_path(),
+        diffuse_tui::render::DiffuseTheme::DEFAULT,
+    );
     let width = 80;
     let height = 18;
     let backend = TestBackend::new(width as u16, height as u16);
     let mut terminal = Terminal::new(backend).unwrap();

@@ -589,9 +659,14 @@
 +#[test]
 +fn test_new() {}
 "#;
     let out = run_pipeline_full(diff, None, None, PipelineOptions::default());
-    let mut state = AppState::new(out, "diffuse".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "diffuse".into(),
+        temp_notes_path(),
+        diffuse_tui::render::DiffuseTheme::DEFAULT,
+    );
 
     let width = 100;
     let height = 20;
     let backend = TestBackend::new(width as u16, height as u16);

@@ -642,9 +717,14 @@
 fn test_long_note_with_emoji_stays_within_viewport_width() {
     use diffuse_tui::view::visible_width;
     let notes_file = tempfile::NamedTempFile::new().unwrap();
     let path = notes_file.path().to_path_buf();
-    let mut state = AppState::new(sample_output(), "test_repo".into(), path);
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        path,
+        diffuse_tui::render::DiffuseTheme::DEFAULT,
+    );
     state.note_draft = Some(
         "renders the identical golden (the extension's golden walk's rust leg \u{2014} \u{2705} passed); A/B on the real repo with a fairly long trailing tail to push past the edge".into(),
     );
     state.commit_note_draft();

@@ -668,9 +748,14 @@
     let diff = format!(
         "diff --git a/big.rs b/big.rs\n--- a/big.rs\n+++ b/big.rs\n@@ -0,0 +1,400 @@\n{body}"
     );
     let out = run_pipeline_full(&diff, None, None, PipelineOptions::default());
-    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        diffuse_tui::render::DiffuseTheme::DEFAULT,
+    );
 
     // Scroll deep and render: the window must show deep content, every
     // line within the frame width. The cursor travels with the scroll, as
     // in real scrolling, so scroll-follow keeps the window in place.

@@ -713,9 +798,14 @@
     let diff = format!(
         "diff --git a/big.rs b/big.rs\n--- a/big.rs\n+++ b/big.rs\n@@ -0,0 +1,7001 @@\n{body}"
     );
     let out = run_pipeline_full(&diff, None, None, PipelineOptions::default());
-    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    let mut state = AppState::new(
+        out,
+        "test_repo".into(),
+        temp_notes_path(),
+        diffuse_tui::render::DiffuseTheme::DEFAULT,
+    );
 
     for scroll in [0, 1000, 3000, 6000] {
         state.scroll = scroll;
         let start = std::time::Instant::now();
```

</details>

<details open>
<summary><b>crates/diffuse/src/main.rs</b> <code>(31kB: -5 +7)</code></summary>

```diff
@@ -101,11 +101,13 @@
     color: String,
     /// Disable ANSI colorization (equivalent to --color=never).
     #[arg(long, global = true)]
     no_color: bool,
-    /// Color theme (`default`, `dark`, `black`). Overrides `DIFFUSE_THEME`.
+    /// Color theme ('auto', 'default'/'dark', 'light'). Defaults to 'auto',
+    /// selecting based on terminal background mode. Overrides `DIFFUSE_THEME`.
     #[arg(long, value_name = "NAME", global = true)]
     theme: Option<String>,
+
     /// Run in non-interactive pager mode (print colored diff to terminal).
     #[arg(short = 'p', long, global = true)]
     pager: bool,
     /// Disable interactive TUI mode (alias for --pager).

@@ -590,9 +592,9 @@
             }
             let mut stdout = io::stdout().lock();
             if is_raw {
                 for file in consumer {
-                    let mut rendered = render_raw_file_diff(&file, None);
+                    let mut rendered = render_raw_file_diff(&file, None, &theme);
                     if !colorize {
                         rendered = diffuse::render::ansi::strip_ansi(&rendered).to_string();
                     }
                     if let Err(e) = stdout.write_all(rendered.as_bytes()) {

@@ -669,9 +671,9 @@
         }
         if is_raw {
             let mut stdout = io::stdout().lock();
             for file in consumer {
-                let rendered = render_raw_file_diff(&file, None);
+                let rendered = render_raw_file_diff(&file, None, &theme);
                 if let Err(e) = stdout.write_all(rendered.as_bytes()) {
                     if e.kind() == io::ErrorKind::BrokenPipe {
                         return Ok(());
                     }

@@ -777,9 +779,9 @@
                 let _ = stdout.flush();
             } else if is_raw {
                 let mut stdout = io::stdout().lock();
                 for out in &outputs {
-                    let mut rendered = render_raw_pipeline_output(out);
+                    let mut rendered = render_raw_pipeline_output(out, &theme);
                     if !colorize {
                         rendered = diffuse::render::ansi::strip_ansi(&rendered).to_string();
                     }
                     if let Err(e) = stdout.write_all(rendered.as_bytes()) {

@@ -822,9 +824,9 @@
                 }
                 let _ = stdout.flush();
             } else if is_raw {
                 let output = process_input(*input, &args);
-                let mut rendered = render_raw_pipeline_output(&output);
+                let mut rendered = render_raw_pipeline_output(&output, &theme);
                 if !colorize {
                     rendered = diffuse::render::ansi::strip_ansi(&rendered).to_string();
                 }
                 let mut stdout = io::stdout().lock();
```

</details>

<details open>
<summary><b>crates/diffuse/src/main_tests.rs</b> <code>(3.8kB ➞ 4kB: -0 +3)</code></summary>

```diff
@@ -126,8 +126,11 @@
 #[test]
 fn test_resolve_theme_prefers_cli_flag() {
     unsafe { env::remove_var("DIFFUSE_THEME") };
     assert_eq!(super::resolve_theme(Some("dark")), DiffuseTheme::DEFAULT);
+    assert_eq!(super::resolve_theme(Some("light")), DiffuseTheme::LIGHT);
+    let auto_theme = super::resolve_theme(Some("auto"));
+    assert!(auto_theme == DiffuseTheme::DEFAULT || auto_theme == DiffuseTheme::LIGHT);
     assert_eq!(super::resolve_theme(None), DiffuseTheme::from_env());
 }
 
 #[test]
```

</details>

<details open>
<summary><b>plan/Light Theme & Automatic Terminal Mode Detection.md</b> <code>(added, 29kB: -0 +442)</code></summary>

```diff
@@ -0,0 +1,442 @@
+# Light Theme & Automatic Terminal Mode Detection
+
+- [x] **Phase 1: Architectural Refactoring & Semantic Palette Centralization**
+  - [x] Expand `ThemePalette` in `crates/diffuse-render/src/theme/palette.rs` with explicit UI semantic roles (UI text, borders, header accents, status bar, and modal chrome)
+  - [x] Add theme-aware mod-count styling in `crates/diffuse-render/src/counts.rs` (`count_color_themed`, `count_cells_themed`) and deprecate hardcoded ANSI 256 colors
+  - [x] Refactor `ThemePalette::syntax_token_color` to remove hardcoded pastel colors for `RowKind::Add` and `RowKind::Del`, delegating to palette-configured token mappings
+  - [x] Deprecate hardcoded ANSI escape sequences in `DiffuseTheme::fallback_named_color` in `crates/diffuse-render/src/theme.rs`
+  - [x] Verify byte-for-byte identity of existing dark theme outputs and golden acceptance tests
+
+- [x] **Phase 2: Light Theme Palette & Calibrated Styling Definition**
+  - [x] Author `ThemePalette::light_palette()` adhering to WCAG AA ($\ge 4.5:1$) contrast ratios for all syntactic and structural tokens
+  - [x] Expose `DiffuseTheme::LIGHT` alongside `DiffuseTheme::DEFAULT` in `crates/diffuse-render/src/theme.rs`
+  - [x] Author unit tests in `crates/diffuse-render/src/theme/tests.rs` validating contrast ratios, field differentiation, and complete semantic coverage
+- [x] **Phase 3: TUI View Layer Theme Plumbing Refactoring**
+  - [x] Refactor `crates/diffuse-tui/src/view/header.rs` (`header_bar_line_themed`, `status_bar_line`, `bottom_ribbon_lines`) to consume palette colors instead of hardcoded ANSI indices
+  - [x] Refactor `crates/diffuse-tui/src/view/status_layout.rs` (`StatusSegment`) to store `ratatui::style::Color` derived from the active theme
+  - [x] Refactor `crates/diffuse-tui/src/view/modals.rs` to replace hardcoded dark colors and `DiffuseTheme::DEFAULT` references with active `AppState.theme`
+  - [x] Refactor `crates/diffuse-tui/src/editor.rs` to pass active theme colors to the markdown editor highlighter
+  - [x] Remove hidden `DiffuseTheme::from_env()` calls within view rendering paths in `crates/diffuse-tui/src/view/diff_grid.rs`
+- [x] **Phase 4: Terminal Color & Mode Detection Subsystem**
+  - [x] Implement `TerminalMode` enum (`Dark`, `Light`) and detection engine in `crates/diffuse-render/src/theme/detect.rs`
+  - [x] Implement environment variable fallback detection (`COLORFGBG`, `TERM_BACKGROUND`, `DIFFUSE_THEME`)
+  - [x] Implement dynamic terminal background color query via OSC 11 with bounded non-blocking timeout ($\le 30\text{ms}$) and RAII terminal mode guard
+  - [x] Calculate perceived relative luminance using sRGB ITU-R BT.709 / WCAG formula ($Y = 0.2126R + 0.7152G + 0.0722B$)
+  - [x] Add unit tests for `COLORFGBG` parsing, OSC 11 response parsing, and luminance calculations in `crates/diffuse-render/src/theme/tests.rs`
+- [x] **Phase 5: CLI Integration & Auto Mode Default**
+  - [x] Update `DiffuseTheme::from_name` to recognize `"light"`, `"white"`, `"dark"`, `"black"`, and `"auto"`
+  - [x] Update `DiffuseTheme::from_env` and `crates/diffuse/src/main.rs::resolve_theme` to support `--theme auto` as the default CLI mode
+  - [x] Update CLI clap documentation and flag descriptions in `crates/diffuse/src/main.rs`
+  - [x] Author CLI integration tests for theme resolution flags in `crates/diffuse/src/main_tests.rs`
+- [x] **Phase 6: Interactive TUI Theme Switching & Keybinding**
+  - [x] Add `TuiCommand::ToggleTheme` command mapped to key `'T'` / `Shift+T` / `Ctrl+t` in `crates/diffuse-tui/src/command.rs` and `event.rs`
+  - [x] Implement theme toggling and visual frame repainting in `crates/diffuse-tui/src/app/dispatch.rs`
+  - [x] Update navigation ribbon and help modal (`?`) to document the theme toggle keybinding
+  - [x] Author TUI unit tests for runtime theme toggling and modal theme propagation in `crates/diffuse-tui/src/app/tests.rs`
+- [x] **Phase 7: Golden Verification & Documentation**
+  - [x] Ensure existing golden acceptance baselines (`tests/golden/`) remain 100% byte-identical under the default dark theme
+  - [x] Author targeted light-mode rendering tests in `crates/diffuse-render/` and `crates/diffuse-tui/`
+  - [x] Update documentation in `README.md` and user guides
+  - [x] Execute `scripts/check.sh` verification gate with zero warnings
+
+
+---
+
+## Executive Summary
+
+*diffuse* provides an interactive TUI reviewer and terminal diff pretty-printer styled through a centralized 256-color and 24-bit RGB palette ([`crates/diffuse-render/src/theme/palette.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-render/src/theme/palette.rs)). The current default theme (`DiffuseTheme::DEFAULT`) is optimized exclusively for dark terminal emulators, utilizing low-luminance backgrounds (`#121212` / ANSI 233) and light foregrounds. When executed in terminal emulators configured with a light background (such as Apple Terminal default, Alacritty light profiles, or iTerm2 light presets), contrast drops significantly, rendering context lines, deletion tints, and line numbers illegible.
+
+A simple addition of a light palette without architectural refactoring would cause substantial system degradation:
+1. **Hardcoded ANSI color indices** are scattered across UI modules (`diffuse-tui/src/view/header.rs`, `diffuse-tui/src/view/modals.rs`, `diffuse-tui/src/editor.rs`, and `diffuse-render/src/counts.rs`), rendering UI text, badges, ribbons, and modals with fixed dark-mode tints regardless of the active theme.
+2. **Hidden theme lookups**: View rendering functions bypass the application state, invoking `DiffuseTheme::from_env()` or hardcoding `DiffuseTheme::DEFAULT` internally, breaking runtime theme switching.
+3. **Hardcoded token tints**: `ThemePalette::syntax_token_color` embeds fixed ANSI 256 colors for modified line additions and deletions, preventing light-palette calibration from reaching diff row tokens.
+
+This engineering plan defines a comprehensive architectural refactoring to eliminate color coupling and centralize all styling under `ThemePalette`, alongside the implementation of `DiffuseTheme::LIGHT`, dynamic terminal background luminance detection (OSC 11 + `COLORFGBG`), and interactive runtime theme toggling.
+
+All existing terminal output baselines ([`tests/golden/`](file:///home/daniel/lab/diffuse/tests/golden/)) remain byte-for-byte unaffected under the default dark configuration.
+
+---
+
+## Table of Contents
+
+1. [Phase 1: Architectural Refactoring & Semantic Palette Centralization](#1-phase-1-architectural-refactoring--semantic-palette-centralization)
+2. [Phase 2: Light Theme Palette & Calibrated Styling Definition](#2-phase-2-light-theme-palette--calibrated-styling-definition)
+3. [Phase 3: TUI View Layer Theme Plumbing Refactoring](#3-phase-3-tui-view-layer-theme-plumbing-refactoring)
+4. [Phase 4: Terminal Color & Mode Detection Subsystem](#4-phase-4-terminal-color--mode-detection-subsystem)
+5. [Phase 5: CLI Integration & Auto Mode Default](#5-phase-5-cli-integration--auto-mode-default)
+6. [Phase 6: Interactive TUI Theme Switching & Keybinding](#6-phase-6-interactive-tui-theme-switching--keybinding)
+7. [Phase 7: Golden Verification & Documentation](#7-phase-7-golden-verification--documentation)
+
+---
+
+## 1. Phase 1: Architectural Refactoring & Semantic Palette Centralization
+
+- **Goal**: Eliminate hardcoded ANSI color constants in `diffuse-render`, decouple syntax token tinting from hardcoded arrays, centralize mod-count styling under `ThemePalette`, and preserve existing dark theme golden outputs.
+- **Affected Files**:
+  - [`crates/diffuse-render/src/theme/palette.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-render/src/theme/palette.rs)
+  - [`crates/diffuse-render/src/theme.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-render/src/theme.rs)
+  - [`crates/diffuse-render/src/counts.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-render/src/counts.rs)
+  - [`crates/diffuse-render/src/diff.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-render/src/diff.rs)
+  - [`crates/diffuse-render/src/theme/tests.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-render/src/theme/tests.rs)
+
+### Problem Analysis & Refactoring Strategy
+
+Currently, multiple rendering paths bypass the palette or hardcode colors:
+1. **Mod Counts**: [`crates/diffuse-render/src/counts.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-render/src/counts.rs) hardcodes fixed ANSI indices:
+   ```rust
+   pub fn count_color(kind: CountKind) -> u8 {
+       match kind {
+           CountKind::Dels => 203,
+           CountKind::Adds => 120,
+           CountKind::Mods => 214,
+           CountKind::Movs => 147,
+           CountKind::Notes => 220,
+       }
+   }
+   ```
+   On a light background, ANSI 120 (light lime green) and ANSI 220 (light gold) have insufficient contrast against white ($\approx 1.3:1$, failing WCAG AA).
+2. **Syntax Token Tinting in Modified Lines**: `ThemePalette::syntax_token_color` hardcodes fixed ANSI colors in the `RowKind::Add` and `RowKind::Del` match arms (e.g. `Color::Fixed(221)`, `Color::Fixed(147)`, `Color::Fixed(215)`), ignoring palette fields.
+3. **Missing UI Semantic Roles**: `ThemePalette` does not define fields for status bar segments, modal dialog backgrounds, modal borders, or navigation ribbons.
+
+### Actions
+1. **Expand `ThemePalette` with Complete UI Semantic Roles**:
+   ```rust
+   pub struct ThemePalette {
+       // ... existing fields ...
+       
+       // UI & Status Bar
+       pub status_bar_bg: Color,
+       pub status_bar_fg: Color,
+       pub status_bar_dim: Color,
+       pub status_bar_accent: Color,
+       pub ribbon_divider: Color,
+       pub ribbon_text: Color,
+       
+       // Modals & Overlays
+       pub modal_bg: Color,
+       pub modal_border: Color,
+       pub modal_title: Color,
+       pub modal_text: Color,
+       pub modal_dim: Color,
+       pub modal_selected_bg: Color,
+       pub modal_selected_fg: Color,
+       
+       // Count Highlights (theme-specific)
+       pub count_dels: Color,
+       pub count_adds: Color,
+       pub count_mods: Color,
+       pub count_movs: Color,
+       pub count_notes: Color,
+       
+       // Row Syntax Overrides
+       pub add_syntax_token: TokenColorOverride,
+       pub del_syntax_token: TokenColorOverride,
+   }
+   ```
+2. **Make Mod Counts Theme-Aware**:
+   - Introduce `count_color_themed(kind: CountKind, palette: &ThemePalette) -> Color`.
+   - Introduce `count_cells_themed(counts: &FileCounts, palette: &ThemePalette) -> SmallVec<[ThemedCountCell; 5]>`.
+   - Retain `count_color(kind) -> u8` and `count_cells(counts)` as compatibility wrappers using `ThemePalette::default_palette()` so non-themed call sites compile without disruption.
+3. **Decouple `syntax_token_color`**:
+   - Refactor `syntax_token_color(&self, color: &str, row_kind: RowKind) -> Option<Color>` to query palette-configured token mappings (`self.add_syntax_token` and `self.del_syntax_token`) rather than hardcoded fixed colors.
+   - For `ThemePalette::default_palette()`, assign the exact ANSI color indices previously hardcoded, ensuring zero regression on golden outputs.
+4. **Deprecate Hardcoded ANSI Escapes in `fallback_named_color`**:
+   - Replace literal ANSI escapes (`\x1b[38;5;120m`, `\x1b[48;2;76;64;20m`) with palette resolution: `self.palette.named_color(name).map(|c| c.fg_code())`.
+
+---
+
+## 2. Phase 2: Light Theme Palette & Calibrated Styling Definition
+
+- **Goal**: Author `ThemePalette::light_palette()` adhering to the exact semantic color schema of `ThemePalette`, and expose `DiffuseTheme::LIGHT`.
+- **Affected Files**:
+  - [`crates/diffuse-render/src/theme/palette.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-render/src/theme/palette.rs)
+  - [`crates/diffuse-render/src/theme.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-render/src/theme.rs)
+  - [`crates/diffuse-render/src/theme/tests.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-render/src/theme/tests.rs)
+
+### Design & Contrast Principles
+
+Light backgrounds require inverted luminance contrast compared to dark palettes:
+- **Base Canvas**: Soft, clean light tone to avoid harsh glare:
+  - `bg_base: Color::Rgb(250, 250, 250)`
+  - `bg_modal: Color::Rgb(242, 242, 244)`
+  - `border: Color::Rgb(185, 190, 198)`
+  - `ctx_fg: Color::Rgb(36, 41, 47)` (dark charcoal for crisp text contrast $\ge 12:1$)
+  - `band_bg: Color::Rgb(243, 245, 248)`
+  - `ctx_cursor_bg: Color::Rgb(232, 235, 240)`
+- **Diff Additions (Green)**:
+  - `add_tint_bg: Color::Rgb(230, 246, 236)` (subtle light mint background)
+  - `add_cursor_bg: Color::Rgb(205, 238, 215)`
+  - `add_fill_bg: Color::Rgb(172, 224, 186)` (prominent subline token fill)
+  - `add_fill_cursor_bg: Color::Rgb(145, 210, 162)`
+  - `add_fg: Color::Rgb(26, 127, 55)` (deep forest green for WCAG AA text contrast $\ge 4.5:1$)
+- **Diff Deletions (Red)**:
+  - `del_tint_bg: Color::Rgb(255, 235, 236)` (subtle light coral background)
+  - `del_cursor_bg: Color::Rgb(255, 212, 215)`
+  - `del_fill_bg: Color::Rgb(255, 178, 184)` (prominent subline token fill)
+  - `del_fill_cursor_bg: Color::Rgb(255, 150, 158)`
+  - `del_fg: Color::Rgb(207, 34, 46)` (deep crimson red for WCAG AA text contrast $\ge 4.5:1$)
+- **Diff Modifications & Relocations**:
+  - `mod_tint_bg: Color::Rgb(245, 245, 247)`
+  - `mod_cursor_bg: Color::Rgb(230, 232, 236)`
+  - `mod_fill_bg: Color::Rgb(172, 224, 186)`
+  - `mod_fill_cursor_bg: Color::Rgb(145, 210, 162)`
+  - `mod_fg: Color::Rgb(36, 41, 47)`
+  - `mov_tint_bg: Color::Rgb(244, 240, 255)` (subtle lavender)
+  - `mov_cursor_bg: Color::Rgb(230, 222, 252)`
+  - `mov_fg: Color::Rgb(90, 45, 160)` (deep purple)
+- **Review Notes**:
+  - `note_tint_bg: Color::Rgb(254, 248, 225)` (warm parchment)
+  - `note: Color::Rgb(150, 95, 0)` (warm amber)
+  - `warning: Color::Rgb(180, 80, 0)`
+- **Counts Highlights (Light Mode)**:
+  - `count_dels: Color::Rgb(207, 34, 46)` (crisp crimson)
+  - `count_adds: Color::Rgb(26, 127, 55)` (crisp forest green)
+  - `count_mods: Color::Rgb(170, 90, 0)` (sienna amber)
+  - `count_movs: Color::Rgb(110, 40, 130)` (plum violet)
+  - `count_notes: Color::Rgb(150, 95, 0)` (warm amber)
+- **Banners & UI Headers**:
+  - `file_header_bg_selected: Color::Rgb(215, 228, 250)`
+  - `file_header_bg_current: Color::Rgb(228, 236, 248)`
+  - `file_header_bg_rest: Color::Rgb(240, 243, 248)`
+  - `file_header_fg_selected: Color::Rgb(15, 60, 140)`
+  - `file_header_fg_current: Color::Rgb(25, 75, 160)`
+  - `file_header_fg_rest: Color::Rgb(60, 80, 110)`
+  - `file_header_path_selected: Color::Rgb(5, 25, 65)`
+  - `file_header_path_current: Color::Rgb(15, 35, 75)`
+  - `file_header_path_rest: Color::Rgb(35, 50, 80)`
+  - `hunk_divider_bg_selected: Color::Rgb(225, 225, 238)`
+  - `hunk_divider_bg_current: Color::Rgb(238, 238, 246)`
+  - `hunk_divider_bg_rest: Color::Primary`
+  - `hunk_divider_fg: Color::Rgb(110, 40, 130)`
+  - `hunk_divider_fg_selected: Color::Rgb(140, 45, 165)`
+  - `header_bar_bg: Color::Rgb(235, 238, 242)`
+  - `header_bar_fg: Color::Rgb(36, 41, 47)`
+  - `scrollbar_thumb: Color::Rgb(180, 185, 195)`
+  - `scrollbar_track: Color::Rgb(240, 242, 245)`
+- **Syntax Highlighting (Light Background Calibrated)**:
+  - `syntax_keyword: Color::Rgb(170, 20, 120)` (rich magenta)
+  - `syntax_type: Color::Rgb(15, 110, 130)` (deep teal)
+  - `syntax_function: Color::Rgb(10, 85, 185)` (cobalt blue)
+  - `syntax_number: Color::Rgb(165, 75, 0)` (sienna orange)
+  - `syntax_string: Color::Rgb(20, 115, 40)` (dark emerald)
+  - `add_syntax_string: Color::Rgb(20, 115, 40)`
+  - `del_syntax_string: Color::Rgb(180, 30, 40)`
+  - `syntax_comment: Color::Rgb(105, 115, 130)` (muted slate)
+  - `syntax_operator: Color::Rgb(65, 75, 90)` (graphite)
+- **Markdown Tokens**:
+  - `md_bold: Color::Rgb(180, 75, 0)`
+  - `md_italic: Color::Rgb(125, 60, 150)`
+  - `md_strike: Color::Rgb(130, 135, 145)`
+  - `md_link: Color::Rgb(10, 85, 185)`
+  - `md_url: Color::Rgb(100, 105, 115)`
+  - `md_delim: Color::Rgb(15, 110, 130)`
+  - `md_rule: Color::Rgb(185, 190, 200)`
+
+### Actions
+1. Implement `ThemePalette::light_palette() -> Self` in [`crates/diffuse-render/src/theme/palette.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-render/src/theme/palette.rs).
+2. Define `DiffuseTheme::LIGHT` in [`crates/diffuse-render/src/theme.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-render/src/theme.rs).
+3. Author unit tests asserting that all palette fields differ between dark and light themes, and that relative contrast thresholds ($\ge 4.5:1$) are preserved for text tokens.
+
+---
+
+## 3. Phase 3: TUI View Layer Theme Plumbing Refactoring
+
+- **Goal**: Refactor `diffuse-tui` to eliminate hardcoded ANSI colors, thread the active `DiffuseTheme` through all rendering entry points, and eliminate rogue calls to `DiffuseTheme::DEFAULT` or `DiffuseTheme::from_env()`.
+- **Affected Files**:
+  - [`crates/diffuse-tui/src/view/header.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-tui/src/view/header.rs)
+  - [`crates/diffuse-tui/src/view/status_layout.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-tui/src/view/status_layout.rs)
+  - [`crates/diffuse-tui/src/view/modals.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-tui/src/view/modals.rs)
+  - [`crates/diffuse-tui/src/editor.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-tui/src/editor.rs)
+  - [`crates/diffuse-tui/src/view/diff_grid.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-tui/src/view/diff_grid.rs)
+  - [`crates/diffuse-tui/src/app/render.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-tui/src/app/render.rs)
+
+### Problem Analysis & Refactoring Strategy
+
+1. **Header Bar Color Hardcoding**:
+   In [`crates/diffuse-tui/src/view/header.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-tui/src/view/header.rs):
+   `header_bar_line_themed` accepts `theme: &DiffuseTheme`, but currently ignores it and hardcodes:
+   - Repo: `Color::Indexed(117)`
+   - Glyphs: `Color::Indexed(244)`
+   - Branch: `Color::Indexed(252)`
+   - Staged tag: `Color::Indexed(120)`
+   - Prefix: `Color::Indexed(152)`
+   - Bottom ribbon: `Color::Indexed(244)`
+   These must be refactored to use `theme.palette.accent`, `theme.palette.muted`, `theme.palette.header_bar_fg`, etc., converted via `to_color(...)`.
+2. **Status Layout Segments**:
+   In [`crates/diffuse-tui/src/view/status_layout.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-tui/src/view/status_layout.rs):
+   `StatusSegment` stores `pub color: u8` and hardcodes indices `220` (gold) and `240` (gray).
+   Refactor `StatusSegment` to store `ratatui::style::Color` (or `yansi::Color`), resolving colors via the active theme:
+   ```rust
+   pub struct StatusSegment {
+       pub text: String,
+       pub color: ratatui::style::Color,
+       pub bold: bool,
+   }
+   ```
+   Update `status_layout(ctx: &StatusBarContext<'_>, theme: &DiffuseTheme)` to pass `theme`.
+3. **Modal Views**:
+   In [`crates/diffuse-tui/src/view/modals.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-tui/src/view/modals.rs):
+   Lines 373 and 573 hardcode `&DiffuseTheme::DEFAULT` when rendering line-number selection and note range previews. Furthermore, modal borders (`Color::Indexed(240)`), titles (`Color::Indexed(231)`), and backgrounds (`Color::Indexed(236)` / `239`) are hardcoded.
+   Refactor all modal renderers to accept `theme: &DiffuseTheme` and apply `theme.palette.modal_bg`, `theme.palette.modal_border`, `theme.palette.modal_title`, and `theme.palette.modal_text`.
+4. **Editor Highlighting**:
+   In [`crates/diffuse-tui/src/editor.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-tui/src/editor.rs):
+   Lines 824 and 890 hardcode `Color::Indexed(231)` (bright white) for cursor / text.
+   Refactor `markdown_highlighter(theme: DiffuseTheme)` to style text and cursor using `theme.palette.ctx_fg` and `theme.palette.bg_base`.
+5. **Eliminate Hidden Theme Lookups**:
+   Search and remove all occurrences of `DiffuseTheme::from_env()` in `crates/diffuse-tui/src/view/`. All views must receive the theme from `AppState.theme` (or caller argument).
+
+---
+
+## 4. Phase 4: Terminal Color & Mode Detection Subsystem
+
+- **Goal**: Implement dynamic, non-intrusive terminal background detection in `diffuse-render`.
+- **Affected Files**:
+  - `crates/diffuse-render/src/theme/detect.rs` (new module)
+  - `crates/diffuse-render/src/theme.rs`
+  - `crates/diffuse-render/Cargo.toml`
+  - `crates/diffuse-render/src/theme/tests.rs`
+
+### Detection Architecture & Cascade
+
+Detection proceeds through four prioritized evaluation tiers:
+
+```mermaid
+flowchart TD
+    Start["Determine Theme Mode"] --> Tier1{"CLI --theme flag or DIFFUSE_THEME set?"}
+    Tier1 -- Yes --> UseExplicit["Use Explicitly Configured Theme"]
+    Tier1 -- "No / 'auto'" --> Tier2{"Is stdout & stdin a TTY?"}
+    Tier2 -- No --> FallbackDark["Default to Dark Theme (Pipe / File)"]
+    Tier2 -- Yes --> Tier3{"COLORFGBG or TERM_BACKGROUND set?"}
+    Tier3 -- Yes --> ParseEnv["Parse Environment Variable (Light vs Dark)"]
+    Tier3 -- No --> Tier4["Query Terminal via OSC 11 (Timeout: 30ms)"]
+    Tier4 -- "Light (Luminance > 0.5)" --> UseLight["Select Light Theme"]
+    Tier4 -- "Dark (Luminance <= 0.5)" --> UseDark["Select Dark Theme"]
+    Tier4 -- "Timeout / Unsupported" --> FallbackDark
+```
+
+#### Tier 1: Explicit Override
+- If `--theme <name>` CLI parameter or `DIFFUSE_THEME` environment variable is set to `"light"` / `"white"`, return `DiffuseTheme::LIGHT`.
+- If set to `"dark"`, `"black"`, or `"default"`, return `DiffuseTheme::DEFAULT`.
+- If set to `"auto"` (or unset), continue to automated detection.
+
+#### Tier 2: Non-TTY Guard
+- If stdout or stdin is not a TTY (for example, piped to a file or another process), bypass terminal control sequences immediately and default to `DiffuseTheme::DEFAULT`.
+
+#### Tier 3: Environment Indicators (`COLORFGBG`, `TERM_BACKGROUND`)
+- `TERM_BACKGROUND`: `"light"` $\to$ Light; `"dark"` $\to$ Dark.
+- `COLORFGBG`: Standard format is `"foreground;background"` (or `"fg;extra;bg"`).
+  - Extract the final integer: `let bg = parts.last()?.parse::<u8>().ok()?`.
+  - Standard ANSI conventions:
+    - `0..=6 | 8` $\to$ Dark backgrounds (Black, Red, Green, Yellow, Blue, Magenta, Cyan, Gray).
+    - `7 | 11..=15` $\to$ Light backgrounds (Light Gray, Light Yellow, Light Cyan, White).
+
+#### Tier 4: Dynamic OSC 11 Background Query
+- Send OSC 11 query sequence to the controlling terminal: `\x1b]11;?\x1b\\` (compatible with xterm, tmux, Alacritty, iTerm2, Kitty, Ghostty, Foot, Windows Terminal).
+- Put the terminal into raw mode using an RAII drop guard that guarantees the original terminal mode is restored even on panic or error.
+- Read response with a bounded timeout (max 30ms) to ensure zero perceptible lag:
+  - Expected response format: `\x1b]11;rgb:rrrr/gggg/bbbb\x1b\\` (where color components are 1 to 4 hexadecimal digits).
+- Convert 16-bit RGB values to normalized $[0.0, 1.0]$ floating-point values:
+  $$R = \frac{r}{65535}, \quad G = \frac{g}{65535}, \quad B = \frac{b}{65535}$$
+- Calculate perceived luminance via the ITU-R BT.709 / WCAG relative luminance formula:
+  $$Y = 0.2126 R + 0.7152 G + 0.0722 B$$
+- Classification invariant:
+  - If $Y > 0.5$: Terminal background is **Light** $\implies$ return `DiffuseTheme::LIGHT`.
+  - If $Y \le 0.5$: Terminal background is **Dark** $\implies$ return `DiffuseTheme::DEFAULT`.
+- If the terminal does not respond within 30ms or emits an invalid response, fail cleanly and default to `DiffuseTheme::DEFAULT`.
+
+### Actions
+1. Create `crates/diffuse-render/src/theme/detect.rs` containing:
+   - `enum TerminalMode { Dark, Light }`
+   - `fn detect_terminal_mode() -> Option<TerminalMode>`
+   - `fn parse_colorfgbg(val: &str) -> Option<TerminalMode>`
+   - `fn parse_osc11_response(resp: &str) -> Option<(u16, u16, u16)>`
+   - `fn relative_luminance(r: u16, g: u16, b: u16) -> f64`
+2. Integrate `TerminalMode::detect()` into `DiffuseTheme::from_env()`.
+3. Add unit tests verifying `COLORFGBG` parsing across edge cases and OSC 11 hexadecimal parsing (1-digit, 2-digit, 4-digit hex strings).
+
+---
+
+## 5. Phase 5: CLI Integration & Auto Mode Default
+
+- **Goal**: Expose `--theme auto` as the default theme mode in the CLI and wire resolver logic.
+- **Affected Files**:
+  - [`crates/diffuse/src/main.rs`](file:///home/daniel/lab/diffuse/crates/diffuse/src/main.rs)
+  - [`crates/diffuse/src/main_tests.rs`](file:///home/daniel/lab/diffuse/crates/diffuse/src/main_tests.rs)
+  - [`crates/diffuse-render/src/theme.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-render/src/theme.rs)
+
+### Actions
+1. Update `DiffuseTheme::from_name`:
+   ```rust
+   pub fn from_name(name: &str) -> Option<Self> {
+       match name.trim().to_lowercase().as_str() {
+           "default" | "dark" | "black" => Some(Self::DEFAULT),
+           "light" | "white" => Some(Self::LIGHT),
+           "auto" => Some(Self::auto_detect()),
+           _ => None,
+       }
+   }
+   ```
+2. Update [`crates/diffuse/src/main.rs`](file:///home/daniel/lab/diffuse/crates/diffuse/src/main.rs):
+   - Change CLI help docstring for `--theme`:
+     `"Color theme ('auto', 'default'/'dark', 'light'). Defaults to 'auto', selecting based on terminal background mode."`
+   - Update `resolve_theme(cli_theme: Option<&str>)`:
+     - If `--theme` is specified: resolve name or warn and fall back.
+     - If `--theme` is not specified: check `DIFFUSE_THEME` env var, falling back to `DiffuseTheme::auto_detect()`.
+3. Author CLI integration tests in [`crates/diffuse/src/main_tests.rs`](file:///home/daniel/lab/diffuse/crates/diffuse/src/main_tests.rs):
+   - Test `resolve_theme(Some("light")) == DiffuseTheme::LIGHT`.
+   - Test `resolve_theme(Some("dark")) == DiffuseTheme::DEFAULT`.
+   - Test `resolve_theme(Some("auto"))` executes detection logic without panicking.
+
+---
+
+## 6. Phase 6: Interactive TUI Theme Switching & Keybinding
+
+- **Goal**: Enable interactive switching between Light and Dark themes directly within the TUI reviewer without restarting.
+- **Affected Files**:
+  - [`crates/diffuse-tui/src/command.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-tui/src/command.rs)
+  - [`crates/diffuse-tui/src/keymap.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-tui/src/keymap.rs)
+  - [`crates/diffuse-tui/src/app.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-tui/src/app.rs)
+  - [`crates/diffuse-tui/src/app/dispatch.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-tui/src/app/dispatch.rs)
+  - [`crates/diffuse-tui/src/app/tests.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-tui/src/app/tests.rs)
+  - [`crates/diffuse-tui/src/view/header.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-tui/src/view/header.rs)
+
+### Keybinding & Command Mapping
+
+- Add `TuiCommand::ToggleTheme` to [`crates/diffuse-tui/src/command.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-tui/src/command.rs).
+- In [`crates/diffuse-tui/src/keymap.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-tui/src/keymap.rs), map key `'t'` (or `'T'`) to `TuiCommand::ToggleTheme`.
+- In [`crates/diffuse-tui/src/app/dispatch.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-tui/src/app/dispatch.rs):
+  ```rust
+  TuiCommand::ToggleTheme => {
+      self.theme = if self.theme == DiffuseTheme::LIGHT {
+          DiffuseTheme::DEFAULT
+      } else {
+          DiffuseTheme::LIGHT
+      };
+      self.bump_content();
+  }
+  ```
+- Because all view rendering functions ([`crates/diffuse-tui/src/app/render.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-tui/src/app/render.rs), [`crates/diffuse-tui/src/view/diff_grid.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-tui/src/view/diff_grid.rs), and [`crates/diffuse-tui/src/view/modals.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-tui/src/view/modals.rs)) now receive `&self.theme` without hardcoding, toggling `self.theme` instantly updates the next rendered frame without tearing or re-evaluating git diff state.
+- Update header bar help legend in [`crates/diffuse-tui/src/view/header.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-tui/src/view/header.rs) and the help modal (`?`) to list `[t]theme`.
+
+---
+
+## 7. Phase 7: Golden Verification & Documentation
+
+- **Goal**: Verify backward compatibility with the locked golden corpus, validate test performance budgets, and document the new theme capabilities.
+- **Affected Files**:
+  - [`tests/golden.rs`](file:///home/daniel/lab/diffuse/tests/golden.rs)
+  - [`README.md`](file:///home/daniel/lab/diffuse/README.md)
+  - [`crates/diffuse-render/src/lib.rs`](file:///home/daniel/lab/diffuse/crates/diffuse-render/src/lib.rs)
+
+### Quality Invariants & Verification Gates
+
+1. **Dual Acceptance Legs & Golden Immutability**:
+   - [`tests/golden.rs`](file:///home/daniel/lab/diffuse/tests/golden.rs) verifies that all frozen `.render.txt`, `.wire.jsonl`, and `.markdown.md` outputs remain byte-identical under the default dark theme.
+   - The default theme definition must not alter any RGB values or ANSI color codes in `DiffuseTheme::DEFAULT`.
+2. **Performance Budgets**:
+   - Terminal background detection query must complete in $< 30\text{ ms}$ on interactive startup.
+   - All unit tests across `diffuse-render` and `diffuse-tui` must execute in $< 0.5\text{ s}$ per test.
+   - The full verification gate (`scripts/check.sh`) must complete cleanly with zero warnings.
+3. **Documentation**:
+   - Update `README.md` with theme options: `--theme auto|dark|light` and `DIFFUSE_THEME`.
+   - Mention the `[t]` interactive keybinding in the TUI reviewer guide.
```

</details>
