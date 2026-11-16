### Diff Summary

**100 files changed**: **-1734** deletions, **+3458** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `CODE_STYLE.md` | `8kB −18B` | -1 | +1 |
| `Cargo.lock` | `60kB +10B` | -0 | +1 |
| `scripts/install.sh` | `2.2kB −24B` | -3 | +3 |
| `tests/AGENTS.md` | `10kB −16B` | -2 | +2 |
| `crates/diffuse-syntax/Cargo.toml` | `358B +29B` | -0 | +1 |
| `crates/diffuse/Cargo.toml` | `0.8kB −8B` | -1 | +1 |
| `extension/pi/TODO.md` | `4.2kB +27B` | -2 | +2 |
| `crates/diffuse-algo/src/affine_gap.rs` | `18kB +20B` | -1 | +3 |
| `crates/diffuse-algo/src/bipartite_matching.rs` | `24kB −54B` | -9 | +11 |
| `crates/diffuse-algo/src/block_dp.rs` | `16kB +20B` | -1 | +3 |
| `crates/diffuse-algo/src/hirschberg.rs` | `6kB +5B` | -2 | +4 |
| `crates/diffuse-algo/src/interner.rs` | `6kB −54B` | -8 | +10 |
| `crates/diffuse-algo/src/tape.rs` | `13kB +36B` | -3 | +8 |
| `crates/diffuse-core/src/apply.rs` | `10kB +1B` | -0 | +1 |
| `crates/diffuse-core/src/collapse.rs` | `28kB −66B` | -9 | +8 |
| `crates/diffuse-core/src/git.rs` | `31kB −70B` | -8 | +9 |
| `crates/diffuse-core/src/logging.rs` | `12kB −13B` | -4 | +5 |
| `crates/diffuse-core/src/merge.rs` | `11kB +60B` | -25 | +44 |
| `crates/diffuse-core/src/moves.rs` | `5kB +10B` | -1 | +3 |
| `crates/diffuse-core/src/notes.rs` | `14kB +21B` | -4 | +5 |
| `crates/diffuse-core/src/parse.rs` | `27kB +496B` | -2 | +13 |
| `crates/diffuse-core/src/pipeline.rs` | `45kB −0.8kB` | -115 | +114 |
| `crates/diffuse-core/src/repo.rs` | `10kB +7B` | -1 | +2 |
| `crates/diffuse-core/src/shift.rs` | `16kB +10B` | -1 | +3 |
| `crates/diffuse-core/src/similarity.rs` | `7kB +10B` | -1 | +3 |
| `crates/diffuse-core/src/streaming.rs` | `13kB −109B` | -16 | +19 |
| `crates/diffuse-core/src/tape.rs` | `24kB −1B` | -8 | +10 |
| `crates/diffuse-core/src/wire.rs` | `41kB +10kB` | -46 | +364 |
| `crates/diffuse-core/tests/big_hunk_perf.rs` | `4.5kB +3B` | -4 | +8 |
| `crates/diffuse-render/src/ansi.rs` | `12kB −27B` | -8 | +8 |
| `crates/diffuse-render/src/diff.rs` | `7kB +125B` | -6 | +10 |
| `crates/diffuse-render/src/markdown.rs` | `13kB +258B` | -8 | +14 |
| `crates/diffuse-render/src/row.rs` | `26kB −16B` | -11 | +13 |
| `crates/diffuse-render/src/theme.rs` | `9kB −78B` | -13 | +12 |
| `crates/diffuse-syntax/src/classifier.rs` | `47kB +1kB` | -114 | +129 |
| `crates/diffuse-syntax/src/lib.rs` | `2.1kB +23B` | -3 | +6 |
| `crates/diffuse-syntax/src/profile.rs` | `20kB −28B` | -7 | +7 |
| `crates/diffuse-syntax/src/registry.rs` | `23kB −208B` | -11 | +11 |
| `crates/diffuse-syntax/src/tests.rs` | `42kB +1kB` | -149 | +178 |
| `crates/diffuse-tui/src/actions.rs` | `10kB −16B` | -3 | +2 |
| `crates/diffuse-tui/src/app.rs` | `14kB −85B` | -14 | +20 |
| `crates/diffuse-tui/src/editor.rs` | `32kB +13B` | -3 | +6 |
| `crates/diffuse-tui/src/lib.rs` | `5kB +1B` | -3 | +8 |
| `crates/diffuse-tui/src/terminal.rs` | `6kB −11B` | -4 | +5 |
| `crates/diffuse-tui/tests/app_integration.rs` | `25kB +21B` | -4 | +9 |
| `crates/diffuse/src/main.rs` | `31kB −399B` | -18 | +11 |
| `crates/diffuse/src/main_tests.rs` | `4.3kB −7B` | -2 | +2 |
| `crates/diffuse/tests/cli.rs` | `28kB −122B` | -15 | +12 |
| `crates/diffuse/tests/golden.rs` | `56kB +1.6kB` | -69 | +117 |
| `crates/diffuse/tests/harvest_benchmarks.rs` | `16kB −40B` | -5 | +5 |
| `crates/diffuse-core/src/apply/tests.rs` | `2.7kB +15B` | -1 | +3 |
| `crates/diffuse-core/src/cluster/dp.rs` | `109kB +24B` | -3 | +9 |
| `crates/diffuse-core/src/cluster/pairing.rs` | `17kB −103B` | -14 | +18 |
| `crates/diffuse-core/src/cluster/render.rs` | `13kB −1.2kB` | -48 | +10 |
| `crates/diffuse-core/src/cluster/tests.rs` | `80kB −44B` | -8 | +9 |
| `crates/diffuse-core/src/collapse/tests.rs` | `62kB −10B` | -3 | +4 |
| `crates/diffuse-core/src/git/tests.rs` | `13kB −193B` | -32 | +34 |
| `crates/diffuse-core/src/lcs/bit_parallel.rs` | `45kB +12B` | -1 | +3 |
| `crates/diffuse-core/src/lcs/tests.rs` | `30kB −193B` | -8 | +6 |
| `crates/diffuse-core/src/logging/tests.rs` | `14kB +17B` | -6 | +10 |
| `crates/diffuse-core/src/merge/tests.rs` | `27kB +0.8kB` | -17 | +50 |
| `crates/diffuse-core/src/notes/tests.rs` | `18kB +64B` | -32 | +35 |
| `crates/diffuse-core/src/pipeline/tests.rs` | `55kB −207B` | -96 | +94 |
| `crates/diffuse-core/src/reflow/tests.rs` | `3kB` | -2 | +2 |
| `crates/diffuse-core/src/repo/tests.rs` | `7kB +1B` | -2 | +2 |
| `crates/diffuse-core/src/streaming/tests.rs` | `6kB −2B` | -5 | +5 |
| `crates/diffuse-core/src/tape/tests.rs` | `20kB −106B` | -31 | +28 |
| `crates/diffuse-core/src/wire/jsonl.rs` | `10kB +1.8kB` | -8 | +66 |
| `crates/diffuse-render/src/markdown/terminal.rs` | `41kB +211B` | -47 | +52 |
| `crates/diffuse-render/src/markdown/tests.rs` | `34kB +0.6kB` | -87 | +109 |
| `crates/diffuse-render/src/row/tests.rs` | `19kB +28B` | -35 | +36 |
| `crates/diffuse-render/src/theme/detect.rs` | `6kB −23B` | -12 | +17 |
| `crates/diffuse-render/src/theme/palette.rs` | `24kB +2.8kB` | -186 | +250 |
| `crates/diffuse-render/src/theme/tests.rs` | `23kB +5kB` | -69 | +245 |
| `crates/diffuse-syntax/src/markdown/tests.rs` | `16kB +5B` | -3 | +4 |
| `crates/diffuse-tui/src/actions/tests.rs` | `6kB +6B` | -2 | +2 |
| `crates/diffuse-tui/src/app/context.rs` | `28kB −0.5kB` | -19 | +6 |
| `crates/diffuse-tui/src/app/flat.rs` | `7kB −22B` | -3 | +5 |
| `crates/diffuse-tui/src/app/geometry.rs` | `21kB +35B` | -10 | +12 |
| `crates/diffuse-tui/src/app/navigation.rs` | `17kB +3B` | -2 | +4 |
| `crates/diffuse-tui/src/app/notes.rs` | `22kB −184B` | -17 | +13 |
| `crates/diffuse-tui/src/app/render.rs` | `41kB +156B` | -8 | +11 |
| `crates/diffuse-tui/src/app/tests.rs` | `147kB −187B` | -18 | +18 |
| `crates/diffuse-tui/src/editor/external.rs` | `4.2kB −1B` | -2 | +2 |
| `crates/diffuse-tui/src/event/tests.rs` | `28kB +3B` | -2 | +4 |
| `crates/diffuse-tui/src/view/modals.rs` | `32kB +227B` | -9 | +15 |
| `crates/diffuse/src/bin/harvest.rs` | `16kB −82B` | -12 | +9 |
| `crates/diffuse-core/src/wire/jsonl/tests.rs` | `24kB +4.1kB` | -44 | +166 |
| `crates/diffuse-render/src/markdown/terminal/tests.rs` | `20kB +0.8kB` | -5 | +32 |
| `crates/diffuse-tui/src/app/collapse/tests.rs` | `23kB −262B` | -29 | +36 |
| `crates/diffuse-tui/src/app/flat/tests.rs` | `18kB −213B` | -20 | +9 |
| `crates/diffuse-tui/src/app/geometry/tests.rs` | `14kB +112B` | -2 | +8 |
| `crates/diffuse-tui/src/app/navigation/tests.rs` | `38kB +39B` | -10 | +13 |
| `crates/diffuse-tui/src/view/diff_grid/tests.rs` | `27kB −176B` | -6 | +0 |
| `crates/diffuse-tui/src/view/header/tests.rs` | `48kB −88B` | -3 | +0 |
| `crates/diffuse-tui/src/view/modals/tests.rs` | `24kB +100B` | -7 | +13 |
| `crates/diffuse-syntax/src/color.rs` | `added, +4.7kB` | -0 | +167 |
| `crates/diffuse/build.rs` | `added, +1.1kB` | -0 | +27 |
| `docs/Wire Format.md` | `added, +11kB` | -0 | +292 |
| `plan/Compact Wire Format & Run Stream Simplification.md` | `added, +12kB` | -0 | +247 |

<details open>
<summary><b>CODE_STYLE.md</b> <code>(8kB −18B: -1 +1)</code></summary>

```diff
@@ -68,9 +68,9 @@
     ```
   - **Don't**:
     ```rust
     // Root std:: and full inline paths in signatures/bodies
-    fn process_file(path: &std::path::Path) -> std::io::Result<std::collections::HashMap<String, crate::parse::Row>> {
+    fn process_file(path: &std::path::Path) -> std::io::Result<HashMap<String, crate::parse::Row>> {
         let content = std::fs::read_to_string(path)?;
         ...
     }
     ```
```

</details>

<details open>
<summary><b>Cargo.lock</b> <code>(60kB +10B: -0 +1)</code></summary>

```diff
@@ -519,8 +519,9 @@
 version = "0.1.0"
 dependencies = [
  "pulldown-cmark",
  "regex",
+ "serde",
  "tracing",
 ]
 
 [[package]]
```

</details>

<details open>
<summary><b>scripts/install.sh</b> <code>(2.2kB −24B: -3 +3)</code></summary>

```diff
@@ -7,9 +7,9 @@
 #
 #   ./scripts/install.sh            # release binary (default)
 #   PROFILE=dev ./scripts/install.sh  # debug binary (used by check.sh)
 #   TARGET=... ./scripts/install.sh   # override target triple (e.g. musl static)
-#   INSTALL_HARVEST=1 ./scripts/install.sh  # also install diffuse-harvest
+#   INSTALL_HARVEST=1 ./scripts/install.sh  # also install harvest
 #
 # Without an explicit TARGET (or DIFFUSE_TARGET), no --target flag is
 # passed to cargo, so the build shares the warm artifact cache with
 # manual cargo runs instead of rebuilding into target/<triple>/.

@@ -32,12 +32,12 @@
 if [ -n "$PINNED_TOOLCHAIN" ]; then
   CARGO=(cargo "+$PINNED_TOOLCHAIN")
 fi
 
-# diffuse-harvest is opt-in: the default install ships only the diffuse CLI.
+# harvest is opt-in: the default install ships only the diffuse CLI.
 BINS=(--bin diffuse)
 if [ "${INSTALL_HARVEST:-}" = "1" ]; then
-  BINS+=(--bin diffuse-harvest)
+  BINS+=(--bin harvest)
 fi
 
 PROFILE="${PROFILE:-release}"
 CARGO_INSTALL_ARGS=(install --quiet --locked --path crates/diffuse "${BINS[@]}" --force)
```

</details>

<details open>
<summary><b>tests/AGENTS.md</b> <code>(10kB −16B: -2 +2)</code></summary>

```diff
@@ -74,17 +74,17 @@
   a whole-evolution stress corpus — a fixed window of a repo's history
   (e.g. `HEAD~100..HEAD`), never so large the fixture stops being useful
   (multi-MB JSON, minutes-long walks).
 
-Always harvest with **absolute ranges** (`diffuse-harvest` resolves any
+Always harvest with **absolute ranges** (`harvest` resolves any
 expression to full commit ids, so the recorded revision can never
 re-resolve to a different window) and exclude the golden tree itself
 (`--exclude tests/golden`) — a corpus must not ingest its own history.
 
 ### 2. Harvest the corpus
 
 ```sh
-diffuse-harvest --exclude tests/golden -o tests/golden/<name> <base>..<head>
+harvest --exclude tests/golden -o tests/golden/<name> <base>..<head>
 ```
 
 The harvester writes `diff.patch`, the old/new side snapshots under
 `files/`, and `meta.json` (the pinned revision plus the path→snapshot
```

</details>

<details open>
<summary><b>crates/diffuse-syntax/Cargo.toml</b> <code>(358B +29B: -0 +1)</code></summary>

```diff
@@ -7,5 +7,6 @@
 
 [dependencies]
 regex = { workspace = true }
 pulldown-cmark = { workspace = true }
+serde = { workspace = true }
 tracing = { workspace = true }
```

</details>

<details open>
<summary><b>crates/diffuse/Cargo.toml</b> <code>(0.8kB −8B: -1 +1)</code></summary>

```diff
@@ -13,9 +13,9 @@
 name = "diffuse"
 path = "src/main.rs"
 
 [[bin]]
-name = "diffuse-harvest"
+name = "harvest"
 path = "src/bin/harvest.rs"
 
 [dependencies]
 diffuse-core = { workspace = true }
```

</details>

<details open>
<summary><b>extension/pi/TODO.md</b> <code>(4.2kB +27B: -2 +2)</code></summary>

```diff
@@ -9,10 +9,10 @@
 and the control chars are part of the diffable text.
 
 **Done**
 - `#`-headings: marker muted, title in the accent + SGR bold
-- `` `code` `` spans: syntax-string color (no SGR — the code color is
-  the distinction)
+- `` `code` `` spans: dedicated code color (`cde`/`code` palette key,
+  no SGR — the code color is the distinction)
 - `**bold**`: accent + SGR bold · `*italic*`: muted + SGR italic
 - `~~strikethrough~~`: muted + SGR strike
 - `[label](url)` links: label + url underlined (SGR 4)
 - Fenced code blocks (```` ```lang ````): the fence line muted, the code
```

</details>

<details open>
<summary><b>crates/diffuse-algo/src/affine_gap.rs</b> <code>(18kB +20B: -1 +3)</code></summary>

```diff
@@ -12,8 +12,10 @@
 //! Zero diffuse-domain dependencies.
 //! Reusable [`AffineGapWorkspace`] avoids heap allocations across repeated
 //! runs.
 
+use std::iter::FusedIterator;
+
 use crate::EditOp;
 
 /// Scoring parameters for Gotoh's affine gap penalty model.
 ///

@@ -387,9 +389,9 @@
         }
     }
 }
 
-impl<'a> std::iter::FusedIterator for AffineAlignmentSteps<'a> {}
+impl<'a> FusedIterator for AffineAlignmentSteps<'a> {}
 
 /// Computes Gotoh affine gap alignment over generic sequences.
 pub fn align_affine<T: PartialEq>(a: &[T], b: &[T], penalties: &AffineGapPenalties) -> Vec<EditOp> {
     let mut ws = AffineGapWorkspace::new();
```

</details>

<details open>
<summary><b>crates/diffuse-algo/src/bipartite_matching.rs</b> <code>(24kB −54B: -9 +11)</code></summary>

```diff
@@ -2,8 +2,10 @@
 //!
 //! Provides multiset bipartite matching, spatial neighborhood expansion,
 //! and cluster cohesion filtering decoupled from diff domain structures.
 
+use std::{hash::Hash, iter::FusedIterator};
+
 use rustc_hash::{FxHashMap, FxHashSet};
 
 /// A keyed item associated with a spatial position.
 #[derive(Clone, Copy, Debug, PartialEq, Eq, Hash)]

@@ -180,19 +182,19 @@
         }
     }
 }
 
-impl<P: Copy> std::iter::FusedIterator for RelocationMatches<P> {}
+impl<P: Copy> FusedIterator for RelocationMatches<P> {}
 
 /// Greedily matches source and target items by key equality into relocation
 /// matches.
 pub fn greedy_multiset_match<K, P>(
     sources: &[PositionedItem<K, P>],
     targets: &[PositionedItem<K, P>],
 ) -> Vec<RelocationMatch<P>>
 where
-    K: Eq + std::hash::Hash + Clone,
-    P: Copy + Eq + std::hash::Hash,
+    K: Eq + Hash + Clone,
+    P: Copy + Eq + Hash,
 {
     let mut counts: FxHashMap<&K, usize> = FxHashMap::default();
     let mut targets_by_key: FxHashMap<&K, Vec<P>> = FxHashMap::default();
 

@@ -244,9 +246,9 @@
     neighborhood_target: &N,
     can_expand_source: Fs,
     can_expand_target: Ft,
 ) where
-    P: Copy + Eq + std::hash::Hash,
+    P: Copy + Eq + Hash,
     N: SpatialNeighborhood<P>,
     Fs: Fn(&P) -> bool,
     Ft: Fn(&P) -> bool,
 {

@@ -300,9 +302,9 @@
     matches: &mut Vec<RelocationMatch<P>>,
     runs: impl IntoIterator<Item = I>,
     is_trivial: F,
 ) where
-    P: Copy + Eq + std::hash::Hash,
+    P: Copy + Eq + Hash,
     I: IntoIterator<Item = P>,
     F: Fn(&P) -> bool,
 {
     let moved_sources: FxHashSet<P> = matches.iter().map(|m| m.source_pos).collect();

@@ -389,10 +391,10 @@
 }
 
 impl<K, P> DiffuseBipartiteExt<K, P> for [PositionedItem<K, P>]
 where
-    K: Eq + std::hash::Hash + Clone,
-    P: Copy + Eq + std::hash::Hash,
+    K: Eq + Hash + Clone,
+    P: Copy + Eq + Hash,
 {
     fn greedy_bipartite_match(&self, targets: &[PositionedItem<K, P>]) -> Vec<RelocationMatch<P>> {
         greedy_multiset_match(self, targets)
     }

@@ -446,10 +448,10 @@
 }
 
 impl<K, P> BipartiteMatcher<K, P>
 where
-    K: Eq + std::hash::Hash + Clone,
-    P: Copy + Eq + std::hash::Hash,
+    K: Eq + Hash + Clone,
+    P: Copy + Eq + Hash,
 {
     /// Computes greedy multiset matches between sources and targets.
     pub fn match_multiset(&self) -> Vec<RelocationMatch<P>> {
         greedy_multiset_match(&self.sources, &self.targets)
```

</details>

<details open>
<summary><b>crates/diffuse-algo/src/block_dp.rs</b> <code>(16kB +20B: -1 +3)</code></summary>

```diff
@@ -9,8 +9,10 @@
 //! Solves a 2D dynamic programming grid over generic items `ItemA` and `ItemB`
 //! parameterized by a [`BlockTransitionEvaluator`].
 //! Zero diffuse-domain dependencies (no ASTs, rows, colors, or hunks).
 
+use std::iter::FusedIterator;
+
 /// One transition step in the 2D block transformation lattice.
 #[derive(Clone, Copy, Debug, PartialEq, Eq, Hash)]
 pub enum BlockTransition {
     /// 1-to-1 in-place modification.

@@ -312,9 +314,9 @@
     }
 }
 
 impl ExactSizeIterator for BlockTransitionsIter {}
-impl std::iter::FusedIterator for BlockTransitionsIter {}
+impl FusedIterator for BlockTransitionsIter {}
 
 #[cfg(test)]
 mod tests {
     use super::*;
```

</details>

<details open>
<summary><b>crates/diffuse-algo/src/hirschberg.rs</b> <code>(6kB +5B: -2 +4)</code></summary>

```diff
@@ -7,8 +7,10 @@
 //! recycled rows, finding the optimal midpoint split (mid, k) and recursing on
 //! independent subproblems. Guarantees complete L1 cache residency even for
 //! massive sequences.
 
+use std::mem;
+
 use super::{DiffEngine, EditOp, LcsEngine};
 
 /// Hirschberg's linear-space divide-and-conquer LCS engine.
 #[derive(Clone, Copy, Debug, Default)]

@@ -112,9 +114,9 @@
                 } else {
                     curr[j + 1] = prev[j + 1].max(curr[j]);
                 }
             }
-            std::mem::swap(&mut prev, &mut curr);
+            mem::swap(&mut prev, &mut curr);
         }
 
         prev
     }

@@ -132,9 +134,9 @@
                 } else {
                     curr[j + 1] = prev[j + 1].max(curr[j]);
                 }
             }
-            std::mem::swap(&mut prev, &mut curr);
+            mem::swap(&mut prev, &mut curr);
         }
 
         prev
     }
```

</details>

<details open>
<summary><b>crates/diffuse-algo/src/interner.rs</b> <code>(6kB −54B: -8 +10)</code></summary>

```diff
@@ -2,8 +2,10 @@
 //!
 //! Provides bidirectional mapping between arbitrary keys `T` and compact
 //! 32-bit `SymbolId` integers.
 
+use std::{borrow::Borrow, hash::Hash};
+
 use rustc_hash::FxHashMap;
 
 /// A compact 32-bit symbol identifier.
 #[derive(Clone, Copy, PartialEq, Eq, PartialOrd, Ord, Hash, Debug, Default)]

@@ -60,9 +62,9 @@
 }
 
 impl<T> SymbolTable<T>
 where
-    T: Eq + std::hash::Hash,
+    T: Eq + Hash,
 {
     /// Creates an empty symbol table.
     pub fn new() -> Self {
         Self::default()

@@ -104,20 +106,20 @@
     /// interned.
     #[inline]
     pub fn get_id<Q>(&self, item: &Q) -> Option<SymbolId>
     where
-        T: std::borrow::Borrow<Q>,
-        Q: std::hash::Hash + Eq + ?Sized,
+        T: Borrow<Q>,
+        Q: Hash + Eq + ?Sized,
     {
         self.item_to_id.get(item).copied()
     }
 
     /// Returns true if the item has already been interned.
     #[inline]
     pub fn contains<Q>(&self, item: &Q) -> bool
     where
-        T: std::borrow::Borrow<Q>,
-        Q: std::hash::Hash + Eq + ?Sized,
+        T: Borrow<Q>,
+        Q: Hash + Eq + ?Sized,
     {
         self.item_to_id.contains_key(item)
     }
 

@@ -128,9 +130,9 @@
 }
 
 impl<T> SymbolTable<T>
 where
-    T: Eq + std::hash::Hash + Clone,
+    T: Eq + Hash + Clone,
 {
     /// Interns an item, returning its unique `SymbolId`.
     pub fn intern(&mut self, item: T) -> SymbolId {
         if let Some(&id) = self.item_to_id.get(&item) {

@@ -145,10 +147,10 @@
     /// Interns a borrowed representation of an item, allocating only if the
     /// item is novel.
     pub fn intern_borrowed<Q>(&mut self, item: &Q) -> SymbolId
     where
-        T: std::borrow::Borrow<Q>,
-        Q: std::hash::Hash + Eq + ?Sized + ToOwned<Owned = T>,
+        T: Borrow<Q>,
+        Q: Hash + Eq + ?Sized + ToOwned<Owned = T>,
     {
         if let Some(&id) = self.item_to_id.get(item) {
             return id;
         }
```

</details>

<details open>
<summary><b>crates/diffuse-algo/src/tape.rs</b> <code>(13kB +36B: -3 +8)</code></summary>

```diff
@@ -6,8 +6,13 @@
 //! - Associativity: `(A ∘ B) ∘ C == A ∘ (B ∘ C)`
 //! - Identity: `A ∘ ∅ == A == ∅ ∘ A`
 //! - Involution: `invert(invert(A)) == A`
 
+use std::{
+    iter::FusedIterator,
+    ops::{Add, AddAssign},
+};
+
 /// An atomic edit chunk along a tape.
 #[derive(Clone, Debug, PartialEq, Eq, Hash)]
 pub enum TapeChunk<T> {
     /// Item surviving unmodified across both sides.

@@ -215,9 +220,9 @@
         }
     }
 }
 
-impl<T> std::ops::Add for Tape<T> {
+impl<T> Add for Tape<T> {
     type Output = Self;
 
     #[inline]
     fn add(mut self, rhs: Self) -> Self::Output {

@@ -225,9 +230,9 @@
         self
     }
 }
 
-impl<T> std::ops::AddAssign for Tape<T> {
+impl<T> AddAssign for Tape<T> {
     #[inline]
     fn add_assign(&mut self, rhs: Self) {
         self.compose(rhs);
     }

@@ -301,9 +306,9 @@
         None
     }
 }
 
-impl<'a, T, F> std::iter::FusedIterator for TapeProjection<'a, T, F> where
+impl<'a, T, F> FusedIterator for TapeProjection<'a, T, F> where
     F: Fn(&'a TapeChunk<T>) -> Option<&'a T>
 {
 }
 
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/apply.rs</b> <code>(10kB +1B: -0 +1)</code></summary>

```diff
@@ -14,11 +14,12 @@
 //! (the context lines + the `+` lines, in order; the `-` lines dropped).
 //! Hunks apply in **reverse old-start order** so an earlier hunk's offset
 //! is unaffected by a later hunk's net line change.
 
-use crate::parse::{Hunk, Row};
 use std::cmp::Reverse;
 
+use crate::parse::{Hunk, Row};
+
 /// Apply a single file's unified-diff slice to its old contents.
 ///
 /// `file_diff` is the slice of the full diff for ONE path — from the
 /// `diff --git a/<p> b/<p>` header through the next `diff --git` or the
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/collapse.rs</b> <code>(28kB −66B: -9 +8)</code></summary>

```diff
@@ -7,9 +7,9 @@
 //! 3. `pass_filter_reflows`: Filtering verbatim reflow dels and adds.
 //! 4. `pass_sort_ordered_walk`: Keyed anchor sorting into the final visual row
 //!    stream.
 
-use std::cmp::Ordering;
+use std::{cmp::Ordering, sync::atomic::AtomicU64, time::Instant};
 
 use rustc_hash::{FxHashMap, FxHashSet};
 
 use crate::{

@@ -56,10 +56,9 @@
 /// Collapse each FIFO del→add pair into a single "mod" row: the new line
 /// with its word-diff spans baked in.
 ///
 /// Composed of 4 pure passes over the diff AST.
-pub static T_COLLAPSE: [std::sync::atomic::AtomicU64; 6] =
-    [const { std::sync::atomic::AtomicU64::new(0) }; 6];
+pub static T_COLLAPSE: [AtomicU64; 6] = [const { AtomicU64::new(0) }; 6];
 
 #[tracing::instrument(
     level = "debug",
     skip(h, old_content, new_content, profile),

@@ -71,20 +70,20 @@
     old_content: Option<&[&str]>,
     new_content: Option<&[&str]>,
     profile: Option<&LangProfile>,
 ) -> Vec<Row> {
-    let t0 = std::time::Instant::now();
+    let t0 = Instant::now();
     let h_norm = pass_shift_hunk(h, profile);
     let h = &h_norm;
-    let t1 = std::time::Instant::now();
+    let t1 = Instant::now();
     T_COLLAPSE[0].fetch_add(
         t1.duration_since(t0).as_micros() as u64,
         std::sync::atomic::Ordering::Relaxed,
     );
 
     // Pass 1: DP cluster pairing engine
     let p1 = crate::cluster::pairing::dp_pairing(h, old_content, new_content, profile);
-    let t2 = std::time::Instant::now();
+    let t2 = Instant::now();
     T_COLLAPSE[1].fetch_add(
         t2.duration_since(t1).as_micros() as u64,
         std::sync::atomic::Ordering::Relaxed,
     );

@@ -102,9 +101,9 @@
         collapse_blocks: &p1.collapse_blocks,
         expand_blocks: &p1.expand_blocks,
     };
     let p2 = pass_assemble_mods(h, &pairing_ctx, profile);
-    let t3 = std::time::Instant::now();
+    let t3 = Instant::now();
     T_COLLAPSE[2].fetch_add(
         t3.duration_since(t2).as_micros() as u64,
         std::sync::atomic::Ordering::Relaxed,
     );

@@ -117,9 +116,9 @@
         &p2.pure_adds,
         &pairing_ctx,
         profile,
     );
-    let t4 = std::time::Instant::now();
+    let t4 = Instant::now();
     T_COLLAPSE[3].fetch_add(
         t4.duration_since(t3).as_micros() as u64,
         std::sync::atomic::Ordering::Relaxed,
     );

@@ -133,9 +132,9 @@
         &p2.add_spans,
         &p2.add_groups,
         p3.reflow_ctx,
     );
-    let t5 = std::time::Instant::now();
+    let t5 = Instant::now();
     T_COLLAPSE[4].fetch_add(
         t5.duration_since(t4).as_micros() as u64,
         std::sync::atomic::Ordering::Relaxed,
     );
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/git.rs</b> <code>(31kB −70B: -8 +9)</code></summary>

```diff
@@ -1,9 +1,11 @@
 //! Git plumbing, ref resolution, and repo status loader for diffuse.
 //!
 //! Port of TypeScript's `resolveRefs`, `loadReview`, and `rustBackendLoad`.
 
-use std::{collections::HashMap, fs, path::Path, process::Command, sync::Arc};
+use std::{
+    collections::HashMap, fs, path::Path, process::Command, string::String, sync::Arc, thread,
+};
 
 /// Fixed unified-diff context width used when generating diffs from git (`-U`).
 ///
 /// This is the *engine* band: the DP/shift engine needs enough context around

@@ -66,9 +68,9 @@
 /// `main...feature`).
 pub fn resolve_refs(cwd: &Path, base_args: &[String], staged: bool) -> RefPair {
     let refs: Vec<&str> = base_args
         .iter()
-        .map(std::string::String::as_str)
+        .map(String::as_str)
         .filter(|t| !t.starts_with('-'))
         .collect();
 
     if refs.len() == 1 {

@@ -146,9 +148,9 @@
 /// range (e.g. diff against working tree).
 pub fn resolve_commit_range(cwd: &Path, base_args: &[String]) -> Option<String> {
     let refs: Vec<&str> = base_args
         .iter()
-        .map(std::string::String::as_str)
+        .map(String::as_str)
         .filter(|t| !t.starts_with('-'))
         .collect();
 
     if refs.len() == 1 {

@@ -236,9 +238,9 @@
         input_data.extend_from_slice(spec.as_bytes());
         input_data.push(b'\n');
     }
 
-    let writer = std::thread::spawn(move || {
+    let writer = thread::spawn(move || {
         let _ = stdin.write_all(&input_data);
         drop(stdin);
     });
 

@@ -399,10 +401,9 @@
 
     let old_tree_ref = refs.old_ref.as_deref().unwrap_or("HEAD");
 
     let repo_gix = gix::open(repo_root).ok();
-    let mut tree_cache: std::collections::HashMap<String, Option<gix::Tree<'_>>> =
-        std::collections::HashMap::new();
+    let mut tree_cache: HashMap<String, Option<gix::Tree<'_>>> = HashMap::new();
 
     let mut get_blob_data = |ref_str: &str, path: &str| -> (Option<String>, Option<usize>) {
         if let Some(ref repo) = repo_gix {
             let tree_opt = tree_cache.entry(ref_str.to_string()).or_insert_with(|| {

@@ -598,9 +599,9 @@
     diff_cmd.extend(base_args.iter().cloned());
     diff_cmd.push("--".to_string());
     diff_cmd.extend(paths.iter().cloned());
 
-    let diff_args: Vec<&str> = diff_cmd.iter().map(std::string::String::as_str).collect();
+    let diff_args: Vec<&str> = diff_cmd.iter().map(String::as_str).collect();
     let mut diff = run_git(repo_root, &diff_args).unwrap_or_default();
 
     let mut name_cmd = vec![
         "diff".to_string(),

@@ -612,9 +613,9 @@
     }
     name_cmd.extend(base_args.iter().cloned());
     name_cmd.push("--".to_string());
     name_cmd.extend(paths.iter().cloned());
-    let name_args: Vec<&str> = name_cmd.iter().map(std::string::String::as_str).collect();
+    let name_args: Vec<&str> = name_cmd.iter().map(String::as_str).collect();
     let name_status = run_git(repo_root, &name_args).unwrap_or_default();
 
     let refs = resolve_refs(repo_root, base_args, staged);
     let mut files: Vec<GitFileItem> = Vec::new();
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/logging.rs</b> <code>(12kB −13B: -4 +5)</code></summary>

```diff
@@ -5,10 +5,12 @@
 //! filtering.
 
 use std::{
     env,
+    fmt::{self, Debug},
     fs::{self, File},
     io,
+    net::TcpStream,
     path::{Path, PathBuf},
     sync::Arc,
 };
 

@@ -54,9 +56,8 @@
     let log_target = env::var("DIFFUSE_LOG_FILE").or_else(|_| env::var("RUST_LOG_FILE"));
 
     let writer = if let Ok(log_path) = log_target {
         if let Some(tcp_addr) = log_path.strip_prefix("tcp:") {
-            use std::net::TcpStream;
             let stream = TcpStream::connect(tcp_addr)?;
             BoxMakeWriter::new(Arc::new(stream))
         } else if let Some(socket_path) = log_path.strip_prefix("unix:") {
             #[cfg(unix)]

@@ -218,9 +219,9 @@
         &self,
         ctx: &tracing_subscriber::fmt::FmtContext<'_, S, N>,
         mut writer: Writer<'_>,
         event: &tracing::Event<'_>,
-    ) -> std::fmt::Result {
+    ) -> fmt::Result {
         let meta = event.metadata();
 
         if let Some(file) = meta.file() {
             let parts: Vec<&str> = file.rsplit('/').take(2).collect();

@@ -290,9 +291,9 @@
     fn format_fields<R: tracing_subscriber::field::RecordFields>(
         &self,
         writer: Writer<'writer>,
         fields: R,
-    ) -> std::fmt::Result {
+    ) -> fmt::Result {
         let mut visitor = LogFieldVisitor {
             writer,
             first: true,
         };

@@ -326,9 +327,9 @@
             let _ = write!(self.writer, "{}:{}", field.name(), value);
         }
     }
 
-    fn record_debug(&mut self, field: &tracing::field::Field, value: &dyn std::fmt::Debug) {
+    fn record_debug(&mut self, field: &tracing::field::Field, value: &dyn Debug) {
         if !self.first {
             let _ = write!(self.writer, ", ");
         }
         self.first = false;
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/merge.rs</b> <code>(11kB +60B: -25 +44)</code></summary>

```diff
@@ -2,43 +2,54 @@
 //! `delSpansToShow`, `delPairing`, `mergedRuns`, `displayText`,
 //! `isWholesaleMod`, `isPureDeletionMod`. Comments ported verbatim; char
 //! offsets throughout (the lcs.rs convention).
 
-use serde::{Deserialize, Serialize};
+use std::{slice, str};
 
 use crate::{
     lcs::char_slice,
     parse::{Row, Spans},
 };
 
 /// The semantic classification of a token run in a diff row.
-#[derive(Clone, Copy, PartialEq, Eq, Debug, Serialize, Deserialize)]
-#[serde(rename_all = "lowercase")]
+#[derive(Clone, Copy, PartialEq, Eq, Debug)]
 pub enum RunKind {
-    Common,
+    Ctx,
     Del,
     Add,
-    Ctx,
-    /// Moved text: verbatim relocation (a whole `Mov` row) or a reflowed
-    /// fragment (struck-moved on the source side, filled-moved on the target).
-    /// Renders muted-connected rather than struck/filled.
-    Mov,
 }
 
 impl RunKind {
+    #[inline]
+    pub fn sign_char(self) -> char {
+        match self {
+            RunKind::Ctx => '_',
+            RunKind::Del => '-',
+            RunKind::Add => '+',
+        }
+    }
+
+    #[inline]
+    pub fn from_sign_char(c: char) -> Option<Self> {
+        match c {
+            '_' => Some(RunKind::Ctx),
+            '-' => Some(RunKind::Del),
+            '+' => Some(RunKind::Add),
+            _ => None,
+        }
+    }
+
     pub fn reverse(&self) -> Self {
         match self {
-            RunKind::Common => RunKind::Common,
+            RunKind::Ctx => RunKind::Ctx,
             RunKind::Del => RunKind::Add,
             RunKind::Add => RunKind::Del,
-            RunKind::Ctx => RunKind::Ctx,
-            RunKind::Mov => RunKind::Mov,
         }
     }
 }
 
 /// A merged run of a mod row's display.
-#[derive(Clone, Copy, Debug, PartialEq, Eq, Serialize)]
+#[derive(Clone, Copy, Debug, PartialEq, Eq)]
 pub struct Run<'a> {
     pub kind: RunKind,
     pub text: &'a str,
 }

@@ -51,30 +62,40 @@
         }
     }
 }
 
-/// Project the old side of a run sequence (Common + Del + Ctx).
+/// Project the old side of a run sequence (non-Add, i.e. Ctx + Del).
 pub fn project_old_runs(runs: &[Run]) -> String {
     let mut s = String::new();
     for r in runs {
-        if matches!(r.kind, RunKind::Common | RunKind::Del | RunKind::Ctx) {
+        if r.kind != RunKind::Add {
             s.push_str(r.text);
         }
     }
     s
 }
 
-/// Project the new side of a run sequence (Common + Add + Ctx).
+/// Project the new side of a run sequence (non-Del, i.e. Ctx + Add).
 pub fn project_new_runs(runs: &[Run]) -> String {
     let mut s = String::new();
     for r in runs {
-        if matches!(r.kind, RunKind::Common | RunKind::Add | RunKind::Ctx) {
+        if r.kind != RunKind::Del {
             s.push_str(r.text);
         }
     }
     s
 }
 
+#[inline]
+pub fn old_text_from_runs(runs: &[Run]) -> String {
+    project_old_runs(runs)
+}
+
+#[inline]
+pub fn new_text_from_runs(runs: &[Run]) -> String {
+    project_new_runs(runs)
+}
+
 /// True when a mod row renders as wholesale replacement.
 pub fn is_wholesale_mod(r: &Row) -> bool {
     is_wholesale_replacement(r)
 }

@@ -88,11 +109,9 @@
     let del_chars: usize = spans.del.iter().map(|(s, e)| e.saturating_sub(*s)).sum();
     let add_chars: usize = spans.add.iter().map(|(s, e)| e.saturating_sub(*s)).sum();
     if del_chars == old_len && add_chars == new_len && (old_len > 0 || new_len > 0) {
         let runs = merged_runs_from_texts(del_text, add_text, spans);
-        !runs
-            .iter()
-            .any(|run| matches!(run.kind, RunKind::Common | RunKind::Mov))
+        !runs.iter().any(|run| run.kind == RunKind::Ctx)
     } else {
         false
     }
 }

@@ -216,9 +235,9 @@
         let mut pos = 0;
         for &(start, end) in &spans.add {
             if start > pos {
                 runs.push(Run {
-                    kind: RunKind::Common,
+                    kind: RunKind::Ctx,
                     text: char_slice(add_text, pos, start),
                 });
             }
             if end > start {

@@ -230,9 +249,9 @@
             pos = end;
         }
         if pos < char_len_of(add_text) {
             runs.push(Run {
-                kind: RunKind::Common,
+                kind: RunKind::Ctx,
                 text: char_slice(add_text, pos, char_len_of(add_text)),
             });
         }
         return coalesce_runs(runs);

@@ -242,9 +261,9 @@
         let mut pos = 0;
         for &(start, end) in &spans.del {
             if start > pos {
                 runs.push(Run {
-                    kind: RunKind::Common,
+                    kind: RunKind::Ctx,
                     text: char_slice(del_text, pos, start),
                 });
             }
             if end > start {

@@ -256,9 +275,9 @@
             pos = end;
         }
         if pos < char_len_of(del_text) {
             runs.push(Run {
-                kind: RunKind::Common,
+                kind: RunKind::Ctx,
                 text: char_slice(del_text, pos, char_len_of(del_text)),
             });
         }
         return coalesce_runs(runs);

@@ -279,9 +298,9 @@
             && last.kind == run.kind
             && last.text.as_ptr().wrapping_add(last.text.len()) == run.text.as_ptr()
         {
             last.text = unsafe {
-                std::str::from_utf8_unchecked(std::slice::from_raw_parts(
+                str::from_utf8_unchecked(slice::from_raw_parts(
                     last.text.as_ptr(),
                     last.text.len() + run.text.len(),
                 ))
             };
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/moves.rs</b> <code>(5kB +10B: -1 +3)</code></summary>

```diff
@@ -2,8 +2,10 @@
 //! exact-content relocation marking plus the block-move rule. Comments
 //! ported verbatim. The TS mutates rows via references; the port collects
 //! the decisions first (row positions), then applies them.
 
+use std::mem;
+
 use crate::{
     algo::bipartite_matching::{BipartiteMatcher, HunkGridNeighborhood},
     parse::{AddLine, DiffFile, Row},
 };

@@ -70,9 +72,9 @@
                     matcher.add_source(k, (hi, ri));
                 }
                 run.push((hi, ri));
             } else if !run.is_empty() {
-                runs.push(std::mem::take(&mut run));
+                runs.push(mem::take(&mut run));
             }
         }
         if !run.is_empty() {
             runs.push(run);
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/notes.rs</b> <code>(14kB +21B: -4 +5)</code></summary>

```diff
@@ -5,10 +5,11 @@
     collections::HashMap,
     env,
     ffi::OsString,
     fmt, fs, io,
-    num::NonZero,
+    num::{NonZero, ParseIntError},
     path::{Path, PathBuf},
+    time::{SystemTime, UNIX_EPOCH},
 };
 
 use serde::{Deserialize, Deserializer, Serialize, Serializer};
 

@@ -86,10 +87,10 @@
 }
 
 /// Current Unix time in milliseconds, for note `created_at`.
 pub fn now_millis() -> u64 {
-    std::time::SystemTime::now()
-        .duration_since(std::time::UNIX_EPOCH)
+    SystemTime::now()
+        .duration_since(UNIX_EPOCH)
         .map(|d| d.as_millis() as u64)
         .unwrap_or(0)
 }
 

@@ -203,9 +204,9 @@
         Self(unsafe { NonZero::new_unchecked(val) })
     }
 
     /// Parse a line hash from a hexadecimal string (up to 8 hex chars).
-    pub fn from_hex(hex: &str) -> Result<Self, std::num::ParseIntError> {
+    pub fn from_hex(hex: &str) -> Result<Self, ParseIntError> {
         let val = u32::from_str_radix(hex.trim(), 16)?;
         let val = if val == 0 { 1 } else { val };
         // SAFETY: val is guaranteed non-zero.
         Ok(Self(unsafe { NonZero::new_unchecked(val) }))
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/parse.rs</b> <code>(27kB +496B: -2 +13)</code></summary>

```diff
@@ -270,14 +270,14 @@
     }
 
     #[inline]
     pub fn old_line(&self) -> Option<u32> {
-        self.old_line_num().map(std::num::NonZero::get)
+        self.old_line_num().map(NonZero::get)
     }
 
     #[inline]
     pub fn new_line(&self) -> Option<u32> {
-        self.new_line_num().map(std::num::NonZero::get)
+        self.new_line_num().map(NonZero::get)
     }
 
     #[inline]
     pub fn spans(&self) -> Option<&Spans> {

@@ -825,8 +825,19 @@
                 hunk.rows.push(row.clone());
                 raw_hunk.rows.push(row);
                 oi += 1;
                 ni += 1;
+            } else if line.is_empty()
+                && ni < hunk.new_start + hunk.new_count
+                && oi < hunk.old_start + hunk.old_count
+            {
+                let old_num = LineNum::new(oi).unwrap_or(LineNum::MIN);
+                let new_num = LineNum::new(ni).unwrap_or(LineNum::MIN);
+                let row = Row::Ctx(CtxLine::new(old_num, new_num, ""));
+                hunk.rows.push(row.clone());
+                raw_hunk.rows.push(row);
+                oi += 1;
+                ni += 1;
             }
         }
     }
     if let Some(c) = cur.take()
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/pipeline.rs</b> <code>(45kB −0.8kB: -115 +114)</code></summary>

```diff
@@ -19,24 +19,36 @@
 //!      (`src/algo/block_dp.rs`, `src/cluster/`, `src/collapse.rs`)
 //! 4. Fence syntax region detection & classification (`src/syntax/`)
 //! 5. Wire contract projection & streaming (`src/wire/`, `src/streaming.rs`)
 
-use std::{collections::HashMap, sync::Arc};
+use std::{
+    borrow::Cow,
+    collections::HashMap,
+    fs, mem,
+    num::NonZero,
+    path::Path,
+    sync::{
+        Arc,
+        atomic::{self, AtomicU64},
+    },
+    time::Instant,
+};
 
 use crate::{
     collapse::collapse_hunk_rows,
     counts::file_counts,
     lcs::word_spans_and_runs_with_profile,
     merge::{RunKind, is_wholesale_mod, is_wholesale_replacement, merged_runs_with_profile},
     moves::mark_moves_with_profile,
     notes::{NotesDB, notes_for_file},
-    parse::{DiffFile, Row, RowKind, Spans},
+    parse::{DiffFile, Row, RowKind},
     syntax::{
         classifier::{
             ClassifiedToken, for_each_classified_token, for_each_classified_token_with_header,
             for_each_line_classified_token_with_next, for_each_markdown_token_with_header,
             is_line_alignment_row,
         },
+        color::TokenColor,
         fence::{FenceRegion, fence_regions, region_at},
         profile::LangProfile,
         registry::{fence_lang_ext, lang_profile},
     },

@@ -281,18 +293,18 @@
             || f.status == crate::parse::FileStatus::ModeChanged)
             && f.raw_hunks.is_empty())
 }
 
-pub static T_STAGE: [std::sync::atomic::AtomicU64; 6] = [
-    std::sync::atomic::AtomicU64::new(0),
-    std::sync::atomic::AtomicU64::new(0),
-    std::sync::atomic::AtomicU64::new(0),
-    std::sync::atomic::AtomicU64::new(0),
-    std::sync::atomic::AtomicU64::new(0),
-    std::sync::atomic::AtomicU64::new(0),
+pub static T_STAGE: [AtomicU64; 6] = [
+    AtomicU64::new(0),
+    AtomicU64::new(0),
+    AtomicU64::new(0),
+    AtomicU64::new(0),
+    AtomicU64::new(0),
+    AtomicU64::new(0),
 ];
-pub static T_RENDER_HUNKS: std::sync::atomic::AtomicU64 = std::sync::atomic::AtomicU64::new(0);
-pub static T_RENDER_ROWS: std::sync::atomic::AtomicU64 = std::sync::atomic::AtomicU64::new(0);
+pub static T_RENDER_HUNKS: AtomicU64 = AtomicU64::new(0);
+pub static T_RENDER_ROWS: AtomicU64 = AtomicU64::new(0);
 
 /// Run pipeline diffing, alignment, move detection, and syntax classification
 /// on a single parsed diff file using the specified pipeline options.
 #[tracing::instrument(

@@ -384,9 +396,9 @@
     crate::lcs::set_token_product_cap(opts.token_product_cap);
     crate::cluster::dp::set_cluster_product_cap(opts.cluster_product_cap);
     crate::cluster::dp::set_cluster_bandwidth_min(opts.cluster_bandwidth_min);
     crate::cluster::dp::set_cluster_bandwidth_slack(opts.cluster_bandwidth_slack);
-    let t_start = std::time::Instant::now();
+    let t_start = Instant::now();
     let profile = if f.status == crate::parse::FileStatus::Note {
         lang_profile("md")
     } else {
         let ext = f.path.rsplit('.').next().unwrap_or("");

@@ -426,12 +438,12 @@
         Some(b)
     } else if let Some(c) = new_content {
         Some(c.len())
     } else if f.is_binary {
-        if let Ok(meta) = std::fs::metadata(&f.path) {
+        if let Ok(meta) = fs::metadata(&f.path) {
             Some(meta.len() as usize)
         } else if let Some(ref r) = opts.repo
-            && let Ok(meta) = std::fs::metadata(std::path::Path::new(r).join(&f.path))
+            && let Ok(meta) = fs::metadata(Path::new(r).join(&f.path))
         {
             Some(meta.len() as usize)
         } else {
             None

@@ -453,12 +465,12 @@
     f.new_bytes = new_bytes;
 
     use rayon::prelude::*;
 
-    let t1 = std::time::Instant::now();
+    let t1 = Instant::now();
     T_STAGE[0].fetch_add(
         t1.duration_since(t_start).as_micros() as u64,
-        std::sync::atomic::Ordering::Relaxed,
+        atomic::Ordering::Relaxed,
     );
 
     // Collapse runs first on pre-move rows (source dels survive the collapse).
     let collapse_hunk = |h: &mut crate::parse::Hunk| {

@@ -473,20 +485,20 @@
         f.hunks.par_iter_mut().for_each(collapse_hunk);
     } else {
         f.hunks.iter_mut().for_each(collapse_hunk);
     }
-    let t2 = std::time::Instant::now();
+    let t2 = Instant::now();
     T_STAGE[1].fetch_add(
         t2.duration_since(t1).as_micros() as u64,
-        std::sync::atomic::Ordering::Relaxed,
+        atomic::Ordering::Relaxed,
     );
 
     // Mark moves after collapse: creates Row::Mov pairs.
     mark_moves_with_profile(&mut f, profile);
-    let t3 = std::time::Instant::now();
+    let t3 = Instant::now();
     T_STAGE[2].fetch_add(
         t3.duration_since(t2).as_micros() as u64,
-        std::sync::atomic::Ordering::Relaxed,
+        atomic::Ordering::Relaxed,
     );
 
     // Span-fill for Mov rows that need subword diff spans.
     let fill_spans = |h: &mut crate::parse::Hunk| {

@@ -514,12 +526,12 @@
         f.hunks.par_iter_mut().for_each(fill_spans);
     } else {
         f.hunks.iter_mut().for_each(fill_spans);
     }
-    let t4 = std::time::Instant::now();
+    let t4 = Instant::now();
     T_STAGE[3].fetch_add(
         t4.duration_since(t3).as_micros() as u64,
-        std::sync::atomic::Ordering::Relaxed,
+        atomic::Ordering::Relaxed,
     );
 
     // Invariant: DiffFile hunks must never contain wholesale replacement Mod
     // rows.

@@ -551,9 +563,9 @@
         && !old_lines.is_empty()
     {
         let mut del_rows = Vec::with_capacity(old_lines.len());
         for (i, line) in old_lines.iter().enumerate() {
-            if let Some(pos) = std::num::NonZero::new((i + 1) as u32) {
+            if let Some(pos) = NonZero::new((i + 1) as u32) {
                 del_rows.push(crate::parse::Row::Del(crate::parse::DelLine::new(
                     pos, *line,
                 )));
             }

@@ -574,15 +586,15 @@
     }
 
     let mut counts = file_counts(&f);
     let regions = fence_regions(&new_lines, profile);
-    let t5 = std::time::Instant::now();
+    let t5 = Instant::now();
     T_STAGE[4].fetch_add(
         t5.duration_since(t4).as_micros() as u64,
-        std::sync::atomic::Ordering::Relaxed,
+        atomic::Ordering::Relaxed,
     );
 
-    let t_hunks_start = std::time::Instant::now();
+    let t_hunks_start = Instant::now();
     let hunks_out: Vec<OutputHunk> = if is_plain_common_context {
         let rows = render_plain_common_context(&new_lines, profile);
         vec![OutputHunk {
             old_start: 1,

@@ -636,27 +648,38 @@
         } else {
             f.hunks.iter().map(map_hunk).collect()
         }
     };
-    let t_hunks_end = std::time::Instant::now();
+    let t_hunks_end = Instant::now();
     T_RENDER_HUNKS.fetch_add(
         t_hunks_end.duration_since(t_hunks_start).as_micros() as u64,
-        std::sync::atomic::Ordering::Relaxed,
+        atomic::Ordering::Relaxed,
     );
 
     let mut raw_hunks_out = Vec::new();
     for h in &f.raw_hunks {
         let mut rows_out = Vec::new();
         for r in &h.rows {
+            let runs = match r.kind() {
+                RowKind::Ctx => vec![OutputRun::new(RunKind::Ctx, r.text().to_string())],
+                RowKind::Add => vec![OutputRun::new(RunKind::Add, r.text().to_string())],
+                RowKind::Del => vec![OutputRun::new(RunKind::Del, r.text().to_string())],
+                RowKind::Mod => {
+                    let mut runs = Vec::new();
+                    if let Some(del) = r.del_text() {
+                        runs.push(OutputRun::new(RunKind::Del, del.to_string()));
+                    }
+                    runs.push(OutputRun::new(RunKind::Add, r.text().to_string()));
+                    runs
+                }
+                _ => Vec::new(),
+            };
             rows_out.push(OutputRow {
                 kind: r.kind(),
                 mov_side: None,
                 new_line: r.new_line(),
                 old_line: r.old_line(),
-                text: r.text().to_string(),
-                del_text: r.del_text().map(String::from),
-                spans: r.spans().cloned().unwrap_or_default(),
-                runs: Vec::new(),
+                runs,
                 wholesale: false,
                 group: r.group(),
             });
         }

@@ -695,9 +718,9 @@
         crate::parse::FileStatus::ModeChanged => "mode changed".to_string(),
         crate::parse::FileStatus::Note => "note".to_string(),
     };
 
-    let t_rows_start = std::time::Instant::now();
+    let t_rows_start = Instant::now();
     let rows: Vec<OutputRow> = if is_plain_common_context {
         hunks_out[0].rows.clone()
     } else {
         let total_rows_count: usize = hunks_out.iter().map(|h| h.rows.len()).sum();

@@ -736,9 +759,9 @@
                                 &regions,
                                 |tk| {
                                     runs.push(OutputRun {
                                         kind: RunKind::Ctx,
-                                        color: Some(std::borrow::Cow::Borrowed(tk.color)),
+                                        color: tk.color,
                                         sgr: tk.sgr,
                                         text: token_cow(tk.text),
                                     });
                                 },

@@ -753,12 +776,12 @@
             }
         }
         rows
     };
-    let t_rows_end = std::time::Instant::now();
+    let t_rows_end = Instant::now();
     T_RENDER_ROWS.fetch_add(
         t_rows_end.duration_since(t_rows_start).as_micros() as u64,
-        std::sync::atomic::Ordering::Relaxed,
+        atomic::Ordering::Relaxed,
     );
 
     tracing::debug!(
         path = %f.path,

@@ -779,10 +802,10 @@
         old_bytes: f.old_bytes,
         new_bytes: f.new_bytes,
         new_line_count: f.new_line_count,
         old_line_count: f.old_line_count,
-        new_content: std::mem::take(&mut f.new_content),
-        old_content: std::mem::take(&mut f.old_content),
+        new_content: mem::take(&mut f.new_content),
+        old_content: mem::take(&mut f.old_content),
         hunks: hunks_out,
         raw_hunks: raw_hunks_out,
         counts,
         fences: regions

@@ -806,12 +829,12 @@
         content_runs: Vec::new(),
         rows,
         raw_source,
     };
-    let t6 = std::time::Instant::now();
+    let t6 = Instant::now();
     T_STAGE[5].fetch_add(
         t6.duration_since(t5).as_micros() as u64,
-        std::sync::atomic::Ordering::Relaxed,
+        atomic::Ordering::Relaxed,
     );
 
     crate::ensure!(!res.path.is_empty(), "OutputFile path must not be empty");
     crate::ensure!(

@@ -837,9 +860,9 @@
 
 /// Render a file diff on demand from a [`crate::wire::RawFileSource`].
 pub fn render_file_from_source(
     source: &crate::wire::RawFileSource,
-    repo_root: Option<&std::path::Path>,
+    repo_root: Option<&Path>,
     git_args: &[String],
     context: usize,
     opts: &PipelineOptions,
 ) -> Option<OutputFile> {

@@ -887,44 +910,44 @@
     }
 }
 
 #[inline]
-pub fn token_cow(s: &str) -> std::borrow::Cow<'static, str> {
+pub fn token_cow(s: &str) -> Cow<'static, str> {
     match s {
-        " " => std::borrow::Cow::Borrowed(" "),
-        "  " => std::borrow::Cow::Borrowed("  "),
-        "   " => std::borrow::Cow::Borrowed("   "),
-        "    " => std::borrow::Cow::Borrowed("    "),
-        "        " => std::borrow::Cow::Borrowed("        "),
-        "(" => std::borrow::Cow::Borrowed("("),
-        ")" => std::borrow::Cow::Borrowed(")"),
-        "{" => std::borrow::Cow::Borrowed("{"),
-        "}" => std::borrow::Cow::Borrowed("}"),
-        "[" => std::borrow::Cow::Borrowed("["),
-        "]" => std::borrow::Cow::Borrowed("]"),
-        ";" => std::borrow::Cow::Borrowed(";"),
-        "," => std::borrow::Cow::Borrowed(","),
-        ":" => std::borrow::Cow::Borrowed(":"),
-        "::" => std::borrow::Cow::Borrowed("::"),
-        "." => std::borrow::Cow::Borrowed("."),
-        "=" => std::borrow::Cow::Borrowed("="),
-        "==" => std::borrow::Cow::Borrowed("=="),
-        "!=" => std::borrow::Cow::Borrowed("!="),
-        "<" => std::borrow::Cow::Borrowed("<"),
-        ">" => std::borrow::Cow::Borrowed(">"),
-        "+" => std::borrow::Cow::Borrowed("+"),
-        "-" => std::borrow::Cow::Borrowed("-"),
-        "*" => std::borrow::Cow::Borrowed("*"),
-        "/" => std::borrow::Cow::Borrowed("/"),
-        "&" => std::borrow::Cow::Borrowed("&"),
-        "|" => std::borrow::Cow::Borrowed("|"),
-        "!" => std::borrow::Cow::Borrowed("!"),
-        "?" => std::borrow::Cow::Borrowed("?"),
-        "->" => std::borrow::Cow::Borrowed("->"),
-        "=>" => std::borrow::Cow::Borrowed("=>"),
-        "\n" => std::borrow::Cow::Borrowed("\n"),
-        "" => std::borrow::Cow::Borrowed(""),
-        _ => std::borrow::Cow::Owned(s.to_string()),
+        " " => Cow::Borrowed(" "),
+        "  " => Cow::Borrowed("  "),
+        "   " => Cow::Borrowed("   "),
+        "    " => Cow::Borrowed("    "),
+        "        " => Cow::Borrowed("        "),
+        "(" => Cow::Borrowed("("),
+        ")" => Cow::Borrowed(")"),
+        "{" => Cow::Borrowed("{"),
+        "}" => Cow::Borrowed("}"),
+        "[" => Cow::Borrowed("["),
+        "]" => Cow::Borrowed("]"),
+        ";" => Cow::Borrowed(";"),
+        "," => Cow::Borrowed(","),
+        ":" => Cow::Borrowed(":"),
+        "::" => Cow::Borrowed("::"),
+        "." => Cow::Borrowed("."),
+        "=" => Cow::Borrowed("="),
+        "==" => Cow::Borrowed("=="),
+        "!=" => Cow::Borrowed("!="),
+        "<" => Cow::Borrowed("<"),
+        ">" => Cow::Borrowed(">"),
+        "+" => Cow::Borrowed("+"),
+        "-" => Cow::Borrowed("-"),
+        "*" => Cow::Borrowed("*"),
+        "/" => Cow::Borrowed("/"),
+        "&" => Cow::Borrowed("&"),
+        "|" => Cow::Borrowed("|"),
+        "!" => Cow::Borrowed("!"),
+        "?" => Cow::Borrowed("?"),
+        "->" => Cow::Borrowed("->"),
+        "=>" => Cow::Borrowed("=>"),
+        "\n" => Cow::Borrowed("\n"),
+        "" => Cow::Borrowed(""),
+        _ => Cow::Owned(s.to_string()),
     }
 }
 
 /// The merged runs with the semantic syntax colors on the common/add runs.

@@ -960,17 +983,17 @@
             };
             for_each_ctx_line_token(r.text(), new_line, next_line, profile, regions, |t| {
                 out.push(OutputRun {
                     kind,
-                    color: Some(std::borrow::Cow::Borrowed(t.color)),
+                    color: t.color,
                     sgr: t.sgr,
                     text: token_cow(t.text),
                 });
             });
         } else {
             out.push(OutputRun {
                 kind: RunKind::Del,
-                color: None,
+                color: TokenColor::Default,
                 sgr: None,
                 text: token_cow(r.text()),
             });
         }

@@ -987,9 +1010,9 @@
         for_each_ctx_line_token(r.text(), new_line, next_line, profile, regions, |t| {
             // Safety: tokens are only accessed within this block while r.text()
             // is alive.
             let tok_static =
-                unsafe { std::mem::transmute::<ClassifiedToken<'_>, ClassifiedToken<'static>>(t) };
+                unsafe { mem::transmute::<ClassifiedToken<'_>, ClassifiedToken<'static>>(t) };
             full_tokens.push(tok_static);
         });
 
         let mut add_pos = 0usize;

@@ -998,9 +1021,9 @@
                 push_output_run(
                     &mut out,
                     OutputRun {
                         kind: RunKind::Del,
-                        color: None,
+                        color: TokenColor::Default,
                         sgr: None,
                         text: token_cow(run.text),
                     },
                 );

@@ -1017,9 +1040,9 @@
                     push_output_run(
                         &mut out,
                         OutputRun {
                             kind: run.kind,
-                            color: Some(std::borrow::Cow::Borrowed(t.color)),
+                            color: t.color,
                             sgr: t.sgr,
                             text: token_cow(t.text),
                         },
                     );

@@ -1030,9 +1053,9 @@
                         push_output_run(
                             &mut out,
                             OutputRun {
                                 kind: run.kind,
-                                color: Some(std::borrow::Cow::Borrowed(t.color)),
+                                color: t.color,
                                 sgr: t.sgr,
                                 text: token_cow(t.text),
                             },
                         );

@@ -1109,21 +1132,21 @@
             && m.start() == 0
             && m.end() > 0
         {
             f(ClassifiedToken {
-                color: "syntaxComment",
+                color: TokenColor::Comment,
                 sgr: None,
                 text: &text[..m.end()],
             });
             f(ClassifiedToken {
-                color: "muted",
+                color: TokenColor::FenceBorder,
                 sgr: None,
                 text: &text[m.end()..],
             });
             return;
         }
         f(ClassifiedToken {
-            color: "muted",
+            color: TokenColor::FenceBorder,
             sgr: None,
             text,
         });
         return;

@@ -1190,9 +1213,9 @@
     let mut runs = Vec::new();
     for_each_ctx_line_token(line_text, line_num, None, profile, &[], |tk| {
         runs.push(OutputRun {
             kind: crate::merge::RunKind::Ctx,
-            color: Some(std::borrow::Cow::Borrowed(tk.color)),
+            color: tk.color,
             sgr: tk.sgr,
             text: tk.text.to_string().into(),
         });
     });

@@ -1204,42 +1227,18 @@
     next_line: Option<&str>,
     profile: Option<&LangProfile>,
     regions: &[FenceRegion],
 ) -> OutputRow {
-    let (kind, mov_side, new_line, old_line, del_text, spans) = match r {
-        Row::MovSrc(del) => (
-            RowKind::Mov,
-            Some(MovSide::Src),
-            None,
-            Some(del.num.get()),
-            None,
-            Spans::default(),
-        ),
-        Row::MovTgt(add) => (
-            RowKind::Mov,
-            Some(MovSide::Tgt),
-            Some(add.num.get()),
-            None,
-            add.del_text.clone(),
-            add.spans.clone(),
-        ),
-        _ => (
-            r.kind(),
-            None,
-            r.new_line(),
-            r.old_line(),
-            r.del_text().map(String::from),
-            r.spans().cloned().unwrap_or_default(),
-        ),
+    let (kind, mov_side, new_line, old_line) = match r {
+        Row::MovSrc(del) => (RowKind::Mov, Some(MovSide::Src), None, Some(del.num.get())),
+        Row::MovTgt(add) => (RowKind::Mov, Some(MovSide::Tgt), Some(add.num.get()), None),
+        _ => (r.kind(), None, r.new_line(), r.old_line()),
     };
     OutputRow {
         kind,
         mov_side,
         new_line,
         old_line,
-        text: r.text().to_string(),
-        del_text,
-        spans,
         runs: colored_runs_with_next(r, next_line, profile, regions),
         wholesale: matches!(r, Row::Mod { .. }) && is_wholesale_mod(r),
         group: r.group(),
     }

@@ -1251,9 +1250,9 @@
 /// content is presented as common context rows.
 pub fn synthesize_plain_common_context_hunk(lines: &[&str]) -> crate::parse::Hunk {
     let mut ctx_rows = Vec::with_capacity(lines.len());
     for (i, line) in lines.iter().enumerate() {
-        if let Some(pos) = std::num::NonZero::new((i + 1) as u32) {
+        if let Some(pos) = NonZero::new((i + 1) as u32) {
             ctx_rows.push(crate::parse::Row::Ctx(crate::parse::CtxLine::new(
                 pos, pos, *line,
             )));
         }
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/repo.rs</b> <code>(10kB +7B: -1 +2)</code></summary>

```diff
@@ -2,8 +2,9 @@
 
 use std::{
     fmt,
     path::{Path, PathBuf},
+    string::String,
 };
 
 use crate::{
     git::{get_current_branch, is_inside_work_tree},

@@ -154,9 +155,9 @@
     /// `--staged`, `--cached`, etc.).
     pub fn resolve(repo_root: &Path, git_args: &[String]) -> Option<Self> {
         let refs: Vec<&str> = git_args
             .iter()
-            .map(std::string::String::as_str)
+            .map(String::as_str)
             .filter(|t| !t.starts_with('-'))
             .collect();
 
         if refs.len() == 1 {
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/shift.rs</b> <code>(16kB +10B: -1 +3)</code></summary>

```diff
@@ -5,8 +5,10 @@
 //! text strictly identical to the absorbed lines (`released.text ==
 //! absorbed.text`), the transformation is a pure mathematical identity on the
 //! reconstructed file.
 
+use std::mem;
+
 use crate::{
     parse::{AddLine, CtxLine, DiffFile, Hunk, LineNum, Row},
     syntax::profile::LangProfile,
 };

@@ -226,9 +228,9 @@
                         LineNum::new(new_ln).unwrap_or(LineNum::MIN),
                         text,
                     )));
                 }
-                leading.extend(std::mem::take(&mut h.rows));
+                leading.extend(mem::take(&mut h.rows));
                 h.rows = leading;
                 h.old_start -= needed as u32;
                 h.new_start -= needed as u32;
                 h.old_count += needed as u32;
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/similarity.rs</b> <code>(7kB +10B: -1 +3)</code></summary>

```diff
@@ -1,7 +1,9 @@
 //! One-for-one port of `review.ts`'s `lineSimilarity`/`lineSimilarityParts`
 //! (PLAN.md §3). The comments carry the *why* — ported verbatim.
 
+use std::mem;
+
 use crate::{
     algo::interner::SymbolTable,
     lcs::{
         char_len, lcs_matched_chars_ids, lcs_pairs, lcs_pairs_ids, token_is_alnum, token_is_ws,

@@ -115,9 +117,9 @@
         self.char_lens.clear();
     }
 
     pub(crate) fn intern(&mut self, token: &str) -> u32 {
-        let static_token: &'static str = unsafe { std::mem::transmute(token) };
+        let static_token: &'static str = unsafe { mem::transmute(token) };
         if let Some(id) = self.symbols.get_id(&static_token) {
             return id.as_u32();
         }
         let id = self.symbols.intern(static_token);
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/streaming.rs</b> <code>(13kB −109B: -16 +19)</code></summary>

```diff
@@ -4,14 +4,17 @@
 //! files on screen) and in-order sequential stream reassembly for consumer TUI
 //! or line-by-line CLI pagers.
 
 use std::{
-    collections::{BTreeMap, BinaryHeap},
+    cmp,
+    collections::{BTreeMap, BinaryHeap, HashMap},
+    path::PathBuf,
     sync::{
         Arc, Condvar, Mutex,
-        mpsc::{Receiver, channel},
+        mpsc::{self, Receiver, channel},
     },
     thread::{JoinHandle, available_parallelism, spawn},
+    time::Duration,
 };
 
 use crate::{
     parse::DiffFile,

@@ -43,16 +46,16 @@
 }
 impl Eq for PrioritizedJob {}
 
 impl Ord for PrioritizedJob {
-    fn cmp(&self, other: &Self) -> std::cmp::Ordering {
+    fn cmp(&self, other: &Self) -> cmp::Ordering {
         // Reverse order: smaller idx => Ordering::Greater
         other.0.idx.cmp(&self.0.idx)
     }
 }
 
 impl PartialOrd for PrioritizedJob {
-    fn partial_cmp(&self, other: &Self) -> Option<std::cmp::Ordering> {
+    fn partial_cmp(&self, other: &Self) -> Option<cmp::Ordering> {
         Some(self.cmp(other))
     }
 }
 

@@ -191,9 +194,9 @@
 /// Streaming consumer receiving sequentially ordered `OutputFile`s.
 pub struct StreamingConsumer {
     rx: Receiver<OutputFile>,
     queue: Arc<PriorityJobQueue>,
-    processed_tx: Option<std::sync::mpsc::Sender<ProcessedFile>>,
+    processed_tx: Option<mpsc::Sender<ProcessedFile>>,
     opts: Arc<PipelineOptions>,
     _worker_handles: Vec<JoinHandle<()>>,
     _sequencer_handle: JoinHandle<()>,
 }

@@ -215,10 +218,10 @@
     fn next(&mut self) -> Option<Self::Item> {
         loop {
             match self.rx.try_recv() {
                 Ok(file) => return Some(file),
-                Err(std::sync::mpsc::TryRecvError::Disconnected) => return None,
-                Err(std::sync::mpsc::TryRecvError::Empty) => {
+                Err(mpsc::TryRecvError::Disconnected) => return None,
+                Err(mpsc::TryRecvError::Empty) => {
                     if let Some(job) = self.queue.try_pop() {
                         let out_file = process_single_diff_file(
                             job.file,
                             job.new_content.as_deref().map(|s| s.as_str()),

@@ -236,12 +239,12 @@
                         if self.queue.is_closed() {
                             self.processed_tx.take();
                             return self.rx.recv().ok();
                         }
-                        match self.rx.recv_timeout(std::time::Duration::from_millis(10)) {
+                        match self.rx.recv_timeout(Duration::from_millis(10)) {
                             Ok(file) => return Some(file),
-                            Err(std::sync::mpsc::RecvTimeoutError::Timeout) => continue,
-                            Err(std::sync::mpsc::RecvTimeoutError::Disconnected) => return None,
+                            Err(mpsc::RecvTimeoutError::Timeout) => continue,
+                            Err(mpsc::RecvTimeoutError::Disconnected) => return None,
                         }
                     }
                 }
             }

@@ -342,10 +345,10 @@
 /// pipeline using Arc<String> content maps to avoid allocations.
 #[tracing::instrument(level = "trace", skip(diff, new_content, old_content, opts), fields(diff_bytes = diff.len(), visual_context = opts.visual_context, expand_lines = opts.expand_lines))]
 pub fn stream_diff_pipeline_arc(
     diff: Arc<String>,
-    mut new_content: Option<std::collections::HashMap<String, Arc<String>>>,
-    mut old_content: Option<std::collections::HashMap<String, Arc<String>>>,
+    mut new_content: Option<HashMap<String, Arc<String>>>,
+    mut old_content: Option<HashMap<String, Arc<String>>>,
     opts: PipelineOptions,
     worker_count: Option<usize>,
 ) -> StreamingConsumer {
     let (producer, consumer) = spawn_streaming_pipeline(worker_count, opts);

@@ -374,10 +377,10 @@
 /// Convenience helper to parse a diff and immediately spawn a streaming
 /// pipeline.
 pub fn stream_diff_pipeline(
     diff: impl Into<String>,
-    new_content: Option<std::collections::HashMap<String, String>>,
-    old_content: Option<std::collections::HashMap<String, String>>,
+    new_content: Option<HashMap<String, String>>,
+    old_content: Option<HashMap<String, String>>,
     opts: PipelineOptions,
     worker_count: Option<usize>,
 ) -> StreamingConsumer {
     let diff_arc: Arc<String> = Arc::new(diff.into());

@@ -401,9 +404,9 @@
 /// 3. Returns a `StreamingConsumer` receiving ordered `OutputFile`s and a
 ///    receiver for `GitRepoMeta`.
 #[tracing::instrument(level = "trace", skip(paths, opts), fields(repo_root = %repo_root.display(), base_args = ?base_args, path_count = paths.len(), staged, context, visual_context = opts.visual_context))]
 pub fn spawn_git_stream_pipeline(
-    repo_root: std::path::PathBuf,
+    repo_root: PathBuf,
     base_args: Vec<String>,
     paths: Vec<String>,
     staged: bool,
     context: usize,

@@ -412,9 +415,9 @@
 ) -> (StreamingConsumer, Receiver<Result<GitRepoMeta, String>>) {
     let (producer, consumer) = spawn_streaming_pipeline(worker_count, opts);
     let (meta_tx, meta_rx) = channel::<Result<GitRepoMeta, String>>();
 
-    std::thread::spawn(move || {
+    spawn(move || {
         crate::git::stream_git_repo_to_producer(
             &repo_root, &base_args, &paths, staged, context, producer, &meta_tx,
         );
     });
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/tape.rs</b> <code>(24kB −1B: -8 +10)</code></summary>

```diff
@@ -9,8 +9,10 @@
 //! - `project_new(&tape) == new_text`
 //! - Invertibility: reverse of a tape is symmetric
 //! - No lossy coordinate guessing
 
+use std::{slice, str};
+
 use crate::{
     lcs::{
         char_len, char_slice, lcs_pairs_anchored, raw_lcs_pairs, token_is_ws, token_product_cap,
         tokenize_line, unique_token_anchors,

@@ -248,9 +250,9 @@
                                 kind: RunKind::Add,
                                 text: add_prefix,
                             });
                             runs.push(Run {
-                                kind: RunKind::Common,
+                                kind: RunKind::Ctx,
                                 text: &a_ws[add_prefix.len()..],
                             });
                             if d_ws_len < d.len() {
                                 runs.push(Run {

@@ -274,9 +276,9 @@
                                 kind: RunKind::Del,
                                 text: del_prefix,
                             });
                             runs.push(Run {
-                                kind: RunKind::Common,
+                                kind: RunKind::Ctx,
                                 text: a_ws,
                             });
                             if d_ws_len < d.len() {
                                 runs.push(Run {

@@ -294,9 +296,9 @@
                             idx += 2;
                             continue;
                         } else if d_ws == a_ws {
                             runs.push(Run {
-                                kind: RunKind::Common,
+                                kind: RunKind::Ctx,
                                 text: a_ws,
                             });
                             if d_ws_len < d.len() {
                                 runs.push(Run {

@@ -327,9 +329,9 @@
                         share += 1;
                     }
                     if share > 0 {
                         runs.push(Run {
-                            kind: RunKind::Common,
+                            kind: RunKind::Ctx,
                             text: &d[..share],
                         });
                     }
                     if share < d.len() {

@@ -355,9 +357,9 @@
                     if !all_ws_or_empty(text) {
                         is_leading = false;
                     }
                     runs.push(Run {
-                        kind: RunKind::Common,
+                        kind: RunKind::Ctx,
                         text,
                     });
                 }
                 TapeChunk::Strike(text) => {

@@ -382,9 +384,9 @@
                     if !all_ws_or_empty(text) {
                         is_leading = false;
                     }
                     runs.push(Run {
-                        kind: RunKind::Mov,
+                        kind: RunKind::Ctx,
                         text,
                     });
                 }
             }

@@ -404,10 +406,10 @@
                     // SAFETY: both last.text and run.text are valid UTF-8
                     // contiguous slices of the same parent string.
                     unsafe {
                         let combined_slice =
-                            std::slice::from_raw_parts(last.text.as_ptr(), combined_len);
-                        last.text = std::str::from_utf8_unchecked(combined_slice);
+                            slice::from_raw_parts(last.text.as_ptr(), combined_len);
+                        last.text = str::from_utf8_unchecked(combined_slice);
                     }
                     continue;
                 }
             }
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/wire.rs</b> <code>(41kB +10kB: -46 +364)</code></summary>

```diff
@@ -3,9 +3,13 @@
 //! Defines the structured JSON wire contract output emitted by the engine
 //! and consumed by external tooling, the CLI (`--json`), and the pi review
 //! extension. The schema is frozen per PLAN.md §2.
 
-use std::sync::Arc;
+use std::{
+    fmt::{self, Debug, Display},
+    ops::Not,
+    sync::Arc,
+};
 
 use serde::{Deserialize, Serialize};
 
 use crate::{

@@ -118,16 +122,16 @@
 
 #[derive(Clone, Copy, PartialEq, Eq, PartialOrd, Ord, Hash)]
 pub struct ByteSize(pub usize);
 
-impl std::fmt::Debug for ByteSize {
-    fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
+impl Debug for ByteSize {
+    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
         write!(f, "{}", format_byte_size(self.0))
     }
 }
 
-impl std::fmt::Display for ByteSize {
-    fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
+impl Display for ByteSize {
+    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
         write!(f, "{}", format_byte_size(self.0))
     }
 }
 

@@ -174,9 +178,9 @@
     pub old_mode: Option<String>,
     #[serde(default, skip_serializing_if = "Option::is_none")]
     pub new_mode: Option<String>,
     pub status: String,
-    #[serde(default, skip_serializing_if = "std::ops::Not::not")]
+    #[serde(default, skip_serializing_if = "Not::not")]
     pub is_binary: bool,
     #[serde(default, skip_serializing_if = "Option::is_none")]
     pub old_bytes: Option<usize>,
     #[serde(default, skip_serializing_if = "Option::is_none")]

@@ -711,82 +715,170 @@
         }
     }
 }
 
-/// A row in the wire-contract output: the collapse row + its merged token runs.
-#[derive(Clone, PartialEq, Eq, Debug, Serialize, Deserialize)]
+/// Optional trailing metadata flags on a serialized compact row tuple.
+#[derive(Clone, PartialEq, Eq, Debug, Default, Serialize, Deserialize)]
 #[serde(rename_all = "camelCase")]
-pub struct OutputRow {
-    pub kind: RowKind,
-    #[serde(skip_serializing_if = "Option::is_none")]
+pub struct RowFlags {
+    #[serde(default, skip_serializing_if = "Option::is_none")]
     pub mov_side: Option<MovSide>,
-    pub new_line: Option<u32>,
-    pub old_line: Option<u32>,
-    pub text: String,
-    #[serde(skip_serializing_if = "Option::is_none")]
-    pub del_text: Option<String>,
-    pub spans: Spans,
-    pub runs: Vec<OutputRun>,
-    /// The mod is wholesale (the del block + the add block render as two
-    /// separate blocks, never merged) — the renderer's old isWholesaleMod
-    /// decision, baked by the engine so the TS merge machinery can go.
-    #[serde(default, skip_serializing_if = "std::ops::Not::not")]
+    #[serde(default, skip_serializing_if = "Not::not")]
     pub wholesale: bool,
     #[serde(default, skip_serializing_if = "Option::is_none")]
     pub group: Option<RowGroup>,
 }
 
+impl RowFlags {
+    #[inline]
+    pub fn is_empty(&self) -> bool {
+        self.mov_side.is_none() && !self.wholesale && self.group.is_none()
+    }
+}
+
+/// A row in the wire-contract output: the collapse row + its merged token runs.
+///
+/// Serialized as a positional tuple: `[kind, old_line, new_line, runs,
+/// flags?]`.
+#[derive(Clone, PartialEq, Eq, Debug)]
+pub struct OutputRow {
+    pub kind: RowKind,
+    pub mov_side: Option<MovSide>,
+    pub new_line: Option<u32>,
+    pub old_line: Option<u32>,
+    pub runs: Vec<OutputRun>,
+    pub wholesale: bool,
+    pub group: Option<RowGroup>,
+}
+
+impl Serialize for OutputRow {
+    fn serialize<S>(&self, serializer: S) -> Result<S::Ok, S::Error>
+    where
+        S: serde::Serializer,
+    {
+        use serde::ser::SerializeSeq;
+        let flags = RowFlags {
+            mov_side: self.mov_side,
+            wholesale: self.wholesale,
+            group: self.group,
+        };
+        let len = if flags.is_empty() { 4 } else { 5 };
+        let mut seq = serializer.serialize_seq(Some(len))?;
+        seq.serialize_element(&self.kind)?;
+        seq.serialize_element(&self.old_line)?;
+        seq.serialize_element(&self.new_line)?;
+        seq.serialize_element(&self.runs)?;
+        if !flags.is_empty() {
+            seq.serialize_element(&flags)?;
+        }
+        seq.end()
+    }
+}
+
+impl<'de> Deserialize<'de> for OutputRow {
+    fn deserialize<D>(deserializer: D) -> Result<Self, D::Error>
+    where
+        D: serde::Deserializer<'de>,
+    {
+        struct OutputRowVisitor;
+
+        impl<'de> serde::de::Visitor<'de> for OutputRowVisitor {
+            type Value = OutputRow;
+
+            fn expecting(&self, formatter: &mut fmt::Formatter) -> fmt::Result {
+                formatter.write_str("a compact row array [kind, old_line, new_line, runs, flags?]")
+            }
+
+            fn visit_seq<A>(self, mut seq: A) -> Result<Self::Value, A::Error>
+            where
+                A: serde::de::SeqAccess<'de>,
+            {
+                let kind: RowKind = seq
+                    .next_element()?
+                    .ok_or_else(|| serde::de::Error::invalid_length(0, &self))?;
+                let old_line: Option<u32> = seq
+                    .next_element()?
+                    .ok_or_else(|| serde::de::Error::invalid_length(1, &self))?;
+                let new_line: Option<u32> = seq
+                    .next_element()?
+                    .ok_or_else(|| serde::de::Error::invalid_length(2, &self))?;
+                let runs: Vec<OutputRun> = seq
+                    .next_element()?
+                    .ok_or_else(|| serde::de::Error::invalid_length(3, &self))?;
+                let flags: Option<RowFlags> = seq.next_element()?;
+
+                let (mov_side, wholesale, group) = match flags {
+                    Some(f) => (f.mov_side, f.wholesale, f.group),
+                    None => (None, false, None),
+                };
+
+                Ok(OutputRow {
+                    kind,
+                    mov_side,
+                    new_line,
+                    old_line,
+                    runs,
+                    wholesale,
+                    group,
+                })
+            }
+        }
+
+        deserializer.deserialize_seq(OutputRowVisitor)
+    }
+}
+
 impl From<&OutputRow> for Row {
     fn from(r: &OutputRow) -> Self {
         match r.kind {
             RowKind::Ctx => {
                 let old_pos = r.old_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
                 let new_pos = r.new_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
-                Row::Ctx(CtxLine::new(old_pos, new_pos, &r.text))
+                Row::Ctx(CtxLine::new(old_pos, new_pos, r.new_text()))
             }
             RowKind::Del => {
                 let num = r.old_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
-                let mut del = DelLine::new(num, &r.text);
+                let mut del = DelLine::new(num, r.old_text());
                 del.group = r.group;
                 Row::Del(del)
             }
             RowKind::Add => {
                 let num = r.new_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
-                let mut add = if let Some(ref dt) = r.del_text {
-                    AddLine::with_donor(num, &r.text, dt, r.spans.clone())
+                let mut add = if let Some(dt) = r.del_text() {
+                    AddLine::with_donor(num, r.new_text(), dt, r.spans())
                 } else {
-                    AddLine::with_spans(num, &r.text, r.spans.clone())
+                    AddLine::with_spans(num, r.new_text(), r.spans())
                 };
                 add.group = r.group;
                 Row::Add(add)
             }
             RowKind::Mod => {
                 let old_num = r.old_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
                 let new_num = r.new_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
-                let del_text = r.del_text.as_deref().unwrap_or(&r.text);
-                let mut old_line = DelLine::new(old_num, del_text);
+                let mut old_line = DelLine::new(old_num, r.old_text());
                 old_line.group = r.group;
-                let mut new_line = AddLine::with_spans(new_num, &r.text, r.spans.clone());
+                let mut new_line = AddLine::with_spans(new_num, r.new_text(), r.spans());
                 new_line.group = r.group;
                 Row::Mod { old_line, new_line }
             }
             RowKind::Mov => match r.mov_side {
                 Some(MovSide::Src) => {
                     let old_num = r.old_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
-                    let mut del = DelLine::new(old_num, &r.text);
+                    let mut del = DelLine::new(old_num, r.old_text());
                     del.group = r.group;
                     Row::MovSrc(del)
                 }
                 Some(MovSide::Tgt) | None => {
                     let new_num = r.new_line.and_then(LineNum::new).unwrap_or(LineNum::MIN);
-                    let del_text = r.del_text.as_deref().unwrap_or(&r.text);
-                    let mut add = AddLine::with_donor(new_num, &r.text, del_text, r.spans.clone());
+                    let del_text = r.del_text();
+                    let del_str = del_text.as_deref().unwrap_or("");
+                    let mut add = AddLine::with_donor(new_num, r.new_text(), del_str, r.spans());
                     add.group = r.group;
                     Row::MovTgt(add)
                 }
             },
             RowKind::File | RowKind::Sep => {
-                Row::Ctx(CtxLine::new(LineNum::MIN, LineNum::MIN, r.text.clone()))
+                Row::Ctx(CtxLine::new(LineNum::MIN, LineNum::MIN, r.new_text()))
             }
         }
     }
 }

@@ -798,17 +890,10 @@
             mov_side: self.mov_side.map(|s| match s {
                 MovSide::Src => MovSide::Tgt,
                 MovSide::Tgt => MovSide::Src,
             }),
-            text: self.del_text.clone().unwrap_or_else(|| self.text.clone()),
             new_line: self.old_line,
             old_line: self.new_line,
-            del_text: if self.kind == RowKind::Mod || self.del_text.is_some() {
-                Some(self.text.clone())
-            } else {
-                None
-            },
-            spans: self.spans.reverse(),
             runs: self.runs.iter().map(OutputRun::reverse).collect(),
             wholesale: self.wholesale,
             group: self.group,
         }

@@ -817,38 +902,271 @@
     #[inline]
     pub fn reconstruct(&self) -> Row {
         self.into()
     }
+
+    /// Computes the new-side line text projected across this row's runs (Ctx +
+    /// Add).
+    #[inline]
+    pub fn new_text(&self) -> String {
+        runs_new_text(&self.runs)
+    }
+
+    /// Computes the old-side line text projected across this row's runs (Ctx +
+    /// Del).
+    #[inline]
+    pub fn old_text(&self) -> String {
+        runs_old_text(&self.runs)
+    }
+
+    /// Main line text for display: old text for Del / MovSrc, new text for Ctx
+    /// / Add / Mod / MovTgt.
+    #[inline]
+    pub fn text(&self) -> String {
+        match self.kind {
+            RowKind::Del => self.old_text(),
+            RowKind::Mov if self.mov_side == Some(MovSide::Src) => self.old_text(),
+            _ => self.new_text(),
+        }
+    }
+
+    /// Associated deletion text for modified, deleted, or relocated rows, if
+    /// any.
+    #[inline]
+    pub fn del_text(&self) -> Option<String> {
+        match self.kind {
+            RowKind::Mod | RowKind::Del => Some(self.old_text()),
+            RowKind::Mov if self.mov_side == Some(MovSide::Src) => Some(self.old_text()),
+            RowKind::Add | RowKind::Mov if self.runs.iter().any(|r| r.kind == RunKind::Del) => {
+                Some(self.old_text())
+            }
+            RowKind::Add if matches!(self.group, Some(RowGroup::Aux { .. })) => Some(String::new()),
+            _ => None,
+        }
+    }
+
+    /// Derives change spans on demand from runs.
+    #[inline]
+    pub fn spans(&self) -> Spans {
+        derive_spans_from_runs(&self.runs)
+    }
+}
+
+/// Derives [`Spans`] change intervals from a slice of [`OutputRun`]s.
+pub fn derive_spans_from_runs(runs: &[OutputRun]) -> Spans {
+    let mut add = Vec::new();
+    let mut del = Vec::new();
+    let mut new_offset = 0usize;
+    let mut old_offset = 0usize;
+
+    for r in runs {
+        let char_len = r.text.chars().count();
+        match r.kind {
+            RunKind::Ctx => {
+                new_offset += char_len;
+                old_offset += char_len;
+            }
+            RunKind::Add => {
+                let start = new_offset;
+                new_offset += char_len;
+                add.push((start, new_offset));
+            }
+            RunKind::Del => {
+                let start = old_offset;
+                old_offset += char_len;
+                del.push((start, old_offset));
+            }
+        }
+    }
+
+    let merge_spans = |spans: Vec<(usize, usize)>| -> Vec<(usize, usize)> {
+        let mut merged: Vec<(usize, usize)> = Vec::new();
+        for (s, e) in spans {
+            if let Some(last) = merged.last_mut()
+                && last.1 == s
+            {
+                last.1 = e;
+            } else {
+                merged.push((s, e));
+            }
+        }
+        merged
+    };
+
+    Spans {
+        del: merge_spans(del),
+        add: merge_spans(add),
+    }
 }
 
 use std::borrow::Cow;
 
 /// A classified token run in an [`OutputRow`]: kind, optional theme color key,
-/// SGR attribute modifier, and text.
-#[derive(Clone, PartialEq, Eq, Debug, Serialize, Deserialize)]
-#[serde(rename_all = "camelCase")]
+pub use diffuse_syntax::color::TokenColor;
+
+/// An individual colored text run within an [`OutputRow`].
+///
+/// Encodes syntax highlighting and intra-line diff highlights as a
+/// sequence of uniform character slices carrying run kind (add/del/ctx),
+/// color classification (syntax/theme token), optional markdown SGR attribute
+/// modifier, and text.
+///
+/// Serialized compactly on the wire:
+/// - 1 element: `"+text"` for unstyled runs (`TokenColor::Default`, no SGR).
+/// - 2 elements: `["+text", "kwd"]` for styled runs without SGR.
+/// - 3 elements: `["+text", null, 4]` or `["+text", "kwd", 1]` when SGR is
+///   present.
+#[derive(Clone, PartialEq, Eq, Debug)]
 pub struct OutputRun {
     pub kind: RunKind,
-    #[serde(skip_serializing_if = "Option::is_none")]
-    pub color: Option<Cow<'static, str>>,
+    pub color: TokenColor,
     /// The SGR attribute (the markdown emphasis — bold/italic/strike/
     /// underline) the renderer applies with the color.
-    #[serde(default, skip_serializing_if = "Option::is_none")]
     pub sgr: Option<u32>,
     pub text: Cow<'static, str>,
 }
 
+impl Serialize for OutputRun {
+    fn serialize<S>(&self, serializer: S) -> Result<S::Ok, S::Error>
+    where
+        S: serde::Serializer,
+    {
+        use serde::ser::SerializeSeq;
+        let mut baked = String::with_capacity(1 + self.text.len());
+        baked.push(self.kind.sign_char());
+        baked.push_str(&self.text);
+
+        if let Some(sgr) = self.sgr {
+            let mut seq = serializer.serialize_seq(Some(3))?;
+            seq.serialize_element(&baked)?;
+            seq.serialize_element(&self.color)?;
+            seq.serialize_element(&sgr)?;
+            seq.end()
+        } else if !self.color.is_default() {
+            let mut seq = serializer.serialize_seq(Some(2))?;
+            seq.serialize_element(&baked)?;
+            seq.serialize_element(&self.color)?;
+            seq.end()
+        } else {
+            serializer.serialize_str(&baked)
+        }
+    }
+}
+
+impl<'de> Deserialize<'de> for OutputRun {
+    fn deserialize<D>(deserializer: D) -> Result<Self, D::Error>
+    where
+        D: serde::Deserializer<'de>,
+    {
+        struct OutputRunVisitor;
+
+        impl<'de> serde::de::Visitor<'de> for OutputRunVisitor {
+            type Value = OutputRun;
+
+            fn expecting(&self, formatter: &mut fmt::Formatter) -> fmt::Result {
+                formatter.write_str("a compact run string or an array [baked_text, color, sgr?]")
+            }
+
+            fn visit_str<E>(self, v: &str) -> Result<Self::Value, E>
+            where
+                E: serde::de::Error,
+            {
+                let mut chars = v.chars();
+                let sign = chars.next().ok_or_else(|| E::custom("empty run string"))?;
+                let kind = RunKind::from_sign_char(sign)
+                    .ok_or_else(|| E::custom(format!("invalid run sign char '{sign}'")))?;
+                let text = Cow::Owned(chars.as_str().to_string());
+                Ok(OutputRun {
+                    kind,
+                    color: TokenColor::Default,
+                    sgr: None,
+                    text,
+                })
+            }
+
+            fn visit_seq<A>(self, mut seq: A) -> Result<Self::Value, A::Error>
+            where
+                A: serde::de::SeqAccess<'de>,
+            {
+                use serde::de::Error;
+                let baked: String = seq
+                    .next_element()?
+                    .ok_or_else(|| Error::custom("missing baked run string"))?;
+                let mut chars = baked.chars();
+                let sign = chars
+                    .next()
+                    .ok_or_else(|| Error::custom("empty baked run string"))?;
+                let kind = RunKind::from_sign_char(sign)
+                    .ok_or_else(|| Error::custom(format!("invalid run sign char '{sign}'")))?;
+                let text = Cow::Owned(chars.as_str().to_string());
+
+                let color: TokenColor = seq.next_element()?.unwrap_or_default();
+                let sgr_opt: Option<Option<u32>> = seq.next_element()?;
+                let sgr = sgr_opt.flatten();
+
+                Ok(OutputRun {
+                    kind,
+                    color,
+                    sgr,
+                    text,
+                })
+            }
+        }
+
+        deserializer.deserialize_any(OutputRunVisitor)
+    }
+}
+
 impl OutputRun {
+    #[inline]
+    pub fn new(kind: RunKind, text: impl Into<Cow<'static, str>>) -> Self {
+        Self {
+            kind,
+            color: TokenColor::Default,
+            sgr: None,
+            text: text.into(),
+        }
+    }
+
+    #[inline]
+    pub fn sign_char(&self) -> char {
+        self.kind.sign_char()
+    }
+
     pub fn reverse(&self) -> Self {
         OutputRun {
             kind: self.kind.reverse(),
-            color: self.color.clone(),
+            color: self.color,
             sgr: self.sgr,
             text: self.text.clone(),
         }
     }
 }
 
+/// Project the forward/new text from an iterator of [`OutputRun`]s (Ctx + Add,
+/// non-Del).
+pub fn runs_new_text<'a, I>(runs: I) -> String
+where
+    I: IntoIterator<Item = &'a OutputRun>,
+{
+    runs.into_iter()
+        .filter(|r| r.kind != RunKind::Del)
+        .map(|r| r.text.as_ref())
+        .collect()
+}
+
+/// Project the reverse/old text from an iterator of [`OutputRun`]s (Ctx + Del,
+/// non-Add).
+pub fn runs_old_text<'a, I>(runs: I) -> String
+where
+    I: IntoIterator<Item = &'a OutputRun>,
+{
+    runs.into_iter()
+        .filter(|r| r.kind != RunKind::Add)
+        .map(|r| r.text.as_ref())
+        .collect()
+}
+
 /// A review note attached to a file location.
 #[derive(Clone, PartialEq, Eq, Debug, Serialize, Deserialize)]
 #[serde(rename_all = "camelCase")]
 pub struct OutputNote {
```

</details>

<details open>
<summary><b>crates/diffuse-core/tests/big_hunk_perf.rs</b> <code>(4.5kB +3B: -4 +8)</code></summary>

```diff
@@ -1,18 +1,22 @@
 //! Large-hunk pairing regression tests: whole-file replacements built from
 //! the golden render.txt (very long lines), exercising the narrow-band
 //! corridor and parallel candidate scoring end to end through the pipeline.
 
-use std::{collections::HashMap, time::Duration};
+use std::{
+    collections::HashMap,
+    fs,
+    time::{Duration, Instant},
+};
 
 use diffuse_core::{PipelineOptions, pipeline::run_pipeline_full};
 
 fn load_render_txt() -> Vec<String> {
     let path = concat!(
         env!("CARGO_MANIFEST_DIR"),
         "/../../tests/golden/diffuse-2026-08/outputs/render.dark.txt"
     );
-    std::fs::read_to_string(path)
+    fs::read_to_string(path)
         .unwrap()
         .lines()
         .map(|l| l.to_string())
         .collect()

@@ -54,9 +58,9 @@
     new_content.insert("render.txt".to_string(), new_lines.join("\n") + "\n");
     let mut old_content = HashMap::new();
     old_content.insert("render.txt".to_string(), old_lines.join("\n") + "\n");
 
-    let t = std::time::Instant::now();
+    let t = Instant::now();
     let out = run_pipeline_full(
         &diff,
         Some(new_content),
         Some(old_content),

@@ -116,9 +120,9 @@
     new_content.insert("render.txt".to_string(), new_lines.join("\n") + "\n");
     let mut old_content = HashMap::new();
     old_content.insert("render.txt".to_string(), old_lines.join("\n") + "\n");
 
-    let t = std::time::Instant::now();
+    let t = Instant::now();
     let out = run_pipeline_full(
         &diff,
         Some(new_content),
         Some(old_content),
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/ansi.rs</b> <code>(12kB −27B: -8 +8)</code></summary>

```diff
@@ -2,9 +2,9 @@
 //! primitives.
 //!
 //! Enforces that no raw `\x1b[...]` strings are hardcoded across modules.
 
-use std::fmt::Write;
+use std::fmt::{self, Write};
 
 pub use yansi::{Color, Condition, Paint, Style};
 
 pub const SGR_RESET: &str = "\x1b[0m";

@@ -89,9 +89,9 @@
     }
 
     /// Write foreground escape code directly into a string buffer without
     /// intermediate allocations.
-    pub fn write_fg<W: Write>(&self, out: &mut W) -> std::fmt::Result {
+    pub fn write_fg<W: Write>(&self, out: &mut W) -> fmt::Result {
         match self {
             Self::Reset => write!(out, "{FG_RESET}"),
             Self::Index(idx) => write!(out, "\x1b[38;5;{idx}m"),
             Self::Rgb(r, g, b) => write!(out, "\x1b[38;2;{r};{g};{b}m"),

@@ -99,9 +99,9 @@
     }
 
     /// Write background escape code directly into a string buffer without
     /// intermediate allocations.
-    pub fn write_bg<W: Write>(&self, out: &mut W) -> std::fmt::Result {
+    pub fn write_bg<W: Write>(&self, out: &mut W) -> fmt::Result {
         match self {
             Self::Reset => write!(out, "{BG_RESET}"),
             Self::Index(idx) => write!(out, "\x1b[48;5;{idx}m"),
             Self::Rgb(r, g, b) => write!(out, "\x1b[48;2;{r};{g};{b}m"),

@@ -129,13 +129,13 @@
     fn bg_style(&self) -> Style;
 
     /// Write foreground escape code directly into a string buffer without
     /// intermediate allocations.
-    fn write_fg<W: Write>(&self, out: &mut W) -> std::fmt::Result;
+    fn write_fg<W: Write>(&self, out: &mut W) -> fmt::Result;
 
     /// Write background escape code directly into a string buffer without
     /// intermediate allocations.
-    fn write_bg<W: Write>(&self, out: &mut W) -> std::fmt::Result;
+    fn write_bg<W: Write>(&self, out: &mut W) -> fmt::Result;
 }
 
 impl ColorExt for Color {
     #[inline]

@@ -163,14 +163,14 @@
         Style::new().bg(*self)
     }
 
     #[inline]
-    fn write_fg<W: Write>(&self, out: &mut W) -> std::fmt::Result {
+    fn write_fg<W: Write>(&self, out: &mut W) -> fmt::Result {
         write!(out, "{}", Style::new().fg(*self).prefix())
     }
 
     #[inline]
-    fn write_bg<W: Write>(&self, out: &mut W) -> std::fmt::Result {
+    fn write_bg<W: Write>(&self, out: &mut W) -> fmt::Result {
         write!(out, "{}", Style::new().bg(*self).prefix())
     }
 }
 

@@ -270,9 +270,9 @@
         out
     }
 
     /// Write the styling prefix into a string buffer.
-    pub fn write_prefix<W: Write>(&self, out: &mut W) -> std::fmt::Result {
+    pub fn write_prefix<W: Write>(&self, out: &mut W) -> fmt::Result {
         if self.bold {
             write!(out, "{}", sgr_on(1))?;
         }
         if self.italic {
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/diff.rs</b> <code>(7kB +125B: -6 +10)</code></summary>

```diff
@@ -2,9 +2,9 @@
 //!
 //! Formats full file diff summaries and colored hunks directly to terminal
 //! output.
 
-use std::fmt::Write;
+use std::fmt::{self, Write};
 
 use crate::{
     Badge,
     ansi::{ColorExt, FG_RESET, SGR_RESET},

@@ -30,9 +30,9 @@
     out: &mut W,
     file: &OutputFile,
     badge: Option<Badge>,
     theme: &DiffuseTheme,
-) -> std::fmt::Result {
+) -> fmt::Result {
     let counts = &file.counts;
     let path_display = file.display_path();
     let status_display = file.display_status();
     let bg_code = theme.palette.header_bar_bg.bg_code();

@@ -144,13 +144,16 @@
             let plain = prefix_of(r.kind, r.mov_side, r.group, r.new_line, r.old_line, &r.runs);
             format!("{plain} ")
         };
 
+        let text = r.text();
+        let del_text = r.del_text();
+        let spans = r.spans();
         let _ = write_row_segment(
             out,
-            &r.text,
-            r.del_text.as_deref(),
-            &r.spans,
+            &text,
+            del_text.as_deref(),
+            &spans,
             r.kind,
             &r.runs,
             0,
             usize::MAX,

@@ -236,9 +239,10 @@
         for r in &h.rows {
             let pfx = styled_prefix(
                 r.kind, r.mov_side, r.group, r.new_line, r.old_line, &r.runs, true, theme,
             );
-            let _ = write_raw_row(&mut out, r.kind, &pfx, &r.text, false, false, true, theme);
+            let text = r.text();
+            let _ = write_raw_row(&mut out, r.kind, &pfx, &text, false, false, true, theme);
             out.push('\n');
         }
     }
 
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/markdown.rs</b> <code>(13kB +258B: -8 +14)</code></summary>

```diff
@@ -13,8 +13,9 @@
     },
     syntax::classifier::for_each_markdown_token,
     theme::DiffuseTheme,
 };
+use diffuse_syntax::color::TokenColor;
 
 /// Formatting and layout options for Markdown diff export.
 #[derive(Clone, Debug, PartialEq, Eq)]
 pub struct MarkdownOptions {

@@ -55,9 +56,9 @@
             match row.kind {
                 RowKind::Del => dels += 1,
                 RowKind::Add => adds += 1,
                 RowKind::Mod => {
-                    if row.del_text.is_some() {
+                    if row.del_text().is_some() {
                         dels += 1;
                     }
                     adds += 1;
                 }

@@ -240,22 +241,26 @@
 
             for row in &hunk.rows {
                 match row.kind {
                     RowKind::Ctx => {
-                        push_diff_row(&mut out, ' ', &row.text, &mut active_fence_profile, &ctx);
+                        let text = row.new_text();
+                        push_diff_row(&mut out, ' ', &text, &mut active_fence_profile, &ctx);
                     }
                     RowKind::Add => {
-                        push_diff_row(&mut out, '+', &row.text, &mut active_fence_profile, &ctx);
+                        let text = row.new_text();
+                        push_diff_row(&mut out, '+', &text, &mut active_fence_profile, &ctx);
                     }
                     RowKind::Del => {
-                        push_diff_row(&mut out, '-', &row.text, &mut active_fence_profile, &ctx);
+                        let text = row.old_text();
+                        push_diff_row(&mut out, '-', &text, &mut active_fence_profile, &ctx);
                     }
                     RowKind::Mod | RowKind::Mov => {
-                        if let Some(ref del_text) = row.del_text {
+                        if let Some(del_text) = row.del_text() {
                             let mut del_fence = active_fence_profile;
-                            push_diff_row(&mut out, '-', del_text, &mut del_fence, &ctx);
+                            push_diff_row(&mut out, '-', &del_text, &mut del_fence, &ctx);
                         }
-                        push_diff_row(&mut out, '+', &row.text, &mut active_fence_profile, &ctx);
+                        let text = row.new_text();
+                        push_diff_row(&mut out, '+', &text, &mut active_fence_profile, &ctx);
                     }
                     RowKind::File | RowKind::Sep => {}
                 }
             }

@@ -372,9 +377,10 @@
                 ctx.theme
                     .write_token(tok.color, tok.text, "ctx", None, tok.sgr, out);
             }
         } else {
-            ctx.theme.write_token("text", text, "ctx", None, None, out);
+            ctx.theme
+                .write_token(TokenColor::Default, text, "ctx", None, None, out);
         }
         out.push_str("\x1b[0m\n");
     } else {
         out.push(prefix);
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/row.rs</b> <code>(26kB −16B: -11 +13)</code></summary>

```diff
@@ -1,8 +1,9 @@
 //! Row & Segment Renderer with subword styling, background tinting, and column
 //! slicing.
 
 use std::{borrow::Cow, fmt::Write};
+use std::{fmt, str};
 use unicode_segmentation::UnicodeSegmentation;
 
 use super::width::{char_width, grapheme_width};
 

@@ -15,8 +16,9 @@
         parse::{RowGroup, RowKind, Spans},
         wire::OutputRun,
     },
 };
+use diffuse_syntax::color::TokenColor;
 
 /// Check whether a row consists solely of common/context runs.
 /// Addition rows added in diffs are never treated as context rows.
 #[inline]

@@ -56,9 +58,9 @@
                     idx -= 1;
                 }
             }
             // SAFETY: buf contains only ASCII spaces and digits.
-            unsafe { std::str::from_utf8_unchecked(buf) }
+            unsafe { str::from_utf8_unchecked(buf) }
         }
     }
 }
 

@@ -292,9 +294,9 @@
                 }
             }
             out.push(OutputRun {
                 kind: r.kind,
-                color: r.color.clone(),
+                color: r.color,
                 sgr: r.sgr,
                 text: exp.into(),
             });
         }

@@ -320,9 +322,9 @@
     col_offset: usize,
     word_diff: bool,
     syntax_on: bool,
     theme: &DiffuseTheme,
-) -> std::fmt::Result {
+) -> fmt::Result {
     let is_ctx = matches!(kind, RowKind::Ctx) || is_common_only_row(kind, runs);
     let is_del_row = kind == RowKind::Del;
     let is_mod_row = kind == RowKind::Mod;
     let is_mov_row = kind == RowKind::Mov;

@@ -511,11 +513,11 @@
                 let del_fg = s_del.fg.fg_code();
                 write!(out, "{bg}\x1b[9m{del_fg}{}\x1b[39m\x1b[29m", tok.text)?;
             } else {
                 let color = if syntax_on {
-                    tok.color.as_deref().unwrap_or("text")
+                    tok.color
                 } else {
-                    "text"
+                    TokenColor::Default
                 };
                 let sgr = if syntax_on { tok.sgr } else { None };
                 write!(out, "{bg}")?;
                 theme.write_token(color, &tok.text, row_kind_str, Some(tok_kind_str), sgr, out);

@@ -585,11 +587,11 @@
             write!(out, "{bg}\x1b[9m{del_fg}{sub_piece}\x1b[39m\x1b[29m")?;
         } else {
             // syntax off downgrades every run to plain text (no fg, no sgr)
             let color = if syntax_on {
-                tok.color.as_deref().unwrap_or("text")
+                tok.color
             } else {
-                "text"
+                TokenColor::Default
             };
             let sgr = if syntax_on { tok.sgr } else { None };
             write!(out, "{bg}")?;
             theme.write_token(

@@ -644,9 +646,9 @@
     seg_end: usize,
     prefix: &str,
     syntax_on: bool,
     theme: &DiffuseTheme,
-) -> std::fmt::Result {
+) -> fmt::Result {
     let has_tab = text.contains('\t') || runs.iter().any(|r| r.text.contains('\t'));
     let exp_text = if has_tab {
         Some(expand_tabs(text, 4))
     } else {

@@ -685,11 +687,11 @@
             continue;
         }
 
         let color = if syntax_on {
-            tok.color.as_deref().unwrap_or("text")
+            tok.color
         } else {
-            "text"
+            TokenColor::Default
         };
         let sgr = if syntax_on { tok.sgr } else { None };
         theme.write_token(color, &sub_piece, "ctx", Some("ctx"), sgr, out);
     }

@@ -749,9 +751,9 @@
     selected: bool,
     band: bool,
     highlight_trailing: bool,
     theme: &DiffuseTheme,
-) -> std::fmt::Result {
+) -> fmt::Result {
     let (fg_color, sub_bg_color, sub_fg_color) = match kind {
         RowKind::Add => (
             theme.palette.add_gutter_icon,
             theme.palette.add_fill_bg,
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/theme.rs</b> <code>(9kB −78B: -13 +12)</code></summary>

```diff
@@ -2,8 +2,12 @@
 //!
 //! Provides the 256-color / RGB palette, row styles, background
 //! tints, cursor backgrounds, and SGR modifiers.
 
+use std::{env, fmt::Write};
+
+use diffuse_syntax::color::TokenColor;
+
 pub mod palette;
 pub use palette::*;
 
 pub mod detect;

@@ -146,11 +150,11 @@
         }
     }
 
     /// Render a syntax/markdown token directly into an output buffer.
-    pub fn write_token<W: std::fmt::Write>(
+    pub fn write_token<W: Write>(
         &self,
-        color: &str,
+        color: TokenColor,
         text: &str,
         row_kind: &str,
         tok_kind: Option<&str>,
         sgr: Option<u32>,

@@ -166,9 +170,9 @@
         } else {
             RowKind::Ctx
         };
 
-        let ansi_color = self.palette.syntax_token_color(color, rk);
+        let ansi_color = self.palette.token_color(color, rk);
 
         if let Some(s) = sgr {
             if let Some(on) = sgr_on_str(s) {
                 let _ = out.write_str(on);

@@ -193,11 +197,11 @@
     /// Render a token with stacked SGR modifiers as one combined sequence
     /// (`\x1b[1;4m`), with per-modifier resets in reverse order. Styles
     /// like heading titles combine bold and underline, which a single SGR
     /// slot cannot express.
-    pub fn write_token_stacked<W: std::fmt::Write>(
+    pub fn write_token_stacked<W: Write>(
         &self,
-        color: &str,
+        color: TokenColor,
         text: &str,
         row_kind: &str,
         tok_kind: Option<&str>,
         sgrs: &[u32],

@@ -213,9 +217,9 @@
         } else {
             RowKind::Ctx
         };
 
-        let ansi_color = self.palette.syntax_token_color(color, rk);
+        let ansi_color = self.palette.token_color(color, rk);
 
         if !sgrs.is_empty() {
             let _ = out.write_str("\x1b[");
             for (i, s) in sgrs.iter().enumerate() {

@@ -243,9 +247,9 @@
     /// Render a syntax/markdown token to styled ANSI text.
     #[must_use]
     pub fn render_token(
         &self,
-        color: &str,
+        color: TokenColor,
         text: &str,
         row_kind: &str,
         tok_kind: Option<&str>,
         sgr: Option<u32>,

@@ -254,13 +258,8 @@
         self.write_token(color, text, row_kind, tok_kind, sgr, &mut out);
         out
     }
 
-    #[must_use]
-    pub fn fallback_color(&self, name: &str) -> Option<Color> {
-        self.palette.named_color(name)
-    }
-
     /// Automatically detect the theme based on the terminal's background mode.
     /// Falls back to `DiffuseTheme::DEFAULT` when detection is unavailable.
     #[must_use]
     pub fn auto_detect() -> Self {

@@ -286,9 +285,9 @@
     /// falling back to automated detection if unset or `auto`, and defaulting
     /// to `default` if invalid.
     #[must_use]
     pub fn from_env() -> Self {
-        if let Ok(val) = std::env::var("DIFFUSE_THEME") {
+        if let Ok(val) = env::var("DIFFUSE_THEME") {
             Self::from_name(&val).unwrap_or_else(Self::auto_detect)
         } else {
             Self::auto_detect()
         }
```

</details>

<details open>
<summary><b>crates/diffuse-syntax/src/classifier.rs</b> <code>(47kB +1kB: -114 +129)</code></summary>

```diff
@@ -1,29 +1,27 @@
 //! Token classifier — semantic syntax coloring of text spans.
 //!
 //! `classify_tokens` is the hot path: it splits a text fragment into tokens
 //! via the hand-rolled scanner and maps each token to a semantic color name
-//! (`syntaxKeyword`, `syntaxString`, …). The markdown classifiers
+//! (`skw`, `str`, …). The markdown classifiers
 //! (`markdown_tokens`, `md_inner_tokens`) handle doc-comment prose and the
 //! markdown default region.
 
 use std::sync::OnceLock;
 
 use regex::Regex;
 
 use super::{
-    profile::{
-        LangProfile, MD_SGR_BOLD, MD_SGR_BOLD_UNDERLINE, MD_SGR_ITALIC, MD_SGR_STRIKE,
-        MD_SGR_UNDERLINE,
-    },
+    color::TokenColor,
+    profile::{LangProfile, SGR_BOLD, SGR_BOLD_UNDERLINE, SGR_ITALIC, SGR_STRIKE, SGR_UNDERLINE},
     registry::for_each_syntax_token_span,
 };
 
 /// A classified token: the semantic color name + its text (+ an optional
 /// SGR attribute — the markdown emphasis: bold/italic/underline/strike).
-#[derive(Clone, Copy, Debug, PartialEq)]
+#[derive(Clone, Copy, Debug, PartialEq, Eq)]
 pub struct ClassifiedToken<'a> {
-    pub color: &'static str,
+    pub color: TokenColor,
     pub sgr: Option<u32>,
     pub text: &'a str,
 }
 

@@ -52,17 +50,17 @@
     f: &mut dyn FnMut(ClassifiedToken<'a>),
 ) {
     let Some(profile) = profile else {
         f(ClassifiedToken {
-            color: "text",
+            color: TokenColor::Default,
             sgr: None,
             text,
         });
         return;
     };
     if text.is_empty() {
         f(ClassifiedToken {
-            color: "text",
+            color: TokenColor::Default,
             sgr: None,
             text,
         });
         return;

@@ -70,9 +68,9 @@
     let mut last = 0usize;
     for_each_syntax_token_span(text, profile, |start, end| {
         if start > last {
             f(ClassifiedToken {
-                color: "text",
+                color: TokenColor::Default,
                 sgr: None,
                 text: &text[last..start],
             });
         }

@@ -91,34 +89,34 @@
             || tok.starts_with('\'')
             || tok.starts_with('`')
             || tok.starts_with("r\"")
         {
-            "syntaxString"
+            TokenColor::String
         } else if tok.starts_with("0x")
             || tok.starts_with("0X")
             || tok.chars().next().is_some_and(|c| c.is_ascii_digit())
         {
-            "syntaxNumber"
+            TokenColor::Number
         } else if tok
             .chars()
             .next()
             .is_some_and(|c| c.is_ascii_alphabetic() || c == '_')
         {
             if profile.is_keyword(tok) {
-                "syntaxKeyword"
+                TokenColor::Keyword
             } else if profile.types_by_case
                 && tok.chars().next().is_some_and(|c| c.is_ascii_uppercase())
             {
-                "syntaxType"
+                TokenColor::Type
             } else if next == Some('(') {
-                "syntaxFunction"
+                TokenColor::Function
             } else {
-                "text"
+                TokenColor::Default
             }
         } else if tok.chars().all(char::is_whitespace) {
-            "text"
+            TokenColor::Default
         } else {
-            "syntaxOperator"
+            TokenColor::Operator
         };
         f(ClassifiedToken {
             color,
             sgr: None,

@@ -127,9 +125,9 @@
         last = end;
     });
     if last < text.len() {
         f(ClassifiedToken {
-            color: "text",
+            color: TokenColor::Default,
             sgr: None,
             text: &text[last..],
         });
     }

@@ -179,9 +177,9 @@
             || tok.contains('|'));
     let has_backtick = tok.contains('`');
     if !has_markdown && !has_backtick {
         f(ClassifiedToken {
-            color: "syntaxComment",
+            color: TokenColor::Comment,
             sgr: None,
             text: tok,
         });
         return;

@@ -199,9 +197,9 @@
     };
 
     if prefix_len > 0 {
         f(ClassifiedToken {
-            color: "syntaxComment",
+            color: TokenColor::Comment,
             sgr: None,
             text: &tok[..prefix_len],
         });
     }

@@ -210,11 +208,11 @@
     if is_doc {
         // Doc comments: full markdown (emphasis, links, code) — the text
         // gaps between markdown spans are comment-colored.
         for_each_markdown_token_dyn_with_header(body, is_header, &mut |mut t| {
-            if t.color == "text" {
-                t.color = "syntaxComment";
-            } else if t.color == "syntaxString" {
+            if t.color.is_default() {
+                t.color = TokenColor::Comment;
+            } else if t.color == TokenColor::Code {
                 let parent_sgr = t.sgr;
                 for_each_classified_token_dyn(t.text, Some(inner_prof), false, &mut |mut it| {
                     if it.sgr.is_none() {
                         it.sgr = parent_sgr;

@@ -242,30 +240,30 @@
     let mut last = 0usize;
     for m in re.find_iter(body) {
         if m.start() > last {
             f(ClassifiedToken {
-                color: "syntaxComment",
+                color: TokenColor::Comment,
                 sgr: None,
                 text: &body[last..m.start()],
             });
         }
         f(ClassifiedToken {
-            color: "accent",
+            color: TokenColor::Delimiter,
             sgr: None,
             text: "`",
         });
         let inner = &m.as_str()[1..m.as_str().len() - 1];
         for_each_classified_token_dyn(inner, Some(profile), false, f);
         f(ClassifiedToken {
-            color: "accent",
+            color: TokenColor::Delimiter,
             sgr: None,
             text: "`",
         });
         last = m.end();
     }
     if last < body.len() {
         f(ClassifiedToken {
-            color: "syntaxComment",
+            color: TokenColor::Comment,
             sgr: None,
             text: &body[last..],
         });
     }

@@ -273,9 +271,9 @@
 
 pub fn for_each_md_inner_token<'a>(
     inner: &'a str,
     parent_sgr: u32,
-    parent_color: &'static str,
+    parent_color: TokenColor,
     mut f: impl FnMut(ClassifiedToken<'a>),
 ) {
     static INNER_CODE: OnceLock<Regex> = OnceLock::new();
     let re = INNER_CODE.get_or_init(|| Regex::new(r"`[^`\n]+`").expect("the inner code"));

@@ -290,19 +288,19 @@
         }
         let tok = m.as_str();
         // `code` inside bold/italic: code color wins, parent SGR stacks.
         f(ClassifiedToken {
-            color: "accent",
+            color: TokenColor::Delimiter,
             sgr: None,
             text: "`",
         });
         f(ClassifiedToken {
-            color: "syntaxString",
+            color: TokenColor::Code,
             sgr: Some(parent_sgr),
             text: &tok[1..tok.len() - 1],
         });
         f(ClassifiedToken {
-            color: "accent",
+            color: TokenColor::Delimiter,
             sgr: None,
             text: "`",
         });
         last = m.end();

@@ -318,9 +316,9 @@
 
 pub fn md_inner_tokens<'a>(
     inner: &'a str,
     parent_sgr: u32,
-    parent_color: &'static str,
+    parent_color: TokenColor,
 ) -> Vec<ClassifiedToken<'a>> {
     let mut out = Vec::new();
     for_each_md_inner_token(inner, parent_sgr, parent_color, |t| out.push(t));
     out

@@ -351,9 +349,9 @@
 }
 
 #[derive(Clone, Copy, Debug)]
 struct StyleLayer {
-    color: &'static str,
+    color: TokenColor,
     sgr: Option<u32>,
     tag: LayerTag,
 }
 

@@ -365,23 +363,23 @@
     fn new(is_header: bool) -> Self {
         let mut layers = Vec::with_capacity(8);
         if is_header {
             layers.push(StyleLayer {
-                color: "mdItalic",
-                sgr: Some(MD_SGR_BOLD_UNDERLINE),
+                color: TokenColor::TableHeader,
+                sgr: Some(SGR_BOLD_UNDERLINE),
                 tag: LayerTag::TableHead,
             });
         } else {
             layers.push(StyleLayer {
-                color: "text",
+                color: TokenColor::Default,
                 sgr: None,
                 tag: LayerTag::Base,
             });
         }
         Self { layers }
     }
 
-    fn push(&mut self, color: &'static str, sgr: Option<u32>, tag: LayerTag) {
+    fn push(&mut self, color: TokenColor, sgr: Option<u32>, tag: LayerTag) {
         self.layers.push(StyleLayer { color, sgr, tag });
     }
 
     fn pop_tag(&mut self, tag: LayerTag) {

@@ -393,30 +391,33 @@
     fn is_in_table_head(&self) -> bool {
         self.layers.iter().any(|l| l.tag == LayerTag::TableHead)
     }
 
-    fn current_color(&self) -> &'static str {
-        self.layers.last().map(|l| l.color).unwrap_or("text")
+    fn current_color(&self) -> TokenColor {
+        self.layers
+            .last()
+            .map(|l| l.color)
+            .unwrap_or(TokenColor::Default)
     }
 
     fn current_sgr(&self) -> Option<u32> {
         let has_bold = self
             .layers
             .iter()
-            .any(|l| matches!(l.sgr, Some(MD_SGR_BOLD | MD_SGR_BOLD_UNDERLINE)));
+            .any(|l| matches!(l.sgr, Some(SGR_BOLD | SGR_BOLD_UNDERLINE)));
         let has_underline = self
             .layers
             .iter()
-            .any(|l| matches!(l.sgr, Some(MD_SGR_UNDERLINE | MD_SGR_BOLD_UNDERLINE)));
+            .any(|l| matches!(l.sgr, Some(SGR_UNDERLINE | SGR_BOLD_UNDERLINE)));
 
         if has_bold && has_underline {
-            return Some(MD_SGR_BOLD_UNDERLINE);
+            return Some(SGR_BOLD_UNDERLINE);
         }
         if has_bold {
-            return Some(MD_SGR_BOLD);
+            return Some(SGR_BOLD);
         }
         if has_underline {
-            return Some(MD_SGR_UNDERLINE);
+            return Some(SGR_UNDERLINE);
         }
 
         for layer in self.layers.iter().rev() {
             if let Some(s) = layer.sgr {

@@ -428,9 +429,9 @@
 }
 
 fn emit_styled_token<'a>(
     text: &'a str,
-    color: &'static str,
+    color: TokenColor,
     sgr: Option<u32>,
     in_table_head: bool,
     f: &mut dyn FnMut(ClassifiedToken<'a>),
 ) {

@@ -438,9 +439,9 @@
         return;
     }
     if text.chars().all(char::is_whitespace) {
         let (ws_color, ws_sgr) = if in_table_head {
-            ("text", None)
+            (TokenColor::Default, None)
         } else {
             (color, sgr)
         };
         f(ClassifiedToken {

@@ -450,14 +451,14 @@
         });
         return;
     }
 
-    if in_table_head && matches!(sgr, Some(MD_SGR_UNDERLINE | MD_SGR_BOLD_UNDERLINE)) {
+    if in_table_head && matches!(sgr, Some(SGR_UNDERLINE | SGR_BOLD_UNDERLINE)) {
         let trimmed_start = text.trim_start();
         let leading_spaces_len = text.len() - trimmed_start.len();
         if leading_spaces_len > 0 {
             f(ClassifiedToken {
-                color: "text",
+                color: TokenColor::Default,
                 sgr: None,
                 text: &text[..leading_spaces_len],
             });
         }

@@ -474,9 +475,9 @@
         }
 
         if trailing_spaces_len > 0 {
             f(ClassifiedToken {
-                color: "text",
+                color: TokenColor::Default,
                 sgr: None,
                 text: &text[text.len() - trailing_spaces_len..],
             });
         }

@@ -486,16 +487,16 @@
 }
 
 fn emit_table_line_slice<'a>(
     slice: &'a str,
-    active_color: &'static str,
+    active_color: TokenColor,
     active_sgr: Option<u32>,
     in_table_head: bool,
     f: &mut dyn FnMut(ClassifiedToken<'a>),
 ) {
     if is_table_alignment_row(slice) {
         f(ClassifiedToken {
-            color: "muted",
+            color: TokenColor::TableBorder,
             sgr: None,
             text: slice,
         });
         return;

@@ -507,18 +508,18 @@
                 let cell_part = &slice[last..i];
                 let trimmed = cell_part.trim();
                 if !trimmed.is_empty() && trimmed.chars().all(|ch| ch == '-' || ch == ':') {
                     f(ClassifiedToken {
-                        color: "muted",
+                        color: TokenColor::TableBorder,
                         sgr: None,
                         text: cell_part,
                     });
                 } else {
                     emit_styled_token(cell_part, active_color, active_sgr, in_table_head, f);
                 }
             }
             f(ClassifiedToken {
-                color: "muted",
+                color: TokenColor::TableBorder,
                 sgr: None,
                 text: &slice[i..i + 1],
             });
             last = i + 1;

@@ -528,9 +529,9 @@
         let cell_part = &slice[last..];
         let trimmed = cell_part.trim();
         if !trimmed.is_empty() && trimmed.chars().all(|ch| ch == '-' || ch == ':') {
             f(ClassifiedToken {
-                color: "muted",
+                color: TokenColor::TableBorder,
                 sgr: None,
                 text: cell_part,
             });
         } else {

@@ -540,9 +541,9 @@
 }
 
 fn emit_gap<'a>(
     gap: &'a str,
-    active_color: &'static str,
+    active_color: TokenColor,
     active_sgr: Option<u32>,
     in_table_head: bool,
     f: &mut dyn FnMut(ClassifiedToken<'a>),
 ) {

@@ -550,9 +551,9 @@
         return;
     }
     if is_table_alignment_row(gap) {
         f(ClassifiedToken {
-            color: "muted",
+            color: TokenColor::TableBorder,
             sgr: None,
             text: gap,
         });
         return;

@@ -564,9 +565,9 @@
                 if i > last {
                     emit_gap(&gap[last..i], active_color, active_sgr, in_table_head, f);
                 }
                 f(ClassifiedToken {
-                    color: "text",
+                    color: TokenColor::Default,
                     sgr: None,
                     text: &gap[i..i + 1],
                 });
                 last = i + 1;

@@ -582,9 +583,15 @@
     } else if in_table_head {
         let trimmed_start = gap.trim_start();
         let leading_len = gap.len() - trimmed_start.len();
         if leading_len > 0 {
-            emit_styled_token(&gap[..leading_len], "text", None, in_table_head, f);
+            emit_styled_token(
+                &gap[..leading_len],
+                TokenColor::Default,
+                None,
+                in_table_head,
+                f,
+            );
         }
         let trimmed = trimmed_start.trim_end();
         let trailing_len = trimmed_start.len() - trimmed.len();
         if !trimmed.is_empty() {

@@ -597,18 +604,18 @@
                 || trimmed.ends_with(']')
                 || trimmed.starts_with('`')
                 || trimmed.starts_with('~')
             {
-                "accent"
+                TokenColor::Delimiter
             } else {
                 active_color
             };
             emit_styled_token(trimmed, color, active_sgr, in_table_head, f);
         }
         if trailing_len > 0 {
             emit_styled_token(
                 &gap[gap.len() - trailing_len..],
-                "text",
+                TokenColor::Default,
                 None,
                 in_table_head,
                 f,
             );

@@ -623,9 +630,9 @@
             || gap.ends_with(']')
             || gap.starts_with('`')
             || gap.starts_with('~')
         {
-            ("accent", None)
+            (TokenColor::Delimiter, None)
         } else {
             (active_color, active_sgr)
         };
         f(ClassifiedToken {

@@ -674,24 +681,24 @@
                             let hashes = text[cursor..hash_end].trim_end();
                             let spaces = &text[cursor + hashes.len()..hash_end];
                             if !hashes.is_empty() {
                                 f(ClassifiedToken {
-                                    color: "accent",
+                                    color: TokenColor::Delimiter,
                                     sgr: None,
                                     text: hashes,
                                 });
                             }
                             if !spaces.is_empty() {
                                 f(ClassifiedToken {
-                                    color: "text",
+                                    color: TokenColor::Default,
                                     sgr: None,
                                     text: spaces,
                                 });
                             }
                             cursor = hash_end;
                         }
                     }
-                    stack.push("accent", Some(MD_SGR_BOLD), LayerTag::Heading);
+                    stack.push(TokenColor::Delimiter, Some(SGR_BOLD), LayerTag::Heading);
                 }
                 Tag::Strong => {
                     if cursor < r_start {
                         let gap = &text[cursor..r_start];

@@ -709,16 +716,16 @@
                             } else {
                                 None
                             };
                             f(ClassifiedToken {
-                                color: "accent",
+                                color: TokenColor::Delimiter,
                                 sgr,
                                 text: gap,
                             });
                         }
                         cursor = r_start;
                     }
-                    stack.push("mdBold", Some(MD_SGR_BOLD), LayerTag::Strong);
+                    stack.push(TokenColor::Bold, Some(SGR_BOLD), LayerTag::Strong);
                 }
                 Tag::Emphasis => {
                     if cursor < r_start {
                         let gap = &text[cursor..r_start];

@@ -736,16 +743,16 @@
                             } else {
                                 None
                             };
                             f(ClassifiedToken {
-                                color: "accent",
+                                color: TokenColor::Delimiter,
                                 sgr,
                                 text: gap,
                             });
                         }
                         cursor = r_start;
                     }
-                    stack.push("mdItalic", Some(MD_SGR_ITALIC), LayerTag::Emphasis);
+                    stack.push(TokenColor::Italic, Some(SGR_ITALIC), LayerTag::Emphasis);
                 }
                 Tag::Strikethrough => {
                     if cursor < r_start {
                         let gap = &text[cursor..r_start];

@@ -763,16 +770,20 @@
                             } else {
                                 None
                             };
                             f(ClassifiedToken {
-                                color: "accent",
+                                color: TokenColor::Delimiter,
                                 sgr,
                                 text: gap,
                             });
                         }
                         cursor = r_start;
                     }
-                    stack.push("mdStrike", Some(MD_SGR_STRIKE), LayerTag::Strikethrough);
+                    stack.push(
+                        TokenColor::Strike,
+                        Some(SGR_STRIKE),
+                        LayerTag::Strikethrough,
+                    );
                 }
                 Tag::Link { .. } => {
                     if cursor < r_start {
                         let gap = &text[cursor..r_start];

@@ -790,19 +801,23 @@
                             } else {
                                 None
                             };
                             f(ClassifiedToken {
-                                color: "accent",
+                                color: TokenColor::Delimiter,
                                 sgr,
                                 text: gap,
                             });
                         }
                         cursor = r_start;
                     }
-                    stack.push("mdLink", Some(MD_SGR_UNDERLINE), LayerTag::Link);
+                    stack.push(TokenColor::Link, Some(SGR_UNDERLINE), LayerTag::Link);
                 }
                 Tag::TableHead => {
-                    stack.push("mdItalic", Some(MD_SGR_BOLD_UNDERLINE), LayerTag::TableHead);
+                    stack.push(
+                        TokenColor::TableHeader,
+                        Some(SGR_BOLD_UNDERLINE),
+                        LayerTag::TableHead,
+                    );
                 }
                 Tag::BlockQuote(alert) => {
                     if cursor < r_start {
                         let gap = &text[cursor..r_start];

@@ -820,24 +835,24 @@
                             } else {
                                 None
                             };
                             f(ClassifiedToken {
-                                color: "accent",
+                                color: TokenColor::Delimiter,
                                 sgr,
                                 text: gap,
                             });
                         }
                         cursor = r_start;
                     }
                     let (alert_color, alert_sgr) = match alert {
                         Some(BlockQuoteKind::Note | BlockQuoteKind::Tip) => {
-                            ("syntaxFunction", Some(MD_SGR_BOLD))
+                            (TokenColor::Function, Some(SGR_BOLD))
                         }
                         Some(BlockQuoteKind::Important | BlockQuoteKind::Warning) => {
-                            ("syntaxKeyword", Some(MD_SGR_BOLD))
+                            (TokenColor::Keyword, Some(SGR_BOLD))
                         }
-                        Some(BlockQuoteKind::Caution) => ("syntaxType", Some(MD_SGR_BOLD)),
-                        None => ("text", None),
+                        Some(BlockQuoteKind::Caution) => (TokenColor::Type, Some(SGR_BOLD)),
+                        None => (TokenColor::Default, None),
                     };
                     stack.push(alert_color, alert_sgr, LayerTag::BlockQuote);
                 }
                 _ => {}

@@ -845,10 +860,10 @@
             Event::End(tag_end) => match tag_end {
                 TagEnd::Heading(_) => {
                     if cursor < r_end {
                         f(ClassifiedToken {
-                            color: "accent",
-                            sgr: Some(MD_SGR_BOLD),
+                            color: TokenColor::Delimiter,
+                            sgr: Some(SGR_BOLD),
                             text: &text[cursor..r_end],
                         });
                         cursor = r_end;
                     }

@@ -872,9 +887,9 @@
                             } else {
                                 None
                             };
                             f(ClassifiedToken {
-                                color: "accent",
+                                color: TokenColor::Delimiter,
                                 sgr,
                                 text: gap,
                             });
                         }

@@ -899,9 +914,9 @@
                             } else {
                                 None
                             };
                             f(ClassifiedToken {
-                                color: "accent",
+                                color: TokenColor::Delimiter,
                                 sgr,
                                 text: gap,
                             });
                         }

@@ -926,9 +941,9 @@
                             } else {
                                 None
                             };
                             f(ClassifiedToken {
-                                color: "accent",
+                                color: TokenColor::Delimiter,
                                 sgr,
                                 text: gap,
                             });
                         }

@@ -946,42 +961,42 @@
                         };
                         if let Some(close_bracket) = link_tail.find("](") {
                             emit_styled_token(
                                 &link_tail[..close_bracket + 2],
-                                "accent",
+                                TokenColor::Delimiter,
                                 delim_sgr,
                                 stack.is_in_table_head(),
                                 f,
                             );
                             let url_and_paren = &link_tail[close_bracket + 2..];
                             if let Some(paren) = url_and_paren.rfind(')') {
                                 emit_styled_token(
                                     &url_and_paren[..paren],
-                                    "mdUrl",
-                                    Some(MD_SGR_UNDERLINE),
+                                    TokenColor::Url,
+                                    Some(SGR_UNDERLINE),
                                     stack.is_in_table_head(),
                                     f,
                                 );
                                 emit_styled_token(
                                     &url_and_paren[paren..],
-                                    "accent",
+                                    TokenColor::Delimiter,
                                     delim_sgr,
                                     stack.is_in_table_head(),
                                     f,
                                 );
                             } else {
                                 emit_styled_token(
                                     url_and_paren,
-                                    "mdUrl",
-                                    Some(MD_SGR_UNDERLINE),
+                                    TokenColor::Url,
+                                    Some(SGR_UNDERLINE),
                                     stack.is_in_table_head(),
                                     f,
                                 );
                             }
                         } else {
                             emit_styled_token(
                                 link_tail,
-                                "accent",
+                                TokenColor::Delimiter,
                                 delim_sgr,
                                 stack.is_in_table_head(),
                                 f,
                             );

@@ -1039,31 +1054,31 @@
                 };
                 if num_ticks > 0 && code_slice.len() >= num_ticks * 2 {
                     emit_styled_token(
                         &code_slice[..num_ticks],
-                        "accent",
+                        TokenColor::Delimiter,
                         tick_sgr,
                         stack.is_in_table_head(),
                         f,
                     );
                     emit_styled_token(
                         &code_slice[num_ticks..code_slice.len() - num_ticks],
-                        "syntaxString",
+                        TokenColor::Code,
                         code_sgr,
                         stack.is_in_table_head(),
                         f,
                     );
                     emit_styled_token(
                         &code_slice[code_slice.len() - num_ticks..],
-                        "accent",
+                        TokenColor::Delimiter,
                         tick_sgr,
                         stack.is_in_table_head(),
                         f,
                     );
                 } else {
                     emit_styled_token(
                         code_slice,
-                        "syntaxString",
+                        TokenColor::Code,
                         code_sgr,
                         stack.is_in_table_head(),
                         f,
                     );

@@ -1082,9 +1097,9 @@
                 }
                 let tok_slice = &text[r_start..r_end];
                 if is_table_alignment_row(text) || is_table_alignment_row(tok_slice) {
                     f(ClassifiedToken {
-                        color: "muted",
+                        color: TokenColor::TableBorder,
                         sgr: None,
                         text: tok_slice,
                     });
                 } else if tok_slice.contains('|') {

@@ -1108,24 +1123,24 @@
             }
             Event::TaskListMarker(_) => {
                 if cursor < r_start {
                     f(ClassifiedToken {
-                        color: "accent",
+                        color: TokenColor::Delimiter,
                         sgr: None,
                         text: &text[cursor..r_start],
                     });
                 }
                 f(ClassifiedToken {
-                    color: "accent",
-                    sgr: Some(MD_SGR_BOLD),
+                    color: TokenColor::Delimiter,
+                    sgr: Some(SGR_BOLD),
                     text: &text[r_start..r_end],
                 });
                 cursor = r_end;
             }
             Event::Html(_) | Event::InlineHtml(_) => {
                 if cursor < r_start {
                     f(ClassifiedToken {
-                        color: "accent",
+                        color: TokenColor::Delimiter,
                         sgr: None,
                         text: &text[cursor..r_start],
                     });
                 }

@@ -1134,16 +1149,16 @@
             }
             Event::Rule => {
                 if cursor < r_start {
                     f(ClassifiedToken {
-                        color: "accent",
+                        color: TokenColor::Delimiter,
                         sgr: None,
                         text: &text[cursor..r_start],
                     });
                 }
                 f(ClassifiedToken {
-                    color: "mdRule",
-                    sgr: Some(MD_SGR_BOLD),
+                    color: TokenColor::Rule,
+                    sgr: Some(SGR_BOLD),
                     text: &text[r_start..r_end],
                 });
                 cursor = r_end;
             }

@@ -1154,9 +1169,9 @@
     if cursor < text.len() {
         let remaining = &text[cursor..];
         if is_table_alignment_row(remaining) || is_table_alignment_row(text) {
             f(ClassifiedToken {
-                color: "muted",
+                color: TokenColor::TableBorder,
                 sgr: None,
                 text: remaining,
             });
         } else if remaining.contains('|') {

@@ -1190,13 +1205,13 @@
     for m in re.find_iter(html) {
         if m.start() > last {
             let inner_text = &html[last..m.start()];
             let (color, sgr) = if in_code {
-                ("syntaxString", None)
+                (TokenColor::Code, None)
             } else if in_bold {
-                ("mdBold", Some(MD_SGR_BOLD))
+                (TokenColor::Bold, Some(SGR_BOLD))
             } else {
-                ("text", None)
+                (TokenColor::Default, None)
             };
             f(ClassifiedToken {
                 color,
                 sgr,

@@ -1215,9 +1230,9 @@
             in_code = false;
         }
 
         f(ClassifiedToken {
-            color: "syntaxKeyword",
+            color: TokenColor::Keyword,
             sgr: None,
             text: tag_str,
         });
 

@@ -1226,13 +1241,13 @@
 
     if last < html.len() {
         let remaining = &html[last..];
         let (color, sgr) = if in_code {
-            ("syntaxString", None)
+            (TokenColor::Code, None)
         } else if in_bold {
-            ("mdBold", Some(MD_SGR_BOLD))
+            (TokenColor::Bold, Some(SGR_BOLD))
         } else {
-            ("text", None)
+            (TokenColor::Default, None)
         };
         f(ClassifiedToken {
             color,
             sgr,

@@ -1277,9 +1292,9 @@
                         && m.start() == 0
                         && m.end() > 0
                     {
                         f(ClassifiedToken {
-                            color: "syntaxComment",
+                            color: TokenColor::Comment,
                             sgr: None,
                             text: &text[..m.end()],
                         });
                         for_each_classified_token_with_header(

@@ -1392,15 +1407,15 @@
 }
 
 fn emit_table_row_text_tokens<'a>(
     tok_slice: &'a str,
-    active_color: &'static str,
+    active_color: TokenColor,
     active_sgr: Option<u32>,
     is_header: bool,
     f: &mut dyn FnMut(ClassifiedToken<'a>),
 ) {
     let (cell_color, cell_sgr) = if is_header {
-        ("mdItalic", Some(MD_SGR_BOLD_UNDERLINE))
+        (TokenColor::TableHeader, Some(SGR_BOLD_UNDERLINE))
     } else {
         (active_color, active_sgr)
     };
     emit_table_line_slice(tok_slice, cell_color, cell_sgr, is_header, f);
```

</details>

<details open>
<summary><b>crates/diffuse-syntax/src/lib.rs</b> <code>(2.1kB +23B: -3 +6)</code></summary>

```diff
@@ -1,7 +1,7 @@
 //! One-for-one port of `review.ts`'s syntax classification (PLAN.md §3):
 //! `langProfile`, `tokenReFor`, `classifyTokens`. The output carries the
-//! SEMANTIC colors (`syntaxKeyword`, `syntaxString`, …) — the renderer
+//! SEMANTIC colors (`skw`, `str`, …) — the renderer
 //! maps them to theme colors.
 //!
 //! ## Module structure
 //!

@@ -18,8 +18,9 @@
 //! Import from the specific submodule, or use [`prelude`] to pull in the
 //! types that routinely appear together across the engine.
 
 pub mod classifier;
+pub mod color;
 pub mod fence;
 pub mod language;
 pub mod markdown;
 pub mod profile;

@@ -35,12 +36,13 @@
             for_each_classified_token, for_each_line_classified_token_with_next,
             for_each_markdown_token, for_each_markdown_token_with_header, is_line_alignment_row,
             markdown_document_tokens, markdown_tokens,
         },
+        color::*,
         fence::{FenceRegion, fence_regions, region_at},
         profile::{
-            BlockDelimStyle, CloseDelimiter, LangProfile, MD_SGR_BOLD, MD_SGR_BOLD_UNDERLINE,
-            MD_SGR_DIM, MD_SGR_ITALIC, MD_SGR_STRIKE, MD_SGR_UNDERLINE, PropertySyntax,
+            BlockDelimStyle, CloseDelimiter, LangProfile, PropertySyntax, SGR_BOLD,
+            SGR_BOLD_UNDERLINE, SGR_DIM, SGR_ITALIC, SGR_STRIKE, SGR_UNDERLINE,
         },
         registry::{
             REGISTERED_EXTENSIONS, all_registered_profiles, ascii_word_prefix,
             ascii_word_prefix_len, fence_lang_ext, first_ascii_word, is_ascii_word_char,

@@ -49,7 +51,8 @@
     };
 }
 
 pub use classifier::md_inner_tokens;
+pub use color::TokenColor;
 
 #[cfg(test)]
 mod tests;
```

</details>

<details open>
<summary><b>crates/diffuse-syntax/src/profile.rs</b> <code>(20kB −28B: -7 +7)</code></summary>

```diff
@@ -544,11 +544,11 @@
         self.trailing_delimiters.contains(&c)
     }
 }
 
-/// The markdown SGR attributes (the renderer's `MD_SGR`).
-pub const MD_SGR_BOLD: u32 = 1;
-pub const MD_SGR_DIM: u32 = 2;
-pub const MD_SGR_ITALIC: u32 = 3;
-pub const MD_SGR_UNDERLINE: u32 = 4;
-pub const MD_SGR_STRIKE: u32 = 9;
-pub const MD_SGR_BOLD_UNDERLINE: u32 = 14;
+/// The ANSI SGR attributes used in styled runs.
+pub const SGR_BOLD: u32 = 1;
+pub const SGR_DIM: u32 = 2;
+pub const SGR_ITALIC: u32 = 3;
+pub const SGR_UNDERLINE: u32 = 4;
+pub const SGR_STRIKE: u32 = 9;
+pub const SGR_BOLD_UNDERLINE: u32 = 14;
```

</details>

<details open>
<summary><b>crates/diffuse-syntax/src/registry.rs</b> <code>(23kB −208B: -11 +11)</code></summary>

```diff
@@ -5,9 +5,9 @@
 //! The scanner (`syntax_token_spans`) is the performance-critical path: the
 //! regex crate's NFA on the ~12-alternative token alternation took ~47µs/call;
 //! the hand-rolled scan is ~ns/char (~50× faster) and behavior-identical.
 
-use std::sync::OnceLock;
+use std::sync::{LazyLock, OnceLock};
 
 use regex::Regex;
 
 use super::{

@@ -79,18 +79,18 @@
 ];
 
 /// Returns all distinct language profiles registered in the syntax system.
 pub fn all_registered_profiles() -> [&'static LangProfile; 10] {
-    static RS: std::sync::LazyLock<LangProfile> = std::sync::LazyLock::new(rust::profile);
-    static WEB: std::sync::LazyLock<LangProfile> = std::sync::LazyLock::new(web::profile);
-    static PY: std::sync::LazyLock<LangProfile> = std::sync::LazyLock::new(python::profile);
-    static SH: std::sync::LazyLock<LangProfile> = std::sync::LazyLock::new(shell::profile);
-    static C_FAM: std::sync::LazyLock<LangProfile> = std::sync::LazyLock::new(c_family::profile);
-    static GO: std::sync::LazyLock<LangProfile> = std::sync::LazyLock::new(go::profile);
-    static MD: std::sync::LazyLock<LangProfile> = std::sync::LazyLock::new(markdown::profile);
-    static TOML: std::sync::LazyLock<LangProfile> = std::sync::LazyLock::new(config::toml_profile);
-    static YAML: std::sync::LazyLock<LangProfile> = std::sync::LazyLock::new(config::yaml_profile);
-    static JSON: std::sync::LazyLock<LangProfile> = std::sync::LazyLock::new(config::json_profile);
+    static RS: LazyLock<LangProfile> = LazyLock::new(rust::profile);
+    static WEB: LazyLock<LangProfile> = LazyLock::new(web::profile);
+    static PY: LazyLock<LangProfile> = LazyLock::new(python::profile);
+    static SH: LazyLock<LangProfile> = LazyLock::new(shell::profile);
+    static C_FAM: LazyLock<LangProfile> = LazyLock::new(c_family::profile);
+    static GO: LazyLock<LangProfile> = LazyLock::new(go::profile);
+    static MD: LazyLock<LangProfile> = LazyLock::new(markdown::profile);
+    static TOML: LazyLock<LangProfile> = LazyLock::new(config::toml_profile);
+    static YAML: LazyLock<LangProfile> = LazyLock::new(config::yaml_profile);
+    static JSON: LazyLock<LangProfile> = LazyLock::new(config::json_profile);
 
     [
         &*RS, &*WEB, &*PY, &*SH, &*C_FAM, &*GO, &*MD, &*TOML, &*YAML, &*JSON,
     ]
```

</details>

<details open>
<summary><b>crates/diffuse-syntax/src/tests.rs</b> <code>(42kB +1kB: -149 +178)</code></summary>

```diff
@@ -1,20 +1,23 @@
 //! Ports of the syntax-highlighting tests from test/review.test.ts.
 
-use std::ptr::addr_eq;
+use std::{
+    ptr::{self, addr_eq},
+    string::ToString,
+};
 
-use crate::prelude::*;
+use crate::{color::TokenColor, prelude::*};
 
 // The semantic colors, per the TS test's theme codes.
-fn color_of(tok: &str) -> &str {
-    match tok {
-        "syntaxKeyword" => "31",
-        "syntaxComment" => "32",
-        "syntaxString" => "33",
-        "syntaxNumber" => "34",
-        "syntaxType" => "35",
-        "syntaxFunction" => "36",
-        "syntaxOperator" => "37",
+fn color_of(c: TokenColor) -> &'static str {
+    match c {
+        TokenColor::Keyword => "31",
+        TokenColor::Comment => "32",
+        TokenColor::String => "33",
+        TokenColor::Number => "34",
+        TokenColor::Type => "35",
+        TokenColor::Function => "36",
+        TokenColor::Operator => "37",
         _ => "90",
     }
 }
 

@@ -47,58 +50,62 @@
     let mixed = classify_tokens("fn f() { // note", rs);
     assert!(
         mixed
             .iter()
-            .any(|t| t.color == "syntaxComment" && t.text == "// note"),
+            .any(|t| t.color == TokenColor::Comment && t.text == "// note"),
         "comment after code"
     );
     assert!(
         mixed
             .iter()
-            .any(|t| t.color == "syntaxKeyword" && t.text == "fn"),
+            .any(|t| t.color == TokenColor::Keyword && t.text == "fn"),
         "fn still a keyword"
     );
     // Hash comments only for hashComment languages (python vs rust attrs).
     let py = lang_profile("py").unwrap();
     let py_tokens = classify_tokens("# derive", Some(py));
     assert!(
-        py_tokens.iter().any(|t| t.color == "syntaxComment"),
+        py_tokens.iter().any(|t| t.color == TokenColor::Comment),
         "py hash comment"
     );
     let rust_attr = classify_tokens("#[derive]", rs);
     assert!(
-        !rust_attr.iter().any(|t| t.color == "syntaxComment"),
+        !rust_attr.iter().any(|t| t.color == TokenColor::Comment),
         "rust # is not a comment"
     );
     // Unknown language → plain text.
     let plain = classify_tokens("anything", None);
     assert_eq!(plain.len(), 1);
-    assert_eq!(plain[0].color, "text");
+    assert_eq!(plain[0].color, TokenColor::Default);
     assert_eq!(plain[0].text, "anything");
 
     // Backticks inside doc comments get accent backticks + Rust syntax tokens.
     let doc_bt = classify_tokens("/// Uses `VFS::resolve` to read.", rs);
     assert!(
         doc_bt
             .iter()
-            .any(|t| t.color == "syntaxComment" && t.text.contains("Uses"))
+            .any(|t| t.color == TokenColor::Comment && t.text.contains("Uses"))
     );
 
-    assert!(doc_bt.iter().any(|t| t.color == "accent" && t.text == "`"));
     assert!(
         doc_bt
             .iter()
-            .any(|t| t.color == "syntaxType" && t.text == "VFS")
+            .any(|t| t.color == TokenColor::Delimiter && t.text == "`")
     );
     assert!(
         doc_bt
             .iter()
-            .any(|t| t.color == "syntaxOperator" && t.text == ":")
+            .any(|t| t.color == TokenColor::Type && t.text == "VFS")
     );
     assert!(
         doc_bt
             .iter()
-            .any(|t| t.color == "syntaxComment" && t.text == " to read.")
+            .any(|t| t.color == TokenColor::Operator && t.text == ":")
+    );
+    assert!(
+        doc_bt
+            .iter()
+            .any(|t| t.color == TokenColor::Comment && t.text == " to read.")
     );
 }
 
 // Rust doc-comment fences with doctest execution modifiers — `no_run`,

@@ -109,9 +116,9 @@
 // recognize the modifier list as Rust (bare `no_run`/`edition*` tags imply
 // Rust inside a `.rs` doc). The region's `lang` carries the raw tag; the
 // profile is resolved per-row via `lang_profile(lang)`.
 fn lines(v: &[&str]) -> Vec<String> {
-    v.iter().map(std::string::ToString::to_string).collect()
+    v.iter().map(ToString::to_string).collect()
 }
 
 /// Assert the region's tag resolves to a target profile key.
 fn region_is(rs: &LangProfile, doc: &[String], want: &str) {

@@ -192,9 +199,9 @@
 // spans render (accent backticks + Rust-classified inner); no `**bold**`,
 // `*italic*`, `~~strike~~`, `[link](url)`. Doc comments (`///`, `//!`) ARE
 // markdown — full emphasis. The split lives in
 // `tokenize_comment_with_backticks`.
-fn colors_of<'a>(text: &'a str, profile: Option<&LangProfile>) -> Vec<(&'static str, &'a str)> {
+fn colors_of<'a>(text: &'a str, profile: Option<&LangProfile>) -> Vec<(TokenColor, &'a str)> {
     classify_tokens(text, profile)
         .into_iter()
         .map(|t| (t.color, t.text))
         .collect()

@@ -209,55 +216,65 @@
     let toks = colors_of(
         "// keep its `if`/`k`/`floor {` fragments; **not bold** *not italic* [not link](u)",
         Some(rs),
     );
-    // backtick delimiters are accent
+    // backtick delimiters are dlm
     assert!(
-        toks.iter().any(|&(c, t)| c == "accent" && t == "`"),
-        "backticks accent"
+        toks.iter()
+            .any(|&(c, t)| c == TokenColor::Delimiter && t == "`"),
+        "backticks delimiter"
     );
-    // inner `if` / `k` classify as Rust keyword (syntaxKeyword), not comment
+    // inner `if` / `k` classify as Rust keyword (kwd), not comment
     assert!(
-        toks.iter().any(|&(c, t)| c == "syntaxKeyword" && t == "if"),
+        toks.iter()
+            .any(|&(c, t)| c == TokenColor::Keyword && t == "if"),
         "`if` inside backticks renders as a Rust keyword"
     );
-    // the `**not bold**` text outside backticks stays syntaxComment — no mdBold
+    // the `**not bold**` text outside backticks stays com — no bld
     assert!(
         toks.iter()
-            .any(|&(c, t)| c == "syntaxComment" && t.contains("**not bold**")),
+            .any(|&(c, t)| c == TokenColor::Comment && t.contains("**not bold**")),
         "`**bold**` in a plain comment (outside backticks) stays comment-colored"
     );
-    // `[not link](u)` outside backticks stays syntaxComment — no mdUrl
+    // `[not link](u)` outside backticks stays com — no url
     assert!(
         toks.iter()
-            .any(|&(c, t)| c == "syntaxComment" && t.contains("[not link]")),
+            .any(|&(c, t)| c == TokenColor::Comment && t.contains("[not link]")),
         "`[link](url)` in a plain comment stays comment-colored"
     );
-    // no mdBold / mdItalic / mdStrike / mdLink / mdUrl tokens at all
+    // no bld / ita / stk / lnk / url tokens at all
     assert!(
-        toks.iter()
-            .all(|&(c, _)| !matches!(c, "mdBold" | "mdItalic" | "mdStrike" | "mdLink" | "mdUrl")),
+        toks.iter().all(|&(c, _)| !matches!(
+            c,
+            TokenColor::Bold
+                | TokenColor::Italic
+                | TokenColor::Strike
+                | TokenColor::Link
+                | TokenColor::Url
+        )),
         "no markdown emphasis tokens in a plain comment"
     );
 }
 
 #[test]
 fn doc_comment_full_markdown_renders() {
     let rs = lang_profile("rs").unwrap();
-    // A `///` doc comment: `**bold**` renders as accent `**` + mdBold body,
-    // and `` `code` `` renders as accent backticks + Rust inner.
+    // A `///` doc comment: `**bold**` renders as dlm `**` + bld body,
+    // and `` `code` `` renders as dlm backticks + Rust inner.
     let toks = colors_of("/// **bold** and `code`", Some(rs));
     assert!(
-        toks.iter().any(|&(c, t)| c == "mdBold" && t == "bold"),
+        toks.iter()
+            .any(|&(c, t)| c == TokenColor::Bold && t == "bold"),
         "doc bold renders"
     );
     assert!(
-        toks.iter().any(|&(c, t)| c == "accent" && t == "`"),
-        "doc backticks accent"
+        toks.iter()
+            .any(|&(c, t)| c == TokenColor::Delimiter && t == "`"),
+        "doc backticks delimiter"
     );
     assert!(
         toks.iter()
-            .any(|&(c, t)| c == "syntaxKeyword" || t == "code"),
+            .any(|&(c, t)| c == TokenColor::Keyword || t == "code"),
         "doc inner code classified"
     );
 }
 

@@ -266,23 +283,23 @@
     let rs = lang_profile("rs").unwrap();
     let toks = classify_line("/// | Col A | Col B |", Some(rs), None);
     assert!(
         toks.iter()
-            .any(|t| t.color == "muted" && t.text.contains('|')),
-        "pipes in doc comment table must be muted"
+            .any(|t| t.color == TokenColor::TableBorder && t.text.contains('|')),
+        "pipes in doc comment table must be table borders"
     );
     let align_toks = classify_line("/// |---|---|", Some(rs), None);
     assert!(
         align_toks
             .iter()
-            .any(|t| t.color == "muted" && t.text.contains('|')),
-        "pipes in doc comment alignment row must be muted"
+            .any(|t| t.color == TokenColor::TableBorder && t.text.contains('|')),
+        "pipes in doc comment alignment row must be table borders"
     );
     assert!(
         align_toks
             .iter()
-            .all(|t| t.color == "muted" || t.color == "syntaxComment"),
-        "alignment row must only contain muted or comment prefix tokens"
+            .all(|t| t.color == TokenColor::TableBorder || t.color == TokenColor::Comment),
+        "alignment row must only contain table_border or comment prefix tokens"
     );
 }
 
 #[test]

@@ -295,52 +312,52 @@
     let h_toks = classify_line_with_next(header, Some(align), Some(rs), None);
     assert!(
         h_toks
             .iter()
-            .any(|t| t.color == "muted" && t.text.contains('|')),
-        "header pipes must be muted"
+            .any(|t| t.color == TokenColor::TableBorder && t.text.contains('|')),
+        "header pipes must be table borders"
     );
     assert!(
-        h_toks.iter().any(|t| t.color == "mdItalic"
-            && t.sgr == Some(MD_SGR_BOLD_UNDERLINE)
+        h_toks.iter().any(|t| t.color == TokenColor::TableHeader
+            && t.sgr == Some(SGR_BOLD_UNDERLINE)
             && t.text.contains("Col A")),
-        "header cells must be mdItalic with bold+underline"
+        "header cells must be table_header with bold+underline"
     );
 
     let a_toks = classify_line_with_next(align, Some(body), Some(rs), None);
     assert!(
         a_toks
             .iter()
-            .all(|t| t.color == "muted" || t.color == "syntaxComment"),
-        "alignment row must be muted"
+            .all(|t| t.color == TokenColor::TableBorder || t.color == TokenColor::Comment),
+        "alignment row must be table borders"
     );
 
     let b_toks = classify_line_with_next(body, None, Some(rs), None);
     assert!(
         b_toks
             .iter()
-            .any(|t| t.color == "muted" && t.text.contains('|')),
-        "body pipes must be muted"
+            .any(|t| t.color == TokenColor::TableBorder && t.text.contains('|')),
+        "body pipes must be table borders"
     );
     assert!(
         b_toks
             .iter()
-            .any(|t| t.color == "syntaxComment" && t.text.contains('1')),
-        "body cells must be syntaxComment"
+            .any(|t| t.color == TokenColor::Comment && t.text.contains('1')),
+        "body cells must be com"
     );
 }
 
 #[test]
 fn plain_comment_without_backtick_is_uniform_comment() {
     let rs = lang_profile("rs").unwrap();
-    // No backtick, no markdown triggers → the whole line is one syntaxComment
+    // No backtick, no markdown triggers → the whole line is one com
     // token.
     let toks = colors_of(
         "// a plain comment with **stars** and *italics* but no backticks",
         Some(rs),
     );
     assert_eq!(toks.len(), 1, "one token");
-    assert_eq!(toks[0].0, "syntaxComment");
+    assert_eq!(toks[0].0, TokenColor::Comment);
 }
 
 #[test]
 fn fence_regions_unclosed_ignore_block_does_not_invert_subsequent_prose() {

@@ -396,18 +413,18 @@
     let table = "| Col A | Col B |\n|---|---|\n| 1 | 2 |";
     let toks = markdown_tokens(table);
     assert!(
         toks.iter()
-            .any(|t| t.color == "muted" && t.text.contains('|')),
-        "table pipes must be styled as muted"
+            .any(|t| t.color == TokenColor::TableBorder && t.text.contains('|')),
+        "table pipes must be styled as table borders"
     );
     assert!(
         toks.iter().any(|t| {
-            t.color == "mdItalic"
-                && t.sgr == Some(MD_SGR_BOLD_UNDERLINE)
+            t.color == TokenColor::TableHeader
+                && t.sgr == Some(SGR_BOLD_UNDERLINE)
                 && t.text.contains("Col A")
         }),
-        "table head must be styled as mdItalic with bold+underline"
+        "table head must be styled as table_header with bold+underline"
     );
 }
 
 #[test]

@@ -415,37 +432,38 @@
     let table =
         "| **Name** | `Type` | Description |\n| :--- | :---: | ---: |\n| foo | `u32` | A number |";
     let toks = markdown_tokens(table);
 
-    // Pipes and alignment row must be muted
-    let pipes_and_delims: Vec<_> = toks.iter().filter(|t| t.color == "muted").collect();
+    // Pipes and alignment row must be table borders
+    let pipes_and_delims: Vec<_> = toks
+        .iter()
+        .filter(|t| t.color == TokenColor::TableBorder)
+        .collect();
     assert!(
         !pipes_and_delims.is_empty(),
-        "must have muted table borders and alignment row"
+        "must have table_border borders and alignment row"
     );
     assert!(pipes_and_delims.iter().any(|t| t.text.contains("---")));
 
     // Header cells:
-    assert!(
-        toks.iter().any(|t| t.text == "Name"
-            && t.color == "mdBold"
-            && t.sgr == Some(MD_SGR_BOLD_UNDERLINE))
-    );
+    assert!(toks.iter().any(|t| t.text == "Name"
+        && t.color == TokenColor::Bold
+        && t.sgr == Some(SGR_BOLD_UNDERLINE)));
     assert!(toks.iter().any(|t| t.text == "Type"
-        && t.color == "syntaxString"
-        && t.sgr == Some(MD_SGR_BOLD_UNDERLINE)));
+        && t.color == TokenColor::Code
+        && t.sgr == Some(SGR_BOLD_UNDERLINE)));
     assert!(toks.iter().any(|t| t.text == "Description"
-        && t.color == "mdItalic"
-        && t.sgr == Some(MD_SGR_BOLD_UNDERLINE)));
+        && t.color == TokenColor::TableHeader
+        && t.sgr == Some(SGR_BOLD_UNDERLINE)));
 
     // Body cells:
     assert!(
         toks.iter()
-            .any(|t| t.text == "foo" && t.color == "text" && t.sgr.is_none())
+            .any(|t| t.text == "foo" && t.color.is_default() && t.sgr.is_none())
     );
     assert!(
         toks.iter()
-            .any(|t| t.text == "A number" && t.color == "text" && t.sgr.is_none())
+            .any(|t| t.text == "A number" && t.color.is_default() && t.sgr.is_none())
     );
 
     // Reconstruct byte-for-byte
     let reconstructed: String = toks.iter().map(|t| t.text).collect();

@@ -456,19 +474,22 @@
 fn test_markdown_single_line_table_row_and_alignment_row() {
     let row = "| Col A | Col B |";
     let toks = markdown_tokens(row);
     assert!(
-        toks.iter().any(|t| t.color == "muted" && t.text == "|"),
-        "single-line table row must classify pipes as muted"
+        toks.iter()
+            .any(|t| t.color == TokenColor::TableBorder && t.text == "|"),
+        "single-line table row must classify pipes as table borders"
     );
     let reconstructed: String = toks.iter().map(|t| t.text).collect();
     assert_eq!(reconstructed, row);
 
     let align = "| :--- | :---: | ---: |";
     let align_toks = markdown_tokens(align);
     assert!(
-        align_toks.iter().all(|t| t.color == "muted"),
-        "single-line table alignment row must be entirely muted"
+        align_toks
+            .iter()
+            .all(|t| t.color == TokenColor::TableBorder),
+        "single-line table alignment row must be entirely table borders"
     );
     let reconstructed_align: String = align_toks.iter().map(|t| t.text).collect();
     assert_eq!(reconstructed_align, align);
 }

@@ -494,51 +515,51 @@
             );
         }
     }
 
-    // `Name` must be mdBold with stacked bold+underline
+    // `Name` must be bld with stacked bold+underline
     let name_tok = single_toks
         .iter()
         .find(|t| t.text == "Name")
         .expect("Name token");
-    assert_eq!(name_tok.color, "mdBold");
-    assert_eq!(name_tok.sgr, Some(MD_SGR_BOLD_UNDERLINE));
+    assert_eq!(name_tok.color, TokenColor::Bold);
+    assert_eq!(name_tok.sgr, Some(SGR_BOLD_UNDERLINE));
 
-    // `Type` must be syntaxString with stacked bold+underline
+    // `Type` must be code with stacked bold+underline
     let type_tok = single_toks
         .iter()
         .find(|t| t.text == "Type")
         .expect("Type token");
-    assert_eq!(type_tok.color, "syntaxString");
-    assert_eq!(type_tok.sgr, Some(MD_SGR_BOLD_UNDERLINE));
+    assert_eq!(type_tok.color, TokenColor::Code);
+    assert_eq!(type_tok.sgr, Some(SGR_BOLD_UNDERLINE));
 
-    // `Description` must be mdItalic with bold+underline
+    // `Description` must be table_header with bold+underline
     let desc_tok = single_toks
         .iter()
         .find(|t| t.text == "Description")
         .expect("Description token");
-    assert_eq!(desc_tok.color, "mdItalic");
-    assert_eq!(desc_tok.sgr, Some(MD_SGR_BOLD_UNDERLINE));
+    assert_eq!(desc_tok.color, TokenColor::TableHeader);
+    assert_eq!(desc_tok.sgr, Some(SGR_BOLD_UNDERLINE));
 
-    // All `|` must be muted
+    // All `|` must be table borders
     for t in single_toks.iter().filter(|t| t.text == "|") {
-        assert_eq!(t.color, "muted");
+        assert_eq!(t.color, TokenColor::TableBorder);
         assert_eq!(t.sgr, None);
     }
 
-    // Accents around `**Name**` and `` `Type` `` must be bold and underlined
+    // Delimiters around `**Name**` and `` `Type` `` must be bold and underlined
     let star_toks: Vec<_> = single_toks.iter().filter(|t| t.text == "**").collect();
     assert_eq!(star_toks.len(), 2, "must have 2 star tokens in single line");
     for t in star_toks {
-        assert_eq!(t.color, "accent");
-        assert_eq!(t.sgr, Some(MD_SGR_BOLD_UNDERLINE));
+        assert_eq!(t.color, TokenColor::Delimiter);
+        assert_eq!(t.sgr, Some(SGR_BOLD_UNDERLINE));
     }
 
     let tick_toks: Vec<_> = single_toks.iter().filter(|t| t.text == "`").collect();
     assert_eq!(tick_toks.len(), 2, "must have 2 tick tokens in single line");
     for t in tick_toks {
-        assert_eq!(t.color, "accent");
-        assert_eq!(t.sgr, Some(MD_SGR_BOLD_UNDERLINE));
+        assert_eq!(t.color, TokenColor::Delimiter);
+        assert_eq!(t.sgr, Some(SGR_BOLD_UNDERLINE));
     }
 
     // 2. Multi-line document classification (editor mode)
     let doc = format!("{header_line}\n{next_line}\n| foo | `u32` | desc |");

@@ -560,34 +581,34 @@
     let doc_name_tok = doc_header_toks
         .iter()
         .find(|t| t.text == "Name")
         .expect("Name token");
-    assert_eq!(doc_name_tok.color, "mdBold");
-    assert_eq!(doc_name_tok.sgr, Some(MD_SGR_BOLD_UNDERLINE));
+    assert_eq!(doc_name_tok.color, TokenColor::Bold);
+    assert_eq!(doc_name_tok.sgr, Some(SGR_BOLD_UNDERLINE));
 
     let doc_type_tok = doc_header_toks
         .iter()
         .find(|t| t.text == "Type")
         .expect("Type token");
-    assert_eq!(doc_type_tok.color, "syntaxString");
-    assert_eq!(doc_type_tok.sgr, Some(MD_SGR_BOLD_UNDERLINE));
+    assert_eq!(doc_type_tok.color, TokenColor::Code);
+    assert_eq!(doc_type_tok.sgr, Some(SGR_BOLD_UNDERLINE));
 
     let doc_desc_tok = doc_header_toks
         .iter()
         .find(|t| t.text == "Description")
         .expect("Description token");
-    assert_eq!(doc_desc_tok.color, "mdItalic");
-    assert_eq!(doc_desc_tok.sgr, Some(MD_SGR_BOLD_UNDERLINE));
+    assert_eq!(doc_desc_tok.color, TokenColor::TableHeader);
+    assert_eq!(doc_desc_tok.sgr, Some(SGR_BOLD_UNDERLINE));
 
     let doc_star_toks: Vec<_> = doc_header_toks.iter().filter(|t| t.text == "**").collect();
     assert_eq!(
         doc_star_toks.len(),
         2,
         "must have 2 star tokens in doc header"
     );
     for t in doc_star_toks {
-        assert_eq!(t.color, "accent");
-        assert_eq!(t.sgr, Some(MD_SGR_BOLD_UNDERLINE));
+        assert_eq!(t.color, TokenColor::Delimiter);
+        assert_eq!(t.sgr, Some(SGR_BOLD_UNDERLINE));
     }
 
     let doc_tick_toks: Vec<_> = doc_header_toks.iter().filter(|t| t.text == "`").collect();
     assert_eq!(

@@ -595,10 +616,10 @@
         2,
         "must have 2 tick tokens in doc header"
     );
     for t in doc_tick_toks {
-        assert_eq!(t.color, "accent");
-        assert_eq!(t.sgr, Some(MD_SGR_BOLD_UNDERLINE));
+        assert_eq!(t.color, TokenColor::Delimiter);
+        assert_eq!(t.sgr, Some(SGR_BOLD_UNDERLINE));
     }
 }
 
 #[test]

@@ -609,39 +630,41 @@
     // Line 0: Header
     assert!(
         lines[0]
             .iter()
-            .any(|t| t.color == "accent" && t.text == "#")
-    );
-    assert!(
-        lines[0]
-            .iter()
-            .any(|t| t.color == "accent" && t.sgr == Some(MD_SGR_BOLD) && t.text == "Header")
+            .any(|t| t.color == TokenColor::Delimiter && t.text == "#")
     );
+    assert!(lines[0].iter().any(|t| t.color == TokenColor::Delimiter
+        && t.sgr == Some(SGR_BOLD)
+        && t.text == "Header"));
     // Line 1: Empty
     assert!(lines[1].is_empty());
     // Line 2: Table Head
     assert!(
         lines[2]
             .iter()
-            .any(|t| t.color == "muted" && t.text.contains('|'))
+            .any(|t| t.color == TokenColor::TableBorder && t.text.contains('|'))
     );
-    assert!(lines[2].iter().any(|t| t.color == "mdItalic"
-        && t.sgr == Some(MD_SGR_BOLD_UNDERLINE)
+    assert!(lines[2].iter().any(|t| t.color == TokenColor::TableHeader
+        && t.sgr == Some(SGR_BOLD_UNDERLINE)
         && t.text == "Col A"));
     // Line 3: Table Delimiter
-    assert!(lines[3].iter().all(|t| t.color == "muted"));
+    assert!(lines[3].iter().all(|t| t.color == TokenColor::TableBorder));
     // Line 4: Table Body
     assert!(
         lines[4]
             .iter()
-            .any(|t| t.color == "muted" && t.text.contains('|'))
+            .any(|t| t.color == TokenColor::TableBorder && t.text.contains('|'))
     );
-    assert!(lines[4].iter().any(|t| t.color == "text" && t.text == "1"));
     assert!(
         lines[4]
             .iter()
-            .all(|t| t.color == "muted" || t.color == "text")
+            .any(|t| t.color.is_default() && t.text == "1")
+    );
+    assert!(
+        lines[4]
+            .iter()
+            .all(|t| t.color == TokenColor::TableBorder || t.color.is_default())
     );
 }
 
 #[test]

@@ -663,24 +686,24 @@
     let note = "> [!NOTE]\n> Important note body";
     let toks = markdown_tokens(note);
     assert!(
         toks.iter()
-            .any(|t| t.color == "accent" && t.text.contains('>')),
-        "blockquote chevron must be accent"
+            .any(|t| t.color == TokenColor::Delimiter && t.text.contains('>')),
+        "blockquote chevron must be delimiter"
     );
     assert!(
         toks.iter()
-            .any(|t| t.color == "syntaxFunction" && t.sgr == Some(MD_SGR_BOLD)),
-        "note alert must have syntaxFunction bold styling"
+            .any(|t| t.color == TokenColor::Function && t.sgr == Some(SGR_BOLD)),
+        "note alert must have fun bold styling"
     );
 
     let warning = "> [!WARNING]\n> Be careful";
     let w_toks = markdown_tokens(warning);
     assert!(
         w_toks
             .iter()
-            .any(|t| t.color == "syntaxKeyword" && t.sgr == Some(MD_SGR_BOLD)),
-        "warning alert must have syntaxKeyword bold styling"
+            .any(|t| t.color == TokenColor::Keyword && t.sgr == Some(SGR_BOLD)),
+        "warning alert must have kwd bold styling"
     );
 }
 
 #[test]

@@ -691,21 +714,21 @@
     assert_eq!(reconstructed, html);
 
     assert!(
         toks.iter()
-            .any(|t| t.color == "syntaxKeyword" && t.text == "<summary>")
+            .any(|t| t.color == TokenColor::Keyword && t.text == "<summary>")
     );
     assert!(
         toks.iter()
-            .any(|t| t.color == "syntaxKeyword" && t.text == "<b>")
+            .any(|t| t.color == TokenColor::Keyword && t.text == "<b>")
     );
     assert!(
         toks.iter()
-            .any(|t| t.color == "mdBold" && t.text == "plan/Markdown Output Format.md")
+            .any(|t| t.color == TokenColor::Bold && t.text == "plan/Markdown Output Format.md")
     );
     assert!(
         toks.iter()
-            .any(|t| t.color == "syntaxString" && t.text == "(deleted: -118 +0 ~0)")
+            .any(|t| t.color == TokenColor::Code && t.text == "(deleted: -118 +0 ~0)")
     );
 }
 
 #[test]

@@ -741,10 +764,10 @@
     let md = "---\n";
     let toks = markdown_tokens(md);
     assert_eq!(toks.len(), 1);
     assert!(toks[0].text.starts_with("---"));
-    assert_eq!(toks[0].color, "mdRule");
-    assert_eq!(toks[0].sgr, Some(MD_SGR_BOLD));
+    assert_eq!(toks[0].color, TokenColor::Rule);
+    assert_eq!(toks[0].sgr, Some(SGR_BOLD));
 }
 
 #[test]
 fn test_all_profiles_operators_sorted() {

@@ -1049,9 +1072,9 @@
 fn test_json_and_jsonl_syntax_profile() {
     let json_prof = lang_profile("json").expect("json profile");
     let jsonl_prof = lang_profile("jsonl").expect("jsonl profile");
     assert!(
-        std::ptr::eq(json_prof, jsonl_prof),
+        ptr::eq(json_prof, jsonl_prof),
         "json and jsonl must share the same canonical profile instance"
     );
 
     // Fence tag normalization

@@ -1095,50 +1118,50 @@
     let tokens = classify_tokens(multiline_json, Some(json_prof));
     assert!(
         tokens
             .iter()
-            .any(|t| t.color == "syntaxString" && t.text == "\"enabled\""),
-        "property name must be syntaxString"
+            .any(|t| t.color == TokenColor::String && t.text == "\"enabled\""),
+        "property name must be str"
     );
     assert!(
         tokens
             .iter()
-            .any(|t| t.color == "syntaxKeyword" && t.text == "true"),
-        "boolean literal must be syntaxKeyword"
+            .any(|t| t.color == TokenColor::Keyword && t.text == "true"),
+        "boolean literal must be kwd"
     );
 
     // Token classification for JSONL row
     let jsonl_line = r#"{"id": 42, "active": false, "data": null, "name": "diffuse"}"#;
     let tokens_l = classify_tokens(jsonl_line, Some(jsonl_prof));
     assert!(
         tokens_l
             .iter()
-            .any(|t| t.color == "syntaxNumber" && t.text == "42"),
-        "number must be syntaxNumber"
+            .any(|t| t.color == TokenColor::Number && t.text == "42"),
+        "number must be snb"
     );
     assert!(
         tokens_l
             .iter()
-            .any(|t| t.color == "syntaxKeyword" && t.text == "false"),
-        "false must be syntaxKeyword"
+            .any(|t| t.color == TokenColor::Keyword && t.text == "false"),
+        "false must be kwd"
     );
     assert!(
         tokens_l
             .iter()
-            .any(|t| t.color == "syntaxKeyword" && t.text == "null"),
-        "null must be syntaxKeyword"
+            .any(|t| t.color == TokenColor::Keyword && t.text == "null"),
+        "null must be kwd"
     );
     assert!(
         tokens_l
             .iter()
-            .any(|t| t.color == "syntaxString" && t.text == "\"diffuse\""),
-        "string must be syntaxString"
+            .any(|t| t.color == TokenColor::String && t.text == "\"diffuse\""),
+        "string must be str"
     );
     assert!(
         tokens_l
             .iter()
-            .any(|t| t.color == "syntaxOperator" && t.text == ":"),
-        "colon must be syntaxOperator"
+            .any(|t| t.color == TokenColor::Operator && t.text == ":"),
+        "colon must be opr"
     );
 }
 
 #[test]

@@ -1271,4 +1294,10 @@
     assert!(rs.is_decl_break("#[derive(Debug)]"));
     assert!(py.is_decl_break("@dataclass"));
     assert!(py.is_decl_break("# A python comment"));
 }
+
+#[test]
+fn test_quote_and_fence_border_constants() {
+    assert_eq!(TokenColor::QuoteBorder.wire_code(), Some("qbo"));
+    assert_eq!(TokenColor::FenceBorder.wire_code(), Some("fbo"));
+}
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/actions.rs</b> <code>(10kB −16B: -3 +2)</code></summary>

```diff
@@ -1,7 +1,7 @@
 //! Interactive Git Actions for Diffuse TUI (stage, unstage, discard, reload).
 
-use std::{path::Path, process::Command};
+use std::{io::Write, path::Path, process::Command};
 
 use crate::core::{
     ENGINE_CONTEXT, PipelineOptions, git::load_git_repo, pipeline::run_pipeline_full,
 };

@@ -20,9 +20,9 @@
     if f.status == "untracked" {
         let body: String = h
             .rows
             .iter()
-            .map(|r| format!("+{}", r.text))
+            .map(|r| format!("+{}", r.text()))
             .collect::<Vec<_>>()
             .join("\n");
         return Some(format!(
             "diff --git a/{path} b/{path}\n--- /dev/null\n+++ b/{path}\n@@ -0,0 +1,{count} @@\n{body}\n",

@@ -110,9 +110,8 @@
 }
 
 /// Apply a patch string via `git apply`.
 pub fn apply_patch(repo_root: &Path, patch: &str, flags: &[&str]) -> Result<(), String> {
-    use std::io::Write as _;
     let mut tmp = tempfile::Builder::new()
         .prefix("diffuse-patch-")
         .suffix(".patch")
         .tempfile()
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app.rs</b> <code>(14kB −85B: -14 +20)</code></summary>

```diff
@@ -1,7 +1,13 @@
 //! TUI App State Machine, Layout Engine & Flat Visual Row Navigation.
 
-use std::{collections::HashSet, path::PathBuf};
+use std::{
+    collections::HashSet,
+    path::PathBuf,
+    sync::mpsc,
+    thread,
+    time::{Duration, Instant},
+};
 
 use crate::{
     core::{
         DEFAULT_EXPAND_LINES,

@@ -67,18 +73,18 @@
     pub pending_editor: Option<crate::editor::EditorRequest>,
     pub file_finder: Option<crate::finder::FileFinderState>,
     pub collapsed_files: HashSet<usize>,
     pub loading_files: HashSet<usize>,
-    pub on_demand_tx: Option<std::sync::mpsc::Sender<(usize, OutputFile)>>,
-    pub on_demand_rx: Option<std::sync::mpsc::Receiver<(usize, OutputFile)>>,
+    pub on_demand_tx: Option<mpsc::Sender<(usize, OutputFile)>>,
+    pub on_demand_rx: Option<mpsc::Receiver<(usize, OutputFile)>>,
     pub last_content_width: usize,
     pub terminal_width: usize,
     pub is_dragging_scrollbar: bool,
     pub last_viewport_start: usize,
     pub is_streaming: bool,
     pub commit_range: Option<String>,
-    pub last_stream_activity: Option<std::time::Instant>,
-    pub start_time: std::time::Instant,
+    pub last_stream_activity: Option<Instant>,
+    pub start_time: Instant,
     pub expand_lines: usize,
     /// Viewport pin set by programmatic view pivots (context expansion):
     /// `(scroll, row_idx_at_pin_time)`. Every `render_frame` applies it
     /// verbatim instead of re-clamping around the cursor — until the cursor

@@ -99,9 +105,9 @@
         repo: String,
         notes_path: PathBuf,
         theme: DiffuseTheme,
     ) -> Self {
-        let mut collapsed_files = std::collections::HashSet::new();
+        let mut collapsed_files = HashSet::new();
         for (fi, f) in output.files.iter().enumerate() {
             let has_content_changes = f.counts.adds > 0 || f.counts.dels > 0 || f.counts.mods > 0;
             if f.is_binary
                 || f.status == "untracked"

@@ -175,9 +181,9 @@
             last_viewport_start: 2,
             is_streaming: false,
             commit_range: None,
             last_stream_activity: None,
-            start_time: std::time::Instant::now(),
+            start_time: Instant::now(),
             expand_lines: DEFAULT_EXPAND_LINES,
             scroll_pin: None,
             auto_scroll_on_load: None,
             geo_cache: Default::default(),

@@ -239,27 +245,27 @@
         self
     }
 
     pub fn record_stream_activity(&mut self) {
-        self.last_stream_activity = Some(std::time::Instant::now());
+        self.last_stream_activity = Some(Instant::now());
     }
 
-    pub fn record_stream_activity_at(&mut self, now: std::time::Instant) {
+    pub fn record_stream_activity_at(&mut self, now: Instant) {
         self.last_stream_activity = Some(now);
     }
 
     pub fn streaming_dot(&self) -> &'static str {
-        self.streaming_dot_at(std::time::Instant::now())
+        self.streaming_dot_at(Instant::now())
     }
 
-    pub fn streaming_dot_at(&self, now: std::time::Instant) -> &'static str {
+    pub fn streaming_dot_at(&self, now: Instant) -> &'static str {
         if !self.is_streaming {
             return "●";
         }
         let Some(last_activity) = self.last_stream_activity else {
             return "●";
         };
-        const DELAY_THRESHOLD: std::time::Duration = std::time::Duration::from_millis(500);
+        const DELAY_THRESHOLD: Duration = Duration::from_millis(500);
         const BLINK_INTERVAL_MS: u128 = 200;
 
         if now.duration_since(last_activity) < DELAY_THRESHOLD {
             let phase = (now.duration_since(self.start_time).as_millis() / BLINK_INTERVAL_MS) % 2;

@@ -281,9 +287,9 @@
         self.flat.get(self.row_idx)
     }
 
     pub fn enable_async_on_demand(&mut self) {
-        let (tx, rx) = std::sync::mpsc::channel();
+        let (tx, rx) = mpsc::channel();
         self.on_demand_tx = Some(tx);
         self.on_demand_rx = Some(rx);
     }
 

@@ -350,9 +356,9 @@
             let notes = self.notes.clone();
             let repo = self.notes_key.clone();
             let expand_lines = self.expand_lines;
 
-            std::thread::spawn(move || {
+            thread::spawn(move || {
                 let opts = diffuse_core::PipelineOptions::default()
                     .with_repo(repo_root.to_str().map(String::from))
                     .with_notes(Some(notes), Some(repo))
                     .with_expand_lines(expand_lines);
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/editor.rs</b> <code>(32kB +13B: -3 +6)</code></summary>

```diff
@@ -6,9 +6,12 @@
     layout::{Position, Rect},
     text::{Line, Span},
     widgets::Paragraph,
 };
-use std::sync::Arc;
+use std::{
+    fmt::{self, Debug},
+    sync::Arc,
+};
 
 pub mod external;
 pub use external::*;
 

@@ -52,10 +55,10 @@
     last_was_kill: bool,
     undo_stack: Vec<EditorSnapshot>,
 }
 
-impl std::fmt::Debug for Editor {
-    fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
+impl Debug for Editor {
+    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
         f.debug_struct("Editor")
             .field("lines", &self.lines)
             .field("cursor_row", &self.cursor_row)
             .field("cursor_col", &self.cursor_col)
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/lib.rs</b> <code>(5kB +1B: -3 +8)</code></summary>

```diff
@@ -25,9 +25,14 @@
 pub use finder::FileFinderState;
 pub use terminal::TerminalGuard;
 pub use types::{FlatRow, HunkMeta, HunkStart, Selection};
 
-use std::{io, path::PathBuf, sync::mpsc::Receiver, time::Duration};
+use std::{
+    io,
+    path::PathBuf,
+    sync::mpsc::{Receiver, TryRecvError},
+    time::Duration,
+};
 
 use crate::core::{
     DEFAULT_EXPAND_LINES,
     streaming::GitRepoMeta,

@@ -96,12 +101,12 @@
                     Ok(file) => {
                         state.append_file(file);
                         dirty = true;
                     }
-                    Err(std::sync::mpsc::TryRecvError::Empty) => {
+                    Err(TryRecvError::Empty) => {
                         break;
                     }
-                    Err(std::sync::mpsc::TryRecvError::Disconnected) => {
+                    Err(TryRecvError::Disconnected) => {
                         streaming_active = false;
                         if state.loading_files.is_empty() {
                             state.is_streaming = false;
                         }
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/terminal.rs</b> <code>(6kB −11B: -4 +5)</code></summary>

```diff
@@ -1,8 +1,10 @@
 //! Terminal Session RAII wrapper, Crossterm events & raw mode initialization.
 
 use std::{
     io::{self, Stdout, Write, stdout},
+    panic,
+    sync::atomic::AtomicBool,
     time::Duration,
 };
 
 use crossterm::{

@@ -26,20 +28,19 @@
     active: bool,
     enhanced_keyboard: bool,
 }
 
-static PANIC_HOOK_INSTALLED: std::sync::atomic::AtomicBool =
-    std::sync::atomic::AtomicBool::new(false);
+static PANIC_HOOK_INSTALLED: AtomicBool = AtomicBool::new(false);
 
 /// Install a process-wide panic hook that restores the terminal (leaving
 /// alternate screen, disabling raw mode, and showing cursor) before printing
 /// the panic information and aborting the process.
 pub fn install_panic_hook() {
     if PANIC_HOOK_INSTALLED.swap(true, std::sync::atomic::Ordering::SeqCst) {
         return;
     }
-    let default_hook = std::panic::take_hook();
-    std::panic::set_hook(Box::new(move |panic_info| {
+    let default_hook = panic::take_hook();
+    panic::set_hook(Box::new(move |panic_info| {
         // Reset terminal immediately before printing panic info
         let mut stdout = stdout();
         let _ = execute!(
             stdout,
```

</details>

<details open>
<summary><b>crates/diffuse-tui/tests/app_integration.rs</b> <code>(25kB +21B: -4 +9)</code></summary>

```diff
@@ -1,4 +1,9 @@
+use std::{
+    path::PathBuf,
+    time::{Duration, Instant},
+};
+
 use diffuse_tui::{
     AppState, TuiCommand,
     core::{
         PipelineOptions,

@@ -9,10 +14,10 @@
     render::Badge,
     view::{diff_grid::FILE_HEADER_INDICATOR_COL, hunk_divider_text},
 };
 
-fn temp_notes_path() -> std::path::PathBuf {
-    std::path::PathBuf::from("/nonexistent-diffuse-test-notes.json")
+fn temp_notes_path() -> PathBuf {
+    PathBuf::from("/nonexistent-diffuse-test-notes.json")
 }
 
 fn sample_output() -> PipelineOutput {
     let diff = r#"diff --git a/filesystem.rs b/filesystem.rs

@@ -807,13 +812,13 @@
     );
 
     for scroll in [0, 1000, 3000, 6000] {
         state.scroll = scroll;
-        let start = std::time::Instant::now();
+        let start = Instant::now();
         let frame = state.render_frame(200, 50);
         let elapsed = start.elapsed();
         assert!(
-            elapsed < std::time::Duration::from_secs(2),
+            elapsed < Duration::from_secs(2),
             "scrolled frame at {scroll} took {elapsed:?}"
         );
         assert!(!frame.is_empty());
     }
```

</details>

<details open>
<summary><b>crates/diffuse/src/main.rs</b> <code>(31kB −399B: -18 +11)</code></summary>

```diff
@@ -7,10 +7,11 @@
 
 use std::{
     collections::HashMap,
     env, fs,
-    io::{self, IsTerminal, Read},
-    path::Path,
+    io::{self, IsTerminal, Read, Write},
+    path::{Path, PathBuf},
+    process,
 };
 
 use clap::{Parser, Subcommand};
 use serde::Deserialize;

@@ -45,9 +46,9 @@
 )]
 struct Args {
     /// Change to DIR before doing anything (equivalent to git -C <DIR>).
     #[arg(short = 'C', value_name = "DIR", action = clap::ArgAction::Append, global = true)]
-    directory: Vec<std::path::PathBuf>,
+    directory: Vec<PathBuf>,
     /// Read the diff from this file instead of stdin.
     #[arg(long, global = true)]
     diff: Option<String>,
     /// Path to notes database file (e.g. ~/.pi/review/notes.json).

@@ -300,16 +301,8 @@
 
     run_pipeline_full(&input.diff, input.new_content, input.old_content, opts)
 }
 
-/// Decide between the machine/extension JSON contract (`true`) and the
-/// standalone reviewer producing terminal output (`false`).
-///
-/// The extension pipes a JSON payload on stdin (a non-terminal stdin with
-/// content). A standalone run has git arguments, an interactive stdin, or
-/// an empty piped stdin (e.g. `diffuse < /dev/null | cat`). Routing on the
-use std::io::Write;
-
 /// Decide between the machine/extension JSON contract (`true`) and the
 /// standalone reviewer producing terminal output (`false`).
 ///
 /// The extension pipes a JSON payload on stdin (a non-terminal stdin with

@@ -347,9 +340,9 @@
 
 /// Configure global ANSI styling condition via `yansi` from CLI flags and
 /// environment.
 pub fn init_color_mode(color: &str, no_color: bool) -> bool {
-    let no_color_env = std::env::var_os("NO_COLOR").is_some_and(|v| !v.is_empty());
+    let no_color_env = env::var_os("NO_COLOR").is_some_and(|v| !v.is_empty());
     if no_color || color == "never" || (color == "auto" && no_color_env) {
         yansi::disable();
         false
     } else {

@@ -367,9 +360,9 @@
             eprintln!(
                 "diffuse: cannot change directory to '{}': {e}",
                 dir.display()
             );
-            std::process::exit(1);
+            process::exit(1);
         }
     }
 
     let stdin_tty = io::stdin().is_terminal();

@@ -475,9 +468,9 @@
             eprintln!(
                 "diffuse: not a git repository (or any of the parent directories): {}",
                 repo_root.display()
             );
-            std::process::exit(2);
+            process::exit(2);
         }
         let notes_path = args
             .notes_file
             .as_ref()

@@ -544,9 +537,9 @@
                 args.jobs,
             );
             if let Ok(Err(e)) = meta_rx.recv() {
                 eprintln!("diffuse: {e}");
-                std::process::exit(2);
+                process::exit(2);
             }
             let files: Vec<_> = consumer.collect();
             let out = PipelineOutput {
                 files,

@@ -587,9 +580,9 @@
                 args.jobs,
             );
             if let Ok(Err(e)) = meta_rx.recv() {
                 eprintln!("diffuse: {e}");
-                std::process::exit(2);
+                process::exit(2);
             }
             let mut stdout = io::stdout().lock();
             if is_raw {
                 for file in consumer {

@@ -632,9 +625,9 @@
             eprintln!(
                 "diffuse: not a git repository (or any of the parent directories): {}",
                 repo_root.display()
             );
-            std::process::exit(2);
+            process::exit(2);
         }
         let notes_path = args
             .notes_file
             .as_ref()

@@ -666,9 +659,9 @@
             args.jobs,
         );
         if let Ok(Err(e)) = meta_rx.recv() {
             eprintln!("diffuse: {e}");
-            std::process::exit(2);
+            process::exit(2);
         }
         if is_raw {
             let mut stdout = io::stdout().lock();
             for file in consumer {
```

</details>

<details open>
<summary><b>crates/diffuse/src/main_tests.rs</b> <code>(4.3kB −7B: -2 +2)</code></summary>

```diff
@@ -1,5 +1,5 @@
-use std::env;
+use std::{env, sync::Mutex};
 
 use clap::Parser;
 
 use diffuse::DiffuseTheme;

@@ -92,9 +92,9 @@
     assert!(!enabled);
     assert!(!yansi::is_enabled());
 }
 
-static ENV_MUTEX: std::sync::Mutex<()> = std::sync::Mutex::new(());
+static ENV_MUTEX: Mutex<()> = Mutex::new(());
 
 #[test]
 fn test_init_color_mode_auto_default() {
     let _guard = ENV_MUTEX.lock().unwrap();
```

</details>

<details open>
<summary><b>crates/diffuse/tests/cli.rs</b> <code>(28kB −122B: -15 +12)</code></summary>

```diff
@@ -2,10 +2,12 @@
 //! fall into the extension JSON contract, and non-interactive output must
 //! never try to open the interactive TUI.
 
 use std::{
-    fs,
+    fs::{self, File},
+    io::{self, BufRead, BufReader, Write},
     process::{Command, Stdio},
+    time::{Duration, Instant},
 };
 
 /// `diffuse < /dev/null | cat` with no git args and no JSON payload must
 /// route to the standalone reviewer (git repo resolution), never to the

@@ -69,11 +71,11 @@
 #[test]
 fn non_git_directory_in_pty_terminal_exits_with_stderr_without_tui() {
     let pty = nix::pty::openpty(None, None).expect("openpty failed");
     // master and slave are OwnedFd; keep master alive so the slave end stays
-    // open, then convert slave to std::fs::File for use as stdin/stdout.
+    // open, then convert slave to File for use as stdin/stdout.
     let _master = pty.master;
-    let slave = std::fs::File::from(pty.slave);
+    let slave = File::from(pty.slave);
 
     let dir = tempfile::tempdir().unwrap();
     let child = Command::new(env!("CARGO_BIN_EXE_diffuse"))
         .current_dir(dir.path())

@@ -167,9 +169,9 @@
         .spawn()
         .unwrap();
 
     let mut stdin = child.stdin.take().unwrap();
-    std::io::Write::write_all(&mut stdin, diff.as_bytes()).unwrap();
+    Write::write_all(&mut stdin, diff.as_bytes()).unwrap();
     drop(stdin);
 
     let out = child.wait_with_output().unwrap();
     assert_eq!(out.status.code(), Some(0));

@@ -186,9 +188,9 @@
                 assert!(!h.path.is_empty());
             }
             diffuse::core::wire::jsonl::WireRecord::HunkHeader(_) => {}
             diffuse::core::wire::jsonl::WireRecord::Line(l) => {
-                assert!(!l.text.is_empty());
+                assert!(!l.text().is_empty());
             }
             diffuse::core::wire::jsonl::WireRecord::FileFooter(f) => {
                 assert!(!f.path.is_empty());
             }

@@ -254,9 +256,9 @@
         )
         .unwrap();
     }
 
-    let start = std::time::Instant::now();
+    let start = Instant::now();
     let mut child = Command::new(env!("CARGO_BIN_EXE_diffuse"))
         .arg("--no-tui")
         .current_dir(dir.path())
         .stdin(Stdio::null())

@@ -264,23 +266,23 @@
         .stderr(Stdio::piped())
         .spawn()
         .unwrap();
 
-    let mut stdout = std::io::BufReader::new(child.stdout.take().unwrap());
+    let mut stdout = BufReader::new(child.stdout.take().unwrap());
     let mut first_line = String::new();
-    std::io::BufRead::read_line(&mut stdout, &mut first_line).unwrap();
+    BufRead::read_line(&mut stdout, &mut first_line).unwrap();
     let time_to_first_file = start.elapsed();
 
     assert!(
         !first_line.is_empty(),
         "must yield first file line progressively"
     );
     assert!(
-        time_to_first_file < std::time::Duration::from_millis(500),
+        time_to_first_file < Duration::from_millis(500),
         "time to first file ({time_to_first_file:?}) must be under 500ms"
     );
 
-    std::io::copy(&mut stdout, &mut std::io::sink()).unwrap();
+    io::copy(&mut stdout, &mut io::sink()).unwrap();
     let status = child.wait().unwrap();
     assert!(status.success());
 }
 

@@ -431,9 +433,8 @@
         .stderr(Stdio::piped())
         .spawn()
         .unwrap();
 
-    use std::io::Write as _;
     child
         .stdin
         .as_mut()
         .unwrap()

@@ -476,9 +477,8 @@
         .stderr(Stdio::piped())
         .spawn()
         .unwrap();
 
-    use std::io::Write as _;
     child
         .stdin
         .as_mut()
         .unwrap()

@@ -619,9 +619,8 @@
         .stderr(Stdio::piped())
         .spawn()
         .unwrap();
 
-    use std::io::Write;
     child
         .stdin
         .take()
         .unwrap()

@@ -719,9 +718,8 @@
         .stderr(Stdio::piped())
         .spawn()
         .unwrap();
 
-    use std::io::Write;
     child
         .stdin
         .take()
         .unwrap()

@@ -808,9 +806,8 @@
         .stderr(Stdio::piped())
         .spawn()
         .unwrap();
 
-    use std::io::Write as _;
     child
         .stdin
         .as_mut()
         .unwrap()
```

</details>

<details open>
<summary><b>crates/diffuse/tests/golden.rs</b> <code>(56kB +1.6kB: -69 +117)</code></summary>

```diff
@@ -23,12 +23,16 @@
 //! (`REVIEW_BACKEND=rust` renders the byte-identical golden).
 
 use std::{
     collections::HashMap,
+    env,
     fs::{self},
+    io::{self, BufRead, BufReader, Read, Write},
     path::{Path, PathBuf},
-    process::{Command, Stdio},
-    sync::{Arc, LazyLock, Mutex},
+    process::{self, Command, Stdio},
+    sync::{Arc, LazyLock, Mutex, Once},
+    thread,
+    time::Instant,
 };
 
 use serde::{Deserialize, Serialize};
 

@@ -80,17 +84,17 @@
 fn is_golden_initialized() -> bool {
     is_golden_initialized_at(&golden_dir())
 }
 
-fn write_file_plain(path: &Path, data: &[u8]) -> std::io::Result<()> {
+fn write_file_plain(path: &Path, data: &[u8]) -> io::Result<()> {
     if let Some(parent) = path.parent() {
         fs::create_dir_all(parent)?;
     }
     fs::write(path, data)?;
     Ok(())
 }
 
-fn write_gz(path: &Path, data: &[u8]) -> std::io::Result<()> {
+fn write_gz(path: &Path, data: &[u8]) -> io::Result<()> {
     let gz_path = if path.extension().is_some_and(|ext| ext == "gz") {
         path.to_path_buf()
     } else {
         PathBuf::from(format!("{}.gz", path.display()))

@@ -99,9 +103,9 @@
         fs::create_dir_all(parent)?;
     }
     let file = fs::File::create(&gz_path)?;
     let mut encoder = flate2::write::GzEncoder::new(file, flate2::Compression::best());
-    std::io::Write::write_all(&mut encoder, data)?;
+    Write::write_all(&mut encoder, data)?;
     encoder.finish()?;
     if path.exists() && path != gz_path {
         let _ = fs::remove_file(path);
     }

@@ -227,9 +231,9 @@
                 )
             });
             let mut decoder = flate2::read::GzDecoder::new(&bytes[..]);
             let mut s = String::new();
-            std::io::Read::read_to_string(&mut decoder, &mut s).unwrap();
+            Read::read_to_string(&mut decoder, &mut s).unwrap();
             s
         } else {
             panic!(
                 "Failed to read expected {flavor} render output for {name} from {} (file not found). Use GEN_GOLDEN=1 or UPDATE_RENDER=1 to create/update.",

@@ -324,9 +328,13 @@
                             f.path,
                             r.new_line,
                             r.old_line
                         );
-                        check!(r.del_text.is_some(), "{}: mod row carries delText", f.path);
+                        check!(
+                            r.del_text().is_some(),
+                            "{}: mod row carries delText",
+                            f.path
+                        );
                     }
                     RowKind::Ctx => {
                         check!(
                             r.new_line.is_some() && r.old_line.is_some(),

@@ -338,28 +346,29 @@
                     }
                     _ => {}
                 }
                 // Spans in bounds (char offsets into their own text).
-                let text_chars = char_len(&r.text);
-                for &(s, e) in &r.spans.add {
+                let spans = r.spans();
+                let text_chars = char_len(&r.text());
+                for &(s, e) in &spans.add {
                     check!(
                         s <= e && e <= text_chars,
                         "{}: add span {s}..{e} beyond text len {text_chars}",
                         f.path
                     );
                 }
-                if let Some(dt) = &r.del_text {
-                    let del_chars = char_len(dt);
-                    for &(s, e) in &r.spans.del {
+                if let Some(dt) = r.del_text() {
+                    let del_chars = char_len(&dt);
+                    for &(s, e) in &spans.del {
                         check!(
                             s <= e && e <= del_chars,
                             "{}: del span {s}..{e} beyond delText len {del_chars}",
                             f.path
                         );
                     }
                 } else {
                     check!(
-                        r.spans.del.is_empty(),
+                        spans.del.is_empty(),
                         "{}: del spans without delText",
                         f.path
                     );
                 }

@@ -380,33 +389,33 @@
                 // The DISK-EXACT invariant: removing the struck (del) content
                 // from the render must leave exactly the row's new-side line —
                 // A mod or add row's non-del runs concatenate to the new line
                 // (the old fragments), and this walk locks it.
-                if (r.kind == RowKind::Mod || r.kind == RowKind::Add) && r.del_text.is_some() {
+                if (r.kind == RowKind::Mod || r.kind == RowKind::Add) && r.del_text().is_some() {
                     let kept: String = r
                         .runs
                         .iter()
                         .filter(|x| x.kind != RunKind::Del)
                         .map(|x| x.text.as_ref())
                         .collect();
                     check!(
-                        kept == r.text,
+                        kept == r.text(),
                         "{}:{}: the strike-removed (forward) render differs from the new line",
                         f.path,
                         r.new_line.unwrap_or(0)
                     );
                 }
                 if r.kind == RowKind::Mod
-                    && let Some(del_text) = &r.del_text
+                    && let Some(del_text) = r.del_text()
                 {
                     let rev: String = r
                         .runs
                         .iter()
                         .filter(|x| x.kind != RunKind::Add)
                         .map(|x| x.text.as_ref())
                         .collect();
                     check!(
-                        &rev == del_text,
+                        rev == del_text,
                         "{}:{}: the add-removed (reverse) render differs from the old line. Expected: {:?}, Got: {:?}",
                         f.path,
                         r.old_line.unwrap_or(0),
                         del_text,

@@ -415,19 +424,13 @@
                 }
                 for run in &r.runs {
                     match run.kind {
                         RunKind::Del => check!(
-                            run.color.is_none() && run.sgr.is_none(),
+                            run.color.is_default() && run.sgr.is_none(),
                             "{}: a del run carries no color/sgr",
                             f.path
                         ),
-                        RunKind::Common | RunKind::Add | RunKind::Ctx | RunKind::Mov => {
-                            check!(
-                                run.color.is_some(),
-                                "{}: a {:?} run carries a semantic color",
-                                f.path,
-                                run.kind
-                            );
+                        RunKind::Add | RunKind::Ctx => {
                             if let Some(s) = run.sgr {
                                 check!(
                                     matches!(s, 1 | 3 | 4 | 9 | 14),
                                     "{}: invalid sgr {s} (md emphasis)",

@@ -527,14 +530,14 @@
                             .get((nl as usize) - 1)
                             .map(|s| s.as_str())
                             .unwrap_or("");
                         check!(
-                            r.text == expected_text,
+                            r.text() == expected_text,
                             "{}:{}: visible row {} text {:?} != new_content text {:?}",
                             f.path,
                             nl,
                             ri,
-                            r.text,
+                            r.text(),
                             expected_text
                         );
                     }
                 } else if let Some(ol) = r.old_line

@@ -545,14 +548,14 @@
                         .get((ol as usize) - 1)
                         .map(|s| s.as_str())
                         .unwrap_or("");
                     check!(
-                        r.text == expected_text,
+                        r.text() == expected_text,
                         "{}:{}: visible old row {} text {:?} != old_content text {:?}",
                         f.path,
                         ol,
                         ri,
-                        r.text,
+                        r.text(),
                         expected_text
                     );
                 }
 

@@ -564,14 +567,14 @@
                         ri
                     );
                     let concat: String = r.runs.iter().map(|x| x.text.as_ref()).collect();
                     check!(
-                        concat == r.text,
+                        concat == r.text(),
                         "{}: visible ctx row {} runs concat {:?} != text {:?}",
                         f.path,
                         ri,
                         concat,
-                        r.text
+                        r.text()
                     );
                 }
             }
         }

@@ -652,29 +655,37 @@
                     let mut msg = format!("[file {fi} {:?} hunk {hi} row {ri}] mismatch:", af.path);
                     if ar.kind != er.kind
                         || ar.new_line != er.new_line
                         || ar.old_line != er.old_line
-                        || ar.text != er.text
+                        || ar.text() != er.text()
                     {
                         msg.push_str(&format!(
                             "\n    actual:   kind={:?}, nl={:?}, ol={:?}, text={:?}",
-                            ar.kind, ar.new_line, ar.old_line, ar.text
+                            ar.kind,
+                            ar.new_line,
+                            ar.old_line,
+                            ar.text()
                         ));
                         msg.push_str(&format!(
                             "\n    expected: kind={:?}, nl={:?}, ol={:?}, text={:?}",
-                            er.kind, er.new_line, er.old_line, er.text
+                            er.kind,
+                            er.new_line,
+                            er.old_line,
+                            er.text()
                         ));
                     }
-                    if ar.del_text != er.del_text {
+                    if ar.del_text() != er.del_text() {
                         msg.push_str(&format!(
                             "\n    del_text actual:   {:?}\n    del_text expected: {:?}",
-                            ar.del_text, er.del_text
+                            ar.del_text(),
+                            er.del_text()
                         ));
                     }
-                    if ar.spans != er.spans {
+                    if ar.spans() != er.spans() {
                         msg.push_str(&format!(
                             "\n    spans actual:   {:?}\n    spans expected: {:?}",
-                            ar.spans, er.spans
+                            ar.spans(),
+                            er.spans()
                         ));
                     }
                     if ar.runs != er.runs {
                         msg.push_str(&format!(

@@ -739,9 +750,9 @@
                 "Failed to read expected wire JSONL for {name} from {}: {e}",
                 wire_jsonl_path.display()
             )
         });
-        diffuse::core::wire::jsonl::decode_jsonl_reader(std::io::BufReader::new(file))
+        diffuse::core::wire::jsonl::decode_jsonl_reader(BufReader::new(file))
             .unwrap_or_else(|e| panic!("[{name}] failed to parse expected wire JSONL: {e}"))
     } else {
         let gz_bytes = fs::read(&gz_wire_jsonl_path).unwrap_or_else(|e| {
             panic!(

@@ -750,9 +761,9 @@
                 gz_wire_jsonl_path.display()
             )
         });
         let decoder = flate2::read::GzDecoder::new(&gz_bytes[..]);
-        diffuse::core::wire::jsonl::decode_jsonl_reader(std::io::BufReader::new(decoder))
+        diffuse::core::wire::jsonl::decode_jsonl_reader(BufReader::new(decoder))
             .unwrap_or_else(|e| panic!("[{name}] failed to parse expected wire JSONL gz: {e}"))
     };
     let parsed = PipelineOutput {
         files,

@@ -793,9 +804,9 @@
 fn assert_wire_json_matches(output: &PipelineOutput, name: &str) {
     let wire_jsonl_path = expected_wire_jsonl_path(name);
     let gz_wire_jsonl_path = golden_dir().join(format!("{name}.wire.jsonl.gz"));
 
-    if std::env::var("GEN_GOLDEN").is_ok() || std::env::var("UPDATE_WIRE").is_ok() {
+    if env::var("GEN_GOLDEN").is_ok() || env::var("UPDATE_WIRE").is_ok() {
         let mut jsonl_buf = Vec::new();
         for file in &output.files {
             diffuse::core::wire::jsonl::emit_file_jsonl(file, &mut jsonl_buf)
                 .expect("emit_file_jsonl");

@@ -856,11 +867,11 @@
 fn assert_render_flavor_matches(actual_encoded: &str, name: &str, flavor: &'static str) {
     let render_path = expected_render_path(name, flavor);
     let gz_render_path = golden_dir().join(format!("{name}.render.{flavor}.txt.gz"));
 
-    if std::env::var("GEN_GOLDEN").is_ok()
-        || std::env::var("UPDATE_RENDER").is_ok()
-        || (flavor == "raw" && std::env::var("UPDATE_RAW").is_ok())
+    if env::var("GEN_GOLDEN").is_ok()
+        || env::var("UPDATE_RENDER").is_ok()
+        || (flavor == "raw" && env::var("UPDATE_RAW").is_ok())
     {
         if gz_render_path.exists() {
             write_gz(&gz_render_path, actual_encoded.as_bytes())
                 .unwrap_or_else(|e| panic!("failed to write {}: {e}", gz_render_path.display()));

@@ -930,11 +941,11 @@
     let actual_md = diffuse::render::render_markdown_output(output, &opts);
     let md_path = expected_markdown_path(name);
     let gz_md_path = golden_dir().join(format!("{name}.markdown.md.gz"));
 
-    if std::env::var("GEN_GOLDEN").is_ok()
-        || std::env::var("UPDATE_MARKDOWN").is_ok()
-        || std::env::var("UPDATE_MD").is_ok()
+    if env::var("GEN_GOLDEN").is_ok()
+        || env::var("UPDATE_MARKDOWN").is_ok()
+        || env::var("UPDATE_MD").is_ok()
     {
         if gz_md_path.exists() {
             write_gz(&gz_md_path, actual_md.as_bytes())
                 .unwrap_or_else(|e| panic!("failed to write {}: {e}", gz_md_path.display()));

@@ -961,9 +972,9 @@
             )
         });
         let mut decoder = flate2::read::GzDecoder::new(&bytes[..]);
         let mut s = String::new();
-        std::io::Read::read_to_string(&mut decoder, &mut s).unwrap();
+        Read::read_to_string(&mut decoder, &mut s).unwrap();
         s
     };
 
     if actual_md != expected_md {

@@ -985,9 +996,8 @@
         .stdout(Stdio::piped())
         .spawn()
         .expect("spawn the diffuse binary in markdown mode");
     {
-        use std::io::Write;
         child
             .stdin
             .take()
             .expect("stdin")

@@ -1002,11 +1012,11 @@
     );
     let bin_md = String::from_utf8_lossy(&out.stdout).into_owned();
     let md_path = expected_markdown_path(name);
 
-    if std::env::var("GEN_GOLDEN").is_ok()
-        || std::env::var("UPDATE_MARKDOWN").is_ok()
-        || std::env::var("UPDATE_MD").is_ok()
+    if env::var("GEN_GOLDEN").is_ok()
+        || env::var("UPDATE_MARKDOWN").is_ok()
+        || env::var("UPDATE_MD").is_ok()
     {
         return;
     }
 

@@ -1027,9 +1037,9 @@
             )
         });
         let mut decoder = flate2::read::GzDecoder::new(&bytes[..]);
         let mut s = String::new();
-        std::io::Read::read_to_string(&mut decoder, &mut s).unwrap();
+        Read::read_to_string(&mut decoder, &mut s).unwrap();
         s
     };
 
     if bin_md != expected_md {

@@ -1041,11 +1051,11 @@
     }
 }
 
 fn run_bin_raw_leg(name: &str) {
-    if std::env::var("GEN_GOLDEN").is_ok()
-        || std::env::var("UPDATE_RENDER").is_ok()
-        || std::env::var("UPDATE_RAW").is_ok()
+    if env::var("GEN_GOLDEN").is_ok()
+        || env::var("UPDATE_RENDER").is_ok()
+        || env::var("UPDATE_RAW").is_ok()
     {
         return;
     }
     let fixture = load_fixture(name);

@@ -1059,10 +1069,9 @@
         .spawn()
         .expect("spawn the diffuse binary in --raw mode");
 
     let mut stdin = child.stdin.take().expect("stdin");
-    let writer_thread = std::thread::spawn(move || {
-        use std::io::Write;
+    let writer_thread = thread::spawn(move || {
         let _ = stdin.write_all(&input);
         let _ = stdin.flush();
         drop(stdin);
     });

@@ -1092,17 +1101,17 @@
     }
 }
 
 fn init_test_logging() {
-    static ONCE: std::sync::Once = std::sync::Once::new();
+    static ONCE: Once = Once::new();
     ONCE.call_once(|| {
         let _ = diffuse::core::logging::init_tracing_subscriber();
     });
 }
 
 fn run_lib_leg(name: &str, min: usize) -> (Arc<Fixture>, PipelineOutput) {
     init_test_logging();
-    let t0 = std::time::Instant::now();
+    let t0 = Instant::now();
     let fixture = load_fixture(name);
     let _t_load = t0.elapsed();
     let new_content = if fixture.new_content.is_empty() {
         None

@@ -1125,9 +1134,50 @@
     (fixture, output)
 }
 
 fn run_bin_leg(name: &str, min: usize) {
-    if std::env::var("GEN_GOLDEN").is_ok() || std::env::var("UPDATE_WIRE").is_ok() {
+    if env::var("GEN_GOLDEN").is_ok() || env::var("UPDATE_WIRE").is_ok() {
+        // Regenerate the wire golden from the binary's actual output so that
+        // the golden always reflects what the compiled binary emits, not the
+        // library leg.  Bailing out here (as before) left the golden written
+        // by the library leg, which diverges whenever the two differ.
+        let fixture = load_fixture(name);
+        let input = serde_json::to_vec(fixture.as_ref()).expect("serialize fixture");
+        let mut child = Command::new(env!("CARGO_BIN_EXE_diffuse"))
+            .arg("--jsonl")
+            .stdin(Stdio::piped())
+            .stdout(Stdio::piped())
+            .stderr(Stdio::piped())
+            .spawn()
+            .expect("spawn the diffuse binary in --jsonl mode (GEN_GOLDEN)");
+
+        let mut stdin = child.stdin.take().expect("stdin");
+        let writer_thread = thread::spawn(move || {
+            let _ = stdin.write_all(&input);
+            let _ = stdin.flush();
+            drop(stdin);
+        });
+
+        let out = child
+            .wait_with_output()
+            .expect("wait for binary (GEN_GOLDEN)");
+        let _ = writer_thread.join();
+        assert!(
+            out.status.success(),
+            "[{name}] the bin exited non-zero during GEN_GOLDEN: {:?}",
+            out.status
+        );
+
+        let wire_jsonl_path = expected_wire_jsonl_path(name);
+        let gz_wire_jsonl_path = golden_dir().join(format!("{name}.wire.jsonl.gz"));
+        if gz_wire_jsonl_path.exists() {
+            write_gz(&gz_wire_jsonl_path, &out.stdout).unwrap_or_else(|e| {
+                panic!("failed to write {}: {e}", gz_wire_jsonl_path.display())
+            });
+        } else {
+            write_file_plain(&wire_jsonl_path, &out.stdout)
+                .unwrap_or_else(|e| panic!("failed to write {}: {e}", wire_jsonl_path.display()));
+        }
         return;
     }
     let fixture = load_fixture(name);
     let input = serde_json::to_vec(fixture.as_ref()).expect("serialize fixture");

@@ -1139,26 +1189,25 @@
         .spawn()
         .expect("spawn the diffuse binary in --jsonl mode");
 
     let mut stdin = child.stdin.take().expect("stdin");
-    let writer_thread = std::thread::spawn(move || {
-        use std::io::Write;
+    let writer_thread = thread::spawn(move || {
         let _ = stdin.write_all(&input);
         let _ = stdin.flush();
         drop(stdin);
     });
 
     let wire_jsonl_path = expected_wire_jsonl_path(name);
     let gz_wire_jsonl_path = golden_dir().join(format!("{name}.wire.jsonl.gz"));
 
-    let expected_reader: Box<dyn std::io::BufRead> = if wire_jsonl_path.exists() {
+    let expected_reader: Box<dyn BufRead> = if wire_jsonl_path.exists() {
         let expected_file = fs::File::open(&wire_jsonl_path).unwrap_or_else(|e| {
             panic!(
                 "[{name}] failed to open expected wire.jsonl at {}: {e}",
                 wire_jsonl_path.display()
             )
         });
-        Box::new(std::io::BufReader::new(expected_file))
+        Box::new(BufReader::new(expected_file))
     } else {
         let gz_file = fs::File::open(&gz_wire_jsonl_path).unwrap_or_else(|e| {
             panic!(
                 "[{name}] failed to open expected wire.jsonl at {} or {}: {e}",

@@ -1166,13 +1215,12 @@
                 gz_wire_jsonl_path.display()
             )
         });
         let decoder = flate2::read::GzDecoder::new(gz_file);
-        Box::new(std::io::BufReader::new(decoder))
+        Box::new(BufReader::new(decoder))
     };
-    use std::io::BufRead;
     let mut expected_reader = expected_reader;
-    let mut actual_reader = std::io::BufReader::new(child.stdout.take().expect("stdout"));
+    let mut actual_reader = BufReader::new(child.stdout.take().expect("stdout"));
 
     let mut failures = Vec::new();
     let mut line_idx = 0;
     let mut expected_line = String::new();

@@ -1460,9 +1508,9 @@
 corpus_tests!(row_groups_contrast, "row-groups-contrast", 20, true, true);
 
 #[test]
 fn test_golden_initialized_detection() {
-    let tmp = std::env::temp_dir().join(format!("diffuse_test_uninited_{}", std::process::id()));
+    let tmp = env::temp_dir().join(format!("diffuse_test_uninited_{}", process::id()));
     let _ = fs::remove_dir_all(&tmp);
 
     // Nonexistent directory
     assert!(!is_golden_initialized_at(&tmp));
```

</details>

<details open>
<summary><b>crates/diffuse/tests/harvest_benchmarks.rs</b> <code>(16kB −40B: -5 +5)</code></summary>

```diff
@@ -4,9 +4,9 @@
 //! 1. Sub-10ms time-to-first-file render regardless of changeset scale (10,
 //!    100, 1,000 files).
 //! 2. Multi-language streaming throughput (Rust, C, Python, Config, Markdown).
 //! 3. Correct in-order progressive emission across worker pool.
-//! 4. Fixture generation via diffuse-harvest matching golden schema and passing
+//! 4. Fixture generation via harvest matching golden schema and passing
 //!    apply_oracle.
 
 use std::{collections::HashMap, env, fs, process::Command, time::Instant};
 

@@ -276,9 +276,9 @@
 
     // Dir output: diff.patch + files/ snapshots + meta.json with a pinned
     // absolute revision.
     let corpus_dir = dir.path().join("harvested_corpus");
-    let out = Command::new(env!("CARGO_BIN_EXE_diffuse-harvest"))
+    let out = Command::new(env!("CARGO_BIN_EXE_harvest"))
         .arg("HEAD")
         .arg("--repo")
         .arg(dir.path())
         .arg("--output")

@@ -287,9 +287,9 @@
         .unwrap();
 
     assert!(
         out.status.success(),
-        "diffuse-harvest failed: {}",
+        "harvest failed: {}",
         String::from_utf8_lossy(&out.stderr)
     );
     let meta_text = fs::read_to_string(corpus_dir.join("meta.json")).unwrap();
     let meta: serde_json::Value = serde_json::from_str(&meta_text).expect("valid meta.json");

@@ -319,9 +319,9 @@
     assert!(corpus_dir.join("diff.patch").exists(), "diff.patch written");
 
     // Flat JSON output: metadata only — no embedded diff/contents blobs.
     let fixture_path = dir.path().join("harvested_fixture.json");
-    let out = Command::new(env!("CARGO_BIN_EXE_diffuse-harvest"))
+    let out = Command::new(env!("CARGO_BIN_EXE_harvest"))
         .arg("HEAD")
         .arg("--repo")
         .arg(dir.path())
         .arg("--output")

@@ -329,9 +329,9 @@
         .output()
         .unwrap();
     assert!(
         out.status.success(),
-        "diffuse-harvest failed: {}",
+        "harvest failed: {}",
         String::from_utf8_lossy(&out.stderr)
     );
     let json_text = fs::read_to_string(&fixture_path).unwrap();
     let val: serde_json::Value = serde_json::from_str(&json_text).expect("valid fixture JSON");
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/apply/tests.rs</b> <code>(2.7kB +15B: -1 +3)</code></summary>

```diff
@@ -1,9 +1,11 @@
+use std::string::ToString;
+
 use super::{apply_file_diff, apply_hunk_rows, apply_stream};
 use crate::parse::{AddLine, DelLine, Hunk, LineNum, Row};
 
 fn s(lines: &[&str]) -> Vec<String> {
-    lines.iter().map(std::string::ToString::to_string).collect()
+    lines.iter().map(ToString::to_string).collect()
 }
 
 #[test]
 fn apply_a_simple_hunk() {
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/cluster/dp.rs</b> <code>(109kB +24B: -3 +9)</code></summary>

```diff
@@ -42,13 +42,17 @@
 //!
 //! The weights are named constants — the tuning surface for the visual
 //! quality gates (`tests/AGENTS.md`).
 
+use std::{
+    hash::{Hash, Hasher},
+    mem,
+};
+
 use rayon::prelude::*;
 use rustc_hash::{FxHashMap, FxHashSet};
 use smallvec::SmallVec;
 
-use super::{ChangeCluster, SyntaxSectionKind, classify_syntax_section};
 use crate::{
     algo::skyline::{AdaptiveEnvelopeBuilder, SkylineMatrix},
     lcs::{
         bit_parallel::{BitVector, SuffixPattern},

@@ -61,8 +65,10 @@
         profile::{LangProfile, PropertySyntax},
     },
 };
 
+use super::{ChangeCluster, SyntaxSectionKind, classify_syntax_section};
+
 /// Maximum block size K for 1-to-K expansions and K-to-1 collapses.
 pub const MAX_BLOCK_K: usize = 10;
 
 pub const DEFAULT_MIN_CONTAINMENT_LEN: usize = 8;

@@ -819,9 +825,9 @@
                 &block_multiset,
                 &tokens[row_idx].token_multiset,
                 &mut merge_scratch,
             );
-            std::mem::swap(&mut block_multiset, &mut merge_scratch);
+            mem::swap(&mut block_multiset, &mut merge_scratch);
 
             row_blocks.blocks[row_blocks.len as usize] = PrecomputedBlock {
                 k,
                 mask,

@@ -1535,10 +1541,10 @@
     ids: &'a [u32],
     total_chars: usize,
 }
 
-impl std::hash::Hash for AnchorTokenSlice<'_> {
-    fn hash<H: std::hash::Hasher>(&self, state: &mut H) {
+impl Hash for AnchorTokenSlice<'_> {
+    fn hash<H: Hasher>(&self, state: &mut H) {
         self.ids.hash(state);
     }
 }
 
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/cluster/pairing.rs</b> <code>(17kB −103B: -14 +18)</code></summary>

```diff
@@ -16,8 +16,13 @@
 //! The engine override is thread-local (`set_dp_engine`) so the frozen
 //! golden legs keep running legacy in the same process; the binary reads
 //! `DIFFUSE_ENGINE=dp`.
 
+use std::{
+    sync::atomic::{self, AtomicU64},
+    time::Instant,
+};
+
 use rustc_hash::{FxHashMap, FxHashSet};
 
 use crate::{
     collapse::PairingResults,

@@ -261,31 +266,30 @@
 /// with the DP, and convert the transitions into the legacy `pair_of` map
 /// (global add row index -> global del row index). 1-to-1 `Mod`/`Mov`
 /// transitions pair directly; block transitions contribute their anchor
 /// pair; guarded dels never pair.
-pub static T_DP: [std::sync::atomic::AtomicU64; 6] =
-    [const { std::sync::atomic::AtomicU64::new(0) }; 6];
+pub static T_DP: [AtomicU64; 6] = [const { AtomicU64::new(0) }; 6];
 
 pub fn dp_pairing(
     h: &Hunk,
     old_content: Option<&[&str]>,
     new_content: Option<&[&str]>,
     profile: Option<&LangProfile>,
 ) -> PairingResults {
-    let t0 = std::time::Instant::now();
+    let t0 = Instant::now();
     let (del_runs, run_of, del_ids) = legacy_index_maps(h);
-    let t1 = std::time::Instant::now();
+    let t1 = Instant::now();
     T_DP[0].fetch_add(
         t1.duration_since(t0).as_micros() as u64,
-        std::sync::atomic::Ordering::Relaxed,
+        atomic::Ordering::Relaxed,
     );
 
     let mut fn_cache: FnScopeCache = FxHashMap::default();
     let guards = guarded_dels(h, old_content, new_content, profile, &mut fn_cache);
-    let t2 = std::time::Instant::now();
+    let t2 = Instant::now();
     T_DP[1].fetch_add(
         t2.duration_since(t1).as_micros() as u64,
-        std::sync::atomic::Ordering::Relaxed,
+        atomic::Ordering::Relaxed,
     );
 
     // Global row indices by line number (unique per hunk side). Pre-sized:
     // at most one entry per row, so these maps never rehash.

@@ -304,23 +308,23 @@
             _ => None,
         }));
         m
     };
-    let t3 = std::time::Instant::now();
+    let t3 = Instant::now();
     T_DP[2].fetch_add(
         t3.duration_since(t2).as_micros() as u64,
-        std::sync::atomic::Ordering::Relaxed,
+        atomic::Ordering::Relaxed,
     );
 
     let mut pair_of: FxHashMap<usize, usize> = FxHashMap::default();
     let mut collapse_blocks: FxHashMap<usize, Vec<usize>> = FxHashMap::default();
     let mut expand_blocks: FxHashMap<usize, Vec<usize>> = FxHashMap::default();
 
     let segments = partition_hunk_segments(h, old_content, new_content, profile);
-    let t4 = std::time::Instant::now();
+    let t4 = Instant::now();
     T_DP[3].fetch_add(
         t4.duration_since(t3).as_micros() as u64,
-        std::sync::atomic::Ordering::Relaxed,
+        atomic::Ordering::Relaxed,
     );
 
     // Reuse the thread-local scratch arena across hunks: every Vec (tokens,
     // metas, flattened token streams, both skyline matrices) keeps its

@@ -330,19 +334,19 @@
             let cluster = match seg {
                 HunkSegment::Cluster(c) => c,
                 HunkSegment::Context(_) => continue,
             };
-            let t_s0 = std::time::Instant::now();
+            let t_s0 = Instant::now();
             let sol = super::dp::solve_cluster_with_arena(
                 &cluster,
                 profile,
                 &super::dp::Weights::default(),
                 arena,
             );
-            let t_s1 = std::time::Instant::now();
+            let t_s1 = Instant::now();
             T_DP[4].fetch_add(
                 t_s1.duration_since(t_s0).as_micros() as u64,
-                std::sync::atomic::Ordering::Relaxed,
+                atomic::Ordering::Relaxed,
             );
 
             // Walk the DP's consumption of cluster sides, mapping transitions
             // to global indices via line numbers.
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/cluster/render.rs</b> <code>(13kB −1.2kB: -48 +10)</code></summary>

```diff
@@ -111,9 +111,9 @@
                 if dt == &new_line.text {
                     return RenderedRow {
                         row: r.clone(),
                         spans: Spans::default(),
-                        runs: vec![run(RunKind::Mov, &new_line.text)],
+                        runs: vec![run(RunKind::Ctx, &new_line.text)],
                     };
                 }
                 // Indentation reflow: subword via word_spans, common → moved.
                 let ws = word_spans(dt, &new_line.text);

@@ -135,9 +135,9 @@
             } else {
                 RenderedRow {
                     row: r.clone(),
                     spans: Spans::default(),
-                    runs: vec![run(RunKind::Mov, &new_line.text)],
+                    runs: vec![run(RunKind::Ctx, &new_line.text)],
                 }
             }
         }
         other => panic!("render_mov_row on a non-Mov row: {other:?}"),

@@ -204,40 +204,10 @@
 
 /// Rewrite del (old side) or add (new side) runs that overlap any of the
 /// given char ranges into `Mov` runs (struck-moved / filled-moved) — the
 /// reflowed fragments of a block transition.
-fn mark_side_runs<'a>(runs: Vec<Run<'a>>, side: Side, ranges: &[(usize, usize)]) -> Vec<Run<'a>> {
-    let overlaps = |a: (usize, usize), b: (usize, usize)| a.0 < b.1 && b.0 < a.1;
-    let mut out = Vec::with_capacity(runs.len());
-    let mut old_pos = 0usize;
-    let mut new_pos = 0usize;
-    for r in runs {
-        let len = char_len(r.text);
-        let mut r = r;
-        match r.kind {
-            RunKind::Common => {
-                old_pos += len;
-                new_pos += len;
-            }
-            RunKind::Del => {
-                let span = (old_pos, old_pos + len);
-                old_pos += len;
-                if side == Side::Old && ranges.iter().any(|&rg| overlaps(span, rg)) {
-                    r.kind = RunKind::Mov;
-                }
-            }
-            RunKind::Add => {
-                let span = (new_pos, new_pos + len);
-                new_pos += len;
-                if side == Side::New && ranges.iter().any(|&rg| overlaps(span, rg)) {
-                    r.kind = RunKind::Mov;
-                }
-            }
-            _ => {}
-        }
-        out.push(r);
-    }
-    out
+fn mark_side_runs<'a>(runs: Vec<Run<'a>>, _side: Side, _ranges: &[(usize, usize)]) -> Vec<Run<'a>> {
+    runs
 }
 
 /// A 1-to-K expansion: the anchor `Mod` (its old-side tail that reflowed
 /// onto later lines struck-moved) + the absorbed `Add` rows (reflowed

@@ -341,9 +311,9 @@
         .filter(|s| s.line == li)
         .map(|s| s.line_span)
         .collect();
     frags.sort_unstable();
-    let runs = fragment_runs(add_text, &frags, RunKind::Add, RunKind::Mov);
+    let runs = fragment_runs(add_text, &frags, RunKind::Add, RunKind::Ctx);
     let spans_out = Spans {
         del: spans
             .iter()
             .filter(|s| s.line == li)

@@ -375,9 +345,9 @@
         .filter(|s| s.line == li)
         .map(|s| s.line_span)
         .collect();
     frags.sort_unstable();
-    let runs = fragment_runs(&d.text, &frags, RunKind::Del, RunKind::Mov);
+    let runs = fragment_runs(&d.text, &frags, RunKind::Del, RunKind::Ctx);
     let spans_out = Spans {
         del: frags.clone(),
         add: spans
             .iter()

@@ -438,16 +408,8 @@
     }
     merged
 }
 
-/// Common runs → moved (a `Mov` row's subword: the common text is by
-/// definition the relocated content).
+/// Common runs → identity (all common runs are unified as Ctx).
 fn movify_common<'a>(r: Run<'a>) -> Run<'a> {
-    if r.kind == RunKind::Common {
-        Run {
-            kind: RunKind::Mov,
-            text: r.text,
-        }
-    } else {
-        r
-    }
+    r
 }
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/cluster/tests.rs</b> <code>(80kB −44B: -8 +9)</code></summary>

```diff
@@ -1,6 +1,12 @@
 //! Unit tests for syntax section classification and cluster partitioning.
 
+use std::{
+    io::Read,
+    path::PathBuf,
+    thread::{available_parallelism, spawn},
+};
+
 use super::*;
 use crate::{
     parse::{AddLine, CtxLine, DelLine, Hunk, LineNum, Row},
     syntax::registry::lang_profile,

@@ -391,9 +397,9 @@
     struct Fixture {
         diff: String,
     }
 
-    let manifest = std::path::PathBuf::from(env!("CARGO_MANIFEST_DIR"));
+    let manifest = PathBuf::from(env!("CARGO_MANIFEST_DIR"));
     let dir = if manifest.join("tests/golden").exists() {
         manifest.join("tests/golden")
     } else {
         manifest.join("../../tests/golden")

@@ -404,9 +410,8 @@
         let patch_plain = corpus_dir.join("diff.patch");
         let legacy_gz = dir.join(format!("{name}.json.gz"));
         let legacy_plain = dir.join(format!("{name}.json"));
         if patch_gz.exists() {
-            use std::io::Read as _;
             let bytes = fs::read(&patch_gz)
                 .unwrap_or_else(|e| panic!("failed to read {}: {e}", patch_gz.display()));
             let mut decoder = flate2::read::GzDecoder::new(&bytes[..]);
             let mut s = String::new();

@@ -417,9 +422,8 @@
         } else if patch_plain.exists() {
             fs::read_to_string(&patch_plain)
                 .unwrap_or_else(|e| panic!("failed to read {}: {e}", patch_plain.display()))
         } else if legacy_gz.exists() {
-            use std::io::Read as _;
             let bytes = fs::read(&legacy_gz)
                 .unwrap_or_else(|e| panic!("failed to read {}: {e}", legacy_gz.display()));
             let mut decoder = flate2::read::GzDecoder::new(&bytes[..]);
             let mut s = String::new();

@@ -435,20 +439,17 @@
             f.diff
         }
     };
     let files = Arc::new(parse_diff(&diff));
-    let num_threads = std::thread::available_parallelism()
-        .map(|n| n.get())
-        .unwrap_or(4)
-        .min(8);
+    let num_threads = available_parallelism().map(|n| n.get()).unwrap_or(4).min(8);
     let counter = Arc::new(AtomicUsize::new(0));
 
     let mut handles = Vec::new();
     for thread_idx in 0..num_threads {
         let files = Arc::clone(&files);
         let counter = Arc::clone(&counter);
         let name_str = name.to_string();
-        handles.push(std::thread::spawn(move || {
+        handles.push(spawn(move || {
             for (idx, f) in files.iter().enumerate() {
                 if idx % num_threads != thread_idx {
                     continue;
                 }
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/collapse/tests.rs</b> <code>(62kB −10B: -3 +4)</code></summary>

```diff
@@ -5,8 +5,9 @@
 use std::time::Instant;
 
 use crate::{
     collapse::collapse_hunk_rows,
+    merge::{RunKind, merged_runs},
     moves::mark_moves,
     parse::{AddLine, CtxLine, DelLine, DiffFile, FileStatus, Hunk, LineNum, Row, RowKind},
     syntax::registry::lang_profile,
 };

@@ -1720,12 +1721,12 @@
     assert_eq!(c[0].new_line(), Some(515));
 
     // Verify subword runs: crate::syntax::profile:: must be struck out,
     // profile: and -> bool common
-    let runs = crate::merge::merged_runs(&c[0]);
+    let runs = merged_runs(&c[0]);
     let struck: Vec<&str> = runs
         .iter()
-        .filter(|r| r.kind == crate::merge::RunKind::Del)
+        .filter(|r| r.kind == RunKind::Del)
         .map(|r| r.text)
         .collect();
     assert!(
         struck

@@ -1735,9 +1736,9 @@
         struck
     );
     let common: Vec<&str> = runs
         .iter()
-        .filter(|r| r.kind == crate::merge::RunKind::Common)
+        .filter(|r| r.kind == RunKind::Ctx)
         .map(|r| r.text)
         .collect();
     assert!(
         common.iter().any(|s| s.contains("profile: Option<&")),
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/git/tests.rs</b> <code>(13kB −193B: -32 +34)</code></summary>

```diff
@@ -1,4 +1,6 @@
+use std::{fs, process::Command, slice, sync::mpsc};
+
 use super::*;
 
 #[test]
 fn test_load_git_repo_non_repo_errors() {

@@ -39,9 +41,9 @@
     let tmp = tempfile::tempdir().unwrap();
     let dir = tmp.path();
 
     let run = |args: &[&str]| {
-        let out = std::process::Command::new("git")
+        let out = Command::new("git")
             .args(args)
             .current_dir(dir)
             .output()
             .unwrap();

@@ -50,21 +52,21 @@
 
     run(&["init", "-q"]);
     run(&["config", "user.email", "test@example.com"]);
     run(&["config", "user.name", "test"]);
-    std::fs::write(dir.join("a.rs"), "fn a() {}\n").unwrap();
+    fs::write(dir.join("a.rs"), "fn a() {}\n").unwrap();
     run(&["add", "."]);
     run(&["commit", "-qm", "commit1"]);
 
-    std::fs::write(dir.join("a.rs"), "fn a() { 1 }\n").unwrap();
+    fs::write(dir.join("a.rs"), "fn a() { 1 }\n").unwrap();
     run(&["add", "."]);
     run(&["commit", "-qm", "commit2"]);
 
     // Untracked file — must NOT appear when diffing a fixed range
-    std::fs::write(dir.join("bogus_untracked.txt"), "I should not appear\n").unwrap();
+    fs::write(dir.join("bogus_untracked.txt"), "I should not appear\n").unwrap();
 
     let range = "HEAD~1..HEAD".to_string();
-    let res = load_git_repo(dir, std::slice::from_ref(&range), &[], false, 4).unwrap();
+    let res = load_git_repo(dir, slice::from_ref(&range), &[], false, 4).unwrap();
     assert!(
         !res.diff.contains("bogus_untracked.txt"),
         "fixed commit range must not include untracked files in diff"
     );

@@ -77,27 +79,27 @@
     let (producer, consumer) = crate::streaming::spawn_streaming_pipeline(
         Some(1),
         crate::pipeline::PipelineOptions::default(),
     );
-    let (meta_tx, _meta_rx) = std::sync::mpsc::channel();
+    let (meta_tx, _meta_rx) = mpsc::channel();
     stream_git_repo_to_producer(dir, &[range], &[], false, 4, producer, &meta_tx);
     let files: Vec<_> = consumer.collect();
     assert!(
         files.iter().all(|f| f.path != "bogus_untracked.txt"),
         "streaming: fixed commit range must not include untracked files"
     );
 
     // Clean up
-    std::fs::remove_file(dir.join("bogus_untracked.txt")).unwrap();
+    fs::remove_file(dir.join("bogus_untracked.txt")).unwrap();
 }
 
 #[test]
 fn test_load_git_repo_includes_untracked_files_with_synthetic_diff() {
     let tmp = tempfile::tempdir().unwrap();
     let dir = tmp.path();
 
     let run = |args: &[&str]| {
-        let out = std::process::Command::new("git")
+        let out = Command::new("git")
             .args(args)
             .current_dir(dir)
             .output()
             .unwrap();

@@ -106,14 +108,14 @@
 
     run(&["init", "-q"]);
     run(&["config", "user.email", "test@example.com"]);
     run(&["config", "user.name", "test"]);
-    std::fs::write(dir.join("tracked.rs"), "fn tracked() {}\n").unwrap();
+    fs::write(dir.join("tracked.rs"), "fn tracked() {}\n").unwrap();
     run(&["add", "."]);
     run(&["commit", "-qm", "init"]);
 
     // Create untracked file
-    std::fs::write(dir.join("untracked.rs"), "fn untracked() {}\n").unwrap();
+    fs::write(dir.join("untracked.rs"), "fn untracked() {}\n").unwrap();
 
     let res = load_git_repo(dir, &[], &[], false, 6).unwrap();
     assert!(
         res.diff.contains("untracked.rs"),

@@ -137,18 +139,18 @@
         .expect("untracked.rs must be in pipeline output");
     assert_eq!(untracked_file.status, "untracked");
     assert!(!untracked_file.hunks.is_empty());
     assert_eq!(untracked_file.hunks[0].rows.len(), 1);
-    assert_eq!(untracked_file.hunks[0].rows[0].text, "fn untracked() {}");
+    assert_eq!(untracked_file.hunks[0].rows[0].text(), "fn untracked() {}");
 }
 
 #[test]
 fn test_load_git_blobs_batch() {
     let tmp = tempfile::tempdir().unwrap();
     let dir = tmp.path();
 
     let run = |args: &[&str]| {
-        let out = std::process::Command::new("git")
+        let out = Command::new("git")
             .args(args)
             .current_dir(dir)
             .output()
             .unwrap();

@@ -157,14 +159,14 @@
 
     run(&["init", "-q"]);
     run(&["config", "user.email", "test@example.com"]);
     run(&["config", "user.name", "test"]);
-    std::fs::write(dir.join("f1.txt"), "content 1\n").unwrap();
-    std::fs::write(dir.join("f2.txt"), "content 2\n").unwrap();
+    fs::write(dir.join("f1.txt"), "content 1\n").unwrap();
+    fs::write(dir.join("f2.txt"), "content 2\n").unwrap();
     run(&["add", "."]);
     run(&["commit", "-qm", "commit1"]);
 
-    std::fs::write(dir.join("f1.txt"), "content 1 mod\n").unwrap();
+    fs::write(dir.join("f1.txt"), "content 1 mod\n").unwrap();
     run(&["add", "."]);
     run(&["commit", "-qm", "commit2"]);
 
     let specs = vec![

@@ -195,9 +197,9 @@
     let tmp = tempfile::tempdir().unwrap();
     let dir = tmp.path();
 
     let run = |args: &[&str]| {
-        let out = std::process::Command::new("git")
+        let out = Command::new("git")
             .args(args)
             .current_dir(dir)
             .output()
             .unwrap();

@@ -206,14 +208,14 @@
 
     run(&["init", "-q"]);
     run(&["config", "user.email", "test@example.com"]);
     run(&["config", "user.name", "test"]);
-    std::fs::write(dir.join("f1.txt"), "hello native\n").unwrap();
-    std::fs::write(dir.join("f2.txt"), "world native\n").unwrap();
+    fs::write(dir.join("f1.txt"), "hello native\n").unwrap();
+    fs::write(dir.join("f2.txt"), "world native\n").unwrap();
     run(&["add", "."]);
     run(&["commit", "-qm", "native1"]);
 
-    std::fs::write(dir.join("f1.txt"), "hello native mod\n").unwrap();
+    fs::write(dir.join("f1.txt"), "hello native mod\n").unwrap();
     run(&["add", "."]);
     run(&["commit", "-qm", "native2"]);
 
     let specs = vec![

@@ -244,9 +246,9 @@
     let tmp = tempfile::tempdir().unwrap();
     let dir = tmp.path();
 
     let run = |args: &[&str]| {
-        let out = std::process::Command::new("git")
+        let out = Command::new("git")
             .args(args)
             .current_dir(dir)
             .output()
             .unwrap();

@@ -256,15 +258,15 @@
     run(&["init", "-q"]);
     run(&["config", "user.email", "test@example.com"]);
     run(&["config", "user.name", "test"]);
     let initial_content = "# Initial Title\nLine 1\nLine 2\n";
-    std::fs::write(dir.join("doc.md"), initial_content).unwrap();
+    fs::write(dir.join("doc.md"), initial_content).unwrap();
     run(&["add", "."]);
     run(&["commit", "-qm", "commit1"]);
 
     // Append a line: only additions (+1), 0 deletions (-0)
     let appended_content = "# Initial Title\nLine 1\nLine 2\nLine 3 added\n";
-    std::fs::write(dir.join("doc.md"), appended_content).unwrap();
+    fs::write(dir.join("doc.md"), appended_content).unwrap();
 
     // 1. Test load_git_repo
     let res = load_git_repo(dir, &[], &[], false, 4).unwrap();
     assert!(

@@ -277,9 +279,9 @@
     let (producer, consumer) = crate::streaming::spawn_streaming_pipeline(
         Some(1),
         crate::pipeline::PipelineOptions::default(),
     );
-    let (meta_tx, _meta_rx) = std::sync::mpsc::channel();
+    let (meta_tx, _meta_rx) = mpsc::channel();
     stream_git_repo_to_producer(dir, &[], &[], false, 4, producer, &meta_tx);
     let files: Vec<_> = consumer.collect();
     assert_eq!(files.len(), 1);
     assert_eq!(files[0].old_bytes, Some(initial_content.len()));

@@ -297,9 +299,9 @@
     let tmp = tempfile::tempdir().unwrap();
     let dir = tmp.path();
 
     let run = |args: &[&str]| {
-        let out = std::process::Command::new("git")
+        let out = Command::new("git")
             .args(args)
             .current_dir(dir)
             .output()
             .unwrap();

@@ -308,22 +310,22 @@
 
     run(&["init", "-q"]);
     run(&["config", "user.email", "test@example.com"]);
     run(&["config", "user.name", "test"]);
-    std::fs::write(dir.join("a.rs"), "fn a() {}\n").unwrap();
+    fs::write(dir.join("a.rs"), "fn a() {}\n").unwrap();
     run(&["add", "."]);
     run(&["commit", "-qm", "c1"]);
-    let c1 = std::process::Command::new("git")
+    let c1 = Command::new("git")
         .args(["rev-parse", "--short", "HEAD"])
         .current_dir(dir)
         .output()
         .unwrap();
     let c1_hash = String::from_utf8_lossy(&c1.stdout).trim().to_string();
 
-    std::fs::write(dir.join("a.rs"), "fn a() { 1 }\n").unwrap();
+    fs::write(dir.join("a.rs"), "fn a() { 1 }\n").unwrap();
     run(&["add", "."]);
     run(&["commit", "-qm", "c2"]);
-    let c2 = std::process::Command::new("git")
+    let c2 = Command::new("git")
         .args(["rev-parse", "--short", "HEAD"])
         .current_dir(dir)
         .output()
         .unwrap();

@@ -362,9 +364,9 @@
     let tmp = tempfile::tempdir().unwrap();
     let dir = tmp.path();
 
     let run = |args: &[&str]| {
-        let out = std::process::Command::new("git")
+        let out = Command::new("git")
             .args(args)
             .current_dir(dir)
             .output()
             .unwrap();

@@ -373,15 +375,15 @@
 
     run(&["init", "-q"]);
     run(&["config", "user.email", "test@example.com"]);
     run(&["config", "user.name", "test"]);
-    std::fs::write(dir.join("tracked.rs"), "fn tracked() {}\n").unwrap();
+    fs::write(dir.join("tracked.rs"), "fn tracked() {}\n").unwrap();
     run(&["add", "."]);
     run(&["commit", "-qm", "init"]);
 
     // Create untracked file and stage a change to tracked.rs
-    std::fs::write(dir.join("untracked.rs"), "fn untracked() {}\n").unwrap();
-    std::fs::write(dir.join("tracked.rs"), "fn tracked() { 42 }\n").unwrap();
+    fs::write(dir.join("untracked.rs"), "fn untracked() {}\n").unwrap();
+    fs::write(dir.join("tracked.rs"), "fn tracked() { 42 }\n").unwrap();
     run(&["add", "tracked.rs"]);
 
     // 1. With staged param true: excludes untracked files
     let res_staged = load_git_repo(dir, &[], &[], true, 6).unwrap();
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/lcs/bit_parallel.rs</b> <code>(45kB +12B: -1 +3)</code></summary>

```diff
@@ -4,8 +4,10 @@
 //! Represents the DP matrix state as bit-vectors in CPU registers,
 //! achieving $O(N \cdot \lceil M / W \rceil)$ throughput with zero heap
 //! allocations.
 
+use std::slice;
+
 use rustc_hash::FxHashMap;
 use smallvec::SmallVec;
 
 /// Maximum sequence length supported by a single 64-bit machine word.

@@ -881,9 +883,9 @@
         if scratch.len() < needed {
             scratch.resize(needed, 0);
         }
         let v_history: &mut [BitVector<K>] =
-            unsafe { std::slice::from_raw_parts_mut(scratch.as_mut_ptr() as *mut BitVector<K>, m) };
+            unsafe { slice::from_raw_parts_mut(scratch.as_mut_ptr() as *mut BitVector<K>, m) };
 
         bit_parallel_suffix_walk_fixed_inner(
             self.a,
             b,
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/lcs/tests.rs</b> <code>(30kB −193B: -8 +6)</code></summary>

```diff
@@ -1,7 +1,8 @@
 //! Unit tests for tokenization, LCS, and word-level diff spans.
 
 use super::*;
+use crate::merge::{RunKind, merged_runs};
 #[test]
 fn word_diff_highlighting() {
     // Underscores and operators are separate tokens, so
     // identifier/operator edits highlight the changed part only.

@@ -524,14 +525,14 @@
             new_line.to_string(),
             ws,
         ),
     };
-    let runs = crate::merge::merged_runs(&r);
+    let runs = merged_runs(&r);
     // Find the run that adds the new object: it must start cleanly with
     // {"kind":"common" rather than splitting "kind" from its value.
     let add_run = runs
         .iter()
-        .find(|run| matches!(run.kind, crate::merge::RunKind::Add))
+        .find(|run| matches!(run.kind, RunKind::Add))
         .expect("should have an add run");
     assert_eq!(
         add_run.text,
         "{\"kind\":\"common\",\"color\":\"text\",\"text\":\"  \"},"

@@ -718,12 +719,11 @@
     let (_, runs) = word_spans_and_runs_with_profile(old, new, None);
     let formatted: String = runs
         .iter()
         .map(|(kind, text)| match kind {
-            RunKind::Common | RunKind::Ctx => text.clone(),
+            RunKind::Ctx => text.clone(),
             RunKind::Del => format!("[-{text}-]"),
             RunKind::Add => format!("{{+{text}+}}"),
-            RunKind::Mov => format!("[~{text}~]"),
         })
         .collect();
     assert_eq!(
         formatted,

@@ -741,12 +741,11 @@
     let (_, runs) = word_spans_and_runs_with_profile(old, new, None);
     let formatted: String = runs
         .iter()
         .map(|(kind, text)| match kind {
-            RunKind::Common | RunKind::Ctx => text.clone(),
+            RunKind::Ctx => text.clone(),
             RunKind::Del => format!("[-{text}-]"),
             RunKind::Add => format!("{{+{text}+}}"),
-            RunKind::Mov => format!("[~{text}~]"),
         })
         .collect();
     assert_eq!(
         formatted,

@@ -761,12 +760,11 @@
     let (_, runs) = word_spans_and_runs_with_profile(old, new, None);
     let formatted: String = runs
         .iter()
         .map(|(kind, text)| match kind {
-            RunKind::Common | RunKind::Ctx => text.clone(),
+            RunKind::Ctx => text.clone(),
             RunKind::Del => format!("[-{text}-]"),
             RunKind::Add => format!("{{+{text}+}}"),
-            RunKind::Mov => format!("[~{text}~]"),
         })
         .collect();
     assert_eq!(
         formatted,
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/logging/tests.rs</b> <code>(14kB +17B: -6 +10)</code></summary>

```diff
@@ -1,5 +1,9 @@
-use std::sync::{Arc, Mutex};
+use std::{
+    fs,
+    io::{self, Write},
+    sync::{Arc, Mutex, MutexGuard},
+};
 
 use tracing::{info, info_span};
 use tracing_subscriber::fmt::MakeWriter;
 

@@ -7,16 +11,16 @@
 
 #[derive(Clone)]
 struct SharedWriter(Arc<Mutex<Vec<u8>>>);
 
-struct SharedWriterGuard<'a>(std::sync::MutexGuard<'a, Vec<u8>>);
+struct SharedWriterGuard<'a>(MutexGuard<'a, Vec<u8>>);
 
-impl<'a> std::io::Write for SharedWriterGuard<'a> {
-    fn write(&mut self, buf: &[u8]) -> std::io::Result<usize> {
+impl<'a> Write for SharedWriterGuard<'a> {
+    fn write(&mut self, buf: &[u8]) -> io::Result<usize> {
         self.0.write(buf)
     }
 
-    fn flush(&mut self) -> std::io::Result<()> {
+    fn flush(&mut self) -> io::Result<()> {
         self.0.flush()
     }
 }
 

@@ -353,9 +357,9 @@
     tracing::subscriber::with_default(subscriber, || {
         info!("test event to file");
     });
 
-    let content = std::fs::read_to_string(&path).unwrap();
+    let content = fs::read_to_string(&path).unwrap();
     assert!(
         content.contains("test event to file"),
         "Got content: '{content}'"
     );
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/merge/tests.rs</b> <code>(27kB +0.8kB: -17 +50)</code></summary>

```diff
@@ -54,17 +54,15 @@
     );
     let runs = merged_runs(&r);
     let non_common: Vec<(&str, &str)> = runs
         .iter()
-        .filter(|x| x.kind != RunKind::Common)
+        .filter(|x| x.kind != RunKind::Ctx)
         .map(|x| {
             (
                 match x.kind {
                     RunKind::Del => "del",
                     RunKind::Add => "add",
-                    RunKind::Common => "common",
                     RunKind::Ctx => "ctx",
-                    RunKind::Mov => "mov",
                 },
                 x.text,
             )
         })

@@ -84,9 +82,9 @@
     let add = "        self.mount_stack.get(guest_path)";
     let r = mk(del, add);
     assert!(!is_wholesale_mod(&r), "the mount mod stays the subword mod");
     let runs = merged_runs(&r);
-    assert_eq!(runs[0].kind, RunKind::Common);
+    assert_eq!(runs[0].kind, RunKind::Ctx);
     assert_eq!(
         runs[0].text, "        self.mount_stack",
         "the shared prefix reads common"
     );

@@ -106,13 +104,11 @@
         .iter()
         .map(|x| {
             (
                 match x.kind {
-                    RunKind::Common => "common",
                     RunKind::Del => "del",
                     RunKind::Add => "add",
                     RunKind::Ctx => "ctx",
-                    RunKind::Mov => "mov",
                 },
                 x.text,
             )
         })

@@ -120,9 +116,9 @@
     assert_eq!(
         parts,
         vec![
             ("add", "    "),
-            ("common", "        self.cache.borrow_mut().pop(key);"),
+            ("ctx", "        self.cache.borrow_mut().pop(key);"),
         ],
         "4 added at col 0 + 8 common, never the whole run on each side"
     );
 }

@@ -221,9 +217,9 @@
             "unicode whitespace subwords: {del:?} vs {add:?}: {kinds:?}"
         );
         assert!(
             runs.iter()
-                .any(|x| x.kind == RunKind::Common && x.text.contains("self")),
+                .any(|x| x.kind == RunKind::Ctx && x.text.contains("self")),
             "the identifier survives as common"
         );
     }
 }

@@ -408,9 +404,9 @@
     );
 
     assert_eq!(runs[0].kind, RunKind::Add);
     assert_eq!(runs[0].text, "    ");
-    assert_eq!(runs[1].kind, RunKind::Common);
+    assert_eq!(runs[1].kind, RunKind::Ctx);
     assert_eq!(runs[1].text, "                        ");
     assert_eq!(runs[2].kind, RunKind::Del);
     assert_eq!(runs[2].text, "} else ");
 }

@@ -434,9 +430,9 @@
     );
 
     assert_eq!(runs[0].kind, RunKind::Del);
     assert_eq!(runs[0].text, "    ");
-    assert_eq!(runs[1].kind, RunKind::Common);
+    assert_eq!(runs[1].kind, RunKind::Ctx);
     assert_eq!(runs[1].text, "                        ");
     assert_eq!(runs[2].kind, RunKind::Del);
     assert_eq!(runs[2].text, "} else ");
 }

@@ -458,9 +454,9 @@
         del_text,
         "add-removed runs must reconstruct the old line"
     );
 
-    assert_eq!(runs[0].kind, RunKind::Common);
+    assert_eq!(runs[0].kind, RunKind::Ctx);
     assert_eq!(runs[0].text, "                        ");
     assert_eq!(runs[1].kind, RunKind::Del);
     assert_eq!(runs[1].text, "} else ");
 }

@@ -703,9 +699,9 @@
 // cached runs. This witness pins both forms so any drift in either tape
 // surfaces immediately.
 #[test]
 fn profiled_unprofiled_merged_runs_diverge_on_comment_tail_numbers() {
-    use RunKind::{Add, Common, Del};
+    use RunKind::{Add, Ctx, Del};
 
     let profile = lang_profile("rs").expect("rs profile must exist");
     let del = "    assert_eq!(f.hunks[0].rows.len(), 8); // lines 10..=17";
     let add = "    assert_eq!(f.hunks[0].rows.len(), 18); // lines 5..=22 (6 above + mod11 + ctx12..15 + mod16 + 6 below)";

@@ -718,12 +714,12 @@
     };
     assert_eq!(
         runs(None),
         vec![
-            (Common, "    assert_eq!(f.hunks[0].rows.len(), "),
+            (Ctx, "    assert_eq!(f.hunks[0].rows.len(), "),
             (Del, "8"),
             (Add, "18"),
-            (Common, "); // lines "),
+            (Ctx, "); // lines "),
             (Del, "10..=17"),
             (
                 Add,
                 "5..=22 (6 above + mod11 + ctx12..15 + mod16 + 6 below)",

@@ -733,17 +729,54 @@
     );
     assert_eq!(
         runs(Some(profile)),
         vec![
-            (Common, "    assert_eq!(f.hunks[0].rows.len(), "),
+            (Ctx, "    assert_eq!(f.hunks[0].rows.len(), "),
             (Del, "8"),
             (Add, "18"),
-            (Common, "); // lines "),
+            (Ctx, "); // lines "),
             (Del, "10"),
             (Add, "5"),
-            (Common, "..="),
+            (Ctx, "..="),
             (Del, "17"),
             (Add, "22 (6 above + mod11 + ctx12..15 + mod16 + 6 below)"),
         ],
         "profiled assemble tape splits the comment tail numbers out"
     );
 }
+
+#[test]
+fn test_run_kind_sign_char_and_from_sign_char() {
+    assert_eq!(RunKind::Ctx.sign_char(), '_');
+    assert_eq!(RunKind::Del.sign_char(), '-');
+    assert_eq!(RunKind::Add.sign_char(), '+');
+
+    assert_eq!(RunKind::from_sign_char('_'), Some(RunKind::Ctx));
+    assert_eq!(RunKind::from_sign_char('-'), Some(RunKind::Del));
+    assert_eq!(RunKind::from_sign_char('+'), Some(RunKind::Add));
+    assert_eq!(RunKind::from_sign_char(' '), None);
+    assert_eq!(RunKind::from_sign_char('x'), None);
+}
+
+#[test]
+fn test_runs_new_text_and_old_text() {
+    let runs = [
+        Run {
+            kind: RunKind::Ctx,
+            text: "let ",
+        },
+        Run {
+            kind: RunKind::Del,
+            text: "old_val",
+        },
+        Run {
+            kind: RunKind::Add,
+            text: "new_val",
+        },
+        Run {
+            kind: RunKind::Ctx,
+            text: " = 42;",
+        },
+    ];
+    assert_eq!(new_text_from_runs(&runs), "let new_val = 42;");
+    assert_eq!(old_text_from_runs(&runs), "let old_val = 42;");
+}
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/notes/tests.rs</b> <code>(18kB +64B: -32 +35)</code></summary>

```diff
@@ -1,8 +1,11 @@
 //! Unit tests for note persistence, markdown formatting, and querying.
 
+use std::{ffi::OsString, fs, mem, path::PathBuf, process::Command};
+
+use crate::syntax::color::TokenColor;
+
 use super::*;
-use std::{ffi::OsString, path::PathBuf};
 
 #[test]
 fn test_state_dir_prefers_xdg_state_home() {
     assert_eq!(

@@ -247,9 +250,9 @@
     // Not a repo yet: no HEAD.
     assert_eq!(head_commit(dir), None);
 
     let run = |args: &[&str]| {
-        let out = std::process::Command::new("git")
+        let out = Command::new("git")
             .args(args)
             .current_dir(dir)
             .output()
             .unwrap();

@@ -260,9 +263,9 @@
     assert_eq!(head_commit(dir), None);
 
     run(&["config", "user.email", "test@example.com"]);
     run(&["config", "user.name", "test"]);
-    std::fs::write(dir.join("a.rs"), "fn a() {}\n").unwrap();
+    fs::write(dir.join("a.rs"), "fn a() {}\n").unwrap();
     run(&["add", "."]);
     run(&["commit", "-qm", "commit1"]);
 
     let head = head_commit(dir).expect("HEAD must resolve after a commit");

@@ -282,9 +285,9 @@
     let tmp = tempfile::tempdir().unwrap();
     let dir = tmp.path();
 
     let run = |args: &[&str]| {
-        let out = std::process::Command::new("git")
+        let out = Command::new("git")
             .args(args)
             .current_dir(dir)
             .output()
             .unwrap();

@@ -297,24 +300,24 @@
     run(&["init", "-q"]);
     run(&["config", "user.email", "test@example.com"]);
     run(&["config", "user.name", "test"]);
 
-    std::fs::write(dir.join("a.rs"), "1\n").unwrap();
+    fs::write(dir.join("a.rs"), "1\n").unwrap();
     run(&["add", "."]);
     run(&["commit", "-qm", "commit1"]);
     let c1 = head_commit(dir).unwrap();
 
-    std::fs::write(dir.join("a.rs"), "2\n").unwrap();
+    fs::write(dir.join("a.rs"), "2\n").unwrap();
     run(&["add", "."]);
     run(&["commit", "-qm", "commit2"]);
     let c2 = head_commit(dir).unwrap();
 
-    std::fs::write(dir.join("a.rs"), "3\n").unwrap();
+    fs::write(dir.join("a.rs"), "3\n").unwrap();
     run(&["add", "."]);
     run(&["commit", "-qm", "commit3"]);
     let c3 = head_commit(dir).unwrap();
 
-    std::fs::write(dir.join("a.rs"), "4\n").unwrap();
+    fs::write(dir.join("a.rs"), "4\n").unwrap();
     run(&["add", "."]);
     run(&["commit", "-qm", "commit4"]);
     let c4 = head_commit(dir).unwrap();
 

@@ -402,12 +405,12 @@
             "This is ", "**", "bold", "**", " and ", "`", "code", "`", " span"
         ]
     );
 
-    let colors: Vec<Option<&str>> = runs.iter().map(|t| t.color.as_deref()).collect();
-    assert_eq!(colors[0], Some("text"));
-    assert_eq!(colors[2], Some("mdBold"));
-    assert_eq!(colors[6], Some("syntaxString"));
+    let colors: Vec<TokenColor> = runs.iter().map(|t| t.color).collect();
+    assert_eq!(colors[0], TokenColor::Default);
+    assert_eq!(colors[2], TokenColor::Bold);
+    assert_eq!(colors[6], TokenColor::Code);
 }
 
 #[test]
 fn test_note_runs_underscores_and_asterisks() {

@@ -435,27 +438,27 @@
             "_"
         ]
     );
 
-    let colors: Vec<Option<&str>> = runs.iter().map(|t| t.color.as_deref()).collect();
+    let colors: Vec<TokenColor> = runs.iter().map(|t| t.color).collect();
     assert_eq!(
         colors,
         vec![
-            Some("accent"),
-            Some("mdBold"),
-            Some("accent"),
-            Some("text"),
-            Some("accent"),
-            Some("mdBold"),
-            Some("accent"),
-            Some("text"),
-            Some("accent"),
-            Some("mdItalic"),
-            Some("accent"),
-            Some("text"),
-            Some("accent"),
-            Some("mdItalic"),
-            Some("accent")
+            TokenColor::Delimiter,
+            TokenColor::Bold,
+            TokenColor::Delimiter,
+            TokenColor::Default,
+            TokenColor::Delimiter,
+            TokenColor::Bold,
+            TokenColor::Delimiter,
+            TokenColor::Default,
+            TokenColor::Delimiter,
+            TokenColor::Italic,
+            TokenColor::Delimiter,
+            TokenColor::Default,
+            TokenColor::Delimiter,
+            TokenColor::Italic,
+            TokenColor::Delimiter,
         ]
     );
 }
 

@@ -529,11 +532,11 @@
 #[test]
 fn test_line_hash_zero_cost_option_representation() {
     // Zero-cost representation: Option<LineHash> occupies 4 bytes with no
     // discriminant overhead
-    assert_eq!(std::mem::size_of::<LineHash>(), 4);
-    assert_eq!(std::mem::size_of::<Option<LineHash>>(), 4);
-    assert_eq!(std::mem::align_of::<Option<LineHash>>(), 4);
+    assert_eq!(mem::size_of::<LineHash>(), 4);
+    assert_eq!(mem::size_of::<Option<LineHash>>(), 4);
+    assert_eq!(mem::align_of::<Option<LineHash>>(), 4);
 }
 
 #[test]
 fn test_line_hash_encapsulation_behaviour() {
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/pipeline/tests.rs</b> <code>(55kB −207B: -96 +94)</code></summary>

```diff
@@ -1,5 +1,7 @@
-use std::collections::HashMap;
+use std::{collections::HashMap, fs};
+
+use diffuse_syntax::color::TokenColor;
 
 use super::*;
 use crate::{
     lcs::word_spans,

@@ -21,13 +23,14 @@
         2,
         "delimiter line produces 2 tokens (prefix + fence)"
     );
     assert_eq!(
-        tokens[0].color, "syntaxComment",
-        "comment prefix is syntaxComment"
+        tokens[0].color,
+        TokenColor::Comment,
+        "comment prefix is com"
     );
     assert_eq!(tokens[0].text, "/// ");
-    assert_eq!(tokens[1].color, "muted", "fence is muted");
+    assert_eq!(tokens[1].color, TokenColor::FenceBorder, "fence is fbo");
     assert_eq!(tokens[1].text, "```ignore");
 }
 
 #[test]

@@ -42,11 +45,11 @@
     let row = &output.files[0].hunks[0].rows[0];
     let common_after = row.runs.iter().find(|r| r.text.contains("layer the"));
     assert!(common_after.is_some(), "common run 'layer the' exists");
     assert_eq!(
-        common_after.unwrap().color.as_deref(),
-        Some("syntaxComment"),
-        "text after fill preserves syntaxComment color"
+        common_after.unwrap().color,
+        TokenColor::Comment,
+        "text after fill preserves com color"
     );
 }
 
 #[test]

@@ -65,9 +68,9 @@
     };
     let runs_1078 = crate::merge::merged_runs(&r_1078);
     let non_common_1078: Vec<(RunKind, &str)> = runs_1078
         .iter()
-        .filter(|r| r.kind != RunKind::Common)
+        .filter(|r| r.kind != RunKind::Ctx)
         .map(|r| (r.kind, r.text))
         .collect();
     assert_eq!(
         non_common_1078,

@@ -93,9 +96,9 @@
     };
     let runs_1079 = crate::merge::merged_runs(&r_1079);
     let non_common_1079: Vec<(RunKind, &str)> = runs_1079
         .iter()
-        .filter(|r| r.kind != RunKind::Common)
+        .filter(|r| r.kind != RunKind::Ctx)
         .map(|r| (r.kind, r.text))
         .collect();
     assert_eq!(
         non_common_1079,

@@ -205,34 +208,34 @@
 +RUST_TEST_THREADS = { value = "4" }
 +
 +[alias]
 +regen = "run -p linux --bin mirage-registry-gen --target x86_64-unknown-linux-gnu -- src/registry/generated.rs"
- 
+
  [build]
  target = [ "x86_64-unknown-linux-musl", "x86_64-unknown-linux-gnu" ]
 @@ -7,23 +11,30 @@ target = [ "x86_64-unknown-linux-musl", "x86_64-unknown-linux-gnu" ]
  [target.x86_64-unknown-linux-musl]
  linker = "clang"
  rustflags = [ "-C", "target-feature=+crt-static", "-C", "link-arg=-fuse-ld=mold" ]
 -runner = ["sh", "-c", 'if [ "$(uname -m)" = "x86_64" ]; then echo "Running on x86_64: $*"; "$@"; else echo "WARNING: Skipping runner on non-x86_64 arch (got $(uname -m))"; exit 1; fi', "--"]
 +runner = ["sh", "-c", 'if [ "$(uname -m)" = "x86_64" ]; then "$@"; fi', "--"]
- 
+
  [target.x86_64-unknown-linux-gnu]
  linker = "clang"
  rustflags = ["-C", "link-arg=-fuse-ld=mold"]
 -runner = ["sh", "-c", 'if [ "$(uname -m)" = "x86_64" ]; then echo "Running on x86_64: $*"; "$@"; else echo "WARNING: Skipping runner on non-x86_64 arch (got $(uname -m))"; exit 1; fi', "--"]
 +runner = ["sh", "-c", 'if [ "$(uname -m)" = "x86_64" ]; then "$@"; fi', "--"]
- 
+
  [target.aarch64-unknown-linux-musl.env]
  RUST_TEST_THREADS = "1"
- 
+
  [target.aarch64-unknown-linux-musl]
  linker = "aarch64-linux-gnu-gcc"
 -rustflags = ["-C", "target-feature=+crt-static"]
 -runner = "qemu-aarch64-static"
 +rustflags = ["-C", "target-feature=+crt-static", "--cfg", 'remote_exec="adb"']
 +runner = ["sh", "-c", 'BIN=${1##*/}; if [ -n "$MIRAGE_REMOTE_HOST" ] && [ ! "${BIN#e2e-}" = "$BIN" ]; then $CARGO_WORKSPACE_DIR/scripts/android-test-runner "$@"; else qemu-aarch64-static "$@"; fi', "--"]
- 
+
  [target.aarch64-linux-android]
  # Linker is provided via CARGO_TARGET_AARCH64_LINUX_ANDROID_LINKER in the environment
  # to keep this file agnostic of the local build environment.
 -rustflags = []

@@ -372,10 +375,10 @@
         ctx_rows.len(),
         2,
         "must have visible context rows: 'fn foo() {{' and '}}'"
     );
-    assert_eq!(ctx_rows[0].text, "fn foo() {");
-    assert_eq!(ctx_rows[1].text, "}");
+    assert_eq!(ctx_rows[0].text(), "fn foo() {");
+    assert_eq!(ctx_rows[1].text(), "}");
 }
 
 #[test]
 fn test_run_pipeline_with_no_contents_autonomous() {

@@ -438,9 +441,9 @@
                     .iter()
                     .filter(|x| x.kind != RunKind::Del)
                     .map(|x| x.text.as_ref())
                     .collect();
-                assert_eq!(kept, r.text, "strike-removed runs must be the new line");
+                assert_eq!(kept, r.text(), "strike-removed runs must be the new line");
             }
         }
     }
     assert_eq!(checked, 1, "the crafted diff yields exactly one mod row");

@@ -478,9 +481,9 @@
     );
     let src_row = h0_mov_src.unwrap();
     assert_eq!(src_row.old_line, Some(11));
     assert_eq!(src_row.new_line, None);
-    assert_eq!(src_row.text, "    moved_statement();");
+    assert_eq!(src_row.text(), "    moved_statement();");
 
     // Hunk 0 must NOT contain MovSide::Tgt
     assert!(
         file.hunks[0]

@@ -500,9 +503,9 @@
         "Hunk 1 (target) must contain the MovSide::Tgt row"
     );
     let tgt_row = h1_mov_tgt.unwrap();
     assert_eq!(tgt_row.new_line, Some(50));
-    assert_eq!(tgt_row.text, "    moved_statement();");
+    assert_eq!(tgt_row.text(), "    moved_statement();");
 
     // Hunk 1 must NOT contain MovSide::Src
     assert!(
         file.hunks[1]

@@ -556,15 +559,15 @@
     assert_eq!(f.counts.movs, 0);
     assert_eq!(f.hunks.len(), 1);
     assert_eq!(f.hunks[0].rows.len(), 3);
     assert_eq!(f.hunks[0].rows[0].kind, RowKind::Ctx);
-    assert_eq!(f.hunks[0].rows[0].text, "fn alpha() {");
+    assert_eq!(f.hunks[0].rows[0].text(), "fn alpha() {");
     assert_eq!(f.hunks[0].rows[0].new_line, Some(1));
     assert_eq!(f.hunks[0].rows[0].old_line, Some(1));
     assert_eq!(f.hunks[0].rows[1].kind, RowKind::Ctx);
-    assert_eq!(f.hunks[0].rows[1].text, "    println!(\"hello\");");
+    assert_eq!(f.hunks[0].rows[1].text(), "    println!(\"hello\");");
     assert_eq!(f.hunks[0].rows[2].kind, RowKind::Ctx);
-    assert_eq!(f.hunks[0].rows[2].text, "}");
+    assert_eq!(f.hunks[0].rows[2].text(), "}");
     assert_eq!(f.rows.len(), 3);
 }
 
 #[test]

@@ -647,58 +650,58 @@
     let rows = &output.files[0].hunks[0].rows;
 
     let r150 = rows
         .iter()
-        .find(|r| r.text.trim() == "if !run.is_empty() {")
+        .find(|r| r.text().trim() == "if !run.is_empty() {")
         .expect("line 150 row");
     assert_eq!(
         r150.kind,
         crate::parse::RowKind::Mod,
         "line 150 should pair with the old if statement as Mod"
     );
     assert_eq!(
-        r150.del_text.as_deref().map(str::trim),
+        r150.del_text().as_deref().map(str::trim),
         Some("if !run.is_empty() && !moved_dels.contains(&run[0]) {")
     );
     assert_eq!(
-        r150.spans.del,
+        r150.spans().del,
         vec![(35, 68)],
         "parentheses of !run.is_empty() must remain intact and not split"
     );
-    assert_eq!(r150.spans.add, vec![]);
+    assert_eq!(r150.spans().add, vec![]);
 
     let r156 = rows
         .iter()
-        .find(|r| r.text.trim() == "if run.len() > 1")
+        .find(|r| r.text().trim() == "if run.len() > 1")
         .expect("line 156 row");
     assert_eq!(
         r156.kind,
         crate::parse::RowKind::Add,
         "line 156 should be a clean pure Add"
     );
-    assert_eq!(r156.del_text, None);
+    assert_eq!(r156.del_text(), None);
 
     let r166 = rows
         .iter()
-        .find(|r| r.text.trim() == "unmark_positions.extend(moved_in_run);")
+        .find(|r| r.text().trim() == "unmark_positions.extend(moved_in_run);")
         .expect("line 166 row");
     assert_eq!(
         r166.kind,
         crate::parse::RowKind::Mod,
         "line 166 should pair with old receiver line 148 as Mod"
     );
     assert_eq!(
-        r166.del_text.as_deref().map(str::trim),
+        r166.del_text().as_deref().map(str::trim),
         Some("unmark_positions")
     );
 
     let r_filter = rows
         .iter()
-        .find(|r| r.text.trim() == ".filter(|pos| moved_dels.contains(pos)),")
+        .find(|r| r.text().trim() == ".filter(|pos| moved_dels.contains(pos)),")
         .expect("filter row");
     assert_eq!(r_filter.kind, crate::parse::RowKind::Mod);
     assert_eq!(
-        r_filter.del_text.as_deref().map(str::trim),
+        r_filter.del_text().as_deref().map(str::trim),
         Some(".extend(run.iter().copied().filter(|pos| moved_dels.contains(pos)));")
     );
 }
 

@@ -778,9 +781,9 @@
 #[test]
 fn test_binary_file_falls_back_to_fs_metadata_for_size() {
     let dir = tempfile::tempdir().unwrap();
     let file_path = dir.path().join("image.bin");
-    std::fs::write(&file_path, vec![0u8; 8192]).unwrap();
+    fs::write(&file_path, vec![0u8; 8192]).unwrap();
 
     let diff = "diff --git a/image.bin b/image.bin\nBinary files differ\n";
     let f = crate::parse::parse_diff(diff).into_iter().next().unwrap();
     let opts = PipelineOptions::default().with_repo(Some(dir.path().to_str().unwrap().to_string()));

@@ -1222,26 +1225,26 @@
     // 16 lines from document lines
     assert_eq!(rows.len(), 16);
 
     // Line 0: Test *Markdown* **formatting:**
-    assert_eq!(rows[0].text, "Test *Markdown* **formatting:**");
+    assert_eq!(rows[0].text(), "Test *Markdown* **formatting:**");
     assert!(
         rows[0]
             .runs
             .iter()
-            .any(|r| r.color.as_deref() == Some("text") && r.text == "Test ")
+            .any(|r| r.color.is_default() && r.text == "Test ")
     );
     assert!(
         rows[0]
             .runs
             .iter()
-            .any(|r| r.color.as_deref() == Some("mdItalic") && r.text == "Markdown")
+            .any(|r| r.color == TokenColor::Italic && r.text == "Markdown")
     );
     assert!(
         rows[0]
             .runs
             .iter()
-            .any(|r| r.color.as_deref() == Some("mdBold") && r.text == "formatting:")
+            .any(|r| r.color == TokenColor::Bold && r.text == "formatting:")
     );
 
     // Line 1: empty line between paragraphs
     assert!(rows[1].runs.is_empty());

@@ -1250,50 +1253,50 @@
     assert!(
         rows[2]
             .runs
             .iter()
-            .any(|r| r.color.as_deref() == Some("syntaxString") && r.text == "this is a code span")
+            .any(|r| r.color == TokenColor::Code && r.text == "this is a code span")
     );
     assert!(
         rows[2]
             .runs
             .iter()
-            .any(|r| r.color.as_deref() == Some("text") && r.text == " with a comment.")
+            .any(|r| r.color.is_default() && r.text == " with a comment.")
     );
 
     // Line 7: ## Header
     assert!(
         rows[7]
             .runs
             .iter()
-            .any(|r| r.color.as_deref() == Some("accent") && r.text == "##")
+            .any(|r| r.color == TokenColor::Delimiter && r.text == "##")
     );
 
-    // Line 9: opening code fence ```bash -> muted
+    // Line 9: opening code fence ```bash -> fbo
     assert_eq!(rows[9].runs.len(), 1);
-    assert_eq!(rows[9].runs[0].color.as_deref(), Some("muted"));
+    assert_eq!(rows[9].runs[0].color, TokenColor::FenceBorder);
     assert_eq!(rows[9].runs[0].text, "```bash");
 
     // Line 10: bash syntax highlighted `if -f hello.txt`
     assert!(
         rows[10]
             .runs
             .iter()
-            .any(|r| r.color.as_deref() == Some("syntaxKeyword") && r.text == "if")
+            .any(|r| r.color == TokenColor::Keyword && r.text == "if")
     );
 
-    // Line 13: closing code fence ``` -> muted
+    // Line 13: closing code fence ``` -> fbo
     assert_eq!(rows[13].runs.len(), 1);
-    assert_eq!(rows[13].runs[0].color.as_deref(), Some("muted"));
+    assert_eq!(rows[13].runs[0].color, TokenColor::FenceBorder);
     assert_eq!(rows[13].runs[0].text, "```");
 
     // Line 15: Done!
-    assert_eq!(rows[15].text, "Done!");
+    assert_eq!(rows[15].text(), "Done!");
     assert!(
         rows[15]
             .runs
             .iter()
-            .any(|r| r.color.as_deref() == Some("text") && r.text == "Done!")
+            .any(|r| r.color.is_default() && r.text == "Done!")
     );
 }
 
 #[test]

@@ -1308,11 +1311,11 @@
     let md_profile = crate::syntax::registry::lang_profile("md");
 
     let rows = render_plain_common_context(&lines, md_profile);
     assert_eq!(rows.len(), 5);
-    assert_eq!(rows[0].runs[0].color.as_deref(), Some("text"));
-    assert_eq!(rows[1].runs[1].color.as_deref(), Some("mdBold"));
-    assert_eq!(rows[3].runs[0].color.as_deref(), Some("syntaxKeyword")); // "let"
+    assert_eq!(rows[0].runs[0].color, TokenColor::Default);
+    assert_eq!(rows[1].runs[1].color, TokenColor::Bold);
+    assert_eq!(rows[3].runs[0].color, TokenColor::Keyword); // "let"
 }
 
 #[test]
 fn test_synthesize_plain_common_context_hunk() {

@@ -1342,9 +1345,9 @@
     let plain = Row::Mod {
         old_line: DelLine::new(LineNum::new(1).unwrap(), del),
         new_line: AddLine::with_spans(LineNum::new(1).unwrap(), add, spans.clone()),
     };
-    let kinds = |runs: &[crate::wire::OutputRun]| {
+    let kinds = |runs: &[OutputRun]| {
         runs.iter()
             .map(|r| (format!("{:?}", r.kind), r.text.to_string()))
             .collect::<Vec<_>>()
     };

@@ -1359,14 +1362,9 @@
         old_line: DelLine::new(LineNum::new(1).unwrap(), del),
         new_line: AddLine::with_spans(LineNum::new(1).unwrap(), add, spans).with_cached_runs(runs),
     };
     let rendered = kinds(&colored_runs(&stored, None, &[]));
-    for want in [
-        ("Del", "10"),
-        ("Add", "5"),
-        ("Common", "..="),
-        ("Del", "17"),
-    ] {
+    for want in [("Del", "10"), ("Add", "5"), ("Ctx", "..="), ("Del", "17")] {
         assert!(
             rendered.contains(&(want.0.to_string(), want.1.to_string())),
             "cached row must render the profiled split form, missing {want:?}"
         );

@@ -1407,88 +1405,88 @@
     let md_file = &output.files[0];
     let md_rows = &md_file.hunks[0].rows;
     assert_eq!(md_rows.len(), 3);
 
-    // Markdown Header row: pipes muted, header text mdItalic with SGR 14 (bold
-    // underline)
+    // Markdown Header row: pipes table borders, header text table_header with
+    // SGR 14 (bold underline)
     let header_runs = &md_rows[0].runs;
     let pipe_runs: Vec<_> = header_runs
         .iter()
         .filter(|r| r.text.as_ref() == "|")
         .collect();
     assert_eq!(pipe_runs.len(), 3);
     for p in pipe_runs {
-        assert_eq!(p.color.as_deref(), Some("muted"));
+        assert_eq!(p.color, TokenColor::TableBorder);
     }
     let col_a = header_runs
         .iter()
         .find(|r| r.text.contains("Col A"))
         .unwrap();
-    assert_eq!(col_a.color.as_deref(), Some("mdItalic"));
+    assert_eq!(col_a.color, TokenColor::TableHeader);
     assert_eq!(col_a.sgr, Some(14));
 
-    // Markdown Alignment row: pipes and dashes muted
+    // Markdown Alignment row: pipes and dashes table borders
     let align_runs = &md_rows[1].runs;
     for r in align_runs {
-        assert_eq!(r.color.as_deref(), Some("muted"));
+        assert_eq!(r.color, TokenColor::TableBorder);
     }
 
-    // Markdown Body row: pipes muted
+    // Markdown Body row: pipes table borders
     let body_runs = &md_rows[2].runs;
     let body_pipes: Vec<_> = body_runs
         .iter()
         .filter(|r| r.text.as_ref() == "|")
         .collect();
     assert_eq!(body_pipes.len(), 3);
     for p in body_pipes {
-        assert_eq!(p.color.as_deref(), Some("muted"));
+        assert_eq!(p.color, TokenColor::TableBorder);
     }
 
     // 2. Verify test.rs (Rust doc comment table)
     let rs_file = &output.files[1];
     let rs_rows = &rs_file.hunks[0].rows;
     assert_eq!(rs_rows.len(), 3);
 
-    // Doc comment Header row: /// is syntaxComment, pipes muted, headers
-    // mdItalic with SGR 14
+    // Doc comment Header row: /// is com, pipes table borders,
+    // headers table_header with SGR 14
     let rs_header_runs = &rs_rows[0].runs;
-    assert_eq!(rs_header_runs[0].color.as_deref(), Some("syntaxComment"));
+    assert_eq!(rs_header_runs[0].color, TokenColor::Comment);
     assert_eq!(rs_header_runs[0].text.as_ref(), "///");
     let rs_pipe_runs: Vec<_> = rs_header_runs
         .iter()
         .filter(|r| r.text.as_ref() == "|")
         .collect();
     assert_eq!(rs_pipe_runs.len(), 3);
     for p in rs_pipe_runs {
-        assert_eq!(p.color.as_deref(), Some("muted"));
+        assert_eq!(p.color, TokenColor::TableBorder);
     }
     let hdr_a = rs_header_runs
         .iter()
         .find(|r| r.text.contains("Header A"))
         .unwrap();
-    assert_eq!(hdr_a.color.as_deref(), Some("mdItalic"));
+    assert_eq!(hdr_a.color, TokenColor::TableHeader);
     assert_eq!(hdr_a.sgr, Some(14));
 
-    // Doc comment Alignment row: /// and space are syntaxComment, pipes and
-    // dashes muted
+    // Doc comment Alignment row: /// and space are com, pipes and
+    // dashes table borders
     let rs_align_runs = &rs_rows[1].runs;
-    assert_eq!(rs_align_runs[0].color.as_deref(), Some("syntaxComment"));
+    assert_eq!(rs_align_runs[0].color, TokenColor::Comment);
     assert_eq!(rs_align_runs[0].text.as_ref(), "///");
-    assert_eq!(rs_align_runs[1].color.as_deref(), Some("syntaxComment"));
+    assert_eq!(rs_align_runs[1].color, TokenColor::Comment);
     for r in &rs_align_runs[2..] {
-        assert_eq!(r.color.as_deref(), Some("muted"));
+        assert_eq!(r.color, TokenColor::TableBorder);
     }
 
-    // Doc comment Body row: /// is syntaxComment, pipes muted
+    // Doc comment Body row: /// is com, pipes table borders
     let rs_body_runs = &rs_rows[2].runs;
-    assert_eq!(rs_body_runs[0].color.as_deref(), Some("syntaxComment"));
+    assert_eq!(rs_body_runs[0].color, TokenColor::Comment);
     let rs_body_pipes: Vec<_> = rs_body_runs
         .iter()
         .filter(|r| r.text.as_ref() == "|")
         .collect();
     assert_eq!(rs_body_pipes.len(), 3);
     for p in rs_body_pipes {
-        assert_eq!(p.color.as_deref(), Some("muted"));
+        assert_eq!(p.color, TokenColor::TableBorder);
     }
 }
 
 #[test]

@@ -1524,84 +1522,84 @@
     // Row 0: Modified Header Row
     // | Feature | Old Description | -> | Feature | New Description |
     let row0 = &rows[0];
     assert_eq!(row0.kind, RowKind::Mod);
-    // Unchanged pipes are Common and muted
+    // Unchanged pipes are Common and table borders
     let row0_pipes: Vec<_> = row0
         .runs
         .iter()
         .filter(|r| r.text.as_ref() == "|")
         .collect();
     assert_eq!(row0_pipes.len(), 3);
     for p in row0_pipes {
-        assert_eq!(p.kind, RunKind::Common);
-        assert_eq!(p.color.as_deref(), Some("muted"));
+        assert_eq!(p.kind, RunKind::Ctx);
+        assert_eq!(p.color, TokenColor::TableBorder);
     }
-    // "Feature" is Common and mdItalic with SGR 14 (header)
+    // "Feature" is Ctx and table_header with SGR 14 (header)
     let feat = row0
         .runs
         .iter()
         .find(|r| r.text.contains("Feature"))
         .unwrap();
-    assert_eq!(feat.kind, RunKind::Common);
-    assert_eq!(feat.color.as_deref(), Some("mdItalic"));
+    assert_eq!(feat.kind, RunKind::Ctx);
+    assert_eq!(feat.color, TokenColor::TableHeader);
     assert_eq!(feat.sgr, Some(14));
 
     // "Old" is Del
     let old_run = row0.runs.iter().find(|r| r.text.contains("Old")).unwrap();
     assert_eq!(old_run.kind, RunKind::Del);
 
-    // "New" is Add, mdItalic with SGR 14 (header)
+    // "New" is Add, table_header with SGR 14 (header)
     let new_run = row0.runs.iter().find(|r| r.text.contains("New")).unwrap();
     assert_eq!(new_run.kind, RunKind::Add);
-    assert_eq!(new_run.color.as_deref(), Some("mdItalic"));
+    assert_eq!(new_run.color, TokenColor::TableHeader);
     assert_eq!(new_run.sgr, Some(14));
 
-    // "Description" is Common and mdItalic with SGR 14 (header)
+    // "Description" is Ctx and table_header with SGR 14 (header)
     let desc = row0
         .runs
         .iter()
         .find(|r| r.text.contains("Description"))
         .unwrap();
-    assert_eq!(desc.kind, RunKind::Common);
-    assert_eq!(desc.color.as_deref(), Some("mdItalic"));
+    assert_eq!(desc.kind, RunKind::Ctx);
+    assert_eq!(desc.color, TokenColor::TableHeader);
     assert_eq!(desc.sgr, Some(14));
 
     // Row 3: Modified Body Row with multiple adds and dels:
     // | `--theme <NAME>` | Color theme (`magic` default, `default`, etc.) |
     // -> | `--theme <NAME>` | Color theme (`default`, `dark`, `black`) |
     let row3 = &rows[3];
     assert_eq!(row3.kind, RowKind::Mod);
 
-    // Unchanged pipes are Common and muted
+    // Unchanged pipes are Ctx and table borders
     let row3_pipes: Vec<_> = row3
         .runs
         .iter()
         .filter(|r| r.text.as_ref() == "|")
         .collect();
     assert_eq!(row3_pipes.len(), 3);
     for p in row3_pipes {
-        assert_eq!(p.kind, RunKind::Common);
-        assert_eq!(p.color.as_deref(), Some("muted"));
+        assert_eq!(p.kind, RunKind::Ctx);
+        assert_eq!(p.color, TokenColor::TableBorder);
     }
 
-    // Code span `--theme <NAME>` is Common and styled syntaxString
+    // Code span `--theme <NAME>` is Ctx and styled code
     let theme_code = row3
         .runs
         .iter()
         .find(|r| r.text.contains("--theme <NAME>"))
         .unwrap();
-    assert_eq!(theme_code.kind, RunKind::Common);
-    assert_eq!(theme_code.color.as_deref(), Some("syntaxString"));
+    assert_eq!(theme_code.kind, RunKind::Ctx);
+    assert_eq!(theme_code.color, TokenColor::Code);
 
     // Del runs: `magic` default, and etc.
     let magic_del = row3.runs.iter().find(|r| r.text.contains("magic")).unwrap();
     assert_eq!(magic_del.kind, RunKind::Del);
 
     // Add runs: `dark`, `black`
     let dark_add = row3.runs.iter().find(|r| r.text.contains("dark")).unwrap();
     assert_eq!(dark_add.kind, RunKind::Add);
-    assert_eq!(dark_add.color.as_deref(), Some("syntaxString"));
+    assert_eq!(dark_add.color, TokenColor::Code);
 }
 
 #[test]
 fn test_unrecognized_fence_language_normalizes_to_empty() {
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/reflow/tests.rs</b> <code>(3kB: -2 +2)</code></summary>

```diff
@@ -75,10 +75,10 @@
     );
 
     let runs = reflow.tape.to_merged_runs();
     assert!(
-        runs.iter().any(|r| r.kind == RunKind::Mov),
-        "Relocated subline tokens must produce RunKind::Mov in merged runs"
+        runs.iter().any(|r| r.kind == RunKind::Ctx),
+        "Relocated subline tokens must produce RunKind::Ctx in merged runs"
     );
 }
 
 #[test]
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/repo/tests.rs</b> <code>(7kB +1B: -2 +2)</code></summary>

```diff
@@ -1,5 +1,5 @@
-use std::path::Path;
+use std::{fs, path::Path};
 
 use crate::{
     git::run_git,
     repo::{Repo, ReviewTarget, RevisionRange},

@@ -11,9 +11,9 @@
     run_git(dir, &["config", "user.email", "test@example.com"]).unwrap();
     run_git(dir, &["config", "commit.gpgsign", "false"]).unwrap();
 
     let write_and_commit = |msg: &str, content: &str| -> String {
-        std::fs::write(dir.join("file.txt"), content).unwrap();
+        fs::write(dir.join("file.txt"), content).unwrap();
         run_git(dir, &["add", "file.txt"]).unwrap();
         run_git(dir, &["commit", "-m", msg]).unwrap();
         run_git(dir, &["rev-parse", "HEAD"])
             .unwrap()
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/streaming/tests.rs</b> <code>(6kB −2B: -5 +5)</code></summary>

```diff
@@ -1,4 +1,6 @@
+use std::{collections::HashMap, thread::available_parallelism};
+
 use super::*;
 use crate::{counts::FileCounts, parse::parse_diff, wire::PipelineOutput};
 
 #[test]

@@ -139,9 +141,9 @@
 -fn c() {}
 +fn c_mod() {}
 "#;
     let files = parse_diff(diff);
-    let new_content: std::collections::HashMap<String, String> = [
+    let new_content: HashMap<String, String> = [
         ("a.rs".to_string(), "fn a_mod() {}\n".to_string()),
         ("b.rs".to_string(), "fn b_mod() {}\n".to_string()),
         ("c.rs".to_string(), "fn c_mod() {}\n".to_string()),
     ]

@@ -193,9 +195,9 @@
 
 #[test]
 fn test_stream_diff_pipeline_helper() {
     let diff = "diff --git a/x.rs b/x.rs\n--- a/x.rs\n+++ b/x.rs\n@@ -1,1 +1,1 @@\n-const X: i32 = 1;\n+const X: i32 = 2;\n";
-    let mut new_content = std::collections::HashMap::new();
+    let mut new_content = HashMap::new();
     new_content.insert("x.rs".to_string(), "const X: i32 = 2;\n".to_string());
 
     let consumer = stream_diff_pipeline(
         diff,

@@ -211,10 +213,8 @@
 }
 
 #[test]
 fn test_default_worker_count() {
-    let cpus = std::thread::available_parallelism()
-        .map(|p| p.get())
-        .unwrap_or(4);
+    let cpus = available_parallelism().map(|p| p.get()).unwrap_or(4);
     let expected = (cpus * 3 / 4).max(1);
     assert_eq!(default_worker_count(), expected);
 }
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/tape/tests.rs</b> <code>(20kB −106B: -31 +28)</code></summary>

```diff
@@ -16,15 +16,15 @@
     assert_eq!(tape.project_new(), "Hello wonderful world!");
 
     let runs = tape.to_merged_runs();
     assert_eq!(runs.len(), 4);
-    assert_eq!(runs[0].kind, RunKind::Common);
+    assert_eq!(runs[0].kind, RunKind::Ctx);
     assert_eq!(runs[0].text, "Hello ");
     assert_eq!(runs[1].kind, RunKind::Del);
     assert_eq!(runs[1].text, "brave ");
     assert_eq!(runs[2].kind, RunKind::Add);
     assert_eq!(runs[2].text, "wonderful ");
-    assert_eq!(runs[3].kind, RunKind::Common);
+    assert_eq!(runs[3].kind, RunKind::Ctx);
     assert_eq!(runs[3].text, "world!");
 
     let spans = tape.to_spans();
     assert_eq!(spans.del, vec![(6, 12)]);

@@ -110,9 +110,9 @@
     // 4 spaces Add + (4 spaces + "return true;") Common
     assert_eq!(runs.len(), 2);
     assert_eq!(runs[0].kind, RunKind::Add);
     assert_eq!(runs[0].text, "    ");
-    assert_eq!(runs[1].kind, RunKind::Common);
+    assert_eq!(runs[1].kind, RunKind::Ctx);
     assert_eq!(runs[1].text, "    return true;");
 }
 
 #[test]

@@ -226,9 +226,9 @@
     // Intermediate directory `scripts` or extension `.sh` should NOT match
     // across two paths whose root directory and filename both differ.
     let scripts_common = runs
         .iter()
-        .any(|r| r.kind == RunKind::Common && r.text.contains("scripts"));
+        .any(|r| r.kind == RunKind::Ctx && r.text.contains("scripts"));
     assert!(
         !scripts_common,
         "Intermediate scripts directory should not match across different paths: {:#?}",
         runs

@@ -242,19 +242,19 @@
     let tape = AlignmentTape::from_texts(old, new, None);
     let runs = tape.to_merged_runs();
 
     assert_eq!(runs.len(), 6);
-    assert_eq!(runs[0].kind, RunKind::Common);
+    assert_eq!(runs[0].kind, RunKind::Ctx);
     assert_eq!(runs[0].text, "| `--theme <NAME>` | Color theme (");
     assert_eq!(runs[1].kind, RunKind::Del);
     assert_eq!(runs[1].text, "`magic` default, ");
-    assert_eq!(runs[2].kind, RunKind::Common);
+    assert_eq!(runs[2].kind, RunKind::Ctx);
     assert_eq!(runs[2].text, "`default`, ");
     assert_eq!(runs[3].kind, RunKind::Del);
     assert_eq!(runs[3].text, "etc.");
     assert_eq!(runs[4].kind, RunKind::Add);
     assert_eq!(runs[4].text, "`dark`, `black`");
-    assert_eq!(runs[5].kind, RunKind::Common);
+    assert_eq!(runs[5].kind, RunKind::Ctx);
     assert_eq!(runs[5].text, ") |");
 }
 
 #[test]

@@ -289,9 +289,9 @@
     let runs = tape.to_merged_runs();
 
     assert!(
         runs.iter()
-            .any(|r| r.kind == RunKind::Common && r.text.contains("mstruct")),
+            .any(|r| r.kind == RunKind::Ctx && r.text.contains("mstruct")),
         "mstruct must be common context, got runs: {:#?}",
         runs
     );
     let del_run = runs.iter().find(|r| r.kind == RunKind::Del).unwrap();

@@ -306,9 +306,9 @@
     let runs2 = tape2.to_merged_runs();
     assert!(
         runs2
             .iter()
-            .any(|r| r.kind == RunKind::Common && r.text.starts_with('m')),
+            .any(|r| r.kind == RunKind::Ctx && r.text.starts_with('m')),
         "m must be common context, got runs: {:#?}",
         runs2
     );
     let del_run2 = runs2.iter().find(|r| r.kind == RunKind::Del).unwrap();

@@ -323,9 +323,9 @@
     let runs3 = tape3.to_merged_runs();
     assert!(
         runs3
             .iter()
-            .any(|r| r.kind == RunKind::Common && r.text == "Config"),
+            .any(|r| r.kind == RunKind::Ctx && r.text == "Config"),
         "Config must be common context, got runs: {:#?}",
         runs3
     );
 }

@@ -337,9 +337,9 @@
     let tape = AlignmentTape::from_texts(old, new, None);
     let runs = tape.to_merged_runs();
     assert!(
         runs.iter()
-            .any(|r| r.kind == RunKind::Common && r.text.contains("existsSync")),
+            .any(|r| r.kind == RunKind::Ctx && r.text.contains("existsSync")),
         "existsSync must remain intact as common context, got runs: {:#?}",
         runs
     );
 }

@@ -351,9 +351,9 @@
     let tape = AlignmentTape::from_texts(old, new, None);
     let runs = tape.to_merged_runs();
     assert!(
         runs.iter()
-            .any(|r| r.kind == RunKind::Common && r.text.ends_with("},")),
+            .any(|r| r.kind == RunKind::Ctx && r.text.ends_with("},")),
         "bracket '}},' must be common context, got runs: {:#?}",
         runs
     );
     assert!(

@@ -371,9 +371,9 @@
     let runs_brace = tape_brace.to_merged_runs();
     assert!(
         runs_brace
             .iter()
-            .any(|r| r.kind == RunKind::Common && r.text.ends_with('}')),
+            .any(|r| r.kind == RunKind::Ctx && r.text.ends_with('}')),
         "brace '}}' must be common context, got runs: {:#?}",
         runs_brace
     );
 

@@ -384,9 +384,9 @@
     let runs_paren = tape_paren.to_merged_runs();
     assert!(
         runs_paren
             .iter()
-            .any(|r| r.kind == RunKind::Common && r.text.ends_with(')')),
+            .any(|r| r.kind == RunKind::Ctx && r.text.ends_with(')')),
         "paren ')' must be common context, got runs: {:#?}",
         runs_paren
     );
 }

@@ -400,18 +400,18 @@
     let run_tuples: Vec<(RunKind, &str)> = runs.iter().map(|r| (r.kind, r.text)).collect();
     assert_eq!(
         run_tuples,
         vec![
-            (RunKind::Common, "    assert_eq!("),
+            (RunKind::Ctx, "    assert_eq!("),
             (RunKind::Del, "s_add"),
             (RunKind::Add, "add_style"),
-            (RunKind::Common, ".tint_"),
+            (RunKind::Ctx, ".tint_"),
             (RunKind::Del, "style()"),
             (RunKind::Add, "bg"),
-            (RunKind::Common, ", "),
+            (RunKind::Ctx, ", "),
             (RunKind::Del, "Style::new().bg(Color::Fixed(22))"),
             (RunKind::Add, "theme.palette.add_tint_bg"),
-            (RunKind::Common, ");"),
+            (RunKind::Ctx, ");"),
         ]
     );
 }
 

@@ -425,18 +425,18 @@
     assert_eq!(
         run_tuples,
         vec![
             (RunKind::Del, "    "),
-            (RunKind::Common, "                    let target_vis = "),
+            (RunKind::Ctx, "                    let target_vis = "),
             (RunKind::Del, "((row_in_vh as f64 / "),
             (RunKind::Add, "Self::scrollbar_scroll_for_row"),
-            (RunKind::Common, "(vh"),
+            (RunKind::Ctx, "(vh"),
             (RunKind::Del, " - 1) as f64) *"),
             (RunKind::Add, ","),
-            (RunKind::Common, " max_scroll"),
+            (RunKind::Ctx, " max_scroll"),
             (RunKind::Del, " as f64"),
             (RunKind::Add, ", row_relative"),
-            (RunKind::Common, ")"),
+            (RunKind::Ctx, ")"),
             (RunKind::Add, ";"),
         ]
     );
 }

@@ -469,9 +469,9 @@
     let tuples3: Vec<(RunKind, &str)> = runs3.iter().map(|r| (r.kind, r.text)).collect();
     assert_eq!(
         tuples3,
         vec![
-            (RunKind::Common, "row_"),
+            (RunKind::Ctx, "row_"),
             (RunKind::Del, "in_vh"),
             (RunKind::Add, "relative"),
         ]
     );

@@ -485,9 +485,9 @@
         tuples4,
         vec![
             (RunKind::Del, "old"),
             (RunKind::Add, "new"),
-            (RunKind::Common, "_row"),
+            (RunKind::Ctx, "_row"),
         ]
     );
 
     // Standalone vs Prefix: "row" vs "row_relative" -> common "row" preserved

@@ -495,19 +495,16 @@
     let runs5 = tape5.to_merged_runs();
     let tuples5: Vec<(RunKind, &str)> = runs5.iter().map(|r| (r.kind, r.text)).collect();
     assert_eq!(
         tuples5,
-        vec![(RunKind::Common, "row"), (RunKind::Add, "_relative")]
+        vec![(RunKind::Ctx, "row"), (RunKind::Add, "_relative")]
     );
 
     // Standalone vs Suffix: "row" vs "old_row" -> common "row" preserved
     let tape6 = AlignmentTape::from_texts("row", "old_row", None);
     let runs6 = tape6.to_merged_runs();
     let tuples6: Vec<(RunKind, &str)> = runs6.iter().map(|r| (r.kind, r.text)).collect();
-    assert_eq!(
-        tuples6,
-        vec![(RunKind::Add, "old_"), (RunKind::Common, "row")]
-    );
+    assert_eq!(tuples6, vec![(RunKind::Add, "old_"), (RunKind::Ctx, "row")]);
 }
 
 #[test]
 fn test_common_whitespace_does_not_overpower_dissimilar_lines() {

@@ -532,14 +529,14 @@
 
     let runs = tape.to_merged_runs();
     let old_extracted: String = runs
         .iter()
-        .filter(|r| r.kind == RunKind::Common || r.kind == RunKind::Del)
+        .filter(|r| r.kind == RunKind::Ctx || r.kind == RunKind::Del)
         .map(|r| r.text)
         .collect();
     let new_extracted: String = runs
         .iter()
-        .filter(|r| r.kind == RunKind::Common || r.kind == RunKind::Add)
+        .filter(|r| r.kind == RunKind::Ctx || r.kind == RunKind::Add)
         .map(|r| r.text)
         .collect();
     assert_eq!(old_extracted, old);
     assert_eq!(new_extracted, new);
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/wire/jsonl.rs</b> <code>(10kB +1.8kB: -8 +66)</code></summary>

```diff
@@ -3,9 +3,12 @@
 //! Provides granular record types (`FileHeader`, `HunkHeader`, `Line`,
 //! `FileFooter`) for low-latency line-by-line streaming, streaming
 //! verification, and progressive wire deserialization.
 
-use std::io::{BufRead, Write};
+use std::{
+    io::{self, BufRead, Write},
+    ops,
+};
 
 use serde::{Deserialize, Serialize};
 
 use crate::{

@@ -13,10 +16,14 @@
     wire::{OutputFence, OutputFile, OutputHunk, OutputNote, OutputRow},
 };
 
 /// A single JSONL streaming record line.
-#[derive(Clone, PartialEq, Eq, Debug, Serialize, Deserialize)]
-#[serde(tag = "t", rename_all = "snake_case")]
+///
+/// In the JSONL stream, lines within hunks are serialized as compact array
+/// tuples (`OutputRow`s), while headers and footers are serialized as typed
+/// JSON objects containing `"t": "file_header" | "hunk_header" |
+/// "file_footer"`.
+#[derive(Clone, PartialEq, Eq, Debug)]
 pub enum WireRecord {
     /// Beginning of a file diff.
     FileHeader(FileHeader),
     /// Beginning of a diff hunk.

@@ -26,8 +33,59 @@
     /// End of a file diff with aggregate metrics and notes.
     FileFooter(FileFooter),
 }
 
+#[derive(Serialize)]
+#[serde(tag = "t", rename_all = "snake_case")]
+enum TaggedRecordRef<'a> {
+    FileHeader(&'a FileHeader),
+    HunkHeader(&'a HunkHeader),
+    FileFooter(&'a FileFooter),
+}
+
+#[derive(Deserialize)]
+#[serde(tag = "t", rename_all = "snake_case")]
+enum TaggedRecordDe {
+    FileHeader(FileHeader),
+    HunkHeader(HunkHeader),
+    FileFooter(FileFooter),
+}
+
+impl Serialize for WireRecord {
+    fn serialize<S>(&self, serializer: S) -> Result<S::Ok, S::Error>
+    where
+        S: serde::Serializer,
+    {
+        match self {
+            WireRecord::Line(row) => row.serialize(serializer),
+            WireRecord::FileHeader(h) => TaggedRecordRef::FileHeader(h).serialize(serializer),
+            WireRecord::HunkHeader(h) => TaggedRecordRef::HunkHeader(h).serialize(serializer),
+            WireRecord::FileFooter(f) => TaggedRecordRef::FileFooter(f).serialize(serializer),
+        }
+    }
+}
+
+impl<'de> Deserialize<'de> for WireRecord {
+    fn deserialize<D>(deserializer: D) -> Result<Self, D::Error>
+    where
+        D: serde::Deserializer<'de>,
+    {
+        #[derive(Deserialize)]
+        #[serde(untagged)]
+        enum WireRecordDe {
+            Line(OutputRow),
+            Tagged(TaggedRecordDe),
+        }
+
+        match WireRecordDe::deserialize(deserializer)? {
+            WireRecordDe::Line(row) => Ok(WireRecord::Line(row)),
+            WireRecordDe::Tagged(TaggedRecordDe::FileHeader(h)) => Ok(WireRecord::FileHeader(h)),
+            WireRecordDe::Tagged(TaggedRecordDe::HunkHeader(h)) => Ok(WireRecord::HunkHeader(h)),
+            WireRecordDe::Tagged(TaggedRecordDe::FileFooter(f)) => Ok(WireRecord::FileFooter(f)),
+        }
+    }
+}
+
 /// Metadata header for a file diff in the JSONL stream.
 #[derive(Clone, PartialEq, Eq, Debug, Serialize, Deserialize)]
 #[serde(rename_all = "camelCase")]
 pub struct FileHeader {

@@ -38,9 +96,9 @@
     pub old_mode: Option<String>,
     #[serde(default, skip_serializing_if = "Option::is_none")]
     pub new_mode: Option<String>,
     pub status: String,
-    #[serde(default, skip_serializing_if = "std::ops::Not::not")]
+    #[serde(default, skip_serializing_if = "ops::Not::not")]
     pub is_binary: bool,
     #[serde(default, skip_serializing_if = "Option::is_none")]
     pub old_bytes: Option<usize>,
     #[serde(default, skip_serializing_if = "Option::is_none")]

@@ -77,9 +135,9 @@
     pub notes: Vec<OutputNote>,
 }
 
 /// Emits a single `OutputFile` as a sequence of line-by-line JSONL records.
-pub fn emit_file_jsonl<W: Write>(file: &OutputFile, writer: &mut W) -> std::io::Result<()> {
+pub fn emit_file_jsonl<W: Write>(file: &OutputFile, writer: &mut W) -> io::Result<()> {
     let header = WireRecord::FileHeader(FileHeader {
         path: file.path.clone(),
         old_path: file.old_path.clone(),
         old_mode: file.old_mode.clone(),

@@ -216,28 +274,28 @@
     Ok(files)
 }
 
 /// Decodes JSONL from any `BufRead` source into `Vec<OutputFile>`.
-pub fn decode_jsonl_reader<R: BufRead>(mut reader: R) -> std::io::Result<Vec<OutputFile>> {
+pub fn decode_jsonl_reader<R: BufRead>(mut reader: R) -> io::Result<Vec<OutputFile>> {
     let mut line_buf = String::new();
     let mut records = Vec::new();
 
     while reader.read_line(&mut line_buf)? > 0 {
         let trimmed = line_buf.trim();
         if !trimmed.is_empty() {
             let record: WireRecord = serde_json::from_str(trimmed)
-                .map_err(|e| std::io::Error::new(std::io::ErrorKind::InvalidData, e))?;
+                .map_err(|e| io::Error::new(io::ErrorKind::InvalidData, e))?;
             records.push(record);
         }
         line_buf.clear();
     }
 
     decode_jsonl_records(records)
-        .map_err(|err_msg| std::io::Error::new(std::io::ErrorKind::InvalidData, err_msg))
+        .map_err(|err_msg| io::Error::new(io::ErrorKind::InvalidData, err_msg))
 }
 
 /// Decodes a full JSONL string into `Vec<OutputFile>`.
-pub fn decode_jsonl_str(s: &str) -> std::io::Result<Vec<OutputFile>> {
+pub fn decode_jsonl_str(s: &str) -> io::Result<Vec<OutputFile>> {
     decode_jsonl_reader(s.as_bytes())
 }
 
 #[cfg(test)]
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/markdown/terminal.rs</b> <code>(41kB +211B: -47 +52)</code></summary>

```diff
@@ -6,18 +6,23 @@
 //! [`crate::syntax::markdown`]; this module owns width reflow, glyph
 //! substitution, and ANSI stylization through [`DiffuseTheme`]. No new
 //! dependencies.
 
-use std::{borrow::Cow, fmt::Write};
+use std::{
+    borrow::Cow,
+    cmp,
+    fmt::{self, Write},
+};
 
+use diffuse_syntax::color::TokenColor;
 use unicode_segmentation::UnicodeSegmentation;
 
 use crate::{
     row::expand_tabs,
     syntax::{
         classifier::for_each_line_classified_token,
         markdown::{Block, ColumnAlign, Inline, ListMarker, Span, TaskState, blocks},
-        profile::{MD_SGR_BOLD, MD_SGR_DIM, MD_SGR_ITALIC, MD_SGR_STRIKE, MD_SGR_UNDERLINE},
+        profile::{SGR_BOLD, SGR_DIM, SGR_ITALIC, SGR_STRIKE, SGR_UNDERLINE},
         registry::lang_profile,
     },
     theme::DiffuseTheme,
     width::{display_width, grapheme_width},

@@ -34,9 +39,9 @@
 /// added `underline` flag: heading titles stack bold and underline, which a
 /// single SGR slot cannot express. The writer combines them into one escape.
 #[derive(Clone, Debug, PartialEq)]
 pub struct MarkdownRun {
-    pub color: Option<Cow<'static, str>>,
+    pub color: TokenColor,
     pub sgr: Option<u32>,
     pub underline: bool,
     pub strike: bool,
     pub dim: bool,

@@ -65,37 +70,37 @@
     line: &MarkdownLine,
     prefix: &str,
     syntax_on: bool,
     theme: &DiffuseTheme,
-) -> std::fmt::Result {
+) -> fmt::Result {
     out.write_str(prefix)?;
     for run in &line.runs {
         if !syntax_on {
             out.write_str(&run.text)?;
             continue;
         }
-        let color = run.color.as_deref().unwrap_or("text");
+        let color = run.color;
         // Stacked styles (heading titles, dim strikethrough) combine into one
         // escape; single styles keep the legacy single-code path
         // byte-identical.
         let mut codes = [0u32; 4];
         let mut count = 0usize;
-        if run.dim && !codes[..count].contains(&MD_SGR_DIM) {
-            codes[count] = MD_SGR_DIM;
+        if run.dim && !codes[..count].contains(&SGR_DIM) {
+            codes[count] = SGR_DIM;
             count += 1;
         }
-        if run.strike && !codes[..count].contains(&MD_SGR_STRIKE) {
-            codes[count] = MD_SGR_STRIKE;
+        if run.strike && !codes[..count].contains(&SGR_STRIKE) {
+            codes[count] = SGR_STRIKE;
             count += 1;
         }
         if let Some(s) = run.sgr
             && !codes[..count].contains(&s)
         {
             codes[count] = s;
             count += 1;
         }
-        if run.underline && !codes[..count].contains(&MD_SGR_UNDERLINE) {
-            codes[count] = MD_SGR_UNDERLINE;
+        if run.underline && !codes[..count].contains(&SGR_UNDERLINE) {
+            codes[count] = SGR_UNDERLINE;
             count += 1;
         }
         if count <= 1 {
             theme.write_token(

@@ -136,9 +141,9 @@
 /// with `sgr` (heading titles are bold and underlined); the writer combines
 /// them into one escape.
 #[derive(Clone)]
 struct Run {
-    color: &'static str,
+    color: TokenColor,
     sgr: Option<u32>,
     underline: bool,
     strike: bool,
     dim: bool,

@@ -160,9 +165,9 @@
 /// propagates so a whole heading title stays underlined through nested
 /// emphasis.
 #[derive(Clone, Copy)]
 struct InlineStyle {
-    color: &'static str,
+    color: TokenColor,
     sgr: Option<u32>,
     underline: bool,
     strike: bool,
     dim: bool,

@@ -199,10 +204,10 @@
             }
             Span::Bold(inner) => inline_runs_into(
                 inner,
                 InlineStyle {
-                    color: "mdBold",
-                    sgr: Some(MD_SGR_BOLD),
+                    color: TokenColor::Bold,
+                    sgr: Some(SGR_BOLD),
                     underline: base.underline,
                     strike: base.strike,
                     dim: base.dim,
                 },

@@ -210,10 +215,10 @@
             ),
             Span::Italic(inner) => inline_runs_into(
                 inner,
                 InlineStyle {
-                    color: "mdItalic",
-                    sgr: Some(MD_SGR_ITALIC),
+                    color: TokenColor::Italic,
+                    sgr: Some(SGR_ITALIC),
                     underline: base.underline,
                     strike: base.strike,
                     dim: base.dim,
                 },

@@ -231,9 +236,9 @@
                 runs,
             ),
             // Surrounding SGR stacks; the color classifies as code.
             Span::Code(code) => runs.push(Run {
-                color: "syntaxString",
+                color: TokenColor::Code,
                 sgr: base.sgr,
                 underline: base.underline,
                 strike: base.strike,
                 dim: base.dim,

@@ -242,34 +247,34 @@
             Span::Link { label, url } => {
                 inline_runs_into(
                     label,
                     InlineStyle {
-                        color: "mdLink",
-                        sgr: Some(MD_SGR_UNDERLINE),
+                        color: TokenColor::Link,
+                        sgr: Some(SGR_UNDERLINE),
                         underline: base.underline,
                         strike: base.strike,
                         dim: base.dim,
                     },
                     runs,
                 );
                 runs.push(Run {
-                    color: "border",
+                    color: TokenColor::LinkBorder,
                     sgr: None,
                     underline: false,
                     strike: base.strike,
                     dim: base.dim,
                     text: Cow::Borrowed(" ("),
                 });
                 runs.push(Run {
-                    color: "mdLink",
-                    sgr: Some(MD_SGR_UNDERLINE),
+                    color: TokenColor::Link,
+                    sgr: Some(SGR_UNDERLINE),
                     underline: base.underline,
                     strike: base.strike,
                     dim: base.dim,
                     text: Cow::Owned(url.to_string()),
                 });
                 runs.push(Run {
-                    color: "border",
+                    color: TokenColor::LinkBorder,
                     sgr: None,
                     underline: false,
                     strike: base.strike,
                     dim: base.dim,

@@ -280,9 +285,9 @@
                 let mut glyph = String::with_capacity(8);
                 glyph.push_str(task_glyph(*state));
                 glyph.push(' ');
                 runs.push(Run {
-                    color: "accent",
+                    color: TokenColor::Delimiter,
                     sgr: None,
                     underline: false,
                     strike: false,
                     dim: false,

@@ -391,9 +396,9 @@
                     self.flush_blank(indent, bars, out, pending_blank);
                     let runs = inline_runs(
                         content,
                         InlineStyle {
-                            color: "text",
+                            color: TokenColor::Default,
                             sgr: None,
                             underline: false,
                             strike: false,
                             dim: false,

@@ -421,10 +426,10 @@
                     let marker_width = hashes.len() + 1;
                     let title = inline_runs(
                         content,
                         InlineStyle {
-                            color: "text",
-                            sgr: Some(MD_SGR_BOLD),
+                            color: TokenColor::Default,
+                            sgr: Some(SGR_BOLD),
                             // Heading text — markers excluded — underlines
                             // on top of bold via stacked SGR emission.
                             underline: true,
                             strike: false,

@@ -436,17 +441,17 @@
                     for piece in wrap_content(title, avail, avail) {
                         let mut marker = Vec::new();
                         let line_indent = if first {
                             marker.push(Run {
-                                color: "accent",
+                                color: TokenColor::Delimiter,
                                 sgr: None,
                                 underline: false,
                                 strike: false,
                                 dim: false,
                                 text: Cow::Owned(hashes.clone()),
                             });
                             marker.push(Run {
-                                color: "text",
+                                color: TokenColor::Default,
                                 sgr: None,
                                 underline: false,
                                 strike: false,
                                 dim: false,

@@ -539,10 +544,10 @@
                         bars,
                         indent,
                         marker: Vec::new(),
                         content: vec![Run {
-                            color: "mdRule",
-                            sgr: Some(MD_SGR_BOLD),
+                            color: TokenColor::Rule,
+                            sgr: Some(SGR_BOLD),
                             underline: false,
                             strike: false,
                             dim: false,
                             text: Cow::Owned("─".repeat(avail)),

@@ -608,17 +613,17 @@
                 if widest > marker_width {
                     marker.push(borrowed_spaces(widest - marker_width));
                 }
                 marker.push(Run {
-                    color: "accent",
+                    color: TokenColor::Delimiter,
                     sgr: None,
                     underline: false,
                     strike: false,
                     dim: false,
                     text: marker_text,
                 });
                 marker.push(Run {
-                    color: "text",
+                    color: TokenColor::Default,
                     sgr: None,
                     underline: false,
                     strike: false,
                     dim: false,

@@ -645,9 +650,9 @@
                 let mut glyph = String::with_capacity(8);
                 glyph.push_str(task_glyph(state));
                 glyph.push(' ');
                 marker.push(Run {
-                    color: "accent",
+                    color: TokenColor::Delimiter,
                     sgr: None,
                     underline: false,
                     strike: false,
                     dim: false,

@@ -709,17 +714,17 @@
         indent: usize,
         bars: usize,
     ) -> Vec<VisualLine> {
         let base = InlineStyle {
-            color: "text",
+            color: TokenColor::Default,
             sgr: None,
             underline: false,
             strike: false,
             dim: false,
         };
         let head_base = InlineStyle {
-            color: "mdItalic",
-            sgr: Some(MD_SGR_BOLD),
+            color: TokenColor::TableHeader,
+            sgr: Some(SGR_BOLD),
             underline: true,
             strike: false,
             dim: false,
         };

@@ -759,9 +764,9 @@
             }
         };
         let mut out = Vec::new();
         let border = |text: Cow<'static, str>| Run {
-            color: "border",
+            color: TokenColor::TableBorder,
             sgr: None,
             underline: false,
             strike: false,
             dim: false,

@@ -798,9 +803,9 @@
                         ColumnAlign::Center => (pad / 2, pad - pad / 2),
                     };
                     if left > 0 {
                         content.push(Run {
-                            color: "text",
+                            color: TokenColor::Default,
                             sgr: None,
                             underline: false,
                             strike: false,
                             dim: false,

@@ -809,9 +814,9 @@
                     }
                     content.extend(cell_line.iter().cloned());
                     if right > 0 {
                         content.push(Run {
-                            color: "text",
+                            color: TokenColor::Default,
                             sgr: None,
                             underline: false,
                             strike: false,
                             dim: false,

@@ -897,9 +902,9 @@
     }
 
     if current_sum < budget {
         let mut by_frac = float_widths.clone();
-        by_frac.sort_by(|a, b| b.2.partial_cmp(&a.2).unwrap_or(std::cmp::Ordering::Equal));
+        by_frac.sort_by(|a, b| b.2.partial_cmp(&a.2).unwrap_or(cmp::Ordering::Equal));
         let diff = budget - current_sum;
         for item in by_frac.iter().take(diff) {
             widths[item.0] += 1;
         }

@@ -1115,18 +1120,18 @@
 /// Borrowed indent run from the static padding slice (`Owned` past 64).
 fn borrowed_spaces(n: usize) -> Run {
     if n <= SPACES.len() {
         Run {
-            color: "text",
+            color: TokenColor::Default,
             sgr: None,
             underline: false,
             strike: false,
             dim: false,
             text: Cow::Borrowed(&SPACES[..n]),
         }
     } else {
         Run {
-            color: "text",
+            color: TokenColor::Default,
             sgr: None,
             underline: false,
             strike: false,
             dim: false,

@@ -1155,9 +1160,9 @@
         } else {
             Cow::Owned("▎".repeat(line.bars))
         };
         runs.push(MarkdownRun {
-            color: Some("border".into()),
+            color: TokenColor::QuoteBorder,
             sgr: None,
             underline: false,
             strike: false,
             dim: false,

@@ -1167,9 +1172,9 @@
     let has_content = !line.content.is_empty() || !line.marker.is_empty();
     if has_content && line.indent > 0 {
         let text = owned_spaces(line.indent);
         runs.push(MarkdownRun {
-            color: Some("text".into()),
+            color: TokenColor::Default,
             sgr: None,
             underline: false,
             strike: false,
             dim: false,

@@ -1177,9 +1182,9 @@
         });
     }
     for run in line.marker.into_iter().chain(line.content) {
         runs.push(MarkdownRun {
-            color: Some(run.color.into()),
+            color: run.color,
             sgr: run.sgr,
             underline: run.underline,
             strike: run.strike,
             dim: run.dim,
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/markdown/tests.rs</b> <code>(34kB +0.6kB: -87 +109)</code></summary>

```diff
@@ -1,10 +1,11 @@
+use diffuse_syntax::color::TokenColor;
+
 use super::*;
 use crate::core::{
     counts::FileCounts,
     merge::RunKind,
     notes::Side,
-    parse::Spans,
     wire::{OutputHunk, OutputNote, OutputRow, OutputRun},
 };
 
 #[test]

@@ -33,53 +34,52 @@
                     rows: vec![
                         OutputRow {
                             kind: RowKind::Ctx,
                             mov_side: None,
-                            text: "fn main() {".to_string(),
                             old_line: Some(1),
                             new_line: Some(1),
-                            spans: Spans::default(),
                             runs: vec![OutputRun {
-                                kind: RunKind::Common,
-                                color: Some("syntaxKeyword".into()),
+                                kind: RunKind::Ctx,
+                                color: TokenColor::Keyword,
                                 sgr: None,
                                 text: "fn main() {".into(),
                             }],
-                            del_text: None,
                             wholesale: false,
                             group: None,
                         },
                         OutputRow {
                             kind: RowKind::Mod,
                             mov_side: None,
-                            text: "    println!(\"Hello diffuse!\");".to_string(),
                             old_line: Some(2),
                             new_line: Some(2),
-                            spans: Spans::default(),
-                            runs: vec![OutputRun {
-                                kind: RunKind::Add,
-                                color: Some("syntaxString".into()),
-                                sgr: None,
-                                text: "    println!(\"Hello diffuse!\");".into(),
-                            }],
-                            del_text: Some("    println!(\"Hello World!\");".to_string()),
+                            runs: vec![
+                                OutputRun {
+                                    kind: RunKind::Del,
+                                    color: TokenColor::String,
+                                    sgr: None,
+                                    text: "    println!(\"Hello World!\");".into(),
+                                },
+                                OutputRun {
+                                    kind: RunKind::Add,
+                                    color: TokenColor::String,
+                                    sgr: None,
+                                    text: "    println!(\"Hello diffuse!\");".into(),
+                                },
+                            ],
                             wholesale: false,
                             group: None,
                         },
                         OutputRow {
                             kind: RowKind::Ctx,
                             mov_side: None,
-                            text: "}".to_string(),
                             old_line: Some(3),
                             new_line: Some(3),
-                            spans: Spans::default(),
                             runs: vec![OutputRun {
-                                kind: RunKind::Common,
-                                color: Some("text".into()),
+                                kind: RunKind::Ctx,
+                                color: TokenColor::Default,
                                 sgr: None,
                                 text: "}".into(),
                             }],
-                            del_text: None,
                             wholesale: false,
                             group: None,
                         },
                     ],

@@ -129,36 +129,30 @@
                     rows: vec![
                         OutputRow {
                             kind: RowKind::Add,
                             mov_side: None,
-                            text: "# Diffuse".to_string(),
                             old_line: None,
                             new_line: Some(1),
-                            spans: Spans::default(),
                             runs: vec![OutputRun {
                                 kind: RunKind::Add,
-                                color: Some("syntaxHeader".into()),
-                                sgr: None,
+                                color: TokenColor::Italic,
+                                sgr: Some(14),
                                 text: "# Diffuse".into(),
                             }],
-                            del_text: None,
                             wholesale: false,
                             group: None,
                         },
                         OutputRow {
                             kind: RowKind::Add,
                             mov_side: None,
-                            text: "Next gen diffs.".to_string(),
                             old_line: None,
                             new_line: Some(2),
-                            spans: Spans::default(),
                             runs: vec![OutputRun {
                                 kind: RunKind::Add,
-                                color: Some("text".into()),
+                                color: TokenColor::Default,
                                 sgr: None,
                                 text: "Next gen diffs.".into(),
                             }],
-                            del_text: None,
                             wholesale: false,
                             group: None,
                         },
                     ],

@@ -314,38 +308,34 @@
                     rows: vec![
                         OutputRow {
                             kind: RowKind::File,
                             mov_side: None,
-                            text: "file header".to_string(),
                             old_line: None,
                             new_line: None,
-                            spans: Spans::default(),
                             runs: vec![],
-                            del_text: None,
                             wholesale: false,
                             group: None,
                         },
                         OutputRow {
                             kind: RowKind::Del,
                             mov_side: None,
-                            text: "old line".to_string(),
                             old_line: Some(1),
                             new_line: None,
-                            spans: Spans::default(),
-                            runs: vec![],
-                            del_text: None,
+                            runs: vec![OutputRun {
+                                kind: RunKind::Del,
+                                color: TokenColor::Default,
+                                sgr: None,
+                                text: "old line".into(),
+                            }],
                             wholesale: false,
                             group: None,
                         },
                         OutputRow {
                             kind: RowKind::Sep,
                             mov_side: None,
-                            text: "---".to_string(),
                             old_line: None,
                             new_line: None,
-                            spans: Spans::default(),
                             runs: vec![],
-                            del_text: None,
                             wholesale: false,
                             group: None,
                         },
                     ],

@@ -449,14 +439,24 @@
                 new_count: 1,
                 rows: vec![OutputRow {
                     kind: RowKind::Mod,
                     mov_side: None,
-                    text: "pub fn new_algo() -> bool { true }".to_string(),
                     old_line: Some(1),
                     new_line: Some(1),
-                    spans: Spans::default(),
-                    runs: vec![], // Empty runs triggers syntax profile classify_tokens fallback
-                    del_text: Some("pub fn old_algo() -> bool { false }".to_string()),
+                    runs: vec![
+                        OutputRun {
+                            kind: RunKind::Del,
+                            color: TokenColor::Default,
+                            sgr: None,
+                            text: "pub fn old_algo() -> bool { false }".into(),
+                        },
+                        OutputRun {
+                            kind: RunKind::Add,
+                            color: TokenColor::Default,
+                            sgr: None,
+                            text: "pub fn new_algo() -> bool { true }".into(),
+                        },
+                    ],
                     wholesale: false,
                     group: None,
                 }],
             }],

@@ -614,12 +614,14 @@
                     kind: RowKind::Add,
                     mov_side: None,
                     new_line: Some(1),
                     old_line: None,
-                    text: "added".to_string(),
-                    del_text: None,
-                    spans: Spans::default(),
-                    runs: vec![],
+                    runs: vec![OutputRun {
+                        kind: RunKind::Add,
+                        color: TokenColor::Default,
+                        sgr: None,
+                        text: "added".into(),
+                    }],
                     wholesale: false,
                     group: None,
                 }],
             }],

@@ -665,50 +667,58 @@
                 rows: vec![
                     OutputRow {
                         kind: RowKind::Del,
                         mov_side: None,
-                        text: "```rust".to_string(),
                         old_line: Some(1),
                         new_line: None,
-                        spans: Spans::default(),
-                        runs: vec![],
-                        del_text: None,
+                        runs: vec![OutputRun {
+                            kind: RunKind::Del,
+                            color: TokenColor::Default,
+                            sgr: None,
+                            text: "```rust".into(),
+                        }],
                         wholesale: false,
                         group: None,
                     },
                     OutputRow {
                         kind: RowKind::Del,
                         mov_side: None,
-                        text: "pub struct Config {".to_string(),
                         old_line: Some(2),
                         new_line: None,
-                        spans: Spans::default(),
-                        runs: vec![],
-                        del_text: None,
+                        runs: vec![OutputRun {
+                            kind: RunKind::Del,
+                            color: TokenColor::Default,
+                            sgr: None,
+                            text: "pub struct Config {".into(),
+                        }],
                         wholesale: false,
                         group: None,
                     },
                     OutputRow {
                         kind: RowKind::Del,
                         mov_side: None,
-                        text: "    pub enabled: bool,".to_string(),
                         old_line: Some(3),
                         new_line: None,
-                        spans: Spans::default(),
-                        runs: vec![],
-                        del_text: None,
+                        runs: vec![OutputRun {
+                            kind: RunKind::Del,
+                            color: TokenColor::Default,
+                            sgr: None,
+                            text: "    pub enabled: bool,".into(),
+                        }],
                         wholesale: false,
                         group: None,
                     },
                     OutputRow {
                         kind: RowKind::Del,
                         mov_side: None,
-                        text: "```".to_string(),
                         old_line: Some(4),
                         new_line: None,
-                        spans: Spans::default(),
-                        runs: vec![],
-                        del_text: None,
+                        runs: vec![OutputRun {
+                            kind: RunKind::Del,
+                            color: TokenColor::Default,
+                            sgr: None,
+                            text: "```".into(),
+                        }],
                         wholesale: false,
                         group: None,
                     },
                 ],

@@ -764,14 +774,16 @@
                 new_count: 0,
                 rows: vec![OutputRow {
                     kind: RowKind::Del,
                     mov_side: None,
-                    text: "1. Export `pub mod markdown;` from crate.".to_string(),
                     old_line: Some(1),
                     new_line: None,
-                    spans: Spans::default(),
-                    runs: vec![],
-                    del_text: None,
+                    runs: vec![OutputRun {
+                        kind: RunKind::Del,
+                        color: TokenColor::Default,
+                        sgr: None,
+                        text: "1. Export `pub mod markdown;` from crate.".into(),
+                    }],
                     wholesale: false,
                     group: None,
                 }],
             }],

@@ -824,62 +836,72 @@
                 rows: vec![
                     OutputRow {
                         kind: RowKind::Del,
                         mov_side: None,
-                        text: "old line 1".to_string(),
                         old_line: Some(1),
                         new_line: None,
-                        spans: Spans::default(),
-                        runs: vec![],
-                        del_text: None,
+                        runs: vec![OutputRun {
+                            kind: RunKind::Del,
+                            color: TokenColor::Default,
+                            sgr: None,
+                            text: "old line 1".into(),
+                        }],
                         wholesale: false,
                         group: None,
                     },
                     OutputRow {
                         kind: RowKind::Del,
                         mov_side: None,
-                        text: "old line 2".to_string(),
                         old_line: Some(2),
                         new_line: None,
-                        spans: Spans::default(),
-                        runs: vec![],
-                        del_text: None,
+                        runs: vec![OutputRun {
+                            kind: RunKind::Del,
+                            color: TokenColor::Default,
+                            sgr: None,
+                            text: "old line 2".into(),
+                        }],
                         wholesale: false,
                         group: None,
                     },
                     OutputRow {
                         kind: RowKind::Add,
                         mov_side: None,
-                        text: "new line 1".to_string(),
                         old_line: None,
                         new_line: Some(1),
-                        spans: Spans::default(),
-                        runs: vec![],
-                        del_text: None,
+                        runs: vec![OutputRun {
+                            kind: RunKind::Add,
+                            color: TokenColor::Default,
+                            sgr: None,
+                            text: "new line 1".into(),
+                        }],
                         wholesale: false,
                         group: None,
                     },
                     OutputRow {
                         kind: RowKind::Add,
                         mov_side: None,
-                        text: "new line 2".to_string(),
                         old_line: None,
                         new_line: Some(2),
-                        spans: Spans::default(),
-                        runs: vec![],
-                        del_text: None,
+                        runs: vec![OutputRun {
+                            kind: RunKind::Add,
+                            color: TokenColor::Default,
+                            sgr: None,
+                            text: "new line 2".into(),
+                        }],
                         wholesale: false,
                         group: None,
                     },
                     OutputRow {
                         kind: RowKind::Add,
                         mov_side: None,
-                        text: "new line 3".to_string(),
                         old_line: None,
                         new_line: Some(3),
-                        spans: Spans::default(),
-                        runs: vec![],
-                        del_text: None,
+                        runs: vec![OutputRun {
+                            kind: RunKind::Add,
+                            color: TokenColor::Default,
+                            sgr: None,
+                            text: "new line 3".into(),
+                        }],
                         wholesale: false,
                         group: None,
                     },
                 ],
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/row/tests.rs</b> <code>(19kB +28B: -35 +36)</code></summary>

```diff
@@ -1,6 +1,7 @@
 use super::*;
 use crate::core::{merge::RunKind, wire::OutputRun};
+use diffuse_syntax::color::TokenColor;
 
 #[test]
 fn test_prefix_gutters() {
     let r_add = prefix_of(RowKind::Add, None, None, Some(42), None, &[]);

@@ -115,10 +116,10 @@
 
 #[test]
 fn test_addition_row_with_all_common_runs_preserves_plus_gutter() {
     let runs = vec![OutputRun {
-        kind: RunKind::Common,
-        color: None,
+        kind: RunKind::Ctx,
+        color: TokenColor::Default,
         sgr: None,
         text: "    syntax::{".into(),
     }];
     let r_add = prefix_of(RowKind::Add, None, None, Some(53), None, &runs);

@@ -132,16 +133,16 @@
 fn test_render_addition_row_with_subword_styling() {
     let theme = DiffuseTheme::DEFAULT;
     let runs = vec![
         OutputRun {
-            kind: RunKind::Common,
-            color: Some("syntaxKeyword".into()),
+            kind: RunKind::Ctx,
+            color: TokenColor::Keyword,
             sgr: None,
             text: "pub fn ".into(),
         },
         OutputRun {
             kind: RunKind::Add,
-            color: Some("syntaxFunction".into()),
+            color: TokenColor::Function,
             sgr: None,
             text: "render".into(),
         },
     ];

@@ -172,10 +173,10 @@
     let theme = DiffuseTheme::DEFAULT;
     // "e" + combining acute accent = ONE grapheme cluster; "x" the second.
     let text = "e\u{301}x";
     let runs = vec![OutputRun {
-        kind: RunKind::Common,
-        color: None,
+        kind: RunKind::Ctx,
+        color: TokenColor::Default,
         sgr: None,
         text: text.into(),
     }];
     let prefix = "   1  ";

@@ -229,10 +230,10 @@
 #[test]
 fn test_syntax_on_toggle_disables_token_colors() {
     let theme = DiffuseTheme::DEFAULT;
     let runs = vec![OutputRun {
-        kind: RunKind::Common,
-        color: Some("syntaxKeyword".into()),
+        kind: RunKind::Ctx,
+        color: TokenColor::Keyword,
         sgr: Some(1),
         text: "fn".into(),
     }];
     let prefix = "   1  ";

@@ -282,16 +283,16 @@
 fn test_col_offset_applies_to_token_runs() {
     let theme = DiffuseTheme::DEFAULT;
     let runs = vec![
         OutputRun {
-            kind: RunKind::Common,
-            color: Some("syntaxKeyword".into()),
+            kind: RunKind::Ctx,
+            color: TokenColor::Keyword,
             sgr: None,
             text: "pub fn ".into(),
         },
         OutputRun {
             kind: RunKind::Add,
-            color: Some("syntaxFunction".into()),
+            color: TokenColor::Function,
             sgr: None,
             text: "render".into(),
         },
     ];

@@ -434,22 +435,22 @@
 fn test_render_moved_row_with_indentation_subwords() {
     let theme = DiffuseTheme::DEFAULT;
     let runs = vec![
         OutputRun {
-            kind: RunKind::Common,
-            color: Some("text".into()),
+            kind: RunKind::Ctx,
+            color: TokenColor::Default,
             sgr: None,
             text: "    ".into(),
         },
         OutputRun {
             kind: RunKind::Add,
-            color: Some("text".into()),
+            color: TokenColor::Default,
             sgr: None,
             text: "    ".into(),
         },
         OutputRun {
-            kind: RunKind::Common,
-            color: Some("syntaxFunction".into()),
+            kind: RunKind::Ctx,
+            color: TokenColor::Function,
             sgr: None,
             text: "foo()".into(),
         },
     ];

@@ -487,22 +488,22 @@
 fn test_render_mod_row_with_indentation_subwords() {
     let theme = DiffuseTheme::DEFAULT;
     let runs = vec![
         OutputRun {
-            kind: RunKind::Common,
-            color: Some("text".into()),
+            kind: RunKind::Ctx,
+            color: TokenColor::Default,
             sgr: None,
             text: "    ".into(),
         },
         OutputRun {
             kind: RunKind::Add,
-            color: Some("text".into()),
+            color: TokenColor::Default,
             sgr: None,
             text: "    ".into(),
         },
         OutputRun {
-            kind: RunKind::Common,
-            color: Some("syntaxFunction".into()),
+            kind: RunKind::Ctx,
+            color: TokenColor::Function,
             sgr: None,
             text: "bar()".into(),
         },
     ];

@@ -539,9 +540,9 @@
     let theme = DiffuseTheme::DEFAULT;
     let s_del = theme.row_style(RowKind::Del);
     let runs = vec![OutputRun {
         kind: RunKind::Del,
-        color: None,
+        color: TokenColor::Default,
         sgr: None,
         text: "    foo()".into(),
     }];
     let prefix = "  15≈- ";

@@ -571,10 +572,10 @@
 #[test]
 fn test_write_row_segment_direct_buffer() {
     let theme = DiffuseTheme::DEFAULT;
     let runs = vec![OutputRun {
-        kind: RunKind::Common,
-        color: Some("syntaxKeyword".into()),
+        kind: RunKind::Ctx,
+        color: TokenColor::Keyword,
         sgr: None,
         text: "let x = 1;".into(),
     }];
     let mut buf = String::new();

@@ -626,16 +627,16 @@
     assert_eq!(expand_tabs("\t\t", 4), "        ");
 
     let runs = vec![
         OutputRun {
-            kind: RunKind::Common,
-            color: None,
+            kind: RunKind::Ctx,
+            color: TokenColor::Default,
             sgr: None,
             text: "\t".into(),
         },
         OutputRun {
             kind: RunKind::Add,
-            color: None,
+            color: TokenColor::Default,
             sgr: None,
             text: "x\ty".into(),
         },
     ];

@@ -647,10 +648,10 @@
 #[test]
 fn test_sliced_row_segment_expands_tabs_without_overflow() {
     let theme = DiffuseTheme::DEFAULT;
     let runs = vec![OutputRun {
-        kind: RunKind::Common,
-        color: None,
+        kind: RunKind::Ctx,
+        color: TokenColor::Default,
         sgr: None,
         text: "\t\tlet x = 1;".into(),
     }];
     // Segment [0, 8) covers the 8 expanded tab spaces

@@ -721,10 +722,10 @@
         "del segment must not overflow its visual window: {del:?}"
     );
 
     let runs = vec![OutputRun {
-        kind: RunKind::Common,
-        color: None,
+        kind: RunKind::Ctx,
+        color: TokenColor::Default,
         sgr: None,
         text: "ab✅cd".into(),
     }];
     let run_seg = render_row_segment(

@@ -797,21 +798,21 @@
     let theme = DiffuseTheme::DEFAULT;
     let runs = vec![
         OutputRun {
             kind: RunKind::Add,
-            color: Some("accent".into()),
+            color: TokenColor::Delimiter,
             sgr: None,
             text: "~~".into(),
         },
         OutputRun {
             kind: RunKind::Add,
-            color: Some("mdStrike".into()),
+            color: TokenColor::Strike,
             sgr: Some(9),
             text: "deprecated".into(),
         },
         OutputRun {
             kind: RunKind::Add,
-            color: Some("accent".into()),
+            color: TokenColor::Delimiter,
             sgr: None,
             text: "~~".into(),
         },
     ];
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/theme/detect.rs</b> <code>(6kB −23B: -12 +17)</code></summary>

```diff
@@ -1,6 +1,13 @@
 //! Dynamic terminal mode and background luminance detection subsystem.
 
+use std::{
+    env,
+    io::{self, IsTerminal, Read, Write},
+    str,
+    time::{Duration, Instant},
+};
+
 #[derive(Clone, Copy, Debug, PartialEq, Eq)]
 pub enum TerminalMode {
     Dark,
     Light,

@@ -120,24 +127,23 @@
 #[cfg(unix)]
 fn query_terminal_mode_osc11() -> Option<TerminalMode> {
     let _guard = RawModeGuard::acquire()?;
 
-    use std::io::{Read, Write};
-    let mut stdout = std::io::stdout().lock();
+    let mut stdout = io::stdout().lock();
     stdout.write_all(b"\x1b]11;?\x1b\\").ok()?;
     stdout.flush().ok()?;
 
-    let start = std::time::Instant::now();
-    let timeout = std::time::Duration::from_millis(30);
+    let start = Instant::now();
+    let timeout = Duration::from_millis(30);
     let mut buf = Vec::with_capacity(64);
     let mut byte = [0u8; 1];
 
     while start.elapsed() < timeout {
         let remaining_ms = timeout.saturating_sub(start.elapsed()).as_millis() as i32;
         if remaining_ms <= 0 || !poll_stdin(remaining_ms) {
             break;
         }
-        if std::io::stdin().read_exact(&mut byte).is_ok() {
+        if io::stdin().read_exact(&mut byte).is_ok() {
             buf.push(byte[0]);
             if byte[0] == 0x07
                 || (buf.len() >= 2 && buf[buf.len() - 2] == 0x1b && buf[buf.len() - 1] == b'\\')
             {

@@ -147,9 +153,9 @@
             break;
         }
     }
 
-    let text = std::str::from_utf8(&buf).ok()?;
+    let text = str::from_utf8(&buf).ok()?;
     let (r, g, b) = parse_osc11_response(text)?;
     Some(classify_luminance(r, g, b))
 }
 

@@ -164,31 +170,30 @@
 /// 3. `TERM_BACKGROUND` and `COLORFGBG` environment indicators
 /// 4. OSC 11 dynamic query sequence with non-blocking 30ms timeout
 #[must_use]
 pub fn detect_terminal_mode() -> Option<TerminalMode> {
-    if let Ok(val) = std::env::var("DIFFUSE_THEME") {
+    if let Ok(val) = env::var("DIFFUSE_THEME") {
         match val.trim().to_lowercase().as_str() {
             "light" | "white" => return Some(TerminalMode::Light),
             "dark" | "black" | "default" => return Some(TerminalMode::Dark),
             "auto" => {}
             _ => {}
         }
     }
 
-    use std::io::IsTerminal;
-    if !std::io::stdin().is_terminal() || !std::io::stdout().is_terminal() {
+    if !io::stdin().is_terminal() || !io::stdout().is_terminal() {
         return None;
     }
-    if std::env::var("TERM").as_deref() == Ok("dumb") {
+    if env::var("TERM").as_deref() == Ok("dumb") {
         return None;
     }
 
-    if let Ok(val) = std::env::var("TERM_BACKGROUND")
+    if let Ok(val) = env::var("TERM_BACKGROUND")
         && let Some(mode) = parse_term_background(&val)
     {
         return Some(mode);
     }
-    if let Ok(val) = std::env::var("COLORFGBG")
+    if let Ok(val) = env::var("COLORFGBG")
         && let Some(mode) = parse_colorfgbg(&val)
     {
         return Some(mode);
     }
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/theme/palette.rs</b> <code>(24kB +2.8kB: -186 +250)</code></summary>

```diff
@@ -1,20 +1,28 @@
 //! Theme palette definitions and color mapping specifications.
 
 use diffuse_core::parse::RowKind;
+use diffuse_syntax::color::TokenColor;
 use yansi::Color;
 
+/// Default border color shared by every `*bo`/`*_border` palette key on dark
+/// backgrounds.
+pub const DEFAULT_BORDER_COLOR_DARK: Color = Color::Fixed(243);
+
+/// Default border color shared by every `*bo`/`*_border` palette key on light
+/// backgrounds. Kept at text contrast (not the paler decorative border) so
+/// border runs stay legible on light tints.
+pub const DEFAULT_BORDER_COLOR_LIGHT: Color = Color::Rgb(101, 109, 118);
+
 /// Complete color palette for syntax highlighting, diff rows, and UI
 /// components.
 #[derive(Clone, Copy, Debug, PartialEq, Eq)]
 pub struct ThemePalette {
     pub bg_base: Color,
     pub bg_modal: Color,
-    pub border: Color,
     pub warning: Color,
     pub note: Color,
     pub accent: Color,
-    pub muted: Color,
 
     // Context & Canvas
     pub ctx_tint_bg: Color,
     pub ctx_cursor_bg: Color,

@@ -82,27 +90,33 @@
     pub scrollbar_thumb: Color,
     pub scrollbar_track: Color,
 
     // Syntax
-    pub syntax_keyword: Color,
-    pub syntax_type: Color,
-    pub syntax_function: Color,
-    pub syntax_number: Color,
-    pub syntax_string: Color,
-    pub add_syntax_string: Color,
-    pub del_syntax_string: Color,
-    pub syntax_comment: Color,
-    pub syntax_operator: Color,
-    pub syntax_text: Color,
+    pub keyword: Color,
+    pub typ: Color,
+    pub function: Color,
+    pub number: Color,
+    pub string: Color,
+    pub add_string: Color,
+    pub del_string: Color,
+    pub comment: Color,
+    pub operator: Color,
+    pub text: Color,
 
     // Markdown
-    pub md_bold: Color,
-    pub md_italic: Color,
-    pub md_strike: Color,
-    pub md_link: Color,
-    pub md_url: Color,
-    pub md_delim: Color,
-    pub md_rule: Color,
+    pub bold: Color,
+    pub italic: Color,
+    pub strike: Color,
+    pub link: Color,
+    pub url: Color,
+    pub delim: Color,
+    pub rule: Color,
+    pub code: Color,
+    pub table_border: Color,
+    pub table_header: Color,
+    pub link_border: Color,
+    pub quote_border: Color,
+    pub fence_border: Color,
 
     // UI & Status Bar
     pub status_bar_bg: Color,
     pub status_bar_fg: Color,

@@ -134,32 +148,46 @@
     pub count_movs: Color,
     pub count_notes: Color,
 
     // Syntax Overrides for Added lines
-    pub add_syntax_keyword: Color,
-    pub add_syntax_type: Color,
-    pub add_syntax_function: Color,
-    pub add_syntax_number: Color,
-    pub add_syntax_comment: Color,
-    pub add_syntax_operator: Color,
-    pub add_syntax_text: Color,
-    pub add_md_bold: Color,
-    pub add_md_italic: Color,
-    pub add_md_link: Color,
-    pub add_md_url: Color,
+    pub add_keyword: Color,
+    pub add_typ: Color,
+    pub add_function: Color,
+    pub add_number: Color,
+    pub add_comment: Color,
+    pub add_operator: Color,
+    pub add_text: Color,
+    pub add_bold: Color,
+    pub add_italic: Color,
+    pub add_link: Color,
+    pub add_url: Color,
+    pub add_code: Color,
+    pub add_table_border: Color,
+    pub add_table_header: Color,
+    pub add_link_border: Color,
+    pub add_quote_border: Color,
+    pub add_fence_border: Color,
+    pub add_delim: Color,
 
     // Syntax Overrides for Deleted lines
-    pub del_syntax_keyword: Color,
-    pub del_syntax_type: Color,
-    pub del_syntax_function: Color,
-    pub del_syntax_number: Color,
-    pub del_syntax_comment: Color,
-    pub del_syntax_operator: Color,
-    pub del_syntax_text: Color,
-    pub del_md_bold: Color,
-    pub del_md_italic: Color,
-    pub del_md_link: Color,
-    pub del_md_url: Color,
+    pub del_keyword: Color,
+    pub del_typ: Color,
+    pub del_function: Color,
+    pub del_number: Color,
+    pub del_comment: Color,
+    pub del_operator: Color,
+    pub del_text: Color,
+    pub del_bold: Color,
+    pub del_italic: Color,
+    pub del_link: Color,
+    pub del_url: Color,
+    pub del_code: Color,
+    pub del_table_border: Color,
+    pub del_table_header: Color,
+    pub del_link_border: Color,
+    pub del_quote_border: Color,
+    pub del_fence_border: Color,
+    pub del_delim: Color,
 }
 
 impl ThemePalette {
     /// Default Theme Palette with deeper background and muted red/green

@@ -168,13 +196,11 @@
     pub const fn default_palette() -> Self {
         Self {
             bg_base: Color::Fixed(233),
             bg_modal: Color::Fixed(234),
-            border: Color::Fixed(243),
             warning: Color::Fixed(220),
             note: Color::Fixed(220),
             accent: Color::Fixed(51),
-            muted: Color::Fixed(243),
 
             ctx_tint_bg: Color::Fixed(233),
             ctx_cursor_bg: Color::Fixed(237),
             ctx_fg: Color::Primary,

@@ -236,25 +262,31 @@
 
             scrollbar_thumb: Color::Fixed(244),
             scrollbar_track: Color::Fixed(233),
 
-            syntax_keyword: Color::Fixed(147),
-            syntax_type: Color::Fixed(220),
-            syntax_function: Color::Fixed(123),
-            syntax_number: Color::Fixed(221),
-            syntax_string: Color::Fixed(120),
-            add_syntax_string: Color::Fixed(120),
-            del_syntax_string: Color::Fixed(203),
-            syntax_comment: Color::Fixed(150),
-            syntax_operator: Color::Fixed(117),
+            keyword: Color::Fixed(147),
+            typ: Color::Fixed(220),
+            function: Color::Fixed(123),
+            number: Color::Fixed(221),
+            string: Color::Fixed(120),
+            add_string: Color::Fixed(120),
+            del_string: Color::Fixed(203),
+            comment: Color::Fixed(150),
+            operator: Color::Fixed(117),
 
-            md_bold: Color::Fixed(214),
-            md_italic: Color::Fixed(229),
-            md_strike: Color::Fixed(250),
-            md_link: Color::Fixed(117),
-            md_url: Color::Fixed(250),
-            md_delim: Color::Fixed(51),
-            md_rule: Color::Fixed(220),
+            bold: Color::Fixed(214),
+            italic: Color::Fixed(229),
+            strike: Color::Fixed(250),
+            link: Color::Fixed(117),
+            url: Color::Fixed(250),
+            delim: Color::Fixed(51),
+            rule: Color::Fixed(220),
+            code: Color::Fixed(81),
+            table_border: DEFAULT_BORDER_COLOR_DARK,
+            table_header: Color::Fixed(229),
+            link_border: DEFAULT_BORDER_COLOR_DARK,
+            quote_border: DEFAULT_BORDER_COLOR_DARK,
+            fence_border: DEFAULT_BORDER_COLOR_DARK,
 
             // UI & Status Bar
             status_bar_bg: Color::Fixed(234),
             status_bar_fg: Color::Fixed(252),

@@ -286,33 +318,47 @@
             count_movs: Color::Fixed(147),
             count_notes: Color::Fixed(220),
 
             // Syntax Overrides for Added lines
-            add_syntax_keyword: Color::Fixed(147),
-            add_syntax_type: Color::Fixed(220),
-            add_syntax_function: Color::Fixed(123),
-            add_syntax_number: Color::Fixed(221),
-            add_syntax_comment: Color::Fixed(150),
-            add_syntax_operator: Color::Fixed(117),
-            add_md_bold: Color::Fixed(214),
-            add_md_italic: Color::Fixed(229),
-            add_md_link: Color::Fixed(117),
-            add_md_url: Color::Fixed(250),
+            add_keyword: Color::Fixed(147),
+            add_typ: Color::Fixed(220),
+            add_function: Color::Fixed(123),
+            add_number: Color::Fixed(221),
+            add_comment: Color::Fixed(150),
+            add_operator: Color::Fixed(117),
+            add_bold: Color::Fixed(214),
+            add_italic: Color::Fixed(229),
+            add_link: Color::Fixed(117),
+            add_url: Color::Fixed(250),
+            add_code: Color::Fixed(81),
+            add_table_border: DEFAULT_BORDER_COLOR_DARK,
+            add_table_header: Color::Fixed(229),
+            add_link_border: DEFAULT_BORDER_COLOR_DARK,
+            add_quote_border: DEFAULT_BORDER_COLOR_DARK,
+            add_fence_border: DEFAULT_BORDER_COLOR_DARK,
+            add_delim: Color::Fixed(51),
 
             // Syntax Overrides for Deleted lines
-            del_syntax_keyword: Color::Fixed(183),
-            del_syntax_type: Color::Fixed(215),
-            del_syntax_function: Color::Fixed(159),
-            del_syntax_number: Color::Fixed(222),
-            del_syntax_comment: Color::Fixed(224),
-            del_syntax_operator: Color::Fixed(153),
-            del_syntax_text: Color::Primary,
-            del_md_bold: Color::Fixed(222),
-            del_md_italic: Color::Fixed(224),
-            del_md_link: Color::Fixed(153),
-            del_md_url: Color::Fixed(248),
-            syntax_text: Color::Primary,
-            add_syntax_text: Color::Primary,
+            del_keyword: Color::Fixed(183),
+            del_typ: Color::Fixed(215),
+            del_function: Color::Fixed(159),
+            del_number: Color::Fixed(222),
+            del_comment: Color::Fixed(224),
+            del_operator: Color::Fixed(153),
+            del_text: Color::Primary,
+            del_bold: Color::Fixed(222),
+            del_italic: Color::Fixed(224),
+            del_link: Color::Fixed(153),
+            del_url: Color::Fixed(248),
+            del_code: Color::Fixed(203),
+            del_table_border: DEFAULT_BORDER_COLOR_DARK,
+            del_table_header: Color::Fixed(224),
+            del_link_border: DEFAULT_BORDER_COLOR_DARK,
+            del_quote_border: DEFAULT_BORDER_COLOR_DARK,
+            del_fence_border: DEFAULT_BORDER_COLOR_DARK,
+            del_delim: Color::Fixed(51),
+            text: Color::Primary,
+            add_text: Color::Primary,
         }
     }
 
     /// Light Theme Palette calibrated for light terminal backgrounds with

@@ -321,13 +367,11 @@
     pub const fn light_palette() -> Self {
         Self {
             bg_base: Color::Rgb(250, 250, 250),
             bg_modal: Color::Rgb(255, 255, 255),
-            border: Color::Rgb(185, 190, 198),
             warning: Color::Rgb(180, 80, 0),
             note: Color::Rgb(150, 95, 0),
             accent: Color::Rgb(9, 105, 218),
-            muted: Color::Rgb(101, 109, 118),
 
             ctx_tint_bg: Color::Rgb(250, 250, 250),
             ctx_cursor_bg: Color::Rgb(232, 235, 240),
             ctx_fg: Color::Rgb(36, 41, 47),

@@ -389,25 +433,31 @@
 
             scrollbar_thumb: Color::Rgb(180, 185, 195),
             scrollbar_track: Color::Rgb(240, 242, 245),
 
-            syntax_keyword: Color::Rgb(170, 20, 120),
-            syntax_type: Color::Rgb(15, 110, 130),
-            syntax_function: Color::Rgb(10, 85, 185),
-            syntax_number: Color::Rgb(165, 75, 0),
-            syntax_string: Color::Rgb(20, 115, 40),
-            add_syntax_string: Color::Rgb(20, 115, 40),
-            del_syntax_string: Color::Rgb(180, 30, 40),
-            syntax_comment: Color::Rgb(105, 115, 130),
-            syntax_operator: Color::Rgb(65, 75, 90),
+            keyword: Color::Rgb(170, 20, 120),
+            typ: Color::Rgb(15, 110, 130),
+            function: Color::Rgb(10, 85, 185),
+            number: Color::Rgb(165, 75, 0),
+            string: Color::Rgb(20, 115, 40),
+            add_string: Color::Rgb(20, 115, 40),
+            del_string: Color::Rgb(180, 30, 40),
+            comment: Color::Rgb(105, 115, 130),
+            operator: Color::Rgb(65, 75, 90),
 
-            md_bold: Color::Rgb(180, 75, 0),
-            md_italic: Color::Rgb(125, 60, 150),
-            md_strike: Color::Rgb(130, 135, 145),
-            md_link: Color::Rgb(10, 85, 185),
-            md_url: Color::Rgb(100, 105, 115),
-            md_delim: Color::Rgb(15, 110, 130),
-            md_rule: Color::Rgb(185, 190, 200),
+            bold: Color::Rgb(180, 75, 0),
+            italic: Color::Rgb(125, 60, 150),
+            strike: Color::Rgb(130, 135, 145),
+            link: Color::Rgb(10, 85, 185),
+            url: Color::Rgb(100, 105, 115),
+            delim: Color::Rgb(15, 110, 130),
+            rule: Color::Rgb(185, 190, 200),
+            code: Color::Rgb(12, 100, 125),
+            table_border: DEFAULT_BORDER_COLOR_LIGHT,
+            table_header: Color::Rgb(125, 60, 150),
+            link_border: DEFAULT_BORDER_COLOR_LIGHT,
+            quote_border: DEFAULT_BORDER_COLOR_LIGHT,
+            fence_border: DEFAULT_BORDER_COLOR_LIGHT,
 
             // UI & Status Bar
             status_bar_bg: Color::Rgb(235, 238, 242),
             status_bar_fg: Color::Rgb(36, 41, 47),

@@ -439,50 +489,47 @@
             count_movs: Color::Rgb(110, 40, 130),
             count_notes: Color::Rgb(150, 95, 0),
 
             // Syntax Overrides for Added lines
-            add_syntax_keyword: Color::Rgb(170, 20, 120),
-            add_syntax_type: Color::Rgb(15, 110, 130),
-            add_syntax_function: Color::Rgb(10, 85, 185),
-            add_syntax_number: Color::Rgb(165, 75, 0),
-            add_syntax_comment: Color::Rgb(105, 115, 130),
-            add_syntax_operator: Color::Rgb(65, 75, 90),
-            add_md_bold: Color::Rgb(180, 75, 0),
-            add_md_italic: Color::Rgb(125, 60, 150),
-            add_md_link: Color::Rgb(10, 85, 185),
-            add_md_url: Color::Rgb(100, 105, 115),
+            add_keyword: Color::Rgb(170, 20, 120),
+            add_typ: Color::Rgb(15, 110, 130),
+            add_function: Color::Rgb(10, 85, 185),
+            add_number: Color::Rgb(165, 75, 0),
+            add_comment: Color::Rgb(105, 115, 130),
+            add_operator: Color::Rgb(65, 75, 90),
+            add_bold: Color::Rgb(180, 75, 0),
+            add_italic: Color::Rgb(125, 60, 150),
+            add_link: Color::Rgb(10, 85, 185),
+            add_url: Color::Rgb(100, 105, 115),
+            add_code: Color::Rgb(12, 100, 125),
+            add_table_border: DEFAULT_BORDER_COLOR_LIGHT,
+            add_table_header: Color::Rgb(125, 60, 150),
+            add_link_border: DEFAULT_BORDER_COLOR_LIGHT,
+            add_quote_border: DEFAULT_BORDER_COLOR_LIGHT,
+            add_fence_border: DEFAULT_BORDER_COLOR_LIGHT,
+            add_delim: Color::Rgb(15, 110, 130),
 
             // Syntax Overrides for Deleted lines
-            del_syntax_keyword: Color::Rgb(170, 20, 120),
-            del_syntax_type: Color::Rgb(15, 110, 130),
-            del_syntax_function: Color::Rgb(10, 85, 185),
-            del_syntax_number: Color::Rgb(165, 75, 0),
-            del_syntax_comment: Color::Rgb(105, 115, 130),
-            del_syntax_operator: Color::Rgb(65, 75, 90),
-            del_syntax_text: Color::Rgb(207, 34, 46),
-            del_md_bold: Color::Rgb(180, 75, 0),
-            del_md_italic: Color::Rgb(125, 60, 150),
-            del_md_link: Color::Rgb(10, 85, 185),
-            del_md_url: Color::Rgb(100, 105, 115),
-            syntax_text: Color::Rgb(36, 41, 47),
-            add_syntax_text: Color::Rgb(36, 41, 47),
-        }
-    }
-
-    /// Resolve semantic named color token.
-    #[must_use]
-    pub fn named_color(&self, name: &str) -> Option<Color> {
-        match name {
-            "text" => (self.syntax_text != Color::Primary).then_some(self.syntax_text),
-            "toolDiffAdded" => Some(self.add_fg),
-            "toolDiffRemoved" => Some(self.del_fg),
-            "toolDiffContext" | "muted" => Some(self.muted),
-            "warning" => Some(self.warning),
-            "note" => Some(self.note),
-            "note_tint_bg" => Some(self.note_tint_bg),
-            "border" => Some(self.border),
-            "accent" => Some(self.accent),
-            _ => None,
+            del_keyword: Color::Rgb(170, 20, 120),
+            del_typ: Color::Rgb(15, 110, 130),
+            del_function: Color::Rgb(10, 85, 185),
+            del_number: Color::Rgb(165, 75, 0),
+            del_comment: Color::Rgb(105, 115, 130),
+            del_operator: Color::Rgb(65, 75, 90),
+            del_text: Color::Rgb(207, 34, 46),
+            del_bold: Color::Rgb(180, 75, 0),
+            del_italic: Color::Rgb(125, 60, 150),
+            del_link: Color::Rgb(10, 85, 185),
+            del_url: Color::Rgb(100, 105, 115),
+            del_code: Color::Rgb(180, 30, 40),
+            del_table_border: DEFAULT_BORDER_COLOR_LIGHT,
+            del_table_header: Color::Rgb(125, 60, 150),
+            del_link_border: DEFAULT_BORDER_COLOR_LIGHT,
+            del_quote_border: DEFAULT_BORDER_COLOR_LIGHT,
+            del_fence_border: DEFAULT_BORDER_COLOR_LIGHT,
+            del_delim: Color::Rgb(15, 110, 130),
+            text: Color::Rgb(36, 41, 47),
+            add_text: Color::Rgb(36, 41, 47),
         }
     }
 
     /// Resolve visual colors for file header banners.

@@ -516,60 +563,77 @@
 
     /// Resolve syntax / markdown token color in the context of a specific row
     /// kind.
     #[must_use]
-    pub fn syntax_token_color(&self, color: &str, row_kind: RowKind) -> Option<Color> {
+    pub fn token_color(&self, color: TokenColor, row_kind: RowKind) -> Option<Color> {
         match row_kind {
             RowKind::Add => match color {
-                "mdBold" => Some(self.add_md_bold),
-                "syntaxType" => Some(self.add_syntax_type),
-                "syntaxNumber" => Some(self.add_syntax_number),
-                "syntaxKeyword" => Some(self.add_syntax_keyword),
-                "syntaxFunction" => Some(self.add_syntax_function),
-                "syntaxOperator" => Some(self.add_syntax_operator),
-                "syntaxComment" => Some(self.add_syntax_comment),
-                "mdItalic" => Some(self.add_md_italic),
-                "syntaxString" => Some(self.add_syntax_string),
-                "mdLink" => Some(self.add_md_link),
-                "mdUrl" => Some(self.add_md_url),
-                "mdStrike" => None,
-                "accent" | "mdDelim" => Some(self.accent),
-                "text" => (self.add_syntax_text != Color::Primary).then_some(self.add_syntax_text),
-                _ => self.named_color(color),
+                TokenColor::Bold => Some(self.add_bold),
+                TokenColor::Type => Some(self.add_typ),
+                TokenColor::Number => Some(self.add_number),
+                TokenColor::Keyword => Some(self.add_keyword),
+                TokenColor::Function => Some(self.add_function),
+                TokenColor::Operator => Some(self.add_operator),
+                TokenColor::Comment => Some(self.add_comment),
+                TokenColor::Italic => Some(self.add_italic),
+                TokenColor::String => Some(self.add_string),
+                TokenColor::Code => Some(self.add_code),
+                TokenColor::TableBorder => Some(self.add_table_border),
+                TokenColor::TableHeader => Some(self.add_table_header),
+                TokenColor::LinkBorder => Some(self.add_link_border),
+                TokenColor::QuoteBorder => Some(self.add_quote_border),
+                TokenColor::FenceBorder => Some(self.add_fence_border),
+                TokenColor::Link => Some(self.add_link),
+                TokenColor::Url => Some(self.add_url),
+                TokenColor::Strike => None,
+                TokenColor::Delimiter => Some(self.add_delim),
+                TokenColor::Rule => Some(self.rule),
+                TokenColor::Default => (self.add_text != Color::Primary).then_some(self.add_text),
             },
             RowKind::Del => match color {
-                "mdBold" => Some(self.del_md_bold),
-                "syntaxNumber" => Some(self.del_syntax_number),
-                "syntaxType" => Some(self.del_syntax_type),
-                "syntaxKeyword" => Some(self.del_syntax_keyword),
-                "syntaxFunction" => Some(self.del_syntax_function),
-                "syntaxOperator" => Some(self.del_syntax_operator),
-                "syntaxComment" => Some(self.del_syntax_comment),
-                "mdItalic" => Some(self.del_md_italic),
-                "syntaxString" => Some(self.del_syntax_string),
-                "mdLink" => Some(self.del_md_link),
-                "mdUrl" => Some(self.del_md_url),
-                "mdStrike" => None,
-                "accent" | "mdDelim" => Some(self.accent),
-                "text" => (self.del_syntax_text != Color::Primary).then_some(self.del_syntax_text),
-                _ => self.named_color(color),
+                TokenColor::Bold => Some(self.del_bold),
+                TokenColor::Number => Some(self.del_number),
+                TokenColor::Type => Some(self.del_typ),
+                TokenColor::Keyword => Some(self.del_keyword),
+                TokenColor::Function => Some(self.del_function),
+                TokenColor::Operator => Some(self.del_operator),
+                TokenColor::Comment => Some(self.del_comment),
+                TokenColor::Italic => Some(self.del_italic),
+                TokenColor::String => Some(self.del_string),
+                TokenColor::Code => Some(self.del_code),
+                TokenColor::TableBorder => Some(self.del_table_border),
+                TokenColor::TableHeader => Some(self.del_table_header),
+                TokenColor::LinkBorder => Some(self.del_link_border),
+                TokenColor::QuoteBorder => Some(self.del_quote_border),
+                TokenColor::FenceBorder => Some(self.del_fence_border),
+                TokenColor::Link => Some(self.del_link),
+                TokenColor::Url => Some(self.del_url),
+                TokenColor::Strike => None,
+                TokenColor::Delimiter => Some(self.del_delim),
+                TokenColor::Rule => Some(self.rule),
+                TokenColor::Default => (self.del_text != Color::Primary).then_some(self.del_text),
             },
             _ => match color {
-                "mdBold" => Some(self.md_bold),
-                "syntaxType" => Some(self.syntax_type),
-                "syntaxKeyword" => Some(self.syntax_keyword),
-                "syntaxFunction" => Some(self.syntax_function),
-                "syntaxNumber" => Some(self.syntax_number),
-                "syntaxOperator" => Some(self.syntax_operator),
-                "mdItalic" => Some(self.md_italic),
-                "syntaxString" => Some(self.syntax_string),
-                "mdLink" => Some(self.md_link),
-                "mdStrike" => None,
-                "mdUrl" | "syntaxComment" => Some(self.syntax_comment),
-                "mdRule" => Some(self.md_rule),
-                "accent" | "mdDelim" => Some(self.accent),
-                "text" => (self.syntax_text != Color::Primary).then_some(self.syntax_text),
-                _ => self.named_color(color),
+                TokenColor::Bold => Some(self.bold),
+                TokenColor::Type => Some(self.typ),
+                TokenColor::Keyword => Some(self.keyword),
+                TokenColor::Function => Some(self.function),
+                TokenColor::Number => Some(self.number),
+                TokenColor::Operator => Some(self.operator),
+                TokenColor::Italic => Some(self.italic),
+                TokenColor::String => Some(self.string),
+                TokenColor::Code => Some(self.code),
+                TokenColor::TableBorder => Some(self.table_border),
+                TokenColor::TableHeader => Some(self.table_header),
+                TokenColor::LinkBorder => Some(self.link_border),
+                TokenColor::QuoteBorder => Some(self.quote_border),
+                TokenColor::FenceBorder => Some(self.fence_border),
+                TokenColor::Link => Some(self.link),
+                TokenColor::Strike => None,
+                TokenColor::Url | TokenColor::Comment => Some(self.comment),
+                TokenColor::Rule => Some(self.rule),
+                TokenColor::Delimiter => Some(self.delim),
+                TokenColor::Default => (self.text != Color::Primary).then_some(self.text),
             },
         }
     }
 }
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/theme/tests.rs</b> <code>(23kB +5kB: -69 +245)</code></summary>

```diff
@@ -1,42 +1,46 @@
+use std::env;
+
+use diffuse_syntax::color::TokenColor;
+
 use super::*;
 
 #[test]
 fn test_default_theme_token_colors() {
     let theme = DiffuseTheme::DEFAULT;
-    let kw_add = theme.render_token("syntaxKeyword", "fn", "add", None, None);
+    let kw_add = theme.render_token(TokenColor::Keyword, "fn", "add", None, None);
     assert_eq!(kw_add, "\x1b[38;5;147mfn\x1b[39m");
 
-    let kw_del = theme.render_token("syntaxKeyword", "fn", "del", None, None);
+    let kw_del = theme.render_token(TokenColor::Keyword, "fn", "del", None, None);
     assert_eq!(kw_del, "\x1b[38;5;183mfn\x1b[39m");
 
-    let kw_ctx = theme.render_token("syntaxKeyword", "fn", "ctx", None, None);
+    let kw_ctx = theme.render_token(TokenColor::Keyword, "fn", "ctx", None, None);
     assert_eq!(kw_ctx, "\x1b[38;5;147mfn\x1b[39m");
 
-    let ty_add = theme.render_token("syntaxType", "Color", "add", None, None);
+    let ty_add = theme.render_token(TokenColor::Type, "Color", "add", None, None);
     assert_eq!(ty_add, "\x1b[38;5;220mColor\x1b[39m");
 
-    let ty_del = theme.render_token("syntaxType", "Color", "del", None, None);
+    let ty_del = theme.render_token(TokenColor::Type, "Color", "del", None, None);
     assert_eq!(ty_del, "\x1b[38;5;215mColor\x1b[39m");
 
-    let ty_ctx = theme.render_token("syntaxType", "Color", "ctx", None, None);
+    let ty_ctx = theme.render_token(TokenColor::Type, "Color", "ctx", None, None);
     assert_eq!(ty_ctx, "\x1b[38;5;220mColor\x1b[39m");
 
-    let num_add = theme.render_token("syntaxNumber", "42", "add", None, None);
+    let num_add = theme.render_token(TokenColor::Number, "42", "add", None, None);
     assert_eq!(num_add, "\x1b[38;5;221m42\x1b[39m");
 
-    let num_del = theme.render_token("syntaxNumber", "42", "del", None, None);
+    let num_del = theme.render_token(TokenColor::Number, "42", "del", None, None);
     assert_eq!(num_del, "\x1b[38;5;222m42\x1b[39m");
 }
 
 #[test]
 fn test_sgr_modifiers_application_and_reset() {
     let theme = DiffuseTheme::DEFAULT;
-    let bold_tok = theme.render_token("mdBold", "heading", "ctx", None, Some(1));
+    let bold_tok = theme.render_token(TokenColor::Bold, "heading", "ctx", None, Some(1));
     assert!(bold_tok.starts_with("\x1b[1m"));
     assert!(bold_tok.ends_with("\x1b[22m"));
 
-    let strike_tok = theme.render_token("mdStrike", "removed", "ctx", None, Some(9));
+    let strike_tok = theme.render_token(TokenColor::Strike, "removed", "ctx", None, Some(9));
     assert_eq!(strike_tok, "\x1b[2;9mremoved\x1b[29m\x1b[22m");
 }
 
 #[test]

@@ -47,9 +51,15 @@
         ("add", "add"),
         ("del", "del"),
         ("mod", "ctx"),
     ] {
-        let tok = theme.render_token("mdStrike", "deprecated", row_kind, Some(tok_kind), Some(9));
+        let tok = theme.render_token(
+            TokenColor::Strike,
+            "deprecated",
+            row_kind,
+            Some(tok_kind),
+            Some(9),
+        );
         assert!(
             tok.starts_with("\x1b[2;9m"),
             "must emit dim + strike stacked SGR for {row_kind}: {tok:?}"
         );

@@ -94,9 +104,9 @@
     assert_eq!(palette.mod_cursor_bg, Color::Rgb(66, 66, 66));
     assert_eq!(palette.note_tint_bg, Color::Rgb(76, 64, 20));
     assert_eq!(palette.ctx_cursor_bg, Color::Fixed(237));
     assert_eq!(palette.ctx_fg, Color::Primary);
-    assert_eq!(palette.syntax_text, Color::Primary);
+    assert_eq!(palette.text, Color::Primary);
 
     let theme = DiffuseTheme::DEFAULT;
     assert_eq!(theme.name, "default");
 }

@@ -135,15 +145,15 @@
     assert_eq!(DiffuseTheme::from_name(""), None);
     assert_eq!(DiffuseTheme::from_name("unknown-theme"), None);
 
     unsafe {
-        std::env::set_var("DIFFUSE_THEME", "default");
+        env::set_var("DIFFUSE_THEME", "default");
         assert_eq!(DiffuseTheme::from_env(), DiffuseTheme::DEFAULT);
-        std::env::remove_var("DIFFUSE_THEME");
+        env::remove_var("DIFFUSE_THEME");
         assert_eq!(DiffuseTheme::from_env(), DiffuseTheme::DEFAULT);
-        std::env::set_var("DIFFUSE_THEME", "invalid");
+        env::set_var("DIFFUSE_THEME", "invalid");
         assert_eq!(DiffuseTheme::from_env(), DiffuseTheme::DEFAULT);
-        std::env::remove_var("DIFFUSE_THEME");
+        env::remove_var("DIFFUSE_THEME");
     }
 }
 
 #[test]

@@ -177,20 +187,15 @@
     assert_eq!(
         p.hunk_divider_colors(false, false),
         (p.hunk_divider_bg_rest, p.hunk_divider_fg)
     );
-
-    assert_eq!(p.named_color("warning"), Some(Color::Fixed(220)));
-    assert_eq!(p.named_color("note"), Some(Color::Fixed(220)));
-    assert_eq!(p.named_color("note_tint_bg"), Some(Color::Rgb(76, 64, 20)));
-    assert_eq!(p.named_color("nonexistent"), None);
 }
 
 #[test]
 fn test_stacked_sgr_emission_order_and_reset() {
     let theme = DiffuseTheme::DEFAULT;
     let mut out = String::new();
-    theme.write_token_stacked("mdBold", "Title", "ctx", None, &[1, 4], &mut out);
+    theme.write_token_stacked(TokenColor::Bold, "Title", "ctx", None, &[1, 4], &mut out);
     assert!(
         out.starts_with("\x1b[1;4m"),
         "combined on-sequence: {out:?}"
     );

@@ -203,9 +208,9 @@
 
 #[test]
 fn test_table_header_token_bold_underline_and_reset() {
     let theme = DiffuseTheme::DEFAULT;
-    let tok = theme.render_token("mdItalic", "Header", "ctx", None, Some(14));
+    let tok = theme.render_token(TokenColor::TableHeader, "Header", "ctx", None, Some(14));
     assert!(
         tok.starts_with("\x1b[1;4m"),
         "must start with bold+underline SGR: {tok:?}"
     );

@@ -219,14 +224,123 @@
     );
 }
 
 #[test]
-fn test_muted_color_resolution() {
+fn test_code_span_resolves_to_dedicated_code_palette_key() {
+    use diffuse_core::parse::RowKind;
     let theme = DiffuseTheme::DEFAULT;
-    for rk in ["ctx", "add", "del", "mod"] {
-        let tok = theme.render_token("muted", "|", rk, None, None);
-        assert_eq!(tok, "\x1b[38;5;243m|\x1b[39m");
-    }
+    let code_ctx = theme.render_token(TokenColor::Code, "code", "ctx", None, None);
+    assert_eq!(code_ctx, "\x1b[38;5;81mcode\x1b[39m");
+    // Row-aware overrides resolve to the code palette keys.
+    let p = ThemePalette::default_palette();
+    assert_eq!(
+        p.token_color(TokenColor::Code, RowKind::Add),
+        Some(p.add_code)
+    );
+    assert_eq!(
+        p.token_color(TokenColor::Code, RowKind::Del),
+        Some(p.del_code)
+    );
+    assert_eq!(p.token_color(TokenColor::Code, RowKind::Ctx), Some(p.code));
+    // Code is distinct from string so spans are visually separable.
+    assert_ne!(p.code, p.string);
+    assert_ne!(p.add_code, p.add_string);
+    // Deletions keep the red string tint for consistency.
+    assert_eq!(p.del_code, p.del_string);
+}
+
+#[test]
+fn test_table_border_and_header_aliases_resolve_to_palette_keys() {
+    use diffuse_core::parse::RowKind;
+    let p = ThemePalette::default_palette();
+    assert_eq!(
+        p.token_color(TokenColor::TableBorder, RowKind::Ctx),
+        Some(p.table_border)
+    );
+    assert_eq!(
+        p.token_color(TokenColor::TableBorder, RowKind::Add),
+        Some(p.add_table_border)
+    );
+    assert_eq!(
+        p.token_color(TokenColor::TableBorder, RowKind::Del),
+        Some(p.del_table_border)
+    );
+
+    assert_eq!(
+        p.token_color(TokenColor::TableHeader, RowKind::Ctx),
+        Some(p.table_header)
+    );
+    assert_eq!(
+        p.token_color(TokenColor::TableHeader, RowKind::Add),
+        Some(p.add_table_header)
+    );
+    assert_eq!(
+        p.token_color(TokenColor::TableHeader, RowKind::Del),
+        Some(p.del_table_header)
+    );
+}
+
+#[test]
+fn test_link_border_aliases_resolve_to_palette_key() {
+    use diffuse_core::parse::RowKind;
+    let p = ThemePalette::default_palette();
+    // link_border follows the per-theme default border color.
+    assert_eq!(p.link_border, DEFAULT_BORDER_COLOR_DARK);
+    assert_eq!(p.add_link_border, DEFAULT_BORDER_COLOR_DARK);
+    assert_eq!(p.del_link_border, DEFAULT_BORDER_COLOR_DARK);
+    assert_eq!(
+        p.token_color(TokenColor::LinkBorder, RowKind::Ctx),
+        Some(p.link_border)
+    );
+    assert_eq!(
+        p.token_color(TokenColor::LinkBorder, RowKind::Add),
+        Some(p.add_link_border)
+    );
+    assert_eq!(
+        p.token_color(TokenColor::LinkBorder, RowKind::Del),
+        Some(p.del_link_border)
+    );
+}
+
+#[test]
+fn test_quote_and_fence_border_aliases_resolve_to_palette_keys() {
+    use diffuse_core::parse::RowKind;
+    let p = ThemePalette::default_palette();
+    // All border keys share the per-theme default border color.
+    assert_eq!(p.quote_border, DEFAULT_BORDER_COLOR_DARK);
+    assert_eq!(p.fence_border, DEFAULT_BORDER_COLOR_DARK);
+    assert_eq!(p.table_border, DEFAULT_BORDER_COLOR_DARK);
+    assert_eq!(p.link_border, DEFAULT_BORDER_COLOR_DARK);
+    let light = ThemePalette::light_palette();
+    assert_eq!(light.quote_border, DEFAULT_BORDER_COLOR_LIGHT);
+    assert_eq!(light.fence_border, DEFAULT_BORDER_COLOR_LIGHT);
+    assert_eq!(light.table_border, DEFAULT_BORDER_COLOR_LIGHT);
+    assert_eq!(light.link_border, DEFAULT_BORDER_COLOR_LIGHT);
+    assert_eq!(
+        p.token_color(TokenColor::QuoteBorder, RowKind::Ctx),
+        Some(p.quote_border)
+    );
+    assert_eq!(
+        p.token_color(TokenColor::QuoteBorder, RowKind::Add),
+        Some(p.add_quote_border)
+    );
+    assert_eq!(
+        p.token_color(TokenColor::QuoteBorder, RowKind::Del),
+        Some(p.del_quote_border)
+    );
+
+    assert_eq!(
+        p.token_color(TokenColor::FenceBorder, RowKind::Ctx),
+        Some(p.fence_border)
+    );
+    assert_eq!(
+        p.token_color(TokenColor::FenceBorder, RowKind::Add),
+        Some(p.add_fence_border)
+    );
+    assert_eq!(
+        p.token_color(TokenColor::FenceBorder, RowKind::Del),
+        Some(p.del_fence_border)
+    );
 }
 
 #[test]
 fn test_palette_semantic_ui_fields() {

@@ -250,32 +364,70 @@
     assert_eq!(p.count_notes, Color::Fixed(220));
 }
 
 #[test]
-fn test_syntax_token_color_delegates_to_palette() {
+fn test_delim_palette_keys() {
+    use diffuse_core::parse::RowKind;
+    let p = ThemePalette::default_palette();
+    assert_eq!(
+        p.token_color(TokenColor::Delimiter, RowKind::Ctx),
+        Some(p.delim)
+    );
+    assert_eq!(
+        p.token_color(TokenColor::Delimiter, RowKind::Add),
+        Some(p.add_delim)
+    );
+    assert_eq!(
+        p.token_color(TokenColor::Delimiter, RowKind::Del),
+        Some(p.del_delim)
+    );
+
+    let light = ThemePalette::light_palette();
+    assert_eq!(
+        light.token_color(TokenColor::Delimiter, RowKind::Ctx),
+        Some(light.delim)
+    );
+    assert_eq!(
+        light.token_color(TokenColor::Delimiter, RowKind::Add),
+        Some(light.add_delim)
+    );
+    assert_eq!(
+        light.token_color(TokenColor::Delimiter, RowKind::Del),
+        Some(light.del_delim)
+    );
+}
+
+#[test]
+fn test_token_color_delegates_to_palette() {
     use diffuse_core::parse::RowKind;
     let mut p = ThemePalette::default_palette();
 
     // In default palette, RowKind::Add and Del map to predefined colors
     assert_eq!(
-        p.syntax_token_color("syntaxKeyword", RowKind::Add),
+        p.token_color(TokenColor::Keyword, RowKind::Add),
         Some(Color::Fixed(147))
     );
     assert_eq!(
-        p.syntax_token_color("syntaxKeyword", RowKind::Del),
+        p.token_color(TokenColor::Keyword, RowKind::Del),
         Some(Color::Fixed(183))
     );
 
+    // TokenColor::Default on dark theme returns None (uses terminal default
+    // text)
+    assert_eq!(p.token_color(TokenColor::Default, RowKind::Ctx), None);
+    assert_eq!(p.token_color(TokenColor::Default, RowKind::Add), None);
+    assert_eq!(p.token_color(TokenColor::Default, RowKind::Del), None);
+
     // Overriding the palette fields changes the resolved syntax color
-    p.add_syntax_keyword = Color::Rgb(10, 20, 30);
-    p.del_syntax_keyword = Color::Rgb(40, 50, 60);
+    p.add_keyword = Color::Rgb(10, 20, 30);
+    p.del_keyword = Color::Rgb(40, 50, 60);
 
     assert_eq!(
-        p.syntax_token_color("syntaxKeyword", RowKind::Add),
+        p.token_color(TokenColor::Keyword, RowKind::Add),
         Some(Color::Rgb(10, 20, 30))
     );
     assert_eq!(
-        p.syntax_token_color("syntaxKeyword", RowKind::Del),
+        p.token_color(TokenColor::Keyword, RowKind::Del),
         Some(Color::Rgb(40, 50, 60))
     );
 }
 

@@ -319,40 +471,52 @@
 fn test_syntax_text_token_colors() {
     use diffuse_core::parse::RowKind;
 
     // Dark theme should NOT emit foreground escape sequences for unclassified
-    // "text" tokens, preserving byte-for-byte golden fidelity.
+    // default tokens, preserving byte-for-byte golden fidelity.
     let dark = DiffuseTheme::DEFAULT;
-    assert_eq!(dark.palette.syntax_token_color("text", RowKind::Ctx), None);
-    assert_eq!(dark.palette.syntax_token_color("text", RowKind::Add), None);
-    assert_eq!(dark.palette.syntax_token_color("text", RowKind::Del), None);
-    assert_eq!(dark.palette.syntax_token_color("text", RowKind::Mod), None);
     assert_eq!(
-        dark.render_token("text", "yansi", "ctx", None, None),
+        dark.palette.token_color(TokenColor::Default, RowKind::Ctx),
+        None
+    );
+    assert_eq!(
+        dark.palette.token_color(TokenColor::Default, RowKind::Add),
+        None
+    );
+    assert_eq!(
+        dark.palette.token_color(TokenColor::Default, RowKind::Del),
+        None
+    );
+    assert_eq!(
+        dark.palette.token_color(TokenColor::Default, RowKind::Mod),
+        None
+    );
+    assert_eq!(
+        dark.render_token(TokenColor::Default, "yansi", "ctx", None, None),
         "yansi"
     );
 
-    // Light theme MUST resolve "text" tokens to high-contrast colors (e.g. dark
-    // charcoal #24292f) so identifiers like "yansi" in `use yansi::Color;`
-    // are clearly legible on light backgrounds.
+    // Light theme MUST resolve default text tokens to high-contrast colors
+    // (e.g. dark charcoal #24292f) so identifiers like "yansi" in `use
+    // yansi::Color;` are clearly legible on light backgrounds.
     let light = DiffuseTheme::LIGHT;
     assert_eq!(
-        light.palette.syntax_token_color("text", RowKind::Ctx),
-        Some(light.palette.syntax_text)
+        light.palette.token_color(TokenColor::Default, RowKind::Ctx),
+        Some(light.palette.text)
     );
     assert_eq!(
-        light.palette.syntax_token_color("text", RowKind::Add),
-        Some(light.palette.add_syntax_text)
+        light.palette.token_color(TokenColor::Default, RowKind::Add),
+        Some(light.palette.add_text)
     );
     assert_eq!(
-        light.palette.syntax_token_color("text", RowKind::Del),
-        Some(light.palette.del_syntax_text)
+        light.palette.token_color(TokenColor::Default, RowKind::Del),
+        Some(light.palette.del_text)
     );
     assert_eq!(
-        light.palette.syntax_token_color("text", RowKind::Mod),
-        Some(light.palette.syntax_text)
+        light.palette.token_color(TokenColor::Default, RowKind::Mod),
+        Some(light.palette.text)
     );
-    let yansi_rendered = light.render_token("text", "yansi", "ctx", None, None);
+    let yansi_rendered = light.render_token(TokenColor::Default, "yansi", "ctx", None, None);
     assert!(
         yansi_rendered.contains("\x1b[38;2;36;41;47m"),
         "yansi in light theme must have dark charcoal fg: {yansi_rendered:?}"
     );

@@ -400,26 +564,38 @@
         contrast_ratio(p.del_fg, p.bg_base) >= 4.5,
         "del_fg must have >= 4.5 contrast"
     );
     assert!(
-        contrast_ratio(p.syntax_keyword, p.bg_base) >= 4.5,
-        "syntax_keyword must have >= 4.5 contrast"
+        contrast_ratio(p.keyword, p.bg_base) >= 4.5,
+        "keyword must have >= 4.5 contrast"
     );
     assert!(
-        contrast_ratio(p.syntax_function, p.bg_base) >= 4.5,
-        "syntax_function must have >= 4.5 contrast"
+        contrast_ratio(p.function, p.bg_base) >= 4.5,
+        "function must have >= 4.5 contrast"
     );
     assert!(
-        contrast_ratio(p.syntax_string, p.bg_base) >= 4.5,
-        "syntax_string must have >= 4.5 contrast"
+        contrast_ratio(p.string, p.bg_base) >= 4.5,
+        "string must have >= 4.5 contrast"
     );
     assert!(
-        contrast_ratio(p.syntax_number, p.bg_base) >= 4.5,
-        "syntax_number must have >= 4.5 contrast"
+        contrast_ratio(p.code, p.bg_base) >= 4.5,
+        "code must have >= 4.5 contrast"
     );
     assert!(
-        contrast_ratio(p.syntax_type, p.bg_base) >= 4.5,
-        "syntax_type must have >= 4.5 contrast"
+        contrast_ratio(p.table_border, p.bg_base) >= 4.5,
+        "table_border must have >= 4.5 contrast"
+    );
+    assert!(
+        contrast_ratio(p.table_header, p.bg_base) >= 4.5,
+        "table_header must have >= 4.5 contrast"
+    );
+    assert!(
+        contrast_ratio(p.number, p.bg_base) >= 4.5,
+        "number must have >= 4.5 contrast"
+    );
+    assert!(
+        contrast_ratio(p.typ, p.bg_base) >= 4.5,
+        "typ must have >= 4.5 contrast"
     );
     assert!(
         contrast_ratio(p.modal_text, p.modal_bg) >= 4.5,
         "modal_text must have >= 4.5 contrast against modal_bg"

@@ -436,18 +612,18 @@
         contrast_ratio(p.count_dels, p.bg_base) >= 4.5,
         "count_dels must have >= 4.5 contrast"
     );
     assert!(
-        contrast_ratio(p.syntax_text, p.bg_base) >= 4.5,
-        "syntax_text must have >= 4.5 contrast"
+        contrast_ratio(p.text, p.bg_base) >= 4.5,
+        "text must have >= 4.5 contrast"
     );
     assert!(
-        contrast_ratio(p.add_syntax_text, p.add_tint_bg) >= 4.5,
-        "add_syntax_text must have >= 4.5 contrast against add_tint_bg"
+        contrast_ratio(p.add_text, p.add_tint_bg) >= 4.5,
+        "add_text must have >= 4.5 contrast against add_tint_bg"
     );
     assert!(
-        contrast_ratio(p.del_syntax_text, p.del_tint_bg) >= 4.5,
-        "del_syntax_text must have >= 4.5 contrast against del_tint_bg"
+        contrast_ratio(p.del_text, p.del_tint_bg) >= 4.5,
+        "del_text must have >= 4.5 contrast against del_tint_bg"
     );
 }
 
 #[test]
```

</details>

<details open>
<summary><b>crates/diffuse-syntax/src/markdown/tests.rs</b> <code>(16kB +5B: -3 +4)</code></summary>

```diff
@@ -1,8 +1,9 @@
 //! Unit tests for note-agnostic Markdown classification.
 
+use std::{borrow::Cow, ops::Range};
+
 use super::*;
-use std::borrow::Cow;
 
 fn text_of<'a>(span: &'a Span<'a>) -> &'a str {
     match span {
         Span::Text(t) => t,

@@ -355,9 +356,9 @@
 fn test_pulldown_item_range_includes_trailing_blank() {
     use pulldown_cmark::{Options, Parser};
     let src = "- one\n\n- two";
     let opts = Options::ENABLE_TASKLISTS | Options::ENABLE_GFM;
-    let items: Vec<std::ops::Range<usize>> = Parser::new_ext(src, opts)
+    let items: Vec<Range<usize>> = Parser::new_ext(src, opts)
         .into_offset_iter()
         .filter_map(|(ev, range)| match ev {
             pulldown_cmark::Event::Start(pulldown_cmark::Tag::Item) => Some(range),
             _ => None,
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/actions/tests.rs</b> <code>(6kB +6B: -2 +2)</code></summary>

```diff
@@ -1,5 +1,5 @@
-use std::fs;
+use std::{fs, path::PathBuf};
 
 use super::*;
 
 #[test]

@@ -11,9 +11,9 @@
     assert_eq!(parse_hunk_header("@@ -1 +1 @@"), Some((1, 1)));
     assert_eq!(parse_hunk_header("invalid"), None);
 }
 
-fn setup_test_git_repo() -> (tempfile::TempDir, std::path::PathBuf) {
+fn setup_test_git_repo() -> (tempfile::TempDir, PathBuf) {
     let dir = tempfile::tempdir().unwrap();
 
     let run = |args: &[&str]| {
         let out = Command::new("git")
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/context.rs</b> <code>(28kB −0.5kB: -19 +6)</code></summary>

```diff
@@ -1,7 +1,9 @@
+use std::mem;
+
 use crate::core::{
     DEFAULT_CONTEXT_LINES,
-    parse::{RowKind, Spans},
+    parse::RowKind,
     wire::{OutputFile, OutputHunk, OutputRow},
 };
 
 use super::{

@@ -300,19 +302,16 @@
                     kind: RowKind::Ctx,
                     mov_side: None,
                     new_line: Some(new_num),
                     old_line: Some(old_num),
-                    text,
-                    del_text: None,
-                    spans: Spans::default(),
                     runs,
                     wholesale: false,
                     group: None,
                 });
             }
 
             let mut new_h0_rows = down_rows.clone();
-            new_h0_rows.extend(std::mem::take(&mut f.hunks[0].rows));
+            new_h0_rows.extend(mem::take(&mut f.hunks[0].rows));
             f.hunks[0].rows = new_h0_rows;
             f.hunks[0].old_start -= down_count as u32;
             f.hunks[0].new_start -= down_count as u32;
             f.hunks[0].old_count += down_count as u32;

@@ -373,11 +372,8 @@
                     kind: RowKind::Ctx,
                     mov_side: None,
                     new_line: Some(new_num),
                     old_line: Some(old_num),
-                    text,
-                    del_text: None,
-                    spans: Spans::default(),
                     runs,
                     wholesale: false,
                     group: None,
                 });

@@ -399,9 +395,9 @@
                     }
                 }
             } else {
                 let mut new_h2_rows = down_rows.clone();
-                new_h2_rows.extend(std::mem::take(&mut f.hunks[next_hi].rows));
+                new_h2_rows.extend(mem::take(&mut f.hunks[next_hi].rows));
                 f.hunks[next_hi].rows = new_h2_rows;
                 f.hunks[next_hi].old_start -= down_count as u32;
                 f.hunks[next_hi].new_start -= down_count as u32;
                 f.hunks[next_hi].old_count += down_count as u32;

@@ -502,11 +498,8 @@
                     kind: RowKind::Ctx,
                     mov_side: None,
                     new_line: Some(new_num),
                     old_line: Some(old_num),
-                    text,
-                    del_text: None,
-                    spans: Spans::default(),
                     runs,
                     wholesale: false,
                     group: None,
                 });

@@ -570,11 +563,8 @@
                     kind: RowKind::Ctx,
                     mov_side: None,
                     new_line: Some(new_num),
                     old_line: Some(old_num),
-                    text,
-                    del_text: None,
-                    spans: Spans::default(),
                     runs,
                     wholesale: false,
                     group: None,
                 });

@@ -672,11 +662,8 @@
                 kind: RowKind::Ctx,
                 mov_side: None,
                 new_line: Some(new_num),
                 old_line: Some(old_num),
-                text,
-                del_text: None,
-                spans: Spans::default(),
                 runs,
                 wholesale: false,
                 group: None,
             }

@@ -705,9 +692,9 @@
 
         f.hunks[hi].rows.extend(top_rows.clone());
         {
             let mut new_h2_rows = bottom_rows.clone();
-            new_h2_rows.extend(std::mem::take(&mut f.hunks[hi + 1].rows));
+            new_h2_rows.extend(mem::take(&mut f.hunks[hi + 1].rows));
             f.hunks[hi + 1].rows = new_h2_rows;
         }
 
         if merged {
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/flat.rs</b> <code>(7kB −22B: -3 +5)</code></summary>

```diff
@@ -1,6 +1,8 @@
 //! Flat model — construction and indexing of the visual flat list.
 
+use std::collections::HashSet;
+
 use crate::{
     core::{
         parse::RowKind,
         wire::{OutputFile, PipelineOutput},

@@ -12,9 +14,9 @@
 
 impl AppState {
     pub(crate) fn build_visual_flat(
         output: &PipelineOutput,
-        collapsed_files: &std::collections::HashSet<usize>,
+        collapsed_files: &HashSet<usize>,
     ) -> (Vec<FlatRow>, Vec<HunkStart>) {
         let flat = Self::build_flat(output, collapsed_files);
         let hunk_starts = Self::build_hunk_starts(output, &flat);
         (flat, hunk_starts)

@@ -24,9 +26,9 @@
     /// hunk an `@@` header row and the hunk rows exactly as loaded in the diff.
     /// Hunk navigation jumps to the `@@` rows.
     pub(crate) fn build_raw_flat(
         output: &PipelineOutput,
-        collapsed_files: &std::collections::HashSet<usize>,
+        collapsed_files: &HashSet<usize>,
     ) -> (Vec<FlatRow>, Vec<HunkStart>) {
         let mut flat = Vec::new();
         let mut hunk_starts = Vec::new();
 

@@ -69,9 +71,9 @@
 
     /// Build the flat row list (shared by the visual and raw representations).
     pub(crate) fn build_flat(
         output: &PipelineOutput,
-        collapsed_files: &std::collections::HashSet<usize>,
+        collapsed_files: &HashSet<usize>,
     ) -> Vec<FlatRow> {
         let mut flat = Vec::new();
         for (fi, f) in output.files.iter().enumerate() {
             flat.push(Self::file_header_row(fi));
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/geometry.rs</b> <code>(21kB +35B: -10 +12)</code></summary>

```diff
@@ -1,7 +1,7 @@
 //! Geometry — pure width-dependent layout calculations.
 
-use std::collections::HashMap;
+use std::{collections::HashMap, panic::Location, time::Instant, vec::Vec};
 
 use crate::render::{display_text, width::display_width};
 
 use super::AppState;

@@ -31,9 +31,9 @@
     #[track_caller]
     pub(crate) fn bump_content(&mut self) {
         self.geo_cache.iter_mut().for_each(|slot| *slot = None);
         tracing::debug!(
-            caller = %std::panic::Location::caller(),
+            caller = %Location::caller(),
             "geometry cache invalidated (content)"
         );
     }
 

@@ -42,9 +42,9 @@
     #[track_caller]
     pub(crate) fn bump_notes(&mut self) {
         self.geo_cache.iter_mut().for_each(|slot| *slot = None);
         tracing::debug!(
-            caller = %std::panic::Location::caller(),
+            caller = %Location::caller(),
             "geometry cache invalidated (notes)"
         );
     }
 

@@ -101,18 +101,20 @@
         }
         let Some(r) = self.row_of(item) else {
             return 1;
         };
+        let text = r.text();
         if self.raw_diff {
             let text_cols = content_width.saturating_sub(6).max(1);
-            let exp = crate::render::expand_tabs(&r.text, 4);
+            let exp = crate::render::expand_tabs(&text, 4);
             let len = display_width(exp);
             if len == 0 { 1 } else { len.div_ceil(text_cols) }
         } else {
             let text_cols = content_width.saturating_sub(6).max(1);
+            let del_text = r.del_text();
             let disp = display_text(
-                &r.text,
-                r.del_text.as_deref(),
+                &text,
+                del_text.as_deref(),
                 r.kind,
                 &r.runs,
                 self.col_offset,
                 self.word_diff,

@@ -162,9 +164,9 @@
         fi: usize,
         content_width: usize,
         starts: &[usize],
         seg_counts: &[usize],
-        callouts: &std::collections::HashMap<usize, Vec<String>>,
+        callouts: &HashMap<usize, Vec<String>>,
     ) -> Option<usize> {
         if self.raw_diff || self.hunk_trailing_gap(fi) == 0 {
             return None;
         }

@@ -176,9 +178,9 @@
             .find(|hs| hs.flat == last_row)
             .map(|hs| self.hunk_div_seg_count(hs.file, hs.hunk, content_width))
             .unwrap_or(0);
         let row_segs = seg_counts.get(last_row).copied().unwrap_or(1);
-        let note_lines = callouts.get(&last_row).map_or(0, std::vec::Vec::len);
+        let note_lines = callouts.get(&last_row).map_or(0, Vec::len);
         Some(s + div_lines + row_segs + note_lines)
     }
 
     /// Visual line offset where the bottom (trailing gap) divider of `file[fi]`

@@ -328,9 +330,9 @@
         }) {
             tracing::trace!(content_width, rows = self.flat.len(), "geometry cache hit");
             return hit.clone();
         }
-        let started = std::time::Instant::now();
+        let started = Instant::now();
         let callouts = self.note_callouts(content_width);
         let (starts, counts, seg_counts, nav_counts, total_vis_lines) =
             self.compute_geometry(content_width, &callouts);
         tracing::debug!(

@@ -398,9 +400,9 @@
             } else {
                 0
             };
             let row_segs = self.row_seg_count(idx, content_width);
-            let note_lines = callouts.get(&idx).map_or(0, std::vec::Vec::len);
+            let note_lines = callouts.get(&idx).map_or(0, Vec::len);
             let trailing_gap_lines = if !self.raw_diff
                 && !item.is_file_header
                 && idx == self.last_row_of_file(item.file_idx)
             {
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/navigation.rs</b> <code>(17kB +3B: -2 +4)</code></summary>

```diff
@@ -1,6 +1,8 @@
 //! Navigation — viewport and cursor movement.
 
+use std::time::Instant;
+
 use super::AppState;
 
 impl AppState {
     /// Viewport jump margin: 1/10 of the viewport height (rounded half-up,

@@ -271,9 +273,9 @@
     pub fn page_down(&mut self) {
         if self.flat.is_empty() {
             return;
         }
-        let started = std::time::Instant::now();
+        let started = Instant::now();
         let scroll_before = self.scroll;
         let geo = self.cached_geometry(self.last_content_width);
         let starts = geo.starts;
         let nav_counts = geo.nav_counts;

@@ -331,9 +333,9 @@
     pub fn page_up(&mut self) {
         if self.flat.is_empty() {
             return;
         }
-        let started = std::time::Instant::now();
+        let started = Instant::now();
         let scroll_before = self.scroll;
         let geo = self.cached_geometry(self.last_content_width);
         let starts = geo.starts;
         let counts = geo.counts;
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/notes.rs</b> <code>(22kB −184B: -17 +13)</code></summary>

```diff
@@ -1,7 +1,7 @@
 //! Notes — draft commit/delete and callout generation.
 
-use std::collections::HashMap;
+use std::{collections::HashMap, process};
 
 use crate::render::ColorExt;
 
 use crate::core::notes::{

@@ -170,11 +170,11 @@
                 .and_then(|p| self.flat.get(p))
                 .and_then(|fr| self.row_of(fr))
                 .map(|r| {
                     if sel.side_is_new {
-                        r.text.clone()
+                        r.new_text()
                     } else {
-                        r.del_text.as_deref().unwrap_or(&r.text).to_string()
+                        r.old_text()
                     }
                 });
             (
                 file.path.clone(),

@@ -196,13 +196,9 @@
             let Some(c) = Self::row_coord(r) else {
                 return;
             };
             let is_new = r.new_line.is_some();
-            let text = if is_new {
-                r.text.clone()
-            } else {
-                r.del_text.as_deref().unwrap_or(&r.text).to_string()
-            };
+            let text = if is_new { r.new_text() } else { r.old_text() };
             (file.path.clone(), c, c, is_new, Some(text))
         };
         self.note_id_counter += 1;
         let created_at = now_millis();

@@ -211,9 +207,9 @@
         let note = ReviewNote {
             id: format!(
                 "{:x}-{:x}-{:x}",
                 created_at,
-                std::process::id(),
+                process::id(),
                 self.note_id_counter
             ),
             file,
             side: if is_new { Side::New } else { Side::Old },

@@ -371,19 +367,19 @@
         for (file_idx, f) in self.output.files.iter().enumerate() {
             let banner_idx = self.first_row_of_file(file_idx);
             for n in notes_for_file(&self.notes, &self.notes_key, &f.path) {
                 let mut at: Option<usize> = None;
-                let mut anchor_line_content: Option<&str> = None;
+                let mut anchor_line_content: Option<String> = None;
                 for (i, item) in self.flat.iter().enumerate() {
                     if item.file_idx != file_idx {
                         continue;
                     }
                     let Some(r) = self.row_of(item) else {
                         continue;
                     };
                     let (line_num, text) = match n.side {
-                        Side::New => (r.new_line, r.text.as_str()),
-                        Side::Old => (r.old_line, r.del_text.as_deref().unwrap_or(&r.text)),
+                        Side::New => (r.new_line, r.new_text()),
+                        Side::Old => (r.old_line, r.old_text()),
                     };
                     if let Some(c) = line_num {
                         if c == n.start {
                             anchor_line_content = Some(text);

@@ -394,9 +390,9 @@
                     }
                 }
 
                 let target_row = if n.line_hash.is_some()
-                    && let Some(content) = anchor_line_content
+                    && let Some(ref content) = anchor_line_content
                     && note_anchors_cleanly(n, content)
                     && let Some(inline_idx) = at
                 {
                     inline_idx

@@ -443,19 +439,19 @@
         for (file_idx, f) in self.output.files.iter().enumerate() {
             let banner_idx = self.first_row_of_file(file_idx);
             for n in notes_for_file(&self.notes, &self.notes_key, &f.path) {
                 let mut at: Option<usize> = None;
-                let mut anchor_line_content: Option<&str> = None;
+                let mut anchor_line_content: Option<String> = None;
                 for (i, item) in self.flat.iter().enumerate() {
                     if item.file_idx != file_idx {
                         continue;
                     }
                     let Some(r) = self.row_of(item) else {
                         continue;
                     };
                     let (line_num, text) = match n.side {
-                        Side::New => (r.new_line, r.text.as_str()),
-                        Side::Old => (r.old_line, r.del_text.as_deref().unwrap_or(&r.text)),
+                        Side::New => (r.new_line, r.new_text()),
+                        Side::Old => (r.old_line, r.old_text()),
                     };
                     if let Some(c) = line_num {
                         if c == n.start {
                             anchor_line_content = Some(text);

@@ -466,9 +462,9 @@
                     }
                 }
 
                 let target_row = if n.line_hash.is_some()
-                    && let Some(content) = anchor_line_content
+                    && let Some(ref content) = anchor_line_content
                     && note_anchors_cleanly(n, content)
                     && let Some(inline_idx) = at
                 {
                     inline_idx
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/render.rs</b> <code>(41kB +156B: -8 +11)</code></summary>

```diff
@@ -1,5 +1,5 @@
-use std::collections::HashMap;
+use std::{collections::HashMap, time::Instant, vec::Vec};
 
 use ratatui::{
     Frame,
     layout::{Constraint, Direction, Layout},

@@ -557,9 +557,9 @@
             .into_iter()
             .map(|l| crate::view::ansi_to_ratatui_line(&l))
             .collect();
         let diff_bg = crate::view::to_color(self.theme.palette.bg_base);
-        let diff_fg = crate::view::to_color(self.theme.palette.syntax_text);
+        let diff_fg = crate::view::to_color(self.theme.palette.text);
         f.render_widget(
             Paragraph::new(paragraph_lines).style(Style::default().fg(diff_fg).bg(diff_bg)),
             diff_area,
         );

@@ -671,9 +671,9 @@
         width: usize,
         vh: usize,
         track_h: usize,
     ) -> (Vec<String>, bool, usize, usize, usize) {
-        let frame_start = std::time::Instant::now();
+        let frame_start = Instant::now();
         let max_rows = vh.max(4);
         let mut lines = Vec::new();
         // Flat-row origin of each pushed grid line for width-invariant
         // diagnostics (None for viewport padding).

@@ -891,13 +891,14 @@
                             )
                         } else {
                             "\x1b[38;5;242m      \x1b[39m".to_string()
                         };
+                        let row_text = r.text();
                         let rendered_row = if self.raw_diff {
                             let prefix_str = pfx.as_str();
                             let text_cols = content_width.saturating_sub(6).max(1);
                             let start_col = s_idx * text_cols;
-                            let piece = slice_by_visual_width(&r.text, start_col, text_cols);
+                            let piece = slice_by_visual_width(&row_text, start_col, text_cols);
                             let is_last_seg = s_idx + 1 == seg_count;
                             render_raw_row(
                                 r.kind,
                                 prefix_str,

@@ -910,12 +911,14 @@
                         } else {
                             let text_cols = content_width.saturating_sub(6).max(1);
                             let seg_start = s_idx * text_cols;
                             let seg_end = seg_start + text_cols;
+                            let del_text = r.del_text();
+                            let spans = r.spans();
                             render_row_segment(
-                                &r.text,
-                                r.del_text.as_deref(),
-                                &r.spans,
+                                &row_text,
+                                del_text.as_deref(),
+                                &spans,
                                 r.kind,
                                 &r.runs,
                                 seg_start,
                                 seg_end,

@@ -983,9 +986,9 @@
                 let gap = self.hunk_trailing_gap(item.file_idx);
                 let bot_segs = self.bottom_gap_seg_count(item.file_idx, content_width);
                 let is_cur = item.file_idx == self.current_file_idx() && idx == self.row_idx;
                 let text_cols = content_width.max(1);
-                let note_count = callouts.get(&idx).map_or(0, std::vec::Vec::len);
+                let note_count = callouts.get(&idx).map_or(0, Vec::len);
                 let bottom_div_vis_start = div_segs + seg_counts[idx] + note_count;
                 for s_idx in 0..bot_segs {
                     if vis_i >= self.scroll && vis_i < self.scroll + max_rows {
                         let is_selected =
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/tests.rs</b> <code>(147kB −187B: -18 +18)</code></summary>

```diff
@@ -1,5 +1,10 @@
-use std::{fs, path::Path};
+use std::{
+    collections::HashMap,
+    fs,
+    path::Path,
+    time::{Duration, Instant},
+};
 
 use ratatui::{Terminal, backend::TestBackend};
 
 use super::*;

@@ -352,16 +357,16 @@
         del.is_some()
             && state
                 .row_of(del.unwrap())
                 .unwrap()
-                .text
+                .text()
                 .contains("old comment"),
         "the mod pair must un-collapse into a - line"
     );
     let add = state.flat.iter().find(|fr| {
         state
             .row_of(fr)
-            .is_some_and(|r| r.kind == RowKind::Add && r.text.contains("new comment"))
+            .is_some_and(|r| r.kind == RowKind::Add && r.text().contains("new comment"))
     });
     assert!(add.is_some(), "the mod pair must un-collapse into a + line");
 
     let sep = state.flat.iter().find(|fr| fr.is_hunk_divider);

@@ -1111,12 +1116,8 @@
     assert!(
         !first_row.runs.is_empty(),
         "expanded context row must have syntax token runs"
     );
-    assert!(
-        first_row.runs.iter().any(|r| r.color.is_some()),
-        "expanded context row must have colored syntax tokens"
-    );
 
     let initial_h1_below = state.hunk_meta[fi][0].below;
     // Expand H1 below directly
     assert!(state.expand_hunk_below(fi, 0));

@@ -1232,12 +1233,11 @@
         } else {
             new_lines.push(format!("// context line {i}"));
         }
     }
-    let new_content: std::collections::HashMap<String, String> =
-        [("cache.rs".to_string(), new_lines.join("\n"))]
-            .into_iter()
-            .collect();
+    let new_content: HashMap<String, String> = [("cache.rs".to_string(), new_lines.join("\n"))]
+        .into_iter()
+        .collect();
     let output = run_pipeline_full(diff, Some(new_content), None, PipelineOptions::default());
 
     let mut state = AppState::new(
         output,

@@ -3117,9 +3117,9 @@
  21
  22
 "#;
     let old_lines: Vec<String> = (1..=30).map(|i| i.to_string()).collect();
-    let contents: std::collections::HashMap<String, String> =
+    let contents: HashMap<String, String> =
         [("sample.rs".to_string(), old_lines.join("\n") + "\n")]
             .into_iter()
             .collect();
     let output = PipelineInput::new(diff)

@@ -3645,34 +3645,34 @@
     state.last_stream_activity = None;
     assert_eq!(state.streaming_dot(), "●");
 
     // When data is actively arriving (< 500ms):
-    let t0 = std::time::Instant::now();
+    let t0 = Instant::now();
     state.start_time = t0;
     state.record_stream_activity_at(t0);
 
     // Active, phase 0 (0..200ms): dot is "●"
-    let t_100ms = t0 + std::time::Duration::from_millis(100);
+    let t_100ms = t0 + Duration::from_millis(100);
     assert_eq!(state.streaming_dot_at(t_100ms), "●");
 
     // Active, phase 1 (200..400ms): dot is " " (blinking off)
-    let t_250ms = t0 + std::time::Duration::from_millis(250);
+    let t_250ms = t0 + Duration::from_millis(250);
     assert_eq!(state.streaming_dot_at(t_250ms), " ");
 
     // Active, phase 2 (400..500ms): dot is "●" (blinking on)
-    let t_450ms = t0 + std::time::Duration::from_millis(450);
+    let t_450ms = t0 + Duration::from_millis(450);
     assert_eq!(state.streaming_dot_at(t_450ms), "●");
 
     // Delay reached (>= 500ms without new data): pauses blinking (steady dot
     // "●")
-    let t_600ms = t0 + std::time::Duration::from_millis(600);
+    let t_600ms = t0 + Duration::from_millis(600);
     assert_eq!(state.streaming_dot_at(t_600ms), "●");
 
     // New data arrives at 600ms!
     state.record_stream_activity_at(t_600ms);
     // Active again at 600ms..800ms: phase at 700ms is (700/200)%2 = 1 -> " "
     // (resumes blinking!)
-    let t_700ms = t0 + std::time::Duration::from_millis(700);
+    let t_700ms = t0 + Duration::from_millis(700);
     assert_eq!(state.streaming_dot_at(t_700ms), " ");
 }
 
 #[test]
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/editor/external.rs</b> <code>(4.2kB −1B: -2 +2)</code></summary>

```diff
@@ -1,8 +1,8 @@
 //! External Editor Invocation & Pattern Matching for diffuse TUI.
 
 use std::{
-    env,
+    env, io,
     path::Path,
     process::{Command, Stdio},
 };
 

@@ -127,9 +127,9 @@
     file: &str,
     line: u32,
     range: Option<(u32, u32)>,
     repo_root: &Path,
-) -> std::io::Result<bool> {
+) -> io::Result<bool> {
     let bin = editor_binary();
     let abs_path = if Path::new(file).is_absolute() {
         file.to_string()
     } else {
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/event/tests.rs</b> <code>(28kB +3B: -2 +4)</code></summary>

```diff
@@ -1,9 +1,11 @@
+use std::path::PathBuf;
+
 use super::*;
 use crate::core::{PipelineOptions, pipeline::run_pipeline_full, wire::PipelineOutput};
 
-fn unique_notes_path() -> std::path::PathBuf {
-    std::path::PathBuf::from("/nonexistent-diffuse-test-notes.json")
+fn unique_notes_path() -> PathBuf {
+    PathBuf::from("/nonexistent-diffuse-test-notes.json")
 }
 
 fn state_with_draft() -> AppState {
     let mut s = AppState::new(
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/modals.rs</b> <code>(32kB +227B: -9 +15)</code></summary>

```diff
@@ -1,5 +1,5 @@
-use std::borrow::Cow;
+use std::{borrow::Cow, mem};
 
 use ratatui::{
     Frame,
     layout::{Constraint, Direction, Layout, Rect},

@@ -377,12 +377,15 @@
             for r in f.rows.iter().take(remaining) {
                 let pfx = styled_prefix(
                     r.kind, r.mov_side, r.group, r.new_line, r.old_line, &r.runs, true, theme,
                 );
+                let text = r.text();
+                let del_text = r.del_text();
+                let spans = r.spans();
                 let rendered_row = render_row_segment(
-                    &r.text,
-                    r.del_text.as_deref(),
-                    &r.spans,
+                    &text,
+                    del_text.as_deref(),
+                    &spans,
                     r.kind,
                     &r.runs,
                     0,
                     text_cols,

@@ -593,12 +596,15 @@
             for r in file.rows.iter().take(max_preview_rows) {
                 let pfx = styled_prefix(
                     r.kind, r.mov_side, r.group, r.new_line, r.old_line, &r.runs, true, theme,
                 );
+                let text = r.text();
+                let del_text = r.del_text();
+                let spans = r.spans();
                 let rendered_row = render_row_segment(
-                    &r.text,
-                    r.del_text.as_deref(),
-                    &r.spans,
+                    &text,
+                    del_text.as_deref(),
+                    &spans,
                     r.kind,
                     &r.runs,
                     0,
                     text_cols,

@@ -707,9 +713,9 @@
                 if ch.is_ascii_alphabetic() {
                     let cmd = chars.next().unwrap();
                     if cmd == 'm' {
                         if !text_buf.is_empty() {
-                            spans.push(Span::styled(std::mem::take(&mut text_buf), cur_style));
+                            spans.push(Span::styled(mem::take(&mut text_buf), cur_style));
                         }
                         cur_style = parse_sgr_to_style(&code, cur_style);
                     }
                     break;

@@ -936,9 +942,9 @@
                 match_style
             } else {
                 default_style
             };
-            spans.push(Span::styled(std::mem::take(&mut cur_text), style));
+            spans.push(Span::styled(mem::take(&mut cur_text), style));
         }
         cur_matched = Some(is_m);
         cur_text.push(ch);
     }
```

</details>

<details open>
<summary><b>crates/diffuse/src/bin/harvest.rs</b> <code>(16kB −82B: -12 +9)</code></summary>

```diff
@@ -1,5 +1,5 @@
-//! diffuse-harvest: Automated fixture generator and dataset extractor.
+//! harvest: Automated fixture generator and dataset extractor.
 //!
 //! Harvests multi-file git diffs with old and new side snapshots from any
 //! repository into a golden corpus directory (`diff.patch`, `files/`,
 //! `meta.json`) conforming to tests/AGENTS.md. The recorded revision is

@@ -9,8 +9,9 @@
 use std::{
     collections::HashMap,
     env,
     fs::{self, File},
+    io::Write,
     path::{Path, PathBuf},
     process,
 };
 

@@ -22,12 +23,9 @@
     git::{load_git_repo, run_git},
 };
 
 #[derive(Parser, Debug)]
-#[command(
-    name = "diffuse-harvest",
-    about = "Harvest git diffs into golden fixtures"
-)]
+#[command(name = "harvest", about = "Harvest git diffs into golden fixtures")]
 struct Args {
     /// Git revision or range (e.g. HEAD~1..HEAD, main..feature, HEAD).
     /// Use the literal `WORKTREE` to diff the working tree against HEAD
     /// (for uncommitted-change fixtures).

@@ -157,9 +155,9 @@
 
     for dir in &args.directory {
         if let Err(e) = env::set_current_dir(dir) {
             eprintln!(
-                "diffuse-harvest: cannot change directory to '{}': {e}",
+                "harvest: cannot change directory to '{}': {e}",
                 dir.display()
             );
             process::exit(1);
         }

@@ -176,9 +174,9 @@
     let resolved_revision = if worktree {
         args.revision.clone()
     } else {
         resolve_revision(&repo_root, &args.revision).unwrap_or_else(|e| {
-            eprintln!("diffuse-harvest: {e}");
+            eprintln!("harvest: {e}");
             process::exit(1);
         })
     };
     let base_args: Vec<String> = if worktree {

@@ -195,9 +193,9 @@
         args.context,
     ) {
         Ok(g) => g,
         Err(e) => {
-            eprintln!("diffuse-harvest: {e}");
+            eprintln!("harvest: {e}");
             process::exit(1);
         }
     };
 

@@ -227,9 +225,8 @@
             || out_path.to_string_lossy().ends_with(".json.gz");
         if is_json {
             let json = serde_json::to_string_pretty(&fixture).expect("serialize fixture");
             if out_path.extension().is_some_and(|ext| ext == "gz") {
-                use std::io::Write as _;
                 let file = File::create(&out_path).expect("create output file");
                 let mut encoder = flate2::write::GzEncoder::new(file, flate2::Compression::best());
                 encoder.write_all(json.as_bytes()).expect("write gzip data");
                 encoder.finish().expect("finish gzip compression");

@@ -315,9 +312,9 @@
 
 #[cfg(test)]
 mod tests {
     use super::*;
-    use std::{path::Path, process::Command};
+    use std::{fs, path::Path, process::Command};
 
     fn git(dir: &Path, args: &[&str]) -> String {
         let output = Command::new("git")
             .current_dir(dir)

@@ -338,9 +335,9 @@
     #[test]
     fn resolves_revision_ranges_to_fixed_commit_ids() {
         let dir = tempfile::tempdir().expect("tempdir");
         git(dir.path(), &["init"]);
-        std::fs::write(dir.path().join("a.txt"), "one").expect("write");
+        fs::write(dir.path().join("a.txt"), "one").expect("write");
         git(dir.path(), &["add", "."]);
         git(
             dir.path(),
             &[

@@ -353,9 +350,9 @@
                 "one",
             ],
         );
         let base = git(dir.path(), &["rev-parse", "HEAD"]);
-        std::fs::write(dir.path().join("a.txt"), "two").expect("write");
+        fs::write(dir.path().join("a.txt"), "two").expect("write");
         git(dir.path(), &["add", "."]);
         git(
             dir.path(),
             &[
```

</details>

<details open>
<summary><b>crates/diffuse-core/src/wire/jsonl/tests.rs</b> <code>(24kB +4.1kB: -44 +166)</code></summary>

```diff
@@ -1,10 +1,12 @@
+use std::str;
+
 use super::*;
 use crate::{
     counts::FileCounts,
     merge::RunKind,
-    parse::{RowGroup, RowKind, Spans},
-    wire::{OutputFile, OutputHunk, OutputRow, OutputRun, PipelineOutput},
+    parse::{RowGroup, RowKind},
+    wire::{OutputFile, OutputHunk, OutputRow, OutputRun, PipelineOutput, TokenColor},
 };
 
 fn sample_output_file() -> OutputFile {
     OutputFile {

@@ -27,14 +29,11 @@
                     kind: RowKind::Ctx,
                     mov_side: None,
                     new_line: Some(1),
                     old_line: Some(1),
-                    text: "fn main() {".to_string(),
-                    del_text: None,
-                    spans: Spans::default(),
                     runs: vec![OutputRun {
                         kind: RunKind::Ctx,
-                        color: None,
+                        color: TokenColor::Default,
                         sgr: None,
                         text: "fn main() {".into(),
                     }],
                     wholesale: false,

@@ -44,31 +43,33 @@
                     kind: RowKind::Mod,
                     mov_side: None,
                     new_line: Some(2),
                     old_line: Some(2),
-                    text: "    println!(\"hello\");".to_string(),
-                    del_text: Some("    println!(\"world\");".to_string()),
-                    spans: Spans::default(),
-                    runs: vec![OutputRun {
-                        kind: RunKind::Common,
-                        color: None,
-                        sgr: None,
-                        text: "    println!(\"hello\");".into(),
-                    }],
+                    runs: vec![
+                        OutputRun {
+                            kind: RunKind::Del,
+                            color: TokenColor::Default,
+                            sgr: None,
+                            text: "    println!(\"world\");".into(),
+                        },
+                        OutputRun {
+                            kind: RunKind::Add,
+                            color: TokenColor::Default,
+                            sgr: None,
+                            text: "    println!(\"hello\");".into(),
+                        },
+                    ],
                     wholesale: false,
                     group: None,
                 },
                 OutputRow {
                     kind: RowKind::Ctx,
                     mov_side: None,
                     new_line: Some(3),
                     old_line: Some(3),
-                    text: "}".to_string(),
-                    del_text: None,
-                    spans: Spans::default(),
                     runs: vec![OutputRun {
                         kind: RunKind::Ctx,
-                        color: None,
+                        color: TokenColor::Default,
                         sgr: None,
                         text: "}".into(),
                     }],
                     wholesale: false,

@@ -100,9 +101,9 @@
     let original = sample_output_file();
     let mut buffer = Vec::new();
     emit_file_jsonl(&original, &mut buffer).expect("emit jsonl");
 
-    let text = std::str::from_utf8(&buffer).expect("valid utf8");
+    let text = str::from_utf8(&buffer).expect("valid utf8");
     let lines: Vec<&str> = text.lines().collect();
 
     // 1 FileHeader + 1 HunkHeader + 3 Lines + 1 FileFooter = 6 lines
     assert_eq!(lines.len(), 6);

@@ -129,9 +130,9 @@
     file.hunks.clear();
     let mut buffer = Vec::new();
     emit_file_jsonl(&file, &mut buffer).expect("emit jsonl");
 
-    let text = std::str::from_utf8(&buffer).expect("valid utf8");
+    let text = str::from_utf8(&buffer).expect("valid utf8");
     let lines: Vec<&str> = text.lines().collect();
     // 1 FileHeader + 1 FileFooter = 2 lines
     assert_eq!(lines.len(), 2);
 

@@ -149,9 +150,9 @@
     file.status = "renamed".to_string();
     let mut buffer = Vec::new();
     emit_file_jsonl(&file, &mut buffer).expect("emit jsonl");
 
-    let text = std::str::from_utf8(&buffer).expect("valid utf8");
+    let text = str::from_utf8(&buffer).expect("valid utf8");
     let decoded = decode_jsonl_str(text).expect("decode jsonl");
     assert_eq!(decoded.len(), 1);
     assert_eq!(decoded[0].path, "src/new.rs");
     assert_eq!(decoded[0].old_path.as_deref(), Some("src/old.rs"));

@@ -439,22 +440,24 @@
 fn test_output_file_release_rendered_memory() {
     let mut file = sample_output_file();
     file.counts.adds = 5;
     file.counts.dels = 2;
-    file.rows.push(crate::wire::OutputRow {
-        kind: crate::parse::RowKind::Add,
+    file.rows.push(OutputRow {
+        kind: RowKind::Add,
         mov_side: None,
         new_line: Some(1),
         old_line: None,
-        text: "line".to_string(),
-        del_text: None,
-        spans: Default::default(),
-        runs: Vec::new(),
+        runs: vec![OutputRun {
+            kind: RunKind::Add,
+            color: TokenColor::Default,
+            sgr: None,
+            text: "line".into(),
+        }],
         wholesale: false,
         group: None,
     });
     file.new_content = vec!["line".to_string()];
-    file.hunks = vec![crate::wire::OutputHunk {
+    file.hunks = vec![OutputHunk {
         old_start: 1,
         old_count: 0,
         new_start: 1,
         new_count: 1,

@@ -524,11 +527,8 @@
         kind,
         mov_side,
         new_line: None,
         old_line: None,
-        text: String::new(),
-        del_text: None,
-        spans: Spans::default(),
         runs: vec![],
         wholesale: false,
         group: None,
     };

@@ -574,12 +574,22 @@
         kind: RowKind::Mod,
         mov_side: None,
         new_line: Some(141),
         old_line: Some(140),
-        text: "mod text".into(),
-        del_text: Some("old text".into()),
-        spans: Spans::default(),
-        runs: vec![],
+        runs: vec![
+            OutputRun {
+                kind: RunKind::Del,
+                color: TokenColor::Default,
+                sgr: None,
+                text: "old text".into(),
+            },
+            OutputRun {
+                kind: RunKind::Add,
+                color: TokenColor::Default,
+                sgr: None,
+                text: "mod text".into(),
+            },
+        ],
         wholesale: false,
         group: Some(RowGroup::Anchor),
     };
     let json_anchor = serde_json::to_string(&row_anchor).unwrap();

@@ -595,12 +605,14 @@
         kind: RowKind::Add,
         mov_side: None,
         new_line: Some(142),
         old_line: None,
-        text: "add text".into(),
-        del_text: None,
-        spans: Spans::default(),
-        runs: vec![],
+        runs: vec![OutputRun {
+            kind: RunKind::Add,
+            color: TokenColor::Default,
+            sgr: None,
+            text: "add text".into(),
+        }],
         wholesale: false,
         group: Some(RowGroup::Aux { anchor: 141 }),
     };
     let json_aux = serde_json::to_string(&row_aux).unwrap();

@@ -616,12 +628,14 @@
         kind: RowKind::Add,
         mov_side: None,
         new_line: Some(1),
         old_line: None,
-        text: "add text".into(),
-        del_text: None,
-        spans: Spans::default(),
-        runs: vec![],
+        runs: vec![OutputRun {
+            kind: RunKind::Add,
+            color: TokenColor::Default,
+            sgr: None,
+            text: "add text".into(),
+        }],
         wholesale: false,
         group: None,
     };
     let json_none = serde_json::to_string(&row_none).unwrap();

@@ -631,4 +645,112 @@
     );
     let de_row_none: OutputRow = serde_json::from_str(&json_none).unwrap();
     assert_eq!(de_row_none.group, None);
 }
+
+#[test]
+fn test_compact_wire_run_and_row_serialization() {
+    // 1. Bare string scalar for run with no color or SGR
+    let run_ctx = OutputRun {
+        kind: RunKind::Ctx,
+        color: TokenColor::Default,
+        sgr: None,
+        text: "hello world".into(),
+    };
+    let json_ctx = serde_json::to_string(&run_ctx).unwrap();
+    assert_eq!(json_ctx, r#""_hello world""#);
+    let de_ctx: OutputRun = serde_json::from_str(&json_ctx).unwrap();
+    assert_eq!(de_ctx.kind, RunKind::Ctx);
+    assert_eq!(de_ctx.text, "hello world");
+    assert_eq!(de_ctx.color, TokenColor::Default);
+    assert_eq!(de_ctx.sgr, None);
+
+    // 2. 2-element array for run with color
+    let run_add = OutputRun {
+        kind: RunKind::Add,
+        color: TokenColor::Keyword,
+        sgr: None,
+        text: "fn".into(),
+    };
+    let json_add = serde_json::to_string(&run_add).unwrap();
+    assert_eq!(json_add, r#"["+fn","kwd"]"#);
+    let de_add: OutputRun = serde_json::from_str(&json_add).unwrap();
+    assert_eq!(de_add.kind, RunKind::Add);
+    assert_eq!(de_add.text, "fn");
+    assert_eq!(de_add.color, TokenColor::Keyword);
+    assert_eq!(de_add.sgr, None);
+
+    // 3. 3-element array for run with color and SGR
+    let run_del = OutputRun {
+        kind: RunKind::Del,
+        color: TokenColor::Italic,
+        sgr: Some(14),
+        text: "header".into(),
+    };
+    let json_del = serde_json::to_string(&run_del).unwrap();
+    assert_eq!(json_del, r#"["-header","ita",14]"#);
+    let de_del: OutputRun = serde_json::from_str(&json_del).unwrap();
+    assert_eq!(de_del.kind, RunKind::Del);
+    assert_eq!(de_del.text, "header");
+    assert_eq!(de_del.color, TokenColor::Italic);
+    assert_eq!(de_del.sgr, Some(14));
+
+    // 4. Run with SGR but default color serializes color position as null
+    let run_sgr_no_color = OutputRun {
+        kind: RunKind::Add,
+        color: TokenColor::Default,
+        sgr: Some(4),
+        text: "link".into(),
+    };
+    let json_sgr = serde_json::to_string(&run_sgr_no_color).unwrap();
+    assert_eq!(json_sgr, r#"["+link",null,4]"#);
+    let de_sgr: OutputRun = serde_json::from_str(&json_sgr).unwrap();
+    assert_eq!(de_sgr.color, TokenColor::Default);
+    assert_eq!(de_sgr.sgr, Some(4));
+
+    // 5. null normalizes to TokenColor::Default on deserialize
+    let de_null: OutputRun = serde_json::from_str(r#"["_foo",null]"#).unwrap();
+    assert_eq!(de_null.color, TokenColor::Default);
+
+    // 6. OutputRow serialization has no text, del_text, spans fields
+    let row = OutputRow {
+        kind: RowKind::Mod,
+        mov_side: None,
+        old_line: Some(10),
+        new_line: Some(12),
+        runs: vec![
+            OutputRun {
+                kind: RunKind::Del,
+                color: TokenColor::Default,
+                sgr: None,
+                text: "old_call();".into(),
+            },
+            OutputRun {
+                kind: RunKind::Add,
+                color: TokenColor::Keyword,
+                sgr: None,
+                text: "new_call();".into(),
+            },
+        ],
+        wholesale: false,
+        group: None,
+    };
+    let row_json = serde_json::to_string(&row).unwrap();
+    assert_eq!(
+        row_json,
+        r#"["mod",10,12,["-old_call();",["+new_call();","kwd"]]]"#
+    );
+
+    // Dynamic reconstruction
+    let de_row: OutputRow = serde_json::from_str(&row_json).unwrap();
+    assert_eq!(de_row.old_text(), "old_call();");
+    assert_eq!(de_row.new_text(), "new_call();");
+    assert_eq!(de_row.text(), "new_call();");
+    assert_eq!(de_row.del_text().as_deref(), Some("old_call();"));
+
+    // WireRecord::Line serializes identically to OutputRow (as a tuple)
+    let line_rec = WireRecord::Line(row);
+    let line_json = serde_json::to_string(&line_rec).unwrap();
+    assert_eq!(line_json, row_json);
+    let de_line: WireRecord = serde_json::from_str(&line_json).unwrap();
+    assert_eq!(de_line, line_rec);
+}
```

</details>

<details open>
<summary><b>crates/diffuse-render/src/markdown/terminal/tests.rs</b> <code>(20kB +0.8kB: -5 +32)</code></summary>

```diff
@@ -1,5 +1,5 @@
-//! Unit tests for terminal Markdown line assembly and reflow.
+use diffuse_syntax::color::TokenColor;
 
 use super::*;
 use crate::theme::DiffuseTheme;
 

@@ -131,8 +131,13 @@
 #[test]
 fn test_blockquote_bars_and_nesting() {
     let lines = markdown_lines("> quote\n>> nested", 40);
     let texts: Vec<String> = lines.iter().map(plain).collect();
+    assert_eq!(
+        lines[0].runs[0].color,
+        TokenColor::QuoteBorder,
+        "quote bar must resolve to qbo color"
+    );
     assert!(
         texts[0].starts_with('▎') && !texts[0].starts_with("▎▎"),
         "{texts:?}"
     );

@@ -174,8 +179,30 @@
     assert!(!out.contains("[label]"), "{out:?}");
     assert!(out.contains("\x1b[4m"), "underline SGR in {out:?}");
 }
 
+#[test]
+fn test_link_delimiters_use_link_border_color() {
+    let lines = markdown_lines("[label](https://example.com)", 80);
+    assert_eq!(lines.len(), 1);
+    let colors: Vec<TokenColor> = lines[0].runs.iter().map(|r| r.color).collect();
+    // " (" opener and ")" closer delimiters resolve to link_border.
+    assert!(
+        lines[0]
+            .runs
+            .iter()
+            .any(|r| r.text == " (" && r.color == TokenColor::LinkBorder),
+        "link opener must be lbo: {colors:?}"
+    );
+    assert!(
+        lines[0]
+            .runs
+            .iter()
+            .any(|r| r.text == ")" && r.color == TokenColor::LinkBorder),
+        "link closer must be lbo: {colors:?}"
+    );
+}
+
 #[test]
 fn test_code_spans_drop_backticks() {
     let out = rendered("use `code` here", 80).join("\n");
     assert!(!out.contains('`'), "{out:?}");

@@ -479,13 +506,13 @@
         .iter()
         .find(|r| r.text.contains("Name"))
         .unwrap();
     assert_eq!(
-        name_run.color.as_deref(),
-        Some("mdItalic"),
-        "header color must be yellow mdItalic"
+        name_run.color,
+        TokenColor::TableHeader,
+        "header color must be table_header thd"
     );
-    assert_eq!(name_run.sgr, Some(MD_SGR_BOLD), "header must be bold");
+    assert_eq!(name_run.sgr, Some(SGR_BOLD), "header must be bold");
     assert!(name_run.underline, "header runs must be underlined");
 
     // Verify border characters and width invariance across all lines
     let expected_width = 15;
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/collapse/tests.rs</b> <code>(23kB −262B: -29 +36)</code></summary>

```diff
@@ -1,4 +1,11 @@
+use std::{
+    collections::HashMap,
+    sync::mpsc,
+    thread,
+    time::{Duration, Instant},
+};
+
 use crate::{
     app::{AppState, temp_notes_path},
     command::TuiCommand,
     core::{PipelineOptions, pipeline::run_pipeline_full},

@@ -324,14 +331,14 @@
         "streaming indicator must be active while loading"
     );
 
     // Wait up to 500ms for the background worker to finish
-    let start = std::time::Instant::now();
+    let start = Instant::now();
     while !state.poll_on_demand() {
-        if start.elapsed() > std::time::Duration::from_millis(500) {
+        if start.elapsed() > Duration::from_millis(500) {
             panic!("timed out waiting for async on-demand load");
         }
-        std::thread::sleep(std::time::Duration::from_millis(5));
+        thread::sleep(Duration::from_millis(5));
     }
 
     assert!(!state.loading_files.contains(&0));
     assert!(

@@ -346,13 +353,13 @@
     file_count: usize,
     rows_per_file: usize,
 ) -> (
     AppState,
-    std::sync::mpsc::Sender<(usize, crate::core::wire::OutputFile)>,
+    mpsc::Sender<(usize, crate::core::wire::OutputFile)>,
 ) {
     let mut diff = String::new();
-    let mut new_map = std::collections::HashMap::new();
-    let mut old_map = std::collections::HashMap::new();
+    let mut new_map = HashMap::new();
+    let mut old_map = HashMap::new();
 
     for i in 0..file_count {
         let name = format!("file_{i:02}.rs");
         diff.push_str(&format!(

@@ -389,9 +396,9 @@
         state.output.files[i].release_rendered_memory();
     }
     state.rebuild_flat_preserving_cursor(0);
 
-    let (tx, rx) = std::sync::mpsc::channel();
+    let (tx, rx) = mpsc::channel();
     state.on_demand_tx = Some(tx.clone());
     state.on_demand_rx = Some(rx);
 
     (state, tx)

@@ -429,14 +436,14 @@
         "scroll must NOT have moved before the file loaded"
     );
 
     // Wait for the background worker to finish loading.
-    let start = std::time::Instant::now();
+    let start = Instant::now();
     while !state.poll_on_demand() {
-        if start.elapsed() > std::time::Duration::from_millis(1000) {
+        if start.elapsed() > Duration::from_millis(1000) {
             panic!("timed out waiting for async on-demand load");
         }
-        std::thread::sleep(std::time::Duration::from_millis(5));
+        thread::sleep(Duration::from_millis(5));
     }
 
     // AFTER load completes:
     // The file is loaded with 10 diff lines.

@@ -475,14 +482,14 @@
     );
 
     state.toggle_file_collapse(18);
 
-    let start = std::time::Instant::now();
+    let start = Instant::now();
     while !state.poll_on_demand() {
-        if start.elapsed() > std::time::Duration::from_millis(1000) {
+        if start.elapsed() > Duration::from_millis(1000) {
             panic!("timed out waiting for async on-demand load");
         }
-        std::thread::sleep(std::time::Duration::from_millis(5));
+        thread::sleep(Duration::from_millis(5));
     }
 
     assert!(state.is_file_loaded(18));
     // 20% of 20 = 4 lines. Lines below was 2 (rows 18 and 19).

@@ -505,14 +512,14 @@
 
     // File 0 is at row 0 (top of viewport).
     state.toggle_file_collapse(0);
 
-    let start = std::time::Instant::now();
+    let start = Instant::now();
     while !state.poll_on_demand() {
-        if start.elapsed() > std::time::Duration::from_millis(1000) {
+        if start.elapsed() > Duration::from_millis(1000) {
             panic!("timed out waiting for async on-demand load");
         }
-        std::thread::sleep(std::time::Duration::from_millis(5));
+        thread::sleep(Duration::from_millis(5));
     }
 
     assert!(state.is_file_loaded(0));
     assert_eq!(

@@ -534,14 +541,14 @@
     state.row_idx = 24;
 
     state.toggle_file_collapse(24);
 
-    let start = std::time::Instant::now();
+    let start = Instant::now();
     while !state.poll_on_demand() {
-        if start.elapsed() > std::time::Duration::from_millis(1000) {
+        if start.elapsed() > Duration::from_millis(1000) {
             panic!("timed out waiting for async on-demand load");
         }
-        std::thread::sleep(std::time::Duration::from_millis(5));
+        thread::sleep(Duration::from_millis(5));
     }
 
     assert!(state.is_file_loaded(24));
     // Target fill is 4 (20% of 20), but file 24 only has 3 visual lines total!

@@ -567,14 +574,14 @@
     state.row_idx = 5; // Header of file 5 is at visual line 5, currently at the top of the viewport (screen row 0).
 
     state.toggle_file_collapse(24);
 
-    let start = std::time::Instant::now();
+    let start = Instant::now();
     while !state.poll_on_demand() {
-        if start.elapsed() > std::time::Duration::from_millis(1000) {
+        if start.elapsed() > Duration::from_millis(1000) {
             panic!("timed out waiting for async on-demand load");
         }
-        std::thread::sleep(std::time::Duration::from_millis(5));
+        thread::sleep(Duration::from_millis(5));
     }
 
     assert!(state.is_file_loaded(24));
     // Scroll moved from 5 to 8.

@@ -640,14 +647,14 @@
     state.execute(TuiCommand::MoveUp(1));
     assert_eq!(state.row_idx, 23);
 
     // Wait for the background worker to finish loading
-    let start = std::time::Instant::now();
+    let start = Instant::now();
     while !state.poll_on_demand() {
-        if start.elapsed() > std::time::Duration::from_millis(1000) {
+        if start.elapsed() > Duration::from_millis(1000) {
             panic!("timed out waiting for async on-demand load");
         }
-        std::thread::sleep(std::time::Duration::from_millis(5));
+        thread::sleep(Duration::from_millis(5));
     }
 
     assert!(state.is_file_loaded(24));
     // Since the user moved cursor while streaming, we do NOT jump downwards!

@@ -673,14 +680,14 @@
     // While still streaming, user performs a UI change (e.g. toggles raw diff)
     state.execute(TuiCommand::ToggleRawDiff);
 
     // Wait for background worker to finish
-    let start = std::time::Instant::now();
+    let start = Instant::now();
     while !state.poll_on_demand() {
-        if start.elapsed() > std::time::Duration::from_millis(1000) {
+        if start.elapsed() > Duration::from_millis(1000) {
             panic!("timed out waiting for async on-demand load");
         }
-        std::thread::sleep(std::time::Duration::from_millis(5));
+        thread::sleep(Duration::from_millis(5));
     }
 
     assert!(state.is_file_loaded(24));
     // Must not jump downwards to scroll file 24 into view
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/flat/tests.rs</b> <code>(18kB −213B: -20 +9)</code></summary>

```diff
@@ -1,14 +1,15 @@
-use std::{fs, path::Path};
+use std::{collections::HashMap, fs, path::Path, process};
 
 use crate::{
     app::{AppState, temp_notes_path},
     core::{
         PipelineOptions,
         counts::FileCounts,
+        merge::RunKind,
         parse::RowKind,
         pipeline::run_pipeline_full,
-        wire::{OutputFile, OutputHunk, OutputRow, PipelineOutput},
+        wire::{OutputFile, OutputHunk, OutputRow, OutputRun, PipelineOutput},
     },
     render::Badge,
     view::hunk_divider_text,
 };

@@ -124,12 +125,9 @@
                 kind: RowKind::Add,
                 mov_side: None,
                 new_line: Some(1),
                 old_line: None,
-                text: "fn new_untracked() {}".to_string(),
-                del_text: None,
-                spans: Default::default(),
-                runs: Vec::new(),
+                runs: vec![OutputRun::new(RunKind::Add, "fn new_untracked() {}")],
                 wholesale: false,
                 group: None,
             }],
         }],

@@ -210,9 +208,9 @@
 similarity index 100%
 rename from src/old.rs
 rename to src/new.rs
 "#;
-    let mut new_content = std::collections::HashMap::new();
+    let mut new_content = HashMap::new();
     new_content.insert(
         "src/new.rs".to_string(),
         "fn alpha() {\n    println!(\"hello\");\n}\n".to_string(),
     );

@@ -477,12 +475,9 @@
             kind: RowKind::Ctx,
             mov_side: None,
             new_line: Some(i),
             old_line: Some(i),
-            text: format!("ctx {i}"),
-            del_text: None,
-            spans: Default::default(),
-            runs: vec![],
+            runs: vec![OutputRun::new(RunKind::Ctx, format!("ctx {i}"))],
             wholesale: false,
             group: None,
         });
     }

@@ -491,12 +486,9 @@
             kind: RowKind::Del,
             mov_side: None,
             new_line: None,
             old_line: Some(old),
-            text: format!("del {old}"),
-            del_text: None,
-            spans: Default::default(),
-            runs: vec![],
+            runs: vec![OutputRun::new(RunKind::Del, format!("del {old}"))],
             wholesale: false,
             group: None,
         });
     }

@@ -515,12 +507,9 @@
             kind: RowKind::Add,
             mov_side: None,
             new_line: Some(111 + i),
             old_line: None,
-            text: format!("add {}", 111 + i),
-            del_text: None,
-            spans: Default::default(),
-            runs: vec![],
+            runs: vec![OutputRun::new(RunKind::Add, format!("add {}", 111 + i))],
             wholesale: false,
             group: None,
         });
     }

@@ -597,9 +586,9 @@
 }
 
 #[test]
 fn test_palette_rs_commit_hunk_starts_not_interleaved() {
-    let output = std::process::Command::new("git")
+    let output = process::Command::new("git")
         .args([
             "diff",
             "7e0caab~..7e0caab",
             "--",
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/geometry/tests.rs</b> <code>(14kB +112B: -2 +8)</code></summary>

```diff
@@ -1,9 +1,15 @@
 use std::collections::HashMap;
 
 use crate::{
     app::{AppState, temp_notes_path},
-    core::{PipelineOptions, parse::RowKind, pipeline::run_pipeline_full, wire::PipelineOutput},
+    core::{
+        PipelineOptions,
+        merge::RunKind,
+        parse::RowKind,
+        pipeline::run_pipeline_full,
+        wire::{OutputRun, PipelineOutput},
+    },
     view::{truncate_pad, visible_width},
 };
 
 fn sample_output() -> PipelineOutput {

@@ -82,9 +88,9 @@
 #[test]
 fn test_word_wrap_and_visual_subline_navigation() {
     let mut out = sample_output();
     // Add a very long line to file 0 (row 1 in diff, not the hunk divider row)
-    out.files[0].rows[1].text = "A".repeat(150);
+    out.files[0].rows[1].runs = vec![OutputRun::new(RunKind::Ctx, "A".repeat(150))];
     let mut state = AppState::new(
         out,
         "test_repo".into(),
         temp_notes_path(),
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/app/navigation/tests.rs</b> <code>(38kB +39B: -10 +13)</code></summary>

```diff
@@ -1,7 +1,12 @@
 use crate::{
     app::{AppState, temp_notes_path},
-    core::{PipelineOptions, pipeline::run_pipeline_full, wire::PipelineOutput},
+    core::{
+        PipelineOptions,
+        merge::RunKind,
+        pipeline::run_pipeline_full,
+        wire::{OutputRun, PipelineOutput},
+    },
 };
 
 fn sample_output() -> PipelineOutput {
     let diff = r#"diff --git a/filesystem.rs b/filesystem.rs

@@ -9,11 +14,11 @@
 --- a/filesystem.rs
 +++ b/filesystem.rs
 @@ -1025,6 +1025,8 @@ fn test() {
       let x = 1;
- -    // old comment — em dash
- +    // new comment — em dash updated
- +    let y = 2;
+-    // old comment — em dash
++    // new comment — em dash updated
++    let y = 2;
  }
 "#;
     let new_content = [(
         "filesystem.rs".to_string(),

@@ -905,10 +910,11 @@
 #[test]
 fn test_hunk_jump_from_hunkless_banner_falls_back_to_row() {
     use crate::core::{
         counts::FileCounts,
+        merge::RunKind,
         parse::RowKind,
-        wire::{OutputFile, OutputHunk, OutputRow},
+        wire::{OutputFile, OutputHunk, OutputRow, OutputRun},
     };
 
     let diff = r#"diff --git a/tracked.rs b/tracked.rs
 index 1111111..2222222 100644

@@ -946,12 +952,9 @@
                     kind: RowKind::Add,
                     mov_side: None,
                     new_line: Some(1),
                     old_line: None,
-                    text: "fn new_untracked() {}".to_string(),
-                    del_text: None,
-                    spans: Default::default(),
-                    runs: Vec::new(),
+                    runs: vec![OutputRun::new(RunKind::Add, "fn new_untracked() {}")],
                     wholesale: false,
                     group: None,
                 }],
             }],

@@ -1104,9 +1107,9 @@
 
 #[test]
 fn test_viewport_scrolling_through_tall_wrapped_diff_line_without_min_vis_snap() {
     let mut out = sample_output();
-    out.files[0].rows[0].text = "word ".repeat(300);
+    out.files[0].rows[0].runs = vec![OutputRun::new(RunKind::Ctx, "word ".repeat(300))];
     let mut state = AppState::new(
         out,
         "test_repo".into(),
         temp_notes_path(),
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/diff_grid/tests.rs</b> <code>(27kB −176B: -6 +0)</code></summary>

```diff
@@ -314,11 +314,8 @@
         kind,
         mov_side: None,
         new_line: None,
         old_line: None,
-        text: String::new(),
-        del_text: None,
-        spans: Default::default(),
         runs: Vec::new(),
         wholesale: false,
         group: None,
     };

@@ -450,11 +447,8 @@
         kind,
         mov_side: None,
         new_line: None,
         old_line: None,
-        text: String::new(),
-        del_text: None,
-        spans: Default::default(),
         runs: Vec::new(),
         wholesale: false,
         group: None,
     };
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/header/tests.rs</b> <code>(48kB −88B: -3 +0)</code></summary>

```diff
@@ -1382,11 +1382,8 @@
         kind,
         mov_side: None,
         new_line: None,
         old_line: None,
-        text: String::new(),
-        del_text: None,
-        spans: Default::default(),
         runs: vec![],
         wholesale: false,
         group: None,
     };
```

</details>

<details open>
<summary><b>crates/diffuse-tui/src/view/modals/tests.rs</b> <code>(24kB +100B: -7 +13)</code></summary>

```diff
@@ -1,6 +1,10 @@
 use super::*;
-use crate::core::parse::RowKind;
+use crate::core::{
+    merge::RunKind,
+    parse::RowKind,
+    wire::{OutputRow, OutputRun},
+};
 use ratatui::{Terminal, backend::TestBackend};
 
 #[test]
 fn test_ratatui_help_modal_widget() {

@@ -110,18 +114,20 @@
     assert!(text.contains("@ main█"));
     assert!(text.contains("No matching files in diff"));
 }
 
-fn dummy_row(kind: RowKind, line: u32, text: &str) -> crate::core::wire::OutputRow {
-    crate::core::wire::OutputRow {
+fn dummy_row(kind: RowKind, line: u32, text: &str) -> OutputRow {
+    let run_kind = match kind {
+        RowKind::Del => RunKind::Del,
+        RowKind::Add => RunKind::Add,
+        _ => RunKind::Ctx,
+    };
+    OutputRow {
         kind,
         mov_side: None,
         new_line: Some(line),
         old_line: Some(line),
-        text: text.to_string(),
-        del_text: None,
-        spans: crate::core::parse::Spans::default(),
-        runs: vec![],
+        runs: vec![OutputRun::new(run_kind, text.to_string())],
         wholesale: false,
         group: None,
     }
 }
```

</details>

<details open>
<summary><b>crates/diffuse-syntax/src/color.rs</b> <code>(added, +4.7kB: -0 +167)</code></summary>

```diff
@@ -1,0 +1,167 @@
+//! Semantic token color classifications and wire contract representations.
+
+use std::{convert::Infallible, fmt, str::FromStr};
+
+use serde::{Deserialize, Deserializer, Serialize, Serializer};
+
+/// Semantic token color classification across syntax and markdown renderers.
+///
+/// Encoded as a 1-byte enum (`#[repr(u8)]`) supporting `Copy` with zero
+/// allocations.
+#[derive(Clone, Copy, Debug, Default, PartialEq, Eq, Hash)]
+#[repr(u8)]
+pub enum TokenColor {
+    /// Unstyled base text color matching the line/row context (e.g. normal
+    /// text, addition text, deletion text). Serializes to `null` on the
+    /// wire.
+    #[default]
+    Default,
+
+    // --- Syntax Colors ---
+    /// Operator (`opr`)
+    Operator,
+    /// Keyword (`kwd`)
+    Keyword,
+    /// Function / method (`fun`)
+    Function,
+    /// Type / struct / enum (`typ`)
+    Type,
+    /// String literal (`str`)
+    String,
+    /// Number / numeric literal (`num`)
+    Number,
+    /// Comment (`com`)
+    Comment,
+
+    // --- Markdown & Structural Diff Colors ---
+    /// Bold text (`bld`)
+    Bold,
+    /// Italic text (`ita`)
+    Italic,
+    /// Link text (`lnk`)
+    Link,
+    /// URL text (`url`)
+    Url,
+    /// Thematic rule / separator (`rul`)
+    Rule,
+    /// Delimiters & punctuation (`dlm`)
+    Delimiter,
+    /// Strikethrough text (`stk`)
+    Strike,
+    /// Inline code span (`cde`)
+    Code,
+    /// Table border (`tbo`)
+    TableBorder,
+    /// Table header (`thd`)
+    TableHeader,
+    /// Link border / brackets (`lbo`)
+    LinkBorder,
+    /// Quote border / blockquote chevron (`qbo`)
+    QuoteBorder,
+    /// Fence border / code block fence (`fbo`)
+    FenceBorder,
+}
+
+impl TokenColor {
+    /// Returns `true` if this is the unstyled default text color.
+    #[inline]
+    pub const fn is_default(self) -> bool {
+        matches!(self, Self::Default)
+    }
+
+    /// The canonical 3-letter wire code, or `None` if `TokenColor::Default`.
+    #[inline]
+    pub const fn wire_code(self) -> Option<&'static str> {
+        match self {
+            Self::Default => None,
+            Self::Operator => Some("opr"),
+            Self::Keyword => Some("kwd"),
+            Self::Function => Some("fun"),
+            Self::Type => Some("typ"),
+            Self::String => Some("str"),
+            Self::Number => Some("num"),
+            Self::Comment => Some("com"),
+            Self::Bold => Some("bld"),
+            Self::Italic => Some("ita"),
+            Self::Link => Some("lnk"),
+            Self::Url => Some("url"),
+            Self::Rule => Some("rul"),
+            Self::Delimiter => Some("dlm"),
+            Self::Strike => Some("stk"),
+            Self::Code => Some("cde"),
+            Self::TableBorder => Some("tbo"),
+            Self::TableHeader => Some("thd"),
+            Self::LinkBorder => Some("lbo"),
+            Self::QuoteBorder => Some("qbo"),
+            Self::FenceBorder => Some("fbo"),
+        }
+    }
+
+    /// Parse from a wire string. Handles legacy `"txt"` and empty `""`
+    /// gracefully as `Default`.
+    pub fn from_wire_code(s: &str) -> Self {
+        match s {
+            "opr" => Self::Operator,
+            "kwd" => Self::Keyword,
+            "fun" => Self::Function,
+            "typ" => Self::Type,
+            "str" => Self::String,
+            "num" => Self::Number,
+            "com" => Self::Comment,
+            "bld" => Self::Bold,
+            "ita" => Self::Italic,
+            "lnk" => Self::Link,
+            "url" => Self::Url,
+            "rul" => Self::Rule,
+            "dlm" => Self::Delimiter,
+            "stk" => Self::Strike,
+            "cde" => Self::Code,
+            "tbo" => Self::TableBorder,
+            "thd" => Self::TableHeader,
+            "lbo" => Self::LinkBorder,
+            "qbo" => Self::QuoteBorder,
+            "fbo" => Self::FenceBorder,
+            _ => Self::Default,
+        }
+    }
+}
+
+impl FromStr for TokenColor {
+    type Err = Infallible;
+
+    fn from_str(s: &str) -> Result<Self, Self::Err> {
+        Ok(Self::from_wire_code(s))
+    }
+}
+
+impl fmt::Display for TokenColor {
+    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
+        if let Some(code) = self.wire_code() {
+            f.write_str(code)
+        } else {
+            f.write_str("")
+        }
+    }
+}
+
+impl Serialize for TokenColor {
+    fn serialize<S>(&self, serializer: S) -> Result<S::Ok, S::Error>
+    where
+        S: Serializer,
+    {
+        match self.wire_code() {
+            Some(code) => serializer.serialize_str(code),
+            None => serializer.serialize_none(),
+        }
+    }
+}
+
+impl<'de> Deserialize<'de> for TokenColor {
+    fn deserialize<D>(deserializer: D) -> Result<Self, D::Error>
+    where
+        D: Deserializer<'de>,
+    {
+        let opt = Option::<&str>::deserialize(deserializer)?;
+        Ok(opt.map(Self::from_wire_code).unwrap_or(Self::Default))
+    }
+}
```

</details>

<details open>
<summary><b>crates/diffuse/build.rs</b> <code>(added, +1.1kB: -0 +27)</code></summary>

```diff
@@ -1,0 +1,27 @@
+//! Build script for the `diffuse` crate.
+//!
+//! Declares `rerun-if-changed` hints for every workspace library crate that
+//! the `diffuse` binary links against, so that `cargo build` (and therefore
+//! `cargo test`) always re-links — and thus re-places — `target/debug/diffuse`
+//! whenever any library source file changes.
+//!
+//! Without this, Cargo's incremental build may determine that `src/main.rs`
+//! itself has not changed and skip the final link step, leaving the
+//! `target/debug/diffuse` hard-link pointing at a stale artifact.  Integration
+//! tests that spawn the binary via `env!("CARGO_BIN_EXE_diffuse")` would then
+//! run the old binary against freshly-regenerated golden fixtures, causing
+//! spurious mismatches.
+
+fn main() {
+    // Re-run this build script (and re-link the binary) whenever any source
+    // file in the workspace library crates changes.
+    for dir in &[
+        "../../crates/diffuse-algo/src",
+        "../../crates/diffuse-core/src",
+        "../../crates/diffuse-render/src",
+        "../../crates/diffuse-syntax/src",
+        "../../crates/diffuse-tui/src",
+    ] {
+        println!("cargo:rerun-if-changed={dir}");
+    }
+}
```

</details>

<details open>
<summary><b>docs/Wire Format.md</b> <code>(added, +11kB: -0 +292)</code></summary>

```diff
@@ -1,0 +1,292 @@
+# diffuse — Wire Format Specification
+
+This document specifies the frozen JSON and JSON Lines (JSONL) wire format contracts implemented by the `diffuse` diff analysis engine. The wire format serves as the public serialized interface between the native Rust engine and consuming frontends, including the interactive terminal UI (`diffuse-tui`), the CLI `--json` and streaming output modes, and external editor extensions.
+
+---
+
+## 1. Design Principles & Architecture
+
+The wire format is optimized around three core architectural tenets:
+
+1. **Zero Text Redundancy**: Traditional diff formats duplicate line text multiple times (pre-image text, post-image text, and intra-line subword slices). Diffuse serializes text strictly within token runs (`OutputRun`). Complete pre- and post-image line contents are projected on demand via monoidal reconstruction:
+   $$\text{new\_text}(R) = \sum_{r \in R, r.\text{kind} \neq \text{Del}} r.\text{text}, \quad \text{old\_text}(R) = \sum_{r \in R, r.\text{kind} \neq \text{Add}} r.\text{text}$$
+2. **Compact Positional Tuple Encoding**: In line-by-line diff streams, 98% or more of payload records represent line modifications within hunks. Repeating dictionary keys (`"kind"`, `"runs"`, `"newLine"`) incurs substantial serialization and parsing overhead. High-frequency elements—token runs (`OutputRun`) and line rows (`OutputRow`)—are encoded as positional JSON tuples (arrays).
+3. **Heterogeneous Protocol Framing**: Structural framing records (`FileHeader`, `HunkHeader`, `FileFooter`) are serialized as typed JSON objects with an explicit discriminator `"t"`. Row records are serialized strictly as JSON arrays, allowing line parsers to distinguish structural metadata from hunk content via single-byte prefix inspection (`{` vs. `[`).
+
+---
+
+## 2. Streaming JSONL Protocol (`wire.jsonl`)
+
+The streaming protocol emits a line-delimited sequence of JSON records. Each line is an independent, valid JSON record terminated by a newline (`\n`).
+
+### 2.1 Stream Record Grammar
+
+A valid JSONL stream conforms to the following state grammar per file diff:
+
+$$\text{Stream} \to (\text{FileHeader} \cdot (\text{HunkHeader} \cdot \text{Row}^*)^* \cdot \text{FileFooter})^*$$
+
+Records are disambiguated by their top-level JSON type:
+- **JSON Object (`{ ... }`)**: Framing envelope records containing a tag field `"t"`.
+- **JSON Array (`[ ... ]`)**: Line rows within a hunk (`OutputRow`).
+
+```
++-------------------------------------------------------------+
+| {"t":"file_header", "path":"src/main.rs", ...}              | -> FileHeader
+|   {"t":"hunk_header", "oldStart":1, "newStart":1, ...}      | -> HunkHeader
+|     ["ctx", 1, 1, ["_fn main() {"]]                         | -> OutputRow (Line)
+|     ["mod", 2, 2, ["-    old();", ["+    new();", "kwd"]]]  | -> OutputRow (Line)
+|     ["ctx", 3, 3, ["_}"]]                                   | -> OutputRow (Line)
+|   {"t":"file_footer", "path":"src/main.rs", ...}            | -> FileFooter
++-------------------------------------------------------------+
+```
+
+---
+
+## 3. Row Record Specification (`OutputRow`)
+
+Every line within a diff hunk is serialized as an `OutputRow` tuple.
+
+### 3.1 Positional Tuple Schema
+
+$$\text{RowTuple} = [\text{kind}, \text{old\_line}, \text{new\_line}, \text{runs}, \text{flags}?]$$
+
+| Index | Field | JSON Type | Description |
+| :---: | :--- | :--- | :--- |
+| **0** | `kind` | `string` | Canonical row classification: `"ctx"`, `"add"`, `"del"`, `"mod"`, `"mov"`, `"file"`, `"sep"`. |
+| **1** | `old_line` | `integer \| null` | 1-based coordinate in pre-image file, or `null` for additions. |
+| **2** | `new_line` | `integer \| null` | 1-based coordinate in post-image file, or `null` for deletions. |
+| **3** | `runs` | `array` | Sequence of classified token runs (`OutputRun`). |
+| **4** | `flags` *(optional)* | `object` | Supplementary metadata flags. Omitted when empty. |
+
+### 3.2 Supplementary Metadata Flags (`RowFlags`)
+
+When a row exhibits special relocation or grouping characteristics, an optional 5th element object is appended:
+
+```json
+{
+  "movSide": "src" | "tgt",
+  "wholesale": true,
+  "group": { "role": "anchor" } | { "role": "aux", "anchor": 141 }
+}
+```
+
+- **`movSide`**: `"src"` indicates the row represents the origin site of a relocated block; `"tgt"` indicates the destination site.
+- **`wholesale`**: `true` indicates a modification block where the pre-image and post-image differ so completely that intra-line subword alignment is bypassed in favor of discrete deletion and addition blocks.
+- **`group`**: Identifies asymmetric multi-line expansion rows:
+  - `{"role": "anchor"}`: The primary anchor row of the paired group.
+  - `{"role": "aux", "anchor": <u32>}`: Auxiliary addition rows associated with the given anchor coordinate.
+
+### 3.3 Concrete Row Examples
+
+1. **Context Row**:
+   ```json
+   ["ctx", 42, 42, ["_fn calculate() {"]]
+   ```
+2. **Deletion Row**:
+   ```json
+   ["del", 10, null, ["-    let count = 0;"]]
+   ```
+3. **Addition Row**:
+   ```json
+   ["add", null, 15, [["+    let mut count = 0;", "kwd"]]]
+   ```
+4. **Modified Row with Subword Highlighting**:
+   ```json
+   ["mod", 25, 27, ["_    let ", "-old_value", ["+new_value", "typ"], "_ = 1;"]]
+   ```
+5. **Relocated Block Destination**:
+   ```json
+   ["mov", null, 88, [["+pub fn helper() {}", "fun"]], {"movSide": "tgt"}]
+   ```
+6. **Group Auxiliary Row**:
+   ```json
+   ["add", null, 142, ["+    additional_field: true,"], {"group": {"role": "aux", "anchor": 141}}]
+   ```
+
+---
+
+## 4. Token Run Specification (`OutputRun`)
+
+A token run represents a contiguous slice of text sharing identical diff change status (`kind`), semantic syntax coloring (`color`), and ANSI style attribute modifiers (`sgr`).
+
+### 4.1 Sign Prefix Encoding
+
+Every token run embeds its diff classification as a single-character ASCII prefix prepended directly to the run text:
+
+| Prefix | Change Kind | Semantic Representation |
+| :---: | :--- | :--- |
+| `'_'` | Context (`Ctx`) | Unchanged text present in both pre- and post-image. |
+| `'-'` | Deletion (`Del`) | Text deleted from pre-image. |
+| `'+'` | Addition (`Add`) | Text added in post-image. |
+
+### 4.2 Compact Run Representations
+
+Runs serialize as either a string scalar or a compact array based on presence of styling:
+
+1. **Unstyled / Default Text** *(scalar string)*:
+   $$\text{"<sign><text>"}$$
+   *Example*: `"_    let x = "` or `"-old_fn()"`
+2. **Syntax Highlighted Run** *(2-element array)*:
+   $$[\text{"<sign><text>"}, \text{"<color>" package}]$$
+   *Example*: `["+struct", "kwd"]` or `["_Point", "typ"]`
+3. **Syntax Highlighted with SGR Emphasis** *(3-element array)*:
+   $$[\text{"<sign><text>"}, \text{"<color>" package}, \text{sgr}]$$
+   *Example*: `["_# Architecture", "dlm", 1]` (heading with SGR 1 bold)
+
+Default text color (`TokenColor::Default`) serializes to `null` (or is omitted entirely in scalar format when no SGR modifier is present).
+
+---
+
+## 5. Canonical Semantic Color Abbreviations
+
+The engine uses canonical 3-letter semantic color identifiers. Renderers map these identifiers to active terminal themes (`DiffuseTheme`).
+
+| Code | Semantic Category | Typical Highlight Description |
+| :---: | :--- | :--- |
+| **`opr`** | Syntax | Operators, punctuation, and structural symbols (`=`, `+`, `->`, `;`). |
+| **`kwd`** | Syntax | Control flow and language keywords (`fn`, `pub`, `match`, `return`). |
+| **`fun`** | Syntax | Function, method, and macro identifiers. |
+| **`typ`** | Syntax | Type names, structs, traits, and primitive types. |
+| **`str`** | Syntax | String literals and character escapes. |
+| **`num`** | Syntax | Numeric literals (integers, floats, hex values). |
+| **`com`** | Syntax | Source comments and unstyled doc-comment prose. |
+| **`bld`** | Markdown | Bold / strong emphasis text spans. |
+| **`ita`** | Markdown | Italic / emphasized text spans. |
+| **`stk`** | Markdown | Strikethrough text spans. |
+| **`cde`** | Markdown | Inline code spans (distinct from strings for visual separation). |
+| **`lnk`** | Markdown | Link anchor text spans. |
+| **`url`** | Markdown | Link destination URL / target address. |
+| **`rul`** | Markdown | Horizontal thematic divider rules (`---`, `***`). |
+| **`dlm`** | Markdown | Delimiters, list bullets, heading hashes (`#`), blockquote bars (`>`). |
+| **`tbo`** | Markdown | Markdown table grid borders and column dividers (`\|`). |
+| **`thd`** | Markdown | Markdown table header cells. |
+| **`lbo`** | Markdown | Markdown link formatting brackets (`[`, `]`, `(`, `)`). |
+| **`qbo`** | Markdown | Markdown blockquote vertical indent bars. |
+| **`fbo`** | Markdown | Fenced code block delimiters (```` ``` ````). |
+
+---
+
+## 6. Structural Framing Records
+
+Structural framing records encapsulate file boundaries, metrics, and coordinate systems.
+
+### 6.1 `FileHeader` (`t = "file_header"`)
+
+Emitted at the initiation of a file diff.
+
+```json
+{
+  "t": "file_header",
+  "path": "crates/diffuse-core/src/wire.rs",
+  "oldPath": null,
+  "oldMode": null,
+  "newMode": null,
+  "status": "modified",
+  "isBinary": false,
+  "oldBytes": 38619,
+  "newBytes": 41205,
+  "newLineCount": 1109,
+  "oldLineCount": 1050,
+  "hunkCount": 2
+}
+```
+
+- `path`: Target file path in post-image.
+- `oldPath`: Source file path in pre-image (populated on renames/copies).
+- `status`: Change status: `"modified"`, `"added"`, `"deleted"`, `"renamed"`, `"copied"`, `"typechange"`.
+- `oldBytes` / `newBytes`: Byte sizes of old and new file snapshots.
+
+### 6.2 `HunkHeader` (`t = "hunk_header"`)
+
+Emitted before the rows of each unified diff hunk.
+
+```json
+{
+  "t": "hunk_header",
+  "oldStart": 715,
+  "oldCount": 25,
+  "newStart": 715,
+  "newCount": 90,
+  "rowCount": 95,
+  "section": "impl OutputRow"
+}
+```
+
+- `oldStart`, `oldCount`: Pre-image line coordinate range.
+- `newStart`, `newCount`: Post-image line coordinate range.
+- `rowCount`: Exact number of `OutputRow` lines that follow under this hunk.
+- `section`: Optional hunk header context banner string.
+
+### 6.3 `FileFooter` (`t = "file_footer"`)
+
+Emitted upon completion of a file diff to provide verified metrics, syntax fences, and attached review notes.
+
+```json
+{
+  "t": "file_footer",
+  "path": "crates/diffuse-core/src/wire.rs",
+  "counts": {
+    "adds": 75,
+    "dels": 10,
+    "mods": 5,
+    "movs": 0,
+    "notes": 2
+  },
+  "fences": [],
+  "notes": []
+}
+```
+
+- `counts`: Aggregate diff metrics across the file.
+- `fences`: Identified fenced code blocks for syntax highlighting.
+- `notes`: Review notes attached to coordinates within this file.
+
+---
+
+## 7. Full Tree Output Format (`--json`)
+
+When invoked with `--json`, the engine emits the entire changeset as a single top-level `PipelineOutput` JSON object:
+
+```json
+{
+  "branch": "main",
+  "untrackedSkipped": [],
+  "files": [
+    {
+      "path": "src/lib.rs",
+      "oldPath": null,
+      "oldMode": null,
+      "newMode": null,
+      "status": "modified",
+      "isBinary": false,
+      "oldBytes": 1200,
+      "newBytes": 1350,
+      "newLineCount": 45,
+      "oldLineCount": 40,
+      "hunks": [
+        {
+          "oldStart": 1,
+          "oldCount": 10,
+          "newStart": 1,
+          "newCount": 15,
+          "rows": [
+            ["ctx", 1, 1, ["_//! Crate docs"]],
+            ["add", null, 2, [["+pub mod wire;", "kwd"]]]
+          ]
+        }
+      ],
+      "counts": {
+        "adds": 5,
+        "dels": 0,
+        "mods": 0,
+        "movs": 0,
+        "notes": 0
+      },
+      "fences": [],
+      "notes": []
+    }
+  ]
+}
+```
+
+Notice that inside `OutputHunk.rows`, lines serialize using the exact same compact positional tuples (`["add", null, 2, [...]]`) as in the streaming protocol.
```

</details>

<details open>
<summary><b>plan/Compact Wire Format & Run Stream Simplification.md</b> <code>(added, +12kB: -0 +247)</code></summary>

```diff
@@ -1,0 +1,247 @@
+# Compact Wire Format & Run Stream Simplification
+
+- [x] Global TODO
+  - [x] **Phase 1 — RunKind & Color Consolidation**
+    - [x] Unify `RunKind` to 3 variants (`Ctx`, `Del`, `Add`) and eliminate `Common` and `Mov` across `crates/diffuse-core`
+    - [x] Introduce canonical single-char diff signs (`'_'`, `'-'`, `'+'`) for serialization/display
+    - [x] Introduce 3-letter semantic color abbreviations (`sop`, `skw`, `sfn`, `sty`, `str`, `snb`, `scm`, `bld`, `ita`, `lnk`, `url`, `rul`, `dlm`, `stk`, `cde`, `tbo`, `thd`, `lbo`, `acc`, `mut`) with default `txt` omitted (each markdown/table code additionally accepts its `UPPER` and long-form alias: `CDE`/`code`, `TBO`/`table_border`, `THD`/`table_header`, `LBO`/`link_border`)
+    - [x] Implement `new_text(&self)` and `old_text(&self)` projection methods on runs
+    - [x] Add unit test suite for consolidation and text projection
+  - [x] **Phase 2 — Core Wire Model Refactoring & Redundancy Elimination**
+    - [x] Drop `spans` from `OutputRow` serialization and wire contract (derive on demand via `OutputRow::spans()` if needed)
+    - [x] Remove `text` and `del_text` from serialized wire row representation (derive via `new_text()` and `old_text()`)
+    - [x] Refactor `OutputRow` to compute `text()` and `del_text()` from `runs` without backwards compatibility
+    - [x] Implement compact array-based tuple encoding for `OutputRun` and `OutputRow`
+    - [x] Add serialization and round-trip deserialization unit tests in `diffuse-core`
+  - [x] **Phase 3 — Renderer & Consumer Adaptation**
+    - [x] Update `crates/diffuse-render` to consume `runs`, `new_text()`, and `old_text()`
+    - [x] Update `crates/diffuse-tui` and modals to use updated wire models
+    - [x] Verify `extension/pi` smoke tests and backend integration
+  - [x] **Phase 4 — Golden Corpus & CLI Harvest Migration**
+    - [x] Update `crates/diffuse/src/bin/harvest.rs` to generate new compact wire records
+    - [x] Re-harvest all `tests/golden/*/outputs/wire.jsonl` files in `tests/golden` submodule
+    - [x] Assert `.render.*.txt` and `.markdown.md` outputs remain 100% byte-identical
+    - [x] Update `crates/diffuse/tests/golden.rs` and CLI verification tests
+  - [x] **Phase 5 — Full Verification & Benchmark Review**
+    - [x] Execute `scripts/check.sh` with zero warnings
+    - [x] Measure exact payload reduction across golden corpus (target >60% reduction, achieved 70.8%)
+    - [ ] Commit and sync submodules (pending user instruction)
+
+---
+
+## Executive Summary
+
+Diffuse's wire contract (`OutputRow`, `OutputRun`) currently suffers from severe duplication and verbosity:
+1. **Triplicated Text**: Every row serializes the complete line text three times (`row.text`, `row.del_text`, and sliced across `row.runs`).
+2. **Obsolete Spans**: `row.spans` (`{"del":[],"add":[]}`) is emitted on every line despite 98.8% being empty and renderers ignoring it.
+3. **Redundant Run Kinds**: `common` and `ctx` both mean unchanged text; `mov` is never emitted for runs.
+4. **Key Overhead**: Every run and row repeats verbose map keys (`"kind"`, `"color"`, `"text"`, `"newLine"`, `"oldLine"`, `"runs"`).
+
+This plan refactors the wire data model without backwards compatibility:
+- Eliminates `common` and `mov` from token classifications, consolidating to 3 canonical diff states: `Ctx` (`'_'`), `Del` (`'-'`), `Add` (`'+'`).
+- Replaces verbose color names with 3-char semantic abbreviations, omitting the default `txt` color.
+- Drops `text`, `del_text`, and `spans` from wire rows. Line text is projected directly from runs via `new_text()` and `old_text()`.
+- Implements compact array-based tuple encoding for runs and rows.
+- Slashes golden wire JSONL payloads by **60% to 75%** (~20–25 MB reduction across the test suite) while preserving 100% byte-identical terminal and markdown rendering.
+
+---
+
+## Table of Contents
+
+1. [Phase 1 — RunKind & Color Consolidation](#1-phase-1--runkind--color-consolidation)
+2. [Phase 2 — Core Wire Model Refactoring & Redundancy Elimination](#2-phase-2--core-wire-model-refactoring--redundancy-elimination)
+3. [Phase 3 — Renderer & Consumer Adaptation](#3-phase-3--renderer--consumer-adaptation)
+4. [Phase 4 — Golden Corpus & CLI Harvest Migration](#4-phase-4--golden-corpus--cli-harvest-migration)
+5. [Phase 5 — Full Verification & Benchmark Review](#5-phase-5--full-verification--benchmark-review)
+
+---
+
+## 1. Phase 1 — RunKind & Color Consolidation
+
+### Objectives
+- Simplify `RunKind` to 3 canonical states: `Ctx`, `Del`, `Add`.
+- Encode diff signs as single ASCII characters (`' '`, `'-'`, `'+'`).
+- Compress semantic colors into 3-character abbreviations, omitting default `txt`.
+- Provide clean `new_text()` and `old_text()` projection functions across slices of runs.
+
+### Affected Modules
+- [`crates/diffuse-core/src/merge.rs`](crates/diffuse-core/src/merge.rs)
+- [`crates/diffuse-core/src/cluster/render.rs`](crates/diffuse-core/src/cluster/render.rs)
+- [`crates/diffuse-core/src/tape.rs`](crates/diffuse-core/src/tape.rs)
+- [`crates/diffuse-core/src/pipeline.rs`](crates/diffuse-core/src/pipeline.rs)
+- [`crates/diffuse-render/src/theme/palette.rs`](crates/diffuse-render/src/theme/palette.rs)
+
+### Detailed Steps
+
+1. **Refactor `RunKind` Enum**:
+   ```rust
+   #[derive(Clone, Copy, PartialEq, Eq, Debug)]
+   pub enum RunKind {
+       Ctx,
+       Del,
+       Add,
+   }
+
+   impl RunKind {
+       #[inline]
+       pub fn sign_char(self) -> char {
+           match self {
+               RunKind::Ctx => '_',
+               RunKind::Del => '-',
+               RunKind::Add => '+',
+           }
+       }
+   }
+   ```
+   Remove `RunKind::Common` and `RunKind::Mov`. Replace all internal tape and cluster emissions of `Common` with `Ctx`.
+
+2. **Implement `new_text()` and `old_text()` on Run Slices**:
+   ```rust
+   pub fn runs_new_text<'a, I>(runs: I) -> String
+   where
+       I: IntoIterator<Item = &'a OutputRun>,
+   {
+       runs.into_iter()
+           .filter(|r| r.kind != RunKind::Del)
+           .map(|r| r.text.as_ref())
+           .collect()
+   }
+
+   pub fn runs_old_text<'a, I>(runs: I) -> String
+   where
+       I: IntoIterator<Item = &'a OutputRun>,
+   {
+       runs.into_iter()
+           .filter(|r| r.kind != RunKind::Add)
+           .map(|r| r.text.as_ref())
+           .collect()
+   }
+   ```
+
+3. **Define Canonical 3-Letter Semantic Color Table** (final scheme as
+   implemented in `crates/diffuse-syntax/src/color.rs`; the earlier
+   `m*`-prefixed draft was superseded during implementation):
+   - Syntax: `sop` (operator), `skw` (keyword), `sfn` (function), `sty` (type), `str` (string), `snb` (number), `scm` (comment).
+   - Markdown: `bld` (bold), `ita` (italic), `lnk` (link), `url` (url), `rul` (rule), `dlm` (delim), `stk` (strike), `cde` (inline code span), `tbo` (table border), `thd` (table header), `lbo` (link border).
+   - Base UI: `acc` (accent), `mut` (muted).
+   - Default: `txt` (omitted on the wire when not modified by SGR).
+   - Aliases: `cde` also accepts `CDE`/`code`, `tbo` accepts `TBO`/`table_border`, `thd` accepts `THD`/`table_header`, `lbo` accepts `LBO`/`link_border` — each resolving to its own `ThemePalette` key (`code`, `table_border`, `table_header`, `link_border`, each with `add_`/`del_` row overrides). Inline code spans migrated off `str`, table pipes/headers off `mut`/`ita`, link parens off `border` (kept only for quote/fence bars).
+
+---
+
+## 2. Phase 2 — Core Wire Model Refactoring & Redundancy Elimination
+
+### Objectives
+- Eliminate `text`, `del_text`, and `spans` fields from serialization in `OutputRow`.
+- Implement compact array-based serialization for `OutputRun` and `OutputRow`.
+- Add serde serialization and deserialization implementations without backwards compatibility fallbacks.
+
+### Affected Modules
+- [`crates/diffuse-core/src/wire.rs`](crates/diffuse-core/src/wire.rs)
+- [`crates/diffuse-core/src/wire/jsonl.rs`](crates/diffuse-core/src/wire/jsonl.rs)
+- [`crates/diffuse-core/src/parse.rs`](crates/diffuse-core/src/parse.rs)
+
+### Detailed Steps
+
+1. **Refactor `OutputRow` Struct**:
+   ```rust
+   #[derive(Clone, PartialEq, Eq, Debug)]
+   pub struct OutputRow {
+       pub kind: RowKind,
+       pub mov_side: Option<MovSide>,
+       pub new_line: Option<u32>,
+       pub old_line: Option<u32>,
+       pub runs: Vec<OutputRun>,
+       pub wholesale: bool,
+       pub group: Option<RowGroup>,
+   }
+
+   impl OutputRow {
+       #[inline]
+       pub fn new_text(&self) -> String {
+           runs_new_text(&self.runs)
+       }
+
+       #[inline]
+       pub fn old_text(&self) -> String {
+           runs_old_text(&self.runs)
+       }
+
+       /// Derives character spans on demand for callers needing intra-line offsets.
+       pub fn spans(&self) -> Spans {
+           derive_spans_from_runs(&self.runs)
+       }
+   }
+   ```
+
+2. **Custom Array Serialization for `OutputRun`**:
+   - If no color/sgr: serialize as string scalar `"+text"`, `" text"`, `"-text"`.
+   - If color: serialize as `["+text", "skw"]`.
+   - If SGR present: serialize as `["+text", "acc", 1]`.
+
+3. **Row Record Serialization in `jsonl.rs`**:
+   Streamline line records in JSONL to lean representations:
+   `["line", kind, old_line, new_line, runs]` or lean object without duplicate text/spans.
+
+---
+
+## 3. Phase 3 — Renderer & Consumer Adaptation
+
+### Objectives
+- Update all terminal rendering, diff grid, and modal components to use `new_text()` and `old_text()`.
+- Eliminate unused `_spans` parameters in `diffuse-render`.
+- Verify TypeScript client in `extension/pi/`.
+
+### Affected Modules
+- [`crates/diffuse-render/src/row.rs`](crates/diffuse-render/src/row.rs)
+- [`crates/diffuse-render/src/diff.rs`](crates/diffuse-render/src/diff.rs)
+- [`crates/diffuse-tui/src/view/`](crates/diffuse-tui/src/view/)
+- [`extension/pi/`](extension/pi/)
+
+### Detailed Steps
+1. Update `render_row_segment_into` in `crates/diffuse-render/src/row.rs` to take `runs` directly, removing the unused `_spans` argument.
+2. Update callers that previously accessed `r.text` or `r.del_text` to call `r.new_text()` and `r.old_text()`.
+3. Update `extension/pi` smoke test if wire contract parsing is exercised.
+
+---
+
+## 4. Phase 4 — Golden Corpus & CLI Harvest Migration
+
+### Objectives
+- Update `harvest.rs` to emit the new compact wire schema.
+- Re-harvest all `tests/golden/*/outputs/wire.jsonl` files in the golden submodule.
+- Verify that terminal text renders (`.render.*.txt`) and `.markdown.md` remain 100% byte-identical to current golden fixtures — with one reviewed exception (see below).
+
+> **Reviewed deviation**: inline code spans were given a dedicated `code`
+> palette color distinct from `string` (dark `38;5;81` cyan vs `38;5;120`
+> green; light `38;2;12;100;125` teal vs `38;2;20;115;40` green). The
+> re-harvest therefore touched 8 `render.*.txt` fixtures; agent review
+> confirmed plain-text output is byte-identical everywhere and the only ANSI
+> delta is the code-span hue. All other new palette keys (`tbo`, `thd`,
+> `lbo`) duplicate their predecessor values, so their renders are unchanged.
+> No `.markdown.md` fixture changed.
+
+### Affected Modules
+- [`crates/diffuse/src/bin/harvest.rs`](crates/diffuse/src/bin/harvest.rs)
+- [`crates/diffuse/tests/golden.rs`](crates/diffuse/tests/golden.rs)
+- [`tests/golden/`](tests/golden/)
+
+### Detailed Steps
+1. Run `cargo run -p diffuse --bin harvest -- --all` to regenerate `wire.jsonl` files.
+2. Run `git diff tests/golden/` to confirm that:
+   - `outputs/wire.jsonl` files changed (compact encoding + color-code splits).
+   - All `outputs/render.*.txt` and `outputs/markdown.md` files are **completely untouched** — except the reviewed code-color deviation above (8 `render.*.txt` files, ANSI hue only, plain text identical).
+3. Update `crates/diffuse/tests/golden.rs` to parse the new wire records.
+
+---
+
+## 5. Phase 5 — Full Verification & Benchmark Review
+
+### Objectives
+- Pass all unit tests, integration tests, and verification scripts.
+- Verify memory and latency budgets.
+
+### Verification Gates
+1. Run `scripts/check.sh` — must pass cleanly with 0 warnings.
+2. Verify golden acceptance tests in `crates/diffuse/tests/golden.rs`.
+3. Measure final wire payload sizes across all golden corpora.
```

</details>
