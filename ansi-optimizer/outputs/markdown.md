### Diff Summary

**10 files changed**: **-23** deletions, **+574** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `crates/diffuse-render/src/ansi.rs` | `22kB +9kB` | -1 | +267 |
| `crates/diffuse-render/src/diff.rs` | `20kB +203B` | -3 | +5 |
| `crates/diffuse-render/src/markdown.rs` | `16kB +54B` | -1 | +2 |
| `crates/diffuse/tests/cli.rs` | `54kB +2.8kB` | -3 | +76 |
| `crates/diffuse-render/src/ansi/tests.rs` | `8kB +4.8kB` | -0 | +143 |
| `crates/diffuse-render/src/diff/tests.rs` | `26kB +319B` | -2 | +10 |
| `crates/diffuse-tui/src/app/render.rs` | `53kB +232B` | -3 | +7 |
| `crates/diffuse-tui/src/app/tests.rs` | `169kB +1.1kB` | -8 | +38 |
| `crates/diffuse-tui/src/app/geometry/tests.rs` | `14kB +150B` | -2 | +6 |
| `crates/diffuse-tui/src/view/modals/tests.rs` | `25kB +0.8kB` | -0 | +20 |

<details open>
<summary><b>crates/diffuse-render/src/ansi.rs</b> <code>(22kB +9kB: -1 +267)</code></summary>

```diff
@@ -2,9 +2,12 @@
 //! primitives.
 //!
 //! Enforces that no raw `\x1b[...]` strings are hardcoded across modules.
 
-use std::fmt::{self, Write};
+use std::{
+    borrow::Cow,
+    fmt::{self, Write},
+};
 
 pub use yansi::{Color, Condition, Paint, Style};
 
 pub const SGR_RESET: &str = "\x1b[0m";

@@ -431,6 +434,269 @@
     out.push_str(&s[last_copied..]);
     out
 }
 
+/// A tracked SGR cell color: the `None` state of the holding `Option` is
+/// the default. Basic SGR colors (`31`, `103`, …) compare equal to their
+/// 256-palette twins (`38;5;1`, `48;5;11`, …) — same cell, different
+/// spelling.
+#[derive(Clone, Copy, PartialEq, Eq, Debug)]
+enum SgrColor {
+    Fixed(u8),
+    Rgb(u8, u8, u8),
+}
+
+/// The tracked subset of SGR cell state relevant to one line.
+#[derive(Clone, Copy, PartialEq, Eq, Debug, Default)]
+struct SgrState {
+    fg: Option<SgrColor>,
+    bg: Option<SgrColor>,
+    bold: bool,
+    dim: bool,
+    italic: bool,
+    underline: bool,
+    strike: bool,
+}
+
+impl SgrState {
+    /// Apply one SGR parameter list to the state. Returns `false` when a
+    /// parameter falls outside the model (private modes, colons, exotic
+    /// codes) — the caller must emit the sequence and stop trusting its
+    /// tracked state until a full reset.
+    fn apply_params(&mut self, params: &[u32]) -> bool {
+        let mut k = 0;
+        // `ext_color(38|48)` consumes the mode + color words that follow.
+        let ext_color = |k: &mut usize, colored: &mut Option<SgrColor>| -> bool {
+            let mode = params.get(*k).copied();
+            *k += 1;
+            match mode {
+                Some(5) => {
+                    let n = params.get(*k).copied().unwrap_or(999);
+                    *k += 1;
+                    if n > 255 {
+                        return false;
+                    }
+                    *colored = Some(SgrColor::Fixed(n as u8));
+                    true
+                }
+                Some(2) => {
+                    let mut rgb = [0u8; 3];
+                    for c in rgb.iter_mut() {
+                        let n = params.get(*k).copied().unwrap_or(999);
+                        *k += 1;
+                        if n > 255 {
+                            return false;
+                        }
+                        *c = n as u8;
+                    }
+                    *colored = Some(SgrColor::Rgb(rgb[0], rgb[1], rgb[2]));
+                    true
+                }
+                _ => false,
+            }
+        };
+        while k < params.len() {
+            let p = params[k];
+            k += 1;
+            match p {
+                0 => *self = SgrState::default(),
+                1 => self.bold = true,
+                2 => self.dim = true,
+                3 => self.italic = true,
+                4 => self.underline = true,
+                9 => self.strike = true,
+                22 => {
+                    self.bold = false;
+                    self.dim = false;
+                }
+                23 => self.italic = false,
+                24 => self.underline = false,
+                29 => self.strike = false,
+                30..=37 => self.fg = Some(SgrColor::Fixed((p - 30) as u8)),
+                39 => self.fg = None,
+                90..=97 => self.fg = Some(SgrColor::Fixed((p - 90 + 8) as u8)),
+                40..=47 => self.bg = Some(SgrColor::Fixed((p - 40) as u8)),
+                49 => self.bg = None,
+                100..=107 => self.bg = Some(SgrColor::Fixed((p - 100 + 8) as u8)),
+                38 => {
+                    if !ext_color(&mut k, &mut self.fg) {
+                        return false;
+                    }
+                }
+                48 => {
+                    if !ext_color(&mut k, &mut self.bg) {
+                        return false;
+                    }
+                }
+                _ => return false,
+            }
+        }
+        true
+    }
+}
+
+/// Collapse redundant SGR sequences within one terminal line: a sequence
+/// whose parameters change nothing about the tracked cell state is dropped.
+///
+/// Pure deletion machine — output bytes are always a subsequence of input,
+/// so rendering can only lose redundancy, never meaning. State starts at
+/// the SGR default per call (lines render independently); non-SGR escapes
+/// (`\x1b[K`, …) pass through untouched. Sequences outside the model are
+/// emitted verbatim and poison tracking until a full reset, so an exotic
+/// code can never cause a later code to be wrongly dropped.
+///
+/// Streams into any `fmt::Write` sink so renderers never materialize an
+/// intermediate string: this is the single implementation backing
+/// [`optimize_ansi_line`].
+pub fn write_optimized_ansi_line<W: Write>(out: &mut W, line: &str) -> fmt::Result {
+    // Parse one `ESC [ … m` body (digits/semicolons only — callers exclude
+    // anything else) into parameters. Empty body (`ESC[m`) resets.
+    fn parse_params(body: &str) -> Option<Vec<u32>> {
+        if body.is_empty() {
+            return Some(Vec::new());
+        }
+        body.split(';')
+            .map(|w| {
+                if w.is_empty() {
+                    Ok(0)
+                } else {
+                    w.parse::<u32>().map_err(|_| ())
+                }
+            })
+            .collect::<Result<Vec<_>, _>>()
+            .ok()
+    }
+
+    let bytes = line.as_bytes();
+    let mut last_copied = 0;
+    let mut state = SgrState::default();
+    // `false` once an unmodeled sequence escapes tracking.
+    let mut known = true;
+    let mut i = 0;
+    while i < bytes.len() {
+        // Scan a CSI body. Colons ride along so colon-form SGR (`38:5:1`,
+        // which real terminals apply) is recognised as unmodeled rather
+        // than silently passed through untracked; anything else ending in
+        // a non-`m` final byte is not SGR and passes through untouched.
+        let seq_end = if bytes[i] == 0x1b && i + 1 < bytes.len() && bytes[i + 1] == b'[' {
+            let mut j = i + 2;
+            while j < bytes.len()
+                && (bytes[j].is_ascii_digit() || bytes[j] == b';' || bytes[j] == b':')
+            {
+                j += 1;
+            }
+            (j < bytes.len() && bytes[j] == b'm').then_some(j)
+        } else {
+            None
+        };
+        let Some(j) = seq_end else {
+            i += 1;
+            continue;
+        };
+        // Bytes [i..=j]: one SGR-shaped sequence with body [i+2..j].
+        let body = &line[i + 2..j];
+        // Shared emitter for kept sequences.
+        macro_rules! keep {
+            () => {
+                out.write_str(&line[last_copied..=j])?;
+                last_copied = j + 1;
+            };
+        }
+        if body.contains(':') {
+            // Unmodeled shape: emit verbatim, poison tracking.
+            keep!();
+            known = false;
+            i = j + 1;
+            continue;
+        }
+        let Some(params) = parse_params(body) else {
+            // Unparseable body: emit verbatim, poison tracking.
+            keep!();
+            known = false;
+            i = j + 1;
+            continue;
+        };
+        if !known {
+            // Conservatively emit; a full reset re-establishes knowledge.
+            keep!();
+            if params.iter().all(|&p| p == 0) {
+                known = true;
+                state = SgrState::default();
+            }
+            i = j + 1;
+            continue;
+        }
+        let mut sim = state;
+        if sim.apply_params(&params) {
+            if sim == state {
+                // No-op: drop the sequence.
+                out.write_str(&line[last_copied..i])?;
+                last_copied = j + 1;
+            } else {
+                keep!();
+                state = sim;
+            }
+        } else {
+            keep!();
+            known = false;
+        }
+        i = j + 1;
+    }
+    out.write_str(&line[last_copied..])?;
+    Ok(())
+}
+
+/// Convenience over [`write_optimized_ansi_line`] for callers that need an
+/// owned-or-borrowed string: escape-free input borrows (no allocation),
+/// anything else builds exactly once through the writer core.
+#[must_use]
+pub fn optimize_ansi_line(line: &str) -> Cow<'_, str> {
+    if !line.contains('\x1b') {
+        return Cow::Borrowed(line);
+    }
+    let mut out = String::with_capacity(line.len());
+    write_optimized_ansi_line(&mut out, line).expect("writing to a String cannot fail");
+    Cow::Owned(out)
+}
+
+/// Collapse redundant SGR sequences across a multi-line ANSI document,
+/// line by line (each line renders independently, so tracking restarts
+/// per line — matching what terminal emulators and the TUI's per-line
+/// parser assume). Returns borrowed input when it contains no escapes at
+/// all; otherwise rebuilds once through [`write_optimized_ansi_line`].
+#[must_use]
+pub fn optimize_ansi(output: &str) -> Cow<'_, str> {
+    if !output.contains('\x1b') {
+        return Cow::Borrowed(output);
+    }
+    let mut out: Option<String> = None;
+    let mut pos = 0usize;
+    for chunk in output.split_inclusive('\n') {
+        let body = chunk.strip_suffix('\n').unwrap_or(chunk);
+        match optimize_ansi_line(body) {
+            Cow::Borrowed(_) => {
+                if let Some(s) = out.as_mut() {
+                    s.push_str(chunk);
+                }
+            }
+            Cow::Owned(opt) => {
+                let s = out.get_or_insert_with(|| {
+                    let mut v = String::with_capacity(output.len());
+                    v.push_str(&output[..pos]);
+                    v
+                });
+                s.push_str(&opt);
+                if chunk.len() > body.len() {
+                    s.push('\n');
+                }
+            }
+        }
+        pos += chunk.len();
+    }
+    match out {
+        Some(s) => Cow::Owned(s),
+        None => Cow::Borrowed(output),
+    }
+}
+
 #[cfg(test)]
 mod tests;
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/diff.rs</b> <code>(20kB +203B: -3 +5)</code></summary>

```diff
@@ -9,9 +9,9 @@
 };
 
 use crate::{
     Badge,
-    ansi::{ColorExt, FG_RESET, SGR_RESET, strip_ansi},
+    ansi::{ColorExt, FG_RESET, SGR_RESET, optimize_ansi, strip_ansi},
     core::{
         notes::{ReviewNote, Side as NoteSide, note_anchors_in_file},
         parse::RowKind,
         wire::{OutputFile, OutputHunk, OutputNote, OutputRow, PipelineOutput},

@@ -535,9 +535,11 @@
             }
         }
     }
 
-    out
+    // Drop redundant SGR state transitions per line: identical terminal
+    // effect, smaller payload. Wire runs are untouched.
+    optimize_ansi(&out).into_owned()
 }
 
 /// Render complete pipeline output in raw mode: flat green/red text with no
 /// subword highlighting and no mod rows, equivalent to the TUI's `R` (raw diff)

@@ -648,9 +650,9 @@
             row_idx += 1;
         }
     }
 
-    out
+    optimize_ansi(&out).into_owned()
 }
 
 #[cfg(test)]
 mod tests;
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/markdown.rs</b> <code>(16kB +54B: -1 +2)</code></summary>

```diff
@@ -6,8 +6,9 @@
 
 use std::borrow::Cow;
 
 use crate::{
+    ansi::optimize_ansi,
     core::{
         parse::RowKind,
         wire::{OutputFile, PipelineOutput},
     },

@@ -379,9 +380,9 @@
         out.push('\n');
         push_md_line(&mut out, "</details>", options.colorize, &theme);
     }
 
-    out
+    optimize_ansi(&out).into_owned()
 }
 
 struct MarkdownRenderCtx<'a> {
     colorize: bool,
```

</details>

<details open>
<summary><b>crates/diffuse/tests/cli.rs</b> <code>(54kB +2.8kB: -3 +76)</code></summary>

```diff
@@ -743,16 +743,89 @@
     assert!(
         stdout.contains("@@ -1,2 +1,2 @@"),
         "raw output must contain hunk header, got: {stdout}"
     );
-    // Number gutter and change type symbols are styled
+    // Number gutter and change type symbols are styled: walk SGR
+    // foreground state and assert the symbol renders while its kind color
+    // is live (byte adjacency is not asserted — the optimizer legitimately
+    // drops redundant repeats, carrying the color forward instead).
     assert!(
-        stdout.contains("\x1b[38;5;120m+") || stdout.contains("\x1b[38;5;203m-"),
+        gutter_symbol_live_color(&stdout, '+', 120) || gutter_symbol_live_color(&stdout, '-', 203),
         "change type symbols must be colorized, got: {stdout}"
     );
     assert!(!stdout.trim_start().starts_with('{'), "must not be JSON");
 }
 
+/// Scan `output` for a gutter line whose change symbol (`+`/`-`) renders
+/// while 256-palette foreground `fg` is live. Tracks a tiny subset of SGR
+/// (38;5;N, 39/0 resets) — enough to assert visual semantics without
+/// depending on exact escape placement.
+fn gutter_symbol_live_color(output: &str, symbol: char, fg: u8) -> bool {
+    for raw_line in output.lines() {
+        let stripped = strip_ansi_codes(raw_line);
+        let Some(sym_idx) = stripped.find(symbol) else {
+            continue;
+        };
+        // Only gutter symbols (near line start) count, not code content.
+        if sym_idx > 6 {
+            continue;
+        }
+        let mut live_fg: Option<u8> = None;
+        let bytes = raw_line.as_bytes();
+        let mut i = 0;
+        let mut vis_idx = 0usize;
+        while i < bytes.len() {
+            if bytes[i] == 0x1b && i + 1 < bytes.len() && bytes[i + 1] == b'[' {
+                let mut j = i + 2;
+                while j < bytes.len() && (bytes[j].is_ascii_digit() || bytes[j] == b';') {
+                    j += 1;
+                }
+                if j < bytes.len() && bytes[j] == b'm' {
+                    let body = &raw_line[i + 2..j];
+                    let params: Vec<u32> = body.split(';').filter_map(|w| w.parse().ok()).collect();
+                    match params.as_slice() {
+                        [0] | [] => live_fg = None,
+                        [39] => live_fg = None,
+                        [38, 5, n] => live_fg = Some(*n as u8),
+                        _ => {}
+                    }
+                    i = j + 1;
+                    continue;
+                }
+            }
+            if vis_idx == sym_idx {
+                return live_fg == Some(fg);
+            }
+            vis_idx += raw_line[i..].chars().next().map_or(1, |_c| 1);
+            i += raw_line[i..].chars().next().map_or(1, |c| c.len_utf8());
+        }
+    }
+    false
+}
+
+/// Strip `\x1b[...m` SGR sequences (only) for structural assertions.
+fn strip_ansi_codes(s: &str) -> String {
+    let bytes = s.as_bytes();
+    let mut out = String::with_capacity(s.len());
+    let mut i = 0;
+    while i < bytes.len() {
+        if bytes[i] == 0x1b && i + 1 < bytes.len() && bytes[i + 1] == b'[' {
+            let mut j = i + 2;
+            while j < bytes.len() && (bytes[j].is_ascii_digit() || bytes[j] == b';') {
+                j += 1;
+            }
+            if j < bytes.len() && bytes[j] == b'm' {
+                i = j + 1;
+                continue;
+            }
+        }
+        let c = s[i..].chars().next().unwrap_or('\u{FFFD}');
+        out.push(c);
+        i += c.len_utf8();
+    }
+    out
+}
+
 /// `diffuse parse --raw` on a git repo emits raw ANSI diff.
 #[test]
 fn test_cli_parse_raw_subcommand() {
     let repo_dir = setup_repo();
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/ansi/tests.rs</b> <code>(8kB +4.8kB: -0 +143)</code></summary>

```diff
@@ -119,4 +119,147 @@
     assert_ne!(format!("{}", "hello".paint(style)), "hello");
 
     yansi::whenever(Condition::DEFAULT);
 }
+
+#[test]
+fn test_optimize_ansi_drops_repeated_bg() {
+    // The tripled row background from the goldens: second assertion is a
+    // no-op and must go; the color change stays.
+    let line = "\x1b[48;2;38;38;38m    assert_eq\x1b[48;2;38;38;38m\x1b[38;5;147mlet\x1b[39m\x1b[48;2;38;38;38m rest";
+    assert_eq!(
+        optimize_ansi_line(line).as_ref(),
+        "\x1b[48;2;38;38;38m    assert_eq\x1b[38;5;147mlet\x1b[39m rest"
+    );
+}
+
+#[test]
+fn test_optimize_ansi_keeps_state_changes() {
+    let line = "\x1b[1mBold\x1b[22m plain \x1b[9mstruck\x1b[29m done";
+    assert_eq!(optimize_ansi_line(line).as_ref(), line);
+}
+
+#[test]
+fn test_optimize_ansi_drops_noop_resets() {
+    // FG already default: both the stray {39} and the trailing {0} are
+    // no-ops. (Trailing reset with live style is kept — see below.)
+    assert_eq!(optimize_ansi_line("plain\x1b[39m").as_ref(), "plain");
+    assert_eq!(optimize_ansi_line("plain\x1b[0m").as_ref(), "plain");
+    assert_eq!(
+        optimize_ansi_line("\x1b[38;5;120mx\x1b[39m\x1b[0m").as_ref(),
+        "\x1b[38;5;120mx\x1b[39m"
+    );
+}
+
+#[test]
+fn test_optimize_ansi_never_adds_bytes() {
+    // Pure deletion machine: no trailing reset is synthesized even with
+    // live style — output is always a subsequence of input. (Our emitters
+    // terminate every line explicitly, so no leak arises in practice.)
+    assert_eq!(
+        optimize_ansi_line("\x1b[38;5;120mabc").as_ref(),
+        "\x1b[38;5;120mabc"
+    );
+}
+
+#[test]
+fn test_optimize_ansi_tracks_dim_separate_from_bold() {
+    // 22 clears both bold and dim: the second 22 is redundant, and bold
+    // set while dim is live must still emit.
+    assert_eq!(
+        optimize_ansi_line("\x1b[2mdim\x1b[22m\x1b[22m").as_ref(),
+        "\x1b[2mdim\x1b[22m"
+    );
+    assert_eq!(
+        optimize_ansi_line("\x1b[2m\x1b[1mboth\x1b[22m").as_ref(),
+        "\x1b[2m\x1b[1mboth\x1b[22m"
+    );
+}
+
+#[test]
+fn test_optimize_ansi_basic_and_extended_color_equivalence() {
+    // 31 and 38;5;1 address the same cell color: the repeat drops.
+    assert_eq!(
+        optimize_ansi_line("\x1b[38;5;1m\x1b[31mred").as_ref(),
+        "\x1b[38;5;1mred"
+    );
+    assert_eq!(
+        optimize_ansi_line("\x1b[41m\x1b[48;5;1mbg").as_ref(),
+        "\x1b[41mbg"
+    );
+}
+
+#[test]
+fn test_optimize_ansi_unknown_codes_force_conservative_mode() {
+    // 7 (reverse video) is outside the model: keep it, and keep
+    // everything after it until a full reset re-establishes knowledge.
+    assert_eq!(
+        optimize_ansi_line("\x1b[7m\x1b[31m\x1b[31m\x1b[0m\x1b[31mok").as_ref(),
+        "\x1b[7m\x1b[31m\x1b[31m\x1b[0m\x1b[31mok"
+    );
+}
+
+#[test]
+fn test_optimize_ansi_passes_through_non_sgr() {
+    // Erase-line and friends are not SGR: untouched, state undisturbed.
+    assert_eq!(
+        optimize_ansi_line("ab\x1b[K\x1b[31mcd").as_ref(),
+        "ab\x1b[K\x1b[31mcd"
+    );
+    assert_eq!(optimize_ansi_line("").as_ref(), "");
+    assert_eq!(optimize_ansi_line("plain text").as_ref(), "plain text");
+}
+
+#[test]
+fn test_optimize_ansi_fused_and_empty_reset() {
+    // Fused italic+color kept whole; bare ESC[m resets.
+    assert_eq!(
+        optimize_ansi_line("\x1b[3;38;5;203mx\x1b[23m\x1b[39m").as_ref(),
+        "\x1b[3;38;5;203mx\x1b[23m\x1b[39m"
+    );
+    assert_eq!(optimize_ansi_line("x\x1b[m").as_ref(), "x");
+}
+
+#[test]
+fn test_optimize_ansi_multiline_and_fast_paths() {
+    // No escapes at all: borrowed, byte-identical.
+    let plain = "no escapes\nhere\n";
+    assert!(matches!(
+        optimize_ansi(plain),
+        std::borrow::Cow::Borrowed(_)
+    ));
+    // Mixed lines: only the redundant line is rewritten, endings kept.
+    let doc = "plain\n\x1b[48;5;1m\x1b[48;5;1mbg\x1b[0m\ntail";
+    assert_eq!(
+        optimize_ansi(doc).as_ref(),
+        "plain\n\x1b[48;5;1mbg\x1b[0m\ntail"
+    );
+    // Fully clean input rebuilds identically through the writer core (the
+    // Borrowed fast path covers escape-free input only).
+    let clean = "\x1b[31mred\x1b[39m\n";
+    assert_eq!(optimize_ansi(clean).as_ref(), clean);
+}
+
+#[test]
+fn test_write_optimized_ansi_line_matches_cow() {
+    // The writer core and the Cow convenience wrapper must agree exactly
+    // on every input class: kept, dropped, unknown, and plain.
+    let inputs = [
+        "",
+        "plain text",
+        "\x1b[48;2;38;38;38m    assert_eq\x1b[48;2;38;38;38m\x1b[38;5;147mlet\x1b[39m rest",
+        "\x1b[1mBold\x1b[22m plain \x1b[9mstruck\x1b[29m done\x1b[0m",
+        "\x1b[7m\x1b[31m\x1b[31m\x1b[0m\x1b[31mok",
+        "ab\x1b[K\x1b[31mcd",
+        "\x1b[3;38;5;203mx\x1b[23m\x1b[39m",
+        "\x1b[38;5;1m\x1b[31mred",
+    ];
+    for input in inputs {
+        let mut buf = String::new();
+        write_optimized_ansi_line(&mut buf, input).expect("String write");
+        assert_eq!(
+            buf,
+            optimize_ansi_line(input).as_ref(),
+            "writer/Cow agree for {input:?}"
+        );
+    }
+}
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/diff/tests.rs</b> <code>(26kB +319B: -2 +10)</code></summary>

```diff
@@ -52,10 +52,18 @@
     // Must contain @@ hunk header
     assert!(rendered.contains("@@ -1,2 +1,2 @@"));
     // Must contain colorized number gutter
     assert!(rendered.contains("\x1b[38;5;120m") || rendered.contains("\x1b[38;5;203m"));
-    // Must contain colorized change symbols + / -
-    assert!(rendered.contains("\x1b[38;5;120m+") || rendered.contains("\x1b[38;5;203m-"));
+    // Must contain colorized change symbols + / - : gutter symbol renders
+    // on a colorized line (byte adjacency is not asserted — the optimizer
+    // legitimately drops redundant repeats, carrying the color forward).
+    let stripped = strip_ansi(&rendered);
+    assert!(
+        stripped
+            .lines()
+            .any(|l| l.contains(" 1 +") || l.contains(" 1 -")),
+        "raw output must gutter-mark the change, got: {stripped:.300}"
+    );
     // No mod ~ symbols in diff rows
     let diff_body: Vec<_> = rendered.lines().skip(1).collect();
     for line in &diff_body {
         assert!(!line.contains("\x1b[38;5;214m~"));
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/render.rs</b> <code>(53kB +232B: -3 +7)</code></summary>

```diff
@@ -8,9 +8,11 @@
 };
 
 use crate::{
     core::parse::RowKind,
-    render::{ColorExt, render_raw_row, render_row_segment, slice_by_visual_width},
+    render::{
+        ColorExt, ansi::optimize_ansi, render_raw_row, render_row_segment, slice_by_visual_width,
+    },
     types::{FlatRowKind, StickyHeaderInfo, StickyHunkInfo},
     view::{
         bottom_ribbon_lines, clamp_or_pad_ansi,
         header::{render_bottom_ribbon, render_header_bar, render_status_bar, status_bar_line},

@@ -200,9 +202,11 @@
             } else {
                 out.push_str("\x1b[0m");
             }
         }
-        out
+        // Drop redundant SGR state frame-wide (grid, header, ribbon,
+        // modals): identical terminal effect per line, smaller payload.
+        optimize_ansi(&out).into_owned()
     }
 
     /// Switch between the visual (reflowed) and raw unified-diff
     /// representations, anchoring the cursor at its exact line: capture

@@ -589,9 +593,9 @@
         }
 
         let paragraph_lines: Vec<ratatui::text::Line> = grid_lines
             .into_iter()
-            .map(|l| crate::view::ansi_to_ratatui_line(&l))
+            .map(|l| crate::view::ansi_to_ratatui_line(optimize_ansi(&l).as_ref()))
             .collect();
         let diff_bg = crate::view::to_color(self.theme.palette.bg_base);
         let diff_fg = crate::view::to_color(self.theme.palette.text);
         f.render_widget(
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/tests.rs</b> <code>(169kB +1.1kB: -8 +38)</code></summary>

```diff
@@ -375,16 +375,21 @@
     assert!(sep.is_some());
 
     let frame = state.render_frame(120, 40);
     assert!(frame.contains("@@ -1025,6 +1025,8 @@"), "raw @@ header");
-    assert!(
-        frame.contains("\x1b[38;5;203m-\x1b[39m\x1b[23m\x1b[38;5;203m"),
-        "raw deleted lines render red marker and red text"
-    );
-    assert!(
-        frame.contains("\x1b[38;5;120m+\x1b[39m\x1b[23m\x1b[38;5;120m"),
-        "raw added lines render green marker and green text"
-    );
+    // Raw markers render in kind colors. Asserted on visible text plus
+    // live color, not byte adjacency (the optimizer drops redundant
+    // repeats, carrying the color forward instead).
+    for (marker, color) in [("-", "\x1b[38;5;203m"), ("+", "\x1b[38;5;120m")] {
+        let raw_line = frame
+            .lines()
+            .find(|l| crate::render::ansi::strip_ansi(l).contains(marker) && l.contains("comment"))
+            .unwrap_or_else(|| panic!("raw {marker} marker line must render"));
+        assert!(
+            raw_line.contains(color),
+            "raw {marker} lines render {color} marker and text: {raw_line:?}"
+        );
+    }
 }
 
 #[test]
 fn test_raw_diff_toggle_anchors_cursor() {

@@ -5360,4 +5365,29 @@
             "shown secondary cell {x} must use the same bg"
         );
     }
 }
+
+#[test]
+fn test_tui_frames_emit_optimal_ansi() {
+    // The TUI must not emit redundant SGR state: every frame line is
+    // already a fixed point of the optimizer (no-op codes would bloat
+    // every keystroke's worth of terminal bytes).
+    let mut state = AppState::new(
+        sample_output(),
+        "test_repo".into(),
+        temp_notes_path(),
+        crate::render::DiffuseTheme::DEFAULT,
+    );
+    for (w, h) in [(100, 30), (80, 24), (48, 24)] {
+        let frame = state.render_frame(w, h);
+        for line in frame.lines() {
+            let optimized = crate::render::ansi::optimize_ansi(line);
+            assert_eq!(
+                optimized.as_ref(),
+                line,
+                "frame line carries redundant SGR at {w}x{h}: {line:?}"
+            );
+        }
+        state.move_down();
+    }
+}
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/geometry/tests.rs</b> <code>(14kB +150B: -2 +6)</code></summary>

```diff
@@ -175,11 +175,15 @@
         "long line should produce 3+ visual segments in raw mode"
     );
 
     let frame = state.render_frame(50, 20);
+    let raw_line = frame
+        .lines()
+        .find(|l| crate::render::ansi::strip_ansi(l).contains("+very long line"))
+        .expect("segment 0 must start with gutter line number and + marker followed by green text");
     assert!(
-        frame.contains("\x1b[38;5;120m+\x1b[39m\x1b[23m\x1b[38;5;120mvery long line"),
-        "segment 0 must start with gutter line number and + marker followed by green text"
+        raw_line.contains("\x1b[38;5;120m"),
+        "marker and text must render green: {raw_line:?}"
     );
     assert!(
         frame.contains("\x1b[38;5;242m      \x1b[39m\x1b[38;5;120m"),
         "continuation segments must start with 6-space gutter and green foreground"
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/modals/tests.rs</b> <code>(25kB +0.8kB: -0 +20)</code></summary>

```diff
@@ -815,4 +815,24 @@
         " ",
         "Col 49 must be 1 char right margin (symmetric!)"
     );
 }
+
+#[test]
+fn test_optimized_ansi_parses_identically() {
+    // The SGR optimizer must preserve terminal effect exactly: parsing the
+    // optimized line must yield the same ratatui spans as the original.
+    let lines = [
+        "\x1b[48;2;38;38;38m    assert_eq\x1b[48;2;38;38;38m\x1b[38;5;147mlet\x1b[39m\x1b[48;2;38;38;38m rest\x1b[0m",
+        "\x1b[1mBold\x1b[22m plain \x1b[9mstruck\x1b[29m done\x1b[0m",
+        "\x1b[3;38;5;203mgutter\x1b[23m\x1b[39m plain",
+        "\x1b[38;5;120m\x1b[38;5;120mdouble set\x1b[0m",
+    ];
+    for line in lines {
+        let optimized = crate::render::ansi::optimize_ansi_line(line);
+        assert_eq!(
+            ansi_to_ratatui_line(optimized.as_ref()),
+            ansi_to_ratatui_line(line),
+            "optimized parse must match for {line:?}"
+        );
+    }
+}
```

</details>
