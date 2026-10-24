### Diff Summary

**6 files changed**: **-15** deletions, **+259** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `crates/diffuse-render/src/theme.rs` | `9kB ➞ 10kB` | -2 | +36 |
| `crates/diffuse-render/src/theme/detect.rs` | `6kB` | -2 | +19 |
| `crates/diffuse-render/src/theme/tests.rs` | `24kB ➞ 27kB` | -1 | +54 |
| `crates/diffuse/src/main.rs` | `68kB ➞ 70kB` | -5 | +41 |
| `crates/diffuse/src/main_tests.rs` | `23kB ➞ 24kB` | -5 | +45 |
| `crates/diffuse/tests/cli.rs` | `48kB ➞ 51kB` | -0 | +64 |

<details open>
<summary><b>crates/diffuse-render/src/theme.rs</b> <code>(9kB ➞ 10kB: -2 +36)</code></summary>

```diff
@@ -259,17 +259,33 @@
         out
     }
 
     /// Automatically detect the theme based on the terminal's background mode.
-    /// Falls back to `DiffuseTheme::DEFAULT` when detection is unavailable.
+    /// Environment indicators only — never queries the terminal, so this is
+    /// safe in one-shot (pager/pipe) modes. Falls back to
+    /// `DiffuseTheme::DEFAULT` when detection is unavailable.
     #[must_use]
     pub fn auto_detect() -> Self {
         match detect_terminal_mode() {
             Some(TerminalMode::Light) => Self::LIGHT,
             Some(TerminalMode::Dark) | None => Self::DEFAULT,
         }
     }
 
+    /// Automatically detect the theme, querying the terminal background via
+    /// OSC 11 when the environment tiers are silent. Call ONLY from the
+    /// interactive TUI (see
+    /// [`detect_terminal_mode_interactive`](crate::theme::detect_terminal_mode_interactive)):
+    /// one-shot modes must use [`auto_detect`](Self::auto_detect), or a
+    /// late query response leaks into the shell as typed input.
+    #[must_use]
+    pub fn auto_detect_interactive() -> Self {
+        match detect_terminal_mode_interactive() {
+            Some(TerminalMode::Light) => Self::LIGHT,
+            Some(TerminalMode::Dark) | None => Self::DEFAULT,
+        }
+    }
+
     /// Resolve a theme by name (`"default"`, `"dark"`, `"black"`, `"light"`,
     /// `"white"`, `"auto"`).
     #[must_use]
     pub fn from_name(name: &str) -> Option<Self> {

@@ -282,17 +298,35 @@
     }
 
     /// Resolve the active theme from the `DIFFUSE_THEME` environment variable,
     /// falling back to automated detection if unset or `auto`, and defaulting
-    /// to `default` if invalid.
+    /// to `default` if invalid. Never queries the terminal; safe in any mode.
     #[must_use]
     pub fn from_env() -> Self {
         if let Ok(val) = env::var("DIFFUSE_THEME") {
             Self::from_name(&val).unwrap_or_else(Self::auto_detect)
         } else {
             Self::auto_detect()
         }
     }
+
+    /// [`from_env`](Self::from_env) for interactive sessions: `auto`
+    /// (explicit, unset, or invalid) falls back to the OSC 11 terminal
+    /// query. Call ONLY from the interactive TUI.
+    #[must_use]
+    pub fn from_env_interactive() -> Self {
+        if let Ok(val) = env::var("DIFFUSE_THEME") {
+            if val.trim().eq_ignore_ascii_case("auto") {
+                return Self::auto_detect_interactive();
+            }
+            if let Some(named) = Self::from_name(&val) {
+                return named;
+            }
+            Self::auto_detect_interactive()
+        } else {
+            Self::auto_detect_interactive()
+        }
+    }
 }
 
 pub fn default_theme() -> DiffuseTheme {
     DiffuseTheme::DEFAULT
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/theme/detect.rs</b> <code>(6kB: -2 +19)</code></summary>

```diff
@@ -167,9 +167,12 @@
 /// Detect terminal background color mode across prioritized evaluation tiers:
 /// 1. `DIFFUSE_THEME` environment override
 /// 2. Non-TTY / dumb terminal bypass
 /// 3. `TERM_BACKGROUND` and `COLORFGBG` environment indicators
-/// 4. OSC 11 dynamic query sequence with non-blocking 30ms timeout
+///
+/// Never writes to the terminal: safe in one-shot (pager/pipe/redirect)
+/// modes. The OSC 11 dynamic query lives in
+/// [`detect_terminal_mode_interactive`] only.
 #[must_use]
 pub fn detect_terminal_mode() -> Option<TerminalMode> {
     if let Ok(val) = env::var("DIFFUSE_THEME") {
         match val.trim().to_lowercase().as_str() {

@@ -197,6 +200,20 @@
     {
         return Some(mode);
     }
 
-    query_terminal_mode_osc11()
+    None
+}
+
+/// Full detection pipeline for interactive sessions: the environment tiers
+/// of [`detect_terminal_mode`], then the OSC 11 dynamic query with a
+/// non-blocking 30ms timeout.
+///
+/// Call ONLY when the process owns the terminal for its whole lifetime
+/// (raw mode held, all stdin consumed — the interactive TUI). A one-shot
+/// process that queries and exits can outrun a slow terminal response;
+/// the late reply then arrives as shell input — echoed garbage plus
+/// phantom typed text (`11;rgb:...`).
+#[must_use]
+pub fn detect_terminal_mode_interactive() -> Option<TerminalMode> {
+    detect_terminal_mode().or_else(query_terminal_mode_osc11)
 }
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/theme/tests.rs</b> <code>(24kB ➞ 27kB: -1 +54)</code></summary>

```diff
@@ -1,10 +1,15 @@
-use std::env;
+use std::{env, sync::Mutex};
 
 use diffuse_syntax::color::TokenColor;
 
 use super::*;
 
+/// Serializes the environment-touching tests below: process env is global,
+/// so parallel auto-detect tests would otherwise observe each other's
+/// `DIFFUSE_THEME`/`COLORFGBG` values.
+static ENV_MUTEX: Mutex<()> = Mutex::new(());
+
 #[test]
 fn test_default_theme_token_colors() {
     let theme = DiffuseTheme::DEFAULT;
     let kw_add = theme.render_token(TokenColor::Keyword, "fn", "add", None, None);

@@ -131,8 +136,9 @@
 }
 
 #[test]
 fn test_theme_from_name_and_env() {
+    let _guard = ENV_MUTEX.lock().unwrap();
     assert_eq!(
         DiffuseTheme::from_name("default"),
         Some(DiffuseTheme::DEFAULT)
     );

@@ -730,4 +736,51 @@
     assert_eq!(chr_light_add, "\x1b[38;2;16;128;67m'x'\x1b[39m");
     assert_eq!(chr_light_del, "\x1b[38;2;190;45;55m'x'\x1b[39m");
     assert_eq!(chr_light_ctx, "\x1b[38;2;16;128;67m'x'\x1b[39m");
 }
+
+#[test]
+fn test_theme_auto_interactive_matches_env_tiers() {
+    let _guard = ENV_MUTEX.lock().unwrap();
+    // Interactive auto honors explicit names without querying.
+    unsafe {
+        env::set_var("DIFFUSE_THEME", "light");
+        assert_eq!(DiffuseTheme::auto_detect_interactive(), DiffuseTheme::LIGHT);
+        assert_eq!(DiffuseTheme::from_env_interactive(), DiffuseTheme::LIGHT);
+        env::set_var("DIFFUSE_THEME", "dark");
+        assert_eq!(DiffuseTheme::from_env_interactive(), DiffuseTheme::DEFAULT);
+        // Explicit auto, invalid values, and unset all fall through to the
+        // query-backed pipeline (a non-TTY test session resolves default).
+        env::set_var("DIFFUSE_THEME", "auto");
+        let auto_theme = DiffuseTheme::from_env_interactive();
+        assert!(auto_theme == DiffuseTheme::DEFAULT || auto_theme == DiffuseTheme::LIGHT);
+        env::set_var("DIFFUSE_THEME", "invalid");
+        let invalid_theme = DiffuseTheme::from_env_interactive();
+        assert!(invalid_theme == DiffuseTheme::DEFAULT || invalid_theme == DiffuseTheme::LIGHT);
+        env::remove_var("DIFFUSE_THEME");
+        let unset_theme = DiffuseTheme::from_env_interactive();
+        assert!(unset_theme == DiffuseTheme::DEFAULT || unset_theme == DiffuseTheme::LIGHT);
+    }
+}
+
+#[test]
+fn test_theme_from_name_auto_stays_query_free() {
+    let _guard = ENV_MUTEX.lock().unwrap();
+    // `auto` by name resolves through the environment-only pipeline, so
+    // one-shot callers of `from_name` can never trigger a terminal query.
+    unsafe {
+        env::remove_var("DIFFUSE_THEME");
+        env::remove_var("COLORFGBG");
+        env::remove_var("TERM_BACKGROUND");
+    }
+    let named = DiffuseTheme::from_name("auto");
+    assert!(named.is_some());
+    let safe = DiffuseTheme::auto_detect();
+    assert_eq!(named, Some(safe));
+    // `DIFFUSE_THEME=auto` selects the same query-free pipeline (tier 1
+    // falls through to the lower environment tiers, never to a query).
+    unsafe {
+        env::set_var("DIFFUSE_THEME", "auto");
+        assert_eq!(DiffuseTheme::from_env(), DiffuseTheme::auto_detect());
+        env::remove_var("DIFFUSE_THEME");
+    }
+}
```

</details>

<details open>
<summary><b>crates/diffuse/src/main.rs</b> <code>(68kB ➞ 70kB: -5 +41)</code></summary>

```diff
@@ -339,9 +339,11 @@
         global = true,
         help_heading = "Theme & Styling",
         help = "Color theme: 'auto', 'default'/'dark', 'light'",
         long_help = "Color palette theme for terminal rendering. \
-'auto' (default) queries terminal background luminance via OSC 11 / COLORFGBG; \
+'auto' (default) detects the background via COLORFGBG / environment, and via \
+an OSC 11 terminal query in interactive TUI mode only (one-shot pager/pipe \
+modes never query, so nothing can leak into the shell); \
 'default'/'dark' applies deep dark theme; 'light' applies high-contrast light theme. \
 Overrides the DIFFUSE_THEME environment variable."
     )]
     theme: Option<String>,

@@ -1290,17 +1292,34 @@
 
 /// Resolve the active [`DiffuseTheme`] from the `--theme` CLI flag,
 /// falling back to the `DIFFUSE_THEME` environment variable and then the
 /// default theme. An unknown `--theme` name warns on stderr and falls back.
-pub fn resolve_theme(cli_theme: Option<&str>) -> DiffuseTheme {
+///
+/// `interactive` must be true only when the process owns the terminal for
+/// its whole lifetime (the fullscreen TUI): only then may `auto` issue the
+/// OSC 11 background query. One-shot modes (`-p`, pipes, redirects) always
+/// resolve without touching the terminal, so no late query response can
+/// leak into the shell as typed input.
+pub fn resolve_theme(cli_theme: Option<&str>, interactive: bool) -> DiffuseTheme {
     if let Some(name) = cli_theme {
+        if name.trim().eq_ignore_ascii_case("auto") {
+            return if interactive {
+                DiffuseTheme::auto_detect_interactive()
+            } else {
+                DiffuseTheme::auto_detect()
+            };
+        }
         if let Some(theme) = DiffuseTheme::from_name(name) {
             return theme;
         }
         eprintln!("diffuse: unknown theme '{name}', falling back to default theme");
     }
+    if interactive {
+        DiffuseTheme::from_env_interactive()
+    } else {
-    DiffuseTheme::from_env()
+        DiffuseTheme::from_env()
-}
+    }
+}
 
 /// Configure global ANSI styling condition via `yansi` from CLI flags and
 /// environment.
 pub fn init_color_mode(color: &str, no_color: bool) -> bool {

@@ -1334,9 +1353,8 @@
 
     let stdin_tty = io::stdin().is_terminal();
     let stdout_tty = io::stdout().is_terminal();
     let colorize = init_color_mode(&args.color, args.no_color);
-    let theme = resolve_theme(args.theme.as_deref());
 
     let workers = args
         .jobs
         .unwrap_or_else(streaming::default_worker_count)

@@ -1482,8 +1500,15 @@
         // Interactive TUI only when both ends are real terminals and not in
         // pager or markdown mode; any piped or redirected end falls
         // back to the full ANSI or Markdown render.
         if !no_tui && stdin_tty && stdout_tty {
+            // Theme resolves here — TUI takeover is now certain, so `auto`
+            // may issue the OSC 11 background query: the app owns the
+            // terminal (raw mode, full stdin consumption) for its whole
+            // lifetime, and any late response lands in its own event loop,
+            // never in the shell. Every other branch below resolves
+            // query-free.
+            let theme = resolve_theme(args.theme.as_deref(), true);
             let (consumer, meta_rx) = spawn_git_stream_pipeline(
                 repo_root.clone(),
                 git_args.clone(),
                 Vec::new(),

@@ -1513,8 +1538,11 @@
                 show_resolved,
                 show_source,
             )?;
         } else if is_markdown {
+            // One-shot render: resolve query-free so no terminal response
+            // can outrun process exit and leak into the shell.
+            let theme = resolve_theme(args.theme.as_deref(), false);
             let (consumer, meta_rx) = spawn_git_stream_pipeline(
                 repo_root.clone(),
                 git_args.clone(),
                 Vec::new(),

@@ -1558,8 +1586,10 @@
                 return Err(e);
             }
             let _ = stdout.flush();
         } else {
+            // One-shot render: resolve query-free (see markdown branch).
+            let theme = resolve_theme(args.theme.as_deref(), false);
             let (consumer, meta_rx) = spawn_git_stream_pipeline(
                 repo_root.clone(),
                 git_args.clone(),
                 Vec::new(),

@@ -1641,8 +1671,11 @@
             .with_cluster_product_cap(args.cluster_budget)
             .with_cluster_bandwidth_min(args.cluster_bandwidth_min)
             .with_cluster_bandwidth_slack(args.cluster_bandwidth_slack);
 
+        // One-shot path (raw/jsonl/json render, no TUI): resolve query-free
+        // so no terminal response can outrun process exit.
+        let theme = resolve_theme(args.theme.as_deref(), false);
         let (consumer, meta_rx) = spawn_git_stream_pipeline(
             repo_root,
             git_args,
             Vec::new(),

@@ -1704,8 +1737,11 @@
             }
         }
     };
 
+    // JSON-contract tail path: one-shot by construction, resolve query-free.
+    let theme = resolve_theme(args.theme.as_deref(), false);
+
     let payload: InputPayload = serde_json::from_str(&raw).unwrap_or_else(|_| {
         InputPayload::Single(Box::new(Input {
             diff: raw,
             ..Default::default()
```

</details>

<details open>
<summary><b>crates/diffuse/src/main_tests.rs</b> <code>(23kB ➞ 24kB: -5 +45)</code></summary>

```diff
@@ -130,21 +130,61 @@
 #[test]
 fn test_resolve_theme_prefers_cli_flag() {
     let _guard = ENV_MUTEX.lock().unwrap();
     unsafe { env::remove_var("DIFFUSE_THEME") };
-    assert_eq!(super::resolve_theme(Some("dark")), DiffuseTheme::DEFAULT);
-    assert_eq!(super::resolve_theme(Some("light")), DiffuseTheme::LIGHT);
-    let auto_theme = super::resolve_theme(Some("auto"));
+    assert_eq!(
+        super::resolve_theme(Some("dark"), false),
+        DiffuseTheme::DEFAULT
+    );
+    assert_eq!(
+        super::resolve_theme(Some("light"), false),
+        DiffuseTheme::LIGHT
+    );
+    let auto_theme = super::resolve_theme(Some("auto"), false);
     assert!(auto_theme == DiffuseTheme::DEFAULT || auto_theme == DiffuseTheme::LIGHT);
-    assert_eq!(super::resolve_theme(None), DiffuseTheme::from_env());
+    assert_eq!(super::resolve_theme(None, false), DiffuseTheme::from_env());
+}
+
+/// One-shot (non-interactive) resolution must stay on the environment-only
+/// pipeline even for explicit `auto`: no OSC 11 query may be issued, so no
+/// late terminal response can leak into the shell as typed input. (The
+/// pty end-to-end test `pty_one_shot_run_never_emits_osc11_background_query`
+/// proves the byte-level absence; here the routing inputs are pinned.)
+#[test]
+fn test_resolve_theme_non_interactive_auto_matches_env_only() {
+    let _guard = ENV_MUTEX.lock().unwrap();
+    unsafe {
+        env::remove_var("DIFFUSE_THEME");
+        env::remove_var("COLORFGBG");
+        env::remove_var("TERM_BACKGROUND");
+    }
+    // Named themes resolve identically in both modes (no query either way).
+    assert_eq!(
+        super::resolve_theme(Some("dark"), false),
+        super::resolve_theme(Some("dark"), true)
+    );
+    assert_eq!(
+        super::resolve_theme(Some("light"), false),
+        super::resolve_theme(Some("light"), true)
+    );
+    // Explicit auto in a non-TTY test session falls back to the default;
+    // the interactive arm may only add the query, never change env tiers.
+    let auto_safe = super::resolve_theme(Some("auto"), false);
+    assert!(auto_safe == DiffuseTheme::DEFAULT || auto_safe == DiffuseTheme::LIGHT);
+    unsafe {
+        env::set_var("DIFFUSE_THEME", "light");
+        assert_eq!(super::resolve_theme(None, false), DiffuseTheme::LIGHT);
+        assert_eq!(super::resolve_theme(None, true), DiffuseTheme::LIGHT);
+        env::remove_var("DIFFUSE_THEME");
+    }
 }
 
 #[test]
 fn test_resolve_theme_falls_back_on_unknown_name() {
     let _guard = ENV_MUTEX.lock().unwrap();
     unsafe { env::remove_var("DIFFUSE_THEME") };
     assert_eq!(
-        super::resolve_theme(Some("bogus-theme")),
+        super::resolve_theme(Some("bogus-theme"), false),
         DiffuseTheme::DEFAULT
     );
 }
 
```

</details>

<details open>
<summary><b>crates/diffuse/tests/cli.rs</b> <code>(48kB ➞ 51kB: -0 +64)</code></summary>

```diff
@@ -1587,4 +1587,68 @@
     assert!(stdout_staged.contains("Note on c2 file a"));
     assert!(stdout_staged.contains("Note on c2 doc"));
     assert!(!stdout_staged.contains("Note on c1"));
 }
+
+/// Regression: one-shot runs must never emit the OSC 11 background query
+/// (`ESC ] 11 ; ?`). The terminal answers with its background color as
+/// *input*; when the 30ms read times out, the late response leaks into the
+/// shell as echoed garbage and phantom typed text (`11;rgb:...`).
+/// Only the interactive TUI (which owns the terminal for its whole
+/// lifetime) may query. Covers both the reported `diffuse -p` and the bare
+/// early-exit path (which never reaches TUI takeover).
+#[cfg(unix)]
+#[test]
+fn pty_one_shot_run_never_emits_osc11_background_query() {
+    use std::io::Read;
+
+    for extra_args in [&[] as &[&str], &["-p"] as &[&str]] {
+        let pty = nix::pty::openpty(None, None).expect("openpty failed");
+        let mut master = File::from(pty.master);
+        let slave = File::from(pty.slave);
+
+        // Scrub every env indicator so detection can only succeed via query;
+        // force a query-capable TERM so the test is not vacuous.
+        let dir = tempfile::tempdir().unwrap();
+        let child = Command::new(env!("CARGO_BIN_EXE_diffuse"))
+            .current_dir(dir.path())
+            .args(extra_args)
+            .stdin(slave.try_clone().unwrap())
+            .stdout(slave)
+            .stderr(Stdio::piped())
+            .env("TERM", "xterm")
+            .env_remove("DIFFUSE_THEME")
+            .env_remove("COLORFGBG")
+            .env_remove("TERM_BACKGROUND")
+            .spawn()
+            .unwrap();
+
+        // Drain the pty master on a side thread. Break on EOF *or* read error:
+        // Linux reports EIO instead of EOF once the slave side closes.
+        let reader = std::thread::spawn(move || {
+            let mut buf = Vec::new();
+            let mut chunk = [0u8; 256];
+            loop {
+                match master.read(&mut chunk) {
+                    Ok(0) => break,
+                    Ok(n) => buf.extend_from_slice(&chunk[..n]),
+                    Err(_) => break,
+                }
+            }
+            buf
+        });
+
+        let out = child.wait_with_output().unwrap();
+        let pty_bytes = reader.join().expect("pty reader thread panicked");
+
+        assert_eq!(
+            out.status.code(),
+            Some(2),
+            "must exit 2 on non-repo dir (args {extra_args:?}, stderr: {})",
+            String::from_utf8_lossy(&out.stderr)
+        );
+        assert!(
+            !pty_bytes.windows(5).any(|w| w == b"]11;?"),
+            "one-shot run {extra_args:?} must not emit the OSC 11 query, pty saw: {pty_bytes:?}"
+        );
+    }
+}
```

</details>
