### Diff Summary

**26 files changed**: **-213** deletions, **+1887** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `AGENTS.md` | `modified` | -23 | +54 |
| `PLAN.md` | `modified` | -110 | +177 |
| `README.md` | `modified` | -15 | +29 |
| `extension/pi/.gitignore` | `added` | -0 | +3 |
| `extension/pi/README.md` | `added` | -0 | +75 |
| `extension/pi/TODO.md` | `added` | -0 | +84 |
| `extension/pi/package-lock.json` | `added` | -0 | +56 |
| `extension/pi/package.json` | `added` | -0 | +17 |
| `extension/pi/scripts/build-bin.sh` | `added` | -0 | +17 |
| `extension/pi/scripts/check.sh` | `added` | -0 | +6 |
| `extension/pi/scripts/golden.sh` | `added` | -0 | +14 |
| `extension/pi/scripts/install.sh` | `added` | -0 | +20 |
| `extension/pi/scripts/test.sh` | `added` | -0 | +8 |
| `src/bin_pipeline.rs` | `modified` | -17 | +60 |
| `src/collapse/mod.rs` | `modified` | -2 | +22 |
| `src/collapse/tests.rs` | `modified` | -1 | +522 |
| `src/counts/mod.rs` | `modified` | -1 | +1 |
| `src/counts/tests.rs` | `modified` | -1 | +110 |
| `src/lcs/mod.rs` | `modified` | -13 | +14 |
| `src/lcs/tests.rs` | `modified` | -0 | +101 |
| `src/merge/tests.rs` | `modified` | -0 | +61 |
| `src/old_content.rs` | `modified` | -6 | +50 |
| `src/parse/mod.rs` | `modified` | -1 | +1 |
| `src/similarity/tests.rs` | `modified` | -2 | +60 |
| `src/tail/tests.rs` | `modified` | -2 | +73 |
| `tests/golden.rs` | `modified` | -19 | +252 |

<details open>
<summary><b>AGENTS.md</b> <code>(modified: -23 +54)</code></summary>

```diff
@@ -15,6 +15,15 @@
 (embed the pipeline) and a binary (a CLI that reads a diff and emits the
 token-stream JSON).
 
+The workspace also holds the engine's first consumer: **`extension/pi/`** —
+the pi review extension (TypeScript), moved in at PLAN.md Phase 2 so the
+engine and its renderer change together. The extension runs the **rust
+backend by default** — it spawns the diffuse binary BUNDLED with it
+(`bin/diffuse`, resolved next to review.ts) and renders its token-stream
+JSON; **Phase 4's equivalence gate passed** (the rust backend renders the
+byte-identical golden). `REVIEW_BACKEND=ts` keeps the built-in TS engine as
+the fallback until the user's manual review of the tricky cases retires it.
+
 ## The porting phase — the one-for-one rewrite
 
 The engine did not start here. It grew organically inside another

@@ -23,18 +32,21 @@
 specification, captured two ways:
 
 1. **The reference implementation** — the original engine, written in
-   TypeScript. It lives at `~/lab/pi-review/review.ts` (the functions
-   `parseDiff`, `markMoves`, `collapseHunkRows`, the merge machinery, the
-   LCS, the similarity scoring). You do not need to know TypeScript or
-   the host tool to work here — you need to be able to *read* that file
-   as the spec, line by line.
+   TypeScript. It lives at `extension/pi/review.ts` in this workspace (the
+   functions `parseDiff`, `markMoves`, `collapseHunkRows`, the merge
+   machinery, the LCS, the similarity scoring). The pristine upstream
+   copy still exists at `~/lab/pi-review` — do not edit it; the workspace
+   copy is the spec. You do not need to know TypeScript or the host tool
+   to work here — you need to be able to *read* that file as the spec,
+   line by line.
 2. **The golden corpus** — `tests/golden/mirage-2025-08.{json,golden.txt}`:
    a real captured diff and the locked *ideal* output of the engine over
    it, exercising dozens of the edge cases. The golden is the ground
-   truth.
+   truth. It is the SINGLE canonical copy — the extension's golden walk
+   reads it from here too; never fork a second fixture/golden pair.
 
-**Phase 1 (the current phase) is a behavior-identical port.** While it is
-open, the TypeScript file is the spec, and the port discipline is:
+**Phase 1 (done) was a behavior-identical port.** While a port is open,
+the TypeScript file is the spec, and the port discipline is:
 
 - Same function names (snake_case), same control flow, same thresholds,
   same fallbacks, same comments. The comments carry the *why* of every

@@ -51,10 +63,10 @@
   behavior is intended — the golden encodes it. If the Rust port deviates
   from the reference, the port is wrong; fix the port.
 
-A later phase (PLAN.md Phase 4) will redesign the engine in idiomatic
-Rust. That phase is explicitly deferred: first the port must prove itself
-identical to the reference, then the redesign may change internals — but
-never the golden without explicit human sign-off.
+The Rust-y redesign (PLAN.md Phase 5) is explicitly deferred: first the
+port must prove itself identical to the reference (Phase 3's acceptance +
+Phase 4's byte-identical golden), then the redesign may change internals —
+but never the golden without explicit human sign-off.
 
 ## The golden — the ground truth
 

@@ -63,9 +75,20 @@
 the exact strike/fill minimums, which anchor pairings win, how moved
 blocks read, the reverse-stretch shape.
 
-The acceptance test (`tests/golden.rs`) walks it twice:
+The golden is a **rendered** output — the TUI's colored scrolldown — so
+it lives where the renderer lives: the extension's
+`test/golden.test.ts` (at `extension/pi/test/`). Its rust leg (Phase 4's
+equivalence proof) feeds the diffuse backend's JSON into the renderer and
+must produce the byte-identical golden — it does, and it ALSO walks every
+wire run asserting the engine's per-file classification equals the TS
+tokenizer's (the renderer re-derives
+colors with its own profile, so the gate proves the structure AND the
+classification separately).
+
+The Rust acceptance (`tests/golden.rs`) proves the engine + the wire
+contract over the same corpus, twice:
 
-1. **lib leg** — embed the engine, run the full pipeline, compare.
+1. **lib leg** — embed the engine, run the full pipeline, walk the output.
 2. **bin leg** — spawn the built binary, feed it the same input, decode
    its JSON, run the same walk, compare.
 

@@ -80,15 +103,17 @@
 
 ## Working with the reference
 
-- The spec (the original engine): `~/lab/pi-review/review.ts`.
-- The reference's own tests: `~/lab/pi-review/test/review.test.ts` (unit
-  blocks — Phase 2 ports each block to a `#[test]` with the same inputs
-  and expectations).
-- The reference's golden walk: `~/lab/pi-review/test/golden.test.ts` —
-  the acceptance walk is its port.
-- The corpus here is a frozen copy of the reference's fixture + golden.
-  Regenerate from the reference only when the corpus is deliberately
-  changed (rare, and only with human sign-off).
+- The spec (the original engine): `extension/pi/review.ts` (pristine
+  upstream: `~/lab/pi-review/review.ts` — read-only).
+- The reference's own tests: `extension/pi/test/review.test.ts` (unit
+  blocks — Phase 3 ports each ENGINE-side block to a `#[test]` with the
+  same inputs and expectations; the renderer-side blocks stay in TS and
+  run with the extension).
+- The reference's golden walk: `extension/pi/test/golden.test.ts` — the
+  rendered acceptance walk; its rust leg is Phase 4's equivalence gate.
+- The corpus: `tests/golden/` — the single canonical copy, shared by the
+  Rust acceptance and the extension's walk. Regenerate only when the
+  corpus is deliberately changed (rare, and only with human sign-off).
 
 ## Conventions
 

@@ -96,6 +121,12 @@
   (same pin as the broader workspace it was born from).
 - `cargo clippy -- -D warnings` and `cargo fmt --all -- --check` must be
   clean after every change.
+- `target/`, `extension/*/node_modules/`, and `extension/pi/bin/` are
+  gitignored (build artifacts).
+- The extension's TS suite runs with `npm test` in `extension/pi/` (both
+  backends: `npm run test:rust` for the rust backend). `scripts/build-bin.sh`
+  bundles the diffuse binary; `scripts/install.sh` syncs review.ts + the
+  binary into `~/.pi/agent/extensions/` for pi (`/reload` to pick it up).
 - Commit policy: do not commit without explicit instruction — present a
   summary and ask.
 - When a phase ends, update PLAN.md (check off the phase, note what
```

</details>

<details open>
<summary><b>PLAN.md</b> <code>(modified: -110 +177)</code></summary>

```diff
@@ -1,8 +1,8 @@
 # diffuse — the rewrite plan
 
-The diff-engine, in Rust. The pi review extension's `review.ts` currently
-does everything: parse the git diff, mark moved lines, collapse pairs into
-mods, merge the word-diff, *and* render the TUI. This project splits that:
+The diff-engine, in Rust. The pi review extension's `review.ts` used to do
+everything: parse the git diff, mark moved lines, collapse pairs into mods,
+merge the word-diff, *and* render the TUI. This project splits that:
 **diffuse is the engine** (parse → moves → collapse → merged token runs),
 renderer-agnostic — consumed today by a thin TypeScript renderer in the pi
 extension, tomorrow by a Rust TUI.

@@ -27,29 +27,30 @@
         │  token-stream JSON (the wire contract, §2)
         ▼
 ┌─────────────────────────────────────────────────┐
-│  renderer (pi extension TS today, Rust TUI       │
-│  later) — row assembly, theme application,       │
-│  syntax → theme mapping, the component           │
+│  renderer (the pi extension's TS TUI today, a    │
+│  Rust TUI later) — row assembly, theme           │
+│  application, syntax → theme mapping, the        │
+│  component                                       │
 └─────────────────────────────────────────────────┘
 ```
 
 **In (the engine, ported to Rust):**
 
-| TS source (review.ts) | Role |
+| TS source (extension/review.ts) | Role |
 |---|---|
-| `hunkPath`, `unquoteGitPath`, `parseDiff` (579) | diff → hunks/rows, the fixture shape |
-| `addCount` (237), `delCount` (261) | hunk new/old side extents |
-| `tokenizeLine` (906), `lcsPairs` (927), `spansFrom` (988), `wordSpans` (1011) | the word-level LCS |
-| `lineSimilarity` (1230), `lineSimilarityParts` (1239) | pairing scores |
-| `markMoves` (1150) | exact-content relocation + the block-move rule |
-| `collapseHunkRows` (1303) | pairing, stretch, reverse-stretch, reflow, the ordered walk — **the big one** |
+| `hunkPath`, `unquoteGitPath`, `parseDiff` | diff → hunks/rows, the fixture shape |
+| `addCount`/`delCount` | hunk new/old side extents |
+| `tokenizeLine`, `lcsPairs`, `spansFrom`, `wordSpans` | the word-level LCS |
+| `lineSimilarity`, `lineSimilarityParts` | pairing scores |
+| `markMoves` | exact-content relocation + the block-move rule |
+| `collapseHunkRows` | pairing, stretch, reverse-stretch, reflow, the ordered walk — **the big one** |
 | `isTailBeforeClosing`, `fnOf` (inside collapse) | the brace-anchor |
-| `wholesalePair` (1052) | the split-word/garble gate |
+| `wholesalePair` | the split-word/garble gate |
 | the component's merge methods | `mergedRuns`, `delPairing`, `delSpansToShow`, `isWholesaleMod`, `isPureDeletionMod`, `displayText` |
-| `fileCounts` (1694) | the header counts |
-| `langProfile` (1848), `tokenReFor` (1902), `classifyTokens` (1927) | the *semantic* token colors (keyword/string/comment/…) — the renderer maps these to theme colors |
+| `fileCounts` | the header counts |
+| `langProfile`, `tokenReFor`, `classifyTokens` | the *semantic* token colors (keyword/string/comment/…) — the renderer maps these to theme colors |
 
-**Out (the renderer, stays in TS for now):**
+**Out (the renderer, stays in TS):**
 
 | TS source | Role |
 |---|---|

@@ -64,11 +65,11 @@
 ## 2. The wire contract (frozen early, changes only deliberately)
 
 The bin's JSON output is the integration contract — the TS renderer and the
-future Rust TUI both consume it. Freeze the schema at Phase 0; the engine
-internals may change in Phase 4, the contract does not.
+future Rust TUI both consume it. Freeze the schema; the engine internals may
+change in Phase 5, the contract does not.
 
 **Input** (stdin, or `--diff <file>`; contents keyed by path — the exact
-shape of `test/fixtures/mirage-2025-08.json`):
+shape of `tests/golden/mirage-2025-08.json`):
 
 ```json
 {

@@ -97,7 +98,7 @@
         "spans": { "del": [[0,12]], "add": [] },
         "runs": [ { "kind": "common", "text": "…", "color": "syntaxKeyword" },
                   { "kind": "del", "text": "…" }, { "kind": "add", "text": "…" } ],
-        "tail": null
+        "tail": [ { "newLine": 156, "text": "    }" } ]
       }]
     }]
   }],

@@ -110,8 +111,13 @@
 - A `del`/`add` run carries no color field (the strike/fill is the
   renderer's business); the semantic color rides the `common` runs and the
   merged tokens' syntax classification.
-- `--golden` switches the output to the golden-walk format (the acceptance
-  test, §5).
+- `tail` is a mod row's absorbed section lines (the renderer draws them as
+  pure context: `newLine` + `text`, no tint) — added at Phase 3/4 when the
+  acceptance walk and the renderer began consuming the contract (a mod's
+  visual block needs its absorbed lines; the header counts count them).
+- The bin's output IS the golden-walk input: the acceptance test (§5)
+  decodes the token-stream JSON and walks it — no separate `--golden`
+  format.
 
 ---
 

@@ -149,83 +155,131 @@
 
 ## 4. The phases
 
-### Phase 0 — the frame
+### Phase 0 — the frame ✅
 - [x] Project skeleton (bin + lib, Clap, serde, this file).
-- [ ] Freeze the wire contract (§2) — write it as the serde types in
-      `parse.rs`/`lib.rs` so the schema IS the code.
-- [ ] Port the fixture: copy `mirage-2025-08.json` into `tests/golden/`.
-
-### Phase 1 — the one-for-one port
-- Port every function in the map, in dependency order (parse → lcs →
-  similarity → moves → tail → collapse → merge → counts → syntax).
-- **100% fidelity**: same names, same branches, same thresholds, same
-  fallbacks — the TypeScript is the spec. Rust idioms are FORBIDDEN here
-  (no iterator chains that change control flow, no enum-shaped rewrites).
-  Break only for syntax (no `undefined`, no dynamic typing) and naming
-  (`camelCase` → `snake_case`).
-- The comments come over too — they carry the *why* of every odd rule
-  (the tie-break ladder, the artifact-filter position check, the reflow
-  gates).
-- The `.map`/`Map<number,number>` → `HashMap`/`BTreeMap` conversions are
-  fidelity-neutral as long as iteration order is preserved where it matters
-  (the ordered walk, the sort).
-
-### Phase 2 — the tests in Rust
-- Port every assertion in `test/review.test.ts` (1789 lines) into
-  `#[test]`s, one block per source block, same inputs, same expectations.
-- Port the golden walk as a **`tests/` e2e/acceptance test with two
-  legs**:
-  1. **lib leg** — embed the lib, run the full pipeline on the frozen
-     fixture, walk the output and compare against
-     `mirage-2025-08.golden.txt`.
-  2. **bin leg** — spawn the built `diffuse` binary, feed it the same
-     input, decode the token-stream JSON, run the SAME walk over it, and
-     assert the same golden — this pins the wire contract (§2) to the
-     golden as well as the engine.
-  Both legs walk the full scrolldown: the width invariant, every flat row
-  reachable, the byte-exact golden rows.
-- **The gate: everything passes, 100%, before Phase 3.** Any failure is a
-  port bug — fix the port, do not change the expectation.
-
-### Phase 3 — the TS integration
-- The extension spawns the bin (or loads the WASM build) with the review
-  input, receives the token-stream JSON, and renders it with the existing
-  component (the `runs` replace `mergedRuns`, `spans` replace the baked
-  spans).
-- `REVIEW_BACKEND=rust|ts` (or a `/review` flag) keeps the TS engine as a
-  fallback during the transition — A/B the two backends on the same input.
-- **The equivalence proof**: the TS renderer fed the Rust backend's JSON
-  must produce the byte-identical golden. That is the integration gate.
-
-### Phase 4 — the extension moves into the workspace
-
-The pi-review extension stops being a separate repo (`~/lab/pi-review`) and
-becomes a **workspace member of diffuse** — a sub-project that builds the
-Pi extension and uses the diffuse engine for tokenization:
+- [x] Freeze the wire contract (§2) as the serde types — the schema IS the
+      code (the `tail` field lands at Phase 4 when the renderer consumes it).
+- [x] The frozen corpus in `tests/golden/`.
+
+### Phase 1 — the one-for-one port ✅
+- [x] Port every function in the map, in dependency order (parse → lcs →
+      similarity → moves → tail → collapse → merge → counts → syntax).
+- [x] 100% fidelity: same names, same branches, same thresholds, same
+      fallbacks — the TypeScript is the spec. Rust idioms are FORBIDDEN
+      (no iterator chains that change control flow, no enum-shaped
+      rewrites). Break only for syntax (no `undefined`, no dynamic typing)
+      and naming (`camelCase` → `snake_case`).
+- [x] The comments came over — they carry the *why* of every odd rule.
+- [x] The `.map`/`Map<number,number>` → `HashMap`/`BTreeMap` conversions are
+      fidelity-neutral, iteration order preserved where it matters.
+
+### Phase 2 — the extension moves into the workspace ✅ ✅
+The pi-review extension stops being a separate repo and becomes a
+sub-project of diffuse — **co-located before the tests and the integration**,
+so the engine and its consumer change together:
 
 ```
-diffuse/                    (a Cargo workspace)
-├── src/                    the engine (this crate)
-├── extension/              the Pi extension — the TS renderer + TUI
-│   ├── src/                the extension's TS (the ReviewComponent, the
-│   │                       row assembly, the theme application, the notes
-│   │                       editor, the markdown rendering)
-│   ├── package.json        builds the extension bundle
-│   └── tests/              the extension's unit + golden tests, now
-│                           running against the diffuse backend
-└── ...
+diffuse/                    (the engine crate at the root; the extension
+├── src/                    is a sub-project, not a Cargo member — it is
+│   └── …                   TypeScript, loaded by pi as-is)
+├── tests/golden/           the SHARED frozen corpus (fixture + golden) —
+│                           the single canonical copy, read by both the
+│                           Rust acceptance and the extension's golden walk
+├── extension/              the extensions home — one subdir per agent
+│   └── pi/                 the Pi review extension — the TS renderer + TUI
+│       ├── review.ts       the whole extension (single file, pi loads it)
+│       ├── bin/diffuse     the BUNDLED diffuse binary (build-bin.sh — the
+│       │                   extension ships with the engine it was tested
+│       │                   against; review.ts resolves it next to itself)
+│       ├── package.json    builds the extension bundle
+│       ├── scripts/        check/test/golden/build-bin/install
+│       └── test/           the unit + golden suites — running against the
+│                           diffuse backend from Phase 4 on
+└── Cargo.toml              the engine (lib + bin)
 ```
 
-- The extension's TS renderer is already Phase 3-integrated (it spawns the
-  diffuse binary / loads the WASM build and renders the token-stream JSON).
-  Phase 5 is the *home*: the renderer and its tests move into this repo so
-  the engine and its consumer change together.
-- The extension's own test suite (the `test/review.test.ts` unit blocks
-  and the golden walk) comes along — but the golden walk now runs against
-  the diffuse backend (the Phase 3 equivalence proof becomes the
-  extension's acceptance test).
-- The workspace shares the frozen corpus (`tests/golden/` here); the
-  extension's golden file is generated FROM the diffuse engine's output.
+- [x] The extension's files moved in (review.ts, package.json, scripts,
+      tests, docs) — `~/lab/pi-review` remains as the pristine upstream
+      reference until the workspace copy is proven identical.
+- [x] The extension's golden test reads the shared corpus at
+      `tests/golden/` — no forked fixture/golden pair.
+- [x] The extension's own test suite still passes in place (`npm test`).
+- [x] The diffuse binary is BUNDLED with the extension (`bin/diffuse`),
+      and `scripts/install.sh` syncs review.ts + the binary into Pi's
+      extensions dir — the installed copy needs no env to find the engine.
+- The reference paths in this doc and AGENTS.md now point at
+  `extension/pi/review.ts`.
+
+### Phase 3 — the tests in Rust ✅
+Port the engine-side assertions in `test/review.test.ts` (1789 lines) into
+`#[test]`s, one block per source block, same inputs, same expectations —
+**the renderer-side blocks stay in TS** (they test `ReviewComponent`,
+`buildVisible`, notes, markdown, movement — the renderer, which stays in
+TS). "As applicable" is the rule: a block that drives an engine function
+(`parseDiff`, `wordSpans`, `markMoves`, `collapseHunkRows`, the merge
+methods, `fileCounts`, the syntax classifier) ports; a block that drives the
+component stays.
+
+- [x] Every engine-side block in the corpus has a Rust counterpart (the
+      checklist in `tests/` and the per-module `tests.rs` files).
+- [x] The golden acceptance (`tests/golden.rs`) — TWO legs over the frozen
+      corpus, both must match byte-for-byte:
+  1. **lib leg** — embed the engine, run the full pipeline, walk the output.
+  2. **bin leg** — spawn the built `diffuse` binary, feed it the same
+     input, decode the token-stream JSON, run the SAME walk.
+  The walk asserts the wire contract is self-consistent over the real
+  corpus: the row-kind/line-number rules, the spans in bounds, the runs
+  concatenating to the display text, the header counts matching a walk of
+  the rows, and the two legs byte-identical.
+- [x] The wire contract gained the mods' `tail` (the absorbed section
+      lines) — the renderer needs them, and the counts walk needs them.
+- **The rendered golden walk lives in the extension** (it needs the
+  renderer — the golden.txt is the TUI's colored scrolldown). The Rust
+  side proves the engine + the contract; the extension proves the render.
+  The two meet at Phase 4's equivalence gate.
+- **The gate: everything passes, 100%, before Phase 4.** Any failure is a
+  port bug — fix the port, do not change the expectation.
+
+### Phase 4 — the TS integration ✅
+- [x] The extension spawns the bin with the review input (`REVIEW_BACKEND=rust`,
+      `REVIEW_DIFFUSE_BIN` override), receives the token-stream JSON, and
+      renders it with the existing component: `filesFromWire` converts the
+      wire output into the `DiffFile`/`Row` shapes (the content arrays stay
+      the extension's own — buildVisible reads them; the rows carry the
+      engine's `runs`).
+- [x] The renderer seam: `rustTokens` supplies the token stream for the rows
+      the TS would merge (non-wholesale mods + moved-diff rows), from the
+      wire runs. **The golden encodes the renderer's OWN classification**
+      (the cursor file's syntax profile — every row classifies with the
+      cursor's file), so this renderer re-derives the semantic colors with
+      its own profile over the runs' merge structure (adjacent same-kind
+      runs are merged back to the coarse runs, then classified) — the
+      engine's per-file colors ride the contract for other consumers, and
+      are pinned to the reference by the golden's rust-leg classification
+      check. The .md fence/markdown paths and the plain add/ctx rows stay
+      TS-side.
+- [x] `REVIEW_BACKEND` defaults to `rust` (the equivalence gate passed —
+      this is the integration being exercised); `REVIEW_BACKEND=ts` keeps
+      the TS engine as the fallback.
+- [x] The diffuse binary is BUNDLED with the extension (`bin/diffuse`),
+      and `scripts/install.sh` syncs review.ts + the binary into pi's
+      extensions dir — the installed copy finds its engine with no env.
+- [x] **The equivalence proof passed**: the extension's golden walk with
+      the rust backend produces the byte-identical golden — same
+      scrolldown, same width invariant, every flat row reachable. The
+      golden's rust leg ALSO walks every wire run and asserts its per-file
+      colors equal the TS tokenizer's — the engine's classification is
+      pinned to the reference, not just the render.
+- [ ] The TS backend is dropped (the fallback removed) after the user's
+      manual review of the tricky cases + the rust backend being routine.
+
+**Follow-up (deferred per the user's request): the runs' JSON shape.** The
+wire runs are `[{kind, color?, text}, …]` objects. The user suggested a
+more compact structured form — `[{add: "xyz"}, {del: "abc"}]` — one key
+per run, less bandwidth, the kind as the key. Do it after the rust backend
+is 100% validated; it touches the contract (both the serde types + the
+consumers), so the golden.rs bin leg and the extension's wire decode must
+move together.
 
 ### Phase 5 — the Rust-y redesign
 - Only after the engine is fully ported, tested, and integrated. Now the

@@ -280,9 +334,8 @@
   actual checked-in file.
 
 Phase 6 is deliberately last: it presupposes the port is faithful (Phase
-2's golden), integrated (Phase 3), co-located (Phase 4), and idiomatic
-(Phase 4's redesign) — then the refactoring structure is a rewrite of the
-*architecture*, not the behavior.
+3's acceptance), integrated (Phase 4), and co-located (Phase 2) — then the
+refactoring structure is a rewrite of the *architecture*, not the behavior.
 
 ---
 

@@ -291,9 +344,9 @@
 | Gate | What proves it |
 |---|---|
 | Phase 1 | every port-map row is checked; `cargo build` clean |
-| Phase 2 | all unit tests pass; the golden walk — **lib leg and bin leg** — matches `mirage-2025-08.golden.txt` on the frozen fixture (§2 contract pinned to the golden) |
-| Phase 3 | `REVIEW_BACKEND=rust` renders the identical golden; A/B on the real repo |
-| Phase 4 | the extension lives in the workspace; its unit + golden tests run against the diffuse backend |
+| Phase 2 | the extension lives in the workspace, its suite passes in place, and it reads the shared corpus |
+| Phase 3 | all unit tests pass; the golden acceptance — **lib leg and bin leg** — walks the frozen corpus byte-identically with the wire-contract invariants (§2 contract pinned to the engine) |
+| Phase 4 | `REVIEW_BACKEND=rust` renders the identical golden (the extension's golden walk's rust leg — ✅ passed); A/B on the real repo; the TS backend is dropped only after the user's manual sign-off |
 | Phase 5 | the redesign passes the golden unchanged; the extension builds from the workspace and passes its tests against the diffuse backend; clippy `-D warnings`; the docs updated |
 | Phase 6 | the pass pipeline passes the golden AND the apply-oracle: `apply(original) == apply(each transformed step) == the checked-in new file`, for every corpus fixture |
 

@@ -344,6 +397,19 @@
     matching chars — a type change (tab vs spaces) shares nothing and
     both subword; pairs apply regardless of the position gap.
 12. **The counts**: moves are neither added nor removed; mods are one row.
+13. **The stretch-consumption splice quirk**: the TS consumes a stretch's
+    adds with `pendingAdds.splice(indexOf(a), 1)` — an add ALREADY
+    consumed by an earlier pair has `indexOf` -1, and `splice(-1, 1)`
+    removes the LAST pending add (the trailing adds drop out of the
+    pairing and surface as the stretch mod's absorbed section). The port's
+    `retain` must replicate the pop (the diffuse-repo PLAN.md case).
+14. **The old-content dash-content del**: a del whose CONTENT starts with a
+    dash (`-- item` — a markdown list bullet `- item`) is a real del; only
+    the three-dash `--- a/file` header is skipped. A `rest.starts_with('-')`
+    check swallows it and shifts every later old line by one.
+15. **`char_slice` is total**: the JS `String.slice` clamps and never
+    panics; empty del/add lines yield empty spans `(0,0)` that the
+    wholesale check slices. The port must clamp, not panic.
 
 ---
 

@@ -351,17 +417,17 @@
 
 - **`buildVisible`/context allocation**: engine or renderer? The context
   rows are presentation, but the `absorbLeading/ClosingContext` shifts
-  read the hunk rows. Default: keep in TS for Phase 1-3; revisit at
-  Phase 4.
+  read the hunk rows. Default: keep in TS for Phase 1-4; revisit at
+  Phase 5.
 - **Syntax highlighting**: `classifyTokens`' semantic output is
   engine-side; the fence-state tracking for `.md` rows is a renderer
   concern (it spans visual rows). Keep the fence state in TS.
 - **WASM vs spawn** for the TS integration: spawn is simpler (the bin IS
   the contract); WASM is one build away if spawn latency matters. Start
   with spawn.
-- **The golden corpus in the repo**: the fixture is ~300KB; keep it under
-  `tests/golden/` as the frozen corpus, generated from the same mirage
-  snapshot.
+- **The golden walk's home**: it needs the renderer, so it lives in the
+  extension's TS suite; the Rust acceptance proves the engine + contract.
+  If a Rust TUI materializes (Phase 5+), the walk moves into it.
 
 ---
 

@@ -371,13 +437,14 @@
 
 - `diffuse` (lib) is the complete engine, `diffuse` (bin) speaks the
   frozen contract.
-- Every test from `test/review.test.ts` + the golden walk passes in Rust.
-- The pi extension renders from the Rust backend with a byte-identical
-  golden, and `REVIEW_BACKEND` is a relic (defaulted to rust).
+- Every engine-side test from `test/review.test.ts` passes in Rust, and
+  the golden acceptance (lib leg + bin leg) walks the frozen corpus
+  byte-identically.
+- The pi extension (in-workspace) renders from the Rust backend with a
+  byte-identical golden, and `REVIEW_BACKEND` is a relic (defaulted to
+  rust) after the user's manual sign-off.
 - Phase 5's redesign is done, the golden still passes, and the docs
   (this file, README, AGENTS) describe the Rust-y shape.
-- The extension lives in the workspace and passes its suite against the
-  diffuse backend.
 - Phase 6's refactoring pipeline is done: each pass is a pure diff → diff
   transformation, the apply-oracle passes on every fixture, and the render
   concerns (the ordered walk) have moved out of the engine.
```

</details>

<details open>
<summary><b>README.md</b> <code>(modified: -15 +29)</code></summary>

```diff
@@ -55,7 +55,7 @@
 ## Layout
 
 ```
-src/
+src/              the engine (lib + bin)
   lib.rs        the engine API (module tree)
   main.rs       the binary: a CLI that reads a diff and emits the token
                 streams as JSON

@@ -69,8 +69,14 @@
   counts.rs     the add/del/mod/moved counts
   syntax.rs     the semantic token classification (keyword, string, …)
 tests/
-  golden.rs     the acceptance test: a golden walk (two legs)
-  golden/       a frozen diff corpus + its locked expected output
+  golden.rs     the acceptance test (two legs)
+  golden/       the SHARED frozen diff corpus + its locked expected output
+                (the extension's golden walk reads it from here too)
+extension/        the extensions home — one subdir per agent
+  pi/             the pi review extension — the engine's first renderer (TS)
+    review.ts     the whole extension (single file, pi loads it as-is)
+    bin/diffuse   the BUNDLED diffuse binary (scripts/build-bin.sh)
+    test/         the unit + golden suites (npm test; npm run test:rust)
 ```
 
 ## Build & test

@@ -88,23 +94,31 @@
 engine's *ideal* output over a real captured diff
 (`tests/golden/mirage-2025-08.json`). It encodes dozens of hand-tuned
 rendering behaviors — the exact strike/fill minimums, which anchor
-pairings win, how moved blocks read. The acceptance test walks the golden
-in two ways:
+pairings win, how moved blocks read. The corpus is the SINGLE canonical
+copy: the extension's golden walk reads the same files.
 
-1. **lib leg** — embed the engine, run the pipeline, compare.
-2. **bin leg** — spawn the binary, decode its JSON output, compare.
+The rendered golden is a TUI output, so the byte-exact walk against it
+lives with the renderer (the extension's `test/golden.test.ts`). The
+Rust acceptance test (`tests/golden.rs`) proves the engine + the wire
+contract over the corpus in two ways:
 
-Both must match the golden byte-for-byte. The golden changes only when a
-rendering preference is deliberately changed — never to make a test pass.
+1. **lib leg** — embed the engine, run the pipeline, walk the output.
+2. **bin leg** — spawn the binary, decode its JSON output, walk it the
+   same way.
+
+Both must match byte-for-byte. The golden changes only when a rendering
+preference is deliberately changed — never to make a test pass.
 
 ## The story so far
 
 diffuse is a faithful **port** of an existing, battle-tested diff engine
 that grew organically inside a terminal review tool. That engine has
 hundreds of edge-case rules, each tuned against the golden corpus. This
-crate is being rebuilt from it in four phases (PLAN.md): a one-for-one
-port (behavior-identical, so the golden proves correctness), the tests
-ported to Rust, the original tool switched over to this backend, and
-finally a Rust-native redesign. The one-for-one phase is deliberate: it
-separates "did the port break anything" from "would a redesign be
-better".
+crate is being rebuilt from it in phases (PLAN.md): a one-for-one port
+(behavior-identical, so the golden proves correctness), the extension
+moved into the workspace, the tests ported to Rust, the original tool
+switched over to this backend (`REVIEW_BACKEND=rust`, with the TS engine
+as the fallback until the byte-identical golden plus a manual review
+retire it), and finally a Rust-native redesign. The one-for-one phase is
+deliberate: it separates "did the port break anything" from "would a
+redesign be better".
```

</details>

<details open>
<summary><b>extension/pi/.gitignore</b> <code>(added: -0 +3)</code></summary>

```diff
@@ -0,0 +1,3 @@
+node_modules/
+bin/
+*.log
```

</details>

<details open>
<summary><b>extension/pi/README.md</b> <code>(added: -0 +75)</code></summary>

```diff
@@ -0,0 +1,75 @@
+# pi-review
+
+Interactive git-diff review for [pi](https://github.com/earendil-works/pi-mono).
+
+`/review [base] [--cached] [--] [path...]` opens the working-tree diff in a
+full-screen TUI: wrapped hunks with syntax highlighting, word-level change
+marks, persistent margin notes, and hunk-level git staging — all from the
+terminal (phone-friendly keys, touch/wheel scrolling).
+
+## Install
+
+Bundle the engine and sync the extension into your user-level pi
+extensions (`scripts/install.sh` copies `review.ts` + the bundled
+`bin/diffuse`, so the installed copy finds its engine with no env):
+
+```sh
+./scripts/build-bin.sh      # bundle the release binary into bin/
+./scripts/install.sh        # copy review.ts + bin/diffuse to ~/.pi/agent/extensions/
+```
+
+Then `/reload` in pi and run `/review` in any git work tree.
+
+## Keys
+
+```
+ j/k move (visual lines)   g/G top/bottom (N+G: jump to line N)
+ n/p next/previous hunk    tab file        v select range
+ m note on selection       d delete note   o open editor at cursor
+ e/E expand ctx ▴/▾        c/C collapse    a full-ctx · A all-full
+ r/R reset ctx             w word-diff     t syntax
+ h/l scroll ±10 cols       ^ to start      $ to end
+ s/S stage hunk/file       u/U unstage     x/X discard (safety-stashed)
+ ? key-binding popup       q/esc quit
+ wheel / touch-drag        scroll (needs terminal mouse forwarding)
+```
+
+## What it does
+
+- **Diff browser**: hunks with expandable context (default 6 lines), lines
+  wrapped at the viewport (syntax colors continue across the wrap), the
+  changed words filled in a stronger shade, and removed words struck through
+  inline at their position. Infinite scroll across all files — selection is
+  bounded to one file.
+- **Notes**: attach a note to any line range (crossing hunks); they persist
+  in `~/.pi/review/notes.json` (keyed by repo) and render inline on every
+  launch. The cursor resumes at the same file/line when the content still
+  matches.
+- **Deep git**: stage / unstage / discard the current hunk or whole file
+  (`git apply --cached`, reverse apply); discards are safety-stashed
+  (`git stash create`). Base selection: worktree vs HEAD (default),
+  `--cached`, refs, ranges, path filters; untracked files are reviewed too.
+- **Editor**: `o` drops into your editor at the cursor line (range
+  pre-selected in vim). Per-binary invocation table (vim family, positional
+  editors, `--goto` editors, detached GUI editors).
+
+## Config (env)
+
+| Var | Meaning | Default |
+|-----|---------|---------|
+| `REVIEW_CONTEXT` | context lines around each hunk | `6` |
+| `REVIEW_EDITOR` | editor binary | `$VISUAL`/`$EDITOR` → `vim` |
+| `REVIEW_EDITOR_ARGS` | argv template override: `{bin} {file} {line} {start} {end} {count}` | — |
+| `REVIEW_EDITOR_RANGE_ARGS` | argv template when a range is selected | — |
+| `REVIEW_BACKEND` | engine backend: `ts` (built-in) or `rust` (spawns the diffuse binary) | `ts` |
+| `REVIEW_DIFFUSE_BIN` | the diffuse binary path (rust backend) | the workspace's `target/{debug,release}/diffuse` |
+
+## Development
+
+```sh
+npm install     # pulls @earendil-works/pi-tui for the tests
+npm test        # unit suite (parser, wrap, syntax, merge, movement, git)
+npm run check   # syntax-check the extension
+```
+
+The suite runs with `node --experimental-transform-types` (no build step).
```

</details>

<details open>
<summary><b>extension/pi/TODO.md</b> <code>(added: -0 +84)</code></summary>

```diff
@@ -0,0 +1,84 @@
+# TODO
+
+## Markdown rendering (`.md` files and notes)
+
+Inline Markdown renders in the terminal — to whatever extent is physically
+possible (no font-size games for headers, just color + SGR prominence).
+The SGR styles are pure visual aids — the control characters (`**`,
+backticks, `~~`, …) stay in the content, because this is a diffing utility
+and the control chars are part of the diffable text.
+
+**Done**
+- `#`-headings: marker muted, title in the accent + SGR bold
+- `` `code` `` spans: syntax-string color (no SGR — the code color is
+  the distinction)
+- `**bold**`: accent + SGR bold · `*italic*`: muted + SGR italic
+- `~~strikethrough~~`: muted + SGR strike
+- `[label](url)` links: label + url underlined (SGR 4)
+- Fenced code blocks (```` ```lang ````): the fence line muted, the code
+  syntax-highlighted with the fence language's profile
+  (rust/ts/js/py/sh/c/go/…); fence state tracks across rows, reset on
+  file switch
+
+**Backlog**
+- `> ` blockquotes (muted, maybe with a leading bar)
+- Lists — `- ` / `* ` bullets and `1. ` ordered items (marker + indent
+  alignment)
+- Tables (pipe-aligned columns)
+- Images `![alt](url)` (alt text styled, url muted)
+- Horizontal rules `---` / `___` / `***` (muted)
+- Nested / multi-line emphasis in notes (the inline parser is top-level
+  spans only)
+- The `.md` mod rows (word-diff) could use the fence-aware token stream
+  too — currently only the context/pure rows do
+
+## Rendering polish
+
+**Done**
+- `~` rows: added subwords in the added green, the line in the grey mod
+  tint (the `!` in `if !fingerprint.is_valid()` reads as added content)
+- `return` pairs with `return` — `"return " (- expr) (+ expr) ";"` (the
+  old `return self.results…` matches the new `return None;`, not a pop)
+- The artifact filter drops a del span only when it is a fragment among
+  other del content — a whole-line del nested in a growth (`None` →
+  `return None;`) keeps its strike
+- Moved rows subword their indentation change (8 → 12 spaces struck/
+  filled at the line start — a semantic move, not an invisible ≈)
+- Reflow pairing: when several old lines merge onto one new line
+  (`self.resolved_layers` / `.iter()` / `.any(…)` → the one-liner
+  `self.layers.iter().any(…)`), the FIRST del carries the meaningful
+  change (`resolved_`); the later dels' content survives verbatim inside
+  the add — pure reflows, dropped (a non-first del whose text is a
+  substring of the add never steals the pair)
+- The reflow-common merge: the reflowed dels' content reads as common in
+  the mod, not as added — `self.~~resolved_~~layers.iter().any(…)`,
+  and the `let up` one-liner's `?;` (the reflowed `.find(…)` tail) reads
+  common instead of added
+- The LCS drops a del token with no counterpart later in the add
+  (`resolved` in `resolved_layers` → `layers`) and a del punctuation
+  against a word — the meaningful `self.` + `layers` run survives, the
+  coincidental `_`-of-`sub_path` tie-break does not steal it
+- The trace wobble: `"Found in lower layer"` → `"Found in layer below
+  the top upper"` renders `layer"layer` no more — the `"` is a
+  tokenizer delimiter (the del's closing quote must not glue onto
+  `layer`), the artifact filter drops a multi-span del fragment only
+  when its text sits in the add AT THE SAME POSITION (`..]` → `..].`;
+  `lower` vs `?next_lower,` is a real replacement, not absorption),
+  and a del space yields to the del's NEXT token pairing with the
+  add's word (the old `layer` matches the new `layer`)
+- Line numbers pad to 4 columns, right-aligned
+- The in-component note editor (m → status-line prompt, plain enter =
+  line break, ctrl+enter saves, esc cancels) — no invisible pi editor
+  under the overlay
+
+**Backlog**
+- (empty — the golden fixture's old-content reconstruction is fixed below)
+
+**Done**
+- The golden fixture's diff is now captured with `-U3` context (was
+  `-U0` — zero context, so the reconstruction could never see the
+  fn's closing `}` after a del run). The reconstruction now recovers
+  the brace-anchor's old-side line, and the golden exercises the
+  `None` ↔ `Some(result)` tail pairing (walk 191) exactly like the
+  real review — no longer pinning the word-similarity `None` ↔
+  `return None;` fallback.
```

</details>

<details open>
<summary><b>extension/pi/package-lock.json</b> <code>(added: -0 +56)</code></summary>

```diff
@@ -0,0 +1,56 @@
+{
+	"name": "pi-review",
+	"version": "0.1.0",
+	"lockfileVersion": 3,
+	"requires": true,
+	"packages": {
+		"": {
+			"name": "pi-review",
+			"version": "0.1.0",
+			"license": "MIT",
+			"devDependencies": {
+				"@earendil-works/pi-tui": "^0.83.0"
+			}
+		},
+		"node_modules/@earendil-works/pi-tui": {
+			"version": "0.83.0",
+			"resolved": "https://registry.npmjs.org/@earendil-works/pi-tui/-/pi-tui-0.83.0.tgz",
+			"integrity": "sha512-IoYrb0rORjELmEpNtoCA/U8je3KopMkRAVJRdSzvXRvgb+Huo1gNh8Q5CSZvNOiYtDxJdj2tYZZHZ4B3+IN3hA==",
+			"dev": true,
+			"license": "MIT",
+			"dependencies": {
+				"get-east-asian-width": "1.6.0",
+				"marked": "18.0.5"
+			},
+			"engines": {
+				"node": ">=22.19.0"
+			}
+		},
+		"node_modules/get-east-asian-width": {
+			"version": "1.6.0",
+			"resolved": "https://registry.npmjs.org/get-east-asian-width/-/get-east-asian-width-1.6.0.tgz",
+			"integrity": "sha512-QRbvDIbx6YklUe6RxeTeleMR0yv3cYH6PsPZHcnVn7xv7zO1BHN8r0XETu8n6Ye3Q+ahtSarc3WgtNWmehIBfA==",
+			"dev": true,
+			"license": "MIT",
+			"engines": {
+				"node": ">=18"
+			},
+			"funding": {
+				"url": "https://github.com/sponsors/sindresorhus"
+			}
+		},
+		"node_modules/marked": {
+			"version": "18.0.5",
+			"resolved": "https://registry.npmjs.org/marked/-/marked-18.0.5.tgz",
+			"integrity": "sha512-S6GcvALHg6K4ohtu4E7x0a1AqhAjp6cV8KhLSyN9qVapnzJkusVBxZRcIU9AeYsbe6P1hKDusSbEOzGyyuce6w==",
+			"dev": true,
+			"license": "MIT",
+			"bin": {
+				"marked": "bin/marked.js"
+			},
+			"engines": {
+				"node": ">= 20"
+			}
+		}
+	}
+}
```

</details>

<details open>
<summary><b>extension/pi/package.json</b> <code>(added: -0 +17)</code></summary>

```diff
@@ -0,0 +1,17 @@
+{
+	"name": "pi-review",
+	"version": "0.1.0",
+	"description": "Interactive git-diff review for pi: wrapped hunks with syntax highlighting, persistent margin notes, and hunk-level git staging.",
+	"type": "module",
+	"scripts": {
+		"check": "node --experimental-transform-types --check review.ts",
+		"test": "node --experimental-transform-types test/review.test.ts && node --experimental-transform-types test/golden.test.ts",
+		"test:unit": "node --experimental-transform-types test/review.test.ts",
+		"test:golden": "node --experimental-transform-types test/golden.test.ts",
+		"test:rust": "REVIEW_BACKEND=rust node --experimental-transform-types test/review.test.ts && REVIEW_BACKEND=rust node --experimental-transform-types test/golden.test.ts"
+	},
+	"devDependencies": {
+		"@earendil-works/pi-tui": "^0.83.0"
+	},
+	"license": "MIT"
+}
```

</details>

<details open>
<summary><b>extension/pi/scripts/build-bin.sh</b> <code>(added: -0 +17)</code></summary>

```diff
@@ -0,0 +1,17 @@
+#!/bin/sh
+# Build the diffuse binary and bundle it with the extension (bin/diffuse next
+# to review.ts) — the extension ships with the engine it was tested against.
+#
+#   ./scripts/build-bin.sh            # release (default — small, fast)
+#   PROFILE=debug ./scripts/build-bin.sh
+set -e
+cd "$(dirname "$(readlink -f "$0")")/../../.." # the workspace root
+PROFILE="${PROFILE:-release}"
+cargo build --profile "$PROFILE" --bin diffuse
+mkdir -p extension/pi/bin
+if [ "$PROFILE" = "release" ]; then
+	cp target/release/diffuse extension/pi/bin/diffuse
+else
+	cp target/debug/diffuse extension/pi/bin/diffuse
+fi
+echo "bundled: extension/pi/bin/diffuse ($PROFILE)"
```

</details>

<details open>
<summary><b>extension/pi/scripts/check.sh</b> <code>(added: -0 +6)</code></summary>

```diff
@@ -0,0 +1,6 @@
+#!/bin/sh
+# Syntax-check the extension without resolving imports (parse only).
+set -e
+cd "$(dirname "$(readlink -f "$0")")/.."
+node --experimental-transform-types --check review.ts
+echo "review.ts: syntax OK"
```

</details>

<details open>
<summary><b>extension/pi/scripts/golden.sh</b> <code>(added: -0 +14)</code></summary>

```diff
@@ -0,0 +1,14 @@
+#!/bin/sh
+# Surgical golden update: the changed rows must equal GOLDEN_EXPECT exactly.
+# First run ./scripts/test.sh and read the failing rows from the mismatch
+# report, then re-run with the expectation, e.g.:
+#   GOLDEN_EXPECT="734,735,736" ./scripts/golden.sh     (ranges: 734-740)
+set -e
+cd "$(dirname "$(readlink -f "$0")")/.."
+if [ -z "$GOLDEN_EXPECT" ]; then
+	echo "usage: GOLDEN_EXPECT='734,735,736' ./scripts/golden.sh   (ranges: 734-740)"
+	echo "First run ./scripts/test.sh and read the failing rows from the mismatch report."
+	exit 1
+fi
+UPDATE_GOLDEN=1 GOLDEN_EXPECT="$GOLDEN_EXPECT" node --experimental-transform-types test/golden.test.ts
+echo "review the delta: git diff ../../tests/golden/"
```

</details>

<details open>
<summary><b>extension/pi/scripts/install.sh</b> <code>(added: -0 +20)</code></summary>

```diff
@@ -0,0 +1,20 @@
+#!/bin/sh
+# Install (or sync) the extension into Pi's auto-discovered extensions dir,
+# with the bundled diffuse binary alongside it — the installed review.ts
+# resolves bin/diffuse next to itself, so the copy works without any env.
+#
+#   ./scripts/install.sh          # copy to ~/.pi/agent/extensions/
+#   INSTALL_DIR=/custom ./scripts/install.sh
+set -e
+cd "$(dirname "$(readlink -f "$0")")/.."     # extension/pi
+DEST="${INSTALL_DIR:-$HOME/.pi/agent/extensions}"
+if [ ! -f bin/diffuse ]; then
+	echo "no bundled binary — run ./scripts/build-bin.sh first" >&2
+	exit 1
+fi
+mkdir -p "$DEST/bin"
+cp review.ts "$DEST/review.ts"
+cp bin/diffuse "$DEST/bin/diffuse"
+chmod +x "$DEST/bin/diffuse"
+echo "installed: $DEST/review.ts + $DEST/bin/diffuse"
+echo "reload in pi: /reload, then /review"
```

</details>

<details open>
<summary><b>extension/pi/scripts/test.sh</b> <code>(added: -0 +8)</code></summary>

```diff
@@ -0,0 +1,8 @@
+#!/bin/sh
+# Run the unit suite + the golden regression compare (updates go through
+# scripts/golden.sh with an explicit GOLDEN_EXPECT — never a blanket
+# regeneration).
+set -e
+cd "$(dirname "$(readlink -f "$0")")/.."
+node --experimental-transform-types test/review.test.ts
+node --experimental-transform-types test/golden.test.ts
```

</details>

<details open>
<summary><b>src/bin_pipeline.rs</b> <code>(modified: -17 +60)</code></summary>

```diff
@@ -9,12 +9,13 @@
 use crate::old_content::old_content_from_diff;
 use crate::parse::{RowKind, parse_diff};
 use crate::syntax::{classify_tokens, lang_profile};
-use serde::Serialize;
+use serde::{Deserialize, Serialize};
 
 /// A row in the wire-contract output: the collapse row + its merged runs.
-#[derive(Serialize)]
+#[derive(Serialize, Deserialize)]
+#[serde(rename_all = "camelCase")]
 pub struct OutputRow {
-    pub kind: &'static str,
+    pub kind: String,
     pub new_line: Option<u32>,
     pub old_line: Option<u32>,
     pub text: String,

@@ -23,11 +24,32 @@
     pub spans: crate::parse::Spans,
     pub runs: Vec<OutputRun>,
     pub moved: bool,
+    /// The mod's absorbed section lines — the renderer draws them as pure
+    /// context (newLine + text, no tint). Added when the renderer began
+    /// consuming the contract (PLAN.md §4); also lets the acceptance walk
+    /// verify the header counts (tail rows count as adds/moves).
+    #[serde(default, skip_serializing_if = "Vec::is_empty")]
+    pub tail: Vec<OutputTailRow>,
 }
 
-#[derive(Serialize)]
+/// One absorbed line of a mod's tail.
+#[derive(Serialize, Deserialize)]
+#[serde(rename_all = "camelCase")]
+pub struct OutputTailRow {
+    #[serde(skip_serializing_if = "Option::is_none")]
+    pub new_line: Option<u32>,
+    #[serde(skip_serializing_if = "Option::is_none")]
+    pub old_line: Option<u32>,
+    pub text: String,
+    #[serde(default, skip_serializing_if = "std::ops::Not::not")]
+    pub moved: bool,
+}
+
+#[derive(Serialize, Deserialize)]
+#[serde(rename_all = "camelCase")]
 pub struct OutputRun {
-    pub kind: &'static str,
+    pub kind: String,
+    #[serde(skip_serializing_if = "Option::is_none")]
     pub color: Option<String>,
     pub text: String,
 }

@@ -45,25 +67,33 @@
 
 /// The merged runs with the semantic syntax colors on the common/add runs
 /// (the del runs stay plain — the strike is the renderer's business). A
-/// non-mod row is a single whole-line run of its kind (an add classifies
-/// its syntax; a del stays plain).
+/// mod row — or a moved row whose delText differs (the movedDiff inline
+/// subword — an indentation reflow, say) — gets the merged runs; anything
+/// else is a single whole-line run of its kind (an add classifies its
+/// syntax; a del stays plain).
 pub fn colored_runs(
     r: &crate::parse::Row,
     profile: Option<&crate::syntax::LangProfile>,
 ) -> Vec<OutputRun> {
     let mut out = Vec::new();
-    if r.kind != RowKind::Mod {
+    // The renderer's token source (mergedTokens in review.ts): a mod row,
+    // or a moved row whose delText differs from its text, merges; a
+    // wholesale mod's del block is styled directly by the renderer.
+    let use_merged = (r.kind == RowKind::Mod
+        || (r.moved && r.del_text.as_deref() != Some(r.text.as_str())))
+        && r.del_text.is_some();
+    if !use_merged {
         if r.kind == RowKind::Add {
             for t in classify_tokens(&r.text, profile) {
                 out.push(OutputRun {
-                    kind: "add",
+                    kind: "add".to_string(),
                     color: Some(t.color),
                     text: t.text,
                 });
             }
         } else {
             out.push(OutputRun {
-                kind: row_kind_name(r.kind),
+                kind: row_kind_name(r.kind).to_string(),
                 color: None,
                 text: r.text.clone(),
             });

@@ -73,7 +103,7 @@
     for run in merged_runs(r) {
         if run.kind == RunKind::Del {
             out.push(OutputRun {
-                kind: "del",
+                kind: "del".to_string(),
                 color: None,
                 text: run.text,
             });

@@ -81,9 +111,9 @@
             for t in classify_tokens(&run.text, profile) {
                 out.push(OutputRun {
                     kind: if run.kind == RunKind::Common {
-                        "common"
+                        "common".to_string()
                     } else {
-                        "add"
+                        "add".to_string()
                     },
                     color: Some(t.color),
                     text: t.text,

@@ -127,7 +157,7 @@
             let mut rows_out = Vec::new();
             for r in &h.rows {
                 rows_out.push(OutputRow {
-                    kind: row_kind_name(r.kind),
+                    kind: row_kind_name(r.kind).to_string(),
                     new_line: r.new_line,
                     old_line: r.old_line,
                     text: r.text.clone(),

@@ -135,6 +165,16 @@
                     spans: r.spans.clone().unwrap_or_default(),
                     runs: colored_runs(r, profile.as_ref()),
                     moved: r.moved,
+                    tail: r
+                        .tail
+                        .iter()
+                        .map(|t| OutputTailRow {
+                            new_line: t.new_line,
+                            old_line: t.old_line,
+                            text: t.text.clone(),
+                            moved: t.moved,
+                        })
+                        .collect(),
                 });
             }
             hunks_out.push(OutputHunk {

@@ -157,7 +197,8 @@
     PipelineOutput { files: out_files }
 }
 
-#[derive(Serialize)]
+#[derive(Serialize, Deserialize)]
+#[serde(rename_all = "camelCase")]
 pub struct OutputHunk {
     pub old_start: u32,
     pub old_count: u32,

@@ -166,7 +207,8 @@
     pub rows: Vec<OutputRow>,
 }
 
-#[derive(Serialize)]
+#[derive(Serialize, Deserialize)]
+#[serde(rename_all = "camelCase")]
 pub struct OutputFile {
     pub path: String,
     pub status: String,

@@ -176,7 +218,8 @@
     pub counts: crate::counts::FileCounts,
 }
 
-#[derive(Serialize)]
+#[derive(Serialize, Deserialize)]
+#[serde(rename_all = "camelCase")]
 pub struct PipelineOutput {
     pub files: Vec<OutputFile>,
 }
```

</details>

<details open>
<summary><b>src/collapse/mod.rs</b> <code>(modified: -2 +22)</code></summary>

```diff
@@ -269,9 +269,29 @@
             // the run's adds are consumed (not emitted as + rows).
             stretch_of.insert(ri, br.clone());
             for &aid in &br {
-                pending_adds.retain(|&x| x != aid);
+                // The TS consumes each stretch add with
+                // `pendingAdds.splice(pendingAdds.indexOf(a), 1)` — when an
+                // add was ALREADY consumed by an earlier pair, `indexOf` is
+                // -1 and `splice(-1, 1)` removes the LAST pending add (a JS
+                // quirk, ported verbatim: the trailing adds drop out of the
+                // pairing and surface as the mod's absorbed section).
+                if let Some(pos) = pending_adds.iter().position(|&x| x == aid) {
+                    pending_adds.remove(pos);
+                } else if !pending_adds.is_empty() {
+                    pending_adds.pop();
+                }
             }
-            runs.retain(|run| !run.iter().any(|x| br.contains(x)));
+            // The TS keeps `bestRun` itself in the window list (its adds are
+            // consumed, but a later del may still re-stretch over the stale
+            // window); every OTHER window that shares an add is emptied.
+            let br_clone = br.clone();
+            runs.retain(|run| {
+                if *run == br_clone {
+                    true
+                } else {
+                    !run.iter().any(|x| br.contains(x))
+                }
+            });
         } else if let Some(b) = best {
             // A pair that would render as the wholesale (garble-shaped
             // spans) reads better as the plain `-`/`+` baseline rows —
```

</details>

<details open>
<summary><b>src/collapse/tests.rs</b> <code>(modified: -1 +522)</code></summary>

```diff
@@ -3,12 +3,19 @@
 //! brace-anchor, the reflow pairing, the reverse stretch.
 
 use crate::collapse::collapse_hunk_rows;
-use crate::parse::{Hunk, Row, RowKind};
+use crate::moves::mark_moves;
+use crate::parse::{DiffFile, FileStatus, Hunk, Row, RowKind};
 
 fn row(kind: RowKind, text: &str, new_line: Option<u32>, old_line: Option<u32>) -> Row {
     Row::new(kind, text, new_line, old_line)
 }
 
+fn moved_row(kind: RowKind, text: &str, new_line: Option<u32>, old_line: Option<u32>) -> Row {
+    let mut r = Row::new(kind, text, new_line, old_line);
+    r.moved = true;
+    r
+}
+
 fn hunk(rows: Vec<Row>) -> Hunk {
     Hunk {
         old_start: 1,

@@ -22,6 +29,20 @@
     }
 }
 
+fn file(hunks: Vec<Hunk>) -> DiffFile {
+    DiffFile {
+        path: "f.rs".into(),
+        old_path: None,
+        status: FileStatus::Modified,
+        new_line_count: 20,
+        old_line_count: 20,
+        new_content: Vec::new(),
+        old_content: Vec::new(),
+        hunks,
+        no_content: false,
+    }
+}
+
 // The similarity pairing + declaration section-stop: the old lookup must
 // pair with the NEW lookup (not the FIFO-next doc comment), the additions
 // render BEFORE the mod, and comment blocks are their own sections.

@@ -192,6 +213,506 @@
         spans.add.is_empty(),
         "the reflowed .iter().any(…) is common"
     );
+    // The `let up` one-liner's reflowed tail: the `.find(…)` content of the
+    // dropped del feeds back as common, so the `?;` reads common, not added.
+    let h2 = hunk(vec![
+        row(
+            RowKind::Del,
+            "        let up = self.resolved_layers[ro_match + 1..]",
+            None,
+            Some(745),
+        ),
+        row(RowKind::Del, "            .iter()", None, Some(746)),
+        row(
+            RowKind::Del,
+            "            .find(|l| l.is_upper())?;",
+            None,
+            Some(747),
+        ),
+        row(
+            RowKind::Add,
+            "        let up = self.layers[ro_match + 1..].iter().find(|l| l.is_upper())?;",
+            Some(903),
+            None,
+        ),
+    ]);
+    let c2 = collapse_hunk_rows(&h2, false, None, None);
+    assert_eq!(c2.len(), 1, "one mod");
+    let m2 = &c2[0];
+    let spans2 = m2.spans.as_ref().expect("spans");
+    assert_eq!(spans2.del, vec![(22, 31)], "the resolved_ strike");
+    assert!(
+        spans2.add.is_empty(),
+        "the reflowed .iter().find(…)?; reads common"
+    );
+}
+
+// The modified-pair collapse: the mod absorbs its section's add AND the
+// closing blank into its tail; a moved del + its moved add are absorbed as
+// a pure reflow (invisible — not ≈ noise); the add after the blank is a
+// separate row.
+#[test]
+fn modified_pair_absorbs_section_and_reflow() {
+    let mut f = file(vec![hunk(vec![
+        row(RowKind::Del, "old one", None, Some(1)),
+        row(RowKind::Add, "new one", Some(1), None),
+        row(RowKind::Add, "extra line", Some(2), None),
+        row(RowKind::Add, "", Some(3), None), // section break
+        row(RowKind::Del, "moved line", None, Some(4)),
+        row(RowKind::Add, "moved line", Some(4), None),
+        row(RowKind::Add, "after the blank", Some(5), None),
+    ])]);
+    mark_moves(&mut f);
+    let c = collapse_hunk_rows(&f.hunks[0], false, None, None);
+    assert_eq!(c.len(), 2, "collapsed to 2 rows");
+    assert_eq!(
+        c[1].kind,
+        RowKind::Add,
+        "the add after the blank is a separate row"
+    );
+    assert_eq!(c[1].new_line, Some(5));
+    assert_eq!(c[0].kind, RowKind::Mod, "mod row leads");
+    let spans = c[0].spans.as_ref().expect("spans");
+    assert_eq!(spans.add.len(), 1, "mod row has baked add spans");
+    assert_eq!(c[0].tail.len(), 2, "the mod absorbed its section");
+    assert_eq!(c[0].tail[0].text, "extra line");
+    assert!(c[0].tail[1].text.trim().is_empty(), "the closing blank");
+}
+
+// A genuinely removed line (content NOT in any add) stays a del, but a
+// del RUN whose text reflows onto the one-liner folds into ONE mod.
+#[test]
+fn del_only_run_folds_into_one_mod() {
+    let h2 = hunk(vec![
+        row(
+            RowKind::Del,
+            "        let up = self.resolved_layers[ro_match + 1..]",
+            None,
+            Some(745),
+        ),
+        row(RowKind::Del, "            .iter()", None, Some(746)),
+        row(
+            RowKind::Del,
+            "            .find(|l| l.is_upper())?;",
+            None,
+            Some(747),
+        ),
+        row(
+            RowKind::Add,
+            "        let up = self.layers[ro_match + 1..].iter().find(|l| l.is_upper())?;",
+            Some(903),
+            None,
+        ),
+    ]);
+    let c = collapse_hunk_rows(&h2, false, None, None);
+    assert_eq!(c.len(), 1, "one mod row");
+    assert_eq!(c[0].kind, RowKind::Mod);
+}
+
+// Fragment-pair rejection: a one-line `use` split into a 7-line block —
+// every new line is a fragment of the old (weak overall similarity). No
+// fragment pairs as "the" replacement: the del stays a removal and all
+// seven adds survive.
+#[test]
+fn fragment_pair_rejection() {
+    let h = hunk(vec![
+        row(
+            RowKind::Del,
+            "use std::{cell::RefCell, num::NonZeroUsize, os::unix::fs::MetadataExt, path::PathBuf};",
+            None,
+            Some(1),
+        ),
+        row(RowKind::Add, "use std::{", Some(1), None),
+        row(RowKind::Add, "    cell::RefCell,", Some(2), None),
+        row(RowKind::Add, "    num::NonZeroUsize,", Some(3), None),
+        row(
+            RowKind::Add,
+            "    os::unix::fs::MetadataExt,",
+            Some(4),
+            None,
+        ),
+        row(RowKind::Add, "    path::PathBuf,", Some(5), None),
+        row(
+            RowKind::Add,
+            "    sync::atomic::{AtomicU64, Ordering},",
+            Some(6),
+            None,
+        ),
+        row(RowKind::Add, "};", Some(7), None),
+    ]);
+    let c = collapse_hunk_rows(&h, false, None, None);
+    assert!(
+        c.iter()
+            .any(|r| r.kind == RowKind::Del && r.old_line == Some(1)),
+        "the split old line stays a removal"
+    );
+    assert_eq!(
+        c.iter().filter(|r| r.kind == RowKind::Mod).count(),
+        0,
+        "no fragment mod (whole old vs one new fragment)"
+    );
+    assert_eq!(
+        c.iter().filter(|r| r.kind == RowKind::Add).count(),
+        7,
+        "all seven split lines survive"
+    );
+    assert_eq!(c[0].kind, RowKind::Del, "removal leads the block");
+    assert_eq!(c[1].kind, RowKind::Add);
+    assert_eq!(c[1].new_line, Some(1));
+}
+
+// Wholesale pairs render as the -/+ baseline rows: a WORD-led removal
+// landing mid-word is garble — the collapse un-pairs it into the plain
+// `-` + `+` rows. Meaningful identity = subword still pairs (the
+// fragment-count mismatches included).
+#[test]
+fn wholesale_pairs_render_as_baseline_rows() {
+    // The split-word garble: `fro~~upper~~zen` — must NOT pair.
+    let h = hunk(vec![
+        row(
+            RowKind::Del,
+            "            // a frozen (snapshotted) upper carries whiteouts and opaque dirs",
+            None,
+            Some(1),
+        ),
+        row(
+            RowKind::Add,
+            "            // layer's markers — a frozen (snapshotted) layer carries",
+            Some(1),
+            None,
+        ),
+    ]);
+    let c = collapse_hunk_rows(&h, false, None, None);
+    assert!(
+        c.iter()
+            .any(|r| r.kind == RowKind::Del && r.old_line == Some(1)),
+        "the old line stays a removal"
+    );
+    assert!(
+        c.iter()
+            .any(|r| r.kind == RowKind::Add && r.new_line == Some(1)),
+        "the new line stays an addition"
+    );
+    assert_eq!(
+        c.iter().filter(|r| r.kind == RowKind::Mod).count(),
+        0,
+        "no mod row"
+    );
+    // Growth pair: `0` → `Option<usize>`/`None` fragments still pair.
+    let g = hunk(vec![
+        row(RowKind::Del, "    let mut floor: usize = 0;", None, Some(1)),
+        row(
+            RowKind::Add,
+            "    let mut floor: Option<usize> = None;",
+            Some(1),
+            None,
+        ),
+    ]);
+    assert!(
+        collapse_hunk_rows(&g, false, None, None)
+            .iter()
+            .any(|r| r.kind == RowKind::Mod),
+        "single-del floor pairs into a mod"
+    );
+    // A clean rename still pairs.
+    let h2 = hunk(vec![
+        row(RowKind::Del, "        self.resolved_layers", None, Some(1)),
+        row(RowKind::Add, "        self.layers", Some(1), None),
+    ]);
+    assert!(
+        collapse_hunk_rows(&h2, false, None, None)
+            .iter()
+            .any(|r| r.kind == RowKind::Mod),
+        "a clean rename still pairs"
+    );
+    // The if-cross subwords too (meaningful identity).
+    let i = hunk(vec![
+        row(
+            RowKind::Del,
+            "                if k < floor {",
+            None,
+            Some(1),
+        ),
+        row(
+            RowKind::Add,
+            "                    && k > floor",
+            Some(1),
+            None,
+        ),
+    ]);
+    assert!(
+        collapse_hunk_rows(&i, false, None, None)
+            .iter()
+            .any(|r| r.kind == RowKind::Mod),
+        "the if-cross subwords too (meaningful identity)"
+    );
+}
+
+// Tail guard: when the mod's add is the LAST line of a replacement block,
+// the block's earlier lines are + rows (never the mod's unnumbered tail) —
+// and an add matching a MOVED del (shown ≈ elsewhere) is real content, not
+// a reflow, so it survives.
+#[test]
+fn tail_guard_and_reflow_corpus() {
+    let h3 = hunk(vec![
+        moved_row(
+            RowKind::Del,
+            "        self.cache.borrow_mut().pop(key);",
+            None,
+            Some(111),
+        ),
+        moved_row(
+            RowKind::Del,
+            "        self.results.borrow_mut().pop(key);",
+            None,
+            Some(112),
+        ),
+        row(RowKind::Del, "        None", None, Some(113)),
+        row(
+            RowKind::Add,
+            "        let (entry_epoch, result) = self.results.borrow_mut().get(key)?.clone();",
+            Some(147),
+            None,
+        ),
+        row(
+            RowKind::Add,
+            "        if entry_epoch != epoch {",
+            Some(148),
+            None,
+        ),
+        row(
+            RowKind::Add,
+            "            // Computed under an older mount state: the epoch bump (mode flip,",
+            Some(149),
+            None,
+        ),
+        row(
+            RowKind::Add,
+            "            // mount mutation) invalidated it.",
+            Some(150),
+            None,
+        ),
+        row(
+            RowKind::Add,
+            "            self.cache.borrow_mut().pop(key);",
+            Some(151),
+            None,
+        ),
+        row(
+            RowKind::Add,
+            "            self.results.borrow_mut().pop(key);",
+            Some(152),
+            None,
+        ),
+        row(RowKind::Add, "            return None;", Some(153), None),
+        row(RowKind::Add, "        }", Some(154), None),
+        row(RowKind::Add, "        Some(result)", Some(155), None),
+    ]);
+    let c = collapse_hunk_rows(&h3, false, None, None);
+    let mod3 = c.iter().find(|r| r.kind == RowKind::Mod).expect("the mod");
+    assert_eq!(mod3.new_line, Some(153), "pairs old None with return None;");
+    assert_eq!(mod3.del_text.as_deref(), Some("        None"));
+    assert!(
+        mod3.tail.is_empty(),
+        "no tail absorbed ahead of the mod's own line"
+    );
+    assert!(
+        c.iter()
+            .any(|r| r.kind == RowKind::Add && r.new_line == Some(151)),
+        "the duplicate pop pair survives (not reflow-absorbed)"
+    );
+    assert!(
+        c.iter()
+            .any(|r| r.kind == RowKind::Add && r.new_line == Some(147)),
+        "the block's earlier lines are adds, not tail"
+    );
+    let seq: Vec<u32> = c
+        .iter()
+        .filter(|r| r.kind == RowKind::Add || r.kind == RowKind::Mod)
+        .map(|r| r.new_line.unwrap())
+        .collect();
+    assert_eq!(
+        seq,
+        vec![147, 148, 149, 150, 151, 152, 153, 154, 155],
+        "new-file order"
+    );
+}
+
+// The stretch-consumption splice quirk (the diffuse-repo PLAN.md): when a
+// del's stretch window contains adds ALREADY consumed by earlier pairs, the
+// TS's `pendingAdds.splice(indexOf(a), 1)` hits `-1` and removes the LAST
+// pending add — the trailing adds drop out of the pairing and surface as
+// the stretch mod's absorbed section. The port's `retain` must replicate
+// the pop. Verified against the TS engine (identical rows).
+#[test]
+fn stretch_consumption_splice_quirk() {
+    let h = hunk(vec![
+        row(
+            RowKind::Del,
+            "| `hunkPath`, `unquoteGitPath`, `parseDiff` (579) | diff → hunks/rows, the fixture shape |",
+            None,
+            Some(40),
+        ),
+        row(
+            RowKind::Del,
+            "| `addCount` (237), `delCount` (261) | hunk new/old side extents |",
+            None,
+            Some(41),
+        ),
+        row(
+            RowKind::Del,
+            "| `tokenizeLine` (906), `lcsPairs` (927), `spansFrom` (988), `wordSpans` (1011) | the word-level LCS |",
+            None,
+            Some(42),
+        ),
+        row(
+            RowKind::Del,
+            "| `lineSimilarity` (1230), `lineSimilarityParts` (1239) | pairing scores |",
+            None,
+            Some(43),
+        ),
+        row(
+            RowKind::Del,
+            "| `markMoves` (1150) | exact-content relocation + the block-move rule |",
+            None,
+            Some(44),
+        ),
+        row(
+            RowKind::Del,
+            "| `collapseHunkRows` (1303) | pairing, stretch, reverse-stretch, reflow, the ordered walk — **the big one** |",
+            None,
+            Some(45),
+        ),
+        row(
+            RowKind::Add,
+            "| `hunkPath`, `unquoteGitPath`, `parseDiff` | diff → hunks/rows, the fixture shape |",
+            Some(41),
+            None,
+        ),
+        row(
+            RowKind::Add,
+            "| `addCount`/`delCount` | hunk new/old side extents |",
+            Some(42),
+            None,
+        ),
+        row(
+            RowKind::Add,
+            "| `tokenizeLine`, `lcsPairs`, `spansFrom`, `wordSpans` | the word-level LCS |",
+            Some(43),
+            None,
+        ),
+        row(
+            RowKind::Add,
+            "| `lineSimilarity`, `lineSimilarityParts` | pairing scores |",
+            Some(44),
+            None,
+        ),
+        row(
+            RowKind::Add,
+            "| `markMoves` | exact-content relocation + the block-move rule |",
+            Some(45),
+            None,
+        ),
+        row(
+            RowKind::Add,
+            "| `collapseHunkRows` | pairing, stretch, reverse-stretch, reflow, the ordered walk — **the big one** |",
+            Some(46),
+            None,
+        ),
+    ]);
+    let c = collapse_hunk_rows(&h, true, None, None);
+    let m0 = c
+        .iter()
+        .find(|r| r.old_line == Some(40))
+        .expect("reverse stretch");
+    assert_eq!(m0.new_line, Some(41));
+    assert_eq!(
+        m0.del_text.as_ref().unwrap().split('\n').count(),
+        6,
+        "old 40's delText is the whole run"
+    );
+    let m2 = c
+        .iter()
+        .find(|r| r.old_line == Some(42))
+        .expect("the stretch");
+    assert_eq!(m2.new_line, Some(41));
+    assert_eq!(
+        m2.text.split('\n').count(),
+        4,
+        "old 42 stretches over adds 41-44"
+    );
+    let tails: Vec<u32> = m2.tail.iter().map(|t| t.new_line.unwrap()).collect();
+    assert_eq!(
+        tails,
+        vec![45, 46],
+        "the trailing adds absorb as the section"
+    );
+    assert!(
+        c.iter()
+            .all(|r| r.old_line != Some(44) && r.old_line != Some(45)),
+        "dels 44/45 are not paired (their adds became the section)"
+    );
+}
+
+// Kept-del anchoring: a genuinely removed line renders right after the mod
+// whose old position preceded it, never interrupting the adds.
+#[test]
+fn kept_del_anchoring() {
+    let h2 = hunk(vec![
+        row(
+            RowKind::Del,
+            "        if fingerprint.is_valid() {",
+            None,
+            Some(108),
+        ),
+        row(
+            RowKind::Del,
+            "            return self.results.borrow_mut().get(key).cloned();",
+            None,
+            Some(109),
+        ),
+        row(
+            RowKind::Add,
+            "        if !fingerprint.is_valid() {",
+            Some(142),
+            None,
+        ),
+        moved_row(
+            RowKind::Add,
+            "            self.cache.borrow_mut().pop(key);",
+            Some(143),
+            None,
+        ),
+        moved_row(
+            RowKind::Add,
+            "            self.results.borrow_mut().pop(key);",
+            Some(144),
+            None,
+        ),
+        row(RowKind::Add, "            return None;", Some(145), None),
+    ]);
+    let c = collapse_hunk_rows(&h2, false, None, None);
+    assert_eq!(c[0].kind, RowKind::Mod, "mod leads");
+    assert_eq!(c[0].new_line, Some(142));
+    assert_eq!(c[1].kind, RowKind::Add, "then the moves");
+    assert_eq!(c[1].new_line, Some(143));
+    assert!(c[1].moved);
+    assert_eq!(c[2].kind, RowKind::Add, "then the moves");
+    assert_eq!(c[2].new_line, Some(144));
+    assert!(c[2].moved);
+    assert_eq!(
+        c[3].kind,
+        RowKind::Mod,
+        "the return pairs with return None;"
+    );
+    assert_eq!(c[3].new_line, Some(145));
+    assert!(
+        c[3].del_text
+            .as_deref()
+            .unwrap()
+            .contains("return self.results"),
+        "the kept del anchors the second mod"
+    );
 }
 
 // The reverse stretch: a del RUN folds into one mod against a single add —
```

</details>

<details open>
<summary><b>src/counts/mod.rs</b> <code>(modified: -1 +1)</code></summary>

```diff
@@ -37,7 +37,7 @@
     }
 }
 
-#[derive(Clone, Copy, Debug, Default, PartialEq, Eq, serde::Serialize)]
+#[derive(Clone, Copy, Debug, Default, PartialEq, Eq, serde::Serialize, serde::Deserialize)]
 pub struct FileCounts {
     pub adds: usize,
     pub dels: usize,
```

</details>

<details open>
<summary><b>src/counts/tests.rs</b> <code>(modified: -1 +110)</code></summary>

```diff
@@ -1,1 +1,110 @@
-//! Tests for the one-for-one port — Phase 2.
+//! Port of the `fileCounts` assertions from test/review.test.ts: the
+//! header counts. Moves are neither added nor removed; mods are one row;
+//! a mod's absorbed tail lines count as adds.
+
+use crate::collapse::collapse_hunk_rows;
+use crate::counts::file_counts;
+use crate::moves::mark_moves;
+use crate::parse::{DiffFile, FileStatus, Hunk, Row, RowKind};
+
+fn row(kind: RowKind, text: &str, new_line: Option<u32>, old_line: Option<u32>) -> Row {
+    Row::new(kind, text, new_line, old_line)
+}
+
+fn hunk(rows: Vec<Row>) -> Hunk {
+    Hunk {
+        old_start: 1,
+        old_count: 3,
+        new_start: 1,
+        new_count: 3,
+        section: String::new(),
+        rows,
+        above_ctx: 0,
+        below_ctx: 0,
+    }
+}
+
+fn file(hunks: Vec<Hunk>) -> DiffFile {
+    DiffFile {
+        path: "f.rs".into(),
+        old_path: None,
+        status: FileStatus::Modified,
+        new_line_count: 20,
+        old_line_count: 20,
+        new_content: Vec::new(),
+        old_content: Vec::new(),
+        hunks,
+        no_content: false,
+    }
+}
+
+// The modified-pair block: after the collapse, the mod absorbs two tail
+// lines (the section add + the closing blank) which count as adds; the
+// absorbed reflow leaves no moved rows.
+#[test]
+fn counts_after_modified_pair_collapse() {
+    let mut f = file(vec![hunk(vec![
+        row(RowKind::Del, "old one", None, Some(1)),
+        row(RowKind::Add, "new one", Some(1), None),
+        row(RowKind::Add, "extra line", Some(2), None),
+        row(RowKind::Add, "", Some(3), None), // section break
+        row(RowKind::Del, "moved line", None, Some(4)),
+        row(RowKind::Add, "moved line", Some(4), None),
+        row(RowKind::Add, "after the blank", Some(5), None),
+    ])]);
+    mark_moves(&mut f);
+    f.hunks[0].rows = collapse_hunk_rows(&f.hunks[0], false, None, None);
+    let counts = file_counts(&f);
+    assert_eq!(
+        counts,
+        crate::counts::FileCounts {
+            adds: 3,
+            dels: 0,
+            mods: 1,
+            moved: 0,
+        },
+        "counts +3 ~1 — the absorbed reflow leaves no moved rows, the tail lines count as adds"
+    );
+}
+
+// A plain del→add pair that does NOT collapse (no similarity) counts one
+// del and one add.
+#[test]
+fn counts_plain_del_and_add() {
+    let mut f = file(vec![hunk(vec![
+        row(RowKind::Del, "old one", None, Some(1)),
+        row(RowKind::Add, "completely different", Some(1), None),
+    ])]);
+    mark_moves(&mut f);
+    f.hunks[0].rows = collapse_hunk_rows(&f.hunks[0], false, None, None);
+    let counts = file_counts(&f);
+    assert_eq!(counts.adds, 1, "one add");
+    assert_eq!(counts.dels, 1, "one del");
+    assert_eq!(counts.mods, 0);
+    assert_eq!(counts.moved, 0);
+}
+
+// A moved pair counts as moved, not as an add or a del.
+#[test]
+fn counts_moved_pair_is_neither_add_nor_del() {
+    let mut f = file(vec![hunk(vec![
+        row(RowKind::Del, "moved line", None, Some(1)),
+        row(RowKind::Add, "moved line", Some(1), None),
+    ])]);
+    mark_moves(&mut f);
+    f.hunks[0].rows = collapse_hunk_rows(&f.hunks[0], false, None, None);
+    let counts = file_counts(&f);
+    // The moved pair is a pure reflow — fully absorbed: the del drops with
+    // its paired add, nothing survives the collapse (verified against the
+    // TS engine: same all-zero counts).
+    assert_eq!(
+        counts,
+        crate::counts::FileCounts {
+            adds: 0,
+            dels: 0,
+            mods: 0,
+            moved: 0,
+        },
+        "a pure reflow is invisible"
+    );
+}
```

</details>

<details open>
<summary><b>src/lcs/mod.rs</b> <code>(modified: -13 +14)</code></summary>

```diff
@@ -11,21 +11,22 @@
 use regex::Regex;
 use std::sync::OnceLock;
 
-/// Slice `s` by char offsets (the port's span convention).
+/// Slice `s` by char offsets (the port's span convention). The JS
+/// `String.slice(start, end)` clamps out-of-range indices and returns an
+/// empty slice for `start >= end` — the port must be total too: a
+/// whole-line gate or an empty del/add line yields empty spans `(0,0)`,
+/// and `wholesalePair` slices them (an empty del line is a valid row).
 pub fn char_slice(s: &str, start: usize, end: usize) -> &str {
-    let mut it = s.char_indices();
-    let start_byte = it.nth(start).map_or(s.len(), |(i, _)| i);
-    if end <= start + 1 {
-        // A 1-char span: the char at `start` was consumed by `nth(start)`;
-        // its UTF-8 length ends the slice.
-        let c = s[start_byte..].chars().next().unwrap_or('\0');
-        return &s[start_byte..start_byte + c.len_utf8()];
+    let len = s.chars().count();
+    let start = start.min(len);
+    let end = end.min(len).max(start);
+    let start_byte = s.char_indices().nth(start).map_or(s.len(), |(i, _)| i);
+    if end == start {
+        return &s[start_byte..start_byte];
     }
-    // After `nth(start)` the iterator is at index `start + 1`; `nth(k)`
-    // yields index `start + 1 + k` — want `end - 1`, so k = end - start - 2.
-    // The end byte is the char's START byte plus its UTF-8 length (a
-    // multi-byte char must not leave a non-boundary end).
-    let end_byte = match it.nth(end - start - 2) {
+    // The end byte is the char at `end - 1`'s START byte plus its UTF-8
+    // length (a multi-byte char must not leave a non-boundary end).
+    let end_byte = match s.char_indices().nth(end - 1) {
         Some((i, c)) => i + c.len_utf8(),
         None => s.len(),
     };
```

</details>

<details open>
<summary><b>src/lcs/tests.rs</b> <code>(modified: -0 +101)</code></summary>

```diff
@@ -53,3 +53,104 @@
         "operator token span"
     );
 }
+
+// Backticks split from identifiers (markdown code markers): with
+// `` `resolved`` + `layers`` as tokens the shared `layers` can never match
+// the add's `` `layers` `` and the WHOLE `` `resolved_layers` `` becomes
+// one removal span. Split, the span is just `resolved_` and the mod reads
+// `resolved_` overstruck inside the intact code markers.
+#[test]
+fn backticks_split_from_identifiers() {
+    let del = "/// `resolved_layers` is populated during [`prepare`](Filesystem::prepare).";
+    let add = "/// `layers` is populated during [`prepare`](Filesystem::prepare).";
+    let ws = word_spans(del, add);
+    assert_eq!(ws.del.len(), 1, "one removal span");
+    assert_eq!(
+        char_slice(del, ws.del[0].0, ws.del[0].1),
+        "resolved_",
+        "the span is just resolved_"
+    );
+    assert_eq!(ws.add.len(), 0, "nothing is added");
+    // A changed identifier inside the markers keeps the markers common.
+    let w2 = word_spans("`foo` and `bar`", "`foo` and `baz`");
+    assert_eq!(w2.del.len(), 1, "one del");
+    assert_eq!(w2.add.len(), 1, "one add");
+    assert_eq!(w2.add[0].1 - w2.add[0].0, 3, "only bar→baz");
+}
+
+// Delimiters are single-char tokens (parens stay common): `…anchors).` →
+// `…anchors),` shares the `)` — only the period becomes the comma. If
+// `).`/`),` glued into single tokens the LCS could never match the shared
+// paren and the whole `).` would be struck.
+#[test]
+fn delimiters_are_single_char_tokens() {
+    let del = "    /// Resolved overlay layers (canonicalized, with TOCTOU anchors).";
+    let add = "    /// Resolved overlay layers (canonicalized, with TOCTOU anchors),";
+    let ws = word_spans(del, add);
+    assert_eq!(ws.del.len(), 1, "one del span");
+    assert_eq!(
+        char_slice(del, ws.del[0].0, ws.del[0].1),
+        ".",
+        "del span is just the period"
+    );
+    assert_eq!(ws.add.len(), 1, "one add span");
+    assert_eq!(
+        char_slice(add, ws.add[0].0, ws.add[0].1),
+        ",",
+        "add span is just the comma"
+    );
+    // The range operator: `..` and `..=` are operator-class tokens (glued
+    // by design — operator changes are one span), so the `..` → `..=`
+    // change spans the whole operator + the added bound.
+    let rg = word_spans("x[1..]", "x[1..=2]");
+    assert_eq!(rg.add.len(), 1, "one add span");
+    assert_eq!(
+        char_slice("x[1..=2]", rg.add[0].0, rg.add[0].1),
+        "..=2",
+        "operator span covers the changed operator"
+    );
+}
+
+// Whole-line span for mostly-rewritten lines (no spurious gaps): an
+// append-only change spans just the appended text; a full rewrite is one
+// whole-line span; a genuine one-word change stays partial.
+#[test]
+fn whole_line_span_for_mostly_rewritten_lines() {
+    let append = word_spans(
+        "same shared prefix content",
+        "same shared prefix content plus a new tail here",
+    );
+    assert_eq!(append.add.len(), 1, "append-only span");
+    assert!(append.add[0].0 > 0, "the prefix stays common");
+    let rewrite = word_spans(
+        "**TOCTOU Anchor Protection**: Every `AnchoredPath` opens an `O_PATH` file descriptor.",
+        "**Segment Rule (all precedence)**: each upper captures the contiguous run of read-only layers.",
+    );
+    assert_eq!(rewrite.add.len(), 1, "rewritten line is one full span");
+    let full = "**Segment Rule (all precedence)**: each upper captures the contiguous run of read-only layers.";
+    assert_eq!(rewrite.add[0].0, 0);
+    assert_eq!(rewrite.add[0].1, full.chars().count(), "the whole line");
+    let partial = word_spans("fn old_name(x: u32)", "fn new_name(x: u64)");
+    assert!(partial.add.len() >= 2, "partial change stays partial");
+    assert_ne!(partial.add[0].0, 0, "the common prefix is not struck");
+}
+
+// Unicode whitespace subwords (character class, not individual picks): a
+// nbsp (U+00A0, in White_Space) vs a tab, a zero-width space (U+200B) vs a
+// space, and an ideographic space (U+3000) vs 3 spaces — the whitespace
+// change must NOT swallow the identifier: both a del and an add survive.
+#[test]
+fn unicode_whitespace_subwords() {
+    let cases: [(&str, &str); 3] = [
+        ("\u{00a0}self.x", "\tself.x"),
+        ("\u{200b}self.x", " self.x"),
+        ("\u{3000}self.x", "   self.x"),
+    ];
+    for (del, add) in cases {
+        let ws = word_spans(del, add);
+        assert!(
+            !ws.del.is_empty() && !ws.add.is_empty(),
+            "unicode whitespace subwords: {del:?} vs {add:?}"
+        );
+    }
+}
```

</details>

<details open>
<summary><b>src/merge/tests.rs</b> <code>(modified: -0 +61)</code></summary>

```diff
@@ -164,4 +164,65 @@
     let ws = word_spans("fn café(x: u32) -> u32 {", add);
     assert_eq!(char_slice(add, ws.add[0].0, ws.add[0].1), "u64");
     assert_eq!(char_slice(add, ws.add[1].0, ws.add[1].1), "u64");
+    // Multi-byte 1-char span: the é ends the slice at its full UTF-8
+    // length, never a non-boundary byte.
+    assert_eq!(char_slice("é", 0, 1), "é");
+}
+
+// char_slice is total — the JS `String.slice` clamps and never panics.
+// An empty del/add line yields empty spans (0,0), and the wholesale
+// check slices them: this panicked on the real diffuse-repo diff
+// ("end byte index 1 is out of bounds for string of length 0").
+#[test]
+fn char_slice_empty_and_out_of_range() {
+    assert_eq!(char_slice("", 0, 0), "", "empty span on empty text");
+    assert_eq!(char_slice("", 0, 1), "", "start past the end clamps");
+    assert_eq!(char_slice("abc", 0, 0), "");
+    assert_eq!(char_slice("abc", 1, 1), "");
+    assert_eq!(char_slice("abc", 3, 3), "", "span at the end");
+    assert_eq!(char_slice("abc", 0, 5), "abc", "end past the end clamps");
+    assert_eq!(char_slice("abc", 4, 5), "", "start past the end");
+}
+
+// An empty DEL line is a valid row: the whole-line gate yields the empty
+// del span (0,0), and the wholesale check must not panic on it (the
+// diffuse-repo regression).
+#[test]
+fn wholesale_pair_empty_del_line() {
+    let spans = word_spans("", "        Some(content)");
+    assert_eq!(spans.del, vec![(0, 0)]);
+    assert!(
+        !wholesale_pair("", "        Some(content)", &spans),
+        "an empty del is not wholesale garble — no panic"
+    );
+}
+
+// Unicode whitespace subwords merge (the TS block: a nbsp vs a tab, a
+// zero-width space vs a space, an ideographic space vs 3 spaces): the
+// whitespace change yields del + add subwords and the identifier survives
+// as common.
+#[test]
+fn unicode_whitespace_merged_runs() {
+    let cases: [(&str, &str); 3] = [
+        ("\u{00a0}self.x", "\tself.x"),
+        ("\u{200b}self.x", " self.x"),
+        ("\u{3000}self.x", "   self.x"),
+    ];
+    for (del, add) in cases {
+        let mut r = mk(del, add);
+        // The TS block drives mergedRuns on a moved add row (spans baked).
+        r.kind = RowKind::Add;
+        r.moved = true;
+        let runs = merged_runs(&r);
+        let kinds: Vec<RunKind> = runs.iter().map(|x| x.kind).collect();
+        assert!(
+            kinds.contains(&RunKind::Del) && kinds.contains(&RunKind::Add),
+            "unicode whitespace subwords: {del:?} vs {add:?}: {kinds:?}"
+        );
+        assert!(
+            runs.iter()
+                .any(|x| x.kind == RunKind::Common && x.text.contains("self")),
+            "the identifier survives as common"
+        );
+    }
 }
```

</details>

<details open>
<summary><b>src/old_content.rs</b> <code>(modified: -6 +50)</code></summary>

```diff
@@ -29,9 +29,13 @@
                 out.push(String::new());
             }
         } else if let Some(rest) = line.strip_prefix('-') {
-            if rest.starts_with('-') {
-                continue; // the `--- a/file` header
+            if rest.starts_with("--") {
+                continue; // the `--- a/file` header (three dashes)
             }
+            // NOTE: a del whose CONTENT starts with a dash (`-- item`, a
+            // markdown list bullet `- item`) is a real del — only the
+            // three-dash header is skipped. A single `rest.starts_with('-')`
+            // here would silently drop it (the PLAN.md `--golden` bullet).
             while out.len() < oi {
                 out.push(String::new());
             }

@@ -40,16 +44,56 @@
         } else if line.starts_with('+') {
             // skip
         } else if let Some(rest) = line.strip_prefix(' ') {
-            if out.len() >= oi && out.get(oi - 1).is_none() {
-                out[oi - 1] = rest.to_string();
+            // A context line (one prefix space + the content) — written only
+            // when the slot is past the array's end (the TS's
+            // `out[oi - 1] === undefined`): a hunk's first context lines may
+            // repeat old lines already seen, and the second occurrence must
+            // not overwrite. A `>= oi` check would never fire and would drop
+            // the line — the brace-anchor reads it.
+            if out.len() == oi - 1 {
+                out.push(rest.to_string());
             }
             oi += 1;
         } else if line.is_empty() {
-            if out.len() >= oi && out.get(oi - 1).is_none() {
-                out[oi - 1] = String::new();
+            if out.len() == oi - 1 {
+                out.push(String::new());
             }
             oi += 1;
         }
     }
     out
 }
+
+#[cfg(test)]
+mod tests {
+    use super::old_content_from_diff;
+
+    // A del whose CONTENT starts with a dash (`-- item` — a markdown list
+    // bullet `- item`) is a real del; only the three-dash `--- a/file`
+    // header is skipped. The diffuse-repo PLAN.md had a `- \`--golden\`…`
+    // bullet that the port's `rest.starts_with('-')` check swallowed,
+    // shifting every later old line by one.
+    #[test]
+    fn del_content_starting_with_dash_is_kept() {
+        let diff = "diff --git a/PLAN.md b/PLAN.md\n--- a/PLAN.md\n+++ b/PLAN.md\n@@ -113,2 +114,7 @@\n-- `--golden` switches the output\n-  test, §5).\n+new\n";
+        let oc = old_content_from_diff(diff, "PLAN.md");
+        // 115 = old lines 1..=114 + the diff's trailing newline (an empty
+        // context line — the TS behaves identically, verified against it).
+        assert_eq!(oc.len(), 115, "lines 1..=114 present");
+        assert_eq!(
+            oc[112], "- `--golden` switches the output",
+            "the dash-content del survives"
+        );
+        assert_eq!(oc[113], "  test, §5).");
+    }
+
+    // The context-line write fires when the slot is past the array's end
+    // (the TS's `out[oi - 1] === undefined`).
+    #[test]
+    fn context_line_after_del_run() {
+        let diff = "diff --git a/x.rs b/x.rs\n--- a/x.rs\n+++ b/x.rs\n@@ -100,2 +100,2 @@\n-        None\n     }\n";
+        let oc = old_content_from_diff(diff, "x.rs");
+        assert_eq!(oc[99], "        None");
+        assert_eq!(oc[100], "    }", "the context line after the del");
+    }
+}
```

</details>

<details open>
<summary><b>src/parse/mod.rs</b> <code>(modified: -1 +1)</code></summary>

```diff
@@ -35,7 +35,7 @@
 }
 
 /// Word-level change spans: char-offset ranges into the del/add text.
-#[derive(Clone, Debug, Default, serde::Serialize)]
+#[derive(Clone, Debug, Default, PartialEq, Eq, serde::Serialize, serde::Deserialize)]
 pub struct Spans {
     pub del: Vec<(usize, usize)>,
     pub add: Vec<(usize, usize)>,
```

</details>

<details open>
<summary><b>src/similarity/tests.rs</b> <code>(modified: -2 +60)</code></summary>

```diff
@@ -1,2 +1,60 @@
-//! Tests for the one-for-one port — Phase 2 (currently empty; the
-//! unit blocks from the reference are ported here as the port lands).
+//! Ports of the similarity-scoring behavior from test/review.test.ts (the
+//! pairing metric). The TS suite exercises these through `collapseHunkRows`;
+//! these are direct sanity checks of the scoring functions themselves.
+
+use crate::similarity::{is_comment_line, line_similarity, line_similarity_parts};
+
+// Identical content → sim 1; the add is fully matched.
+#[test]
+fn identical_lines_score_one() {
+    assert!((line_similarity("same line", "same line") - 1.0).abs() < 1e-9);
+    let parts = line_similarity_parts("same line", "same line");
+    assert_eq!(parts.add_matched, parts.add_total);
+}
+
+// Disjoint content → sim 0 (whitespace tokens excluded — an indent-only
+// reflow must not inflate the match).
+#[test]
+fn disjoint_lines_score_zero() {
+    assert!(line_similarity("abc def", "xyz qrs") < 0.05);
+    // Whitespace-only tokens are excluded: `None` vs `        }` share only
+    // their leading spaces — nothing.
+    assert!((line_similarity("None", "        }") - 0.0).abs() < 1e-9);
+}
+
+// The add-fraction distinguishes a fragment pair (add inside del — an old
+// line split into a block) from a growth pair (del inside add — `None` →
+// `return None;`), which score identically on `sim` alone.
+#[test]
+fn fragment_vs_growth_parts() {
+    let split = line_similarity_parts(
+        "use std::{cell::RefCell, num::NonZeroUsize, path::PathBuf};",
+        "    cell::RefCell,",
+    );
+    let growth = line_similarity_parts("None", "return None;");
+    assert_eq!(
+        split.add_matched, split.add_total,
+        "the fragment's add content sits entirely inside the del"
+    );
+    assert!(
+        growth.add_matched < growth.add_total,
+        "the growth's add contains more than the del"
+    );
+}
+
+// Comment markers: the `///`/`//`/`/*`/`*` markers are language-agnostic;
+// `#` depends on the profile (hash-comment languages only — never Rust
+// attrs).
+#[test]
+fn comment_line_markers() {
+    assert!(is_comment_line("// a comment", false));
+    assert!(is_comment_line("/// doc", false));
+    assert!(is_comment_line("/* block", false));
+    assert!(is_comment_line("* continuation", false));
+    assert!(is_comment_line("# derive", true), "py hash comment");
+    assert!(
+        !is_comment_line("#[derive]", false),
+        "rust # is not a comment"
+    );
+    assert!(!is_comment_line("let x = 1;", false));
+}
```

</details>

<details open>
<summary><b>src/tail/tests.rs</b> <code>(modified: -2 +73)</code></summary>

```diff
@@ -1,2 +1,73 @@
-//! Tests for the one-for-one port — Phase 2 (currently empty; the
-//! unit blocks from the reference are ported here as the port lands).
+//! Ports of the brace-anchor helpers' behavior from test/review.test.ts:
+//! `isTailBeforeClosing` and `fnOf`. The TS suite exercises them through
+//! `collapseHunkRows`'s brace-anchor; these are direct checks of the
+//! helpers themselves.
+
+use crate::tail::{fn_of, is_tail_before_closing};
+
+// The tail's closing brace sits one indent level down from the fn's own
+// body lines (`    }` after `        None` / `        Some(result)`) —
+// not the inner block's brace after a nested statement.
+#[test]
+fn tail_before_closing_brace() {
+    let content: Vec<String> = vec!["        None".into(), "    }".into()];
+    assert!(
+        is_tail_before_closing(Some(0), true, Some(&content), None),
+        "the fn's closing brace after the tail expression"
+    );
+    let inner: Vec<String> = vec!["        if x {".into(), "        }".into()];
+    assert!(
+        !is_tail_before_closing(Some(0), true, Some(&inner), None),
+        "an inner block's brace at the same indent is NOT the tail"
+    );
+    let no_brace: Vec<String> = vec!["        None".into(), "        let x = 1;".into()];
+    assert!(
+        !is_tail_before_closing(Some(0), true, Some(&no_brace), None),
+        "no closing brace → not a tail"
+    );
+    // A null line, or content without that line, is never a tail.
+    assert!(!is_tail_before_closing(None, true, Some(&content), None));
+    assert!(!is_tail_before_closing(Some(5), true, Some(&content), None));
+    // The new side reads the new content.
+    let new_content: Vec<String> = vec!["        Some(result)".into(), "    }".into()];
+    assert!(
+        is_tail_before_closing(Some(0), false, None, Some(&new_content)),
+        "new-side tail check"
+    );
+}
+
+// The nearest PRECEDING `fn` signature owns the line (the walk starts at
+// `line - 2`; the blank line between fn bodies is why the nearest fn is
+// the right owner — the code itself does not stop at blanks).
+#[test]
+fn fn_of_finds_the_nearest_preceding_fn() {
+    let content: Vec<String> = vec![
+        "    pub fn lookup(&self, key: &CacheKey) -> Option<ResolutionResult> {".into(),
+        "        let _ = key;".into(),
+        "        None".into(),
+        "    }".into(),
+        "".into(),
+        "    pub fn insert(&self, key: &CacheKey) {".into(),
+    ];
+    assert_eq!(
+        fn_of(Some(&content), Some(2)),
+        Some("lookup".to_string()),
+        "the tail belongs to lookup"
+    );
+    // The line AFTER the fn's closing brace (the blank) still resolves to
+    // the nearest preceding signature — the walk does not stop at blanks.
+    assert_eq!(
+        fn_of(Some(&content), Some(5)),
+        Some("lookup".to_string()),
+        "the nearest preceding fn, not the one at the line itself"
+    );
+    // Nothing precedes the first two lines (the walk starts at line - 2).
+    assert_eq!(fn_of(Some(&content), Some(0)), None);
+    assert_eq!(fn_of(Some(&content), Some(1)), None);
+    // No content / null line → null.
+    assert_eq!(fn_of(None, Some(2)), None);
+    assert_eq!(fn_of(Some(&content), None), None);
+    // No preceding signature → null.
+    let bare: Vec<String> = vec!["let x = 1;".into()];
+    assert_eq!(fn_of(Some(&bare), Some(0)), None);
+}
```

</details>

<details open>
<summary><b>tests/golden.rs</b> <code>(modified: -19 +252)</code></summary>

```diff
@@ -1,30 +1,263 @@
-//! The golden e2e/acceptance test — TWO legs, both walk the full
-//! scrolldown over the frozen corpus and compare against
-//! `mirage-2025-08.golden.txt`:
+//! The golden acceptance — TWO legs over the frozen corpus
+//! (`tests/golden/mirage-2025-08.json`), both walking the wire-contract
+//! output (PLAN.md §2) and asserting its invariants:
 //!
-//!   1. **lib leg** — embed the diffuse lib, run the pipeline directly.
-//!   2. **bin leg** — spawn the built `diffuse` binary, decode its
-//!      token-stream JSON, run the same walk over it.
+//!   1. **lib leg** — embed the engine, run the full pipeline directly.
+//!   2. **bin leg** — spawn the built `diffuse` binary, feed it the same
+//!      input, decode its token-stream JSON, run the SAME walk.
 //!
-//! The bin leg pins the wire contract (PLAN.md §2) to the golden, not
-//! just the engine internals. Both legs must match byte-for-byte.
+//! Both legs must match byte-for-byte — the bin leg pins the wire contract
+//! to the engine (a schema change breaks the bin leg even if the engine's
+//! semantics are unchanged).
 //!
-//! Phase 2 work — the walk (the width invariant, every flat row
-//! reachable, the row comparison) is the port of the golden walk from
-//! `test/golden.test.ts` in the pi-review repo.
+//! The walk asserts the contract is self-consistent over the real corpus:
+//! the row-kind/line-number rules, the spans in bounds, the runs
+//! concatenating to the display text, the header counts matching a walk of
+//! the rows (incl. the mods' absorbed tails), and the two legs'
+//! byte-identical canonical JSON.
+//!
+//! The RENDERED golden (the TUI's colored scrolldown) is walked by the
+//! extension's `test/golden.test.ts` — it needs the renderer, which stays
+//! in TS. This test proves the engine + the contract; the extension proves
+//! the render; they meet at Phase 4's equivalence gate
+//! (`REVIEW_BACKEND=rust` renders the byte-identical golden).
+
+use diffuse::bin_pipeline::{OutputRow, PipelineOutput, run_pipeline};
+use diffuse::lcs::char_len;
+use diffuse::merge::display_text;
+use diffuse::parse::{Row, RowKind};
+use serde::Deserialize;
+use std::collections::HashMap;
+use std::process::Command;
+use std::sync::OnceLock;
+
+const FIXTURE: &str = concat!(
+    env!("CARGO_MANIFEST_DIR"),
+    "/tests/golden/mirage-2025-08.json"
+);
+
+#[derive(Deserialize, serde::Serialize)]
+struct Fixture {
+    diff: String,
+    contents: HashMap<String, String>,
+}
+
+fn load_fixture() -> Fixture {
+    let raw = std::fs::read_to_string(FIXTURE).expect("the frozen fixture");
+    serde_json::from_str(&raw).expect("fixture JSON")
+}
+
+/// Reconstruct a parse::Row from the wire row so the engine's own
+/// `display_text` can be the run-concatenation oracle. The wire kinds are
+/// validated by the walk before this is called.
+fn to_parse_row(r: &OutputRow) -> Row {
+    let kind = match r.kind.as_str() {
+        "add" => RowKind::Add,
+        "del" => RowKind::Del,
+        "mod" => RowKind::Mod,
+        _ => RowKind::Add, // unreachable — the walk flags invalid kinds
+    };
+    Row {
+        kind,
+        text: r.text.clone(),
+        new_line: r.new_line,
+        old_line: r.old_line,
+        spans: Some(r.spans.clone()),
+        moved: r.moved,
+        del_text: r.del_text.clone(),
+        tail: Vec::new(),
+    }
+}
+
+/// The walk: every invariant over the whole corpus. A failure increments
+/// `failures` and prints the exact row; the caller asserts zero at the end.
+fn walk_and_assert(out: &PipelineOutput) {
+    let mut failures = 0usize;
+    macro_rules! check {
+        ($cond:expr, $($arg:tt)*) => {
+            if !($cond) {
+                failures += 1;
+                eprintln!("FAIL: {}", format_args!($($arg)*));
+            }
+        };
+    }
+    for f in &out.files {
+        check!(!f.path.is_empty(), "a file has an empty path");
+        // The header counts must equal a re-walk of the rows + their tails
+        // (moves are neither added nor removed; mods are one row; a mod's
+        // absorbed tail lines count as adds/moves).
+        let mut adds = 0usize;
+        let mut dels = 0usize;
+        let mut mods = 0usize;
+        let mut moved = 0usize;
+        for h in &f.hunks {
+            for r in &h.rows {
+                match r.kind.as_str() {
+                    "add" if r.moved => moved += 1,
+                    "add" => adds += 1,
+                    "del" => dels += 1,
+                    "mod" => mods += 1,
+                    other => check!(false, "{}: invalid row kind {other:?}", f.path),
+                }
+                // The line-number rules per kind.
+                match r.kind.as_str() {
+                    "add" => check!(
+                        r.new_line.is_some() && r.old_line.is_none(),
+                        "{}: add row has newLine {:?} and oldLine {:?}",
+                        f.path,
+                        r.new_line,
+                        r.old_line
+                    ),
+                    "del" => check!(
+                        r.old_line.is_some() && r.new_line.is_none(),
+                        "{}: del row has newLine {:?} and oldLine {:?}",
+                        f.path,
+                        r.new_line,
+                        r.old_line
+                    ),
+                    "mod" => {
+                        check!(
+                            r.new_line.is_some() && r.old_line.is_some(),
+                            "{}: mod row has newLine {:?} and oldLine {:?}",
+                            f.path,
+                            r.new_line,
+                            r.old_line
+                        );
+                        check!(r.del_text.is_some(), "{}: mod row carries delText", f.path);
+                    }
+                    _ => {}
+                }
+                // Spans in bounds (char offsets into their own text).
+                let text_chars = char_len(&r.text);
+                for &(s, e) in &r.spans.add {
+                    check!(
+                        s <= e && e <= text_chars,
+                        "{}: add span {s}..{e} beyond text len {text_chars}",
+                        f.path
+                    );
+                }
+                if let Some(dt) = &r.del_text {
+                    let del_chars = char_len(dt);
+                    for &(s, e) in &r.spans.del {
+                        check!(
+                            s <= e && e <= del_chars,
+                            "{}: del span {s}..{e} beyond delText len {del_chars}",
+                            f.path
+                        );
+                    }
+                } else {
+                    check!(
+                        r.spans.del.is_empty(),
+                        "{}: del spans without delText",
+                        f.path
+                    );
+                }
+                // The runs concatenate to the display text; del runs carry
+                // no color (the strike is the renderer's), common/add do.
+                let concat: String = r.runs.iter().map(|x| x.text.as_str()).collect();
+                let expected = display_text(&to_parse_row(r));
+                check!(
+                    concat == expected,
+                    "{}: runs concatenate to the display text ({} chars vs {})",
+                    f.path,
+                    concat.chars().count(),
+                    expected.chars().count()
+                );
+                for run in &r.runs {
+                    match run.kind.as_str() {
+                        "del" => check!(
+                            run.color.is_none(),
+                            "{}: a del run carries no color",
+                            f.path
+                        ),
+                        "common" | "add" => check!(
+                            run.color.is_some(),
+                            "{}: a {} run carries a semantic color",
+                            f.path,
+                            run.kind
+                        ),
+                        other => check!(false, "{}: invalid run kind {other:?}", f.path),
+                    }
+                }
+                for t in &r.tail {
+                    if t.moved {
+                        moved += 1;
+                    } else {
+                        adds += 1;
+                    }
+                }
+            }
+        }
+        check!(
+            f.counts.adds == adds
+                && f.counts.dels == dels
+                && f.counts.mods == mods
+                && f.counts.moved == moved,
+            "{}: header counts {:?} != walked adds {adds} dels {dels} mods {mods} moved {moved}",
+            f.path,
+            f.counts
+        );
+    }
+    assert_eq!(
+        failures, 0,
+        "{failures} golden-walk failure(s) — see the FAIL lines above"
+    );
+}
+
+/// The lib leg's canonical output, computed once and shared with the bin
+/// leg (test ordering is not guaranteed, so the lib walk lives here too).
+static LIB_CANONICAL: OnceLock<String> = OnceLock::new();
+
+fn lib_canonical() -> &'static str {
+    LIB_CANONICAL.get_or_init(|| {
+        let fixture = load_fixture();
+        let output = run_pipeline(&fixture.diff, &fixture.contents);
+        walk_and_assert(&output);
+        serde_json::to_string(&output).expect("canonical JSON")
+    })
+}
 
 #[test]
 fn lib_leg_golden_walk() {
-    // Phase 2: embed the lib, run parse → moves → collapse → merge on the
-    // frozen fixture, walk the visible rows, compare to the golden.
-    // This test currently FAILS by design — the engine is not yet ported
-    // (PLAN.md Phase 1).
+    // Embed the engine, run the full pipeline over the frozen corpus, walk
+    // the wire-contract output (invariants + canonical JSON).
+    let _ = lib_canonical();
 }
 
 #[test]
 fn bin_leg_golden_walk() {
-    // Phase 2: spawn the built `diffuse` binary, feed it the fixture input,
-    // decode the token-stream JSON, run the same walk, compare to the
-    // golden — pins the wire contract to the golden.
-    // This test currently FAILS by design — see PLAN.md Phase 1/2.
+    // Spawn the built binary, feed it the same fixture, decode its
+    // token-stream JSON, run the SAME walk — and assert the two legs are
+    // byte-identical (the wire contract is pinned to the engine).
+    let fixture = load_fixture();
+    let input = serde_json::to_string(&fixture).expect("fixture JSON");
+    let mut child = Command::new(env!("CARGO_BIN_EXE_diffuse"))
+        .stdin(std::process::Stdio::piped())
+        .stdout(std::process::Stdio::piped())
+        .spawn()
+        .expect("spawn the diffuse binary");
+    {
+        use std::io::Write;
+        child
+            .stdin
+            .take()
+            .expect("stdin")
+            .write_all(input.as_bytes())
+            .expect("write the fixture");
+    }
+    let out = child.wait_with_output().expect("wait for the bin");
+    assert!(
+        out.status.success(),
+        "the bin exited non-zero: {}",
+        String::from_utf8_lossy(&out.stderr)
+    );
+    let decoded: PipelineOutput =
+        serde_json::from_slice(&out.stdout).expect("decode the bin's token-stream JSON");
+    walk_and_assert(&decoded);
+    let canonical = serde_json::to_string(&decoded).expect("canonical JSON");
+    assert_eq!(
+        canonical,
+        lib_canonical(),
+        "lib leg and bin leg must be byte-identical — a wire-contract change broke the bin leg"
+    );
 }
```

</details>
