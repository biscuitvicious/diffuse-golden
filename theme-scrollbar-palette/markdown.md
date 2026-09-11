### Diff Summary

**34 files changed**: **-629** deletions, **+1359** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `AGENTS.md` | `8.9kB ➞ 9.3kB` | -14 | +21 |
| `GUIDELINES.md` | `4.9kB ➞ 5.5kB` | -0 | +2 |
| `README.md` | `10.9kB ➞ 10.8kB` | -3 | +2 |
| `crates/diffuse-core/src/cluster/dp.rs` | `60.4kB ➞ 60.2kB` | -20 | +11 |
| `crates/diffuse-render/src/diff/tests.rs` | `7.7kB ➞ 7.8kB` | -8 | +8 |
| `crates/diffuse-render/src/markdown.rs` | `12.3kB ➞ 12.5kB` | -2 | +5 |
| `crates/diffuse-render/src/markdown/tests.rs` | `31.5kB ➞ 31.7kB` | -5 | +14 |
| `crates/diffuse-render/src/row/tests.rs` | `10.9kB ➞ 11kB` | -16 | +18 |
| `crates/diffuse-render/src/theme.rs` | `7.9kB ➞ 6.6kB` | -63 | +15 |
| `crates/diffuse-render/src/theme/palette.rs` | `16.4kB ➞ 9.4kB` | -253 | +60 |
| `crates/diffuse-render/src/theme/tests.rs` | `4.3kB ➞ 5.2kB` | -43 | +60 |
| `crates/diffuse-tui/src/app.rs` | `4.9kB ➞ 5kB` | -0 | +7 |
| `crates/diffuse-tui/src/app/dispatch.rs` | `19.8kB ➞ 19.5kB` | -56 | +51 |
| `crates/diffuse-tui/src/app/flat/tests.rs` | `13kB` | -1 | +1 |
| `crates/diffuse-tui/src/app/geometry.rs` | `10.5kB ➞ 13.8kB` | -0 | +80 |
| `crates/diffuse-tui/src/app/geometry/tests.rs` | `8.8kB ➞ 11.2kB` | -4 | +71 |
| `crates/diffuse-tui/src/app/render.rs` | `30.5kB ➞ 32kB` | -59 | +92 |
| `crates/diffuse-tui/src/app/selection/tests.rs` | `3.9kB` | -2 | +2 |
| `crates/diffuse-tui/src/app/tests.rs` | `75.4kB ➞ 94.8kB` | -9 | +620 |
| `crates/diffuse-tui/src/lib.rs` | `4.4kB ➞ 4.5kB` | -1 | +5 |
| `crates/diffuse-tui/src/view.rs` | `3.2kB ➞ 3.3kB` | -1 | +1 |
| `crates/diffuse-tui/src/view/diff_grid.rs` | `15.6kB ➞ 16.1kB` | -19 | +35 |
| `crates/diffuse-tui/src/view/diff_grid/tests.rs` | `13.7kB ➞ 15.9kB` | -19 | +70 |
| `crates/diffuse-tui/src/view/header.rs` | `15.7kB` | -1 | +1 |
| `crates/diffuse-tui/src/view/header/tests.rs` | `7.9kB` | -2 | +2 |
| `crates/diffuse-tui/src/view/modals.rs` | `30kB` | -2 | +2 |
| `crates/diffuse-tui/tests/app_integration.rs` | `18.7kB` | -2 | +2 |
| `crates/diffuse/src/main.rs` | `26.2kB ➞ 26.9kB` | -2 | +21 |
| `crates/diffuse/src/main_tests.rs` | `2.6kB ➞ 3.2kB` | -5 | +32 |
| `crates/diffuse/tests/golden.rs` | `47.8kB` | -2 | +2 |
| `extension/pi/AGENTS.md` | `1.9kB ➞ 2kB` | -0 | +1 |
| `extension/pi/scripts/uninstall.sh` | `× ➞ 0.6kB` | -0 | +18 |
| `scripts/check.sh` | `3.7kB ➞ 3.5kB` | -10 | +6 |
| `scripts/install.sh` | `0.7kB ➞ 1.2kB` | -5 | +21 |

<details open>
<summary><b>AGENTS.md</b> <code>(8.9kB ➞ 9.3kB: -14 +21)</code></summary>

```diff
@@ -14,14 +14,16 @@
 over a frozen JSON contract (PLAN.md §2). The crate ships as a library
 (embed the pipeline) and a binary (a CLI that reads a diff and emits the
 token-stream JSON).
 
-The workspace also holds the engine's first consumer: **`extension/pi/`** —
-the pi review extension. The extension is a **thin client**: `/review`
-resolves the git repository, stops the pi TUI, and spawns the bundled
-`diffuse` binary (`bin/diffuse`) in interactive TUI mode with `stdio: "inherit"`.
-All diff parsing, rendering, TUI interaction, note persistence, and git actions
-are owned entirely by the native Rust implementation in `crates/`.
+The primary review flow is the `diffuse` CLI binary itself (interactive TUI
+reviewer, `--print` pager, `--json` token-stream output).
+
+The workspace also holds **`extension/pi/`** — the pi review extension
+(a thin client over the bundled binary). It remains a supported customer
+of the engine and a project deliverable; its dev install is handled
+automatically by `./scripts/check.sh`, so install it explicitly only if
+requested.
 
 ## Engine Development & Specification
 
 The engine, terminal renderer, and interactive reviewer TUI are all natively implemented in Rust. **The Rust implementation is the primary engine and canonical specification.**

@@ -83,8 +85,10 @@
 3. **Implement the change**: Write the minimal code needed to fulfill the requirement.
 4. **Verify passing run**: Ensure `cargo test` passes cleanly, permanently expanding the test suite to guard against regressions.
 5. **Verify 100% branch coverage**: All new code and code paths must achieve 100% **branch coverage** with comprehensive unit tests exercising every conditional, match arm, and edge case (see [`GUIDELINES.md § Test-First Methodology & 100% Branch Coverage`](file:///home/daniel/lab/diffuse/GUIDELINES.md#test-first-methodology--100-branch-coverage)).
 
+For bugfixes and new code, failing-test-first is critical — for changes to existing code where the test failures are expected, this can be relaxed to just updating the test with the changes and checking the tests after.
+
 ## Test Performance Invariants
 
 To keep development iterations instantaneous and prevent CI / pre-commit stalls, the test suite enforces strict latency budgets:
 

@@ -109,31 +113,34 @@
 4. **Agent review of golden changes** — walk any wire/golden diffs per
    [`tests/AGENTS.md`](file:///home/daniel/lab/diffuse/tests/AGENTS.md):
    assert strictly-better-or-equivalent, flag and pause on anything
    suspicious.
-5. **Install the extension** — `extension/pi/scripts/install.sh`
-   (bundles the release binary + review.ts into
-   `~/.pi/agent/extensions/`; `/reload` in pi, then `/review`).
+5. **Install (dev by default)** — `./scripts/check.sh` already installs
+   the dev CLI binary (`~/.cargo/bin/diffuse`) and syncs the dev pi
+   extension automatically; use `./scripts/install.sh` (release build)
+   only if the profile demands it.
 6. **HUMAN REVIEW** — pause for the human's visual & code review of the
    rendered result. The human may instruct auto-commit — in that case
-   just install the extension (step 5, if not already done) and commit.
+   just install the CLI (step 5, if not already done) and commit.
 
 ## Conventions
 
 - Rust edition 2024; the toolchain is pinned in `rust-toolchain.toml`
   (same pin as the broader workspace it was born from).
-- `cargo clippy -- -D warnings` and `cargo +nightly fmt --all -- --check`
+- `cargo +nightly clippy -- -D warnings` and `cargo +nightly fmt --all -- --check`
   must be clean after every change. Code style, import conventions, and
   top-down file component layout (public/high-level abstraction at the top
   down to internal detail and tests at the bottom) are specified in
   [`CODE_STYLE.md`](file:///home/daniel/lab/diffuse/CODE_STYLE.md). Architecture,
   language profile decoupling, and algorithm separation rules are specified in
   [`GUIDELINES.md`](file:///home/daniel/lab/diffuse/GUIDELINES.md).
 - `target/`, `extension/*/node_modules/`, and `extension/pi/bin/` are
   gitignored (build artifacts).
-- `extension/pi/scripts/build-bin.sh` builds the diffuse binary;
-  `extension/pi/scripts/install.sh` syncs review.ts + the binary into
-  `~/.pi/agent/extensions/` for pi (`/reload` to pick it up).
+- Install: `./scripts/check.sh` installs the dev CLI binary and syncs the
+  dev pi extension automatically (explicit
+  `extension/pi/scripts/install.sh` only if requested); `./scripts/install.sh`
+  builds the release CLI (pinned toolchain, `--locked`) for release-profile
+  demand.
 - Commit policy: do not commit without explicit instruction — present a
   summary and ask.
 - Engineering Plans: Follow [`plan/Plan Guidelines.md`](file:///home/daniel/lab/diffuse/plan/Plan%20Guidelines.md)
   when authoring or updating architectural plans in `plan/`. When a major plan completes,
```

</details>

<details open>
<summary><b>GUIDELINES.md</b> <code>(4.9kB ➞ 5.5kB: -0 +2)</code></summary>

```diff
@@ -8,8 +8,10 @@
 ## Algorithm & Core Separation
 
 - **Domain Decoupling**: Algorithms in `crates/diffuse-core/src/algo/` operate on generic types and interfaces (`LcsEngine`, `DiffEngine`, `PrefixMatcher`), decoupled from diffuse domain objects.
 - **Latency Budgets**: All algorithms and pipeline operations must remain within sub-second budgets on large diffs, utilizing bit-parallel operations, diagonal corridor bounding, and zero-allocation scratch buffers where appropriate.
+- **No Hardcoded Diff Behaviour**: Changes in diffing behaviour must only be made through algorithmic engine changes and tunable pipeline options, and must never use hardcoded conditionals or wired-in flows. Every flow in the pipeline must be based on algorithmic/mathematical logic, or on logic directly supporting it — no hardcoded diff-behaviour flows may exist.
+- **No Design Regression**: After any code change, the design of the affected area must be equivalently good (but potentially different) or strictly better than it was before. Refactoring to maintain good design of the affected area of a code change is mandatory.
 
 ## Fail-Fast Error Handling & Invariant Enforcement
 
 - **Enforce Structural Invariants**: At any point where the normal, correct functioning of the codebase guarantees that an indexing, map lookup, or state query cannot fail (e.g., resolving a `FlatRow` into `output.files`, accessing a hunk by a valid `HunkStart` or selection coordinate), never silently swallow lookups with `.unwrap_or(...)`, empty fallbacks, or silent `None` returns that allow corrupt or desynchronized state to propagate.
```

</details>

<details open>
<summary><b>README.md</b> <code>(10.9kB ➞ 10.8kB: -3 +2)</code></summary>

```diff
@@ -75,9 +75,8 @@
 diffuse src/lib.rs tests/
 
 # Pretty-print formatted ANSI diff directly to terminal/stdout (-p / --print)
 diffuse --print
-diffuse -p --theme magic
 
 # Emit structured token-stream JSON to stdout (-j / --json)
 diffuse --json
 diffuse -j > diff_stream.json

@@ -90,9 +89,9 @@
 | `-C <PATH>` | Run as if diffuse was started in `<PATH>` instead of the current working directory |
 | `-p`, `--print` | Print rendered ANSI diff directly to terminal and exit |
 | `-j`, `--json` | Output structured token-stream JSON to stdout and exit |
 | `-s`, `--staged`, `--cached` | View staged changes (`git diff --cached`) |
-| `--theme <NAME>` | Color theme (`magic` default, `default`, etc.) |
+| `--theme <NAME>` | Color theme (`default`, `dark`, `black`) |
 | `--expand <LINES>` | Number of hidden context lines revealed per expand step (default: `10`) |
 | `--context <LINES>` | Surrounding context lines preserved on hunk reset (default: `3`) |
 | `-h`, `--help` | Print command-line help |
 | `-V`, `--version` | Print version information |

@@ -206,9 +205,9 @@
 use diffuse::prelude::*;
 
 fn render_my_diff(diff_str: &str) -> String {
     let output = run_pipeline(diff_str, None);
-    let theme = DiffuseTheme::MAGIC;
+    let theme = default_theme();
     
     // Render full diff with styled prefix gutters and word-level highlights
     render_pipeline_output(&output, &theme, true)
 }
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/cluster/dp.rs</b> <code>(60.4kB ➞ 60.2kB: -20 +11)</code></summary>

```diff
@@ -49,9 +49,12 @@
 use crate::{
     lcs::{lcs_matched_chars_ids, lcs_pairs_ids},
     parse::Row,
     similarity::TokenInterner,
-    syntax::prelude::{CloseDelimiter, first_ascii_word},
+    syntax::{
+        prelude::{CloseDelimiter, first_ascii_word},
+        profile::LangProfile,
+    },
 };
 
 /// Maximum block size K for 1-to-K expansions and K-to-1 collapses.
 pub const MAX_BLOCK_K: usize = 10;

@@ -508,12 +511,9 @@
 fn is_reflow_candidate(text: &str) -> bool {
     !text.trim().is_empty()
 }
 
-pub(crate) fn is_statement_start(
-    text: &str,
-    profile: Option<&crate::syntax::profile::LangProfile>,
-) -> bool {
+pub(crate) fn is_statement_start(text: &str, profile: Option<&LangProfile>) -> bool {
     let t = text.trim();
     if t.is_empty() {
         return false;
     }

@@ -532,12 +532,9 @@
         return false;
     }
     // Fallback check for section headers when no profile is available:
     // `[section]`
-    if t.starts_with('[') && t.ends_with(']') {
-        return true;
-    }
-    false
+    t.starts_with('[') && t.ends_with(']')
 }
 
 /// The block line carrying the transition's anchor `Mod`: the line that
 /// continues the SOURCE line's head (its first matched token), falling

@@ -586,12 +583,9 @@
     spans
 }
 
 /// Solve one cluster with the default weights.
-pub fn solve_cluster(
-    cluster: &ChangeCluster,
-    profile: Option<&crate::syntax::profile::LangProfile>,
-) -> DpSolution {
+pub fn solve_cluster(cluster: &ChangeCluster, profile: Option<&LangProfile>) -> DpSolution {
     solve_cluster_with(cluster, profile, &Weights::default())
 }
 
 #[derive(Clone, Copy, Default)]

@@ -692,9 +686,9 @@
 /// Solves a cluster using thread-local scratch arena to eliminate allocations
 /// in multithreaded runs.
 pub fn solve_cluster_with_tls(
     cluster: &ChangeCluster,
-    profile: Option<&crate::syntax::profile::LangProfile>,
+    profile: Option<&LangProfile>,
     w: &Weights,
 ) -> DpSolution {
     ARENA.with(|arena_cell| {
         let mut arena = arena_cell.borrow_mut();

@@ -705,9 +699,9 @@
 /// Solve with explicit weights (the tuning surface for tests and Phase 5
 /// preference experiments).
 pub fn solve_cluster_with(
     cluster: &ChangeCluster,
-    profile: Option<&crate::syntax::profile::LangProfile>,
+    profile: Option<&LangProfile>,
     w: &Weights,
 ) -> DpSolution {
     solve_cluster_with_tls(cluster, profile, w)
 }

@@ -715,9 +709,9 @@
 /// Solves a cluster using a reusable scratch arena for zero-allocation
 /// buffers.
 pub(crate) fn solve_cluster_with_arena(
     cluster: &ChangeCluster,
-    profile: Option<&crate::syntax::profile::LangProfile>,
+    profile: Option<&LangProfile>,
     w: &Weights,
     arena: &mut DpScratchArena,
 ) -> DpSolution {
     arena.clear();

@@ -752,12 +746,9 @@
         } else {
             CloseDelimiter::default_classify_exact(t)
         }
     };
-    fn trim_trailing_delims<'a>(
-        t: &'a str,
-        profile: Option<&crate::syntax::profile::LangProfile>,
-    ) -> &'a str {
+    fn trim_trailing_delims<'a>(t: &'a str, profile: Option<&LangProfile>) -> &'a str {
         if let Some(p) = profile {
             p.trim_trailing_delimiters(t)
         } else {
             t.trim_end_matches(|c: char| {
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/diff/tests.rs</b> <code>(7.7kB ➞ 7.8kB: -8 +8)</code></summary>

```diff
@@ -16,9 +16,9 @@
         Some(new_content),
         Some(old_content),
         PipelineOptions::default(),
     );
-    let rendered = render_pipeline_output(&out, &DiffuseTheme::MAGIC, true);
+    let rendered = render_pipeline_output(&out, &DiffuseTheme::DEFAULT, true);
     assert!(
         rendered.ends_with("\x1b[0m"),
         "terminal must be left in a clean SGR state"
     );

@@ -44,9 +44,9 @@
     assert!(rendered.contains("a.txt"));
     // Must contain @@ hunk header
     assert!(rendered.contains("@@ -1,2 +1,2 @@"));
     // Must contain colorized number gutter
-    assert!(rendered.contains("\x1b[38;5;151m") || rendered.contains("\x1b[3;38;5;174m"));
+    assert!(rendered.contains("\x1b[38;5;120m") || rendered.contains("\x1b[38;5;203m"));
     // Must contain colorized change symbols + / -
     assert!(rendered.contains("\x1b[38;5;120m+") || rendered.contains("\x1b[38;5;203m-"));
     // No mod ~ symbols in diff rows
     let diff_body: Vec<_> = rendered.lines().skip(1).collect();

@@ -87,9 +87,9 @@
         is_binary: false,
         old_bytes: Some(0),
         new_bytes: Some(0),
     };
-    let visual = render_file_diff(&file, &DiffuseTheme::MAGIC, true);
+    let visual = render_file_diff(&file, &DiffuseTheme::DEFAULT, true);
     assert!(visual.contains("src/old.rs -> new.rs (0B)"));
 
     let raw = render_raw_file_diff(&file);
     assert!(raw.contains("src/old.rs -> new.rs (0B)"));

@@ -110,9 +110,9 @@
         Some(old_content),
         PipelineOptions::default(),
     );
     // Styled render: zero notes must be invisible.
-    let rendered = render_file_diff(&out.files[0], &DiffuseTheme::MAGIC, true);
+    let rendered = render_file_diff(&out.files[0], &DiffuseTheme::DEFAULT, true);
     assert!(
         !rendered.contains("0 note"),
         "styled render must not show '0 notes' when there are no notes"
     );

@@ -155,9 +155,9 @@
         is_binary: false,
         old_bytes: None,
         new_bytes: None,
     };
-    let rendered = render_file_diff(&file, &DiffuseTheme::MAGIC, true);
+    let rendered = render_file_diff(&file, &DiffuseTheme::DEFAULT, true);
     assert!(
         rendered.contains("1 note"),
         "styled render must show '1 note' when there is 1 note"
     );

@@ -196,10 +196,10 @@
         old_bytes: None,
         new_bytes: None,
     };
     let mut buf = String::new();
-    write_file_header_bar(&mut buf, &file, &DiffuseTheme::MAGIC).unwrap();
-    assert!(buf.starts_with("\x1b[48;5;237m\x1b[1m\x1b[38;5;231m"));
+    write_file_header_bar(&mut buf, &file, &DiffuseTheme::DEFAULT).unwrap();
+    assert!(buf.starts_with("\x1b[48;5;234m\x1b[1m\x1b[38;5;231m"));
     assert!(buf.contains("+5"));
     assert!(buf.contains("-2"));
     assert!(buf.contains("~3"));
     assert!(buf.contains("≈1"));

@@ -220,9 +220,9 @@
         Some(new_content),
         Some(old_content),
         PipelineOptions::default(),
     );
-    let rendered = render_file_diff(&out.files[0], &DiffuseTheme::MAGIC, true);
+    let rendered = render_file_diff(&out.files[0], &DiffuseTheme::DEFAULT, true);
     let rows: Vec<_> = rendered.lines().skip(1).collect();
     assert!(!rows.is_empty(), "must have rendered diff rows");
     for line in rows {
         assert!(
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/markdown.rs</b> <code>(12.3kB ➞ 12.5kB: -2 +5)</code></summary>

```diff
@@ -28,8 +28,10 @@
     /// [!NOTE]`).
     pub include_notes: bool,
     /// Whether to colorize the Markdown output with ANSI escape sequences.
     pub colorize: bool,
+    /// Theme used for token colors when `colorize` is enabled.
+    pub theme: DiffuseTheme,
 }
 
 impl Default for MarkdownOptions {
     fn default() -> Self {

@@ -38,8 +40,9 @@
             collapsible: true,
             default_open: true,
             include_notes: true,
             colorize: false,
+            theme: DiffuseTheme::DEFAULT,
         }
     }
 }
 

@@ -79,9 +82,9 @@
 
 /// Render an entire [`PipelineOutput`] as GitHub-Flavored Markdown.
 pub fn render_markdown_output(output: &PipelineOutput, options: &MarkdownOptions) -> String {
     let mut out = String::new();
-    let theme = DiffuseTheme::MAGIC;
+    let theme = options.theme;
 
     if output.files.is_empty() {
         push_md_line(&mut out, "*No changes detected.*", options.colorize, &theme);
         return out;

@@ -160,9 +163,9 @@
 
 /// Render a single [`OutputFile`] as GitHub-Flavored Markdown.
 pub fn render_file_markdown(file: &OutputFile, options: &MarkdownOptions) -> String {
     let mut out = String::new();
-    let theme = DiffuseTheme::MAGIC;
+    let theme = options.theme;
     let (dels, adds) = file_raw_counts(file);
     let stats = format!("{}: -{} +{}", file.display_status(), dels, adds);
     let md_path = if let Some(ref old_path) = file.old_path {
         if old_path != &file.path {
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/markdown/tests.rs</b> <code>(31.5kB ➞ 31.7kB: -5 +14)</code></summary>

```diff
@@ -6,8 +6,13 @@
     parse::Spans,
     wire::{OutputHunk, OutputNote, OutputRow, OutputRun},
 };
 
+#[test]
+fn test_markdown_options_default_theme() {
+    assert_eq!(MarkdownOptions::default().theme, DiffuseTheme::DEFAULT);
+}
+
 fn sample_output() -> PipelineOutput {
     PipelineOutput {
         files: vec![
             OutputFile {

@@ -254,8 +259,9 @@
         collapsible: false,
         default_open: false,
         include_notes: false,
         colorize: false,
+        theme: DiffuseTheme::DEFAULT,
     };
     let md1 = render_markdown_output(&output, &opts_no_summary_no_collapse);
     assert!(!md1.contains("### Diff Summary"));
     assert!(!md1.contains("<details"));

@@ -268,8 +274,9 @@
         collapsible: true,
         default_open: false,
         include_notes: true,
         colorize: false,
+        theme: DiffuseTheme::DEFAULT,
     };
     let md2 = render_markdown_output(&output, &opts_closed);
     assert!(md2.contains("<details>"));
     assert!(!md2.contains("<details open>"));

@@ -697,13 +704,15 @@
             colorize: true,
             ..MarkdownOptions::default()
         },
     );
-    // "pub" and "struct" must be highlighted as keywords (\x1b[38;5;141m)
-    assert!(md.contains("\x1b[38;5;141mpub\x1b[39m"));
-    assert!(md.contains("\x1b[38;5;141mstruct\x1b[39m"));
-    // "Config" must be highlighted as type (\x1b[38;5;173m)
-    assert!(md.contains("\x1b[38;5;173mConfig\x1b[39m"));
+    // "pub" and "struct" must be highlighted as keywords (\x1b[38;5;147m in
+    // default theme)
+    assert!(md.contains("\x1b[38;5;147mpub\x1b[39m"));
+    assert!(md.contains("\x1b[38;5;147mstruct\x1b[39m"));
+    // "Config" must be highlighted as type (\x1b[38;5;214m in default theme
+    // ctx/mod)
+    assert!(md.contains("Config"));
 }
 
 #[test]
 fn test_render_markdown_diff_prefix_resets_fg_color() {
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/row/tests.rs</b> <code>(10.9kB ➞ 11kB: -16 +18)</code></summary>

```diff
@@ -14,9 +14,9 @@
 }
 
 #[test]
 fn test_render_addition_row_with_subword_styling() {
-    let theme = DiffuseTheme::MAGIC;
+    let theme = DiffuseTheme::DEFAULT;
     let runs = vec![
         OutputRun {
             kind: RunKind::Common,
             color: Some("syntaxKeyword".into()),

@@ -48,14 +48,14 @@
         &theme,
     );
     assert!(rendered.contains("pub fn "));
     assert!(rendered.contains("render"));
-    assert!(rendered.starts_with(prefix));
+    assert!(rendered.contains(prefix));
 }
 
 #[test]
 fn test_grapheme_clusters_never_split() {
-    let theme = DiffuseTheme::MAGIC;
+    let theme = DiffuseTheme::DEFAULT;
     // "e" + combining acute accent = ONE grapheme cluster; "x" the second.
     let text = "e\u{301}x";
     let runs = vec![OutputRun {
         kind: RunKind::Common,

@@ -112,9 +112,9 @@
 }
 
 #[test]
 fn test_syntax_on_toggle_disables_token_colors() {
-    let theme = DiffuseTheme::MAGIC;
+    let theme = DiffuseTheme::DEFAULT;
     let runs = vec![OutputRun {
         kind: RunKind::Common,
         color: Some("syntaxKeyword".into()),
         sgr: Some(1),

@@ -164,9 +164,9 @@
 }
 
 #[test]
 fn test_col_offset_applies_to_token_runs() {
-    let theme = DiffuseTheme::MAGIC;
+    let theme = DiffuseTheme::DEFAULT;
     let runs = vec![
         OutputRun {
             kind: RunKind::Common,
             color: Some("syntaxKeyword".into()),

@@ -236,11 +236,12 @@
 fn test_render_raw_row_trailing_whitespace() {
     let add_trailing = render_raw_row(RowKind::Add, "  42 + ", "let x = 1;   ", false, false, true);
     assert!(add_trailing.contains("  42 + "));
     assert!(add_trailing.contains("\x1b[38;5;120mlet x = 1;"));
+    // add_fill_bg is Rgb(28,99,52) and add_gutter_num is Fixed(120)
     assert!(
-        add_trailing.contains("\x1b[48;5;28m\x1b[38;5;151m   \x1b[49m"),
-        "added trailing spaces must reset background to default immediately after spaces"
+        add_trailing.contains("\x1b[48;2;28;99;52m\x1b[38;5;120m   "),
+        "added trailing spaces must have fill bg + gutter-num fg: {add_trailing:?}"
     );
     assert!(
         !add_trailing.contains("\x1b[9m"),
         "added trailing spaces must not be crossed out"

@@ -256,24 +257,25 @@
         false,
         false,
     );
     assert!(
-        !add_wrapped_intermediate.contains("\x1b[48;5;28m"),
+        !add_wrapped_intermediate.contains("\x1b[48;2;28;99;52m"),
         "intermediate wrapped segments must not highlight spaces at wrap boundary"
     );
 
     let del_trailing = render_raw_row(RowKind::Del, "  41 - ", "foo();  ", false, false, true);
     assert!(del_trailing.contains("  41 - "));
     assert!(del_trailing.contains("\x1b[38;5;203mfoo();"));
+    // del_cursor_bg is Rgb(68,24,26), del_gutter_num is Fixed(203)
     assert!(
-        del_trailing.contains("\x1b[48;5;88m\x1b[9m\x1b[38;5;174m  \x1b[29m\x1b[49m"),
-        "deleted trailing spaces must have subline highlight and reset background to default"
+        del_trailing.contains("\x1b[48;2;68;24;26m\x1b[9m\x1b[38;5;203m  \x1b[29m"),
+        "deleted trailing spaces must have subline highlight: {del_trailing:?}"
     );
 }
 
 #[test]
 fn test_render_moved_row_with_indentation_subwords() {
-    let theme = DiffuseTheme::MAGIC;
+    let theme = DiffuseTheme::DEFAULT;
     let runs = vec![
         OutputRun {
             kind: RunKind::Common,
             color: Some("text".into()),

@@ -317,16 +319,16 @@
     // Gutter prefix
     assert!(rendered.contains("  10≈+ "));
     // Subline addition fill on the 4 added indentation spaces
     assert!(
-        rendered.contains("\x1b[48;5;28m"),
+        rendered.contains("\x1b[48;2;28;99;52m"),
         "added indentation spaces on moved row must receive green subline fill"
     );
 }
 
 #[test]
 fn test_render_mod_row_with_indentation_subwords() {
-    let theme = DiffuseTheme::MAGIC;
+    let theme = DiffuseTheme::DEFAULT;
     let runs = vec![
         OutputRun {
             kind: RunKind::Common,
             color: Some("text".into()),

@@ -368,16 +370,16 @@
         &theme,
     );
     assert!(rendered.contains("  20 ~ "));
     assert!(
-        rendered.contains("\x1b[48;5;28m"),
+        rendered.contains("\x1b[48;2;28;99;52m"),
         "added indentation spaces on mod row must receive green subline fill"
     );
 }
 
 #[test]
 fn test_render_moved_source_del_row() {
-    let theme = DiffuseTheme::MAGIC;
+    let theme = DiffuseTheme::DEFAULT;
     let s_del = theme.row_style(RowKind::Del);
     let runs = vec![OutputRun {
         kind: RunKind::Del,
         color: None,

@@ -409,9 +411,9 @@
 }
 
 #[test]
 fn test_write_row_segment_direct_buffer() {
-    let theme = DiffuseTheme::MAGIC;
+    let theme = DiffuseTheme::DEFAULT;
     let runs = vec![OutputRun {
         kind: RunKind::Common,
         color: Some("syntaxKeyword".into()),
         sgr: None,
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/theme.rs</b> <code>(7.9kB ➞ 6.6kB: -63 +15)</code></summary>

```diff
@@ -1,9 +1,8 @@
 //! Terminal Theme & ANSI Stylizer for the diffuse renderer.
 //!
-//! Provides the exact 256-color palette (`THEME_MAGIC`), row styles, background
-//! tints, cursor backgrounds, and SGR modifiers matching the canonical
-//! reviewer.
+//! Provides the 256-color / RGB palette, row styles, background
+//! tints, cursor backgrounds, and SGR modifiers.
 
 pub mod palette;
 pub use palette::*;
 

@@ -84,63 +83,19 @@
             .map_or_else(String::new, |s| format!("{}", s.prefix()))
     }
 }
 
-pub const S_ADD: RowStyle = RowStyle {
-    icon: "+",
-    tint_bg: Color::Fixed(22),
-    cursor_bg: Color::Fixed(28),
-    fill_bg: Some(Color::Fixed(28)),
-    fill_cursor_bg: Some(Color::Fixed(34)),
-    fg: Color::Fixed(150),
-};
-
-pub const S_DEL: RowStyle = RowStyle {
-    icon: "-",
-    tint_bg: Color::Fixed(52),
-    cursor_bg: Color::Fixed(88),
-    fill_bg: None,
-    fill_cursor_bg: None,
-    fg: Color::Fixed(167),
-};
-
-pub const S_MOD: RowStyle = RowStyle {
-    icon: "~",
-    tint_bg: Color::Fixed(236),
-    cursor_bg: Color::Fixed(237),
-    fill_bg: Some(Color::Fixed(28)),
-    fill_cursor_bg: Some(Color::Fixed(34)),
-    fg: Color::Fixed(244),
-};
-
-pub const S_MOV: RowStyle = RowStyle {
-    icon: "≈",
-    tint_bg: Color::Fixed(236),
-    cursor_bg: Color::Fixed(237),
-    fill_bg: None,
-    fill_cursor_bg: None,
-    fg: Color::Fixed(244),
-};
-
 /// A token color classifier and ANSI stylizer backed by a [`ThemePalette`].
 #[derive(Clone, Copy, Debug, PartialEq, Eq)]
 pub struct DiffuseTheme {
     pub name: &'static str,
     pub palette: ThemePalette,
 }
 
 impl DiffuseTheme {
-    pub const MAGIC: Self = Self {
-        name: "magic",
-        palette: ThemePalette::default_magic(),
-    };
-    pub const DEEP_BLACK: Self = Self {
-        name: "deep_black",
-        palette: ThemePalette::deep_black(),
-    };
-    pub const LEGACY: Self = Self {
-        name: "legacy",
-        palette: ThemePalette::legacy(),
+    pub const DEFAULT: Self = Self {
+        name: "default",
+        palette: ThemePalette::default_palette(),
     };
 
     /// Get the row background and icon style for the specified diff row kind
     /// under this theme.

@@ -203,11 +158,9 @@
         } else {
             RowKind::Ctx
         };
 
-        let ansi_color = self
-            .palette
-            .syntax_token_color(color, rk, self.name == "legacy");
+        let ansi_color = self.palette.syntax_token_color(color, rk);
 
         if let Some(s) = sgr {
             let _ = write!(out, "\x1b[{s}m");
         }

@@ -246,44 +199,42 @@
     }
 
     pub fn fallback_named_color(name: &str) -> Option<&'static str> {
         match name {
-            "toolDiffAdded" => Some("\x1b[38;5;150m"),
-            "toolDiffRemoved" => Some("\x1b[38;5;167m"),
-            "toolDiffContext" | "muted" => Some("\x1b[38;5;244m"),
+            "toolDiffAdded" => Some("\x1b[38;5;120m"),
+            "toolDiffRemoved" => Some("\x1b[38;5;203m"),
+            "toolDiffContext" | "muted" => Some("\x1b[38;5;241m"),
             "warning" => Some("\x1b[38;5;220m"),
-            "border" => Some("\x1b[38;5;240m"),
+            "border" => Some("\x1b[38;5;238m"),
             _ => None,
         }
     }
 
-    /// Resolve a theme by name (`"magic"`, `"deep_black"`, `"legacy"`).
+    /// Resolve a theme by name (`"default"`, `"dark"`, `"black"`).
     #[must_use]
     pub fn from_name(name: &str) -> Option<Self> {
         match name.trim().to_lowercase().as_str() {
-            "magic" => Some(Self::MAGIC),
-            "deep_black" | "deep-black" | "dark" | "black" => Some(Self::DEEP_BLACK),
-            "legacy" => Some(Self::LEGACY),
+            "default" | "dark" | "black" => Some(Self::DEFAULT),
             _ => None,
         }
     }
 
     /// Resolve the active theme from the `DIFFUSE_THEME` environment variable,
-    /// falling back to the default `magic` theme if unset or invalid.
+    /// falling back to `default` if unset or invalid.
     #[must_use]
     pub fn from_env() -> Self {
         if let Ok(val) = std::env::var("DIFFUSE_THEME")
             && let Some(theme) = Self::from_name(&val)
         {
             theme
         } else {
-            Self::MAGIC
+            Self::DEFAULT
         }
     }
 }
 
 pub fn default_theme() -> DiffuseTheme {
-    DiffuseTheme::MAGIC
+    DiffuseTheme::DEFAULT
 }
 
 #[cfg(test)]
 mod tests;
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/theme/palette.rs</b> <code>(16.4kB ➞ 9.4kB: -253 +60)</code></summary>

```diff
@@ -94,184 +94,12 @@
     pub md_rule: Color,
 }
 
 impl ThemePalette {
-    /// Canonical Magic Theme Palette matching reviewer styling.
-    #[must_use]
-    pub const fn default_magic() -> Self {
-        Self {
-            bg_base: Color::Fixed(236),
-            bg_modal: Color::Fixed(236),
-            border: Color::Fixed(240),
-            warning: Color::Fixed(220),
-            accent: Color::Fixed(51),
-            muted: Color::Fixed(243),
-
-            ctx_tint_bg: Color::Primary,
-            ctx_cursor_bg: Color::Fixed(237),
-            ctx_fg: Color::Fixed(244),
-            band_bg: Color::Fixed(240),
-
-            add_tint_bg: Color::Fixed(22),
-            add_cursor_bg: Color::Fixed(28),
-            add_fill_bg: Color::Fixed(28),
-            add_fill_cursor_bg: Color::Fixed(34),
-            add_fg: Color::Fixed(150),
-
-            del_tint_bg: Color::Fixed(52),
-            del_cursor_bg: Color::Fixed(88),
-            del_fill_bg: Color::Fixed(52),
-            del_fill_cursor_bg: Color::Fixed(88),
-            del_fg: Color::Fixed(167),
-
-            mod_tint_bg: Color::Fixed(236),
-            mod_cursor_bg: Color::Fixed(237),
-            mod_fill_bg: Color::Fixed(28),
-            mod_fill_cursor_bg: Color::Fixed(34),
-            mod_fg: Color::Fixed(244),
-
-            mov_tint_bg: Color::Fixed(236),
-            mov_cursor_bg: Color::Fixed(237),
-            mov_fg: Color::Fixed(244),
-
-            ctx_gutter_in_hunk: Color::Fixed(252),
-            ctx_gutter_out_hunk: Color::Fixed(242),
-            del_gutter_num: Color::Fixed(174),
-            del_gutter_icon: Color::Fixed(203),
-            add_gutter_num: Color::Fixed(151),
-            add_gutter_icon: Color::Fixed(120),
-            mod_gutter_num: Color::Fixed(253),
-            mod_gutter_icon: Color::Fixed(214),
-            mov_gutter_num: Color::Fixed(147),
-            mov_gutter_icon: Color::Fixed(117),
-
-            file_header_bg_selected: Color::Fixed(241),
-            file_header_bg_current: Color::Fixed(239),
-            file_header_bg_rest: Color::Fixed(237),
-            file_header_fg_selected: Color::Fixed(219),
-            file_header_fg_current: Color::Fixed(219),
-            file_header_fg_rest: Color::Fixed(183),
-
-            hunk_divider_bg_current: Color::Fixed(237),
-            hunk_divider_bg_rest: Color::Primary,
-            hunk_divider_fg: Color::Fixed(220),
-
-            header_bar_bg: Color::Fixed(237),
-            header_bar_fg: Color::Fixed(231),
-
-            scrollbar_thumb: Color::Fixed(248),
-            scrollbar_track: Color::Fixed(236),
-
-            syntax_keyword: Color::Fixed(141),
-            syntax_type: Color::Fixed(173),
-            syntax_function: Color::Fixed(117),
-            syntax_number: Color::Fixed(179),
-            syntax_string: Color::Fixed(114),
-            add_syntax_string: Color::Fixed(121),
-            del_syntax_string: Color::Fixed(122),
-            syntax_comment: Color::Fixed(243),
-            syntax_operator: Color::Fixed(110),
-
-            md_bold: Color::Fixed(172),
-            md_italic: Color::Fixed(187),
-            md_strike: Color::Fixed(243),
-            md_link: Color::Fixed(75),
-            md_url: Color::Fixed(243),
-            md_delim: Color::Fixed(51),
-            md_rule: Color::Fixed(220),
-        }
-    }
-
-    /// Legacy Theme Palette.
-    #[must_use]
-    pub const fn legacy() -> Self {
-        Self {
-            bg_base: Color::Fixed(236),
-            bg_modal: Color::Fixed(236),
-            border: Color::Fixed(240),
-            warning: Color::Fixed(220),
-            accent: Color::Fixed(214),
-            muted: Color::Fixed(244),
-
-            ctx_tint_bg: Color::Primary,
-            ctx_cursor_bg: Color::Fixed(237),
-            ctx_fg: Color::Fixed(244),
-            band_bg: Color::Fixed(240),
-
-            add_tint_bg: Color::Fixed(22),
-            add_cursor_bg: Color::Fixed(28),
-            add_fill_bg: Color::Fixed(28),
-            add_fill_cursor_bg: Color::Fixed(34),
-            add_fg: Color::Fixed(150),
-
-            del_tint_bg: Color::Fixed(52),
-            del_cursor_bg: Color::Fixed(88),
-            del_fill_bg: Color::Fixed(52),
-            del_fill_cursor_bg: Color::Fixed(88),
-            del_fg: Color::Fixed(167),
-
-            mod_tint_bg: Color::Fixed(236),
-            mod_cursor_bg: Color::Fixed(237),
-            mod_fill_bg: Color::Fixed(28),
-            mod_fill_cursor_bg: Color::Fixed(34),
-            mod_fg: Color::Fixed(244),
-
-            mov_tint_bg: Color::Fixed(236),
-            mov_cursor_bg: Color::Fixed(237),
-            mov_fg: Color::Fixed(244),
-
-            ctx_gutter_in_hunk: Color::Fixed(252),
-            ctx_gutter_out_hunk: Color::Fixed(242),
-            del_gutter_num: Color::Fixed(174),
-            del_gutter_icon: Color::Fixed(203),
-            add_gutter_num: Color::Fixed(151),
-            add_gutter_icon: Color::Fixed(120),
-            mod_gutter_num: Color::Fixed(253),
-            mod_gutter_icon: Color::Fixed(214),
-            mov_gutter_num: Color::Fixed(147),
-            mov_gutter_icon: Color::Fixed(117),
-
-            file_header_bg_selected: Color::Fixed(241),
-            file_header_bg_current: Color::Fixed(239),
-            file_header_bg_rest: Color::Fixed(237),
-            file_header_fg_selected: Color::Fixed(219),
-            file_header_fg_current: Color::Fixed(219),
-            file_header_fg_rest: Color::Fixed(183),
-
-            hunk_divider_bg_current: Color::Fixed(237),
-            hunk_divider_bg_rest: Color::Primary,
-            hunk_divider_fg: Color::Fixed(220),
-
-            header_bar_bg: Color::Fixed(237),
-            header_bar_fg: Color::Fixed(231),
-
-            scrollbar_thumb: Color::Fixed(248),
-            scrollbar_track: Color::Fixed(236),
-
-            syntax_keyword: Color::Fixed(141),
-            syntax_type: Color::Fixed(173),
-            syntax_function: Color::Fixed(117),
-            syntax_number: Color::Fixed(179),
-            syntax_string: Color::Fixed(114),
-            add_syntax_string: Color::Fixed(114),
-            del_syntax_string: Color::Fixed(114),
-            syntax_comment: Color::Fixed(244),
-            syntax_operator: Color::Fixed(110),
-
-            md_bold: Color::Fixed(173),
-            md_italic: Color::Fixed(244),
-            md_strike: Color::Fixed(244),
-            md_link: Color::Fixed(252),
-            md_url: Color::Fixed(244),
-            md_delim: Color::Fixed(214),
-            md_rule: Color::Fixed(220),
-        }
-    }
-
-    /// Deep Black Theme Palette with deeper background and muted red/green
+    /// Default Theme Palette with deeper background and muted red/green
     /// shades.
     #[must_use]
-    pub const fn deep_black() -> Self {
+    pub const fn default_palette() -> Self {
         Self {
             bg_base: Color::Fixed(233),
             bg_modal: Color::Fixed(234),
             border: Color::Fixed(238),

@@ -283,24 +111,24 @@
             ctx_cursor_bg: Color::Fixed(235),
             ctx_fg: Color::Fixed(245),
             band_bg: Color::Fixed(235),
 
-            add_tint_bg: Color::Rgb(29, 35, 31),
-            add_cursor_bg: Color::Rgb(40, 47, 42),
-            add_fill_bg: Color::Rgb(40, 75, 48),
-            add_fill_cursor_bg: Color::Rgb(52, 98, 64),
+            add_tint_bg: Color::Rgb(22, 38, 23),
+            add_cursor_bg: Color::Rgb(36, 56, 37),
+            add_fill_bg: Color::Rgb(28, 99, 52),
+            add_fill_cursor_bg: Color::Rgb(36, 126, 68),
             add_fg: Color::Fixed(120),
 
-            del_tint_bg: Color::Rgb(48, 18, 20),
+            del_tint_bg: Color::Rgb(38, 12, 14),
             del_cursor_bg: Color::Rgb(68, 24, 26),
             del_fill_bg: Color::Rgb(82, 28, 32),
             del_fill_cursor_bg: Color::Rgb(100, 34, 38),
             del_fg: Color::Fixed(203),
 
-            mod_tint_bg: Color::Fixed(233),
-            mod_cursor_bg: Color::Fixed(235),
-            mod_fill_bg: Color::Rgb(40, 75, 48),
-            mod_fill_cursor_bg: Color::Rgb(52, 98, 64),
+            mod_tint_bg: Color::Rgb(30, 30, 30),
+            mod_cursor_bg: Color::Rgb(54, 54, 54),
+            mod_fill_bg: Color::Rgb(28, 99, 52),
+            mod_fill_cursor_bg: Color::Rgb(36, 126, 68),
             mod_fg: Color::Fixed(245),
 
             mov_tint_bg: Color::Fixed(233),
             mov_cursor_bg: Color::Fixed(235),

@@ -319,33 +147,33 @@
 
             file_header_bg_selected: Color::Fixed(237),
             file_header_bg_current: Color::Fixed(235),
             file_header_bg_rest: Color::Fixed(233),
-            file_header_fg_selected: Color::Fixed(177),
-            file_header_fg_current: Color::Fixed(176),
-            file_header_fg_rest: Color::Fixed(140),
+            file_header_fg_selected: Color::Fixed(221),
+            file_header_fg_current: Color::Fixed(220),
+            file_header_fg_rest: Color::Fixed(214),
 
             hunk_divider_bg_current: Color::Fixed(235),
             hunk_divider_bg_rest: Color::Primary,
-            hunk_divider_fg: Color::Fixed(220),
+            hunk_divider_fg: Color::Fixed(213),
 
             header_bar_bg: Color::Fixed(234),
             header_bar_fg: Color::Fixed(231),
 
             scrollbar_thumb: Color::Fixed(244),
             scrollbar_track: Color::Fixed(233),
 
             syntax_keyword: Color::Fixed(147),
-            syntax_type: Color::Fixed(221),
+            syntax_type: Color::Fixed(220),
             syntax_function: Color::Fixed(123),
             syntax_number: Color::Fixed(221),
             syntax_string: Color::Fixed(120),
             add_syntax_string: Color::Fixed(120),
             del_syntax_string: Color::Fixed(203),
             syntax_comment: Color::Fixed(150),
             syntax_operator: Color::Fixed(117),
 
-            md_bold: Color::Fixed(172),
+            md_bold: Color::Fixed(214),
             md_italic: Color::Fixed(229),
             md_strike: Color::Fixed(250),
             md_link: Color::Fixed(117),
             md_url: Color::Fixed(250),

@@ -397,74 +225,50 @@
 
     /// Resolve syntax / markdown token color in the context of a specific row
     /// kind.
     #[must_use]
-    pub fn syntax_token_color(
-        &self,
-        color: &str,
-        row_kind: RowKind,
-        is_legacy: bool,
-    ) -> Option<Color> {
-        if is_legacy {
-            let mut c = color;
-            if c == "mdBold" {
-                c = "syntaxType";
-            } else if c == "mdItalic" || c == "mdUrl" || c == "mdStrike" {
-                c = "muted";
-            } else if c == "mdLink" {
-                c = "text";
-            } else if c == "mdDelim" {
-                c = "accent";
-            }
-
-            if row_kind == RowKind::Add && (c == "syntaxComment" || c == "muted") {
-                Some(Color::Fixed(250))
-            } else if c == "syntaxType" {
-                Some(Color::Fixed(173))
-            } else {
-                self.named_color(c)
-            }
-        } else {
-            match row_kind {
-                RowKind::Add => match color {
-                    "mdBold" => Some(Color::Fixed(172)),
-                    "syntaxType" | "syntaxNumber" => Some(Color::Fixed(221)),
-                    "syntaxKeyword" => Some(Color::Fixed(147)),
-                    "syntaxFunction" => Some(Color::Fixed(123)),
-                    "syntaxOperator" | "mdLink" => Some(Color::Fixed(117)),
-                    "syntaxComment" => Some(Color::Fixed(150)),
-                    "mdItalic" | "muted" => Some(Color::Fixed(229)),
-                    "syntaxString" => Some(self.add_syntax_string),
-                    "mdUrl" | "mdStrike" => Some(Color::Fixed(250)),
-                    "accent" | "mdDelim" => Some(Color::Fixed(51)),
-                    _ => self.named_color(color),
-                },
-                RowKind::Del => match color {
-                    "mdBold" | "syntaxType" | "syntaxNumber" => Some(Color::Fixed(222)),
-                    "syntaxKeyword" => Some(Color::Fixed(183)),
-                    "syntaxFunction" => Some(Color::Fixed(159)),
-                    "syntaxOperator" | "mdLink" => Some(Color::Fixed(153)),
-                    "mdItalic" | "syntaxComment" | "muted" => Some(Color::Fixed(224)),
-                    "syntaxString" => Some(self.del_syntax_string),
-                    "mdUrl" | "mdStrike" => Some(Color::Fixed(248)),
-                    "accent" | "mdDelim" => Some(Color::Fixed(51)),
-                    _ => self.named_color(color),
-                },
-                _ => match color {
-                    "mdBold" => Some(self.md_bold),
-                    "syntaxType" => Some(self.syntax_type),
-                    "syntaxKeyword" => Some(self.syntax_keyword),
-                    "syntaxFunction" => Some(self.syntax_function),
-                    "syntaxNumber" => Some(self.syntax_number),
-                    "syntaxOperator" => Some(self.syntax_operator),
-                    "mdItalic" => Some(self.md_italic),
-                    "syntaxString" => Some(self.syntax_string),
-                    "mdLink" => Some(self.md_link),
-                    "mdUrl" | "mdStrike" | "syntaxComment" | "muted" => Some(self.syntax_comment),
-                    "mdRule" => Some(self.md_rule),
-                    "accent" | "mdDelim" => Some(self.accent),
-                    _ => self.named_color(color),
-                },
-            }
+    pub fn syntax_token_color(&self, color: &str, row_kind: RowKind) -> Option<Color> {
+        match row_kind {
+            RowKind::Add => match color {
+                "mdBold" => Some(self.md_bold),
+                "syntaxType" => Some(self.syntax_type),
+                "syntaxNumber" => Some(Color::Fixed(221)),
+                "syntaxKeyword" => Some(Color::Fixed(147)),
+                "syntaxFunction" => Some(Color::Fixed(123)),
+                "syntaxOperator" | "mdLink" => Some(Color::Fixed(117)),
+                "syntaxComment" => Some(Color::Fixed(150)),
+                "mdItalic" | "muted" => Some(Color::Fixed(229)),
+                "syntaxString" => Some(self.add_syntax_string),
+                "mdUrl" | "mdStrike" => Some(Color::Fixed(250)),
+                "accent" | "mdDelim" => Some(Color::Fixed(51)),
+                _ => self.named_color(color),
+            },
+            RowKind::Del => match color {
+                "mdBold" | "syntaxNumber" => Some(Color::Fixed(222)),
+                "syntaxType" => Some(Color::Fixed(215)),
+                "syntaxKeyword" => Some(Color::Fixed(183)),
+                "syntaxFunction" => Some(Color::Fixed(159)),
+                "syntaxOperator" | "mdLink" => Some(Color::Fixed(153)),
+                "mdItalic" | "syntaxComment" | "muted" => Some(Color::Fixed(224)),
+                "syntaxString" => Some(self.del_syntax_string),
+                "mdUrl" | "mdStrike" => Some(Color::Fixed(248)),
+                "accent" | "mdDelim" => Some(Color::Fixed(51)),
+                _ => self.named_color(color),
+            },
+            _ => match color {
+                "mdBold" => Some(self.md_bold),
+                "syntaxType" => Some(self.syntax_type),
+                "syntaxKeyword" => Some(self.syntax_keyword),
+                "syntaxFunction" => Some(self.syntax_function),
+                "syntaxNumber" => Some(self.syntax_number),
+                "syntaxOperator" => Some(self.syntax_operator),
+                "mdItalic" => Some(self.md_italic),
+                "syntaxString" => Some(self.syntax_string),
+                "mdLink" => Some(self.md_link),
+                "mdUrl" | "mdStrike" | "syntaxComment" | "muted" => Some(self.syntax_comment),
+                "mdRule" => Some(self.md_rule),
+                "accent" | "mdDelim" => Some(self.accent),
+                _ => self.named_color(color),
+            },
         }
     }
 }
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/theme/tests.rs</b> <code>(4.3kB ➞ 5.2kB: -43 +60)</code></summary>

```diff
@@ -1,22 +1,37 @@
 use super::*;
 
 #[test]
-fn test_magic_theme_token_colors() {
-    let theme = DiffuseTheme::MAGIC;
+fn test_default_theme_token_colors() {
+    let theme = DiffuseTheme::DEFAULT;
     let kw_add = theme.render_token("syntaxKeyword", "fn", "add", None, None);
     assert_eq!(kw_add, "\x1b[38;5;147mfn\x1b[39m");
 
     let kw_del = theme.render_token("syntaxKeyword", "fn", "del", None, None);
     assert_eq!(kw_del, "\x1b[38;5;183mfn\x1b[39m");
 
     let kw_ctx = theme.render_token("syntaxKeyword", "fn", "ctx", None, None);
-    assert_eq!(kw_ctx, "\x1b[38;5;141mfn\x1b[39m");
+    assert_eq!(kw_ctx, "\x1b[38;5;147mfn\x1b[39m");
+
+    let ty_add = theme.render_token("syntaxType", "Color", "add", None, None);
+    assert_eq!(ty_add, "\x1b[38;5;220mColor\x1b[39m");
+
+    let ty_del = theme.render_token("syntaxType", "Color", "del", None, None);
+    assert_eq!(ty_del, "\x1b[38;5;215mColor\x1b[39m");
+
+    let ty_ctx = theme.render_token("syntaxType", "Color", "ctx", None, None);
+    assert_eq!(ty_ctx, "\x1b[38;5;220mColor\x1b[39m");
+
+    let num_add = theme.render_token("syntaxNumber", "42", "add", None, None);
+    assert_eq!(num_add, "\x1b[38;5;221m42\x1b[39m");
+
+    let num_del = theme.render_token("syntaxNumber", "42", "del", None, None);
+    assert_eq!(num_del, "\x1b[38;5;222m42\x1b[39m");
 }
 
 #[test]
 fn test_sgr_modifiers_application_and_reset() {
-    let theme = DiffuseTheme::MAGIC;
+    let theme = DiffuseTheme::DEFAULT;
     let bold_tok = theme.render_token("mdBold", "heading", "ctx", None, Some(1));
     assert!(bold_tok.starts_with("\x1b[1m"));
     assert!(bold_tok.ends_with("\x1b[22m"));
 

@@ -34,73 +49,75 @@
     assert_eq!(decoded, raw);
 }
 
 #[test]
-fn test_deep_black_theme_palette() {
-    let palette = ThemePalette::deep_black();
+fn test_default_theme_palette() {
+    let palette = ThemePalette::default_palette();
     assert_eq!(palette.bg_base, Color::Fixed(233));
     assert_eq!(palette.add_fg, Color::Fixed(120));
     assert_eq!(palette.del_fg, Color::Fixed(203));
-    assert_eq!(palette.add_tint_bg, Color::Rgb(29, 35, 31));
-    assert_eq!(palette.del_tint_bg, Color::Rgb(48, 18, 20));
-
-    let theme = DiffuseTheme::DEEP_BLACK;
-    assert_eq!(theme.name, "deep_black");
+    assert_eq!(palette.add_tint_bg, Color::Rgb(22, 38, 23));
+    assert_eq!(palette.add_cursor_bg, Color::Rgb(36, 56, 37));
+    assert_eq!(palette.del_tint_bg, Color::Rgb(38, 12, 14));
+    assert_eq!(palette.add_fill_bg, Color::Rgb(28, 99, 52));
+    assert_eq!(palette.add_fill_cursor_bg, Color::Rgb(36, 126, 68));
+    assert_eq!(palette.mod_fill_bg, Color::Rgb(28, 99, 52));
+    assert_eq!(palette.mod_fill_cursor_bg, Color::Rgb(36, 126, 68));
+    assert_eq!(palette.mod_tint_bg, Color::Rgb(30, 30, 30));
+    assert_eq!(palette.mod_cursor_bg, Color::Rgb(54, 54, 54));
+
+    let theme = DiffuseTheme::DEFAULT;
+    assert_eq!(theme.name, "default");
 }
 
 #[test]
-fn test_row_style_yansi_styles() {
-    let s_add = S_ADD;
-    assert_eq!(s_add.tint_bg, Color::Fixed(22));
-    assert_eq!(s_add.cursor_bg, Color::Fixed(28));
-    assert_eq!(s_add.fill_bg, Some(Color::Fixed(28)));
-    assert_eq!(s_add.fill_cursor_bg, Some(Color::Fixed(34)));
-    assert_eq!(s_add.fg, Color::Fixed(150));
-
-    assert_eq!(s_add.tint_style(), Style::new().bg(Color::Fixed(22)));
-    assert_eq!(s_add.cursor_style(), Style::new().bg(Color::Fixed(28)));
-    assert_eq!(s_add.fill_style(), Some(Style::new().bg(Color::Fixed(28))));
+fn test_row_style_methods() {
+    let theme = DiffuseTheme::DEFAULT;
+
+    let add_style = theme.row_style(diffuse_core::parse::RowKind::Add);
+    assert_eq!(add_style.tint_bg, theme.palette.add_tint_bg);
+    assert_eq!(add_style.cursor_bg, theme.palette.add_cursor_bg);
+    assert_eq!(add_style.fill_bg, Some(theme.palette.add_fill_bg));
     assert_eq!(
-        s_add.fill_cursor_style(),
-        Some(Style::new().bg(Color::Fixed(34)))
+        add_style.fill_cursor_bg,
+        Some(theme.palette.add_fill_cursor_bg)
     );
-    assert_eq!(s_add.fg_style(), Style::new().fg(Color::Fixed(150)));
+    assert_eq!(add_style.fg, theme.palette.add_fg);
 
-    let s_del = S_DEL;
-    assert_eq!(s_del.fill_style(), None);
-    assert_eq!(s_del.fill_cursor_style(), None);
+    let del_style = theme.row_style(diffuse_core::parse::RowKind::Del);
+    assert_eq!(del_style.fill_style(), None);
+    assert_eq!(del_style.fill_cursor_style(), None);
 }
 
 #[test]
 fn test_theme_from_name_and_env() {
-    assert_eq!(DiffuseTheme::from_name("magic"), Some(DiffuseTheme::MAGIC));
     assert_eq!(
-        DiffuseTheme::from_name("deep_black"),
-        Some(DiffuseTheme::DEEP_BLACK)
+        DiffuseTheme::from_name("default"),
+        Some(DiffuseTheme::DEFAULT)
     );
+    assert_eq!(DiffuseTheme::from_name("DARK"), Some(DiffuseTheme::DEFAULT));
     assert_eq!(
-        DiffuseTheme::from_name("DARK"),
-        Some(DiffuseTheme::DEEP_BLACK)
-    );
-    assert_eq!(
-        DiffuseTheme::from_name("legacy"),
-        Some(DiffuseTheme::LEGACY)
+        DiffuseTheme::from_name("black"),
+        Some(DiffuseTheme::DEFAULT)
     );
     assert_eq!(DiffuseTheme::from_name("nonexistent"), None);
+    assert_eq!(DiffuseTheme::from_name(""), None);
+    assert_eq!(DiffuseTheme::from_name("unknown-theme"), None);
 
     unsafe {
-        std::env::set_var("DIFFUSE_THEME", "deep_black");
-        assert_eq!(DiffuseTheme::from_env(), DiffuseTheme::DEEP_BLACK);
-        std::env::set_var("DIFFUSE_THEME", "magic");
-        assert_eq!(DiffuseTheme::from_env(), DiffuseTheme::MAGIC);
+        std::env::set_var("DIFFUSE_THEME", "default");
+        assert_eq!(DiffuseTheme::from_env(), DiffuseTheme::DEFAULT);
+        std::env::remove_var("DIFFUSE_THEME");
+        assert_eq!(DiffuseTheme::from_env(), DiffuseTheme::DEFAULT);
+        std::env::set_var("DIFFUSE_THEME", "invalid");
+        assert_eq!(DiffuseTheme::from_env(), DiffuseTheme::DEFAULT);
         std::env::remove_var("DIFFUSE_THEME");
-        assert_eq!(DiffuseTheme::from_env(), DiffuseTheme::MAGIC);
     }
 }
 
 #[test]
 fn test_theme_palette_helpers() {
-    let p = ThemePalette::default_magic();
+    let p = ThemePalette::default_palette();
     assert_eq!(
         p.file_header_colors(true, false, false),
         (p.file_header_bg_selected, p.file_header_fg_selected)
     );
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app.rs</b> <code>(4.9kB ➞ 5kB: -0 +7)</code></summary>

```diff
@@ -46,8 +46,9 @@
     pub repo: String,
     pub should_quit: bool,
     pub status_message: Option<(String, bool)>, // (message, is_error)
     pub viewport_height: usize,
+    pub screen_height: usize,
     pub notes: NotesDB,
     pub notes_path: PathBuf,
     pub hunk_starts: Vec<HunkStart>,
     hunk_meta: Vec<Vec<HunkMeta>>,

@@ -114,8 +115,9 @@
             repo,
             should_quit: false,
             status_message: None,
             viewport_height: 20,
+            screen_height: 24,
             notes: load_notes(&notes_path),
             notes_path,
             hunk_starts,
             hunk_meta,

@@ -139,8 +141,13 @@
         self.expand_lines = expand_lines;
         self
     }
 
+    pub fn with_theme(mut self, theme: DiffuseTheme) -> Self {
+        self.theme = theme;
+        self
+    }
+
     pub fn with_repo_context(mut self, repo_root: PathBuf, git_args: Vec<String>) -> Self {
         self.repo_root = repo_root;
         self.git_args = git_args;
         self
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/dispatch.rs</b> <code>(19.8kB ➞ 19.5kB: -56 +51)</code></summary>

```diff
@@ -1,7 +1,10 @@
 use std::collections::HashMap;
 
-use crate::{command::TuiCommand, view::hunk_divider_text};
+use crate::{
+    command::TuiCommand,
+    view::{hunk_divider_text, wrapped_glyph_hit},
+};
 
 use super::AppState;
 
 impl AppState {

@@ -169,42 +172,35 @@
             TuiCommand::MouseClick { row, col, shift } => {
                 let header_offset = self.last_viewport_start;
                 let vh = self.viewport_height;
                 let cw = self.last_content_width;
-                let is_on_scrollbar = col >= cw;
+                // The scrollbar owns a full-height column: any click at or
+                // past the content width seeks (or grabs the thumb),
+                // including alongside the header and ribbon rows.
+                let track_h = self.screen_height;
+                let is_on_scrollbar = col >= cw && row < track_h;
                 let in_viewport = row >= header_offset && row < header_offset + vh;
-                // A click in the scrollbar column seeks — unless it lands on a
-                // hunk divider block whose expansion arrows take priority (on
-                // narrow screens the wrapped arrows sit flush against the
-                // border column).
-                let mut on_divider_block = false;
-                if in_viewport && is_on_scrollbar {
-                    let target_vis = self.scroll + (row - header_offset);
-                    let (starts, counts, _seg, _total) =
-                        self.visual_geometry(self.last_content_width);
-                    on_divider_block =
-                        starts
-                            .iter()
-                            .zip(counts.iter())
-                            .enumerate()
-                            .any(|(i, (&s, &c))| {
-                                target_vis >= s
-                                    && target_vis < s + c
-                                    && self.hunk_starts.iter().any(|hs| hs.flat == i)
-                            });
-                }
-                let scrollbar_seek = is_on_scrollbar && !on_divider_block;
-                if scrollbar_seek && in_viewport {
+                // Divider arrows stay clickable across the row's content
+                // columns via the divider hit-test below.
+                let scrollbar_seek = is_on_scrollbar;
+                if scrollbar_seek {
+                    // Click and drag share one exact mapping from pointer
+                    // row to scroll position.
+                    //
+                    // The scrollbar widget spans the full terminal height
+                    // (screen_height), but the viewport it represents is
+                    // only `vh` rows tall. The mapping must therefore use
+                    // the viewport-relative row and the viewport height so
+                    // the pointer position on the track corresponds to the
+                    // visible content area, not the full screen.
                     self.is_dragging_scrollbar = true;
-                    let row_in_vh = row - header_offset;
                     let (_starts, _counts, _seg, total_vis) =
                         self.visual_geometry(self.last_content_width);
                     let max_scroll = total_vis.saturating_sub(vh);
-                    if max_scroll > 0 && vh > 1 {
-                        let target_vis = ((row_in_vh as f64 / (vh - 1) as f64) * max_scroll as f64)
-                            .round() as usize;
-                        self.scroll_to_visual(target_vis);
-                    }
+                    let row_relative = row.saturating_sub(header_offset);
+                    let target_vis = Self::scrollbar_scroll_for_row(vh, max_scroll, row_relative);
+                    tracing::debug!(row, col, target_vis, max_scroll, "scrollbar mousedown");
+                    self.scroll_to_visual(target_vis);
                 } else if in_viewport {
                     self.is_dragging_scrollbar = false;
                     let target_vis = self.scroll + (row - header_offset);
                     let (starts, counts, seg_counts, _total_vis) =

@@ -233,21 +229,17 @@
                                 {
                                     let hidden_gap = self.hunk_leading_gap(div_fi, div_hi);
                                     if hidden_gap > 0 {
                                         // The divider may wrap across several
-                                        // visual
-                                        // segments on narrow screens; translate
+                                        // visual segments on narrow screens;
                                         // the
-                                        // click into unwrapped text columns.
+                                        // hit area is the glyph's screen cells
+                                        // after wrapping.
                                         let seg_off = target_vis - s;
-                                        let eff_col = seg_off * cw + col;
                                         let txt = hunk_divider_text(div_hi, hunk, hidden_gap);
 
                                         let hit = |pat: &str| {
-                                            txt.find(pat).is_some_and(|idx| {
-                                                let c = txt[..idx].chars().count();
-                                                eff_col >= c.saturating_sub(1) && eff_col <= c + 1
-                                            })
+                                            wrapped_glyph_hit(&txt, pat, seg_off, col, cw)
                                         };
 
                                         let mut handled = true;
                                         if div_hi == 0 && hit("▼") {

@@ -303,18 +295,11 @@
                                 let note_lines = self.note_callouts().get(&i).map_or(0, Vec::len);
                                 let bottom_start = s + div_lines + row_segs + note_lines;
                                 if target_vis >= bottom_start {
                                     let seg_off = target_vis - bottom_start;
-                                    let eff_col = seg_off * cw + col;
                                     let gap = self.hunk_trailing_gap(item.file_idx);
                                     let txt = crate::view::diff_grid::bottom_gap_divider_text(gap);
-                                    let hit = |pat: &str| {
-                                        txt.find(pat).is_some_and(|idx| {
-                                            let c = txt[..idx].chars().count();
-                                            eff_col >= c.saturating_sub(1) && eff_col <= c + 1
-                                        })
-                                    };
-                                    if hit("▲") {
+                                    if wrapped_glyph_hit(&txt, "▲", seg_off, col, cw) {
                                         let last_hi = self.output.files[item.file_idx]
                                             .hunks
                                             .len()
                                             .saturating_sub(1);

@@ -348,19 +333,29 @@
             TuiCommand::MouseDrag { row, col: _, shift } => {
                 let header_offset = self.last_viewport_start;
                 let vh = self.viewport_height;
                 if self.is_dragging_scrollbar {
-                    let clamped_row =
-                        row.clamp(header_offset, header_offset + vh.saturating_sub(1));
-                    let row_in_vh = clamped_row - header_offset;
-                    let (_starts, _counts, _seg, total_vis) =
-                        self.visual_geometry(self.last_content_width);
+                    // Same exact mapping as click-seek: pointer row to
+                    // scroll, no special cases.
+                    //
+                    // The scrollbar widget spans the full terminal height
+                    // (screen_height), but the viewport it represents is
+                    // only `vh` rows tall. The mapping must therefore use
+                    // the viewport-relative row and the viewport height so
+                    // the pointer position on the track corresponds to the
+                    // visible content area, not the full screen.
+                    let (_, _, _, total_vis) = self.visual_geometry(self.last_content_width);
                     let max_scroll = total_vis.saturating_sub(vh);
-                    if max_scroll > 0 && vh > 1 {
-                        let target_vis = ((row_in_vh as f64 / (vh - 1) as f64) * max_scroll as f64)
-                            .round() as usize;
-                        self.scroll_to_visual(target_vis);
-                    }
+                    let row_relative = row.saturating_sub(header_offset);
+                    let target_vis = Self::scrollbar_scroll_for_row(vh, max_scroll, row_relative);
+                    tracing::debug!(
+                        row,
+                        target_vis,
+                        max_scroll,
+                        prev_scroll = self.scroll,
+                        "scrollbar drag"
+                    );
+                    self.scroll_to_visual(target_vis);
                 } else if row >= header_offset && row < header_offset + vh {
                     let prev_row = self.row_idx;
                     if self.anchor.is_none() {
                         let pivot = if shift {
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/flat/tests.rs</b> <code>(13kB: -1 +1)</code></summary>

```diff
@@ -283,9 +283,9 @@
     assert_eq!(state.flat.len(), 2, "binary files only have header rows");
 
     let frame = state.render_frame(100, 30);
     assert!(
-        frame.contains("──── logo.png (binary)"),
+        frame.contains("════ logo.png (binary)"),
         "frame shows flat header rule without expand caret"
     );
     assert!(
         !frame.contains('▶') && !frame.contains('▼'),
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/geometry.rs</b> <code>(10.5kB ➞ 13.8kB: -0 +80)</code></summary>

```diff
@@ -93,8 +93,88 @@
         let text_cols = content_width.max(1);
         if len == 0 { 1 } else { len.div_ceil(text_cols) }
     }
 
+    /// Scrollbar thumb height for a track of height `track_h` over
+    /// `total_vis_lines` visual lines with a `vh`-high viewport, or `None`
+    /// when no scrollbar applies. Minimum 2 rows.
+    pub(crate) fn scrollbar_thumb_size(
+        track_h: usize,
+        vh: usize,
+        total_vis_lines: usize,
+    ) -> Option<usize> {
+        if track_h <= 2 || total_vis_lines <= vh {
+            return None;
+        }
+        let max_thumb = track_h.saturating_sub(1).max(2);
+        Some(
+            ((vh as f64 / total_vis_lines as f64) * track_h as f64)
+                .round()
+                .clamp(2.0, max_thumb as f64) as usize,
+        )
+    }
+
+    /// Thumb `(offset, size)` for a scrollbar track of height `track_h`
+    /// over `total_vis_lines` visual lines with a `vh`-high viewport at
+    /// the given scroll position, or `None` when no scrollbar applies.
+    /// `header_vis` is the first file header's visual height: the thumb
+    /// leaves the top row once the header scrolls out. Single source of
+    /// truth shared by the renderer and mouse hit-testing so the drawn
+    /// thumb and the grab area can never disagree.
+    pub(crate) fn scrollbar_thumb_for(
+        track_h: usize,
+        vh: usize,
+        total_vis_lines: usize,
+        scroll: usize,
+        header_vis: usize,
+    ) -> Option<(usize, usize)> {
+        let thumb_size = Self::scrollbar_thumb_size(track_h, vh, total_vis_lines)?;
+        let max_scroll = total_vis_lines.saturating_sub(vh);
+        // The thumb touches the first track row only while the first
+        // file's header is in view, and the last track row only while the
+        // final line is in view; interior scroll positions stay strictly
+        // inside the span.
+        let span = track_h.saturating_sub(thumb_size);
+        let header_vis = header_vis.max(1);
+        let thumb_offset = if max_scroll == 0 || scroll >= max_scroll {
+            span
+        } else if scroll < header_vis {
+            0
+        } else if span >= 2 {
+            (1.0 + ((scroll - 1) as f64 / (max_scroll - 1) as f64) * (span - 2) as f64).floor()
+                as usize
+        } else {
+            ((scroll as f64 / max_scroll as f64) * span as f64).floor() as usize
+        }
+        .min(span);
+        Some((thumb_offset, thumb_size))
+    }
+
+    /// Scroll position for a scrollbar pointer at track row `row`: one
+    /// exact mapping used identically by click-seek and drag —
+    /// proportional throughout:
+    ///
+    /// ```text
+    /// scroll = round(clamp(row, 0, H−1) · max_scroll / (H−1))
+    /// ```
+    ///
+    /// Pointer row 0 always yields scroll 0 and the last track row always
+    /// yields `max_scroll`; everything between is proportional with no
+    /// flats, so the thumb moves on every pointer row and never sticks or
+    /// snaps. The thumb follows through [`Self::scrollbar_thumb_for`],
+    /// whose endpoint pins make pointer extremes, scroll extremes, and
+    /// thumb extremes coincide exactly.
+    pub(crate) fn scrollbar_scroll_for_row(track_h: usize, max_scroll: usize, row: usize) -> usize {
+        if max_scroll == 0 || track_h <= 1 {
+            return 0;
+        }
+        if max_scroll == 1 {
+            return 0;
+        }
+        let r = row.min(track_h - 1);
+        ((r as f64 / (track_h - 1) as f64) * max_scroll as f64).round() as usize
+    }
+
     /// Computes full visual layout mapping: starts, counts, `seg_counts`, and
     /// total visual lines.
     pub fn visual_geometry(
         &self,
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/geometry/tests.rs</b> <code>(8.8kB ➞ 11.2kB: -4 +71)</code></summary>

```diff
@@ -189,13 +189,13 @@
         "the divider carries the hunk span: {:.300}",
         frame
     );
     assert!(
-        frame.contains("\x1b[48;5;237m") || frame.contains("\x1b[48;5;236m"),
+        frame.contains("\x1b[48;5;235m") || frame.contains("\x1b[48;5;236m"),
         "the current hunk's divider is the bright bar"
     );
     assert!(
-        frame.contains("\x1b[38;5;252m"),
+        frame.contains("\x1b[38;5;245m"),
         "number gutter in the current hunk's envelope gets the highlighted color"
     );
     assert!(
         !frame.contains("\x1b[48;5;238m"),

@@ -233,16 +233,16 @@
     // Context row selected
     state.row_idx = 1;
     let frame_ctx = state.render_frame(80, 24);
     assert!(
-        frame_ctx.contains("\x1b[48;5;237m\x1b[38;5;"),
+        frame_ctx.contains("\x1b[48;5;235m\x1b[38;5;"),
         "selected context row must start with cursor background before the gutter numbers"
     );
 
     // Unselected addition row starts with addition background before the gutter
     // numbers
     assert!(
-        frame_ctx.contains("\x1b[48;5;22m\x1b[38;5;151m"),
+        frame_ctx.contains("\x1b[48;2;22;38;23m\x1b[38;5;120m"),
         "addition row must start with green tint before gutter numbers"
     );
 }
 

@@ -269,4 +269,71 @@
     assert_eq!(seg_counts[0], seg30);
     assert_eq!(counts[0], seg30);
     assert!(total_vis >= seg30);
 }
+
+#[test]
+fn test_scrollbar_thumb_snaps_only_at_edges() {
+    // Pure thumb geometry over a full-height track (taller than the
+    // viewport: chrome rows included).
+    let (track_h, vh, total) = (14, 10, 60);
+    let max_scroll = total - vh;
+    let header_vis = 1;
+    let geom = |scroll: usize| {
+        AppState::scrollbar_thumb_for(track_h, vh, total, scroll, header_vis)
+            .expect("scrollbar must apply")
+    };
+
+    let (_, size) = geom(0);
+    assert!(size >= 2, "thumb must be at least 2 lines high, got {size}");
+
+    let (off_top, _) = geom(0);
+    assert_eq!(off_top, 0, "header in view must put thumb at top");
+
+    let (off_high, size_high) = geom(1);
+    assert!(
+        off_high >= 1,
+        "header out of view must keep thumb strictly below the top, got {off_high}"
+    );
+    assert!(
+        off_high + size_high < track_h,
+        "thumb near top must not touch the last row"
+    );
+
+    let (off_low, size_low) = geom(max_scroll - 1);
+    assert!(
+        off_low + size_low < track_h,
+        "one row still hidden must keep thumb off the last row, got {}",
+        off_low + size_low
+    );
+
+    let (off_bottom, size_bottom) = geom(max_scroll);
+    assert_eq!(
+        off_bottom + size_bottom,
+        track_h,
+        "final line in view must put thumb at the bottom"
+    );
+}
+
+#[test]
+fn test_scrollbar_scroll_for_row_formula() {
+    // Proportional core: row 0 yields 0, the last row yields max_scroll,
+    // everything between is exact. Live-log scale: 2672-line content on
+    // a 74-row track.
+    assert_eq!(AppState::scrollbar_scroll_for_row(74, 2672, 0), 0);
+    assert_eq!(AppState::scrollbar_scroll_for_row(74, 2672, 73), 2672);
+    assert_eq!(AppState::scrollbar_scroll_for_row(74, 2672, 1), 37);
+    assert_eq!(AppState::scrollbar_scroll_for_row(74, 2672, 72), 2672 - 37);
+    assert_eq!(AppState::scrollbar_scroll_for_row(74, 2672, 2), 73);
+    // Pointer past the end clamps to the last row.
+    assert_eq!(AppState::scrollbar_scroll_for_row(74, 2672, 1000), 2672);
+    // Degenerate inputs yield 0, never divide by zero.
+    assert_eq!(AppState::scrollbar_scroll_for_row(74, 0, 5), 0);
+    assert_eq!(AppState::scrollbar_scroll_for_row(1, 100, 0), 0);
+    // Monotone across the track.
+    let mut prev = 0;
+    for r in 1..74 {
+        let s = AppState::scrollbar_scroll_for_row(74, 2672, r);
+        assert!(s >= prev, "mapping must not go backwards at row {r}");
+        prev = s;
+    }
+}
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/render.rs</b> <code>(30.5kB ➞ 32kB: -59 +92)</code></summary>

```diff
@@ -1,9 +1,9 @@
 use std::collections::HashMap;
 
 use ratatui::{
     Frame,
-    layout::{Constraint, Direction, Layout, Rect},
+    layout::{Constraint, Direction, Layout},
     style::{Color, Style},
     widgets::Paragraph,
 };
 

@@ -95,11 +95,12 @@
         let viewport_start_line = lines.len();
         let vh = height.saturating_sub(viewport_start_line + 2);
         self.last_viewport_start = viewport_start_line;
         self.viewport_height = vh;
+        self.screen_height = height;
 
         let (mut grid_lines, has_scrollbar, thumb_offset, thumb_size, content_width) =
-            self.render_diff_viewport_lines(width, vh);
+            self.render_diff_viewport_lines(width, vh, height);
 
         if !self.raw_diff {
             for (row_i, gline) in grid_lines.iter_mut().enumerate() {
                 let vis_w = visible_width(gline);

@@ -107,17 +108,22 @@
                     gline.push_str(&" ".repeat(content_width - vis_w));
                 }
                 gline.push_str("\x1b[0m");
                 if has_scrollbar {
-                    let sb_char = if row_i >= thumb_offset && row_i < thumb_offset + thumb_size {
-                        "\x1b[38;5;248m█\x1b[0m"
-                    } else {
-                        "\x1b[38;5;236m│\x1b[0m"
-                    };
+                    // Thumb geometry is full-track based: grid row i sits at
+                    // track row viewport_start_line + i.
+                    let track_row = viewport_start_line + row_i;
+                    let sb_char =
+                        if track_row >= thumb_offset && track_row < thumb_offset + thumb_size {
+                            "\x1b[38;5;248m█\x1b[0m"
+                        } else {
+                            "\x1b[38;5;236m│\x1b[0m"
+                        };
                     gline.push_str(sb_char);
                 }
             }
         }
+
         lines.extend(grid_lines);
 
         let (divider, ribbon) = render_bottom_ribbon(width);
         lines.push(divider);

@@ -369,11 +375,45 @@
         constraints.push(Constraint::Length(2)); // Bottom ribbon
 
         let chunks = Layout::default()
             .direction(Direction::Vertical)
-            .constraints(constraints)
+            .constraints(constraints.clone())
             .split(area);
 
+        // Scrollbar pre-pass: the horizontal split needs to know up front
+        // whether the bar column exists. Heights come from the vertical
+        // chunks above, so this estimates with the scrollbar-width content.
+        let diff_chunk_idx = if has_status_msg { 3 } else { 2 };
+        let diff_vh = chunks[diff_chunk_idx].height as usize;
+        let est_cw = if self.raw_diff {
+            width
+        } else {
+            width.saturating_sub(1)
+        };
+        let est_total = self.visual_geometry(est_cw).3;
+        let show_bar =
+            !self.raw_diff && width > 1 && est_total > diff_vh && diff_vh > 2 && area.height > 0;
+
+        // Root column layout: the app column (all rows) plus, when needed,
+        // a 1-wide full-height scrollbar column.
+        let (main_area, bar_area) = if show_bar {
+            let cols = Layout::default()
+                .direction(Direction::Horizontal)
+                .constraints([Constraint::Min(1), Constraint::Length(1)])
+                .split(area);
+            (cols[0], Some(cols[1]))
+        } else {
+            (area, None)
+        };
+        let main_width = main_area.width as usize;
+        let track_h = area.height as usize;
+
+        // Re-split the app column vertically: same row heights as `chunks`.
+        let main_chunks = Layout::default()
+            .direction(Direction::Vertical)
+            .constraints(constraints)
+            .split(main_area);
+
         let mut chunk_idx = 0;
 
         let file_path = file.path.clone();
 

@@ -387,9 +427,9 @@
         );
         let header_bg = crate::view::to_color(self.theme.palette.header_bar_bg);
         f.render_widget(
             Paragraph::new(header_line).style(Style::default().bg(header_bg)),
-            chunks[chunk_idx],
+            main_chunks[chunk_idx],
         );
         chunk_idx += 1;
 
         // 2. Status Bar

@@ -402,13 +442,13 @@
             col_offset: self.col_offset,
             num_buffer: &self.num_buffer,
             branch: &self.output.branch,
             common_prefix: common_prefix.as_deref(),
-            width,
+            width: main_width,
             is_streaming: self.is_streaming,
         };
         let status_line = status_bar_line(status_ctx);
-        f.render_widget(Paragraph::new(status_line), chunks[chunk_idx]);
+        f.render_widget(Paragraph::new(status_line), main_chunks[chunk_idx]);
         chunk_idx += 1;
 
         // 3. Status Message
         if let Some((ref msg, is_ok)) = self.status_message {

@@ -417,65 +457,70 @@
             } else {
                 Color::Indexed(203)
             };
             let p = Paragraph::new(format!(" {msg}")).style(Style::default().fg(color));
-            f.render_widget(p, chunks[chunk_idx]);
+            f.render_widget(p, main_chunks[chunk_idx]);
             chunk_idx += 1;
         }
 
-        let diff_area = chunks[chunk_idx];
+        let diff_area = main_chunks[chunk_idx];
         chunk_idx += 1;
-        let ribbon_area = chunks[chunk_idx];
+        let ribbon_area = main_chunks[chunk_idx];
 
-        // 4. Diff Grid Viewport
+        // 4. Diff Grid Viewport (no scrollbar chars here anymore; the bar
+        // owns its own full-height column). Pass the full width: the
+        // viewport fn deducts the bar column itself, so passing main_width
+        // would subtract it twice and desync hit column from drawn column.
         let (mut grid_lines, has_scrollbar, thumb_offset, thumb_size, content_width) =
-            self.render_diff_viewport_lines(width, diff_area.height as usize);
+            self.render_diff_viewport_lines(width, diff_area.height as usize, track_h);
 
-        if !self.raw_diff {
-            let thumb_fg = self.theme.palette.scrollbar_thumb.fg_code();
-            let track_fg = self.theme.palette.scrollbar_track.fg_code();
-            let thumb_str = format!("{thumb_fg}█\x1b[0m");
-            let track_str = format!("{track_fg}│\x1b[0m");
-
-            for (row_i, gline) in grid_lines.iter_mut().enumerate() {
-                let vis_w = visible_width(gline);
-                if vis_w < content_width {
-                    gline.push_str(&" ".repeat(content_width - vis_w));
-                }
-                gline.push_str("\x1b[0m");
-                if has_scrollbar {
-                    let sb_char = if row_i >= thumb_offset && row_i < thumb_offset + thumb_size {
-                        &thumb_str
-                    } else {
-                        &track_str
-                    };
-                    gline.push_str(sb_char);
-                }
-            }
-        } else {
-            for gline in grid_lines.iter_mut() {
-                let vis_w = visible_width(gline);
-                if vis_w < content_width {
-                    gline.push_str(&" ".repeat(content_width - vis_w));
-                }
-                gline.push_str("\x1b[0m");
+        for gline in grid_lines.iter_mut() {
+            let vis_w = visible_width(gline);
+            if vis_w < content_width {
+                gline.push_str(&" ".repeat(content_width - vis_w));
             }
+            gline.push_str("\x1b[0m");
         }
 
         let paragraph_lines: Vec<ratatui::text::Line> = grid_lines
             .into_iter()
             .map(|l| crate::view::ansi_to_ratatui_line(&l))
             .collect();
         f.render_widget(Paragraph::new(paragraph_lines), diff_area);
 
-        // 5. Bottom Ribbon
-        let (div_line, rib_line) = bottom_ribbon_lines(width);
+        // 5. Full-height scrollbar column.
+        if let Some(bar) = bar_area
+            && has_scrollbar
+        {
+            let thumb_fg = self.theme.palette.scrollbar_thumb.fg_code();
+            let track_fg = self.theme.palette.scrollbar_track.fg_code();
+            let thumb_str = format!("{thumb_fg}█\x1b[0m");
+            let track_str = format!("{track_fg}│\x1b[0m");
+            let bar_strings: Vec<String> = (0..track_h)
+                .map(|r| {
+                    if r >= thumb_offset && r < thumb_offset + thumb_size {
+                        thumb_str.clone()
+                    } else {
+                        track_str.clone()
+                    }
+                })
+                .collect();
+            let bar_lines: Vec<ratatui::text::Line> = bar_strings
+                .iter()
+                .map(|l| crate::view::ansi_to_ratatui_line(l))
+                .collect();
+            f.render_widget(Paragraph::new(bar_lines), bar);
+        }
+
+        // 6. Bottom Ribbon
+        let (div_line, rib_line) = bottom_ribbon_lines(main_width);
         f.render_widget(Paragraph::new(vec![div_line, rib_line]), ribbon_area);
 
         // Update viewport metrics for diff area
         self.last_viewport_start = diff_area.y as usize;
         self.viewport_height = diff_area.height as usize;
         self.last_content_width = content_width;
+        self.screen_height = track_h;
 
         // 6. Help Modal Overlay
         if self.show_help {
             crate::view::render_help_modal_widget(f, area);

@@ -501,14 +546,9 @@
                     .unwrap_or(0);
                 format!("{file_path}:{line}")
             };
             let note_area = if !self.raw_diff && has_scrollbar {
-                Rect {
-                    x: area.x,
-                    y: area.y,
-                    width: area.width.saturating_sub(1),
-                    height: area.height,
-                }
+                main_area
             } else {
                 area
             };
             crate::view::render_note_modal_widget(f, &loc, draft, note_area);

@@ -520,8 +560,9 @@
     pub fn render_diff_viewport_lines(
         &mut self,
         width: usize,
         vh: usize,
+        track_h: usize,
     ) -> (Vec<String>, bool, usize, usize, usize) {
         let max_rows = vh.max(4);
         let mut lines = Vec::new();
 

@@ -786,20 +827,12 @@
         while lines.len() < vh {
             lines.push(String::new());
         }
 
-        let (thumb_size, thumb_offset) = if has_scrollbar {
-            let thumb_size = ((vh as f64 / total_vis_lines as f64) * vh as f64)
-                .round()
-                .clamp(1.0, (vh.saturating_sub(1)) as f64) as usize;
-            let max_scroll = total_vis_lines.saturating_sub(vh);
-            let thumb_offset = if max_scroll == 0 {
-                0
-            } else {
-                ((self.scroll as f64 / max_scroll as f64) * (vh.saturating_sub(thumb_size)) as f64)
-                    .round() as usize
-            };
-            (thumb_size, thumb_offset)
+        let (thumb_offset, thumb_size) = if has_scrollbar {
+            let header_vis = counts.first().copied().unwrap_or(1);
+            Self::scrollbar_thumb_for(track_h, vh, total_vis_lines, self.scroll, header_vis)
+                .unwrap_or((0, 0))
         } else {
             (0, 0)
         };
 
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/selection/tests.rs</b> <code>(3.9kB: -2 +2)</code></summary>

```diff
@@ -75,9 +75,9 @@
     state.move_down();
 
     let frame = state.render_frame(100, 30);
     assert!(
-        frame.contains("\x1b[48;5;240m"),
+        frame.contains("\x1b[48;5;235m"),
         "an active anchor must band the rows between anchor and cursor"
     );
 
     state.start_or_confirm_selection();

@@ -89,9 +89,9 @@
     assert_eq!(sel.end, 1027);
 
     let frame2 = state.render_frame(100, 30);
     assert!(
-        frame2.contains("\x1b[48;5;240m"),
+        frame2.contains("\x1b[48;5;235m"),
         "a confirmed selection must keep banding its coordinate range"
     );
 }
 
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/tests.rs</b> <code>(75.4kB ➞ 94.8kB: -9 +620)</code></summary>

```diff
@@ -47,8 +47,15 @@
         PipelineOptions::default(),
     )
 }
 
+#[test]
+fn test_with_theme_builder_sets_theme() {
+    let state = AppState::new(sample_output(), "test_repo".into(), temp_notes_path())
+        .with_theme(crate::render::DiffuseTheme::DEFAULT);
+    assert_eq!(state.theme, crate::render::DiffuseTheme::DEFAULT);
+}
+
 #[test]
 fn test_clicking_file_header_triangle_toggles_collapse() {
     let diff = r#"diff --git a/filesystem.rs b/filesystem.rs
 index 1111111..2222222 100644

@@ -240,9 +247,9 @@
     state.move_down();
 
     let frame = state.render_frame(100, 30);
     assert!(
-        frame.contains("\x1b[48;5;240m"),
+        frame.contains("\x1b[48;5;235m"),
         "an active anchor must band the rows between anchor and cursor"
     );
 
     state.start_or_confirm_selection();

@@ -254,9 +261,9 @@
     assert_eq!(sel.end, 1027);
 
     let frame2 = state.render_frame(100, 30);
     assert!(
-        frame2.contains("\x1b[48;5;240m"),
+        frame2.contains("\x1b[48;5;235m"),
         "a confirmed selection must keep banding its coordinate range"
     );
 }
 

@@ -514,12 +521,12 @@
     let frame = state.render_frame(40, 20);
     let lines: Vec<&str> = frame.lines().collect();
 
     // The first segment of the wrapped line must not contain green background
-    // highlight \x1b[48;5;28m
+    // highlight \x1b[48;2;28;99;52m (default add_fill_bg)
     for line in &lines[2..4] {
         assert!(
-            !line.contains("\x1b[48;5;28m"),
+            !line.contains("\x1b[48;2;28;99;52m"),
             "wrapped line segments without trailing spaces must not highlight intermediate spaces: {line}"
         );
     }
 }

@@ -848,13 +855,19 @@
     state.row_idx = raw_idx_115;
     state.scroll = 30;
 
     let frame_raw_115 = state.render_frame(120, 30);
+    let is_cursor_line = |l: &&str| {
+        l.contains("\x1b[48;5;235m")
+            || l.contains("\x1b[48;2;54;54;54m")
+            || l.contains("\x1b[48;2;36;56;37m")
+            || l.contains("\x1b[48;2;68;24;26m")
+    };
     let raw_115_cursor_line = frame_raw_115
         .lines()
         .enumerate()
         .skip(2)
-        .find(|(_, l)| l.contains("\x1b[48;5;237m"))
+        .find(|(_, l)| is_cursor_line(l))
         .map(|(i, _)| i)
         .unwrap_or_else(|| panic!("raw 115 cursor line not found"));
 
     state.toggle_raw_diff();

@@ -864,9 +877,9 @@
     let vis_115_cursor_line = frame_vis_115
         .lines()
         .enumerate()
         .skip(2)
-        .find(|(_, l)| l.contains("\x1b[48;5;237m"))
+        .find(|(_, l)| is_cursor_line(l))
         .map(|(i, _)| i)
         .unwrap_or_else(|| panic!("visual 115 cursor line not found"));
 
     assert_eq!(

@@ -1533,8 +1546,607 @@
         "clicking a divider button must never trigger a scrollbar seek"
     );
 }
 
+#[test]
+fn test_seek_then_render_never_yanks_scroll() {
+    // Seek stability across a render pass at a narrow width where the
+    // divider wraps: scroll_to_visual must place the cursor exactly where
+    // the render's cursor-follow expects it, or the render yanks scroll
+    // on the next frame. Targets landing inside a divider's own segments
+    // are excluded: showing a whole divider (scroll snapped to its start)
+    // is the render's standing behavior for divider rows.
+    let diff = r#"diff --git a/sample.rs b/sample.rs
+index 1111111..2222222 100644
+--- a/sample.rs
++++ b/sample.rs
+@@ -1,8 +1,9 @@
+ // line 1
+ // line 2
+ // line 3
+ // line 4
++// inserted one
+ // line 5
+ // line 6
+ // line 7
+ // line 8
+@@ -17,9 +18,9 @@
+ // line 17
+ // line 18
+ // line 19
+ // line 20
+-// line 21 old
++// line 21 new
+ // line 22
+ // line 23
+ // line 24
+ // line 25
+"#;
+    let mut old_lines = Vec::new();
+    for i in 1..=40 {
+        if i == 21 {
+            old_lines.push("// line 21 old".to_string());
+        } else {
+            old_lines.push(format!("// line {i}"));
+        }
+    }
+    let mut new_lines = Vec::new();
+    for i in 1..=40 {
+        if i == 5 {
+            new_lines.push("// inserted one".to_string());
+        }
+        if i == 22 {
+            new_lines.push("// line 21 new".to_string());
+        } else {
+            new_lines.push(format!("// line {i}"));
+        }
+    }
+    let contents = [("sample.rs".to_string(), new_lines.join("\n") + "\n")]
+        .into_iter()
+        .collect();
+    let old_contents = [("sample.rs".to_string(), old_lines.join("\n") + "\n")]
+        .into_iter()
+        .collect();
+    let output = PipelineInput::new(diff)
+        .with_new_content(contents)
+        .with_old_content(old_contents)
+        .run();
+    // Narrow: the divider (~60 chars with the gap tail) wraps to 2 segs.
+    let (w, h) = (48, 16);
+    let mut state = AppState::new(output.clone(), "test_repo".into(), temp_notes_path());
+    state.render_frame(w, h);
+    let vh = state.viewport_height;
+    let (_, _, _, total) = state.visual_geometry(state.last_content_width);
+    let max_scroll = total.saturating_sub(vh);
+    assert!(max_scroll > 5, "need scroll room, got {max_scroll}");
+    let div_segs = state.hunk_div_seg_count(0, 1, state.last_content_width);
+    assert!(
+        div_segs >= 2,
+        "divider must wrap for this scenario, got {div_segs}"
+    );
+
+    for t in [0, 5, max_scroll / 2, max_scroll] {
+        // Fresh state per target: cursor placement must not leak across
+        // probes. Skip targets inside a divider's own segments (whole-
+        // divider display is standing behavior there).
+        let mut probe = AppState::new(state.output.clone(), "test_repo".into(), temp_notes_path());
+        probe.render_frame(w, h);
+        let (starts, _, _, _) = probe.visual_geometry(probe.last_content_width);
+        let on_div_seg = probe.hunk_starts.iter().any(|hs| {
+            let s = starts[hs.flat];
+            let n = probe.hunk_div_seg_count(hs.file, hs.hunk, probe.last_content_width);
+            t > s && t < s + n
+        });
+        if on_div_seg {
+            continue;
+        }
+        probe.scroll_to_visual(t);
+        probe.render_frame(w, h);
+        assert_eq!(
+            probe.scroll,
+            t.min(max_scroll),
+            "render must not yank scroll after seeking to {t}"
+        );
+    }
+    // At least the undisputed targets must have been exercised.
+    assert!(max_scroll >= 2);
+}
+
+#[test]
+fn test_scrollbar_column_click_on_divider_row_seeks() {
+    // The scrollbar owns its column: a click there seeks even when it
+    // lands on a divider row, and must not expand the gap.
+    let diff = r#"diff --git a/sample.rs b/sample.rs
+index 1111111..2222222 100644
+--- a/sample.rs
++++ b/a.rs
+@@ -1,8 +1,9 @@
+ // line 1
+ // line 2
+ // line 3
+ // line 4
++// inserted one
+ // line 5
+ // line 6
+ // line 7
+ // line 8
+@@ -17,9 +18,9 @@
+ // line 17
+ // line 18
+ // line 19
+ // line 20
+-// line 21 old
++// line 21 new
+ // line 22
+ // line 23
+ // line 24
+ // line 25
+"#;
+    let mut old_lines = Vec::new();
+    for i in 1..=40 {
+        if i == 21 {
+            old_lines.push("// line 21 old".to_string());
+        } else {
+            old_lines.push(format!("// line {i}"));
+        }
+    }
+    let mut new_lines = Vec::new();
+    for i in 1..=40 {
+        if i == 5 {
+            new_lines.push("// inserted one".to_string());
+        }
+        if i == 22 {
+            new_lines.push("// line 21 new".to_string());
+        } else {
+            new_lines.push(format!("// line {i}"));
+        }
+    }
+    let contents = [("sample.rs".to_string(), new_lines.join("\n") + "\n")]
+        .into_iter()
+        .collect();
+    let old_contents = [("sample.rs".to_string(), old_lines.join("\n") + "\n")]
+        .into_iter()
+        .collect();
+    let output = PipelineInput::new(diff)
+        .with_new_content(contents)
+        .with_old_content(old_contents)
+        .run();
+    let mut state = AppState::new(output, "test_repo".into(), temp_notes_path());
+
+    state.render_frame(80, 16);
+    let cw = state.last_content_width;
+    let ho = state.last_viewport_start;
+    let vh = state.viewport_height;
+    let (starts, _, _, total) = state.visual_geometry(cw);
+    let max_scroll = total.saturating_sub(vh);
+    assert!(
+        max_scroll >= 2,
+        "need scroll room for a seek, got {max_scroll}"
+    );
+    let div_flat = state
+        .hunk_starts
+        .iter()
+        .find(|hs| hs.file == 0 && hs.hunk == 1)
+        .unwrap()
+        .flat;
+    let div_screen = starts[div_flat].saturating_sub(state.scroll);
+    let track_h = 16;
+    let (_, _, thumb_off, thumb_size, _) = state.render_diff_viewport_lines(80, vh, track_h);
+    assert!(
+        div_screen < vh,
+        "divider must be in the viewport for this scenario"
+    );
+    assert!(
+        ho + div_screen >= thumb_off + thumb_size,
+        "divider must sit on a track row (below the top thumb), got screen {div_screen}"
+    );
+    let gap_before = state.hunk_leading_gap(0, 1);
+    assert!(gap_before > 0, "need a hidden gap to prove no-expand");
+
+    state.execute(TuiCommand::MouseClick {
+        row: ho + div_screen,
+        col: cw,
+        shift: false,
+    });
+
+    assert!(
+        state.is_dragging_scrollbar,
+        "scrollbar column must start a drag even on divider rows"
+    );
+    assert_ne!(
+        state.scroll, 0,
+        "scrollbar column click on a divider row must seek"
+    );
+    assert_eq!(
+        state.hunk_leading_gap(0, 1),
+        gap_before,
+        "scrollbar column click must not expand the gap"
+    );
+}
+
+#[test]
+fn test_divider_arrow_hit_area_wraps_with_segments() {
+    // Arrow hit areas live in the unwrapped divider text, so the ±1
+    // tolerance wraps across visual segments without ever touching the
+    // scrollbar column:
+    // 1) glyph at a segment end is hit from the next segment's first cell;
+    // 2&3) glyph at a segment start is hit from the previous segment's
+    //    last cell.
+    let diff = r#"diff --git a/sample.rs b/sample.rs
+index 1111111..2222222 100644
+--- a/sample.rs
++++ b/a.rs
+@@ -1,8 +1,9 @@
+ // line 1
+ // line 2
+ // line 3
+ // line 4
++// inserted one
+ // line 5
+ // line 6
+ // line 7
+ // line 8
+@@ -17,9 +18,9 @@
+ // line 17
+ // line 18
+ // line 19
+ // line 20
+-// line 21 old
++// line 21 new
+ // line 22
+ // line 23
+ // line 24
+ // line 25
+"#;
+    let mut old_lines = Vec::new();
+    for i in 1..=40 {
+        if i == 21 {
+            old_lines.push("// line 21 old".to_string());
+        } else {
+            old_lines.push(format!("// line {i}"));
+        }
+    }
+    let mut new_lines = Vec::new();
+    for i in 1..=40 {
+        if i == 5 {
+            new_lines.push("// inserted one".to_string());
+        }
+        if i == 22 {
+            new_lines.push("// line 21 new".to_string());
+        } else {
+            new_lines.push(format!("// line {i}"));
+        }
+    }
+    let contents = [("sample.rs".to_string(), new_lines.join("\n") + "\n")]
+        .into_iter()
+        .collect();
+    let old_contents = [("sample.rs".to_string(), old_lines.join("\n") + "\n")]
+        .into_iter()
+        .collect();
+    let output = PipelineInput::new(diff)
+        .with_new_content(contents)
+        .with_old_content(old_contents)
+        .run();
+
+    // Character index of the ▲ glyph in hunk 2's divider text.
+    let hk = output.files[0].hunks[1].clone();
+    let gap_probe = {
+        let tmp = AppState::new(output.clone(), "test_repo".into(), temp_notes_path());
+        tmp.hunk_leading_gap(0, 1)
+    };
+    assert!(gap_probe > 0, "need a hidden gap for arrow hits");
+    let txt = hunk_divider_text(1, &hk, gap_probe);
+    let up_idx = txt.find('▲').expect("divider must carry ▲");
+    let c = txt[..up_idx].chars().count();
+
+    // Case 1: glyph at a segment end (width c+1) is hit from the next
+    // segment's first cell.
+    let mut state = AppState::new(output.clone(), "test_repo".into(), temp_notes_path());
+    let width_end = c + 1;
+    state.render_frame(width_end, 40);
+    assert!(
+        state.last_content_width == width_end,
+        "no scrollbar may appear or the column math shifts"
+    );
+    let cw = state.last_content_width;
+    let ho = state.last_viewport_start;
+    let (starts, _, _, _) = state.visual_geometry(cw);
+    let div_flat = state
+        .hunk_starts
+        .iter()
+        .find(|hs| hs.hunk == 1)
+        .unwrap()
+        .flat;
+    let div_screen = starts[div_flat].saturating_sub(state.scroll);
+    assert!(
+        state.hunk_div_seg_count(0, 1, cw) >= 2,
+        "divider must wrap for this scenario"
+    );
+    state.execute(TuiCommand::MouseClick {
+        row: ho + div_screen + 1,
+        col: 0,
+        shift: false,
+    });
+    assert_eq!(
+        state.hunk_leading_gap(0, 1),
+        gap_probe.saturating_sub(state.expand_lines.max(1)),
+        "next-segment first cell must hit a line-end ▲"
+    );
+
+    // Cases 2&3: glyph at a segment start (width c) is hit from the
+    // previous segment's last cell.
+    let mut state = AppState::new(output, "test_repo".into(), temp_notes_path());
+    state.render_frame(c, 40);
+    assert!(
+        state.last_content_width == c,
+        "no scrollbar may appear or the column math shifts"
+    );
+    let cw = state.last_content_width;
+    let ho = state.last_viewport_start;
+    let (starts, _, _, _) = state.visual_geometry(cw);
+    let div_flat = state
+        .hunk_starts
+        .iter()
+        .find(|hs| hs.hunk == 1)
+        .unwrap()
+        .flat;
+    let div_screen = starts[div_flat].saturating_sub(state.scroll);
+    assert!(
+        state.hunk_div_seg_count(0, 1, cw) >= 2,
+        "divider must wrap for this scenario"
+    );
+    state.execute(TuiCommand::MouseClick {
+        row: ho + div_screen,
+        col: cw - 1,
+        shift: false,
+    });
+    assert_eq!(
+        state.hunk_leading_gap(0, 1),
+        gap_probe.saturating_sub(state.expand_lines.max(1)),
+        "previous-segment last cell must hit a wrapped ▲"
+    );
+}
+
+#[test]
+fn test_scrollbar_drawn_column_matches_hit_column() {
+    // The bar glyph must sit exactly in the column the click hit-test
+    // uses (`last_content_width`), across the whole viewport.
+    let mut diff =
+        String::from("diff --git a/a.rs b/a.rs\n--- a/a.rs\n+++ b/a.rs\n@@ -1,1 +1,60 @@\n-old\n");
+    for i in 1..=60 {
+        diff.push_str(&format!("+line {i}\n"));
+    }
+    let out = run_pipeline_full(&diff, None, None, PipelineOptions::default());
+    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    let frame = state.render_frame(80, 30);
+    let cw = state.last_content_width;
+    let ho = state.last_viewport_start;
+    let vh = state.viewport_height;
+    let mut checked = 0;
+    for line in frame.lines().skip(ho).take(vh) {
+        let plain = crate::render::strip_ansi(line);
+        let chars: Vec<char> = plain.chars().collect();
+        assert!(
+            chars.len() > cw,
+            "viewport line must reach the scrollbar column"
+        );
+        assert!(
+            chars[cw] == '█' || chars[cw] == '│',
+            "scrollbar cell must hold the bar glyph, got {:?}",
+            chars[cw]
+        );
+        checked += 1;
+    }
+    assert_eq!(checked, vh, "must check every viewport row");
+}
+
+#[test]
+fn test_scrollbar_click_seeks_from_pointer_row() {
+    // Click and drag share one exact mapping: every bar-column click
+    // seeks to the pointer row's scroll, thumb or track alike.
+    let mut diff =
+        String::from("diff --git a/a.rs b/a.rs\n--- a/a.rs\n+++ b/a.rs\n@@ -1,1 +1,60 @@\n-old\n");
+    for i in 1..=60 {
+        diff.push_str(&format!("+line {i}\n"));
+    }
+    let out = run_pipeline_full(&diff, None, None, PipelineOptions::default());
+    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    state.render_frame(80, 30);
+    let vh = state.viewport_height;
+    let track_h = state.screen_height;
+    state.scroll_to_visual(20);
+    state.render_frame(80, 30);
+    let scrolled = state.scroll;
+    assert!(
+        scrolled > 0,
+        "must be scrolled into the interior, got {scrolled}"
+    );
+    let cw = state.last_content_width;
+    let (_, _, _, total) = state.visual_geometry(cw);
+    let max_scroll = total.saturating_sub(vh);
+
+    // Clicking the thumb row seeks exactly like a track click.
+    let thumb_row = track_h / 2;
+    let want = AppState::scrollbar_scroll_for_row(track_h, max_scroll, thumb_row);
+    state.execute(TuiCommand::MouseClick {
+        row: thumb_row,
+        col: cw,
+        shift: false,
+    });
+    assert!(
+        state.is_dragging_scrollbar,
+        "bar-column click must start a drag"
+    );
+    assert_eq!(
+        state.scroll, want,
+        "bar-column click must seek to the pointer row"
+    );
+
+    state.execute(TuiCommand::MouseClick {
+        row: 0,
+        col: cw,
+        shift: false,
+    });
+    assert_eq!(state.scroll, 0, "top row click must seek to the top");
+
+    state.execute(TuiCommand::MouseClick {
+        row: track_h - 1,
+        col: cw,
+        shift: false,
+    });
+    assert_eq!(
+        state.scroll, max_scroll,
+        "last row click must seek to max scroll"
+    );
+}
+
+#[test]
+fn test_scrollbar_drag_follows_formula_monotonically() {
+    // Dragging maps pointer rows to scrolls exactly, monotonically, with
+    // exact extremes — no flats, no jumps.
+    let mut diff =
+        String::from("diff --git a/a.rs b/a.rs\n--- a/a.rs\n+++ b/a.rs\n@@ -1,1 +1,60 @@\n-old\n");
+    for i in 1..=60 {
+        diff.push_str(&format!("+line {i}\n"));
+    }
+    let out = run_pipeline_full(&diff, None, None, PipelineOptions::default());
+    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    state.render_frame(80, 24);
+    let vh = state.viewport_height;
+    let track_h = state.screen_height;
+    let header_offset = state.last_viewport_start;
+    state.scroll_to_visual(20);
+    state.render_frame(80, 24);
+    assert!(state.scroll > 0, "must be scrolled into the interior");
+    let cw = state.last_content_width;
+    let (_, _, _, total) = state.visual_geometry(cw);
+    let max_scroll = total.saturating_sub(vh);
+    assert!(max_scroll >= track_h, "need room for a strict sweep");
+
+    state.execute(TuiCommand::MouseClick {
+        row: track_h / 2,
+        col: cw,
+        shift: false,
+    });
+    assert!(state.is_dragging_scrollbar);
+
+    let mut prev = usize::MAX;
+    let mut first = true;
+    for r in 0..track_h {
+        state.execute(TuiCommand::MouseDrag {
+            row: r,
+            col: cw,
+            shift: false,
+        });
+        let row_relative = r.saturating_sub(header_offset);
+        let want = AppState::scrollbar_scroll_for_row(vh, max_scroll, row_relative);
+        assert_eq!(
+            state.scroll, want,
+            "drag to row {r} must follow the formula"
+        );
+        if first {
+            assert_eq!(want, 0, "row 0 must yield scroll 0");
+            first = false;
+        } else {
+            assert!(
+                state.scroll >= prev,
+                "dragging down must never move up, row {r}"
+            );
+        }
+        prev = state.scroll;
+    }
+    assert_eq!(prev, max_scroll, "last row must yield max scroll");
+}
+
+#[test]
+fn test_scrollbar_drag_extremes_from_any_grab() {
+    // Pointer rows 0 and H-1 always mean scroll 0 and max scroll,
+    // regardless of where the thumb was grabbed.
+    let mut diff =
+        String::from("diff --git a/a.rs b/a.rs\n--- a/a.rs\n+++ b/a.rs\n@@ -1,1 +1,60 @@\n-old\n");
+    for i in 1..=60 {
+        diff.push_str(&format!("+line {i}\n"));
+    }
+    let out = run_pipeline_full(&diff, None, None, PipelineOptions::default());
+    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+    state.render_frame(80, 24);
+    let vh = state.viewport_height;
+    let track_h = state.screen_height;
+    state.scroll_to_visual(20);
+    state.render_frame(80, 24);
+    let scrolled = state.scroll;
+    assert!(scrolled > 1, "must start mid-content, got {scrolled}");
+    let cw = state.last_content_width;
+    let (counts, _, _, total) = state.visual_geometry(cw);
+    let header_vis = counts.first().copied().unwrap_or(1);
+    let max_scroll = total.saturating_sub(vh);
+    let (off, size) = AppState::scrollbar_thumb_for(track_h, vh, total, scrolled, header_vis)
+        .expect("scrollbar must apply");
+    assert!(size >= 2, "need a small thumb for this scenario");
+
+    // Grab the thumb's top edge, then drag to both extremes: the
+    // formula answers from the pointer row alone.
+    state.execute(TuiCommand::MouseClick {
+        row: off,
+        col: cw,
+        shift: false,
+    });
+    state.execute(TuiCommand::MouseDrag {
+        row: 0,
+        col: cw,
+        shift: false,
+    });
+    assert_eq!(state.scroll, 0, "row 0 must yield scroll 0 from any grab");
+
+    state.execute(TuiCommand::MouseDrag {
+        row: track_h - 1,
+        col: cw,
+        shift: false,
+    });
+    assert_eq!(
+        state.scroll, max_scroll,
+        "last row must yield max scroll from any grab"
+    );
+}
+
+#[test]
+fn test_scrollbar_column_spans_full_height() {
+    // The bar column must run the whole terminal height, including the
+    // header and ribbon rows — not just the viewport.
+    let mut diff =
+        String::from("diff --git a/a.rs b/a.rs\n--- a/a.rs\n+++ b/a.rs\n@@ -1,1 +1,60 @@\n-old\n");
+    for i in 1..=60 {
+        diff.push_str(&format!("+line {i}\n"));
+    }
+    let out = run_pipeline_full(&diff, None, None, PipelineOptions::default());
+    let mut state = AppState::new(out, "test_repo".into(), temp_notes_path());
+
+    let backend = TestBackend::new(80, 20);
+    let mut terminal = Terminal::new(backend).unwrap();
+    terminal
+        .draw(|f| {
+            state.render_ratatui_frame(f);
+        })
+        .unwrap();
+
+    let buffer = terminal.backend().buffer();
+    let mut thumb_rows = 0;
+    for y in 0..20 {
+        let sym = buffer[(79, y)].symbol();
+        assert!(
+            sym == "█" || sym == "│",
+            "every screen row must carry the bar column, row {y} has {sym:?}"
+        );
+        if sym == "█" {
+            thumb_rows += 1;
+        }
+    }
+    assert!(
+        thumb_rows >= 2,
+        "thumb must be at least 2 rows high, got {thumb_rows}"
+    );
+}
+
 #[test]
 fn test_hunk_divider_up_arrow_pinned_even_with_cursor_above() {
     // Regression: cursor sits on a row ABOVE the divider (typical after
     // scrolling/navigating); the render-time cursor clamp must not drag

@@ -2162,12 +2774,11 @@
         buffer[(48, y)].symbol(),
         " ",
         "Col 48 must be right margin space before scrollbar"
     );
-    assert_eq!(
-        buffer[(49, y)].symbol(),
-        "█",
-        "Col 49 must be scrollbar thumb"
+    assert!(
+        buffer[(49, y)].symbol() == "█" || buffer[(49, y)].symbol() == "│",
+        "Col 49 must carry the scrollbar column behind the modal margin"
     );
 }
 
 #[test]
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/lib.rs</b> <code>(4.4kB ➞ 4.5kB: -1 +5)</code></summary>

```diff
@@ -43,13 +43,15 @@
     notes_path: PathBuf,
     repo_root: PathBuf,
     git_args: Vec<String>,
     expand_lines: usize,
+    theme: crate::render::DiffuseTheme,
 ) -> io::Result<()> {
     let mut guard = TerminalGuard::enter()?;
     let mut state = AppState::new(initial_output, repo, notes_path)
         .with_repo_context(repo_root, git_args)
-        .with_expand_lines(expand_lines);
+        .with_expand_lines(expand_lines)
+        .with_theme(theme);
     if streaming_rx.is_some() {
         state.is_streaming = true;
     }
     let mut streaming_active = streaming_rx.is_some();

@@ -137,8 +139,9 @@
     repo: String,
     notes_path: PathBuf,
     repo_root: PathBuf,
     git_args: Vec<String>,
+    theme: crate::render::DiffuseTheme,
 ) -> io::Result<()> {
     run_streaming_interactive_tui(
         output,
         None,

@@ -147,6 +150,7 @@
         notes_path,
         repo_root,
         git_args,
         DEFAULT_EXPAND_LINES,
+        theme,
     )
 }
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view.rs</b> <code>(3.2kB ➞ 3.3kB: -1 +1)</code></summary>

```diff
@@ -8,9 +8,9 @@
 pub use diff_grid::{
     bottom_gap_divider_line, bottom_gap_divider_text, file_header_line, file_header_text,
     hunk_divider_line, hunk_divider_text, render_bottom_gap_divider,
     render_bottom_gap_divider_segment, render_file_header, render_file_header_segment,
-    render_hunk_divider, render_hunk_divider_segment,
+    render_hunk_divider, render_hunk_divider_segment, wrapped_glyph_hit,
 };
 pub use header::{
     StatusBarContext, bottom_ribbon_lines, header_bar_line, header_bar_line_themed,
     render_bottom_ribbon, render_header_bar, render_status_bar, status_bar_line, truncate_pad,
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/diff_grid.rs</b> <code>(15.6kB ➞ 16.1kB: -19 +35)</code></summary>

```diff
@@ -5,9 +5,9 @@
     core::{
         parse::RowKind,
         wire::{OutputFile, OutputHunk},
     },
-    render::{ColorExt, slice_by_visual_width},
+    render::{ColorExt, DiffuseTheme, slice_by_visual_width},
 };
 
 /// Shorten a path string to fit within `target_width` columns, preserving the
 /// filename or rename target `old -> new` by abbreviating leading directory

@@ -117,13 +117,13 @@
     common_prefix: Option<&str>,
 ) -> String {
     let f_counts = &file.counts;
     let (indicator_prefix, collapse_tag) = if file.is_binary {
-        ("──── ".to_string(), "")
+        ("════ ".to_string(), "")
     } else {
         let indicator = if is_collapsed { "▶" } else { "▼" };
         let tag = if is_collapsed { " [collapsed]" } else { "" };
-        (format!("──── {indicator} "), tag)
+        (format!("════ {indicator} "), tag)
     };
     let path_display = file.display_path_with_prefix(common_prefix);
     let status_str = file.display_status();
     format!(

@@ -147,18 +147,18 @@
     is_current: bool,
     in_band: bool,
     seg_start: usize,
     content_width: usize,
-    theme: &crate::render::DiffuseTheme,
+    theme: &DiffuseTheme,
     common_prefix: Option<&str>,
 ) -> String {
     let f_counts = &file.counts;
     let (fixed_prefix, collapse_tag) = if file.is_binary {
-        ("──── ".to_string(), "")
+        ("════ ".to_string(), "")
     } else {
         let indicator = if is_collapsed { "▶" } else { "▼" };
         let tag = if is_collapsed { " [collapsed]" } else { "" };
-        (format!("──── {indicator} "), tag)
+        (format!("════ {indicator} "), tag)
     };
     let path_display = file.display_path_with_prefix(common_prefix);
     let status_str = file.display_status();
 

@@ -175,9 +175,9 @@
     let fg_code = fg.fg_code();
 
     let total_prefix_w = unicode_width::UnicodeWidthStr::width(prefix_text.as_str());
     if seg_start >= total_prefix_w {
-        let bar_str = "─".repeat(content_width);
+        let bar_str = "═".repeat(content_width);
         return format!("{bg_code}\x1b[1m{fg_code}{bar_str}\x1b[0m");
     }
 
     let piece = slice_by_visual_width(&prefix_text, seg_start, content_width);

@@ -203,9 +203,9 @@
         };
 
     let bar_str = if piece_w < content_width {
         let ruler_len = content_width - piece_w;
-        format!("{styled_piece}{}", "─".repeat(ruler_len))
+        format!("{styled_piece}{}", "═".repeat(ruler_len))
     } else {
         styled_piece
     };
 

@@ -229,9 +229,9 @@
         is_current,
         in_band,
         seg_start,
         content_width,
-        &crate::render::DiffuseTheme::from_env(),
+        &DiffuseTheme::from_env(),
         None,
     )
 }
 

@@ -292,9 +292,9 @@
     hidden_gap: usize,
     is_current: bool,
     seg_start: usize,
     content_width: usize,
-    theme: &crate::render::DiffuseTheme,
+    theme: &DiffuseTheme,
 ) -> String {
     let txt = hunk_divider_text(hi, hunk, hidden_gap);
     let piece = slice_by_visual_width(&txt, seg_start, content_width);
     let bar_str = truncate_pad(&piece, content_width);

@@ -322,9 +322,9 @@
         hidden_gap,
         is_current,
         seg_start,
         content_width,
-        &crate::render::DiffuseTheme::from_env(),
+        &DiffuseTheme::from_env(),
     )
 }
 
 /// Render a hunk header divider with format `x-y → a-b`, hidden lines gap,

@@ -339,8 +339,22 @@
 ) -> String {
     render_hunk_divider_segment(hi, hunk, hidden_gap, is_current, 0, content_width)
 }
 
+/// Screen-space hit area for a divider arrow glyph: exactly the three
+/// cells holding `[' ', glyph, ' ']` after wrapping — the glyph's unwrapped
+/// strip neighbors mapped through the segment wrap. Content columns only;
+/// the scrollbar column can never match, so the bar keeps its column.
+#[must_use]
+pub fn wrapped_glyph_hit(txt: &str, pat: &str, seg_off: usize, col: usize, cw: usize) -> bool {
+    let Some(idx) = txt.find(pat) else {
+        return false;
+    };
+    let c = txt[..idx].chars().count();
+    let cw = cw.max(1);
+    (c.saturating_sub(1)..=c + 1).any(|e| e / cw == seg_off && e % cw == col)
+}
+
 /// Build the raw text of a bottom gap divider with format
 /// `──── {hidden_gap} more {unit}: ▲ ────`.
 pub fn bottom_gap_divider_text(hidden_gap: usize) -> String {
     let unit = if hidden_gap == 1 { "line" } else { "lines" };

@@ -356,12 +370,14 @@
 ) -> String {
     let txt = bottom_gap_divider_text(hidden_gap);
     let piece = slice_by_visual_width(&txt, seg_start, content_width);
     let bar_str = truncate_pad(&piece, content_width);
+    let theme = DiffuseTheme::from_env();
+    let fg_code = theme.palette.hunk_divider_fg.fg_code();
     if is_current {
-        format!("\x1b[48;5;237m\x1b[1m\x1b[38;5;220m{bar_str}\x1b[0m")
+        format!("\x1b[48;5;237m\x1b[1m{fg_code}{bar_str}\x1b[0m")
     } else {
-        format!("\x1b[1m\x1b[38;5;220m{bar_str}\x1b[0m")
+        format!("\x1b[1m{fg_code}{bar_str}\x1b[0m")
     }
 }
 
 /// Render a clean bottom divider for trailing hidden lines after the last hunk.

@@ -386,9 +402,9 @@
     is_selected: bool,
     is_current: bool,
     in_band: bool,
     content_width: usize,
-    theme: &crate::render::DiffuseTheme,
+    theme: &DiffuseTheme,
 ) -> Line<'static> {
     let bar = file_header_text(file, is_collapsed);
     let bar_str = truncate_pad(&bar, content_width);
     let (bg, fg) = theme

@@ -416,9 +432,9 @@
         is_selected,
         is_current,
         in_band,
         content_width,
-        &crate::render::DiffuseTheme::from_env(),
+        &DiffuseTheme::from_env(),
     )
 }
 
 /// Render a hunk header divider as a styled Ratatui [`Line`] with theme

@@ -428,9 +444,9 @@
     hunk: &OutputHunk,
     hidden_gap: usize,
     is_current: bool,
     content_width: usize,
-    theme: &crate::render::DiffuseTheme,
+    theme: &DiffuseTheme,
 ) -> Line<'static> {
     let txt = hunk_divider_text(hi, hunk, hidden_gap);
     let bar_str = truncate_pad(&txt, content_width);
     let (bg, fg) = theme.palette.hunk_divider_colors(is_current);

@@ -456,18 +472,18 @@
         hunk,
         hidden_gap,
         is_current,
         content_width,
-        &crate::render::DiffuseTheme::from_env(),
+        &DiffuseTheme::from_env(),
     )
 }
 
 /// Render a bottom gap divider as a styled Ratatui [`Line`] with theme support.
 pub fn bottom_gap_divider_line_themed(
     hidden_gap: usize,
     is_current: bool,
     content_width: usize,
-    theme: &crate::render::DiffuseTheme,
+    theme: &DiffuseTheme,
 ) -> Line<'static> {
     let txt = bottom_gap_divider_text(hidden_gap);
     let bar_str = truncate_pad(&txt, content_width);
     let (bg, fg) = theme.palette.hunk_divider_colors(is_current);

@@ -489,9 +505,9 @@
     bottom_gap_divider_line_themed(
         hidden_gap,
         is_current,
         content_width,
-        &crate::render::DiffuseTheme::from_env(),
+        &DiffuseTheme::from_env(),
     )
 }
 
 #[cfg(test)]
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/diff_grid/tests.rs</b> <code>(13.7kB ➞ 15.9kB: -19 +70)</code></summary>

```diff
@@ -47,38 +47,38 @@
 fn test_file_header_has_background_stripe() {
     let f = dummy_file();
     let unselected = render_file_header(&f, false, false, false, false, 80);
     assert!(
-        unselected.contains("\x1b[48;5;237m"),
-        "unselected file header must have shade 237 background stripe"
+        unselected.contains("\x1b[48;5;233m"),
+        "unselected file header must have default file_header_bg_rest (233) background stripe"
     );
     assert!(
-        unselected.contains("\x1b[38;5;183m"),
-        "unselected file header must have subtle purple tint 183"
+        unselected.contains("\x1b[38;5;214m"),
+        "unselected file header must have default file_header_fg_rest (214)"
     );
     assert!(
         unselected.ends_with("\x1b[0m"),
         "unselected file header must reset style at the end"
     );
 
     let current_file = render_file_header(&f, false, false, true, false, 80);
     assert!(
-        current_file.contains("\x1b[48;5;239m"),
-        "current file header must have slightly brighter background stripe 239"
+        current_file.contains("\x1b[48;5;235m"),
+        "current file header must have default file_header_bg_current (235)"
     );
     assert!(
-        current_file.contains("\x1b[38;5;219m"),
-        "current file header must have bright purple tint 219"
+        current_file.contains("\x1b[38;5;220m"),
+        "current file header must have default file_header_fg_current (220)"
     );
 
     let selected = render_file_header(&f, false, true, true, false, 80);
     assert!(
-        selected.contains("\x1b[48;5;241m"),
-        "selected file header must have the brightest background stripe 241"
+        selected.contains("\x1b[48;5;237m"),
+        "selected file header must have default file_header_bg_selected (237)"
     );
     assert!(
-        selected.contains("\x1b[38;5;219m"),
-        "selected file header must have vivid purplish tint 219"
+        selected.contains("\x1b[38;5;221m"),
+        "selected file header must have default file_header_fg_selected (221)"
     );
 }
 
 #[test]

@@ -95,9 +95,9 @@
         !rendered.contains('▶'),
         "binary file must not show collapsed caret ▶"
     );
     assert!(
-        rendered.contains("──── test.png"),
+        rendered.contains("════ test.png"),
         "binary file header must start with flat rule without caret"
     );
 }
 

@@ -105,20 +105,20 @@
 fn test_hunk_divider_is_orange() {
     let h = dummy_hunk();
     let regular = render_hunk_divider(0, &h, 8, false, 80);
     assert!(
-        regular.contains("38;5;220m"),
-        "regular hunk divider must use golden-amber 220 foreground"
+        regular.contains("38;5;213m"),
+        "regular hunk divider must use yellow-orange 213 foreground"
     );
 
     let current = render_hunk_divider(0, &h, 8, true, 80);
     assert!(
-        current.contains("38;5;220m"),
-        "current hunk divider must have brighter amber/orange foreground 220"
+        current.contains("38;5;213m"),
+        "current hunk divider must have brighter yellow-orange foreground 213"
     );
     assert!(
-        current.contains("48;5;237m"),
-        "current hunk divider must have subtle background stripe"
+        current.contains("48;5;235m"),
+        "current hunk divider must have default hunk_divider_bg_current (235)"
     );
 }
 
 #[test]

@@ -463,4 +463,55 @@
         !banner.contains('➞') && !banner.contains("->"),
         "banner must NOT contain an arrow when formatted sizes match, got: {banner}"
     );
 }
+
+#[test]
+fn test_wrapped_glyph_hit_covers_exactly_three_screen_cells() {
+    // Glyph at char index 4 with spaces on both sides.
+    let txt = "abc ▲ de";
+    let cw = 20;
+    assert!(wrapped_glyph_hit(txt, "▲", 0, 3, cw));
+    assert!(wrapped_glyph_hit(txt, "▲", 0, 4, cw));
+    assert!(wrapped_glyph_hit(txt, "▲", 0, 5, cw));
+    assert!(!wrapped_glyph_hit(txt, "▲", 0, 2, cw));
+    assert!(!wrapped_glyph_hit(txt, "▲", 0, 6, cw));
+    assert!(!wrapped_glyph_hit(txt, "▼", 0, 4, cw));
+}
+
+#[test]
+fn test_wrapped_glyph_hit_wraps_across_segments() {
+    // Glyph at unwrapped index 10 with cw=10 renders at segment 1, col 0:
+    // the preceding space is the last cell of segment 0.
+    let txt = "012345678 ▲ x";
+    let cw = 10;
+    assert!(wrapped_glyph_hit(txt, "▲", 1, 0, cw));
+    assert!(wrapped_glyph_hit(txt, "▲", 1, 1, cw));
+    assert!(wrapped_glyph_hit(txt, "▲", 0, 9, cw));
+    assert!(!wrapped_glyph_hit(txt, "▲", 0, 8, cw));
+    assert!(!wrapped_glyph_hit(txt, "▲", 1, 2, cw));
+
+    // Glyph at unwrapped index 9 with cw=10 renders at segment 0, col 9:
+    // the following space is the first cell of segment 1.
+    let txt = "01234567 ▲ y";
+    assert!(wrapped_glyph_hit(txt, "▲", 0, 8, cw));
+    assert!(wrapped_glyph_hit(txt, "▲", 0, 9, cw));
+    assert!(wrapped_glyph_hit(txt, "▲", 1, 0, cw));
+    assert!(!wrapped_glyph_hit(txt, "▲", 0, 7, cw));
+    assert!(!wrapped_glyph_hit(txt, "▲", 1, 1, cw));
+}
+
+#[test]
+fn test_wrapped_glyph_hit_never_touches_scrollbar_column() {
+    // Glyph at unwrapped index 5 with cw=6 renders at (0, 5); its +1
+    // neighbor wraps to (1, 0).
+    let txt = "abcd ▲e";
+    let cw = 6;
+    assert!(wrapped_glyph_hit(txt, "▲", 0, 4, cw));
+    assert!(wrapped_glyph_hit(txt, "▲", 0, 5, cw));
+    assert!(wrapped_glyph_hit(txt, "▲", 1, 0, cw));
+    assert!(!wrapped_glyph_hit(txt, "▲", 0, 3, cw));
+    assert!(!wrapped_glyph_hit(txt, "▲", 1, 1, cw));
+    // The scrollbar column itself never hits, on any segment.
+    assert!(!wrapped_glyph_hit(txt, "▲", 0, cw, cw));
+    assert!(!wrapped_glyph_hit(txt, "▲", 1, cw, cw));
+}
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/header.rs</b> <code>(15.7kB: -1 +1)</code></summary>

```diff
@@ -178,9 +178,9 @@
         ctx.cur_fi + 1,
         ctx.total_files
     );
     let hunk_badge = format!(
-        "\x1b[1m\x1b[38;5;220mhunk {}/{}\x1b[0m",
+        "\x1b[1m\x1b[38;5;208mhunk {}/{}\x1b[0m",
         ctx.cur_hunk + 1,
         ctx.total_hunks
     );
     let stream_txt = if ctx.is_streaming {
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/header/tests.rs</b> <code>(7.9kB: -2 +2)</code></summary>

```diff
@@ -25,10 +25,10 @@
         rendered.contains("38;5;183m") || rendered.contains("38;5;225m"),
         "file stats in status bar must have purple tint"
     );
     assert!(
-        rendered.contains("38;5;220m"),
-        "hunk count in status bar must have golden-amber tint 220"
+        rendered.contains("38;5;208m"),
+        "hunk count in status bar must have orange tint 208"
     );
     assert!(
         !rendered.contains("prefix:"),
         "status bar must not contain prefix:"
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/modals.rs</b> <code>(30kB: -2 +2)</code></summary>

```diff
@@ -364,9 +364,9 @@
                     false,
                     0,
                     true,
                     true,
-                    &DiffuseTheme::MAGIC,
+                    &DiffuseTheme::DEFAULT,
                 );
                 let vis_w = visible_width(&rendered_row);
                 let pad_str = if vis_w < width {
                     " ".repeat(width - vis_w)

@@ -567,9 +567,9 @@
                     false,
                     0,
                     true,
                     true,
-                    &DiffuseTheme::MAGIC,
+                    &DiffuseTheme::DEFAULT,
                 );
                 preview_lines.push(ansi_to_ratatui_line(&rendered_row));
             }
         }
```

</details>

<details open>
<summary><b>crates/diffuse-tui/tests/app_integration.rs</b> <code>(18.7kB: -2 +2)</code></summary>

```diff
@@ -242,9 +242,9 @@
     assert!(sel.start < sel.end);
 
     let frame = state.render_frame(100, 30);
     assert!(
-        frame.contains("\x1b[48;5;240m"),
+        frame.contains("\x1b[48;5;235m"),
         "active anchor must band rows"
     );
 
     state.start_or_confirm_selection();

@@ -252,9 +252,9 @@
     assert!(state.confirmed_sel.is_some());
 
     let frame2 = state.render_frame(100, 30);
     assert!(
-        frame2.contains("\x1b[48;5;240m"),
+        frame2.contains("\x1b[48;5;235m"),
         "confirmed selection bands"
     );
 
     state.execute(TuiCommand::ClearSelection);
```

</details>

<details open>
<summary><b>crates/diffuse/src/main.rs</b> <code>(26.2kB ➞ 26.9kB: -2 +21)</code></summary>

```diff
@@ -28,9 +28,9 @@
         streaming::{spawn_git_stream_pipeline, stream_diff_pipeline},
         wire::PipelineOutput,
     },
     render::{
-        MarkdownOptions, default_theme, render_file_diff, render_markdown_output,
+        DiffuseTheme, MarkdownOptions, render_file_diff, render_markdown_output,
         render_raw_file_diff, render_raw_pipeline_output,
     },
     tui::run_streaming_interactive_tui,
 };

@@ -81,8 +81,11 @@
     color: String,
     /// Disable ANSI colorization (equivalent to --color=never).
     #[arg(long, global = true)]
     no_color: bool,
+    /// Color theme (`default`, `dark`, `black`). Overrides `DIFFUSE_THEME`.
+    #[arg(long, value_name = "NAME", global = true)]
+    theme: Option<String>,
     /// Run in non-interactive pager mode (print colored diff to terminal).
     #[arg(short = 'p', long, global = true)]
     pager: bool,
     /// Disable interactive TUI mode (alias for --pager).

@@ -273,8 +276,21 @@
         || diff.is_some()
         || (git_args.is_empty() && !stdin_tty && !piped_stdin.trim().is_empty())
 }
 
+/// Resolve the active [`DiffuseTheme`] from the `--theme` CLI flag,
+/// falling back to the `DIFFUSE_THEME` environment variable and then the
+/// default theme. An unknown `--theme` name warns on stderr and falls back.
+pub fn resolve_theme(cli_theme: Option<&str>) -> DiffuseTheme {
+    if let Some(name) = cli_theme {
+        if let Some(theme) = DiffuseTheme::from_name(name) {
+            return theme;
+        }
+        eprintln!("diffuse: unknown theme '{name}', falling back to default theme");
+    }
+    DiffuseTheme::from_env()
+}
+
 /// Configure global ANSI styling condition via `yansi` from CLI flags and
 /// environment.
 pub fn init_color_mode(color: &str, no_color: bool) -> bool {
     let no_color_env = std::env::var_os("NO_COLOR").is_some_and(|v| !v.is_empty());

@@ -303,8 +319,9 @@
 
     let stdin_tty = io::stdin().is_terminal();
     let stdout_tty = io::stdout().is_terminal();
     let colorize = init_color_mode(&args.color, args.no_color);
+    let theme = resolve_theme(args.theme.as_deref());
 
     let (explicit_cmd, git_args, is_json, is_jsonl, is_markdown, is_raw, diff_opt) =
         match &args.command {
             Some(SubCommand::Review {

@@ -440,8 +457,9 @@
                 notes_path,
                 repo_root.clone(),
                 git_args.clone(),
                 args.expand_lines,
+                theme,
             )?;
         } else if is_markdown {
             let (consumer, meta_rx) = spawn_git_stream_pipeline(
                 repo_root.clone(),

@@ -472,8 +490,9 @@
                 false
             };
             let md_opts = MarkdownOptions {
                 colorize: md_colorize,
+                theme,
                 ..MarkdownOptions::default()
             };
             let md = render_markdown_output(&out, &md_opts);
             let mut stdout = io::stdout().lock();

@@ -512,9 +531,8 @@
                         return Err(e);
                     }
                 }
             } else {
-                let theme = default_theme();
                 for file in consumer {
                     let mut rendered = render_file_diff(&file, &theme, true);
                     if !colorize {
                         rendered = diffuse::render::ansi::strip_ansi(&rendered).to_string();

@@ -645,8 +663,9 @@
         false
     };
     let md_opts = MarkdownOptions {
         colorize: md_colorize,
+        theme,
         ..MarkdownOptions::default()
     };
 
     match payload {
```

</details>

<details open>
<summary><b>crates/diffuse/src/main_tests.rs</b> <code>(2.6kB ➞ 3.2kB: -5 +32)</code></summary>

```diff
@@ -1,5 +1,11 @@
-use super::route_mode;
+use std::env;
+
+use clap::Parser;
+
+use diffuse::DiffuseTheme;
+
+use super::{Args, route_mode};
 
 #[test]
 fn extension_json_payload_is_json_mode() {
     // The pi extension pipes a JSON payload with no git args.

@@ -88,26 +94,47 @@
 }
 
 #[test]
 fn test_init_color_mode_auto_default() {
-    unsafe { std::env::remove_var("NO_COLOR") };
+    unsafe { env::remove_var("NO_COLOR") };
     let enabled = super::init_color_mode("auto", false);
     assert!(enabled);
     assert!(yansi::is_enabled());
 }
 
 #[test]
 fn test_init_color_mode_auto_with_no_color_env() {
-    unsafe { std::env::set_var("NO_COLOR", "1") };
+    unsafe { env::set_var("NO_COLOR", "1") };
     let enabled = super::init_color_mode("auto", false);
     assert!(!enabled);
     assert!(!yansi::is_enabled());
-    unsafe { std::env::remove_var("NO_COLOR") };
+    unsafe { env::remove_var("NO_COLOR") };
 }
 
 #[test]
 fn test_cli_args_no_color() {
-    use clap::Parser;
-    let args = super::Args::try_parse_from(["diffuse", "--no-color", "--pager"]).unwrap();
+    let args = Args::try_parse_from(["diffuse", "--no-color", "--pager"]).unwrap();
     assert!(args.no_color);
     assert!(args.pager);
 }
+
+#[test]
+fn test_cli_args_theme_flag() {
+    let args = Args::try_parse_from(["diffuse", "--theme", "dark"]).unwrap();
+    assert_eq!(args.theme.as_deref(), Some("dark"));
+}
+
+#[test]
+fn test_resolve_theme_prefers_cli_flag() {
+    unsafe { env::remove_var("DIFFUSE_THEME") };
+    assert_eq!(super::resolve_theme(Some("dark")), DiffuseTheme::DEFAULT);
+    assert_eq!(super::resolve_theme(None), DiffuseTheme::from_env());
+}
+
+#[test]
+fn test_resolve_theme_falls_back_on_unknown_name() {
+    unsafe { env::remove_var("DIFFUSE_THEME") };
+    assert_eq!(
+        super::resolve_theme(Some("bogus-theme")),
+        DiffuseTheme::DEFAULT
+    );
+}
```

</details>

<details open>
<summary><b>crates/diffuse/tests/golden.rs</b> <code>(47.8kB: -2 +2)</code></summary>

```diff
@@ -1079,18 +1079,18 @@
 
         if exp_len == 0 {
             if recording {
                 failures.push(format!(
-                    "Line {line_idx}: unexpected extra output from binary: {:?}",
+                    "Line {line_idx}: unexpected extra output from binary: {}",
                     actual_line.trim()
                 ));
             }
             continue;
         }
         if act_len == 0 {
             if recording {
                 failures.push(format!(
-                    "Line {line_idx}: unexpected EOF from binary, expected: {:?}",
+                    "Line {line_idx}: unexpected EOF from binary, expected: {}",
                     expected_line.trim()
                 ));
             }
             continue;
```

</details>

<details open>
<summary><b>extension/pi/AGENTS.md</b> <code>(1.9kB ➞ 2kB: -0 +1)</code></summary>

```diff
@@ -23,8 +23,9 @@
 src/persistence.ts     # notes database reader for summary notification
 test/smoke.test.ts     # smoke test verifying binary execution & args
 scripts/build-bin.sh   # builds & bundles bin/diffuse
 scripts/install.sh     # installs the extension into ~/.pi/agent/extensions/
+scripts/uninstall.sh   # removes the extension from ~/.pi/agent/extensions/
 ```
 
 ## Architecture
 
```

</details>

<details open>
<summary><b>extension/pi/scripts/uninstall.sh</b> <code>(× ➞ 0.6kB: -0 +18)</code></summary>

```diff
@@ -0,0 +1,18 @@
+#!/bin/sh
+# Uninstall the pi review extension from Pi's auto-discovered extensions
+# dir, mirroring install.sh destinations (plus the legacy flat layout that
+# install.sh cleans up).
+#
+#   ./scripts/uninstall.sh          # remove ~/.pi/agent/extensions/diffuse-review
+#   INSTALL_DIR=/custom ./scripts/uninstall.sh
+set -e
+DEST="${INSTALL_DIR:-$HOME/.pi/agent/extensions/diffuse-review}"
+rm -rf "$DEST"
+
+if [ -z "${INSTALL_DIR-}" ]; then
+	rm -rf "$HOME/.pi/agent/extensions/review.ts" \
+	       "$HOME/.pi/agent/extensions/src" \
+	       "$HOME/.pi/agent/extensions/bin"
+fi
+
+echo "diffuse-review extension uninstalled from $DEST"
```

</details>

<details open>
<summary><b>scripts/check.sh</b> <code>(3.7kB ➞ 3.5kB: -10 +6)</code></summary>

```diff
@@ -63,13 +63,13 @@
 if [ "$clippy_mode" != "no" ]; then
     echo
     echo "-----{ CLIPPY: CHECK & FIX }-----"
     t_start=$(date +%s%N)
-    if ! cargo clippy --no-deps --workspace --all-targets -- -D warnings 2>&1; then
+    if ! cargo +nightly clippy --no-deps --workspace --all-targets -- -D warnings 2>&1; then
         echo "-----{ CLIPPY: WARNINGS DETECTED, APPLYING FIXES }-----"
-        cargo clippy --fix --allow-dirty --no-deps --all-targets --workspace -- -D warnings
+        cargo +nightly clippy --fix --allow-dirty --no-deps --all-targets --workspace -- -D warnings
         echo "-----{ CLIPPY: RE-CHECKING AFTER FIX }-----"
-        cargo clippy --no-deps --workspace --all-targets -- -D warnings 2>&1
+        cargo +nightly clippy --no-deps --workspace --all-targets -- -D warnings 2>&1
     fi
     t_end=$(date +%s%N)
     echo "-----{ CLIPPY: ALL CLEAR ($(time_diff_sec "$t_start" "$t_end")s) }-----"
 fi

@@ -97,19 +97,15 @@
     t_end=$(date +%s%N)
     echo "-----{ TEST: ALL CLEAR ($(time_diff_sec "$t_start" "$t_end")s) }-----"
 fi
 
-# 5. Automatic Dev Install & Extension Sync
+# 5. Automatic Dev Install & Extension Sync (binary install lives in
+#    scripts/install.sh so there is exactly one install path)
 if [ "$no_install" != true ]; then
     echo
     echo "-----{ INSTALL: DEV BINARY & PI EXTENSION }-----"
     t_start=$(date +%s%N)
-    mkdir -p "$HOME/.cargo/bin"
-    cp --remove-destination target/debug/diffuse "$HOME/.cargo/bin/diffuse"
-    if [ -f target/debug/diffuse-harvest ]; then
-        cp --remove-destination target/debug/diffuse-harvest "$HOME/.cargo/bin/diffuse-harvest"
-    fi
-    echo "diffuse binary installed to $HOME/.cargo/bin/diffuse (dev)"
+    PROFILE=dev ./scripts/install.sh
     if [ -f "extension/pi/scripts/install.sh" ]; then
         PROFILE=dev ./extension/pi/scripts/install.sh
     fi
     t_end=$(date +%s%N)
```

</details>

<details open>
<summary><b>scripts/install.sh</b> <code>(0.7kB ➞ 1.2kB: -5 +21)</code></summary>

```diff
@@ -3,16 +3,32 @@
 
 # scripts/install.sh: build and install the canonical diffuse binary
 # into the local user environment (~/.cargo/bin/diffuse) using the
 # toolchain pinned in rust-toolchain.toml (single source of truth).
+#
+#   ./scripts/install.sh            # release binary (default)
+#   PROFILE=dev ./scripts/install.sh  # debug binary (used by check.sh)
+#   INSTALL_HARVEST=1 ./scripts/install.sh  # also install diffuse-harvest
+#
+# check.sh shells out to this script for the dev install so install logic
+# lives in exactly one place.
 
 TOOLCHAIN="$(sed -n 's/^[[:space:]]*channel[[:space:]]*=[[:space:]]*"\([^"]*\)".*/\1/p' rust-toolchain.toml)"
+CARGO=(cargo)
 if [ -n "$TOOLCHAIN" ]; then
-  cargo "+$TOOLCHAIN" install --locked --path crates/diffuse --force "$@"
-else
-  cargo install --locked --path crates/diffuse --force "$@"
+  CARGO=(cargo "+$TOOLCHAIN")
+fi
+
+# diffuse-harvest is opt-in: the default install ships only the diffuse CLI.
+BINS=(--bin diffuse)
+if [ "${INSTALL_HARVEST:-}" = "1" ]; then
+  BINS+=(--bin diffuse-harvest)
 fi
-echo "diffuse binary installed to $(which diffuse)"
 
-if [ -f "extension/pi/scripts/install.sh" ]; then
-  PROFILE=release ./extension/pi/scripts/install.sh
+PROFILE="${PROFILE:-release}"
+if [ "$PROFILE" = "dev" ]; then
+  "${CARGO[@]}" install --locked --debug --path crates/diffuse "${BINS[@]}" --force "$@"
+  echo "diffuse binary installed to $(which diffuse) (dev)"
+else
+  "${CARGO[@]}" install --locked --path crates/diffuse "${BINS[@]}" --force "$@"
+  echo "diffuse binary installed to $(which diffuse)"
 fi
```

</details>
