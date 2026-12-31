### Diff Summary

**119 files changed**: **-1920** deletions, **+4510** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `scripts/check.sh` | `7kB +0.9kB` | -1 | +25 |
| `scripts/target.sh` | `12kB +276B` | -0 | +10 |
| `.github/workflows/dist.yml` | `12kB +2.4kB` | -5 | +80 |
| `crates/diffuse/Cargo.toml` | `1.3kB +107B` | -1 | +5 |
| `crates/diffuse-core/src/big_hunk_perf_tests.rs` | `5kB +31B` | -4 | +5 |
| `crates/diffuse-core/src/counts.rs` | `6kB +10B` | -1 | +1 |
| `crates/diffuse-core/src/ctx_split.rs` | `11kB +36B` | -2 | +2 |
| `crates/diffuse-core/src/logging.rs` | `12kB +155B` | -2 | +7 |
| `crates/diffuse-core/src/moves.rs` | `66kB +30B` | -3 | +3 |
| `crates/diffuse-core/src/spec.rs` | `23kB +0.8kB` | -36 | +54 |
| `crates/diffuse-core/src/streaming.rs` | `43kB +210B` | -35 | +43 |
| `crates/diffuse-git/src/objects.rs` | `12kB +384B` | -31 | +41 |
| `crates/diffuse-git/src/path.rs` | `6kB +160B` | -55 | +56 |
| `crates/diffuse-git/src/rename.rs` | `18kB +139B` | -11 | +14 |
| `crates/diffuse-git/src/repository.rs` | `15kB +67B` | -3 | +7 |
| `crates/diffuse-git/src/status.rs` | `33kB −88B` | -74 | +70 |
| `crates/diffuse-git/src/tests.rs` | `86kB +3.4kB` | -87 | +197 |
| `crates/diffuse-parse/src/diff.rs` | `15kB +139B` | -3 | +7 |
| `crates/diffuse-parse/src/error.rs` | `3.4kB +90B` | -4 | +7 |
| `crates/diffuse-parse/src/file.rs` | `10kB +1.9kB` | -18 | +84 |
| `crates/diffuse-parse/src/lib.rs` | `1.2kB +195B` | -0 | +5 |
| `crates/diffuse-parse/src/pathspec.rs` | `28kB +9kB` | -94 | +365 |
| `crates/diffuse-parse/src/tests.rs` | `27kB +3.2kB` | -22 | +103 |
| `crates/diffuse-render/src/notes.rs` | `21kB +14B` | -1 | +1 |
| `crates/diffuse-tui/src/actions.rs` | `9kB +143B` | -2 | +5 |
| `crates/diffuse-tui/src/file_browser.rs` | `34kB +9kB` | -20 | +284 |
| `crates/diffuse-tui/src/finder.rs` | `4.5kB +176B` | -6 | +12 |
| `crates/diffuse-tui/src/lib.rs` | `29kB +248B` | -8 | +14 |
| `crates/diffuse-tui/src/types.rs` | `14kB +99B` | -5 | +8 |
| `crates/diffuse-tui/src/watcher.rs` | `27kB −260B` | -17 | +13 |
| `crates/diffuse/src/main.rs` | `1.4kB +29B` | -0 | +1 |
| `crates/diffuse/src/main_tests.rs` | `33kB +154B` | -15 | +15 |
| `crates/diffuse/tests/cli.rs` | `141kB +13kB` | -87 | +410 |
| `crates/diffuse/tests/golden.rs` | `140kB +498B` | -64 | +77 |
| `crates/diffuse-core/src/collapse/tests.rs` | `139kB +18B` | -1 | +1 |
| `crates/diffuse-core/src/git/blob.rs` | `1kB +12B` | -1 | +1 |
| `crates/diffuse-core/src/git/load.rs` | `13kB −127B` | -32 | +36 |
| `crates/diffuse-core/src/git/mod.rs` | `7kB +254B` | -23 | +28 |
| `crates/diffuse-core/src/git/stream.rs` | `9kB +54B` | -4 | +10 |
| `crates/diffuse-core/src/git/tests.rs` | `19kB +480B` | -21 | +52 |
| `crates/diffuse-core/src/notes/note.rs` | `9kB +81B` | -3 | +5 |
| `crates/diffuse-core/src/notes/store.rs` | `18kB +2kB` | -24 | +85 |
| `crates/diffuse-core/src/parse/tests.rs` | `10kB +226B` | -18 | +20 |
| `crates/diffuse-core/src/pipeline/context.rs` | `12kB +14B` | -1 | +1 |
| `crates/diffuse-core/src/pipeline/file.rs` | `36kB +91B` | -6 | +9 |
| `crates/diffuse-core/src/pipeline/mod.rs` | `11kB +25B` | -11 | +11 |
| `crates/diffuse-core/src/pipeline/tests.rs` | `125kB +212B` | -36 | +40 |
| `crates/diffuse-core/src/repo/tests.rs` | `11kB +92B` | -1 | +2 |
| `crates/diffuse-core/src/resurface/tests.rs` | `17kB +34B` | -5 | +5 |
| `crates/diffuse-core/src/shift/tests.rs` | `17kB +70B` | -5 | +5 |
| `crates/diffuse-core/src/streaming/tests.rs` | `19kB +301B` | -36 | +40 |
| `crates/diffuse-core/src/wire/file.rs` | `24kB +182B` | -134 | +151 |
| `crates/diffuse-core/src/wire/jsonl.rs` | `12kB +327B` | -9 | +18 |
| `crates/diffuse-core/src/wire/note.rs` | `2.4kB +92B` | -2 | +8 |
| `crates/diffuse-core/src/wire/pipeline.rs` | `6kB +0.6kB` | -28 | +56 |
| `crates/diffuse-core/src/wire/tests.rs` | `32kB +42B` | -3 | +3 |
| `crates/diffuse-git/src/diff/file.rs` | `6kB +51B` | -17 | +18 |
| `crates/diffuse-git/src/diff/repo.rs` | `23kB −0.6kB` | -47 | +37 |
| `crates/diffuse-git/src/mutation/checkpoint.rs` | `3.1kB −65B` | -3 | +2 |
| `crates/diffuse-git/src/mutation/discard.rs` | `2.5kB +232B` | -10 | +16 |
| `crates/diffuse-git/src/mutation/stage.rs` | `8kB +355B` | -26 | +41 |
| `crates/diffuse-git/src/types/compare.rs` | `7kB +232B` | -8 | +13 |
| `crates/diffuse-render/src/diff/header.rs` | `14kB +129B` | -4 | +10 |
| `crates/diffuse-render/src/diff/tests.rs` | `63kB +169B` | -48 | +50 |
| `crates/diffuse-render/src/markdown/diff.rs` | `16kB +136B` | -15 | +22 |
| `crates/diffuse-render/src/markdown/tests.rs` | `48kB +97B` | -24 | +26 |
| `crates/diffuse-render/src/theme/detect.rs` | `11kB +20B` | -3 | +3 |
| `crates/diffuse-render/src/theme/loader.rs` | `12kB +0.6kB` | -21 | +41 |
| `crates/diffuse-syntax/src/registry/map.rs` | `26kB +2.2kB` | -0 | +50 |
| `crates/diffuse-tui/src/actions/tests.rs` | `12kB +132B` | -13 | +17 |
| `crates/diffuse-tui/src/app/init.rs` | `10kB +17B` | -2 | +2 |
| `crates/diffuse-tui/src/app/mod.rs` | `9kB +20B` | -1 | +2 |
| `crates/diffuse-tui/src/app/query.rs` | `6kB +50B` | -5 | +5 |
| `crates/diffuse-tui/src/app/tests.rs` | `183kB +217B` | -44 | +47 |
| `crates/diffuse-tui/src/editor/external.rs` | `6kB +0.5kB` | -13 | +22 |
| `crates/diffuse-tui/src/editor/tests.rs` | `19kB +2.4kB` | -0 | +65 |
| `crates/diffuse-tui/src/event/tests.rs` | `50kB +30B` | -6 | +6 |
| `crates/diffuse-tui/src/finder/tests.rs` | `2.4kB +25B` | -3 | +3 |
| `crates/diffuse-tui/src/view/file_browser.rs` | `14kB −5B` | -1 | +1 |
| `crates/diffuse-tui/src/view/status_layout.rs` | `17kB +248B` | -10 | +11 |
| `crates/diffuse-tui/src/watcher/tests.rs` | `27kB +49B` | -7 | +10 |
| `crates/diffuse-tui/tests/integration/app.rs` | `198kB +136B` | -20 | +20 |
| `crates/diffuse-tui/tests/integration/watcher.rs` | `18kB +82B` | -10 | +10 |
| `crates/diffuse/src/cli/args.rs` | `45kB +31B` | -9 | +10 |
| `crates/diffuse/src/cli/complete.rs` | `21kB +2.9kB` | -86 | +155 |
| `crates/diffuse/src/cli/dispatch.rs` | `31kB −24B` | -32 | +31 |
| `crates/diffuse/src/cli/theme.rs` | `3.9kB +134B` | -5 | +10 |
| `crates/diffuse/src/notes_cli/add.rs` | `18kB +2.9kB` | -27 | +100 |
| `crates/diffuse/src/notes_cli/list.rs` | `7kB +254B` | -8 | +14 |
| `crates/diffuse/src/notes_cli/mod.rs` | `3kB −71B` | -6 | +2 |
| `crates/diffuse/src/notes_cli/mutate.rs` | `7kB +150B` | -2 | +4 |
| `crates/diffuse/src/notes_cli/span.rs` | `5kB +74B` | -6 | +10 |
| `crates/diffuse/src/notes_cli/tests.rs` | `7kB +3.9kB` | -0 | +110 |
| `crates/diffuse-core/src/wire/jsonl/tests.rs` | `45kB +7kB` | -21 | +224 |
| `crates/diffuse-tui/src/app/collapse/tests.rs` | `38kB +87B` | -17 | +18 |
| `crates/diffuse-tui/src/app/flat/tests.rs` | `26kB +112B` | -12 | +19 |
| `crates/diffuse-tui/src/app/geometry/tests.rs` | `48kB +50B` | -10 | +11 |
| `crates/diffuse-tui/src/app/geometry/vis.rs` | `37kB +56B` | -7 | +14 |
| `crates/diffuse-tui/src/app/navigation/tests.rs` | `51kB +175B` | -32 | +43 |
| `crates/diffuse-tui/src/app/notes/draft.rs` | `8kB +2B` | -1 | +1 |
| `crates/diffuse-tui/src/app/notes/mutations.rs` | `9kB +4B` | -2 | +2 |
| `crates/diffuse-tui/src/app/notes/tests.rs` | `67kB +176B` | -16 | +23 |
| `crates/diffuse-tui/src/app/render/ratatui.rs` | `18kB +185B` | -6 | +8 |
| `crates/diffuse-tui/src/app/render/viewport.rs` | `41kB +10B` | -1 | +1 |
| `crates/diffuse-tui/src/app/selection/tests.rs` | `8kB +127B` | -6 | +14 |
| `crates/diffuse-tui/src/app/sync/reload.rs` | `11kB +33B` | -5 | +6 |
| `crates/diffuse-tui/src/app/sync/tests.rs` | `12kB +242B` | -24 | +32 |
| `crates/diffuse-tui/src/view/diff_grid/file.rs` | `8kB −39B` | -22 | +20 |
| `crates/diffuse-tui/src/view/diff_grid/tests.rs` | `35kB +74B` | -11 | +13 |
| `crates/diffuse-tui/src/view/header/status.rs` | `2.4kB +23B` | -1 | +3 |
| `crates/diffuse-tui/src/view/header/tests.rs` | `42kB +133B` | -20 | +22 |
| `crates/diffuse-tui/src/view/header/text.rs` | `4.2kB +85B` | -9 | +9 |
| `crates/diffuse-tui/src/view/modals/path.rs` | `7kB +3.4kB` | -13 | +97 |
| `crates/diffuse-tui/src/view/modals/tests.rs` | `37kB +58B` | -7 | +9 |
| `crates/diffuse/src/bin/harvest/args.rs` | `3.8kB +110B` | -4 | +8 |
| `crates/diffuse/src/bin/harvest/fixture.rs` | `3.2kB +32B` | -3 | +8 |
| `crates/diffuse/src/bin/harvest/main.rs` | `12kB −31B` | -4 | +5 |
| `crates/diffuse/src/bin/harvest/tests.rs` | `6kB +91B` | -3 | +6 |
| `crates/diffuse-parse/src/path.rs` | `added, +9kB` | -0 | +280 |

<details open>
<summary><b>scripts/check.sh</b> <code>(7kB +0.9kB: -1 +25)</code></summary>

```diff
@@ -11,8 +11,9 @@
 # Default modes
 fmt_mode=apply
 clippy_mode=apply
 no_test=false
+no_cross=false
 no_install=false
 TARGET_EXPLICIT=false
 if [ -n "${TARGET:-}" ] || [ -n "${DIFFUSE_TARGET:-}" ]; then
     TARGET_EXPLICIT=true

@@ -33,8 +34,12 @@
         --no-test)
             no_test=true
             shift
             ;;
+        --no-cross)
+            no_cross=true
+            shift
+            ;;
         --no-install)
             no_install=true
             shift
             ;;

@@ -167,9 +172,28 @@
         echo "All test targets were compiled and verified successfully."
     fi
 fi
 
-# 5. Automatic Dev Install
+# 5. Cross-target compile check across all non-host CI release targets
+if [ "$no_cross" != true ] && [ "$TARGET_EXPLICIT" != true ]; then
+    echo
+    echo "-----{ CROSS-CHECK: CI RELEASE TARGETS (TESTS) }-----"
+    t_start=$(date +%s%N)
+    cross_count=0
+    for cross_target in "${CI_RELEASE_TARGETS[@]}"; do
+        if [ "$cross_target" = "$HOST_TARGET" ]; then
+            continue
+        fi
+        ensure_toolchain_and_target "$cross_target" false
+        echo "Checking $cross_target..."
+        RUSTFLAGS="-D warnings" cargo check --workspace --tests --no-default-features --target "$cross_target" --quiet
+        cross_count=$((cross_count + 1))
+    done
+    t_end=$(date +%s%N)
+    echo "-----{ CROSS-CHECK: ALL CLEAR (${cross_count} targets, $(time_diff_sec "$t_start" "$t_end")s) }-----"
+fi
+
+# 6. Automatic Dev Install
 if [ "$no_install" != true ]; then
     echo
     echo "-----{ INSTALL: DEV BINARY }-----"
     t_start=$(date +%s%N)
```

</details>

<details open>
<summary><b>scripts/target.sh</b> <code>(12kB +276B: -0 +10)</code></summary>

```diff
@@ -91,8 +91,18 @@
     "aarch64-pc-windows-msvc"
     "aarch64-linux-android"
 )
 
+# Release matrix targets built and verified in .github/workflows/dist.yml
+CI_RELEASE_TARGETS=(
+    "x86_64-unknown-linux-gnu"
+    "x86_64-unknown-linux-musl"
+    "aarch64-unknown-linux-musl"
+    "x86_64-apple-darwin"
+    "aarch64-apple-darwin"
+    "x86_64-pc-windows-msvc"
+)
+
 # Detect host target triple
 detect_host_target() {
     local host=""
     if command -v rustc >/dev/null 2>&1; then
```

</details>

<details open>
<summary><b>.github/workflows/dist.yml</b> <code>(12kB +2.4kB: -5 +80)</code></summary>

```diff
@@ -11,9 +11,9 @@
   actions: write
 
 jobs:
   check:
-    name: Check & Test
+    name: Format, Clippy & Cross-Check
     runs-on: ubuntu-latest
     steps:
       - name: Checkout repository
         uses: actions/checkout@v7

@@ -30,8 +30,9 @@
         uses: dtolnay/rust-toolchain@master
         with:
           toolchain: 1.100.0
           components: clippy
+          targets: x86_64-unknown-linux-musl,aarch64-unknown-linux-musl,x86_64-apple-darwin,aarch64-apple-darwin,x86_64-pc-windows-msvc
 
       - name: Cache Cargo artifacts
         uses: Swatinem/rust-cache@v2
 

@@ -40,13 +41,87 @@
 
       - name: Check clippy
         run: cargo clippy --no-deps --workspace --all-targets -- -D warnings
 
-      - name: Build all workspace targets
-        run: cargo test --no-run --workspace --all-targets
+      - name: Cross-check all non-host release targets (tests)
+        shell: bash
+        run: |
+          for t in \
+            x86_64-unknown-linux-musl \
+            aarch64-unknown-linux-musl \
+            x86_64-apple-darwin \
+            aarch64-apple-darwin \
+            x86_64-pc-windows-msvc; do
+            echo "Checking $t..."
+            RUSTFLAGS="-D warnings" cargo check --workspace --tests --no-default-features --target "$t" --quiet
+          done
+
+  test:
+    name: Test (${{ matrix.target }})
+    runs-on: ${{ matrix.os }}
+    strategy:
+      fail-fast: false
+      matrix:
+        include:
+          - target: x86_64-unknown-linux-gnu
+            os: ubuntu-latest
+            musl: false
+          - target: x86_64-unknown-linux-musl
+            os: ubuntu-latest
+            musl: true
+          - target: aarch64-unknown-linux-musl
+            os: ubuntu-24.04-arm
+            musl: true
+          - target: x86_64-apple-darwin
+            os: macos-15-intel
+            musl: false
+          - target: aarch64-apple-darwin
+            os: macos-latest
+            musl: false
+          - target: x86_64-pc-windows-msvc
+            os: windows-latest
+            musl: false
+    steps:
+      - name: Preserve LF line endings on Windows
+        if: runner.os == 'Windows'
+        shell: bash
+        run: git config --global core.autocrlf false
+
+      - name: Checkout repository
+        uses: actions/checkout@v7
+        with:
+          submodules: true
+
+      - name: Install Rust toolchain
+        uses: dtolnay/rust-toolchain@master
+        with:
+          toolchain: 1.100.0
+          targets: ${{ matrix.target }}
+
+      - name: Install musl-tools
+        if: matrix.musl
+        run: |
+          sudo apt-get update -y
+          sudo apt-get install -y musl-tools
+
+      - name: Cache Cargo artifacts
+        uses: Swatinem/rust-cache@v2
+        with:
+          key: test-${{ matrix.target }}
+
+      - name: Build all workspace test targets
+        shell: bash
+        env:
+          CC_x86_64_unknown_linux_musl: musl-gcc
+          CC_aarch64_unknown_linux_musl: musl-gcc
+        run: cargo test --no-run --workspace --all-targets --target ${{ matrix.target }}
 
       - name: Run workspace tests (including doctests)
-        run: cargo test --workspace
+        shell: bash
+        env:
+          CC_x86_64_unknown_linux_musl: musl-gcc
+          CC_aarch64_unknown_linux_musl: musl-gcc
+        run: cargo test --workspace --target ${{ matrix.target }}
 
   prune:
     name: Prune Stale Artifacts
     if: github.ref == 'refs/heads/release' && github.event_name == 'push'

@@ -62,9 +137,9 @@
         run: python3 .github/scripts/prune-artifacts.py
 
   release-build:
     name: Build Release (${{ matrix.target }})
-    needs: [check, prune]
+    needs: [check, test, prune]
     if: github.ref == 'refs/heads/release' && github.event_name == 'push'
     runs-on: ${{ matrix.os }}
     strategy:
       fail-fast: false
```

</details>

<details open>
<summary><b>crates/diffuse/Cargo.toml</b> <code>(1.3kB +107B: -1 +5)</code></summary>

```diff
@@ -5,8 +5,10 @@
 license.workspace = true
 description = "diff-engine token-stream & terminal renderer"
 
 [features]
+default = ["mimalloc"]
+mimalloc = ["dep:mimalloc"]
 harvest = ["dep:flate2"]
 
 [lib]
 name = "diffuse"

@@ -38,15 +40,17 @@
 clap_complete = { workspace = true }
 serde = { workspace = true }
 serde_json = { workspace = true }
 flate2 = { workspace = true, optional = true }
-mimalloc = { workspace = true }
+mimalloc = { workspace = true, optional = true }
 tracing = { workspace = true }
 tracing-subscriber = { workspace = true }
 yansi = { workspace = true }
 
 [dev-dependencies]
 difflib = { workspace = true }
-libc = { workspace = true }
 rayon = { workspace = true }
 tempfile = { workspace = true }
+
+[target.'cfg(unix)'.dev-dependencies]
+libc = { workspace = true }
 nix = { version = "0.31", features = ["term"] }
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/big_hunk_perf_tests.rs</b> <code>(5kB +31B: -4 +5)</code></summary>

```diff
@@ -4,8 +4,9 @@
 
 use std::{
     collections::HashMap,
     fs,
+    path::PathBuf,
     time::{Duration, Instant},
 };
 
 use crate::{PipelineOptions, pipeline::run_pipeline_full};

@@ -56,11 +57,11 @@
         diff.push_str(l);
         diff.push('\n');
     }
     let mut new_content = HashMap::new();
-    new_content.insert("render.txt".to_string(), new_lines.join("\n") + "\n");
+    new_content.insert(PathBuf::from("render.txt"), new_lines.join("\n") + "\n");
     let mut old_content = HashMap::new();
-    old_content.insert("render.txt".to_string(), old_lines.join("\n") + "\n");
+    old_content.insert(PathBuf::from("render.txt"), old_lines.join("\n") + "\n");
 
     let t = Instant::now();
     let out = run_pipeline_full(
         &diff,

@@ -122,11 +123,11 @@
         diff.push_str(l);
         diff.push('\n');
     }
     let mut new_content = HashMap::new();
-    new_content.insert("render.txt".to_string(), new_lines.join("\n") + "\n");
+    new_content.insert(PathBuf::from("render.txt"), new_lines.join("\n") + "\n");
     let mut old_content = HashMap::new();
-    old_content.insert("render.txt".to_string(), old_lines.join("\n") + "\n");
+    old_content.insert(PathBuf::from("render.txt"), old_lines.join("\n") + "\n");
 
     let t = Instant::now();
     let out = run_pipeline_full(
         &diff,
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/counts.rs</b> <code>(6kB +10B: -1 +1)</code></summary>

```diff
@@ -156,9 +156,9 @@
 /// returns `notes: 0`. The pipeline (`process_single_diff_file`) stamps the
 /// real count onto `OutputFile::counts.notes` after attaching the file's
 /// notes, which feeds the per-file header counts and the
 /// [`crate::wire::PipelineOutput::total_counts`] aggregate.
-#[tracing::instrument(level = "trace", ret, skip(f), fields(path = %f.path))]
+#[tracing::instrument(level = "trace", ret, skip(f), fields(path = %f.path.display()))]
 pub fn file_counts(f: &DiffFile) -> FileCounts {
     let mut adds = 0usize;
     let mut dels = 0usize;
     let mut mods = 0usize;
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/ctx_split.rs</b> <code>(11kB +36B: -2 +2)</code></summary>

```diff
@@ -219,9 +219,9 @@
 
         let files = crate::parse::parse_diff(&patch).unwrap();
         let f = files
             .into_iter()
-            .find(|f| f.path.contains("dispatch.rs"))
+            .find(|f| f.path.to_string_lossy().contains("dispatch.rs"))
             .expect("dispatch.rs must parse");
         let out = crate::pipeline::process_single_diff_file(
             f,
             Some(new.as_str()),

@@ -273,9 +273,9 @@
 
         let files = crate::parse::parse_diff(&patch).unwrap();
         let f = files
             .into_iter()
-            .find(|f| f.path.contains("dispatch.rs"))
+            .find(|f| f.path.to_string_lossy().contains("dispatch.rs"))
             .expect("dispatch.rs must parse");
         let out = crate::pipeline::process_single_diff_file(
             f,
             Some(new.as_str()),
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/logging.rs</b> <code>(12kB +155B: -2 +7)</code></summary>

```diff
@@ -223,10 +223,15 @@
     ) -> fmt::Result {
         let meta = event.metadata();
 
         if let Some(file) = meta.file() {
-            let parts: Vec<&str> = file.rsplit('/').take(2).collect();
-            let display = parts.iter().rev().copied().collect::<Vec<_>>().join("/");
+            let parts: Vec<String> = Path::new(file)
+                .components()
+                .rev()
+                .take(2)
+                .map(|c| c.as_os_str().to_string_lossy().into_owned())
+                .collect();
+            let display = parts.into_iter().rev().collect::<Vec<_>>().join("/");
             write!(writer, "{}", display)?;
             if let Some(line) = meta.line() {
                 write!(writer, ":{}", line)?;
             }
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/moves.rs</b> <code>(66kB +30B: -3 +3)</code></summary>

```diff
@@ -78,9 +78,9 @@
 ///
 /// After marking, the source hunk gets `Row::MovSrc(del_line)` (its
 /// deletion is absorbed in the counts), while the target hunk gets
 /// `Row::MovTgt(add_line)`.
-#[tracing::instrument(level = "trace", skip(f), fields(path = %f.path, hunk_count = f.hunks.len()))]
+#[tracing::instrument(level = "trace", skip(f), fields(path = %f.path.display(), hunk_count = f.hunks.len()))]
 pub fn mark_moves(f: &mut DiffFile) {
     mark_moves_with_profile(f, None);
 }
 

@@ -88,9 +88,9 @@
 /// boundaries to filter coincidental delimiter moves.
 #[tracing::instrument(
     level = "debug",
     skip(f, profile),
-    fields(path = %f.path, hunk_count = f.hunks.len())
+    fields(path = %f.path.display(), hunk_count = f.hunks.len())
 )]
 pub fn mark_moves_with_profile(
     f: &mut DiffFile,
     profile: Option<&diffuse_syntax::profile::LangProfile>,

@@ -119,9 +119,9 @@
 /// into spurious Mod rows.
 #[tracing::instrument(
     level = "debug",
     skip(f, profile),
-    fields(path = %f.path, hunk_count = f.hunks.len())
+    fields(path = %f.path.display(), hunk_count = f.hunks.len())
 )]
 pub fn mark_cross_cluster_moves_with_profile(
     f: &mut DiffFile,
     profile: Option<&diffuse_syntax::profile::LangProfile>,
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/spec.rs</b> <code>(23kB +0.8kB: -36 +54)</code></summary>

```diff
@@ -1,17 +1,21 @@
 //! Canonical review specification ([`ReviewSpec`]), inspection subject
 //! ([`ReviewSubject`]), and notes scoping ([`NotesScope`]).
 
-use std::path::{Path, PathBuf};
+use std::{
+    ffi::OsString,
+    path::{Path, PathBuf},
+};
 
+use diffuse_git::path::{canonicalize_path, subdir_prefix_bstring};
 pub use diffuse_git::{GitCompare, RevisionRange};
+use diffuse_parse::path_is_empty;
 pub use diffuse_parse::pathspec::{
     pathspec_clean, pathspec_has_dir_suffix, pathspec_is_exclude, pathspec_is_glob,
     pathspec_matches_single, pathspec_strip_exclude, pathspecs_match,
 };
 
 use crate::notes::NotesDB;
-use diffuse_git::path::{canonicalize_path, rel_path_to_git_string, subdir_prefix};
 
 fn canonicalize_root(path: &Path) -> PathBuf {
     canonicalize_path(path)
 }

@@ -169,9 +173,9 @@
 pub struct ReviewSpec {
     /// The underlying subject being inspected.
     pub subject: ReviewSubject,
     /// Pathspecs / file filters applied uniformly across every subject.
-    pub paths: Vec<String>,
+    pub paths: Vec<OsString>,
     /// `Some(scope)` when review notes are enabled; `None` disables notes.
     pub notes: Option<NotesScope>,
 }
 

@@ -180,9 +184,9 @@
     #[must_use]
     pub fn git(
         root: impl Into<PathBuf>,
         compare: GitCompare,
-        paths: Vec<String>,
+        paths: Vec<OsString>,
         notes: Option<NotesScope>,
     ) -> Self {
         let root = canonicalize_root(&root.into());
         Self {

@@ -196,9 +200,9 @@
     #[must_use]
     pub fn paths(
         old: impl Into<PathBuf>,
         new: impl Into<PathBuf>,
-        paths: Vec<String>,
+        paths: Vec<OsString>,
         notes: Option<NotesScope>,
     ) -> Self {
         Self {
             subject: ReviewSubject::Paths {

@@ -213,9 +217,9 @@
     /// Construct a standalone patch-file review specification.
     #[must_use]
     pub fn patch_file(
         path: impl Into<PathBuf>,
-        paths: Vec<String>,
+        paths: Vec<OsString>,
         notes: Option<NotesScope>,
     ) -> Self {
         Self {
             subject: ReviewSubject::PatchFile(path.into()),

@@ -227,9 +231,9 @@
     /// Construct a streamed or in-memory unified diff review specification.
     #[must_use]
     pub fn diff_stream(
         label: impl Into<String>,
-        paths: Vec<String>,
+        paths: Vec<OsString>,
         notes: Option<NotesScope>,
     ) -> Self {
         Self {
             subject: ReviewSubject::DiffStream {

@@ -257,9 +261,9 @@
     }
 
     /// Attach or replace pathspecs on this specification.
     #[must_use]
-    pub fn with_paths(mut self, paths: Vec<String>) -> Self {
+    pub fn with_paths(mut self, paths: Vec<OsString>) -> Self {
         self.paths = paths;
         self
     }
 

@@ -380,19 +384,19 @@
         }
         match &self.subject {
             ReviewSubject::Git { root, .. } => root
                 .file_name()
-                .and_then(|f| f.to_str())
+                .map(|f| f.to_string_lossy())
                 .filter(|s| !s.is_empty())
-                .map_or_else(|| "<unnamed>".to_string(), ToString::to_string),
+                .map_or_else(|| "<unnamed>".to_string(), |s| s.into_owned()),
             ReviewSubject::Paths { old, new } => {
                 format!("{} ↔ {}", old.display(), new.display())
             }
             ReviewSubject::PatchFile(path) => path
                 .file_name()
-                .and_then(|f| f.to_str())
+                .map(|f| f.to_string_lossy())
                 .filter(|s| !s.is_empty())
-                .map_or_else(|| path.display().to_string(), ToString::to_string),
+                .map_or_else(|| path.display().to_string(), |s| s.into_owned()),
             ReviewSubject::DiffStream { label } => {
                 if label.is_empty() {
                     "<unnamed>".to_string()
                 } else {

@@ -404,9 +408,10 @@
 
     /// Check whether `file_path` matches `self.paths`, supporting exclusions,
     /// directory prefixes, and `current_dir`-relative specs for git subjects.
     #[must_use]
-    pub fn matches_path(&self, file_path: &str, current_dir: &Path) -> bool {
+    pub fn matches_path(&self, file_path: impl AsRef<Path>, current_dir: &Path) -> bool {
+        let file_path = file_path.as_ref();
         if self.paths.is_empty() {
             return true;
         }
         if pathspecs_match(file_path, &self.paths) {

@@ -415,24 +420,28 @@
         // Also support pathspecs relative to `current_dir` inside a git repo.
         let Some((root, _)) = self.git_subject() else {
             return false;
         };
-        let resolved: Vec<String> = self
+        let canon_root = canonicalize_path(root);
+        let canon_cwd = canonicalize_path(current_dir);
+        let resolved: Vec<OsString> = self
             .paths
             .iter()
             .map(|spec| {
                 if let Some(inner) = pathspec_strip_exclude(spec) {
-                    if let Ok(rel) = current_dir.join(inner).strip_prefix(root)
-                        && let Some(rel_str) = rel_path_to_git_string(rel)
+                    if let Ok(rel) = canon_cwd.join(inner).strip_prefix(&canon_root)
+                        && !path_is_empty(rel)
                     {
-                        return format!(":!{rel_str}");
+                        let mut out = OsString::from(":!");
+                        out.push(rel.as_os_str());
+                        return out;
                     }
                     return spec.clone();
                 }
-                if let Ok(rel) = current_dir.join(spec).strip_prefix(root)
-                    && let Some(rel_str) = rel_path_to_git_string(rel)
+                if let Ok(rel) = canon_cwd.join(spec).strip_prefix(&canon_root)
+                    && !path_is_empty(rel)
                 {
-                    return rel_str;
+                    return rel.as_os_str().to_os_string();
                 }
                 spec.clone()
             })
             .collect();

@@ -447,30 +456,31 @@
 pub fn validate_git_pathspecs(
     repo_root: &Path,
     repo: &diffuse_git::Repository,
     compare: &GitCompare,
-    paths: &[String],
-) -> Result<(), Vec<String>> {
+    paths: &[OsString],
+) -> Result<(), Vec<OsString>> {
     if paths.is_empty() {
         return Ok(());
     }
 
     let work_dir = repo.work_dir().unwrap_or(repo_root);
-    let subdir_prefix = subdir_prefix(work_dir, repo_root);
+    let subdir_rel: Option<PathBuf> = subdir_prefix_bstring(work_dir, repo_root)
+        .map(|b| diffuse_git::path::bstr_to_path_buf(b.as_ref()));
 
     let mut missing = Vec::new();
     for raw_ps in paths {
         if pathspec_is_exclude(raw_ps) || pathspec_is_glob(raw_ps) {
             continue;
         }
         let clean = pathspec_clean(raw_ps);
-        if clean.is_empty() || clean == "." {
+        if path_is_empty(&clean) || clean == Path::new(".") {
             continue;
         }
         let exists = repo.pathspec_exists(compare, &clean)
-            || subdir_prefix
+            || subdir_rel
                 .as_ref()
-                .is_some_and(|prefix| repo.pathspec_exists(compare, &format!("{prefix}{clean}")));
+                .is_some_and(|prefix| repo.pathspec_exists(compare, prefix.join(&clean)));
         if !exists {
             missing.push(raw_ps.clone());
         }
     }

@@ -487,32 +497,29 @@
 /// `old` or `new`. Exclusions and globs never fail validation.
 pub fn validate_disk_pathspecs(
     old: &Path,
     new: &Path,
-    paths: &[String],
-) -> Result<(), Vec<String>> {
+    paths: &[OsString],
+) -> Result<(), Vec<OsString>> {
     if paths.is_empty() {
         return Ok(());
     }
 
-    let old_str = old.to_str();
-    let new_str = new.to_str();
     let both_dirs = old.is_dir() && new.is_dir();
 
     let mut missing = Vec::new();
     for raw_ps in paths {
         if pathspec_is_exclude(raw_ps) || pathspec_is_glob(raw_ps) {
             continue;
         }
         let clean = pathspec_clean(raw_ps);
-        if clean.is_empty() || clean == "." {
+        if path_is_empty(&clean) || clean == Path::new(".") {
             continue;
         }
         let exists = if both_dirs {
             old.join(&clean).exists() || new.join(&clean).exists()
         } else {
-            old_str.is_some_and(|s| pathspec_matches_single(s, raw_ps))
-                || new_str.is_some_and(|s| pathspec_matches_single(s, raw_ps))
+            pathspec_matches_single(old, raw_ps) || pathspec_matches_single(new, raw_ps)
         };
         if !exists {
             missing.push(raw_ps.clone());
         }

@@ -612,8 +619,19 @@
         assert!(!spec.branch().is_empty());
         assert!(spec.matches_path("src/a.rs", &dir.join("src")));
         assert!(!spec.matches_path("src/b.rs", &dir.join("src")));
 
+        // Symlinked `current_dir` (simulating macOS `/var/folders` ->
+        // `/private/var/folders`) must still match repo-relative paths.
+        #[cfg(unix)]
+        {
+            let link_tmp = tempfile::tempdir().unwrap();
+            let link_dir = link_tmp.path().join("var_link");
+            std::os::unix::fs::symlink(dir, &link_dir).unwrap();
+            assert!(spec.matches_path("src/a.rs", &link_dir.join("src")));
+            assert!(!spec.matches_path("src/b.rs", &link_dir.join("src")));
+        }
+
         // Mutable access allows switching comparison mode cleanly.
         if let Some((_, cmp)) = spec.git_subject_mut() {
             *cmp = GitCompare::Staged;
         }

@@ -646,20 +664,20 @@
             .is_ok()
         );
         assert_eq!(
             validate_git_pathspecs(&dir.join("sub"), &repo, &cmp, &["absent.rs".into()]),
-            Err(vec!["absent.rs".to_string()])
+            Err(vec![OsString::from("absent.rs")])
         );
 
         // File-to-file disk validation.
         let f1 = dir.join("f1.txt");
         let f2 = dir.join("f2.txt");
         std::fs::write(&f1, "a\n").unwrap();
         std::fs::write(&f2, "b\n").unwrap();
         assert!(validate_disk_pathspecs(&f1, &f2, &[":!nope".into(), ".".into()]).is_ok());
-        assert!(validate_disk_pathspecs(&f1, &f2, &[f2.to_string_lossy().into_owned()]).is_ok());
+        assert!(validate_disk_pathspecs(&f1, &f2, &[f2.as_os_str().to_os_string()]).is_ok());
         assert_eq!(
             validate_disk_pathspecs(&f1, &f2, &["other.txt".into()]),
-            Err(vec!["other.txt".to_string()])
+            Err(vec![OsString::from("other.txt")])
         );
     }
 }
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/streaming.rs</b> <code>(43kB +210B: -35 +43)</code></summary>

```diff
@@ -6,8 +6,9 @@
 
 use std::{
     cmp,
     collections::{BTreeMap, BinaryHeap, HashMap},
+    ffi::OsString,
     fs, io,
     path::{Path, PathBuf},
     sync::{
         Arc, Condvar, Mutex,

@@ -18,9 +19,9 @@
 };
 
 use diffuse_parse::{
     FileStatus, ParseDiffOptions, hunk_path, parse_diff_git_paths, parse_diff_lines_with_options,
-    parse_hunk_header, unquote_git_path,
+    parse_hunk_header, path_is_empty, unquote_git_path,
 };
 
 use crate::{
     parse::{DiffFile, HunkCountMismatch},

@@ -428,10 +429,10 @@
 /// themselves.
 #[tracing::instrument(level = "trace", skip(diff, new_content, old_content, opts), fields(diff_bytes = diff.len(), visual_context = opts.visual_context, expand_lines = opts.expand_lines))]
 pub fn stream_diff_pipeline_arc(
     diff: Arc<String>,
-    mut new_content: Option<HashMap<String, Arc<String>>>,
-    mut old_content: Option<HashMap<String, Arc<String>>>,
+    mut new_content: Option<HashMap<PathBuf, Arc<String>>>,
+    mut old_content: Option<HashMap<PathBuf, Arc<String>>>,
     opts: PipelineOptions,
     worker_count: Option<usize>,
 ) -> StreamingConsumer {
     let (producer, consumer) = spawn_streaming_pipeline(worker_count, opts);

@@ -461,10 +462,10 @@
 /// Convenience helper to parse a diff and immediately spawn a streaming
 /// pipeline.
 pub fn stream_diff_pipeline(
     diff: impl Into<String>,
-    new_content: Option<HashMap<String, String>>,
-    old_content: Option<HashMap<String, String>>,
+    new_content: Option<HashMap<PathBuf, String>>,
+    old_content: Option<HashMap<PathBuf, String>>,
     opts: PipelineOptions,
     worker_count: Option<usize>,
 ) -> StreamingConsumer {
     let diff_arc: Arc<String> = Arc::new(diff.into());

@@ -489,16 +490,16 @@
     /// Whether unified-diff hunk headers matched the body line counts.
     pub parse_result: Result<(), HunkCountMismatch>,
     /// Positive pathspecs supplied by the caller that matched zero files in
     /// the diff stream (in input order). Exclusions never appear here.
-    pub unmatched_pathspecs: Vec<String>,
+    pub unmatched_pathspecs: Vec<OsString>,
 }
 
 /// Extract `(old_path, new_path)` from the header lines of a single
 /// `diff --git` chunk without parsing its hunks.
-fn extract_git_chunk_paths(chunk: &str) -> (Option<String>, Option<String>) {
-    let mut old_path: Option<String> = None;
-    let mut new_path: Option<String> = None;
+fn extract_git_chunk_paths(chunk: &str) -> (Option<PathBuf>, Option<PathBuf>) {
+    let mut old_path: Option<PathBuf> = None;
+    let mut new_path: Option<PathBuf> = None;
     for line in chunk.lines() {
         if let Some(rest) = line.strip_prefix("diff --git ") {
             let (a, b) = diffuse_parse::parse_diff_git_paths(rest);
             old_path = a;

@@ -519,11 +520,11 @@
     (old_path, new_path)
 }
 
 fn record_positive_pathspec_matches(
-    file_path: &str,
-    old_path: Option<&str>,
-    positive_specs: &[String],
+    file_path: &Path,
+    old_path: Option<&Path>,
+    positive_specs: &[OsString],
     matched: &mut [bool],
 ) {
     for (idx, ps) in positive_specs.iter().enumerate() {
         if matched[idx] {

@@ -536,17 +537,21 @@
         }
     }
 }
 
-fn diff_file_matches_pathspecs(file_path: &str, old_path: Option<&str>, paths: &[String]) -> bool {
+fn diff_file_matches_pathspecs(
+    file_path: &Path,
+    old_path: Option<&Path>,
+    paths: &[OsString],
+) -> bool {
     if paths.is_empty() {
         return true;
     }
     diffuse_parse::pathspec::pathspecs_match(file_path, paths)
         || old_path.is_some_and(|op| diffuse_parse::pathspec::pathspecs_match(op, paths))
 }
 
-fn collect_unmatched_pathspecs(positive_specs: &[String], matched: &[bool]) -> Vec<String> {
+fn collect_unmatched_pathspecs(positive_specs: &[OsString], matched: &[bool]) -> Vec<OsString> {
     positive_specs
         .iter()
         .zip(matched.iter())
         .filter(|&(_ps, &hit)| !hit)

@@ -580,9 +585,9 @@
 /// Like [`stream_diff_reader`], filtering emitted files by `paths` in a single
 /// pass and returning unmatched positive pathspecs in [`StreamParseOutcome`].
 pub fn stream_diff_reader_with_paths<R: std::io::BufRead + Send + 'static>(
     reader: R,
-    paths: Vec<String>,
+    paths: Vec<OsString>,
     opts: PipelineOptions,
     worker_count: Option<usize>,
     old_dir: Option<PathBuf>,
     new_dir: Option<PathBuf>,

@@ -637,9 +642,9 @@
 /// Single-pass streaming diff reader with pathspec filtering and unmatched
 /// positive pathspec tracking.
 pub fn stream_diff_reader_mapped_with_paths<R, T, F>(
     reader: R,
-    paths: Vec<String>,
+    paths: Vec<OsString>,
     opts: PipelineOptions,
     worker_count: Option<usize>,
     old_dir: Option<PathBuf>,
     new_dir: Option<PathBuf>,

@@ -657,9 +662,9 @@
     let (producer, consumer) = spawn_streaming_pipeline_mapped(worker_count, opts, map_fn);
     let (outcome_tx, outcome_rx) = channel();
 
     std::thread::spawn(move || {
-        let positive_specs: Vec<String> = paths
+        let positive_specs: Vec<OsString> = paths
             .iter()
             .filter(|p| !diffuse_parse::pathspec::pathspec_is_exclude(p))
             .cloned()
             .collect();

@@ -768,9 +773,9 @@
 /// filtering (preserving dense `0..M-1` file indices) and reporting unmatched
 /// positive pathspecs in [`StreamParseOutcome`].
 pub fn stream_diff_reader_batch_mapped_with_paths<R, T, F>(
     mut reader: R,
-    paths: Vec<String>,
+    paths: Vec<OsString>,
     opts: PipelineOptions,
     worker_count: Option<usize>,
     old_dir: Option<PathBuf>,
     new_dir: Option<PathBuf>,

@@ -793,9 +798,9 @@
     let opts_arc = Arc::new(opts);
     let map_arc: FileMapFn<T> = Arc::new(map_fn);
 
     let handle = spawn(move || {
-        let positive_specs: Vec<String> = paths
+        let positive_specs: Vec<OsString> = paths
             .iter()
             .filter(|p| !diffuse_parse::pathspec::pathspec_is_exclude(p))
             .cloned()
             .collect();

@@ -857,9 +862,12 @@
             raw_chunks
                 .into_iter()
                 .filter(|&(s, e)| {
                     let (old_p, new_p) = extract_git_chunk_paths(&raw[s..e]);
-                    let primary = new_p.as_deref().or(old_p.as_deref()).unwrap_or("");
+                    let primary = new_p
+                        .as_deref()
+                        .or(old_p.as_deref())
+                        .unwrap_or_else(|| Path::new(""));
                     record_positive_pathspec_matches(
                         primary,
                         old_p.as_deref(),
                         &positive_specs,

@@ -1060,9 +1068,9 @@
     let Some(rest) = header.strip_prefix("diff --git ") else {
         return false;
     };
     let (_p_a, p_b) = parse_diff_git_paths(rest);
-    let mut has_path = p_b.is_some_and(|p| !p.is_empty());
+    let mut has_path = p_b.is_some_and(|p| !path_is_empty(&p));
     let mut status = FileStatus::Modified;
     let mut has_file_headers = false;
     let mut is_binary = false;
 

@@ -1072,14 +1080,14 @@
                 return has_path;
             }
         } else if line.starts_with("+++ ") {
             if let Some(p) = hunk_path("+++", line) {
-                has_path = !p.is_empty();
+                has_path = !path_is_empty(&p);
             }
             has_file_headers = true;
         } else if line.starts_with("--- ") {
             if !has_path && let Some(p) = hunk_path("---", line) {
-                has_path = !p.is_empty();
+                has_path = !path_is_empty(&p);
             }
             has_file_headers = true;
         } else if line.starts_with("old mode ")
             || line.starts_with("new mode ")

@@ -1096,9 +1104,9 @@
             status = FileStatus::Untracked;
         } else if line.starts_with("unmodified file mode") || line == "unmodified file" {
             status = FileStatus::Unmodified;
         } else if let Some(to) = line.strip_prefix("rename to ") {
-            has_path = !unquote_git_path(to).is_empty();
+            has_path = !path_is_empty(&unquote_git_path(to));
             status = FileStatus::Renamed;
         } else if line.starts_with("rename from ") {
             status = FileStatus::Renamed;
         } else if line.starts_with("GIT binary patch")

@@ -1124,10 +1132,10 @@
 /// Spawns a streaming pipeline for pre-parsed `DiffFile` ASTs (e.g. from direct
 /// path diffing).
 pub fn stream_parsed_files(
     files: Vec<crate::parse::DiffFile>,
-    new_content: Option<HashMap<String, String>>,
-    old_content: Option<HashMap<String, String>>,
+    new_content: Option<HashMap<PathBuf, String>>,
+    old_content: Option<HashMap<PathBuf, String>>,
     opts: PipelineOptions,
     worker_count: Option<usize>,
 ) -> StreamingConsumer<OutputFile> {
     stream_parsed_files_mapped(

@@ -1143,10 +1151,10 @@
 /// Like [`stream_parsed_files`], applying `map_fn` to each `(idx, OutputFile)`
 /// directly on the worker thread before in-order reassembly.
 pub fn stream_parsed_files_mapped<T, F>(
     files: Vec<crate::parse::DiffFile>,
-    new_content: Option<HashMap<String, String>>,
-    old_content: Option<HashMap<String, String>>,
+    new_content: Option<HashMap<PathBuf, String>>,
+    old_content: Option<HashMap<PathBuf, String>>,
     opts: PipelineOptions,
     worker_count: Option<usize>,
     map_fn: F,
 ) -> StreamingConsumer<T>

@@ -1154,11 +1162,11 @@
     T: Send + 'static,
     F: Fn(usize, OutputFile) -> T + Send + Sync + 'static,
 {
     let (producer, consumer) = spawn_streaming_pipeline_mapped(worker_count, opts, map_fn);
-    let mut new_arc: Option<HashMap<String, Arc<String>>> =
+    let mut new_arc: Option<HashMap<PathBuf, Arc<String>>> =
         new_content.map(|m| m.into_iter().map(|(k, v)| (k, Arc::new(v))).collect());
-    let mut old_arc: Option<HashMap<String, Arc<String>>> =
+    let mut old_arc: Option<HashMap<PathBuf, Arc<String>>> =
         old_content.map(|m| m.into_iter().map(|(k, v)| (k, Arc::new(v))).collect());
 
     for (idx, f) in files.into_iter().enumerate() {
         let new_c = new_arc.as_mut().and_then(|nc| nc.remove(&f.path));

@@ -1182,9 +1190,9 @@
 /// Metadata discovered asynchronously from the git repository.
 #[derive(Debug, Clone, PartialEq, Eq, Default)]
 pub struct GitRepoMeta {
     pub branch: String,
-    pub untracked_skipped: Vec<String>,
+    pub untracked_skipped: Vec<PathBuf>,
     pub commit_range: Option<String>,
 }
 
 /// Spawns an asynchronous git streaming pipeline:

@@ -1196,9 +1204,9 @@
 #[tracing::instrument(level = "trace", skip(paths, opts), fields(repo_root = %repo_root.display(), base_args = ?base_args, path_count = paths.len(), staged, context, visual_context = opts.visual_context))]
 pub fn spawn_git_stream_pipeline(
     repo_root: PathBuf,
     base_args: Vec<String>,
-    paths: Vec<String>,
+    paths: Vec<OsString>,
     staged: bool,
     context: usize,
     opts: PipelineOptions,
     worker_count: Option<usize>,

@@ -1224,9 +1232,9 @@
 #[expect(clippy::too_many_arguments)]
 pub fn spawn_git_stream_pipeline_mapped<T, F>(
     repo_root: PathBuf,
     base_args: Vec<String>,
-    paths: Vec<String>,
+    paths: Vec<OsString>,
     staged: bool,
     context: usize,
     opts: PipelineOptions,
     worker_count: Option<usize>,

@@ -1264,9 +1272,9 @@
 /// [`diffuse_git::GitCompare`] and pathspec slice.
 pub fn spawn_git_compare_stream_pipeline(
     repo_root: PathBuf,
     compare: diffuse_git::GitCompare,
-    paths: Vec<String>,
+    paths: Vec<OsString>,
     context: usize,
     opts: PipelineOptions,
     worker_count: Option<usize>,
 ) -> (

@@ -1289,9 +1297,9 @@
 /// reassembly.
 pub fn spawn_git_compare_stream_pipeline_mapped<T, F>(
     repo_root: PathBuf,
     compare: diffuse_git::GitCompare,
-    paths: Vec<String>,
+    paths: Vec<OsString>,
     context: usize,
     opts: PipelineOptions,
     worker_count: Option<usize>,
     map_fn: F,
```

</details>

<details open>
<summary><b>crates/diffuse-git/src/objects.rs</b> <code>(12kB +384B: -31 +41)</code></summary>

```diff
@@ -1,15 +1,16 @@
 //! Native Gitoxide object database, blob retrieval, and tree traversal.
 
-use std::collections::HashMap;
+use std::{collections::HashMap, path::Path};
 
+use diffuse_parse::pathspec::pathspec_clean;
 use gix::{
     bstr::ByteSlice,
     diff::blob::{Platform, ResourceKind, platform::resource::Data},
     object::tree::EntryKind,
 };
 
-use crate::types::GitBlob;
+use crate::{path::path_to_bstring, types::GitBlob};
 
 /// Check whether a resource is binary using Gitoxide's diff pipeline.
 ///
 /// This evaluates all metadata and content criteria via Gitoxide:

@@ -20,14 +21,14 @@
 pub fn is_blob_binary(
     platform: &mut Platform,
     id: gix::ObjectId,
     mode: EntryKind,
-    rela_path: &str,
+    rela_path: impl AsRef<Path>,
     repo: &gix::Repository,
 ) -> bool {
-    let b_path = rela_path.as_bytes().as_bstr();
+    let b_path = path_to_bstring(rela_path.as_ref());
     if platform
-        .set_resource(id, mode, b_path, ResourceKind::OldOrSource, repo)
+        .set_resource(id, mode, b_path.as_bstr(), ResourceKind::OldOrSource, repo)
         .is_ok()
         && let Some(res) = platform.resource(ResourceKind::OldOrSource)
     {
         return matches!(res.data, Data::Binary { .. });

@@ -40,19 +41,19 @@
 /// `.gitattributes` reloads across files.
 pub(crate) fn is_path_binary_with_platform(
     platform: Option<&mut Platform>,
     repo: &gix::Repository,
-    path: &str,
+    path: &Path,
     data: &[u8],
 ) -> bool {
     if let Some(p) = platform {
-        let b_path = path.as_bytes().as_bstr();
+        let b_path = path_to_bstring(path);
         let null_id = gix::hash::Kind::Sha1.null();
         let is_bin = p
             .set_resource(
                 null_id,
                 EntryKind::Blob,
-                b_path,
+                b_path.as_bstr(),
                 ResourceKind::OldOrSource,
                 repo,
             )
             .is_ok()

@@ -67,11 +68,11 @@
 }
 
 /// Check if a working-tree or in-memory buffer is binary via attributes or
 /// content.
-pub fn is_path_binary(repo: &gix::Repository, path: &str, data: &[u8]) -> bool {
+pub fn is_path_binary(repo: &gix::Repository, path: impl AsRef<Path>, data: &[u8]) -> bool {
     let mut platform = repo.diff_resource_cache_for_tree_diff().ok();
-    is_path_binary_with_platform(platform.as_mut(), repo, path, data)
+    is_path_binary_with_platform(platform.as_mut(), repo, path.as_ref(), data)
 }
 
 /// Load raw blob bytes directly by object ID without re-parsing refs or
 /// walking trees.

@@ -92,11 +93,11 @@
 }
 
 /// Load raw blob bytes from a pre-peeled tree or the index without building a
 /// binary-detection resource cache.
-pub(crate) fn load_blob_bytes_from_tree(tree: &gix::Tree<'_>, path: &str) -> Option<Vec<u8>> {
-    let clean_path = path.trim_start_matches("./");
-    let entry = tree.lookup_entry_by_path(clean_path).ok()??;
+pub(crate) fn load_blob_bytes_from_tree(tree: &gix::Tree<'_>, path: &Path) -> Option<Vec<u8>> {
+    let clean_path = pathspec_clean(path);
+    let entry = tree.lookup_entry_by_path(&clean_path).ok()??;
     if entry.mode() == EntryKind::Commit.into() {
         return Some(format!("Subproject commit {}\n", entry.object_id()).into_bytes());
     }
     let obj = entry.object().ok()?;

@@ -108,12 +109,13 @@
 }
 
 /// Load raw blob bytes directly from the index without building a
 /// binary-detection resource cache.
-pub(crate) fn load_index_blob_bytes(repo: &gix::Repository, path: &str) -> Option<Vec<u8>> {
-    let clean_path = path.trim_start_matches("./");
+pub(crate) fn load_index_blob_bytes(repo: &gix::Repository, path: &Path) -> Option<Vec<u8>> {
+    let clean_path = pathspec_clean(path);
+    let bpath = path_to_bstring(&clean_path);
     let index = repo.open_index().ok()?;
-    let entry = index.entry_by_path(clean_path.as_bytes().as_bstr())?;
+    let entry = index.entry_by_path(bpath.as_bstr())?;
     if entry.mode == gix::index::entry::Mode::COMMIT {
         return Some(format!("Subproject commit {}\n", entry.id).into_bytes());
     }
     let obj = repo.find_object(entry.id).ok()?;

@@ -154,20 +156,21 @@
 /// Load a single blob from a repository given a reference specifier and path.
 ///
 /// If `ref_str` is empty or `":"`, the path is resolved against the staged
 /// index. Otherwise, `ref_str` is resolved as a commit or tree.
-pub fn load_blob(repo: &gix::Repository, ref_str: &str, path: &str) -> Option<GitBlob> {
+pub fn load_blob(repo: &gix::Repository, ref_str: &str, path: impl AsRef<Path>) -> Option<GitBlob> {
+    let path = path.as_ref();
     let clean_ref = ref_str.trim();
     if clean_ref.is_empty() || clean_ref == ":" || clean_ref == ":0" {
         return load_index_blob(repo, path);
     }
 
-    let clean_path = path.trim_start_matches("./");
+    let clean_path = pathspec_clean(path);
 
     let id = repo.rev_parse_single(clean_ref).ok()?;
     let tree = peel_to_tree(repo, id.detach())?;
 
-    let entry = tree.lookup_entry_by_path(clean_path).ok()??;
+    let entry = tree.lookup_entry_by_path(&clean_path).ok()??;
     if entry.mode() == EntryKind::Commit.into() {
         let text = format!("Subproject commit {}\n", entry.object_id());
         return Some(GitBlob::new(
             entry.object_id().to_string(),

@@ -178,9 +181,9 @@
     let obj = entry.object().ok()?;
     if obj.kind == gix::object::Kind::Blob {
         let mut platform = repo.diff_resource_cache_for_tree_diff().ok();
         let is_binary = platform.as_mut().is_some_and(|p| {
-            is_blob_binary(p, entry.object_id(), entry.mode().into(), clean_path, repo)
+            is_blob_binary(p, entry.object_id(), entry.mode().into(), &clean_path, repo)
         });
         Some(GitBlob::new(
             entry.object_id().to_string(),
             obj.data.to_vec(),

@@ -191,12 +194,13 @@
     }
 }
 
 /// Load a blob directly from the index (staged file).
-pub fn load_index_blob(repo: &gix::Repository, path: &str) -> Option<GitBlob> {
-    let clean_path = path.trim_start_matches("./");
+pub fn load_index_blob(repo: &gix::Repository, path: impl AsRef<Path>) -> Option<GitBlob> {
+    let clean_path = pathspec_clean(path.as_ref());
+    let bpath = path_to_bstring(&clean_path);
     let index = repo.open_index().ok()?;
-    let entry = index.entry_by_path(clean_path.as_bytes().as_bstr())?;
+    let entry = index.entry_by_path(bpath.as_bstr())?;
     if entry.mode == gix::index::entry::Mode::COMMIT {
         let text = format!("Subproject commit {}\n", entry.id);
         return Some(GitBlob::new(entry.id.to_string(), text.into_bytes(), false));
     }

@@ -205,9 +209,9 @@
         let mut platform = repo.diff_resource_cache_for_tree_diff().ok();
         let mode = index_mode_to_entry_kind(entry.mode);
         let is_binary = platform
             .as_mut()
-            .is_some_and(|p| is_blob_binary(p, entry.id, mode, clean_path, repo));
+            .is_some_and(|p| is_blob_binary(p, entry.id, mode, &clean_path, repo));
         Some(GitBlob::new(
             entry.id.to_string(),
             obj.data.to_vec(),
             is_binary,

@@ -261,16 +265,17 @@
         let clean_ref = ref_str.trim();
         if clean_ref.is_empty() || clean_ref == ":" || clean_ref == ":0" {
             if let Ok(index) = repo.open_index() {
                 for (spec, path) in entries {
-                    let clean_path = path.trim_start_matches("./");
-                    if let Some(entry) = index.entry_by_path(clean_path.as_bytes().as_bstr())
+                    let clean_path = pathspec_clean(&path);
+                    let bpath = path_to_bstring(&clean_path);
+                    if let Some(entry) = index.entry_by_path(bpath.as_bstr())
                         && let Ok(obj) = repo.find_object(entry.id)
                         && obj.kind == gix::object::Kind::Blob
                     {
                         let mode = index_mode_to_entry_kind(entry.mode);
                         let is_binary = if let Some(ref mut p) = platform {
-                            let binary = is_blob_binary(p, entry.id, mode, clean_path, repo);
+                            let binary = is_blob_binary(p, entry.id, mode, &clean_path, repo);
                             p.clear_resource_cache_keep_allocation();
                             binary
                         } else {
                             obj.data.iter().take(8000).any(|&b| b == 0)

@@ -294,10 +299,10 @@
             continue;
         };
 
         for (spec, path) in entries {
-            let clean_path = path.trim_start_matches("./");
-            let entry = match tree.lookup_entry_by_path(clean_path).ok().flatten() {
+            let clean_path = pathspec_clean(&path);
+            let entry = match tree.lookup_entry_by_path(&clean_path).ok().flatten() {
                 Some(e) => e,
                 None => continue,
             };
             if entry.mode() == EntryKind::Commit.into() {

@@ -311,10 +316,15 @@
             if let Ok(obj) = entry.object()
                 && obj.kind == gix::object::Kind::Blob
             {
                 let is_binary = platform.as_mut().is_some_and(|p| {
-                    let binary =
-                        is_blob_binary(p, entry.object_id(), entry.mode().into(), clean_path, repo);
+                    let binary = is_blob_binary(
+                        p,
+                        entry.object_id(),
+                        entry.mode().into(),
+                        &clean_path,
+                        repo,
+                    );
                     p.clear_resource_cache_keep_allocation();
                     binary
                 });
                 results.insert(
```

</details>

<details open>
<summary><b>crates/diffuse-git/src/path.rs</b> <code>(6kB +160B: -55 +56)</code></summary>

```diff
@@ -4,9 +4,9 @@
 //! filesystem paths are never routed through `to_string_lossy()` or manual
 //! backslash replacement.
 
 use std::{
-    ffi::{OsStr, OsString},
+    ffi::OsString,
     path::{Component, Path, PathBuf, Prefix},
 };
 
 pub use gix::bstr::{BStr, BString, ByteSlice};

@@ -111,66 +111,67 @@
         .ok()
         .map(|p| p.into_owned().into_os_string())
 }
 
-/// Normalize a raw CLI path token (`&OsStr`) into `(has_dot_slash, git_bytes)`
-/// using [`Path::components`] and [`std::path::is_separator`] without lossy
-/// UTF-8 conversion.
+/// Convert a git-style byte path (`&BStr`) into a platform [`PathBuf`].
 ///
-/// Leading `./` is stripped and reported via `has_dot_slash`; a trailing
-/// platform separator is preserved as a trailing `b'/'` so directory-level
-/// completion prefixes remain intact.
+/// Lossless on Unix; falls back to UTF-8 replacement only if `gix` rejects the
+/// byte sequence on non-Unix targets.
 #[must_use]
-pub fn normalize_os_path_token(raw: &OsStr) -> Option<(bool, BString)> {
-    let raw_bytes = gix::path::os_str_into_bstr(raw).ok()?;
-    if raw_bytes.is_empty() {
-        return Some((false, BString::default()));
+pub fn bstr_to_path_buf(bytes: &BStr) -> PathBuf {
+    gix::path::from_bstr(bytes)
+        .map(|p| p.into_owned())
+        .unwrap_or_else(|_| diffuse_parse::path_from_bytes(bytes.as_bytes().to_vec()))
+}
+
+/// Convert a [`Path`] into a git-style `/`-joined [`BString`], preserving raw
+/// OS bytes losslessly when possible.
+#[must_use]
+pub fn path_to_bstring(path: &Path) -> BString {
+    rel_path_to_bstring(path).unwrap_or_else(|| {
+        gix::path::os_str_into_bstr(path.as_os_str())
+            .map(|b| b.to_owned())
+            .unwrap_or_else(|_| BString::from(diffuse_parse::path_display(path).as_ref()))
+    })
+}
+
+#[cfg(all(test, windows))]
+mod windows_tests {
+    use std::os::windows::ffi::OsStringExt;
+
+    use super::*;
+
+    #[test]
+    fn test_windows_strip_verbatim_prefix_and_path_helpers() {
+        assert_eq!(
+            strip_verbatim_prefix(PathBuf::from(r"\\?\C:\repo\src\lib.rs")),
+            PathBuf::from(r"C:\repo\src\lib.rs")
+        );
+        assert_eq!(
+            strip_verbatim_prefix(PathBuf::from(r"\\?\UNC\server\share\repo\lib.rs")),
+            PathBuf::from(r"\\server\share\repo\lib.rs")
+        );
+        assert_eq!(
+            strip_verbatim_prefix(PathBuf::from(r"C:\repo\src\lib.rs")),
+            PathBuf::from(r"C:\repo\src\lib.rs")
+        );
+
+        // Backslash relative paths normalize to git `/`-joined BStrings.
+        assert_eq!(
+            rel_path_to_bstring(Path::new(r"crates\diffuse-git\src\path.rs")),
+            Some(BString::from("crates/diffuse-git/src/path.rs"))
+        );
+
+        // Lone UTF-16 surrogates fail gracefully in `os_str_into_bstr`
+        // (`None`), while `path_to_bstring` degrades cleanly via
+        // `path_display`.
+        let mut wide: Vec<u16> = r"dir_".encode_utf16().collect();
+        wide.push(0xD800);
+        wide.extend(r"\file.rs".encode_utf16());
+        let surrogate_path = PathBuf::from(OsString::from_wide(&wide));
+        assert_eq!(rel_path_to_bstring(&surrogate_path), None);
+        assert_eq!(
+            path_to_bstring(&surrogate_path).as_slice(),
+            "dir_\u{FFFD}/file.rs".as_bytes()
+        );
     }
-
-    let trailing_sep = raw_bytes
-        .last()
-        .copied()
-        .is_some_and(|b| b.is_ascii() && std::path::is_separator(char::from(b)));
-
-    let mut comps = Path::new(raw).components().peekable();
-    let has_dot_slash =
-        matches!(comps.peek(), Some(Component::CurDir)) && (raw_bytes.len() > 1 || trailing_sep);
-
-    let mut out = BString::default();
-    let mut seen_non_cur = false;
-    for comp in comps {
-        match comp {
-            Component::CurDir if !seen_non_cur => {}
-            Component::CurDir => {}
-            Component::Normal(part) => {
-                seen_non_cur = true;
-                let bytes = gix::path::os_str_into_bstr(part).ok()?;
-                if !out.is_empty() {
-                    out.push(b'/');
-                }
-                out.extend_from_slice(bytes.as_ref());
-            }
-            Component::ParentDir => {
-                seen_non_cur = true;
-                if !out.is_empty() {
-                    out.push(b'/');
-                }
-                out.extend_from_slice(b"..");
-            }
-            Component::RootDir => {
-                seen_non_cur = true;
-                out.push(b'/');
-            }
-            Component::Prefix(prefix) => {
-                seen_non_cur = true;
-                let bytes = gix::path::os_str_into_bstr(prefix.as_os_str()).ok()?;
-                out.extend_from_slice(bytes.as_ref());
-            }
-        }
-    }
-
-    if trailing_sep && !out.is_empty() && !out.ends_with(b"/") {
-        out.push(b'/');
-    }
-
-    Some((has_dot_slash, out))
 }
```

</details>

<details open>
<summary><b>crates/diffuse-git/src/rename.rs</b> <code>(18kB +139B: -11 +14)</code></summary>

```diff
@@ -6,26 +6,29 @@
 //! Myers bottleneck via two exact mathematical upper bounds — a constant-time
 //! byte-length ratio bound and a linear-time sorted line-multiset overlap
 //! bound — before running `gix` Myers in parallel on surviving candidate pairs.
 
-use std::cmp::Ordering;
+use std::{cmp::Ordering, ffi::OsString};
 
 use gix::{
-    bstr::BString,
+    bstr::{BString, ByteSlice},
     diff::blob::{Algorithm, Diff, InternedInput, sources::byte_lines},
     object::tree::{EntryKind, EntryMode, diff::ChangeDetached},
 };
 use rayon::prelude::*;
 
-use crate::status::{GitFileStatus, is_binary_buf, pathspecs_match};
+use crate::{
+    path::bstr_to_path_buf,
+    status::{GitFileStatus, is_binary_buf, pathspecs_match},
+};
 
 /// Resolve raw tree-to-tree changes into [`GitFileStatus`] entries using
 /// parallel, exact-pruned rename matching when `rewrites` is enabled.
 pub(crate) fn resolve_tree_changes_with_renames(
     repo: &gix::Repository,
     raw_changes: Vec<ChangeDetached>,
     rewrites: Option<gix::diff::Rewrites>,
-    pathspecs: &[String],
+    pathspecs: &[OsString],
 ) -> Vec<GitFileStatus> {
     let mut statuses = Vec::new();
     let mut items = Vec::new();
 

@@ -40,9 +43,9 @@
             } => {
                 if entry_mode.is_tree() || previous_entry_mode.is_tree() {
                     continue;
                 }
-                let path = location.to_string();
+                let path = bstr_to_path_buf(location.as_bstr());
                 if pathspecs_match(&path, pathspecs) {
                     let st = if previous_id == id && previous_entry_mode != entry_mode {
                         diffuse_parse::FileStatus::ModeChanged
                     } else {

@@ -134,9 +137,9 @@
         items.sort_by(|a, b| a.location.cmp(&b.location));
     }
 
     for item in items.into_iter().filter(|i| !i.emitted) {
-        let path = item.location.to_string();
+        let path = bstr_to_path_buf(item.location.as_bstr());
         if pathspecs_match(&path, pathspecs) {
             let (status, old_mode, new_mode, old_id, new_id) = if item.is_addition {
                 (
                     diffuse_parse::FileStatus::Added,

@@ -188,9 +191,9 @@
 
 fn match_exact_oid_renames(
     items: &mut [PendingItem],
     track_empty: bool,
-    pathspecs: &[String],
+    pathspecs: &[OsString],
     statuses: &mut Vec<GitFileStatus>,
 ) {
     let del_indices: Vec<usize> = items
         .iter()

@@ -239,9 +242,9 @@
     items: &mut [PendingItem],
     percentage: f32,
     limit: usize,
     track_empty: bool,
-    pathspecs: &[String],
+    pathspecs: &[OsString],
     statuses: &mut Vec<GitFileStatus>,
 ) {
     let (num_src, num_dst) =
         items

@@ -384,13 +387,13 @@
 
 fn emit_rename(
     src: &PendingItem,
     dst: &PendingItem,
-    pathspecs: &[String],
+    pathspecs: &[OsString],
     statuses: &mut Vec<GitFileStatus>,
 ) {
-    let path = dst.location.to_string();
-    let old_path = Some(src.location.to_string());
+    let path = bstr_to_path_buf(dst.location.as_bstr());
+    let old_path = Some(bstr_to_path_buf(src.location.as_bstr()));
     if pathspecs_match(&path, pathspecs)
         || old_path
             .as_ref()
             .is_some_and(|p| pathspecs_match(p, pathspecs))
```

</details>

<details open>
<summary><b>crates/diffuse-git/src/repository.rs</b> <code>(15kB +67B: -3 +7)</code></summary>

```diff
@@ -390,19 +390,23 @@
         self.head_commit_hash()
     }
 
     /// Load a single blob from the index by path.
-    pub fn load_index_blob(&self, path: &str) -> Option<crate::types::GitBlob> {
+    pub fn load_index_blob(&self, path: impl AsRef<Path>) -> Option<crate::types::GitBlob> {
         crate::objects::load_index_blob(&self.inner, path)
     }
 
     /// Check if a path is considered binary by gitattributes or content.
-    pub fn is_path_binary(&self, path: &str, data: &[u8]) -> bool {
+    pub fn is_path_binary(&self, path: impl AsRef<Path>, data: &[u8]) -> bool {
         crate::objects::is_path_binary(&self.inner, path, data)
     }
 
     /// Load a single blob by reference and path.
-    pub fn load_blob(&self, ref_str: &str, path: &str) -> Option<crate::types::GitBlob> {
+    pub fn load_blob(
+        &self,
+        ref_str: &str,
+        path: impl AsRef<Path>,
+    ) -> Option<crate::types::GitBlob> {
         crate::objects::load_blob(&self.inner, ref_str, path)
     }
 
     /// Batch-load blobs by specifiers (e.g. `ref:path`, `:path`, or object id).
```

</details>

<details open>
<summary><b>crates/diffuse-git/src/status.rs</b> <code>(33kB −88B: -74 +70)</code></summary>

```diff
@@ -2,21 +2,28 @@
 //! reconciliation.
 
 use std::{
     collections::BTreeSet,
+    ffi::{OsStr, OsString},
     fs,
     ops::ControlFlow,
     path::{Path, PathBuf},
     sync::atomic::AtomicBool,
 };
 
 pub use diffuse_parse::pathspec::pathspecs_match;
-use diffuse_parse::pathspec::{
-    pathspec_clean, pathspec_is_glob, pathspec_literal_prefix, pathspec_strip_exclude,
+use diffuse_parse::{
+    path_is_empty,
+    pathspec::{pathspec_clean, pathspec_is_glob, pathspec_literal_prefix, pathspec_strip_exclude},
 };
 use gix::bstr::{BString, ByteSlice};
 
-use crate::{GitCompare, GitError, Repository, objects::peel_to_tree, path::rel_path_to_bstring};
+use crate::{
+    GitCompare, GitError, Repository,
+    diff::{FileDiffParams, WhitespaceMode, generate_file_diff_ast},
+    objects::peel_to_tree,
+    path::{bstr_to_path_buf, path_to_bstring, rel_path_to_bstring},
+};
 
 /// Canonical 8,000-byte null-byte binary check matching Git and Gitoxide.
 pub fn is_binary_buf(buf: &[u8]) -> bool {
     let check = &buf[..buf.len().min(8000)];

@@ -44,18 +51,18 @@
     /// [`diffuse_parse::DiffFile`]s.
     pub files: Vec<diffuse_parse::DiffFile>,
     /// Repository-relative paths of untracked files skipped due to binary
     /// content.
-    pub skipped_binary: Vec<String>,
+    pub skipped_binary: Vec<PathBuf>,
 }
 
 /// Status of a file relative to index, worktree, or commit tree.
 #[derive(Debug, Clone, PartialEq, Eq)]
 pub struct GitFileStatus {
     /// Repository-relative path of the file (new path for additions/renames).
-    pub path: String,
+    pub path: PathBuf,
     /// Previous path if renamed.
-    pub old_path: Option<String>,
+    pub old_path: Option<PathBuf>,
     /// High-level file status.
     pub status: diffuse_parse::FileStatus,
     /// Whether the file is classified as binary.
     pub is_binary: bool,

@@ -97,9 +104,9 @@
     /// `pathspecs`.
     ///
     /// Respects `.gitignore` rules hierarchically, `.git/info/exclude`, and
     /// global gitignore.
-    pub fn untracked_paths(&self, pathspecs: &[String]) -> Result<Vec<PathBuf>, GitError> {
+    pub fn untracked_paths(&self, pathspecs: &[OsString]) -> Result<Vec<PathBuf>, GitError> {
         let index = self.inner.index_or_empty()?;
         let should_interrupt = AtomicBool::new(false);
         let options = self
             .inner

@@ -120,14 +127,9 @@
             {
                 let Ok(rel_path) = gix::path::from_bstr(entry.rela_path.as_bstr()) else {
                     continue;
                 };
-                let matches = pathspecs.is_empty()
-                    || entry
-                        .rela_path
-                        .to_str()
-                        .is_ok_and(|rel| pathspecs_match(rel, pathspecs));
-                if matches {
+                if pathspecs.is_empty() || pathspecs_match(rel_path.as_ref(), pathspecs) {
                     untracked.push(rel_path.into_owned());
                 }
             }
         }

@@ -136,59 +138,49 @@
 
     /// Discover untracked files and synthesize [`diffuse_parse::DiffFile`]
     /// records for text files, separating binary files into
     /// `skipped_binary`.
-    pub fn untracked_files(&self, pathspecs: &[String]) -> Result<UntrackedOutput, GitError> {
+    pub fn untracked_files(&self, pathspecs: &[OsString]) -> Result<UntrackedOutput, GitError> {
         let paths = self.untracked_paths(pathspecs)?;
         let workdir = self.root_path()?;
         let mut files = Vec::new();
         let mut skipped_binary = Vec::new();
 
         for rel_buf in paths {
             let abs_path = workdir.join(&rel_buf);
-            let rel_str = rel_path_to_bstring(&rel_buf)
-                .map(|b| String::from_utf8_lossy(b.as_ref()).into_owned())
-                .unwrap_or_else(|| rel_buf.to_string_lossy().into_owned());
 
             let bytes = match fs::read(&abs_path) {
                 Ok(b) => b,
                 Err(_) => continue,
             };
 
             // Detect binary via 8,000-byte null check
             if is_binary_buf(&bytes) {
-                skipped_binary.push(rel_str);
+                skipped_binary.push(rel_buf);
                 continue;
             }
 
             let text = match String::from_utf8(bytes) {
                 Ok(t) => t,
                 Err(_) => {
-                    skipped_binary.push(rel_str);
+                    skipped_binary.push(rel_buf);
                     continue;
                 }
             };
 
-            let line_count = text.lines().count();
-            let mut synthetic_diff = format!(
-                "diff --git a/{rel_str} b/{rel_str}\nuntracked file mode 100644\n--- /dev/null\n+++ b/{rel_str}\n"
-            );
-            if line_count > 0 {
-                synthetic_diff.push_str(&format!("@@ -0,0 +1,{line_count} @@\n"));
-                for line in text.lines() {
-                    synthetic_diff.push('+');
-                    synthetic_diff.push_str(line);
-                    synthetic_diff.push('\n');
-                }
-            }
-
-            let mut parsed = diffuse_parse::parse_diff(&synthetic_diff)
-                .expect("synthetic untracked diff is hunk-count exact by construction");
-            for f in &mut parsed {
-                f.status = diffuse_parse::FileStatus::Untracked;
-                f.new_bytes = Some(text.len());
-            }
-            files.extend(parsed);
+            let file = generate_file_diff_ast(FileDiffParams {
+                path: &rel_buf,
+                old_path: None,
+                old_bytes: None,
+                new_bytes: Some(text.as_bytes()),
+                status: diffuse_parse::FileStatus::Untracked,
+                old_mode: None,
+                new_mode: Some("100644"),
+                is_binary: false,
+                context: 3,
+                mode: WhitespaceMode::default(),
+            });
+            files.push(file);
         }
 
         Ok(UntrackedOutput {
             files,

@@ -200,9 +192,9 @@
     /// pathspec filter.
     pub fn file_statuses(
         &self,
         compare: &GitCompare,
-        pathspecs: &[String],
+        pathspecs: &[OsString],
     ) -> Result<Vec<GitFileStatus>, GitError> {
         match compare {
             GitCompare::Range { range, .. } => {
                 self.status_commit_range(&range.0, &range.1, pathspecs)

@@ -217,13 +209,14 @@
     /// Return whether a positive literal pathspec (file or directory) exists in
     /// the active `compare` target (endpoint tree(s), staged index, or working
     /// tree).
     #[must_use]
-    pub fn pathspec_exists(&self, compare: &GitCompare, raw_pathspec: &str) -> bool {
-        let clean = pathspec_clean(raw_pathspec);
-        if clean.is_empty() || clean == "." {
+    pub fn pathspec_exists(&self, compare: &GitCompare, raw_pathspec: impl AsRef<OsStr>) -> bool {
+        let clean = pathspec_clean(raw_pathspec.as_ref());
+        if path_is_empty(&clean) || clean == Path::new(".") {
             return true;
         }
+        let clean_bstr = path_to_bstring(&clean);
         let tree_has_path = |rev: &str| -> bool {
             let Ok(oid) = self.inner.rev_parse_single(rev.trim()) else {
                 return false;
             };

@@ -235,14 +228,15 @@
         let index_has_path = || -> bool {
             let Ok(index) = self.inner.index_or_empty() else {
                 return false;
             };
-            let clean_bytes = clean.as_bytes();
-            let dir_prefix = format!("{clean}/");
-            let dir_prefix_bytes = dir_prefix.as_bytes();
+            let clean_bytes = clean_bstr.as_slice();
+            let mut dir_prefix_bytes = Vec::with_capacity(clean_bytes.len() + 1);
+            dir_prefix_bytes.extend_from_slice(clean_bytes);
+            dir_prefix_bytes.push(b'/');
             index.entries().iter().any(|entry| {
                 let p = entry.path(&index).as_bytes();
-                p == clean_bytes || p.starts_with(dir_prefix_bytes)
+                p == clean_bytes || p.starts_with(&dir_prefix_bytes)
             })
         };
 
         match compare {

@@ -293,11 +287,11 @@
                 collect_tree_file_paths(&new_tree, &mut all);
             }
             GitCompare::Staged => {
                 for st in self.status_staged(&[])? {
-                    changed.insert(BString::from(st.path));
+                    changed.insert(path_to_bstring(&st.path));
                     if let Some(old) = st.old_path {
-                        changed.insert(BString::from(old));
+                        changed.insert(path_to_bstring(&old));
                     }
                 }
                 if let Ok(head_id) = self.inner.head_tree_id()
                     && let Some(head_tree) = peel_to_tree(&self.inner, head_id.detach())

@@ -323,11 +317,11 @@
                         );
                     }
                     if let Ok(staged) = self.status_staged(&[]) {
                         for st in staged {
-                            changed.insert(BString::from(st.path));
+                            changed.insert(path_to_bstring(&st.path));
                             if let Some(old) = st.old_path {
-                                changed.insert(BString::from(old));
+                                changed.insert(path_to_bstring(&old));
                             }
                         }
                     }
                 } else if let Ok(head_id) = self.inner.head_tree_id()

@@ -336,11 +330,11 @@
                     collect_tree_file_paths(&head_tree, &mut all);
                 }
 
                 for st in self.status_unstaged(&[])? {
-                    changed.insert(BString::from(st.path));
+                    changed.insert(path_to_bstring(&st.path));
                     if let Some(old) = st.old_path {
-                        changed.insert(BString::from(old));
+                        changed.insert(path_to_bstring(&old));
                     }
                 }
                 if let Ok(untracked) = self.untracked_paths(&[]) {
                     for p in untracked {

@@ -365,9 +359,9 @@
     pub fn status_commit_range(
         &self,
         old_rev: &str,
         new_rev: &str,
-        pathspecs: &[String],
+        pathspecs: &[OsString],
     ) -> Result<Vec<GitFileStatus>, GitError> {
         let old_id = self.inner.rev_parse_single(old_rev.trim())?.detach();
         let new_id = self.inner.rev_parse_single(new_rev.trim())?.detach();
 

@@ -427,9 +421,9 @@
         }
     }
 
     /// Query staged changes comparing `HEAD^{tree}` to the current index.
-    pub fn status_staged(&self, pathspecs: &[String]) -> Result<Vec<GitFileStatus>, GitError> {
+    pub fn status_staged(&self, pathspecs: &[OsString]) -> Result<Vec<GitFileStatus>, GitError> {
         let head_tree_id = self
             .inner
             .head_tree_id_or_empty()
             .map_err(|e| GitError::OperationFailed(format!("failed to get HEAD tree: {e}")))?;

@@ -448,9 +442,9 @@
                         entry_mode,
                         id,
                         ..
                     } => (
-                        location.to_string(),
+                        bstr_to_path_buf(location.as_bstr()),
                         None,
                         diffuse_parse::FileStatus::Added,
                         None,
                         Some(format!("{:o}", entry_mode.bits())),

@@ -462,9 +456,9 @@
                         entry_mode,
                         id,
                         ..
                     } => (
-                        location.to_string(),
+                        bstr_to_path_buf(location.as_bstr()),
                         None,
                         diffuse_parse::FileStatus::Deleted,
                         Some(format!("{:o}", entry_mode.bits())),
                         None,

@@ -484,9 +478,9 @@
                         } else {
                             diffuse_parse::FileStatus::Modified
                         };
                         (
-                            location.to_string(),
+                            bstr_to_path_buf(location.as_bstr()),
                             None,
                             st,
                             Some(format!("{:o}", previous_entry_mode.bits())),
                             Some(format!("{:o}", entry_mode.bits())),

@@ -501,10 +495,10 @@
                         entry_mode,
                         id,
                         ..
                     } => (
-                        location.to_string(),
-                        Some(source_location.to_string()),
+                        bstr_to_path_buf(location.as_bstr()),
+                        Some(bstr_to_path_buf(source_location.as_bstr())),
                         diffuse_parse::FileStatus::Renamed,
                         None,
                         Some(format!("{:o}", entry_mode.bits())),
                         Some(source_id.into_owned()),

@@ -538,9 +532,9 @@
     }
 
     /// Query unstaged changes comparing the current index to the active working
     /// tree.
-    pub fn status_unstaged(&self, pathspecs: &[String]) -> Result<Vec<GitFileStatus>, GitError> {
+    pub fn status_unstaged(&self, pathspecs: &[OsString]) -> Result<Vec<GitFileStatus>, GitError> {
         let index = self.open_fresh_index()?;
         let platform = self
             .inner
             .status(gix::progress::Discard)?

@@ -560,9 +554,9 @@
                 Some(s) => s,
                 None => continue,
             };
 
-            let path = item.rela_path().to_string();
+            let path = bstr_to_path_buf(item.rela_path().as_bstr());
             let mut old_path = None;
             let mut old_mode = None;
             let new_mode = match &item {
                 gix::status::index_worktree::Item::Modification {

@@ -594,9 +588,9 @@
                 }
                 gix::status::plumbing::index_as_worktree_with_renames::Summary::Renamed
                 | gix::status::plumbing::index_as_worktree_with_renames::Summary::Copied => {
                     if let gix::status::index_worktree::Item::Rewrite { source, .. } = &item {
-                        old_path = Some(source.rela_path().to_string());
+                        old_path = Some(bstr_to_path_buf(source.rela_path().as_bstr()));
                     }
                     diffuse_parse::FileStatus::Renamed
                 }
             };

@@ -648,9 +642,9 @@
 
 /// Build a sound directory-pruning pathspec list for `gix` (`dirwalk` and
 /// `into_index_worktree_iter`) whose matched set is always a superset of
 /// [`pathspecs_match`].
-fn gix_prefilter_pathspecs(pathspecs: &[String]) -> Vec<BString> {
+fn gix_prefilter_pathspecs(pathspecs: &[OsString]) -> Vec<BString> {
     if pathspecs.is_empty() {
         return Vec::new();
     }
     let mut includes: Vec<BString> = Vec::new();

@@ -660,18 +654,20 @@
     for ps in pathspecs {
         if let Some(inner) = pathspec_strip_exclude(ps) {
             if !pathspec_is_glob(ps) {
                 let clean = pathspec_clean(inner);
-                if !clean.is_empty() && clean != "." {
-                    excludes.push(BString::from(format!(":(exclude){clean}")));
+                if !path_is_empty(&clean) && clean != Path::new(".") {
+                    let mut excl = BString::from(":(exclude)");
+                    excl.extend_from_slice(path_to_bstring(&clean).as_slice());
+                    excludes.push(excl);
                 }
             }
         } else {
             let prefix = pathspec_literal_prefix(ps);
-            if prefix.is_empty() {
+            if path_is_empty(&prefix) {
                 any_unbounded_include = true;
             } else {
-                includes.push(BString::from(prefix));
+                includes.push(path_to_bstring(&prefix));
             }
         }
     }
 

@@ -758,9 +754,9 @@
 /// Convert `gix` tree-diff changes directly into [`GitFileStatus`] entries,
 /// skipping tree-mode records (including directory-level `Rewrite`s).
 fn collect_tree_changes(
     changes: Vec<gix::object::tree::diff::ChangeDetached>,
-    pathspecs: &[String],
+    pathspecs: &[OsString],
 ) -> Vec<GitFileStatus> {
     let mut statuses = Vec::new();
     for change in changes {
         let (path, old_path, status, old_mode, new_mode, old_id, new_id) = match change {

@@ -773,9 +769,9 @@
                 if entry_mode.is_tree() {
                     continue;
                 }
                 (
-                    location.to_string(),
+                    bstr_to_path_buf(location.as_bstr()),
                     None,
                     diffuse_parse::FileStatus::Added,
                     None,
                     Some(format!("{:o}", entry_mode.value())),

@@ -792,9 +788,9 @@
                 if entry_mode.is_tree() {
                     continue;
                 }
                 (
-                    location.to_string(),
+                    bstr_to_path_buf(location.as_bstr()),
                     None,
                     diffuse_parse::FileStatus::Deleted,
                     Some(format!("{:o}", entry_mode.value())),
                     None,

@@ -817,9 +813,9 @@
                 } else {
                     diffuse_parse::FileStatus::Modified
                 };
                 (
-                    location.to_string(),
+                    bstr_to_path_buf(location.as_bstr()),
                     None,
                     st,
                     Some(format!("{:o}", previous_entry_mode.value())),
                     Some(format!("{:o}", entry_mode.value())),

@@ -838,10 +834,10 @@
                 if entry_mode.is_tree() {
                     continue;
                 }
                 (
-                    location.to_string(),
-                    Some(source_location.to_string()),
+                    bstr_to_path_buf(location.as_bstr()),
+                    Some(bstr_to_path_buf(source_location.as_bstr())),
                     diffuse_parse::FileStatus::Renamed,
                     None,
                     Some(format!("{:o}", entry_mode.value())),
                     Some(source_id),
```

</details>

<details open>
<summary><b>crates/diffuse-git/src/tests.rs</b> <code>(86kB +3.4kB: -87 +197)</code></summary>

```diff
@@ -1,7 +1,11 @@
 //! Unit tests for diffuse-git repository operations and types.
 
-use std::{fs, path::Path};
+use std::{
+    ffi::OsString,
+    fs,
+    path::{Path, PathBuf},
+};
 
 use crate::{
     GitBlob, GitCompare, GitDiffOptions, RefPair, Repo, Repository, RevisionRange,
     parse_git_rev_and_pathspecs,

@@ -176,18 +180,24 @@
 
     // Explicit separator --
     let (revs, paths) = parse_git_rev_and_pathspecs(
         Some(dir),
-        &["HEAD".to_string(), "--".to_string(), "file.txt".to_string()],
+        &[
+            OsString::from("HEAD"),
+            OsString::from("--"),
+            OsString::from("file.txt"),
+        ],
     );
     assert_eq!(revs, vec!["HEAD"]);
-    assert_eq!(paths, vec!["file.txt"]);
+    assert_eq!(paths, vec![OsString::from("file.txt")]);
 
     // Disambiguation: commit hash vs file
-    let (revs2, paths2) =
-        parse_git_rev_and_pathspecs(Some(dir), &[c1.clone(), "file.txt".to_string()]);
+    let (revs2, paths2) = parse_git_rev_and_pathspecs(
+        Some(dir),
+        &[OsString::from(&c1), OsString::from("file.txt")],
+    );
     assert_eq!(revs2, vec![c1]);
-    assert_eq!(paths2, vec!["file.txt"]);
+    assert_eq!(paths2, vec![OsString::from("file.txt")]);
 }
 
 #[test]
 fn test_review_target_native() {

@@ -408,32 +418,35 @@
 
     // 2. Untracked DiffFiles with binary detection & skipping
     let out = repo.untracked_files(&[]).unwrap();
     assert_eq!(out.files.len(), 2);
-    assert_eq!(out.skipped_binary, vec!["untracked_binary.bin".to_string()]);
+    assert_eq!(
+        out.skipped_binary,
+        vec![PathBuf::from("untracked_binary.bin")]
+    );
 
     let f1 = out
         .files
         .iter()
-        .find(|f| f.path == "untracked.txt")
+        .find(|f| f.path == Path::new("untracked.txt"))
         .unwrap();
     assert_eq!(f1.status, diffuse_parse::FileStatus::Untracked);
     assert_eq!(f1.hunks.len(), 1);
     assert_eq!(f1.hunks[0].rows.len(), 2);
 
     let f2 = out
         .files
         .iter()
-        .find(|f| f.path == "nested/deep/file.txt")
+        .find(|f| f.path == Path::new("nested/deep/file.txt"))
         .unwrap();
     assert_eq!(f2.status, diffuse_parse::FileStatus::Untracked);
     assert_eq!(f2.hunks.len(), 1);
     assert_eq!(f2.hunks[0].rows.len(), 1);
 
     // 3. Pathspec filter
-    let filtered = repo.untracked_files(&["nested/".to_string()]).unwrap();
+    let filtered = repo.untracked_files(&[OsString::from("nested/")]).unwrap();
     assert_eq!(filtered.files.len(), 1);
-    assert_eq!(filtered.files[0].path, "nested/deep/file.txt");
+    assert_eq!(filtered.files[0].path, Path::new("nested/deep/file.txt"));
     assert!(filtered.skipped_binary.is_empty());
 }
 
 #[test]

@@ -461,15 +474,15 @@
 
     let statuses = repo.file_statuses(&GitCompare::Worktree, &[]).unwrap();
     let f1 = statuses
         .iter()
-        .find(|s| s.path == "file1.txt")
+        .find(|s| s.path == Path::new("file1.txt"))
         .expect("file1.txt status");
     assert_eq!(f1.status, diffuse_parse::FileStatus::Modified);
 
     let f2 = statuses
         .iter()
-        .find(|s| s.path == "file2.txt")
+        .find(|s| s.path == Path::new("file2.txt"))
         .expect("file2.txt status");
     assert_eq!(f2.status, diffuse_parse::FileStatus::Deleted);
 
     // 2. Stage changes:

@@ -486,24 +499,24 @@
     let staged_statuses = repo.file_statuses(&GitCompare::Staged, &[]).unwrap();
 
     let sf1 = staged_statuses
         .iter()
-        .find(|s| s.path == "file1.txt")
+        .find(|s| s.path == Path::new("file1.txt"))
         .expect("file1.txt staged");
     assert_eq!(sf1.status, diffuse_parse::FileStatus::Modified);
 
     let s_add = staged_statuses
         .iter()
-        .find(|s| s.path == "added.txt")
+        .find(|s| s.path == Path::new("added.txt"))
         .expect("added.txt staged");
     assert_eq!(s_add.status, diffuse_parse::FileStatus::Added);
 
     let s_ren = staged_statuses
         .iter()
-        .find(|s| s.path == "renamed3.txt")
+        .find(|s| s.path == Path::new("renamed3.txt"))
         .expect("renamed3.txt staged");
     assert_eq!(s_ren.status, diffuse_parse::FileStatus::Renamed);
-    assert_eq!(s_ren.old_path.as_deref(), Some("file3.txt"));
+    assert_eq!(s_ren.old_path.as_deref(), Some(Path::new("file3.txt")));
 
     // 3. Commit staged changes to c2 and test commit range
     let c2 = crate::testing::commit_index(&repo, "commit c2")
         .unwrap()

@@ -514,21 +527,19 @@
         raw: vec![],
     };
     let range_statuses = repo.file_statuses(&range_cmp, &[]).unwrap();
     assert_eq!(range_statuses.len(), 3);
-    assert!(
-        range_statuses
-            .iter()
-            .any(|s| s.path == "file1.txt" && s.status == diffuse_parse::FileStatus::Modified)
-    );
-    assert!(
-        range_statuses
-            .iter()
-            .any(|s| s.path == "added.txt" && s.status == diffuse_parse::FileStatus::Added)
-    );
-    assert!(range_statuses.iter().any(|s| s.path == "renamed3.txt"
-        && s.status == diffuse_parse::FileStatus::Renamed
-        && s.old_path.as_deref() == Some("file3.txt")));
+    assert!(range_statuses.iter().any(|s| {
+        s.path == Path::new("file1.txt") && s.status == diffuse_parse::FileStatus::Modified
+    }));
+    assert!(range_statuses.iter().any(|s| {
+        s.path == Path::new("added.txt") && s.status == diffuse_parse::FileStatus::Added
+    }));
+    assert!(range_statuses.iter().any(|s| {
+        s.path == Path::new("renamed3.txt")
+            && s.status == diffuse_parse::FileStatus::Renamed
+            && s.old_path.as_deref() == Some(Path::new("file3.txt"))
+    }));
 }
 
 /// Moving files between directories must report the file renames only: the
 /// tree-level `Rewrite` that `gix` synthesizes for the moved directory pair

@@ -573,9 +584,17 @@
         .expect("range status");
 
     let mut summary: Vec<(String, Option<String>, diffuse_parse::FileStatus)> = statuses
         .iter()
-        .map(|s| (s.path.clone(), s.old_path.clone(), s.status))
+        .map(|s| {
+            (
+                s.path.to_string_lossy().into_owned(),
+                s.old_path
+                    .as_ref()
+                    .map(|p| p.to_string_lossy().into_owned()),
+                s.status,
+            )
+        })
         .collect();
     summary.sort_by(|a, b| a.0.cmp(&b.0));
     assert_eq!(
         summary,

@@ -781,9 +800,17 @@
         })
         .collect();
     let actual: Vec<(String, Option<String>, diffuse_parse::FileStatus)> = statuses
         .iter()
-        .map(|s| (s.path.clone(), s.old_path.clone(), s.status))
+        .map(|s| {
+            (
+                s.path.to_string_lossy().into_owned(),
+                s.old_path
+                    .as_ref()
+                    .map(|p| p.to_string_lossy().into_owned()),
+                s.status,
+            )
+        })
         .collect();
     assert_eq!(
         actual, expected,
         "exact ordering and rename pairing must match gix"

@@ -833,13 +860,16 @@
     )));
 
     // Pathspec filtering still matches either old_path or path on renames
     let filtered = repo
-        .status_commit_range(&c1, &c2, &["fuzzy/src.rs".to_string()])
+        .status_commit_range(&c1, &c2, &[OsString::from("fuzzy/src.rs")])
         .unwrap();
     assert_eq!(filtered.len(), 1);
-    assert_eq!(filtered[0].path, "fuzzy/dst.rs");
-    assert_eq!(filtered[0].old_path.as_deref(), Some("fuzzy/src.rs"));
+    assert_eq!(filtered[0].path, Path::new("fuzzy/dst.rs"));
+    assert_eq!(
+        filtered[0].old_path.as_deref(),
+        Some(Path::new("fuzzy/src.rs"))
+    );
 }
 
 #[test]
 fn test_range_status_respects_diff_renames_config_and_limit() {

@@ -906,14 +936,14 @@
     )
     .unwrap();
     let repo_limited = Repository::open(dir).unwrap();
     let st_limited = repo_limited.status_commit_range(&c1, &c2, &[]).unwrap();
-    let renamed: Vec<&str> = st_limited
+    let renamed: Vec<&Path> = st_limited
         .iter()
         .filter(|s| s.status == diffuse_parse::FileStatus::Renamed)
-        .map(|s| s.path.as_str())
+        .map(|s| s.path.as_path())
         .collect();
-    assert_eq!(renamed, vec!["exact_new.rs"]);
+    assert_eq!(renamed, vec![Path::new("exact_new.rs")]);
 
     // 3. diff.renames = copies delegates to gix copy tracking cleanly
     fs::write(
         &config_path,

@@ -921,13 +951,11 @@
     )
     .unwrap();
     let repo_copies = Repository::open(dir).unwrap();
     let st_copies = repo_copies.status_commit_range(&c1, &c2, &[]).unwrap();
-    assert!(
-        st_copies
-            .iter()
-            .any(|s| s.path == "exact_new.rs" && s.status == diffuse_parse::FileStatus::Renamed)
-    );
+    assert!(st_copies.iter().any(|s| {
+        s.path == Path::new("exact_new.rs") && s.status == diffuse_parse::FileStatus::Renamed
+    }));
 }
 
 #[test]
 fn test_diff_text_identical() {

@@ -1013,9 +1041,9 @@
     use diffuse_parse::FileStatus;
 
     // 1. Added text file
     let added = generate_file_diff(FileDiffParams {
-        path: "added.rs",
+        path: Path::new("added.rs"),
         old_path: None,
         old_bytes: None,
         new_bytes: Some(b"fn new_func() {}\n"),
         status: FileStatus::Added,

@@ -1035,9 +1063,9 @@
     assert!(added.patch.contains("+fn new_func() {}\n"));
 
     // 2. Deleted text file
     let deleted = generate_file_diff(FileDiffParams {
-        path: "deleted.rs",
+        path: Path::new("deleted.rs"),
         old_path: None,
         old_bytes: Some(b"fn old_func() {}\n"),
         new_bytes: None,
         status: FileStatus::Deleted,

@@ -1057,10 +1085,10 @@
     assert!(deleted.patch.contains("-fn old_func() {}\n"));
 
     // 3. Renamed file
     let renamed = generate_file_diff(FileDiffParams {
-        path: "new_name.rs",
-        old_path: Some("old_name.rs"),
+        path: Path::new("new_name.rs"),
+        old_path: Some(Path::new("old_name.rs")),
         old_bytes: Some(b"same content\n"),
         new_bytes: Some(b"same content\n"),
         status: FileStatus::Renamed,
         old_mode: Some("100644"),

@@ -1069,9 +1097,12 @@
         context: 3,
         mode: WhitespaceMode::TrimEquality,
     });
     assert_eq!(renamed.file.status, FileStatus::Renamed);
-    assert_eq!(renamed.file.old_path.as_deref(), Some("old_name.rs"));
+    assert_eq!(
+        renamed.file.old_path.as_deref(),
+        Some(Path::new("old_name.rs"))
+    );
     assert!(renamed.file.hunks.is_empty());
     assert!(
         renamed
             .patch

@@ -1079,9 +1110,9 @@
     );
 
     // 4. Binary file
     let binary = generate_file_diff(FileDiffParams {
-        path: "image.png",
+        path: Path::new("image.png"),
         old_path: None,
         old_bytes: Some(b"\0\0PNG"),
         new_bytes: Some(b"\0\0PNG2"),
         status: FileStatus::Modified,

@@ -1136,17 +1167,23 @@
         res.diff
             .contains("untracked file mode 100644\n--- /dev/null\n+++ b/untracked.txt\n")
     );
     assert_eq!(
-        res.old_content.get("file1.txt").map(String::as_str),
+        res.old_content
+            .get(Path::new("file1.txt"))
+            .map(String::as_str),
         Some("line1\nline2\nline3\n")
     );
     assert_eq!(
-        res.new_content.get("file1.txt").map(String::as_str),
+        res.new_content
+            .get(Path::new("file1.txt"))
+            .map(String::as_str),
         Some("line1\nline2_mod\nline3\n")
     );
     assert_eq!(
-        res.new_content.get("untracked.txt").map(String::as_str),
+        res.new_content
+            .get(Path::new("untracked.txt"))
+            .map(String::as_str),
         Some("new content\n")
     );
 }
 

@@ -1166,9 +1203,13 @@
         crate::diff::WhitespaceMode::TrimEquality,
     )
     .unwrap();
     assert_eq!(res.files.len(), 2);
-    let a_file = res.files.iter().find(|f| f.path == "a.txt").unwrap();
+    let a_file = res
+        .files
+        .iter()
+        .find(|f| f.path == Path::new("a.txt"))
+        .unwrap();
     assert!(!a_file.hunks.is_empty(), "a.txt must have hunks");
 }
 
 #[test]

@@ -1225,9 +1266,9 @@
     )
     .unwrap();
     assert_eq!(res.files.len(), 1);
     let sub_file = &res.files[0];
-    assert_eq!(sub_file.path, "my_sub");
+    assert_eq!(sub_file.path, Path::new("my_sub"));
     assert!(!sub_file.hunks.is_empty());
     assert!(!sub_file.raw_hunks.is_empty());
     assert!(res.diff.contains("Subproject commit"));
 }

@@ -1433,9 +1474,13 @@
     let cmp = GitCompare::resolve(&repo, &[format!("{c1}..{c2}")], false);
     let res = crate::diff::diff_repository(&repo, &cmp, &[], 3, crate::diff::WhitespaceMode::Exact)
         .expect("diff succeeds");
     assert_eq!(res.files.len(), 2);
-    let a_file = res.files.iter().find(|f| f.path == "a.txt").unwrap();
+    let a_file = res
+        .files
+        .iter()
+        .find(|f| f.path == Path::new("a.txt"))
+        .unwrap();
     assert_eq!(a_file.status, diffuse_parse::FileStatus::Modified);
 }
 
 #[test]

@@ -1591,9 +1636,9 @@
     let cmp = GitCompare::resolve(&repo, &["tag-head^!".to_string()], false);
     let res = crate::diff::diff_repository(&repo, &cmp, &[], 3, crate::diff::WhitespaceMode::Exact)
         .expect("diff with tag^!");
     assert_eq!(res.files.len(), 1);
-    assert_eq!(res.files[0].path, "a.txt");
+    assert_eq!(res.files[0].path, Path::new("a.txt"));
 
     // Invalid target fails
     assert!(repo.create_tag("invalid", "no-such-ref").is_err());
 }

@@ -1602,9 +1647,9 @@
 fn test_pathspecs_match_with_excludes() {
     use crate::status::pathspecs_match;
 
     // Empty pathspecs matches everything
-    assert!(pathspecs_match("src/lib.rs", &[]));
+    assert!(pathspecs_match("src/lib.rs", &[] as &[&str]));
 
     // Plain inclusion pattern
     let inc = vec!["src/".to_string()];
     assert!(pathspecs_match("src/lib.rs", &inc));

@@ -1963,29 +2008,29 @@
     // Exact unchanged file pathspec -> materialized as Unmodified
     let exact = crate::diff_paths_with_pathspecs(
         &old_dir,
         &new_dir,
-        &["sub/same.rs".to_string()],
+        &[OsString::from("sub/same.rs")],
         3,
         crate::WhitespaceMode::Exact,
     )
     .unwrap();
     assert_eq!(exact.files.len(), 1);
-    assert_eq!(exact.files[0].path, "sub/same.rs");
+    assert_eq!(exact.files[0].path, Path::new("sub/same.rs"));
     assert_eq!(exact.files[0].status, diffuse_parse::FileStatus::Unmodified);
     assert!(exact.diff.contains("unmodified file mode"));
 
     // Directory pathspec -> changed files only
     let dir_only = crate::diff_paths_with_pathspecs(
         &old_dir,
         &new_dir,
-        &["sub/".to_string()],
+        &[OsString::from("sub/")],
         3,
         crate::WhitespaceMode::Exact,
     )
     .unwrap();
     assert_eq!(dir_only.files.len(), 1);
-    assert_eq!(dir_only.files[0].path, "sub/mod.rs");
+    assert_eq!(dir_only.files[0].path, Path::new("sub/mod.rs"));
     assert_eq!(
         dir_only.files[0].status,
         diffuse_parse::FileStatus::Modified
     );

@@ -1993,15 +2038,15 @@
     // Exclusion pathspec
     let excl = crate::diff_paths_with_pathspecs(
         &old_dir,
         &new_dir,
-        &[":!sub/".to_string()],
+        &[OsString::from(":!sub/")],
         3,
         crate::WhitespaceMode::Exact,
     )
     .unwrap();
     assert_eq!(excl.files.len(), 1);
-    assert_eq!(excl.files[0].path, "other.rs");
+    assert_eq!(excl.files[0].path, Path::new("other.rs"));
 
     // Identical file-to-file pair -> Unmodified
     let ident_files = crate::diff_paths_with_pathspecs(
         &old_dir.join("sub/same.rs"),

@@ -2043,20 +2088,20 @@
     fs::create_dir_all(dir.join("corpus-c/expect")).unwrap();
     fs::write(dir.join("corpus-c/expect/structure.txt"), "c new\n").unwrap();
     fs::write(dir.join("corpus-c/expect/wire.jsonl"), "c wire\n").unwrap();
 
-    let glob = vec!["**/structure.txt".to_string()];
+    let glob = vec![OsString::from("**/structure.txt")];
 
     // 1. Worktree unstaged with `**/structure.txt` matches root + nested
     let unstaged = repo.status_unstaged(&glob).unwrap();
-    let mut unstaged_paths: Vec<&str> = unstaged.iter().map(|s| s.path.as_str()).collect();
+    let mut unstaged_paths: Vec<&Path> = unstaged.iter().map(|s| s.path.as_path()).collect();
     unstaged_paths.sort_unstable();
     assert_eq!(
         unstaged_paths,
         vec![
-            "corpus-a/expect/structure.txt",
-            "corpus-b/expect/structure.txt",
-            "structure.txt",
+            Path::new("corpus-a/expect/structure.txt"),
+            Path::new("corpus-b/expect/structure.txt"),
+            Path::new("structure.txt"),
         ]
     );
 
     // 2. Untracked paths with `**/structure.txt` + `^corpus-b/` exclusion

@@ -2065,15 +2110,21 @@
         untracked,
         vec![std::path::PathBuf::from("corpus-c/expect/structure.txt")]
     );
 
-    let caret_excl = vec!["**/structure.txt".to_string(), "^corpus-b/".to_string()];
+    let caret_excl = vec![
+        OsString::from("**/structure.txt"),
+        OsString::from("^corpus-b/"),
+    ];
     let unstaged_excl = repo.status_unstaged(&caret_excl).unwrap();
-    let mut excl_paths: Vec<&str> = unstaged_excl.iter().map(|s| s.path.as_str()).collect();
+    let mut excl_paths: Vec<&Path> = unstaged_excl.iter().map(|s| s.path.as_path()).collect();
     excl_paths.sort_unstable();
     assert_eq!(
         excl_paths,
-        vec!["corpus-a/expect/structure.txt", "structure.txt"]
+        vec![
+            Path::new("corpus-a/expect/structure.txt"),
+            Path::new("structure.txt"),
+        ]
     );
 
     // 3. Staged with glob + glob exclusion
     for p in [

@@ -2085,18 +2136,21 @@
     ] {
         crate::stage_file(&repo, p).unwrap();
     }
     let staged = repo
-        .status_staged(&["**/structure.txt".to_string(), ":!corpus-a/**".to_string()])
+        .status_staged(&[
+            OsString::from("**/structure.txt"),
+            OsString::from(":!corpus-a/**"),
+        ])
         .unwrap();
-    let mut staged_paths: Vec<&str> = staged.iter().map(|s| s.path.as_str()).collect();
+    let mut staged_paths: Vec<&Path> = staged.iter().map(|s| s.path.as_path()).collect();
     staged_paths.sort_unstable();
     assert_eq!(
         staged_paths,
         vec![
-            "corpus-b/expect/structure.txt",
-            "corpus-c/expect/structure.txt",
-            "structure.txt",
+            Path::new("corpus-b/expect/structure.txt"),
+            Path::new("corpus-c/expect/structure.txt"),
+            Path::new("structure.txt"),
         ]
     );
 }
 

@@ -2169,9 +2223,9 @@
         dirty_same.files.len(),
         1,
         "dirty submodule at same commit must appear in worktree diff"
     );
-    assert_eq!(dirty_same.files[0].path, "my_sub");
+    assert_eq!(dirty_same.files[0].path, Path::new("my_sub"));
     assert!(
         dirty_same
             .diff
             .contains(&format!("-Subproject commit {sub_c1}")),

@@ -2206,9 +2260,9 @@
         bumped_clean.files.len(),
         1,
         "committed submodule pointer bump must appear in worktree diff"
     );
-    assert_eq!(bumped_clean.files[0].path, "my_sub");
+    assert_eq!(bumped_clean.files[0].path, Path::new("my_sub"));
     assert!(
         bumped_clean
             .diff
             .contains(&format!("-Subproject commit {sub_c1}")),

@@ -2234,9 +2288,9 @@
         crate::diff::WhitespaceMode::TrimEquality,
     )
     .unwrap();
     assert_eq!(bumped_dirty.files.len(), 1);
-    assert_eq!(bumped_dirty.files[0].path, "my_sub");
+    assert_eq!(bumped_dirty.files[0].path, Path::new("my_sub"));
     assert!(
         bumped_dirty
             .diff
             .contains(&format!("-Subproject commit {sub_c1}")),

@@ -2274,8 +2328,39 @@
         out.files.len(),
         1,
         "untracked non-UTF-8 filename must be read and diffed rather than dropped with ENOENT"
     );
+    assert_eq!(out.files[0].path, Path::new(raw_name));
+
+    // `stage_file`, `status_staged`, `diff_repository`, and `discard_file`
+    // operate losslessly on non-UTF-8 paths.
+    crate::mutation::stage_file(&repo, Path::new(raw_name)).unwrap();
+    let staged = repo.status_staged(&[raw_name.to_os_string()]).unwrap();
+    assert_eq!(staged.len(), 1);
+    assert_eq!(staged[0].path, Path::new(raw_name));
+
+    fs::write(&raw_path, "modified raw bytes\n").unwrap();
+    let wt_diff = crate::diff::diff_repository(
+        &repo,
+        &GitCompare::Worktree,
+        &[raw_name.to_os_string()],
+        3,
+        crate::diff::WhitespaceMode::Exact,
+    )
+    .unwrap();
+    assert_eq!(wt_diff.files.len(), 1);
+    assert_eq!(wt_diff.files[0].path, Path::new(raw_name));
+    assert_eq!(
+        wt_diff
+            .new_content
+            .get(Path::new(raw_name))
+            .map(String::as_str),
+        Some("modified raw bytes\n")
+    );
+
+    crate::mutation::discard_file(&repo, Path::new(raw_name)).unwrap();
+    assert_eq!(fs::read_to_string(&raw_path).unwrap(), "hello raw bytes\n");
+    crate::mutation::unstage_file(&repo, Path::new(raw_name)).unwrap();
 
     // `pathspec_candidates` preserves raw bytes losslessly for shell
     // completion.
     let candidates = repo.pathspec_candidates(&GitCompare::Worktree).unwrap();

@@ -2286,20 +2371,45 @@
             .any(|p| p.as_slice() == b"notes_\xff.txt"),
         "expected raw non-UTF-8 byte path in candidates: {:?}",
         candidates.changed
     );
-
-    // `normalize_os_path_token` + `bstr_to_os_string` round-trip raw bytes.
-    let (has_dot_slash, norm) =
-        crate::path::normalize_os_path_token(OsStr::from_bytes(b"./dir_\xff/sub/")).unwrap();
-    assert!(has_dot_slash);
-    assert_eq!(norm.as_slice(), b"dir_\xff/sub/");
     assert_eq!(
-        crate::path::bstr_to_os_string(norm.as_ref()).as_deref(),
+        crate::path::bstr_to_os_string(gix::bstr::BStr::new(b"dir_\xff/sub/")).as_deref(),
         Some(OsStr::from_bytes(b"dir_\xff/sub/"))
     );
 }
 
+#[cfg(unix)]
+#[test]
+fn test_symlinked_repo_root_canonicalization_matches_macos_var_symlink() {
+    use std::os::unix::fs::symlink;
+
+    // Simulates macOS `/var/folders/...` -> `/private/var/folders/...` where
+    // the repo root and current working directory arrive via different sides
+    // of a directory symlink.
+    let tmp = tempfile::tempdir().unwrap();
+    let real_root = tmp.path().join("private_root");
+    let link_root = tmp.path().join("var_link");
+    fs::create_dir_all(real_root.join("crates/pkg")).unwrap();
+    let _repo = crate::testing::init_repo(&real_root).unwrap();
+    symlink(&real_root, &link_root).unwrap();
+
+    assert_eq!(
+        crate::path::subdir_prefix_bstring(&link_root, &real_root.join("crates/pkg")),
+        Some(gix::bstr::BString::from("crates/pkg/"))
+    );
+    assert_eq!(
+        crate::path::subdir_prefix_bstring(&real_root, &link_root.join("crates/pkg")),
+        Some(gix::bstr::BString::from("crates/pkg/"))
+    );
+
+    let discovered = Repo::discover(&link_root.join("crates/pkg")).expect("discover via symlink");
+    assert_eq!(
+        discovered.root().map(crate::path::canonicalize_path),
+        Some(crate::path::canonicalize_path(&real_root))
+    );
+}
+
 #[test]
 fn test_stage_and_unstage_hunk_do_not_poison_index_stat_cache() {
     let dir = tempfile::tempdir().unwrap();
     let base_code = "\

@@ -2455,9 +2565,9 @@
     assert_stat_cleared(&repo, "new.rs");
     let wt_new = crate::diff::diff_repository(
         &repo,
         &GitCompare::Worktree,
-        &["new.rs".to_string()],
+        &[OsString::from("new.rs")],
         0,
         crate::diff::WhitespaceMode::Exact,
     )
     .unwrap();

@@ -2478,9 +2588,9 @@
     assert_stat_cleared(&repo, "new.rs");
     let wt_new_after_unstage = crate::diff::diff_repository(
         &repo,
         &GitCompare::Worktree,
-        &["new.rs".to_string()],
+        &[OsString::from("new.rs")],
         0,
         crate::diff::WhitespaceMode::Exact,
     )
     .unwrap();
```

</details>

<details open>
<summary><b>crates/diffuse-parse/src/diff.rs</b> <code>(15kB +139B: -3 +7)</code></summary>

```diff
@@ -1,19 +1,23 @@
 //! Unified diff parser for streaming and batch changesets.
 
+use std::path::Path;
+
 use crate::{
     error::{HunkCountMismatch, check_hunk},
     file::{
         DiffFile, FileStatus, hunk_path, is_valid_diff_file, parse_diff_git_paths, unquote_git_path,
     },
     hunk::{Hunk, parse_hunk_header},
+    path::{path_display, path_is_empty},
     row::{AddLine, CtxLine, DelLine, Row},
 };
 
 /// The bare zero-hunk content section a suppressed path carries: complete
 /// `---`/`+++` file headers, no hunks.
-pub fn zero_hunk_section(path: &str) -> String {
-    format!("diff --git a/{path} b/{path}\n--- a/{path}\n+++ b/{path}\n")
+pub fn zero_hunk_section(path: impl AsRef<Path>) -> String {
+    let display = path_display(path.as_ref());
+    format!("diff --git a/{display} b/{display}\n--- a/{display}\n+++ b/{display}\n")
 }
 
 /// Controls which auxiliary fields are materialized while parsing a unified
 /// diff stream.

@@ -197,9 +201,9 @@
                 }
             } else if let (Some(c), Some(p)) = (self.cur.as_mut(), p) {
                 // Deleted files have `+++ /dev/null` (no new path) — the old
                 // path is the only path; renames carry it via `rename to`.
-                if c.path.is_empty() {
+                if path_is_empty(&c.path) {
                     c.path = p;
                 }
             }
         } else if line.starts_with("@@ ") {
```

</details>

<details open>
<summary><b>crates/diffuse-parse/src/error.rs</b> <code>(3.4kB +90B: -4 +7)</code></summary>

```diff
@@ -6,8 +6,10 @@
 //! derive spans from them, so a mismatch means the input is corrupt (a
 //! truncated stream, a hand edit, or a buggy generator) and rendering it
 //! would silently anchor content to wrong line numbers.
 
+use std::path::{Path, PathBuf};
+
 use super::file::DiffFile;
 
 /// A hunk whose header counts disagree with its parsed rows.
 ///

@@ -17,13 +19,14 @@
 /// row (the scar trailing-whitespace stripping leaves on empty ` ` lines),
 /// and consumes one line on each side exactly like any other context row.
 #[derive(Debug, Clone, PartialEq, Eq, thiserror::Error)]
 #[error(
-    "diff hunk header claims {declared_old} old / {declared_new} new lines but the body carries {actual_old} old / {actual_new} new lines in '{path}' at @@ -{old_start} +{new_start} @@"
+    "diff hunk header claims {declared_old} old / {declared_new} new lines but the body carries {actual_old} old / {actual_new} new lines in '{}' at @@ -{old_start} +{new_start} @@",
+    crate::path::path_display(path)
 )]
 pub struct HunkCountMismatch {
     /// Repository-relative path of the file carrying the corrupt hunk.
-    pub path: String,
+    pub path: PathBuf,
     /// Old-side start line of the corrupt hunk header.
     pub old_start: u32,
     /// New-side start line of the corrupt hunk header.
     pub new_start: u32,

@@ -42,9 +45,9 @@
 /// Consumed extents derive from row line numbers (presence of `old_line`
 /// counts an old-side row, presence of `new_line` a new-side row), so the
 /// check holds for any row representation, pre- or post-collapse.
 pub fn check_hunk(
-    path: &str,
+    path: impl AsRef<Path>,
     old_start: u32,
     new_start: u32,
     declared_old: u32,
     declared_new: u32,

@@ -54,9 +57,9 @@
     if rows_old == declared_old && rows_new == declared_new {
         Ok(())
     } else {
         Err(HunkCountMismatch {
-            path: path.to_string(),
+            path: path.as_ref().to_path_buf(),
             old_start,
             new_start,
             declared_old,
             declared_new,
```

</details>

<details open>
<summary><b>crates/diffuse-parse/src/file.rs</b> <code>(10kB +1.9kB: -18 +84)</code></summary>

```diff
@@ -1,9 +1,14 @@
 //! Unified diff file models, status enumerations, and path header parsers.
 
+use std::path::PathBuf;
+
 use serde::{Deserialize, Serialize};
 
-use crate::hunk::Hunk;
+use crate::{
+    hunk::Hunk,
+    path::{path_from_bytes, path_is_empty, serde_opt_path, serde_path},
+};
 
 #[derive(Clone, Copy, PartialEq, Eq, Debug, Default, Serialize, Deserialize)]
 #[serde(rename_all = "lowercase")]
 pub enum FileStatus {

@@ -106,10 +111,12 @@
 /// A parsed diff file.
 #[derive(Clone, PartialEq, Eq, Debug, Serialize)]
 pub struct DiffFile {
     /// Repo-relative path of the NEW side (old path for deletions).
-    pub path: String,
-    pub old_path: Option<String>,
+    #[serde(with = "serde_path")]
+    pub path: PathBuf,
+    #[serde(with = "serde_opt_path")]
+    pub old_path: Option<PathBuf>,
     pub old_mode: Option<String>,
     pub new_mode: Option<String>,
     pub status: FileStatus,
     pub is_binary: bool,

@@ -131,9 +138,9 @@
     pub no_content: bool,
 }
 
 impl DiffFile {
-    pub fn new(path: impl Into<String>) -> Self {
+    pub fn new(path: impl Into<PathBuf>) -> Self {
         DiffFile {
             path: path.into(),
             old_path: None,
             old_mode: None,

@@ -167,28 +174,87 @@
         self
     }
 }
 
-pub fn unquote_git_path(raw: &str) -> String {
-    let mut s = raw.trim_end_matches(['\r', '\n']);
-    if s.starts_with('"') {
-        let end = if s.ends_with('"') {
-            s.len() - 1
-        } else {
-            s.len()
-        };
-        s = &s[1..end];
-        return s
-            .replace("\\t", "\t")
-            .replace("\\n", "\n")
-            .replace("\\\"", "\"")
-            .replace("\\\\", "\\");
+pub fn unquote_git_path(raw: &str) -> PathBuf {
+    let s = raw.trim_end_matches(['\r', '\n']);
+    if !s.starts_with('"') {
+        return PathBuf::from(s);
     }
-    s.to_string()
+    let end = if s.ends_with('"') && s.len() >= 2 {
+        s.len() - 1
+    } else {
+        s.len()
+    };
+    let inner = &s.as_bytes()[1..end];
+    let mut out = Vec::with_capacity(inner.len());
+    let mut i = 0;
+    while i < inner.len() {
+        if inner[i] == b'\\' && i + 1 < inner.len() {
+            match inner[i + 1] {
+                b'a' => {
+                    out.push(0x07);
+                    i += 2;
+                }
+                b'b' => {
+                    out.push(0x08);
+                    i += 2;
+                }
+                b't' => {
+                    out.push(b'\t');
+                    i += 2;
+                }
+                b'n' => {
+                    out.push(b'\n');
+                    i += 2;
+                }
+                b'v' => {
+                    out.push(0x0b);
+                    i += 2;
+                }
+                b'f' => {
+                    out.push(0x0c);
+                    i += 2;
+                }
+                b'r' => {
+                    out.push(b'\r');
+                    i += 2;
+                }
+                b'"' => {
+                    out.push(b'"');
+                    i += 2;
+                }
+                b'\\' => {
+                    out.push(b'\\');
+                    i += 2;
+                }
+                b'0'..=b'3'
+                    if i + 3 < inner.len()
+                        && (b'0'..=b'7').contains(&inner[i + 2])
+                        && (b'0'..=b'7').contains(&inner[i + 3]) =>
+                {
+                    let val = ((inner[i + 1] - b'0') << 6)
+                        | ((inner[i + 2] - b'0') << 3)
+                        | (inner[i + 3] - b'0');
+                    out.push(val);
+                    i += 4;
+                }
+                other => {
+                    out.push(b'\\');
+                    out.push(other);
+                    i += 2;
+                }
+            }
+        } else {
+            out.push(inner[i]);
+            i += 1;
+        }
+    }
+    path_from_bytes(out)
 }
 
 /// The `+++`/`---` path (minus the a/ b/ prefix, unquoted).
-pub fn hunk_path(sign: &str, line: &str) -> Option<String> {
+pub fn hunk_path(sign: &str, line: &str) -> Option<PathBuf> {
     let p_full = &line[4..];
     let p = if let Some(rest) = p_full.strip_prefix('"') {
         if let Some(end_quote) = rest.find('"') {
             &p_full[..=end_quote + 1]

@@ -223,9 +289,9 @@
     let _ = sign;
     Some(unquote_git_path(&stripped))
 }
 
-pub fn parse_diff_git_paths(rest: &str) -> (Option<String>, Option<String>) {
+pub fn parse_diff_git_paths(rest: &str) -> (Option<PathBuf>, Option<PathBuf>) {
     let mut rest = rest.trim();
     if rest.is_empty() {
         return (None, None);
     }

@@ -261,9 +327,9 @@
 }
 
 #[inline]
 pub fn is_valid_diff_file(f: &DiffFile) -> bool {
-    !f.path.is_empty()
+    !path_is_empty(&f.path)
         && (!f.hunks.is_empty()
             || f.has_file_headers
             || f.status == FileStatus::Renamed
             || f.status == FileStatus::Untracked
```

</details>

<details open>
<summary><b>crates/diffuse-parse/src/lib.rs</b> <code>(1.2kB +195B: -0 +5)</code></summary>

```diff
@@ -5,8 +5,9 @@
 pub mod diff;
 pub mod error;
 pub mod file;
 pub mod hunk;
+pub mod path;
 pub mod pathspec;
 pub mod row;
 
 pub use diff::{

@@ -18,8 +19,12 @@
 pub use file::{
     DiffFile, FileStatus, hunk_path, is_valid_diff_file, parse_diff_git_paths, unquote_git_path,
 };
 pub use hunk::{Hunk, add_count, del_count, parse_hunk_header};
+pub use path::{
+    os_str_split_at_ascii_byte, path_display, path_from_bytes, path_is_empty, serde_opt_path,
+    serde_opt_path_ref, serde_path, serde_path_ref, serde_vec_path,
+};
 pub use pathspec::{
     pathspec_clean, pathspec_has_dir_suffix, pathspec_is_exclude, pathspec_is_glob,
     pathspec_literal_prefix, pathspec_matches_single, pathspec_strip_exclude, pathspecs_match,
 };
```

</details>

<details open>
<summary><b>crates/diffuse-parse/src/pathspec.rs</b> <code>(28kB +9kB: -94 +365)</code></summary>

```diff
@@ -1,56 +1,79 @@
 //! Pure pathspec parsing and matching shared across all review subjects (git
 //! repositories, filesystem directory pairs, patch files, and diff streams).
 
+use std::{
+    ffi::OsStr,
+    path::{Component, Path, PathBuf},
+};
+
+use crate::path::{os_str_slice_from_ascii_offset, os_str_strip_ascii_prefix};
+
 /// Parsed representation of a raw pathspec, preserving magic modifiers
 /// (`exclude`, `glob`) alongside the inner pattern.
 #[derive(Clone, Copy, Debug, PartialEq, Eq)]
 struct ParsedPathspec<'a> {
     is_exclude: bool,
     force_root_glob: bool,
-    inner: &'a str,
+    inner: &'a OsStr,
+}
+
+#[inline]
+fn bytes_contain_glob(bytes: &[u8]) -> bool {
+    bytes.iter().any(|&b| matches!(b, b'*' | b'?' | b'['))
+}
+
+#[inline]
+fn byte_is_separator(b: u8) -> bool {
+    b.is_ascii() && std::path::is_separator(char::from(b))
 }
 
 /// Parse git-style pathspec prefixes (`:!pat`, `^pat`, `:(exclude)pat`,
 /// `:(glob)pat`, `:(exclude,glob)pat`, `:(glob,exclude)pat`).
-fn parse_pathspec(raw: &str) -> ParsedPathspec<'_> {
-    if let Some(rest) = raw.strip_prefix(":!") {
+fn parse_pathspec(raw: &OsStr) -> ParsedPathspec<'_> {
+    if let Some(rest) = os_str_strip_ascii_prefix(raw, ":!") {
         return ParsedPathspec {
             is_exclude: true,
             force_root_glob: false,
             inner: rest,
         };
     }
-    if let Some(rest) = raw.strip_prefix('^') {
+    if let Some(rest) = os_str_strip_ascii_prefix(raw, "^") {
         return ParsedPathspec {
             is_exclude: true,
             force_root_glob: false,
             inner: rest,
         };
     }
-    if let Some(after_open) = raw.strip_prefix(":(")
-        && let Some((attrs, rest)) = after_open.split_once(')')
-        && !attrs.is_empty()
-    {
-        let mut is_exclude = false;
-        let mut force_root_glob = false;
-        let mut all_known = true;
-        for attr in attrs.split(',') {
-            match attr {
-                "exclude" | "!" => is_exclude = true,
-                "glob" => force_root_glob = true,
-                _ => {
-                    all_known = false;
-                    break;
+    if let Some(after_open) = os_str_strip_ascii_prefix(raw, ":(") {
+        let after_bytes = after_open.as_encoded_bytes();
+        if let Some(close_pos) = after_bytes.iter().position(|&b| b == b')')
+            && close_pos > 0
+            && let Ok(attrs) = std::str::from_utf8(&after_bytes[..close_pos])
+        {
+            let mut is_exclude = false;
+            let mut force_root_glob = false;
+            let mut all_known = true;
+            for attr in attrs.split(',') {
+                match attr {
+                    "exclude" | "!" => is_exclude = true,
+                    "glob" => force_root_glob = true,
+                    _ => {
+                        all_known = false;
+                        break;
+                    }
                 }
             }
-        }
-        if all_known {
-            return ParsedPathspec {
-                is_exclude,
-                force_root_glob,
-                inner: rest,
-            };
+            if all_known {
+                // `after_bytes[..=close_pos]` is pure ASCII (`attrs` matched
+                // known ASCII tokens followed by `')'`).
+                let rest = os_str_slice_from_ascii_offset(after_open, close_pos + 1);
+                return ParsedPathspec {
+                    is_exclude,
+                    force_root_glob,
+                    inner: rest,
+                };
+            }
         }
     }
     ParsedPathspec {
         is_exclude: false,

@@ -61,45 +84,48 @@
 
 /// Return whether a raw pathspec is an exclusion pattern (`:!pat`,
 /// `:(exclude)pat`, `:(exclude,glob)pat`, or `^pat`).
 #[must_use]
-pub fn pathspec_is_exclude(raw: &str) -> bool {
-    parse_pathspec(raw).is_exclude
+pub fn pathspec_is_exclude(raw: impl AsRef<OsStr>) -> bool {
+    parse_pathspec(raw.as_ref()).is_exclude
 }
 
 /// Strip an exclusion prefix if present, returning `Some(inner)` for excluded
 /// pathspecs and `None` for positive pathspecs.
 #[must_use]
-pub fn pathspec_strip_exclude(raw: &str) -> Option<&str> {
-    let parsed = parse_pathspec(raw);
+pub fn pathspec_strip_exclude<S: AsRef<OsStr> + ?Sized>(raw: &S) -> Option<&OsStr> {
+    let parsed = parse_pathspec(raw.as_ref());
     parsed.is_exclude.then_some(parsed.inner)
 }
 
 /// Return whether a raw pathspec contains glob metacharacters (`*`, `?`, `[`).
 #[must_use]
-pub fn pathspec_is_glob(raw: &str) -> bool {
-    parse_pathspec(raw).inner.contains(['*', '?', '['])
+pub fn pathspec_is_glob(raw: impl AsRef<OsStr>) -> bool {
+    bytes_contain_glob(parse_pathspec(raw.as_ref()).inner.as_encoded_bytes())
 }
 
 /// Return whether a raw pathspec explicitly names a directory via a trailing
 /// platform path separator (`std::path::is_separator`).
 #[must_use]
-pub fn pathspec_has_dir_suffix(raw: &str) -> bool {
-    parse_pathspec(raw).inner.ends_with(std::path::is_separator)
+pub fn pathspec_has_dir_suffix(raw: impl AsRef<OsStr>) -> bool {
+    parse_pathspec(raw.as_ref())
+        .inner
+        .as_encoded_bytes()
+        .last()
+        .copied()
+        .is_some_and(byte_is_separator)
 }
 
-/// Normalize a raw pathspec or relative path into `/`-separated form without
-/// leading `./` or trailing separators by iterating
-/// [`std::path::Path::components`].
+/// Normalize a raw pathspec or relative path into a clean [`PathBuf`] without
+/// leading `./` or trailing separators by iterating [`Path::components`].
 #[must_use]
-pub fn pathspec_clean(raw: &str) -> String {
-    use std::path::{Component, Path};
-
+pub fn pathspec_clean(raw: impl AsRef<OsStr>) -> PathBuf {
+    let raw = raw.as_ref();
     if raw.is_empty() {
-        return String::new();
+        return PathBuf::new();
     }
 
-    let mut out = String::with_capacity(raw.len());
+    let mut out = PathBuf::new();
     let mut had_cur_dir = false;
     let mut seen_non_cur = false;
     for comp in Path::new(raw).components() {
         match comp {

@@ -108,104 +134,125 @@
             }
             Component::CurDir => {}
             Component::Prefix(prefix) => {
                 seen_non_cur = true;
-                out.push_str(prefix.as_os_str().to_str().unwrap_or_default());
+                out.push(prefix.as_os_str());
             }
             Component::RootDir => {
                 seen_non_cur = true;
-                out.push('/');
+                out.push(Component::RootDir.as_os_str());
             }
             Component::ParentDir => {
                 seen_non_cur = true;
-                if !out.is_empty() && !out.ends_with('/') {
-                    out.push('/');
-                }
-                out.push_str("..");
+                out.push(Component::ParentDir.as_os_str());
             }
             Component::Normal(part) => {
                 seen_non_cur = true;
-                if !out.is_empty() && !out.ends_with('/') {
-                    out.push('/');
-                }
-                out.push_str(part.to_str().unwrap_or_default());
+                out.push(part);
             }
         }
     }
 
-    if out.is_empty() && had_cur_dir {
-        ".".to_string()
+    if out.as_os_str().is_empty() && had_cur_dir {
+        PathBuf::from(".")
     } else {
         out
     }
 }
 
 /// Extract the longest leading literal (non-glob) directory prefix of a
 /// pathspec, useful as a sound directory-pruning hint before exact matching.
-/// Returns an empty string when the pattern can match at arbitrary top-level
-/// directories (e.g. `**/structure.txt`, `*.rs`, `.`).
+/// Returns an empty [`PathBuf`] when the pattern can match at arbitrary
+/// top-level directories (e.g. `**/structure.txt`, `*.rs`, `.`).
 #[must_use]
-pub fn pathspec_literal_prefix(raw: &str) -> String {
-    let parsed = parse_pathspec(raw);
+pub fn pathspec_literal_prefix(raw: impl AsRef<OsStr>) -> PathBuf {
+    let parsed = parse_pathspec(raw.as_ref());
     let clean = pathspec_clean(parsed.inner);
-    if clean.is_empty() || clean == "." {
-        return String::new();
+    if clean.as_os_str().is_empty() || clean == Path::new(".") {
+        return PathBuf::new();
     }
-    if !pathspec_is_glob(&clean) {
+    if !bytes_contain_glob(clean.as_os_str().as_encoded_bytes()) {
         return clean;
     }
-    let anchored = parsed.force_root_glob || parsed.inner.contains(std::path::is_separator);
+    let anchored = parsed.force_root_glob
+        || parsed
+            .inner
+            .as_encoded_bytes()
+            .iter()
+            .copied()
+            .any(byte_is_separator);
     if !anchored {
-        return String::new();
+        return PathBuf::new();
     }
-    let literal_segs: Vec<&str> = clean
-        .split('/')
-        .take_while(|seg| !seg.contains(['*', '?', '[']))
-        .collect();
-    literal_segs.join("/")
+    let mut out = PathBuf::new();
+    for comp in clean.components() {
+        if bytes_contain_glob(comp.as_os_str().as_encoded_bytes()) {
+            break;
+        }
+        out.push(comp.as_os_str());
+    }
+    out
 }
 
 /// Return whether a normalized relative `path` matches a single positive
 /// pathspec `pattern` (exact file match, directory prefix match, or glob
 /// pattern supporting `*`, `**`, `?`, and `[...]` character classes).
 #[must_use]
-pub fn pathspec_matches_single(path: &str, pattern: &str) -> bool {
-    let parsed = parse_pathspec(pattern);
-    pathspec_matches_parsed(path, parsed.inner, parsed.force_root_glob)
+pub fn pathspec_matches_single(path: impl AsRef<Path>, pattern: impl AsRef<OsStr>) -> bool {
+    let parsed = parse_pathspec(pattern.as_ref());
+    pathspec_matches_parsed(path.as_ref(), parsed.inner, parsed.force_root_glob)
 }
 
-fn pathspec_matches_parsed(path: &str, raw_pattern: &str, force_root_glob: bool) -> bool {
-    let file_clean = pathspec_clean(path);
+fn clean_components(path: &Path) -> Vec<&OsStr> {
+    path.components()
+        .filter_map(|comp| match comp {
+            Component::CurDir => None,
+            Component::Prefix(p) => Some(p.as_os_str()),
+            Component::RootDir => Some(Component::RootDir.as_os_str()),
+            Component::ParentDir => Some(Component::ParentDir.as_os_str()),
+            Component::Normal(part) => Some(part),
+        })
+        .collect()
+}
+
+fn pathspec_matches_parsed(path: &Path, raw_pattern: &OsStr, force_root_glob: bool) -> bool {
     let pat_clean = pathspec_clean(raw_pattern);
-    if pat_clean.is_empty() || pat_clean == "." {
+    if pat_clean.as_os_str().is_empty() || pat_clean == Path::new(".") {
         return true;
     }
-    if !pat_clean.contains(['*', '?', '[']) {
-        return file_clean == pat_clean || file_clean.starts_with(&format!("{pat_clean}/"));
+
+    let file_clean = pathspec_clean(path.as_os_str());
+    let file_segs = clean_components(&file_clean);
+    let pat_clean_segs = clean_components(&pat_clean);
+
+    if !bytes_contain_glob(pat_clean.as_os_str().as_encoded_bytes()) {
+        return file_segs.starts_with(&pat_clean_segs);
     }
 
-    let dir_only = raw_pattern.ends_with('/') || raw_pattern.ends_with('\\');
-    let anchored = force_root_glob || raw_pattern.contains('/') || raw_pattern.contains('\\');
-    let path_segs: Vec<&str> = file_clean.split('/').collect();
-    let mut pat_segs: Vec<&str> = Vec::new();
+    let raw_bytes = raw_pattern.as_encoded_bytes();
+    let dir_only = raw_bytes.last().copied().is_some_and(byte_is_separator);
+    let anchored = force_root_glob || raw_bytes.iter().copied().any(byte_is_separator);
+
+    let mut pat_segs: Vec<&OsStr> = Vec::with_capacity(pat_clean_segs.len() + 1);
     if !anchored {
-        pat_segs.push("**");
+        pat_segs.push(OsStr::new("**"));
     }
-    pat_segs.extend(pat_clean.split('/'));
-    segments_match(&path_segs, &pat_segs, dir_only)
+    pat_segs.extend(pat_clean_segs);
+    segments_match(&file_segs, &pat_segs, dir_only)
 }
 
 /// Iterative two-pointer segment matcher supporting `**` (zero or more path
 /// segments) and per-segment wildcards (`*`, `?`, `[...]`).
-fn segments_match(path_segs: &[&str], pat_segs: &[&str], dir_only: bool) -> bool {
+fn segments_match(path_segs: &[&OsStr], pat_segs: &[&OsStr], dir_only: bool) -> bool {
+    let double_star = OsStr::new("**");
     let mut pi = 0usize;
     let mut si = 0usize;
     let mut star_pi: Option<usize> = None;
     let mut star_si = 0usize;
 
     loop {
-        if pi < pat_segs.len() && pat_segs[pi] == "**" {
-            while pi < pat_segs.len() && pat_segs[pi] == "**" {
+        if pi < pat_segs.len() && pat_segs[pi] == double_star {
+            while pi < pat_segs.len() && pat_segs[pi] == double_star {
                 pi += 1;
             }
             if pi == pat_segs.len() {
                 return !dir_only || si < path_segs.len();

@@ -234,9 +281,17 @@
 
 /// Iterative two-pointer single-segment glob matcher supporting `*`, `?`, and
 /// `[...]` character classes (with ranges `a-z`, negation `[!...]` / `[^...]`,
 /// leading `]`, and literal fallback for unclosed `[`).
-fn segment_matches(text: &str, pat: &str) -> bool {
+fn segment_matches(text: &OsStr, pat: &OsStr) -> bool {
+    if let (Some(t), Some(p)) = (text.to_str(), pat.to_str()) {
+        segment_matches_chars(t, p)
+    } else {
+        segment_matches_bytes(text.as_encoded_bytes(), pat.as_encoded_bytes())
+    }
+}
+
+fn segment_matches_chars(text: &str, pat: &str) -> bool {
     let t: Vec<char> = text.chars().collect();
     let p: Vec<char> = pat.chars().collect();
     let mut ti = 0usize;
     let mut pi = 0usize;

@@ -284,8 +339,56 @@
     }
     pi == p.len()
 }
 
+fn segment_matches_bytes(t: &[u8], p: &[u8]) -> bool {
+    let mut ti = 0usize;
+    let mut pi = 0usize;
+    let mut star_pi: Option<usize> = None;
+    let mut star_ti = 0usize;
+
+    while ti < t.len() {
+        if pi < p.len() && p[pi] == b'*' {
+            while pi < p.len() && p[pi] == b'*' {
+                pi += 1;
+            }
+            star_pi = Some(pi);
+            star_ti = ti;
+        } else if pi < p.len() && p[pi] == b'?' {
+            pi += 1;
+            ti += 1;
+        } else if pi < p.len()
+            && p[pi] == b'['
+            && let Some((matched, next_pi)) = match_byte_class(p, pi, t[ti])
+        {
+            if matched {
+                pi = next_pi;
+                ti += 1;
+            } else if let Some(sp) = star_pi {
+                star_ti += 1;
+                ti = star_ti;
+                pi = sp;
+            } else {
+                return false;
+            }
+        } else if pi < p.len() && p[pi] == t[ti] {
+            pi += 1;
+            ti += 1;
+        } else if let Some(sp) = star_pi {
+            star_ti += 1;
+            ti = star_ti;
+            pi = sp;
+        } else {
+            return false;
+        }
+    }
+
+    while pi < p.len() && p[pi] == b'*' {
+        pi += 1;
+    }
+    pi == p.len()
+}
+
 /// Match a `[...]` character class starting at `open_idx`. Returns `None` if no
 /// closing `]` exists (in which case `[` is matched literally).
 fn match_char_class(pat: &[char], open_idx: usize, ch: char) -> Option<(bool, usize)> {
     let mut i = open_idx + 1;

@@ -316,8 +419,38 @@
     }
     None
 }
 
+fn match_byte_class(pat: &[u8], open_idx: usize, b: u8) -> Option<(bool, usize)> {
+    let mut i = open_idx + 1;
+    if i >= pat.len() {
+        return None;
+    }
+    let negate = pat[i] == b'!' || pat[i] == b'^';
+    if negate {
+        i += 1;
+    }
+    let first_item = i;
+    let mut matched = false;
+    while i < pat.len() {
+        if pat[i] == b']' && i > first_item {
+            return Some((matched ^ negate, i + 1));
+        }
+        if i + 2 < pat.len() && pat[i + 1] == b'-' && pat[i + 2] != b']' {
+            if b >= pat[i] && b <= pat[i + 2] {
+                matched = true;
+            }
+            i += 3;
+        } else {
+            if b == pat[i] {
+                matched = true;
+            }
+            i += 1;
+        }
+    }
+    None
+}
+
 /// Test whether a relative `path` matches a slice of command-line pathspecs,
 /// honoring exclusion patterns (`:(exclude)<pat>`, `:!<pat>`, `^<pat>`,
 /// `:(exclude,glob)<pat>`).
 ///

@@ -327,18 +460,19 @@
 /// - If any positive (include) pathspecs are present, `path` must match at
 ///   least one of them; if only exclusions are present, all non-excluded paths
 ///   match.
 #[must_use]
-pub fn pathspecs_match(path: &str, pathspecs: &[String]) -> bool {
+pub fn pathspecs_match<P: AsRef<Path>, S: AsRef<OsStr>>(path: P, pathspecs: &[S]) -> bool {
     if pathspecs.is_empty() {
         return true;
     }
 
+    let path = path.as_ref();
     let mut has_includes = false;
     let mut matched_include = false;
 
     for ps in pathspecs {
-        let parsed = parse_pathspec(ps);
+        let parsed = parse_pathspec(ps.as_ref());
         if parsed.is_exclude {
             if pathspec_matches_parsed(path, parsed.inner, parsed.force_root_glob) {
                 return false;
             }

@@ -365,11 +499,14 @@
         assert!(pathspec_is_exclude(":(exclude)foo"));
         assert!(pathspec_is_exclude("^foo"));
         assert!(!pathspec_is_exclude("foo"));
 
-        assert_eq!(pathspec_strip_exclude(":!foo"), Some("foo"));
-        assert_eq!(pathspec_strip_exclude(":(exclude)bar/"), Some("bar/"));
-        assert_eq!(pathspec_strip_exclude("^baz"), Some("baz"));
+        assert_eq!(pathspec_strip_exclude(":!foo"), Some(OsStr::new("foo")));
+        assert_eq!(
+            pathspec_strip_exclude(":(exclude)bar/"),
+            Some(OsStr::new("bar/"))
+        );
+        assert_eq!(pathspec_strip_exclude("^baz"), Some(OsStr::new("baz")));
         assert_eq!(pathspec_strip_exclude("src/lib.rs"), None);
 
         assert!(pathspec_is_glob("src/*.rs"));
         assert!(pathspec_is_glob("src/a?.rs"));

@@ -379,18 +516,18 @@
         assert!(pathspec_has_dir_suffix("src/"));
         assert_eq!(pathspec_has_dir_suffix("src\\"), cfg!(windows));
         assert!(!pathspec_has_dir_suffix("src"));
 
-        assert_eq!(pathspec_clean("././src/sub/"), "src/sub");
+        assert_eq!(pathspec_clean("././src/sub/"), PathBuf::from("src/sub"));
         if cfg!(windows) {
-            assert_eq!(pathspec_clean("././src\\sub/"), "src/sub");
+            assert_eq!(pathspec_clean("././src\\sub/"), PathBuf::from("src/sub"));
         } else {
             // On Unix, backslash is a valid literal filename character.
-            assert_eq!(pathspec_clean("././src\\sub/"), "src\\sub");
+            assert_eq!(pathspec_clean("././src\\sub/"), PathBuf::from("src\\sub"));
         }
-        assert_eq!(pathspec_clean("."), ".");
-        assert_eq!(pathspec_clean("./"), ".");
-        assert_eq!(pathspec_clean(""), "");
+        assert_eq!(pathspec_clean("."), PathBuf::from("."));
+        assert_eq!(pathspec_clean("./"), PathBuf::from("."));
+        assert_eq!(pathspec_clean(""), PathBuf::from(""));
     }
 
     #[test]
     fn test_pathspec_matches_single_and_set() {

@@ -399,16 +536,16 @@
         assert!(pathspec_matches_single("src/lib.rs", "./src/"));
         assert!(pathspec_matches_single("src/lib.rs", "src/lib.rs"));
         assert!(!pathspec_matches_single("src_extra/lib.rs", "src"));
 
-        assert!(pathspecs_match("any/file.rs", &[]));
+        assert!(pathspecs_match("any/file.rs", &[] as &[&str]));
 
-        let inc_exc = vec!["crates/".to_string(), ":!crates/ignored".to_string()];
+        let inc_exc = vec!["crates/", ":!crates/ignored"];
         assert!(pathspecs_match("crates/core/src/lib.rs", &inc_exc));
         assert!(!pathspecs_match("crates/ignored/src/lib.rs", &inc_exc));
         assert!(!pathspecs_match("docs/README.md", &inc_exc));
 
-        let exc_only = vec![":(exclude)tests/golden".to_string(), "^dist/".to_string()];
+        let exc_only = vec![":(exclude)tests/golden", "^dist/"];
         assert!(pathspecs_match("src/main.rs", &exc_only));
         assert!(!pathspecs_match("tests/golden/a.diff", &exc_only));
         assert!(!pathspecs_match("dist/out.js", &exc_only));
     }

@@ -515,12 +652,12 @@
         assert!(pathspec_matches_single("src/[foo.rs", "src/[foo.rs"));
 
         // Exclusions with globs and `:(exclude,glob)` / `:(glob,exclude)`
         let glob_exc = vec![
-            "**/*.txt".to_string(),
-            ":!**/ignored/**".to_string(),
-            ":(exclude,glob)**/skip.txt".to_string(),
-            ":(glob,exclude)root_only*.txt".to_string(),
+            "**/*.txt",
+            ":!**/ignored/**",
+            ":(exclude,glob)**/skip.txt",
+            ":(glob,exclude)root_only*.txt",
         ];
         assert!(pathspecs_match("a/expect/structure.txt", &glob_exc));
         assert!(!pathspecs_match("a/ignored/structure.txt", &glob_exc));
         assert!(!pathspecs_match("a/skip.txt", &glob_exc));

@@ -536,17 +673,151 @@
         let long_seg = format!("{}b", "a".repeat(60));
         assert!(!pathspec_matches_single(&long_seg, "a*a*a*a*a*a*a*c"));
 
         // Literal prefix extraction for directory pruning
-        assert_eq!(pathspec_literal_prefix("**/structure.txt"), "");
-        assert_eq!(pathspec_literal_prefix("*.rs"), "");
-        assert_eq!(pathspec_literal_prefix("./*.rs"), "");
-        assert_eq!(pathspec_literal_prefix("crates/*/src/*.rs"), "crates");
+        assert_eq!(pathspec_literal_prefix("**/structure.txt"), PathBuf::new());
+        assert_eq!(pathspec_literal_prefix("*.rs"), PathBuf::new());
+        assert_eq!(pathspec_literal_prefix("./*.rs"), PathBuf::new());
+        assert_eq!(
+            pathspec_literal_prefix("crates/*/src/*.rs"),
+            PathBuf::from("crates")
+        );
         assert_eq!(
             pathspec_literal_prefix("tests/golden/**/structure.txt"),
-            "tests/golden"
+            PathBuf::from("tests/golden")
         );
-        assert_eq!(pathspec_literal_prefix("src/lib.rs"), "src/lib.rs");
-        assert_eq!(pathspec_literal_prefix("."), "");
-        assert_eq!(pathspec_literal_prefix(":(unknown)foo"), ":(unknown)foo");
+        assert_eq!(
+            pathspec_literal_prefix("src/lib.rs"),
+            PathBuf::from("src/lib.rs")
+        );
+        assert_eq!(pathspec_literal_prefix("."), PathBuf::new());
+        assert_eq!(
+            pathspec_literal_prefix(":(unknown)foo"),
+            PathBuf::from(":(unknown)foo")
+        );
+    }
+
+    #[cfg(unix)]
+    #[test]
+    fn test_non_utf8_pathspec_matching_and_clean() {
+        use std::os::unix::ffi::OsStrExt;
+
+        let dir_and_file = Path::new(OsStr::from_bytes(b"dir\xff/sub/file\xfe.rs"));
+        let exact = OsStr::from_bytes(b"dir\xff/sub/file\xfe.rs");
+        let dir_prefix = OsStr::from_bytes(b"./dir\xff/");
+        let glob_pat = OsStr::from_bytes(b"dir\xff/*/file?.rs");
+        let excl_pat = OsStr::from_bytes(b":!dir\xff/sub/*");
+
+        assert_eq!(
+            pathspec_clean(dir_prefix),
+            PathBuf::from(OsStr::from_bytes(b"dir\xff"))
+        );
+        assert_eq!(
+            pathspec_literal_prefix(glob_pat),
+            PathBuf::from(OsStr::from_bytes(b"dir\xff"))
+        );
+        assert!(pathspec_matches_single(dir_and_file, exact));
+        assert!(pathspec_matches_single(dir_and_file, dir_prefix));
+        assert!(pathspec_matches_single(dir_and_file, glob_pat));
+        assert!(!pathspecs_match(dir_and_file, &[excl_pat]));
+        assert_eq!(
+            pathspec_strip_exclude(excl_pat),
+            Some(OsStr::from_bytes(b"dir\xff/sub/*"))
+        );
+    }
+
+    #[test]
+    fn test_macos_nfd_unicode_and_special_chars_pathspecs() {
+        // macOS APFS/HFS+ NFD decomposed Unicode (`e` + U+0301), spaces, and
+        // literal colons/quotes in filenames.
+        let nfd_file = Path::new("my dir/caf\u{0065}\u{0301}.rs");
+        assert!(pathspec_matches_single(nfd_file, "my dir/"));
+        assert!(pathspec_matches_single(
+            nfd_file,
+            "my dir/caf\u{0065}\u{0301}.rs"
+        ));
+        assert!(pathspec_matches_single(nfd_file, "my dir/*.rs"));
+        assert_eq!(
+            pathspec_literal_prefix("my dir/caf\u{0065}\u{0301}/*.rs"),
+            PathBuf::from("my dir/caf\u{0065}\u{0301}")
+        );
+        assert_eq!(
+            pathspec_clean("./my dir/caf\u{0065}\u{0301}/"),
+            PathBuf::from("my dir/caf\u{0065}\u{0301}")
+        );
+
+        // Literal colons (valid in macOS/POSIX filenames, shown as `/` in
+        // Finder) must not be confused with pathspec magic unless prefixed
+        // with `:` magic syntax.
+        let colon_file = Path::new("dir/foo:bar.rs");
+        assert!(pathspec_matches_single(colon_file, "dir/foo:bar.rs"));
+        assert!(pathspec_matches_single(colon_file, "dir/*:*.rs"));
+        assert!(!pathspec_is_exclude("dir/foo:bar.rs"));
+    }
+
+    #[cfg(unix)]
+    #[test]
+    fn test_unix_literal_backslash_filename_is_not_a_separator() {
+        // On macOS and Linux, `\` is a valid literal filename character, never
+        // a directory separator.
+        let path = Path::new(r"dir\literal.rs");
+        assert!(!pathspec_has_dir_suffix(r"dir\"));
+        assert_eq!(
+            pathspec_clean(r"dir\literal.rs"),
+            PathBuf::from(r"dir\literal.rs")
+        );
+        assert!(pathspec_matches_single(path, r"dir\literal.rs"));
+        assert!(!pathspec_matches_single(
+            Path::new("dir/literal.rs"),
+            r"dir\literal.rs"
+        ));
+        assert!(!pathspec_matches_single(path, "dir/"));
+    }
+
+    #[cfg(windows)]
+    #[test]
+    fn test_windows_backslash_and_lone_surrogate_pathspecs() {
+        use std::{ffi::OsString, os::windows::ffi::OsStringExt};
+
+        // Windows backslash pathspecs match git's forward-slash paths.
+        let git_path = Path::new("crates/diffuse-core/src/lib.rs");
+        assert!(pathspec_has_dir_suffix(r"crates\diffuse-core\"));
+        assert!(pathspec_matches_single(git_path, r"crates\diffuse-core\"));
+        assert!(pathspec_matches_single(
+            git_path,
+            r".\crates\diffuse-core\src\lib.rs"
+        ));
+        assert!(pathspec_matches_single(git_path, r"crates\**\*.rs"));
+        assert!(!pathspecs_match(
+            git_path,
+            &[r"crates\", r":(exclude)crates\diffuse-core\"]
+        ));
+        assert_eq!(
+            pathspec_literal_prefix(r"crates\*\src\*.rs"),
+            PathBuf::from("crates")
+        );
+
+        // Lone UTF-16 surrogates (WTF-8) survive pathspec parsing and matching
+        // without lossy UTF-8 conversion.
+        let mut dir_units: Vec<u16> = "dir_".encode_utf16().collect();
+        dir_units.push(0xD800);
+        let dir_os = OsString::from_wide(&dir_units);
+
+        let mut path_os = dir_os.clone();
+        path_os.push(r"\sub\file.rs");
+        let path = PathBuf::from(&path_os);
+
+        let mut clean_in = OsString::from(r".\");
+        clean_in.push(&dir_os);
+        clean_in.push(r"\");
+        assert_eq!(pathspec_clean(&clean_in), PathBuf::from(&dir_os));
+
+        let mut excl = OsString::from(":!");
+        excl.push(&dir_os);
+        excl.push(r"\sub\*");
+        assert!(pathspec_matches_single(&path, &clean_in));
+        assert!(!pathspecs_match(&path, &[&excl]));
+        let mut expected = dir_os.clone();
+        expected.push(r"\sub\*");
+        assert_eq!(pathspec_strip_exclude(&excl), Some(expected.as_os_str()));
     }
 }
```

</details>

<details open>
<summary><b>crates/diffuse-parse/src/tests.rs</b> <code>(27kB +3.2kB: -22 +103)</code></summary>

```diff
@@ -1,6 +1,8 @@
 //! Unit tests for diff parsing and line number reconstruction.
 
+use std::path::{Path, PathBuf};
+
 use super::*;
 const DIFF: &str = "diff --git a/src/a.rs b/src/a.rs
 index 111..222 100644
 --- a/src/a.rs

@@ -41,9 +43,9 @@
 fn parse_diff_multi_file_new_deleted_rename() {
     let files = parse_diff(DIFF).unwrap();
     assert_eq!(files.len(), 4, "expected 4 files");
     let a = &files[0];
-    assert_eq!(a.path, "src/a.rs");
+    assert_eq!(a.path, Path::new("src/a.rs"));
     assert_eq!(a.status, FileStatus::Modified, "file 0 modified");
     assert_eq!(a.hunks.len(), 1, "file 0 one hunk");
     assert_eq!(
         a.hunks[0]

@@ -79,12 +81,12 @@
     assert_eq!(files[2].status, FileStatus::Deleted, "old.txt deleted");
     assert_eq!(files[3].status, FileStatus::Renamed);
     assert_eq!(
         files[3].old_path.as_deref(),
-        Some("old_renamed.rs"),
+        Some(Path::new("old_renamed.rs")),
         "rename from"
     );
-    assert_eq!(files[3].path, "new_renamed.rs", "rename to");
+    assert_eq!(files[3].path, Path::new("new_renamed.rs"), "rename to");
 }
 
 #[test]
 fn parse_diff_pure_rename_zero_hunks() {

@@ -95,10 +97,10 @@
 ";
     let files = parse_diff(diff).unwrap();
     assert_eq!(files.len(), 1);
     assert_eq!(files[0].status, FileStatus::Renamed);
-    assert_eq!(files[0].old_path.as_deref(), Some("src/old.rs"));
-    assert_eq!(files[0].path, "src/new.rs");
+    assert_eq!(files[0].old_path.as_deref(), Some(Path::new("src/old.rs")));
+    assert_eq!(files[0].path, Path::new("src/new.rs"));
     assert!(files[0].hunks.is_empty());
 }
 
 #[test]

@@ -113,9 +115,9 @@
 +++ b/f.rs
 ";
     let files = parse_diff(diff).unwrap();
     assert_eq!(files.len(), 1);
-    assert_eq!(files[0].path, "f.rs");
+    assert_eq!(files[0].path, Path::new("f.rs"));
     assert!(files[0].hunks.is_empty());
 }
 
 #[test]

@@ -134,9 +136,9 @@
         assert_eq!(
             rev.reverse(),
             *f,
             "DiffFile reverse is an involution for {}",
-            f.path
+            f.path.display()
         );
         for h in &f.hunks {
             let h_rev = h.clone().reverse();
             assert_eq!(h_rev.reverse(), *h, "Hunk reverse is an involution");

@@ -272,10 +274,10 @@
 +New Line
 ";
     let files = parse_diff(diff).unwrap();
     assert_eq!(files.len(), 1);
-    assert_eq!(files[0].path, "plan/Ratatui Migration.md");
-    assert!(!files[0].path.ends_with('\t'));
+    assert_eq!(files[0].path, Path::new("plan/Ratatui Migration.md"));
+    assert!(!files[0].path.to_string_lossy().ends_with('\t'));
 }
 
 #[test]
 fn test_parse_diff_quoted_paths_with_trailing_spaces_and_tabs() {

@@ -293,10 +295,10 @@
 +new
 ";
     let files = parse_diff(diff).unwrap();
     assert_eq!(files.len(), 2);
-    assert_eq!(files[0].path, "file with space ");
-    assert_eq!(files[1].path, "file\twith\ttab");
+    assert_eq!(files[0].path, Path::new("file with space "));
+    assert_eq!(files[1].path, Path::new("file\twith\ttab"));
 }
 
 #[test]
 fn test_parse_diff_mode_change_only() {

@@ -305,9 +307,9 @@
 new mode 100755
 ";
     let files = parse_diff(diff).unwrap();
     assert_eq!(files.len(), 1);
-    assert_eq!(files[0].path, "script.sh");
+    assert_eq!(files[0].path, Path::new("script.sh"));
     assert_eq!(files[0].old_mode.as_deref(), Some("100644"));
     assert_eq!(files[0].new_mode.as_deref(), Some("100755"));
     assert_eq!(files[0].status, FileStatus::ModeChanged);
     assert!(files[0].hunks.is_empty());

@@ -323,10 +325,10 @@
 rename to new.sh
 ";
     let files = parse_diff(diff).unwrap();
     assert_eq!(files.len(), 1);
-    assert_eq!(files[0].path, "new.sh");
-    assert_eq!(files[0].old_path.as_deref(), Some("old.sh"));
+    assert_eq!(files[0].path, Path::new("new.sh"));
+    assert_eq!(files[0].old_path.as_deref(), Some(Path::new("old.sh")));
     assert_eq!(files[0].old_mode.as_deref(), Some("100644"));
     assert_eq!(files[0].new_mode.as_deref(), Some("100755"));
     assert_eq!(files[0].status, FileStatus::Renamed);
     assert!(files[0].hunks.is_empty());

@@ -344,15 +346,15 @@
 Binary files a/old.bin and b/new.bin differ
 ";
     let files = parse_diff(diff).unwrap();
     assert_eq!(files.len(), 2);
-    assert_eq!(files[0].path, "logo.png");
+    assert_eq!(files[0].path, Path::new("logo.png"));
     assert!(files[0].is_binary);
     assert_eq!(files[0].status, FileStatus::Modified);
     assert!(files[0].hunks.is_empty());
 
-    assert_eq!(files[1].path, "new.bin");
-    assert_eq!(files[1].old_path.as_deref(), Some("old.bin"));
+    assert_eq!(files[1].path, Path::new("new.bin"));
+    assert_eq!(files[1].old_path.as_deref(), Some(Path::new("old.bin")));
     assert!(files[1].is_binary);
     assert_eq!(files[1].status, FileStatus::Renamed);
     assert!(files[1].hunks.is_empty());
 }

@@ -361,9 +363,9 @@
 fn test_parse_diff_unmodified_file() {
     let diff = "diff --git a/src/untouched.rs b/src/untouched.rs\nunmodified file mode 100644\n--- a/src/untouched.rs\n+++ b/src/untouched.rs\n";
     let files = parse_diff(diff).unwrap();
     assert_eq!(files.len(), 1);
-    assert_eq!(files[0].path, "src/untouched.rs");
+    assert_eq!(files[0].path, Path::new("src/untouched.rs"));
     assert_eq!(files[0].status, FileStatus::Unmodified);
     assert!(is_valid_diff_file(&files[0]));
     assert_eq!(files[0].status.reverse(), FileStatus::Unmodified);
 }

@@ -437,9 +439,9 @@
 #[test]
 fn test_over_claimed_hunk_header_is_refused() {
     let diff = "diff --git a/f.rs b/f.rs\nindex 111..222 100644\n--- a/f.rs\n+++ b/f.rs\n@@ -1,6 +1,6 @@ fn f()\n ctx\n-del\n+add\n";
     let err = parse_diff(diff).expect_err("over-claimed header must be refused");
-    assert_eq!(err.path, "f.rs");
+    assert_eq!(err.path, Path::new("f.rs"));
     assert_eq!((err.old_start, err.new_start), (1, 1));
     assert_eq!((err.declared_old, err.declared_new), (6, 6));
     assert_eq!((err.actual_old, err.actual_new), (3, 3));
     let msg = err.to_string();

@@ -458,9 +460,9 @@
 #[test]
 fn test_under_claimed_hunk_header_is_refused() {
     let diff = "diff --git a/f.rs b/f.rs\nindex 111..222 100644\n--- a/f.rs\n+++ b/f.rs\n@@ -1,1 +1,1 @@ fn f()\n ctx\n-del\n+add\n";
     let err = parse_diff(diff).expect_err("under-claimed header must be refused");
-    assert_eq!(err.path, "f.rs");
+    assert_eq!(err.path, Path::new("f.rs"));
     assert_eq!((err.declared_old, err.declared_new), (1, 1));
     assert_eq!((err.actual_old, err.actual_new), (2, 2));
 }
 

@@ -495,12 +497,12 @@
     let err = parse_diff_for_each(diff, |f| yielded.push(f.path.clone()))
         .expect_err("corrupt second file must be refused");
     assert_eq!(
         yielded,
-        vec!["good.rs".to_string()],
+        vec![PathBuf::from("good.rs")],
         "valid prefix must yield"
     );
-    assert_eq!(err.path, "bad.rs");
+    assert_eq!(err.path, Path::new("bad.rs"));
     assert_eq!((err.declared_old, err.actual_old), (9, 2));
 }
 
 /// A hunk whose header follows another hunk validates the closed hunk

@@ -718,4 +720,83 @@
     assert_eq!(uncached.to_string(), "   3    3  ~│[-a\\tb][+a\\nb]");
     let sep = Row::Sep("\x0c".to_string());
     assert_eq!(sep.to_string(), "          S │\\f");
 }
+
+#[cfg(unix)]
+#[test]
+fn test_unquote_git_path_octal_non_utf8_and_serde() {
+    use std::{ffi::OsStr, os::unix::ffi::OsStrExt};
+
+    let diff = "diff --git \"a/dir/bad\\377file.rs\" \"b/dir/bad\\377file.rs\"\n\
+--- \"a/dir/bad\\377file.rs\"\n\
++++ \"b/dir/bad\\377file.rs\"\n\
+@@ -1,1 +1,1 @@\n\
+-old\n\
++new\n";
+    let files = parse_diff(diff).unwrap();
+    assert_eq!(files.len(), 1);
+    let expected = Path::new(OsStr::from_bytes(b"dir/bad\xfffile.rs"));
+    assert_eq!(files[0].path, expected);
+
+    // JSON serialization must succeed with U+FFFD fallback rather than
+    // erroring.
+    let json = serde_json::to_string(&files[0]).unwrap();
+    assert!(json.contains("\"path\":\"dir/bad\u{FFFD}file.rs\""));
+}
+
+#[test]
+fn test_macos_nfd_unicode_and_quoted_paths_parse_and_display() {
+    let diff = "diff --git \"a/my dir/caf\\303\\251_nfd_e\\314\\201.rs\" \"b/my dir/caf\\303\\251_nfd_e\\314\\201.rs\"\n\
+--- \"a/my dir/caf\\303\\251_nfd_e\\314\\201.rs\"\n\
++++ \"b/my dir/caf\\303\\251_nfd_e\\314\\201.rs\"\n\
+@@ -1,1 +1,1 @@\n\
+-old\n\
++new\n";
+    let files = parse_diff(diff).unwrap();
+    assert_eq!(files.len(), 1);
+    let expected = Path::new("my dir/caf\u{00e9}_nfd_e\u{0301}.rs");
+    assert_eq!(files[0].path, expected);
+    assert_eq!(
+        path_display(&files[0].path).as_ref(),
+        "my dir/caf\u{00e9}_nfd_e\u{0301}.rs"
+    );
+
+    // Git escaped tabs, quotes, and backslashes unquote losslessly.
+    let unquoted = unquote_git_path(r#""dir/a\\b\t\"c\".rs""#);
+    assert_eq!(unquoted, PathBuf::from("dir/a\\b\t\"c\".rs"));
+}
+
+#[cfg(windows)]
+#[test]
+fn test_windows_path_display_drive_relative_unc_verbatim_and_surrogates() {
+    use std::{ffi::OsString, os::windows::ffi::OsStringExt};
+
+    assert_eq!(path_display(Path::new(r"C:\a\b.rs")), "C:/a/b.rs");
+    // Drive-relative paths must NOT gain a `/` right after `C:`.
+    assert_eq!(path_display(Path::new(r"C:a\b.rs")), "C:a/b.rs");
+    assert_eq!(path_display(Path::new(r".\sub\file.rs")), "./sub/file.rs");
+    assert_eq!(
+        path_display(Path::new(r"\\server\share\a\b.rs")),
+        r"\\server\share/a/b.rs"
+    );
+    assert_eq!(path_display(Path::new(r"\\?\C:\a\b.rs")), r"\\?\C:/a/b.rs");
+
+    // Lone UTF-16 surrogates (WTF-8) split cleanly on ASCII delimiters and
+    // degrade to U+FFFD at the display/JSON boundary.
+    let mut wide: Vec<u16> = r"C:\dir_".encode_utf16().collect();
+    wide.push(0xD800);
+    wide.extend(r"\file.rs:42".encode_utf16());
+    let raw = OsString::from_wide(&wide);
+    let colon_pos = raw
+        .as_encoded_bytes()
+        .iter()
+        .rposition(|&b| b == b':')
+        .unwrap();
+    let (head, tail) = os_str_split_at_ascii_byte(&raw, colon_pos);
+    assert_eq!(tail, std::ffi::OsStr::new("42"));
+    assert_eq!(path_display(Path::new(head)), "C:/dir_\u{FFFD}/file.rs");
+
+    let file = DiffFile::new(PathBuf::from(head));
+    let json = serde_json::to_string(&file).unwrap();
+    assert!(json.contains("\"path\":\"C:/dir_\u{FFFD}/file.rs\""));
+}
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/notes.rs</b> <code>(21kB +14B: -1 +1)</code></summary>

```diff
@@ -483,9 +483,9 @@
     fn test_render_output_note_callout() {
         let theme = DiffuseTheme::dark();
         let out_note = OutputNote {
             id: "test-note".to_string(),
-            file: "foo.rs".to_string(),
+            file: std::path::PathBuf::from("foo.rs"),
             location: diffuse_core::notes::NoteLocation::line(
                 diffuse_core::notes::DiffCoord::new_side(1),
             ),
             text: "test note content".to_string(),
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/actions.rs</b> <code>(9kB +143B: -2 +5)</code></summary>

```diff
@@ -1,6 +1,8 @@
 //! Interactive Git Actions for Diffuse TUI (stage, unstage, discard, reload).
 
+use std::{ffi::OsString, path::PathBuf};
+
 use diffuse_git::mutation;
 
 use crate::core::{
     ENGINE_CONTEXT, GitCompare, PipelineOptions,

@@ -147,9 +149,9 @@
 }
 
 /// Reload a specific subset of files in the git repository diff and re-anchor
 /// state. Returns the number of files checked/reloaded.
-pub fn reload_specific_files(state: &mut AppState, paths: &[String]) -> Result<usize, String> {
+pub fn reload_specific_files(state: &mut AppState, paths: &[PathBuf]) -> Result<usize, String> {
     if paths.is_empty() {
         return Ok(0);
     }
     let Some((repo_root, compare)) = state.spec.git_subject() else {

@@ -157,13 +159,14 @@
     };
     let repo_root = repo_root.to_path_buf();
     let compare = compare.clone();
     let notes_db = state.visible_notes_db();
+    let os_paths: Vec<OsString> = paths.iter().map(|p| p.as_os_str().to_os_string()).collect();
 
     let git_res = load_git_compare_subset_with_notes(
         &repo_root,
         &compare,
-        paths,
+        &os_paths,
         &state.spec.paths,
         ENGINE_CONTEXT,
         Some(&notes_db),
         state.spec.repo_key(),
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/file_browser.rs</b> <code>(34kB +9kB: -20 +284)</code></summary>

```diff
@@ -1,7 +1,12 @@
 //! File browser tree model, single-child directory flattening, and pane layout.
 
-use std::{cmp::Ordering, collections::BTreeMap};
+use std::{
+    cmp::Ordering,
+    collections::BTreeMap,
+    ffi::OsString,
+    path::{Component, Path},
+};
 
 use crate::{
     core::{parse::FileStatus, wire::OutputFile},
     render::width::display_width,

@@ -74,21 +79,28 @@
 }
 
 #[derive(Default)]
 struct DirNode {
-    dirs: BTreeMap<String, DirNode>,
-    files: Vec<(String, usize)>,
+    dirs: BTreeMap<OsString, DirNode>,
+    files: Vec<(OsString, usize)>,
+}
+
+fn path_tree_components(path: &Path) -> impl Iterator<Item = &std::ffi::OsStr> {
+    path.components().filter_map(|c| match c {
+        Component::RootDir | Component::CurDir => None,
+        other => Some(other.as_os_str()),
+    })
 }
 
 /// Compare two file paths in files-first tree order so that sorting files by
 /// this comparator matches the exact top-to-bottom DFS order of
 /// [`build_file_tree`]: at each directory level, direct leaf files sort
 /// alphabetically before subdirectories, and subdirectories sort alphabetically
 /// by component name.
 #[must_use]
-pub fn cmp_tree_path(a: &str, b: &str) -> Ordering {
-    let mut a_it = a.split('/').filter(|s| !s.is_empty()).peekable();
-    let mut b_it = b.split('/').filter(|s| !s.is_empty()).peekable();
+pub fn cmp_tree_path(a: &Path, b: &Path) -> Ordering {
+    let mut a_it = path_tree_components(a).peekable();
+    let mut b_it = path_tree_components(b).peekable();
 
     loop {
         match (a_it.next(), b_it.next()) {
             (Some(ac), Some(bc)) => {

@@ -102,9 +114,9 @@
                         ord => return ord,
                     },
                 }
             }
-            (None, None) => return a.cmp(b),
+            (None, None) => return a.as_os_str().cmp(b.as_os_str()),
             (None, Some(_)) => return Ordering::Less,
             (Some(_), None) => return Ordering::Greater,
         }
     }

@@ -117,16 +129,18 @@
 #[must_use]
 pub fn build_file_tree(files: &[OutputFile]) -> Vec<FileTreeRow> {
     let mut root = DirNode::default();
     for (file_idx, file) in files.iter().enumerate() {
-        let mut parts: Vec<&str> = file.path.split('/').filter(|s| !s.is_empty()).collect();
+        let mut parts: Vec<OsString> = path_tree_components(&file.path)
+            .map(OsString::from)
+            .collect();
         let filename = match parts.pop() {
-            Some(name) => name.to_string(),
-            None => file.path.clone(),
+            Some(name) => name,
+            None => file.path.as_os_str().to_os_string(),
         };
         let mut node = &mut root;
         for dir in parts {
-            node = node.dirs.entry(dir.to_string()).or_default();
+            node = node.dirs.entry(dir).or_default();
         }
         node.files.push((filename, file_idx));
     }
 

@@ -140,19 +154,22 @@
         .sort_by(|a, b| a.0.cmp(&b.0).then_with(|| a.1.cmp(&b.1)));
     for (name, file_idx) in std::mem::take(&mut node.files) {
         out.push(FileTreeRow {
             depth,
-            kind: FileTreeRowKind::File { file_idx, name },
+            kind: FileTreeRowKind::File {
+                file_idx,
+                name: name.to_string_lossy().into_owned(),
+            },
         });
     }
 
     let dirs = std::mem::take(&mut node.dirs);
     for (dir_name, mut child) in dirs {
-        let mut label = dir_name;
+        let mut label = dir_name.to_string_lossy().into_owned();
         while child.files.is_empty() && child.dirs.len() == 1 {
             let (next_name, next_node) = child.dirs.pop_first().expect("checked len == 1");
             label.push('/');
-            label.push_str(&next_name);
+            label.push_str(&next_name.to_string_lossy());
             child = next_node;
         }
         out.push(FileTreeRow {
             depth,

@@ -329,9 +346,9 @@
     use crate::core::counts::FileCounts;
 
     fn dummy_file(path: &str) -> OutputFile {
         OutputFile {
-            path: path.to_string(),
+            path: std::path::PathBuf::from(path),
             status: FileStatus::Modified,
             ..OutputFile::default()
         }
     }

@@ -625,16 +642,19 @@
 
         // Strict weak ordering invariants: reflexivity, antisymmetry,
         // transitivity.
         for &x in &paths {
-            assert_eq!(cmp_tree_path(x, x), Ordering::Equal);
+            let px = Path::new(x);
+            assert_eq!(cmp_tree_path(px, px), Ordering::Equal);
             for &y in &paths {
-                assert_eq!(cmp_tree_path(x, y), cmp_tree_path(y, x).reverse());
+                let py = Path::new(y);
+                assert_eq!(cmp_tree_path(px, py), cmp_tree_path(py, px).reverse());
                 for &z in &paths {
-                    if cmp_tree_path(x, y) == Ordering::Less
-                        && cmp_tree_path(y, z) == Ordering::Less
+                    let pz = Path::new(z);
+                    if cmp_tree_path(px, py) == Ordering::Less
+                        && cmp_tree_path(py, pz) == Ordering::Less
                     {
-                        assert_eq!(cmp_tree_path(x, z), Ordering::Less);
+                        assert_eq!(cmp_tree_path(px, pz), Ordering::Less);
                     }
                 }
             }
         }

@@ -695,5 +715,249 @@
         assert_eq!(resolve_tree_file_row(&rows, 3), Some(3));
         assert_eq!(resolve_tree_file_row(&rows, 4), Some(4));
         assert_eq!(resolve_tree_file_row(&rows, 5), None);
     }
+
+    #[cfg(unix)]
+    #[test]
+    fn test_non_utf8_paths_in_file_tree_finder_and_tui_render() {
+        use std::{ffi::OsStr, os::unix::ffi::OsStrExt, path::PathBuf};
+
+        let p1 = PathBuf::from(OsStr::from_bytes(b"dir_\xff/a_\xfe.rs"));
+        let p2 = PathBuf::from(OsStr::from_bytes(b"dir_\xff/b_\xfd.rs"));
+        assert_eq!(cmp_tree_path(&p1, &p2), Ordering::Less);
+
+        let f1 = OutputFile {
+            path: p1.clone(),
+            status: FileStatus::Modified,
+            ..OutputFile::default()
+        };
+        let f2 = OutputFile {
+            path: p2.clone(),
+            status: FileStatus::Added,
+            ..OutputFile::default()
+        };
+        let tree = build_file_tree(&[f1.clone(), f2.clone()]);
+        assert_eq!(
+            tree,
+            vec![
+                FileTreeRow {
+                    depth: 0,
+                    kind: FileTreeRowKind::Dir {
+                        name: "dir_\u{FFFD}".to_string(),
+                    },
+                },
+                FileTreeRow {
+                    depth: 1,
+                    kind: FileTreeRowKind::File {
+                        file_idx: 0,
+                        name: "a_\u{FFFD}.rs".to_string(),
+                    },
+                },
+                FileTreeRow {
+                    depth: 1,
+                    kind: FileTreeRowKind::File {
+                        file_idx: 1,
+                        name: "b_\u{FFFD}.rs".to_string(),
+                    },
+                },
+            ]
+        );
+
+        let scored = crate::finder::score_match(&p1, "a_");
+        assert!(scored.is_some());
+
+        let out = crate::core::wire::PipelineOutput {
+            files: vec![f1, f2],
+            branch: "main".to_string(),
+            untracked_skipped: Vec::new(),
+        };
+        let mut state = crate::AppState::new(
+            out,
+            "repo".to_string(),
+            crate::app::temp_notes_path(),
+            crate::render::DiffuseTheme::dark(),
+        );
+        let buf = state.render_to_buffer(120, 20);
+        let screen: String = (0..buf.area.height)
+            .map(|y| {
+                (0..buf.area.width)
+                    .map(|x| buf[(x, y)].symbol())
+                    .collect::<String>()
+            })
+            .collect::<Vec<_>>()
+            .join("\n");
+        assert!(screen.contains("dir_\u{FFFD}/"));
+        assert!(screen.contains("a_\u{FFFD}.rs"));
+    }
+
+    #[test]
+    fn test_macos_nfd_spaces_colons_and_unix_backslash_in_file_tree_and_render() {
+        use std::path::PathBuf;
+
+        let p1 = PathBuf::from("my dir/caf\u{0065}\u{0301}/a:1.rs");
+        let p2 = PathBuf::from("my dir/caf\u{0065}\u{0301}/b.rs");
+        assert_eq!(cmp_tree_path(&p1, &p2), Ordering::Less);
+
+        let f1 = OutputFile {
+            path: p1.clone(),
+            status: FileStatus::Modified,
+            ..OutputFile::default()
+        };
+        let f2 = OutputFile {
+            path: p2,
+            status: FileStatus::Added,
+            ..OutputFile::default()
+        };
+        let tree = build_file_tree(&[f1.clone(), f2.clone()]);
+        assert_eq!(
+            tree,
+            vec![
+                FileTreeRow {
+                    depth: 0,
+                    kind: FileTreeRowKind::Dir {
+                        name: "my dir/caf\u{0065}\u{0301}".to_string(),
+                    },
+                },
+                FileTreeRow {
+                    depth: 1,
+                    kind: FileTreeRowKind::File {
+                        file_idx: 0,
+                        name: "a:1.rs".to_string(),
+                    },
+                },
+                FileTreeRow {
+                    depth: 1,
+                    kind: FileTreeRowKind::File {
+                        file_idx: 1,
+                        name: "b.rs".to_string(),
+                    },
+                },
+            ]
+        );
+        assert!(crate::finder::score_match(&p1, "a:1").is_some());
+
+        // Rendering NFD combining marks and colons into the TUI buffer must
+        // not panic or mis-render the file browser pane.
+        let out = crate::core::wire::PipelineOutput {
+            files: vec![f1, f2],
+            branch: "main".to_string(),
+            untracked_skipped: Vec::new(),
+        };
+        let mut state = crate::AppState::new(
+            out,
+            "repo".to_string(),
+            crate::app::temp_notes_path(),
+            crate::render::DiffuseTheme::dark(),
+        );
+        let buf = state.render_to_buffer(120, 20);
+        let screen: String = (0..buf.area.height)
+            .map(|y| {
+                (0..buf.area.width)
+                    .map(|x| buf[(x, y)].symbol())
+                    .collect::<String>()
+            })
+            .collect::<Vec<_>>()
+            .join("\n");
+        assert!(screen.contains("a:1.rs"));
+        assert!(screen.contains("b.rs"));
+
+        // On Unix/macOS, a literal backslash in a filename stays a single leaf
+        // file at depth 0 rather than splitting into a directory + child.
+        #[cfg(unix)]
+        {
+            let bs = OutputFile {
+                path: PathBuf::from(r"dir\leaf.rs"),
+                status: FileStatus::Modified,
+                ..OutputFile::default()
+            };
+            assert_eq!(
+                build_file_tree(&[bs]),
+                vec![FileTreeRow {
+                    depth: 0,
+                    kind: FileTreeRowKind::File {
+                        file_idx: 0,
+                        name: r"dir\leaf.rs".to_string(),
+                    },
+                }]
+            );
+        }
+    }
+
+    #[cfg(windows)]
+    #[test]
+    fn test_windows_backslash_and_lone_surrogate_paths_in_file_tree_and_render() {
+        use std::{ffi::OsString, os::windows::ffi::OsStringExt, path::PathBuf};
+
+        let mut dir_wide: Vec<u16> = r"dir_".encode_utf16().collect();
+        dir_wide.push(0xD800);
+        let mut p1_wide = dir_wide.clone();
+        p1_wide.extend(r"\a.rs".encode_utf16());
+        let mut p2_wide = dir_wide;
+        p2_wide.extend(r"\b.rs".encode_utf16());
+
+        let p1 = PathBuf::from(OsString::from_wide(&p1_wide));
+        let p2 = PathBuf::from(OsString::from_wide(&p2_wide));
+        assert_eq!(cmp_tree_path(&p1, &p2), Ordering::Less);
+
+        let f1 = OutputFile {
+            path: p1.clone(),
+            status: FileStatus::Modified,
+            ..OutputFile::default()
+        };
+        let f2 = OutputFile {
+            path: p2,
+            status: FileStatus::Added,
+            ..OutputFile::default()
+        };
+        let tree = build_file_tree(&[f1.clone(), f2.clone()]);
+        assert_eq!(
+            tree,
+            vec![
+                FileTreeRow {
+                    depth: 0,
+                    kind: FileTreeRowKind::Dir {
+                        name: "dir_\u{FFFD}".to_string(),
+                    },
+                },
+                FileTreeRow {
+                    depth: 1,
+                    kind: FileTreeRowKind::File {
+                        file_idx: 0,
+                        name: "a.rs".to_string(),
+                    },
+                },
+                FileTreeRow {
+                    depth: 1,
+                    kind: FileTreeRowKind::File {
+                        file_idx: 1,
+                        name: "b.rs".to_string(),
+                    },
+                },
+            ]
+        );
+        assert!(crate::finder::score_match(&p1, "a.rs").is_some());
+
+        let out = crate::core::wire::PipelineOutput {
+            files: vec![f1, f2],
+            branch: "main".to_string(),
+            untracked_skipped: Vec::new(),
+        };
+        let mut state = crate::AppState::new(
+            out,
+            "repo".to_string(),
+            crate::app::temp_notes_path(),
+            crate::render::DiffuseTheme::dark(),
+        );
+        let buf = state.render_to_buffer(120, 20);
+        let screen: String = (0..buf.area.height)
+            .map(|y| {
+                (0..buf.area.width)
+                    .map(|x| buf[(x, y)].symbol())
+                    .collect::<String>()
+            })
+            .collect::<Vec<_>>()
+            .join("\n");
+        assert!(screen.contains("dir_\u{FFFD}/"));
+        assert!(screen.contains("a.rs"));
+    }
 }
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/finder.rs</b> <code>(4.5kB +176B: -6 +12)</code></summary>

```diff
@@ -1,10 +1,12 @@
-use crate::core::wire::OutputFile;
+use std::path::{Path, PathBuf};
+
+use crate::core::{parse::path_display, wire::OutputFile};
 
 #[derive(Clone, Debug, PartialEq, Eq)]
 pub struct FileMatch {
     pub file_idx: usize,
-    pub path: String,
+    pub path: PathBuf,
     pub score: i64,
     pub match_indices: Vec<usize>,
 }
 

@@ -87,20 +89,24 @@
 }
 
 /// Score a candidate path against query fragments.
 /// Higher score means a better match.
-pub fn score_match(path: &str, query: &str) -> Option<(i64, Vec<usize>)> {
-    let lower_path = path.to_lowercase();
+pub fn score_match(path: &Path, query: &str) -> Option<(i64, Vec<usize>)> {
+    let display = path_display(path);
+    let lower_path = display.to_lowercase();
     let fragments: Vec<&str> = query.split_whitespace().collect();
     if fragments.is_empty() {
         return Some((0, Vec::new()));
     }
 
     let mut total_score = 0;
     let mut all_indices = Vec::new();
 
-    let basename = path.rsplit('/').next().unwrap_or(path).to_lowercase();
-    let basename_offset = path.len().saturating_sub(basename.len());
+    let basename = path
+        .file_name()
+        .map(|n| n.to_string_lossy().to_lowercase())
+        .unwrap_or_else(|| lower_path.clone());
+    let basename_offset = lower_path.len().saturating_sub(basename.len());
 
     for frag in fragments {
         if let Some(pos) = basename.find(frag) {
             total_score += 100;
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/lib.rs</b> <code>(29kB +248B: -8 +14)</code></summary>

```diff
@@ -33,8 +33,9 @@
 
 use std::{
     collections::HashSet,
     io,
+    path::PathBuf,
     sync::mpsc::{self, Receiver, TryRecvError},
     time::{Duration, Instant},
 };
 

@@ -55,10 +56,10 @@
 
 /// Collect the paths that must be re-streamed after a notes change: every file
 /// that currently carries notes (visible or not), plus `previously` noted paths
 /// so note removal can drop a synthetic file from the view.
-fn affected_notes_files(state: &AppState, previously: &[String]) -> Vec<String> {
-    let mut affected: HashSet<String> = diffuse_core::notes::note_files_for_repo(
+fn affected_notes_files(state: &AppState, previously: &[PathBuf]) -> Vec<PathBuf> {
+    let mut affected: HashSet<PathBuf> = diffuse_core::notes::note_files_for_repo(
         &state.notes,
         state.spec.repo_key(),
         state.spec.rev_key(),
     )

@@ -84,9 +85,9 @@
 
 /// Re-stream exactly the files affected by a notes change and reflect the
 /// outcome in the status bar. Assumes the notes database in `state` already
 /// contains the post-change state. Returns whether the view changed.
-fn apply_targeted_notes_reload(state: &mut AppState, previously: &[String]) -> bool {
+fn apply_targeted_notes_reload(state: &mut AppState, previously: &[PathBuf]) -> bool {
     if state.spec.git_subject().is_none() {
         return false;
     }
     let paths = affected_notes_files(state, previously);

@@ -119,9 +120,9 @@
     streaming_rx: &mut Option<Receiver<OutputFile>>,
     stream_meta: &mut Option<StreamMeta>,
     streaming_active: &mut bool,
     reload_snapshot: &mut Option<CursorSnapshot>,
-    reload_seen_paths: &mut Option<HashSet<String>>,
+    reload_seen_paths: &mut Option<HashSet<PathBuf>>,
     announce: bool,
 ) {
     let Some((repo_root, compare)) = state.spec.git_subject() else {
         return;

@@ -353,9 +354,9 @@
 
     let mut streaming_rx = streaming_rx;
     let mut stream_meta = stream_meta;
     let mut reload_snapshot: Option<CursorSnapshot> = None;
-    let mut reload_seen_paths: Option<HashSet<String>> = None;
+    let mut reload_seen_paths: Option<HashSet<PathBuf>> = None;
     if streaming_rx.is_some() {
         state.is_streaming = true;
     }
     let mut streaming_active = streaming_rx.is_some();

@@ -482,9 +483,9 @@
                             diff_action = Some(diff);
                         }
                     }
 
-                    let old_note_files: Vec<String> = if reload_notes {
+                    let old_note_files: Vec<PathBuf> = if reload_notes {
                         diffuse_core::notes::note_files_for_repo(
                             &state.notes,
                             state.spec.repo_key(),
                             state.spec.rev_key(),

@@ -507,9 +508,9 @@
 
                     if let Some(diff) = diff_action {
                         match diff {
                             crate::watcher::FsDiffEvent::Paths(paths) => {
-                                let paths: Vec<String> = if state.spec.paths.is_empty() {
+                                let paths: Vec<PathBuf> = if state.spec.paths.is_empty() {
                                     paths
                                 } else {
                                     paths
                                         .into_iter()

@@ -596,9 +597,14 @@
                         if let Err(err) = outcome.parse_result {
                             state.set_status_message(format!("corrupt diff: {err}"), false);
                             dirty = true;
                         } else if !outcome.unmatched_pathspecs.is_empty() {
-                            let joined = outcome.unmatched_pathspecs.join(", ");
+                            let joined = outcome
+                                .unmatched_pathspecs
+                                .iter()
+                                .map(|p| p.to_string_lossy())
+                                .collect::<Vec<_>>()
+                                .join(", ");
                             state.set_status_message(
                                 format!("warning: pathspec not found in diff: {joined}"),
                                 false,
                             );
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/types.rs</b> <code>(14kB +99B: -5 +8)</code></summary>

```diff
@@ -1,8 +1,10 @@
 //! TUI Domain Types — selection, navigation coordinates, and flat visual row
 //! models.
 
-use diffuse_core::{GroupGlyph, ModSide, notes::DiffCoord, wire::OutputRow};
+use std::path::{Path, PathBuf};
+
+use diffuse_core::{GroupGlyph, ModSide, notes::DiffCoord, parse::path_display, wire::OutputRow};
 
 /// Context expansion indicator icon displayed in the TUI expand gutter column.
 #[derive(Clone, Copy, Debug, PartialEq, Eq)]
 pub enum HunkExpandIcon {

@@ -112,22 +114,23 @@
     /// `file:old 12-new 15`-style location label for the selection span
     /// (plain numbers on the new side, `old` prefix only for pre-image
     /// coordinates).
     #[must_use]
-    pub fn loc_label(&self, file_path: &str) -> String {
+    pub fn loc_label(&self, file_path: &Path) -> String {
+        let display = path_display(file_path);
         if self.start == self.end {
-            format!("{file_path}:{}", self.start.label())
+            format!("{display}:{}", self.start.label())
         } else {
-            format!("{file_path}:{}-{}", self.start.label(), self.end.label())
+            format!("{display}:{}-{}", self.start.label(), self.end.label())
         }
     }
 }
 
 /// Snapshot of cursor position, coordinate anchor, and vertical screen offset
 /// used to retain exact viewport position across full or granular diff reloads.
 #[derive(Clone, Debug, PartialEq, Eq)]
 pub struct CursorSnapshot {
-    pub file_path: String,
+    pub file_path: PathBuf,
     pub file_idx: usize,
     pub is_file_header: bool,
     pub is_hunk_divider: bool,
     pub hunk_idx: Option<usize>,
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/watcher.rs</b> <code>(27kB −260B: -17 +13)</code></summary>

```diff
@@ -6,9 +6,9 @@
     sync::mpsc,
     time::{Duration, Instant},
 };
 
-use diffuse_git::path::rel_path_to_bstring;
+use diffuse_git::path::{bstr_to_path_buf, canonicalize_path, rel_path_to_bstring};
 use gix::bstr::{BString, ByteSlice};
 use notify::{
     Config, Event, RecommendedWatcher, RecursiveMode, Watcher,
     event::{EventKind, MetadataKind, ModifyKind},

@@ -185,9 +185,9 @@
 /// Classification of a single raw filesystem mutation event.
 #[derive(Debug, Clone, PartialEq, Eq)]
 pub enum FsChange {
     /// Working tree file mutation (path relative to repo root).
-    File(String),
+    File(PathBuf),
     /// Repository-level metadata change (.git/index, .git/HEAD, refs).
     Global,
     /// Review notes database file mutation.
     Notes,

@@ -203,12 +203,10 @@
     let rel = path.strip_prefix(repo_root).ok()?;
     if matches!(rel.components().next(), Some(Component::Normal(first)) if first == ".git") {
         return Some(FsChange::Global);
     }
-    // Non-UTF-8 paths cannot be represented losslessly as UTF-8 pathspecs, so
-    // escalate to a repository-level reload rather than dropping them.
-    let rel_str = rel_path_to_bstring(rel).and_then(|bytes| String::from_utf8(bytes.into()).ok());
-    Some(match rel_str {
+    let rel_path = rel_path_to_bstring(rel).map(|bytes| bstr_to_path_buf(bytes.as_bstr()));
+    Some(match rel_path {
         Some(path) => FsChange::File(path),
         None => FsChange::Global,
     })
 }

@@ -231,12 +229,10 @@
 impl GitDirWatch {
     /// Resolve `git_dir` and (when distinct) `common_dir` from a `gix`
     /// repository.
     fn from_repo(repo: &gix::Repository) -> Self {
-        let raw_git_dir = repo.git_dir().to_path_buf();
-        let git_dir = raw_git_dir.canonicalize().unwrap_or(raw_git_dir);
-        let raw_common = repo.common_dir().to_path_buf();
-        let common = raw_common.canonicalize().unwrap_or(raw_common);
+        let git_dir = canonicalize_path(repo.git_dir());
+        let common = canonicalize_path(repo.common_dir());
         let common_dir = (common != git_dir).then_some(common);
         Self {
             git_dir,
             common_dir,

@@ -273,9 +269,9 @@
 /// Discovered git submodule paths watched alongside the superproject.
 #[derive(Debug, Clone, PartialEq, Eq)]
 pub(crate) struct SubmoduleWatch {
     /// Normalized repository-relative gitlink path (e.g. `tests/golden`).
-    pub(crate) rela_path: String,
+    pub(crate) rela_path: PathBuf,
     /// Absolute path to the submodule's working tree under `repo_root`.
     pub(crate) work_dir: PathBuf,
     /// Resolved git metadata directories for the submodule, when initialized.
     pub(crate) git: Option<GitDirWatch>,

@@ -299,9 +295,9 @@
         let Ok(rel_path) = gix::path::from_bstr(raw_path.as_bstr()) else {
             continue;
         };
         let Some(rela_path) =
-            rel_path_to_bstring(&rel_path).and_then(|bytes| String::from_utf8(bytes.into()).ok())
+            rel_path_to_bstring(&rel_path).map(|bytes| bstr_to_path_buf(bytes.as_bstr()))
         else {
             continue;
         };
         let work_dir = repo_root.join(rel_path.as_ref());

@@ -323,12 +319,12 @@
 enum SubmoduleHit {
     /// Path falls inside a submodule's git metadata directory;
     /// `Some(rela_path)` when the entry can affect diff state, `None` when
     /// irrelevant (objects, logs, etc.).
-    GitDir(Option<String>),
+    GitDir(Option<PathBuf>),
     /// Path falls inside a submodule's working tree; `Some(rela_path)` when
     /// relevant, `None` for the submodule root, `.git`, or gitignored entries.
-    WorkDir(Option<String>),
+    WorkDir(Option<PathBuf>),
 }
 
 /// Match `path` against discovered submodules, checking git metadata
 /// directories before working trees because old-style submodules place `.git/`

@@ -427,9 +423,9 @@
 #[derive(Debug, Clone, PartialEq, Eq)]
 pub enum FsDiffEvent {
     /// Changes localized to specific working tree source paths (relative to
     /// repo root).
-    Paths(Vec<String>),
+    Paths(Vec<PathBuf>),
     /// Repository-level metadata change requiring global reload (.git/index,
     /// .git/HEAD, refs).
     Global,
 }

@@ -438,9 +434,9 @@
 #[derive(Debug, Clone, PartialEq, Eq)]
 pub enum FsEvent {
     /// Changes localized to specific working tree source paths (relative to
     /// repo root).
-    Paths(Vec<String>),
+    Paths(Vec<PathBuf>),
     /// Repository-level metadata change requiring global reload (.git/index,
     /// .git/HEAD, refs).
     Global,
     /// Review notes database file modified on disk.

@@ -452,9 +448,9 @@
 /// Collector that aggregates and debounces incoming `FsChange` events over a
 /// quiet window.
 #[derive(Debug, Default)]
 pub struct FsChangeCollector {
-    pub pending_files: HashSet<String>,
+    pub pending_files: HashSet<PathBuf>,
     pub pending_global: bool,
     pub pending_notes: bool,
     pub last_activity: Option<Instant>,
 }
```

</details>

<details open>
<summary><b>crates/diffuse/src/main.rs</b> <code>(1.4kB +29B: -0 +1)</code></summary>

```diff
@@ -12,8 +12,9 @@
 
 // System allocators (glibc ptmalloc2, musl mallocng, Windows UCRT, macOS
 // libmalloc) contend on cross-thread frees between rayon workers and the main
 // consumer thread; use mimalloc across all targets.
+#[cfg(feature = "mimalloc")]
 #[global_allocator]
 static GLOBAL: mimalloc::MiMalloc = mimalloc::MiMalloc;
 
 mod cli;
```

</details>

<details open>
<summary><b>crates/diffuse/src/main_tests.rs</b> <code>(33kB +154B: -15 +15)</code></summary>

```diff
@@ -1,5 +1,5 @@
-use std::{env, sync::Mutex};
+use std::{env, ffi::OsStr, path::Path, sync::Mutex};
 
 use clap::Parser;
 
 use diffuse::prelude::*;

@@ -17,9 +17,9 @@
 }
 
 #[test]
 fn diff_file_flag_is_diff_stream_mode() {
-    assert!(route_mode(Some("x.diff"), &[], true, false));
+    assert!(route_mode(Some(Path::new("x.diff")), &[], true, false));
 }
 
 #[test]
 fn git_args_are_always_git_mode() {

@@ -100,9 +100,9 @@
 
 #[test]
 fn test_cli_args_theme_flag() {
     let args = Args::try_parse_from(["diffuse", "--theme", "dark"]).unwrap();
-    assert_eq!(args.theme.as_deref(), Some("dark"));
+    assert_eq!(args.theme.as_deref(), Some(OsStr::new("dark")));
 }
 
 #[test]
 fn test_cli_args_split_revisions_from_pathspecs() {

@@ -144,16 +144,16 @@
 fn test_resolve_theme_prefers_cli_flag() {
     let _guard = ENV_MUTEX.lock().unwrap();
     unsafe { env::remove_var("DIFFUSE_THEME") };
     assert_eq!(
-        super::resolve_theme(Some("dark"), ThemeTarget::Batch),
+        super::resolve_theme(Some(OsStr::new("dark")), ThemeTarget::Batch),
         DiffuseTheme::dark()
     );
     assert_eq!(
-        super::resolve_theme(Some("light"), ThemeTarget::Batch),
+        super::resolve_theme(Some(OsStr::new("light")), ThemeTarget::Batch),
         DiffuseTheme::light()
     );
-    let auto_theme = super::resolve_theme(Some("auto"), ThemeTarget::Batch);
+    let auto_theme = super::resolve_theme(Some(OsStr::new("auto")), ThemeTarget::Batch);
     assert!(auto_theme == DiffuseTheme::dark() || auto_theme == DiffuseTheme::light());
     assert_eq!(
         super::resolve_theme(None, ThemeTarget::Batch),
         DiffuseTheme::from_env()

@@ -177,24 +177,24 @@
         env::remove_var("TERM_BACKGROUND");
     }
     // Named themes resolve identically across batch and TUI (no OSC 11 probe).
     assert_eq!(
-        super::resolve_tui_theme(Some("dark")),
+        super::resolve_tui_theme(Some(OsStr::new("dark"))),
         diffuse::TuiTheme::Resolved(DiffuseTheme::dark())
     );
     assert_eq!(
-        super::resolve_tui_theme(Some("light")),
+        super::resolve_tui_theme(Some(OsStr::new("light"))),
         diffuse::TuiTheme::Resolved(DiffuseTheme::light())
     );
     // Explicit auto in a non-TTY test session falls back to the default;
     // the pager arm may only add the query, never change env tiers, while
     // the TUI defers OSC 11 probing to its active raw-mode session.
-    let auto_safe = super::resolve_theme(Some("auto"), ThemeTarget::Batch);
+    let auto_safe = super::resolve_theme(Some(OsStr::new("auto")), ThemeTarget::Batch);
     assert!(auto_safe == DiffuseTheme::dark() || auto_safe == DiffuseTheme::light());
-    let auto_pager = super::resolve_theme(Some("auto"), ThemeTarget::Pager);
+    let auto_pager = super::resolve_theme(Some(OsStr::new("auto")), ThemeTarget::Pager);
     assert_eq!(auto_pager, auto_safe);
     assert_eq!(
-        super::resolve_tui_theme(Some("auto")),
+        super::resolve_tui_theme(Some(OsStr::new("auto"))),
         diffuse::TuiTheme::AutoDetect(DiffuseTheme::dark())
     );
     assert_eq!(
         super::resolve_tui_theme(None),

@@ -251,9 +251,9 @@
         env::remove_var("COLORFGBG");
         env::remove_var("TERM_BACKGROUND");
     }
     assert_eq!(
-        super::resolve_theme(Some("bogus-theme"), ThemeTarget::Batch),
+        super::resolve_theme(Some(OsStr::new("bogus-theme")), ThemeTarget::Batch),
         DiffuseTheme::dark()
     );
 }
 

@@ -270,9 +270,9 @@
         "inherits = \"dark\"\nname = \"path-custom\"\n[ui]\naccent = 200\n",
     )
     .unwrap();
 
-    let theme = super::resolve_theme(Some(theme_path.to_str().unwrap()), ThemeTarget::Batch);
+    let theme = super::resolve_theme(Some(theme_path.as_os_str()), ThemeTarget::Batch);
     assert_eq!(theme.name, "path-custom");
     assert_eq!(theme.mode, diffuse::render::theme::Mode::Dark);
     assert_eq!(
         theme.palette.ui.accent,

@@ -291,9 +291,9 @@
     let theme_path = dir.path().join("broken.toml");
     std::fs::write(&theme_path, "not [ valid [ toml").unwrap();
 
     assert_eq!(
-        super::resolve_theme(Some(theme_path.to_str().unwrap()), ThemeTarget::Batch),
+        super::resolve_theme(Some(theme_path.as_os_str()), ThemeTarget::Batch),
         DiffuseTheme::dark()
     );
 }
 

@@ -351,9 +351,9 @@
         diffuse::git::WhitespaceMode::TrimEquality,
     )
     .unwrap();
     assert_eq!(dir_diff.files.len(), 1);
-    assert_eq!(dir_diff.files[0].path, "test.txt");
+    assert_eq!(dir_diff.files[0].path, Path::new("test.txt"));
 }
 
 #[test]
 fn test_notes_cli_arg_parsing() {
```

</details>

<details open>
<summary><b>crates/diffuse/tests/cli.rs</b> <code>(141kB +13kB: -87 +410)</code></summary>

```diff
@@ -1,10 +1,12 @@
 //! CLI routing integration tests: piped/redirected invocations must never
 //! fall into the extension JSON contract, and non-interactive output must
 //! never try to open the interactive TUI.
 
+#[cfg(unix)]
+use std::fs::File;
 use std::{
-    fs::{self, File},
+    fs,
     io::{self, BufRead, BufReader, Write},
     path::{Path, PathBuf},
     process::{Command, Stdio},
     time::{Duration, Instant},

@@ -176,18 +178,18 @@
             diffuse::core::wire::jsonl::WireRecord::Line(l) => {
                 assert!(!l.text().is_empty());
             }
             diffuse::core::wire::jsonl::WireRecord::FileFooter(f) => {
-                assert!(!f.path.is_empty());
+                assert!(!diffuse::core::parse::path_is_empty(&f.path));
             }
         }
     }
 
     let decoded =
         diffuse::core::wire::jsonl::decode_jsonl_str(&stdout).expect("valid JSONL stream");
     assert_eq!(decoded.len(), 2, "must decode exactly two files");
-    assert_eq!(decoded[0].path, "a.txt");
-    assert_eq!(decoded[1].path, "b.txt");
+    assert_eq!(decoded[0].path, Path::new("a.txt"));
+    assert_eq!(decoded[1].path, Path::new("b.txt"));
 }
 
 #[test]
 fn non_tui_mode_handles_broken_pipe_cleanly() {

@@ -483,9 +485,9 @@
         lines[0]
     );
     let decoded = diffuse::core::wire::jsonl::decode_jsonl_str(&stdout).expect("decode jsonl");
     assert_eq!(decoded.len(), 1, "must decode 1 file");
-    assert_eq!(decoded[0].path, "hello.rs");
+    assert_eq!(decoded[0].path, Path::new("hello.rs"));
 }
 
 /// `diffuse parse --diff <file>` should read diff from file and emit JSON.
 #[test]

@@ -1187,9 +1189,9 @@
         .get("repo1")
         .unwrap()
         .get("")
         .unwrap()
-        .get("src/lib.rs")
+        .get(Path::new("src/lib.rs"))
         .unwrap()
         .iter()
         .find(|n| n.id == "note-open")
         .unwrap();

@@ -1214,9 +1216,9 @@
         .get("repo1")
         .unwrap()
         .get("")
         .unwrap()
-        .get("src/lib.rs")
+        .get(Path::new("src/lib.rs"))
         .unwrap()
         .iter()
         .find(|n| n.id == "note-open")
         .unwrap();

@@ -1240,9 +1242,9 @@
         .get("repo1")
         .unwrap()
         .get("")
         .unwrap()
-        .get("src/lib.rs")
+        .get(Path::new("src/lib.rs"))
         .unwrap()
         .iter()
         .find(|n| n.id == "note-open")
         .unwrap();

@@ -1267,9 +1269,9 @@
         .get("repo1")
         .unwrap()
         .get("")
         .unwrap()
-        .get("src/lib.rs")
+        .get(Path::new("src/lib.rs"))
         .unwrap()
         .iter()
         .find(|n| n.id == "note-open")
         .unwrap();

@@ -1325,12 +1327,12 @@
     );
     let db = load_notes(&notes_path);
     let repo_map = db.get("test-repo").unwrap();
     let rev_map = repo_map.values().next().unwrap();
-    let notes = rev_map.get("foo.rs").unwrap();
+    let notes = rev_map.get(Path::new("foo.rs")).unwrap();
     assert_eq!(notes.len(), 1);
     let n1 = &notes[0];
-    assert_eq!(n1.file, "foo.rs");
+    assert_eq!(n1.file, Path::new("foo.rs"));
     assert_eq!(n1.start(), 1);
     assert_eq!(n1.end(), 2);
     assert_eq!(n1.status, NoteStatus::Open);
     assert_eq!(n1.text, "First two functions");

@@ -1368,9 +1370,9 @@
     assert_eq!(out2.status.code(), Some(0));
     let db = load_notes(&notes_path);
     let repo_map = db.get("test-repo").unwrap();
     let rev_map = repo_map.values().next().unwrap();
-    let notes = rev_map.get("foo.rs").unwrap();
+    let notes = rev_map.get(Path::new("foo.rs")).unwrap();
     assert_eq!(notes.len(), 2);
     let n2 = &notes[1];
     assert_eq!(n2.start(), 3);
     assert_eq!(n2.end(), 3);

@@ -1405,9 +1407,9 @@
     );
     let db = load_notes(&notes_path);
     let repo_map = db.get("test-repo").unwrap();
     let rev_map = repo_map.values().next().unwrap();
-    let notes = rev_map.get("foo.rs").unwrap();
+    let notes = rev_map.get(Path::new("foo.rs")).unwrap();
     assert_eq!(notes.len(), 3);
     let n3 = &notes[2];
     assert_eq!(n3.start(), 3);
     assert!(n3.original_source_rows[0].old_line.is_some());

@@ -2308,9 +2310,9 @@
     // 1. Exact unchanged file in commit range -> ONLY that file, marked
     //    Unmodified, with its content synthesized as common context.
     let single_unmod = run_json(&["--json", "v1..v2", "--", "docs/guide.md"]);
     assert_eq!(single_unmod.files.len(), 1);
-    assert_eq!(single_unmod.files[0].path, "docs/guide.md");
+    assert_eq!(single_unmod.files[0].path, Path::new("docs/guide.md"));
     assert_eq!(
         single_unmod.files[0].status,
         diffuse::core::FileStatus::Unmodified
     );

@@ -2339,40 +2341,43 @@
 
     // 3. Directory pathspec containing mixed changed & unchanged files -> ONLY
     //    changed files in that directory.
     let dir_mixed = run_json(&["--json", "v1..v2", "--", "src/"]);
-    let mut dir_paths: Vec<&str> = dir_mixed.files.iter().map(|f| f.path.as_str()).collect();
+    let mut dir_paths: Vec<&Path> = dir_mixed.files.iter().map(|f| f.path.as_path()).collect();
     dir_paths.sort_unstable();
-    assert_eq!(dir_paths, vec!["src/added.rs", "src/changed.rs"]);
+    assert_eq!(
+        dir_paths,
+        vec![Path::new("src/added.rs"), Path::new("src/changed.rs")]
+    );
 
     // 4. Combined changed + unchanged exact file pathspecs -> both shown,
     //    nothing else.
     let combined = run_json(&["--json", "v1..v2", "--", "src/changed.rs", "docs/guide.md"]);
     assert_eq!(combined.files.len(), 2);
-    assert_eq!(combined.files[0].path, "src/changed.rs");
+    assert_eq!(combined.files[0].path, Path::new("src/changed.rs"));
     assert_eq!(
         combined.files[0].status,
         diffuse::core::FileStatus::Modified
     );
-    assert_eq!(combined.files[1].path, "docs/guide.md");
+    assert_eq!(combined.files[1].path, Path::new("docs/guide.md"));
     assert_eq!(
         combined.files[1].status,
         diffuse::core::FileStatus::Unmodified
     );
 
     // 5. Working-tree exact unchanged file -> ONLY that file, Unmodified.
     let wt_unmod = run_json(&["--json", "--", "docs/guide.md"]);
     assert_eq!(wt_unmod.files.len(), 1);
-    assert_eq!(wt_unmod.files[0].path, "docs/guide.md");
+    assert_eq!(wt_unmod.files[0].path, Path::new("docs/guide.md"));
     assert_eq!(
         wt_unmod.files[0].status,
         diffuse::core::FileStatus::Unmodified
     );
 
     // 6. Staged exact unchanged file -> ONLY that file, Unmodified.
     let staged_unmod = run_json(&["--json", "--staged", "--", "docs/guide.md"]);
     assert_eq!(staged_unmod.files.len(), 1);
-    assert_eq!(staged_unmod.files[0].path, "docs/guide.md");
+    assert_eq!(staged_unmod.files[0].path, Path::new("docs/guide.md"));
     assert_eq!(
         staged_unmod.files[0].status,
         diffuse::core::FileStatus::Unmodified
     );

@@ -2458,9 +2463,9 @@
     assert_eq!(out_same.status.code(), Some(0));
     let parsed_same: diffuse::core::wire::PipelineOutput =
         serde_json::from_slice(&out_same.stdout).unwrap();
     assert_eq!(parsed_same.files.len(), 1);
-    assert_eq!(parsed_same.files[0].path, "sub/same.rs");
+    assert_eq!(parsed_same.files[0].path, Path::new("sub/same.rs"));
     assert_eq!(
         parsed_same.files[0].status,
         diffuse::core::FileStatus::Unmodified
     );

@@ -2471,17 +2476,17 @@
     assert_eq!(out_dir.status.code(), Some(0));
     let parsed_dir: diffuse::core::wire::PipelineOutput =
         serde_json::from_slice(&out_dir.stdout).unwrap();
     assert_eq!(parsed_dir.files.len(), 1);
-    assert_eq!(parsed_dir.files[0].path, "sub/mod.rs");
+    assert_eq!(parsed_dir.files[0].path, Path::new("sub/mod.rs"));
 
     // Exclusion pathspec -> other.rs only.
     let out_excl = run(&[":!sub/"]);
     assert_eq!(out_excl.status.code(), Some(0));
     let parsed_excl: diffuse::core::wire::PipelineOutput =
         serde_json::from_slice(&out_excl.stdout).unwrap();
     assert_eq!(parsed_excl.files.len(), 1);
-    assert_eq!(parsed_excl.files[0].path, "other.rs");
+    assert_eq!(parsed_excl.files[0].path, Path::new("other.rs"));
 
     // Nonexistent pathspec -> fail fast with exit 2.
     let out_missing = run(&["missing.rs"]);
     assert_eq!(out_missing.status.code(), Some(2));

@@ -2528,9 +2533,9 @@
     assert!(ok_out.stderr.is_empty());
     let ok_parsed: diffuse::core::wire::PipelineOutput =
         serde_json::from_slice(&ok_out.stdout).unwrap();
     assert_eq!(ok_parsed.files.len(), 1);
-    assert_eq!(ok_parsed.files[0].path, "a.rs");
+    assert_eq!(ok_parsed.files[0].path, Path::new("a.rs"));
 
     // 2. Exclusion on --diff -> exit 0, b.rs + sub/c.rs.
     let excl_out = Command::new(env!("CARGO_BIN_EXE_diffuse"))
         .args(["--json", "--diff"])

@@ -2540,10 +2545,10 @@
         .unwrap();
     assert_eq!(excl_out.status.code(), Some(0));
     let excl_parsed: diffuse::core::wire::PipelineOutput =
         serde_json::from_slice(&excl_out.stdout).unwrap();
-    let excl_paths: Vec<&str> = excl_parsed.files.iter().map(|f| f.path.as_str()).collect();
-    assert_eq!(excl_paths, vec!["b.rs", "sub/c.rs"]);
+    let excl_paths: Vec<&Path> = excl_parsed.files.iter().map(|f| f.path.as_path()).collect();
+    assert_eq!(excl_paths, vec![Path::new("b.rs"), Path::new("sub/c.rs")]);
 
     // 3. Partial match on --diff -> emits matching a.rs, warns on missing.rs,
     //    exits 2.
     let warn_out = Command::new(env!("CARGO_BIN_EXE_diffuse"))

@@ -2555,9 +2560,9 @@
     assert_eq!(warn_out.status.code(), Some(2));
     let warn_parsed: diffuse::core::wire::PipelineOutput =
         serde_json::from_slice(&warn_out.stdout).unwrap();
     assert_eq!(warn_parsed.files.len(), 1);
-    assert_eq!(warn_parsed.files[0].path, "a.rs");
+    assert_eq!(warn_parsed.files[0].path, Path::new("a.rs"));
     let warn_err = String::from_utf8_lossy(&warn_out.stderr);
     assert!(
         warn_err.contains("missing.rs"),
         "stderr must warn on missing.rs: {warn_err}"

@@ -2577,9 +2582,9 @@
     assert_eq!(stdin_out.status.code(), Some(2));
     let stdin_parsed: diffuse::core::wire::PipelineOutput =
         serde_json::from_slice(&stdin_out.stdout).unwrap();
     assert_eq!(stdin_parsed.files.len(), 1);
-    assert_eq!(stdin_parsed.files[0].path, "a.rs");
+    assert_eq!(stdin_parsed.files[0].path, Path::new("a.rs"));
     assert!(String::from_utf8_lossy(&stdin_out.stderr).contains("missing_stdin.rs"));
 
     // 5. Pager badge index stays dense (1, not 3) when earlier chunks are
     //    filtered out.

@@ -2627,13 +2632,16 @@
         .unwrap();
     assert_eq!(wt_out.status.code(), Some(0));
     let wt_parsed: diffuse::core::wire::PipelineOutput =
         serde_json::from_slice(&wt_out.stdout).unwrap();
-    let mut wt_paths: Vec<&str> = wt_parsed.files.iter().map(|f| f.path.as_str()).collect();
+    let mut wt_paths: Vec<&Path> = wt_parsed.files.iter().map(|f| f.path.as_path()).collect();
     wt_paths.sort_unstable();
     assert_eq!(
         wt_paths,
-        vec!["alpha/expect/structure.txt", "beta/expect/structure.txt"]
+        vec![
+            Path::new("alpha/expect/structure.txt"),
+            Path::new("beta/expect/structure.txt")
+        ]
     );
 
     // 2. Git commit range with glob include + glob exclude
     diffuse_git::testing::commit_files(

@@ -2661,9 +2669,12 @@
     assert_eq!(range_out.status.code(), Some(0));
     let range_parsed: diffuse::core::wire::PipelineOutput =
         serde_json::from_slice(&range_out.stdout).unwrap();
     assert_eq!(range_parsed.files.len(), 1);
-    assert_eq!(range_parsed.files[0].path, "alpha/expect/structure.txt");
+    assert_eq!(
+        range_parsed.files[0].path,
+        Path::new("alpha/expect/structure.txt")
+    );
 
     // 3. Directory-pair (`Paths`) diff with glob pathspec
     let d1 = tmp.path().join("d1");
     let d2 = tmp.path().join("d2");

@@ -2683,9 +2694,9 @@
     assert_eq!(dir_out.status.code(), Some(0));
     let dir_parsed: diffuse::core::wire::PipelineOutput =
         serde_json::from_slice(&dir_out.stdout).unwrap();
     assert_eq!(dir_parsed.files.len(), 1);
-    assert_eq!(dir_parsed.files[0].path, "sub/structure.txt");
+    assert_eq!(dir_parsed.files[0].path, Path::new("sub/structure.txt"));
 
     // 4. Patch file (`--diff`) with matching glob (exit 0) and unmatched glob
     //    (warning + exit 2)
     let patch = "\

@@ -2713,9 +2724,12 @@
     assert_eq!(patch_ok.status.code(), Some(0));
     let patch_parsed: diffuse::core::wire::PipelineOutput =
         serde_json::from_slice(&patch_ok.stdout).unwrap();
     assert_eq!(patch_parsed.files.len(), 1);
-    assert_eq!(patch_parsed.files[0].path, "a/expect/structure.txt");
+    assert_eq!(
+        patch_parsed.files[0].path,
+        Path::new("a/expect/structure.txt")
+    );
 
     let patch_miss = Command::new(env!("CARGO_BIN_EXE_diffuse"))
         .args(["--json", "--diff"])
         .arg(&patch_path)

@@ -2740,15 +2754,15 @@
             .unwrap();
         assert_eq!(g_out.status.code(), Some(0));
         let g_parsed: diffuse::core::wire::PipelineOutput =
             serde_json::from_slice(&g_out.stdout).unwrap();
-        let mut g_paths: Vec<&str> = g_parsed.files.iter().map(|f| f.path.as_str()).collect();
+        let mut g_paths: Vec<&Path> = g_parsed.files.iter().map(|f| f.path.as_path()).collect();
         g_paths.sort_unstable();
         assert_eq!(
             g_paths,
             vec![
-                "crates/diffuse-tui/src/app/geometry/tests.rs",
-                "crates/diffuse-tui/src/app/navigation/tests.rs",
+                Path::new("crates/diffuse-tui/src/app/geometry/tests.rs"),
+                Path::new("crates/diffuse-tui/src/app/navigation/tests.rs"),
             ]
         );
     }
 }

@@ -2875,9 +2889,9 @@
 
     unsafe {
         cmd.pre_exec(move || {
             libc::setsid();
-            libc::ioctl(1, libc::TIOCSCTTY, 0);
+            libc::ioctl(1, libc::TIOCSCTTY as _, 0);
             Ok(())
         });
     }
 

@@ -2943,270 +2957,279 @@
         "must not display git repo name when diff is piped, got: {stdout}"
     );
 }
 
-/// Budget for the TUI to take over the terminal, measured from spawn. Generous
-/// enough to absorb dev-binary startup under parallel test load while still
-/// catching any blocking capability probe.
-const TAKEOVER_BUDGET: Duration = Duration::from_millis(200);
-
-/// Budget for the first diff frame to render, measured from spawn.
-const FIRST_FRAME_BUDGET: Duration = Duration::from_millis(400);
-
-/// What a light terminal replies to the OSC 11 background query.
-const OSC11_LIGHT_REPLY: &[u8] = b"\x1b]11;rgb:ffff/ffff/ffff\x1b\\";
-
-/// The light palette's base background, as emitted by the crossterm backend.
-const LIGHT_PALETTE_BG: &[u8] = b"48;2;250;250;250";
-
-/// The dark palette's base background, as emitted by the crossterm backend.
-const DARK_PALETTE_BG: &[u8] = b"48;5;233";
-
 /// Add-row tint of the bundled light theme, as the pager paints it.
 const LIGHT_ADD_TINT: &[u8] = b"48;2;230;246;236";
 
 /// Add-row tint of the bundled dark theme, as the pager paints it.
 const DARK_ADD_TINT: &[u8] = b"48;2;28;50;30";
 
-/// A running interactive review attached to a pty, with the terminal on both
-/// stdin and stdout: the only configuration that reaches the TUI.
-struct PtyReview {
-    child: std::process::Child,
-    master: File,
-    _repo: tempfile::TempDir,
-}
+#[cfg(unix)]
+mod pty_tests {
+    use super::*;
 
-impl Drop for PtyReview {
-    fn drop(&mut self) {
-        let _ = self.child.kill();
-        let _ = self.child.wait();
-    }
-}
+    /// Budget for the TUI to take over the terminal, measured from spawn.
+    /// Generous enough to absorb dev-binary startup under parallel test load
+    /// while still catching any blocking capability probe.
+    const TAKEOVER_BUDGET: Duration = Duration::from_millis(200);
 
-/// Spawn the interactive review on an 80×24 pty, optionally pinning the theme.
-/// The pty answers no query, so any startup path that waits for a terminal
-/// reply shows up as a stall.
-fn spawn_review_on_pty(theme: Option<&str>) -> PtyReview {
-    spawn_on_pty(&[], theme, None)
-}
+    /// Budget for the first diff frame to render, measured from spawn.
+    const FIRST_FRAME_BUDGET: Duration = Duration::from_millis(400);
 
-/// Spawn the interactive review on an 80×24 pty with an explicit
-/// `DIFFUSE_BACKEND`.
-fn spawn_review_on_pty_with_backend(theme: Option<&str>, backend: &str) -> PtyReview {
-    spawn_on_pty(&[], theme, Some(backend))
-}
+    /// What a light terminal replies to the OSC 11 background query.
+    const OSC11_LIGHT_REPLY: &[u8] = b"\x1b]11;rgb:ffff/ffff/ffff\x1b\\";
 
-/// Spawn the one-shot pager on an 80×24 pty, optionally pinning the theme.
-fn spawn_pager_on_pty(theme: Option<&str>) -> PtyReview {
-    spawn_on_pty(&["-p"], theme, None)
-}
+    /// The light palette's base background, as emitted by the crossterm
+    /// backend.
+    const LIGHT_PALETTE_BG: &[u8] = b"48;2;250;250;250";
 
-/// Spawn `diffuse` with the terminal on both stdin and stdout, the only
-/// configuration in which background detection can reach the terminal.
-fn spawn_on_pty(extra_args: &[&str], theme: Option<&str>, backend: Option<&str>) -> PtyReview {
-    use std::os::{fd::AsRawFd, unix::process::CommandExt};
+    /// The dark palette's base background, as emitted by the crossterm backend.
+    const DARK_PALETTE_BG: &[u8] = b"48;5;233";
 
-    let winsize = nix::pty::Winsize {
-        ws_row: 24,
-        ws_col: 80,
-        ws_xpixel: 0,
-        ws_ypixel: 0,
-    };
-    let pty = nix::pty::openpty(Some(&winsize), None).expect("openpty failed");
-    let master = File::from(pty.master);
-    let slave = File::from(pty.slave);
-
-    let repo = setup_repo();
-    let mut cmd = Command::new(env!("CARGO_BIN_EXE_diffuse"));
-    cmd.args(extra_args);
-    if let Some(theme) = theme {
-        cmd.arg("--theme").arg(theme);
-    }
-    cmd.current_dir(repo.path())
-        .stdin(slave.try_clone().unwrap())
-        .stdout(slave)
-        .stderr(Stdio::piped())
-        // Detection must rest on the terminal's answer, never on the ambient
-        // environment of the machine running the tests.
-        .env("TERM", "xterm")
-        .env_remove("DIFFUSE_THEME")
-        .env_remove("DIFFUSE_BACKEND")
-        .env_remove("COLORFGBG")
-        .env_remove("TERM_BACKGROUND");
-    if let Some(backend) = backend {
-        cmd.env("DIFFUSE_BACKEND", backend);
+    /// A running interactive review attached to a pty, with the terminal on
+    /// both stdin and stdout: the only configuration that reaches the TUI.
+    struct PtyReview {
+        child: std::process::Child,
+        master: File,
+        _repo: tempfile::TempDir,
     }
 
-    unsafe {
-        cmd.pre_exec(move || {
-            libc::setsid();
-            libc::ioctl(1, libc::TIOCSCTTY, 0);
-            Ok(())
-        });
-    }
-
-    let child = cmd.spawn().unwrap();
-    drop(cmd);
-
-    // Non-blocking reads keep the waits honest: a child that writes nothing at
-    // all cannot hold the reader past its budget.
-    let raw = master.as_raw_fd();
-    let flags = unsafe { libc::fcntl(raw, libc::F_GETFL) };
-    assert!(flags >= 0, "fcntl(F_GETFL) failed on the pty master");
-    let set = unsafe { libc::fcntl(raw, libc::F_SETFL, flags | libc::O_NONBLOCK) };
-    assert_eq!(set, 0, "fcntl(F_SETFL) failed on the pty master");
-
-    PtyReview {
-        child,
-        master,
-        _repo: repo,
-    }
-}
-
-/// Wait until `needle` appears in the terminal output. Returns how long it
-/// took, or everything the terminal received when it never appeared.
-fn wait_for_output(
-    pty: &mut PtyReview,
-    needle: &[u8],
-    budget: Duration,
-) -> Result<Duration, Vec<u8>> {
-    use io::Read;
-
-    let started = Instant::now();
-    let mut seen = Vec::new();
-    let mut chunk = [0u8; 4096];
-    while started.elapsed() < budget {
-        match pty.master.read(&mut chunk) {
-            Ok(0) => break,
-            Ok(n) => seen.extend_from_slice(&chunk[..n]),
-            Err(err) if err.kind() == io::ErrorKind::WouldBlock => {}
-            Err(_) => break,
+    impl Drop for PtyReview {
+        fn drop(&mut self) {
+            let _ = self.child.kill();
+            let _ = self.child.wait();
         }
-        if seen.windows(needle.len()).any(|window| window == needle) {
-            return Ok(started.elapsed());
-        }
-        std::thread::sleep(Duration::from_millis(1));
     }
-    Err(seen)
-}
 
-/// Wait until `needle` appears, answering the OSC 11 background query the way
-/// a light terminal would. Returns how long it took, or everything the
-/// terminal received when it never appeared.
-fn wait_for_output_as_light_terminal(
-    pty: &mut PtyReview,
-    needle: &[u8],
-    budget: Duration,
-) -> Result<Duration, Vec<u8>> {
-    use io::{Read, Write};
+    /// Spawn the interactive review on an 80×24 pty, optionally pinning the
+    /// theme. The pty answers no query, so any startup path that waits for a
+    /// terminal reply shows up as a stall.
+    fn spawn_review_on_pty(theme: Option<&str>) -> PtyReview {
+        spawn_on_pty(&[], theme, None)
+    }
 
-    let started = Instant::now();
-    let mut seen = Vec::new();
-    let mut answered = false;
-    let mut chunk = [0u8; 4096];
-    while started.elapsed() < budget {
-        match pty.master.read(&mut chunk) {
-            Ok(0) => break,
-            Ok(n) => {
-                seen.extend_from_slice(&chunk[..n]);
-                if !answered && seen.windows(6).any(|window| window == b"\x1b]11;?") {
-                    answered = true;
-                    pty.master
-                        .write_all(OSC11_LIGHT_REPLY)
-                        .expect("failed to answer the OSC 11 query");
-                }
+    /// Spawn the interactive review on an 80×24 pty with an explicit
+    /// `DIFFUSE_BACKEND`.
+    fn spawn_review_on_pty_with_backend(theme: Option<&str>, backend: &str) -> PtyReview {
+        spawn_on_pty(&[], theme, Some(backend))
+    }
+
+    /// Spawn the one-shot pager on an 80×24 pty, optionally pinning the theme.
+    fn spawn_pager_on_pty(theme: Option<&str>) -> PtyReview {
+        spawn_on_pty(&["-p"], theme, None)
+    }
+
+    /// Spawn `diffuse` with the terminal on both stdin and stdout, the only
+    /// configuration in which background detection can reach the terminal.
+    fn spawn_on_pty(extra_args: &[&str], theme: Option<&str>, backend: Option<&str>) -> PtyReview {
+        use std::os::{fd::AsRawFd, unix::process::CommandExt};
+
+        let winsize = nix::pty::Winsize {
+            ws_row: 24,
+            ws_col: 80,
+            ws_xpixel: 0,
+            ws_ypixel: 0,
+        };
+        let pty = nix::pty::openpty(Some(&winsize), None).expect("openpty failed");
+        let master = File::from(pty.master);
+        let slave = File::from(pty.slave);
+
+        let repo = setup_repo();
+        let mut cmd = Command::new(env!("CARGO_BIN_EXE_diffuse"));
+        cmd.args(extra_args);
+        if let Some(theme) = theme {
+            cmd.arg("--theme").arg(theme);
+        }
+        cmd.current_dir(repo.path())
+            .stdin(slave.try_clone().unwrap())
+            .stdout(slave)
+            .stderr(Stdio::piped())
+            // Detection must rest on the terminal's answer, never on the ambient
+            // environment of the machine running the tests.
+            .env("TERM", "xterm")
+            .env_remove("DIFFUSE_THEME")
+            .env_remove("DIFFUSE_BACKEND")
+            .env_remove("COLORFGBG")
+            .env_remove("TERM_BACKGROUND");
+        if let Some(backend) = backend {
+            cmd.env("DIFFUSE_BACKEND", backend);
+        }
+
+        unsafe {
+            cmd.pre_exec(move || {
+                libc::setsid();
+                libc::ioctl(1, libc::TIOCSCTTY as _, 0);
+                Ok(())
+            });
+        }
+
+        let child = cmd.spawn().unwrap();
+        drop(cmd);
+
+        // Non-blocking reads keep the waits honest: a child that writes nothing
+        // at all cannot hold the reader past its budget.
+        let raw = master.as_raw_fd();
+        let flags = unsafe { libc::fcntl(raw, libc::F_GETFL) };
+        assert!(flags >= 0, "fcntl(F_GETFL) failed on the pty master");
+        let set = unsafe { libc::fcntl(raw, libc::F_SETFL, flags | libc::O_NONBLOCK) };
+        assert_eq!(set, 0, "fcntl(F_SETFL) failed on the pty master");
+
+        PtyReview {
+            child,
+            master,
+            _repo: repo,
+        }
+    }
+
+    /// Wait until `needle` appears in the terminal output. Returns how long it
+    /// took, or everything the terminal received when it never appeared.
+    fn wait_for_output(
+        pty: &mut PtyReview,
+        needle: &[u8],
+        budget: Duration,
+    ) -> Result<Duration, Vec<u8>> {
+        use io::Read;
+
+        let started = Instant::now();
+        let mut seen = Vec::new();
+        let mut chunk = [0u8; 4096];
+        while started.elapsed() < budget {
+            match pty.master.read(&mut chunk) {
+                Ok(0) => break,
+                Ok(n) => seen.extend_from_slice(&chunk[..n]),
+                Err(err) if err.kind() == io::ErrorKind::WouldBlock => {}
+                Err(_) => break,
             }
-            Err(err) if err.kind() == io::ErrorKind::WouldBlock => {}
-            Err(_) => break,
-        }
-        if seen.windows(needle.len()).any(|window| window == needle) {
-            return Ok(started.elapsed());
-        }
-        std::thread::sleep(Duration::from_millis(1));
-    }
-    Err(seen)
-}
-
-/// Wait until `needle` appears, answering the OSC 11 query as a light
-/// terminal after `delay`. Terminal emulators are not instant, and a reply the
-/// pager stops waiting for is echoed by the shell as typed text.
-fn wait_for_output_as_slow_light_terminal(
-    pty: &mut PtyReview,
-    needle: &[u8],
-    budget: Duration,
-    delay: Duration,
-) -> Result<Duration, Vec<u8>> {
-    use io::{Read, Write};
-
-    let started = Instant::now();
-    let mut seen = Vec::new();
-    let mut answered = false;
-    let mut chunk = [0u8; 4096];
-    while started.elapsed() < budget {
-        match pty.master.read(&mut chunk) {
-            Ok(0) => break,
-            Ok(n) => {
-                seen.extend_from_slice(&chunk[..n]);
-                if !answered && seen.windows(6).any(|window| window == b"\x1b]11;?") {
-                    answered = true;
-                    std::thread::sleep(delay);
-                    // The child may already have exited; the write only fails
-                    // when it has, which is exactly the failure under test.
-                    let _ = pty.master.write_all(OSC11_LIGHT_REPLY);
-                }
+            if seen.windows(needle.len()).any(|window| window == needle) {
+                return Ok(started.elapsed());
             }
-            Err(err) if err.kind() == io::ErrorKind::WouldBlock => {}
-            Err(_) => break,
+            std::thread::sleep(Duration::from_millis(1));
         }
-        if seen.windows(needle.len()).any(|window| window == needle) {
-            return Ok(started.elapsed());
-        }
-        std::thread::sleep(Duration::from_millis(1));
+        Err(seen)
     }
-    Err(seen)
-}
 
-/// The TUI must take over the terminal promptly. Startup may not block on a
-/// terminal capability probe: a terminal that never answers one still has to
-/// see the interface immediately.
-#[test]
-fn tui_takes_over_the_terminal_promptly() {
-    let mut pty = spawn_review_on_pty(Some("dark"));
-    let elapsed = wait_for_output(&mut pty, b"?1049", Duration::from_secs(5))
-        .unwrap_or_else(|seen| panic!("TUI never entered the alternate screen, pty saw: {seen:?}"));
+    /// Wait until `needle` appears, answering the OSC 11 background query the
+    /// way a light terminal would. Returns how long it took, or everything the
+    /// terminal received when it never appeared.
+    fn wait_for_output_as_light_terminal(
+        pty: &mut PtyReview,
+        needle: &[u8],
+        budget: Duration,
+    ) -> Result<Duration, Vec<u8>> {
+        use io::{Read, Write};
 
-    assert!(
-        elapsed < TAKEOVER_BUDGET,
-        "TUI took {elapsed:?} to take over the terminal, budget is {TAKEOVER_BUDGET:?}"
-    );
-}
+        let started = Instant::now();
+        let mut seen = Vec::new();
+        let mut answered = false;
+        let mut chunk = [0u8; 4096];
+        while started.elapsed() < budget {
+            match pty.master.read(&mut chunk) {
+                Ok(0) => break,
+                Ok(n) => {
+                    seen.extend_from_slice(&chunk[..n]);
+                    if !answered && seen.windows(6).any(|window| window == b"\x1b]11;?") {
+                        answered = true;
+                        pty.master
+                            .write_all(OSC11_LIGHT_REPLY)
+                            .expect("failed to answer the OSC 11 query");
+                    }
+                }
+                Err(err) if err.kind() == io::ErrorKind::WouldBlock => {}
+                Err(_) => break,
+            }
+            if seen.windows(needle.len()).any(|window| window == needle) {
+                return Ok(started.elapsed());
+            }
+            std::thread::sleep(Duration::from_millis(1));
+        }
+        Err(seen)
+    }
 
-/// A terminal that answers no query must still get the interface. No startup
-/// path may wait for a reply, least of all one whose absence is fatal.
-#[test]
-fn tui_renders_when_the_terminal_answers_no_query() {
-    let mut pty = spawn_review_on_pty(Some("dark"));
-    let rendered = wait_for_output(&mut pty, b"a.txt", FIRST_FRAME_BUDGET).unwrap_or_else(|seen| {
+    /// Wait until `needle` appears, answering the OSC 11 query as a light
+    /// terminal after `delay`. Terminal emulators are not instant, and a reply
+    /// the pager stops waiting for is echoed by the shell as typed text.
+    fn wait_for_output_as_slow_light_terminal(
+        pty: &mut PtyReview,
+        needle: &[u8],
+        budget: Duration,
+        delay: Duration,
+    ) -> Result<Duration, Vec<u8>> {
+        use io::{Read, Write};
+
+        let started = Instant::now();
+        let mut seen = Vec::new();
+        let mut answered = false;
+        let mut chunk = [0u8; 4096];
+        while started.elapsed() < budget {
+            match pty.master.read(&mut chunk) {
+                Ok(0) => break,
+                Ok(n) => {
+                    seen.extend_from_slice(&chunk[..n]);
+                    if !answered && seen.windows(6).any(|window| window == b"\x1b]11;?") {
+                        answered = true;
+                        std::thread::sleep(delay);
+                        // The child may already have exited; the write only
+                        // fails when it has, which is exactly the failure under
+                        // test.
+                        let _ = pty.master.write_all(OSC11_LIGHT_REPLY);
+                    }
+                }
+                Err(err) if err.kind() == io::ErrorKind::WouldBlock => {}
+                Err(_) => break,
+            }
+            if seen.windows(needle.len()).any(|window| window == needle) {
+                return Ok(started.elapsed());
+            }
+            std::thread::sleep(Duration::from_millis(1));
+        }
+        Err(seen)
+    }
+
+    /// The TUI must take over the terminal promptly. Startup may not block on a
+    /// terminal capability probe: a terminal that never answers one still has
+    /// to see the interface immediately.
+    #[test]
+    fn tui_takes_over_the_terminal_promptly() {
+        let mut pty = spawn_review_on_pty(Some("dark"));
+        let elapsed =
+            wait_for_output(&mut pty, b"?1049", Duration::from_secs(5)).unwrap_or_else(|seen| {
+                panic!("TUI never entered the alternate screen, pty saw: {seen:?}")
+            });
+
+        assert!(
+            elapsed < TAKEOVER_BUDGET,
+            "TUI took {elapsed:?} to take over the terminal, budget is {TAKEOVER_BUDGET:?}"
+        );
+    }
+
+    /// A terminal that answers no query must still get the interface. No
+    /// startup path may wait for a reply, least of all one whose absence is
+    /// fatal.
+    #[test]
+    fn tui_renders_when_the_terminal_answers_no_query() {
+        let mut pty = spawn_review_on_pty(Some("dark"));
+        let rendered = wait_for_output(&mut pty, b"a.txt", FIRST_FRAME_BUDGET).unwrap_or_else(|seen| {
         panic!("the review never rendered on a terminal that answers no query, pty saw: {seen:?}")
     });
 
-    assert!(
-        rendered < FIRST_FRAME_BUDGET,
-        "the first frame took {rendered:?}, budget is {FIRST_FRAME_BUDGET:?}"
-    );
-    assert_eq!(
-        pty.child.try_wait().unwrap(),
-        None,
-        "the review exited after rendering its first frame"
-    );
-}
+        assert!(
+            rendered < FIRST_FRAME_BUDGET,
+            "the first frame took {rendered:?}, budget is {FIRST_FRAME_BUDGET:?}"
+        );
+        assert_eq!(
+            pty.child.try_wait().unwrap(),
+            None,
+            "the review exited after rendering its first frame"
+        );
+    }
 
-/// The theme must follow the background the terminal reports: an `auto` run in
-/// a light terminal renders the light palette, never the dark fallback.
-#[test]
-fn tui_uses_the_background_the_terminal_reports() {
-    let mut pty = spawn_review_on_pty(None);
-    let _ = wait_for_output_as_light_terminal(
+    /// The theme must follow the background the terminal reports: an `auto` run
+    /// in a light terminal renders the light palette, never the dark fallback.
+    #[test]
+    fn tui_uses_the_background_the_terminal_reports() {
+        let mut pty = spawn_review_on_pty(None);
+        let _ = wait_for_output_as_light_terminal(
         &mut pty,
         LIGHT_PALETTE_BG,
         FIRST_FRAME_BUDGET,
     )

@@ -3222,16 +3245,16 @@
         panic!(
             "the terminal reported a light background but the review {painted}, pty saw: {seen:?}"
         )
     });
-}
+    }
 
-/// The pager must follow the background the terminal reports: `diffuse -p` in
-/// a light terminal renders the light palette, never the dark fallback.
-#[test]
-fn pager_uses_the_background_the_terminal_reports() {
-    let mut pty = spawn_pager_on_pty(None);
-    let _ = wait_for_output_as_light_terminal(
+    /// The pager must follow the background the terminal reports: `diffuse -p`
+    /// in a light terminal renders the light palette, never the dark fallback.
+    #[test]
+    fn pager_uses_the_background_the_terminal_reports() {
+        let mut pty = spawn_pager_on_pty(None);
+        let _ = wait_for_output_as_light_terminal(
         &mut pty,
         LIGHT_ADD_TINT,
         Duration::from_secs(5),
     )

@@ -3247,161 +3270,163 @@
         panic!(
             "the terminal reported a light background but the pager {painted}, pty saw: {seen:?}"
         )
     });
-}
+    }
 
-/// A terminal that answers the background query with a little latency still
-/// decides the pager's theme: the reply may not be treated as absent, because
-/// the shell then reads it as typed text.
-#[test]
-fn pager_waits_for_a_slow_terminal_answer() {
-    let mut pty = spawn_pager_on_pty(None);
-    let _ = wait_for_output_as_slow_light_terminal(
-        &mut pty,
-        LIGHT_ADD_TINT,
-        Duration::from_secs(5),
-        Duration::from_millis(80),
-    )
-    .unwrap_or_else(|seen| {
-        panic!(
-            "a delayed light answer must still select the light palette, pty saw: {:?}",
-            String::from_utf8_lossy(&seen)
+    /// A terminal that answers the background query with a little latency still
+    /// decides the pager's theme: the reply may not be treated as absent,
+    /// because the shell then reads it as typed text.
+    #[test]
+    fn pager_waits_for_a_slow_terminal_answer() {
+        let mut pty = spawn_pager_on_pty(None);
+        let _ = wait_for_output_as_slow_light_terminal(
+            &mut pty,
+            LIGHT_ADD_TINT,
+            Duration::from_secs(5),
+            Duration::from_millis(80),
         )
-    });
-}
-
-/// A high-latency terminal (e.g. Tailscale + SSH + Zellij, RTT > 30 ms)
-/// answering OSC 11 after the initial frame must never echo `11;rgb:...` onto
-/// the terminal and must still switch the `termina` TUI live to the reported
-/// light palette once the reply arrives.
-#[test]
-fn tui_late_osc11_reply_never_echoes_and_updates_theme_on_termina() {
-    use io::{Read, Write};
-
-    let mut pty = spawn_review_on_pty_with_backend(None, "termina");
-    let started = Instant::now();
-    let mut seen = Vec::new();
-    let mut query_seen_at: Option<Instant> = None;
-    let mut answered_at: Option<Instant> = None;
-    let mut alt_screen_seen_at: Option<Instant> = None;
-    let mut chunk = [0u8; 4096];
-    let delay = Duration::from_millis(75);
-    let budget = Duration::from_secs(2);
-
-    while started.elapsed() < budget {
-        match pty.master.read(&mut chunk) {
-            Ok(0) => break,
-            Ok(n) => {
-                seen.extend_from_slice(&chunk[..n]);
-                if alt_screen_seen_at.is_none() && seen.windows(5).any(|w| w == b"?1049") {
-                    alt_screen_seen_at = Some(Instant::now());
-                }
-                if query_seen_at.is_none() && seen.windows(6).any(|w| w == b"\x1b]11;?") {
-                    query_seen_at = Some(Instant::now());
-                }
-            }
-            Err(err) if err.kind() == io::ErrorKind::WouldBlock => {}
-            Err(_) => break,
-        }
-        if answered_at.is_none()
-            && let Some(t) = query_seen_at
-            && t.elapsed() >= delay
-        {
-            answered_at = Some(Instant::now());
-            pty.master
-                .write_all(OSC11_LIGHT_REPLY)
-                .expect("failed to answer delayed OSC 11 query");
-        }
-        if answered_at.is_some()
-            && seen
-                .windows(LIGHT_PALETTE_BG.len())
-                .any(|w| w == LIGHT_PALETTE_BG)
-        {
-            break;
-        }
-        std::thread::sleep(Duration::from_millis(1));
+        .unwrap_or_else(|seen| {
+            panic!(
+                "a delayed light answer must still select the light palette, pty saw: {:?}",
+                String::from_utf8_lossy(&seen)
+            )
+        });
     }
 
-    assert!(
-        alt_screen_seen_at
-            .zip(answered_at)
-            .is_some_and(|(alt, ans)| alt < ans),
-        "TUI must enter alternate screen before the delayed 75ms OSC 11 reply is sent, alt_screen={:?}, answered={:?}",
-        alt_screen_seen_at.map(|t| t.duration_since(started)),
-        answered_at.map(|t| t.duration_since(started)),
-    );
-    assert!(
-        !seen.windows(7).any(|w| w == b"11;rgb:"),
-        "delayed OSC 11 reply must never be echoed onto the terminal, pty saw: {:?}",
-        String::from_utf8_lossy(&seen)
-    );
-    assert!(
-        seen.windows(LIGHT_PALETTE_BG.len())
-            .any(|w| w == LIGHT_PALETTE_BG),
-        "termina TUI must adopt the light palette when a delayed OSC 11 reply arrives, pty saw: {:?}",
-        String::from_utf8_lossy(&seen)
-    );
-}
+    /// A high-latency terminal (e.g. Tailscale + SSH + Zellij, RTT > 30 ms)
+    /// answering OSC 11 after the initial frame must never echo `11;rgb:...`
+    /// onto the terminal and must still switch the `termina` TUI live to the
+    /// reported light palette once the reply arrives.
+    #[test]
+    fn tui_late_osc11_reply_never_echoes_and_updates_theme_on_termina() {
+        use io::{Read, Write};
 
-/// On the default `crossterm` backend, a delayed OSC 11 reply (60 ms RTT,
-/// exceeding the old 30 ms pre-TUI raw-mode window) must never echo
-/// `11;rgb:...` onto the main screen and must still select the light palette.
-#[test]
-fn tui_slow_osc11_reply_never_echoes_on_crossterm() {
-    use io::{Read, Write};
+        let mut pty = spawn_review_on_pty_with_backend(None, "termina");
+        let started = Instant::now();
+        let mut seen = Vec::new();
+        let mut query_seen_at: Option<Instant> = None;
+        let mut answered_at: Option<Instant> = None;
+        let mut alt_screen_seen_at: Option<Instant> = None;
+        let mut chunk = [0u8; 4096];
+        let delay = Duration::from_millis(75);
+        let budget = Duration::from_secs(2);
 
-    let mut pty = spawn_review_on_pty_with_backend(None, "crossterm");
-    let started = Instant::now();
-    let mut seen = Vec::new();
-    let mut query_seen_at: Option<Instant> = None;
-    let mut answered = false;
-    let mut chunk = [0u8; 4096];
-    let delay = Duration::from_millis(60);
-    let budget = Duration::from_secs(2);
-
-    while started.elapsed() < budget {
-        match pty.master.read(&mut chunk) {
-            Ok(0) => break,
-            Ok(n) => {
-                seen.extend_from_slice(&chunk[..n]);
-                if query_seen_at.is_none() && seen.windows(6).any(|w| w == b"\x1b]11;?") {
-                    query_seen_at = Some(Instant::now());
+        while started.elapsed() < budget {
+            match pty.master.read(&mut chunk) {
+                Ok(0) => break,
+                Ok(n) => {
+                    seen.extend_from_slice(&chunk[..n]);
+                    if alt_screen_seen_at.is_none() && seen.windows(5).any(|w| w == b"?1049") {
+                        alt_screen_seen_at = Some(Instant::now());
+                    }
+                    if query_seen_at.is_none() && seen.windows(6).any(|w| w == b"\x1b]11;?") {
+                        query_seen_at = Some(Instant::now());
+                    }
                 }
+                Err(err) if err.kind() == io::ErrorKind::WouldBlock => {}
+                Err(_) => break,
             }
-            Err(err) if err.kind() == io::ErrorKind::WouldBlock => {}
-            Err(_) => break,
+            if answered_at.is_none()
+                && let Some(t) = query_seen_at
+                && t.elapsed() >= delay
+            {
+                answered_at = Some(Instant::now());
+                pty.master
+                    .write_all(OSC11_LIGHT_REPLY)
+                    .expect("failed to answer delayed OSC 11 query");
+            }
+            if answered_at.is_some()
+                && seen
+                    .windows(LIGHT_PALETTE_BG.len())
+                    .any(|w| w == LIGHT_PALETTE_BG)
+            {
+                break;
+            }
+            std::thread::sleep(Duration::from_millis(1));
         }
-        if !answered
-            && let Some(t) = query_seen_at
-            && t.elapsed() >= delay
-        {
-            answered = true;
-            pty.master
-                .write_all(OSC11_LIGHT_REPLY)
-                .expect("failed to answer delayed OSC 11 query");
-        }
-        if answered
-            && seen
-                .windows(LIGHT_PALETTE_BG.len())
-                .any(|w| w == LIGHT_PALETTE_BG)
-        {
-            break;
-        }
-        std::thread::sleep(Duration::from_millis(1));
+
+        assert!(
+            alt_screen_seen_at
+                .zip(answered_at)
+                .is_some_and(|(alt, ans)| alt < ans),
+            "TUI must enter alternate screen before the delayed 75ms OSC 11 reply is sent, alt_screen={:?}, answered={:?}",
+            alt_screen_seen_at.map(|t| t.duration_since(started)),
+            answered_at.map(|t| t.duration_since(started)),
+        );
+        assert!(
+            !seen.windows(7).any(|w| w == b"11;rgb:"),
+            "delayed OSC 11 reply must never be echoed onto the terminal, pty saw: {:?}",
+            String::from_utf8_lossy(&seen)
+        );
+        assert!(
+            seen.windows(LIGHT_PALETTE_BG.len())
+                .any(|w| w == LIGHT_PALETTE_BG),
+            "termina TUI must adopt the light palette when a delayed OSC 11 reply arrives, pty saw: {:?}",
+            String::from_utf8_lossy(&seen)
+        );
     }
 
-    assert!(
-        !seen.windows(7).any(|w| w == b"11;rgb:"),
-        "delayed OSC 11 reply must never be echoed onto the terminal, pty saw: {:?}",
-        String::from_utf8_lossy(&seen)
-    );
-    assert!(
-        seen.windows(LIGHT_PALETTE_BG.len())
-            .any(|w| w == LIGHT_PALETTE_BG),
-        "crossterm TUI must adopt the light palette when a 60ms OSC 11 reply arrives, pty saw: {:?}",
-        String::from_utf8_lossy(&seen)
-    );
+    /// On the default `crossterm` backend, a delayed OSC 11 reply (60 ms RTT,
+    /// exceeding the old 30 ms pre-TUI raw-mode window) must never echo
+    /// `11;rgb:...` onto the main screen and must still select the light
+    /// palette.
+    #[test]
+    fn tui_slow_osc11_reply_never_echoes_on_crossterm() {
+        use io::{Read, Write};
+
+        let mut pty = spawn_review_on_pty_with_backend(None, "crossterm");
+        let started = Instant::now();
+        let mut seen = Vec::new();
+        let mut query_seen_at: Option<Instant> = None;
+        let mut answered = false;
+        let mut chunk = [0u8; 4096];
+        let delay = Duration::from_millis(60);
+        let budget = Duration::from_secs(2);
+
+        while started.elapsed() < budget {
+            match pty.master.read(&mut chunk) {
+                Ok(0) => break,
+                Ok(n) => {
+                    seen.extend_from_slice(&chunk[..n]);
+                    if query_seen_at.is_none() && seen.windows(6).any(|w| w == b"\x1b]11;?") {
+                        query_seen_at = Some(Instant::now());
+                    }
+                }
+                Err(err) if err.kind() == io::ErrorKind::WouldBlock => {}
+                Err(_) => break,
+            }
+            if !answered
+                && let Some(t) = query_seen_at
+                && t.elapsed() >= delay
+            {
+                answered = true;
+                pty.master
+                    .write_all(OSC11_LIGHT_REPLY)
+                    .expect("failed to answer delayed OSC 11 query");
+            }
+            if answered
+                && seen
+                    .windows(LIGHT_PALETTE_BG.len())
+                    .any(|w| w == LIGHT_PALETTE_BG)
+            {
+                break;
+            }
+            std::thread::sleep(Duration::from_millis(1));
+        }
+
+        assert!(
+            !seen.windows(7).any(|w| w == b"11;rgb:"),
+            "delayed OSC 11 reply must never be echoed onto the terminal, pty saw: {:?}",
+            String::from_utf8_lossy(&seen)
+        );
+        assert!(
+            seen.windows(LIGHT_PALETTE_BG.len())
+                .any(|w| w == LIGHT_PALETTE_BG),
+            "crossterm TUI must adopt the light palette when a 60ms OSC 11 reply arrives, pty saw: {:?}",
+            String::from_utf8_lossy(&seen)
+        );
+    }
 }
 
 #[cfg(unix)]
 #[test]

@@ -3441,9 +3466,9 @@
 
     unsafe {
         cmd.pre_exec(move || {
             libc::setsid();
-            libc::ioctl(1, libc::TIOCSCTTY, 0);
+            libc::ioctl(1, libc::TIOCSCTTY as _, 0);
             Ok(())
         });
     }
 

@@ -3536,9 +3561,9 @@
 
     let wire: diffuse_core::wire::PipelineOutput = serde_json::from_str(&stdout).unwrap();
     assert_eq!(wire.files.len(), 1);
     let f = &wire.files[0];
-    assert_eq!(f.path, "file.rs");
+    assert_eq!(f.path, Path::new("file.rs"));
     assert_eq!(f.counts.mods, 1);
     assert_eq!(f.counts.adds, 0);
     assert_eq!(f.counts.dels, 0);
 }

@@ -3800,9 +3825,9 @@
         .get("test-repo")
         .expect("repo key present")
         .values()
         .next()
-        .expect("rev key present")["foo.rs"];
+        .expect("rev key present")[Path::new("foo.rs")];
     assert_eq!(notes.len(), 2);
 
     let renamed = notes
         .iter()

@@ -3923,4 +3948,302 @@
         !stripped_expanded.contains("    1 ~"),
         "expanded mode must not keep collapsed '~' row:\n{stripped_expanded}"
     );
 }
+
+#[cfg(unix)]
+#[test]
+fn test_cli_non_utf8_paths_direct_diff_pathspec_theme_and_notes() {
+    use std::{ffi::OsStr, os::unix::ffi::OsStrExt};
+
+    let tmp = tempfile::tempdir().unwrap();
+    let old_dir = tmp.path().join(OsStr::from_bytes(b"old_\xfe"));
+    let new_dir = tmp.path().join(OsStr::from_bytes(b"new_\xff"));
+    fs::create_dir_all(&old_dir).unwrap();
+    fs::create_dir_all(&new_dir).unwrap();
+
+    let rel_name = OsStr::from_bytes(b"mod_\xfd.rs");
+    let old_file = old_dir.join(rel_name);
+    let new_file = new_dir.join(rel_name);
+    fs::write(&old_file, "fn old_fn() {}\n").unwrap();
+    fs::write(&new_file, "fn new_fn() {}\n").unwrap();
+
+    // 1. Direct 2-file comparison via free CLI args with non-UTF-8 paths.
+    let out_files = Command::new(env!("CARGO_BIN_EXE_diffuse"))
+        .arg("--json")
+        .arg(&old_file)
+        .arg(&new_file)
+        .output()
+        .unwrap();
+    assert!(
+        out_files.status.success(),
+        "direct non-UTF-8 file diff failed: {}",
+        String::from_utf8_lossy(&out_files.stderr)
+    );
+    let wire_files: diffuse::core::wire::PipelineOutput =
+        serde_json::from_slice(&out_files.stdout).expect("valid JSON");
+    assert_eq!(wire_files.files.len(), 1);
+
+    // 2. Directory comparison with explicit non-UTF-8 pathspec after `--`.
+    let out_dirs = Command::new(env!("CARGO_BIN_EXE_diffuse"))
+        .arg("--json")
+        .arg(&old_dir)
+        .arg(&new_dir)
+        .arg("--")
+        .arg(rel_name)
+        .output()
+        .unwrap();
+    assert!(
+        out_dirs.status.success(),
+        "directory non-UTF-8 pathspec diff failed: {}",
+        String::from_utf8_lossy(&out_dirs.stderr)
+    );
+    let wire_dirs: diffuse::core::wire::PipelineOutput =
+        serde_json::from_slice(&out_dirs.stdout).expect("valid JSON");
+    assert_eq!(wire_dirs.files.len(), 1);
+    assert!(wire_dirs.files[0].path.to_string_lossy().contains("mod_"));
+
+    // 3. Custom theme at non-UTF-8 path + non-UTF-8 --diff and --notes-file.
+    let theme_path = tmp.path().join(OsStr::from_bytes(b"theme_\xfc.toml"));
+    fs::write(&theme_path, "inherits = \"dark\"\nname = \"non-utf8\"\n").unwrap();
+    let patch_path = tmp.path().join(OsStr::from_bytes(b"change_\xfb.patch"));
+    fs::write(
+        &patch_path,
+        "diff --git a/a.rs b/a.rs\n--- a/a.rs\n+++ b/a.rs\n@@ -1 +1 @@\n-old\n+new\n",
+    )
+    .unwrap();
+    let notes_path = tmp.path().join(OsStr::from_bytes(b"notes_\xfa.json"));
+    let out_patch = Command::new(env!("CARGO_BIN_EXE_diffuse"))
+        .arg("-p")
+        .arg("--theme")
+        .arg(&theme_path)
+        .arg("--diff")
+        .arg(&patch_path)
+        .arg("--notes-file")
+        .arg(&notes_path)
+        .output()
+        .unwrap();
+    assert!(
+        out_patch.status.success(),
+        "non-UTF-8 --theme/--diff/--notes-file failed: {}",
+        String::from_utf8_lossy(&out_patch.stderr)
+    );
+    assert!(
+        String::from_utf8_lossy(&out_patch.stderr).is_empty(),
+        "theme at non-UTF-8 path must load without fallback warning, got: {}",
+        String::from_utf8_lossy(&out_patch.stderr)
+    );
+
+    // 4. `diffuse notes add <non-utf8-path>:1` inside a temp dir with non-UTF-8
+    //    notes DB path.
+    let mut target = rel_name.to_os_string();
+    target.push(":1");
+    let out_note = Command::new(env!("CARGO_BIN_EXE_diffuse"))
+        .current_dir(&new_dir)
+        .arg("--notes-file")
+        .arg(&notes_path)
+        .arg("--repo-key")
+        .arg("non-utf8-repo")
+        .arg("notes")
+        .arg("add")
+        .arg(&target)
+        .arg("-m")
+        .arg("check non-utf8 file")
+        .output()
+        .unwrap();
+    assert!(
+        out_note.status.success(),
+        "notes add on non-UTF-8 target failed: {}",
+        String::from_utf8_lossy(&out_note.stderr)
+    );
+    assert!(notes_path.is_file());
+}
+
+#[test]
+fn test_cli_macos_nfd_spaces_colons_and_symlinked_cwd() {
+    let tmp = tempfile::tempdir().unwrap();
+    let old_dir = tmp.path().join("old dir");
+    let new_dir = tmp.path().join("new dir");
+    fs::create_dir_all(&old_dir).unwrap();
+    fs::create_dir_all(&new_dir).unwrap();
+
+    // macOS APFS NFD decomposed filename with spaces
+    let nfd_rel = "caf\u{0065}\u{0301} file.rs";
+    fs::write(old_dir.join(nfd_rel), "fn old() {}\n").unwrap();
+    fs::write(new_dir.join(nfd_rel), "fn new() {}\n").unwrap();
+
+    let out = Command::new(env!("CARGO_BIN_EXE_diffuse"))
+        .arg("--json")
+        .arg(&old_dir)
+        .arg(&new_dir)
+        .arg("--")
+        .arg(nfd_rel)
+        .output()
+        .unwrap();
+    assert!(
+        out.status.success(),
+        "NFD/space directory diff failed: {}",
+        String::from_utf8_lossy(&out.stderr)
+    );
+    let wire: diffuse::core::wire::PipelineOutput =
+        serde_json::from_slice(&out.stdout).expect("valid JSON");
+    assert_eq!(wire.files.len(), 1);
+    assert_eq!(wire.files[0].path, Path::new(nfd_rel));
+
+    // Unix/macOS: filename containing a literal `:` works with both
+    // `<file>:<line>` and `<file> --new <line>`, and running inside a
+    // symlinked repo working directory (simulating macOS `/var` ->
+    // `/private/var`) resolves subdirectory scoping cleanly.
+    #[cfg(unix)]
+    {
+        use std::os::unix::fs::symlink;
+
+        let colon_name = "foo:bar.rs";
+        fs::write(new_dir.join(colon_name), "line 1\nline 2\n").unwrap();
+        let notes_path = tmp.path().join("colon_notes.json");
+        let add_with_flag = Command::new(env!("CARGO_BIN_EXE_diffuse"))
+            .current_dir(&new_dir)
+            .arg("--notes-file")
+            .arg(&notes_path)
+            .arg("--repo-key")
+            .arg("colon-repo")
+            .arg("notes")
+            .arg("add")
+            .arg(colon_name)
+            .arg("--new")
+            .arg("1")
+            .arg("-m")
+            .arg("colon filename with explicit --new")
+            .output()
+            .unwrap();
+        assert!(
+            add_with_flag.status.success(),
+            "notes add on colon filename with --new failed: {}",
+            String::from_utf8_lossy(&add_with_flag.stderr)
+        );
+
+        // Even a file literally named `foo:42` works both with `--new 1`
+        // (unsplit) and with `foo:42:2` (trailing `:line`).
+        let num_colon_name = "foo:42";
+        fs::write(new_dir.join(num_colon_name), "line 1\nline 2\n").unwrap();
+        let add_num_colon_flag = Command::new(env!("CARGO_BIN_EXE_diffuse"))
+            .current_dir(&new_dir)
+            .arg("--notes-file")
+            .arg(&notes_path)
+            .arg("--repo-key")
+            .arg("colon-repo")
+            .arg("notes")
+            .arg("add")
+            .arg(num_colon_name)
+            .arg("--new")
+            .arg("1")
+            .arg("-m")
+            .arg("numeric colon filename with --new")
+            .output()
+            .unwrap();
+        assert!(
+            add_num_colon_flag.status.success(),
+            "notes add on `foo:42` with --new failed: {}",
+            String::from_utf8_lossy(&add_num_colon_flag.stderr)
+        );
+        let add_num_colon_suffix = Command::new(env!("CARGO_BIN_EXE_diffuse"))
+            .current_dir(&new_dir)
+            .arg("--notes-file")
+            .arg(&notes_path)
+            .arg("--repo-key")
+            .arg("colon-repo")
+            .arg("notes")
+            .arg("add")
+            .arg("foo:42:2")
+            .arg("-m")
+            .arg("numeric colon filename with :2")
+            .output()
+            .unwrap();
+        assert!(
+            add_num_colon_suffix.status.success(),
+            "notes add on `foo:42:2` failed: {}",
+            String::from_utf8_lossy(&add_num_colon_suffix.stderr)
+        );
+
+        let real_repo = tmp.path().join("private_repo");
+        let link_repo = tmp.path().join("var_repo");
+        fs::create_dir_all(real_repo.join("sub")).unwrap();
+        let repo = init_repo(&real_repo).unwrap();
+        commit_files(&repo, "init", &[("root.rs", "a\n"), ("sub/mod.rs", "b\n")]).unwrap();
+        fs::write(real_repo.join("root.rs"), "a2\n").unwrap();
+        fs::write(real_repo.join("sub/mod.rs"), "b2\n").unwrap();
+        symlink(&real_repo, &link_repo).unwrap();
+
+        let scoped = Command::new(env!("CARGO_BIN_EXE_diffuse"))
+            .current_dir(link_repo.join("sub"))
+            .arg("--json")
+            .arg("--")
+            .arg("sub/mod.rs")
+            .output()
+            .unwrap();
+        assert!(
+            scoped.status.success(),
+            "symlinked cwd subdir diff failed: {}",
+            String::from_utf8_lossy(&scoped.stderr)
+        );
+        let wire_sub: diffuse::core::wire::PipelineOutput =
+            serde_json::from_slice(&scoped.stdout).expect("valid JSON");
+        assert_eq!(wire_sub.files.len(), 1);
+        assert_eq!(wire_sub.files[0].path, Path::new("sub/mod.rs"));
+
+        // Dynamic pathspec completion inside the symlinked subdir must strip
+        // `sub/` via canonicalized `subdir_prefix_bstring`, offering `mod.rs`
+        // rather than `sub/mod.rs` or `root.rs`.
+        let comp = Command::new(env!("CARGO_BIN_EXE_diffuse"))
+            .arg("--")
+            .arg("diffuse")
+            .arg("--")
+            .arg("m")
+            .current_dir(link_repo.join("sub"))
+            .env("COMPLETE", "bash")
+            .env("_CLAP_COMPLETE_INDEX", "2")
+            .output()
+            .unwrap();
+        assert!(
+            comp.status.success(),
+            "symlinked cwd completion failed: {}",
+            String::from_utf8_lossy(&comp.stderr)
+        );
+        let comp_out = String::from_utf8_lossy(&comp.stdout);
+        assert!(
+            comp_out.contains("mod.rs") && !comp_out.contains("root.rs"),
+            "expected subdir-relative completion `mod.rs`, got: {comp_out:?}"
+        );
+    }
+}
+
+#[cfg(windows)]
+#[test]
+fn test_cli_windows_backslash_pathspec() {
+    let tmp = tempfile::tempdir().unwrap();
+    let old_dir = tmp.path().join("old");
+    let new_dir = tmp.path().join("new");
+    fs::create_dir_all(old_dir.join("sub")).unwrap();
+    fs::create_dir_all(new_dir.join("sub")).unwrap();
+    fs::write(old_dir.join("root.rs"), "a\n").unwrap();
+    fs::write(new_dir.join("root.rs"), "a2\n").unwrap();
+    fs::write(old_dir.join(r"sub\mod.rs"), "b\n").unwrap();
+    fs::write(new_dir.join(r"sub\mod.rs"), "b2\n").unwrap();
+
+    let out = Command::new(env!("CARGO_BIN_EXE_diffuse"))
+        .arg("--json")
+        .arg(&old_dir)
+        .arg(&new_dir)
+        .arg("--")
+        .arg(r"sub\mod.rs")
+        .output()
+        .unwrap();
+    assert!(
+        out.status.success(),
+        "Windows backslash pathspec diff failed: {}",
+        String::from_utf8_lossy(&out.stderr)
+    );
+    let wire: diffuse::core::wire::PipelineOutput =
+        serde_json::from_slice(&out.stdout).expect("valid JSON");
+    assert_eq!(wire.files.len(), 1);
+    assert_eq!(wire.files[0].path, Path::new("sub/mod.rs"));
+}
```

</details>

<details open>
<summary><b>crates/diffuse/tests/golden.rs</b> <code>(140kB +498B: -64 +77)</code></summary>

```diff
@@ -58,13 +58,13 @@
 #[derive(Deserialize, Serialize)]
 #[serde(rename_all = "camelCase")]
 struct Fixture {
     diff: Arc<String>,
-    new_content: HashMap<String, Arc<String>>,
+    new_content: HashMap<PathBuf, Arc<String>>,
     /// The OLD file contents, harvested alongside the diff (the apply-oracle
     /// (PLAN.md §4 Phase 6) uses it to prove `apply(diff, old) == new`
     /// mechanically — the diff is a semantic program, not just a render).
-    old_content: HashMap<String, Arc<String>>,
+    old_content: HashMap<PathBuf, Arc<String>>,
     #[serde(skip)]
     notes_file: Option<PathBuf>,
     #[serde(skip)]
     notes_db: Option<diffuse::core::notes::NotesDB>,

@@ -126,9 +126,9 @@
 
 /// Snapshot keys derived from the parsed diff: `(new_key, old_key)`. The
 /// new side is keyed by the diff's new path, the old side by the rename
 /// source when present — exactly how the harvester keys its content maps.
-fn fixture_snapshot_keys(diff: &str, name: &str) -> Vec<(String, String)> {
+fn fixture_snapshot_keys(diff: &str, name: &str) -> Vec<(PathBuf, PathBuf)> {
     diffuse::core::parse::parse_diff(diff)
         .unwrap_or_else(|e| panic!("failed parsing fixture/diff.patch for {name}: {e}"))
         .into_iter()
         .map(|f| {

@@ -141,15 +141,15 @@
 /// Every file under `fixture/old` and `fixture/new` must be named by the
 /// diff — a stray snapshot would otherwise load silently into nothing.
 fn assert_no_stray_snapshots(
     name: &str,
-    keys: &[(String, String)],
+    keys: &[(PathBuf, PathBuf)],
     old_dir: &Path,
     new_dir: &Path,
 ) {
     use std::collections::HashSet;
-    let expected_old: HashSet<&str> = keys.iter().map(|(_, o)| o.as_str()).collect();
-    let expected_new: HashSet<&str> = keys.iter().map(|(n, _)| n.as_str()).collect();
+    let expected_old: HashSet<&Path> = keys.iter().map(|(_, o)| o.as_path()).collect();
+    let expected_new: HashSet<&Path> = keys.iter().map(|(n, _)| n.as_path()).collect();
     for (dir, expected, side) in [
         (old_dir, &expected_old, "old"),
         (new_dir, &expected_new, "new"),
     ]

@@ -168,12 +168,11 @@
                 let path = entry.path();
                 if path.is_dir() {
                     stack.push(path);
                 } else if let Ok(rel) = path.strip_prefix(dir) {
-                    let rel_str = rel.to_string_lossy();
                     assert!(
-                        expected.contains(rel_str.as_ref()),
-                        "[{name}] stray fixture/{side} snapshot {rel_str:?} is not named by the diff"
+                        expected.contains(rel),
+                        "[{name}] stray fixture/{side} snapshot {rel:?} is not named by the diff"
                     );
                 }
             }
         }

@@ -207,9 +206,9 @@
     let keys = fixture_snapshot_keys(&diff, name);
     assert_no_stray_snapshots(name, &keys, &old_dir, &new_dir);
 
     use rayon::prelude::*;
-    let loaded: Vec<(String, String, Option<String>, Option<String>)> = keys
+    let loaded: Vec<(PathBuf, PathBuf, Option<String>, Option<String>)> = keys
         .into_par_iter()
         .map(|(new_key, old_key)| {
             let new_disk = new_dir.join(&new_key);
             let new_str = if new_disk.is_file() {

@@ -350,10 +349,10 @@
 fn assert_diff_invariants(
     patch: &str,
     out: &PipelineOutput,
     corpus: &str,
-    old_snap: &std::collections::HashMap<String, std::sync::Arc<String>>,
-    new_snap: &std::collections::HashMap<String, std::sync::Arc<String>>,
+    old_snap: &std::collections::HashMap<PathBuf, std::sync::Arc<String>>,
+    new_snap: &std::collections::HashMap<PathBuf, std::sync::Arc<String>>,
 ) {
     use std::collections::HashMap;
 
     // Parse the patch into per-file required changed-line numbers: every

@@ -463,14 +462,14 @@
     for (fi, (freq, of)) in files.iter().zip(out.files.iter()).enumerate() {
         let (path, old_path, req_old, req_new) =
             (&freq.display, &freq.old_path, &freq.req_old, &freq.req_new);
         let old_lines: Option<Vec<&str>> = old_snap
-            .get(old_path.as_str())
-            .or_else(|| old_snap.get(path.as_str()))
+            .get(Path::new(old_path.as_str()))
+            .or_else(|| old_snap.get(Path::new(path.as_str())))
             .map(|c| c.lines().collect());
         let new_lines: Option<Vec<&str>> = new_snap
-            .get(path.as_str())
-            .or_else(|| new_snap.get(old_path.as_str()))
+            .get(Path::new(path.as_str()))
+            .or_else(|| new_snap.get(Path::new(old_path.as_str())))
             .map(|c| c.lines().collect());
         // Record an old-side line, firing on contradictory duplicates
         // (same number, different text — overlapping hunks may repeat a
         // row, but never with different content).

@@ -788,37 +787,38 @@
                     RowKind::Mod => mods += 1,
                     _ => {}
                 }
                 // The line-number rules per kind.
+                let fpath = f.path.display();
                 match r.kind {
                     RowKind::Add => check!(
                         r.new_line.is_some() && r.old_line.is_none(),
                         "{}: add row has newLine {:?} and oldLine {:?}",
-                        f.path,
+                        fpath,
                         r.new_line,
                         r.old_line
                     ),
                     RowKind::Del => check!(
                         r.old_line.is_some() && r.new_line.is_none(),
                         "{}: del row has newLine {:?} and oldLine {:?}",
-                        f.path,
+                        fpath,
                         r.new_line,
                         r.old_line
                     ),
                     RowKind::Mov => {
                         if r.mov_side == Some(MovSide::Src) {
                             check!(
                                 r.old_line.is_some() && r.new_line.is_none(),
                                 "{}: mov src row has newLine {:?} and oldLine {:?}",
-                                f.path,
+                                fpath,
                                 r.new_line,
                                 r.old_line
                             );
                         } else {
                             check!(
                                 r.new_line.is_some() && r.old_line.is_none(),
                                 "{}: mov tgt row has newLine {:?} and oldLine {:?}",
-                                f.path,
+                                fpath,
                                 r.new_line,
                                 r.old_line
                             );
                         }

@@ -826,18 +826,18 @@
                     RowKind::Mod => {
                         check!(
                             r.new_line.is_some() && r.old_line.is_some(),
                             "{}: mod row has newLine {:?} and oldLine {:?}",
-                            f.path,
+                            fpath,
                             r.new_line,
                             r.old_line
                         );
                     }
                     RowKind::Ctx => {
                         check!(
                             r.new_line.is_some() && r.old_line.is_some(),
                             "{}: ctx row has newLine {:?} and oldLine {:?}",
-                            f.path,
+                            fpath,
                             r.new_line,
                             r.old_line
                         );
                     }

@@ -849,18 +849,18 @@
                 for &(s, e) in &spans.add {
                     check!(
                         s <= e && e <= text_chars,
                         "{}: add span {s}..{e} beyond text len {text_chars}",
-                        f.path
+                        fpath
                     );
                 }
                 let ot = r.old_text();
                 let del_chars = char_len(&ot);
                 for &(s, e) in &spans.del {
                     check!(
                         s <= e && e <= del_chars,
                         "{}: del span {s}..{e} beyond oldText len {del_chars}",
-                        f.path
+                        fpath
                     );
                 }
                 // The runs concatenate to the display text; del runs carry
                 // no color (the strike is the renderer's), common/add do.

@@ -870,9 +870,9 @@
                 let expected = display_text_with_profile(&Row::from(r), row_lang_profile(f));
                 check!(
                     concat == expected,
                     "{}:{}: runs concatenate to the display text ({} chars vs {})",
-                    f.path,
+                    fpath,
                     r.new_line.unwrap_or(0),
                     concat.chars().count(),
                     expected.chars().count()
                 );

@@ -891,9 +891,9 @@
                         .collect();
                     check!(
                         kept == r.new_text(),
                         "{}:{}: the strike-removed (forward) render differs from the new line",
-                        f.path,
+                        fpath,
                         r.new_line.unwrap_or(0)
                     );
                 }
                 if r.kind == RowKind::Mod {

@@ -906,9 +906,9 @@
                     let old_text = r.old_text();
                     check!(
                         rev == old_text,
                         "{}:{}: the add-removed (reverse) render differs from the old line. Expected: {:?}, Got: {:?}",
-                        f.path,
+                        fpath,
                         r.old_line.unwrap_or(0),
                         old_text,
                         rev
                     );

@@ -919,16 +919,16 @@
                         // like struck runs); only renderers tell them apart.
                         RunKind::Del | RunKind::MovedSrc => check!(
                             run.color.is_default() && run.sgr.is_none(),
                             "{}: a del run carries no color/sgr",
-                            f.path
+                            fpath
                         ),
                         RunKind::Add | RunKind::Ctx | RunKind::MovedTgt => {
                             if let Some(s) = run.sgr {
                                 check!(
                                     matches!(s, 1 | 3 | 4 | 9 | 14),
                                     "{}: invalid sgr {s} (md emphasis)",
-                                    f.path
+                                    fpath
                                 );
                             }
                         }
                     }

@@ -951,9 +951,9 @@
                             .collect();
                         check!(
                             missing.is_empty(),
                             "{}:{}: moved-out tokens survive nowhere in-hunk: {:?} (run {:?})",
-                            f.path,
+                            fpath,
                             r.old_line.unwrap_or(0),
                             missing,
                             run.text
                         );

@@ -972,9 +972,9 @@
                             .collect();
                         check!(
                             missing.is_empty(),
                             "{}:{}: moved-in tokens come from nowhere in-hunk: {:?} (run {:?})",
-                            f.path,
+                            fpath,
                             r.new_line.unwrap_or(0),
                             missing,
                             run.text
                         );

@@ -983,37 +983,38 @@
                 if r.kind == RowKind::Mod {
                     check!(
                         r.wholesale == is_wholesale_mod(&Row::from(r)),
                         "{}: the wire wholesale flag matches the engine",
-                        f.path
+                        fpath
                     );
                 }
             }
         }
+        let fpath = f.path.display();
         check!(
             f.counts.adds == adds
                 && f.counts.dels == dels
                 && f.counts.mods == mods
                 && f.counts.movs == movs,
             "{}: header counts {:?} != walked adds {adds} dels {dels} mods {mods} movs {movs}",
-            f.path,
+            fpath,
             f.counts
         );
         // The fence regions: sorted, non-overlapping, in the file's bounds,
         // and the language is a known profile or the plain style.
         for (i, fence) in f.fences.iter().enumerate() {
             check!(
                 fence.start <= fence.end && fence.end <= f.new_line_count as u32,
                 "{}: fence {i} out of bounds [{},{}]",
-                f.path,
+                fpath,
                 fence.start,
                 fence.end
             );
             if i > 0 {
                 check!(
                     f.fences[i - 1].end + 1 < fence.start,
                     "{}: fences overlap (region {i})",
-                    f.path
+                    fpath
                 );
             }
             // The lang is the NORMALIZED profile key the engine emits on
             // the wire (e.g. `rs`, `py`, `md` — never a raw doctest tag like

@@ -1023,9 +1024,9 @@
             // empty — a non-empty unknown is a normalization regression.
             assert!(
                 fence.lang.is_empty() || lang_profile(&fence.lang).is_some(),
                 "{}: fence {i} lang `{}` is not a normalized profile key (got a raw doctest tag?)",
-                f.path,
+                fpath,
                 fence.lang
             );
             let _ = &fence.lang;
         }

@@ -1037,18 +1038,18 @@
         if !f.new_content.is_empty() && f.status != "deleted" && f.new_line_count > 0 {
             check!(
                 f.new_content.len() == f.new_line_count,
                 "{}: new_content len {} != new_line_count {}",
-                f.path,
+                fpath,
                 f.new_content.len(),
                 f.new_line_count
             );
         }
         if !f.old_content.is_empty() && f.status != "added" && f.old_line_count > 0 {
             check!(
                 f.old_content.len() == f.old_line_count,
                 "{}: old_content len {} != old_line_count {}",
-                f.path,
+                fpath,
                 f.old_content.len(),
                 f.old_line_count
             );
         }

@@ -1072,9 +1073,9 @@
                             .unwrap_or("");
                         check!(
                             r.new_text() == expected_text,
                             "{}:{}: visible row {} text {:?} != new_content text {:?}",
-                            f.path,
+                            fpath,
                             nl,
                             ri,
                             r.new_text(),
                             expected_text

@@ -1090,9 +1091,9 @@
                         .unwrap_or("");
                     check!(
                         r.old_text() == expected_text,
                         "{}:{}: visible old row {} text {:?} != old_content text {:?}",
-                        f.path,
+                        fpath,
                         ol,
                         ri,
                         r.old_text(),
                         expected_text

@@ -1102,17 +1103,17 @@
                 if r.kind == RowKind::Ctx {
                     check!(
                         r.new_line.is_some() || r.old_line.is_some(),
                         "{}: visible ctx row {} missing line number",
-                        f.path,
+                        fpath,
                         ri
                     );
                     if !r.has_edit_runs() {
                         let concat: String = r.runs.iter().map(|x| x.text.as_str()).collect();
                         check!(
                             concat == r.new_text(),
                             "{}: visible ctx row {} runs concat {:?} != text {:?}",
-                            f.path,
+                            fpath,
                             ri,
                             concat,
                             r.new_text()
                         );

@@ -1576,9 +1577,12 @@
 /// run merging and peer grouping, for review and regression diffing.
 fn render_structure(output: &PipelineOutput) -> String {
     let mut out = String::new();
     for file in &output.files {
-        out.push_str(&format!("=== {} ===\n", file.path));
+        out.push_str(&format!(
+            "=== {} ===\n",
+            diffuse::core::parse::path_display(&file.path)
+        ));
         for hunk in &file.hunks {
             out.push_str(&format!(
                 "@@ -{},{} +{},{} @@\n",
                 hunk.old_start, hunk.old_count, hunk.new_start, hunk.new_count

@@ -2263,10 +2267,11 @@
     for (path, new) in &fixture.new_content {
         let Some(old) = fixture.old_content.get(path) else {
             continue;
         };
-        let slice = file_diff_slice(&fixture.diff, path);
-        assert!(!slice.is_empty(), "{name}: no diff slice for {path}");
+        let path_str = diffuse::core::parse::path_display(path);
+        let slice = file_diff_slice(&fixture.diff, &path_str);
+        assert!(!slice.is_empty(), "{name}: no diff slice for {path_str}");
         let old_vec: Vec<String> = old.split('\n').map(String::from).collect();
         // The validity predicate is apply(resurface(tape), old) == new: a
         // whitespace-insensitive tape suppresses whitespace-only changes
         // (its context rows carry one side's text), so the tape applies

@@ -2285,10 +2290,12 @@
             .collect();
         let applied = apply_hunk_rows(&hunks, &old_vec);
         let expected: Vec<String> = new.split('\n').map(String::from).collect();
         assert_eq!(
-            applied, expected,
-            "[{name}:{path}] apply(resurface(file_diff), old) != new — the fixture's diff is not a valid transformation"
+            applied,
+            expected,
+            "[{name}:{}] apply(resurface(file_diff), old) != new — the fixture's diff is not a valid transformation",
+            path.display()
         );
     }
 
     assert_eq!(

@@ -2316,10 +2323,12 @@
                     &f_reconstructed.hunks
                 };
                 let applied_forward = apply_hunk_rows(hunks, &old_vec);
                 assert_eq!(
-                    applied_forward, expected,
-                    "[{name}:{path}] apply(old, wire.reconstruct()) != new"
+                    applied_forward,
+                    expected,
+                    "[{name}:{}] apply(old, wire.reconstruct()) != new",
+                    path.display()
                 );
             }
 
             if let Some(f_rev_reconstructed) = reconstructed_rev.iter().find(|f| f.path == *path) {

@@ -2329,10 +2338,12 @@
                     &f_rev_reconstructed.hunks
                 };
                 let applied_backward = apply_hunk_rows(hunks_rev, &expected);
                 assert_eq!(
-                    applied_backward, old_vec,
-                    "[{name}:{path}] apply(new, wire.reverse().reconstruct()) != old"
+                    applied_backward,
+                    old_vec,
+                    "[{name}:{}] apply(new, wire.reverse().reconstruct()) != old",
+                    path.display()
                 );
             }
         }
     }

@@ -2446,9 +2457,9 @@
     if !is_golden_initialized() {
         return;
     }
     let (fixture, output) = cached_pipeline_output("scrollbar-grab-drag");
-    let path = "crates/diffuse-tui/src/app/dispatch.rs";
+    let path = Path::new("crates/diffuse-tui/src/app/dispatch.rs");
     let old_str = fixture.old_content.get(path).expect("old content present");
     let old_vec: Vec<String> = old_str.split('\n').map(String::from).collect();
 
     let file = output

@@ -2532,9 +2543,9 @@
         path: &str,
         old_line: Option<u32>,
         new_line: Option<u32>,
     ) -> Option<&'a diffuse::core::wire::OutputRow> {
-        let file = out.files.iter().find(|f| f.path == path)?;
+        let file = out.files.iter().find(|f| f.path == Path::new(path))?;
         file.hunks.iter().flat_map(|h| &h.rows).find(|r| {
             old_line.is_none_or(|ol| r.old_line == Some(ol))
                 && new_line.is_none_or(|nl| r.new_line == Some(nl))
         })

@@ -2673,9 +2684,9 @@
         path: &str,
         old_line: Option<u32>,
         new_line: Option<u32>,
     ) -> Option<&'a diffuse::core::wire::OutputRow> {
-        let file = out.files.iter().find(|f| f.path == path)?;
+        let file = out.files.iter().find(|f| f.path == Path::new(path))?;
         file.hunks.iter().flat_map(|h| &h.rows).find(|r| {
             old_line.is_none_or(|ol| r.old_line == Some(ol))
                 && new_line.is_none_or(|nl| r.new_line == Some(nl))
         })

@@ -2790,9 +2801,9 @@
     if !is_golden_initialized() {
         return;
     }
     let (_, output) = cached_pipeline_output("scrollbar-grab-drag");
-    let path = "crates/diffuse-tui/src/app/dispatch.rs";
+    let path = Path::new("crates/diffuse-tui/src/app/dispatch.rs");
     let file = output
         .files
         .iter()
         .find(|f| f.path == path)

@@ -2830,9 +2841,9 @@
     let (_, output) = cached_pipeline_output("theme-scrollbar-palette");
     let file = output
         .files
         .iter()
-        .find(|f| f.path == "AGENTS.md")
+        .find(|f| f.path == Path::new("AGENTS.md"))
         .expect("AGENTS.md in theme-scrollbar-palette");
     let hunk0 = &file.hunks[0];
 
     // Tight 2x1 formation for the relocated continuation (`old 18..=19` -> `new

@@ -2892,9 +2903,9 @@
     let file = |path: &str| {
         output
             .files
             .iter()
-            .find(|f| f.path == path)
+            .find(|f| f.path == Path::new(path))
             .unwrap_or_else(|| panic!("{path} missing from scrollbar-grab-drag"))
     };
 
     // 1. app.rs: two hunks, each a lone ungrouped field insertion.

@@ -3104,22 +3115,24 @@
     let old_dir = fixture_old_dir(name).expect("ansi-optimizer has fixture/old");
     let new_dir = fixture_new_dir(name).expect("ansi-optimizer has fixture/new");
     for (path, expected) in &fixture.old_content {
         let actual = fs::read_to_string(old_dir.join(path))
-            .unwrap_or_else(|e| panic!("fixture/old/{path} must exist: {e}"));
+            .unwrap_or_else(|e| panic!("fixture/old/{} must exist: {e}", path.display()));
         assert_eq!(
             actual.as_str(),
             expected.as_str(),
-            "fixture/old/{path} matches loaded old_content"
+            "fixture/old/{} matches loaded old_content",
+            path.display()
         );
     }
     for (path, expected) in &fixture.new_content {
         let actual = fs::read_to_string(new_dir.join(path))
-            .unwrap_or_else(|e| panic!("fixture/new/{path} must exist: {e}"));
+            .unwrap_or_else(|e| panic!("fixture/new/{} must exist: {e}", path.display()));
         assert_eq!(
             actual.as_str(),
             expected.as_str(),
-            "fixture/new/{path} matches loaded new_content"
+            "fixture/new/{} matches loaded new_content",
+            path.display()
         );
     }
 }
 

@@ -3335,9 +3348,9 @@
         path: &str,
         old_line: Option<u32>,
         new_line: Option<u32>,
     ) -> Option<&'a OutputRow> {
-        let file = out.files.iter().find(|f| f.path == path)?;
+        let file = out.files.iter().find(|f| f.path == Path::new(path))?;
         file.hunks.iter().flat_map(|h| &h.rows).find(|r| {
             old_line.is_none_or(|ol| r.old_line == Some(ol))
                 && new_line.is_none_or(|nl| r.new_line == Some(nl))
         })

@@ -3451,9 +3464,9 @@
         path: &str,
         old_line: Option<u32>,
         new_line: Option<u32>,
     ) -> Option<&'a OutputRow> {
-        let file = out.files.iter().find(|f| f.path == path)?;
+        let file = out.files.iter().find(|f| f.path == Path::new(path))?;
         file.hunks.iter().flat_map(|h| &h.rows).find(|r| {
             old_line.is_none_or(|ol| r.old_line == Some(ol))
                 && new_line.is_none_or(|nl| r.new_line == Some(nl))
         })

@@ -3705,9 +3718,9 @@
     let (_, out) = cached_pipeline_output("theme-scrollbar-palette");
     let file = out
         .files
         .iter()
-        .find(|f| f.path == "AGENTS.md")
+        .find(|f| f.path == Path::new("AGENTS.md"))
         .expect("AGENTS.md in theme-scrollbar-palette");
     let hunk2 = &file.hunks[2];
 
     // Rewritten step 5 (`old 113..=115` -> `new 117..=120`) must stay cleanly
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/collapse/tests.rs</b> <code>(139kB +18B: -1 +1)</code></summary>

```diff
@@ -2400,9 +2400,9 @@
     let patch = std::fs::read_to_string(&patch_path).ok()?;
     let files = crate::parse::parse_diff(&patch).unwrap();
     let dispatch = files
         .iter()
-        .find(|f| f.path.contains("dispatch.rs"))
+        .find(|f| f.path.to_string_lossy().contains("dispatch.rs"))
         .expect("dispatch.rs must exist");
     Some(dispatch.hunks[1].clone())
 }
 
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/git/blob.rs</b> <code>(1kB +12B: -1 +1)</code></summary>

```diff
@@ -18,9 +18,9 @@
 /// Load a git blob text and byte size.
 pub fn load_git_blob(
     repo_root: &Path,
     ref_str: &str,
-    path: &str,
+    path: impl AsRef<Path>,
 ) -> (Option<String>, Option<usize>) {
     if let Ok(repo) = diffuse_git::Repository::open(repo_root)
         && let Some(blob) = repo.load_blob(ref_str, path)
     {
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/git/load.rs</b> <code>(13kB −127B: -32 +36)</code></summary>

```diff
@@ -1,5 +1,11 @@
-use std::{collections::HashSet, fs, path::Path, sync::Arc};
+use std::{
+    collections::HashSet,
+    ffi::OsString,
+    fs,
+    path::{Path, PathBuf},
+    sync::Arc,
+};
 
 use super::{
     GitFileItem, LoadGitResult, blob::load_git_blob, get_current_branch, is_inside_work_tree,
     load_explicit_unchanged_file, resolve_refs, synthetic_unmodified_diff,

@@ -22,9 +28,9 @@
 #[allow(clippy::too_many_arguments)]
 pub fn load_git_repo_with_notes(
     repo_root: &Path,
     base_args: &[String],
-    paths: &[String],
+    paths: &[OsString],
     staged: bool,
     context: usize,
     notes_db: Option<&crate::notes::NotesDB>,
     repo_key: Option<&str>,

@@ -42,10 +48,10 @@
 #[allow(clippy::too_many_arguments)]
 pub fn load_git_repo_subset_with_notes(
     repo_root: &Path,
     base_args: &[String],
-    paths: &[String],
-    explicit_pathspecs: &[String],
+    paths: &[OsString],
+    explicit_pathspecs: &[OsString],
     staged: bool,
     context: usize,
     notes_db: Option<&crate::notes::NotesDB>,
     repo_key: Option<&str>,

@@ -69,9 +75,9 @@
 #[allow(clippy::too_many_arguments)]
 pub fn load_git_compare_with_notes(
     repo_root: &Path,
     compare: &diffuse_git::GitCompare,
-    paths: &[String],
+    paths: &[OsString],
     context: usize,
     notes_db: Option<&crate::notes::NotesDB>,
     repo_key: Option<&str>,
     rev_key: Option<&str>,

@@ -88,10 +94,10 @@
 #[allow(clippy::too_many_arguments)]
 pub fn load_git_compare_subset_with_notes(
     repo_root: &Path,
     compare: &diffuse_git::GitCompare,
-    paths: &[String],
-    explicit_pathspecs: &[String],
+    paths: &[OsString],
+    explicit_pathspecs: &[OsString],
     context: usize,
     notes_db: Option<&crate::notes::NotesDB>,
     repo_key: Option<&str>,
     rev_key: Option<&str>,

@@ -143,9 +149,9 @@
             no_content: false,
         });
     }
 
-    let mut seen_paths: HashSet<String> = HashSet::with_capacity(files.len());
+    let mut seen_paths: HashSet<PathBuf> = HashSet::with_capacity(files.len());
     for f in &files {
         seen_paths.insert(f.path.clone());
         if let Some(ref old) = f.old_path {
             seen_paths.insert(old.clone());

@@ -246,9 +252,9 @@
 #[inline]
 pub fn load_git_repo(
     repo_root: &Path,
     base_args: &[String],
-    paths: &[String],
+    paths: &[OsString],
     staged: bool,
     context: usize,
 ) -> Result<LoadGitResult, String> {
     load_git_repo_with_notes(

@@ -259,46 +265,44 @@
 /// Load and process the diff for a single file on demand from a git repository.
 #[tracing::instrument(
     level = "debug",
     skip(repo_root, base_args, opts),
-    fields(path, status)
+    fields(path = %path.display(), status)
 )]
 pub fn load_single_file_diff(
     repo_root: &Path,
     base_args: &[String],
-    path: &str,
-    old_path: Option<&str>,
+    path: &Path,
+    old_path: Option<&Path>,
     status: &str,
     context: usize,
     opts: &crate::pipeline::PipelineOptions,
 ) -> Option<crate::wire::OutputFile> {
     if status == "untracked" {
         let abs = repo_root.join(path);
         let content = fs::read_to_string(&abs).ok()?;
-        let line_count = content.lines().count();
-        let mut synthetic_diff = format!(
-            "diff --git a/{path} b/{path}\nuntracked file mode 100644\n--- /dev/null\n+++ b/{path}\n@@ -0,0 +1,{line_count} @@\n"
-        );
-        for line in content.lines() {
-            synthetic_diff.push('+');
-            synthetic_diff.push_str(line);
-            synthetic_diff.push('\n');
-        }
-        let mut parsed = crate::parse::parse_diff(&synthetic_diff)
-            .expect("synthetic untracked diff is hunk-count exact by construction");
-        let mut f = parsed.pop()?;
-        f.status = crate::parse::FileStatus::Untracked;
-        f.new_bytes = Some(content.len());
+        let res = diffuse_git::generate_file_diff(diffuse_git::FileDiffParams {
+            path,
+            old_path: None,
+            old_bytes: None,
+            new_bytes: Some(content.as_bytes()),
+            status: crate::parse::FileStatus::Untracked,
+            old_mode: None,
+            new_mode: Some("100644"),
+            is_binary: false,
+            context: context as u32,
+            mode: diffuse_git::WhitespaceMode::Exact,
+        });
         let mut rendered = crate::pipeline::process_single_diff_file(
-            f,
+            res.file,
             Some(&content),
             None,
-            Some(Arc::new(synthetic_diff)),
+            Some(Arc::new(res.patch)),
             opts,
         );
         rendered.raw_source = Some(crate::wire::RawFileSource::Git {
-            path: path.to_string(),
-            old_path: old_path.map(String::from),
+            path: path.to_path_buf(),
+            old_path: old_path.map(Path::to_path_buf),
             status: status.to_string(),
         });
         return Some(rendered);
     }

@@ -377,10 +381,10 @@
         Some(Arc::new(res.patch)),
         opts,
     );
     rendered.raw_source = Some(crate::wire::RawFileSource::Git {
-        path: path.to_string(),
-        old_path: old_path.map(String::from),
+        path: path.to_path_buf(),
+        old_path: old_path.map(Path::to_path_buf),
         status: status.to_string(),
     });
     Some(rendered)
 }
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/git/mod.rs</b> <code>(7kB +254B: -23 +28)</code></summary>

```diff
@@ -5,12 +5,15 @@
 pub mod stream;
 
 use std::{
     collections::{HashMap, HashSet},
+    ffi::{OsStr, OsString},
     fs,
-    path::Path,
+    path::{Path, PathBuf},
 };
 
+use diffuse_parse::{path_display, path_is_empty};
+
 pub use blob::{load_git_blob, load_git_blobs_batch, load_git_blobs_native};
 pub use diffuse_git::{
     GitCompare, RefPair, Repository, RevisionCandidate, RevisionKind, WhitespaceMode, diff_paths,
     diff_paths_with_pathspecs, diff_repository, generate_file_diff, pathspecs_match,

@@ -44,30 +47,31 @@
 }
 
 /// Bare unified-diff header (no hunks) for a file surfaced solely so review
 /// notes or explicit unmodified pathspecs can be displayed.
-pub(crate) fn synthetic_unmodified_diff(file_path: &str) -> String {
+pub(crate) fn synthetic_unmodified_diff(file_path: &Path) -> String {
     synthetic_unmodified_diff_for_file(file_path, false)
 }
 
 /// Bare unified-diff header for an unmodified file, appending a binary marker
 /// when `is_binary` is true so diff parsers classify the file as binary.
-pub(crate) fn synthetic_unmodified_diff_for_file(file_path: &str, is_binary: bool) -> String {
+pub(crate) fn synthetic_unmodified_diff_for_file(file_path: &Path, is_binary: bool) -> String {
+    let display = path_display(file_path);
     let mut s = format!(
-        "diff --git a/{file_path} b/{file_path}\nunmodified file mode 100644\n--- a/{file_path}\n+++ b/{file_path}\n"
+        "diff --git a/{display} b/{display}\nunmodified file mode 100644\n--- a/{display}\n+++ b/{display}\n"
     );
     if is_binary {
         s.push_str(&format!(
-            "Binary files a/{file_path} and b/{file_path} differ\n"
+            "Binary files a/{display} and b/{display} differ\n"
         ));
     }
     s
 }
 
 /// Resolved snapshot of an explicitly named pathspec that exists in the active
 /// target without any diff changes.
 pub(crate) struct ExplicitUnmodifiedFile {
-    pub path: String,
+    pub path: PathBuf,
     pub content: Option<String>,
     pub byte_len: usize,
     pub is_binary: bool,
 }

@@ -79,11 +83,11 @@
     repo_root: &Path,
     git_repo: &diffuse_git::Repository,
     refs: &RefPair,
     staged: bool,
-    raw_pathspec: &str,
-    active_filter_paths: &[String],
-    seen_paths: &HashSet<String>,
+    raw_pathspec: &OsStr,
+    active_filter_paths: &[OsString],
+    seen_paths: &HashSet<PathBuf>,
 ) -> Option<ExplicitUnmodifiedFile> {
     if diffuse_parse::pathspec::pathspec_is_exclude(raw_pathspec)
         || diffuse_parse::pathspec::pathspec_has_dir_suffix(raw_pathspec)
         || diffuse_parse::pathspec::pathspec_is_glob(raw_pathspec)

@@ -91,18 +95,19 @@
         return None;
     }
 
     let clean = diffuse_parse::pathspec::pathspec_clean(raw_pathspec);
-    if clean.is_empty() || clean == "." {
+    if path_is_empty(&clean) || clean == Path::new(".") {
         return None;
     }
 
     let work_dir = git_repo.work_dir().unwrap_or(repo_root);
     let mut candidate_paths = vec![clean.clone()];
-    if let Some(prefix) = diffuse_git::path::subdir_prefix(work_dir, repo_root)
-        && !clean.starts_with(&prefix)
-    {
-        candidate_paths.push(format!("{prefix}{clean}"));
+    if let Some(prefix_bstr) = diffuse_git::path::subdir_prefix_bstring(work_dir, repo_root) {
+        let prefix = diffuse_git::path::bstr_to_path_buf(prefix_bstr.as_ref());
+        if !clean.starts_with(&prefix) {
+            candidate_paths.push(prefix.join(&clean));
+        }
     }
 
     for candidate in candidate_paths {
         if seen_paths.contains(&candidate) || !pathspecs_match(&candidate, active_filter_paths) {

@@ -121,9 +126,9 @@
     work_dir: &Path,
     git_repo: &diffuse_git::Repository,
     refs: &RefPair,
     staged: bool,
-    path: &str,
+    path: &Path,
 ) -> Option<ExplicitUnmodifiedFile> {
     if staged {
         let blob = git_repo
             .load_blob("", path)

@@ -146,21 +151,21 @@
     let is_binary =
         diffuse_git::status::is_binary_buf(&bytes) || git_repo.is_path_binary(path, &bytes);
     let content = (!is_binary).then(|| String::from_utf8_lossy(&bytes).into_owned());
     Some(ExplicitUnmodifiedFile {
-        path: path.to_string(),
+        path: path.to_path_buf(),
         content,
         byte_len,
         is_binary,
     })
 }
 
-fn blob_to_unmodified_file(path: &str, blob: diffuse_git::GitBlob) -> ExplicitUnmodifiedFile {
+fn blob_to_unmodified_file(path: &Path, blob: diffuse_git::GitBlob) -> ExplicitUnmodifiedFile {
     let byte_len = blob.data.len();
     let is_binary = blob.is_binary || diffuse_git::status::is_binary_buf(&blob.data);
     let content = (!is_binary).then(|| String::from_utf8_lossy(&blob.data).into_owned());
     ExplicitUnmodifiedFile {
-        path: path.to_string(),
+        path: path.to_path_buf(),
         content,
         byte_len,
         is_binary,
     }

@@ -190,23 +195,23 @@
 }
 
 #[derive(Debug, Clone)]
 pub struct GitFileItem {
-    pub path: String,
+    pub path: PathBuf,
     pub status: String,
-    pub old_path: Option<String>,
+    pub old_path: Option<PathBuf>,
     pub new_content: Option<String>,
     pub old_content: Option<String>,
     pub no_content: bool,
 }
 
 #[derive(Debug)]
 pub struct LoadGitResult {
     pub diff: String,
-    pub new_content: HashMap<String, String>,
-    pub old_content: HashMap<String, String>,
+    pub new_content: HashMap<PathBuf, String>,
+    pub old_content: HashMap<PathBuf, String>,
     pub branch: String,
-    pub untracked_skipped: Vec<String>,
+    pub untracked_skipped: Vec<PathBuf>,
     pub commit_range: Option<String>,
 }
 
 #[cfg(test)]
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/git/stream.rs</b> <code>(9kB +54B: -4 +10)</code></summary>

```diff
@@ -1,5 +1,11 @@
-use std::{collections::HashSet, fs, path::Path, sync::Arc};
+use std::{
+    collections::HashSet,
+    ffi::OsString,
+    fs,
+    path::{Path, PathBuf},
+    sync::Arc,
+};
 
 use super::{
     blob::load_git_blob, get_current_branch, is_inside_work_tree, load_explicit_unchanged_file,
     synthetic_unmodified_diff, synthetic_unmodified_diff_for_file,

@@ -22,9 +28,9 @@
 )]
 pub fn stream_git_repo_to_producer(
     repo_root: &Path,
     base_args: &[String],
-    paths: &[String],
+    paths: &[OsString],
     staged: bool,
     context: usize,
     producer: crate::streaming::StreamingProducer,
     meta_tx: &std::sync::mpsc::Sender<Result<crate::streaming::GitRepoMeta, String>>,

@@ -53,9 +59,9 @@
 )]
 pub fn stream_git_compare_to_producer(
     repo_root: &Path,
     compare: &diffuse_git::GitCompare,
-    paths: &[String],
+    paths: &[OsString],
     context: usize,
     producer: crate::streaming::StreamingProducer,
     meta_tx: &std::sync::mpsc::Sender<Result<crate::streaming::GitRepoMeta, String>>,
     notes_db: Option<&crate::notes::NotesDB>,

@@ -73,9 +79,9 @@
 
     let branch = get_current_branch(repo_root);
     tracing::info!(branch = %branch, "Streaming git repository diff");
 
-    let mut seen_paths: HashSet<String> = HashSet::new();
+    let mut seen_paths: HashSet<PathBuf> = HashSet::new();
     let refs = compare.to_ref_pair();
     let staged = compare.is_staged();
 
     let git_repo = match diffuse_git::Repository::open(repo_root)
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/git/tests.rs</b> <code>(19kB +480B: -21 +52)</code></summary>

```diff
@@ -56,9 +56,10 @@
         !res.diff.contains("bogus_untracked.txt"),
         "fixed commit range must not include untracked files in diff"
     );
     assert!(
-        !res.new_content.contains_key("bogus_untracked.txt"),
+        !res.new_content
+            .contains_key(Path::new("bogus_untracked.txt")),
         "fixed commit range must not include untracked files in new_content"
     );
 
     // Also verify via the streaming path

@@ -80,9 +81,11 @@
         None,
     );
     let files: Vec<_> = consumer.collect();
     assert!(
-        files.iter().all(|f| f.path != "bogus_untracked.txt"),
+        files
+            .iter()
+            .all(|f| f.path != Path::new("bogus_untracked.txt")),
         "streaming: fixed commit range must not include untracked files"
     );
 
     // Clean up

@@ -105,9 +108,9 @@
         res.diff.contains("untracked.rs"),
         "diff must contain synthetic diff for untracked.rs"
     );
     assert!(
-        res.new_content.contains_key("untracked.rs"),
+        res.new_content.contains_key(Path::new("untracked.rs")),
         "new_content must contain untracked.rs"
     );
 
     let out = crate::pipeline::run_pipeline_full(

@@ -118,9 +121,9 @@
     );
     let untracked_file = out
         .files
         .iter()
-        .find(|f| f.path == "untracked.rs")
+        .find(|f| f.path == Path::new("untracked.rs"))
         .expect("untracked.rs must be in pipeline output");
     assert_eq!(untracked_file.status, "untracked");
     assert!(!untracked_file.hunks.is_empty());
     assert_eq!(untracked_file.hunks[0].rows.len(), 1);

@@ -216,12 +219,15 @@
 
     // 1. Test load_git_repo
     let res = load_git_repo(dir, &[], &[], false, 4).unwrap();
     assert!(
-        res.old_content.contains_key("doc.md"),
+        res.old_content.contains_key(Path::new("doc.md")),
         "old_content must be fetched even when diff has 0 deletions"
     );
-    assert_eq!(res.old_content.get("doc.md").unwrap(), initial_content);
+    assert_eq!(
+        res.old_content.get(Path::new("doc.md")).unwrap(),
+        initial_content
+    );
 
     // 2. Test stream_git_repo_to_producer
     let (producer, consumer) = crate::streaming::spawn_streaming_pipeline(
         Some(1),

@@ -331,9 +337,11 @@
         !res_staged.diff.contains("untracked.rs"),
         "staged diff must NOT contain untracked.rs"
     );
     assert!(
-        !res_staged.new_content.contains_key("untracked.rs"),
+        !res_staged
+            .new_content
+            .contains_key(Path::new("untracked.rs")),
         "staged new_content must NOT contain untracked.rs"
     );
     assert!(
         res_staged.diff.contains("tracked.rs"),

@@ -346,9 +354,11 @@
         res_unstaged.diff.contains("untracked.rs"),
         "unstaged diff must contain untracked.rs"
     );
     assert!(
-        res_unstaged.new_content.contains_key("untracked.rs"),
+        res_unstaged
+            .new_content
+            .contains_key(Path::new("untracked.rs")),
         "unstaged new_content must contain untracked.rs"
     );
 }
 

@@ -403,9 +413,9 @@
         res.diff.contains("untouched.rs"),
         "diff must contain unmodified untouched.rs"
     );
     assert!(
-        !res.new_content.contains_key("untouched.rs"),
+        !res.new_content.contains_key(Path::new("untouched.rs")),
         "unanchored note must not load untouched.rs content"
     );
 
     let out = crate::pipeline::run_pipeline_full(

@@ -421,9 +431,9 @@
     assert_eq!(out.files.len(), 2, "expected modified.rs and untouched.rs");
     let untouched = out
         .files
         .iter()
-        .find(|f| f.path == "untouched.rs")
+        .find(|f| f.path == Path::new("untouched.rs"))
         .expect("untouched.rs present");
     assert_eq!(untouched.status, "unmodified");
     assert_eq!(untouched.counts.adds, 0);
     assert_eq!(untouched.counts.dels, 0);

@@ -455,10 +465,16 @@
     assert!(
         res.diff.contains("+++ b/f.rs"),
         "a whitespace-only change must stay visible in the loaded diff"
     );
-    assert!(res.old_content.contains_key("f.rs"), "old snapshot loaded");
-    assert!(res.new_content.contains_key("f.rs"), "new snapshot loaded");
+    assert!(
+        res.old_content.contains_key(Path::new("f.rs")),
+        "old snapshot loaded"
+    );
+    assert!(
+        res.new_content.contains_key(Path::new("f.rs")),
+        "new snapshot loaded"
+    );
 
     let out = crate::pipeline::run_pipeline_full(
         res.diff,
         Some(res.new_content),

@@ -467,9 +483,9 @@
     );
     let rows: Vec<&crate::wire::OutputRow> = out
         .files
         .iter()
-        .filter(|f| f.path == "f.rs")
+        .filter(|f| f.path == Path::new("f.rs"))
         .flat_map(|f| f.hunks.iter())
         .flat_map(|h| h.rows.iter())
         .collect();
     assert!(

@@ -490,9 +506,9 @@
 
     let rendered = load_single_file_diff(
         dir,
         &[],
-        "f.rs",
+        Path::new("f.rs"),
         None,
         "modified",
         6,
         &crate::pipeline::PipelineOptions::default(),

@@ -547,27 +563,42 @@
         "sub",
         "does_not_exist.rs",
     ] {
         assert!(
-            load_explicit_unchanged_file(dir, &git_repo, &refs, false, pat, &[], &seen).is_none(),
+            load_explicit_unchanged_file(dir, &git_repo, &refs, false, OsStr::new(pat), &[], &seen)
+                .is_none(),
             "pattern `{pat}` must not resolve as an explicit unmodified file"
         );
     }
 
     // Binary file resolves with `is_binary = true` and `content = None`.
-    let bin =
-        load_explicit_unchanged_file(dir, &git_repo, &refs, false, "./sub/data.bin", &[], &seen)
-            .expect("binary file must resolve");
-    assert_eq!(bin.path, "sub/data.bin");
+    let bin = load_explicit_unchanged_file(
+        dir,
+        &git_repo,
+        &refs,
+        false,
+        OsStr::new("./sub/data.bin"),
+        &[],
+        &seen,
+    )
+    .expect("binary file must resolve");
+    assert_eq!(bin.path, Path::new("sub/data.bin"));
     assert!(bin.is_binary);
     assert!(bin.content.is_none());
     assert_eq!(bin.byte_len, 6);
 
     // Subdirectory CWD resolves repo-relative path automatically.
     let sub_cwd = dir.join("sub");
-    let from_sub =
-        load_explicit_unchanged_file(&sub_cwd, &git_repo, &refs, false, "text.rs", &[], &seen)
-            .expect("file relative to subdir CWD must resolve");
-    assert_eq!(from_sub.path, "sub/text.rs");
+    let from_sub = load_explicit_unchanged_file(
+        &sub_cwd,
+        &git_repo,
+        &refs,
+        false,
+        OsStr::new("text.rs"),
+        &[],
+        &seen,
+    )
+    .expect("file relative to subdir CWD must resolve");
+    assert_eq!(from_sub.path, Path::new("sub/text.rs"));
     assert!(!from_sub.is_binary);
     assert_eq!(from_sub.content.as_deref(), Some("fn hi() {}\n"));
 }
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/notes/note.rs</b> <code>(9kB +81B: -3 +5)</code></summary>

```diff
@@ -1,11 +1,12 @@
 //! Review note domain model, location, and lifecycle status.
 
-use std::{borrow::Cow, num::NonZeroU32};
+use std::{borrow::Cow, num::NonZeroU32, path::PathBuf};
 
 use serde::{Deserialize, Serialize};
 
 use super::anchor::{DiffCoord, LineHash};
+use crate::parse::serde_path;
 
 /// Line number, 1-indexed, optional.
 pub type LineNum = Option<std::num::NonZeroU32>;
 

@@ -158,9 +159,10 @@
 #[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
 #[serde(rename_all = "camelCase")]
 pub struct ReviewNote {
     pub id: String,
-    pub file: String,
+    #[serde(with = "serde_path")]
+    pub file: PathBuf,
     pub location: NoteLocation,
     pub text: String,
     pub created_at: u64,
     #[serde(default, skip_serializing_if = "Option::is_none")]

@@ -178,9 +180,9 @@
 impl Default for ReviewNote {
     fn default() -> Self {
         Self {
             id: String::new(),
-            file: String::new(),
+            file: PathBuf::new(),
             location: NoteLocation::default(),
             text: String::new(),
             created_at: 0,
             content_hash: None,
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/notes/store.rs</b> <code>(18kB +2kB: -24 +85)</code></summary>

```diff
@@ -1,12 +1,60 @@
 //! Notes database persistence, query engine, and in-memory mutation operations.
 
-use std::{collections::HashMap, fs, io, path::Path};
+use std::{
+    collections::HashMap,
+    fs, io,
+    path::{Path, PathBuf},
+};
+
+use serde::Serialize;
 
 use super::note::{NoteLocation, NoteStatus, ReviewNote, reply_to_note_text};
+use crate::parse::path_display;
 
 /// The notes database: repo_key -> rev_key -> file_path -> list of notes.
-pub type NotesDB = HashMap<String, HashMap<String, HashMap<String, Vec<ReviewNote>>>>;
+pub type NotesDB = HashMap<String, HashMap<String, HashMap<PathBuf, Vec<ReviewNote>>>>;
+
+/// Lossy-safe serializer for the innermost `PathBuf -> Vec<ReviewNote>` map so
+/// non-UTF-8 file keys degrade cleanly instead of failing JSON serialization.
+struct SerializableFileMap<'a>(&'a HashMap<PathBuf, Vec<ReviewNote>>);
+
+impl Serialize for SerializableFileMap<'_> {
+    fn serialize<S: serde::Serializer>(&self, serializer: S) -> Result<S::Ok, S::Error> {
+        use serde::ser::SerializeMap;
+        let mut map = serializer.serialize_map(Some(self.0.len()))?;
+        for (path, notes) in self.0 {
+            map.serialize_entry(path_display(path).as_ref(), notes)?;
+        }
+        map.end()
+    }
+}
+
+struct SerializableRevMap<'a>(&'a HashMap<String, HashMap<PathBuf, Vec<ReviewNote>>>);
+
+impl Serialize for SerializableRevMap<'_> {
+    fn serialize<S: serde::Serializer>(&self, serializer: S) -> Result<S::Ok, S::Error> {
+        use serde::ser::SerializeMap;
+        let mut map = serializer.serialize_map(Some(self.0.len()))?;
+        for (rev, files) in self.0 {
+            map.serialize_entry(rev, &SerializableFileMap(files))?;
+        }
+        map.end()
+    }
+}
+
+struct SerializableNotesDB<'a>(&'a NotesDB);
+
+impl Serialize for SerializableNotesDB<'_> {
+    fn serialize<S: serde::Serializer>(&self, serializer: S) -> Result<S::Ok, S::Error> {
+        use serde::ser::SerializeMap;
+        let mut map = serializer.serialize_map(Some(self.0.len()))?;
+        for (repo, revs) in self.0 {
+            map.serialize_entry(repo, &SerializableRevMap(revs))?;
+        }
+        map.end()
+    }
+}
 
 /// Load notes from disk. Returns an empty DB if the file does not exist or
 /// fails to parse.
 pub fn load_notes(path: &Path) -> NotesDB {

@@ -20,9 +68,9 @@
 pub fn save_notes(path: &Path, db: &NotesDB) -> io::Result<()> {
     if let Some(parent) = path.parent() {
         fs::create_dir_all(parent)?;
     }
-    let raw = serde_json::to_string_pretty(db)?;
+    let raw = serde_json::to_string_pretty(&SerializableNotesDB(db))?;
     fs::write(path, raw)
 }
 
 /// Check if a commit or range specification matches a candidate hash/range from

@@ -54,10 +102,11 @@
 pub fn notes_for_file<'a>(
     db: &'a NotesDB,
     repo_key: &str,
     rev_key: &str,
-    file: &str,
+    file: impl AsRef<Path>,
 ) -> impl Iterator<Item = &'a ReviewNote> {
+    let file = file.as_ref();
     db.get(repo_key)
         .and_then(|rev_map| rev_map.get(rev_key))
         .and_then(|file_map| file_map.get(file))
         .into_iter()

@@ -74,10 +123,11 @@
 pub fn query_notes_for_file<'a>(
     db: &'a NotesDB,
     repo_key: Option<&str>,
     rev_key: Option<&str>,
-    file: &str,
+    file: impl AsRef<Path>,
 ) -> Vec<&'a ReviewNote> {
+    let file = file.as_ref();
     let Some(repo_k) = repo_key else {
         return Vec::new();
     };
     let Some(rev_map) = db.get(repo_k) else {

@@ -90,9 +140,9 @@
             && !notes.is_empty()
         {
             return notes.iter().collect();
         }
-        let mut matched: Vec<(&String, &HashMap<String, Vec<ReviewNote>>)> = rev_map
+        let mut matched: Vec<(&String, &HashMap<PathBuf, Vec<ReviewNote>>)> = rev_map
             .iter()
             .filter(|(k, _)| commit_spec_matches(target_rev, k))
             .collect();
         matched.sort_by(|a, b| a.0.cmp(b.0));

@@ -125,9 +175,9 @@
 pub fn note_files_for_repo(
     db: &NotesDB,
     repo_key: Option<&str>,
     rev_key: Option<&str>,
-) -> Vec<String> {
+) -> Vec<PathBuf> {
     let Some(repo_k) = repo_key else {
         return Vec::new();
     };
     let Some(rev_map) = db.get(repo_k) else {

@@ -161,9 +211,9 @@
             }
         }
     }
 
-    let mut sorted: Vec<String> = files.into_iter().collect();
+    let mut sorted: Vec<PathBuf> = files.into_iter().collect();
     sorted.sort();
     sorted
 }
 

@@ -214,12 +264,13 @@
 pub fn remove_notes_in_range(
     db: &mut NotesDB,
     repo_key: &str,
     rev_key: &str,
-    file: &str,
+    file: impl AsRef<Path>,
     start: u32,
     end: u32,
 ) -> usize {
+    let file = file.as_ref();
     let Some(rev_map) = db.get_mut(repo_key) else {
         return 0;
     };
     let Some(file_map) = rev_map.get_mut(rev_key) else {

@@ -262,9 +313,15 @@
 }
 
 /// Remove all file-level notes for a file (notes whose location is
 /// [`NoteLocation::File`]). Returns the number of removed notes.
-pub fn remove_file_notes(db: &mut NotesDB, repo_key: &str, rev_key: &str, file: &str) -> usize {
+pub fn remove_file_notes(
+    db: &mut NotesDB,
+    repo_key: &str,
+    rev_key: &str,
+    file: impl AsRef<Path>,
+) -> usize {
+    let file = file.as_ref();
     let Some(rev_map) = db.get_mut(repo_key) else {
         return 0;
     };
     let Some(file_map) = rev_map.get_mut(rev_key) else {

@@ -290,11 +347,12 @@
 pub fn remove_note_by_id(
     db: &mut NotesDB,
     repo_key: &str,
     rev_key: &str,
-    file: &str,
+    file: impl AsRef<Path>,
     note_id: &str,
 ) -> bool {
+    let file = file.as_ref();
     let Some(rev_map) = db.get_mut(repo_key) else {
         return false;
     };
     let Some(file_map) = rev_map.get_mut(rev_key) else {

@@ -321,12 +379,13 @@
 pub fn update_note_text(
     db: &mut NotesDB,
     repo_key: &str,
     rev_key: &str,
-    file: &str,
+    file: impl AsRef<Path>,
     note_id: &str,
     new_text: String,
 ) -> bool {
+    let file = file.as_ref();
     let Some(rev_map) = db.get_mut(repo_key) else {
         return false;
     };
     let Some(file_map) = rev_map.get_mut(rev_key) else {

@@ -348,12 +407,13 @@
 pub fn set_note_status_by_id(
     db: &mut NotesDB,
     repo_key: &str,
     rev_key: &str,
-    file: &str,
+    file: impl AsRef<Path>,
     note_id: &str,
     status: NoteStatus,
 ) -> bool {
+    let file = file.as_ref();
     let Some(rev_map) = db.get_mut(repo_key) else {
         return false;
     };
     let Some(file_map) = rev_map.get_mut(rev_key) else {

@@ -375,9 +435,9 @@
 pub fn resolve_note_by_id(
     db: &mut NotesDB,
     repo_key: &str,
     rev_key: &str,
-    file: &str,
+    file: impl AsRef<Path>,
     note_id: &str,
 ) -> bool {
     set_note_status_by_id(db, repo_key, rev_key, file, note_id, NoteStatus::Resolved)
 }

@@ -387,9 +447,9 @@
 pub fn reopen_note_by_id(
     db: &mut NotesDB,
     repo_key: &str,
     rev_key: &str,
-    file: &str,
+    file: impl AsRef<Path>,
     note_id: &str,
 ) -> bool {
     set_note_status_by_id(db, repo_key, rev_key, file, note_id, NoteStatus::Open)
 }

@@ -399,9 +459,9 @@
 pub fn open_note_by_id(
     db: &mut NotesDB,
     repo_key: &str,
     rev_key: &str,
-    file: &str,
+    file: impl AsRef<Path>,
     note_id: &str,
 ) -> bool {
     reopen_note_by_id(db, repo_key, rev_key, file, note_id)
 }

@@ -411,13 +471,14 @@
 pub fn reply_to_note_by_id(
     db: &mut NotesDB,
     repo_key: &str,
     rev_key: &str,
-    file: &str,
+    file: impl AsRef<Path>,
     note_id: &str,
     reply: &str,
     status: Option<NoteStatus>,
 ) -> bool {
+    let file = file.as_ref();
     let Some(rev_map) = db.get_mut(repo_key) else {
         return false;
     };
     let Some(file_map) = rev_map.get_mut(rev_key) else {

@@ -441,14 +502,14 @@
 pub fn find_note_by_id<'a>(
     db: &'a NotesDB,
     repo_key: &str,
     note_id: &str,
-) -> Option<(&'a str, &'a str, &'a ReviewNote)> {
+) -> Option<(&'a str, &'a Path, &'a ReviewNote)> {
     let rev_map = db.get(repo_key)?;
     for (rev, file_map) in rev_map {
         for (file, notes) in file_map {
             if let Some(note) = notes.iter().find(|n| n.id == note_id) {
-                return Some((rev.as_str(), file.as_str(), note));
+                return Some((rev.as_str(), file.as_path(), note));
             }
         }
     }
     None

@@ -483,25 +544,25 @@
 pub fn find_note_in_repo<'a>(
     db: &'a NotesDB,
     repo_key: &str,
     id_or_prefix: &str,
-) -> Option<(&'a str, &'a str, &'a ReviewNote)> {
+) -> Option<(&'a str, &'a Path, &'a ReviewNote)> {
     let rev_map = db.get(repo_key)?;
 
     // 1. Exact ID match pass
     for (rev, file_map) in rev_map {
         for (file, notes) in file_map {
             if let Some(note) = notes.iter().find(|n| n.id == id_or_prefix) {
-                return Some((rev.as_str(), file.as_str(), note));
+                return Some((rev.as_str(), file.as_path(), note));
             }
         }
     }
 
     // 2. Prefix match pass
     for (rev, file_map) in rev_map {
         for (file, notes) in file_map {
             if let Some(note) = notes.iter().find(|n| n.id.starts_with(id_or_prefix)) {
-                return Some((rev.as_str(), file.as_str(), note));
+                return Some((rev.as_str(), file.as_path(), note));
             }
         }
     }
 

@@ -518,9 +579,9 @@
 where
     F: FnMut(&mut ReviewNote),
 {
     let found = find_note_in_repo(db, repo_key, id_or_prefix)
-        .map(|(rev, file, note)| (rev.to_string(), file.to_string(), note.id.clone()));
+        .map(|(rev, file, note)| (rev.to_string(), file.to_path_buf(), note.id.clone()));
 
     if let Some((rev, file, note_id)) = found
         && let Some(rev_map) = db.get_mut(repo_key)
         && let Some(file_map) = rev_map.get_mut(&rev)

@@ -535,9 +596,9 @@
 
 /// Delete a note by ID (or prefix) strictly within `repo_key`.
 pub fn delete_note_in_repo(db: &mut NotesDB, repo_key: &str, id_or_prefix: &str) -> bool {
     let found = find_note_in_repo(db, repo_key, id_or_prefix)
-        .map(|(rev, file, note)| (rev.to_string(), file.to_string(), note.id.clone()));
+        .map(|(rev, file, note)| (rev.to_string(), file.to_path_buf(), note.id.clone()));
 
     if let Some((rev, file, note_id)) = found
         && let Some(rev_map) = db.get_mut(repo_key)
         && let Some(file_map) = rev_map.get_mut(&rev)
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/parse/tests.rs</b> <code>(10kB +226B: -18 +20)</code></summary>

```diff
@@ -1,6 +1,8 @@
 //! Unit tests for diff parsing and line number reconstruction.
 
+use std::path::Path;
+
 use super::*;
 const DIFF: &str = "diff --git a/src/a.rs b/src/a.rs
 index 111..222 100644
 --- a/src/a.rs

@@ -41,9 +43,9 @@
 fn parse_diff_multi_file_new_deleted_rename() {
     let files = parse_diff(DIFF).unwrap();
     assert_eq!(files.len(), 4, "expected 4 files");
     let a = &files[0];
-    assert_eq!(a.path, "src/a.rs");
+    assert_eq!(a.path, Path::new("src/a.rs"));
     assert_eq!(a.status, FileStatus::Modified, "file 0 modified");
     assert_eq!(a.hunks.len(), 1, "file 0 one hunk");
     assert_eq!(
         a.hunks[0]

@@ -79,12 +81,12 @@
     assert_eq!(files[2].status, FileStatus::Deleted, "old.txt deleted");
     assert_eq!(files[3].status, FileStatus::Renamed);
     assert_eq!(
         files[3].old_path.as_deref(),
-        Some("old_renamed.rs"),
+        Some(Path::new("old_renamed.rs")),
         "rename from"
     );
-    assert_eq!(files[3].path, "new_renamed.rs", "rename to");
+    assert_eq!(files[3].path, Path::new("new_renamed.rs"), "rename to");
 }
 
 #[test]
 fn parse_diff_pure_rename_zero_hunks() {

@@ -95,10 +97,10 @@
 ";
     let files = parse_diff(diff).unwrap();
     assert_eq!(files.len(), 1);
     assert_eq!(files[0].status, FileStatus::Renamed);
-    assert_eq!(files[0].old_path.as_deref(), Some("src/old.rs"));
-    assert_eq!(files[0].path, "src/new.rs");
+    assert_eq!(files[0].old_path.as_deref(), Some(Path::new("src/old.rs")));
+    assert_eq!(files[0].path, Path::new("src/new.rs"));
     assert!(files[0].hunks.is_empty());
 }
 
 #[test]

@@ -113,9 +115,9 @@
 +++ b/f.rs
 ";
     let files = parse_diff(diff).unwrap();
     assert_eq!(files.len(), 1);
-    assert_eq!(files[0].path, "f.rs");
+    assert_eq!(files[0].path, Path::new("f.rs"));
     assert!(files[0].hunks.is_empty());
 }
 
 #[test]

@@ -134,9 +136,9 @@
         assert_eq!(
             rev.reverse(),
             *f,
             "DiffFile reverse is an involution for {}",
-            f.path
+            f.path.display()
         );
         for h in &f.hunks {
             let h_rev = h.clone().reverse();
             assert_eq!(h_rev.reverse(), *h, "Hunk reverse is an involution");

@@ -221,10 +223,10 @@
 +New Line
 ";
     let files = parse_diff(diff).unwrap();
     assert_eq!(files.len(), 1);
-    assert_eq!(files[0].path, "plan/Ratatui Migration.md");
-    assert!(!files[0].path.ends_with('\t'));
+    assert_eq!(files[0].path, Path::new("plan/Ratatui Migration.md"));
+    assert!(!files[0].path.to_string_lossy().ends_with('\t'));
 }
 
 #[test]
 fn test_parse_diff_quoted_paths_with_trailing_spaces_and_tabs() {

@@ -242,10 +244,10 @@
 +new
 ";
     let files = parse_diff(diff).unwrap();
     assert_eq!(files.len(), 2);
-    assert_eq!(files[0].path, "file with space ");
-    assert_eq!(files[1].path, "file\twith\ttab");
+    assert_eq!(files[0].path, Path::new("file with space "));
+    assert_eq!(files[1].path, Path::new("file\twith\ttab"));
 }
 
 #[test]
 fn test_parse_diff_mode_change_only() {

@@ -254,9 +256,9 @@
 new mode 100755
 ";
     let files = parse_diff(diff).unwrap();
     assert_eq!(files.len(), 1);
-    assert_eq!(files[0].path, "script.sh");
+    assert_eq!(files[0].path, Path::new("script.sh"));
     assert_eq!(files[0].old_mode.as_deref(), Some("100644"));
     assert_eq!(files[0].new_mode.as_deref(), Some("100755"));
     assert_eq!(files[0].status, FileStatus::ModeChanged);
     assert!(files[0].hunks.is_empty());

@@ -272,10 +274,10 @@
 rename to new.sh
 ";
     let files = parse_diff(diff).unwrap();
     assert_eq!(files.len(), 1);
-    assert_eq!(files[0].path, "new.sh");
-    assert_eq!(files[0].old_path.as_deref(), Some("old.sh"));
+    assert_eq!(files[0].path, Path::new("new.sh"));
+    assert_eq!(files[0].old_path.as_deref(), Some(Path::new("old.sh")));
     assert_eq!(files[0].old_mode.as_deref(), Some("100644"));
     assert_eq!(files[0].new_mode.as_deref(), Some("100755"));
     assert_eq!(files[0].status, FileStatus::Renamed);
     assert!(files[0].hunks.is_empty());

@@ -293,15 +295,15 @@
 Binary files a/old.bin and b/new.bin differ
 ";
     let files = parse_diff(diff).unwrap();
     assert_eq!(files.len(), 2);
-    assert_eq!(files[0].path, "logo.png");
+    assert_eq!(files[0].path, Path::new("logo.png"));
     assert!(files[0].is_binary);
     assert_eq!(files[0].status, FileStatus::Modified);
     assert!(files[0].hunks.is_empty());
 
-    assert_eq!(files[1].path, "new.bin");
-    assert_eq!(files[1].old_path.as_deref(), Some("old.bin"));
+    assert_eq!(files[1].path, Path::new("new.bin"));
+    assert_eq!(files[1].old_path.as_deref(), Some(Path::new("old.bin")));
     assert!(files[1].is_binary);
     assert_eq!(files[1].status, FileStatus::Renamed);
     assert!(files[1].hunks.is_empty());
 }

@@ -310,9 +312,9 @@
 fn test_parse_diff_unmodified_file() {
     let diff = "diff --git a/src/untouched.rs b/src/untouched.rs\nunmodified file mode 100644\n--- a/src/untouched.rs\n+++ b/src/untouched.rs\n";
     let files = parse_diff(diff).unwrap();
     assert_eq!(files.len(), 1);
-    assert_eq!(files[0].path, "src/untouched.rs");
+    assert_eq!(files[0].path, Path::new("src/untouched.rs"));
     assert_eq!(files[0].status, FileStatus::Unmodified);
     assert!(is_valid_diff_file(&files[0]));
     assert_eq!(files[0].status.reverse(), FileStatus::Unmodified);
 }
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/pipeline/context.rs</b> <code>(12kB +14B: -1 +1)</code></summary>

```diff
@@ -341,9 +341,9 @@
     if text.is_empty() {
         return Vec::new();
     }
     let f = crate::parse::DiffFile {
-        path: "note.md".to_string(),
+        path: std::path::PathBuf::from("note.md"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: crate::parse::FileStatus::Unmodified,
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/pipeline/file.rs</b> <code>(36kB +91B: -6 +9)</code></summary>

```diff
@@ -70,9 +70,9 @@
 #[tracing::instrument(
     level = "debug",
     skip(f, new_content, old_content, diff_fallback, opts),
     fields(
-        path = %f.path,
+        path = %f.path.display(),
         status = ?f.status,
         hunks = f.hunks.len(),
         new_bytes = new_content.map(|s| s.len()),
         old_bytes = old_content.map(|s| s.len())

@@ -93,9 +93,9 @@
     if let Err(mismatch) = crate::parse::check_hunk_counts(&f) {
         crate::invariant!(
             false,
             "DiffFile '{}' carries a corrupt hunk: {mismatch}",
-            f.path
+            f.path.display()
         );
     }
     // The reload source must always be populated: collapsing a file releases
     // its rendered rows, and expanding it back re-renders from `raw_source`

@@ -738,9 +738,9 @@
         atomic::Ordering::Relaxed,
     );
 
     tracing::debug!(
-        path = %f.path,
+        path = %f.path.display(),
         hunk_count = hunks_out.len(),
         row_count = rows.len(),
         "Finished processing diff file"
     );

@@ -815,9 +815,12 @@
         t6.duration_since(t5).as_micros() as u64,
         atomic::Ordering::Relaxed,
     );
 
-    crate::ensure!(!res.path.is_empty(), "OutputFile path must not be empty");
+    crate::ensure!(
+        !crate::parse::path_is_empty(&res.path),
+        "OutputFile path must not be empty"
+    );
     crate::ensure!(
         !opts.include_raw_hunks
             || !res.raw_hunks.is_empty()
             || res.status == "renamed"

@@ -826,9 +829,9 @@
             || res.status == "mode changed"
             || res.status == "unmodified"
             || res.is_binary,
         "OutputFile must contain raw hunks or be renamed/untracked/deleted/mode changed/unmodified/binary: path='{}', status='{}', is_binary={}",
-        res.path,
+        res.path.display(),
         res.status,
         res.is_binary
     );
     crate::ensure!(

@@ -841,9 +844,9 @@
 
     crate::ensure!(
         res.validate_invariants().is_ok(),
         "OutputFile invariants violated for {}: {:?}",
-        res.path,
+        res.path.display(),
         res.validate_invariants().err()
     );
 
     res
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/pipeline/mod.rs</b> <code>(11kB +25B: -11 +11)</code></summary>

```diff
@@ -19,9 +19,9 @@
 //!      (`src/algo/block_dp.rs`, `src/cluster/`, `src/collapse.rs`)
 //! 4. Fence syntax region detection & classification (`src/syntax/`)
 //! 5. Wire contract projection & streaming (`src/wire/`, `src/streaming.rs`)
 
-use std::{collections::HashMap, sync::Arc};
+use std::{collections::HashMap, path::PathBuf, sync::Arc};
 
 use crate::{
     notes::NotesDB,
     wire::{OutputFile, PipelineOutput},

@@ -190,10 +190,10 @@
 /// buffers, and pipeline options.
 #[derive(Debug, Clone, PartialEq, Eq)]
 pub struct PipelineInput {
     pub diff: String,
-    pub new_content: Option<HashMap<String, String>>,
-    pub old_content: Option<HashMap<String, String>>,
+    pub new_content: Option<HashMap<PathBuf, String>>,
+    pub old_content: Option<HashMap<PathBuf, String>>,
     pub options: PipelineOptions,
 }
 
 impl PipelineInput {

@@ -205,14 +205,14 @@
             options: PipelineOptions::default(),
         }
     }
 
-    pub fn with_new_content(mut self, new_content: HashMap<String, String>) -> Self {
+    pub fn with_new_content(mut self, new_content: HashMap<PathBuf, String>) -> Self {
         self.new_content = Some(new_content);
         self
     }
 
-    pub fn with_old_content(mut self, old_content: HashMap<String, String>) -> Self {
+    pub fn with_old_content(mut self, old_content: HashMap<PathBuf, String>) -> Self {
         self.old_content = Some(old_content);
         self
     }
 

@@ -252,9 +252,9 @@
 /// Run the pipeline over a diff + optional new-file contents; produce the
 /// wire-contract output.
 pub fn run_pipeline(
     diff: impl Into<String>,
-    new_content: Option<HashMap<String, String>>,
+    new_content: Option<HashMap<PathBuf, String>>,
 ) -> PipelineOutput {
     run_pipeline_with_notes(diff, new_content, None, None, None)
 }
 

@@ -267,9 +267,9 @@
 /// Run the pipeline over a diff + optional new-file contents + optional notes;
 /// produce the wire-contract output.
 pub fn run_pipeline_with_notes(
     diff: impl Into<String>,
-    new_content: Option<HashMap<String, String>>,
+    new_content: Option<HashMap<PathBuf, String>>,
     notes_db: Option<NotesDB>,
     repo_key: Option<String>,
     rev_key: Option<String>,
 ) -> PipelineOutput {

@@ -284,10 +284,10 @@
 /// Run the pipeline over Arc<String> inputs without string duplication.
 #[tracing::instrument(level = "trace", ret, skip(diff, new_content, old_content, opts), fields(diff_bytes = diff.len(), new_file_count = new_content.as_ref().map(|m| m.len()), old_file_count = old_content.as_ref().map(|m| m.len()), visual_context = opts.visual_context, expand_lines = opts.expand_lines))]
 pub fn run_pipeline_arc(
     diff: Arc<String>,
-    new_content: Option<HashMap<String, Arc<String>>>,
-    old_content: Option<HashMap<String, Arc<String>>>,
+    new_content: Option<HashMap<PathBuf, Arc<String>>>,
+    old_content: Option<HashMap<PathBuf, Arc<String>>>,
     opts: PipelineOptions,
 ) -> PipelineOutput {
     let out_files =
         crate::streaming::stream_diff_pipeline_arc(diff, new_content, old_content, opts, None)

@@ -304,10 +304,10 @@
 /// old-file contents + pipeline options; produce the wire-contract output.
 #[tracing::instrument(level = "trace", ret, skip(diff, new_content, old_content, opts), fields(new_file_count = new_content.as_ref().map(|m| m.len()), old_file_count = old_content.as_ref().map(|m| m.len()), visual_context = opts.visual_context, expand_lines = opts.expand_lines))]
 pub fn run_pipeline_full(
     diff: impl Into<String>,
-    new_content: Option<HashMap<String, String>>,
-    old_content: Option<HashMap<String, String>>,
+    new_content: Option<HashMap<PathBuf, String>>,
+    old_content: Option<HashMap<PathBuf, String>>,
     opts: PipelineOptions,
 ) -> PipelineOutput {
     crate::lcs::set_token_product_cap(opts.token_product_cap);
     crate::cluster::dp::set_cluster_product_cap(opts.cluster_product_cap);
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/pipeline/tests.rs</b> <code>(125kB +212B: -36 +40)</code></summary>

```diff
@@ -1,5 +1,9 @@
-use std::{collections::HashMap, fs};
+use std::{
+    collections::HashMap,
+    fs,
+    path::{Path, PathBuf},
+};
 
 use diffuse_syntax::color::TokenColor;
 
 use super::*;

@@ -37,9 +41,9 @@
 fn test_mod_comment_row_preserves_comment_color_after_subword_fill() {
     let diff = "diff --git a/test.rs b/test.rs\n--- a/test.rs\n+++ b/test.rs\n@@ -1,1 +1,1 @@\n-// The lowest layer the lower-walk may descend to: a directory found with\n+// The deepest layer the below-walk may descend to: a directory found with\n";
     let mut new_content = HashMap::new();
     new_content.insert(
-        "test.rs".to_string(),
+        PathBuf::from("test.rs"),
         "// The deepest layer the below-walk may descend to: a directory found with\n".to_string(),
     );
     let output = run_pipeline(diff, Some(new_content));
     let row = &output.files[0].hunks[0].rows[0];

@@ -118,16 +122,16 @@
 +new line two
 ";
     let mut new_content = HashMap::new();
     new_content.insert(
-        "src/a.rs".to_string(),
+        PathBuf::from("src/a.rs"),
         "new line one\nnew line two".to_string(),
     );
 
     let wire = run_pipeline(diff, Some(new_content));
     let reconstructed_files = wire.reconstruct();
     assert_eq!(reconstructed_files.len(), 1);
-    assert_eq!(reconstructed_files[0].path, "src/a.rs");
+    assert_eq!(reconstructed_files[0].path, Path::new("src/a.rs"));
 
     // Involution on wire output: wire.reverse().reverse() == wire
     let wire_rev = wire.clone().reverse();
     assert_eq!(wire_rev.clone().reverse(), wire);

@@ -164,14 +168,14 @@
 fn test_run_pipeline_full_with_old_contents() {
     let diff = "diff --git a/src/lib.rs b/src/lib.rs\n--- a/src/lib.rs\n+++ b/src/lib.rs\n@@ -250,2 +250,2 @@\n                     origin: Mount::Overlay {\n-                    resolved_layers: unresolved,\n+                    layers: unresolved,\n";
     let mut new_content = HashMap::new();
     new_content.insert(
-        "src/lib.rs".to_string(),
+        PathBuf::from("src/lib.rs"),
         "pub fn into_filesystem() {\n    Box::new(OverlayFilesystem {\n        layers: unresolved,\n    })\n}".to_string(),
     );
     let mut old_content = HashMap::new();
     old_content.insert(
-        "src/lib.rs".to_string(),
+        PathBuf::from("src/lib.rs"),
         "pub fn into_filesystem() {\n    Box::new(OverlayFilesystem {\n        resolved_layers: unresolved,\n    })\n}".to_string(),
     );
     let out = run_pipeline_full(
         diff,

@@ -246,9 +250,9 @@
 +runner = "scripts/android-test-runner"
 +"#;
     let mut new_content = HashMap::new();
     new_content.insert(
-        ".cargo/config.toml".to_string(),
+        PathBuf::from(".cargo/config.toml"),
         r#"[env]
 CARGO_WORKSPACE_DIR = { value = "", relative = true }
 RUST_TEST_THREADS = { value = "4" }
 

@@ -371,9 +375,9 @@
  }
 "#;
     let new_content_str = "fn foo() {\n    let x = 2;\n}";
     let mut new_content = HashMap::new();
-    new_content.insert("src/lib.rs".to_string(), new_content_str.to_string());
+    new_content.insert(PathBuf::from("src/lib.rs"), new_content_str.to_string());
 
     let output = run_pipeline(diff, Some(new_content));
     assert_eq!(output.files.len(), 1);
     let file = &output.files[0];

@@ -410,9 +414,9 @@
 "#;
     let output = run_pipeline_diff(diff);
     assert_eq!(output.files.len(), 1);
     let file = &output.files[0];
-    assert_eq!(file.path, "src/lib.rs");
+    assert_eq!(file.path, Path::new("src/lib.rs"));
     assert_eq!(file.hunks.len(), 1);
     assert_eq!(file.hunks[0].rows.len(), 4); // Ctx, Mod, Ctx, Ctx
     assert_eq!(file.new_content.len(), 4);
     assert_eq!(file.old_content.len(), 4);

@@ -559,16 +563,16 @@
 fn test_pipeline_pure_rename_renders_entire_file_as_context() {
     let diff = "diff --git a/old.rs b/new.rs\nsimilarity index 100%\nrename from old.rs\nrename to new.rs\n";
     let mut new_content = HashMap::new();
     new_content.insert(
-        "new.rs".to_string(),
+        PathBuf::from("new.rs"),
         "fn alpha() {\n    println!(\"hello\");\n}\n".to_string(),
     );
     let output = run_pipeline(diff, Some(new_content));
     assert_eq!(output.files.len(), 1);
     let f = &output.files[0];
-    assert_eq!(f.path, "new.rs");
-    assert_eq!(f.old_path, Some("old.rs".to_string()));
+    assert_eq!(f.path, Path::new("new.rs"));
+    assert_eq!(f.old_path, Some(PathBuf::from("old.rs")));
     assert_eq!(f.status, "renamed");
     assert_eq!(f.counts.adds, 0);
     assert_eq!(f.counts.dels, 0);
     assert_eq!(f.counts.mods, 0);

@@ -1150,9 +1154,9 @@
             "myrepo",
             "",
             ReviewNote {
                 id: format!("n{i}"),
-                file: "a.txt".to_string(),
+                file: PathBuf::from("a.txt"),
                 location: crate::notes::NoteLocation::line(crate::notes::DiffCoord::new_side(1)),
                 text: text.to_string(),
                 created_at: 0,
                 content_hash: None,

@@ -1166,9 +1170,9 @@
         "myrepo",
         "",
         ReviewNote {
             id: "other".to_string(),
-            file: "unrelated.rs".to_string(),
+            file: PathBuf::from("unrelated.rs"),
             location: crate::notes::NoteLocation::line(crate::notes::DiffCoord::new_side(1)),
             text: "other".to_string(),
             created_at: 0,
             content_hash: None,

@@ -1210,9 +1214,9 @@
         "myrepo",
         "",
         ReviewNote {
             id: "n_open".to_string(),
-            file: "a.txt".to_string(),
+            file: PathBuf::from("a.txt"),
             location: crate::notes::NoteLocation::line(crate::notes::DiffCoord::new_side(1)),
             text: "open note".to_string(),
             status: NoteStatus::Open,
             ..Default::default()

@@ -1223,9 +1227,9 @@
         "myrepo",
         "",
         ReviewNote {
             id: "n_in_progress".to_string(),
-            file: "a.txt".to_string(),
+            file: PathBuf::from("a.txt"),
             location: crate::notes::NoteLocation::line(crate::notes::DiffCoord::new_side(1)),
             text: "in progress note".to_string(),
             status: NoteStatus::InProgress,
             ..Default::default()

@@ -1236,9 +1240,9 @@
         "myrepo",
         "",
         ReviewNote {
             id: "n_resolved".to_string(),
-            file: "a.txt".to_string(),
+            file: PathBuf::from("a.txt"),
             location: crate::notes::NoteLocation::line(crate::notes::DiffCoord::new_side(1)),
             text: "resolved note".to_string(),
             status: NoteStatus::Resolved,
             ..Default::default()

@@ -1534,13 +1538,13 @@
                 +/// | Item 1 | Item 2 |\n";
 
     let mut new_content = HashMap::new();
     new_content.insert(
-        "test.md".to_string(),
+        PathBuf::from("test.md"),
         "| Col A | Col B |\n| :--- | :---: |\n| val1 | val2 |\n".to_string(),
     );
     new_content.insert(
-        "test.rs".to_string(),
+        PathBuf::from("test.rs"),
         "/// | Header A | Header B |\n/// | :--- | :---: |\n/// | Item 1 | Item 2 |\n".to_string(),
     );
 
     let output = run_pipeline(diff, Some(new_content));

@@ -1647,14 +1651,14 @@
                 +| `--theme <NAME>` | Color theme (`default`, `dark`, `black`) |\n";
 
     let mut new_content = HashMap::new();
     new_content.insert(
-        "table.md".to_string(),
+        PathBuf::from("table.md"),
         "| Feature | New Description |\n| :--- | :---: |\n| `--theme <NAME>` | Color theme (`default`, `dark`, `black`) |\n".to_string(),
     );
     let mut old_content = HashMap::new();
     old_content.insert(
-        "table.md".to_string(),
+        PathBuf::from("table.md"),
         "| Feature | Old Description |\n| | |\n| `--theme <NAME>` | Color theme (`magic` default, `default`, etc.) |\n".to_string(),
     );
 
     let opts = PipelineOptions::default().with_lazy_collapsed(false);

@@ -1835,9 +1839,9 @@
 +line 11 modified
  line 12
 ";
     let mut new_content = HashMap::new();
-    new_content.insert("test.rs".to_string(), full_content);
+    new_content.insert(PathBuf::from("test.rs"), full_content);
 
     let mut db = HashMap::new();
     add_note(
         &mut db,

@@ -1892,9 +1896,9 @@
 +line 11 modified
  line 12
 ";
     let mut new_content = HashMap::new();
-    new_content.insert("test.rs".to_string(), full_content);
+    new_content.insert(PathBuf::from("test.rs"), full_content);
 
     let mut db = HashMap::new();
     // Diff hunk with visual_context=4 ends around line 12 + 4 = 16.
     // Note at line 20 is distance 4 from hunk end (<= 2*N = 8), so it merges.

@@ -1959,9 +1963,9 @@
 +line 11 modified
  line 12
 ";
     let mut new_content = HashMap::new();
-    new_content.insert("test.rs".to_string(), full_content);
+    new_content.insert(PathBuf::from("test.rs"), full_content);
 
     let mut db = HashMap::new();
     // Note 1 at line 60, Note 2 at line 65. Distance is 5 <= 2*N = 8, so
     // cluster together.

@@ -2086,11 +2090,11 @@
 +inserted c
 +inserted d
 ";
     let mut new_map = HashMap::new();
-    new_map.insert("test.rs".to_string(), new_content);
+    new_map.insert(PathBuf::from("test.rs"), new_content);
     let mut old_map = HashMap::new();
-    old_map.insert("test.rs".to_string(), old_content);
+    old_map.insert(PathBuf::from("test.rs"), old_content);
 
     let mut db = HashMap::new();
     // Note on Old side at line 50. Delta is +3, so new line is 53.
     add_note(

@@ -2143,11 +2147,11 @@
     let new_content: String = (1..=100).map(|i| format!("line {i}\n")).collect();
     let old_content: String = (1..=100).map(|i| format!("line {i}\n")).collect();
 
     let mut new_map = HashMap::new();
-    new_map.insert("test.rs".to_string(), new_content);
+    new_map.insert(PathBuf::from("test.rs"), new_content);
     let mut old_map = HashMap::new();
-    old_map.insert("test.rs".to_string(), old_content);
+    old_map.insert(PathBuf::from("test.rs"), old_content);
 
     // Note 1: multi-line note (lines 50..=52) that matches cleanly and is
     // unique.
     let mut db = HashMap::new();

@@ -2212,11 +2216,11 @@
     let old_content = "let mut selected_lines = Vec::new();\nfor fr in &self.flat {\n    if fr.file_idx != sel.file_idx {\n";
     let new_content = "let selected_rows: Vec<_> = self\n";
 
     let mut old_map = HashMap::new();
-    old_map.insert("test.rs".to_string(), old_content.to_string());
+    old_map.insert(PathBuf::from("test.rs"), old_content.to_string());
     let mut new_map = HashMap::new();
-    new_map.insert("test.rs".to_string(), new_content.to_string());
+    new_map.insert(PathBuf::from("test.rs"), new_content.to_string());
 
     let out = PipelineInput::new(diff)
         .with_new_content(new_map)
         .with_old_content(old_map)

@@ -3065,9 +3069,9 @@
     let mut new_content = std::collections::HashMap::new();
     // Simulate that `pub enum Side {` was moved elsewhere in the new file
     // snapshot.
     new_content.insert(
-        "src/types.rs".to_string(),
+        PathBuf::from("src/types.rs"),
         "ctx_before\npub struct DiffCoord {\n    pub line: u32,\n}\nctx_after\npub enum Side {\n    Old,\n    New,\n}\n".to_string(),
     );
 
     let output = run_pipeline_full(diff, Some(new_content), None, PipelineOptions::default());

@@ -3104,9 +3108,9 @@
 
     let f = repo_diff
         .files
         .into_iter()
-        .find(|f| f.path.contains("dispatch.rs"))
+        .find(|f| f.path.to_string_lossy().contains("dispatch.rs"))
         .expect("dispatch.rs must be in diff");
     let new_c = repo_diff.new_content.get(&f.path).map(|s| s.as_str());
     let old_c = repo_diff
         .old_content

@@ -3214,9 +3218,9 @@
 
     let f = repo_diff
         .files
         .into_iter()
-        .find(|f| f.path.contains("dispatch.rs"))
+        .find(|f| f.path.to_string_lossy().contains("dispatch.rs"))
         .expect("dispatch.rs must be in diff");
     let new_c = repo_diff.new_content.get(&f.path).map(|s| s.as_str());
     let old_c = repo_diff
         .old_content

@@ -3396,9 +3400,9 @@
 
     let f = repo_diff
         .files
         .into_iter()
-        .find(|f| f.path.contains("dispatch.rs"))
+        .find(|f| f.path.to_string_lossy().contains("dispatch.rs"))
         .expect("dispatch.rs must be in diff");
     let new_c = repo_diff.new_content.get(&f.path).map(|s| s.as_str());
     let old_c = repo_diff
         .old_content

@@ -3671,11 +3675,11 @@
  }
 ";
 
     let mut old_map = HashMap::new();
-    old_map.insert("a.rs".to_string(), old_src.to_string());
+    old_map.insert(PathBuf::from("a.rs"), old_src.to_string());
     let mut new_map = HashMap::new();
-    new_map.insert("a.rs".to_string(), new_src.to_string());
+    new_map.insert(PathBuf::from("a.rs"), new_src.to_string());
 
     let retained = run_pipeline_full(
         diff,
         Some(new_map.clone()),
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/repo/tests.rs</b> <code>(11kB +92B: -1 +2)</code></summary>

```diff
@@ -221,9 +221,10 @@
     let git_repo = diffuse_git::Repository::open(dir).unwrap();
     let notes_path = dir.join("notes.json");
 
     let build_from_args = |raw: Vec<String>| {
-        let (revs, paths) = parse_git_rev_and_pathspecs(Some(dir), &raw);
+        let raw_os: Vec<std::ffi::OsString> = raw.into_iter().map(Into::into).collect();
+        let (revs, paths) = parse_git_rev_and_pathspecs(Some(dir), &raw_os);
         let compare = GitCompare::resolve(&git_repo, &revs, false);
         let subject = ReviewSubject::Git {
             root: dir.canonicalize().unwrap(),
             compare,
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/resurface/tests.rs</b> <code>(17kB +34B: -5 +5)</code></summary>

```diff
@@ -460,11 +460,11 @@
     // or as a Mod carrying only the indent spans — presentation is engine
     // policy, the pairing is the contract).
     let diff = "diff --git a/f.rs b/f.rs\nindex 1111111..2222222 100644\n--- a/f.rs\n+++ b/f.rs\n";
     let mut old_map = HashMap::new();
-    old_map.insert("f.rs".to_string(), "fn a() {\n    x();\n}\n".to_string());
+    old_map.insert(PathBuf::from("f.rs"), "fn a() {\n    x();\n}\n".to_string());
     let mut new_map = HashMap::new();
-    new_map.insert("f.rs".to_string(), "fn a() {\n\tx();\n}\n".to_string());
+    new_map.insert(PathBuf::from("f.rs"), "fn a() {\n\tx();\n}\n".to_string());
     let out = run_pipeline_full(
         diff,
         Some(new_map),
         Some(old_map),

@@ -508,11 +508,11 @@
         return;
     };
 
     let mut old_map = HashMap::new();
-    old_map.insert("dispatch.rs".to_string(), old);
+    old_map.insert(PathBuf::from("dispatch.rs"), old);
     let mut new_map = HashMap::new();
-    new_map.insert("dispatch.rs".to_string(), new);
+    new_map.insert(PathBuf::from("dispatch.rs"), new);
     let out = run_pipeline_full(
         DISPATCH_W_PATCH,
         Some(new_map),
         Some(old_map),

@@ -521,9 +521,9 @@
 
     let rows: Vec<&OutputRow> = out
         .files
         .iter()
-        .filter(|f| f.path == "dispatch.rs")
+        .filter(|f| f.path == std::path::Path::new("dispatch.rs"))
         .flat_map(|f| f.hunks.iter())
         .flat_map(|h| h.rows.iter())
         .collect();
     assert!(!rows.is_empty(), "dispatch.rs must render");
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/shift/tests.rs</b> <code>(17kB +70B: -5 +5)</code></summary>

```diff
@@ -97,9 +97,9 @@
 
 #[test]
 fn test_inline_hunk_merging() {
     let mut f = DiffFile {
-        path: "src/main.rs".to_string(),
+        path: std::path::PathBuf::from("src/main.rs"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: crate::parse::FileStatus::Modified,

@@ -164,9 +164,9 @@
 
 #[test]
 fn test_context_budget_normalization() {
     let mut f = DiffFile {
-        path: "src/main.rs".to_string(),
+        path: std::path::PathBuf::from("src/main.rs"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: crate::parse::FileStatus::Modified,

@@ -246,9 +246,9 @@
 
 #[test]
 fn test_normalize_and_merge_hunks() {
     let mut f = DiffFile {
-        path: "src/main.rs".to_string(),
+        path: std::path::PathBuf::from("src/main.rs"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: crate::parse::FileStatus::Modified,

@@ -432,9 +432,9 @@
         "e".into(),              // 8
         "f".into(),              // 9
     ];
     let mut f = DiffFile {
-        path: "src/main.rs".to_string(),
+        path: std::path::PathBuf::from("src/main.rs"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: crate::parse::FileStatus::Modified,

@@ -491,9 +491,9 @@
     // strings: a padding position where one side is empty is *unknown*, not
     // a disagreement — expansion keeps its legacy single-side behavior
     // (files reviewed with only one snapshot available).
     let mut f = DiffFile {
-        path: "src/main.rs".to_string(),
+        path: std::path::PathBuf::from("src/main.rs"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: crate::parse::FileStatus::Modified,
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/streaming/tests.rs</b> <code>(19kB +301B: -36 +40)</code></summary>

```diff
@@ -7,9 +7,9 @@
 fn test_file_sequencer_in_order_reassembly() {
     let mut seq = FileSequencer::new();
 
     let make_file = |name: &str| OutputFile {
-        path: name.to_string(),
+        path: PathBuf::from(name),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: crate::parse::FileStatus::Modified,

@@ -48,17 +48,17 @@
         idx: 0,
         file: make_file("f0"),
     });
     assert_eq!(r0.len(), 1, "emits 0 immediately");
-    assert_eq!(r0[0].path, "f0");
+    assert_eq!(r0[0].path, Path::new("f0"));
 
     let r1 = seq.push(ProcessedFile {
         idx: 1,
         file: make_file("f1"),
     });
     assert_eq!(r1.len(), 2, "emits 1 and buffered 2");
-    assert_eq!(r1[0].path, "f1");
-    assert_eq!(r1[1].path, "f2");
+    assert_eq!(r1[0].path, Path::new("f1"));
+    assert_eq!(r1[1].path, Path::new("f2"));
 
     let r4 = seq.push(ProcessedFile {
         idx: 4,
         file: make_file("f4"),

@@ -69,10 +69,10 @@
         idx: 3,
         file: make_file("f3"),
     });
     assert_eq!(r3.len(), 2, "emits 3 and buffered 4");
-    assert_eq!(r3[0].path, "f3");
-    assert_eq!(r3[1].path, "f4");
+    assert_eq!(r3[0].path, Path::new("f3"));
+    assert_eq!(r3[1].path, Path::new("f4"));
     assert!(seq.is_empty());
 }
 
 #[test]

@@ -81,9 +81,9 @@
 
     let make_job = |idx: usize| FileJob {
         idx,
         file: DiffFile {
-            path: format!("file_{idx}.rs"),
+            path: PathBuf::from(format!("file_{idx}.rs")),
             old_path: None,
             old_mode: None,
             new_mode: None,
             status: crate::parse::FileStatus::Modified,

@@ -143,12 +143,12 @@
 -fn c() {}
 +fn c_mod() {}
 "#;
     let files = parse_diff(diff).unwrap();
-    let new_content: HashMap<String, String> = [
-        ("a.rs".to_string(), "fn a_mod() {}\n".to_string()),
-        ("b.rs".to_string(), "fn b_mod() {}\n".to_string()),
-        ("c.rs".to_string(), "fn c_mod() {}\n".to_string()),
+    let new_content: HashMap<PathBuf, String> = [
+        (PathBuf::from("a.rs"), "fn a_mod() {}\n".to_string()),
+        (PathBuf::from("b.rs"), "fn b_mod() {}\n".to_string()),
+        (PathBuf::from("c.rs"), "fn c_mod() {}\n".to_string()),
     ]
     .into_iter()
     .collect();
 

@@ -176,11 +176,11 @@
     producer.finish();
 
     let streamed_files: Vec<OutputFile> = consumer.collect();
     assert_eq!(streamed_files.len(), 3);
-    assert_eq!(streamed_files[0].path, "a.rs");
-    assert_eq!(streamed_files[1].path, "b.rs");
-    assert_eq!(streamed_files[2].path, "c.rs");
+    assert_eq!(streamed_files[0].path, Path::new("a.rs"));
+    assert_eq!(streamed_files[1].path, Path::new("b.rs"));
+    assert_eq!(streamed_files[2].path, Path::new("c.rs"));
 
     let streamed_out = PipelineOutput {
         files: streamed_files,
         branch: String::new(),

@@ -198,9 +198,9 @@
 #[test]
 fn test_stream_diff_pipeline_helper() {
     let diff = "diff --git a/x.rs b/x.rs\n--- a/x.rs\n+++ b/x.rs\n@@ -1,1 +1,1 @@\n-const X: i32 = 1;\n+const X: i32 = 2;\n";
     let mut new_content = HashMap::new();
-    new_content.insert("x.rs".to_string(), "const X: i32 = 2;\n".to_string());
+    new_content.insert(PathBuf::from("x.rs"), "const X: i32 = 2;\n".to_string());
 
     let consumer = stream_diff_pipeline(
         diff,
         Some(new_content),

@@ -209,9 +209,9 @@
         Some(2),
     );
     let files: Vec<OutputFile> = consumer.collect();
     assert_eq!(files.len(), 1);
-    assert_eq!(files[0].path, "x.rs");
+    assert_eq!(files[0].path, Path::new("x.rs"));
     assert_eq!(files[0].counts.mods, 1);
 }
 
 #[test]

@@ -252,16 +252,16 @@
         None,
         None,
         |idx, file| (idx, file.path, file.counts.mods),
     );
-    let items: Vec<(usize, String, usize)> = consumer.collect();
+    let items: Vec<(usize, PathBuf, usize)> = consumer.collect();
     parse_outcome.recv().unwrap().unwrap();
     assert_eq!(
         items,
         vec![
-            (0, "a.rs".to_string(), 1),
-            (1, "b.rs".to_string(), 1),
-            (2, "c.rs".to_string(), 1),
+            (0, PathBuf::from("a.rs"), 1),
+            (1, PathBuf::from("b.rs"), 1),
+            (2, PathBuf::from("c.rs"), 1),
         ]
     );
 }
 

@@ -276,12 +276,12 @@
         .recv()
         .expect("reader thread must report its terminal parse outcome")
         .expect("valid test diff must parse");
     assert_eq!(files.len(), 1);
-    assert_eq!(files[0].path, "x.rs");
+    assert_eq!(files[0].path, Path::new("x.rs"));
     match files[0].raw_source.as_ref() {
         Some(crate::wire::RawFileSource::Raw { path, diff: d, .. }) => {
-            assert_eq!(path, "x.rs");
+            assert_eq!(path, Path::new("x.rs"));
             assert_eq!(d.as_str(), diff);
         }
         other => panic!("expected RawFileSource::Raw, got: {other:?}"),
     }

@@ -342,13 +342,17 @@
         );
         let actual: Vec<(usize, OutputFile)> = c_batch.collect();
         err_batch.recv().unwrap().unwrap();
         assert_eq!(actual, expected, "batch mismatch at jobs={jobs}");
-        let indices: Vec<(usize, &str)> =
-            actual.iter().map(|(i, f)| (*i, f.path.as_str())).collect();
+        let indices: Vec<(usize, &Path)> =
+            actual.iter().map(|(i, f)| (*i, f.path.as_path())).collect();
         assert_eq!(
             indices,
-            vec![(0, "a.rs"), (1, "big.rs"), (2, "new_name.rs")],
+            vec![
+                (0, Path::new("a.rs")),
+                (1, Path::new("big.rs")),
+                (2, Path::new("new_name.rs")),
+            ],
             "empty added chunk must not shift subsequent file indices"
         );
     }
 }

@@ -393,9 +397,9 @@
         |idx, f| (idx, f.path),
     );
     assert_eq!(
         c_single.collect::<Vec<_>>(),
-        vec![(0, "only.rs".to_string())]
+        vec![(0, PathBuf::from("only.rs"))]
     );
     err_single.recv().unwrap().unwrap();
 
     // 4. `git show`-style preamble before the first `diff --git ` header still

@@ -426,11 +430,11 @@
     );
     assert_eq!(
         c_pre.collect::<Vec<_>>(),
         vec![
-            (0, "p1.rs".to_string()),
-            (1, "p2.rs".to_string()),
-            (2, "bin.dat".to_string()),
+            (0, PathBuf::from("p1.rs")),
+            (1, PathBuf::from("p2.rs")),
+            (2, PathBuf::from("bin.dat")),
         ]
     );
     err_pre.recv().unwrap().unwrap();
 

@@ -472,11 +476,11 @@
     );
     assert_eq!(
         c_sp.collect::<Vec<_>>(),
         vec![
-            (0, "docs/Data Structures.md".to_string()),
-            (1, "docs/Deleted File.md".to_string()),
-            (2, "ok.rs".to_string()),
+            (0, PathBuf::from("docs/Data Structures.md")),
+            (1, PathBuf::from("docs/Deleted File.md")),
+            (2, PathBuf::from("ok.rs")),
         ]
     );
     err_sp.recv().unwrap().unwrap();
 

@@ -509,10 +513,10 @@
         None,
         None,
         |idx, f| (idx, f.path),
     );
-    let emitted: Vec<(usize, String)> = c_bad.collect();
-    assert_eq!(emitted, vec![(0, "good0.rs".to_string())]);
+    let emitted: Vec<(usize, PathBuf)> = c_bad.collect();
+    assert_eq!(emitted, vec![(0, PathBuf::from("good0.rs"))]);
     assert!(
         err_bad.recv().unwrap().is_err(),
         "corrupt hunk must surface HunkCountMismatch"
     );

@@ -585,10 +589,10 @@
         Some(2),
         None,
         None,
     );
-    let seq_files: Vec<String> = seq_c.map(|f| f.path).collect();
-    assert_eq!(seq_files, vec!["new.rs"]);
+    let seq_files: Vec<PathBuf> = seq_c.map(|f| f.path).collect();
+    assert_eq!(seq_files, vec![PathBuf::from("new.rs")]);
     let outcome = seq_out.recv().unwrap();
     assert!(outcome.parse_result.is_ok());
     assert_eq!(outcome.unmatched_pathspecs, vec!["nope.rs"]);
 
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/wire/file.rs</b> <code>(24kB +182B: -134 +151)</code></summary>

```diff
@@ -2,17 +2,23 @@
 //!
 //! Encodes the primary per-file diff metadata, hunks, pre-classified context
 //! runs, and display formatting for paths, modes, and sizes.
 
-use std::{ops::Not, sync::Arc};
+use std::{
+    ops::Not,
+    path::{Component, Path, PathBuf},
+    sync::Arc,
+};
 
 use serde::{Deserialize, Serialize};
 
 use super::{MovSide, OutputFence, OutputHunk, OutputNote, OutputRow, OutputRun, format_byte_size};
 use crate::{
     counts::FileCounts,
     merge::RunKind,
-    parse::{DiffFile, FileStatus, RowKind},
+    parse::{
+        DiffFile, FileStatus, RowKind, path_display, path_is_empty, serde_opt_path, serde_path,
+    },
 };
 
 pub const NON_EXISTENT_SYMBOL: &str = "×";
 pub const UNKNOWN_SYMBOL: &str = "?";

@@ -22,11 +28,16 @@
 #[derive(Clone, PartialEq, Eq, Debug, Serialize, Deserialize)]
 #[serde(rename_all = "camelCase")]
 #[derive(Default)]
 pub struct OutputFile {
-    pub path: String,
-    #[serde(default, skip_serializing_if = "Option::is_none")]
-    pub old_path: Option<String>,
+    #[serde(with = "serde_path")]
+    pub path: PathBuf,
+    #[serde(
+        default,
+        skip_serializing_if = "Option::is_none",
+        with = "serde_opt_path"
+    )]
+    pub old_path: Option<PathBuf>,
     #[serde(default, skip_serializing_if = "Option::is_none")]
     pub old_mode: Option<String>,
     #[serde(default, skip_serializing_if = "Option::is_none")]
     pub new_mode: Option<String>,

@@ -71,18 +82,24 @@
 #[derive(Clone, PartialEq, Eq, Debug, Serialize, Deserialize)]
 pub enum RawFileSource {
     /// Can be re-loaded directly from git repository on demand.
     Git {
-        path: String,
-        #[serde(default, skip_serializing_if = "Option::is_none")]
-        old_path: Option<String>,
+        #[serde(with = "serde_path")]
+        path: PathBuf,
+        #[serde(
+            default,
+            skip_serializing_if = "Option::is_none",
+            with = "serde_opt_path"
+        )]
+        old_path: Option<PathBuf>,
         status: String,
     },
     /// In-memory diff fallback for non-git diffs (piped diffs, synthetic diffs,
     /// unit tests). The diff is shared (`Arc`) — never cloned per file — so
     /// retaining it for on-demand reload costs one pointer per file.
     Raw {
-        path: String,
+        #[serde(with = "serde_path")]
+        path: PathBuf,
         diff: Arc<String>,
         #[serde(default, skip_serializing_if = "Option::is_none")]
         new_content: Option<String>,
         #[serde(default, skip_serializing_if = "Option::is_none")]

@@ -337,76 +354,39 @@
     }
 
     /// Format the file's path for display, using rename syntax
     /// `old -> new` when renamed. If `common_prefix` is supplied (e.g.
-    /// `"crates/diffuse-core/src/"`), that prefix is stripped and replaced with
-    /// `"…/"`.
-    pub fn display_path_with_prefix(&self, common_prefix: Option<&str>) -> String {
-        let (old, new) = match (self.old_path.as_deref(), common_prefix) {
-            (Some(old), Some(prefix)) if old != self.path => {
-                let stripped_old = if let Some(stripped) = old.strip_prefix(prefix) {
-                    stripped.to_string()
-                } else {
-                    old.to_string()
-                };
-                let stripped_new = if let Some(stripped) = self.path.strip_prefix(prefix) {
-                    stripped.to_string()
-                } else {
-                    self.path.clone()
-                };
-                (Some(stripped_old), stripped_new)
-            }
-            (Some(old), None) if old != self.path => (Some(old.to_string()), self.path.clone()),
-            (None | Some(_), Some(prefix)) => {
-                let stripped_new = if let Some(stripped) = self.path.strip_prefix(prefix) {
-                    stripped.to_string()
-                } else {
-                    self.path.clone()
-                };
-                (None, stripped_new)
-            }
-            _ => (None, self.path.clone()),
-        };
-
-        if let Some(ref old_p) = old {
-            format_rename_path(old_p, &new)
+    /// `"crates/diffuse-core/src"`), that directory prefix is stripped.
+    pub fn display_path_with_prefix(&self, common_prefix: Option<&Path>) -> String {
+        let (old, new) = self.stripped_paths(common_prefix);
+        if let Some(old_p) = old {
+            format_rename_path(old_p, new)
         } else {
-            new
+            path_display(new).into_owned()
         }
     }
 
     /// Format the file's path for display in ANSI styled banners.
-    pub fn display_path_styled(&self, common_prefix: Option<&str>, fg_code: &str) -> String {
-        let (old, new) = match (self.old_path.as_deref(), common_prefix) {
-            (Some(old), Some(prefix)) if old != self.path => {
-                let stripped_old = if let Some(stripped) = old.strip_prefix(prefix) {
-                    stripped.to_string()
-                } else {
-                    old.to_string()
-                };
-                let stripped_new = if let Some(stripped) = self.path.strip_prefix(prefix) {
-                    stripped.to_string()
-                } else {
-                    self.path.clone()
-                };
-                (Some(stripped_old), stripped_new)
-            }
-            (Some(old), None) if old != self.path => (Some(old.to_string()), self.path.clone()),
-            (None | Some(_), Some(prefix)) => {
-                let stripped_new = if let Some(stripped) = self.path.strip_prefix(prefix) {
-                    stripped.to_string()
-                } else {
-                    self.path.clone()
-                };
-                (None, stripped_new)
-            }
-            _ => (None, self.path.clone()),
-        };
-
-        if let Some(ref old_p) = old {
-            format_rename_path_styled(old_p, &new, fg_code)
+    pub fn display_path_styled(&self, common_prefix: Option<&Path>, fg_code: &str) -> String {
+        let (old, new) = self.stripped_paths(common_prefix);
+        if let Some(old_p) = old {
+            format_rename_path_styled(old_p, new, fg_code)
         } else {
-            new
+            path_display(new).into_owned()
+        }
+    }
+
+    fn stripped_paths<'a>(&'a self, common_prefix: Option<&Path>) -> (Option<&'a Path>, &'a Path) {
+        let strip = |p: &'a Path| -> &'a Path {
+            match common_prefix {
+                Some(prefix) => p.strip_prefix(prefix).unwrap_or(p),
+                None => p,
+            }
+        };
+        let new = strip(&self.path);
+        match self.old_path.as_deref() {
+            Some(old) if old != self.path => (Some(strip(old)), new),
+            _ => (None, new),
         }
     }
 
     /// Format the file's path for display in Markdown.

@@ -415,9 +395,9 @@
             && old != &self.path
         {
             format_rename_path_markdown(old, &self.path)
         } else {
-            self.path.clone()
+            path_display(&self.path).into_owned()
         }
     }
 
     /// Format the file's path for display, using rename syntax

@@ -429,26 +409,26 @@
     /// Validates core invariants on this OutputFile: path presence, counts
     /// conservation, fence bounds & disjointness, and internal hunk
     /// invariants.
     pub fn validate_invariants(&self) -> Result<(), String> {
-        if self.path.is_empty() {
+        if path_is_empty(&self.path) {
             return Err("OutputFile path must not be empty".to_string());
         }
+        let path_disp = path_display(&self.path);
         if self.status == "renamed" && self.old_path.is_none() {
-            return Err(format!("{}: renamed file must have old_path", self.path));
+            return Err(format!("{path_disp}: renamed file must have old_path"));
         }
 
         for (i, fence) in self.fences.iter().enumerate() {
             if fence.start > fence.end || fence.end > self.new_line_count as u32 {
                 return Err(format!(
-                    "{}: fence {i} out of bounds [{}..={}] (new_line_count={})",
-                    self.path, fence.start, fence.end, self.new_line_count
+                    "{path_disp}: fence {i} out of bounds [{}..={}] (new_line_count={})",
+                    fence.start, fence.end, self.new_line_count
                 ));
             }
             if i > 0 && self.fences[i - 1].end + 1 >= fence.start {
                 return Err(format!(
-                    "{}: fences overlap or touch: fence {} ends at {}, next starts at {}",
-                    self.path,
+                    "{path_disp}: fences overlap or touch: fence {} ends at {}, next starts at {}",
                     i - 1,
                     self.fences[i - 1].end,
                     fence.start
                 ));

@@ -480,10 +460,10 @@
                 || self.counts.mods != mods
                 || self.counts.movs != movs
             {
                 return Err(format!(
-                    "{}: counts mismatch (counts: {:?}, walked: +{adds} -{dels} ~{mods} ^{movs})",
-                    self.path, self.counts
+                    "{path_disp}: counts mismatch (counts: {:?}, walked: +{adds} -{dels} ~{mods} ^{movs})",
+                    self.counts
                 ));
             }
 
             let mut sum_hunk_counts = FileCounts::default();

@@ -494,10 +474,10 @@
                     || hc.mods > self.counts.mods
                     || hc.movs > self.counts.movs
                 {
                     return Err(format!(
-                        "{}: hunk {h_idx} counts ({hc:?}) exceed file counts ({:?})",
-                        self.path, self.counts
+                        "{path_disp}: hunk {h_idx} counts ({hc:?}) exceed file counts ({:?})",
+                        self.counts
                     ));
                 }
                 sum_hunk_counts.adds += hc.adds;
                 sum_hunk_counts.dels += hc.dels;

@@ -509,10 +489,10 @@
                 || sum_hunk_counts.mods != self.counts.mods
                 || sum_hunk_counts.movs != self.counts.movs
             {
                 return Err(format!(
-                    "{}: hunk counts sum ({sum_hunk_counts:?}) does not match file counts ({:?})",
-                    self.path, self.counts
+                    "{path_disp}: hunk counts sum ({sum_hunk_counts:?}) does not match file counts ({:?})",
+                    self.counts
                 ));
             }
 
             let profile = diffuse_syntax::registry::lang_profile_for_path(&self.path);

@@ -542,39 +522,72 @@
             file_moved_src.sort_unstable();
             file_moved_tgt.sort_unstable();
             if file_moved_src != file_moved_tgt {
                 return Err(format!(
-                    "{}: file-level moved character conservation mismatch (∑ MovedSrc ≢ ∑ MovedTgt):\n  MovedSrc: {:?}\n  MovedTgt: {:?}",
-                    self.path, file_moved_src, file_moved_tgt
+                    "{path_disp}: file-level moved character conservation mismatch (∑ MovedSrc ≢ ∑ MovedTgt):\n  MovedSrc: {:?}\n  MovedTgt: {:?}",
+                    file_moved_src, file_moved_tgt
                 ));
             }
 
             for (h_idx, h) in self.hunks.iter().enumerate() {
                 if let Err(e) = h.validate_invariants_with_profile(profile) {
-                    return Err(format!("{}: hunk {h_idx}: {e}", self.path));
+                    return Err(format!("{path_disp}: hunk {h_idx}: {e}"));
                 }
             }
 
             for (h_idx, h) in self.raw_hunks.iter().enumerate() {
                 if let Err(e) = h.validate_invariants_with_profile(profile) {
-                    return Err(format!("{}: raw_hunk {h_idx}: {e}", self.path));
+                    return Err(format!("{path_disp}: raw_hunk {h_idx}: {e}"));
                 }
             }
         }
 
         Ok(())
     }
 }
 
-/// Formats a rename from `old_path` to `new_path`.
-/// The shared directory prefix on the `to` path does not render.
-pub fn format_rename_path(old_path: &str, new_path: &str) -> String {
-    if old_path == new_path {
-        return new_path.to_string();
+fn join_components(parts: &[Component<'_>]) -> String {
+    let mut out = String::new();
+    let mut prev_was_prefix = false;
+    for comp in parts {
+        match comp {
+            Component::Prefix(p) => {
+                out.push_str(&p.as_os_str().to_string_lossy());
+                prev_was_prefix = true;
+            }
+            Component::RootDir => {
+                out.push('/');
+                prev_was_prefix = false;
+            }
+            Component::CurDir => {
+                if !out.is_empty() && !out.ends_with('/') && !prev_was_prefix {
+                    out.push('/');
+                }
+                out.push('.');
+                prev_was_prefix = false;
+            }
+            Component::ParentDir => {
+                if !out.is_empty() && !out.ends_with('/') && !prev_was_prefix {
+                    out.push('/');
+                }
+                out.push_str("..");
+                prev_was_prefix = false;
+            }
+            Component::Normal(part) => {
+                if !out.is_empty() && !out.ends_with('/') && !prev_was_prefix {
+                    out.push('/');
+                }
+                out.push_str(&part.to_string_lossy());
+                prev_was_prefix = false;
+            }
+        }
     }
+    out
+}
 
-    let old_parts: Vec<&str> = old_path.split('/').collect();
-    let new_parts: Vec<&str> = new_path.split('/').collect();
+fn split_rename_parts(old_path: &Path, new_path: &Path) -> Option<(String, String, String)> {
+    let old_parts: Vec<Component<'_>> = old_path.components().collect();
+    let new_parts: Vec<Component<'_>> = new_path.components().collect();
 
     let mut common_len = 0;
     while common_len + 1 < old_parts.len()
         && common_len + 1 < new_parts.len()

@@ -582,71 +595,75 @@
     {
         common_len += 1;
     }
 
-    if common_len > 0 {
-        let new_rem = new_parts[common_len..].join("/");
-        format!("{old_path} -> {new_rem}")
+    if common_len == 0 {
+        return None;
+    }
+
+    let mut prefix = join_components(&old_parts[..common_len]);
+    if !prefix.ends_with('/') {
+        prefix.push('/');
+    }
+    let old_rem = join_components(&old_parts[common_len..]);
+    let new_rem = join_components(&new_parts[common_len..]);
+    Some((prefix, old_rem, new_rem))
+}
+
+/// Formats a rename from `old_path` to `new_path`.
+/// The shared directory prefix on the `to` path does not render.
+pub fn format_rename_path(old_path: impl AsRef<Path>, new_path: impl AsRef<Path>) -> String {
+    let old_path = old_path.as_ref();
+    let new_path = new_path.as_ref();
+    if old_path == new_path {
+        return path_display(new_path).into_owned();
+    }
+
+    if let Some((prefix, old_rem, new_rem)) = split_rename_parts(old_path, new_path) {
+        format!("{prefix}{old_rem} -> {new_rem}")
     } else {
-        format!("{old_path} -> {new_path}")
+        format!("{} -> {}", path_display(old_path), path_display(new_path))
     }
 }
 
 /// Formats a rename from `old_path` to `new_path` with ANSI styling:
 /// - The shared directory path and trailing slash on the *from* path are
 ///   underlined and muted with a hint of desaturated purple.
 /// - The shared directory path on the *to* path does not render.
-pub fn format_rename_path_styled(old_path: &str, new_path: &str, fg_code: &str) -> String {
+pub fn format_rename_path_styled(
+    old_path: impl AsRef<Path>,
+    new_path: impl AsRef<Path>,
+    fg_code: &str,
+) -> String {
+    let old_path = old_path.as_ref();
+    let new_path = new_path.as_ref();
     if old_path == new_path {
-        return new_path.to_string();
+        return path_display(new_path).into_owned();
     }
 
-    let old_parts: Vec<&str> = old_path.split('/').collect();
-    let new_parts: Vec<&str> = new_path.split('/').collect();
-
-    let mut common_len = 0;
-    while common_len + 1 < old_parts.len()
-        && common_len + 1 < new_parts.len()
-        && old_parts[common_len] == new_parts[common_len]
-    {
-        common_len += 1;
-    }
-
-    if common_len > 0 {
-        let prefix = old_parts[..common_len].join("/");
-        let old_rem = old_parts[common_len..].join("/");
-        let new_rem = new_parts[common_len..].join("/");
-        format!("\x1b[4m\x1b[38;5;139m{prefix}/\x1b[24m{fg_code}{old_rem} -> {new_rem}")
+    if let Some((prefix, old_rem, new_rem)) = split_rename_parts(old_path, new_path) {
+        format!("\x1b[4m\x1b[38;5;139m{prefix}\x1b[24m{fg_code}{old_rem} -> {new_rem}")
     } else {
-        format!("{old_path} -> {new_path}")
+        format!("{} -> {}", path_display(old_path), path_display(new_path))
     }
 }
 
 /// Formats a rename from `old_path` to `new_path` for GitHub-Flavored Markdown:
 /// - The shared directory path and trailing slash on the *from* path are
 ///   underlined (`<u>.../</u>`).
 /// - The shared directory path on the *to* path does not render.
-pub fn format_rename_path_markdown(old_path: &str, new_path: &str) -> String {
+pub fn format_rename_path_markdown(
+    old_path: impl AsRef<Path>,
+    new_path: impl AsRef<Path>,
+) -> String {
+    let old_path = old_path.as_ref();
+    let new_path = new_path.as_ref();
     if old_path == new_path {
-        return new_path.to_string();
+        return path_display(new_path).into_owned();
     }
 
-    let old_parts: Vec<&str> = old_path.split('/').collect();
-    let new_parts: Vec<&str> = new_path.split('/').collect();
-
-    let mut common_len = 0;
-    while common_len + 1 < old_parts.len()
-        && common_len + 1 < new_parts.len()
-        && old_parts[common_len] == new_parts[common_len]
-    {
-        common_len += 1;
-    }
-
-    if common_len > 0 {
-        let prefix = old_parts[..common_len].join("/");
-        let old_rem = old_parts[common_len..].join("/");
-        let new_rem = new_parts[common_len..].join("/");
-        format!("<u>{prefix}/</u>{old_rem} -> {new_rem}")
+    if let Some((prefix, old_rem, new_rem)) = split_rename_parts(old_path, new_path) {
+        format!("<u>{prefix}</u>{old_rem} -> {new_rem}")
     } else {
-        format!("{old_path} -> {new_path}")
+        format!("{} -> {}", path_display(old_path), path_display(new_path))
     }
 }
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/wire/jsonl.rs</b> <code>(12kB +327B: -9 +18)</code></summary>

```diff
@@ -6,15 +6,16 @@
 
 use std::{
     io::{self, BufRead, Write},
     ops,
+    path::{Path, PathBuf},
 };
 
 use serde::{Deserialize, Serialize};
 
 use crate::{
     counts::FileCounts,
-    parse::FileStatus,
+    parse::{FileStatus, serde_opt_path, serde_opt_path_ref, serde_path, serde_path_ref},
     wire::{OutputFence, OutputFile, OutputHunk, OutputNote, OutputRow},
 };
 
 /// A single JSONL streaming record line.

@@ -84,11 +85,16 @@
 /// Metadata header for a file diff in the JSONL stream.
 #[derive(Clone, PartialEq, Eq, Debug, Serialize, Deserialize)]
 #[serde(rename_all = "camelCase")]
 pub struct FileHeader {
-    pub path: String,
-    #[serde(default, skip_serializing_if = "Option::is_none")]
-    pub old_path: Option<String>,
+    #[serde(with = "serde_path")]
+    pub path: PathBuf,
+    #[serde(
+        default,
+        skip_serializing_if = "Option::is_none",
+        with = "serde_opt_path"
+    )]
+    pub old_path: Option<PathBuf>,
     #[serde(default, skip_serializing_if = "Option::is_none")]
     pub old_mode: Option<String>,
     #[serde(default, skip_serializing_if = "Option::is_none")]
     pub new_mode: Option<String>,

@@ -122,9 +128,10 @@
 /// notes.
 #[derive(Clone, PartialEq, Eq, Debug, Serialize, Deserialize)]
 #[serde(rename_all = "camelCase")]
 pub struct FileFooter {
-    pub path: String,
+    #[serde(with = "serde_path")]
+    pub path: PathBuf,
     pub counts: FileCounts,
     #[serde(default, skip_serializing_if = "Vec::is_empty")]
     pub fences: Vec<OutputFence>,
     #[serde(default, skip_serializing_if = "Vec::is_empty")]

@@ -133,11 +140,12 @@
 
 #[derive(Serialize)]
 #[serde(rename_all = "camelCase")]
 struct FileHeaderRef<'a> {
-    path: &'a str,
-    #[serde(skip_serializing_if = "Option::is_none")]
-    old_path: Option<&'a str>,
+    #[serde(with = "serde_path_ref")]
+    path: &'a Path,
+    #[serde(skip_serializing_if = "Option::is_none", with = "serde_opt_path_ref")]
+    old_path: Option<&'a Path>,
     #[serde(skip_serializing_if = "Option::is_none")]
     old_mode: Option<&'a str>,
     #[serde(skip_serializing_if = "Option::is_none")]
     new_mode: Option<&'a str>,

@@ -165,9 +173,10 @@
 
 #[derive(Serialize)]
 #[serde(rename_all = "camelCase")]
 struct FileFooterRef<'a> {
-    path: &'a str,
+    #[serde(with = "serde_path_ref")]
+    path: &'a Path,
     counts: FileCounts,
     #[serde(skip_serializing_if = "slice_is_empty")]
     fences: &'a [OutputFence],
     #[serde(skip_serializing_if = "slice_is_empty")]
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/wire/note.rs</b> <code>(2.4kB +92B: -2 +8)</code></summary>

```diff
@@ -2,20 +2,26 @@
 //!
 //! Structured review notes and fenced syntax blocks serialized within
 //! the wire contract.
 
+use std::path::PathBuf;
+
 use serde::{Deserialize, Serialize};
 
 use super::{OutputRow, OutputRun};
-use crate::notes::{LineHash, NoteStatus};
+use crate::{
+    notes::{LineHash, NoteStatus},
+    parse::serde_path,
+};
 
 /// A review note attached to a file location (see
 /// [`crate::notes::NoteLocation`]).
 #[derive(Clone, PartialEq, Eq, Debug, Serialize, Deserialize)]
 #[serde(rename_all = "camelCase")]
 pub struct OutputNote {
     pub id: String,
-    pub file: String,
+    #[serde(with = "serde_path")]
+    pub file: PathBuf,
     pub location: crate::notes::NoteLocation,
     pub text: String,
     pub created_at: u64,
     #[serde(
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/wire/pipeline.rs</b> <code>(6kB +0.6kB: -28 +56)</code></summary>

```diff
@@ -2,14 +2,20 @@
 //!
 //! Encodes the top-level wire contract payload containing processed file diffs,
 //! branch metadata, byte size formatting, and directory prefix analysis.
 
-use std::fmt::{self, Debug, Display};
+use std::{
+    fmt::{self, Debug, Display},
+    path::{Component, Path, PathBuf},
+};
 
 use serde::{Deserialize, Serialize};
 
 use super::OutputFile;
-use crate::{counts::FileCounts, parse::DiffFile};
+use crate::{
+    counts::FileCounts,
+    parse::{DiffFile, path_display, serde_vec_path},
+};
 
 /// The top-level wire contract payload containing processed file diffs, branch
 /// name, and untracked file metadata.
 #[derive(Clone, PartialEq, Eq, Debug, Serialize, Deserialize)]

@@ -17,10 +23,14 @@
 pub struct PipelineOutput {
     pub files: Vec<OutputFile>,
     #[serde(default, skip_serializing_if = "String::is_empty")]
     pub branch: String,
-    #[serde(default, skip_serializing_if = "Vec::is_empty")]
-    pub untracked_skipped: Vec<String>,
+    #[serde(
+        default,
+        skip_serializing_if = "Vec::is_empty",
+        with = "serde_vec_path"
+    )]
+    pub untracked_skipped: Vec<PathBuf>,
 }
 
 impl PipelineOutput {
     pub fn reverse(mut self) -> Self {

@@ -50,38 +60,38 @@
     }
 
     /// Computes the longest common directory prefix shared across all files in
     /// the diff (both `path` and `old_path`), if there are 2 or more files.
-    /// Returns `Some(prefix)` with a trailing slash (e.g.
-    /// `"crates/diffuse-core/src/"`) or `None` if there is no shared
-    /// directory prefix or fewer than 2 files.
-    pub fn common_directory_prefix(&self) -> Option<String> {
+    /// Returns `Some(prefix)` (e.g. `PathBuf::from("crates/diffuse-core/src")`)
+    /// or `None` if there is no shared directory prefix or fewer than 2 files.
+    pub fn common_directory_prefix(&self) -> Option<PathBuf> {
         if self.files.len() < 2 {
             return None;
         }
 
-        let first = &self.files[0].path;
-        let first_slash = first.rfind('/')?;
-        let mut prefix = &first[..=first_slash];
+        fn parent_components(path: &Path) -> Vec<Component<'_>> {
+            let mut comps: Vec<Component<'_>> = path.components().collect();
+            if comps.len() <= 1 {
+                return Vec::new();
+            }
+            comps.pop();
+            comps
+        }
 
-        let shrink = |prefix: &mut &str, path: &str| -> bool {
-            if path.starts_with(*prefix) {
-                return true;
-            }
-            let mut last_slash = 0usize;
-            for (i, (&pb, &b)) in prefix.as_bytes().iter().zip(path.as_bytes()).enumerate() {
-                if pb != b {
-                    break;
-                }
-                if pb == b'/' {
-                    last_slash = i + 1;
-                }
-            }
-            if last_slash == 0 {
-                return false;
-            }
-            *prefix = &prefix[..last_slash];
-            true
+        let mut prefix = parent_components(&self.files[0].path);
+        if prefix.is_empty() {
+            return None;
+        }
+
+        let shrink = |prefix: &mut Vec<Component<'_>>, path: &Path| -> bool {
+            let cand = parent_components(path);
+            let common = prefix
+                .iter()
+                .zip(cand.iter())
+                .take_while(|(a, b)| a == b)
+                .count();
+            prefix.truncate(common);
+            !prefix.is_empty()
         };
 
         if let Some(ref old) = self.files[0].old_path
             && !shrink(&mut prefix, old)

@@ -97,11 +107,29 @@
             {
                 return None;
             }
         }
-        Some(prefix.to_string())
+        let mut out = PathBuf::new();
+        for comp in prefix {
+            out.push(comp.as_os_str());
+        }
+        Some(out)
     }
+}
 
+/// Format a directory prefix [`Path`] for human display with a trailing `/`
+/// (preserving `"/"` without duplicating the slash).
+#[must_use]
+pub fn format_directory_prefix(prefix: &Path) -> String {
+    let display = path_display(prefix);
+    if display.ends_with('/') {
+        display.into_owned()
+    } else {
+        format!("{display}/")
+    }
+}
+
+impl PipelineOutput {
     /// Validates cross-pipeline invariants: all files are valid and total
     /// counts match.
     pub fn validate_invariants(&self) -> Result<(), String> {
         for f in &self.files {
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/wire/tests.rs</b> <code>(32kB +42B: -3 +3)</code></summary>

```diff
@@ -735,9 +735,9 @@
 
 #[test]
 fn test_output_file_counts_and_fence_invariants() {
     let mut file = OutputFile {
-        path: "src/main.rs".to_string(),
+        path: std::path::PathBuf::from("src/main.rs"),
         counts: FileCounts {
             adds: 1,
             dels: 0,
             mods: 0,

@@ -798,9 +798,9 @@
 
 #[test]
 fn test_output_file_untracked_reverse_involution() {
     let file = OutputFile {
-        path: "src/untracked.rs".to_string(),
+        path: std::path::PathBuf::from("src/untracked.rs"),
         status: FileStatus::Untracked,
         new_bytes: Some(42),
         old_bytes: None,
         new_line_count: 2,

@@ -858,9 +858,9 @@
 
 #[test]
 fn test_output_file_moved_character_conservation() {
     let mut file = OutputFile {
-        path: "src/test.rs".to_string(),
+        path: std::path::PathBuf::from("src/test.rs"),
         status: FileStatus::Modified,
         new_line_count: 2,
         old_line_count: 2,
         counts: FileCounts {
```

</details>

<details open>
<summary><b>crates/diffuse-git/src/diff/file.rs</b> <code>(6kB +51B: -17 +18)</code></summary>

```diff
@@ -1,5 +1,7 @@
-use diffuse_parse::{DiffFile, FileStatus};
+use std::path::Path;
+
+use diffuse_parse::{DiffFile, FileStatus, path_display};
 
 use super::{
     hunk::{diff_buffers, diff_buffers_ast},
     line::WhitespaceMode,

@@ -7,10 +9,10 @@
 
 /// Parameters for generating a unified diff and AST for a single file.
 #[derive(Debug, Clone)]
 pub struct FileDiffParams<'a> {
-    pub path: &'a str,
-    pub old_path: Option<&'a str>,
+    pub path: &'a Path,
+    pub old_path: Option<&'a Path>,
     pub old_bytes: Option<&'a [u8]>,
     pub new_bytes: Option<&'a [u8]>,
     pub status: FileStatus,
     pub old_mode: Option<&'a str>,

@@ -29,10 +31,11 @@
 
 /// Generate structured [`DiffFile`] AST and unified diff patch
 /// text for a single file.
 pub fn generate_file_diff(params: FileDiffParams<'_>) -> FileDiffResult {
-    let effective_old = params.old_path.unwrap_or(params.path);
-    let mut patch = format!("diff --git a/{effective_old} b/{}\n", params.path);
+    let effective_old = path_display(params.old_path.unwrap_or(params.path));
+    let new_display = path_display(params.path);
+    let mut patch = format!("diff --git a/{effective_old} b/{new_display}\n");
 
     match params.status {
         FileStatus::Deleted => {
             patch.push_str(&format!(

@@ -45,48 +48,46 @@
             patch.push_str(&format!(
                 "new file mode {}\n",
                 params.new_mode.unwrap_or("100644")
             ));
-            patch.push_str(&format!("--- /dev/null\n+++ b/{}\n", params.path));
+            patch.push_str(&format!("--- /dev/null\n+++ b/{new_display}\n"));
         }
         FileStatus::Untracked => {
             patch.push_str(&format!(
                 "untracked file mode {}\n",
                 params.new_mode.unwrap_or("100644")
             ));
-            patch.push_str(&format!("--- /dev/null\n+++ b/{}\n", params.path));
+            patch.push_str(&format!("--- /dev/null\n+++ b/{new_display}\n"));
         }
         FileStatus::Renamed => {
             patch.push_str(&format!(
-                "rename from {effective_old}\nrename to {}\n",
-                params.path
+                "rename from {effective_old}\nrename to {new_display}\n"
             ));
-            patch.push_str(&format!("--- a/{effective_old}\n+++ b/{}\n", params.path));
+            patch.push_str(&format!("--- a/{effective_old}\n+++ b/{new_display}\n"));
         }
         FileStatus::Unmodified => {
             patch.push_str(&format!(
                 "unmodified file mode {}\n",
                 params.new_mode.unwrap_or("100644")
             ));
-            patch.push_str(&format!("--- a/{effective_old}\n+++ b/{}\n", params.path));
+            patch.push_str(&format!("--- a/{effective_old}\n+++ b/{new_display}\n"));
         }
         FileStatus::Modified | FileStatus::ModeChanged => {
             if let (Some(old_m), Some(new_m)) = (params.old_mode, params.new_mode)
                 && old_m != new_m
             {
                 patch.push_str(&format!("old mode {old_m}\nnew mode {new_m}\n"));
             }
-            patch.push_str(&format!("--- a/{effective_old}\n+++ b/{}\n", params.path));
+            patch.push_str(&format!("--- a/{effective_old}\n+++ b/{new_display}\n"));
         }
     }
 
     if params.is_binary {
         patch.push_str(&format!(
-            "Binary files a/{effective_old} and b/{} differ\n",
-            params.path
+            "Binary files a/{effective_old} and b/{new_display} differ\n"
         ));
         let mut file = DiffFile::new(params.path);
-        file.old_path = params.old_path.map(ToString::to_string);
+        file.old_path = params.old_path.map(Path::to_path_buf);
         file.status = params.status;
         file.old_mode = params.old_mode.map(ToString::to_string);
         file.new_mode = params.new_mode.map(ToString::to_string);
         file.is_binary = true;

@@ -108,9 +109,9 @@
     let (hunks, hunk_patch) = diff_buffers(old_buf, new_buf, params.context, params.mode);
     patch.push_str(&hunk_patch);
 
     let mut file = DiffFile::new(params.path);
-    file.old_path = params.old_path.map(ToString::to_string);
+    file.old_path = params.old_path.map(Path::to_path_buf);
     file.status = params.status;
     file.old_mode = params.old_mode.map(ToString::to_string);
     file.new_mode = params.new_mode.map(ToString::to_string);
     file.is_binary = false;

@@ -136,9 +137,9 @@
     params: FileDiffParams<'_>,
     include_raw_hunks: bool,
 ) -> DiffFile {
     let mut file = DiffFile::new(params.path);
-    file.old_path = params.old_path.map(ToString::to_string);
+    file.old_path = params.old_path.map(Path::to_path_buf);
     file.status = params.status;
     file.old_mode = params.old_mode.map(ToString::to_string);
     file.new_mode = params.new_mode.map(ToString::to_string);
     file.is_binary = params.is_binary;
```

</details>

<details open>
<summary><b>crates/diffuse-git/src/diff/repo.rs</b> <code>(23kB −0.6kB: -47 +37)</code></summary>

```diff
@@ -1,6 +1,7 @@
 use std::{
     collections::{BTreeMap, BTreeSet, HashMap, HashSet},
+    ffi::OsString,
     fs,
     path::{Path, PathBuf},
     sync::{
         atomic::{AtomicUsize, Ordering},

@@ -8,9 +9,9 @@
     },
 };
 
 use diffuse_parse::{
-    FileStatus,
+    FileStatus, path_is_empty,
     pathspec::{
         pathspec_clean, pathspec_has_dir_suffix, pathspec_is_exclude, pathspec_is_glob,
         pathspecs_match,
     },

@@ -20,9 +21,8 @@
     objects::{
         is_path_binary_with_platform, load_blob_bytes_by_id, load_blob_bytes_from_tree,
         load_index_blob_bytes, peel_to_tree,
     },
-    path::rel_path_to_bstring,
     status::{GitFileStatus, is_binary_buf},
 };
 
 use super::{

@@ -34,12 +34,12 @@
 #[derive(Debug, Clone, Default)]
 pub struct RepoDiffResult {
     pub diff: String,
     pub files: Vec<diffuse_parse::DiffFile>,
-    pub new_content: HashMap<String, String>,
-    pub old_content: HashMap<String, String>,
+    pub new_content: HashMap<PathBuf, String>,
+    pub old_content: HashMap<PathBuf, String>,
     pub branch: Option<String>,
-    pub untracked_skipped: Vec<String>,
+    pub untracked_skipped: Vec<PathBuf>,
 }
 
 /// A single streamed file diff produced by [`stream_repository_diffs`].
 #[derive(Debug, Clone)]

@@ -53,15 +53,15 @@
 /// emitting all files.
 #[derive(Debug, Clone, Default)]
 pub struct StreamedRepoSummary {
     pub branch: Option<String>,
-    pub untracked_skipped: Vec<String>,
+    pub untracked_skipped: Vec<PathBuf>,
 }
 
 struct WorkerDiffItem {
     file: diffuse_parse::DiffFile,
     patch: String,
-    old_lookup: String,
+    old_lookup: PathBuf,
     old_content: Option<String>,
     new_content: Option<String>,
 }
 

@@ -177,9 +177,9 @@
 
     Some(WorkerDiffItem {
         file,
         patch,
-        old_lookup: old_lookup.to_string(),
+        old_lookup: old_lookup.to_path_buf(),
         old_content,
         new_content,
     })
 }

@@ -187,9 +187,9 @@
 #[allow(clippy::too_many_arguments)]
 fn run_repository_diff_stream<F>(
     repo: &crate::Repository,
     compare: &crate::GitCompare,
-    pathspecs: &[String],
+    pathspecs: &[OsString],
     context: u32,
     mode: WhitespaceMode,
     include_patch: bool,
     include_raw_hunks: bool,

@@ -336,23 +336,23 @@
             let content_bytes = match fs::read(repo_root.join(&rel_buf)) {
                 Ok(b) => b,
                 Err(_) => continue,
             };
-            let rel = rel_path_to_bstring(&rel_buf)
-                .map(|b| String::from_utf8_lossy(b.as_ref()).into_owned())
-                .unwrap_or_else(|| rel_buf.to_string_lossy().into_owned());
 
             if is_binary_buf(&content_bytes) || std::str::from_utf8(&content_bytes).is_err() {
-                untracked_skipped.push(rel);
+                untracked_skipped.push(rel_buf);
                 continue;
             }
 
-            let is_binary =
-                is_path_binary_with_platform(platform.as_mut(), repo.raw(), &rel, &content_bytes)
-                    || content_bytes.contains(&0);
+            let is_binary = is_path_binary_with_platform(
+                platform.as_mut(),
+                repo.raw(),
+                &rel_buf,
+                &content_bytes,
+            ) || content_bytes.contains(&0);
 
             let params = FileDiffParams {
-                path: &rel,
+                path: &rel_buf,
                 old_path: None,
                 old_bytes: None,
                 new_bytes: Some(&content_bytes),
                 status: FileStatus::Untracked,

@@ -381,9 +381,9 @@
 
             on_item(WorkerDiffItem {
                 file,
                 patch,
-                old_lookup: rel,
+                old_lookup: rel_buf,
                 old_content: None,
                 new_content,
             });
         }

@@ -400,9 +400,9 @@
 /// and separate pathspec slice.
 pub fn stream_repository_diffs<F>(
     repo: &crate::Repository,
     compare: &crate::GitCompare,
-    pathspecs: &[String],
+    pathspecs: &[OsString],
     context: u32,
     mode: WhitespaceMode,
     on_file: F,
 ) -> Result<StreamedRepoSummary, crate::GitError>

@@ -417,9 +417,9 @@
 /// populated.
 pub fn stream_repository_diffs_with_options<F>(
     repo: &crate::Repository,
     compare: &crate::GitCompare,
-    pathspecs: &[String],
+    pathspecs: &[OsString],
     context: u32,
     mode: WhitespaceMode,
     include_raw_hunks: bool,
     mut on_file: F,

@@ -449,9 +449,9 @@
 /// separate pathspec slice.
 pub fn diff_repository(
     repo: &crate::Repository,
     compare: &crate::GitCompare,
-    pathspecs: &[String],
+    pathspecs: &[OsString],
     context: u32,
     mode: WhitespaceMode,
 ) -> Result<RepoDiffResult, crate::GitError> {
     let mut files = Vec::new();

@@ -510,9 +510,9 @@
 /// unchanged file pathspecs as [`FileStatus::Unmodified`]).
 pub fn diff_paths_with_pathspecs(
     old_path: &Path,
     new_path: &Path,
-    pathspecs: &[String],
+    pathspecs: &[OsString],
     context: u32,
     mode: WhitespaceMode,
 ) -> std::io::Result<RepoDiffResult> {
     if !old_path.exists() {

@@ -528,13 +528,11 @@
         ));
     }
 
     if old_path.is_file() && new_path.is_file() {
-        let new_utf8 = new_path.to_str();
-        let old_utf8 = old_path.to_str();
         if !pathspecs.is_empty()
-            && !new_utf8.is_some_and(|s| pathspecs_match(s, pathspecs))
-            && !old_utf8.is_some_and(|s| pathspecs_match(s, pathspecs))
+            && !pathspecs_match(new_path, pathspecs)
+            && !pathspecs_match(old_path, pathspecs)
         {
             return Ok(RepoDiffResult {
                 diff: String::new(),
                 files: Vec::new(),

@@ -543,10 +541,8 @@
                 branch: None,
                 untracked_skipped: Vec::new(),
             });
         }
-        let path_str = new_path.to_string_lossy();
-        let old_path_str = old_path.to_string_lossy();
         let old_bytes = fs::read(old_path)?;
         let new_bytes = fs::read(new_path)?;
         let is_binary = old_bytes.contains(&0) || new_bytes.contains(&0);
         let status = if old_bytes == new_bytes {

@@ -555,10 +551,10 @@
             FileStatus::Modified
         };
 
         let res = generate_file_diff(FileDiffParams {
-            path: &path_str,
-            old_path: Some(&old_path_str),
+            path: new_path,
+            old_path: Some(old_path),
             old_bytes: Some(&old_bytes),
             new_bytes: Some(&new_bytes),
             status,
             old_mode: None,

@@ -571,12 +567,12 @@
         let mut new_content_map = HashMap::new();
         let mut old_content_map = HashMap::new();
         if !is_binary {
             if let Ok(text) = String::from_utf8(new_bytes) {
-                new_content_map.insert(path_str.to_string(), text);
+                new_content_map.insert(new_path.to_path_buf(), text);
             }
             if let Ok(text) = String::from_utf8(old_bytes) {
-                old_content_map.insert(old_path_str.to_string(), text);
+                old_content_map.insert(old_path.to_path_buf(), text);
             }
         }
 
         return Ok(RepoDiffResult {

@@ -621,33 +617,27 @@
         let mut all_paths: BTreeSet<PathBuf> = BTreeSet::new();
         all_paths.extend(old_files);
         all_paths.extend(new_files);
 
-        let explicit_exact_files: HashSet<String> = pathspecs
+        let explicit_exact_files: HashSet<PathBuf> = pathspecs
             .iter()
             .filter(|ps| {
                 !pathspec_is_exclude(ps) && !pathspec_is_glob(ps) && !pathspec_has_dir_suffix(ps)
             })
-            .map(|ps| pathspec_clean(ps))
-            .filter(|clean| !clean.is_empty() && clean != ".")
+            .map(pathspec_clean)
+            .filter(|clean| !path_is_empty(clean) && clean != Path::new("."))
             .collect();
 
         let mut files = Vec::new();
         let mut diff = String::new();
         let mut new_content_map = HashMap::new();
         let mut old_content_map = HashMap::new();
 
         for rel in all_paths {
-            let Some(rel_bstr) = rel_path_to_bstring(&rel) else {
-                continue;
-            };
-            let rel_utf8 = std::str::from_utf8(rel_bstr.as_ref()).ok();
-            if !pathspecs.is_empty() && !rel_utf8.is_some_and(|s| pathspecs_match(s, pathspecs)) {
+            let clean_rel = pathspec_clean(&rel);
+            if !pathspecs.is_empty() && !pathspecs_match(&clean_rel, pathspecs) {
                 continue;
             }
-            let rel_str = rel_utf8
-                .map(ToOwned::to_owned)
-                .unwrap_or_else(|| String::from_utf8_lossy(rel_bstr.as_ref()).into_owned());
             let p_old = old_path.join(&rel);
             let p_new = new_path.join(&rel);
 
             let has_old = p_old.is_file();

@@ -667,9 +657,9 @@
             let (status, is_binary) = match (&old_bytes, &new_bytes) {
                 (Some(o), Some(n)) => {
                     let bin = o.contains(&0) || n.contains(&0);
                     if o == n {
-                        if explicit_exact_files.contains(&rel_str) {
+                        if explicit_exact_files.contains(&clean_rel) {
                             (FileStatus::Unmodified, bin)
                         } else {
                             continue;
                         }

@@ -682,9 +672,9 @@
                 (None, None) => continue,
             };
 
             let res = generate_file_diff(FileDiffParams {
-                path: &rel_str,
+                path: &clean_rel,
                 old_path: None,
                 old_bytes: old_bytes.as_deref(),
                 new_bytes: new_bytes.as_deref(),
                 status,

@@ -703,14 +693,14 @@
             if !is_binary {
                 if let Some(nb) = new_bytes
                     && let Ok(text) = String::from_utf8(nb)
                 {
-                    new_content_map.insert(rel_str.clone(), text);
+                    new_content_map.insert(clean_rel.clone(), text);
                 }
                 if let Some(ob) = old_bytes
                     && let Ok(text) = String::from_utf8(ob)
                 {
-                    old_content_map.insert(rel_str, text);
+                    old_content_map.insert(clean_rel, text);
                 }
             }
 
             files.push(res.file);
```

</details>

<details open>
<summary><b>crates/diffuse-git/src/mutation/checkpoint.rs</b> <code>(3.1kB −65B: -3 +2)</code></summary>

```diff
@@ -1,7 +1,7 @@
 use std::path::Path;
 
-use gix::{bstr::ByteSlice, objs::Commit, prelude::Write};
+use gix::{objs::Commit, prelude::Write};
 
 use crate::Repository;
 
 /// Canonical default Git actor signature for diffuse.

@@ -75,11 +75,10 @@
     let mut editor = head_tree.edit().ok()?;
 
     let index = open_or_create_index(repo.raw()).ok()?;
     for entry in index.entries() {
-        let path_str = entry.path(&index).to_str().ok()?;
         let kind = index_mode_to_entry_kind(entry.mode);
-        let _ = editor.upsert(path_str, kind, entry.id);
+        let _ = editor.upsert(entry.path(&index), kind, entry.id);
     }
 
     let tree_id = editor.write().ok()?;
 
```

</details>

<details open>
<summary><b>crates/diffuse-git/src/mutation/discard.rs</b> <code>(2.5kB +232B: -10 +16)</code></summary>

```diff
@@ -1,25 +1,30 @@
-use std::fs;
+use std::{fs, path::Path};
 
 use diffuse_parse::Hunk;
-use gix::bstr::BStr;
+use gix::bstr::ByteSlice;
 
 use super::{
     apply::apply_hunk_to_buffer,
     checkpoint::{create_stash_checkpoint, open_or_create_index},
 };
-use crate::Repository;
+use crate::{Repository, path::path_to_bstring};
 
 /// Discard changes in a whole file by restoring it from the index (`git
 /// checkout -- <path>`). Creates a safety stash checkpoint before discarding.
-pub fn discard_file(repo: &Repository, file_path: &str) -> Result<Option<String>, String> {
+pub fn discard_file(
+    repo: &Repository,
+    file_path: impl AsRef<Path>,
+) -> Result<Option<String>, String> {
+    let file_path = file_path.as_ref();
     let stash = create_stash_checkpoint(repo);
 
     let work_dir = repo
         .work_dir()
         .ok_or_else(|| "cannot discard in bare repository".to_string())?;
     let full_path = work_dir.join(file_path);
-    let bpath = BStr::new(file_path.as_bytes());
+    let bpath_buf = path_to_bstring(file_path);
+    let bpath = bpath_buf.as_bstr();
 
     let index = open_or_create_index(repo.raw())?;
 
     if let Ok(entry_idx) = index.entry_index_by_path(bpath) {

@@ -31,9 +36,9 @@
         if let Some(parent) = full_path.parent() {
             let _ = fs::create_dir_all(parent);
         }
         fs::write(&full_path, &blob.data)
-            .map_err(|e| format!("failed to write file '{file_path}': {e}"))?;
+            .map_err(|e| format!("failed to write file '{}': {e}", file_path.display()))?;
 
         #[cfg(unix)]
         if entry.mode == gix::index::entry::Mode::FILE_EXECUTABLE {
             use std::os::unix::fs::PermissionsExt;

@@ -49,24 +54,25 @@
 /// Discard a single hunk from the working tree.
 /// Creates a safety stash checkpoint before discarding.
 pub fn discard_hunk(
     repo: &Repository,
-    file_path: &str,
+    file_path: impl AsRef<Path>,
     hunk: &Hunk,
 ) -> Result<Option<String>, String> {
+    let file_path = file_path.as_ref();
     let stash = create_stash_checkpoint(repo);
 
     let work_dir = repo
         .work_dir()
         .ok_or_else(|| "cannot discard in bare repository".to_string())?;
     let full_path = work_dir.join(file_path);
 
-    let worktree_bytes =
-        fs::read(&full_path).map_err(|e| format!("failed to read file '{file_path}': {e}"))?;
+    let worktree_bytes = fs::read(&full_path)
+        .map_err(|e| format!("failed to read file '{}': {e}", file_path.display()))?;
 
     let reverted_bytes = apply_hunk_to_buffer(&worktree_bytes, hunk, true)?;
 
     fs::write(&full_path, &reverted_bytes)
-        .map_err(|e| format!("failed to write file '{file_path}': {e}"))?;
+        .map_err(|e| format!("failed to write file '{}': {e}", file_path.display()))?;
 
     Ok(stash)
 }
```

</details>

<details open>
<summary><b>crates/diffuse-git/src/mutation/stage.rs</b> <code>(8kB +355B: -26 +41)</code></summary>

```diff
@@ -1,37 +1,38 @@
 use std::{fs, path::Path};
 
 use diffuse_parse::Hunk;
-use gix::bstr::BStr;
+use gix::bstr::ByteSlice;
 
 use super::{
     apply::apply_hunk_to_buffer,
     checkpoint::{entry_kind_to_index_mode, file_stat, open_or_create_index},
 };
-use crate::Repository;
+use crate::{Repository, path::path_to_bstring};
 
 /// Stage a whole file from the working tree into the Git index (`git add --
 /// <path>`).
-pub fn stage_file(repo: &Repository, file_path: &str) -> Result<(), String> {
+pub fn stage_file(repo: &Repository, file_path: impl AsRef<Path>) -> Result<(), String> {
+    let file_path = file_path.as_ref();
     let work_dir = repo
         .work_dir()
         .ok_or_else(|| "cannot stage in bare repository".to_string())?;
     let full_path = work_dir.join(file_path);
-    let bpath = BStr::new(file_path.as_bytes());
+    let bpath_buf = path_to_bstring(file_path);
+    let bpath = bpath_buf.as_bstr();
 
     let mut index = open_or_create_index(repo.raw())?;
 
     if full_path.exists() {
-        let bytes =
-            fs::read(&full_path).map_err(|e| format!("failed to read file '{file_path}': {e}"))?;
+        let bytes = fs::read(&full_path)
+            .map_err(|e| format!("failed to read file '{}': {e}", file_path.display()))?;
         let blob_id = repo
             .raw()
             .write_blob(&bytes)
             .map_err(|e| format!("failed to write blob: {e}"))?;
 
-        let metadata = fs::symlink_metadata(&full_path).ok();
         #[cfg(unix)]
-        let mode = if let Some(ref m) = metadata {
+        let mode = if let Ok(m) = fs::symlink_metadata(&full_path) {
             use std::os::unix::fs::PermissionsExt;
             if m.permissions().mode() & 0o111 != 0 {
                 gix::index::entry::Mode::FILE_EXECUTABLE
             } else {

@@ -73,25 +74,24 @@
 }
 
 /// Unstage a whole file from the Git index back to HEAD (`git reset -q --
 /// <path>`).
-pub fn unstage_file(repo: &Repository, file_path: &str) -> Result<(), String> {
-    let bpath = BStr::new(file_path.as_bytes());
+pub fn unstage_file(repo: &Repository, file_path: impl AsRef<Path>) -> Result<(), String> {
+    let file_path = file_path.as_ref();
+    let bpath_buf = path_to_bstring(file_path);
+    let bpath = bpath_buf.as_bstr();
 
     let mut index = open_or_create_index(repo.raw())?;
 
     let head_entry = {
         let head_commit = repo.raw().head_commit().ok();
         let head_tree = head_commit.as_ref().and_then(|c| c.tree().ok());
         head_tree.as_ref().and_then(|t| {
-            t.lookup_entry_by_path(Path::new(file_path))
-                .ok()
-                .flatten()
-                .map(|e| {
-                    let mode = entry_kind_to_index_mode(e.mode().into());
-                    let id = e.id().detach();
-                    (mode, id)
-                })
+            t.lookup_entry_by_path(file_path).ok().flatten().map(|e| {
+                let mode = entry_kind_to_index_mode(e.mode().into());
+                let id = e.id().detach();
+                (mode, id)
+            })
         })
     };
 
     if let Some((mode, id)) = head_entry {

@@ -122,9 +122,14 @@
     Ok(())
 }
 
 /// Stage a single hunk from unstaged changes into the Git index.
-pub fn stage_hunk(repo: &Repository, file_path: &str, hunk: &Hunk) -> Result<(), String> {
+pub fn stage_hunk(
+    repo: &Repository,
+    file_path: impl AsRef<Path>,
+    hunk: &Hunk,
+) -> Result<(), String> {
+    let file_path = file_path.as_ref();
     let base_bytes =
         crate::objects::load_index_blob_bytes(repo.raw(), file_path).unwrap_or_default();
 
     let new_bytes = apply_hunk_to_buffer(&base_bytes, hunk, false)?;

@@ -133,16 +138,14 @@
         .raw()
         .write_blob(&new_bytes)
         .map_err(|e| format!("failed to write blob: {e}"))?;
 
-    let bpath = BStr::new(file_path.as_bytes());
+    let bpath_buf = path_to_bstring(file_path);
+    let bpath = bpath_buf.as_bstr();
     let mut index = open_or_create_index(repo.raw())?;
 
     let work_dir = repo.work_dir();
     let full_path = work_dir.map(|w| w.join(file_path));
-    let metadata = full_path
-        .as_ref()
-        .and_then(|p| fs::symlink_metadata(p).ok());
 
     // Clear the cached working-tree stat whenever the index blob is patched
     // independently of the full file on disk; copying the working-tree stat
     // would cause git to treat the file as clean and hide remaining unstaged

@@ -152,9 +155,12 @@
         entry.id = blob_id.detach();
         entry.stat = gix::index::entry::Stat::default();
     } else {
         #[cfg(unix)]
-        let mode = if let Some(ref m) = metadata {
+        let mode = if let Some(m) = full_path
+            .as_ref()
+            .and_then(|p| fs::symlink_metadata(p).ok())
+        {
             use std::os::unix::fs::PermissionsExt;
             if m.permissions().mode() & 0o111 != 0 {
                 gix::index::entry::Mode::FILE_EXECUTABLE
             } else {

@@ -163,9 +169,12 @@
         } else {
             gix::index::entry::Mode::FILE
         };
         #[cfg(not(unix))]
-        let mode = gix::index::entry::Mode::FILE;
+        let mode = {
+            let _ = &full_path;
+            gix::index::entry::Mode::FILE
+        };
 
         index.dangerously_push_entry(
             gix::index::entry::Stat::default(),
             blob_id.detach(),

@@ -184,19 +193,24 @@
     Ok(())
 }
 
 /// Unstage a single hunk from the Git index back to HEAD.
-pub fn unstage_hunk(repo: &Repository, file_path: &str, hunk: &Hunk) -> Result<(), String> {
+pub fn unstage_hunk(
+    repo: &Repository,
+    file_path: impl AsRef<Path>,
+    hunk: &Hunk,
+) -> Result<(), String> {
+    let file_path = file_path.as_ref();
     let index_bytes = crate::objects::load_index_blob_bytes(repo.raw(), file_path)
-        .ok_or_else(|| format!("file '{file_path}' is not in index"))?;
+        .ok_or_else(|| format!("file '{}' is not in index", file_path.display()))?;
 
     let reverted_bytes = apply_hunk_to_buffer(&index_bytes, hunk, true)?;
 
     let head_blob = {
         let head_commit = repo.raw().head_commit().ok();
         let head_tree = head_commit.as_ref().and_then(|c| c.tree().ok());
         head_tree.as_ref().and_then(|t| {
-            t.lookup_entry_by_path(Path::new(file_path))
+            t.lookup_entry_by_path(file_path)
                 .ok()
                 .flatten()
                 .and_then(|e| {
                     let id = e.id().detach();

@@ -204,14 +218,15 @@
                 })
         })
     };
 
-    let bpath = BStr::new(file_path.as_bytes());
+    let bpath_buf = path_to_bstring(file_path);
+    let bpath = bpath_buf.as_bstr();
     let mut index = open_or_create_index(repo.raw())?;
 
     let entry_idx = index
         .entry_index_by_path(bpath)
-        .map_err(|_| format!("entry '{file_path}' not found in index"))?;
+        .map_err(|_| format!("entry '{}' not found in index", file_path.display()))?;
 
     let new_id = if let Some((head_id, ref head_data)) = head_blob {
         if head_data == &reverted_bytes {
             Some(head_id)
```

</details>

<details open>
<summary><b>crates/diffuse-git/src/types/compare.rs</b> <code>(7kB +232B: -8 +13)</code></summary>

```diff
@@ -176,15 +176,16 @@
 
 /// Separate git CLI arguments into revisions and pathspecs.
 pub fn parse_git_rev_and_pathspecs(
     repo_root: Option<&std::path::Path>,
-    git_args: &[String],
-) -> (Vec<String>, Vec<String>) {
+    git_args: &[std::ffi::OsString],
+) -> (Vec<String>, Vec<std::ffi::OsString>) {
     if let Some(pos) = git_args.iter().position(|a| a == "--") {
         let revs = git_args[..pos]
             .iter()
+            .filter_map(|a| a.to_str())
             .filter(|a| !a.starts_with('-'))
-            .cloned()
+            .map(ToOwned::to_owned)
             .collect();
         let paths = git_args[pos + 1..].to_vec();
         return (revs, paths);
     }

@@ -194,19 +195,23 @@
 
     let repo = repo_root.and_then(|r| crate::repository::Repository::open(r).ok());
 
     for arg in git_args {
-        if arg.starts_with('-') {
+        let Some(arg_str) = arg.to_str() else {
+            paths.push(arg.clone());
+            continue;
+        };
+        if arg_str.starts_with('-') {
             continue;
         }
-        if arg.contains("..") || arg.contains("...") || arg.ends_with("^!") {
-            revs.push(arg.clone());
+        if arg_str.contains("..") || arg_str.contains("...") || arg_str.ends_with("^!") {
+            revs.push(arg_str.to_string());
             continue;
         }
         if let Some(ref r) = repo {
-            let is_commit = r.is_commit(arg);
+            let is_commit = r.is_commit(arg_str);
             if is_commit && revs.len() < 2 && !r.work_dir().is_some_and(|w| w.join(arg).exists()) {
-                revs.push(arg.clone());
+                revs.push(arg_str.to_string());
             } else {
                 paths.push(arg.clone());
             }
         } else {
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/diff/header.rs</b> <code>(14kB +129B: -4 +10)</code></summary>

```diff
@@ -4,9 +4,12 @@
 //! styled runs. Renderers only serialize those runs: the interactive TUI as
 //! Ratatui spans, the pager and batch printer as ANSI. Content, ordering, and
 //! colors therefore cannot drift between modes.
 
-use std::fmt::{self, Write};
+use std::{
+    fmt::{self, Write},
+    path::Path,
+};
 
 use unicode_segmentation::UnicodeSegmentation;
 use yansi::Color;
 

@@ -25,9 +28,9 @@
 #[derive(Clone, Copy, Debug, Default)]
 pub struct FileHeaderSpec<'a> {
     pub badge: Option<Badge>,
     pub is_collapsed: bool,
-    pub common_prefix: Option<&'a str>,
+    pub common_prefix: Option<&'a Path>,
 }
 
 /// Styling role of one banner run, independent of any renderer's escape
 /// syntax.

@@ -311,13 +314,16 @@
 #[must_use]
 pub fn raw_file_header_lines(file: &OutputFile) -> (String, String) {
     let old_side = match file.status {
         FileStatus::Added | FileStatus::Untracked => "/dev/null".to_string(),
-        _ => format!("a/{}", file.old_path.as_deref().unwrap_or(&file.path)),
+        _ => format!(
+            "a/{}",
+            crate::core::parse::path_display(file.old_path.as_deref().unwrap_or(&file.path))
+        ),
     };
     let new_side = match file.status {
         FileStatus::Deleted => "/dev/null".to_string(),
-        _ => format!("b/{}", file.path),
+        _ => format!("b/{}", crate::core::parse::path_display(&file.path)),
     };
     (format!("--- {old_side}"), format!("+++ {new_side}"))
 }
 
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/diff/tests.rs</b> <code>(63kB +169B: -48 +50)</code></summary>

```diff
@@ -1,4 +1,6 @@
+use std::path::PathBuf;
+
 use super::*;
 use crate::{
     Badge, DiffuseTheme,
     ansi::{ColorExt, strip_ansi},

@@ -12,12 +14,12 @@
 
 #[test]
 fn test_output_ends_with_terminal_reset() {
     let diff = "diff --git a/a.txt b/a.txt\nindex 1111111..2222222 100644\n--- a/a.txt\n+++ b/a.txt\n@@ -1,2 +1,2 @@\n-old line one\n+new line one\n";
-    let new_content = [("a.txt".to_string(), "new line one\n".to_string())]
+    let new_content = [(PathBuf::from("a.txt"), "new line one\n".to_string())]
         .into_iter()
         .collect();
-    let old_content = [("a.txt".to_string(), "old line one\n".to_string())]
+    let old_content = [(PathBuf::from("a.txt"), "old line one\n".to_string())]
         .into_iter()
         .collect();
     let out = crate::core::pipeline::run_pipeline_full(
         diff,

@@ -34,12 +36,12 @@
 
 #[test]
 fn test_render_raw_pipeline_output() {
     let diff = "diff --git a/a.txt b/a.txt\nindex 1111111..2222222 100644\n--- a/a.txt\n+++ b/a.txt\n@@ -1,2 +1,2 @@\n-old line one\n+new line one\n";
-    let new_content = [("a.txt".to_string(), "new line one\n".to_string())]
+    let new_content = [(PathBuf::from("a.txt"), "new line one\n".to_string())]
         .into_iter()
         .collect();
-    let old_content = [("a.txt".to_string(), "old line one\n".to_string())]
+    let old_content = [(PathBuf::from("a.txt"), "old line one\n".to_string())]
         .into_iter()
         .collect();
     let out = crate::core::pipeline::run_pipeline_full(
         diff,

@@ -85,10 +87,10 @@
 
 #[test]
 fn test_render_renamed_file_diff() {
     let file = OutputFile {
-        path: "src/new.rs".to_string(),
-        old_path: Some("src/old.rs".to_string()),
+        path: PathBuf::from("src/new.rs"),
+        old_path: Some(PathBuf::from("src/old.rs")),
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Renamed,
         new_line_count: 0,

@@ -123,12 +125,12 @@
 
 #[test]
 fn test_zero_notes_not_rendered() {
     let diff = "diff --git a/a.txt b/a.txt\nindex 1111111..2222222 100644\n--- a/a.txt\n+++ b/a.txt\n@@ -1,2 +1,2 @@\n-old line one\n+new line one\n";
-    let new_content = [("a.txt".to_string(), "new line one\n".to_string())]
+    let new_content = [(PathBuf::from("a.txt"), "new line one\n".to_string())]
         .into_iter()
         .collect();
-    let old_content = [("a.txt".to_string(), "old line one\n".to_string())]
+    let old_content = [(PathBuf::from("a.txt"), "old line one\n".to_string())]
         .into_iter()
         .collect();
     let out = crate::core::pipeline::run_pipeline_full(
         diff,

@@ -152,9 +154,9 @@
 
 #[test]
 fn test_nonzero_notes_still_rendered() {
     let file = OutputFile {
-        path: "src/lib.rs".to_string(),
+        path: PathBuf::from("src/lib.rs"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Modified,

@@ -167,9 +169,9 @@
         counts: diffuse_core::counts::FileCounts::default(),
         fences: vec![],
         notes: vec![OutputNote {
             id: "n1".to_string(),
-            file: "src/lib.rs".to_string(),
+            file: PathBuf::from("src/lib.rs"),
             location: diffuse_core::notes::NoteLocation::line(
                 diffuse_core::notes::DiffCoord::new_side(1),
             ),
             text: "a note".to_string(),

@@ -201,9 +203,9 @@
 
 #[test]
 fn test_write_file_header_bar_direct_buffer() {
     let mut file = OutputFile {
-        path: "src/lib.rs".to_string(),
+        path: PathBuf::from("src/lib.rs"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Modified,

@@ -269,12 +271,12 @@
 
 #[test]
 fn test_render_file_diff_resets_background_at_end_of_lines() {
     let diff = "diff --git a/a.txt b/a.txt\n--- a/a.txt\n+++ b/a.txt\n@@ -1,2 +1,2 @@\n-old line\n+new line\n";
-    let new_content = [("a.txt".to_string(), "new line\n".to_string())]
+    let new_content = [(PathBuf::from("a.txt"), "new line\n".to_string())]
         .into_iter()
         .collect();
-    let old_content = [("a.txt".to_string(), "old line\n".to_string())]
+    let old_content = [(PathBuf::from("a.txt"), "old line\n".to_string())]
         .into_iter()
         .collect();
     let out = crate::core::pipeline::run_pipeline_full(
         diff,

@@ -295,12 +297,12 @@
 
 #[test]
 fn test_render_file_diff_light_theme() {
     let diff = "diff --git a/a.txt b/a.txt\n--- a/a.txt\n+++ b/a.txt\n@@ -1,2 +1,2 @@\n-old line\n+new line\n";
-    let new_content = [("a.txt".to_string(), "new line\n".to_string())]
+    let new_content = [(PathBuf::from("a.txt"), "new line\n".to_string())]
         .into_iter()
         .collect();
-    let old_content = [("a.txt".to_string(), "old line\n".to_string())]
+    let old_content = [(PathBuf::from("a.txt"), "old line\n".to_string())]
         .into_iter()
         .collect();
     let out = crate::core::pipeline::run_pipeline_full(
         diff,

@@ -318,9 +320,9 @@
 
 #[test]
 fn test_status_suffix_unmodified_unadorned() {
     let file = diffuse_core::wire::OutputFile {
-        path: "src/untouched.rs".to_string(),
+        path: PathBuf::from("src/untouched.rs"),
         status: diffuse_core::FileStatus::Unmodified,
         ..Default::default()
     };
 

@@ -343,9 +345,9 @@
     };
     let line_note_hash =
         diffuse_core::notes::LineHash::of_rows(std::slice::from_ref(&anchored_add_row));
     let file = OutputFile {
-        path: "src/lib.rs".to_string(),
+        path: PathBuf::from("src/lib.rs"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Modified,

@@ -384,9 +386,9 @@
         fences: vec![],
         notes: vec![
             OutputNote {
                 id: "banner-note".to_string(),
-                file: "src/lib.rs".to_string(),
+                file: PathBuf::from("src/lib.rs"),
                 location: diffuse_core::notes::NoteLocation::line(
                     diffuse_core::notes::DiffCoord::new_side(999),
                 ),
                 text: "Unanchored banner note".to_string(),

@@ -397,9 +399,9 @@
                 original_source_rows: Vec::new(),
             },
             OutputNote {
                 id: "line-note".to_string(),
-                file: "src/lib.rs".to_string(),
+                file: PathBuf::from("src/lib.rs"),
                 location: diffuse_core::notes::NoteLocation::line(
                     diffuse_core::notes::DiffCoord::new_side(2),
                 ),
                 text: "Anchored line note".to_string(),

@@ -450,9 +452,9 @@
 
 #[test]
 fn test_render_file_diff_wraps_notes_at_specified_width() {
     let file = OutputFile {
-        path: "src/lib.rs".to_string(),
+        path: PathBuf::from("src/lib.rs"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Modified,

@@ -465,9 +467,9 @@
         counts: diffuse_core::counts::FileCounts::default(),
         fences: vec![],
         notes: vec![OutputNote {
             id: "wrap-note".to_string(),
-            file: "src/lib.rs".to_string(),
+            file: PathBuf::from("src/lib.rs"),
             location: diffuse_core::notes::NoteLocation::line(
                 diffuse_core::notes::DiffCoord::new_side(1),
             ),
             text: "This is a long review note with enough content that it will definitely wrap differently at narrow versus wide widths.".to_string(),

@@ -524,17 +526,17 @@
 fn test_render_file_diff_outputs_hunk_divider_between_hunks() {
     let diff = "diff --git a/a.txt b/a.txt\n--- a/a.txt\n+++ b/a.txt\n@@ -1,3 +1,3 @@\n ctx1\n-old1\n+new1\n ctx2\n@@ -20,3 +20,3 @@\n ctx3\n-old2\n+new2\n ctx4\n";
     let new_content = Some(
         [(
-            "a.txt".to_string(),
+            PathBuf::from("a.txt"),
             "ctx1\nnew1\nctx2\nctx3\nnew2\nctx4\n".to_string(),
         )]
         .into_iter()
         .collect(),
     );
     let old_content = Some(
         [(
-            "a.txt".to_string(),
+            PathBuf::from("a.txt"),
             "ctx1\nold1\nctx2\nctx3\nold2\nctx4\n".to_string(),
         )]
         .into_iter()
         .collect(),

@@ -597,14 +599,14 @@
 #[test]
 fn test_render_file_diff_extends_background_to_terminal_width() {
     let diff = "diff --git a/a.txt b/a.txt\n--- a/a.txt\n+++ b/a.txt\n@@ -1,3 +1,3 @@\n ctx1\n-old1\n+new1\n ctx2\n";
     let new_content = Some(
-        [("a.txt".to_string(), "ctx1\nnew1\nctx2\n".to_string())]
+        [(PathBuf::from("a.txt"), "ctx1\nnew1\nctx2\n".to_string())]
             .into_iter()
             .collect(),
     );
     let old_content = Some(
-        [("a.txt".to_string(), "ctx1\nold1\nctx2\n".to_string())]
+        [(PathBuf::from("a.txt"), "ctx1\nold1\nctx2\n".to_string())]
             .into_iter()
             .collect(),
     );
     let out = crate::core::pipeline::run_pipeline_full(

@@ -678,14 +680,14 @@
     let diff = format!(
         "diff --git a/a.txt b/a.txt\n--- a/a.txt\n+++ b/a.txt\n@@ -1,1 +1,1 @@\n-{long_line}\n+{long_line}\n"
     );
     let new_content = Some(
-        [("a.txt".to_string(), format!("{long_line}\n"))]
+        [(PathBuf::from("a.txt"), format!("{long_line}\n"))]
             .into_iter()
             .collect(),
     );
     let old_content = Some(
-        [("a.txt".to_string(), format!("{long_line}\n"))]
+        [(PathBuf::from("a.txt"), format!("{long_line}\n"))]
             .into_iter()
             .collect(),
     );
     let out = crate::core::pipeline::run_pipeline_full(

@@ -717,9 +719,9 @@
 
 #[test]
 fn test_write_file_header_bar_without_width_ends_with_a_gap() {
     let file = OutputFile {
-        path: "src/lib.rs".to_string(),
+        path: PathBuf::from("src/lib.rs"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Modified,

@@ -756,14 +758,14 @@
     let diff = format!(
         "diff --git a/a.txt b/a.txt\n--- a/a.txt\n+++ b/a.txt\n@@ -1,1 +1,1 @@\n-{long_line_old}\n+{long_line_new}\n"
     );
     let new_content = Some(
-        [("a.txt".to_string(), format!("{long_line_new}\n"))]
+        [(PathBuf::from("a.txt"), format!("{long_line_new}\n"))]
             .into_iter()
             .collect(),
     );
     let old_content = Some(
-        [("a.txt".to_string(), format!("{long_line_old}\n"))]
+        [(PathBuf::from("a.txt"), format!("{long_line_old}\n"))]
             .into_iter()
             .collect(),
     );
     let out = crate::core::pipeline::run_pipeline_full(

@@ -833,14 +835,14 @@
     let diff = format!(
         "diff --git a/a.txt b/a.txt\n--- a/a.txt\n+++ b/a.txt\n@@ -1,1 +1,1 @@\n-{long_line_old}\n+{long_line_new}\n"
     );
     let new_content = Some(
-        [("a.txt".to_string(), format!("{long_line_new}\n"))]
+        [(PathBuf::from("a.txt"), format!("{long_line_new}\n"))]
             .into_iter()
             .collect(),
     );
     let old_content = Some(
-        [("a.txt".to_string(), format!("{long_line_old}\n"))]
+        [(PathBuf::from("a.txt"), format!("{long_line_old}\n"))]
             .into_iter()
             .collect(),
     );
     let out = crate::core::pipeline::run_pipeline_full(

@@ -895,14 +897,14 @@
     let diff = format!(
         "diff --git a/a.txt b/a.txt\n--- a/a.txt\n+++ b/a.txt\n@@ -1,1 +1,1 @@\n-{long_line_old}\n+{long_line_new}\n"
     );
     let new_content = Some(
-        [("a.txt".to_string(), format!("{long_line_new}\n"))]
+        [(PathBuf::from("a.txt"), format!("{long_line_new}\n"))]
             .into_iter()
             .collect(),
     );
     let old_content = Some(
-        [("a.txt".to_string(), format!("{long_line_old}\n"))]
+        [(PathBuf::from("a.txt"), format!("{long_line_old}\n"))]
             .into_iter()
             .collect(),
     );
     let out = crate::core::pipeline::run_pipeline_full(

@@ -970,17 +972,17 @@
 +let val_three = 30;
 "#;
     let new_content = Some(
         [(
-            "a.txt".to_string(),
+            PathBuf::from("a.txt"),
             "let val_one = 10;\nlet val_two = 20;\nlet val_three = 30;\n".to_string(),
         )]
         .into_iter()
         .collect(),
     );
     let old_content = Some(
         [(
-            "a.txt".to_string(),
+            PathBuf::from("a.txt"),
             "let val_one = 1;\nlet val_two = 2;\nlet val_three = 3;\n".to_string(),
         )]
         .into_iter()
         .collect(),

@@ -1084,9 +1086,9 @@
 }
 
 fn banner_test_file() -> OutputFile {
     OutputFile {
-        path: "src/main.rs".to_string(),
+        path: PathBuf::from("src/main.rs"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Modified,

@@ -1165,9 +1167,9 @@
     use crate::{FileHeaderSpec, theme::Cursor};
 
     let theme = DiffuseTheme::dark();
     let mut file = banner_test_file();
-    file.old_path = Some("src/old.rs".to_string());
+    file.old_path = Some(PathBuf::from("src/old.rs"));
     let banner = file_header_banner(
         &file,
         &FileHeaderSpec {
             badge: None,

@@ -1230,9 +1232,9 @@
 
 #[test]
 fn test_raw_file_header_added_uses_dev_null() {
     let mut file = banner_test_file();
-    file.path = "new.txt".to_string();
+    file.path = PathBuf::from("new.txt");
     file.status = diffuse_core::FileStatus::Added;
     assert_eq!(
         strip_ansi(&raw_header_rendered(&file)),
         "--- /dev/null\n+++ b/new.txt\n"

@@ -1241,9 +1243,9 @@
 
 #[test]
 fn test_raw_file_header_deleted_uses_dev_null() {
     let mut file = banner_test_file();
-    file.path = "old.txt".to_string();
+    file.path = PathBuf::from("old.txt");
     file.status = diffuse_core::FileStatus::Deleted;
     assert_eq!(
         strip_ansi(&raw_header_rendered(&file)),
         "--- a/old.txt\n+++ /dev/null\n"

@@ -1252,10 +1254,10 @@
 
 #[test]
 fn test_raw_file_header_rename_uses_old_path() {
     let mut file = banner_test_file();
-    file.path = "new.txt".to_string();
-    file.old_path = Some("old.txt".to_string());
+    file.path = PathBuf::from("new.txt");
+    file.old_path = Some(PathBuf::from("old.txt"));
     file.status = diffuse_core::FileStatus::Renamed;
     assert_eq!(
         strip_ansi(&raw_header_rendered(&file)),
         "--- a/old.txt\n+++ b/new.txt\n"

@@ -1264,9 +1266,9 @@
 
 #[test]
 fn test_raw_file_header_untracked_uses_dev_null() {
     let mut file = banner_test_file();
-    file.path = "fresh.txt".to_string();
+    file.path = PathBuf::from("fresh.txt");
     file.status = diffuse_core::FileStatus::Untracked;
     assert_eq!(
         strip_ansi(&raw_header_rendered(&file)),
         "--- /dev/null\n+++ b/fresh.txt\n"

@@ -1275,12 +1277,12 @@
 
 #[test]
 fn test_raw_pipeline_output_opens_with_traditional_header() {
     let diff = "diff --git a/a.txt b/a.txt\nindex 1111111..2222222 100644\n--- a/a.txt\n+++ b/a.txt\n@@ -1,2 +1,2 @@\n-old line one\n+new line one\n";
-    let new_content = [("a.txt".to_string(), "new line one\n".to_string())]
+    let new_content = [(PathBuf::from("a.txt"), "new line one\n".to_string())]
         .into_iter()
         .collect();
-    let old_content = [("a.txt".to_string(), "old line one\n".to_string())]
+    let old_content = [(PathBuf::from("a.txt"), "old line one\n".to_string())]
         .into_iter()
         .collect();
     let out = crate::core::pipeline::run_pipeline_full(
         diff,

@@ -1436,15 +1438,15 @@
 #[test]
 fn test_render_side_by_side_diff_output() {
     let diff = "diff --git a/a.txt b/a.txt\n--- a/a.txt\n+++ b/a.txt\n@@ -1,3 +1,3 @@\n ctx line\n-old line\n+new line\n ctx line 2\n";
     let new_content = [(
-        "a.txt".to_string(),
+        PathBuf::from("a.txt"),
         "ctx line\nnew line\nctx line 2\n".to_string(),
     )]
     .into_iter()
     .collect();
     let old_content = [(
-        "a.txt".to_string(),
+        PathBuf::from("a.txt"),
         "ctx line\nold line\nctx line 2\n".to_string(),
     )]
     .into_iter()
     .collect();

@@ -1475,9 +1477,9 @@
 fn test_file_header_reordered_layout() {
     use crate::FileHeaderSpec;
 
     let mut file = OutputFile {
-        path: "app.rs".to_string(),
+        path: PathBuf::from("app.rs"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Modified,
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/markdown/diff.rs</b> <code>(16kB +136B: -15 +22)</code></summary>

```diff
@@ -1,5 +1,8 @@
-use std::borrow::Cow;
+use std::{
+    borrow::Cow,
+    path::{Path, PathBuf},
+};
 
 use super::{highlight::write_markdown_line_highlighted, options::MarkdownOptions};
 use crate::{
     ansi::optimize_ansi,

@@ -33,23 +36,33 @@
     }
     (dels, adds)
 }
 
-fn format_md_path(path: &str) -> Cow<'_, str> {
-    if path.contains('\t') {
-        Cow::Owned(path.replace('\t', "⇥"))
+fn format_md_path(path: &Path) -> Cow<'_, str> {
+    let display = crate::core::parse::path_display(path);
+    if display.contains('\t') {
+        Cow::Owned(display.replace('\t', "⇥"))
     } else {
-        Cow::Borrowed(path)
+        display
+    }
+}
+
+fn format_md_rename_path(old_path: &Path, new_path: &Path) -> String {
+    let formatted = crate::core::wire::format_rename_path(old_path, new_path);
+    if formatted.contains('\t') {
+        formatted.replace('\t', "⇥")
+    } else {
+        formatted
     }
 }
 
 /// Lightweight per-file summary metadata extracted from an [`OutputFile`] so
 /// parallel Markdown rendering workers can drop each [`OutputFile`] immediately
 /// after rendering its body while still emitting the top-level summary table.
 #[derive(Debug, Clone, PartialEq, Eq)]
 pub struct MarkdownFileSummary {
-    pub path: String,
-    pub old_path: Option<String>,
+    pub path: PathBuf,
+    pub old_path: Option<PathBuf>,
     pub display_status: String,
     pub dels: usize,
     pub adds: usize,
 }

@@ -115,12 +128,9 @@
         push_md_line(&mut out, "|---|---|---|---|", options.colorize, &theme);
         for s in summaries {
             let path_display = if let Some(ref old_path) = s.old_path {
                 if old_path != &s.path {
-                    crate::core::wire::format_rename_path(
-                        &format_md_path(old_path),
-                        &format_md_path(&s.path),
-                    )
+                    format_md_rename_path(old_path, &s.path)
                 } else {
                     format_md_path(&s.path).into_owned()
                 }
             } else {

@@ -165,12 +175,9 @@
     let (dels, adds) = file_raw_counts(file);
     let stats = format!("{}: -{} +{}", file.display_status(), dels, adds);
     let md_path = if let Some(ref old_path) = file.old_path {
         if old_path != &file.path {
-            crate::core::wire::format_rename_path(
-                &format_md_path(old_path),
-                &format_md_path(&file.path),
-            )
+            format_md_rename_path(old_path, &file.path)
         } else {
             format_md_path(&file.path).into_owned()
         }
     } else {
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/markdown/tests.rs</b> <code>(48kB +97B: -24 +26)</code></summary>

```diff
@@ -1,4 +1,6 @@
+use std::path::PathBuf;
+
 use diffuse_syntax::color::TokenColor;
 
 use super::*;
 use crate::{

@@ -21,9 +23,9 @@
 fn sample_output() -> PipelineOutput {
     PipelineOutput {
         files: vec![
             OutputFile {
-                path: "src/main.rs".to_string(),
+                path: PathBuf::from("src/main.rs"),
                 old_path: None,
                 old_mode: None,
                 new_mode: None,
                 status: diffuse_core::FileStatus::Modified,

@@ -100,9 +102,9 @@
                 },
                 fences: vec![],
                 notes: vec![OutputNote {
                     id: "n1".to_string(),
-                    file: "src/main.rs".to_string(),
+                    file: PathBuf::from("src/main.rs"),
                     location: diffuse_core::notes::NoteLocation::line(
                         diffuse_core::notes::DiffCoord::new_side(2),
                     ),
                     text: "Great greeting update!".to_string(),

@@ -119,9 +121,9 @@
                 new_bytes: Some(0),
                 raw_source: None,
             },
             OutputFile {
-                path: "README.md".to_string(),
+                path: PathBuf::from("README.md"),
                 old_path: None,
                 old_mode: None,
                 new_mode: None,
                 status: diffuse_core::FileStatus::Added,

@@ -303,9 +305,9 @@
 fn test_render_markdown_single_file_and_multi_line_notes_and_empty_hunks() {
     let output = PipelineOutput {
         files: vec![
             OutputFile {
-                path: "src/lib.rs".to_string(),
+                path: PathBuf::from("src/lib.rs"),
                 old_path: None,
                 old_mode: None,
                 new_mode: None,
                 status: diffuse_core::FileStatus::Deleted,

@@ -364,9 +366,9 @@
                 },
                 fences: vec![],
                 notes: vec![OutputNote {
                     id: "n2".to_string(),
-                    file: "src/lib.rs".to_string(),
+                    file: PathBuf::from("src/lib.rs"),
                     location: diffuse_core::notes::NoteLocation::range(
                         diffuse_core::notes::DiffCoord::old_side(10),
                         diffuse_core::notes::DiffCoord::old_side(15),
                     ),

@@ -384,9 +386,9 @@
                 new_bytes: Some(0),
                 raw_source: None,
             },
             OutputFile {
-                path: "empty.txt".to_string(),
+                path: PathBuf::from("empty.txt"),
                 old_path: None,
                 old_mode: None,
                 new_mode: None,
                 status: diffuse_core::FileStatus::Modified,

@@ -439,9 +441,9 @@
 #[test]
 fn test_render_markdown_language_profile_syntax_highlighting() {
     let output = PipelineOutput {
         files: vec![OutputFile {
-            path: "src/algo.rs".to_string(),
+            path: PathBuf::from("src/algo.rs"),
             old_path: None,
             old_mode: None,
             new_mode: None,
             status: diffuse_core::FileStatus::Modified,

@@ -517,9 +519,9 @@
 fn test_render_markdown_untracked_files_collapsed_by_default() {
     let output = PipelineOutput {
         files: vec![
             OutputFile {
-                path: "tracked.rs".to_string(),
+                path: PathBuf::from("tracked.rs"),
                 old_path: None,
                 old_mode: None,
                 new_mode: None,
                 status: diffuse_core::FileStatus::Modified,

@@ -539,9 +541,9 @@
                 new_bytes: Some(0),
                 raw_source: None,
             },
             OutputFile {
-                path: "untracked.rs".to_string(),
+                path: PathBuf::from("untracked.rs"),
                 old_path: None,
                 old_mode: None,
                 new_mode: None,
                 status: diffuse_core::FileStatus::Untracked,

@@ -577,10 +579,10 @@
 #[test]
 fn test_render_markdown_renamed_files_show_arrow_and_collapsed_by_default() {
     let output = PipelineOutput {
         files: vec![OutputFile {
-            path: "src/new.rs".to_string(),
-            old_path: Some("src/old.rs".to_string()),
+            path: PathBuf::from("src/new.rs"),
+            old_path: Some(PathBuf::from("src/old.rs")),
             old_mode: None,
             new_mode: None,
             status: diffuse_core::FileStatus::Renamed,
             new_line_count: 5,

@@ -613,10 +615,10 @@
 
     // Renamed file WITH content changes is open by default
     let output_with_changes = PipelineOutput {
         files: vec![OutputFile {
-            path: "src/new.rs".to_string(),
-            old_path: Some("src/old.rs".to_string()),
+            path: PathBuf::from("src/new.rs"),
+            old_path: Some(PathBuf::from("src/old.rs")),
             old_mode: None,
             new_mode: None,
             status: diffuse_core::FileStatus::Renamed,
             new_line_count: 5,

@@ -667,9 +669,9 @@
 #[test]
 fn test_render_markdown_fenced_code_blocks_syntax_highlighting() {
     let output = PipelineOutput {
         files: vec![OutputFile {
-            path: "README.md".to_string(),
+            path: PathBuf::from("README.md"),
             old_path: None,
             old_mode: None,
             new_mode: None,
             status: diffuse_core::FileStatus::Modified,

@@ -775,9 +777,9 @@
 #[test]
 fn test_render_markdown_diff_prefix_resets_fg_color() {
     let output = PipelineOutput {
         files: vec![OutputFile {
-            path: "plan.md".to_string(),
+            path: PathBuf::from("plan.md"),
             old_path: None,
             old_mode: None,
             new_mode: None,
             status: diffuse_core::FileStatus::Modified,

@@ -835,9 +837,9 @@
 #[test]
 fn test_render_markdown_raw_hunks_deletions_before_additions() {
     let output = PipelineOutput {
         files: vec![OutputFile {
-            path: "src/lib.rs".to_string(),
+            path: PathBuf::from("src/lib.rs"),
             old_path: None,
             old_mode: None,
             new_mode: None,
             status: diffuse_core::FileStatus::Modified,

@@ -947,9 +949,9 @@
 fn test_render_markdown_paths_preserve_spaces_and_indicate_tabs() {
     let output = PipelineOutput {
         files: vec![
             OutputFile {
-                path: "file with space ".to_string(),
+                path: PathBuf::from("file with space "),
                 old_path: None,
                 old_mode: None,
                 new_mode: None,
                 status: diffuse_core::FileStatus::Modified,

@@ -969,9 +971,9 @@
                 new_bytes: Some(0),
                 raw_source: None,
             },
             OutputFile {
-                path: "file\twith\ttab".to_string(),
+                path: PathBuf::from("file\twith\ttab"),
                 old_path: None,
                 old_mode: None,
                 new_mode: None,
                 status: diffuse_core::FileStatus::Added,

@@ -1008,9 +1010,9 @@
     let mut output = sample_output();
     output.files[0].notes = vec![
         OutputNote {
             id: "n_open".to_string(),
-            file: "src/main.rs".to_string(),
+            file: PathBuf::from("src/main.rs"),
             location: diffuse_core::notes::NoteLocation::line(
                 diffuse_core::notes::DiffCoord::new_side(2),
             ),
             text: "Open comment".to_string(),

@@ -1021,9 +1023,9 @@
             original_source_rows: Vec::new(),
         },
         OutputNote {
             id: "n_in_progress".to_string(),
-            file: "src/main.rs".to_string(),
+            file: PathBuf::from("src/main.rs"),
             location: diffuse_core::notes::NoteLocation::line(
                 diffuse_core::notes::DiffCoord::new_side(5),
             ),
             text: "In progress comment".to_string(),

@@ -1034,9 +1036,9 @@
             original_source_rows: Vec::new(),
         },
         OutputNote {
             id: "n_resolved".to_string(),
-            file: "src/main.rs".to_string(),
+            file: PathBuf::from("src/main.rs"),
             location: diffuse_core::notes::NoteLocation::line(
                 diffuse_core::notes::DiffCoord::new_side(8),
             ),
             text: "Resolved comment".to_string(),

@@ -1071,9 +1073,9 @@
     let mut output = sample_output();
     output.files[0].counts.resolved_notes = 2;
     output.files[0].notes = vec![OutputNote {
         id: "n_open".to_string(),
-        file: "src/main.rs".to_string(),
+        file: PathBuf::from("src/main.rs"),
         location: diffuse_core::notes::NoteLocation::line(
             diffuse_core::notes::DiffCoord::new_side(2),
         ),
         text: "Open comment".to_string(),

@@ -1101,9 +1103,9 @@
 fn test_render_markdown_multi_line_note_location() {
     let mut output = sample_output();
     output.files[0].notes = vec![OutputNote {
         id: "n_src".to_string(),
-        file: "src/main.rs".to_string(),
+        file: PathBuf::from("src/main.rs"),
         location: diffuse_core::notes::NoteLocation::range(
             diffuse_core::notes::DiffCoord::new_side(2),
             diffuse_core::notes::DiffCoord::new_side(3),
         ),

@@ -1204,9 +1206,9 @@
 fn test_render_markdown_note_with_nested_source_diff_code_block() {
     let mut output = sample_output();
     output.files[0].notes = vec![OutputNote {
         id: "note-1".to_string(),
-        file: "src/main.rs".to_string(),
+        file: PathBuf::from("src/main.rs"),
         location: diffuse_core::notes::NoteLocation::line(
             diffuse_core::notes::DiffCoord::new_side(10),
         ),
         text: "Please refactor this".to_string(),
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/theme/detect.rs</b> <code>(11kB +20B: -3 +3)</code></summary>

```diff
@@ -1,11 +1,11 @@
 //! Dynamic terminal mode and background luminance detection subsystem.
 
+use std::{env, str, time::Duration};
+#[cfg(unix)]
 use std::{
-    env,
     io::{self, IsTerminal, Write},
-    str,
-    time::{Duration, Instant},
+    time::Instant,
 };
 
 /// OSC 11 query requesting the terminal's default background color.
 pub const OSC11_QUERY: &[u8] = b"\x1b]11;?\x1b\\";
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/theme/loader.rs</b> <code>(12kB +0.6kB: -21 +41)</code></summary>

```diff
@@ -13,9 +13,13 @@
 //! `'static` reference on first use, satisfying the zero-copy
 //! [`DiffuseTheme::palette`] contract without introducing a runtime
 //! allocation path in the renderer.
 
-use std::{fs, io, path::PathBuf};
+use std::{
+    ffi::{OsStr, OsString},
+    fs, io,
+    path::{Path, PathBuf},
+};
 
 use thiserror::Error;
 
 use super::{DiffuseTheme, ThemePalette, ThemeParseError, toml::parse_theme_str};

@@ -28,27 +32,27 @@
 /// Errors returned by [`load_theme`].
 #[derive(Debug, Error)]
 pub enum ThemeLoadError {
     /// No file, builtin, or XDG theme matched the supplied name.
-    #[error("theme not found: '{name}'")]
+    #[error("theme not found: '{}'", name.to_string_lossy())]
     NotFound {
         /// The unresolved name or path.
-        name: String,
+        name: OsString,
     },
     /// The theme file was found but its TOML or schema is invalid.
-    #[error("theme parse error in '{path}': {source}")]
+    #[error("theme parse error in '{}': {source}", path.display())]
     Parse {
         /// The file path that failed to parse.
-        path: String,
+        path: PathBuf,
         /// The underlying parse error.
         #[source]
         source: ThemeParseError,
     },
     /// An I/O error prevented reading the theme file.
-    #[error("theme I/O error reading '{path}': {source}")]
+    #[error("theme I/O error reading '{}': {source}", path.display())]
     Io {
         /// The file path that could not be read.
-        path: String,
+        path: PathBuf,
         /// The underlying I/O error.
         #[source]
         source: io::Error,
     },

@@ -68,17 +72,20 @@
 /// # Errors
 ///
 /// Returns [`ThemeLoadError`] when no matching theme is found, the TOML/schema
 /// is invalid, or an I/O error prevents reading a candidate file.
-pub fn load_theme(name_or_path: &str) -> Result<DiffuseTheme, ThemeLoadError> {
+pub fn load_theme(name_or_path: impl AsRef<OsStr>) -> Result<DiffuseTheme, ThemeLoadError> {
+    let name_or_path = name_or_path.as_ref();
     // Tier 1: explicit file path.
-    let path = std::path::Path::new(name_or_path);
+    let path = Path::new(name_or_path);
     if path.exists() {
         return load_from_path(path);
     }
 
     // Tier 2: builtin name (also handles "auto").
-    if let Some(theme) = DiffuseTheme::from_name(name_or_path) {
+    if let Some(name) = name_or_path.to_str()
+        && let Some(theme) = DiffuseTheme::from_name(name)
+    {
         return Ok(theme);
     }
 
     // Tier 3: XDG config discovery.

@@ -88,9 +95,9 @@
         }
     }
 
     Err(ThemeLoadError::NotFound {
-        name: name_or_path.to_owned(),
+        name: name_or_path.to_os_string(),
     })
 }
 
 // ── Internal helpers ─────────────────────────────────────────────────────────

@@ -100,16 +107,15 @@
 /// The compiled [`ThemePalette`] is heap-allocated and leaked into a stable
 /// `'static` reference so that the returned [`DiffuseTheme`] satisfies its
 /// `palette: &'static ThemePalette` contract without retaining a borrow into
 /// a local `ParsedTheme`.
-fn load_from_path(path: &std::path::Path) -> Result<DiffuseTheme, ThemeLoadError> {
-    let path_str = path.display().to_string();
+fn load_from_path(path: &Path) -> Result<DiffuseTheme, ThemeLoadError> {
     let source = fs::read_to_string(path).map_err(|source| ThemeLoadError::Io {
-        path: path_str.clone(),
+        path: path.to_path_buf(),
         source,
     })?;
     let parsed = parse_theme_str(&source).map_err(|source| ThemeLoadError::Parse {
-        path: path_str,
+        path: path.to_path_buf(),
         source,
     })?;
     Ok(materialize(parsed))
 }

@@ -130,10 +136,11 @@
 /// order:
 ///
 /// 1. `$XDG_CONFIG_HOME/diffuse/themes/<name>.toml`
 /// 2. `~/.config/diffuse/themes/<name>.toml`
-fn xdg_theme_candidates(name: &str) -> Vec<PathBuf> {
-    let file_name = format!("{name}.toml");
+fn xdg_theme_candidates(name: &OsStr) -> Vec<PathBuf> {
+    let mut file_name = name.to_os_string();
+    file_name.push(".toml");
     let mut candidates = Vec::with_capacity(2);
 
     if let Some(xdg_home) = std::env::var_os("XDG_CONFIG_HOME") {
         let mut p = PathBuf::from(xdg_home);

@@ -193,27 +200,27 @@
     #[test]
     fn test_load_theme_from_file_dark_base() {
         let mut tmp = tempfile::NamedTempFile::new().unwrap();
         tmp.write_all(MINIMAL_DARK_TOML.as_bytes()).unwrap();
-        let theme = load_theme(tmp.path().to_str().unwrap()).unwrap();
+        let theme = load_theme(tmp.path()).unwrap();
         assert_eq!(theme.name, "test-custom");
         assert_eq!(theme.mode, Mode::Dark);
     }
 
     #[test]
     fn test_load_theme_from_file_light_base() {
         let mut tmp = tempfile::NamedTempFile::new().unwrap();
         tmp.write_all(MINIMAL_LIGHT_TOML.as_bytes()).unwrap();
-        let theme = load_theme(tmp.path().to_str().unwrap()).unwrap();
+        let theme = load_theme(tmp.path()).unwrap();
         assert_eq!(theme.name, "test-custom-light");
         assert_eq!(theme.mode, Mode::Light);
     }
 
     #[test]
     fn test_load_theme_malformed_toml_returns_parse_error() {
         let mut tmp = tempfile::NamedTempFile::new().unwrap();
         tmp.write_all(MALFORMED_TOML.as_bytes()).unwrap();
-        let err = load_theme(tmp.path().to_str().unwrap()).unwrap_err();
+        let err = load_theme(tmp.path()).unwrap_err();
         assert!(
             matches!(err, ThemeLoadError::Parse { .. }),
             "expected Parse error, got: {err}"
         );

@@ -311,9 +318,22 @@
 
     #[test]
     fn test_theme_load_error_not_found_message() {
         let err = ThemeLoadError::NotFound {
-            name: "solarized".to_string(),
+            name: OsString::from("solarized"),
         };
         assert_eq!(err.to_string(), "theme not found: 'solarized'");
     }
+
+    #[cfg(unix)]
+    #[test]
+    fn test_load_theme_from_non_utf8_path() {
+        use std::{ffi::OsStr, os::unix::ffi::OsStrExt};
+
+        let dir = tempfile::TempDir::new().unwrap();
+        let theme_path = dir.path().join(OsStr::from_bytes(b"custom_\xff.toml"));
+        std::fs::write(&theme_path, MINIMAL_DARK_TOML).unwrap();
+        let theme = load_theme(&theme_path).unwrap();
+        assert_eq!(theme.name, "test-custom");
+        assert_eq!(theme.mode, Mode::Dark);
+    }
 }
```

</details>

<details open>
<summary><b>crates/diffuse-syntax/src/registry/map.rs</b> <code>(26kB +2.2kB: -0 +50)</code></summary>

```diff
@@ -590,8 +590,58 @@
             let non_utf8_ext = Path::new(OsStr::from_bytes(b"file.\xff"));
             assert_eq!(lang_ext_for_path(non_utf8_ext), None);
             assert!(lang_profile_for_path(non_utf8_ext).is_none());
         }
+
+        // macOS APFS NFD decomposed Unicode in parent dirs and stems.
+        let nfd_lock = Path::new("dir/caf\u{0065}\u{0301}/Cargo.lock");
+        assert!(cargo_lock.matches_path(nfd_lock));
+        assert_eq!(lang_ext_for_path(nfd_lock), Some("toml"));
+        let nfd_cfg = Path::new("caf\u{0065}\u{0301}/.cargo/config");
+        assert!(cargo_cfg.matches_path(nfd_cfg));
+        assert_eq!(lang_ext_for_path(nfd_cfg), Some("toml"));
+        let nfd_rs = Path::new("caf\u{0065}\u{0301}.rs");
+        assert_eq!(lang_ext_for_path(nfd_rs), Some("rs"));
+
+        // Windows backslash paths and lone UTF-16 surrogates (WTF-8).
+        #[cfg(windows)]
+        {
+            use std::{ffi::OsString, os::windows::ffi::OsStringExt};
+
+            assert_eq!(
+                lang_ext_for_path(Path::new(r"C:\Users\me\.cargo\config")),
+                Some("toml")
+            );
+            assert_eq!(
+                lang_ext_for_path(Path::new(r"crates\foo\Cargo.lock")),
+                Some("toml")
+            );
+            assert_eq!(
+                lang_ext_for_path(Path::new(r"deploy\.env.local")),
+                Some("sh")
+            );
+
+            let mut wide: Vec<u16> = r"dir_".encode_utf16().collect();
+            wide.push(0xD800);
+            let mut lock_wide = wide.clone();
+            lock_wide.extend(r"\Cargo.lock".encode_utf16());
+            let lock_path = PathBuf::from(OsString::from_wide(&lock_wide));
+            assert!(cargo_lock.matches_path(&lock_path));
+            assert_eq!(lang_ext_for_path(&lock_path), Some("toml"));
+
+            let mut cfg_wide = wide.clone();
+            cfg_wide.extend(r"\.cargo\config".encode_utf16());
+            let cfg_path = PathBuf::from(OsString::from_wide(&cfg_wide));
+            assert!(cargo_cfg.matches_path(&cfg_path));
+            assert_eq!(lang_ext_for_path(&cfg_path), Some("toml"));
+
+            let mut stem_wide = wide;
+            stem_wide.extend(r"\cfg.toml".encode_utf16());
+            let stem_path = PathBuf::from(OsString::from_wide(&stem_wide));
+            assert!(toml_ext.matches_path(&stem_path));
+            assert!(FilePattern::BasenameGlob("*.toml").matches_path(&stem_path));
+            assert_eq!(lang_ext_for_path(&stem_path), Some("toml"));
+        }
     }
 
     #[test]
     fn test_builtin_rules_and_custom_rule_overrides() {
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/actions/tests.rs</b> <code>(12kB +132B: -13 +17)</code></summary>

```diff
@@ -1,5 +1,9 @@
-use std::{fs, path::PathBuf};
+use std::{
+    ffi::OsString,
+    fs,
+    path::{Path, PathBuf},
+};
 
 use diffuse_git::testing::{commit_files, init_repo};
 
 use super::*;

@@ -222,9 +226,9 @@
     let original_b_hunk = state
         .output
         .files
         .iter()
-        .find(|f| f.path == "b.txt")
+        .find(|f| f.path == Path::new("b.txt"))
         .unwrap()
         .hunks[0]
         .clone();
 

@@ -235,17 +239,17 @@
     )
     .unwrap();
 
     // Reload only file.rs
-    let count = reload_specific_files(&mut state, &["file.rs".to_string()]).unwrap();
+    let count = reload_specific_files(&mut state, &[PathBuf::from("file.rs")]).unwrap();
     assert_eq!(count, 1);
     assert_eq!(state.output.files.len(), 2);
 
     let updated_file_rs = state
         .output
         .files
         .iter()
-        .find(|f| f.path == "file.rs")
+        .find(|f| f.path == Path::new("file.rs"))
         .unwrap();
     let all_text = updated_file_rs.hunks[0]
         .rows
         .iter()

@@ -260,9 +264,9 @@
     let untouched_b = state
         .output
         .files
         .iter()
-        .find(|f| f.path == "b.txt")
+        .find(|f| f.path == Path::new("b.txt"))
         .unwrap();
     assert_eq!(
         untouched_b.hunks[0].rows, original_b_hunk.rows,
         "b.txt must be untouched"

@@ -272,12 +276,12 @@
     fs::write(repo_root.join("b.txt"), "original b\n").unwrap();
 
     // Reload b.txt -> since it has no diff hunks, it must be removed from
     // output.files
-    let count2 = reload_specific_files(&mut state, &["b.txt".to_string()]).unwrap();
+    let count2 = reload_specific_files(&mut state, &[PathBuf::from("b.txt")]).unwrap();
     assert_eq!(count2, 1);
     assert_eq!(state.output.files.len(), 1, "clean b.txt must be removed");
-    assert_eq!(state.output.files[0].path, "file.rs");
+    assert_eq!(state.output.files[0].path, Path::new("file.rs"));
 
     // 3. Reload empty list
     assert_eq!(reload_specific_files(&mut state, &[]).unwrap(), 0);
 }

@@ -314,9 +318,9 @@
     // 1. State scoped to explicit unmodified file `clean.rs`.
     let spec = diffuse_core::ReviewSpec::git(
         &repo_root,
         diffuse_core::GitCompare::Worktree,
-        vec!["clean.rs".to_string()],
+        vec![OsString::from("clean.rs")],
         Some(diffuse_core::NotesScope::new(
             notes_path.clone(),
             "test",
             None,

@@ -337,9 +341,9 @@
         state.output.files.len(),
         1,
         "reload_diff must not leak unrelated dirty files when pathspecs are set"
     );
-    assert_eq!(state.output.files[0].path, "clean.rs");
+    assert_eq!(state.output.files[0].path, Path::new("clean.rs"));
     assert_eq!(
         state.output.files[0].status,
         diffuse_core::FileStatus::Unmodified
     );

@@ -351,9 +355,9 @@
         state.output.files.len(),
         1,
         "toggle_staged_action must preserve pathspecs"
     );
-    assert_eq!(state.output.files[0].path, "clean.rs");
+    assert_eq!(state.output.files[0].path, Path::new("clean.rs"));
     assert_eq!(
         state.output.files[0].status,
         diffuse_core::FileStatus::Unmodified
     );

@@ -362,9 +366,9 @@
     //    keep it visible as Unmodified on targeted reload.
     let spec_file = diffuse_core::ReviewSpec::git(
         &repo_root,
         diffuse_core::GitCompare::Worktree,
-        vec!["file.rs".to_string()],
+        vec![OsString::from("file.rs")],
         Some(diffuse_core::NotesScope::new(notes_path, "test", None)),
     );
     let mut state2 = AppState::from_spec(
         diffuse_core::wire::PipelineOutput {

@@ -384,11 +388,11 @@
 
     // Revert file.rs to HEAD content.
     let head_bytes = repo.load_blob("HEAD", "file.rs").unwrap().data;
     fs::write(repo_root.join("file.rs"), head_bytes).unwrap();
-    reload_specific_files(&mut state2, &["file.rs".to_string()]).unwrap();
+    reload_specific_files(&mut state2, &[PathBuf::from("file.rs")]).unwrap();
     assert_eq!(state2.output.files.len(), 1);
-    assert_eq!(state2.output.files[0].path, "file.rs");
+    assert_eq!(state2.output.files[0].path, Path::new("file.rs"));
     assert_eq!(
         state2.output.files[0].status,
         diffuse_core::FileStatus::Unmodified
     );
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/init.rs</b> <code>(10kB +17B: -2 +2)</code></summary>

```diff
@@ -1,5 +1,5 @@
-use std::{collections::HashSet, path::PathBuf, time::Instant};
+use std::{collections::HashSet, ffi::OsString, path::PathBuf, time::Instant};
 
 use super::AppState;
 use crate::{
     core::{

@@ -232,9 +232,9 @@
 
     pub fn with_repo_context(
         self,
         repo_root: PathBuf,
-        git_revs: Vec<String>,
+        git_revs: Vec<OsString>,
         staged: bool,
     ) -> Self {
         let (revs, paths) = diffuse_core::parse_git_rev_and_pathspecs(Some(&repo_root), &git_revs);
         let compare = diffuse_git::Repository::open(&repo_root)
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/mod.rs</b> <code>(9kB +20B: -1 +2)</code></summary>

```diff
@@ -1,8 +1,9 @@
 //! TUI App State Machine, Layout Engine & Flat Visual Row Navigation.
 
 use std::{
     collections::HashSet,
+    path::PathBuf,
     sync::{Arc, mpsc},
     time::Instant,
 };
 

@@ -157,9 +158,9 @@
     /// Targeted notes re-stream requested by an in-process note mutation, with
     /// the file paths noted *before* the mutation (so deleting the last note on
     /// a synthetic file still re-streams it for removal). The event loop
     /// consumes it to re-stream only the affected files.
-    pub pending_notes_reload: Option<Vec<String>>,
+    pub pending_notes_reload: Option<Vec<PathBuf>>,
     pub commit_range: Option<String>,
     pub last_stream_activity: Option<Instant>,
     pub start_time: Instant,
     pub expand_lines: usize,
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/query.rs</b> <code>(6kB +50B: -5 +5)</code></summary>

```diff
@@ -40,17 +40,17 @@
             let hunk = hunks.get(hunk_idx).unwrap_or_else(|| {
                 panic!(
                     "FlatRow hunk_idx {} out of bounds for '{}' (has {} hunks)",
                     hunk_idx,
-                    file.path,
+                    file.path.display(),
                     hunks.len()
                 )
             });
             Some(hunk.rows.get(row_idx).unwrap_or_else(|| {
                 panic!(
                     "FlatRow row_idx {} out of bounds for '{}' hunk {} (has {} rows)",
                     row_idx,
-                    file.path,
+                    file.path.display(),
                     hunk_idx,
                     hunk.rows.len()
                 )
             }))

@@ -58,26 +58,26 @@
             Some(file.rows.get(row_idx).unwrap_or_else(|| {
                 panic!(
                     "FlatRow row_idx {} out of bounds for '{}' (has {} visible rows)",
                     row_idx,
-                    file.path,
+                    file.path.display(),
                     file.rows.len()
                 )
             }))
         } else {
             let hunk = file.hunks.get(hunk_idx).unwrap_or_else(|| {
                 panic!(
                     "FlatRow hunk_idx {} out of bounds for '{}' (has {} hunks)",
                     hunk_idx,
-                    file.path,
+                    file.path.display(),
                     file.hunks.len()
                 )
             });
             Some(hunk.rows.get(row_idx).unwrap_or_else(|| {
                 panic!(
                     "FlatRow row_idx {} out of bounds for '{}' hunk {} (has {} rows)",
                     row_idx,
-                    file.path,
+                    file.path.display(),
                     hunk_idx,
                     hunk.rows.len()
                 )
             }))
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/tests.rs</b> <code>(183kB +217B: -44 +47)</code></summary>

```diff
@@ -1,8 +1,8 @@
 use std::{
     collections::HashMap,
     fs,
-    path::Path,
+    path::{Path, PathBuf},
     time::{Duration, Instant},
 };
 
 use ratatui::{Terminal, backend::TestBackend};

@@ -32,17 +32,17 @@
  }
 "#;
     let prefix: String = (1..1025).map(|i| format!("line {i}\n")).collect();
     let new_content = [(
-        "filesystem.rs".to_string(),
+        PathBuf::from("filesystem.rs"),
         format!(
             "{prefix}    let x = 1;\n    // new comment — em dash updated\n    let y = 2;\n}}\n"
         ),
     )]
     .into_iter()
     .collect();
     let old_content = [(
-        "filesystem.rs".to_string(),
+        PathBuf::from("filesystem.rs"),
         format!("{prefix}    let x = 1;\n    // old comment — em dash\n}}\n"),
     )]
     .into_iter()
     .collect();

@@ -87,16 +87,16 @@
 +    let y = 2;
  }
 "#;
     let new_content = [(
-        "filesystem.rs".to_string(),
+        PathBuf::from("filesystem.rs"),
         "fn test() {\n    let x = 1;\n    // new comment — em dash updated\n    let y = 2;\n}\n"
             .to_string(),
     )]
     .into_iter()
     .collect();
     let old_content = [(
-        "filesystem.rs".to_string(),
+        PathBuf::from("filesystem.rs"),
         "fn test() {\n    let x = 1;\n    // old comment — em dash\n}\n".to_string(),
     )]
     .into_iter()
     .collect();

@@ -442,15 +442,15 @@
 #[test]
 fn test_raw_diff_exact_input_reproduction() {
     let diff = "diff --git a/cache.rs b/cache.rs\n--- a/cache.rs\n+++ b/cache.rs\n@@ -1,4 +1,4 @@\n-fn a() {\n-    let x = 1;\n-    let y = 2;\n+fn a() {\n+    let x = 10;\n+    let y = 20;\n }\n";
     let new_content = [(
-        "cache.rs".to_string(),
+        PathBuf::from("cache.rs"),
         "fn a() {\n    let x = 10;\n    let y = 20;\n}\n".to_string(),
     )]
     .into_iter()
     .collect();
     let old_content = [(
-        "cache.rs".to_string(),
+        PathBuf::from("cache.rs"),
         "fn a() {\n    let x = 1;\n    let y = 2;\n}\n".to_string(),
     )]
     .into_iter()
     .collect();

@@ -507,9 +507,9 @@
             diff.push_str(&format!(" line {i}\n"));
             lines.push(format!(" line {i}"));
         }
     }
-    let new_content = [("test.rs".to_string(), lines.join("\n") + "\n")]
+    let new_content = [(PathBuf::from("test.rs"), lines.join("\n") + "\n")]
         .into_iter()
         .collect();
     let out = run_pipeline_full(diff, Some(new_content), None, PipelineOptions::default());
     let mut state = AppState::new(

@@ -554,9 +554,9 @@
 @@ -1,3 +1,3 @@
  -let short = 1;
  +let short = 2;
  "#;
-    let new_content = [("test.rs".to_string(), "let short = 2;\n".to_string())]
+    let new_content = [(PathBuf::from("test.rs"), "let short = 2;\n".to_string())]
         .into_iter()
         .collect();
     let out = run_pipeline_full(diff, Some(new_content), None, PipelineOptions::default());
     let mut state = AppState::new(

@@ -587,9 +587,9 @@
 @@ -1,0 +1,1 @@
 +6. Segment Rule: Each upper captures the contiguous run of read-only layers directly beneath it.
 "#;
     let new_content = [(
-            "test.rs".to_string(),
+            PathBuf::from("test.rs"),
             "6. Segment Rule: Each upper captures the contiguous run of read-only layers directly beneath it.\n".to_string(),
         )]
         .into_iter()
         .collect();

@@ -631,15 +631,15 @@
   context line 83
   context line 84
  "#;
     let new_content = [(
-            "cache.rs".to_string(),
+            PathBuf::from("cache.rs"),
             "context line 80\ncontext line 81\n/// LRU cache for path resolution results with modtime validation and\ncontext line 83\ncontext line 84\n".to_string(),
         )]
         .into_iter()
         .collect();
     let old_content = [(
-            "cache.rs".to_string(),
+            PathBuf::from("cache.rs"),
             "context line 80\ncontext line 81\n/// LRU cache for path resolution results with modtime validation.\ncontext line 83\ncontext line 84\n".to_string(),
         )]
         .into_iter()
         .collect();

@@ -1025,9 +1025,9 @@
     let fi = state
         .output
         .files
         .iter()
-        .position(|f| f.path.contains("collapse/mod.rs"))
+        .position(|f| f.path.to_string_lossy().contains("collapse/mod.rs"))
         .expect("collapse/mod.rs must exist");
 
     // Initial hunk count for collapse/mod.rs
     let init_hunk_count = state.output.files[fi].hunks.len();

@@ -1120,9 +1120,9 @@
     let fi = state
         .output
         .files
         .iter()
-        .position(|f| f.path.contains("collapse/mod.rs"))
+        .position(|f| f.path.to_string_lossy().contains("collapse/mod.rs"))
         .expect("collapse/mod.rs must exist");
 
     let initial_h2_above = state.hunk_meta[fi][1].above;
 

@@ -1248,9 +1248,9 @@
         } else {
             new_lines.push(format!("// context line {i}"));
         }
     }
-    let new_content: HashMap<String, String> = [("cache.rs".to_string(), new_lines.join("\n"))]
+    let new_content: HashMap<PathBuf, String> = [(PathBuf::from("cache.rs"), new_lines.join("\n"))]
         .into_iter()
         .collect();
     let output = run_pipeline_full(diff, Some(new_content), None, PipelineOptions::default());
 

@@ -1265,9 +1265,9 @@
     let fi = state
         .output
         .files
         .iter()
-        .position(|f| f.path.contains("cache.rs"))
+        .position(|f| f.path.to_string_lossy().contains("cache.rs"))
         .expect("cache.rs must exist");
 
     let init_hunks = state.output.files[fi].hunks.len();
     assert_eq!(init_hunks, 3, "cache.rs starts with 3 hunks");

@@ -1321,12 +1321,12 @@
     let mut new_lines = old_lines.clone();
     new_lines.insert(10, "// line 11 added".to_string());
     new_lines.insert(11, "// line 12 added".to_string());
 
-    let contents = [("TODO.md".to_string(), new_lines.join("\n") + "\n")]
+    let contents = [(PathBuf::from("TODO.md"), new_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
-    let old_contents = [("TODO.md".to_string(), old_lines.join("\n") + "\n")]
+    let old_contents = [(PathBuf::from("TODO.md"), old_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
     let output = PipelineInput::new(diff)
         .with_new_content(contents)

@@ -1406,12 +1406,12 @@
             old_lines.push(format!("// line {i}"));
             new_lines.push(format!("// line {i}"));
         }
     }
-    let contents = [("sample.rs".to_string(), new_lines.join("\n") + "\n")]
+    let contents = [(PathBuf::from("sample.rs"), new_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
-    let old_contents = [("sample.rs".to_string(), old_lines.join("\n") + "\n")]
+    let old_contents = [(PathBuf::from("sample.rs"), old_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
     let opts_u0 = PipelineOptions {
         visual_context: 0,

@@ -1529,12 +1529,12 @@
         } else {
             new_lines.push(format!("// line {i}"));
         }
     }
-    let contents = [("sample.rs".to_string(), new_lines.join("\n") + "\n")]
+    let contents = [(PathBuf::from("sample.rs"), new_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
-    let old_contents = [("sample.rs".to_string(), old_lines.join("\n") + "\n")]
+    let old_contents = [(PathBuf::from("sample.rs"), old_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
     let output = PipelineInput::new(diff)
         .with_new_content(contents)

@@ -1639,12 +1639,12 @@
         } else {
             new_lines.push(format!("// line {i}"));
         }
     }
-    let contents = [("sample.rs".to_string(), new_lines.join("\n") + "\n")]
+    let contents = [(PathBuf::from("sample.rs"), new_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
-    let old_contents = [("sample.rs".to_string(), old_lines.join("\n") + "\n")]
+    let old_contents = [(PathBuf::from("sample.rs"), old_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
     let output = PipelineInput::new(diff)
         .with_new_content(contents)

@@ -2312,12 +2312,12 @@
         } else {
             new_lines.push(format!("// line {i}"));
         }
     }
-    let contents = [("sample.rs".to_string(), new_lines.join("\n") + "\n")]
+    let contents = [(PathBuf::from("sample.rs"), new_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
-    let old_contents = [("sample.rs".to_string(), old_lines.join("\n") + "\n")]
+    let old_contents = [(PathBuf::from("sample.rs"), old_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
     let output = PipelineInput::new(diff)
         .with_new_content(contents)

@@ -2454,12 +2454,12 @@
         } else {
             new_lines.push(format!("// line {i}{pad}"));
         }
     }
-    let contents = [("wide.rs".to_string(), new_lines.join("\n") + "\n")]
+    let contents = [(PathBuf::from("wide.rs"), new_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
-    let old_contents = [("wide.rs".to_string(), old_lines.join("\n") + "\n")]
+    let old_contents = [(PathBuf::from("wide.rs"), old_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
     let output = PipelineInput::new(diff)
         .with_new_content(contents)

@@ -2968,9 +2968,9 @@
     let fi = state
         .output
         .files
         .iter()
-        .position(|f| f.path.contains("collapse/mod.rs"))
+        .position(|f| f.path.to_string_lossy().contains("collapse/mod.rs"))
         .expect("collapse/mod.rs must exist");
 
     // Jump to collapse/mod.rs
     let file_start = state.flat.iter().position(|fr| fr.file_idx == fi).unwrap();

@@ -3043,10 +3043,10 @@
  21
  22
 "#;
     let old_lines: Vec<String> = (1..=30).map(|i| i.to_string()).collect();
-    let contents: HashMap<String, String> =
-        [("sample.rs".to_string(), old_lines.join("\n") + "\n")]
+    let contents: HashMap<PathBuf, String> =
+        [(PathBuf::from("sample.rs"), old_lines.join("\n") + "\n")]
             .into_iter()
             .collect();
     let output = PipelineInput::new(diff)
         .with_new_content(contents.clone())

@@ -3879,12 +3879,12 @@
             }
         })
         .collect();
     let old_lines: Vec<String> = (1..=14).map(|i| format!("// line {i}")).collect();
-    let contents = [("sample.rs".to_string(), new_lines.join("\n") + "\n")]
+    let contents = [(PathBuf::from("sample.rs"), new_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
-    let old_contents = [("sample.rs".to_string(), old_lines.join("\n") + "\n")]
+    let old_contents = [(PathBuf::from("sample.rs"), old_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
     run_pipeline_full(
         diff,

@@ -3955,12 +3955,12 @@
 -// line 10
 "#;
     let new_lines: Vec<String> = (1..=5).map(|i| format!("// line {i}")).collect();
     let old_lines: Vec<String> = (1..=10).map(|i| format!("// line {i}")).collect();
-    let contents = [("sample.rs".to_string(), new_lines.join("\n") + "\n")]
+    let contents = [(PathBuf::from("sample.rs"), new_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
-    let old_contents = [("sample.rs".to_string(), old_lines.join("\n") + "\n")]
+    let old_contents = [(PathBuf::from("sample.rs"), old_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
     run_pipeline_full(
         diff,

@@ -3999,12 +3999,12 @@
  // line 5
 "#;
     let new_lines: Vec<String> = vec!["// line 1".into(), "// line 5".into()];
     let old_lines: Vec<String> = (1..=5).map(|i| format!("// line {i}")).collect();
-    let contents = [("sample.rs".to_string(), new_lines.join("\n") + "\n")]
+    let contents = [(PathBuf::from("sample.rs"), new_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
-    let old_contents = [("sample.rs".to_string(), old_lines.join("\n") + "\n")]
+    let old_contents = [(PathBuf::from("sample.rs"), old_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
     run_pipeline_full(
         diff,

@@ -4118,12 +4118,12 @@
             }
         })
         .collect();
     let old_lines: Vec<String> = (1..=68).map(|i| format!("// line {i}")).collect();
-    let contents = [("sample.rs".to_string(), new_lines.join("\n") + "\n")]
+    let contents = [(PathBuf::from("sample.rs"), new_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
-    let old_contents = [("sample.rs".to_string(), old_lines.join("\n") + "\n")]
+    let old_contents = [(PathBuf::from("sample.rs"), old_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
     run_pipeline_full(
         diff,

@@ -4665,9 +4665,9 @@
     }
     let diff = format!(
         "diff --git a/a.rs b/a.rs\nindex 000..111 100644\n--- a/a.rs\n+++ b/a.rs\n@@ -0,0 +1,30 @@\n{diff_a}"
     );
-    let new_content = [("a.rs".to_string(), lines_a)].into_iter().collect();
+    let new_content = [(PathBuf::from("a.rs"), lines_a)].into_iter().collect();
 
     let mut state = AppState::new(
         run_pipeline_full(&diff, Some(new_content), None, PipelineOptions::default()),
         "test_repo".into(),

@@ -4717,11 +4717,14 @@
     }
     let diff = format!(
         "diff --git a/a.rs b/a.rs\nindex 000..111 100644\n--- a/a.rs\n+++ b/a.rs\n@@ -0,0 +1,10 @@\n{diff_a}diff --git a/b.rs b/b.rs\nindex 222..333 100644\n--- a/b.rs\n+++ b/b.rs\n@@ -0,0 +1,10 @@\n{diff_b}"
     );
-    let new_content = [("a.rs".to_string(), lines_a), ("b.rs".to_string(), lines_b)]
-        .into_iter()
-        .collect();
+    let new_content = [
+        (PathBuf::from("a.rs"), lines_a),
+        (PathBuf::from("b.rs"), lines_b),
+    ]
+    .into_iter()
+    .collect();
 
     let mut state = AppState::new(
         run_pipeline_full(&diff, Some(new_content), None, PipelineOptions::default()),
         "test_repo".into(),

@@ -4788,9 +4791,9 @@
     }
     let diff = format!(
         "diff --git a/a.rs b/a.rs\nindex 000..111 100644\n--- a/a.rs\n+++ b/a.rs\n@@ -0,0 +1,30 @@\n{diff_a}"
     );
-    let new_content = [("a.rs".to_string(), lines_a)].into_iter().collect();
+    let new_content = [(PathBuf::from("a.rs"), lines_a)].into_iter().collect();
 
     let mut state = AppState::new(
         run_pipeline_full(&diff, Some(new_content), None, PipelineOptions::default()),
         "test_repo".into(),

@@ -4832,9 +4835,9 @@
     }
     let diff = format!(
         "diff --git a/a.rs b/a.rs\nindex 000..111 100644\n--- a/a.rs\n+++ b/a.rs\n@@ -0,0 +1,30 @@\n{diff_a}"
     );
-    let new_content = [("a.rs".to_string(), lines_a)].into_iter().collect();
+    let new_content = [(PathBuf::from("a.rs"), lines_a)].into_iter().collect();
 
     let mut state = AppState::new(
         run_pipeline_full(&diff, Some(new_content), None, PipelineOptions::default()),
         "test_repo".into(),

@@ -4996,9 +4999,9 @@
     }
     let diff = format!(
         "diff --git a/a.rs b/a.rs\nindex 000..111 100644\n--- a/a.rs\n+++ b/a.rs\n@@ -0,0 +1,30 @@\n{diff_a}"
     );
-    let new_content = [("a.rs".to_string(), lines_a)].into_iter().collect();
+    let new_content = [(PathBuf::from("a.rs"), lines_a)].into_iter().collect();
 
     let mut state = AppState::new(
         run_pipeline_full(&diff, Some(new_content), None, PipelineOptions::default()),
         "test_repo".into(),
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/editor/external.rs</b> <code>(6kB +0.5kB: -13 +22)</code></summary>

```diff
@@ -9,9 +9,9 @@
 };
 
 #[derive(Clone, Debug, PartialEq, Eq)]
 pub struct EditorRequest {
-    pub file: String,
+    pub file: PathBuf,
     pub line: u32,
     pub range: Option<(u32, u32)>,
 }
 

@@ -116,8 +116,18 @@
     }
     out
 }
 
+fn match_editor_pattern(path: &Path) -> Option<&'static EditorPattern> {
+    let lower = path.file_name()?.to_str()?.to_lowercase();
+    let stem = lower
+        .strip_suffix(".exe")
+        .or_else(|| lower.strip_suffix(".cmd"))
+        .or_else(|| lower.strip_suffix(".bat"))
+        .unwrap_or(&lower);
+    EDITOR_PATTERNS.iter().find(|p| p.names.contains(&stem))
+}
+
 /// Resolve editor command-line arguments losslessly as [`OsString`]s.
 pub fn resolve_editor_args<B, F>(
     bin: B,
     file: F,

@@ -129,18 +139,17 @@
     F: AsRef<OsStr>,
 {
     let bin = bin.as_ref();
     let file = file.as_ref();
-    let base_bin = bin
-        .to_str()
-        .and_then(|s| s.split_whitespace().next())
-        .and_then(|first| Path::new(first).file_name())
-        .and_then(OsStr::to_str)
-        .map(str::to_lowercase);
-
-    let pattern = base_bin
-        .as_deref()
-        .and_then(|name| EDITOR_PATTERNS.iter().find(|p| p.names.contains(&name)));
+    // Match the full path's filename first so paths containing spaces (such as
+    // macOS `.app` bundles or Windows `Program Files` paths) resolve without
+    // splitting on spaces; fall back to the first whitespace-delimited token
+    // for command strings with embedded flags (e.g. `code --wait`).
+    let pattern = match_editor_pattern(Path::new(bin)).or_else(|| {
+        bin.to_str()
+            .and_then(|s| s.split_whitespace().next())
+            .and_then(|first| match_editor_pattern(Path::new(first)))
+    });
 
     let line_str = line.max(1).to_string();
     let (start_str, end_str, count_str) = match range {
         Some((s, e)) => {

@@ -171,16 +180,16 @@
 }
 
 /// Open a file in the configured editor at the specified line or range.
 pub fn open_editor(
-    file: &str,
+    file: &Path,
     line: u32,
     range: Option<(u32, u32)>,
     repo_root: &Path,
 ) -> io::Result<bool> {
     let bin = editor_binary();
-    let abs_path: PathBuf = if Path::new(file).is_absolute() {
-        PathBuf::from(file)
+    let abs_path: PathBuf = if file.is_absolute() {
+        file.to_path_buf()
     } else {
         repo_root.join(file)
     };
 
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/editor/tests.rs</b> <code>(19kB +2.4kB: -0 +65)</code></summary>

```diff
@@ -56,8 +56,73 @@
         OsString::from(OsStr::from_bytes(b"/tmp/repo_\xff/src/main.rs:12"))
     );
 }
 
+#[test]
+fn test_resolve_editor_args_macos_app_spaces_and_windows_extensions() {
+    // macOS .app bundle path containing spaces must recognize the editor
+    // basename (`code`) instead of truncating at the first space.
+    let mac_code = "/Applications/Visual Studio Code.app/Contents/Resources/app/bin/code";
+    let (args, detached) = resolve_editor_args(mac_code, "src/main.rs", 42, None);
+    assert_eq!(args, vec![mac_code, "--goto", "src/main.rs:42:1"]);
+    assert!(detached);
+
+    // Windows executable suffixes (.exe, .cmd, .bat) match known editor
+    // patterns case-insensitively.
+    let (nvim_args, nvim_detached) =
+        resolve_editor_args("NVIM.EXE", "src/main.rs", 10, Some((3, 5)));
+    assert_eq!(
+        nvim_args,
+        vec!["NVIM.EXE", "-c", "3G", "-c", "normal! V2j", "src/main.rs"]
+    );
+    assert!(!nvim_detached);
+
+    let (code_args, code_detached) = resolve_editor_args("code.cmd", "src/main.rs", 7, None);
+    assert_eq!(code_args, vec!["code.cmd", "--goto", "src/main.rs:7:1"]);
+    assert!(code_detached);
+
+    // Command string with extra flags still falls back to matching the first
+    // whitespace-delimited binary token.
+    let (flag_args, flag_detached) = resolve_editor_args("code --wait", "src/main.rs", 9, None);
+    assert_eq!(flag_args, vec!["code --wait", "--goto", "src/main.rs:9:1"]);
+    assert!(flag_detached);
+}
+
+#[cfg(windows)]
+#[test]
+fn test_resolve_editor_args_windows_program_files_and_lone_surrogates() {
+    use std::{
+        ffi::{OsStr, OsString},
+        os::windows::ffi::OsStringExt,
+        path::PathBuf,
+    };
+
+    let win_nvim = r"C:\Program Files\Neovim\bin\nvim.exe";
+    let (args, detached) = resolve_editor_args(win_nvim, r"C:\repo\src\main.rs", 10, Some((2, 4)));
+    assert_eq!(
+        args,
+        vec![
+            win_nvim,
+            "-c",
+            "2G",
+            "-c",
+            "normal! V2j",
+            r"C:\repo\src\main.rs"
+        ]
+    );
+    assert!(!detached);
+
+    let mut wide: Vec<u16> = r"C:\repo_".encode_utf16().collect();
+    wide.push(0xD800);
+    wide.extend(r"\main.rs".encode_utf16());
+    let raw_file = PathBuf::from(OsString::from_wide(&wide));
+    let (hx_args, _) = resolve_editor_args("hx.exe", &raw_file, 12, None);
+    assert_eq!(hx_args[0], OsStr::new("hx.exe"));
+    let mut expected = OsString::from_wide(&wide);
+    expected.push(":12");
+    assert_eq!(hx_args[1], expected);
+}
+
 #[test]
 fn test_editor_new_empty_has_one_empty_line_and_origin_cursor() {
     let editor = Editor::new("");
     assert_eq!(editor.text(), "");
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/event/tests.rs</b> <code>(50kB +30B: -6 +6)</code></summary>

```diff
@@ -34,16 +34,16 @@
 +    let y = 2;
  }
 "#;
     let new_content = [(
-        "filesystem.rs".to_string(),
+        PathBuf::from("filesystem.rs"),
         "fn test() {\n    let x = 1;\n    // new comment — em dash updated\n    let y = 2;\n}\n"
             .to_string(),
     )]
     .into_iter()
     .collect();
     let old_content = [(
-        "filesystem.rs".to_string(),
+        PathBuf::from("filesystem.rs"),
         "fn test() {\n    let x = 1;\n    // old comment — em dash\n}\n".to_string(),
     )]
     .into_iter()
     .collect();

@@ -574,13 +574,13 @@
 +fn banana_extra() {}
 "#;
     let new_content = [
         (
-            "apple.rs".to_string(),
+            PathBuf::from("apple.rs"),
             "fn apple() {}\nfn apple_extra() {}\n".to_string(),
         ),
         (
-            "banana.rs".to_string(),
+            PathBuf::from("banana.rs"),
             "fn banana() {}\nfn banana_extra() {}\n".to_string(),
         ),
     ]
     .into_iter()

@@ -613,9 +613,9 @@
 
     let finder = s.file_finder.as_ref().unwrap();
     assert_eq!(finder.query, "ban");
     assert_eq!(finder.matches.len(), 1);
-    assert_eq!(finder.matches[0].path, "banana.rs");
+    assert_eq!(finder.matches[0].path, PathBuf::from("banana.rs"));
     assert_eq!(
         s.current_file_idx(),
         0,
         "does not auto-jump to banana.rs before confirmation"

@@ -1435,9 +1435,9 @@
     }
     let diff = format!(
         "diff --git a/a.rs b/a.rs\nindex 000..111 100644\n--- a/a.rs\n+++ b/a.rs\n@@ -0,0 +1,50 @@\n{diff_lines}"
     );
-    let new_content = [("a.rs".to_string(), lines)].into_iter().collect();
+    let new_content = [(PathBuf::from("a.rs"), lines)].into_iter().collect();
     let mut s = AppState::new(
         run_pipeline_full(&diff, Some(new_content), None, PipelineOptions::default()),
         "test".into(),
         unique_notes_path(),
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/finder/tests.rs</b> <code>(2.4kB +25B: -3 +3)</code></summary>

```diff
@@ -2,9 +2,9 @@
 use crate::core::counts::FileCounts;
 
 fn sample_file(path: &str) -> OutputFile {
     OutputFile {
-        path: path.to_string(),
+        path: PathBuf::from(path),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Modified,

@@ -57,10 +57,10 @@
     finder.update_matches(&files);
 
     assert_eq!(finder.matches.len(), 3);
     // "src/tui/app.rs" and "src/application.rs" have basename prefix "app"
-    assert_eq!(finder.matches[0].path, "src/application.rs");
-    assert_eq!(finder.matches[1].path, "src/tui/app.rs");
+    assert_eq!(finder.matches[0].path, Path::new("src/application.rs"));
+    assert_eq!(finder.matches[1].path, Path::new("src/tui/app.rs"));
 }
 
 #[test]
 fn test_file_finder_navigation() {
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/file_browser.rs</b> <code>(14kB −5B: -1 +1)</code></summary>

```diff
@@ -267,9 +267,9 @@
     use crate::{core::counts::FileCounts, file_browser::build_file_tree};
 
     fn make_file(path: &str, status: FileStatus, counts: FileCounts) -> OutputFile {
         OutputFile {
-            path: path.to_string(),
+            path: path.into(),
             status,
             counts,
             ..OutputFile::default()
         }
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/status_layout.rs</b> <code>(17kB +248B: -10 +11)</code></summary>

```diff
@@ -108,10 +108,11 @@
     // 1. Global directory prefix leads first, truncated leftmost-first so the
     // deepest part stays visible. It is budgeted against trailing segments so
     // that active view modes and ephemeral messages are not crowded out.
     if let Some(prefix) = ctx.common_prefix
-        && !prefix.is_empty()
+        && !crate::core::parse::path_is_empty(prefix)
     {
+        let prefix_display = crate::core::wire::format_directory_prefix(prefix);
         let trailing_text_width: usize = trailing.iter().map(|(t, _, _)| display_width(t)).sum();
         let trailing_separators = if trailing.is_empty() {
             0
         } else {

@@ -119,10 +120,10 @@
         };
         let trailing_width = trailing_text_width + trailing_separators;
         let budget = ctx.width.saturating_sub(1 + trailing_width);
         if budget > 0 {
-            let text = super::header::truncate_status_path(prefix, budget)
-                .unwrap_or_else(|| prefix.to_string());
+            let text = super::header::truncate_status_path(&prefix_display, budget)
+                .unwrap_or(prefix_display);
             push_segment(&mut segs, text, p.status_bar_dim, false, p);
         }
     }
 

@@ -174,9 +175,9 @@
     use crate::core::{counts::FileCounts, wire::OutputFile};
 
     fn ctx(width: usize, path: &str) -> (StatusBarContext<'static>, OutputFile) {
         let file = OutputFile {
-            path: path.to_string(),
+            path: std::path::PathBuf::from(path),
             old_path: None,
             old_mode: None,
             new_mode: None,
             status: diffuse_core::FileStatus::Modified,

@@ -329,9 +330,9 @@
 
     #[test]
     fn test_layout_prefix_alone_when_no_segments() {
         let (mut c, _file) = ctx(80, "short.rs");
-        c.common_prefix = Some("crates/diffuse-core/src/");
+        c.common_prefix = Some(std::path::Path::new("crates/diffuse-core/src/"));
         let layout = status_layout(&c);
         assert!(!layout.wraps);
         assert_eq!(plain(&layout), "crates/diffuse-core/src/");
     }

@@ -339,18 +340,18 @@
     #[test]
     fn test_layout_prefix_leads_raw_diff_with_dot_separator() {
         let (mut c, _file) = ctx(80, "short.rs");
         c.raw_diff = true;
-        c.common_prefix = Some("crates/");
+        c.common_prefix = Some(std::path::Path::new("crates/"));
         let layout = status_layout(&c);
         assert!(!layout.wraps);
         assert_eq!(plain(&layout), "crates/ · raw diff");
     }
 
     #[test]
     fn test_layout_prefix_truncates_left_keeping_deepest() {
         let (mut c, _file) = ctx(20, "short.rs");
-        c.common_prefix = Some("crates/diffuse-core/src/moves/");
+        c.common_prefix = Some(std::path::Path::new("crates/diffuse-core/src/moves/"));
         let layout = status_layout(&c);
         let text = plain(&layout);
         assert!(
             text.ends_with("src/moves/"),

@@ -362,9 +363,9 @@
 
     #[test]
     fn test_layout_prefix_budgeted_against_trailing_segments() {
         let (mut c, _file) = ctx(25, "short.rs");
-        c.common_prefix = Some("crates/diffuse-core/src/moves/");
+        c.common_prefix = Some(std::path::Path::new("crates/diffuse-core/src/moves/"));
         c.raw_diff = true;
         let layout = status_layout(&c);
         let text = plain(&layout);
         assert!(

@@ -380,9 +381,9 @@
 
     #[test]
     fn test_layout_full_order_persistent_to_ephemeral() {
         let (mut c, _file) = ctx(120, "short.rs");
-        c.common_prefix = Some("crates/");
+        c.common_prefix = Some(std::path::Path::new("crates/"));
         c.raw_diff = true;
         c.col_offset = 8;
         c.num_buffer = "10";
         c.status_message = Some(("note saved", true));

@@ -515,9 +516,9 @@
         let mut c = empty_ctx(100);
         c.total_files = 1;
         c.hunk_edit = true;
         c.raw_diff = true;
-        c.common_prefix = Some("crates/diffuse-tui/");
+        c.common_prefix = Some(std::path::Path::new("crates/diffuse-tui/"));
         let layout = status_layout(&c);
         assert_eq!(plain(&layout), "crates/diffuse-tui/ · hunk edit · raw diff");
         let badge = layout
             .segments
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/watcher/tests.rs</b> <code>(27kB +49B: -7 +10)</code></summary>

```diff
@@ -1,5 +1,5 @@
-use std::path::Path;
+use std::path::{Path, PathBuf};
 
 use super::is_relevant_repo_path;
 
 #[test]

@@ -321,9 +321,9 @@
     // At t1 + 160ms: quiet window has passed -> emits Paths([a.txt, b.txt])
     match collector.take_debounced(t1 + Duration::from_millis(160), window) {
         Some(FsEvent::Paths(mut paths)) => {
             paths.sort();
-            assert_eq!(paths, vec!["a.txt".to_string(), "b.txt".to_string()]);
+            assert_eq!(paths, vec![PathBuf::from("a.txt"), PathBuf::from("b.txt")]);
         }
         other => panic!("expected FsEvent::Paths, got {other:?}"),
     }
 

@@ -456,10 +456,8 @@
 }
 
 #[test]
 fn test_classify_repo_path_with_submodules_edge_cases() {
-    use std::path::PathBuf;
-
     use super::{
         FsChange, GitDirWatch, SubmoduleWatch, classify_created_dir,
         classify_repo_path_with_submodules,
     };

@@ -831,13 +829,18 @@
     // Non-UTF-8 file matching `*.log` is rejected.
     let ignored_log = root.join(OsStr::from_bytes(b"bad_\xff.log"));
     assert!(!is_relevant_repo_path(&ignored_log, root));
 
-    // Non-ignored non-UTF-8 file stays relevant and escalates to Global because
-    // it cannot be represented losslessly as a UTF-8 targeted pathspec.
+    // Non-ignored non-UTF-8 file stays relevant and preserves raw bytes
+    // losslessly in `FsChange::File(PathBuf)`.
     let kept = root.join(OsStr::from_bytes(b"kept_\xff.txt"));
     assert!(is_relevant_repo_path(&kept, root));
-    assert_eq!(classify_repo_path(&kept, root), Some(FsChange::Global));
+    assert_eq!(
+        classify_repo_path(&kept, root),
+        Some(FsChange::File(PathBuf::from(OsStr::from_bytes(
+            b"kept_\xff.txt"
+        ))))
+    );
 
     // Component-based `.git` check does not misclassify `.github/...` as
     // Global.
     assert_eq!(
```

</details>

<details open>
<summary><b>crates/diffuse-tui/tests/integration/app.rs</b> <code>(198kB +136B: -20 +20)</code></summary>

```diff
@@ -1,6 +1,6 @@
 use std::{
-    path::PathBuf,
+    path::{Path, PathBuf},
     time::{Duration, Instant},
 };
 
 use diffuse_tui::{

@@ -31,17 +31,17 @@
  }
 "#;
     let prefix: String = (1..1025).map(|i| format!("line {i}\n")).collect();
     let new_content = [(
-        "filesystem.rs".to_string(),
+        PathBuf::from("filesystem.rs"),
         format!(
             "{prefix}    let x = 1;\n    // new comment — em dash updated\n    let y = 2;\n}}\n"
         ),
     )]
     .into_iter()
     .collect();
     let old_content = [(
-        "filesystem.rs".to_string(),
+        PathBuf::from("filesystem.rs"),
         format!("{prefix}    let x = 1;\n    // old comment — em dash\n}}\n"),
     )]
     .into_iter()
     .collect();

@@ -90,12 +90,12 @@
             }
         })
         .collect();
     let old_lines: Vec<String> = (1..=28).map(|i| format!("// line {i}")).collect();
-    let contents = [("sample.rs".to_string(), new_lines.join("\n") + "\n")]
+    let contents = [(PathBuf::from("sample.rs"), new_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
-    let old_contents = [("sample.rs".to_string(), old_lines.join("\n") + "\n")]
+    let old_contents = [(PathBuf::from("sample.rs"), old_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
     PipelineInput::new(diff)
         .with_new_content(contents)

@@ -124,25 +124,25 @@
  fn z() {}
 "#;
     let new_content = [
         (
-            "file1.rs".to_string(),
+            PathBuf::from("file1.rs"),
             "fn a() {}\nfn b_mod() {}\nfn c() {}\n".to_string(),
         ),
         (
-            "file2.rs".to_string(),
+            PathBuf::from("file2.rs"),
             "fn x() {}\nfn y_mod() {}\nfn z() {}\n".to_string(),
         ),
     ]
     .into_iter()
     .collect();
     let old_content = [
         (
-            "file1.rs".to_string(),
+            PathBuf::from("file1.rs"),
             "fn a() {}\nfn b() {}\nfn c() {}\n".to_string(),
         ),
         (
-            "file2.rs".to_string(),
+            PathBuf::from("file2.rs"),
             "fn x() {}\nfn y() {}\nfn z() {}\n".to_string(),
         ),
     ]
     .into_iter()

@@ -531,24 +531,24 @@
 +++ b/new_stream.rs
 @@ -0,0 +1 @@
 +new content
 "#;
-    let new_content = [("new_stream.rs".to_string(), "new content\n".to_string())]
+    let new_content = [(PathBuf::from("new_stream.rs"), "new content\n".to_string())]
         .into_iter()
         .collect();
     let out = run_pipeline_full(diff, Some(new_content), None, PipelineOptions::default());
     let new_file = out
         .files
         .into_iter()
-        .find(|f| f.path == "new_stream.rs")
+        .find(|f| f.path == Path::new("new_stream.rs"))
         .unwrap();
     state.append_file(new_file);
     assert_eq!(state.output.files.len(), before_files + 1);
     assert!(
         state
             .flat
             .iter()
-            .any(|fr| { state.output.files[fr.file_idx].path == "new_stream.rs" })
+            .any(|fr| { state.output.files[fr.file_idx].path == Path::new("new_stream.rs") })
     );
 }
 
 // 12. Help modal — toggles and overlays

@@ -1851,9 +1851,9 @@
         .output
         .files
         .iter()
         .enumerate()
-        .find(|(_, f)| f.path.contains("dispatch.rs"))
+        .find(|(_, f)| f.path.to_string_lossy().contains("dispatch.rs"))
         .expect("dispatch.rs must be present");
 
     let mut matching_rows = Vec::new();
     for item in &state.flat {

@@ -1919,9 +1919,9 @@
         .output
         .files
         .iter()
         .enumerate()
-        .find(|(_, f)| f.path.contains("dispatch.rs"))
+        .find(|(_, f)| f.path.to_string_lossy().contains("dispatch.rs"))
         .expect("dispatch.rs must be present");
 
     // Check WireRow / OutputRow level:
     // Row 288 (Add/Mod) must receive "|pat: &str| " as MovedTgt

@@ -2033,9 +2033,9 @@
     };
     let file = out
         .files
         .iter()
-        .find(|f| f.path.contains("geometry.rs"))
+        .find(|f| f.path.to_string_lossy().contains("geometry.rs"))
         .expect("geometry.rs must be present");
 
     let row_241 = file
         .hunks

@@ -2529,9 +2529,9 @@
         .output
         .files
         .iter()
         .enumerate()
-        .find(|(_, f)| f.path == "AGENTS.md")
+        .find(|(_, f)| f.path == Path::new("AGENTS.md"))
         .expect("AGENTS.md must be present");
 
     let row_21 = file
         .hunks

@@ -5130,18 +5130,18 @@
         "test".into(),
         temp_notes_path(),
         diffuse_render::DiffuseTheme::dark(),
     );
-    let batch_paths: Vec<String> = batch_state
+    let batch_paths: Vec<PathBuf> = batch_state
         .output
         .files
         .iter()
         .map(|f| f.path.clone())
         .collect();
 
     // Confirm raw pipeline order (git diff order) actually differs from UI
     // files-first tree order on this corpus (so this test is non-vacuous).
-    let pipeline_paths: Vec<String> = out.files.iter().map(|f| f.path.clone()).collect();
+    let pipeline_paths: Vec<PathBuf> = out.files.iter().map(|f| f.path.clone()).collect();
     assert_ne!(
         pipeline_paths, batch_paths,
         "theme-scrollbar-palette must have files whose git diff order differs from files-first tree order"
     );

@@ -5171,9 +5171,9 @@
     for f in rev_files.into_iter().skip(1) {
         stream_state.append_file(f);
     }
 
-    let streamed_paths: Vec<String> = stream_state
+    let streamed_paths: Vec<PathBuf> = stream_state
         .output
         .files
         .iter()
         .map(|f| f.path.clone())

@@ -5608,9 +5608,9 @@
     let cargo_fi = loaded
         .output
         .files
         .iter()
-        .position(|f| f.path == "Cargo.lock")
+        .position(|f| f.path == Path::new("Cargo.lock"))
         .expect("theme-light-toggle must contain Cargo.lock");
     loaded.output.files[cargo_fi].content_runs.clear();
     assert!(loaded.expand_hunk_above(cargo_fi, 0));
     let first_expanded = &loaded.output.files[cargo_fi].hunks[0].rows[0];
```

</details>

<details open>
<summary><b>crates/diffuse-tui/tests/integration/watcher.rs</b> <code>(18kB +82B: -10 +10)</code></summary>

```diff
@@ -1,7 +1,7 @@
 use std::{
     fs,
-    path::PathBuf,
+    path::{Path, PathBuf},
     sync::mpsc,
     time::{Duration, Instant},
 };
 

@@ -150,18 +150,18 @@
     let mut saw_file1 = false;
     while Instant::now() < deadline {
         if let Ok(change) = rx.recv_timeout(Duration::from_millis(100))
             && let FsChange::File(ref path) = change
-            && path.contains("file1.txt")
+            && path.to_string_lossy().contains("file1.txt")
         {
             saw_file1 = true;
             break;
         }
     }
     assert!(saw_file1, "watcher should report file1.txt change");
 
     // Execute reload_specific_files
-    let count = reload_specific_files(&mut state, &["file1.txt".to_string()]).unwrap();
+    let count = reload_specific_files(&mut state, &[PathBuf::from("file1.txt")]).unwrap();
     assert_eq!(count, 1);
 
     let updated_text = state.output.files[0].hunks[0]
         .rows

@@ -205,9 +205,9 @@
     assert!(state.pending_force_reload);
 
     // Verify snapshot capture
     let snapshot = state.capture_cursor_snapshot();
-    assert_eq!(snapshot.file_path, "file1.txt");
+    assert_eq!(snapshot.file_path, Path::new("file1.txt"));
 
     // In-place replacement preserves content and flat rows without blanking
     let updated_file = state.output.files[0].clone();
     state.replace_or_insert_file(updated_file, &snapshot);

@@ -337,9 +337,9 @@
         let mut seen = Vec::new();
         while Instant::now() < deadline {
             let remaining = deadline.saturating_duration_since(Instant::now());
             match rx.recv_timeout(remaining.min(Duration::from_millis(100))) {
-                Ok(FsChange::File(path)) if path == "my_sub" => return,
+                Ok(FsChange::File(path)) if path == Path::new("my_sub") => return,
                 Ok(other) => seen.push(other),
                 Err(mpsc::RecvTimeoutError::Timeout) => {}
                 Err(mpsc::RecvTimeoutError::Disconnected) => break,
             }

@@ -350,11 +350,11 @@
     // Case A: Edit a tracked file inside the submodule worktree.
     fs::write(sub_dir.join("nested/sub_file.txt"), "hello sub dirty\n").unwrap();
     wait_for_submodule(&rx, "submodule worktree file edit");
 
-    reload_specific_files(&mut state, &["my_sub".to_string()]).unwrap();
+    reload_specific_files(&mut state, &[PathBuf::from("my_sub")]).unwrap();
     assert_eq!(state.output.files.len(), 1);
-    assert_eq!(state.output.files[0].path, "my_sub");
+    assert_eq!(state.output.files[0].path, Path::new("my_sub"));
     let dirty_text: String = state.output.files[0].hunks[0]
         .rows
         .iter()
         .map(|r| r.text())

@@ -371,9 +371,9 @@
     // Case B: Revert worktree file back to clean -> live reload removes
     // submodule entry.
     fs::write(sub_dir.join("nested/sub_file.txt"), "hello sub\n").unwrap();
     wait_for_submodule(&rx, "submodule worktree revert");
-    reload_specific_files(&mut state, &["my_sub".to_string()]).unwrap();
+    reload_specific_files(&mut state, &[PathBuf::from("my_sub")]).unwrap();
     assert!(
         state.output.files.is_empty(),
         "reverted submodule must disappear after targeted reload"
     );

@@ -389,11 +389,11 @@
 
     let sub_c2 = commit_index(&sub_repo, "sub commit 2").unwrap();
     wait_for_submodule(&rx, "submodule git metadata commit");
 
-    reload_specific_files(&mut state, &["my_sub".to_string()]).unwrap();
+    reload_specific_files(&mut state, &[PathBuf::from("my_sub")]).unwrap();
     assert_eq!(state.output.files.len(), 1);
-    assert_eq!(state.output.files[0].path, "my_sub");
+    assert_eq!(state.output.files[0].path, Path::new("my_sub"));
     let clean_bumped_text: String = state.output.files[0].hunks[0]
         .rows
         .iter()
         .map(|r| r.text())
```

</details>

<details open>
<summary><b>crates/diffuse/src/cli/args.rs</b> <code>(45kB +31B: -9 +10)</code></summary>

```diff
@@ -1,10 +1,11 @@
 //! Command-line argument definitions and Clap schema.
 
+use std::{ffi::OsString, path::PathBuf};
+
 use clap::{Parser, Subcommand};
 use clap_complete::engine::{ArgValueCompleter, PathCompleter};
 use diffuse::prelude::*;
-use std::path::PathBuf;
 
 use super::complete::complete_git_revision;
 
 /// The diffuse diff-engine CLI.

@@ -60,9 +61,9 @@
         help = "Read unified diff from file instead of stdin",
         long_help = "Read the unified diff from the specified file path instead of \
 spawning git or reading standard input."
     )]
-    pub diff: Option<String>,
+    pub diff: Option<PathBuf>,
 
     /// Root directory of old pre-image files (for diff hydration).
     #[arg(
         long,

@@ -101,9 +102,9 @@
         help = "Path to notes database file (default: ~/.local/state/diffuse/notes.json)",
         long_help = "Path to the JSON review notes database file. \
 Defaults to $XDG_STATE_HOME/diffuse/notes.json (or ~/.local/state/diffuse/notes.json)."
     )]
-    pub notes_file: Option<String>,
+    pub notes_file: Option<PathBuf>,
 
     /// Repository review key for notes lookup and scoping.
     #[arg(
         long,

@@ -416,9 +417,9 @@
 (~/.config/diffuse/themes/ when XDG_CONFIG_HOME is unset). \
 Unresolvable or malformed themes fall back to the default with an error. \
 Overrides the DIFFUSE_THEME environment variable."
     )]
-    pub theme: Option<String>,
+    pub theme: Option<OsString>,
 
     /// Gutter line number column width (0..=16, 0 hides line numbers).
     #[arg(
         long,

@@ -492,9 +493,9 @@
         help_heading = "Revision & Path Controls",
         help = "Git revision arguments (revisions or commit ranges)",
         long_help = "Arguments specifying commits (e.g. HEAD~1) or ranges (e.g. main..feat)."
     )]
-    pub git_revs: Vec<String>,
+    pub git_revs: Vec<OsString>,
 
     /// File pathspecs scoping the diff (after `--`)
     #[arg(
         value_name = "PATHSPEC",

@@ -504,13 +505,13 @@
         help = "File pathspecs scoping the diff (after `--`)",
         long_help = "File pathspecs (e.g. src/lib.rs) scoping the review. Everything after `--` \
 is treated as a pathspec, mirroring `git diff [revs] -- [paths]`."
     )]
-    pub pathspecs: Vec<String>,
+    pub pathspecs: Vec<OsString>,
 }
 
 impl RevisionArgs {
-    pub fn new(git_revs: Vec<String>) -> Self {
+    pub fn new(git_revs: Vec<OsString>) -> Self {
         Self {
             git_revs,
             pathspecs: Vec::new(),
         }

@@ -580,9 +581,9 @@
             help_heading = "Input",
             help = "Read raw diff from file instead of stdin",
             long_help = "Read the raw unified diff from the specified file path instead of standard input."
         )]
-        diff: Option<String>,
+        diff: Option<PathBuf>,
 
         /// Emit single JSON document (default).
         #[arg(
             long,

@@ -900,9 +901,9 @@
             value_hint = clap::ValueHint::AnyPath,
             help_heading = "Target & Coordinates",
             help = "Target file path or new-side coordinate (e.g. 'src/lib.rs:42', 'src/lib.rs:10-25')"
         )]
-        target: Option<String>,
+        target: Option<OsString>,
 
         /// Pre-image (old-side) line or range: `N` or `N-M`
         #[arg(
             long,
```

</details>

<details open>
<summary><b>crates/diffuse/src/cli/complete.rs</b> <code>(21kB +2.9kB: -86 +155)</code></summary>

```diff
@@ -11,31 +11,29 @@
 use std::{
     collections::{BTreeSet, HashSet},
     env,
     ffi::{OsStr, OsString},
-    path::{Path, PathBuf},
+    path::{Component, MAIN_SEPARATOR_STR, Path, PathBuf},
 };
 
 use clap::{CommandFactory as _, Parser as _};
 use clap_complete::{
     CompleteEnv,
     engine::{ArgValueCompleter, CompletionCandidate, PathCompleter, ValueCompleter as _},
 };
 use diffuse::git::{GitCompare, Repository, RevisionCandidate, RevisionKind};
-use diffuse_git::path::{
-    BStr, BString, ByteSlice, bstr_to_os_string, normalize_os_path_token, subdir_prefix_bstring,
-};
+use diffuse_git::path::{BString, bstr_to_path_buf, canonicalize_path};
 
 use crate::cli::args::{Args, SubCommand};
 
 /// Context extracted from command-line arguments preceding `--` during dynamic
 /// shell completion.
 #[derive(Debug, Clone)]
 struct PathspecCompleteContext {
     cwd: PathBuf,
-    git_revs: Vec<String>,
+    git_revs: Vec<OsString>,
     staged: bool,
-    already_present: HashSet<BString>,
+    already_present: HashSet<PathBuf>,
     use_fs_fallback: bool,
 }
 
 /// Entry point invoked at the start of `main()` to handle `COMPLETE=<shell>`

@@ -117,8 +115,36 @@
 
     CompleteEnv::with_factory(Args::command).complete();
 }
 
+/// Canonicalize a relative path's components (stripping `.` and duplicate
+/// separators via [`Path::components`]) into an OS-native [`PathBuf`].
+fn canonical_rel_path(path: &Path) -> PathBuf {
+    path.components()
+        .filter(|c| !matches!(c, Component::CurDir))
+        .collect()
+}
+
+/// Split an in-progress CLI path token at its last OS path separator,
+/// preserving the user's typed directory prefix byte-for-byte alongside the
+/// canonical directory [`PathBuf`] for matching and the trailing leaf prefix.
+fn split_typed_dir_and_leaf(current: &OsStr) -> (OsString, PathBuf, &OsStr) {
+    let bytes = current.as_encoded_bytes();
+    let Some(pos) = bytes
+        .iter()
+        .rposition(|&b| b.is_ascii() && std::path::is_separator(char::from(b)))
+    else {
+        return (OsString::new(), PathBuf::new(), current);
+    };
+    let (before_sep, leaf) = diffuse::core::parse::os_str_split_at_ascii_byte(current, pos);
+    let mut sep_buf = [0u8; 4];
+    let sep_str = char::from(bytes[pos]).encode_utf8(&mut sep_buf);
+    let mut typed_prefix = OsString::from(before_sep);
+    typed_prefix.push(sep_str);
+    let dir_path = canonical_rel_path(Path::new(&typed_prefix));
+    (typed_prefix, dir_path, leaf)
+}
+
 fn build_pathspec_context(
     pre_double_dash: &[OsString],
     already_given: &[OsString],
     current_dir: Option<&Path>,

@@ -126,11 +152,11 @@
     let base_cwd = current_dir
         .map(Path::to_path_buf)
         .unwrap_or_else(|| PathBuf::from("."));
 
-    let already_present: HashSet<BString> = already_given
+    let already_present: HashSet<PathBuf> = already_given
         .iter()
-        .filter_map(|s| normalize_os_path_token(s).map(|(_, norm)| norm))
+        .map(|s| canonical_rel_path(Path::new(s)))
         .collect();
 
     if let Ok(parsed) = Args::try_parse_from(pre_double_dash) {
         let mut cwd = base_cwd;

@@ -174,102 +200,107 @@
     let Some(repo) = find_git_repository(&ctx.cwd) else {
         return PathCompleter::any().complete(current);
     };
     let repo_root = repo.work_dir().unwrap_or_else(|| repo.git_dir());
-    let compare = GitCompare::resolve(&repo, &ctx.git_revs, ctx.staged);
+    let rev_strings: Vec<String> = ctx
+        .git_revs
+        .iter()
+        .map(|r| r.to_string_lossy().into_owned())
+        .collect();
+    let compare = GitCompare::resolve(&repo, &rev_strings, ctx.staged);
     let Ok(candidates) = repo.pathspec_candidates(&compare) else {
         return PathCompleter::any().complete(current);
     };
 
-    let cwd_prefix = subdir_prefix_bstring(repo_root, &ctx.cwd).unwrap_or_default();
-    let Some((has_dot_slash, query)) = normalize_os_path_token(current) else {
-        return Vec::new();
-    };
+    let canon_root = canonicalize_path(repo_root);
+    let canon_cwd = canonicalize_path(&ctx.cwd);
+    let cwd_rel: PathBuf = canon_cwd
+        .strip_prefix(&canon_root)
+        .map(canonical_rel_path)
+        .unwrap_or_default();
 
     collect_level_candidates(
         &candidates.changed,
         &candidates.unchanged,
-        cwd_prefix.as_bstr(),
-        query.as_bstr(),
-        has_dot_slash,
+        &cwd_rel,
+        current,
         &ctx.already_present,
     )
 }
 
 fn collect_level_candidates(
     changed: &[BString],
     unchanged: &[BString],
-    cwd_prefix: &BStr,
-    query: &BStr,
-    has_dot_slash: bool,
-    already_present: &HashSet<BString>,
+    cwd_rel: &Path,
+    current: &OsStr,
+    already_present: &HashSet<PathBuf>,
 ) -> Vec<CompletionCandidate> {
-    let dir_prefix: &BStr = match query.rfind_byte(b'/') {
-        Some(pos) => query[..=pos].as_bstr(),
-        None => BStr::new(b""),
-    };
+    let (typed_prefix, dir_path, partial_leaf) = split_typed_dir_and_leaf(current);
 
     let changed_entries =
-        project_level_entries(changed, cwd_prefix, query, dir_prefix, already_present);
+        project_level_entries(changed, cwd_rel, &dir_path, partial_leaf, already_present);
     let unchanged_entries =
-        project_level_entries(unchanged, cwd_prefix, query, dir_prefix, already_present);
+        project_level_entries(unchanged, cwd_rel, &dir_path, partial_leaf, already_present);
 
-    let format_candidate =
-        |entry: &BStr, help_label: &'static str| -> Option<CompletionCandidate> {
-            let mut value = OsString::new();
-            if has_dot_slash {
-                value.push("./");
-            }
-            value.push(bstr_to_os_string(entry)?);
-            Some(CompletionCandidate::new(value).help(Some(help_label.into())))
-        };
+    let format_candidate = |entry_name: &OsStr, is_dir: bool, help_label: &'static str| {
+        let mut value = Path::new(&typed_prefix).join(entry_name).into_os_string();
+        if is_dir {
+            value.push(MAIN_SEPARATOR_STR);
+        }
+        CompletionCandidate::new(value).help(Some(help_label.into()))
+    };
 
     let mut out = Vec::with_capacity(changed_entries.len() + unchanged_entries.len());
-    for entry in &changed_entries {
-        if let Some(cand) = format_candidate(entry.as_bstr(), "changed") {
-            out.push(cand);
-        }
+    for (entry_name, is_dir) in &changed_entries {
+        out.push(format_candidate(entry_name, *is_dir, "changed"));
     }
-    for entry in &unchanged_entries {
-        if !changed_entries.contains(entry)
-            && let Some(cand) = format_candidate(entry.as_bstr(), "unchanged")
-        {
-            out.push(cand);
+    for key @ (entry_name, is_dir) in &unchanged_entries {
+        if !changed_entries.contains(key) {
+            out.push(format_candidate(entry_name, *is_dir, "unchanged"));
         }
     }
     out
 }
 
 fn project_level_entries(
     paths: &[BString],
-    cwd_prefix: &BStr,
-    query: &BStr,
-    dir_prefix: &BStr,
-    already_present: &HashSet<BString>,
-) -> BTreeSet<BString> {
+    cwd_rel: &Path,
+    dir_path: &Path,
+    partial_leaf: &OsStr,
+    already_present: &HashSet<PathBuf>,
+) -> BTreeSet<(OsString, bool)> {
+    let leaf_bytes = partial_leaf.as_encoded_bytes();
     let mut entries = BTreeSet::new();
     for repo_path in paths {
-        let rel: &BStr = if cwd_prefix.is_empty() {
-            repo_path.as_bstr()
+        let candidate = canonical_rel_path(&bstr_to_path_buf(repo_path.as_ref()));
+        let rel: &Path = if cwd_rel.as_os_str().is_empty() {
+            &candidate
         } else {
-            let Some(stripped) = repo_path.strip_prefix(cwd_prefix.as_bytes()) else {
+            let Ok(stripped) = candidate.strip_prefix(cwd_rel) else {
                 continue;
             };
-            stripped.as_bstr()
+            stripped
         };
-        if already_present.contains(rel) || !rel.starts_with(query.as_bytes()) {
+        if already_present.contains(rel) {
             continue;
         }
-        let rest = &rel[dir_prefix.len()..];
-        let entry = match rest.find_byte(b'/') {
-            Some(slash) => {
-                let mut dir = BString::from(dir_prefix.as_bytes());
-                dir.extend_from_slice(&rest[..=slash]);
-                dir
-            }
-            None => BString::from(rel.as_bytes()),
+        let rest: &Path = if dir_path.as_os_str().is_empty() {
+            rel
+        } else {
+            let Ok(stripped) = rel.strip_prefix(dir_path) else {
+                continue;
+            };
+            stripped
         };
-        entries.insert(entry);
+        let mut rest_comps = rest.components();
+        let Some(Component::Normal(entry_name)) = rest_comps.next() else {
+            continue;
+        };
+        if !entry_name.as_encoded_bytes().starts_with(leaf_bytes) {
+            continue;
+        }
+        let is_dir = rest_comps.next().is_some();
+        entries.insert((entry_name.to_os_string(), is_dir));
     }
     entries
 }
 

@@ -435,57 +466,93 @@
                 .collect()
         };
 
         // Root level: changed dirs first, deduplicated across
-        // changed/unchanged.
+        // changed/unchanged, using the OS standard separator for dirs.
         let empty = HashSet::new();
         assert_eq!(
             vals(collect_level_candidates(
                 &changed,
                 &unchanged,
-                BStr::new(b""),
-                BStr::new(b""),
-                false,
+                Path::new(""),
+                OsStr::new(""),
                 &empty
             )),
             vec![
-                OsString::from("crates/"),
-                OsString::from("src/"),
+                OsString::from(format!("crates{MAIN_SEPARATOR_STR}")),
+                OsString::from(format!("src{MAIN_SEPARATOR_STR}")),
                 OsString::from("Cargo.toml"),
-                OsString::from("docs/"),
+                OsString::from(format!("docs{MAIN_SEPARATOR_STR}")),
             ]
         );
 
-        // One level inside `crates/` with `./` preserved.
+        // One level inside `./crates/` preserves the user's exact typed prefix.
         assert_eq!(
             vals(collect_level_candidates(
                 &changed,
                 &unchanged,
-                BStr::new(b""),
-                BStr::new(b"crates/"),
-                true,
+                Path::new(""),
+                OsStr::new("./crates/"),
                 &empty
             )),
             vec![
-                OsString::from("./crates/tui/"),
-                OsString::from("./crates/core/"),
+                OsString::from(format!("./crates/tui{MAIN_SEPARATOR_STR}")),
+                OsString::from(format!("./crates/core{MAIN_SEPARATOR_STR}")),
             ]
         );
 
+        // Redundant separators in the user's typed prefix (`crates//t`) are
+        // preserved verbatim so shells never drop the completion.
+        assert_eq!(
+            vals(collect_level_candidates(
+                &changed,
+                &unchanged,
+                Path::new(""),
+                OsStr::new("crates//t"),
+                &empty
+            )),
+            vec![OsString::from(format!("crates//tui{MAIN_SEPARATOR_STR}"))]
+        );
+
         // Subdirectory CWD with already-entered file skipped and prefix match.
         let mut already = HashSet::new();
-        already.insert(BString::from("alpha.rs"));
+        already.insert(PathBuf::from("alpha.rs"));
         assert_eq!(
             vals(collect_level_candidates(
                 &changed,
                 &unchanged,
-                BStr::new(b"src/"),
-                BStr::new(b"b"),
-                true,
+                Path::new("src"),
+                OsStr::new("./b"),
                 &already
             )),
             vec![OsString::from("./beta.rs")]
         );
+
+        // Windows backslash typed prefixes (`.\crates\t`, `.\b`) preserve `\`
+        // verbatim and append `\` via `MAIN_SEPARATOR_STR`.
+        #[cfg(windows)]
+        {
+            assert_eq!(
+                vals(collect_level_candidates(
+                    &changed,
+                    &unchanged,
+                    Path::new(""),
+                    OsStr::new(r".\crates\t"),
+                    &empty
+                )),
+                vec![OsString::from(r".\crates\tui\")]
+            );
+            assert_eq!(
+                vals(collect_level_candidates(
+                    &changed,
+                    &unchanged,
+                    Path::new("src"),
+                    OsStr::new(r".\b"),
+                    &already
+                )),
+                vec![OsString::from(r".\beta.rs")]
+            );
+        }
     }
 
     #[cfg(unix)]
     #[test]

@@ -498,11 +565,10 @@
         // Top-level directory completion preserves raw `\xff` byte.
         let top = collect_level_candidates(
             &changed,
             &[],
-            BStr::new(b""),
-            BStr::new(b"dir_"),
-            false,
+            Path::new(""),
+            OsStr::from_bytes(b"dir_"),
             &empty,
         );
         assert_eq!(top.len(), 1);
         assert_eq!(top[0].get_value(), OsStr::from_bytes(b"dir_\xff/"));

@@ -511,11 +577,10 @@
         // `./` prefix intact.
         let nested = collect_level_candidates(
             &changed,
             &[],
-            BStr::new(b""),
-            BStr::new(b"dir_\xff/"),
-            true,
+            Path::new(""),
+            OsStr::from_bytes(b"./dir_\xff/"),
             &empty,
         );
         assert_eq!(nested.len(), 1);
         assert_eq!(

@@ -539,12 +604,16 @@
             &[OsString::from("./src/a.rs")],
             Some(dir),
         );
         assert_eq!(review_ctx.cwd, PathBuf::from("/tmp/repo"));
-        assert_eq!(review_ctx.git_revs, vec!["main..work"]);
+        assert_eq!(review_ctx.git_revs, vec![OsString::from("main..work")]);
         assert!(review_ctx.staged);
         assert!(!review_ctx.use_fs_fallback);
-        assert!(review_ctx.already_present.contains(BStr::new(b"src/a.rs")));
+        assert!(
+            review_ctx
+                .already_present
+                .contains(&Path::new("src").join("a.rs"))
+        );
 
         let diff_ctx = build_pathspec_context(
             &[
                 OsString::from("diffuse"),
```

</details>

<details open>
<summary><b>crates/diffuse/src/cli/dispatch.rs</b> <code>(31kB −24B: -32 +31)</code></summary>

```diff
@@ -1,11 +1,13 @@
 //! Command routing and execution dispatch across TUI, pager, markdown, direct
 //! path diffing, and streaming diff modes.
 
 use std::{
-    env, fs,
+    env,
+    ffi::OsString,
+    fs,
     io::{self, IsTerminal, Write},
-    path::{Path, PathBuf},
+    path::Path,
     process,
     sync::mpsc::Receiver,
 };
 

@@ -52,28 +54,34 @@
         eprintln!("diffuse: corrupt diff: {e}");
         had_error = true;
     }
     for missing in &outcome.unmatched_pathspecs {
-        eprintln!("diffuse: warning: pathspec '{missing}' did not match any file(s)");
+        eprintln!(
+            "diffuse: warning: pathspec '{}' did not match any file(s)",
+            missing.to_string_lossy()
+        );
         had_error = true;
     }
     if had_error {
         process::exit(2);
     }
 }
 
-fn report_missing_pathspecs_and_exit(missing: &[String]) -> ! {
+fn report_missing_pathspecs_and_exit(missing: &[OsString]) -> ! {
     for ps in missing {
-        eprintln!("diffuse: pathspec '{ps}' did not match any file(s)");
+        eprintln!(
+            "diffuse: pathspec '{}' did not match any file(s)",
+            ps.to_string_lossy()
+        );
     }
     process::exit(2);
 }
 
 /// Decide whether an invocation routes to non-interactive diff stream parsing
 /// (`true`) or to the git review/direct reviewer (`false`).
 pub fn route_mode(
-    diff_opt: Option<&str>,
-    git_revs: &[String],
+    diff_opt: Option<&Path>,
+    git_revs: &[OsString],
     stdin_tty: bool,
     has_piped_stdin: bool,
 ) -> bool {
     if diff_opt.is_some() {

@@ -285,9 +293,9 @@
 fn dispatch_path_diff(
     args: &Args,
     p1: &Path,
     p2: &Path,
-    pathspecs: &[String],
+    pathspecs: &[OsString],
     is_json: bool,
     is_jsonl: bool,
     is_markdown: bool,
     is_raw: bool,

@@ -309,12 +317,9 @@
         args.context as u32,
         diffuse::git::WhitespaceMode::TrimEquality,
     )?;
 
-    let explicit_notes_path = args.notes_file.as_ref();
-    let notes_path = explicit_notes_path
-        .map(PathBuf::from)
-        .unwrap_or_else(default_notes_path);
+    let notes_path = args.notes_file.clone().unwrap_or_else(default_notes_path);
     let loaded_db = load_notes(&notes_path);
 
     let subject = ReviewSubject::Paths {
         old: p1.to_path_buf(),

@@ -414,10 +419,10 @@
 #[allow(clippy::too_many_arguments)]
 fn dispatch_diff_stream(
     args: &Args,
     reader: Option<Box<dyn io::BufRead + Send + 'static>>,
-    diff_opt: Option<&str>,
-    pathspecs: &[String],
+    diff_opt: Option<&Path>,
+    pathspecs: &[OsString],
     is_json: bool,
     is_jsonl: bool,
     is_markdown: bool,
     is_raw: bool,

@@ -427,16 +432,13 @@
     stdin_tty: bool,
     stdout_tty: bool,
     colorize: bool,
 ) -> io::Result<()> {
-    let explicit_notes_path = args.notes_file.as_ref();
-    let notes_path = explicit_notes_path
-        .map(PathBuf::from)
-        .unwrap_or_else(default_notes_path);
+    let notes_path = args.notes_file.clone().unwrap_or_else(default_notes_path);
     let loaded_db = load_notes(&notes_path);
 
     let subject = match diff_opt {
-        Some(path) => ReviewSubject::PatchFile(PathBuf::from(path)),
+        Some(path) => ReviewSubject::PatchFile(path.to_path_buf()),
         None => ReviewSubject::DiffStream {
             label: "<stdin>".to_string(),
         },
     };

@@ -584,10 +586,10 @@
 
 #[allow(clippy::too_many_arguments)]
 fn dispatch_git_review(
     args: &Args,
-    git_revs: &[String],
-    pathspecs: &[String],
+    git_revs: &[OsString],
+    pathspecs: &[OsString],
     is_json: bool,
     is_jsonl: bool,
     is_markdown: bool,
     is_raw: bool,

@@ -605,30 +607,27 @@
             repo_root.display()
         );
         process::exit(2);
     }
+    let rev_strings: Vec<String> = git_revs
+        .iter()
+        .map(|r| r.to_string_lossy().into_owned())
+        .collect();
     let git_repo = Repository::open(&repo_root).or_else(|_| Repository::discover(&repo_root));
     let compare = match &git_repo {
-        Ok(r) => GitCompare::resolve(r, git_revs, args.staged),
-        Err(_) => GitCompare::from_args(git_revs, args.staged),
+        Ok(r) => GitCompare::resolve(r, &rev_strings, args.staged),
+        Err(_) => GitCompare::from_args(&rev_strings, args.staged),
     };
     if !pathspecs.is_empty()
         && let Ok(ref r) = git_repo
         && let Err(missing) = validate_git_pathspecs(&repo_root, r, &compare, pathspecs)
     {
         report_missing_pathspecs_and_exit(&missing);
     }
-    let notes_path = args
-        .notes_file
-        .as_ref()
-        .map(Path::new)
-        .map(|p| p.to_path_buf())
-        .unwrap_or_else(default_notes_path);
+    let notes_path = args.notes_file.clone().unwrap_or_else(default_notes_path);
     let loaded_db = load_notes(&notes_path);
 
-    let canonical_root = repo_root
-        .canonicalize()
-        .unwrap_or_else(|_| repo_root.clone());
+    let canonical_root = diffuse_git::path::canonicalize_path(&repo_root);
     let subject = ReviewSubject::Git {
         root: canonical_root,
         compare: compare.clone(),
     };
```

</details>

<details open>
<summary><b>crates/diffuse/src/cli/theme.rs</b> <code>(3.9kB +134B: -5 +10)</code></summary>

```diff
@@ -1,7 +1,7 @@
 //! Terminal theme resolution and color mode initialization.
 
-use std::env;
+use std::{env, ffi::OsStr};
 
 use diffuse::{
     TuiTheme,
     prelude::DiffuseTheme,

@@ -16,11 +16,13 @@
 /// all non-interactive tiers are silent does this return
 /// [`TuiTheme::AutoDetect`], instructing the TUI to send OSC 11 inside its own
 /// uninterrupted raw-mode session.
 #[must_use]
-pub fn resolve_tui_theme(cli_theme: Option<&str>) -> TuiTheme {
+pub fn resolve_tui_theme(cli_theme: Option<&OsStr>) -> TuiTheme {
     if let Some(spec) = cli_theme
-        && !spec.trim().eq_ignore_ascii_case("auto")
+        && !spec
+            .to_str()
+            .is_some_and(|s| s.trim().eq_ignore_ascii_case("auto"))
     {
         match load_theme(spec) {
             Ok(theme) => return TuiTheme::Resolved(theme),
             Err(err) => eprintln!("diffuse: {err}; falling back to default theme"),

@@ -64,11 +66,14 @@
 /// `auto` consults the environment in every target; [`ThemeTarget::Pager`]
 /// may additionally ask the terminal for its background while its output is
 /// attached to the terminal. Interactive TUI sessions use
 /// [`resolve_tui_theme`] so OSC 11 runs inside their own raw-mode lifecycle.
-pub fn resolve_theme(cli_theme: Option<&str>, target: ThemeTarget) -> DiffuseTheme {
+pub fn resolve_theme(cli_theme: Option<&OsStr>, target: ThemeTarget) -> DiffuseTheme {
     if let Some(spec) = cli_theme {
-        if spec.trim().eq_ignore_ascii_case("auto") {
+        if spec
+            .to_str()
+            .is_some_and(|s| s.trim().eq_ignore_ascii_case("auto"))
+        {
             return match target {
                 ThemeTarget::Pager => DiffuseTheme::auto_detect_pager(),
                 ThemeTarget::Batch => DiffuseTheme::auto_detect(),
             };
```

</details>

<details open>
<summary><b>crates/diffuse/src/notes_cli/add.rs</b> <code>(18kB +2.9kB: -27 +100)</code></summary>

```diff
@@ -1,10 +1,11 @@
 //! Handler for adding and relocating review notes on diff rows.
 
 use std::{
     collections::HashMap,
+    ffi::{OsStr, OsString},
     io::{self, IsTerminal, Read},
-    path::Path,
+    path::{Path, PathBuf},
     process,
 };
 
 use diffuse::{

@@ -21,25 +22,84 @@
 /// A reviewed diff with its hydrated file snapshots, whether loaded from a
 /// git work tree or from an explicit `--diff` file plus snapshot dirs.
 struct FileReview {
     diff: String,
-    new_content: HashMap<String, String>,
-    old_content: HashMap<String, String>,
+    new_content: HashMap<PathBuf, String>,
+    old_content: HashMap<PathBuf, String>,
+}
+
+fn looks_like_line_span_bytes(bytes: &[u8]) -> bool {
+    if let Some(dash) = bytes.iter().position(|&b| b == b'-') {
+        let a = &bytes[..dash];
+        let b = &bytes[dash + 1..];
+        !a.is_empty()
+            && !b.is_empty()
+            && a.iter().all(u8::is_ascii_digit)
+            && b.iter().all(u8::is_ascii_digit)
+    } else {
+        !bytes.is_empty() && bytes.iter().all(u8::is_ascii_digit)
+    }
+}
+
+/// Split `<file>:<line>` or `<file>:<start>-<end>` on the last ASCII `:` only
+/// when the suffix actually matches line-span syntax (`<digits>` or
+/// `<digits>-<digits>`) and the path prefix is non-empty. Bare filenames
+/// containing colons (including Windows drive paths `C:\...` / `C:foo.rs` and
+/// POSIX/macOS names like `foo:bar.rs`) return `None` intact.
+pub(super) fn split_target_colon(target: &OsStr) -> Option<(PathBuf, String)> {
+    let bytes = target.as_encoded_bytes();
+    let pos = bytes.iter().rposition(|&b| b == b':')?;
+    if pos == 0 {
+        return None;
+    }
+    let (head, tail) = diffuse::core::parse::os_str_split_at_ascii_byte(target, pos);
+    let tail_bytes = tail.as_encoded_bytes();
+    if !looks_like_line_span_bytes(tail_bytes) {
+        return None;
+    }
+    let range = std::str::from_utf8(tail_bytes)
+        .expect("ASCII digits and '-' are valid UTF-8")
+        .to_string();
+    Some((PathBuf::from(head), range))
+}
+
+/// Resolve a `<target>` argument into `(file_path, optional_range)`.
+///
+/// Even when the filename itself happens to end in `:<digits>` (e.g. a file
+/// literally named `foo:42`), if the unsplit path exists on disk and either
+/// explicit `--old`/`--new` coordinates were given or the split prefix does not
+/// exist, the filename is preserved verbatim.
+pub(super) fn resolve_target_and_span(
+    target: &OsStr,
+    has_explicit_coords: bool,
+    file_exists: impl Fn(&Path) -> bool,
+) -> (PathBuf, Option<String>) {
+    let raw_path = Path::new(target);
+    if let Some((head, range)) = split_target_colon(target) {
+        if file_exists(raw_path) && (has_explicit_coords || !file_exists(&head)) {
+            return (raw_path.to_path_buf(), None);
+        }
+        return (head, Some(range));
+    }
+    (raw_path.to_path_buf(), None)
 }
 
 /// Load an explicit `--diff` file with its `--old-dir` / `--new-dir`
 /// snapshots for `file_path`. Snapshot files absent from the given dirs stay
 /// absent (exactly like a file missing from a git diff); the raw diff file
 /// itself must read and parse, and a corrupt hunk header is refused with the
 /// input-error status, matching non-interactive diff streaming.
 fn load_file_review(
-    diff_path: &str,
-    file_path: &str,
+    diff_path: &Path,
+    file_path: &Path,
     old_dir: Option<&Path>,
     new_dir: Option<&Path>,
 ) -> FileReview {
     let diff = std::fs::read_to_string(diff_path).unwrap_or_else(|e| {
-        eprintln!("diffuse: cannot load diff file '{diff_path}': {e}");
+        eprintln!(
+            "diffuse: cannot load diff file '{}': {e}",
+            diff_path.display()
+        );
         process::exit(1);
     });
     // The old-side snapshot is looked up by the diff's old path so renames
     // resolve; when the diff does not cover the file, fall back to the new

@@ -51,21 +111,21 @@
         })
         .into_iter()
         .find(|f| f.path == file_path || f.old_path.as_deref() == Some(file_path))
         .and_then(|f| f.old_path.or(Some(f.path)))
-        .unwrap_or_else(|| file_path.to_string());
+        .unwrap_or_else(|| file_path.to_path_buf());
     let mut new_content = HashMap::new();
     if let Some(dir) = new_dir
         && let Ok(c) = std::fs::read_to_string(dir.join(file_path))
     {
-        new_content.insert(file_path.to_string(), c);
+        new_content.insert(file_path.to_path_buf(), c);
     }
     let mut old_content = HashMap::new();
     if let Some(dir) = old_dir
         && let Ok(c) = std::fs::read_to_string(dir.join(&old_lookup))
     {
         old_content.insert(old_lookup.clone(), c.clone());
-        old_content.insert(file_path.to_string(), c);
+        old_content.insert(file_path.to_path_buf(), c);
     }
     FileReview {
         diff,
         new_content,

@@ -74,9 +134,9 @@
 }
 
 #[allow(clippy::too_many_arguments)]
 pub fn handle_add(
-    target: &Option<String>,
+    target: &Option<OsString>,
     old: &Option<String>,
     new: &Option<String>,
     message: &Option<String>,
     text: &Option<String>,

@@ -91,17 +151,24 @@
     repo_key: &str,
     current_dir: &Path,
 ) -> io::Result<()> {
     // 1. Resolve the target file and coordinate spans.
-    let mut file_path: Option<String> = None;
+    let mut file_path: Option<PathBuf> = None;
     let mut target_span: Option<(u32, u32)> = None;
+    let has_explicit_coords = old.is_some() || new.is_some();
     if let Some(t) = target {
-        match t.split_once(':') {
-            Some((f, range)) => {
-                file_path = Some(f.to_string());
-                target_span = Some(parse_line_span(range, &format!("'{t}'")));
-            }
-            None => file_path = Some(t.clone()),
+        let (resolved_path, resolved_range) =
+            resolve_target_and_span(t, has_explicit_coords, |p| {
+                current_dir.join(p).is_file()
+                    || args.new_dir.as_deref().is_some_and(|d| d.join(p).is_file())
+                    || args.old_dir.as_deref().is_some_and(|d| d.join(p).is_file())
+            });
+        file_path = Some(resolved_path);
+        if let Some(range) = resolved_range {
+            target_span = Some(parse_line_span(
+                &range,
+                &format!("'{}'", t.to_string_lossy()),
+            ));
         }
     }
     let Some(file_path) = file_path else {
         eprintln!(

@@ -126,10 +193,10 @@
         }
     }
     if new_span.is_none() && old_span.is_none() {
         eprintln!(
-            "diffuse: missing line coordinates (provide {file}:<line>, --new N, or --old N)",
-            file = file_path
+            "diffuse: missing line coordinates (provide {}:<line>, --new N, or --old N)",
+            file_path.display()
         );
         process::exit(1);
     }
     // A both-side anchor locates one set of rows: the spans must be equally

@@ -170,10 +237,10 @@
         "resolved" | "resolve" => NoteStatus::Resolved,
         _ => NoteStatus::Open,
     };
 
-    let effective_revs = if let Some(r) = rev.as_ref().or(notes_args.rev.as_ref()) {
-        vec![r.clone()]
+    let effective_revs: Vec<OsString> = if let Some(r) = rev.as_ref().or(notes_args.rev.as_ref()) {
+        vec![OsString::from(r)]
     } else if !notes_args.revision.git_revs.is_empty() {
         notes_args.revision.git_revs.clone()
     } else {
         args.revision.git_revs.clone()

@@ -210,13 +277,14 @@
             args.old_dir.as_deref(),
             args.new_dir.as_deref(),
         ))
     } else if is_inside_work_tree(current_dir) {
+        let file_pathspec = file_path.as_os_str().to_os_string();
         Some(
             load_git_repo(
                 current_dir,
-                &effective_revs,
-                std::slice::from_ref(&file_path),
+                &parsed_revs,
+                std::slice::from_ref(&file_pathspec),
                 args.staged,
                 ENGINE_CONTEXT,
             )
             .map(|g| FileReview {

@@ -253,9 +321,10 @@
             // Reviewed file where the requested content side has no
             // snapshot (e.g. a new-side span on a deleted file).
             if args.diff.is_some() {
                 eprintln!(
-                    "diffuse: no old-side content for '{file_path}': pass --old-dir <DIR> holding the pre-image snapshot (and check the file is covered by --diff)"
+                    "diffuse: no old-side content for '{}': pass --old-dir <DIR> holding the pre-image snapshot (and check the file is covered by --diff)",
+                    file_path.display()
                 );
                 process::exit(1);
             }
             missing_file_exit(&file_path);

@@ -354,10 +423,14 @@
             Some(window) => window,
             None => {
                 if let (Some(os), Some(ns)) = (old_span, new_span) {
                     eprintln!(
-                        "diffuse: --old {}-{} and --new {}-{} do not locate the same diff rows in '{file_path}'",
-                        os.0, os.1, ns.0, ns.1,
+                        "diffuse: --old {}-{} and --new {}-{} do not locate the same diff rows in '{}'",
+                        os.0,
+                        os.1,
+                        ns.0,
+                        ns.1,
+                        file_path.display()
                     );
                     process::exit(1);
                 }
                 // Spans the pipeline did not materialize degrade to

@@ -407,9 +480,9 @@
     } else {
         println!(
             "Created note {} on {}:{} [{:?}] {}",
             note_id,
-            final_note.file,
+            diffuse::core::parse::path_display(&final_note.file),
             final_note.location.label(),
             status_val,
             status_val.glyph()
         );
```

</details>

<details open>
<summary><b>crates/diffuse/src/notes_cli/list.rs</b> <code>(7kB +254B: -8 +14)</code></summary>

```diff
@@ -1,7 +1,7 @@
 //! Handler for listing review notes across files and revisions.
 
-use std::{io, path::Path};
+use std::{ffi::OsString, io, path::Path};
 
 use diffuse::prelude::*;
 
 use super::format::{plain_row_texts, print_note_text, print_rows_with_context};

@@ -55,9 +55,9 @@
     let mut combined_revision = args.revision.clone();
     combined_revision.extend(&notes_args.revision);
     combined_revision.extend(&sub_revision);
     if let Some(r) = list_rev.as_ref().or(notes_args.rev.as_ref()) {
-        combined_revision.git_revs.push(r.clone());
+        combined_revision.git_revs.push(OsString::from(r));
     }
 
     let (revs, mut paths) =
         diffuse::core::parse_git_rev_and_pathspecs(repo.root(), &combined_revision.git_revs);

@@ -90,18 +90,18 @@
         paths,
         notes: Some(notes_scope),
     };
 
-    let mut all_notes: Vec<(&str, &ReviewNote)> = Vec::new();
+    let mut all_notes: Vec<(&Path, &ReviewNote)> = Vec::new();
     if let Some(rev_map) = db.get(repo_key) {
         for rk in &rev_keys {
             if let Some(file_map) = rev_map.get(*rk) {
                 for (file, notes) in file_map {
                     if !list_spec.matches_path(file, current_dir) {
                         continue;
                     }
                     for note in notes {
-                        all_notes.push((file.as_str(), note));
+                        all_notes.push((file.as_path(), note));
                     }
                 }
             }
         }

@@ -112,9 +112,9 @@
         .iter()
         .filter(|(_, n)| n.status.is_resolved())
         .count();
 
-    let filtered: Vec<(&str, &ReviewNote)> = all_notes
+    let filtered: Vec<(&Path, &ReviewNote)> = all_notes
         .into_iter()
         .filter(|(_, n)| {
             if all {
                 true

@@ -150,9 +150,10 @@
 
         for (file, note) in &filtered {
             let glyph = note.status.glyph();
             let lines = note.location.label();
-            println!("### {glyph} `{file}:{lines}` (`{}`)\n", note.id);
+            let file_display = diffuse::core::parse::path_display(file);
+            println!("### {glyph} `{file_display}:{lines}` (`{}`)\n", note.id);
             if show_source && !note.original_source_rows.is_empty() {
                 println!(
                     "```\n{}\n```\n",
                     plain_row_texts(&note.original_source_rows)

@@ -178,21 +179,26 @@
     }
 
     for (file, note) in &filtered {
         let lines = note.location.label();
+        let file_display = diffuse::core::parse::path_display(file);
         if use_color {
             let glyph_color = match note.status {
                 NoteStatus::Open => "\x1b[38;5;214m",
                 NoteStatus::InProgress => "\x1b[38;5;75m",
                 NoteStatus::Resolved => "\x1b[38;5;120m",
             };
             println!(
-                "{glyph_color}{}\x1b[0m \x1b[1m{file}:{lines}\x1b[0m \x1b[2m[{}]\x1b[0m",
+                "{glyph_color}{}\x1b[0m \x1b[1m{file_display}:{lines}\x1b[0m \x1b[2m[{}]\x1b[0m",
                 note.status.glyph(),
                 note.id
             );
         } else {
-            println!("{} {file}:{lines} [{}]", note.status.glyph(), note.id);
+            println!(
+                "{} {file_display}:{lines} [{}]",
+                note.status.glyph(),
+                note.id
+            );
         }
 
         if show_source && !note.original_source_rows.is_empty() {
             print_rows_with_context(&note.original_source_rows, use_color);
```

</details>

<details open>
<summary><b>crates/diffuse/src/notes_cli/mod.rs</b> <code>(3kB −71B: -6 +2)</code></summary>

```diff
@@ -1,7 +1,7 @@
 //! CLI handlers for the `diffuse notes` subcommand suite.
 
-use std::{env, io, path::PathBuf, process};
+use std::{env, io, process};
 
 use diffuse::{git::is_inside_work_tree, prelude::*};
 
 use crate::{Args, NotesAction, NotesArgs};

@@ -20,13 +20,9 @@
 #[cfg(test)]
 pub(crate) use span::relocate_span;
 
 pub fn run_notes_command(notes_args: &NotesArgs, args: &Args) -> io::Result<()> {
-    let notes_path = args
-        .notes_file
-        .as_ref()
-        .map(PathBuf::from)
-        .unwrap_or_else(default_notes_path);
+    let notes_path = args.notes_file.clone().unwrap_or_else(default_notes_path);
     let mut db = load_notes(&notes_path);
 
     let current_dir = env::current_dir()?;
     let repo = if is_inside_work_tree(&current_dir) {
```

</details>

<details open>
<summary><b>crates/diffuse/src/notes_cli/mutate.rs</b> <code>(7kB +150B: -2 +4)</code></summary>

```diff
@@ -39,9 +39,10 @@
 
     if markdown {
         let glyph = note.status.glyph();
         let lines = note.location.label();
-        println!("### {glyph} `{file}:{lines}` (`{}`)\n", note.id);
+        let file_display = diffuse::core::parse::path_display(file);
+        println!("### {glyph} `{file_display}:{lines}` (`{}`)\n", note.id);
         println!("- **Status**: {glyph} {:?}", note.status);
         println!("- **Location**: {}", note.location.label());
         println!("- **Created**: {}", note.created_at);
         if show_source && !note.original_source_rows.is_empty() {

@@ -54,12 +55,13 @@
         return Ok(());
     }
 
     let lines = note.location.label();
+    let file_display = diffuse::core::parse::path_display(file);
     let use_color = init_color_mode(&args.color, args.no_color);
     println!("Note:     {}", note.id);
     println!("Status:   {} {:?}", note.status.glyph(), note.status);
-    println!("File:     {file}:{lines}");
+    println!("File:     {file_display}:{lines}");
     println!("Created:  {}", note.created_at);
     if show_source && !note.original_source_rows.is_empty() {
         println!("Source:");
         print_rows_with_context(&note.original_source_rows, use_color);
```

</details>

<details open>
<summary><b>crates/diffuse/src/notes_cli/span.rs</b> <code>(5kB +74B: -6 +10)</code></summary>

```diff
@@ -1,7 +1,7 @@
 //! Line span parsing, bounds checking, and coordinate relocation algorithms.
 
-use std::process;
+use std::{path::Path, process};
 
 use diffuse::{notes::DiffCoord, prelude::*};
 
 /// Parse a line or inclusive range `N` or `N-M` into a `(start, end)` span.

@@ -125,21 +125,25 @@
     Some(window.into_iter().cloned().collect())
 }
 
 /// Exit when a file is not present in the reviewed content snapshots.
-pub fn missing_file_exit(path: &str) -> ! {
-    eprintln!("diffuse: file '{path}' is not part of the current diff");
+pub fn missing_file_exit(path: &Path) -> ! {
+    eprintln!(
+        "diffuse: file '{}' is not part of the current diff",
+        path.display()
+    );
     process::exit(1);
 }
 
 /// Reject spans running past the tracked content lines.
-pub fn check_span_bounds(sp: (u32, u32), lines: &[&str], path: &str) {
+pub fn check_span_bounds(sp: (u32, u32), lines: &[&str], path: &Path) {
     if sp.0 as usize > lines.len() || sp.1 as usize > lines.len() {
         eprintln!(
-            "diffuse: target range {}-{} exceeds the {} lines of '{path}'",
+            "diffuse: target range {}-{} exceeds the {} lines of '{}'",
             sp.0,
             sp.1,
-            lines.len()
+            lines.len(),
+            path.display()
         );
         process::exit(1);
     }
 }
```

</details>

<details open>
<summary><b>crates/diffuse/src/notes_cli/tests.rs</b> <code>(7kB +3.9kB: -0 +110)</code></summary>

```diff
@@ -108,4 +108,114 @@
             "every wrapped color line must have 2-space padding: {line:?}"
         );
     }
 }
+
+#[test]
+fn test_split_target_colon_windows_drives_and_macos_colons() {
+    use std::{
+        ffi::OsStr,
+        path::{Path, PathBuf},
+    };
+
+    use super::add::split_target_colon;
+
+    // Standard POSIX/relative targets
+    assert_eq!(
+        split_target_colon(OsStr::new("src/lib.rs:42")),
+        Some((PathBuf::from("src/lib.rs"), "42".to_string()))
+    );
+    assert_eq!(
+        split_target_colon(OsStr::new("src/lib.rs:10-20")),
+        Some((PathBuf::from("src/lib.rs"), "10-20".to_string()))
+    );
+    assert_eq!(split_target_colon(OsStr::new("src/lib.rs")), None);
+
+    // Windows drive-letter paths with and without a line span
+    assert_eq!(
+        split_target_colon(OsStr::new(r"C:\repo\src\lib.rs:42")),
+        Some((PathBuf::from(r"C:\repo\src\lib.rs"), "42".to_string()))
+    );
+    assert_eq!(
+        split_target_colon(OsStr::new(r"C:\repo\src\lib.rs:10-20")),
+        Some((PathBuf::from(r"C:\repo\src\lib.rs"), "10-20".to_string()))
+    );
+    assert_eq!(split_target_colon(OsStr::new(r"C:\repo\src\lib.rs")), None);
+    assert_eq!(split_target_colon(OsStr::new("C:/repo/src/lib.rs")), None);
+    assert_eq!(
+        split_target_colon(OsStr::new("C:lib.rs:5")),
+        Some((PathBuf::from("C:lib.rs"), "5".to_string()))
+    );
+
+    // macOS / POSIX filenames containing literal colons:
+    // - bare filename without a trailing `:<line>` span must NEVER be split;
+    // - filename with a trailing `:<line>` or `:<start>-<end>` splits on the
+    //   last `:`.
+    assert_eq!(split_target_colon(OsStr::new("dir/foo:bar.rs")), None);
+    assert_eq!(split_target_colon(OsStr::new("a:b:c.rs")), None);
+    assert_eq!(split_target_colon(OsStr::new(":42")), None);
+    assert_eq!(
+        split_target_colon(OsStr::new("dir/foo:bar.rs:10-20")),
+        Some((PathBuf::from("dir/foo:bar.rs"), "10-20".to_string()))
+    );
+    assert_eq!(
+        split_target_colon(OsStr::new("foo:42:10")),
+        Some((PathBuf::from("foo:42"), "10".to_string()))
+    );
+    assert_eq!(
+        split_target_colon(OsStr::new("foo.rs:0")),
+        Some((PathBuf::from("foo.rs"), "0".to_string()))
+    );
+
+    #[cfg(unix)]
+    {
+        use std::os::unix::ffi::OsStrExt;
+        let raw = OsStr::from_bytes(b"dir_\xff/a:b.rs:42");
+        assert_eq!(
+            split_target_colon(raw),
+            Some((
+                PathBuf::from(OsStr::from_bytes(b"dir_\xff/a:b.rs")),
+                "42".to_string()
+            ))
+        );
+    }
+
+    #[cfg(windows)]
+    {
+        use std::{ffi::OsString, os::windows::ffi::OsStringExt};
+        // Drive-relative bare path without a numeric line span is not split.
+        assert_eq!(split_target_colon(OsStr::new("C:lib.rs")), None);
+
+        let mut wide: Vec<u16> = r"C:\dir_".encode_utf16().collect();
+        wide.push(0xD800);
+        wide.extend(r"\file.rs".encode_utf16());
+        let bare = OsString::from_wide(&wide);
+        assert_eq!(split_target_colon(&bare), None);
+
+        let mut with_line = bare.clone();
+        with_line.push(":42");
+        assert_eq!(
+            split_target_colon(&with_line),
+            Some((PathBuf::from(&bare), "42".to_string()))
+        );
+    }
+
+    // `resolve_target_and_span` preserves even filenames ending in `:<digits>`
+    // (such as `foo:42`) when that unsplit file exists on disk.
+    use super::add::resolve_target_and_span;
+    assert_eq!(
+        resolve_target_and_span(OsStr::new("foo:42"), true, |p| p == Path::new("foo:42")),
+        (PathBuf::from("foo:42"), None)
+    );
+    assert_eq!(
+        resolve_target_and_span(OsStr::new("foo:42"), false, |p| p == Path::new("foo:42")),
+        (PathBuf::from("foo:42"), None)
+    );
+    assert_eq!(
+        resolve_target_and_span(OsStr::new("foo:42:10"), false, |p| p == Path::new("foo:42")),
+        (PathBuf::from("foo:42"), Some("10".to_string()))
+    );
+    assert_eq!(
+        resolve_target_and_span(OsStr::new("foo.rs:5"), true, |p| p == Path::new("foo.rs")),
+        (PathBuf::from("foo.rs"), Some("5".to_string()))
+    );
+}
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/wire/jsonl/tests.rs</b> <code>(45kB +7kB: -21 +224)</code></summary>

```diff
@@ -1,5 +1,8 @@
-use std::str;
+use std::{
+    path::{Path, PathBuf},
+    str,
+};
 
 use super::*;
 use crate::{
     counts::FileCounts,

@@ -9,9 +12,9 @@
 };
 
 fn sample_output_file() -> OutputFile {
     OutputFile {
-        path: "src/sample.rs".to_string(),
+        path: PathBuf::from("src/sample.rs"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: FileStatus::Modified,

@@ -145,19 +148,22 @@
 
 #[test]
 fn test_jsonl_roundtrip_renamed_file() {
     let mut file = sample_output_file();
-    file.path = "src/new.rs".to_string();
-    file.old_path = Some("src/old.rs".to_string());
+    file.path = PathBuf::from("src/new.rs");
+    file.old_path = Some(PathBuf::from("src/old.rs"));
     file.status = FileStatus::Renamed;
     let mut buffer = Vec::new();
     emit_file_jsonl(&file, &mut buffer).expect("emit jsonl");
 
     let text = str::from_utf8(&buffer).expect("valid utf8");
     let decoded = decode_jsonl_str(text).expect("decode jsonl");
     assert_eq!(decoded.len(), 1);
-    assert_eq!(decoded[0].path, "src/new.rs");
-    assert_eq!(decoded[0].old_path.as_deref(), Some("src/old.rs"));
+    assert_eq!(decoded[0].path, Path::new("src/new.rs"));
+    assert_eq!(
+        decoded[0].old_path.as_deref(),
+        Some(Path::new("src/old.rs"))
+    );
     assert_eq!(decoded[0].status, "renamed");
 }
 
 #[test]

@@ -207,10 +213,10 @@
 
 #[test]
 fn test_common_directory_prefix_and_display() {
     let file1 = OutputFile {
-        path: "crates/diffuse-core/src/algo.rs".to_string(),
-        old_path: Some("crates/diffuse-core/src/algo/mod.rs".to_string()),
+        path: PathBuf::from("crates/diffuse-core/src/algo.rs"),
+        old_path: Some(PathBuf::from("crates/diffuse-core/src/algo/mod.rs")),
         old_mode: None,
         new_mode: None,
         status: FileStatus::Renamed,
         new_line_count: 0,

@@ -229,9 +235,9 @@
         new_bytes: None,
         raw_source: None,
     };
     let file2 = OutputFile {
-        path: "crates/diffuse-core/src/apply.rs".to_string(),
+        path: PathBuf::from("crates/diffuse-core/src/apply.rs"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: FileStatus::Modified,

@@ -258,9 +264,16 @@
         untracked_skipped: vec![],
     };
 
     let prefix = output.common_directory_prefix();
-    assert_eq!(prefix.as_deref(), Some("crates/diffuse-core/src/"));
+    assert_eq!(
+        prefix.as_deref(),
+        Some(Path::new("crates/diffuse-core/src"))
+    );
+    assert_eq!(
+        prefix.as_deref().map(crate::wire::format_directory_prefix),
+        Some("crates/diffuse-core/src/".to_string())
+    );
 
     assert_eq!(
         file1.display_path_with_prefix(prefix.as_deref()),
         "algo/mod.rs -> algo.rs"

@@ -272,9 +285,9 @@
 
     // If change edits files in the root, common prefix is None and paths are
     // not abbreviated
     let root_file = OutputFile {
-        path: "Cargo.toml".to_string(),
+        path: PathBuf::from("Cargo.toml"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: FileStatus::Modified,

@@ -323,10 +336,10 @@
 
     // Edge cases: partial directory name overlap, file-vs-dir name clash,
     // leading slash, and rename spanning distinct roots.
     let make_file = |path: &str, old_path: Option<&str>| OutputFile {
-        path: path.to_string(),
-        old_path: old_path.map(ToString::to_string),
+        path: PathBuf::from(path),
+        old_path: old_path.map(PathBuf::from),
         ..file1.clone()
     };
     let partial_dir = PipelineOutput {
         files: vec![make_file("a/bc/x.rs", None), make_file("a/bd/y.rs", None)],

@@ -334,9 +347,9 @@
         untracked_skipped: vec![],
     };
     assert_eq!(
         partial_dir.common_directory_prefix(),
-        Some("a/".to_string())
+        Some(PathBuf::from("a"))
     );
 
     let file_vs_dir = PipelineOutput {
         files: vec![make_file("a/b/c.rs", None), make_file("a/b", None)],

@@ -344,9 +357,9 @@
         untracked_skipped: vec![],
     };
     assert_eq!(
         file_vs_dir.common_directory_prefix(),
-        Some("a/".to_string())
+        Some(PathBuf::from("a"))
     );
 
     let leading_slash = PipelineOutput {
         files: vec![make_file("/a/b.rs", None), make_file("/c/d.rs", None)],

@@ -354,10 +367,11 @@
         untracked_skipped: vec![],
     };
     assert_eq!(
         leading_slash.common_directory_prefix(),
-        Some("/".to_string())
+        Some(PathBuf::from("/"))
     );
+    assert_eq!(crate::wire::format_directory_prefix(Path::new("/")), "/");
 
     let disjoint_rename = PipelineOutput {
         files: vec![
             make_file("src/a.rs", Some("old/a.rs")),

@@ -371,9 +385,9 @@
 
 #[test]
 fn test_display_status_mode_change_and_renames() {
     let mut file = OutputFile {
-        path: "script.sh".to_string(),
+        path: PathBuf::from("script.sh"),
         old_path: None,
         old_mode: Some("100644".to_string()),
         new_mode: Some("100755".to_string()),
         status: FileStatus::ModeChanged,

@@ -395,9 +409,9 @@
     };
     assert_eq!(file.display_status(), "mode 100644 ➞ 100755, 1kB");
 
     // Renamed + mode change
-    file.old_path = Some("old_script.sh".to_string());
+    file.old_path = Some(PathBuf::from("old_script.sh"));
     file.status = FileStatus::Renamed;
     assert_eq!(file.display_status(), "renamed, mode 100644 ➞ 100755, 1kB");
 
     // Renamed only

@@ -585,9 +599,9 @@
 
     // Necessary metadata preserved
     assert_eq!(file.counts.adds, 5);
     assert_eq!(file.counts.dels, 2);
-    assert_eq!(file.path, "src/sample.rs");
+    assert_eq!(file.path, Path::new("src/sample.rs"));
     assert_eq!(file.status, "modified");
 }
 
 #[test]

@@ -1090,10 +1104,10 @@
 fn test_emit_file_jsonl_borrowed_matches_owned_wire_records() {
     use crate::wire::jsonl::{FileFooter, FileHeader, HunkHeader};
 
     let file = OutputFile {
-        path: "src/new.rs".to_string(),
-        old_path: Some("src/old.rs".to_string()),
+        path: PathBuf::from("src/new.rs"),
+        old_path: Some(PathBuf::from("src/old.rs")),
         old_mode: Some("100644".to_string()),
         new_mode: Some("100755".to_string()),
         status: FileStatus::Renamed,
         is_binary: true,

@@ -1176,4 +1190,193 @@
     expected.push(b'\n');
 
     assert_eq!(emitted_str, String::from_utf8(expected).unwrap());
 }
+
+#[cfg(unix)]
+#[test]
+fn test_non_utf8_paths_wire_jsonl_common_prefix_and_notes_save() {
+    use std::{ffi::OsStr, os::unix::ffi::OsStrExt, path::PathBuf};
+
+    let dir = PathBuf::from(OsStr::from_bytes(b"dir_\xff"));
+    let p_a = PathBuf::from(OsStr::from_bytes(b"dir_\xff/a_\xfe.rs"));
+    let p_b = PathBuf::from(OsStr::from_bytes(b"dir_\xff/b_\xfd.rs"));
+
+    let mut f1 = sample_output_file();
+    f1.path = p_a.clone();
+    f1.old_path = Some(PathBuf::from(OsStr::from_bytes(b"dir_\xff/old_\xfe.rs")));
+    let mut f2 = sample_output_file();
+    f2.path = p_b.clone();
+
+    let output = PipelineOutput {
+        files: vec![f1.clone(), f2],
+        branch: "main".to_string(),
+        untracked_skipped: vec![p_b.clone()],
+    };
+    assert_eq!(output.common_directory_prefix(), Some(dir.clone()));
+    assert_eq!(
+        f1.display_path_with_prefix(Some(&dir)),
+        "old_\u{FFFD}.rs -> a_\u{FFFD}.rs"
+    );
+
+    // JSON and JSONL serialization degrade non-UTF-8 paths lossily instead of
+    // failing.
+    let json = serde_json::to_string(&output).expect("serialize OutputFile with non-UTF-8 path");
+    assert!(json.contains("a_\u{FFFD}.rs"));
+    let mut jsonl = Vec::new();
+    emit_file_jsonl(&f1, &mut jsonl).expect("emit JSONL with non-UTF-8 path");
+    let jsonl_str = String::from_utf8(jsonl).expect("valid UTF-8 JSONL");
+    assert!(jsonl_str.contains("a_\u{FFFD}.rs"));
+
+    // NotesDB with a non-UTF-8 PathBuf key saves cleanly.
+    let tmp = tempfile::tempdir().expect("tempdir");
+    let notes_path = tmp.path().join("notes.json");
+    let mut db = crate::notes::NotesDB::new();
+    crate::notes::add_note(
+        &mut db,
+        "repo",
+        "",
+        crate::notes::ReviewNote {
+            id: "n1".to_string(),
+            file: p_a.clone(),
+            location: crate::notes::NoteLocation::File,
+            text: "non-utf8 path note".to_string(),
+            ..Default::default()
+        },
+    );
+    crate::notes::save_notes(&notes_path, &db).expect("save notes DB with non-UTF-8 file key");
+    let raw = std::fs::read_to_string(&notes_path).expect("read saved notes");
+    assert!(raw.contains("a_\u{FFFD}.rs"));
+}
+
+#[test]
+fn test_macos_nfd_spaces_colons_and_unix_backslash_wire_paths() {
+    use crate::wire::{format_directory_prefix, format_rename_path};
+
+    // macOS APFS NFD decomposed directory and filenames with spaces/colons.
+    let mut f1 = sample_output_file();
+    f1.path = PathBuf::from("my dir/caf\u{0065}\u{0301}/a:1.rs");
+    f1.old_path = Some(PathBuf::from("my dir/caf\u{0065}\u{0301}/old:1.rs"));
+    let mut f2 = sample_output_file();
+    f2.path = PathBuf::from("my dir/caf\u{0065}\u{0301}/b.rs");
+
+    let output = PipelineOutput {
+        files: vec![f1.clone(), f2],
+        branch: "main".to_string(),
+        untracked_skipped: vec![],
+    };
+    let expected_prefix = PathBuf::from("my dir/caf\u{0065}\u{0301}");
+    assert_eq!(
+        output.common_directory_prefix(),
+        Some(expected_prefix.clone())
+    );
+    assert_eq!(
+        format_directory_prefix(&expected_prefix),
+        "my dir/caf\u{0065}\u{0301}/"
+    );
+    assert_eq!(
+        f1.display_path_with_prefix(Some(&expected_prefix)),
+        "old:1.rs -> a:1.rs"
+    );
+    assert_eq!(
+        format_rename_path(
+            "my dir/caf\u{0065}\u{0301}/old:1.rs",
+            "my dir/caf\u{0065}\u{0301}/a:1.rs"
+        ),
+        "my dir/caf\u{0065}\u{0301}/old:1.rs -> a:1.rs"
+    );
+
+    // JSON/JSONL round-trip preserves NFD bytes verbatim.
+    let mut jsonl = Vec::new();
+    emit_file_jsonl(&f1, &mut jsonl).expect("emit JSONL with NFD path");
+    let jsonl_str = String::from_utf8(jsonl).expect("valid UTF-8");
+    assert!(jsonl_str.contains("my dir/caf\u{0065}\u{0301}/a:1.rs"));
+
+    // On Unix/macOS, literal backslashes in filenames do NOT split into a
+    // synthetic directory prefix.
+    #[cfg(unix)]
+    {
+        let mut b1 = sample_output_file();
+        b1.path = PathBuf::from(r"dir\a.rs");
+        let mut b2 = sample_output_file();
+        b2.path = PathBuf::from(r"dir\b.rs");
+        let backslash_out = PipelineOutput {
+            files: vec![b1, b2],
+            branch: String::new(),
+            untracked_skipped: vec![],
+        };
+        assert_eq!(backslash_out.common_directory_prefix(), None);
+        assert_eq!(
+            format_rename_path(r"dir\a.rs", r"dir\b.rs"),
+            r"dir\a.rs -> dir\b.rs"
+        );
+    }
+}
+
+#[cfg(windows)]
+#[test]
+fn test_windows_backslash_drive_prefix_and_lone_surrogate_wire_paths() {
+    use std::{ffi::OsString, os::windows::ffi::OsStringExt};
+
+    use crate::wire::{format_directory_prefix, format_rename_path};
+
+    // Windows absolute paths with backslashes share a component prefix and
+    // format cleanly with `/` separators.
+    let mut f1 = sample_output_file();
+    f1.path = PathBuf::from(r"C:\repo\src\a.rs");
+    f1.old_path = Some(PathBuf::from(r"C:\repo\src\old.rs"));
+    let mut f2 = sample_output_file();
+    f2.path = PathBuf::from(r"C:\repo\src\b.rs");
+
+    let output = PipelineOutput {
+        files: vec![f1.clone(), f2],
+        branch: "main".to_string(),
+        untracked_skipped: vec![],
+    };
+    let expected_prefix = PathBuf::from(r"C:\repo\src");
+    assert_eq!(
+        output.common_directory_prefix(),
+        Some(expected_prefix.clone())
+    );
+    assert_eq!(format_directory_prefix(&expected_prefix), "C:/repo/src/");
+    assert_eq!(
+        f1.display_path_with_prefix(Some(&expected_prefix)),
+        "old.rs -> a.rs"
+    );
+
+    // Drive-relative Windows rename keeps `C:src/` without inserting an extra
+    // slash right after `C:`.
+    assert_eq!(
+        format_rename_path(r"C:src\old.rs", r"C:src\new.rs"),
+        "C:src/old.rs -> new.rs"
+    );
+
+    // Lone UTF-16 surrogates degrade cleanly in JSON, JSONL, and NotesDB.
+    let mut wide: Vec<u16> = r"dir_".encode_utf16().collect();
+    wide.push(0xD800);
+    wide.extend(r"\file.rs".encode_utf16());
+    let sur_path = PathBuf::from(OsString::from_wide(&wide));
+
+    let mut sf = sample_output_file();
+    sf.path = sur_path.clone();
+    let json = serde_json::to_string(&sf).expect("serialize Windows surrogate path");
+    assert!(json.contains("dir_\u{FFFD}/file.rs"));
+
+    let tmp = tempfile::tempdir().expect("tempdir");
+    let notes_path = tmp.path().join("notes.json");
+    let mut db = crate::notes::NotesDB::new();
+    crate::notes::add_note(
+        &mut db,
+        "repo",
+        "",
+        crate::notes::ReviewNote {
+            id: "n1".to_string(),
+            file: sur_path,
+            location: crate::notes::NoteLocation::File,
+            text: "windows surrogate note".to_string(),
+            ..Default::default()
+        },
+    );
+    crate::notes::save_notes(&notes_path, &db).expect("save notes DB with surrogate file key");
+    let raw = std::fs::read_to_string(&notes_path).expect("read saved notes");
+    assert!(raw.contains("dir_\u{FFFD}/file.rs"));
+}
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/collapse/tests.rs</b> <code>(38kB +87B: -17 +18)</code></summary>

```diff
@@ -1,6 +1,7 @@
 use std::{
     collections::HashMap,
+    path::PathBuf,
     sync::mpsc,
     thread,
     time::{Duration, Instant},
 };

@@ -24,16 +25,16 @@
      let y = 2;
  }
 "#;
     let new_content = [(
-        "filesystem.rs".to_string(),
+        PathBuf::from("filesystem.rs"),
         "fn test() {\n    let x = 1;\n    // new comment — em dash updated\n    let y = 2;\n}\n"
             .to_string(),
     )]
     .into_iter()
     .collect();
     let old_content = [(
-        "filesystem.rs".to_string(),
+        PathBuf::from("filesystem.rs"),
         "fn test() {\n    let x = 1;\n    // old comment — em dash\n}\n".to_string(),
     )]
     .into_iter()
     .collect();

@@ -117,29 +118,29 @@
 new mode 100755
 "#;
     let new_content = [
         (
-            "pure_renamed_new.rs".to_string(),
+            PathBuf::from("pure_renamed_new.rs"),
             "fn same() {}\n".to_string(),
         ),
         (
-            "renamed_with_changes_new.rs".to_string(),
+            PathBuf::from("renamed_with_changes_new.rs"),
             "new\n".to_string(),
         ),
-        ("script.sh".to_string(), "#!/bin/sh\n".to_string()),
+        (PathBuf::from("script.sh"), "#!/bin/sh\n".to_string()),
     ]
     .into_iter()
     .collect();
     let old_content = [
         (
-            "pure_renamed_old.rs".to_string(),
+            PathBuf::from("pure_renamed_old.rs"),
             "fn same() {}\n".to_string(),
         ),
         (
-            "renamed_with_changes_old.rs".to_string(),
+            PathBuf::from("renamed_with_changes_old.rs"),
             "old\n".to_string(),
         ),
-        ("script.sh".to_string(), "#!/bin/sh\n".to_string()),
+        (PathBuf::from("script.sh"), "#!/bin/sh\n".to_string()),
     ]
     .into_iter()
     .collect();
 

@@ -187,9 +188,9 @@
 -line 2
 -line 3
 "#;
     let old_content = [(
-        "deleted.rs".to_string(),
+        PathBuf::from("deleted.rs"),
         "line 1\nline 2\nline 3\n".to_string(),
     )]
     .into_iter()
     .collect();

@@ -235,12 +236,12 @@
 @@ -1,1 +1,1 @@
 -old line
 +new line
 "#;
-    let new_content = [("file.rs".to_string(), "new line\n".to_string())]
+    let new_content = [(PathBuf::from("file.rs"), "new line\n".to_string())]
         .into_iter()
         .collect();
-    let old_content = [("file.rs".to_string(), "old line\n".to_string())]
+    let old_content = [(PathBuf::from("file.rs"), "old line\n".to_string())]
         .into_iter()
         .collect();
 
     let output = run_pipeline_full(

@@ -296,12 +297,12 @@
 @@ -1,1 +1,1 @@
 -old
 +new
 "#;
-    let new_content = [("lazy.rs".to_string(), "new\n".to_string())]
+    let new_content = [(PathBuf::from("lazy.rs"), "new\n".to_string())]
         .into_iter()
         .collect();
-    let old_content = [("lazy.rs".to_string(), "old\n".to_string())]
+    let old_content = [(PathBuf::from("lazy.rs"), "old\n".to_string())]
         .into_iter()
         .collect();
 
     let output = run_pipeline_full(

@@ -373,10 +374,10 @@
             ));
             old_text.push_str(&format!("old line {r} in {name}\n"));
             new_text.push_str(&format!("new line {r} in {name}\n"));
         }
-        old_map.insert(name.clone(), old_text);
-        new_map.insert(name, new_text);
+        old_map.insert(PathBuf::from(&name), old_text);
+        new_map.insert(PathBuf::from(name), new_text);
     }
 
     let output = run_pipeline_full(
         &diff,

@@ -709,15 +710,15 @@
 +    let x = 2;
  }
 "#;
     let new_content = [(
-        "a_very_long_path_to_some_deeply_nested_file_in_the_repository.rs".to_string(),
+        PathBuf::from("a_very_long_path_to_some_deeply_nested_file_in_the_repository.rs"),
         "fn main() {\n    let x = 2;\n}\n".to_string(),
     )]
     .into_iter()
     .collect();
     let old_content = [(
-        "a_very_long_path_to_some_deeply_nested_file_in_the_repository.rs".to_string(),
+        PathBuf::from("a_very_long_path_to_some_deeply_nested_file_in_the_repository.rs"),
         "fn main() {\n    let x = 1;\n}\n".to_string(),
     )]
     .into_iter()
     .collect();
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/flat/tests.rs</b> <code>(26kB +112B: -12 +19)</code></summary>

```diff
@@ -1,5 +1,9 @@
-use std::{collections::HashMap, fs, path::Path};
+use std::{
+    collections::HashMap,
+    fs,
+    path::{Path, PathBuf},
+};
 
 use crate::{
     app::{AppState, temp_notes_path},
     core::{

@@ -41,12 +45,12 @@
     new_lines.push("    let y = 2;".to_string());
     new_lines.push("    return 2;".to_string());
     new_lines.push("}".to_string());
 
-    let new_content = [("foo.rs".to_string(), new_lines.join("\n") + "\n")]
+    let new_content = [(PathBuf::from("foo.rs"), new_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
-    let old_content = [("foo.rs".to_string(), old_lines.join("\n") + "\n")]
+    let old_content = [(PathBuf::from("foo.rs"), old_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
     run_pipeline_full(
         diff,

@@ -92,13 +96,13 @@
 +fn extra() {}
 "#;
     let new_content = [
         (
-            "tracked.rs".to_string(),
+            PathBuf::from("tracked.rs"),
             "fn main() {}\nfn extra() {}\n".to_string(),
         ),
         (
-            "untracked.rs".to_string(),
+            PathBuf::from("untracked.rs"),
             "fn new_untracked() {}\n".to_string(),
         ),
     ]
     .into_iter()

@@ -106,9 +110,9 @@
 
     let mut out = run_pipeline_full(diff, Some(new_content), None, PipelineOptions::default());
     // Add an untracked file to output
     out.files.push(OutputFile {
-        path: "untracked.rs".to_string(),
+        path: PathBuf::from("untracked.rs"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Untracked,

@@ -211,16 +215,19 @@
 rename to src/new.rs
 "#;
     let mut new_content = HashMap::new();
     new_content.insert(
-        "src/new.rs".to_string(),
+        PathBuf::from("src/new.rs"),
         "fn alpha() {\n    println!(\"hello\");\n}\n".to_string(),
     );
     let out = run_pipeline_full(diff, Some(new_content), None, PipelineOptions::default());
     assert_eq!(out.files.len(), 1);
     assert_eq!(out.files[0].status, "renamed");
-    assert_eq!(out.files[0].old_path.as_deref(), Some("src/old.rs"));
-    assert_eq!(out.files[0].path, "src/new.rs");
+    assert_eq!(
+        out.files[0].old_path.as_deref(),
+        Some(Path::new("src/old.rs"))
+    );
+    assert_eq!(out.files[0].path, Path::new("src/new.rs"));
     assert_eq!(out.files[0].rows.len(), 3);
 
     let mut state = AppState::new(
         out,

@@ -369,12 +376,12 @@
     new_lines.push("    let y = 2;".to_string());
     new_lines.push("    return 2;".to_string());
     new_lines.push("}".to_string());
 
-    let new_content = [("cache.rs".to_string(), new_lines.join("\n") + "\n")]
+    let new_content = [(PathBuf::from("cache.rs"), new_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
-    let old_content = [("cache.rs".to_string(), old_lines.join("\n") + "\n")]
+    let old_content = [(PathBuf::from("cache.rs"), old_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
     let output = run_pipeline_full(
         diff,

@@ -452,9 +459,9 @@
     let fi = state
         .output
         .files
         .iter()
-        .position(|f| f.path.contains("PLAN.md"))
+        .position(|f| f.path.to_string_lossy().contains("PLAN.md"))
         .expect("PLAN.md must exist");
 
     // Jump to PLAN.md
     let plan_file_row = state
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/geometry/tests.rs</b> <code>(48kB +50B: -10 +11)</code></summary>

```diff
@@ -1,5 +1,5 @@
-use std::collections::HashMap;
+use std::{collections::HashMap, path::PathBuf};
 
 use crate::{
     app::{AppState, temp_notes_path},
     core::{

@@ -24,16 +24,16 @@
 +    let y = 2;
  }
 "#;
     let new_content = [(
-        "filesystem.rs".to_string(),
+        PathBuf::from("filesystem.rs"),
         "fn test() {\n    let x = 1;\n    // new comment — em dash updated\n    let y = 2;\n}\n"
             .to_string(),
     )]
     .into_iter()
     .collect();
     let old_content = [(
-        "filesystem.rs".to_string(),
+        PathBuf::from("filesystem.rs"),
         "fn test() {\n    let x = 1;\n    // old comment — em dash\n}\n".to_string(),
     )]
     .into_iter()
     .collect();

@@ -70,12 +70,12 @@
     new_lines.push("fn b() {".to_string());
     new_lines.push("    let y = 2;".to_string());
     new_lines.push("    return 2;".to_string());
     new_lines.push("}".to_string());
-    let new_content = [("foo.rs".to_string(), new_lines.join("\n") + "\n")]
+    let new_content = [(PathBuf::from("foo.rs"), new_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
-    let old_content = [("foo.rs".to_string(), old_lines.join("\n") + "\n")]
+    let old_content = [(PathBuf::from("foo.rs"), old_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
     run_pipeline_full(
         diff,

@@ -142,10 +142,10 @@
 @@ -1,1 +1,1 @@
 -short
 +very long line with extensive description that spans well beyond typical width boundaries and needs multiple visual wraps to fit comfortably
 "#;
-    let new_content: HashMap<String, String> = [(
-            "long.rs".to_string(),
+    let new_content: HashMap<PathBuf, String> = [(
+            PathBuf::from("long.rs"),
             "very long line with extensive description that spans well beyond typical width boundaries and needs multiple visual wraps to fit comfortably\n".to_string(),
         )]
         .into_iter()
         .collect();

@@ -286,9 +286,10 @@
 
 #[test]
 fn test_file_header_wrapping_seg_count() {
     let mut out = sample_output();
-    out.files[0].path = "crates/diffuse-core/src/very/long/nested/path/to/my_file.rs".to_string();
+    out.files[0].path =
+        PathBuf::from("crates/diffuse-core/src/very/long/nested/path/to/my_file.rs");
     let state = AppState::new(
         out,
         "test_repo".into(),
         temp_notes_path(),

@@ -560,12 +561,12 @@
 "#;
     let old_line = "{48;5;22}{38;5;151}4316 {38;5;120}+{39}{23}{48;5;22}\t\t{48;5;22}{48;5;22}{38;5;150}// the tokens stay in one coordinate space. Wholesale mods yield the{39}{48;5;22}{48;5;22}{0}\n";
     let new_line = "{48;5;22}{38;5;151}3320 {38;5;120}+{39}{23}{48;5;22}\t\t{48;5;22}{48;5;22}{38;5;150}// the tokens stay in one coordinate space. Wholesale mods yield the{39}{48;5;22}{48;5;22}{0}\n";
 
-    let old_content = [("render.txt".to_string(), old_line.to_string())]
+    let old_content = [(PathBuf::from("render.txt"), old_line.to_string())]
         .into_iter()
         .collect();
-    let new_content = [("render.txt".to_string(), new_line.to_string())]
+    let new_content = [(PathBuf::from("render.txt"), new_line.to_string())]
         .into_iter()
         .collect();
 
     let output = run_pipeline_full(
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/geometry/vis.rs</b> <code>(37kB +56B: -7 +14)</code></summary>

```diff
@@ -1,8 +1,15 @@
 //! Visual line height caching, geometry projection, and cursor coordinate
 //! calculation.
 
-use std::{collections::HashMap, panic::Location, sync::Arc, time::Instant, vec::Vec};
+use std::{
+    collections::HashMap,
+    panic::Location,
+    path::{Path, PathBuf},
+    sync::Arc,
+    time::Instant,
+    vec::Vec,
+};
 
 use rayon::prelude::*;
 
 use crate::{

@@ -55,9 +62,9 @@
 /// terminal resizes, scrollbar toggles, line-number width changes, and note
 /// mutations. Invalidated only by [`AppState::bump_content`].
 pub(crate) struct IntrinsicWidths {
     key: IntrinsicWidthsKey,
-    common_prefix: Option<String>,
+    common_prefix: Option<PathBuf>,
     total_counts: FileCounts,
     data: IntrinsicWidthsData,
     /// Salient visual width for each `hunk_starts[k]` divider (empty in raw
     /// diff mode).

@@ -84,9 +91,9 @@
     pub(crate) seg_counts: Vec<usize>,
     pub(crate) nav_counts: Vec<usize>,
     pub(crate) total_vis_lines: usize,
     pub(crate) callouts: HashMap<usize, Vec<ratatui::text::Line<'static>>>,
-    pub(crate) common_prefix: Option<String>,
+    pub(crate) common_prefix: Option<PathBuf>,
     pub(crate) total_counts: FileCounts,
 }
 
 /// Visual width of the context expansion arrow gutter column in the TUI.

@@ -350,9 +357,9 @@
     fn non_diff_seg_count(
         &self,
         item: &FlatRow,
         content_width: usize,
-        common_prefix: Option<&str>,
+        common_prefix: Option<&Path>,
     ) -> Option<usize> {
         match item.kind {
             FlatRowKind::FileHeader => {
                 let file_obj = self.output.files.get(item.file_idx)?;

@@ -404,9 +411,9 @@
         &self,
         idx: usize,
         content_width: usize,
         gutter_w: usize,
-        common_prefix: Option<&str>,
+        common_prefix: Option<&Path>,
     ) -> usize {
         let Some(item) = self.flat.get(idx) else {
             return 1;
         };

@@ -433,9 +440,9 @@
         idx: usize,
         content_width: usize,
         left_cols: usize,
         right_cols: usize,
-        common_prefix: Option<&str>,
+        common_prefix: Option<&Path>,
     ) -> usize {
         let Some(item) = self.flat.get(idx) else {
             return 1;
         };

@@ -857,9 +864,9 @@
     fn compute_geometry_with_prefix(
         &self,
         content_width: usize,
         callouts: &HashMap<usize, Vec<ratatui::text::Line<'static>>>,
-        common_prefix: Option<&str>,
+        common_prefix: Option<&Path>,
     ) -> (Vec<usize>, Vec<usize>, Vec<usize>, Vec<usize>, usize) {
         self.assert_content_width_fits_gutter(content_width);
 
         let mut starts = Vec::with_capacity(self.flat.len());
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/navigation/tests.rs</b> <code>(51kB +175B: -32 +43)</code></summary>

```diff
@@ -1,4 +1,6 @@
+use std::path::PathBuf;
+
 use crate::{
     app::{AppState, temp_notes_path},
     core::{
         PipelineOptions,

@@ -21,17 +23,17 @@
  }
 "#;
     let prefix: String = (1..1025).map(|i| format!("line {i}\n")).collect();
     let new_content = [(
-        "filesystem.rs".to_string(),
+        PathBuf::from("filesystem.rs"),
         format!(
             "{prefix}    let x = 1;\n    // new comment — em dash updated\n    let y = 2;\n}}\n"
         ),
     )]
     .into_iter()
     .collect();
     let old_content = [(
-        "filesystem.rs".to_string(),
+        PathBuf::from("filesystem.rs"),
         format!("{prefix}    let x = 1;\n    // old comment — em dash\n}}\n"),
     )]
     .into_iter()
     .collect();

@@ -56,16 +58,16 @@
 +    let y = 2;
  }
 "#;
     let new_content = [(
-        "filesystem.rs".to_string(),
+        PathBuf::from("filesystem.rs"),
         "fn test() {\n    let x = 1;\n    // new comment — em dash updated\n    let y = 2;\n}\n"
             .to_string(),
     )]
     .into_iter()
     .collect();
     let old_content = [(
-        "filesystem.rs".to_string(),
+        PathBuf::from("filesystem.rs"),
         "fn test() {\n    let x = 1;\n    // old comment — em dash\n}\n".to_string(),
     )]
     .into_iter()
     .collect();

@@ -147,9 +149,9 @@
 +line 39
 +line 40
 "#;
     let new_content = [(
-        "many.rs".to_string(),
+        PathBuf::from("many.rs"),
         (1..=40).map(|i| format!("line {i}\n")).collect::<String>(),
     )]
     .into_iter()
     .collect();

@@ -209,9 +211,9 @@
     }
     let diff = format!(
         "diff --git a/a.rs b/a.rs\nindex 000..111 100644\n--- a/a.rs\n+++ b/a.rs\n@@ -0,0 +1,100 @@\n{diff_lines}"
     );
-    let new_content = [("a.rs".to_string(), lines)].into_iter().collect();
+    let new_content = [(PathBuf::from("a.rs"), lines)].into_iter().collect();
     let mut state = AppState::new(
         run_pipeline_full(&diff, Some(new_content), None, PipelineOptions::default()),
         "test_repo".into(),
         temp_notes_path(),

@@ -253,10 +255,10 @@
     let diff = format!(
         "diff --git a/file1.rs b/file1.rs\nindex 000..111 100644\n--- a/file1.rs\n+++ b/file1.rs\n@@ -1,0 +1,0 @@\n{lines1}diff --git a/file2.rs b/file2.rs\nindex 222..333 100644\n--- a/file2.rs\n+++ b/file2.rs\n@@ -1,0 +1,0 @@\n{lines2}"
     );
     let new_content = [
-        ("file1.rs".to_string(), lines1),
-        ("file2.rs".to_string(), lines2),
+        (PathBuf::from("file1.rs"), lines1),
+        (PathBuf::from("file2.rs"), lines2),
     ]
     .into_iter()
     .collect();
 

@@ -300,9 +302,9 @@
     }
     let diff = format!(
         "diff --git a/big.rs b/big.rs\nindex 000..111 100644\n--- a/big.rs\n+++ b/big.rs\n@@ -0,0 +1,50 @@\n{diff_lines}"
     );
-    let new_content = [("big.rs".to_string(), lines)].into_iter().collect();
+    let new_content = [(PathBuf::from("big.rs"), lines)].into_iter().collect();
 
     let mut state = AppState::new(
         run_pipeline_full(&diff, Some(new_content), None, PipelineOptions::default()),
         "test_repo".into(),

@@ -339,9 +341,9 @@
     }
     let diff = format!(
         "diff --git a/big.rs b/big.rs\nindex 000..111 100644\n--- a/big.rs\n+++ b/big.rs\n@@ -0,0 +1,50 @@\n{diff_lines}"
     );
-    let new_content = [("big.rs".to_string(), lines)].into_iter().collect();
+    let new_content = [(PathBuf::from("big.rs"), lines)].into_iter().collect();
 
     let mut state = AppState::new(
         run_pipeline_full(&diff, Some(new_content), None, PipelineOptions::default()),
         "test_repo".into(),

@@ -415,9 +417,9 @@
     }
     let diff = format!(
         "diff --git a/big.rs b/big.rs\nindex 000..111 100644\n--- a/big.rs\n+++ b/big.rs\n@@ -0,0 +1,50 @@\n{diff_lines}"
     );
-    let new_content = [("big.rs".to_string(), lines)].into_iter().collect();
+    let new_content = [(PathBuf::from("big.rs"), lines)].into_iter().collect();
 
     let mut state = AppState::new(
         run_pipeline_full(&diff, Some(new_content), None, PipelineOptions::default()),
         "test_repo".into(),

@@ -459,9 +461,9 @@
     }
     let diff = format!(
         "diff --git a/big.rs b/big.rs\nindex 000..111 100644\n--- a/big.rs\n+++ b/big.rs\n@@ -1,1 +1,1 @@\n{lines}"
     );
-    let new_content = [("big.rs".to_string(), lines)].into_iter().collect();
+    let new_content = [(PathBuf::from("big.rs"), lines)].into_iter().collect();
 
     let mut state = AppState::new(
         run_pipeline_full(&diff, Some(new_content), None, PipelineOptions::default()),
         "test_repo".into(),

@@ -540,11 +542,11 @@
     let diff = format!(
         "diff --git a/a.rs b/a.rs\nindex 000..111 100644\n--- a/a.rs\n+++ b/a.rs\n@@ -0,0 +1,30 @@\n{diff_a}diff --git a/b.rs b/b.rs\nindex 222..333 100644\n--- a/b.rs\n+++ b/b.rs\n@@ -0,0 +1,30 @@\n{diff_b}diff --git a/c.rs b/c.rs\nindex 444..555 100644\n--- a/c.rs\n+++ b/c.rs\n@@ -0,0 +1,30 @@\n{diff_c}"
     );
     let new_content = [
-        ("a.rs".to_string(), lines_a),
-        ("b.rs".to_string(), lines_b),
-        ("c.rs".to_string(), lines_c),
+        (PathBuf::from("a.rs"), lines_a),
+        (PathBuf::from("b.rs"), lines_b),
+        (PathBuf::from("c.rs"), lines_c),
     ]
     .into_iter()
     .collect();
 

@@ -649,11 +651,14 @@
     }
     let diff = format!(
         "diff --git a/a.rs b/a.rs\nindex 000..111 100644\n--- a/a.rs\n+++ b/a.rs\n@@ -0,0 +1,30 @@\n{diff_a}diff --git a/b.rs b/b.rs\nindex 222..333 100644\n--- a/b.rs\n+++ b/b.rs\n@@ -0,0 +1,30 @@\n{diff_b}"
     );
-    let new_content = [("a.rs".to_string(), lines_a), ("b.rs".to_string(), lines_b)]
-        .into_iter()
-        .collect();
+    let new_content = [
+        (PathBuf::from("a.rs"), lines_a),
+        (PathBuf::from("b.rs"), lines_b),
+    ]
+    .into_iter()
+    .collect();
 
     let mut state = AppState::new(
         run_pipeline_full(&diff, Some(new_content), None, PipelineOptions::default()),
         "test_repo".into(),

@@ -715,11 +720,14 @@
     }
     let diff = format!(
         "diff --git a/a.rs b/a.rs\nindex 000..111 100644\n--- a/a.rs\n+++ b/a.rs\n@@ -0,0 +1,30 @@\n{diff_a}diff --git a/b.rs b/b.rs\nindex 222..333 100644\n--- a/b.rs\n+++ b/b.rs\n@@ -0,0 +1,30 @@\n{diff_b}"
     );
-    let new_content = [("a.rs".to_string(), lines_a), ("b.rs".to_string(), lines_b)]
-        .into_iter()
-        .collect();
+    let new_content = [
+        (PathBuf::from("a.rs"), lines_a),
+        (PathBuf::from("b.rs"), lines_b),
+    ]
+    .into_iter()
+    .collect();
 
     let mut state = AppState::new(
         run_pipeline_full(&diff, Some(new_content), None, PipelineOptions::default()),
         "test_repo".into(),

@@ -771,12 +779,12 @@
     new_lines.push("fn b() {".to_string());
     new_lines.push("    let y = 2;".to_string());
     new_lines.push("    return 2;".to_string());
     new_lines.push("}".to_string());
-    let new_content = [("foo.rs".to_string(), new_lines.join("\n") + "\n")]
+    let new_content = [(PathBuf::from("foo.rs"), new_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
-    let old_content = [("foo.rs".to_string(), old_lines.join("\n") + "\n")]
+    let old_content = [(PathBuf::from("foo.rs"), old_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
 
     let mut state = AppState::new(

@@ -835,12 +843,12 @@
     new_lines.push("fn b() {".to_string());
     new_lines.push("    let y = 2;".to_string());
     new_lines.push("    return 2;".to_string());
     new_lines.push("}".to_string());
-    let new_content = [("foo.rs".to_string(), new_lines.join("\n") + "\n")]
+    let new_content = [(PathBuf::from("foo.rs"), new_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
-    let old_content = [("foo.rs".to_string(), old_lines.join("\n") + "\n")]
+    let old_content = [(PathBuf::from("foo.rs"), old_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
 
     let mut state = AppState::new(

@@ -903,15 +911,15 @@
 +    let y = 2;
  }
  "#;
     let new_content = [(
-        "filesystem.rs".to_string(),
+        PathBuf::from("filesystem.rs"),
         "fn test() {\n    let x = 1;\n    // new comment\n    let y = 2;\n}\n".to_string(),
     )]
     .into_iter()
     .collect();
     let old_content = [(
-        "filesystem.rs".to_string(),
+        PathBuf::from("filesystem.rs"),
         "fn test() {\n    let x = 1;\n    // old comment\n}\n".to_string(),
     )]
     .into_iter()
     .collect();

@@ -973,11 +981,14 @@
     }
     let diff = format!(
         "diff --git a/a.rs b/a.rs\nindex 000..111 100644\n--- a/a.rs\n+++ b/a.rs\n@@ -0,0 +1,30 @@\n{diff_a}diff --git a/b.rs b/b.rs\nindex 222..333 100644\n--- a/b.rs\n+++ b/b.rs\n@@ -0,0 +1,30 @@\n{diff_b}"
     );
-    let new_content = [("a.rs".to_string(), lines_a), ("b.rs".to_string(), lines_b)]
-        .into_iter()
-        .collect();
+    let new_content = [
+        (PathBuf::from("a.rs"), lines_a),
+        (PathBuf::from("b.rs"), lines_b),
+    ]
+    .into_iter()
+    .collect();
 
     let mut state = AppState::new(
         run_pipeline_full(&diff, Some(new_content), None, PipelineOptions::default()),
         "test_repo".into(),

@@ -1050,12 +1061,12 @@
     new_lines.push("fn b() {".to_string());
     new_lines.push("    let y = 2;".to_string());
     new_lines.push("    return 2;".to_string());
     new_lines.push("}".to_string());
-    let new_content = [("foo.rs".to_string(), new_lines.join("\n") + "\n")]
+    let new_content = [(PathBuf::from("foo.rs"), new_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
-    let old_content = [("foo.rs".to_string(), old_lines.join("\n") + "\n")]
+    let old_content = [(PathBuf::from("foo.rs"), old_lines.join("\n") + "\n")]
         .into_iter()
         .collect();
 
     let mut state = AppState::new(

@@ -1109,18 +1120,18 @@
  fn main() {}
 +fn extra() {}
 "#;
     let new_content = [(
-        "tracked.rs".to_string(),
+        PathBuf::from("tracked.rs"),
         "fn main() {}\nfn extra() {}\n".to_string(),
     )]
     .into_iter()
     .collect();
     let mut out = run_pipeline_full(diff, Some(new_content), None, PipelineOptions::default());
     out.files.insert(
         0,
         OutputFile {
-            path: "a_untracked.rs".to_string(),
+            path: PathBuf::from("a_untracked.rs"),
             old_path: None,
             old_mode: None,
             new_mode: None,
             status: diffuse_core::FileStatus::Untracked,

@@ -1395,10 +1406,10 @@
         .collect::<String>();
 
     let mut state = AppState::new(
         diffuse_core::pipeline::PipelineInput::new(diff)
-            .with_new_content([("trailing.rs".to_string(), new_content)].into())
-            .with_old_content([("trailing.rs".to_string(), old_content)].into())
+            .with_new_content([(PathBuf::from("trailing.rs"), new_content)].into())
+            .with_old_content([(PathBuf::from("trailing.rs"), old_content)].into())
             .run(),
         "test_repo".into(),
         temp_notes_path(),
         crate::render::DiffuseTheme::dark(),

@@ -1484,10 +1495,10 @@
 "#;
 
     let output = run_pipeline_full(
         diff,
-        Some([("test.rs".to_string(), new)].into_iter().collect()),
-        Some([("test.rs".to_string(), old)].into_iter().collect()),
+        Some([(PathBuf::from("test.rs"), new)].into_iter().collect()),
+        Some([(PathBuf::from("test.rs"), old)].into_iter().collect()),
         PipelineOptions::default(),
     );
 
     let mut state = AppState::new(
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/notes/draft.rs</b> <code>(8kB +2B: -1 +1)</code></summary>

```diff
@@ -85,9 +85,9 @@
         }
         if let Some(id) = editing_id {
             if let Some((rev_k, file_k, note)) = find_note_in_repo(&self.notes, &repo_key, &id) {
                 let loc = note.location;
-                let file = file_k.to_string();
+                let file = file_k.to_path_buf();
                 let rev = rev_k.to_string();
                 let updated = update_note_text(&mut self.notes, &repo_key, &rev, &file, &id, text);
                 if updated {
                     let _ = save_notes(&notes_path, &self.notes);
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/notes/mutations.rs</b> <code>(9kB +4B: -2 +2)</code></summary>

```diff
@@ -70,9 +70,9 @@
                 _ => None,
             };
             if let Some((_, note_id)) = note_info {
                 if let Some((rev_k, f_k, _)) = find_note_in_repo(&self.notes, &repo_key, &note_id) {
-                    let file = f_k.to_string();
+                    let file = f_k.to_path_buf();
                     let rev = rev_k.to_string();
                     let removed =
                         remove_note_by_id(&mut self.notes, &repo_key, &rev, &file, &note_id);
                     if removed {

@@ -178,9 +178,9 @@
             return false;
         };
         let next_status = existing.status.cycle();
         let rev_k = rev_k.to_string();
-        let file_path = f_path.to_string();
+        let file_path = f_path.to_path_buf();
 
         let updated = crate::core::notes::set_note_status_by_id(
             &mut self.notes,
             &repo_key,
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/notes/tests.rs</b> <code>(67kB +176B: -16 +23)</code></summary>

```diff
@@ -1,5 +1,8 @@
-use std::collections::HashMap;
+use std::{
+    collections::HashMap,
+    path::{Path, PathBuf},
+};
 
 use crate::{
     app::{AppState, temp_notes_path},
     core::{

@@ -33,17 +36,17 @@
  }
 "#;
     let prefix: String = (1..1025).map(|i| format!("line {i}\n")).collect();
     let new_content = [(
-        "filesystem.rs".to_string(),
+        PathBuf::from("filesystem.rs"),
         format!(
             "{prefix}    let x = 1;\n    // new comment — em dash updated\n    let y = 2;\n}}\n"
         ),
     )]
     .into_iter()
     .collect();
     let old_content = [(
-        "filesystem.rs".to_string(),
+        PathBuf::from("filesystem.rs"),
         format!("{prefix}    let x = 1;\n    // old comment — em dash\n}}\n"),
     )]
     .into_iter()
     .collect();

@@ -76,25 +79,25 @@
  }
 "#;
     let new_content = [
         (
-            "first.rs".to_string(),
+            PathBuf::from("first.rs"),
             "fn first() {\n    let x = 2;\n}\n".to_string(),
         ),
         (
-            "second.rs".to_string(),
+            PathBuf::from("second.rs"),
             "fn second() {\n    let a = 20;\n}\n".to_string(),
         ),
     ]
     .into_iter()
     .collect();
     let old_content = [
         (
-            "first.rs".to_string(),
+            PathBuf::from("first.rs"),
             "fn first() {\n    let x = 1;\n}\n".to_string(),
         ),
         (
-            "second.rs".to_string(),
+            PathBuf::from("second.rs"),
             "fn second() {\n    let a = 10;\n}\n".to_string(),
         ),
     ]
     .into_iter()

@@ -1670,9 +1673,9 @@
         })
         .collect();
     let content = file_lines.join("\n") + "\n";
     let mut new_map = HashMap::new();
-    new_map.insert("test.rs".to_string(), content.clone());
+    new_map.insert(PathBuf::from("test.rs"), content.clone());
 
     // Without notes, pipeline produces 2 hunks: @@ -10,3 @@ and @@ -30,3 @@
     let base_out = run_pipeline_full(
         diff,

@@ -1748,9 +1751,9 @@
             end: crate::core::notes::DiffCoord::from_row(window.last().unwrap()).unwrap(),
         },
         original_source_rows: window.clone(),
         content_hash: LineHash::of_rows(&window),
-        ..db["test_repo"][""]["test.rs"][0].clone()
+        ..db["test_repo"][""][Path::new("test.rs")][0].clone()
     };
     let mut db = HashMap::new();
     add_note(&mut db, "test_repo", "", relocated);
 

@@ -1769,9 +1772,10 @@
         !callouts.contains_key(&banner_idx),
         "must not be on file banner"
     );
 
-    let target_row = state.note_target_row(0, &state.notes["test_repo"][""]["test.rs"][0]);
+    let target_row =
+        state.note_target_row(0, &state.notes["test_repo"][""][Path::new("test.rs")][0]);
     assert_ne!(
         target_row, banner_idx,
         "target row must be inside the merged hunk"
     );

@@ -1801,9 +1805,9 @@
         .get_mut("repo")
         .unwrap()
         .get_mut("")
         .unwrap()
-        .get_mut("src/lib.rs")
+        .get_mut(Path::new("src/lib.rs"))
         .unwrap()
         .get_mut(0)
         .unwrap();
     n.status = NoteStatus::Resolved;

@@ -1869,9 +1873,9 @@
     db3.get_mut("repo")
         .unwrap()
         .get_mut("")
         .unwrap()
-        .get_mut("src/lib.rs")
+        .get_mut(Path::new("src/lib.rs"))
         .unwrap()
         .get_mut(0)
         .unwrap()
         .text = "Updated text".into();

@@ -1930,9 +1934,9 @@
         .get_mut("test_repo")
         .unwrap()
         .get_mut("")
         .unwrap()
-        .get_mut("filesystem.rs")
+        .get_mut(Path::new("filesystem.rs"))
         .unwrap()
         .get_mut(0)
         .unwrap()
         .status = NoteStatus::Resolved;

@@ -1996,9 +2000,12 @@
     );
     state.notes = db.clone();
     state.sync_all_notes();
 
-    let target_row = state.note_target_row(0, &state.notes["test_repo"][""]["filesystem.rs"][0]);
+    let target_row = state.note_target_row(
+        0,
+        &state.notes["test_repo"][""][Path::new("filesystem.rs")][0],
+    );
     state.row_idx = target_row;
     state.vis_line = 1;
 
     // Resolve note on disk

@@ -2007,9 +2014,9 @@
         .get_mut("test_repo")
         .unwrap()
         .get_mut("")
         .unwrap()
-        .get_mut("filesystem.rs")
+        .get_mut(Path::new("filesystem.rs"))
         .unwrap()
         .get_mut(0)
         .unwrap()
         .status = NoteStatus::Resolved;

@@ -2054,9 +2061,9 @@
     db2.get_mut("repo")
         .unwrap()
         .get_mut("")
         .unwrap()
-        .get_mut("src/lib.rs")
+        .get_mut(Path::new("src/lib.rs"))
         .unwrap()
         .get_mut(0)
         .unwrap()
         .status = NoteStatus::InProgress;
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/render/ratatui.rs</b> <code>(18kB +185B: -6 +8)</code></summary>

```diff
@@ -164,9 +164,10 @@
             // Main area stays blank: the empty-state notice lives in the
             // secondary bar (persistent, no timeout).
             render_lines_to_buffer(&[], diff_area, Style::default().bg(bg), f.buffer_mut());
 
-            let show_status = show_status_base || common_prefix.is_some_and(|p| !p.is_empty());
+            let show_status = show_status_base
+                || common_prefix.is_some_and(|p| !crate::core::parse::path_is_empty(p));
             if show_status {
                 let cur_hunk = self.current_hunk().unwrap_or(0);
                 let none_file = None;
                 let hunk_counts = None;

@@ -377,9 +378,10 @@
         // When the file browser pane is visible, it already displays the
         // shared directory path as its tree root, so omit it from the
         // secondary status bar.
         let status_common_prefix = (!fb_layout.visible).then_some(common_prefix).flatten();
-        let show_status = show_status_base || status_common_prefix.is_some_and(|p| !p.is_empty());
+        let show_status = show_status_base
+            || status_common_prefix.is_some_and(|p| !crate::core::parse::path_is_empty(p));
         if show_status {
             let cur_hunk = self.current_hunk().unwrap_or(0);
             let file_ref = self.output.files.get(cur_fi);
             let hunk_counts = file_ref.and_then(|fl| fl.hunks.get(cur_hunk).map(|h| h.counts()));

@@ -457,21 +459,21 @@
 
         // 8. Note Draft Modal Overlay
         if self.note_draft.is_some() || self.note_editor.is_some() {
             let loc = if let Some(sel) = self.compute_selection() {
-                sel.loc_label(file_path.as_str())
+                sel.loc_label(&file_path)
             } else if let Some(fr) = self.current_flat_row() {
                 if let crate::types::FlatRowKind::FileHeader = fr.kind {
-                    file_path.clone()
+                    crate::core::parse::path_display(&file_path).into_owned()
                 } else {
                     let coord = self
                         .row_of(fr)
                         .and_then(crate::core::notes::DiffCoord::from_row)
                         .map_or_else(String::new, crate::core::notes::DiffCoord::label);
-                    format!("{file_path}:{coord}")
+                    format!("{}:{coord}", crate::core::parse::path_display(&file_path))
                 }
             } else {
-                file_path.clone()
+                crate::core::parse::path_display(&file_path).into_owned()
             };
             let note_area = if !self.raw_diff && has_scrollbar {
                 main_area
             } else {
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/render/viewport.rs</b> <code>(41kB +10B: -1 +1)</code></summary>

```diff
@@ -41,9 +41,9 @@
         };
         let Some(file) = self.output.files.get(item.file_idx) else {
             return format!("flat row {i} (unknown file {})", item.file_idx);
         };
-        format!("{} flat row {i}", file.path)
+        format!("{} flat row {i}", file.path.display())
     }
 
     /// Calculate sticky file and hunk header metadata for the current scroll
     /// position and content width.
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/selection/tests.rs</b> <code>(8kB +127B: -6 +14)</code></summary>

```diff
@@ -1,4 +1,6 @@
+use std::path::{Path, PathBuf};
+
 use crate::{
     app::{AppState, temp_notes_path},
     core::{PipelineOptions, pipeline::run_pipeline_full, wire::PipelineOutput},
 };

@@ -15,16 +17,16 @@
 +    let y = 2;
  }
 "#;
     let new_content = [(
-        "filesystem.rs".to_string(),
+        PathBuf::from("filesystem.rs"),
         "fn test() {\n    let x = 1;\n    // new comment — em dash updated\n    let y = 2;\n}\n"
             .to_string(),
     )]
     .into_iter()
     .collect();
     let old_content = [(
-        "filesystem.rs".to_string(),
+        PathBuf::from("filesystem.rs"),
         "fn test() {\n    let x = 1;\n    // old comment — em dash\n}\n".to_string(),
     )]
     .into_iter()
     .collect();

@@ -191,34 +193,40 @@
         file_idx: 0,
         start: DiffCoord::both(1615, 1617),
         end: DiffCoord::both(1616, 1618),
     };
-    assert_eq!(sel_mod.loc_label("src/wire.rs"), "src/wire.rs:1617-1618");
+    assert_eq!(
+        sel_mod.loc_label(Path::new("src/wire.rs")),
+        "src/wire.rs:1617-1618"
+    );
 
     let sel_mixed = Selection {
         file_idx: 0,
         start: DiffCoord::both(8, 12),
         end: DiffCoord::old_side(10),
     };
     assert_eq!(
-        sel_mixed.loc_label("src/types.rs"),
+        sel_mixed.loc_label(Path::new("src/types.rs")),
         "src/types.rs:12-old 10"
     );
 
     let sel_single = Selection {
         file_idx: 0,
         start: DiffCoord::both(8, 12),
         end: DiffCoord::both(8, 12),
     };
-    assert_eq!(sel_single.loc_label("src/types.rs"), "src/types.rs:12");
+    assert_eq!(
+        sel_single.loc_label(Path::new("src/types.rs")),
+        "src/types.rs:12"
+    );
 
     let sel_old_only = Selection {
         file_idx: 0,
         start: DiffCoord::old_side(5),
         end: DiffCoord::old_side(10),
     };
     assert_eq!(
-        sel_old_only.loc_label("src/lib.rs"),
+        sel_old_only.loc_label(Path::new("src/lib.rs")),
         "src/lib.rs:old 5-old 10"
     );
 }
 
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/sync/reload.rs</b> <code>(11kB +33B: -5 +6)</code></summary>

```diff
@@ -1,5 +1,5 @@
-use std::collections::HashSet;
+use std::{collections::HashSet, path::PathBuf};
 
 use crate::{
     app::AppState,
     core::{

@@ -141,14 +141,15 @@
     }
 
     pub fn reload(&mut self, mut output: PipelineOutput) {
         let snapshot = self.capture_cursor_snapshot();
-        let old_collapsed_paths: HashSet<String> = self
+        let old_collapsed_paths: HashSet<PathBuf> = self
             .collapsed_files
             .iter()
             .filter_map(|&fi| self.output.files.get(fi).map(|f| f.path.clone()))
             .collect();
-        let old_paths: HashSet<String> = self.output.files.iter().map(|f| f.path.clone()).collect();
+        let old_paths: HashSet<PathBuf> =
+            self.output.files.iter().map(|f| f.path.clone()).collect();
 
         output
             .files
             .sort_by(|a, b| crate::file_browser::cmp_tree_path(&a.path, &b.path));

@@ -186,9 +187,9 @@
     }
 
     /// Update or remove specific files in `self.output.files` without reloading
     /// unaffected files across the entire repository.
-    pub fn reload_files(&mut self, mut updated_files: Vec<OutputFile>, checked_paths: &[String]) {
+    pub fn reload_files(&mut self, mut updated_files: Vec<OutputFile>, checked_paths: &[PathBuf]) {
         let snapshot = self.capture_cursor_snapshot();
 
         for path in checked_paths {
             if let Some(pos) = updated_files.iter().position(|f| &f.path == path) {

@@ -258,9 +259,9 @@
     /// Retain only files whose paths are present in `seen`, keeping index-keyed
     /// tracking sets synchronized and restoring the cursor at `snapshot`.
     pub fn retain_files_preserving_snapshot(
         &mut self,
-        seen: &HashSet<String>,
+        seen: &HashSet<PathBuf>,
         snapshot: &CursorSnapshot,
     ) {
         let mut idx = self.output.files.len();
         while idx > 0 {
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/sync/tests.rs</b> <code>(12kB +242B: -24 +32)</code></summary>

```diff
@@ -1,5 +1,8 @@
-use std::{fs, path::Path};
+use std::{
+    fs,
+    path::{Path, PathBuf},
+};
 
 use crate::{
     app::{AppState, temp_notes_path},
     core::{

@@ -11,10 +14,10 @@
 #[test]
 fn test_incremental_file_append_and_streaming_navigation() {
     let diff = "diff --git a/file1.rs b/file1.rs\n--- a/file1.rs\n+++ b/file1.rs\n@@ -1,1 +1,1 @@\n-fn one() {}\n+fn one_mod() {}\ndiff --git a/file2.rs b/file2.rs\n--- a/file2.rs\n+++ b/file2.rs\n@@ -1,1 +1,1 @@\n-fn two() {}\n+fn two_mod() {}\n";
     let new_content = [
-        ("file1.rs".to_string(), "fn one_mod() {}\n".to_string()),
-        ("file2.rs".to_string(), "fn two_mod() {}\n".to_string()),
+        (PathBuf::from("file1.rs"), "fn one_mod() {}\n".to_string()),
+        (PathBuf::from("file2.rs"), "fn two_mod() {}\n".to_string()),
     ]
     .into_iter()
     .collect();
 

@@ -47,24 +50,24 @@
     // Ingest file 0
     state.append_file(files[0].clone());
     assert_eq!(state.output.files.len(), 1);
     assert_eq!(state.current_file_idx(), 0);
-    assert_eq!(state.output.files[0].path, "file1.rs");
+    assert_eq!(state.output.files[0].path, Path::new("file1.rs"));
 
     // Ingest file 1
     state.append_file(files[1].clone());
     assert_eq!(state.output.files.len(), 2);
-    assert_eq!(state.output.files[1].path, "file2.rs");
+    assert_eq!(state.output.files[1].path, Path::new("file2.rs"));
 
     // Navigate to next file
     state.next_file();
     assert_eq!(state.current_file_idx(), 1);
-    assert_eq!(state.current_file().unwrap().path, "file2.rs");
+    assert_eq!(state.current_file().unwrap().path, Path::new("file2.rs"));
 
     // Navigate to prev file
     state.prev_file();
     assert_eq!(state.current_file_idx(), 0);
-    assert_eq!(state.current_file().unwrap().path, "file1.rs");
+    assert_eq!(state.current_file().unwrap().path, Path::new("file1.rs"));
 }
 
 #[test]
 fn test_streaming_append_file_multi_hunk_with_gap() {

@@ -100,9 +103,9 @@
     let fi = state
         .output
         .files
         .iter()
-        .position(|f| f.path.contains("PLAN.md"))
+        .position(|f| f.path.to_string_lossy().contains("PLAN.md"))
         .expect("PLAN.md must exist");
 
     // Jump to PLAN.md
     let plan_file_row = state

@@ -136,9 +139,9 @@
 
 #[test]
 fn test_reset_for_streaming_reload() {
     let diff = "diff --git a/a.rs b/a.rs\n--- a/a.rs\n+++ b/a.rs\n@@ -1,2 +1,2 @@\n-fn one() {}\n+fn one_mod() {}\n";
-    let new_content = [("a.rs".to_string(), "fn one_mod() {}\n".to_string())]
+    let new_content = [(PathBuf::from("a.rs"), "fn one_mod() {}\n".to_string())]
         .into_iter()
         .collect();
     let out = crate::core::pipeline::run_pipeline_full(
         diff,

@@ -174,10 +177,10 @@
 #[test]
 fn test_reload_files_preserves_cursor_and_screen_position() {
     let diff = "diff --git a/file1.rs b/file1.rs\n--- a/file1.rs\n+++ b/file1.rs\n@@ -1,1 +1,1 @@\n-fn one() {}\n+fn one_mod() {}\ndiff --git a/file2.rs b/file2.rs\n--- a/file2.rs\n+++ b/file2.rs\n@@ -1,1 +1,1 @@\n-fn two() {}\n+fn two_mod() {}\n";
     let new_content = [
-        ("file1.rs".to_string(), "fn one_mod() {}\n".to_string()),
-        ("file2.rs".to_string(), "fn two_mod() {}\n".to_string()),
+        (PathBuf::from("file1.rs"), "fn one_mod() {}\n".to_string()),
+        (PathBuf::from("file2.rs"), "fn two_mod() {}\n".to_string()),
     ]
     .into_iter()
     .collect();
 

@@ -198,17 +201,17 @@
     state.last_content_width = 80;
 
     // Navigate to file2.rs and set cursor and scroll
     state.next_file();
-    assert_eq!(state.current_file().unwrap().path, "file2.rs");
+    assert_eq!(state.current_file().unwrap().path, Path::new("file2.rs"));
     state.scroll = 2; // Simulate being scrolled down 2 lines
 
     let snapshot = state.capture_cursor_snapshot();
-    assert_eq!(snapshot.file_path, "file2.rs");
+    assert_eq!(snapshot.file_path, Path::new("file2.rs"));
 
     // Simulate reloading file1.rs only
     let updated_file1_diff = "diff --git a/file1.rs b/file1.rs\n--- a/file1.rs\n+++ b/file1.rs\n@@ -1,1 +1,1 @@\n-fn one() {}\n+fn one_v2() {}\n";
-    let updated_file1_content = [("file1.rs".to_string(), "fn one_v2() {}\n".to_string())]
+    let updated_file1_content = [(PathBuf::from("file1.rs"), "fn one_v2() {}\n".to_string())]
         .into_iter()
         .collect();
     let updated_out = crate::core::pipeline::run_pipeline_full(
         updated_file1_diff,

@@ -216,12 +219,12 @@
         None,
         PipelineOptions::default(),
     );
 
-    state.reload_files(updated_out.files, &["file1.rs".to_string()]);
+    state.reload_files(updated_out.files, &[PathBuf::from("file1.rs")]);
 
     // Cursor must still be on file2.rs at the same screen Y position!
-    assert_eq!(state.current_file().unwrap().path, "file2.rs");
+    assert_eq!(state.current_file().unwrap().path, Path::new("file2.rs"));
     let current_screen_y = state.cursor_visual_line().saturating_sub(state.scroll);
     assert_eq!(
         current_screen_y, snapshot.screen_y,
         "screen Y position must be preserved after reload"

@@ -230,9 +233,9 @@
 
 #[test]
 fn test_replace_or_insert_file_preserves_cursor() {
     let diff = "diff --git a/a.rs b/a.rs\n--- a/a.rs\n+++ b/a.rs\n@@ -1,2 +1,2 @@\n-fn one() {}\n+fn one_mod() {}\n";
-    let new_content = [("a.rs".to_string(), "fn one_mod() {}\n".to_string())]
+    let new_content = [(PathBuf::from("a.rs"), "fn one_mod() {}\n".to_string())]
         .into_iter()
         .collect();
     let out = crate::core::pipeline::run_pipeline_full(
         diff,

@@ -260,9 +263,9 @@
 fn test_reload_insert_remove_retain_and_on_demand_preserve_tree_order_and_indices() {
     use std::collections::HashSet;
 
     let make_file = |path: &str, status: crate::core::parse::FileStatus| OutputFile {
-        path: path.to_string(),
+        path: PathBuf::from(path),
         status,
         ..OutputFile::default()
     };
 

@@ -282,10 +285,15 @@
         temp_notes_path(),
         crate::render::DiffuseTheme::dark(),
     );
     // Initial from_spec sorts files-first: dir/a.rs before dir/sub/z.rs.
-    let paths =
-        |s: &AppState| -> Vec<String> { s.output.files.iter().map(|f| f.path.clone()).collect() };
+    let paths = |s: &AppState| -> Vec<String> {
+        s.output
+            .files
+            .iter()
+            .map(|f| f.path.to_string_lossy().into_owned())
+            .collect()
+    };
     assert_eq!(paths(&state), vec!["dir/a.rs", "dir/sub/z.rs"]);
 
     state.collapsed_files.insert(1); // dir/sub/z.rs
     state.loading_files.insert(1);

@@ -309,9 +317,9 @@
         1,
         make_file("dir/sub/z.rs", crate::core::parse::FileStatus::Modified),
     );
     assert!(!state.loading_files.contains(&2));
-    assert_eq!(state.output.files[2].path, "dir/sub/z.rs");
+    assert_eq!(state.output.files[2].path, Path::new("dir/sub/z.rs"));
 
     // reload_files inserts a root file and removes dir/a.rs, shifting indices.
     state.collapsed_files.insert(2);
     state.file_browser_last_synced_file = Some(2);

@@ -319,9 +327,9 @@
         vec![make_file(
             "AGENTS.md",
             crate::core::parse::FileStatus::Untracked,
         )],
-        &["AGENTS.md".to_string(), "dir/a.rs".to_string()],
+        &[PathBuf::from("AGENTS.md"), PathBuf::from("dir/a.rs")],
     );
     assert_eq!(
         paths(&state),
         vec!["AGENTS.md", "README.md", "dir/sub/z.rs"]

@@ -337,11 +345,11 @@
 
     // retain_files_preserving_snapshot drops AGENTS.md and shifts remaining
     // indices.
     let snap2 = state.capture_cursor_snapshot();
-    let seen: HashSet<String> = ["README.md", "dir/sub/z.rs"]
+    let seen: HashSet<PathBuf> = ["README.md", "dir/sub/z.rs"]
         .into_iter()
-        .map(String::from)
+        .map(PathBuf::from)
         .collect();
     state.retain_files_preserving_snapshot(&seen, &snap2);
     assert_eq!(paths(&state), vec!["README.md", "dir/sub/z.rs"]);
     assert!(state.collapsed_files.contains(&1));
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/diff_grid/file.rs</b> <code>(8kB −39B: -22 +20)</code></summary>

```diff
@@ -1,8 +1,10 @@
+use std::path::{Component, Path, PathBuf};
+
 use ratatui::text::Line;
 
 use crate::{
-    core::wire::OutputFile,
+    core::wire::{OutputFile, format_directory_prefix},
     render::{
         Badge, Cursor, DiffuseTheme, FileHeaderBanner, FileHeaderSpec, FocusCategory, HeaderRole,
         banner_spans, file_header_banner_for_focus, file_header_text as canonical_file_header_text,
         span::{StyledSpan, slice_spans, spans_width},

@@ -14,33 +16,25 @@
 
 fn rename_prefix_visual_span(
     file: &OutputFile,
     banner: &FileHeaderBanner,
-    common_prefix: Option<&str>,
+    common_prefix: Option<&Path>,
 ) -> Option<(usize, usize)> {
     let old_path = file.old_path.as_deref()?;
     if old_path == file.path {
         return None;
     }
 
     let (old, new) = match common_prefix {
-        Some(prefix) => {
-            let stripped_old = old_path
-                .strip_prefix(prefix)
-                .map(|s| s.to_string())
-                .unwrap_or_else(|| old_path.to_string());
-            let stripped_new = file
-                .path
-                .strip_prefix(prefix)
-                .map(|s| s.to_string())
-                .unwrap_or_else(|| file.path.clone());
-            (stripped_old, stripped_new)
-        }
-        None => (old_path.to_string(), file.path.clone()),
+        Some(prefix) => (
+            old_path.strip_prefix(prefix).unwrap_or(old_path),
+            file.path.strip_prefix(prefix).unwrap_or(&file.path),
+        ),
+        None => (old_path, file.path.as_path()),
     };
 
-    let old_parts: Vec<&str> = old.split('/').collect();
-    let new_parts: Vec<&str> = new.split('/').collect();
+    let old_parts: Vec<Component<'_>> = old.components().collect();
+    let new_parts: Vec<Component<'_>> = new.components().collect();
 
     let mut common_len = 0;
     while common_len + 1 < old_parts.len()
         && common_len + 1 < new_parts.len()

@@ -49,9 +43,13 @@
         common_len += 1;
     }
 
     if common_len > 0 {
-        let prefix = old_parts[..common_len].join("/");
+        let mut prefix_path = PathBuf::new();
+        for comp in &old_parts[..common_len] {
+            prefix_path.push(comp.as_os_str());
+        }
+        let prefix = format_directory_prefix(&prefix_path);
         // Prefix starts at the `HeaderRole::Path` span (after the leading
         // ruler, optional collapse caret, and position badge) and includes the
         // trailing '/'.
         let p_start: usize = banner

@@ -59,9 +57,9 @@
             .iter()
             .take_while(|s| s.role != HeaderRole::Path)
             .map(|s| display_width(&s.text))
             .sum();
-        let p_len = display_width(prefix) + 1;
+        let p_len = display_width(&prefix);
         Some((p_start, p_start + p_len))
     } else {
         None
     }

@@ -75,9 +73,9 @@
 pub fn file_header_text_with_prefix(
     file: &OutputFile,
     badge: Badge,
     is_collapsed: bool,
-    common_prefix: Option<&str>,
+    common_prefix: Option<&Path>,
 ) -> String {
     canonical_file_header_text(
         file,
         &FileHeaderSpec {

@@ -107,9 +105,9 @@
     in_band: bool,
     seg_start: usize,
     content_width: usize,
     theme: &DiffuseTheme,
-    common_prefix: Option<&str>,
+    common_prefix: Option<&Path>,
 ) -> Line<'static> {
     let tier = Cursor::from_banner_state(is_selected, is_current || in_band);
     file_header_segment_line_for_focus(
         file,

@@ -140,9 +138,9 @@
     seg_start: usize,
     content_width: usize,
     side_by_side: bool,
     theme: &DiffuseTheme,
-    common_prefix: Option<&str>,
+    common_prefix: Option<&Path>,
 ) -> Line<'static> {
     let banner = file_header_banner_for_focus(
         file,
         &FileHeaderSpec {
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/diff_grid/tests.rs</b> <code>(35kB +74B: -11 +13)</code></summary>

```diff
@@ -1,4 +1,6 @@
+use std::path::{Path, PathBuf};
+
 use super::*;
 use crate::{
     core::{
         counts::FileCounts,

@@ -8,9 +10,9 @@
 };
 
 fn dummy_file() -> OutputFile {
     OutputFile {
-        path: "src/main.rs".to_string(),
+        path: PathBuf::from("src/main.rs"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Modified,

@@ -103,9 +105,9 @@
 #[test]
 fn test_binary_file_header_has_no_expand_caret() {
     let mut f = dummy_file();
     f.is_binary = true;
-    f.path = "test.png".to_string();
+    f.path = PathBuf::from("test.png");
     let rendered = file_header_line(
         &f,
         Badge {
             idx: 0,

@@ -613,9 +615,9 @@
 
 #[test]
 fn test_ratatui_diff_grid_lines() {
     let file = OutputFile {
-        path: "src/main.rs".to_string(),
+        path: PathBuf::from("src/main.rs"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Modified,

@@ -679,10 +681,10 @@
 
 #[test]
 fn test_render_file_header_segment_narrow_width() {
     let file = OutputFile {
-        path: "crates/diffuse-tui/src/view/modals/mod.rs".to_string(),
-        old_path: Some("crates/diffuse-tui/src/view/modals.rs".to_string()),
+        path: PathBuf::from("crates/diffuse-tui/src/view/modals/mod.rs"),
+        old_path: Some(PathBuf::from("crates/diffuse-tui/src/view/modals.rs")),
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Renamed,
         new_line_count: 10,

@@ -760,10 +762,10 @@
 fn test_file_header_wrapping_preserves_common_prefix_and_underline() {
     use crate::render::DiffuseTheme;
 
     let file = OutputFile {
-        path: "crates/diffuse-core/src/algo.rs".to_string(),
-        old_path: Some("crates/diffuse-core/src/algo/mod.rs".to_string()),
+        path: PathBuf::from("crates/diffuse-core/src/algo.rs"),
+        old_path: Some(PathBuf::from("crates/diffuse-core/src/algo/mod.rs")),
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Renamed,
         counts: FileCounts::default(),

@@ -783,9 +785,9 @@
         raw_source: None,
     };
 
     let theme = DiffuseTheme::dark();
-    let common_prefix = Some("crates/");
+    let common_prefix = Some(Path::new("crates/"));
 
     // Total plain text:
     // "──── ▶ diffuse-core/src/algo/mod.rs -> algo.rs (100B) -0 +0 ~0
     // [collapsed] "

@@ -1118,10 +1120,10 @@
 fn test_file_header_rename_prefix_underline_offsets_past_badge() {
     use ratatui::style::Modifier;
 
     let mut f = dummy_file();
-    f.old_path = Some("crates/core/old.rs".to_string());
-    f.path = "crates/core/new.rs".to_string();
+    f.old_path = Some(PathBuf::from("crates/core/old.rs"));
+    f.path = PathBuf::from("crates/core/new.rs");
     let line = file_header_line(
         &f,
         Badge {
             idx: 11,

@@ -1198,9 +1200,9 @@
 
     // Renamed file uses old_path on minus side
     let mut f_renamed = dummy_file();
     f_renamed.status = diffuse_core::FileStatus::Renamed;
-    f_renamed.old_path = Some("src/old.rs".to_string());
+    f_renamed.old_path = Some(PathBuf::from("src/old.rs"));
     let seg_ren0 = raw_file_header_segment_line(&f_renamed, 0, 80, &theme, false, false, false);
     assert_eq!(seg_ren0.to_string().trim_end(), "--- a/src/old.rs");
 }
 
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/header/status.rs</b> <code>(2.4kB +23B: -1 +3)</code></summary>

```diff
@@ -1,4 +1,6 @@
+use std::path::Path;
+
 use crate::{
     core::{counts::FileCounts, wire::OutputFile},
     render::width::display_width,
 };

@@ -19,9 +21,9 @@
     pub side_by_side: bool,
     pub expanded_diff: bool,
     pub col_offset: usize,
     pub num_buffer: &'a str,
-    pub common_prefix: Option<&'a str>,
+    pub common_prefix: Option<&'a Path>,
     pub width: usize,
     pub is_streaming: bool,
     pub streaming_dot: &'a str,
     /// Ephemeral action feedback shown first when present.
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/header/tests.rs</b> <code>(42kB +133B: -20 +22)</code></summary>

```diff
@@ -1,4 +1,6 @@
+use std::path::{Path, PathBuf};
+
 use super::*;
 use crate::{
     core::{
         counts::FileCounts,

@@ -24,9 +26,9 @@
         side_by_side: false,
         expanded_diff: false,
         col_offset: 0,
         num_buffer: "",
-        common_prefix: Some("crates/diffuse-core/src/"),
+        common_prefix: Some(Path::new("crates/diffuse-core/src/")),
         width: 100,
         is_streaming: false,
         streaming_dot: "●",
         status_message: None,

@@ -88,9 +90,9 @@
 
 #[test]
 fn test_ratatui_header_and_status_lines() {
     let file = OutputFile {
-        path: "src/main.rs".to_string(),
+        path: PathBuf::from("src/main.rs"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Modified,

@@ -139,10 +141,10 @@
     );
 
     // Rename file test
     let rename_file = OutputFile {
-        path: "crates/diffuse-core/src/algo.rs".to_string(),
-        old_path: Some("crates/diffuse-core/src/algo/mod.rs".to_string()),
+        path: PathBuf::from("crates/diffuse-core/src/algo.rs"),
+        old_path: Some(PathBuf::from("crates/diffuse-core/src/algo/mod.rs")),
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Renamed,
         new_line_count: 10,

@@ -192,9 +194,9 @@
         side_by_side: false,
         expanded_diff: false,
         col_offset: 4,
         num_buffer: "12",
-        common_prefix: Some("src/"),
+        common_prefix: Some(Path::new("src/")),
         width: 80,
         is_streaming: true,
         streaming_dot: "●",
         status_message: None,

@@ -235,9 +237,9 @@
         "status line must omit hunk data: {text}"
     );
     // Renamed files do not show path in the secondary status bar.
     let rename_ctx = StatusBarContext {
-        common_prefix: Some("crates/"),
+        common_prefix: Some(Path::new("crates/")),
         file: Some(&rename_file),
         ..ctx
     };
     let rename_text = status_bar_line(rename_ctx).to_string();

@@ -267,9 +269,9 @@
 
 #[test]
 fn test_header_bar_zero_notes_suppressed() {
     let file = OutputFile {
-        path: "src/main.rs".to_string(),
+        path: PathBuf::from("src/main.rs"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Modified,

@@ -333,9 +335,9 @@
 
 #[test]
 fn test_header_bar_nonzero_notes_shown() {
     let file = OutputFile {
-        path: "src/main.rs".to_string(),
+        path: PathBuf::from("src/main.rs"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Modified,

@@ -356,9 +358,9 @@
         fences: vec![],
         notes: vec![
             OutputNote {
                 id: "n1".to_string(),
-                file: "src/main.rs".to_string(),
+                file: PathBuf::from("src/main.rs"),
                 location: crate::core::notes::NoteLocation::line(
                     crate::core::notes::DiffCoord::new_side(1),
                 ),
                 text: "note one".to_string(),

@@ -369,9 +371,9 @@
                 original_source_rows: Vec::new(),
             },
             OutputNote {
                 id: "n2".to_string(),
-                file: "src/main.rs".to_string(),
+                file: PathBuf::from("src/main.rs"),
                 location: crate::core::notes::NoteLocation::line(
                     crate::core::notes::DiffCoord::new_side(2),
                 ),
                 text: "note two".to_string(),

@@ -558,9 +560,9 @@
 
 #[test]
 fn test_status_bar_omits_modified_status_and_shows_others() {
     let mut file = OutputFile {
-        path: "src/main.rs".to_string(),
+        path: PathBuf::from("src/main.rs"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Modified,

@@ -690,9 +692,9 @@
 
 #[test]
 fn test_header_bar_global_mod_counts_ratatui() {
     let file = OutputFile {
-        path: "AGENTS.md".to_string(),
+        path: PathBuf::from("AGENTS.md"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Modified,

@@ -859,9 +861,9 @@
     assert_eq!(none_line.to_string(), " diffuse −5 +20 ~3");
 
     // Common prefix + file
     let file = OutputFile {
-        path: "crates/diffuse-tui/src/main.rs".to_string(),
+        path: PathBuf::from("crates/diffuse-tui/src/main.rs"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Modified,

@@ -916,9 +918,9 @@
         side_by_side: false,
         expanded_diff: false,
         col_offset: 0,
         num_buffer: "",
-        common_prefix: Some("crates/diffuse-tui/src/"),
+        common_prefix: Some(Path::new("crates/diffuse-tui/src/")),
         width: 120,
         is_streaming: false,
         streaming_dot: "●",
         status_message: None,

@@ -1149,9 +1151,9 @@
         group: None,
     };
     let _ = MovSide::Tgt;
     let file = OutputFile {
-        path: "AGENTS.md".to_string(),
+        path: PathBuf::from("AGENTS.md"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Modified,

@@ -1177,9 +1179,9 @@
         },
         fences: vec![],
         notes: vec![OutputNote {
             id: "n1".to_string(),
-            file: "AGENTS.md".to_string(),
+            file: PathBuf::from("AGENTS.md"),
             location: crate::core::notes::NoteLocation::line(
                 crate::core::notes::DiffCoord::new_side(1),
             ),
             text: "hunk note".to_string(),

@@ -1228,9 +1230,9 @@
 }
 
 fn status_test_file(path: &str) -> OutputFile {
     OutputFile {
-        path: path.to_string(),
+        path: PathBuf::from(path),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Modified,

@@ -1343,14 +1345,14 @@
 
 #[test]
 fn test_stripped_file_path_rename_and_prefix() {
     let file = OutputFile {
-        path: "crates/diffuse-core/src/algo.rs".to_string(),
-        old_path: Some("crates/diffuse-core/src/algo/mod.rs".to_string()),
+        path: PathBuf::from("crates/diffuse-core/src/algo.rs"),
+        old_path: Some(PathBuf::from("crates/diffuse-core/src/algo/mod.rs")),
         ..Default::default()
     };
     assert_eq!(
-        stripped_file_path(&file, Some("crates/")),
+        stripped_file_path(&file, Some(Path::new("crates/"))),
         "diffuse-core/src/algo/mod.rs -> diffuse-core/src/algo.rs"
     );
     assert_eq!(
         stripped_file_path(&file, None),
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/header/text.rs</b> <code>(4.2kB +85B: -9 +9)</code></summary>

```diff
@@ -1,6 +1,9 @@
 #[cfg(test)]
-use crate::core::wire::OutputFile;
+use std::path::Path;
+
+#[cfg(test)]
+use crate::core::{parse::path_display, wire::OutputFile};
 use crate::render::{
     slice_by_visual_width,
     width::{display_width, grapheme_width},
 };

@@ -96,23 +99,20 @@
 
 /// Current file path stripped of the shared directory prefix, rendering
 /// renames as `old -> new`.
 #[cfg(test)]
-pub(crate) fn stripped_file_path(file: &OutputFile, common_prefix: Option<&str>) -> String {
+pub(crate) fn stripped_file_path(file: &OutputFile, common_prefix: Option<&Path>) -> String {
     let stripped_old = file.old_path.as_deref().map(|old| {
         if let Some(pfx) = common_prefix {
-            old.strip_prefix(pfx).unwrap_or(old).to_string()
+            path_display(old.strip_prefix(pfx).unwrap_or(old)).into_owned()
         } else {
-            old.to_string()
+            path_display(old).into_owned()
         }
     });
     let stripped_path = if let Some(pfx) = common_prefix {
-        file.path
-            .strip_prefix(pfx)
-            .unwrap_or(&file.path)
-            .to_string()
+        path_display(file.path.strip_prefix(pfx).unwrap_or(&file.path)).into_owned()
     } else {
-        file.path.clone()
+        path_display(&file.path).into_owned()
     };
     if let Some(old) = stripped_old
         && old != stripped_path
     {
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/modals/path.rs</b> <code>(7kB +3.4kB: -13 +97)</code></summary>

```diff
@@ -1,33 +1,51 @@
 //! Fuzzy path matching, truncation, and highlighted span formatting.
 
-use std::{borrow::Cow, mem};
+use std::{borrow::Cow, mem, path::Path};
 
 use ratatui::{
     style::{Modifier, Style},
     text::Span,
 };
 
-use crate::render::UiPalette;
+use crate::{core::parse::path_display, render::UiPalette};
 
 pub(crate) fn format_path_matches_spans(
-    path: &str,
+    path: &Path,
     indices: &[usize],
     max_w: usize,
     selected: bool,
     palette: &UiPalette,
 ) -> Vec<Span<'static>> {
-    let clean = if path.contains('\t') {
-        Cow::Owned(path.replace('\t', "⇥"))
+    let display = path_display(path);
+    let (clean, adjusted_indices): (Cow<'_, str>, Cow<'_, [usize]>) = if display.contains('\t') {
+        let mut out = String::with_capacity(display.len());
+        let mut byte_map = Vec::with_capacity(display.len() + 1);
+        for ch in display.chars() {
+            let mapped = out.len();
+            let src_len = ch.len_utf8();
+            byte_map.resize(byte_map.len() + src_len, mapped);
+            if ch == '\t' {
+                out.push('⇥');
+            } else {
+                out.push(ch);
+            }
+        }
+        byte_map.push(out.len());
+        let mapped_indices: Vec<usize> = indices
+            .iter()
+            .filter_map(|&idx| byte_map.get(idx).copied())
+            .collect();
+        (Cow::Owned(out), Cow::Owned(mapped_indices))
     } else {
-        Cow::Borrowed(path)
+        (display, Cow::Borrowed(indices))
     };
     let char_count = clean.chars().count();
     if char_count <= max_w {
-        highlight_path_matches_spans(&clean, indices, selected, palette)
+        highlight_path_matches_spans(&clean, &adjusted_indices, selected, palette)
     } else if max_w <= 2 {
         let truncated: String = clean.chars().take(max_w).collect();
-        highlight_path_matches_spans(&truncated, indices, selected, palette)
+        highlight_path_matches_spans(&truncated, &adjusted_indices, selected, palette)
     } else {
         let keep_chars = max_w - 1;
         let skip_chars = char_count - keep_chars;
         let mut actual_skip = skip_chars;

@@ -42,14 +60,18 @@
                 actual_skip = candidate_skip;
             }
         }
 
-        let tail: String = clean.chars().skip(actual_skip).collect();
-        let shifted_indices: Vec<usize> = indices
+        let skip_byte_offset = clean
+            .char_indices()
+            .nth(actual_skip)
+            .map_or(clean.len(), |(b, _)| b);
+        let tail = &clean[skip_byte_offset..];
+        let shifted_indices: Vec<usize> = adjusted_indices
             .iter()
             .copied()
-            .filter(|&idx| idx >= actual_skip)
-            .map(|idx| idx - actual_skip)
+            .filter(|&idx| idx >= skip_byte_offset)
+            .map(|idx| idx - skip_byte_offset)
             .collect();
         let default_style = if selected {
             Style::default()
                 .fg(crate::view::to_color(palette.modal_title))

@@ -58,9 +80,9 @@
             Style::default().fg(crate::view::to_color(palette.modal_text))
         };
         let mut spans = vec![Span::styled("…", default_style)];
         spans.extend(highlight_path_matches_spans(
-            &tail,
+            tail,
             &shifted_indices,
             selected,
             palette,
         ));

@@ -111,4 +133,66 @@
         spans.push(Span::styled(cur_text, style));
     }
     spans
 }
+
+#[cfg(test)]
+mod tests {
+    use ratatui::style::Style;
+
+    use super::*;
+    use crate::{finder::score_match, render::DiffuseTheme};
+
+    fn highlighted_text(spans: &[Span<'_>], accent: Style) -> String {
+        spans
+            .iter()
+            .filter(|s| s.style.fg == accent.fg)
+            .map(|s| s.content.as_ref())
+            .collect()
+    }
+
+    #[test]
+    fn test_format_path_matches_spans_truncation_with_nfd_unicode_and_tabs() {
+        let palette = DiffuseTheme::dark().palette.ui;
+        let accent_style = Style::default().fg(crate::view::to_color(palette.accent));
+
+        // macOS APFS NFD decomposed directory name (`e` + U+0301 = 3 bytes,
+        // 2 chars) followed by a target basename; when truncated with `…`,
+        // byte-offset match indices must shift by the skipped *byte* offset,
+        // not the skipped *char* count.
+        let nfd_path = Path::new("very/long/caf\u{0065}\u{0301}/sub/target.rs");
+        let (_, indices) = score_match(nfd_path, "target").expect("match target");
+        let spans = format_path_matches_spans(nfd_path, &indices, 16, false, &palette);
+        let rendered: String = spans.iter().map(|s| s.content.as_ref()).collect();
+        assert!(
+            rendered.starts_with('…'),
+            "expected truncation: {rendered:?}"
+        );
+        assert!(
+            rendered.ends_with("target.rs"),
+            "expected basename preserved: {rendered:?}"
+        );
+        assert_eq!(
+            highlighted_text(&spans, accent_style),
+            "target",
+            "NFD multi-byte prefix must not misalign match highlighting: {spans:?}"
+        );
+
+        // Literal tab in a path expands from 1 byte (`\t`) to 3 bytes (`⇥`),
+        // so match indices after the tab must remain aligned both untruncated
+        // and truncated.
+        let tab_path = Path::new("dir\tname/sub/target.rs");
+        let (_, tab_indices) = score_match(tab_path, "target").expect("match target");
+        let spans_full = format_path_matches_spans(tab_path, &tab_indices, 40, false, &palette);
+        assert_eq!(
+            highlighted_text(&spans_full, accent_style),
+            "target",
+            "tab replacement must not shift match highlight bytes: {spans_full:?}"
+        );
+        let spans_trunc = format_path_matches_spans(tab_path, &tab_indices, 14, false, &palette);
+        assert_eq!(
+            highlighted_text(&spans_trunc, accent_style),
+            "target",
+            "truncated tab path must keep match highlight aligned: {spans_trunc:?}"
+        );
+    }
+}
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/modals/tests.rs</b> <code>(37kB +58B: -7 +9)</code></summary>

```diff
@@ -1,4 +1,6 @@
+use std::path::PathBuf;
+
 use super::*;
 use crate::{
     core::{
         counts::FileCounts,

@@ -191,9 +193,9 @@
 
 fn sample_finder_output() -> PipelineOutput {
     use crate::core::{counts::FileCounts, wire::OutputFile};
     let file1 = OutputFile {
-        path: "TODO.md".to_string(),
+        path: PathBuf::from("TODO.md"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Modified,

@@ -223,9 +225,9 @@
         new_bytes: None,
         raw_source: None,
     };
     let file2 = OutputFile {
-        path: "crates/diffuse-tui/src/app/render.rs".to_string(),
+        path: PathBuf::from("crates/diffuse-tui/src/app/render.rs"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Modified,

@@ -452,9 +454,9 @@
 
 #[test]
 fn test_finder_modal_preview_renders_standard_hunk_dividers() {
     let file = OutputFile {
-        path: "src/main.rs".to_string(),
+        path: PathBuf::from("src/main.rs"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Modified,

@@ -602,9 +604,9 @@
 fn test_finder_modal_narrow_screen_no_wrapping() {
     use crate::core::{counts::FileCounts, wire::OutputFile};
 
     let file = OutputFile {
-        path: "crates/diffuse-tui/src/view/diff_grid.rs".to_string(),
+        path: PathBuf::from("crates/diffuse-tui/src/view/diff_grid.rs"),
         old_path: None,
         old_mode: None,
         new_mode: None,
         status: diffuse_core::FileStatus::Modified,

@@ -686,9 +688,9 @@
 
     let files: Vec<OutputFile> = file_specs
         .iter()
         .map(|(path, adds, dels, mods)| OutputFile {
-            path: path.to_string(),
+            path: PathBuf::from(path),
             old_path: None,
             old_mode: None,
             new_mode: None,
             status: diffuse_core::FileStatus::Modified,

@@ -785,9 +787,9 @@
 fn test_finder_modal_proportional_height_scaling() {
     let output = PipelineOutput {
         files: (0..30)
             .map(|i| crate::core::wire::OutputFile {
-                path: format!("file_{i}.rs"),
+                path: PathBuf::from(format!("file_{i}.rs")),
                 old_path: None,
                 old_mode: None,
                 new_mode: None,
                 status: diffuse_core::FileStatus::Modified,

@@ -1045,9 +1047,9 @@
     use ratatui::{Terminal, backend::TestBackend};
 
     fn make_test_file(path: &str, counts: FileCounts) -> OutputFile {
         OutputFile {
-            path: path.to_string(),
+            path: PathBuf::from(path),
             old_path: None,
             old_mode: None,
             new_mode: None,
             status: diffuse_core::FileStatus::Modified,
```

</details>

<details open>
<summary><b>crates/diffuse/src/bin/harvest/args.rs</b> <code>(3.8kB +110B: -4 +8)</code></summary>

```diff
@@ -1,7 +1,7 @@
 //! Command-line argument parsing and exclusion pathspec mapping for harvest.
 
-use std::path::PathBuf;
+use std::{ffi::OsString, path::PathBuf};
 
 use clap::Parser;
 
 #[derive(Parser, Debug)]

@@ -83,9 +83,9 @@
         value_name = "PATTERN",
         help_heading = "Diff Options",
         help = "Pathspec patterns to exclude from harvested diff"
     )]
-    pub exclude: Vec<String>,
+    pub exclude: Vec<OsString>,
 
     /// Path to review-notes database (defaults to
     /// ~/.local/state/diffuse/notes.json)
     #[arg(

@@ -98,10 +98,14 @@
     pub notes_file: Option<PathBuf>,
 }
 
 /// Maps exclusion patterns to git exclude-pathspecs.
-pub fn exclude_pathspecs(patterns: &[String]) -> Vec<String> {
+pub fn exclude_pathspecs(patterns: &[OsString]) -> Vec<OsString> {
     patterns
         .iter()
-        .map(|pattern| format!(":(exclude){pattern}"))
+        .map(|pattern| {
+            let mut spec = OsString::from(":(exclude)");
+            spec.push(pattern);
+            spec
+        })
         .collect()
 }
```

</details>

<details open>
<summary><b>crates/diffuse/src/bin/harvest/fixture.rs</b> <code>(3.2kB +32B: -3 +8)</code></summary>

```diff
@@ -1,7 +1,12 @@
 //! Fixture serialization, repository detection, and golden tagging.
 
-use std::{collections::HashMap, fs, path::Path, process};
+use std::{
+    collections::HashMap,
+    fs,
+    path::{Path, PathBuf},
+    process,
+};
 
 use serde::Serialize;
 
 use diffuse::core::notes::NotesDB;

@@ -11,11 +16,11 @@
 pub struct FixtureOutput {
     #[serde(skip_serializing)]
     pub diff: String,
     #[serde(skip_serializing)]
-    pub new_content: HashMap<String, String>,
+    pub new_content: HashMap<PathBuf, String>,
     #[serde(skip_serializing)]
-    pub old_content: HashMap<String, String>,
+    pub old_content: HashMap<PathBuf, String>,
     /// The revision (range) this fixture was harvested from, pinned to
     /// absolute short commit ids (`WORKTREE` records the working tree's
     /// `HEAD`). The diff and the old/new side contents travel as separate
     /// corpus files (`fixture/diff.patch`, `fixture/old/<path>`,
```

</details>

<details open>
<summary><b>crates/diffuse/src/bin/harvest/main.rs</b> <code>(12kB −31B: -4 +5)</code></summary>

```diff
@@ -16,10 +16,12 @@
 
 use std::{
     collections::HashMap,
     env,
+    ffi::OsString,
     fs::{self, File},
     io::Write,
+    path::{Path, PathBuf},
     process,
 };
 
 use clap::Parser;

@@ -59,9 +61,9 @@
         && !exclude
             .iter()
             .any(|p| p == "tests/golden" || p == "tests/golden/")
     {
-        exclude.push("tests/golden".to_string());
+        exclude.push(OsString::from("tests/golden"));
     }
 
     // `WORKTREE` diffs the (uncommitted) working tree against HEAD; any
     // other revision expression is pinned to absolute commit ids up front so

@@ -205,9 +207,9 @@
             // Write diff.patch
             fs::write(fixture_dir.join("diff.patch"), &fixture.diff)
                 .expect("write fixture/diff.patch");
 
-            let mut all_paths: Vec<String> = fixture
+            let mut all_paths: Vec<PathBuf> = fixture
                 .new_content
                 .keys()
                 .chain(fixture.old_content.keys())
                 .cloned()

@@ -252,10 +254,9 @@
             let meta_json = serde_json::to_string_pretty(&meta).expect("serialize meta.json");
             fs::write(corpus_dir.join("meta.json"), meta_json).expect("write meta.json");
 
             if let Some(ref notes) = harvested_notes {
-                let notes_json = serde_json::to_string_pretty(notes).expect("serialize notes.json");
-                fs::write(fixture_dir.join("notes.json"), notes_json)
+                diffuse::core::notes::save_notes(&fixture_dir.join("notes.json"), notes)
                     .expect("write fixture/notes.json");
                 let note_count: usize = notes
                     .values()
                     .flat_map(|revs| revs.values())
```

</details>

<details open>
<summary><b>crates/diffuse/src/bin/harvest/tests.rs</b> <code>(6kB +91B: -3 +6)</code></summary>

```diff
@@ -1,7 +1,7 @@
 //! Acceptance and regression unit tests for the golden harvest tool.
 
-use std::path::Path;
+use std::{ffi::OsString, path::Path};
 
 use clap::CommandFactory;
 use diffuse_git::testing::{commit_files, init_repo};
 

@@ -98,10 +98,13 @@
 #[test]
 fn exclude_patterns_map_to_git_exclude_pathspecs() {
     assert!(exclude_pathspecs(&[]).is_empty(), "no patterns, no specs");
     assert_eq!(
-        exclude_pathspecs(&["tests/golden".to_string(), "dist".to_string()]),
-        vec![":(exclude)tests/golden", ":(exclude)dist"],
+        exclude_pathspecs(&[OsString::from("tests/golden"), OsString::from("dist")]),
+        vec![
+            OsString::from(":(exclude)tests/golden"),
+            OsString::from(":(exclude)dist")
+        ],
         "each pattern becomes a git exclude pathspec"
     );
 }
 
```

</details>

<details open>
<summary><b>crates/diffuse-parse/src/path.rs</b> <code>(added, +9kB: -0 +280)</code></summary>

```diff
@@ -1,0 +1,280 @@
+//! Lossless filesystem path helpers and JSON-compatible serde adapters.
+//!
+//! Internally, all diff, git, core, render, TUI, and CLI models carry OS-native
+//! [`PathBuf`]/[`OsString`] values so non-UTF-8 paths survive end-to-end
+//! without corruption. At human-display and JSON wire boundaries, paths are
+//! projected through [`path_display`] so valid UTF-8 paths serialize
+//! byte-for-byte identically to plain strings and non-UTF-8 paths degrade
+//! cleanly with U+FFFD replacement rather than failing serialization.
+
+use std::{
+    borrow::Cow,
+    ffi::OsStr,
+    path::{Path, PathBuf},
+};
+
+/// Convert raw OS path bytes into a [`PathBuf`].
+///
+/// On Unix this is completely lossless via `OsStringExt::from_vec`. On
+/// non-Unix targets invalid UTF-8 sequences fall back to U+FFFD replacement.
+#[must_use]
+pub fn path_from_bytes(bytes: Vec<u8>) -> PathBuf {
+    #[cfg(unix)]
+    {
+        use std::os::unix::ffi::OsStringExt;
+        PathBuf::from(std::ffi::OsString::from_vec(bytes))
+    }
+    #[cfg(not(unix))]
+    {
+        PathBuf::from(String::from_utf8_lossy(&bytes).into_owned())
+    }
+}
+
+/// Format a [`Path`] as a forward-slash display/wire string.
+///
+/// Returns `Cow::Borrowed` with zero allocation for valid UTF-8 paths that do
+/// not require separator normalization. On non-Unix targets containing `\`
+/// separators, components are joined with `/`.
+#[must_use]
+pub fn path_display(path: &Path) -> Cow<'_, str> {
+    #[cfg(unix)]
+    {
+        path.to_string_lossy()
+    }
+    #[cfg(not(unix))]
+    {
+        use std::path::Component;
+        if let Some(s) = path.to_str()
+            && !s.contains('\\')
+        {
+            return Cow::Borrowed(s);
+        }
+        let mut out = String::new();
+        let mut prev_was_prefix = false;
+        for comp in path.components() {
+            match comp {
+                Component::Prefix(prefix) => {
+                    out.push_str(&prefix.as_os_str().to_string_lossy());
+                    prev_was_prefix = true;
+                }
+                Component::RootDir => {
+                    out.push('/');
+                    prev_was_prefix = false;
+                }
+                Component::CurDir => {
+                    if !out.is_empty() && !out.ends_with('/') && !prev_was_prefix {
+                        out.push('/');
+                    }
+                    out.push('.');
+                    prev_was_prefix = false;
+                }
+                Component::ParentDir => {
+                    if !out.is_empty() && !out.ends_with('/') && !prev_was_prefix {
+                        out.push('/');
+                    }
+                    out.push_str("..");
+                    prev_was_prefix = false;
+                }
+                Component::Normal(part) => {
+                    if !out.is_empty() && !out.ends_with('/') && !prev_was_prefix {
+                        out.push('/');
+                    }
+                    out.push_str(&part.to_string_lossy());
+                    prev_was_prefix = false;
+                }
+            }
+        }
+        Cow::Owned(out)
+    }
+}
+
+/// Return whether `path` is empty (`""`).
+#[inline]
+#[must_use]
+pub fn path_is_empty(path: &Path) -> bool {
+    path.as_os_str().is_empty()
+}
+
+/// Slice an [`OsStr`] at a byte offset guaranteed to lie on an ASCII boundary
+/// (i.e. preceded by pure ASCII bytes).
+#[inline]
+#[must_use]
+pub(crate) fn os_str_slice_from_ascii_offset(os: &OsStr, offset: usize) -> &OsStr {
+    let bytes = os.as_encoded_bytes();
+    debug_assert!(offset <= bytes.len());
+    debug_assert!(bytes[..offset].is_ascii());
+    let rest = &bytes[offset..];
+    #[cfg(unix)]
+    {
+        use std::os::unix::ffi::OsStrExt;
+        OsStr::from_bytes(rest)
+    }
+    #[cfg(not(unix))]
+    {
+        // SAFETY: `bytes` came from `OsStr::as_encoded_bytes()` and every byte
+        // before `offset` is ASCII (0x00..=0x7F), which is always a valid
+        // encoded boundary per `OsStr::as_encoded_bytes` documentation.
+        unsafe { OsStr::from_encoded_bytes_unchecked(rest) }
+    }
+}
+
+/// Split an [`OsStr`] around an ASCII delimiter byte at `offset`, returning
+/// `(before, after)` without requiring valid UTF-8 on either side.
+///
+/// # Panics
+/// Panics in debug builds if `offset >= os.as_encoded_bytes().len()` or if the
+/// byte at `offset` is not ASCII (`0x00..=0x7F`).
+#[inline]
+#[must_use]
+pub fn os_str_split_at_ascii_byte(os: &OsStr, offset: usize) -> (&OsStr, &OsStr) {
+    let bytes = os.as_encoded_bytes();
+    debug_assert!(offset < bytes.len());
+    debug_assert!(bytes[offset].is_ascii());
+    let before = &bytes[..offset];
+    let after = &bytes[offset + 1..];
+    #[cfg(unix)]
+    {
+        use std::os::unix::ffi::OsStrExt;
+        (OsStr::from_bytes(before), OsStr::from_bytes(after))
+    }
+    #[cfg(not(unix))]
+    {
+        // SAFETY: `bytes` came from `OsStr::as_encoded_bytes()` and
+        // `bytes[offset]` is a single ASCII byte (0x00..=0x7F), which is valid
+        // UTF-8 and can never split a multi-byte UTF-8 or WTF-8 surrogate
+        // sequence. Both slices therefore lie on valid encoded boundaries.
+        unsafe {
+            (
+                OsStr::from_encoded_bytes_unchecked(before),
+                OsStr::from_encoded_bytes_unchecked(after),
+            )
+        }
+    }
+}
+
+/// Strip a pure-ASCII prefix from an [`OsStr`] without requiring valid UTF-8
+/// in the remainder.
+#[inline]
+#[must_use]
+pub(crate) fn os_str_strip_ascii_prefix<'a>(os: &'a OsStr, prefix: &str) -> Option<&'a OsStr> {
+    debug_assert!(prefix.is_ascii());
+    if os.as_encoded_bytes().starts_with(prefix.as_bytes()) {
+        Some(os_str_slice_from_ascii_offset(os, prefix.len()))
+    } else {
+        None
+    }
+}
+
+/// Serde adapter for `PathBuf` fields: serializes via [`path_display`] so
+/// UTF-8 paths match plain JSON strings byte-for-byte and non-UTF-8 paths
+/// degrade cleanly instead of erroring.
+pub mod serde_path {
+    use std::path::{Path, PathBuf};
+
+    use serde::{Deserialize, Deserializer, Serializer};
+
+    use super::path_display;
+
+    pub fn serialize<S>(path: &Path, serializer: S) -> Result<S::Ok, S::Error>
+    where
+        S: Serializer,
+    {
+        serializer.serialize_str(&path_display(path))
+    }
+
+    pub fn deserialize<'de, D>(deserializer: D) -> Result<PathBuf, D::Error>
+    where
+        D: Deserializer<'de>,
+    {
+        String::deserialize(deserializer).map(PathBuf::from)
+    }
+}
+
+/// Serde adapter for `Option<PathBuf>` fields.
+pub mod serde_opt_path {
+    use std::path::PathBuf;
+
+    use serde::{Deserialize, Deserializer, Serializer};
+
+    use super::path_display;
+
+    pub fn serialize<S>(path: &Option<PathBuf>, serializer: S) -> Result<S::Ok, S::Error>
+    where
+        S: Serializer,
+    {
+        match path {
+            Some(p) => serializer.serialize_some(path_display(p).as_ref()),
+            None => serializer.serialize_none(),
+        }
+    }
+
+    pub fn deserialize<'de, D>(deserializer: D) -> Result<Option<PathBuf>, D::Error>
+    where
+        D: Deserializer<'de>,
+    {
+        Option::<String>::deserialize(deserializer).map(|opt| opt.map(PathBuf::from))
+    }
+}
+
+/// Serde adapter for `Vec<PathBuf>` fields.
+pub mod serde_vec_path {
+    use std::path::PathBuf;
+
+    use serde::{Deserialize, Deserializer, Serializer, ser::SerializeSeq};
+
+    use super::path_display;
+
+    pub fn serialize<S>(paths: &[PathBuf], serializer: S) -> Result<S::Ok, S::Error>
+    where
+        S: Serializer,
+    {
+        let mut seq = serializer.serialize_seq(Some(paths.len()))?;
+        for path in paths {
+            seq.serialize_element(path_display(path).as_ref())?;
+        }
+        seq.end()
+    }
+
+    pub fn deserialize<'de, D>(deserializer: D) -> Result<Vec<PathBuf>, D::Error>
+    where
+        D: Deserializer<'de>,
+    {
+        Vec::<String>::deserialize(deserializer).map(|v| v.into_iter().map(PathBuf::from).collect())
+    }
+}
+
+/// Serde serializer for borrowed `&Path` fields in streaming wire records.
+pub mod serde_path_ref {
+    use std::path::Path;
+
+    use serde::Serializer;
+
+    use super::path_display;
+
+    pub fn serialize<S>(path: &&Path, serializer: S) -> Result<S::Ok, S::Error>
+    where
+        S: Serializer,
+    {
+        serializer.serialize_str(&path_display(path))
+    }
+}
+
+/// Serde serializer for borrowed `Option<&Path>` fields in streaming wire
+/// records.
+pub mod serde_opt_path_ref {
+    use std::path::Path;
+
+    use serde::Serializer;
+
+    use super::path_display;
+
+    pub fn serialize<S>(path: &Option<&Path>, serializer: S) -> Result<S::Ok, S::Error>
+    where
+        S: Serializer,
+    {
+        match path {
+            Some(p) => serializer.serialize_some(path_display(p).as_ref()),
+            None => serializer.serialize_none(),
+        }
+    }
+}
```

</details>
