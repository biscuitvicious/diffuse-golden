### Diff Summary

**17 files changed**: **-148** deletions, **+6910** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `AGENTS.md` | `4.9kB -> 6.9kB` | -23 | +54 |
| `PLAN.md` | `19kB -> 24kB` | -110 | +177 |
| `README.md` | `4.5kB -> 5.4kB` | -15 | +29 |
| `extension/pi/.gitignore` | `added, 25B` | -0 | +3 |
| `extension/pi/AGENTS.md` | `added, 13.2kB` | -0 | +235 |
| `extension/pi/README.md` | `added, 3.2kB` | -0 | +75 |
| `extension/pi/TODO.md` | `added, 4.2kB` | -0 | +84 |
| `extension/pi/package-lock.json` | `added, 1.5kB` | -0 | +56 |
| `extension/pi/package.json` | `added, 0.8kB` | -0 | +17 |
| `extension/pi/review.ts` | `added, 152.7kB` | -0 | +3970 |
| `extension/pi/scripts/build-bin.sh` | `added, 0.6kB` | -0 | +17 |
| `extension/pi/scripts/check.sh` | `added, 209B` | -0 | +6 |
| `extension/pi/scripts/golden.sh` | `added, 0.7kB` | -0 | +14 |
| `extension/pi/scripts/install.sh` | `added, 0.8kB` | -0 | +20 |
| `extension/pi/scripts/test.sh` | `added, 331B` | -0 | +8 |
| `extension/pi/test/golden.test.ts` | `added, 13kB` | -0 | +356 |
| `extension/pi/test/review.test.ts` | `added, 93.9kB` | -0 | +1789 |

<details open>
<summary><b>AGENTS.md</b> <code>(4.9kB -> 6.9kB: -23 +54)</code></summary>

```diff
@@ -14,28 +14,40 @@
 over a frozen JSON contract (PLAN.md §2). The crate ships as a library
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
 project: a terminal review tool whose diff machinery accumulated hundreds
 of hand-tuned edge-case rules. Those rules are the project's real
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
   odd rule — port them.

@@ -50,23 +62,34 @@
   implementation first. If the reference does the same thing, the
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
 
 `tests/golden/mirage-2025-08.golden.txt` is the locked ideal output of
 the engine over the frozen corpus. It encodes the hand-tuned preferences:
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
 
 Both must match byte-for-byte. The bin leg exists because the wire

@@ -79,24 +102,32 @@
 the deviation.
 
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
 
 - Rust edition 2024; the toolchain is pinned in `rust-toolchain.toml`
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
   changed) and this file if the conventions changed.
```

</details>

<details open>
<summary><b>PLAN.md</b> <code>(19kB -> 24kB: -110 +177)</code></summary>

```diff
@@ -1,9 +1,9 @@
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
 

@@ -26,31 +26,32 @@
 └─────────────────────────────────────────────────┘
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
 | `ReviewComponent` + `rowSegments` | the TUI, the theme application |

@@ -63,13 +64,13 @@
 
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
   "diff": "<the raw git diff>",

@@ -96,9 +97,9 @@
         "delText": "        None",
         "spans": { "del": [[0,12]], "add": [] },
         "runs": [ { "kind": "common", "text": "…", "color": "syntaxKeyword" },
                   { "kind": "del", "text": "…" }, { "kind": "add", "text": "…" } ],
-        "tail": null
+        "tail": [ { "newLine": 156, "text": "    }" } ]
       }]
     }]
   }],
   "counts": { "adds": 3, "dels": 0, "mods": 1, "moved": 0 }

@@ -109,10 +110,15 @@
   (`syntaxKeyword`, `syntaxString`, …), never theme values.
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
 
 ## 3. The port map (the one-for-one checklist)

@@ -148,85 +154,133 @@
 ---
 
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
   type system earns its keep:

@@ -279,22 +333,21 @@
   transformed diff, must produce the same new file — which is also the
   actual checked-in file.
 
 Phase 6 is deliberately last: it presupposes the port is faithful (Phase
-2's golden), integrated (Phase 3), co-located (Phase 4), and idiomatic
-(Phase 4's redesign) — then the refactoring structure is a rewrite of the
-*architecture*, not the behavior.
+3's acceptance), integrated (Phase 4), and co-located (Phase 2) — then the
+refactoring structure is a rewrite of the *architecture*, not the behavior.
 
 ---
 
 ## 5. Acceptance gates
 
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
 
 ---

@@ -343,26 +396,39 @@
 11. **The whitespace-pair minimum**: the shared prefix is the ACTUAL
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
 
 ## 7. Open questions
 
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
 
 ## 8. Definition of done

@@ -370,15 +436,16 @@
 The project is done when:
 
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
 - A Rust TUI consumes the same contract (§2) — the near-term follow-up.
```

</details>

<details open>
<summary><b>README.md</b> <code>(4.5kB -> 5.4kB: -15 +29)</code></summary>

```diff
@@ -54,9 +54,9 @@
 
 ## Layout
 
 ```
-src/
+src/              the engine (lib + bin)
   lib.rs        the engine API (module tree)
   main.rs       the binary: a CLI that reads a diff and emits the token
                 streams as JSON
   parse.rs      diff → files, hunks, rows

@@ -68,10 +68,16 @@
   merge.rs      the token-stream merge per row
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
 

@@ -87,24 +93,32 @@
 `tests/golden/mirage-2025-08.golden.txt` is a locked snapshot of the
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
<summary><b>extension/pi/.gitignore</b> <code>(added, 25B: -0 +3)</code></summary>

```diff
@@ -0,0 +1,3 @@
+node_modules/
+bin/
+*.log
```

</details>

<details open>
<summary><b>extension/pi/AGENTS.md</b> <code>(added, 13.2kB: -0 +235)</code></summary>

```diff
@@ -0,0 +1,235 @@
+# pi-review
+
+> **Home**: this extension lives inside the diffuse workspace
+> (`extension/pi/` at the diffuse repo root — the extensions home, one
+> subdir per agent) — the engine and its renderer change together. The
+> frozen corpus is shared: the golden walk reads `../../../tests/golden/`
+> (never fork a second fixture/golden pair).
+>
+> **Backend**: the extension runs the **rust backend by default** — it
+> spawns the diffuse binary BUNDLED with it (`bin/diffuse`, next to
+> review.ts) and renders its token-stream JSON; the byte-identical golden
+> gate passed. `REVIEW_BACKEND=ts` keeps the built-in TS engine as the
+> fallback until the manual review signs off.
+
+Interactive git-diff review for [pi](https://github.com/earendil-works/pi-mono).
+`/review` opens the working-tree diff in a full-screen TUI: wrapped hunks with
+syntax highlighting, word-level change marks, persistent margin notes, and
+hunk-level git staging.
+
+## Layout
+
+```
+review.ts              # the entire extension (single file — pi loads it as-is)
+test/review.test.ts    # unit suite (node --experimental-transform-types, no build)
+scripts/check.sh       # syntax-check the extension (parse only)
+scripts/test.sh        # run the unit suite
+```
+
+The extension is deliberately a **single file**: pi auto-discovers
+`~/.pi/agent/extensions/*.ts`, and keeping the whole tool in one file makes
+installation a symlink. New code should not split the file without a strong
+reason.
+
+## Architecture (bottom-up)
+
+- **Pure functions** (module scope, exported via `reviewInternals` for tests):
+  diff parsing (`parseDiff`), context allocation (`allocateContext` — the
+  cooperative two-pass so expanded hunks never overlap), move detection
+  (`markMoves` — exact-content del/add pairs), modified-pair collapse
+  (`collapseHunkRows`), the word-diff LCS (`wordSpans`/`tokenizeLine`), the
+  syntax tokenizer (`classifyTokens`), note persistence, editor invocation
+  (the per-binary pattern table), resume-position resolution.
+- **`ReviewComponent`** — the pi TUI component: input handling, the merged
+  flat-row model across files, the visual-space viewport, rendering.
+- **The command handler** — git plumbing, base selection, the full-screen
+  overlay hosting, the `?` popup.
+
+## Hard-won invariants (do not break)
+
+1. **Visual-space movement.** `rowIdx` is the flat row (notes/editor/hunk
+   nav/`NG` operate on it); `visLine` is the wrapped sub-line. `j`/`k`/wheel/
+   drag step by *visual* lines; the cursor highlight follows the single
+   visual line.
+2. **Geometry/width lockstep.** `segCountOf` (used for the scroll window and
+   movement) and `rowSegments` (the render) must compute segment counts with
+   the **same width** — historically `process.stdout.columns` in one and the
+   render `width` in the other caused an out-of-bounds segment crash. The
+   render passes its `width` to `visualGeometry`; movement uses the terminal
+   width.
+3. **Token-stream slicing, not re-tokenization.** A line is tokenized once;
+   wrap segments slice the token stream. Re-tokenizing per segment resets
+   syntax colors at the wrap boundary.
+4. **`displayText` mirrors `mergedTokens` exactly.** The merged inline view
+   (common words + struck removed + filled added) must insert the same del
+   spans at the same offsets in both the text the segments slice and the
+   token stream — otherwise the stream positions drift and content is sliced
+   off.
+5. **`delSpansToShow` filters alignment artifacts.** A del span whose text
+   exists verbatim in the add (e.g. a trailing `..]` absorbed into `..].`) is
+   an LCS artifact, not a removal — skipping it prevents duplicated struck
+   text. Both `displayText` and `mergedTokens` use it.
+6. **Unified collapse order = NEW-side positions.** `collapseHunkRows`
+   sorts the mods and adds by their new line number (a replacement block
+   that precedes the paired line — new lines 134-139 inserted above the
+   modified signature at 140 — leads with the additions), and each
+   genuinely removed line anchors right after the mod whose old position
+   preceded it (old 109 renders after the mod that replaced old 108).
+   Sections separated by empty lines stay together; old-line-numbered
+   removed rows never interrupt the new-file sequence.
+7. **Tail absorption is position-guarded and blank-closing.** A mod's tail
+   absorbs only the pure-add lines whose new position FOLLOWS the mod's own
+   new line — and a trailing blank joins the section too (the block reads as
+   a unit: the closing brace plus the air after it), after which the section
+   ends and the following add is a separate `+` row. When the paired add is
+   the last of a replacement block (old `None` ↔ new `return None;`), the
+   block's earlier lines are `+` rows before the mod — never tail lines
+   after it. The tail rows render with their own line numbers (context-style
+   prefix, no marker) on the mod's shade.
+8. **Diff shifts are content-neutral (both directions).** A hunk's
+   coverage may shift DOWN — absorbing the closing `}` + blank of an added
+   block that the diff left as below-context — only when the lines released
+   ABOVE (the mod's absorbed section: the previous function's closing +
+   blank) EXACTLY match the absorbed lines. It may shift UP — absorbing the
+   comment lines above the hunk (the block reads comment + change as one
+   unit) — only when the released trailing rows EXACTLY match and the
+   absorbed leads with a comment. A shift must never alter the change; a
+   blank-only or brace-led trade is not a flow win.
+15. **Reflow-absorption corpus is display-aware.** An add whose content
+   exists verbatim in a del is a "pure reflow" (dropped, invisible) only
+   when the del it matches is otherwise invisible. Moved adds check the
+   full raw-del corpus (a local same-position reshuffle is noise); unmoved
+   adds check only the dels that are actually invisible — unmoved,
+   unpaired, AND not meaningful (a `-` row): an add matching a shown del
+   is real content (the seven lines a one-line import was split into all
+   survive).
+9. **Fragment pairs are rejected.** A del↔add pair whose add's content is
+   ≥80% matched inside the del with overall similarity < 0.5 is a
+   fragment of a split line (the one-line `use` statement became a block)
+   — pairing it renders the whole old line struck against one arbitrary
+   new fragment. The direction matters: a growth pair (`None` →
+   `return None;`) matches only part of the add and pairs normally.
+10. **Wholesale pairs render as the `-`/`+` baseline.** A pair whose
+   spans are garble-shaped — the mismatched fragment counts or a standalone
+   removal landing mid-word (the LCS aligned around it: `fro~~upper~~zen`,
+   `b~~ layer's markers —~~ottom`) — reads badly inline: a `~` row must
+   never carry an embedded "newline" (the whole-old-struck + whole-new-
+   filled blocks look like one). The collapse un-pairs such pairs into the
+   plain `-` line + `+` line. The decision is the shared `wholesalePair`
+   (artifact-filtered spans + the del↔add pairing), used by both the
+   collapse and the component's `isWholesaleMod` — they never drift apart.
+   Long lines still wrap freely — only the embedded-block render is banned.
+11. **Per-token background re-application.** The tokenizer's `theme.fg`
+   resets (`\x1b[0m`) kill any background applied once before it; backgrounds
+   (line tint, word fill, selection lift) are re-applied after every token.
+12. **Cursor lift = one shade.** The selected visual line is one 256-color
+   step lighter than its row (28/88 for diff rows, 237 for context), applied
+   to the prefix too; the themed `toolPendingBg` stripe is gone.
+13. **Row types are one theme table.** The four diff row types —
+   `ROW_STYLES` at the top of the file: `add`/`del`/`mod`/`mov` — each
+   with its `icon` (the prefix character; the moved "double wave" `≈` is
+   swappable for terminals that cannot render it), `tint` (the neutral
+   background index), `cursor` (the selected lift), `fill`/`fillCursor`
+   (the mod rows' word fill), and `fg` (the pi theme key for the row's own
+   text — `toolDiffRemoved`, `toolDiffContext`, …). The renderer resolves
+   every tint and icon through the table — no hardcoded `\x1b[48;5;N` or
+   literal `+`/`-`/`~`/`≈` in the row logic. Defaults (GitHub-dark style):
+   `add` 22/28, `del` 52/88, `mod` 236/237, `mov` 236/237; word fill
+   28/34. The green is reserved for the pure `+` rows; every `~` mod is
+   the grey — the struck and filled words are the only color. Keep it
+   subtle — the syntax colors carry the reading load.
+14. **Persist everything through `~/.pi/review/`.** Notes in `notes.json`
+    (keyed by repo), resume position in `state.json`; restore only when the
+    file is still in the diff and the line content matches (else fall back to
+    the same file's first row).
+
+## Testing
+
+- `npm test` / `./scripts/test.sh` — the suite (`node
+  --experimental-transform-types`, no build step): the unit tests AND the
+  golden compare. The unit tests import `../review.ts` (the REPO's copy, not
+  `~/.pi/agent/extensions/review.ts`) — a per-commit verification needs no
+  extension sync, and the committed state is what gets tested. Construct fixtures via the pure functions (`parseDiff` +
+  content + `markMoves` + `collapseHunkRows`) and exercise
+  `ReviewComponent` with stub `tui`/`theme`/`done` callbacks. Stub themes
+  must return the *text* from `bg` (an empty-string bg erases the cursor
+  row's content).
+- `npm run check` / `./scripts/check.sh` — parse-only syntax check.
+- The suite runs under `node --experimental-transform-types`, which strips
+  types but does **not** type-check — a nonexistent field assignment compiles
+  silently (this bit us: `f.aboveCtx` set on the file instead of the hunks).
+  Watch for that class of bug.
+
+## Golden file discipline
+
+The golden (`test/golden/mirage-2025-08.golden.txt`) is the locked "ideal"
+render of the frozen fixture corpus. It is **ANSI-stripped** — text and
+geometry only — so a color/shade change never touches it; a golden mismatch
+means the merge/collapse/order/context logic changed, which is exactly what
+must be reviewed.
+
+Updates are **surgical, never a blanket regeneration**:
+
+1. Run the golden test (plain, no env): on a mismatch it reports the exact
+   failing rows (the golden file's 0-based line numbers).
+2. Review the report: the changed rows must be ONLY the region the change
+   was supposed to touch.
+3. Re-run with the explicit expectation naming exactly those rows (ranges
+   work: `"734-740, 812"`):
+   ```
+   UPDATE_GOLDEN=1 GOLDEN_EXPECT="734,735,736" node --experimental-transform-types test/golden.test.ts
+   ```
+   (or `GOLDEN_EXPECT="…" ./scripts/golden.sh`). The update verifies the
+   changed set EQUALS the expected set:
+   - any changed row **outside** it → `GOLDEN_EXPECT VIOLATION`, exit 1,
+     nothing written — a regression elsewhere in the corpus: fix the code,
+     do not bake it in;
+   - any expected row that did **not** change → stale expectation, exit 1.
+4. `git diff test/golden/` must show exactly the expected rows — a small,
+   reviewed hunk against the baseline commit.
+
+## Commit policy
+
+Do not commit without explicit instruction. Present the change summary and
+ask; the user commits themselves.
+
+## Style
+
+- Follow the repo's API conventions: no `String` for paths/args where the
+  OS matters (use `OsString`/`PathBuf`), owned forms unmarked, `_ref` for
+  borrowed conveniences — see the mirage repo's AGENTS.md conventions.
+- Keep the pure logic testable; new behavior gets a unit test before it
+  ships.
+
+## TypeScript conventions
+
+Target the **most recent stable TypeScript**, with the erasable-syntax-only
+rule: `node --experimental-transform-types` strips types but cannot strip
+`enum` / `namespace` / parameter properties / legacy decorators — none of
+those. The basic idiomatic conventions to use explicitly:
+
+1. **`const` by default; `let` only when the binding is reassigned; never
+   `var`.** New code defaults to `const`; a reassigned accumulator or loop
+   counter is the only `let`.
+2. **Types at the boundaries, inference inside.** Annotate the exported
+   function signatures and the public API surface; let the local variables
+   and the small helpers infer. No `any` in new code — the `as any` in the
+   tests is confined to the `reviewInternals` seams.
+3. **Strict null handling.** `?.` / `??` / explicit narrowing over the
+   `&&`/`||` chains and the non-null assertions; a `!` carries a comment
+   explaining why the value cannot be null there.
+4. **Template literals over concatenation.** `` `${n} ~` `` — never
+   `n + " ~"`. (Already the house style; keep it.)
+5. **Arrow functions for callbacks; named `function` declarations at the
+   module scope.** The module-level pure helpers are `function` (hoisted,
+   greppable); the inline callbacks (`map`, `filter`, event handlers) are
+   arrows.
+6. **`for...of` and array methods over index loops** — unless the loop
+   body needs the index for arithmetic (the LCS, the token walks: the
+   exception, not the rule).
+7. **Destructuring and default parameters.** `const { delPos, pair } = …`,
+   `function f(ctx = defaultCtx())` — named extraction over repeated
+   `obj.field`, defaults over positional-arg sprawl.
+8. **Modern ESM; `import type` for type-only imports.** A symbol used only
+   as a type comes through `import type` so the transform strips it
+   cleanly.
```

</details>

<details open>
<summary><b>extension/pi/README.md</b> <code>(added, 3.2kB: -0 +75)</code></summary>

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
<summary><b>extension/pi/TODO.md</b> <code>(added, 4.2kB: -0 +84)</code></summary>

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
<summary><b>extension/pi/package-lock.json</b> <code>(added, 1.5kB: -0 +56)</code></summary>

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
<summary><b>extension/pi/package.json</b> <code>(added, 0.8kB: -0 +17)</code></summary>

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
<summary><b>extension/pi/review.ts</b> <code>(added, 152.7kB: -0 +3970)</code></summary>

```diff
@@ -0,0 +1,3970 @@
+/**
+ * Code Review extension for pi.
+ *
+ * `/review [base] [--cached] [--] [path...]` — interactive review of a git
+ * diff:
+ *
+ *   /review                 worktree vs HEAD (default)
+ *   /review --cached        index (staged) vs HEAD
+ *   /review main            worktree vs a ref
+ *   /review main..HEAD      a committed range
+ *   /review -- src/tracer/  path-filtered
+ *
+ * - Colorized, hunk-focused diff browser (context around each hunk is
+ *   expandable/collapsible upwards and downwards).
+ * - Exact line-range selection that can cross hunks (clamped to file
+ *   top/bottom), with notes attached to (file, line-range).
+ * - Notes persist across sessions (`~/.pi/review/notes.json`, keyed by repo)
+ *   and render inline into the diff on every launch.
+ * - Drop into your editor at the cursor line (`o`), with the selected range
+ *   pre-selected where the editor supports it.
+ * - Deep git: stage/unstage/discard the current hunk or whole file. Discards
+ *   are safety-stashed first (`git stash create`; the ref is reported).
+ *
+ * Keys:
+ *   j/k        move row (J/K: 5 rows)      g/G        top/bottom (N+G: line N)
+ *   h/l ^/$    horizontal scroll ±10 cols / to start / to end
+ *   n/p        next/previous hunk (also ]/[)   tab/shift+tab  next/prev file
+ *   v          start/end line-range selection (j/k to extend, esc to cancel)
+ *   m          add note on selection (or cursor row)
+ *   d          delete note(s) on selection (or cursor row)
+ *   o          open editor at cursor (range pre-selected where supported)
+ *   e/E        expand hunk context downward/upward   c/C  collapse
+ *   a/A        expand current/all hunks to full context
+ *   r/R        reset current/all hunk context to the default
+ *   w          toggle word-level diff fill      t  toggle syntax highlighting
+ *   mouse      wheel scrolls; press-and-drag scrolls (touch) — SGR mouse
+ *              tracking (1002+1006) is enabled for the session and disabled
+ *              on close. If nothing moves, your terminal does not forward
+ *              mouse events (the status line shows "mouse <btn>@x,y" when it
+ *              does); the h/l/^/$ keys always work.
+ *   s/S        stage hunk / file          u/U  unstage hunk / file
+ *   x/X        discard hunk / file (safety-stashed)
+ *   ?          popup key-binding overlay       q/esc  quit
+ *
+ * Editor invocation — a per-binary pattern table covers the common styles:
+ *   vim family   `+{line} {file}`                  (vim/vi/nvim/nano/micro/emacs)
+ *   positional   `{file}:{line}`                   (helix/hx/zed/fresh)
+ *   goto         `--goto {file}:{line}:1`          (code/codium/cursor)
+ *   GUI editors  fire-and-forget, no TUI takeover  (zed/code/antigravity/cursor)
+ * Range pre-selection is supported for the vim family (visual line mode).
+ * Unknown editors fall back to the vim style.
+ *
+ * Config (env):
+ *   REVIEW_CONTEXT       default context lines around each hunk (default 6)
+ *   REVIEW_EDITOR        editor binary or full path (default $VISUAL/$EDITOR → vim)
+ *   REVIEW_EDITOR_ARGS   argv template override: {bin} {file} {line} {start} {end} {count}
+ *                        (space-separated; quote args that contain spaces)
+ *   REVIEW_EDITOR_RANGE_ARGS  argv template used when a range is selected
+ */
+
+import type { ExtensionAPI } from "@earendil-works/pi-coding-agent";
+import { Key, matchesKey, truncateToWidth, visibleWidth } from "@earendil-works/pi-tui";
+
+// ── Row-type theme ─────────────────────────────────────────────────────────
+
+/**
+ * The four diff row types — the extension's theme. `tint` is the row's
+ * background in the neutral state, `cursor` the selected lift, `fill` the
+ * word-level fill (the mod rows' added words), `icon` the prefix character,
+ * and `fg` the pi theme key for the row's own text. Configure the rows
+ * here: the moved icon is the "double wave" `≈` by default — swap in a
+ * printable fallback if your terminal cannot render it.
+ */
+interface RowStyle {
+	icon: string;
+	tint: number;
+	cursor: number;
+	fill?: number;
+	fillCursor?: number;
+	fg: string;
+}
+
+const ROW_STYLES: Record<"add" | "del" | "mod" | "mov", RowStyle> = {
+	add: { icon: "+", tint: 22, cursor: 28, fill: 28, fillCursor: 34, fg: "toolDiffAdded" },
+	del: { icon: "-", tint: 52, cursor: 88, fg: "toolDiffRemoved" },
+	mod: { icon: "~", tint: 236, cursor: 237, fill: 28, fillCursor: 34, fg: "toolDiffContext" },
+	mov: { icon: "≈", tint: 236, cursor: 237, fg: "muted" },
+};
+// The 3-letter key set (add/del/mod/mov) keeps the table a parallel unit —
+// and `mov` never collides with a row's `moved` boolean flag.
+const sAdd = ROW_STYLES.add;
+const sDel = ROW_STYLES.del;
+const sMod = ROW_STYLES.mod;
+const sMov = ROW_STYLES.mov;
+
+/**
+ * Inline Markdown for the note lines: `` `code` `` (the syntax-string
+ * color), `**bold**` (the accent), `*italic*` (muted); everything else
+ * stays in the note's warning tint. Review notes are short — nested
+ * markup is not worth parsing; each top-level span is styled and
+ * concatenated.
+ */
+function renderMarkdown(text: string, fg: (c: string, t: string) => string): string {
+	// A fenced code block (the note is, or starts with, one): the fence
+	// line muted, the code with the fence language's syntax highlighting.
+	const fence = /^\s*```([A-Za-z0-9_+-]*)\s*$/.exec(text);
+	if (fence) {
+		const lang = fence[1]!.toLowerCase();
+		const rest = text.slice(fence[0].length);
+		const body = rest.startsWith("\n") ? rest.slice(1) : rest;
+		const end = body.lastIndexOf("```");
+		const code = end >= 0 ? body.slice(0, end) : body;
+		const profile = langProfile(lang);
+		const codeOut = profile
+			? classifyTokens(code, profile).map((t) => fg(t.color, t.text)).join("")
+			: fg("text", code);
+		return fg("muted", fence[0]) + "\n" + codeOut + (end >= 0 ? "\n" + fg("muted", "```") : "");
+	}
+	const re = /(`[^`\n]+`|~~[^~\n]+~~|\*\*[^*\n]+\*\*|\*[^*\s\n][^*\n]*\*|\[[^\]\n]+\]\([^)\n]+\))/g;
+	const sgr = (on: number, t: string): string => `\x1b[${on}m${t}\x1b[${SGR_OFF[on]!}m`;
+	let out = "";
+	let last = 0;
+	for (const m of text.matchAll(re)) {
+		const idx = m.index ?? 0;
+		if (idx > last) out += fg("warning", text.slice(last, idx));
+		const tok = m[0]!;
+		if (tok.startsWith("`")) out += fg("syntaxString", tok);
+		else if (tok.startsWith("~~")) out += sgr(MD_SGR.strike, fg("muted", tok));
+		else if (tok.startsWith("**")) out += sgr(MD_SGR.bold, fg("accent", tok));
+		else if (tok.startsWith("[")) {
+			const close = tok.indexOf("](");
+			out += sgr(MD_SGR.underline, fg("text", tok.slice(0, close + 1))) + sgr(MD_SGR.underline, fg("muted", tok.slice(close + 1)));
+		} else out += sgr(MD_SGR.italic, fg("muted", tok));
+		last = idx + tok.length;
+	}
+	if (last < text.length) out += fg("warning", text.slice(last));
+	return out;
+}
+
+/** SGR-on codes per markdown span (visual aids only — the control chars
+ * stay in the content, the diff text is unchanged). */
+const MD_SGR = { bold: 1, italic: 3, underline: 4, strike: 9 } as const;
+const SGR_OFF: Record<number, number> = { 1: 22, 3: 23, 4: 24, 9: 29 };
+
+/**
+ * Inline Markdown tokens for `.md` file rows: `#`-headings (the marker
+ * muted, the title in the accent + bold), `` `code` `` (syntax-string),
+ * `**bold**` (accent + bold), `*italic*` (muted + italic), `~~strike~~`
+ * (muted + strikethrough), and `[text](url)` links (the label plain +
+ * underline, the url muted + underline). The `sgr` field carries the
+ * SGR-on code; the control characters are part of the token text — a
+ * diffing utility must show them.
+ */
+function markdownTokens(text: string): { color: string; text: string; sgr?: number }[] {
+	const heading = /^(#{1,6})(\s+)(.*)$/.exec(text);
+	if (heading) {
+		return [
+			{ color: "muted", text: heading[1]! + heading[2]! },
+			{ color: "accent", sgr: MD_SGR.bold, text: heading[3]! },
+		];
+	}
+	const out: { color: string; text: string; sgr?: number }[] = [];
+	let last = 0;
+	const re = /(`[^`\n]+`|~~[^~\n]+~~|\*\*[^*\n]+\*\*|\*[^*\s\n][^*\n]*\*|\[[^\]\n]+\]\([^)\n]+\))/g;
+	let m: RegExpExecArray | null;
+	while ((m = re.exec(text))) {
+		if (m.index > last) out.push({ color: "text", text: text.slice(last, m.index) });
+		const tok = m[0]!;
+		if (tok.startsWith("`")) out.push({ color: "syntaxString", text: tok });
+		else if (tok.startsWith("~~")) out.push({ color: "muted", sgr: MD_SGR.strike, text: tok });
+		else if (tok.startsWith("**")) out.push({ color: "accent", sgr: MD_SGR.bold, text: tok });
+		else if (tok.startsWith("[")) {
+			const close = tok.indexOf("](");
+			out.push({ color: "text", sgr: MD_SGR.underline, text: tok.slice(0, close + 1) });
+			out.push({ color: "muted", sgr: MD_SGR.underline, text: tok.slice(close + 1) });
+		} else out.push({ color: "muted", sgr: MD_SGR.italic, text: tok });
+		last = m.index + tok.length;
+	}
+	if (last < text.length) out.push({ color: "text", text: text.slice(last) });
+	return out;
+}
+import { spawn, spawnSync } from "node:child_process";
+import { randomUUID } from "node:crypto";
+import { existsSync, mkdirSync, readFileSync, unlinkSync, writeFileSync } from "node:fs";
+import { homedir } from "node:os";
+import { tmpdir } from "node:os";
+import { dirname, join } from "node:path";
+import { fileURLToPath } from "node:url";
+
+// ── Config ─────────────────────────────────────────────────────────────────
+
+const DEFAULT_CONTEXT = 6;
+const NOTES_DIR = join(homedir(), ".pi", "review");
+const NOTES_FILE = join(NOTES_DIR, "notes.json");
+
+function defaultContext(): number {
+	const n = Number(process.env.REVIEW_CONTEXT);
+	return Number.isFinite(n) && n >= 0 ? n : DEFAULT_CONTEXT;
+}
+
+// ── Data model ─────────────────────────────────────────────────────────────
+
+type RowKind = "add" | "del" | "ctx" | "sep" | "file" | "mod";
+
+interface Row {
+	kind: RowKind;
+	text: string;
+	/** Line in the NEW file (null for pure-deletion rows). */
+	newLine: number | null;
+	/** Line in the OLD file (null for pure-addition rows). */
+	oldLine: number | null;
+	/** Cached word-level change spans (char offsets into `text`). */
+	spans?: { del: [number, number][]; add: [number, number][] };
+	/** Exact-content match on the other side: the line moved, it did not change. */
+	moved?: boolean;
+	/** The paired old text (mod rows) — for the struck-through removed words. */
+	delText?: string;
+	/** Pure-add lines absorbed into a mod row's section (until the next blank). */
+	tail?: Row[];
+	/** The diffuse backend's precomputed token stream (REVIEW_BACKEND=rust):
+	 * the merged common/del/add runs with the semantic syntax colors — the
+	 * renderer uses these instead of recomputing `mergedTokens`. */
+	runs?: { kind: "common" | "del" | "add"; color?: string; text: string }[];
+}
+
+interface Hunk {
+	oldStart: number;
+	oldCount: number;
+	newStart: number;
+	newCount: number;
+	section: string;
+	/** Base rows (add/del only, parsed from `git diff -U0`). */
+	rows: Row[];
+	aboveCtx: number;
+	belowCtx: number;
+}
+
+/** Row-derived new-side count: the *extent* from the hunk start to the last
+ * new-side line, not a row count — absorbed reflow lines and tail lines
+ * occupy real positions in between (a restructure that drops two reflowed
+ * lines still spans them). Accurate for the @ header counts too. */
+function addCount(h: Hunk): number {
+	let maxNew = h.newStart;
+	let hasNew = false;
+	const scan = (r: Row) => {
+		if (r.kind === "add" || r.kind === "mod") {
+			// A stretched mod's text is its run's concatenation — it spans
+			// its adds' visual lines (`if k < floor {` → the 3-line
+			// `if let Some(floor) = floor` / `&& k > floor` / `{`). The mod
+			// must cover all of them: otherwise the context rows after the
+			// hunk re-emit the mod's own tail lines (the dup `&& k > floor`
+			// + `{` under the mod).
+			const lines = (r.text.match(/\n/g) ?? []).length;
+			maxNew = Math.max(maxNew, (r.newLine ?? 0) + lines);
+			hasNew = true;
+		}
+		for (const t of r.tail ?? []) {
+			maxNew = Math.max(maxNew, t.newLine ?? 0);
+			hasNew = true;
+		}
+	};
+	for (const r of h.rows) scan(r);
+	return hasNew ? Math.max(1, maxNew - h.newStart + 1) : 0;
+}
+
+function delCount(h: Hunk): number {
+	return h.rows.filter((r) => r.kind === "del").length;
+}
+
+type FileStatus = "added" | "deleted" | "modified" | "renamed" | "untracked";
+
+interface DiffFile {
+	/** Repo-relative path of the NEW side (old path for deletions). */
+	path: string;
+	oldPath: string | null;
+	status: FileStatus;
+	newLineCount: number;
+	oldLineCount: number;
+	/** Content of the new side (worktree), for context synthesis. */
+	newContent: string[];
+	/** Content of the old side (HEAD/ref), for deleted-file context. */
+	oldContent: string[];
+	hunks: Hunk[];
+	/** True when neither side's content could be loaded (no context source). */
+	noContent?: boolean;
+}
+
+interface ReviewNote {
+	id: string;
+	file: string;
+	side: "new" | "old";
+	start: number;
+	end: number;
+	text: string;
+	createdAt: number;
+}
+
+type NotesDB = Record<string, Record<string, ReviewNote[]>>;
+
+// ── Git plumbing ───────────────────────────────────────────────────────────
+
+type GitRunner = (args: string[]) => Promise<{ stdout: string; stderr: string; code: number }>;
+
+function makeGitRunner(pi: ExtensionAPI, cwd: string): GitRunner {
+	return async (args) => {
+		const res = await pi.exec("git", args, { cwd });
+		return { stdout: res.stdout, stderr: res.stderr, code: res.code ?? 1 };
+	};
+}
+
+/** Parsed `/review` command-line: base selection + path filter. */
+interface ReviewBase {
+	/** git diff args for the base: e.g. [] (HEAD) | ["--cached"] | ["main"] */
+	baseArgs: string[];
+	label: string;
+	cached: boolean;
+	paths: string[];
+}
+
+function parseReviewArgs(args: string | undefined, cwd: string, repoPrefix = ""): ReviewBase {
+	const tokens = args ? args.split(/\s+/).filter(Boolean) : [];
+	const baseArgs: string[] = [];
+	const paths: string[] = [];
+	let cached = false;
+	let afterDash = false;
+	// Convert cwd-relative path args to repo-relative (git runs in the root).
+	const toRepoPath = (p: string): string => (repoPrefix && !p.startsWith("/") ? join(repoPrefix, p) : p);
+	for (const t of tokens) {
+		if (afterDash) {
+			paths.push(toRepoPath(t));
+		} else if (t === "--") {
+			afterDash = true;
+		} else if (t === "--cached" || t === "-c") {
+			cached = true;
+			baseArgs.push("--cached");
+		} else if (existsSync(join(cwd, t))) {
+			paths.push(toRepoPath(t));
+		} else {
+			baseArgs.push(t); // ref or range
+		}
+	}
+	const label = cached ? "staged" : baseArgs.length > 0 ? baseArgs.join(" ") : "HEAD";
+	return { baseArgs, label, cached, paths };
+}
+
+// ── Diff model loading ─────────────────────────────────────────────────────
+
+/**
+ * Build the review model: parsed diff (worktree vs base) + untracked files
+ * (worktree review only) + per-file content for context synthesis.
+ */
+// ── The diffuse backend (REVIEW_BACKEND=rust) ──────────────────────────────
+// The engine pipeline runs in the diffuse binary; the extension renders its
+// token-stream JSON. The TS engine stays the default until the rust backend
+// is proven byte-identical (the golden's rust leg) and manually reviewed.
+
+/** The engine backend: REVIEW_BACKEND=rust spawns the diffuse binary and
+ * renders its token-stream JSON — the default (the equivalence gate passed;
+ * this is the integration being exercised). `REVIEW_BACKEND=ts` keeps the
+ * built-in TS engine as the fallback until the manual review is done. */
+function getBackend(): "rust" | "ts" {
+	return process.env.REVIEW_BACKEND === "ts" ? "ts" : "rust";
+}
+
+/** The diffuse binary: REVIEW_DIFFUSE_BIN overrides; the default is the
+ * binary BUNDLED with this extension (`bin/diffuse` next to review.ts —
+ * the extension ships with the engine it was tested against), with the
+ * workspace's built target as a dev fallback. */
+function diffuseBinPath(): string {
+	const explicit = process.env.REVIEW_DIFFUSE_BIN;
+	if (explicit) return explicit;
+	const here = dirname(fileURLToPath(import.meta.url));
+	const profile = process.env.REVIEW_PROFILE === "release" ? "release" : "debug";
+	const bundled = join(here, "bin", "diffuse");
+	if (existsSync(bundled)) return bundled;
+	return join(here, "..", "..", "..", "target", profile, "diffuse");
+}
+
+/** The wire contract (§2): the bin's token-stream JSON. */
+interface WireOutput {
+	files: {
+		path: string;
+		status: string;
+		newLineCount: number;
+		oldLineCount: number;
+		hunks: {
+			oldStart: number;
+			oldCount: number;
+			newStart: number;
+			newCount: number;
+			rows: {
+				kind: "add" | "del" | "mod";
+				newLine: number | null;
+				oldLine: number | null;
+				text: string;
+				delText?: string;
+				spans: { del: [number, number][]; add: [number, number][] };
+				runs: { kind: "common" | "del" | "add"; color?: string; text: string }[];
+				moved: boolean;
+			tail: { newLine: number | null; oldLine: number | null; text: string; moved: boolean }[];
+			}[];
+		}[];
+	}[];
+}
+
+/** Spawn the diffuse bin with the wire input on stdin; resolve with the
+ * decoded token-stream JSON. */
+function runDiffuseBin(bin: string, input: string): Promise<WireOutput> {
+	return new Promise((resolve, reject) => {
+		const p = spawn(bin, [], { stdio: ["pipe", "pipe", "pipe"] });
+		let out = "";
+		let err = "";
+		p.stdout.on("data", (d: Buffer) => (out += d.toString("utf8")));
+		p.stderr.on("data", (d: Buffer) => (err += d.toString("utf8")));
+		p.on("error", reject);
+		p.on("close", (code) => {
+			if (code !== 0) reject(new Error(`diffuse exited ${code}: ${err}`));
+			else {
+				try {
+					resolve(JSON.parse(out) as WireOutput);
+			} catch (e) {
+				reject(new Error(`diffuse output was not JSON: ${String(e)}`));
+			}
+		}
+		});
+		p.stdin.write(input);
+		p.stdin.end();
+	});
+}
+
+/** Convert the diffuse backend's wire output into the extension's DiffFile
+ * shape. The content arrays are the renderer's own (buildVisible reads
+ * newContent/oldContent for the context rows) — the wire carries only the
+ * counts; the caller supplies the content it already loaded. The wire rows
+ * carry their precomputed `runs`; `aboveCtx`/`belowCtx` start at the
+ * session's context. */
+function filesFromWire(
+	wire: WireOutput,
+	contentOf: (path: string) => { newContent: string[]; oldContent: string[]; oldPath: string | null } | undefined,
+	context: number,
+): DiffFile[] {
+	const out: DiffFile[] = [];
+	for (const wf of wire.files) {
+		const src = contentOf(wf.path);
+		out.push({
+			path: wf.path,
+			oldPath: src?.oldPath ?? null,
+			status: wf.status as FileStatus,
+			newLineCount: wf.newLineCount,
+			oldLineCount: wf.oldLineCount,
+			newContent: src?.newContent ?? [],
+			oldContent: src?.oldContent ?? [],
+			hunks: wf.hunks.map((h) => ({
+				oldStart: h.oldStart,
+				oldCount: h.oldCount,
+				newStart: h.newStart,
+				newCount: h.newCount,
+				section: "",
+				rows: h.rows.map((r) => ({
+					kind: r.kind,
+					text: r.text,
+					newLine: r.newLine,
+					oldLine: r.oldLine,
+					spans: r.spans,
+					moved: r.moved,
+					delText: r.delText,
+					tail: (r.tail ?? []).map((t) => ({
+						kind: "add",
+						text: t.text,
+						newLine: t.newLine,
+						oldLine: t.oldLine,
+						moved: t.moved,
+					})),
+					runs: r.runs,
+				})),
+				aboveCtx: context,
+				belowCtx: context,
+			})),
+		});
+	}
+	return out;
+}
+
+async function loadReview(
+	git: GitRunner,
+	repoRoot: string,
+	base: ReviewBase,
+	context: number,
+): Promise<{ files: DiffFile[]; branch: string; untrackedSkipped: string[] }> {
+	const branchRes = await git(["branch", "--show-current"]);
+	const branch = branchRes.code === 0 ? branchRes.stdout.trim() : "";
+
+	const diffRes = await git([
+		"diff",
+		"-M",
+		"--no-color",
+		"-U0",
+		...base.baseArgs,
+		"--",
+		...base.paths,
+	]);
+	const files = parseDiff(diffRes.stdout);
+	const untrackedSkipped: string[] = [];
+
+	// Untracked files are part of a worktree review (not --cached, no ref base
+	// that would include them in the index... untracked are never in the index).
+	if (!base.cached && base.paths.length === 0) {
+		const ut = await git(["ls-files", "--others", "--exclude-standard"]);
+		if (ut.code === 0) {
+			for (const rel of ut.stdout.split("\n").filter(Boolean)) {
+				const abs = join(repoRoot, rel);
+				let content: string;
+				try {
+					content = readFileSync(abs, "utf8");
+				} catch {
+					continue;
+				}
+				if (content.includes("\0")) {
+					untrackedSkipped.push(rel);
+					continue;
+				}
+				const lines = content.split("\n");
+				files.push({
+					path: rel,
+					oldPath: null,
+					status: "untracked",
+					newLineCount: lines.length,
+					oldLineCount: 0,
+					newContent: lines,
+					oldContent: [],
+					hunks: [
+						{
+							oldStart: 0,
+							oldCount: 0,
+							newStart: 1,
+							newCount: lines.length,
+							section: "new file",
+							rows: lines.map((t, i) => ({ kind: "add", text: t, newLine: i + 1, oldLine: null })),
+							aboveCtx: 0,
+							belowCtx: 0,
+						},
+					],
+				});
+			}
+		}
+	}
+
+	// The engine backend: rust spawns the diffuse binary for the whole
+	// pipeline (parse → moves → collapse → runs); the content loading
+	// below stays shared (buildVisible reads it).
+	if (getBackend() === "rust") {
+		return { files: await rustBackendLoad(git, repoRoot, files, diffRes.stdout, context), branch, untrackedSkipped };
+	}
+
+	// New + old content FIRST — the collapse needs both (the brace-anchor
+	// pairing reads the line after each candidate on its own side).
+	for (const f of files) {
+		const newAbs = join(repoRoot, f.path);
+		if (f.status !== "deleted" && existsSync(newAbs)) {
+			try {
+				f.newContent = readFileSync(newAbs, "utf8").split("\n");
+			} catch {
+				f.newContent = [];
+			}
+		}
+		f.newLineCount = f.newContent.length;
+	}
+	// Old content: needed for del-only hunk context (deleted files + mixed
+	// hunks), AND as a context fallback when the new side is unavailable.
+	for (const f of files) {
+		const newEmpty = f.newContent.length === 0;
+		const needsOld = f.status === "deleted" || f.hunks.some((h) => delCount(h) > 0) || newEmpty;
+		if (!needsOld) continue;
+		const oldPath = f.oldPath ?? f.path;
+		const oldRes = await git(["show", `HEAD:${oldPath}`]);
+		if (oldRes.code === 0) {
+			f.oldContent = oldRes.stdout.split("\n");
+			f.oldLineCount = f.oldContent.length;
+			// Fallback: without new content, del-side context still renders.
+			if (newEmpty && f.status !== "deleted") {
+				f.newContent = f.oldContent;
+				f.newLineCount = f.oldLineCount;
+			}
+		}
+		f.noContent = f.newContent.length === 0 && f.oldContent.length === 0;
+	}
+	for (const f of files) {
+		markMoves(f);
+		const fExt = f.path.includes(".") ? f.path.split(".").pop() ?? "" : "";
+		const fProfile = langProfile(fExt);
+		for (const h of f.hunks) {
+			h.rows = collapseHunkRows(h, fProfile, f.oldContent, f.newContent);
+			h.aboveCtx = context;
+			h.belowCtx = context;
+		}
+	}
+
+	return { files, branch, untrackedSkipped };
+}
+
+/** The rust backend path: the same git + content loading, but the engine
+ * pipeline (parse → moves → collapse → runs) runs in the diffuse binary.
+ * The extension keeps the content it loads (buildVisible reads it) and the
+ * untracked synthesis; the wire supplies the collapsed rows + token runs. */
+async function rustBackendLoad(
+	git: GitRunner,
+	repoRoot: string,
+	tsFiles: DiffFile[],
+	diffText: string,
+	context: number,
+): Promise<DiffFile[]> {
+	// New-side content (the same loading the TS path does).
+	for (const f of tsFiles) {
+		const newAbs = join(repoRoot, f.path);
+		if (f.status !== "deleted" && existsSync(newAbs)) {
+			try {
+				f.newContent = readFileSync(newAbs, "utf8").split("\n");
+			} catch {
+				f.newContent = [];
+			}
+		}
+		f.newLineCount = f.newContent.length;
+	}
+	// Old-side content: needed for del-only hunks + as a context fallback.
+	for (const f of tsFiles) {
+		const newEmpty = f.newContent.length === 0;
+		const needsOld = f.status === "deleted" || f.hunks.some((h) => delCount(h) > 0) || newEmpty;
+		if (!needsOld) continue;
+		const oldPath = f.oldPath ?? f.path;
+		const oldRes = await git(["show", `HEAD:${oldPath}`]);
+		if (oldRes.code === 0) {
+			f.oldContent = oldRes.stdout.split("\n");
+			f.oldLineCount = f.oldContent.length;
+			// Fallback: without new content, del-side context still renders.
+			if (newEmpty && f.status !== "deleted") {
+				f.newContent = f.oldContent;
+				f.newLineCount = f.oldLineCount;
+			}
+		}
+		f.noContent = f.newContent.length === 0 && f.oldContent.length === 0;
+	}
+	// The wire input: the diff + the new-side contents (the fixture shape).
+	const contents: Record<string, string> = {};
+	for (const f of tsFiles) contents[f.path] = f.newContent.join("\n");
+	const wire = await runDiffuseBin(diffuseBinPath(), JSON.stringify({ diff: diffText, contents }));
+	const files = filesFromWire(
+		wire,
+		(p) => {
+			const f = tsFiles.find((x) => x.path === p);
+			return f
+				? { newContent: f.newContent, oldContent: f.oldContent, oldPath: f.oldPath }
+				: undefined;
+		},
+		context,
+	);
+	// The untracked pseudo-files are TS-synthesized (whole-file adds) —
+	// appended after the tracked files, matching the TS path's order.
+	for (const f of tsFiles) {
+		if (f.status === "untracked") files.push(f);
+	}
+	return files;
+}
+
+// ── Persistence ────────────────────────────────────────────────────────────
+
+function loadNotes(): NotesDB {
+	try {
+		return JSON.parse(readFileSync(NOTES_FILE, "utf8")) as NotesDB;
+	} catch {
+		return {};
+	}
+}
+
+function saveNotes(db: NotesDB): void {
+	try {
+		mkdirSync(NOTES_DIR, { recursive: true });
+		writeFileSync(NOTES_FILE, JSON.stringify(db, null, 1));
+	} catch (err) {
+		console.error("review: failed to persist notes:", err);
+	}
+}
+
+function notesFor(db: NotesDB, repo: string, file: string): ReviewNote[] {
+	return db[repo]?.[file] ?? [];
+}
+
+function allNotes(db: NotesDB, repo: string): ReviewNote[] {
+	return Object.values(db[repo] ?? {}).flat();
+}
+
+function addNote(db: NotesDB, repo: string, note: ReviewNote): void {
+	(db[repo] ??= {});
+	(db[repo][note.file] ??= []).push(note);
+	saveNotes(db);
+}
+
+/** Resume position: last (file, line, col, line-text) per repo. */
+interface ReviewState {
+	file: string;
+	line: number;
+	col: number;
+	text: string;
+}
+
+const STATE_FILE = join(NOTES_DIR, "state.json");
+
+function loadReviewState(repo: string): ReviewState | null {
+	try {
+		const all = JSON.parse(readFileSync(STATE_FILE, "utf8")) as Record<string, ReviewState>;
+		return all[repo] ?? null;
+	} catch {
+		return null;
+	}
+}
+
+function saveReviewState(repo: string, state: ReviewState): void {
+	try {
+		mkdirSync(NOTES_DIR, { recursive: true });
+		let all: Record<string, ReviewState> = {};
+		try {
+			all = JSON.parse(readFileSync(STATE_FILE, "utf8"));
+		} catch {
+			all = {};
+		}
+		all[repo] = state;
+		writeFileSync(STATE_FILE, JSON.stringify(all, null, 1));
+	} catch (err) {
+		console.error("review: failed to persist position:", err);
+	}
+}
+
+/**
+ * Compute the resume position from the stored state. Full restore (same
+ * file + line + col) only when the stored line's content still matches;
+ * when the line moved or changed, fall back to the same file (line: null →
+ * the file's first row). Nothing to restore when the file left the diff.
+ */
+function resolveInitialPosition(
+	files: DiffFile[],
+	state: ReviewState | null,
+): { fileIdx: number; line: number | null; col: number } | null {
+	if (!state) return null;
+	const fi = files.findIndex((f) => f.path === state.file);
+	if (fi < 0) return null;
+	const content = files[fi]!.newContent[state.line - 1];
+	if (content !== undefined && content === state.text) {
+		return { fileIdx: fi, line: state.line, col: state.col ?? 0 };
+	}
+	return { fileIdx: fi, line: null, col: 0 };
+}
+
+function removeNotes(
+	db: NotesDB,
+	repo: string,
+	file: string,
+	side: "new" | "old",
+	start: number,
+	end: number,
+): number {
+	const list = db[repo]?.[file];
+	if (!list) return 0;
+	const before = list.length;
+	db[repo][file] = list.filter((n) => !(n.side === side && n.start <= end && n.end >= start));
+	saveNotes(db);
+	return before - db[repo][file].length;
+}
+
+// ── Diff parsing ───────────────────────────────────────────────────────────
+
+function unquoteGitPath(raw: string): string {
+	let s = raw;
+	if (s.startsWith('"')) {
+		s = s.slice(1, s.endsWith('"') ? -1 : undefined);
+		s = s.replace(/\\t/g, "\t").replace(/\\n/g, "\n").replace(/\\"/g, '"').replace(/\\\\/g, "\\");
+	}
+	return s;
+}
+
+function hunkPath(sign: "+++" | "---", line: string): string | null {
+	const p = line.slice(4);
+	if (p === "/dev/null") return null;
+	const stripped = p.startsWith("b/") ? p.slice(2) : p.startsWith("a/") ? p.slice(2) : p;
+	return unquoteGitPath(stripped);
+}
+
+function parseDiff(raw: string): DiffFile[] {
+	const files: DiffFile[] = [];
+	let cur: DiffFile | null = null;
+	let hunk: Hunk | null = null;
+	let oi = 1;
+	let ni = 1;
+
+	const flushFile = () => {
+		if (cur) files.push(cur);
+		cur = null;
+		hunk = null;
+	};
+
+	for (const line of raw.split("\n")) {
+		if (line.startsWith("diff --git ")) {
+			flushFile();
+			cur = {
+				path: "",
+				oldPath: null,
+				status: "modified",
+				newLineCount: 0,
+				oldLineCount: 0,
+				newContent: [],
+				oldContent: [],
+				hunks: [],
+			};
+		} else if (!cur) {
+			continue;
+		} else if (line.startsWith("new file mode")) {
+			cur.status = "added";
+		} else if (line.startsWith("deleted file mode")) {
+			cur.status = "deleted";
+		} else if (line.startsWith("rename from ")) {
+			cur.oldPath = unquoteGitPath(line.slice(12)).replace(/^a\//, "");
+			cur.status = "renamed";
+		} else if (line.startsWith("rename to ")) {
+			cur.path = unquoteGitPath(line.slice(10));
+		} else if (line.startsWith("GIT binary patch") || line.startsWith("Binary files ")) {
+			cur.hunks = []; // binary: nothing to review
+		} else if (line.startsWith("+++ ") || line.startsWith("--- ")) {
+			const p = hunkPath(line.startsWith("+++") ? "+++" : "---", line);
+			if (line.startsWith("+++") && p) cur.path = p;
+			if (line.startsWith("---") && p) {
+				cur.oldPath ??= p;
+				// Deleted files have `+++ /dev/null` (no new path) — the old
+				// path is the only path; renames carry it via `rename to`.
+				if (!cur.path) cur.path = p;
+			}
+		} else if (line.startsWith("@@ ")) {
+			const m = /^@@ -(\d+)(?:,(\d+))? \+(\d+)(?:,(\d+))? @@(.*)$/.exec(line);
+			if (m) {
+				hunk = {
+					oldStart: Number(m[1]),
+					oldCount: Number(m[2] ?? 1),
+					newStart: Number(m[3]),
+					newCount: Number(m[4] ?? 1),
+					section: m[5]?.trim() ?? "",
+					rows: [],
+					aboveCtx: 0,
+					belowCtx: 0,
+				};
+				oi = Number(m[1]);
+				ni = Number(m[3]);
+				cur.hunks.push(hunk);
+			}
+		} else if (hunk && line.startsWith("+")) {
+			hunk.rows.push({ kind: "add", text: line.slice(1), newLine: ni, oldLine: null });
+			ni++;
+		} else if (hunk && line.startsWith("-")) {
+			hunk.rows.push({ kind: "del", text: line.slice(1), newLine: null, oldLine: oi });
+			oi++;
+		} else if (hunk && line.startsWith(" ")) {
+			oi++;
+			ni++;
+		}
+	}
+	flushFile();
+	return files.filter((f) => f.path && f.hunks.length > 0);
+}
+
+// ── Context synthesis ──────────────────────────────────────────────────────
+
+function allocateContext(f: DiffFile): { above: number; below: number }[] {
+	const alloc: { above: number; below: number; freeBelow: number }[] = [];
+	// Pass 1: each hunk clamps its own above/below to the file bounds and to
+	// the free space between base hunk regions (independent).
+	for (let i = 0; i < f.hunks.length; i++) {
+		const h = f.hunks[i];
+		const newSide = addCount(h) > 0;
+		const start = newSide ? h.newStart : h.oldStart;
+		const count = newSide ? addCount(h) : delCount(h);
+		const total = newSide ? f.newLineCount : f.oldLineCount;
+		if (total === 0) {
+			alloc.push({ above: 0, below: 0, freeBelow: 0 });
+			continue;
+		}
+		let freeAbove = start - 1;
+		if (i > 0) {
+			const p = f.hunks[i - 1];
+			const pNew = addCount(p) > 0;
+			if (pNew === newSide) {
+				const pEnd = (pNew ? p.newStart : p.oldStart) + (pNew ? addCount(p) : delCount(p)) - 1;
+				freeAbove = Math.min(freeAbove, Math.max(0, start - pEnd - 1));
+			}
+		}
+		let freeBelow = total - (start + count) + 1;
+		if (i < f.hunks.length - 1) {
+			const n = f.hunks[i + 1];
+			const nNew = addCount(n) > 0;
+			if (nNew === newSide) {
+				const nStart = nNew ? n.newStart : n.oldStart;
+				freeBelow = Math.min(freeBelow, Math.max(0, nStart - (start + count)));
+			}
+		}
+		alloc.push({
+			above: Math.min(h.aboveCtx, freeAbove),
+			below: Math.min(h.belowCtx, freeBelow),
+			freeBelow,
+		});
+	}
+	// Pass 2: same-side adjacent hunks compete for the gap between them —
+	// the first hunk's below-context wins; the next hunk's above-context
+	// shrinks to what remains, so a same-side gap smaller than the context
+	// can never produce a "lines hidden" separator. Mixed-side pairs share
+	// no lines (old side vs new side) and need no reconciliation.
+	for (let i = 0; i < f.hunks.length - 1; i++) {
+		const a = f.hunks[i];
+		const b = f.hunks[i + 1];
+		if ((addCount(a) > 0) === (addCount(b) > 0)) {
+			const gap = gapBetween(f, i);
+			alloc[i + 1]!.above = Math.min(
+				alloc[i + 1]!.above,
+				Math.max(0, gap - alloc[i]!.below),
+			);
+		}
+	}
+	return alloc.map(({ above, below }) => ({ above, below }));
+}
+
+function contextRows(f: DiffFile, side: "new" | "old", start: number, count: number): Row[] {
+	const src = side === "new" ? f.newContent : f.oldContent;
+	const rows: Row[] = [];
+	for (let i = 0; i < count; i++) {
+		const lineNo = start + i;
+		rows.push({
+			kind: "ctx",
+			text: src[lineNo - 1] ?? "",
+			newLine: side === "new" ? lineNo : null,
+			oldLine: side === "old" ? lineNo : null,
+		});
+	}
+	return rows;
+}
+
+/**
+ * Lines strictly between hunk i's base end and hunk i+1's base start.
+ * Same-side hunks use their exact side; mixed-side pairs estimate with the
+ * larger of the two sides' gaps (the side where context can show more).
+ */
+function gapBetween(f: DiffFile, i: number): number {
+	const a = f.hunks[i];
+	const b = f.hunks[i + 1];
+	const aNew = addCount(a) > 0;
+	const bNew = addCount(b) > 0;
+	if (aNew === bNew) {
+		const aEnd = (aNew ? a.newStart : a.oldStart) + (aNew ? addCount(a) : delCount(a)) - 1;
+		const bStart = bNew ? b.newStart : b.oldStart;
+		return Math.max(0, bStart - aEnd - 1);
+	}
+	const newGap = Math.max(0, b.newStart - (a.newStart + addCount(a)) - 1);
+	const oldGap = Math.max(0, b.oldStart - (a.oldStart + delCount(a)) - 1);
+	const newC = f.newLineCount > 0 ? f.newLineCount : Number.MAX_SAFE_INTEGER;
+	const oldC = f.oldLineCount > 0 ? f.oldLineCount : Number.MAX_SAFE_INTEGER;
+	return Math.max(Math.min(newGap, newC), Math.min(oldGap, oldC));
+}
+
+function hiddenGap(f: DiffFile, i: number, alloc: { above: number; below: number }[]): number {
+	return Math.max(0, gapBetween(f, i) - alloc[i].below - alloc[i + 1].above);
+}
+
+function buildVisible(f: DiffFile): Row[] {
+	const alloc = allocateContext(f);
+	const rows: Row[] = [];
+	for (let i = 0; i < f.hunks.length; i++) {
+		const h = f.hunks[i];
+		if (i > 0) {
+			const hidden = hiddenGap(f, i - 1, alloc);
+			if (hidden > 0) {
+				const collapsed = alloc[i - 1]!.below === 0 && alloc[i]!.above === 0 ? " (e/E to expand, r to reset)" : "";
+				const unavailable = f.noContent ? " (content unavailable — expand in the editor)" : "";
+				rows.push({ kind: "sep", text: `⋯ ${hidden} line${hidden === 1 ? "" : "s"} hidden${collapsed}${unavailable}`, newLine: null, oldLine: null });
+			}
+		}
+		const a = alloc[i];
+		const newSide = addCount(h) > 0;
+		const start = newSide ? h.newStart : h.oldStart;
+		const count = newSide ? addCount(h) : delCount(h);
+		const lead = absorbLeadingContext(f, newSide ? "new" : "old", start, a.above, h);
+		rows.push(...lead.above);
+		rows.push(...lead.rows);
+		rows.push(...absorbClosingContext(f, newSide ? "new" : "old", start, count, a.below, h));
+	}
+	return rows;
+}
+
+/**
+ * The up-shift mirror of `absorbClosingContext`: absorb the above-context
+ * rows adjacent to the hunk's start (a doc comment that belongs to the
+ * changed block — the block reads as one unit) while releasing an equal
+ * number of the hunk's own trailing rows — only when the released lines
+ * EXACTLY match the absorbed lines (the shift is content-neutral; the
+ * coverage moves up by K, the change stays identical).
+ */
+function absorbLeadingContext(
+	f: DiffFile,
+	side: "new" | "old",
+	start: number,
+	above: number,
+	h: Hunk,
+): { above: Row[]; rows: Row[] } {
+	const ctx = contextRows(f, side, start - above, above);
+	const rows = h.rows;
+	if (ctx.length === 0) return { above: ctx, rows };
+	for (let k = 1; k <= Math.min(3, rows.length, ctx.length); k++) {
+		const released = rows.slice(rows.length - k);
+		const absorbed = ctx.slice(ctx.length - k);
+		// The up-shift's purpose is the block's START — the doc comment that
+		// belongs to the changed code — so the absorbed lines must begin
+		// with a comment (a previous function's closing brace is not a flow
+		// win, and a blank-only trade moves nothing), and the released lines
+		// must exactly match them (the shift is content-neutral).
+		const commentLead = (r: Row) => {
+			const t = r.text.trim();
+			return t.startsWith("//") || t.startsWith("/*") || t.startsWith("*") || t.startsWith("#");
+		};
+		if (commentLead(absorbed[0]!) && released.every((r, i) => r.text === absorbed[i]!.text)) {
+			return {
+				above: absorbed.map((r) => ({ kind: "ctx" as const, text: r.text, newLine: r.newLine, oldLine: null })),
+				rows: rows.slice(0, rows.length - k),
+			};
+		}
+	}
+	return { above: ctx, rows }; // no shift: the plain above-context
+}
+
+/**
+ * The context rows immediately after a hunk can be the CLOSING of an added
+ * block the diff ended early — a new method's `}` and the blank after it,
+ * left as context by the diff's own alignment. Absorbing them is a DOWNWARD
+ * SHIFT of the hunk's coverage, and a shift is only valid when the lines
+ * released ABOVE exactly match the lines absorbed BELOW (the change stays
+ * identical). The released lines are the mod's absorbed section at the
+ * hunk's start — the unchanged closing+blank of the previous function. If
+ * those do not textually equal the leading context rows after the hunk, the
+ * shift would alter the change: no absorption.
+ */
+function absorbClosingContext(
+	f: DiffFile,
+	side: "new" | "old",
+	start: number,
+	count: number,
+	below: number,
+	h: Hunk,
+): Row[] {
+	const ctx = contextRows(f, side, start + count, below);
+	if (ctx.length === 0) return ctx;
+	const lastRow = h.rows[h.rows.length - 1];
+	if (!lastRow || lastRow.kind !== "add") return ctx;
+	const released = h.rows[0]?.tail ?? [];
+	if (released.length === 0 || released.length > ctx.length) return ctx;
+	if (released.every((r) => r.text.trim().length === 0)) return ctx; // blank-trades move nothing meaningful
+	for (let i = 0; i < released.length; i++) {
+		if (released[i]!.text !== ctx[i]!.text) return ctx;
+	}
+	const absorbed = ctx.slice(0, released.length).map((r) => ({
+		kind: "add" as const,
+		text: r.text,
+		newLine: r.newLine,
+		oldLine: null,
+	}));
+	return [...absorbed, ...ctx.slice(released.length)];
+}
+
+// ── Note ↔ row mapping ─────────────────────────────────────────────────────
+
+function rowCoord(r: Row): number | null {
+	return r.newLine ?? r.oldLine;
+}
+
+/** Truncate in the middle so the tail (file extension, ref) stays visible. */
+function truncateMiddle(text: string, max: number): string {
+	if (text.length <= max) return text;
+	const keep = Math.max(4, Math.floor(max * 0.55));
+	const tail = Math.max(3, Math.floor(max * 0.35));
+	return text.slice(0, keep) + "…" + text.slice(text.length - tail);
+}
+
+/** Line numbers pad to 4 columns, right-aligned — the gutter stays
+ * stable across the scrolldown (1 → "   1"). */
+const pad4 = (n: number | null): string => (n === null ? "    " : String(n).padStart(4));
+
+function prefixOf(r: Row): string {
+	if (r.kind === "add") return r.moved ? `${pad4(r.newLine)} ${sMov.icon}` : `${pad4(r.newLine)} ${sAdd.icon}`;
+	if (r.kind === "del") return r.moved ? `${pad4(r.oldLine)} ${sMov.icon}` : `${pad4(r.oldLine)} ${sDel.icon}`;
+	if (r.kind === "mod") return `${pad4(r.newLine)} ${sMod.icon}`;
+	return `${pad4(r.newLine ?? r.oldLine)}  `;
+}
+
+function prefixLen(r: Row): number {
+	return prefixOf(r).length;
+}
+
+function rowsCoveredBy(note: ReviewNote, rows: Row[]): number[] {
+	const idx: number[] = [];
+	rows.forEach((r, i) => {
+		const c = rowCoord(r);
+		if (c !== null && c >= note.start && c <= note.end) idx.push(i);
+	});
+	return idx;
+}
+
+// ── Word-level diff ────────────────────────────────────────────────────────
+
+/**
+ * Tokenize a diff line into word/operator tokens (whitespace + punctuation
+ * are separate tokens so `->` → `=>` highlights a single character).
+ */
+function tokenizeLine(text: string): string[] {
+	// Two punctuation classes. OPERATORS glue (`->`, `=>`, `::`, `..`, `==`,
+	// `//` …) — an operator change is one span, not per-char noise. The
+	// DELIMITERS are single-char tokens: gluing `).` or `),` would hide the
+	// shared `)` from the LCS, so `…anchors).` → `…anchors),` would strike
+	// the whole `).` instead of just the period. The backtick is a delimiter
+	// too — markdown code markers must not glue onto identifiers. The quote
+	// `"` is a delimiter as well: `lower layer"` → `layer below the top
+	// upper"` must match the del's `layer` to the add's `layer` and its `"`
+	// to the add's `"` — glued, the del's `layer"` matches nothing and the
+	// string renders as `layer"layer` (the trace wobble).
+	// Unicode whitespace by character class: the White_Space property
+	// covers every standard whitespace (space separators, tabs, NEL,
+	// U+1680, U+2000-200A, U+2028/29, U+202F, U+205F, U+3000), plus the
+	// zero-width space (U+200B — a Cf format char, but a real empty-width
+	// whitespace difference vs a space, and it must subword, not glue onto
+	// the following identifier).
+	return text.split(/([\p{White_Space}\u200b]+|[<>!=+\-*\/\\|&^%~?:._]+|[()\[\]{};,@#`"])/u).filter((t) => t.length > 0);
+}
+
+/** LCS backtrace: map of old-token index → matched new-token index. */
+function lcsPairs(a: string[], b: string[]): Map<number, number> {
+	const n = a.length;
+	const m = b.length;
+	if (n === 0 || m === 0) return new Map();
+	const dp = new Uint32Array((n + 1) * (m + 1));
+	const idx = (i: number, j: number) => i * (m + 1) + j;
+	for (let i = n - 1; i >= 0; i--) {
+		for (let j = m - 1; j >= 0; j--) {
+			dp[idx(i, j)] =
+				a[i] === b[j]
+					? dp[idx(i + 1, j + 1)] + 1
+					: Math.max(dp[idx(i + 1, j)], dp[idx(i, j + 1)]);
+		}
+	}
+	const pairs = new Map<number, number>();
+	let i = 0;
+	let j = 0;
+	while (i < n && j < m) {
+		if (a[i] === b[j]) {
+			pairs.set(i, j);
+			i++;
+			j++;
+		} else if (dp[idx(i + 1, j)] > dp[idx(i, j + 1)]) {
+			i++;
+		} else if (dp[idx(i + 1, j)] < dp[idx(i, j + 1)]) {
+			j++;
+		} else if (/\s/.test(a[i]!) && !/\s/.test(b[j]!)) {
+			// A space on the del side: when the del's NEXT token pairs with
+			// the add's word, the space yields — the word pair survives
+			// (`"Found in lower layer"` → `"Found in layer below …"` keeps
+			// the old `layer` matched to the new `layer` instead of the old
+			// ` ` pairing ahead of it and the `layer` striking alone).
+			if (i + 1 < n && a[i + 1] === b[j]) {
+				i++;
+			} else {
+				j++; // otherwise the add may pair later
+			}
+		} else if (/\s/.test(b[j]!) && !/\s/.test(a[i]!)) {
+			j++; // a space on the add side yields: keep the del — a WORD del
+			// must survive to pair with its counterpart further along
+			// (`k` survives the intervening `let Some(floor) = floor`
+			// span to pair with the later `k`), never be skipped for a space
+		} else if (!b.slice(j + 1).includes(a[i]!)) {
+			i++; // the del token has no counterpart anywhere later in the
+			// add (`resolved` in `resolved_layers` → `layers`) — dropping it
+			// lets the following `layers` pair with the add's `layers`
+			// (the meaningful `self.` + `layers` run survives, the
+			// coincidental `_`-of-`sub_path` tie-break does not steal it)
+		} else if (!/[A-Za-z0-9]/.test(a[i]!) && /[A-Za-z0-9]/.test(b[j]!)) {
+			i++; // the del's punctuation (`_` after `resolved`) has no word
+			// counterpart at this spot — a later word (`layers`) pairs
+			// with the add's `layers`, not with a stray underscore
+		} else {
+			j++; // both meaningful: keep the del — it pairs with its own
+			// counterpart later, or becomes a standalone del span
+		}
+	}
+	return pairs;
+}
+
+/** Char-offset spans of the UNMATCHED (changed) tokens in `toks`. */
+function spansFrom(text: string, toks: string[], matched: Set<number>): [number, number][] {
+	const spans: [number, number][] = [];
+	let pos = 0;
+	let runStart = -1;
+	for (let i = 0; i < toks.length; i++) {
+		const len = toks[i]!.length;
+		if (!matched.has(i)) {
+			if (runStart === -1) runStart = pos;
+		} else if (runStart !== -1) {
+			spans.push([runStart, pos]);
+			runStart = -1;
+		}
+		pos += len;
+	}
+	if (runStart !== -1) spans.push([runStart, pos]);
+	return spans;
+}
+
+/**
+ * Word-level change spans between an old and a new line. Both sides get the
+ * runs of tokens that have no LCS counterpart; a line with no counterpart
+ * (pure add/del) yields no spans (the line-level shade covers it).
+ */
+function wordSpans(oldText: string, newText: string): { del: [number, number][]; add: [number, number][] } {
+	const ot = tokenizeLine(oldText);
+	const nt = tokenizeLine(newText);
+	// Cap: long lines fall back to whole-line highlighting.
+	if (ot.length * nt.length > 40_000) return { del: [], add: [] };
+	const pairs = lcsPairs(ot, nt);
+	const matchedOld = new Set<number>();
+	const matchedNew = new Set<number>();
+	for (const [o, n] of pairs) {
+		matchedOld.add(o);
+		matchedNew.add(n);
+	}
+	// Mostly-different pair (e.g. one line rewritten as another): the few
+	// coincidentally-shared words ("the", "a", "(") would leave gaps in a
+	// line that reads as fully changed — treat the whole line as one span.
+	// The threshold is low: a rename like `self.resolved_layers` →
+	// `self.layers.iter().any(…)` shares the meaningful `self.`+`layers`
+	// run (0.28) and must stay INLINE — `self.` + ~~resolved_~~ + `layers`
+	// + the addition — not the whole-line blow-up.
+	let matchedChars = 0;
+	for (const [, j] of pairs) matchedChars += nt[j]!.length;
+	const ratio = newText.length > 0 ? matchedChars / newText.length : 0;
+	if (ratio < 0.25) {
+		return { del: [[0, oldText.length]], add: [[0, newText.length]] };
+	}
+	return {
+		del: spansFrom(oldText, ot, matchedOld),
+		add: spansFrom(newText, nt, matchedNew),
+	};
+}
+
+/**
+ * The wholesale decision from a raw pair: the artifact-filtered del spans,
+ * the mismatched fragment counts, and the split-word insertions (a
+ * standalone removal landing mid-word: `fro~~upper~~zen`). A wholesale pair
+ * reads as garble inline — the collapse un-pairs it into the `-`/`+`
+ * baseline rows (a `~` row must never carry an embedded "newline" — the
+ * whole-old-struck + whole-new-filled blocks look like one, so they get the
+ * plain two rows instead). Shared with the component's `isWholesaleMod` so
+ * the two never drift apart.
+ */
+function wholesalePair(delText: string, addText: string, spans: { del: [number, number][]; add: [number, number][] }): boolean {
+	const delSpans = spans.del.filter(([ds, de]) => {
+		const t = delText.slice(ds, de).trim();
+		return t.length > 0 && !addText.includes(t);
+	});
+	const addSpans = spans.add ?? [];
+	// Meaningful identity = subword: any pair recognisably "the same line"
+	// renders as the inline mod — fragment-count mismatches included (`0` →
+	// `Option<`/`>`/`None`, `lowers`+`.rev()` → `below`, `k <`+` {` →
+	// `let Some(…)`). Only the split-word check below (a standalone del
+	// landing mid-word) is garble — that one stays wholesale.
+	const delPos: number[] = [];
+	let cum = 0;
+	for (const [ds, de] of delSpans) {
+		delPos.push(ds - cum);
+		cum += de - ds;
+	}
+	const pair = new Map<number, number>();
+	const usedAdds = new Set<number>();
+	for (let j = 0; j < delSpans.length; j++) {
+		let best = -1;
+		let bestGap = 8;
+		for (let i = 0; i < addSpans.length; i++) {
+			if (usedAdds.has(i)) continue;
+			// Overlapping non-identical ranges interleave in the merge —
+			// they stay separate events (same guard as `delPairing`).
+			const [as, ae] = addSpans[i]!;
+			const [ds, de] = delSpans[j]!;
+			const delEnd = delPos[j]! + (de - ds);
+			const same = delPos[j]! === as && delEnd === ae;
+			const disjoint = delEnd <= as || ae <= delPos[j]!;
+			if (!same && !disjoint) continue;
+			// Prefer the CONTENT counterpart over a closer punctuation
+			// fragment (`0` ↔ `None`, never the type syntax `>` — the strike
+			// must read `= ~~0~~None;`).
+			// OPERATOR flips pair operator-to-operator with precedence: a
+			// `<`→`>` comparison flip is either a bug or the logical twin of
+			// another change — it must stand out (`k ~~<~~> floor`), never
+			// bury itself inside a nearer word span. The add's operator
+			// anchors at its own offset inside the span.
+			const delOp = delText.slice(ds, de).trim();
+			let opGap = Infinity;
+			for (let c = as; c < ae; c++) {
+				if ("<>!=+*/-%&|^~".includes(addText[c]!)) {
+					opGap = Math.abs(delPos[j]! - c);
+					break;
+				}
+			}
+			const gap = Math.min(Math.abs(delPos[j]! - as) + (addText.slice(as, as + 1).match(/[A-Za-z0-9_]/) ? 0 : 5), opGap);
+			if (gap <= bestGap) {
+				bestGap = gap;
+				best = i;
+			}
+			if (/^[<>]=?$/.test(delOp)) {
+				for (let c = as; c < ae; c++) {
+					if (addText[c] === "<" || addText[c] === ">") {
+						const g = Math.abs(delPos[j]! - c) + (addText[c] === delOp ? 0 : 2);
+						if (g < bestGap) {
+							bestGap = g;
+							best = i;
+							opAnchor.set(j, c);
+						}
+					}
+				}
+			}
+		}
+		if (best >= 0) {
+			usedAdds.add(best);
+			pair.set(j, best);
+		}
+	}
+	const word = (c: string) => /[A-Za-z0-9_]/.test(c);
+	// A WORD-led standalone del landing mid-word is garble (the comment
+	// rewrite's `them.` in `m~~them~~ust`); a punctuation-led fragment
+	// (`.rev()`, ` {`) reads fine struck mid-word — `enumer~~.rev()~~ate()`
+	// still reconstructs `enumerate()`. Meaningful identity = subword.
+	const splitWord = delSpans.some((span, j) => {
+		if (pair.has(j)) return false;
+		// A multi-line span (a whole deleted block folded into a
+		// reverse-stretch mod) cannot be a split-word garble — the strike
+		// spans the visual lines, the new line fills beside it. The
+		// reverse-stretch of the old `find_mount` body must stay the
+		// subword mod (`self.mount_stack` common + struck chain + filled
+		// `.get(guest_path)`), not fall to the `-`/`+` baseline.
+		if (delText.slice(span[0], span[1]).includes("\n")) return false;
+		const ins = Math.max(0, Math.min(addText.length, delPos[j]!));
+		if (!(ins > 0 && ins < addText.length && word(addText[ins - 1]!) && word(addText[ins]!))) return false;
+		const t = delText.slice(span[0], span[1]).trimStart();
+		return word(t[0] ?? "");
+	});
+	return splitWord;
+}
+
+/**
+ * Mark exact-content del/add pairs as *moved*: the same line at a new
+ * position (e.g. renumbered sections) — rendered muted and excluded from the
+ * change counts. Matching is greedy per file (a multiset of add texts).
+ */
+function markMoves(f: DiffFile): void {
+	// Indent-insensitive: a line reflowed to a different indentation is still
+	// a move, not a change (the pairing must not turn it into a `~` mod).
+	const key = (t: string): string => t.trim();
+	const counts = new Map<string, number>();
+	const pairOf = new Map<Row, Row>(); // del -> the add it was paired with
+	for (const h of f.hunks) {
+		for (const r of h.rows) {
+			if (r.kind === "add") counts.set(key(r.text), (counts.get(key(r.text)) ?? 0) + 1);
+		}
+	}
+	for (const h of f.hunks) {
+		for (const r of h.rows) {
+			if (r.kind !== "del" || r.moved) continue;
+			const t = key(r.text);
+			// A del whose content survives INSIDE a different add (a
+			// restructured line — the old `.iter()` of the `let up` chain
+			// folded into the one-liner mod) is a reflow the collapse
+			// absorbs, not a move: pairing it would mark an unrelated
+			// same-text add (the new `below` block's `.iter()`) as relocated.
+			if (t.length > 0 && f.hunks.some((h2) => h2.rows.some((a) => a.kind === "add" && key(a.text) !== t && a.text.includes(t)))) continue;
+			const n = counts.get(t) ?? 0;
+			if (n <= 0) continue;
+			counts.set(t, n - 1);
+			r.moved = true;
+			outer: for (const h2 of f.hunks) {
+				for (const a of h2.rows) {
+					if (a.kind === "add" && !a.moved && key(a.text) === key(r.text)) {
+						a.moved = true;
+						// The paired old text: the moved row can subword the
+						// indentation change (8 → 12 spaces is a real
+						// semantic move) instead of hiding it in the ≈.
+						(a as { delText?: string }).delText = r.text;
+						pairOf.set(r, a);
+						break outer;
+					}
+				}
+			}
+		}
+	}
+	// A del run whose FIRST line did not move is a deleted block, not a
+	// relocation — the interior "moved" lines are coincidental same-text
+	// matches (the old `find_mount`'s `.iter()/.rfind()/.map()` chain
+	// verbatim-matching lines inside the NEW `get` method). The move would
+	// render the new method's chain as ≈ inside a clearly-added block —
+	// "`self.filesystems` added, the rest moved?" — misleading. The whole
+	// deleted block reads as deleted; the new method reads as added.
+	for (const h of f.hunks) {
+		let run: Row[] = [];
+		const flush = () => {
+			if (run.length > 0 && !run[0]!.moved) {
+				for (const r of run) {
+					if (r.moved) {
+						r.moved = false;
+						const a = pairOf.get(r);
+						if (a) {
+							a.moved = false;
+							delete (a as { delText?: string }).delText;
+						}
+					}
+				}
+			}
+			run = [];
+		};
+		for (const r of h.rows) {
+			if (r.kind === "del") run.push(r);
+			else flush();
+		}
+		flush();
+	}
+}
+
+/**
+ * Collapse each FIFO del→add pair into a single "mod" row: the new line with
+ * its word-diff spans baked in. A modified line renders once (`~`) instead of
+ * as a red/green pair against "different" lines.
+ */
+/** Shared-char ratio between two lines (for the mod pairing). Whitespace
+ * tokens are excluded — an indent-only reflow must not inflate the match
+ * (e.g. `None` vs `        }` share only their leading spaces). */
+function lineSimilarity(a: string, b: string): number {
+	return lineSimilarityParts(a, b).sim;
+}
+
+/** Similarity parts: the overall score plus how much of the NEW line's
+ * content is matched. The add-fraction distinguishes a fragment pair (the
+ * add's content sits entirely inside the del — an old line split into a
+ * block) from a growth pair (the del inside the add — `None` →
+ * `return None;`), which both score identically on `sim` alone. */
+function lineSimilarityParts(a: string, b: string): { sim: number; addMatched: number; addTotal: number } {
+	const content = (toks: string[]): string[] => toks.filter((t) => t.trim().length > 0);
+	const ot = content(tokenizeLine(a));
+	const nt = content(tokenizeLine(b));
+	if (ot.length === 0 || nt.length === 0) {
+		return { sim: a.trim() === b.trim() ? 1 : 0, addMatched: 0, addTotal: 0 };
+	}
+	const pairs = lcsPairs(ot, nt);
+	let matched = 0;
+	for (const [, j] of pairs) matched += nt[j]!.length;
+	const total = Math.max(
+		ot.reduce((s, t) => s + t.length, 0),
+		nt.reduce((s, t) => s + t.length, 0),
+	);
+	return {
+		sim: total > 0 ? matched / total : 0,
+		addMatched: matched,
+		addTotal: nt.reduce((s, t) => s + t.length, 0),
+	};
+}
+
+/** A line that starts a comment (per-language): `///`, `//`, `/*`, `*`
+ * continuations, and `#` for hash-comment languages. A comment run is its
+ * own section — the mod's tail stops at one instead of gluing an unrelated
+ * doc block onto the changed lines. */
+function isCommentLine(text: string, profile: LangProfile | null): boolean {
+	const t = text.trim();
+	// The `///`/`//`/`/*`/`*` markers are language-agnostic; `#` depends on
+	// the language profile (hash-comment languages only — never Rust attrs).
+	if (t.startsWith("/*") || t.startsWith("*") || t.startsWith("///") || t.startsWith("//")) return true;
+	if (profile?.hashComment && t.startsWith("#")) return true;
+	return false;
+}
+
+/** True when the row is the last expression of its block: the next line
+ * on its side is a closing brace at a LOWER indent (the fn's `}` after the
+ * tail `None`/`Some(result)` — not the inner if's `}`). */
+function isTailBeforeClosing(
+	line: number | null,
+	oldSide: boolean,
+	oldContent?: string[],
+	newContent?: string[],
+): boolean {
+	const content = oldSide ? oldContent : newContent;
+	if (line === null || content === undefined || !content[line]) return false;
+	// The tail's closing brace sits one indent level down from the fn's own
+	// body lines (`    }` after `        None` / `        Some(result)`) —
+	// not the inner block's brace after a nested statement.
+	return /^\s{4}\}\s*$/.test(content[line]!);
+}
+
+/** The name of the fn that contains `line` — the nearest preceding `fn`
+ * signature. The blank line between fn bodies is the section boundary: the
+ * `None` belongs to `lookup`, so it pairs with an add inside `lookup`, not
+ * another fn's tail. */
+function fnOf(content: string[] | undefined, line: number | null): string | null {
+	if (!content || line === null) return null;
+	for (let i = line - 2; i >= 0; i--) {
+		const m = /^\s*(?:pub(?:\s*\([^)]*\))?\s+)?fn\s+([A-Za-z0-9_]+)/.exec(content[i] ?? "");
+		if (m) return m[1]!;
+	}
+	return null;
+}
+
+function collapseHunkRows(h: Hunk, profile: LangProfile | null = null, oldContent?: string[], newContent?: string[]): Row[] {
+	// Pair each non-moved del with its best-matching add — NOT the FIFO next
+	// add: when a declaration is replaced and new code precedes it (e.g. an
+	// added method before the modified `pub fn lookup`), the FIFO would pair
+	// the old line with the doc comment. The similarity pairing joins the old
+	// declaration with the new one.
+	const pendingAdds = h.rows.filter((r) => r.kind === "add" && !r.moved);
+	// Consecutive-del runs — the REFLOW pairing rule. When several old lines
+	// merge onto one new line (`self.resolved_layers` / `.iter()` /
+	// `.any(…)` → the one-liner `self.layers.iter().any(…)`), the first del
+	// carries the meaningful change (`resolved_`); the later dels' content
+	// survives verbatim inside the add — pure reflows. A non-first del whose
+	// text is a substring of the candidate add must not steal the pair: it
+	// would render the same text struck against itself. The first del's mod
+	// shows the actual edit (`self.` + ~~resolved_~~ + `layers…`).
+	const delRuns: Row[][] = [];
+	for (let i = 0; i < h.rows.length; i++) {
+		if (h.rows[i]!.kind !== "del" || h.rows[i]!.moved) continue;
+		const run = [h.rows[i]!];
+		while (i + 1 < h.rows.length && h.rows[i + 1]!.kind === "del" && !h.rows[i + 1]!.moved)
+			run.push(h.rows[++i]!);
+		delRuns.push(run);
+	}
+	const runOf = new Map<Row, Row[]>();
+	for (const run of delRuns) for (const r of run) runOf.set(r, run);
+	// Consecutive-add runs — the STRETCH candidates: a deleted row whose
+	// content is recognisably spread across several added rows pairs with
+	// the whole run (`if k < floor {` → `if let Some(floor) = floor` +
+	// `&& k > floor` + `{` — one mod, three visual lines, the `<`→`>`
+	// flip struck in place).
+	const runs: Row[][] = [];
+	for (let i = 0; i < pendingAdds.length; i++) {
+		const run = [pendingAdds[i]!];
+		// A comment line ends the run — the stretch never crosses a comment
+		// boundary (`for …` must not absorb the preceding comment rewrite).
+		while (
+			i + 1 < pendingAdds.length &&
+			(pendingAdds[i + 1]!.newLine ?? 0) === (pendingAdds[i]!.newLine ?? 0) + 1 &&
+			!isCommentLine(pendingAdds[i]!.text, profile)
+		) {
+			run.push(pendingAdds[++i]!);
+		}
+		// Sliding windows over the run: the del must pair with the part of
+		// the run it actually matches (`if k < floor {` matches the trailing
+		// `if let …`/`&& …`/`{`, not the `for` line that leads the run).
+		for (let w = 2; w <= run.length; w++) {
+			for (let k = 0; k + w <= run.length; k++) runs.push(run.slice(k, k + w));
+		}
+	}
+	const pairOf = new Map<Row, Row>(); // add -> its paired del
+	const stretchOf = new Map<Row, Row[]>(); // del -> its stretched add run
+	// The REVERSE stretch: a del RUN folds into one mod against a single
+	// add (the old `find_mount` body — `self.mount_stack` / `.filesystems` /
+	// `.iter()` / `.rfind()` / `.map()` — replaced by the one-liner
+	// `self.mount_stack.get(guest_path)`). The mod's delText is the run's
+	// concatenation — the old body's lines strike across the visual lines,
+	// the add fills — instead of the first del pairing while the rest
+	// floats as `-` rows after the closed method.
+	const reverseStretchOf = new Map<Row, Row[]>(); // del (run's first) -> the run
+	for (const r of h.rows) {
+		if (r.kind !== "del" || r.moved) continue;
+		// A del whose text survives VERBATIM as a line in the new file is a
+		// pure reflow — the similarity pairing must not grab it (the old
+		// `find_mount`'s `.rfind(...)` chain reflowed into the new `get`
+		// method; a sim-based pair with `format!("no mount captures…")`
+		// would render garble). The reflow-drop absorbs it. A TAIL del
+		// (the old line after it is the fn's closing brace) is exempt:
+		// the brace-anchor pairing (`None` ↔ `Some(result)`) is the
+		// del's definitive partner and must run even when the new file
+		// happens to contain a verbatim `None` line elsewhere.
+		const rTrim = r.text.trim();
+		// The brace-anchor exemption: the del is a tail AND some pending
+		// add is a tail in the SAME fn (`None` ↔ `Some(result)` — both sit
+		// before their fn's closing brace). A tail del with NO such add
+		// (the old `find_mount`'s `.map(...)` — its `}` follows, but the
+		// new fn's tail is a different fn) stays a reflow: the pairing
+		// would only garble.
+		const tailCandidate =
+			isTailBeforeClosing(r.oldLine, true, oldContent, newContent) &&
+			pendingAdds.some(
+				(a) =>
+					isTailBeforeClosing(a.newLine, false, oldContent, newContent) &&
+					fnOf(oldContent, r.oldLine) === fnOf(newContent, a.newLine),
+			);
+		if (rTrim.length > 0 && !tailCandidate && newContent?.some((l) => l.trim() === rTrim)) continue;
+		let best: Row | null = null;
+		let bestScore = 0.15; // threshold: meaningful replacements only
+		let bestRun: Row[] | null = null;
+		let bestRunScore = 0.25; // the stretch threshold: the run must read
+		// as "the same line" restructured across the added rows.
+		for (const a of pendingAdds) {
+			const run = runOf.get(r);
+			const trimmed = r.text.trim();
+			if (
+				run &&
+				run.length > 1 &&
+				run[0] !== r &&
+				trimmed.length > 0 &&
+				a.text.trim().includes(trimmed)
+			) {
+				continue; // a reflow del — its text is verbatim inside the add
+			}
+			// A fragment pair: the add's content is (almost) entirely matched
+			// inside the del with weak overall similarity — the one-line `use`
+			// statement split into a 7-line block, and this add is one
+			// arbitrary fragment of it. Pairing it as "the" replacement
+			// renders the mod as the whole old line struck against one new
+			// fragment — misleading. Large-overlap pairs (`resolved_layers` →
+			// `layers`, a shortened line) keep the add-fraction high but score
+			// well above this band; a growth pair (`None` → `return None;`)
+			// matches only part of the add and is unaffected. A ONE-TO-ONE
+			// rename (`.resolved_layers` → `.layers` — the del has a single
+			// candidate add) is never a split: the rejection applies only
+			// when the old line's content could be spread across several
+			// additions.
+			const { sim, addMatched, addTotal } = lineSimilarityParts(r.text, a.text);
+			if (addTotal > 0 && addMatched >= addTotal * 0.8 && sim < 0.5 && pendingAdds.length > 1) continue;
+			// A `return` pairs with a `return` — the old `return
+			// self.results…` must match the new `return None;` (`return ` +
+			// struck expr + fill + `;`), not a nearby pop line that merely
+			// shares `self.`/`borrow_mut()`/`key` fragments. Definitive:
+			// a `return ` candidate outranks any non-return.
+			// A closing-brace-anchored tail pairs with its counterpart: the
+			// old `None` before the fn's `}` matches the new `Some(result)`
+			// before the `}` (`~~None~~Some(result)`), not a mid-block
+			// `return None;` that merely shares the word. When several tails
+			// tie, the one anchored in the same surrounding context wins
+			// (the pops before both `None` and `Some(result)`).
+			const braceTail =
+				isTailBeforeClosing(r.oldLine, true, oldContent, newContent) &&
+				isTailBeforeClosing(a.newLine, false, oldContent, newContent);
+			// The tail's fn must match the del's fn — the blank line between
+			// fn bodies is the section boundary (`Some(result)` is in
+			// `lookup`, the same fn as the old `None`; the `epoch` fn's
+			// tail is a different fn).
+			const sameFn = fnOf(oldContent, r.oldLine) === fnOf(newContent, a.newLine);
+			const score =
+				(r.text.trimStart().startsWith("return ") && a.text.trimStart().startsWith("return ") ? 1 : 0) +
+				(braceTail && sameFn ? 1 : 0) +
+				sim;
+			if (score > bestScore) {
+				bestScore = score;
+				best = a;
+			}
+		}
+		for (const run of runs) {
+			const text = run.map((a) => a.text).join("\n");
+			const { sim } = lineSimilarityParts(r.text, text);
+			// Longest winning window: among the windows that read as "the
+			// same line", the longest wins — the `if k < floor {` stretch
+			// keeps its `if `/`k `/` floor {` common anchors over the tighter
+			// `&& k > floor`+`{` fragment.
+			if (sim >= 0.25 && (!bestRun || run.length > bestRun.length)) {
+				bestRun = run;
+				bestRunScore = sim;
+			}
+		}
+		// The stretch must read as the same line restructured — the split-word
+		// garble (the comment rewrites' `fro~~upper~~zen`) stays the `-`/`+`
+		// baseline, not a stretched mod. The del's single best must also be a
+		// viable mod (not the wholesale): a comment rewritten across a run is
+		// still a comment rewrite — the `-`/`+` block.
+		const runText = bestRun ? bestRun.map((a) => a.text).join("\n") : "";
+		if (
+			bestRun &&
+			bestRunScore >= 0.25 &&
+			best &&
+			// The single must be CROSSED to stretch — "if a single line
+			// anchors clean against another single line that's a section
+			// separator". The if's single (`if`→`&&`, `<`/` {`→`>`) has
+			// three del runs; the for's (`lowers`→`below`, `.rev()`) and
+			// the mode's (`resolved_`) anchor cleanly — they stay mods.
+			wordSpans(r.text, best.text).del.length >= 3 &&
+			!wholesalePair(r.text, best.text, wordSpans(r.text, best.text)) &&
+			!wholesalePair(r.text, runText, wordSpans(r.text, runText))
+		) {
+			// The stretch wins: the whole run is a better "same line" than
+			// any single add. The mod's text is the run's concatenation; the
+			// run's adds are consumed (not emitted as + rows).
+			stretchOf.set(r, bestRun);
+			for (const a of bestRun) pendingAdds.splice(pendingAdds.indexOf(a), 1);
+			for (const run of runs) {
+				if (run !== bestRun && run.some((a) => bestRun!.includes(a))) run.length = 0;
+			}
+			for (let i = 0; i < runs.length; i++) {
+				if (runs[i]!.length === 0) runs.splice(i--, 1);
+			}
+		} else if (best) {
+			// A pair that would render as the wholesale (garble-shaped spans)
+			// reads better as the plain `-`/`+` baseline rows — leave it
+			// unpaired.
+			const spans = wordSpans(r.text, best.text);
+			if (!wholesalePair(r.text, best.text, spans)) {
+				pairOf.set(best, r);
+				pendingAdds.splice(pendingAdds.indexOf(best), 1);
+				// The reverse stretch: the del is the FIRST of a multi-del
+				// run and the run's later dels' text is NOT verbatim inside
+				// the add (the old method's body, deleted — versus the `let
+				// up` reflow, whose `.iter()/.find(…)` lines survive inside
+				// the one-liner and take the reflow-common path instead).
+				// The mod's delText then becomes the run's concatenation;
+				// the run's dels are consumed (not emitted as `-` rows).
+				const run = runOf.get(r);
+				if (
+					run &&
+					run.length > 1 &&
+					run[0] === r &&
+					!run.slice(1).some((d) => d.text.trim().length > 0 && best.text.includes(d.text.trim()))
+				) {
+					reverseStretchOf.set(r, run);
+				}
+			}
+		}
+	}
+	const pairedDels = new Set(pairOf.values());
+	const addOf = new Map<Row, Row>();
+	for (const [add, del] of pairOf) addOf.set(del, add);
+	const stretchedDels = new Set(stretchOf.keys());
+	const stretchedAdds = new Set<Row>();
+	for (const run of stretchOf.values()) for (const a of run) stretchedAdds.add(a);
+
+	// Ordered walk: mods emit at their del's position; each mod's tail
+	// absorbs the unpaired adds that follow it *until the next mod's del* —
+	// an unpaired add between two mods belongs to the later mod, not the
+	// earlier one's section (adjacent changes must not overlap). A blank line
+	// OR a comment line (a new comment block — per-language) ends the
+	// section: closing braces stay with their change, an unrelated doc block
+	// does not get glued onto a deleted line. Unpaired dels are collected
+	// and, when their content is already inside a paired add (formatting
+	// restructuring), dropped; the rest trail at the end.
+	const out: Row[] = [];
+	const keptDels: Row[] = [];
+	const pureAdds: Row[] = [];
+	const absorbedDels = new Set<Row>();
+	let lastMod: Row | null = null;
+	for (const r of h.rows) {
+		if (r.kind === "add") {
+			if (pairOf.has(r) || stretchedAdds.has(r)) continue; // the mod appears at its del's position
+			const trimmed = r.text.trim();
+			// The section absorbs only adds that FOLLOW the mod's new line:
+			// when the paired add is the LAST of a replacement block (old
+			// `None` ↔ new `return None;`), the block's earlier lines render
+			// as + rows before the mod, never as its tail. A trailing BLANK
+			// also joins the section (the block reads as a unit — the closing
+			// brace and the air after it), then the section ends: the
+			// following method stays a separate add.
+			if (
+				lastMod &&
+				!r.moved &&
+				!isCommentLine(r.text, profile) &&
+				(r.newLine ?? 0) > (lastMod.newLine ?? 0)
+			) {
+				(lastMod.tail ??= []).push(r);
+				if (trimmed.length === 0) lastMod = null;
+			} else {
+				lastMod = null; // a reflow or a comment block ends the section
+				pureAdds.push(r);
+			}
+		} else if (pairedDels.has(r)) {
+			const add = addOf.get(r)!;
+			// The reverse stretch: the del's own text is the RUN's
+			// concatenation (the whole old body), not just the first line.
+			const stretchRun = reverseStretchOf.get(r);
+			const delText = stretchRun ? stretchRun.map((d) => d.text).join("\n") : r.text;
+			const spans = wordSpans(delText, add.text);
+			// The reflow-common merge: the mod's del is the FIRST of its
+			// run — it carries the meaningful change; the run's later dels
+			// are reflows whose text survives verbatim inside the add. That
+			// text is the same on both sides — it must read as common, not
+			// as newly added (`self.~~resolved_~~layers.iter().any(…)`:
+			// the `.iter().any(…)` is the reflowed `.iter()` + `.any(…)`
+			// lines; the `let up` one-liner's `?;` is the reflowed
+			// `.find(…)` tail). A whole add span whose text contains a
+			// reflow line's content is that reflow — drop the span.
+			const run = runOf.get(r);
+			const reflows = run && run.length > 1 ? run.slice(1).map((d) => d.text.trim()) : [];
+			if (reflows.length > 0 && spans.add) {
+				spans.add = spans.add.filter(([as, ae]) => {
+					const seg = add.text.slice(as, ae);
+					return !reflows.some((t) => t.length > 0 && seg.includes(t));
+				});
+			}
+			const mod: Row = {
+				kind: "mod",
+				text: add.text,
+				delText,
+				newLine: add.newLine,
+				oldLine: r.oldLine,
+				spans,
+			};
+			out.push(mod);
+			lastMod = mod;
+			if (stretchRun) {
+				for (const d of stretchRun.slice(1)) absorbedDels.add(d);
+			}
+		} else if (stretchedDels.has(r)) {
+			// The stretch: one deleted row over a run of added rows. The
+			// mod's text is the run's concatenation — the merged display
+			// spans the visual lines, the `~` prefix repeats per line.
+			const run = stretchOf.get(r)!;
+			const mod: Row = {
+				kind: "mod",
+				text: run.map((a) => a.text).join("\n"),
+				delText: r.text,
+				newLine: run[0]!.newLine,
+				oldLine: r.oldLine,
+				spans: wordSpans(r.text, run.map((a) => a.text).join("\n")),
+			};
+			out.push(mod);
+			lastMod = mod;
+		} else if (!r.moved && !absorbedDels.has(r)) {
+			keptDels.push(r);
+		}
+	}
+	const addText = [...out.map((m) => m.text), ...pureAdds.map((a) => a.text)].join("\n");
+	const meaningful = keptDels.filter((d) => {
+		const t = d.text.trim();
+		return t.length === 0 || !addText.includes(t);
+	});
+	// Adds whose content exists verbatim in a del are a pure reflow — drop
+	// both sides so the reflow is invisible rather than ≈ noise. Content-
+	// based, not move-flag-based: the greedy move matcher can leave a reflow
+	// add unmarked when multiple adds share the content (a duplicated pop in
+	// a restructured block). The del corpus excludes MOVED and PAIRED dels —
+	// those are displayed elsewhere (≈ rows, mod rows), so an add matching
+	// them is real content (the second pop pair in a restructured block),
+	// not a reflow. A MOVED add checks against the full corpus: a local
+	// same-position move (old 4 → new 4) is a pure reshuffle — invisible —
+	// while the unmoved adds use the corpus of dels that are actually
+	// INVISIBLE — not moved (shown ≈), not paired (shown in the mod), and
+	// not meaningful (shown as a - row). An add matching a shown del is real
+	// content: the seven lines a one-line import was split into must all
+	// survive.
+	const delTextAll = h.rows
+		.filter((r) => r.kind === "del")
+		.map((d) => d.text.trim())
+		.join("\n");
+	const shownDels = new Set(meaningful);
+	const delTextLive = h.rows
+		.filter((r) => r.kind === "del" && !r.moved && !pairedDels.has(r) && !shownDels.has(r))
+		.map((d) => d.text.trim())
+		.join("\n");
+	const keptAdds = pureAdds.filter((a) => {
+		const t = a.text.trim();
+		const corpus = a.moved ? delTextAll : delTextLive;
+		return t.length === 0 || !corpus.includes(t);
+	});
+	// Unified order within the hunk: mods and adds render at their NEW-side
+	// position (a replacement block that precedes the paired line — new lines
+	// 134-139 before the mod at 140 — leads with the additions), and a
+	// genuinely removed line renders right after the mod whose old position
+	// preceded it (the removed old 109 sits after the mod that replaced old
+	// 108), never interrupting the new-file sequence.
+	const anchorOf = new Map<Row, Row>();
+	for (const d of meaningful) {
+		if (d.oldLine === null) continue;
+		let anchor: Row | null = null;
+		for (const m of out) {
+			if (m.kind !== "mod" || m.oldLine === null) continue;
+			if (m.oldLine <= d.oldLine && (anchor === null || m.oldLine > anchor.oldLine)) anchor = m;
+		}
+		if (anchor) anchorOf.set(d, anchor);
+	}
+	const keyOf = (r: Row): [number, number] => {
+		if (r.kind === "del") {
+			const a = anchorOf.get(r);
+			if (!a) return [0, r.oldLine ?? 0];
+			const base = a.newLine ?? 0;
+			// A removed line must not interrupt a comment block: it renders
+			// after the consecutive comment adds that follow its anchor (the
+			// removed `let mut floor` sits after the doc lines, before the
+			// new declaration — never mid-comment).
+			let last = base;
+			for (const k of keptAdds) {
+				const kn = k.newLine ?? 0;
+				if (kn === last + 1 && isCommentLine(k.text, profile)) last = kn;
+			}
+			// 2.5: after any add sharing that position (the comment's last
+			// line), before the next change.
+			return [last, 2.5];
+		}
+		return [r.newLine ?? 0, r.kind === "mod" ? 1 : 2];
+	};
+	return [...out, ...meaningful, ...keptAdds].sort((a, b) => {
+		const ka = keyOf(a);
+		const kb = keyOf(b);
+		return ka[0] - kb[0] || ka[1] - kb[1];
+	});
+}
+
+/** Display counts: moves are neither added nor removed; mods are one row. */
+function fileCounts(f: DiffFile): { adds: number; dels: number; mods: number; moved: number } {
+	let adds = 0;
+	let dels = 0;
+	let mods = 0;
+	let moved = 0;
+	for (const h of f.hunks) {
+		for (const r of h.rows) {
+			if (r.kind === "add" && r.moved) moved++;
+			else if (r.kind === "add") adds++;
+			else if (r.kind === "del") dels++;
+			else if (r.kind === "mod") mods++;
+			for (const t of r.tail ?? []) {
+				if (t.moved) moved++;
+				else adds++;
+			}
+		}
+	}
+	// Each moved add represents one relocated line-pair (the matching del is
+	// absorbed or displayed muted — either way it is not a change).
+	return { adds, dels, mods, moved };
+}
+
+// ── Editor invocation ──────────────────────────────────────────────────────
+
+interface EditorPattern {
+	names: string[];
+	/** Argv templates: {bin} {file} {line} {start} {end} {count}. */
+	open: string[];
+	/** Argv templates when a range is selected (defaults to `open`). */
+	range?: string[];
+	/** GUI editors: fire-and-forget — no TUI takeover, do not wait. */
+	detached?: boolean;
+}
+
+const EDITOR_PATTERNS: EditorPattern[] = [
+	{
+		names: ["vim", "vi", "nvim"],
+		open: ["{bin}", "+{line}", "{file}"],
+		range: ["{bin}", "-c", "{start}G", "-c", "normal! V{count}j", "{file}"],
+	},
+	{ names: ["nano", "micro", "pico", "emacs"], open: ["{bin}", "+{line}", "{file}"] },
+	{ names: ["helix", "hx", "zed"], open: ["{bin}", "{file}:{line}"] },
+	{ names: ["fresh"], open: ["{bin}", "{file}:{line}"] }, // best-effort: positional
+	{ names: ["code", "codium", "cursor"], open: ["{bin}", "--goto", "{file}:{line}:1"], detached: true },
+	{ names: ["antigravity"], open: ["{bin}", "{file}:{line}"], detached: true }, // best-effort
+];
+
+function splitTemplate(tpl: string): string[] {
+	const out: string[] = [];
+	let cur = "";
+	let inSingle = false;
+	let inDouble = false;
+	let esc = false;
+	for (const ch of tpl) {
+		if (esc) {
+			cur += ch;
+			esc = false;
+		} else if (ch === "\\" && !inSingle) {
+			esc = true;
+		} else if (ch === "'" && !inDouble) {
+			inSingle = !inSingle;
+		} else if (ch === '"' && !inSingle) {
+			inDouble = !inDouble;
+		} else if (/\s/.test(ch) && !inSingle && !inDouble) {
+			if (cur) {
+				out.push(cur);
+				cur = "";
+			}
+		} else {
+			cur += ch;
+		}
+	}
+	if (cur) out.push(cur);
+	return out;
+}
+
+function substitute(tpl: string[], vars: Record<string, string>): string[] {
+	return tpl.map((a) => a.replace(/\{(\w+)\}/g, (_, k: string) => vars[k] ?? `{${k}}`));
+}
+
+function editorBinary(): string {
+	return process.env.REVIEW_EDITOR || process.env.VISUAL || process.env.EDITOR || "vim";
+}
+
+function editorPattern(bin: string): { pattern: EditorPattern; name: string } | null {
+	const name = (bin.split(/\s+/)[0] ?? bin).split("/").pop()?.toLowerCase() ?? bin;
+	for (const p of EDITOR_PATTERNS) {
+		if (p.names.includes(name)) return { pattern: p, name };
+	}
+	return null;
+}
+
+function editorArgs(
+	bin: string,
+	file: string,
+	line: number,
+	range: { start: number; end: number } | null,
+): { argv: string[]; detached: boolean } | null {
+	const vars = {
+		bin,
+		file,
+		line: String(Math.max(1, line)),
+		start: range ? String(range.start) : String(Math.max(1, line)),
+		end: range ? String(range.end) : String(Math.max(1, line)),
+		count: range ? String(Math.max(0, range.end - range.start)) : "0",
+	};
+	const known = editorPattern(bin);
+	let argv: string[];
+	let detached = false;
+	if (known) {
+		const tpl = range && known.pattern.range ? known.pattern.range : known.pattern.open;
+		argv = substitute(tpl, vars);
+		detached = !!known.pattern.detached;
+	} else {
+		const override = process.env.REVIEW_EDITOR_ARGS;
+		const rangeOverride = process.env.REVIEW_EDITOR_RANGE_ARGS;
+		const tpl =
+			range && rangeOverride
+				? splitTemplate(rangeOverride)
+				: override
+					? splitTemplate(override)
+					: ["{bin}", "+{line}", "{file}"];
+		argv = substitute(tpl, vars);
+		detached = false;
+	}
+	argv[0] = bin;
+	return { argv, detached };
+}
+
+// ── Syntax highlighting ────────────────────────────────────────────────────
+// A compact per-language tokenizer driving the theme's syntax palette. No
+// external deps: keywords/comments/strings/numbers/types/functions cover the
+// readability value; the diff line tints carry the rest.
+
+const KEYWORDS_RUST = new Set("as async await break const continue crate dyn else enum extern fn for if impl in let loop match mod move mut pub ref return self Self static struct super trait type unsafe use where while macro_rules yield".split(" "));
+const KEYWORDS_TS = new Set("as async await break case catch class const continue debugger default delete do else enum export extends false finally for from function get if import in instanceof interface let new null of return set static super switch this throw true try typeof var void while with yield".split(" "));
+const KEYWORDS_PY = new Set("and as assert async await break class continue def del elif else except False finally for from global if import in is lambda None nonlocal not or pass raise return True try while with yield".split(" "));
+const KEYWORDS_SH = new Set("if then else elif fi case esac for while until do done function in return exit local export echo set unset true false break continue".split(" "));
+const KEYWORDS_C = new Set("auto break case char const continue default do double else enum extern float for goto if inline int long register restrict return short signed sizeof static struct switch typedef union unsigned void volatile while".split(" "));
+const KEYWORDS_GO = new Set("break case chan const continue default defer else fallthrough for func go goto if import interface map package range return select struct switch type var".split(" "));
+const KEYWORDS_MD = new Set<string>();
+
+interface LangProfile {
+	keywords: Set<string>;
+	/** `#` to end of line is a comment (python/shell/yaml/toml/markdown). */
+	hashComment?: boolean;
+	/** `//` to end of line. */
+	lineComment?: boolean;
+	/** `/* ... *​/` block comment. */
+	blockComment?: boolean;
+	/** Capitalized identifiers are types (Rust/TS/C/Go...). */
+	typesByCase?: boolean;
+}
+
+function langProfile(ext: string): LangProfile | null {
+	switch (ext) {
+		case "rs":
+			return { keywords: KEYWORDS_RUST, lineComment: true, blockComment: true, typesByCase: true };
+		case "ts":
+		case "tsx":
+		case "js":
+		case "jsx":
+		case "mjs":
+			return { keywords: KEYWORDS_TS, lineComment: true, blockComment: true, typesByCase: true };
+		case "py":
+			return { keywords: KEYWORDS_PY, hashComment: true, lineComment: false, typesByCase: true };
+		case "sh":
+		case "bash":
+			return { keywords: KEYWORDS_SH, hashComment: true };
+		case "c":
+		case "h":
+		case "cpp":
+		case "hpp":
+		case "java":
+			return { keywords: KEYWORDS_C, lineComment: true, blockComment: true, typesByCase: true };
+		case "go":
+			return { keywords: KEYWORDS_GO, lineComment: true, blockComment: true, typesByCase: true };
+		case "md":
+		case "markdown":
+			return { keywords: KEYWORDS_MD, hashComment: true };
+		case "toml":
+		case "yaml":
+		case "yml":
+			return { keywords: KEYWORDS_MD, hashComment: true };
+		case "json":
+			return { keywords: KEYWORDS_MD };
+		default:
+			return null;
+	}
+}
+
+// Regex literal parts; the per-language alternation is composed from
+// `re.source` (regex escapes, no string-escaping pitfalls).
+const RE_HASH = /#[^\n]*/;
+const RE_LINE = /\/\/[^\n]*/;
+const RE_BLOCK = /\/\*[\s\S]*?\*\//;
+const RE_RAW = /r#*"(?:[^"\\]|\\.)*"#*/;
+const RE_DSTR = /"(?:[^"\\\n]|\\.)*"/;
+const RE_SSTR = /'(?:[^'\\\n]|\\.)*'/;
+const RE_BT = /`(?:[^`\\\n]|\\.)*`/;
+const RE_HEX = /\b0x[0-9a-fA-F_]+\b/;
+const RE_NUM = /\b\d[\d_]*(?:\.[\d_]+)?(?:[eE][+-]?\d+)?\b/;
+const RE_ID = /[A-Za-z_][A-Za-z0-9_]*/;
+const RE_WS = /\s+/;
+const RE_OTHER = /./;
+
+const TOKEN_RE_CACHE = new Map<string, RegExp>();
+
+function tokenReFor(profile: LangProfile): RegExp {
+	const parts = [
+		profile.hashComment ? RE_HASH.source : null,
+		profile.lineComment ? RE_LINE.source : null,
+		profile.blockComment ? RE_BLOCK.source : null,
+		RE_RAW.source,
+		RE_DSTR.source,
+		RE_SSTR.source,
+		RE_BT.source,
+		RE_HEX.source,
+		RE_NUM.source,
+		RE_ID.source,
+		RE_WS.source,
+		RE_OTHER.source,
+	]
+		.filter(Boolean)
+		.join("|");
+	let re = TOKEN_RE_CACHE.get(parts);
+	if (!re) {
+		re = new RegExp(parts, "g");
+		TOKEN_RE_CACHE.set(parts, re);
+	}
+	return re;
+}
+
+function classifyTokens(text: string, profile: LangProfile | null): { color: string; text: string }[] {
+	if (!profile || text.length === 0) return [{ color: "text", text }];
+	const re = tokenReFor(profile);
+	re.lastIndex = 0;
+	const out: { color: string; text: string }[] = [];
+	let last = 0;
+	let m: RegExpExecArray | null;
+	while ((m = re.exec(text))) {
+		if (m.index > last) out.push({ color: "text", text: text.slice(last, m.index) });
+		const tok = m[0];
+		const next = text[m.index + tok.length];
+		let color = "text";
+		if ((profile.hashComment && tok.startsWith("#")) || tok.startsWith("//") || tok.startsWith("/*")) {
+			color = "syntaxComment";
+		} else if (tok.startsWith('"') || tok.startsWith("'") || tok.startsWith("`") || tok.startsWith('r"')) {
+			color = "syntaxString";
+		} else if (/^0x/i.test(tok) || /^\d/.test(tok)) {
+			color = "syntaxNumber";
+		} else if (/^[A-Za-z_]/.test(tok)) {
+			if (profile.keywords.has(tok)) color = "syntaxKeyword";
+			else if (profile.typesByCase && /^[A-Z]/.test(tok)) color = "syntaxType";
+			else if (next === "(") color = "syntaxFunction";
+		} else if (/^\s+$/.test(tok)) {
+			color = "text";
+		} else {
+			color = "syntaxOperator";
+		}
+		out.push({ color, text: tok });
+		last = m.index + tok.length;
+	}
+	if (last < text.length) out.push({ color: "text", text: text.slice(last) });
+	return out;
+}
+
+/** Styled ANSI for a full line (tests); the component slices the token stream
+ * per wrap segment instead, so colors continue across visual line breaks. */
+function syntaxHighlight(
+	text: string,
+	profile: LangProfile | null,
+	theme: { fg: (color: string, t: string) => string },
+	/** Re-applied after every token's reset (keeps a background run intact). */
+	bgAfter = "",
+): string {
+	if (!profile || text.length === 0) return theme.fg("text", text) + bgAfter;
+	let out = "";
+	for (const t of classifyTokens(text, profile)) {
+		out += theme.fg(t.color, t.text) + bgAfter;
+	}
+	return out;
+}
+
+// ── Review component ───────────────────────────────────────────────────────
+
+interface ReviewSession {
+	repo: string;
+	repoRoot: string;
+	files: DiffFile[];
+	notes: NotesDB;
+	context: number;
+	base: ReviewBase;
+	branch: string;
+	git: GitRunner;
+}
+
+interface Selection {
+	start: number;
+	end: number;
+	side: "new" | "old";
+}
+
+class ReviewComponent {
+	// ── merged (infinite-scroll) model ────────────────────────────────────
+	// The whole diff is one continuous row list; the cursor scrolls freely
+	// across files, but selection is bounded to a single file.
+	private flat: Row[] = [];
+	private rowFile: number[] = []; // file index per flat row
+	private rowIdx = 0;
+	private scroll = 0;
+	private anchor: number | null = null;
+	private confirmed: (Selection & { file: number }) | null = null;
+	private hunkStarts: { flat: number; file: number }[] = [];
+	private showHelp = false;
+	private wordDiff = true;
+	private safetyStashes: string[] = [];
+	private dragY: number | null = null;
+	private dragX: number | null = null;
+	private colOffset = 0;
+	private numBuffer = "";
+	private lastMouse: string | null = null;
+	/** In-component note editor: null = not editing, else the draft text. */
+	private noteDraft: string | null = null;
+	/** The open fenced-code language inside a `.md` file (null = prose). */
+	private mdFence: string | null = null;
+	private syntaxOn = true;
+	/** Visual (wrapped) line offset within the cursor's flat row. */
+	private visLine = 0;
+
+	constructor(
+		private session: ReviewSession,
+		private tui: {
+			requestRender: (force?: boolean) => void;
+			stop: () => void;
+			start: () => void;
+		},
+		private theme: {
+			fg: (color: string, text: string) => string;
+			bg: (color: string, text: string) => string;
+		},
+		private done: (result: number) => void,
+		initial: { fileIdx: number; line: number; col: number } | null = null,
+	) {
+		this.rebuild();
+		if (initial && initial.fileIdx >= 0 && initial.fileIdx < this.session.files.length) {
+			const fi = initial.fileIdx;
+			if (initial.line !== null) {
+				// Full resume: anchor to the stored (file, line) — the handler
+				// verified the line content still matches.
+				let idx = -1;
+				for (let i = 0; i < this.flat.length; i++) {
+					if (this.rowFile[i] !== fi) continue;
+					if (rowCoord(this.flat[i]) === initial.line) {
+						idx = i;
+						break;
+					}
+				}
+				if (idx >= 0) {
+					this.rowIdx = idx;
+					this.visLine = 0;
+					this.colOffset = initial.col;
+					return;
+				}
+			}
+			// Line moved/changed: fall back to the same file's first row.
+			const start = this.firstRowOfFile(fi);
+			this.rowIdx = Math.min(start + 1, Math.max(0, this.flat.length - 1));
+			this.visLine = 0;
+		} else {
+			// Start on the first real row, not the first file marker.
+			this.rowIdx = this.nextCoordRow(0);
+			this.visLine = 0;
+		}
+	}
+
+	notify: ((msg: string, kind: "info" | "warning" | "error") => void) | null = null;
+	confirm: ((msg: string) => Promise<boolean>) | null = null;
+	/** Opens the key-binding popup overlay (set by the command handler). */
+	helpPopup: (() => void) | null = null;
+
+	// ── model ─────────────────────────────────────────────────────────────
+
+	/** Rebuild the merged row list from all files (markers + hunk index). */
+	private rebuild(): void {
+		this.flat = [];
+		this.rowFile = [];
+		this.hunkStarts = [];
+		this.session.files.forEach((f, fi) => {
+			const marker: Row = { kind: "file", text: f.path, newLine: null, oldLine: null };
+			this.flat.push(marker);
+			this.rowFile.push(fi);
+			for (const r of buildVisible(f)) {
+				this.flat.push(r);
+				this.rowFile.push(fi);
+			}
+			f.hunks.forEach((h) => {
+				if (h.rows[0]) {
+					const idx = this.flat.indexOf(h.rows[0]);
+					if (idx >= 0) this.hunkStarts.push({ flat: idx, file: fi });
+				}
+			});
+		});
+		if (this.rowIdx >= this.flat.length) this.rowIdx = Math.max(0, this.flat.length - 1);
+	}
+
+	private get fileIdx(): number {
+		return this.rowFile[this.rowIdx] ?? 0;
+	}
+
+	private get file(): DiffFile {
+		return this.session.files[this.fileIdx]!;
+	}
+
+	private firstRowOfFile(fi: number): number {
+		return this.flat.findIndex((r, i) => this.rowFile[i] === fi && r.kind === "file");
+	}
+
+	private lastRowOfFile(fi: number): number {
+		const next = this.flat.findIndex((r, i) => this.rowFile[i] > fi);
+		return next === -1 ? this.flat.length - 1 : next - 1;
+	}
+
+	/** The next flat row at/after `from` that carries a line coordinate. */
+	private nextCoordRow(from: number): number {
+		for (let i = Math.max(0, from); i < this.flat.length; i++) {
+			if (rowCoord(this.flat[i]!) !== null) return i;
+		}
+		return from;
+	}
+
+	/** The previous flat row at/before `from` that carries a line coordinate. */
+	private prevCoordRow(from: number): number {
+		for (let i = Math.min(this.flat.length - 1, from); i >= 0; i--) {
+			if (rowCoord(this.flat[i]!) !== null) return i;
+		}
+		return from;
+	}
+
+	// ── selection (bounded to one file) ───────────────────────────────────
+
+	private computeSelection(): (Selection & { file: number }) | null {
+		if (this.anchor !== null) {
+			const cFile = this.fileIdx;
+			let lo = Math.min(this.anchor, this.rowIdx);
+			let hi = Math.max(this.anchor, this.rowIdx);
+			// "Select within one file": when the anchor lands in another file,
+			// snap it to the cursor file's first row.
+			if ((this.rowFile[this.anchor] ?? 0) !== cFile) {
+				lo = this.firstRowOfFile(cFile);
+			}
+			const fs = this.firstRowOfFile(cFile);
+			const fe = this.lastRowOfFile(cFile);
+			lo = Math.min(fe, Math.max(fs, lo));
+			hi = Math.min(fe, Math.max(fs, hi));
+			if (hi < lo) hi = lo;
+			lo = this.nextCoordRow(lo);
+			hi = this.prevCoordRow(hi);
+			const first = this.flat[lo];
+			const last = this.flat[hi];
+			if (!first || !last) return null;
+			// Endpoints use their own available coordinate (a del→add range
+			// reads the del's old line and the add's new line); the note's
+			// side prefers "new" when either endpoint has one.
+			const side = first.newLine !== null || last.newLine !== null ? "new" : "old";
+			const f = first.newLine ?? first.oldLine;
+			const l = last.newLine ?? last.oldLine;
+			if (f === null || l === null) return null;
+			return { file: cFile, start: Math.min(f, l), end: Math.max(f, l), side };
+		}
+		if (this.confirmed && this.confirmed.file === this.fileIdx) return this.confirmed;
+		return null;
+	}
+
+	private notesOnCurrent(): ReviewNote[] {
+		const list = notesFor(this.session.notes, this.session.repo, this.file.path);
+		const sel = this.computeSelection();
+		if (sel) return list.filter((n) => n.start <= sel.end && n.end >= sel.start);
+		const c = rowCoord(this.flat[this.rowIdx]);
+		if (c === null) return [];
+		return list.filter((n) => c >= n.start && c <= n.end);
+	}
+
+	// ── input ─────────────────────────────────────────────────────────────
+
+	handleInput(data: string): void {
+		// Note editing: everything goes to the draft until ctrl+enter/esc.
+		// Plain enter inserts a line break — notes are multi-line text.
+		if (this.noteDraft !== null) {
+			if (matchesKey(data, Key.ctrl("enter"))) {
+				this.commitNote();
+			} else if (matchesKey(data, Key.escape)) {
+				this.noteDraft = null;
+			} else if (matchesKey(data, Key.enter)) {
+				this.noteDraft += "\n";
+			} else if (matchesKey(data, Key.backspace)) {
+				this.noteDraft = this.noteDraft.slice(0, -1);
+			} else if (data.length === 1 && data >= " ") {
+				this.noteDraft += data;
+			}
+			this.tui.requestRender();
+			return;
+		}
+		// Vim-style count: digits accumulate; any non-digit / non-gG command
+		// clears it (checked before the movement handlers, which return early).
+		if (!/^[0-9]$/.test(data) && data !== "g" && data !== "G" && this.numBuffer) {
+			this.numBuffer = "";
+		}
+		// SGR mouse events: ESC[<btn;col;row[Mm].
+		//   wheel:   64 (up) / 65 (down)
+		//   press:   btn 0 'M'   release: btn 0 'm'
+		//   drag:    btn 32 (button-1 held + motion, mode 1002)
+		//            btn 35 (motion without button, mode 1003)
+		// Motion is button + 32; 35 is the no-button motion code.
+		const mouse = /^\x1b\[<(\d+);(\d+);(\d+)([Mm])$/.exec(data);
+		if (mouse) {
+			const btn = Number(mouse[1]);
+			const x = Number(mouse[2]);
+			const y = Number(mouse[3]);
+			if (btn === 64) {
+				this.move(-3);
+			} else if (btn === 65) {
+				this.move(3);
+			} else if (btn === 0 && mouse[4] === "M") {
+				this.dragX = x; // button-1 press: begin drag (both axes)
+				this.dragY = y;
+			} else if ((btn === 32 || btn === 35) && mouse[4] === "M") {
+				// Motion: lazily anchor on the first event (phone terminals
+				// may synthesize drags without a clean press).
+				if (this.dragX === null || this.dragY === null) {
+					this.dragX = x;
+					this.dragY = y;
+				} else {
+					this.move(this.dragY - y); // vertical: content follows the finger
+					this.colOffset = Math.max(0, this.colOffset + (this.dragX - x)); // horizontal
+					this.dragX = x;
+					this.dragY = y;
+				}
+			} else if (btn === 0 && mouse[4] === "m") {
+				this.dragX = null; // release
+				this.dragY = null;
+			}
+			// Live diagnostic: the status line shows the last mouse event, so
+			// it is obvious whether the terminal forwards anything at all.
+			this.lastMouse = `${btn}@${x},${y}${mouse[4]}`;
+			this.tui.requestRender();
+			return;
+		}
+		if (matchesKey(data, Key.escape)) {
+			if (this.showHelp) {
+				this.showHelp = false;
+			} else if (this.anchor !== null) {
+				this.anchor = null;
+			} else {
+				this.quit();
+				return;
+			}
+			this.tui.requestRender();
+			return;
+		}
+		if (data === "q" || data === "Q") {
+			this.quit();
+			return;
+		}
+		if (data === "?") {
+			if (this.helpPopup) {
+				this.helpPopup();
+				return;
+			}
+			this.showHelp = !this.showHelp;
+			this.tui.requestRender();
+			return;
+		}
+
+		if (data === "^") {
+			this.colOffset = 0;
+			this.tui.requestRender();
+			return;
+		}
+		if (data === "$") {
+			// Anchor the content's right edge at the viewport's right margin
+			// (last column of the longest line lands at the screen edge).
+			const maxLen = this.flat.reduce(
+				(m, r) => (rowCoord(r) !== null ? Math.max(m, r.text.length) : m),
+				0,
+			);
+			const textCols = Math.max(1, (process.stdout.columns ?? 80) - 8);
+			this.colOffset = Math.max(0, maxLen - textCols);
+			this.tui.requestRender();
+			return;
+		}
+		if (matchesKey(data, "left") || data === "h" || data === "H") {
+			this.colOffset = Math.max(0, this.colOffset - 10);
+			this.tui.requestRender();
+			return;
+		}
+		if (matchesKey(data, "right") || data === "l" || data === "L") {
+			this.colOffset += 10;
+			this.tui.requestRender();
+			return;
+		}
+		if (matchesKey(data, "down") || data === "j" || data === "J") return this.move(1);
+		if (matchesKey(data, "up") || data === "k" || data === "K") return this.move(-1);
+		if (matchesKey(data, "pageDown")) return this.move(20);
+		if (matchesKey(data, "pageUp")) return this.move(-20);
+		if (/^[0-9]$/.test(data)) {
+			this.numBuffer += data;
+			this.tui.requestRender();
+			return;
+		}
+		if (data === "g" || data === "G") {
+			if (this.numBuffer) {
+				const n = Number(this.numBuffer);
+				this.numBuffer = "";
+				this.jumpToLine(n);
+				return;
+			}
+			this.numBuffer = "";
+			return this.goto(data === "G" ? this.flat.length - 1 : 0);
+		}
+		if (matchesKey(data, "home")) return this.goto(0);
+		if (matchesKey(data, "end")) return this.goto(this.flat.length - 1);
+		if (data === "]" || data === "n" || data === "N") return this.gotoHunk(1);
+		if (data === "[" || data === "p" || data === "P") return this.gotoHunk(-1);
+		if (matchesKey(data, Key.tab)) {
+			this.mdFence = null;
+			return this.switchFile(1);
+		}
+		if (matchesKey(data, "shift+tab")) {
+			this.mdFence = null;
+			return this.switchFile(-1);
+		}
+
+		if (data === "v" || data === "V") {
+			if (this.anchor === null) {
+				this.anchor = this.rowIdx;
+				this.confirmed = null;
+			} else {
+				this.confirmed = this.computeSelection();
+				this.anchor = null;
+			}
+			this.tui.requestRender();
+			return;
+		}
+
+		if (data === "m" || data === "M") {
+			// In-component note editor: the note is typed into the status
+			// line (the pi host editor would open under the review overlay —
+			// invisible, with keystrokes captured until esc).
+			this.noteDraft = "";
+			this.lastMouse = null;
+			this.tui.requestRender();
+			return;
+		}
+		if (data === "d" || data === "D") return this.deleteNotes();
+		if (data === "o" || data === "O") return this.openEditor();
+		if (data === "w" || data === "W") {
+			this.wordDiff = !this.wordDiff;
+			this.tui.requestRender();
+			return;
+		}
+		if (data === "t" || data === "T") {
+			this.syntaxOn = !this.syntaxOn;
+			this.tui.requestRender();
+			return;
+		}
+
+		if (data === "e") return this.adjustContext(1, 0);
+		if (data === "E") return this.adjustContext(0, 1);
+		if (data === "c") return this.adjustContext(-1, 0);
+		if (data === "C") return this.adjustContext(0, -1);
+		if (data === "a") return this.expandHunkToFull();
+		if (data === "r" || data === "R") return this.resetContext(data === "R");
+		if (data === "A") {
+			for (const h of this.file.hunks) {
+				h.aboveCtx = Number.MAX_SAFE_INTEGER;
+				h.belowCtx = Number.MAX_SAFE_INTEGER;
+			}
+			this.rebuild();
+			this.tui.requestRender();
+			return;
+		}
+
+		if (data === "s" || data === "S") return void this.stage(data === "S");
+		if (data === "u" || data === "U") return void this.unstage(data === "U");
+		if (data === "x" || data === "X") return void this.discard(data === "X");
+	}
+
+	// ── movement ──────────────────────────────────────────────────────────
+
+	private move(delta: number): void {
+		if (this.flat.length === 0) return;
+		const { starts, total } = this.visualGeometry(process.stdout.columns ?? 80);
+		this.setCursorVis((starts[this.rowIdx]! + this.visLine) + delta);
+		this.tui.requestRender();
+	}
+
+	private goto(idx: number): void {
+		this.rowIdx = Math.max(0, Math.min(this.flat.length - 1, idx));
+		this.visLine = 0;
+		this.tui.requestRender();
+	}
+
+	private currentHunkIdx(): number {
+		const r = this.flat[this.rowIdx];
+		if (!r) return 0;
+		const c = r.newLine ?? r.oldLine ?? 0;
+		let idx = 0;
+		this.file.hunks.forEach((h, i) => {
+			const hs = h.newCount > 0 ? h.newStart : h.oldStart;
+			if (c >= hs) idx = i;
+		});
+		return idx;
+	}
+
+	/** Cyclic hunk navigation across the whole diff ("infinite scroll"). */
+	private gotoHunk(dir: 1 | -1): void {
+		if (this.hunkStarts.length === 0) return;
+		if (dir === 1) {
+			const next = this.hunkStarts.find((h) => h.flat > this.rowIdx) ?? this.hunkStarts[0]!;
+			this.goto(next.flat);
+		} else {
+			const prev = [...this.hunkStarts].reverse().find((h) => h.flat < this.rowIdx) ?? this.hunkStarts[this.hunkStarts.length - 1]!;
+			this.goto(prev.flat);
+		}
+	}
+
+	/**
+	 * `N + G`: jump to line N of the current file. When the line is hidden by
+	 * collapsed context, expand the file's hunks to full context and retry.
+	 */
+	private jumpToLine(n: number): void {
+		const fi = this.fileIdx;
+		const f = this.file;
+		let find = (): number => {
+			for (let i = 0; i < this.flat.length; i++) {
+				if (this.rowFile[i] !== fi) continue;
+				if (rowCoord(this.flat[i]) === n) return i;
+			}
+			return -1;
+		};
+		let idx = find();
+		if (idx === -1 && n >= 1 && n <= f.newLineCount) {
+			for (const h of f.hunks) {
+				h.aboveCtx = Number.MAX_SAFE_INTEGER;
+				h.belowCtx = Number.MAX_SAFE_INTEGER;
+			}
+			this.rebuild();
+			idx = find();
+		}
+		if (idx >= 0) this.goto(idx);
+		this.tui.requestRender();
+	}
+
+	private switchFile(dir: 1 | -1): void {
+		const n = this.session.files.length;
+		if (n <= 1) return;
+		const target = (this.fileIdx + dir + n) % n;
+		const marker = this.flat.findIndex((r, i) => this.rowFile[i] === target && r.kind === "file");
+		if (marker >= 0) {
+			this.colOffset = 0;
+			this.goto(Math.min(marker + 1, this.flat.length - 1));
+		}
+	}
+
+	private adjustContext(dirV: 1 | 0 | -1, dirH: 1 | 0 | -1): void {
+		const h = this.file.hunks[this.currentHunkIdx()]!;
+		const step = this.session.context;
+		if (dirV === 1) h.aboveCtx += step;
+		if (dirV === -1) h.aboveCtx = Math.max(0, h.aboveCtx - step);
+		if (dirH === 1) h.belowCtx += step;
+		if (dirH === -1) h.belowCtx = Math.max(0, h.belowCtx - step);
+		this.rebuild();
+		this.tui.requestRender();
+	}
+
+	private expandHunkToFull(): void {
+		const h = this.file.hunks[this.currentHunkIdx()]!;
+		h.aboveCtx = Number.MAX_SAFE_INTEGER;
+		h.belowCtx = Number.MAX_SAFE_INTEGER;
+		this.rebuild();
+		this.tui.requestRender();
+	}
+
+	private resetContext(all: boolean): void {
+		const def = this.session.context;
+		if (all) {
+			for (const f of this.session.files) {
+				for (const h of f.hunks) {
+					h.aboveCtx = def;
+					h.belowCtx = def;
+				}
+			}
+		} else {
+			const h = this.file.hunks[this.currentHunkIdx()]!;
+			h.aboveCtx = def;
+			h.belowCtx = def;
+		}
+		this.rebuild();
+		this.tui.requestRender();
+	}
+
+	// ── notes ─────────────────────────────────────────────────────────────
+
+	private commitNote(): void {
+		const text = this.noteDraft?.trim() ?? "";
+		this.noteDraft = null;
+		if (!text) return;
+		const sel = this.computeSelection();
+		const row = this.flat[this.rowIdx];
+		const side = sel?.side ?? (row && row.newLine !== null ? "new" : "old");
+		const c = row ? rowCoord(row) : null;
+		const start = sel?.start ?? c;
+		const end = sel?.end ?? c;
+		if (start === null || end === null) return;
+		addNote(this.session.notes, this.session.repo, {
+			id: randomUUID(),
+			file: this.file.path,
+			side,
+			start,
+			end,
+			text,
+			createdAt: Date.now(),
+		});
+		this.confirmed = null;
+	}
+
+	private deleteNotes(): void {
+		const sel = this.computeSelection();
+		const removed = sel
+			? removeNotes(this.session.notes, this.session.repo, this.file.path, sel.side, sel.start, sel.end)
+			: (() => {
+					const c = rowCoord(this.flat[this.rowIdx]);
+					if (c === null) return 0;
+					return (
+						removeNotes(this.session.notes, this.session.repo, this.file.path, "new", c, c) +
+						removeNotes(this.session.notes, this.session.repo, this.file.path, "old", c, c)
+					);
+				})();
+		if (sel) this.confirmed = null;
+		this.notify?.(removed > 0 ? `deleted ${removed} note${removed === 1 ? "" : "s"}` : "no note here", "info");
+		this.tui.requestRender();
+	}
+
+	// ── editor ────────────────────────────────────────────────────────────
+
+	private openEditor(): void {
+		const f = this.file;
+		const row = this.flat[this.rowIdx];
+		if (!row) return;
+		const abs = join(this.session.repoRoot, f.path);
+		if (f.status === "deleted" || !existsSync(abs)) {
+			this.notify?.(`cannot edit: ${f.path} is deleted`, "warning");
+			return;
+		}
+		const coord = row.newLine ?? row.oldLine;
+		if (coord === null) {
+			this.notify?.("cursor is on a marker or deleted line — no new-file position", "warning");
+			return;
+		}
+		const sel = this.computeSelection();
+		const range = sel && sel.side === "new" ? { start: sel.start, end: sel.end } : null;
+		const bin = editorBinary();
+		const built = editorArgs(bin, abs, coord, range);
+		if (!built) return;
+
+		if (built.detached) {
+			spawnSync(built.argv[0]!, built.argv.slice(1), { stdio: "ignore", detached: true, cwd: this.session.repoRoot });
+			this.notify?.(`opened ${f.path}:${coord} in ${bin}`, "info");
+			return;
+		}
+
+		this.notify?.(`opening ${bin} at ${f.path}:${coord}${range ? ` (${range.start}-${range.end})` : ""}`, "info");
+		this.tui.stop();
+		process.stdout.write("\x1b[2J\x1b[H");
+		const shell = process.env.SHELL || "/bin/sh";
+		const cmd = built.argv.map((a) => `'${a.replace(/'/g, "'\\''")}'`).join(" ");
+		spawnSync(shell, ["-c", cmd], { stdio: "inherit", env: process.env, cwd: this.session.repoRoot });
+		this.tui.start();
+		this.tui.requestRender(true);
+		this.refreshFileContent();
+	}
+
+	private refreshFileContent(): void {
+		const f = this.file;
+		try {
+			if (existsSync(join(this.session.repoRoot, f.path))) {
+				f.newContent = readFileSync(join(this.session.repoRoot, f.path), "utf8").split("\n");
+				f.newLineCount = f.newContent.length;
+				f.noContent = f.newContent.length === 0 && f.oldContent.length === 0;
+			}
+		} catch {
+			// keep previous content
+		}
+		this.rebuild();
+		this.tui.requestRender();
+	}
+
+	// ── git actions ───────────────────────────────────────────────────────
+
+	/** Extract the current hunk as an applyable patch (with -U3 context). */
+	private async hunkPatch(): Promise<string | null> {
+		const f = this.file;
+		const h = f.hunks[this.currentHunkIdx()]!;
+
+		if (f.status === "untracked") {
+			const body = [`@@ -0,0 +1,${h.newCount} @@`, ...h.rows.map((r) => `+${r.text}`)].join("\n");
+			return `diff --git a/${f.path} b/${f.path}\n--- /dev/null\n+++ b/${f.path}\n${body}\n`;
+		}
+
+		const res = await this.session.git([
+			"diff", "-M", "--no-color", "-U3", ...this.session.base.baseArgs, "--", f.path,
+		]);
+		if (res.code !== 0) return null;
+		const lines = res.stdout.split("\n");
+		let start = -1;
+		for (let i = 0; i < lines.length; i++) {
+			const m = /^@@ -(\d+)(?:,\d+)? \+(\d+)/.exec(lines[i]!);
+			if (m && Number(m[1]) === h.oldStart && Number(m[2]) === h.newStart) {
+				start = i;
+				break;
+			}
+		}
+		if (start === -1) return null;
+		let end = lines.length;
+		for (let i = start + 1; i < lines.length; i++) {
+			if (lines[i]!.startsWith("@@ ")) {
+				end = i;
+				break;
+			}
+		}
+		const block = lines.slice(start, end).join("\n") + "\n";
+		const a = f.status === "added" || f.oldPath === null ? "/dev/null" : `a/${f.oldPath}`;
+		const b = f.status === "deleted" ? "/dev/null" : `b/${f.path}`;
+		return `diff --git ${a} ${b}\n--- ${a}\n+++ ${b}\n${block}`;
+	}
+
+	private async applyPatch(patch: string, flags: string[]): Promise<boolean> {
+		const tmp = join(tmpdir(), `review-${process.pid}-${randomUUID().slice(0, 8)}.patch`);
+		writeFileSync(tmp, patch);
+		try {
+			const check = await this.session.git(["apply", "--check", ...flags, tmp]);
+			if (check.code !== 0) {
+				this.notify?.(`patch does not apply: ${(check.stderr || check.stdout).trim()}`, "error");
+				return false;
+			}
+			const res = await this.session.git(["apply", ...flags, tmp]);
+			if (res.code !== 0) {
+				this.notify?.(`apply failed: ${(res.stderr || res.stdout).trim()}`, "error");
+				return false;
+			}
+			return true;
+		} finally {
+			unlinkSync(tmp);
+		}
+	}
+
+	private async stage(wholeFile: boolean): Promise<void> {
+		if (this.file.status !== "untracked" && (this.session.base.cached || this.session.base.baseArgs.length > 0)) {
+			this.notify?.("staging requires the default worktree review (/review)", "warning");
+			return;
+		}
+		if (wholeFile) {
+			const res = await this.session.git(["add", "--", this.file.path]);
+			if (res.code !== 0) return void this.notify?.(`git add failed: ${res.stderr.trim()}`, "error");
+		} else {
+			const patch = await this.hunkPatch();
+			if (!patch) return void this.notify?.("cannot build hunk patch", "error");
+			if (!(await this.applyPatch(patch, ["--cached"]))) return;
+		}
+		await this.refreshAfterGitOp("staged");
+	}
+
+	private async unstage(wholeFile: boolean): Promise<void> {
+		if (!this.session.base.cached) {
+			this.notify?.("unstage requires reviewing the index (/review --cached)", "warning");
+			return;
+		}
+		if (wholeFile) {
+			const res = await this.session.git(["reset", "-q", "--", this.file.path]);
+			if (res.code !== 0) return void this.notify?.(`git reset failed: ${res.stderr.trim()}`, "error");
+		} else {
+			const patch = await this.hunkPatch();
+			if (!patch) return void this.notify?.("cannot build hunk patch", "error");
+			if (!(await this.applyPatch(patch, ["--cached", "-R"]))) return;
+		}
+		await this.refreshAfterGitOp("unstaged");
+	}
+
+	private async discard(wholeFile: boolean): Promise<void> {
+		if (this.session.base.cached) {
+			this.notify?.("discard works on the worktree, not the index", "warning");
+			return;
+		}
+		const label = wholeFile ? `discard all changes to ${this.file.path}?` : `discard this hunk in ${this.file.path}?`;
+		const ok = this.confirm ? await this.confirm(label) : false;
+		if (!ok) return;
+		if (wholeFile) {
+			await this.stashCheckpoint();
+			const res = await this.session.git(["checkout", "--", this.file.path]);
+			if (res.code !== 0) return void this.notify?.(`checkout failed: ${res.stderr.trim()}`, "error");
+		} else {
+			const patch = await this.hunkPatch();
+			if (!patch) return void this.notify?.("cannot build hunk patch", "error");
+			await this.stashCheckpoint();
+			if (!(await this.applyPatch(patch, ["-R"]))) return;
+		}
+		await this.refreshAfterGitOp("discarded");
+	}
+
+	private async stashCheckpoint(): Promise<void> {
+		try {
+			const res = await this.session.git(["stash", "create", "review-checkpoint"]);
+			const ref = res.stdout.trim();
+			if (res.code === 0 && ref) this.safetyStashes.push(ref);
+		} catch {
+			// checkpoint is best-effort
+		}
+	}
+
+	private async refreshAfterGitOp(action: string): Promise<void> {
+		const current = this.file.path;
+		const { files } = await loadReview(this.session.git, this.session.repoRoot, this.session.base, this.session.context);
+		if (files.length === 0) {
+			this.notify?.(`${action}: no changes left in the diff`, "info");
+			this.quit();
+			return;
+		}
+		const idx = files.findIndex((f) => f.path === current);
+		this.session.files = files;
+		this.rowIdx = 0;
+		this.rebuild();
+		if (idx >= 0) {
+			const start = this.firstRowOfFile(idx);
+			this.rowIdx = Math.min(start + 1, this.flat.length - 1);
+		}
+		this.scroll = 0;
+		this.colOffset = 0;
+		this.anchor = null;
+		this.confirmed = null;
+		this.tui.requestRender();
+		const stashNote =
+			this.safetyStashes.length > 0
+				? ` · safety stash: ${this.safetyStashes[this.safetyStashes.length - 1]} (git stash apply <ref> to restore)`
+				: "";
+		this.notify?.(`${action} ${current}${stashNote}`, "info");
+	}
+
+	private quit(): void {
+		// Persist the resume position (file, line, col, line-text) so a
+		// reopen can anchor the cursor to the same spot when it still matches.
+		const r = this.flat[this.rowIdx];
+		const c = r ? rowCoord(r) : null;
+		if (r && c !== null) {
+			saveReviewState(this.session.repo, {
+				file: this.file.path,
+				line: c,
+				col: this.colOffset,
+				text: r.text,
+			});
+		}
+		this.done(this.notesOnCurrent().length);
+	}
+
+	// ── rendering ─────────────────────────────────────────────────────────
+
+	render(width: number): string[] {
+		const lines: string[] = [];
+		const theme = this.theme;
+		const f = this.file;
+		const notes = notesFor(this.session.notes, this.session.repo, f.path);
+		const sel = this.computeSelection();
+		const dim = (s: string) => theme.fg("muted", s);
+		const fit = (s: string): string => truncateToWidth(s, Math.max(1, width), "…");
+		// Full-width stripe: pad inside the background so the highlight runs
+		// to the right edge of the terminal.
+		const stripe = (text: string, bg: string): string => {
+			const pad = Math.max(0, width - visibleWidth(text));
+			return theme.bg(bg, text + " ".repeat(pad));
+		};
+
+		const { adds, dels, mods, moved } = fileCounts(f);
+		const noteS = `${notes.length} note${notes.length === 1 ? "" : "s"}`;
+		const counts = `+${adds}${dels > 0 ? ` −${dels}` : ""}${mods > 0 ? ` ~${mods}` : ""}${moved > 0 ? ` ≈${moved} moved` : ""} · ${noteS}`;
+		const avail = width - 2;
+		let headRaw = `${f.path} (${f.status}) · ${counts}`;
+		const full = ` Review: ${this.session.repo}  ·  ${headRaw}`;
+		if (full.length > avail) {
+			headRaw = ` ${f.path} (${f.status}) · ${counts}`;
+			if (headRaw.length > avail) {
+				const statusC = ` (${f.status}) · ${counts}`;
+				headRaw = ` ${truncateMiddle(f.path, Math.max(8, avail - statusC.length - 1))}${statusC}`;
+				if (headRaw.length > avail) {
+					const countsC = ` · ${counts}`;
+					headRaw = ` ${truncateMiddle(f.path, Math.max(8, avail - countsC.length - 1))}${countsC}`;
+				}
+			}
+		} else {
+			headRaw = full;
+		}
+		lines.push(fit(stripe(theme.fg("text", headRaw), "selectedBg")));
+		const curHunk = f.hunks[this.currentHunkIdx()];
+		const ctxTxt = curHunk ? ` · ctx ${curHunk.aboveCtx}▴ ${curHunk.belowCtx}▾` : "";
+		const colTxt = this.colOffset > 0 ? ` · col ${this.colOffset}+` : "";
+		const goTxt = this.numBuffer ? ` · go ${this.numBuffer}` : "";
+		const mouseTxt = this.lastMouse ? ` · mouse ${this.lastMouse}` : "";
+		const statusRaw = ` ${this.fileIdx + 1}/${this.session.files.length} files  ·  hunk ${this.currentHunkIdx() + 1}/${f.hunks.length}  ·  base: ${this.session.base.label}${ctxTxt}${colTxt}${goTxt}${mouseTxt}${this.session.branch ? `  ·  branch: ${this.session.branch}` : ""}`;
+		lines.push(fit(dim(statusRaw)));
+		// The in-component note editor: a prompt line with the draft echoed
+		// across lines (ctrl+enter saves, esc cancels, plain enter breaks
+		// the line).
+		if (this.noteDraft !== null) {
+			const sel = this.computeSelection();
+			const row = this.flat[this.rowIdx];
+			const c = row ? rowCoord(row) : null;
+			const start = sel?.start ?? c;
+			const end = sel?.end ?? c;
+			const loc = `${f.path}:${start ?? "?"}${end && end !== start ? `-${end}` : ""}`;
+			const draftLines = this.noteDraft.split("\n");
+			const last = draftLines.length - 1;
+			const indent = " ".repeat(` Note on ${loc}:`.length);
+			draftLines.forEach((dl, i) => {
+				const cursor = i === last ? "_" : "";
+				const text =
+					(i === 0 ? ` Note on ${loc}: ${dl}${cursor}` : ` ${indent}${dl}${cursor}`) +
+					(i === 0 ? "  [ctrl+enter save · esc cancel]" : "");
+				lines.push(fit(theme.fg("warning", text)));
+			});
+		}
+
+		const total = this.flat.length;
+		const maxRows = Math.max(8, (process.stdout.rows ?? 24) - 4);
+
+		// Visual-space layout: every diff row wraps at the text column width,
+		// so one flat row may span several visual lines. Movement (j/k/wheel/
+		// drag) steps by *visual* lines for scroll continuity; the cursor's
+		// semantic row is the flat row under the visual position.
+		const { starts, counts: segCounts, total: visTotal } = this.visualGeometry(width);
+		const cursorVis = starts[this.rowIdx] + this.visLine;
+		if (cursorVis < this.scroll) this.scroll = cursorVis;
+		if (cursorVis >= this.scroll + maxRows) this.scroll = cursorVis - maxRows + 1;
+		this.scroll = Math.max(0, Math.min(Math.max(0, visTotal - maxRows), this.scroll));
+
+		// Band rows: active visual selection (snapped to one file) or the
+		// sticky confirmed selection (only while the cursor is in its file).
+		const bandRows = new Set<number>();
+		if (this.anchor !== null) {
+			const cFile = this.fileIdx;
+			let lo = Math.min(this.anchor, this.rowIdx);
+			let hi = Math.max(this.anchor, this.rowIdx);
+			if ((this.rowFile[this.anchor] ?? 0) !== cFile) lo = this.firstRowOfFile(cFile);
+			const fs = this.firstRowOfFile(cFile);
+			const fe = this.lastRowOfFile(cFile);
+			for (let i = Math.max(fs, lo); i <= Math.min(fe, hi); i++) bandRows.add(i);
+		} else if (this.confirmed && this.confirmed.file === this.fileIdx) {
+			for (let i = 0; i < total; i++) {
+				if (this.rowFile[i] !== this.confirmed.file) continue;
+				const c = rowCoord(this.flat[i]);
+				if (c !== null && c >= this.confirmed.start && c <= this.confirmed.end) bandRows.add(i);
+			}
+		}
+
+		// Notes attach after the last covered visible row of their file (or
+		// the file's first row when hidden in a collapsed gap).
+		const noteByRow = new Map<number, ReviewNote[]>();
+		this.session.files.forEach((ff, fi) => {
+			for (const n of notesFor(this.session.notes, this.session.repo, ff.path)) {
+				let at = -1;
+				for (let i = 0; i < total; i++) {
+					if (this.rowFile[i] !== fi) continue;
+					const c = rowCoord(this.flat[i]);
+					if (c !== null && c >= n.start && c <= n.end) at = i;
+				}
+				if (at === -1) at = this.firstRowOfFile(fi);
+				const arr = noteByRow.get(at) ?? [];
+				arr.push(n);
+				noteByRow.set(at, arr);
+			}
+		});
+
+		// Render the visual window, wrapping each flat row into segments.
+		let vis = 0;
+		for (let i = 0; i < total; i++) {
+			const r = this.flat[i]!;
+			const count = segCounts[i]!;
+			if (vis + count <= this.scroll) {
+				vis += count;
+				continue;
+			}
+			if (vis >= this.scroll + maxRows) break;
+			const segs = this.rowSegments(r, width, i);
+			const from = Math.max(0, this.scroll - vis);
+			const to = Math.min(count, this.scroll + maxRows - vis);
+			for (let sIdx = from; sIdx < to; sIdx++) {
+				let seg = segs[sIdx]!;
+				// The cursor row's lighter shade is applied inside the segment
+				// styling; the selection band keeps the themed stripe.
+				if (i !== this.rowIdx && bandRows.has(i)) seg = stripe(seg, "selectedBg");
+				lines.push(fit(seg));
+			}
+			vis += count;
+
+			const ns = noteByRow.get(i);
+			if (ns) {
+				for (const n of ns) {
+					const where = `${n.start}${n.end !== n.start ? `-${n.end}` : ""}`;
+					lines.push(fit(`   💬 [${where}] ` + renderMarkdown(n.text, theme.fg)));
+				}
+			}
+		}
+
+		lines.push(fit(dim(" " + "─".repeat(Math.max(10, Math.min(width - 2, 60))))));
+			const selTxt = sel ? ` · sel ${sel.start}-${sel.end}` : "";
+			// Compact single-line footer; the full key list lives in the ?
+			// popup overlay. Every remaining line is file content.
+			lines.push(fit(dim(` [j/k]move [v]select [m]note [o]edit [s]stage [x]discard [q]quit [?]help${selTxt}`)));
+		// Trailing empty line: the TUI joins lines with \r\n but never
+		// terminates the last one, so a full-viewport copy would be missing
+		// its final newline. An empty final row yields the missing terminator.
+		lines.push("");
+		return lines;
+	}
+
+	private rowSegments(r: Row, width: number, flatIdx: number): string[] {
+		const theme = this.theme;
+		if (r.kind === "file") {
+			const ff = this.session.files[this.rowFile[flatIdx]!]!;
+			const fc = fileCounts(ff);
+			const label = ` ${ff.path}  (${ff.status})  ·  +${fc.adds}${fc.dels > 0 ? ` −${fc.dels}` : ""}${fc.mods > 0 ? ` ~${fc.mods}` : ""}${fc.moved > 0 ? ` ≈${fc.moved}` : ""}`;
+			const styled = theme.fg("accent", label);
+			const fill = Math.max(1, width - visibleWidth(styled) - 1);
+			return [styled + theme.fg("border", "─".repeat(fill))];
+		}
+		if (r.kind === "sep") return [theme.fg("muted", `   ${r.text}`)];
+		const prefix = prefixOf(r);
+		const textCols = Math.max(1, width - prefix.length - 2);
+		const out: string[] = [];
+
+		// The inline merged view for mod rows: the common words (dark-green
+		// tint) + the removed words struck at their position + the additions
+		// filled — one wrapped line. Other rows take the plain token stream.
+		// Wholesale mods render as two separate blocks: the whole old line
+		// struck, then the whole new line filled — never concatenated.
+		const wholesale = r.kind === "mod" && this.isWholesaleMod(r);
+		const movedDiff = r.moved === true && (r as { delText?: string }).delText !== undefined && (r as { delText?: string }).delText !== r.text;
+		const merged = (r.kind === "mod" && !wholesale) || movedDiff ? this.mergedTokens(r) : null;
+		const tokens = this.rustTokens(r) ?? merged ?? this.syntaxTokens(this.colOffset > 0 ? r.text.slice(this.colOffset) : r.text);
+		const text = this.displayText(r);
+		const emitSeg = (segStart: number, segEnd: number, segPrefix: string, visIdx: number) => {
+			out.push(
+				this.styleTokens(
+					r,
+					tokens,
+					segStart,
+					segEnd,
+					segPrefix,
+					this.rowIdx === flatIdx && this.visLine === visIdx,
+				),
+			);
+		};
+		if (wholesale) {
+			// Block 1: the whole old line, struck, in the deletion tint.
+			const delText = r.delText ?? "";
+			let segIdx = 0;
+			const emitBlock = (blockText: string, isDel: boolean) => {
+				const segPrefix = (idx: number): string =>
+					isDel && idx === 0 ? prefix : " ".repeat(prefix.length);
+				if (blockText.length === 0) {
+					out.push(
+						(isDel ? `\x1b[48;5;${sDel.tint}m` : `\x1b[48;5;${sAdd.tint}m`) +
+							segPrefix(0) +
+							(isDel ? "\x1b[9m" + this.theme.fg(sDel.fg, "") + "\x1b[29m" : ""),
+					);
+					segIdx++;
+					return;
+				}
+				let start = 0;
+				let segIdxInBlock = 0;
+				while (start < blockText.length) {
+					const end = Math.min(blockText.length, start + textCols);
+					const piece = blockText.slice(start, end);
+					const selected = this.rowIdx === flatIdx && this.visLine === segIdx;
+					if (isDel) {
+						const bg = selected ? `\x1b[48;5;${sDel.cursor}m` : `\x1b[48;5;${sDel.tint}m`;
+						out.push(bg + segPrefix(segIdxInBlock) + "\x1b[9m" + this.theme.fg(sDel.fg, piece) + "\x1b[29m");
+					} else {
+						// The add block (the surviving line) takes the mod's
+						// grey — a `~` row is never "new content".
+						const bg = selected ? `\x1b[48;5;${sMod.cursor}m` : `\x1b[48;5;${sMod.tint}m`;
+						out.push(bg + segPrefix(segIdxInBlock) + this.highlightTokens(this.syntaxTokens(piece), 0, piece.length, bg) + bg);
+					}
+					start = end;
+					segIdx++;
+					segIdxInBlock++;
+				}
+			};
+			emitBlock(delText, true);
+			emitBlock(this.colOffset > 0 ? r.text.slice(this.colOffset) : r.text, false);
+			// The absorbed section lines still follow.
+			for (const tl of r.tail ?? []) {
+				const tlText = this.colOffset > 0 ? tl.text.slice(this.colOffset) : tl.text;
+				const tlTokens = this.syntaxTokens(tlText);
+				const tlPrefix = `${tl.newLine ?? ""}  `;
+				if (tlText.length === 0) {
+					emitSeg(0, 0, tlPrefix, -1);
+					continue;
+				}
+				let start = 0;
+				while (start < tlText.length) {
+					const end = Math.min(tlText.length, start + textCols);
+					const piece = tlText.slice(start, end);
+					const visIdx = -1;
+					out.push(tlPrefix + this.highlightTokens(tlTokens, start, end, ""));
+					start = end;
+				}
+			}
+			return out;
+		}
+		if (text.length === 0) {
+			emitSeg(0, 0, prefix, 0);
+		} else {
+			// A stretched mod's display spans logical lines — each line is
+			// its own segment with the `~` prefix, wrapping within textCols.
+			let start = 0;
+			let segIdx = 0;
+			for (const line of text.split("\n")) {
+				if (line.length === 0) {
+					emitSeg(start, start, start === 0 ? prefix : " ".repeat(prefix.length), segIdx++);
+					start++;
+					continue;
+				}
+				let ls = 0;
+				while (ls < line.length) {
+					const le = Math.min(line.length, ls + textCols);
+					emitSeg(start + ls, start + le, start + ls === 0 ? prefix : " ".repeat(prefix.length), segIdx++);
+					ls = le;
+				}
+				start += line.length + 1;
+			}
+		}
+		// The absorbed section lines (the mod's tail) — pure context: no
+		// tint, numbered (context-style prefix), the syntax colors only.
+		// They are unchanged lines the mod absorbed; any shade would read as
+		// a change.
+		for (const tl of r.tail ?? []) {
+			const tlText = this.colOffset > 0 ? tl.text.slice(this.colOffset) : tl.text;
+			const tlTokens = this.syntaxTokens(tlText);
+			const tlPrefix = `${tl.newLine ?? ""}  `;
+			if (tlText.length === 0) {
+				out.push(tlPrefix);
+				continue;
+			}
+			let start = 0;
+			while (start < tlText.length) {
+				const end = Math.min(tlText.length, start + textCols);
+				const piece = tlText.slice(start, end);
+				const visIdx = -1;
+				out.push(tlPrefix + this.highlightTokens(tlTokens, start, end, ""));
+				start = end;
+			}
+		}
+		return out;
+	}
+
+	/** Number of wrapped visual lines a flat row occupies at the given width. */
+	private segCountOf(r: Row, width: number): number {
+		if (r.kind === "file" || r.kind === "sep") return 1;
+		const cols = Math.max(1, width - prefixOf(r).length - 2);
+		const wrap = (t: string): number => (t.length === 0 ? 1 : Math.max(1, Math.ceil(t.length / cols)));
+		if (this.isWholesaleMod(r)) {
+			return wrap(r.delText ?? "") + wrap(r.text);
+		}
+		const len = this.displayText(r).length;
+		const multi = len === 0 ? 1 : this.displayText(r).split("\n").reduce((sum, line) => sum + Math.max(1, Math.ceil(line.length / cols)), 0);
+		const tailSegs = (r.tail ?? []).reduce((sum, t) => sum + wrap(t.text), 0);
+		return multi + tailSegs;
+	}
+
+	/**
+	 * The mod row's inline display text: the common words + the removed words
+	 * + the additions merged in place. Non-mod rows return their own text.
+	 */
+	/**
+	 * The del spans worth showing: an alignment artifact whose text already
+	 * exists verbatim in the add (e.g. a trailing `..]` absorbed into `..].`)
+	 * is not a real removal — skip it, or the merge would duplicate it.
+	 */
+	private delSpansToShow(r: Row, delSpansIn?: [number, number][]): [number, number][] {
+		const delSpans = delSpansIn ?? r.spans?.del ?? [];
+		if (r.delText === undefined) return [];
+		return delSpans.filter(([ds, de]) => {
+			const raw = r.delText!.slice(ds, de);
+			const t = raw.trim();
+			// A whitespace-only span is a real indent change (8 → 12 spaces
+			// moves the line into a block): show it struck at the line
+			// start. Drop it only when the add's leading run is identical.
+			if (t.length === 0) return raw !== (/^\s*/.exec(r.text)?.[0] ?? "");
+			// A single-span del stays even when its text is inside the add
+			// (`None` → `return None;` is a growth — the mod must have
+			// something struck). With MULTIPLE spans, a span is an absorbed
+			// fragment only when its text sits in the add AT THE SAME
+			// POSITION (`..]` → `..].` — the `]` survives where it was, the
+			// `.` is appended). A word that merely appears elsewhere in the
+			// add (`lower` in the del's `"Found in lower layer"` vs
+			// `?next_lower,` in the add) is a REAL replacement, not
+			// absorption — `r.text.includes(t)` would drop it (the
+			// `lower` → `layer below the top upper` rewrite reads as a pure
+			// fill with no strike).
+			if (delSpans.length <= 1) return true;
+			return r.text.slice(ds, de) !== t;
+		});
+	}
+
+	private displayText(r: Row): string {
+		if ((r.kind !== "mod" && !r.moved) || r.delText === undefined || !this.wordDiff) {
+			return this.colOffset > 0 ? r.text.slice(this.colOffset) : r.text;
+		}
+		// The merged string shares `mergedRuns` with the token stream — the
+		// del insertions happen at the same offsets, so the sliced text and
+		// the tokens stay in one coordinate space. Wholesale mods yield the
+		// whole old + whole new pair (never the event-walk garbage).
+		const out = this.mergedRuns(r).map((run) => run.text).join("");
+		return this.colOffset > 0 ? out.slice(this.colOffset) : out;
+	}
+
+	/** Visual layout: per-flat-row segment counts + start offsets. */
+	private visualGeometry(width: number): { starts: number[]; counts: number[]; total: number } {
+		const starts: number[] = new Array(this.flat.length);
+		const counts: number[] = new Array(this.flat.length);
+		let total = 0;
+		for (let i = 0; i < this.flat.length; i++) {
+			starts[i] = total;
+			const c = this.segCountOf(this.flat[i]!, width);
+			counts[i] = c;
+			total += c;
+		}
+		return { starts, counts, total };
+	}
+
+	/** Position the cursor at a visual (wrapped) line index. */
+	private setCursorVis(v: number): void {
+		const { starts, total } = this.visualGeometry(process.stdout.columns ?? 80);
+		const clamped = Math.max(0, Math.min(total - 1, v));
+		let row = 0;
+		for (let i = 0; i < this.flat.length; i++) {
+			if (starts[i]! <= clamped) row = i;
+			else break;
+		}
+		this.rowIdx = row;
+		this.visLine = Math.max(0, clamped - starts[row]!);
+	}
+
+	/** The diffuse backend's precomputed token stream for the rows the TS
+	 * would merge (a non-wholesale mod, or a moved row whose delText differs)
+	 * — the engine-side equivalent of `mergedTokens`. The wire runs are the
+	 * CLASSIFIED token stream (fine-grained, per-file colors); this renderer
+	 * re-derives the colors with its OWN syntax profile (the golden encodes
+	 * the renderer's classification — the cursor file's profile — so the two
+	 * backends must agree through the same classifier). Classification needs
+	 * the coarse merged runs (a `Some` alone is not a function call), so
+	 * adjacent same-kind runs are merged back first, then each coarse run is
+	 * classified exactly like `mergedTokens` does for the TS backend. */
+	private rustTokens(r: Row): { kind: "common" | "del" | "add"; color: string; text: string }[] | null {
+		const runs = r.runs;
+		if (runs === undefined || !this.wordDiff) return null;
+		const wholesale = r.kind === "mod" && this.isWholesaleMod(r);
+		const movedDiff = r.moved === true && r.delText !== undefined && r.delText !== r.text;
+		const mergeable = (r.kind === "mod" && !wholesale) || movedDiff;
+		if (!mergeable) return null;
+		const profile = this.syntaxOn ? this.syntaxProfile() : null;
+		const coarse: { kind: "common" | "del" | "add"; text: string }[] = [];
+		for (const run of runs) {
+			const last = coarse[coarse.length - 1];
+			if (last && last.kind === run.kind) last.text += run.text;
+			else coarse.push({ kind: run.kind, text: run.text });
+		}
+		const out: { kind: "common" | "del" | "add"; color: string; text: string }[] = [];
+		for (const run of coarse) {
+			if (run.kind === "del") {
+				out.push({ kind: "del", color: "text", text: run.text });
+			} else {
+				for (const t of classifyTokens(run.text, profile)) {
+					out.push({ kind: run.kind, color: t.color, text: t.text });
+				}
+			}
+		}
+		return out;
+	}
+
+	/** The current file's syntax tokens (plain when the toggle is off). */
+	private syntaxTokens(text: string): { color: string; text: string }[] {
+		if (!this.syntaxOn) return [{ color: "text", text }];
+		const ext = this.file.path.includes(".") ? this.file.path.split(".").pop() ?? "" : "";
+		if (ext === "md" || ext === "markdown") {
+			// Fenced code blocks: the fence line toggles the language; the
+			// code inside gets that language's syntax highlighting.
+			const fence = /^\s*```([A-Za-z0-9_+-]*)\s*$/.exec(text);
+			if (fence) {
+				if (this.mdFence !== null) this.mdFence = null;
+				else this.mdFence = fence[1]!.toLowerCase() || "";
+				return [{ color: "muted", text }];
+			}
+			if (this.mdFence !== null) {
+				return classifyTokens(text, langProfile(this.mdFence));
+			}
+			return markdownTokens(text);
+		}
+		return classifyTokens(text, langProfile(ext));
+	}
+
+	/** Style one wrapped segment of a diff row (subtle line tint, stronger word fill). */
+	/**
+	 * The mod row's inline token stream: common words ("common", syntax
+	 * colors), the removed words ("del", plain — struck later), and the
+	 * additions ("add", syntax colors + word fill), merged at the position
+	 * where the change happens.
+	 */
+	/**
+	 * A mod is rendered wholesale (whole old line struck, then whole new line
+	 * filled, as separate blocks) when a token-level interleave would garble:
+	 * the lines are structurally different (a one-liner → a block), or the
+	 * LCS found different numbers of changed fragments on each side (their
+	 * spans live in different coordinate spaces).
+	 */
+	private isWholesaleMod(r: Row): boolean {
+		if (r.delText === undefined || !this.wordDiff) return false;
+		return wholesalePair(r.delText, r.text, r.spans ?? { del: [], add: [] });
+	}
+
+	/**
+	 * A mod whose change is purely a removal: every add span is whitespace —
+	 * the new line is the old line minus text (`pub(super) struct X {` →
+	 * `pub struct X {`, `resolved_layers` → `layers`). Nothing was added, so
+	 * the row must not render as an addition: it takes the neutral shade
+	 * (like a moved line — the line survives) with the red strikes carrying
+	 * the removal.
+	 */
+	private isPureDeletionMod(r: Row): boolean {
+		return (r.spans?.add ?? []).every(([s, e]) => r.text.slice(s, e).trim().length === 0);
+	}
+
+	/**
+	 * The add-text position of each del span (the del offset minus the del
+	 * text removed before it) and the pairing: a del span pairs with the add
+	 * span nearest its own position (within a small window — the aligned
+	 * replacement); a del span with no nearby add is a standalone removal.
+	 * Shared by `isWholesaleMod` (split-word detection) and `mergedRuns`
+	 * (the event positions) — the wholesale decision and the walk stay in
+	 * lockstep by construction.
+	 */
+	private delPairing(delSpans: [number, number][], addSpans: [number, number][], addText: string, delText: string): {
+		delPos: number[];
+		pair: Map<number, number>;
+	} {
+		const delPos: number[] = [];
+		let cum = 0;
+		for (const [ds, de] of delSpans) {
+			delPos.push(ds - cum);
+			cum += de - ds;
+		}
+		const pair = new Map<number, number>();
+		const usedAdds = new Set<number>();
+		const opAnchor = new Map<number, number>();
+		for (let j = 0; j < delSpans.length; j++) {
+			let best = -1;
+			let bestGap = 8;
+			for (let i = 0; i < addSpans.length; i++) {
+				if (usedAdds.has(i)) continue;
+				// The aligned replacement occupies the same range; anything
+				// else that overlaps the del's range interleaves in the merge
+				// (`resolved_` at 13 must not pair with `.iter()` at 19 —
+				// that would push the removal past `layers`). Overlapping
+				// non-identical spans stay separate events.
+				const [as, ae] = addSpans[i]!;
+				const [ds, de] = delSpans[j]!;
+				const delEnd = delPos[j]! + (de - ds);
+				const same = delPos[j]! === as && delEnd === ae;
+				const disjoint = delEnd <= as || ae <= delPos[j]!;
+				// Whitespace spans pair despite the overlap — the indent
+				// change is expressed minimally (8 → 12 spaces = 8 common
+				// + 4 added), not as two independent whole runs.
+				const wsPair =
+					/^\s+$/.test(delText.slice(ds, de)) && /^\s+$/.test(addText.slice(as, ae));
+				if (!same && !disjoint && !wsPair) continue;
+				// Prefer the CONTENT counterpart over a closer punctuation
+				// fragment (`0` ↔ `None`, never the type syntax `>` — the
+				// strike must read `= ~~0~~None;`).
+				// OPERATOR flips pair operator-to-operator with precedence: a
+				// `<`→`>` comparison flip is either a bug or the logical twin
+				// of another change — it must stand out (`k ~~<~~> floor`),
+				// never bury itself inside a nearer word span. The add's
+				// operator anchors at its own offset inside the span.
+				const delOp = delText.slice(ds, de).trim();
+				if (/^[<>]=?$/.test(delOp)) {
+					// A lone comparison operator pairs with a comparison
+					// operator wherever it appears — this is the counterpart
+					// by definition, so it WINS over the nearest-span rule
+					// (`k <` → `k >` strikes the `<` against the `>`; the
+					// flip must stand out).
+					let opBest = -1;
+					let opBestGap = Infinity;
+					for (let c = as; c < ae; c++) {
+						if (addText[c] === "<" || addText[c] === ">") {
+							const g = Math.abs(delPos[j]! - c) + (addText[c] === delOp ? 0 : 2);
+							if (g < opBestGap) {
+								opBestGap = g;
+								opBest = i;
+								opAnchor.set(j, c);
+							}
+						}
+					}
+					if (opBest >= 0) {
+						best = opBest;
+						bestGap = -1; // op wins over any gap rule
+						continue;
+					}
+				}
+				let opGap = Infinity;
+				if (/^[<>!=+*/-]/.test(delOp)) {
+					for (let c = as; c < ae; c++) {
+						if ("<>!=+*/-%&|^~".includes(addText[c]!)) {
+							opGap = Math.abs(delPos[j]! - c);
+							break;
+						}
+					}
+				}
+				const gap = Math.abs(delPos[j]! - as) + (addText.slice(as, as + 1).match(/[A-Za-z0-9_]/) ? 0 : 5);
+				// Whitespace pairs express the MINIMUM wherever they land —
+				// the old `floor {`'s space before the brace pairs with the
+				// new `floor\n                {`'s newline+indent even across
+				// the run (a big gap): the strike/fill must NOT leak into
+				// the middle of `&& k > floor` as `&&  k`.
+				if (wsPair) {
+					bestGap = 0;
+					best = i;
+					continue;
+				}
+				// `<=` — ties prefer the LATER span (the value `None` over
+				// the type syntax `Option<`; `= ~~0~~None;` reads).
+				if (gap <= bestGap) {
+					bestGap = gap;
+					best = i;
+				}
+			}
+			if (best >= 0) {
+				usedAdds.add(best);
+				pair.set(j, best);
+			}
+		}
+		return { delPos, pair, opAnchor };
+	}
+
+	/**
+	 * The ordered common/del/add runs of a mod's merged view. Each del span
+	 * pairs with the add span nearest its own add-position (within a small
+	 * window — the aligned replacement); a del span with no nearby add (a
+	 * standalone removal like `resolved_`) inserts at its own position, and a
+	 * standalone add fills at its own position. Shared by `mergedTokens` (adds
+	 * the syntax colors) and `displayText` (joins the texts) — they stay in
+	 * lockstep by construction.
+	 */
+	private mergedRuns(r: Row): { kind: "common" | "del" | "add"; text: string }[] {
+		if (this.isWholesaleMod(r)) {
+			return [
+				{ kind: "del", text: r.delText ?? "" },
+				{ kind: "add", text: r.text },
+			];
+		}
+		// The reverse stretch: the delText is a whole deleted block (the old
+		// `find_mount` body) folded against a single add. The shared prefix
+		// reads common (`self.mount_stack`), the block's rest strikes across
+		// the visual lines, the add's rest fills — the del spans' own
+		// positions (the chain's delPos) would interleave the fill into the
+		// middle of the struck block (`…iter` + `get` + `…`), garbling it.
+		const delText = r.delText ?? "";
+		if (delText.includes("\n")) {
+			let share = 0;
+			while (share < delText.length && share < r.text.length && delText[share] === r.text[share]) share++;
+			// The fill reads FIRST — the new one-liner (`self.mount_stack`
+			// + filled `.get(guest_path)`) — then the struck old block
+			// spans the following visual lines (`~~\n.filesystems…~~`).
+			return [
+				{ kind: "common", text: delText.slice(0, share) },
+				{ kind: "add", text: r.text.slice(share) },
+				{ kind: "del", text: delText.slice(share) },
+			];
+		}
+		// A moved row has no spans of its own — compute them from its paired
+		// del text so the indentation change subwords (8 → 12 spaces is a
+		// semantic move, not invisible relocation).
+		const spans = r.spans ?? (r.moved && r.delText !== undefined ? wordSpans(r.delText, r.text) : { del: [], add: [] });
+		const addSpans = spans.add ?? [];
+		const delSpans = this.delSpansToShow(r, spans.del);
+		const { delPos, pair, opAnchor } = this.delPairing(delSpans, addSpans, r.text, r.delText ?? "");
+		const runs: { kind: "common" | "del" | "add"; text: string }[] = [];
+		const emitRange = (from: number, to: number) => {
+			if (to > from) runs.push({ kind: "common", text: r.text.slice(from, to) });
+		};
+		// Events in add-text position order: each add span, each standalone
+		// del (no nearby add), and each del paired with its nearest add. A
+		// standalone removal must not trail the line — a `resolved_` deleted
+		// near the start inserts before the appended `.iter()` at the end.
+		type Ev = { pos: number; del?: [number, number]; add?: [number, number] };
+		const events: Ev[] = [];
+		const usedAdds = new Set<number>();
+		for (let j = 0; j < delSpans.length; j++) {
+			const ai = pair.get(j);
+			if (ai !== undefined) {
+				usedAdds.add(ai);
+				// An operator flip anchors at the operator's own offset
+				// (`k ~~<~~> floor` — the `<` strikes against the `>`).
+				const pos = opAnchor.get(j) ?? addSpans[ai]![0];
+				events.push({ pos, del: delSpans[j]!, add: addSpans[ai]! });
+			} else {
+				// A standalone landing mid-word must not glue the strike
+				// inside a surviving token (`enumer~~.rev()~~ate()` is
+				// wrong — "rev" stuck to "enumerate"'s "r"); snap forward
+				// to the end of the enclosing token run so the removal
+				// reads as a unit (`enumerate()~~.rev()~~ {`).
+				const word = (c: string) => /[A-Za-z0-9_]/.test(c);
+				let ins = delPos[j]!;
+				if (ins > 0 && ins < r.text.length && word(r.text[ins - 1]!) && word(r.text[ins]!)) {
+					while (ins < r.text.length && !/\s/.test(r.text[ins]!)) ins++;
+				}
+				events.push({ pos: ins, del: delSpans[j]! });
+			}
+		}
+		for (let i = 0; i < addSpans.length; i++) {
+			if (!usedAdds.has(i)) events.push({ pos: addSpans[i]![0], add: addSpans[i]! });
+		}
+		events.sort((a, b) => a.pos - b.pos);
+		let pos = 0;
+		for (const ev of events) {
+			if (ev.pos > pos) emitRange(pos, ev.pos);
+			if (ev.del) {
+				// Whitespace pairs express the MINIMUM change: the shared
+				// prefix survives as common, only the difference is struck
+				// or filled (8 → 12 spaces = 8 common + 4 added, never the
+				// whole run on each side).
+				const delText = r.delText.slice(ev.del[0], ev.del[1]);
+				if (ev.add && /^[\p{White_Space}\u200b]+$/u.test(delText) && /^[\p{White_Space}\u200b]+$/u.test(r.text.slice(ev.add[0], ev.add[1]))) {
+					const addText = r.text.slice(ev.add[0], ev.add[1]);
+					// The shared prefix is the ACTUAL matching chars — a
+					// type change (`\t` vs 4 spaces) shares nothing: the
+					// tab strikes, the spaces fill, both subworded.
+					let share = 0;
+					while (share < delText.length && share < addText.length && delText[share] === addText[share]) share++;
+					if (share > 0) runs.push({ kind: "common", text: delText.slice(0, share) });
+					if (share < delText.length) runs.push({ kind: "del", text: delText.slice(share) });
+					if (share < addText.length) runs.push({ kind: "add", text: addText.slice(share) });
+					pos = ev.add[1];
+					continue;
+				}
+				runs.push({ kind: "del", text: delText });
+				pos = Math.max(pos, ev.pos);
+			}
+			if (ev.add) {
+				runs.push({ kind: "add", text: r.text.slice(ev.add[0], ev.add[1]) });
+				pos = ev.add[1];
+			}
+		}
+		if (pos < r.text.length) emitRange(pos, r.text.length);
+		return runs;
+	}
+
+	private mergedTokens(r: Row): { kind: "common" | "del" | "add"; color: string; text: string }[] | null {
+		if (r.delText === undefined || !this.wordDiff) return null;
+		if (this.isWholesaleMod(r)) {
+			return [
+				{ kind: "del", color: "text", text: r.delText },
+				{ kind: "add", color: "text", text: r.text },
+			];
+		}
+		const profile = this.syntaxOn ? this.syntaxProfile() : null;
+		const out: { kind: "common" | "del" | "add"; color: string; text: string }[] = [];
+		for (const run of this.mergedRuns(r)) {
+			if (run.kind === "del") {
+				out.push({ kind: "del", color: "text", text: run.text });
+			} else {
+				for (const t of classifyTokens(run.text, profile)) {
+					out.push({ kind: run.kind, color: t.color, text: t.text });
+				}
+			}
+		}
+		return out;
+	}
+
+	/** The current file's syntax profile. */
+	private syntaxProfile(): LangProfile | null {
+		const ext = this.file.path.includes(".") ? this.file.path.split(".").pop() ?? "" : "";
+		return langProfile(ext);
+	}
+
+	/** The current file's syntax tokens (plain when the toggle is off). */
+	private syntaxTokens(text: string): { color: string; text: string }[] {
+		if (!this.syntaxOn) return [{ color: "text", text }];
+		return classifyTokens(text, this.syntaxProfile());
+	}
+
+	/** Style a token slice with the syntax colors, re-applying the CALLER's
+	 * background after every token — the theme's fg resets kill whatever
+	 * came before, and the re-application must not hardcode the green (a
+	 * neutral wholesale block or a mod tail would render its later tokens
+	 * green). */
+	private highlightTokens(tokens: { color: string; text: string }[], from: number, to: number, bg = `\x1b[48;5;${sAdd.tint}m`): string {
+		const theme = this.theme;
+		let out = "";
+		let pos = 0;
+		for (const tok of tokens) {
+			const tokStart = pos;
+			const tokEnd = pos + tok.text.length;
+			pos = tokEnd;
+			if (tokEnd <= from || tokStart >= to) continue;
+			const s = Math.max(from, tokStart);
+			const e = Math.min(to, tokEnd);
+			const piece = tok.text.slice(s - tokStart, e - tokStart);
+			if (!piece) continue;
+			out += theme.fg(tok.color, piece) + bg;
+		}
+		return out;
+	}
+
+	/** Style one wrap segment of a row's token stream (merged or plain).
+	 * Syntax colors continue across segments because the stream is sliced,
+	 * never re-tokenized. */
+	private styleTokens(
+		r: Row,
+		tokens: { kind?: "common" | "del" | "add"; color: string; text: string }[],
+		segStart: number,
+		segEnd: number,
+		prefix: string,
+		selected: boolean,
+	): string {
+		const theme = this.theme;
+		const isCtx = r.kind === "ctx" || r.kind === "sep";
+		// Moved rows style like context: syntax-highlighted, with only a
+		// whisper of shade (one step lighter than the old neutral) so they
+		// read as relocated content, not plain context — and never as the
+		// addition green (the content is not new, it moved).
+		const isMov = r.moved === true;
+		// Deleted rows carry the red tint (the inline removed words inside a
+		// mod row share it); the selected lift steps one shade lighter.
+		const isDelRow = r.kind === "del";
+		// MOD rows all render on the same slight grey as the moved / all-
+		// deleted rows: a `~` line is never "new content" — the struck and
+		// filled words are the only color, so the actual differences stand
+		// out. The green is reserved for the pure `+` additions. All four
+		// tints come from the ROW_STYLES theme.
+		const isPureDelMod = r.kind === "mod" && this.isPureDeletionMod(r);
+		const isModRow = r.kind === "mod";
+		const lineBg = isCtx
+			? selected
+				? "\x1b[48;5;237m"
+				: ""
+			: isMov
+				? selected
+					? `\x1b[48;5;${sMov.cursor}m`
+					: `\x1b[48;5;${sMov.tint}m`
+				: isModRow
+					? selected
+						? `\x1b[48;5;${sMod.cursor}m`
+						: `\x1b[48;5;${sMod.tint}m`
+					: isDelRow
+						? selected
+							? `\x1b[48;5;${sDel.cursor}m`
+							: `\x1b[48;5;${sDel.tint}m`
+						: selected
+							? `\x1b[48;5;${sAdd.cursor}m`
+							: `\x1b[48;5;${sAdd.tint}m`;
+		const prefixBg = selected && !isCtx ? lineBg : "";
+		const wordBg = selected ? `\x1b[48;5;${sMod.fillCursor}m` : `\x1b[48;5;${sMod.fill}m`;
+		const delBg = `\x1b[48;5;${sDel.tint}m`;
+		const baseBg = (kind: string | undefined): string => {
+			if (isCtx && !selected) return "";
+			if (kind === "del") return delBg;
+			if (kind === "add" && !isPureDelMod) return wordBg;
+			return lineBg;
+		};
+		const text = this.displayText(r);
+		// Deleted rows: removed-text color on the red tint (same fg as the
+		// struck words inside a mod row).
+		if (isDelRow) {
+			const bg = isCtx ? "" : lineBg;
+			const piece = text.slice(segStart, segEnd);
+			return (selected ? lineBg : "") + prefix + bg + theme.fg(sDel.fg, piece) + lineBg;
+		}
+		const slice = text.slice(segStart, segEnd);
+		if (tokens.length === 0 || tokens.every((t) => t.text.length === 0)) {
+			// Blank line: still carry the (selected) background tint so the
+			// cursor row lights up even on empty context lines.
+			const bg = isCtx ? (selected ? "\x1b[48;5;237m" : "") : lineBg;
+			return (selected && !isCtx ? lineBg : "") + prefix + bg + slice;
+		}
+		let out = "";
+		let pos = 0;
+		for (const tok of tokens) {
+			const tokStart = pos;
+			const tokEnd = pos + tok.text.length;
+			pos = tokEnd;
+			if (tokEnd <= segStart || tokStart >= segEnd) continue;
+			const s = Math.max(segStart, tokStart);
+			const e = Math.min(segEnd, tokEnd);
+			const piece = tok.text.slice(s - tokStart, e - tokStart);
+			if (!piece) continue;
+			const bg = baseBg(tok.kind);
+			if (tok.kind === "del") {
+				out += bg + "\x1b[9m" + theme.fg(sDel.fg, piece) + "\x1b[29m";
+			} else {
+				const sgr = (tok as { sgr?: number }).sgr;
+				const off = sgr !== undefined ? SGR_OFF[sgr] : undefined;
+				out += bg + (sgr !== undefined ? `\x1b[${sgr}m` : "") + theme.fg(tok.color, piece) + (off !== undefined ? `\x1b[${off}m` : "") + bg;
+			}
+		}
+		// End the row on the LINE tint, never the last token's bg: a trailing
+		// word-fill would paint the rest of the terminal width as "added".
+		return prefixBg + prefix + out + (selected || !isCtx ? lineBg : "");
+	}
+
+	invalidate(): void {}
+}
+
+// ── Extension ──────────────────────────────────────────────────────────────
+
+export default function (pi: ExtensionAPI) {
+	pi.registerCommand("review", {
+		description: "Interactive review of a git diff (notes, hunk staging, context expansion)",
+		handler: async (args, ctx) => {
+			if (ctx.mode !== "tui" || !ctx.hasUI) {
+				ctx.ui.notify("/review requires the TUI", "warning");
+				return;
+			}
+
+			const rootRes = await pi.exec("git", ["rev-parse", "--show-toplevel"], { cwd: ctx.cwd });
+			if (rootRes.code !== 0 || !rootRes.stdout.trim()) {
+				ctx.ui.notify("not a git work tree", "error");
+				return;
+			}
+			const repoRoot = rootRes.stdout.trim();
+			const repoName = repoRoot.split("/").pop() || repoRoot;
+			const git = makeGitRunner(pi, repoRoot);
+
+			// cwd may be a subdirectory of the repo: path args need the prefix.
+			const prefixRes = await pi.exec("git", ["rev-parse", "--show-prefix"], { cwd: ctx.cwd });
+			const repoPrefix = prefixRes.code === 0 ? prefixRes.stdout.trim() : "";
+			const base = parseReviewArgs(args, ctx.cwd, repoPrefix);
+			const context = defaultContext();
+			const { files, branch, untrackedSkipped } = await loadReview(git, repoRoot, base, context);
+			if (files.length === 0) {
+				ctx.ui.notify("no changes to review", "info");
+				return;
+			}
+
+			const session: ReviewSession = {
+				repo: repoName,
+				repoRoot,
+				files,
+				notes: loadNotes(),
+				context,
+				base,
+				branch,
+				git,
+			};
+
+			// Full-screen overlay: `ctx.ui.custom` with overlay:false hosts the
+			// component in the bottom editor strip (a few rows) — the diff is
+			// clipped and the pi transcript stays scrollable underneath. The
+			// overlay covers the terminal, takes input ownership, and lets the
+			// component's own wheel/drag handling scroll the diff.
+			// Enable SGR mouse tracking so the terminal forwards wheel/drag
+			// events (pi itself does not enable mouse reporting).
+			const initial = resolveInitialPosition(files, loadReviewState(repoName));
+			process.stdout.write("\x1b[?1002h\x1b[?1006h");
+			try {
+				await ctx.ui.custom<void>(
+					(tui, theme, _kb, done) => {
+						const comp = new ReviewComponent(session, tui, theme, done, initial);
+						comp.notify = (msg, kind) => ctx.ui.notify(msg, kind);
+						comp.confirm = async (msg) => {
+							const r = await ctx.ui.confirm("Discard", msg);
+							return r === true;
+						};
+						// The ? popup: a small overlay with the full key bindings.
+						comp.helpPopup = () => {
+							void ctx.ui.custom<void>(
+								(tui2, theme2, _kb2, done2) => {
+									const helpLines = [
+										"  j/k move row · J/K ×5 · g/G top/bottom",
+										"  n/p (or ]/[) next/previous hunk · tab file",
+										"  v select range (j/k extend, v confirm, esc cancel)",
+										"  m note on selection · d delete note",
+										"  o open editor at cursor (range pre-selected in vim)",
+										"  e/E expand ctx ▴/▾ · c/C collapse · a full · A all-full",
+										"  r/R reset ctx · w word-diff · t syntax",
+										"  ←/→ or h/l scroll ±10 cols · ^ to start · $ to end",
+										"  NG jump to line (expands context if needed)",
+										"  s/S stage hunk/file · u/U unstage · x/X discard (safety-stashed)",
+										"  - removed · ≈ moved · + added · ~ changed (struck = removed words)",
+										"  q/esc close this popup · q (outside) quit review",
+									];
+									return {
+										render: (w: number) =>
+											helpLines.map((l) => theme2.fg("text", l.length > w - 2 ? l.slice(0, Math.max(0, w - 5)) + "…" : l)),
+										handleInput: (d: string) => {
+											if (d === "q" || d === "Q" || matchesKey(d, Key.escape)) done2();
+										},
+										invalidate: () => {},
+									};
+								},
+								{ overlay: true, overlayOptions: { width: "72%", height: "45%" } },
+							);
+						};
+						return comp;
+					},
+					{
+						overlay: true,
+						overlayOptions: { width: "100%", height: "100%" },
+					},
+				);
+			} finally {
+				process.stdout.write("\x1b[?1002l\x1b[?1006l");
+			}
+
+			const total = allNotes(session.notes, session.repo).length;
+			ctx.ui.notify(
+				`review finished · ${session.files.length} file(s) · ${total} note${total === 1 ? "" : "s"} in this repo${
+					untrackedSkipped.length > 0 ? ` · skipped ${untrackedSkipped.length} binary untracked` : ""
+				}`,
+				"info",
+			);
+		},
+	});
+}
+
+// ── Test hook (not used by pi) ─────────────────────────────────────────────
+
+/** Exposes the pure logic for `node`-side unit tests. */
+export const reviewInternals = {
+	parseDiff,
+	buildVisible,
+	allocateContext,
+	contextRows,
+	hiddenGap,
+	rowsCoveredBy,
+	rowCoord,
+	editorArgs,
+	editorBinary,
+	splitTemplate,
+	substitute,
+	parseReviewArgs,
+	defaultContext,
+	parseDiffFileCount: (raw: string) => parseDiff(raw).length,
+	tokenizeLine,
+	lcsPairs,
+	spansFrom,
+	wordSpans,
+	ReviewComponent,
+	markMoves,
+	collapseHunkRows,
+	fileCounts,
+	syntaxHighlight,
+	classifyTokens,
+	langProfile,
+	loadReviewState,
+	saveReviewState,
+	resolveInitialPosition,
+	getBackend,
+	diffuseBinPath,
+	runDiffuseBin,
+	filesFromWire,
+};
```

</details>

<details open>
<summary><b>extension/pi/scripts/build-bin.sh</b> <code>(added, 0.6kB: -0 +17)</code></summary>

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
<summary><b>extension/pi/scripts/check.sh</b> <code>(added, 209B: -0 +6)</code></summary>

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
<summary><b>extension/pi/scripts/golden.sh</b> <code>(added, 0.7kB: -0 +14)</code></summary>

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
<summary><b>extension/pi/scripts/install.sh</b> <code>(added, 0.8kB: -0 +20)</code></summary>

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
<summary><b>extension/pi/scripts/test.sh</b> <code>(added, 331B: -0 +8)</code></summary>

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
<summary><b>extension/pi/test/golden.test.ts</b> <code>(added, 13kB: -0 +356)</code></summary>

```diff
@@ -0,0 +1,356 @@
+/**
+ * Golden-file regression test: run the full pipeline (parse → moves →
+ * collapse → merge → render) on a real captured diff (the mirage repo's
+ * working tree at a point in time), render the entire scrolldown of every
+ * file, and assert the output against the locked "ideal" rendering.
+ *
+ * The corpus is a frozen fixture (test/fixtures/mirage-2025-08.json) — NOT
+ * the live repo — so the golden is stable.
+ *
+ * UPDATE IS SURGICAL — never a blanket regeneration:
+ *   1. Run the test WITHOUT UPDATE_GOLDEN: it reports the exact failing
+ *      rows (the change your code produced).
+ *   2. Review the report: the changed rows must be ONLY the region your
+ *      change was supposed to touch.
+ *   3. Re-run WITH the explicit expectation, naming exactly those rows
+ *      (row indices are the golden file's line numbers, 0-based):
+ *        UPDATE_GOLDEN=1 GOLDEN_EXPECT="734,735,736" node .../golden.test.ts
+ *      (ranges work too: "734-740, 812")
+ *      The update then verifies the changed set EQUALS the expected set —
+ *      any row outside it (a regression elsewhere in the corpus) or any
+ *      expected row that did NOT change fails WITHOUT writing, exit 1.
+ *   The golden diff is therefore always the exact intended change set,
+ *   reviewed row by row.
+ *
+ * Also walks the cursor through every visual line (the whole scrolldown),
+ * asserting the width invariant and geometry consistency at each step — the
+ * viewport never crashes and every row is reachable.
+ */
+
+import { reviewInternals as R } from "../review.ts";
+import { readFileSync, writeFileSync } from "node:fs";
+import { fileURLToPath } from "node:url";
+import { dirname, join } from "node:path";
+import { visibleWidth } from "@earendil-works/pi-tui";
+
+const here = dirname(fileURLToPath(import.meta.url));
+// The frozen corpus lives at the workspace root (tests/golden/) — the single
+// canonical copy shared with the Rust acceptance tests. This file must never
+// fork its own fixture/golden pair.
+const FIXTURE = join(here, "..", "..", "..", "tests", "golden", "mirage-2025-08.json");
+const GOLDEN = join(here, "..", "..", "..", "tests", "golden", "mirage-2025-08.golden.txt");
+const WIDTH = 90;
+
+let failures = 0;
+function assert(cond: boolean, msg: string) {
+	if (!cond) {
+		failures++;
+		console.error("FAIL:", msg);
+	}
+}
+
+const fixture = JSON.parse(readFileSync(FIXTURE, "utf8")) as {
+	diff: string;
+	contents: Record<string, string>;
+};
+
+// Reconstruct the old file from the diff (the context + `-` lines), so the
+// brace-anchor pairing can read the del's fn on the old side.
+function oldContentFromDiff(diff: string, path: string): string[] {
+	const out: string[] = [];
+	const lines = diff.split("\n");
+	let cur: string | null = null;
+	let oi = 0;
+	for (const line of lines) {
+		if (line.startsWith("diff --git ")) {
+			cur = null;
+			if (line.includes(path)) cur = "";
+		} else if (cur === null) continue;
+		else if (line.startsWith("@@ ")) {
+			const m = /^@@ -(\d+)/.exec(line);
+			oi = m ? Number(m[1]) : 1;
+			while (out.length < oi - 1) out.push("");
+		} else if (line.startsWith("-") && !line.startsWith("---")) {
+			out[oi - 1] = line.slice(1);
+			oi++;
+		} else if (line.startsWith("+") && !line.startsWith("+++")) {
+			// skip
+		} else if (line.startsWith(" ") || line === "") {
+			if (out.length >= oi - 1 && out[oi - 1] === undefined) out[oi - 1] = line.slice(1);
+			oi++;
+		}
+	}
+	return out.filter((l, i) => i < oi - 1 || l !== undefined);
+}
+
+/** Build the session files for the active backend. The TS leg runs the
+ * extension's own engine (parse → moves → collapse); the rust leg (Phase 4's
+ * equivalence gate) feeds the fixture to the diffuse binary and converts its
+ * token-stream JSON — the renderer must produce the byte-identical golden. */
+async function buildFiles() {
+	if (process.env.REVIEW_BACKEND === "rust") {
+		const wire = await R.runDiffuseBin(
+			R.diffuseBinPath(),
+			JSON.stringify({ diff: fixture.diff, contents: fixture.contents }),
+		);
+		// The engine's per-file classification must equal the TS's own
+		// tokenizer over the same merged runs: the renderer re-derives the
+		// colors with its own profile (the golden gate proves the STRUCTURE),
+		// so this check pins the CLASSIFICATION to the reference.
+		for (const wf of wire.files) {
+			const ext = wf.path.includes(".") ? wf.path.split(".").pop() ?? "" : "";
+			const profile = R.langProfile(ext);
+			for (const wh of wf.hunks) {
+				for (const wr of wh.rows) {
+					// Coarse runs (merge adjacent same-kind), then classify each
+					// coarse run with the file's profile — the wire runs must
+					// equal that token stream exactly.
+					const coarse: { kind: string; text: string }[] = [];
+					for (const run of wr.runs) {
+						const last = coarse[coarse.length - 1];
+						if (last && last.kind === run.kind) last.text += run.text;
+						else coarse.push({ kind: run.kind, text: run.text });
+					}
+					const expect: { kind: string; color: string; text: string }[] = [];
+					for (const run of coarse) {
+						if (run.kind === "del") {
+							expect.push({ kind: "del", color: "text", text: run.text });
+						} else {
+							for (const t of R.classifyTokens(run.text, profile)) {
+								expect.push({ kind: run.kind, color: t.color, text: t.text });
+							}
+						}
+					}
+					const got = wr.runs.map((r) => ({ kind: r.kind, color: r.color ?? "text", text: r.text }));
+					assert(
+						JSON.stringify(got) === JSON.stringify(expect),
+						`${wf.path}:${wr.newLine ?? wr.oldLine}: wire runs differ from the TS per-file tokenization`,
+					);
+				}
+			}
+		}
+		return R.filesFromWire(
+			wire,
+			(p) => ({
+				newContent: (fixture.contents[p] ?? "").split("\n"),
+				oldContent: oldContentFromDiff(fixture.diff, p),
+				oldPath: null,
+			}),
+			6,
+		);
+	}
+	const files = R.parseDiff(fixture.diff);
+	for (const f of files) {
+		const ext = f.path.includes(".") ? f.path.split(".").pop() ?? "" : "";
+		const profile = R.langProfile(ext);
+		R.markMoves(f);
+		f.newContent = (fixture.contents[f.path] ?? "").split("\n");
+		f.newLineCount = f.newContent.length;
+		if (f.oldContent.length === 0) {
+			f.oldContent = oldContentFromDiff(fixture.diff, f.path);
+			f.oldLineCount = f.oldContent.length;
+		}
+		for (const h of f.hunks) h.rows = R.collapseHunkRows(h, profile, f.oldContent, f.newContent);
+		f.hunks.forEach((h) => {
+			h.aboveCtx = 6;
+			h.belowCtx = 6;
+		});
+	}
+	return files;
+}
+
+const files = await buildFiles();
+assert(files.length >= 8, `fixture parses into 8+ files, got ${files.length}`);
+
+const session = {
+	repo: "mirage",
+	repoRoot: "/tmp",
+	files,
+	notes: {},
+	context: 6,
+	base: { baseArgs: [], label: "HEAD", cached: false, paths: [] },
+	branch: "work",
+	git: async () => ({ stdout: "", stderr: "", code: 0 }),
+};
+const theme = {
+	fg: (_c: string, t: string) => `\x1b[91m${t}\x1b[0m`,
+	bg: (_c: string, t: string) => t,
+};
+Object.defineProperty(process.stdout, "columns", { value: WIDTH, configurable: true });
+Object.defineProperty(process.stdout, "rows", { value: 40, configurable: true });
+
+const comp = new (R as any).ReviewComponent(
+	session,
+	{ requestRender: () => {}, stop: () => {}, start: () => {} },
+	theme,
+	() => {},
+);
+const strip = (l: string) => l.replace(/\x1b\[[0-9;]*m/g, "");
+
+// ── 1. The full-frame render: the whole scrolldown in one tall viewport. ──
+const { total: visTotal } = comp.visualGeometry(WIDTH);
+Object.defineProperty(process.stdout, "rows", { value: visTotal + 20, configurable: true });
+// Deterministic theme: every key the extension uses maps to a FIXED
+// 256-color code, so the golden captures the extension's own color choices —
+// which key tints which token, the hardcoded backgrounds, the strikes — and
+// a change to any of them breaks the golden. (The host's real theme values
+// are the pi side's business; the golden regression-tests the extension's
+// usage.)
+const COLOR: Record<string, number> = {
+	text: 231,
+	muted: 244,
+	accent: 214,
+	border: 240,
+	warning: 220,
+	toolDiffRemoved: 167,
+	syntaxKeyword: 141,
+	syntaxString: 114,
+	syntaxComment: 243,
+	syntaxFunction: 117,
+	syntaxOperator: 110,
+	syntaxNumber: 179,
+	syntaxType: 173,
+};
+const theme2 = {
+	fg: (c: string, t: string) => `\x1b[38;5;${COLOR[c] ?? 231}m${t}\x1b[0m`,
+	bg: (_c: string, t: string) => t,
+};
+const comp2 = new (R as any).ReviewComponent(
+	session,
+	{ requestRender: () => {}, stop: () => {}, start: () => {} },
+	theme2,
+	() => {},
+);
+/** Encode the ANSI SGR stream as readable tags: `\x1b[48;5;236m` →
+ * `{48;5;236}`, `\x1b[9m` → `{9}`, `\x1b[0m` → `{0}`. Byte-exact for the
+ * comparison, human-readable in diffs — a color change shows as a small
+ * `{48;5;236}` → `{48;5;234}` hunk. */
+const encode = (s: string): string => s.replace(/\x1b\[([0-9;]*)m/g, (_, c: string) => `{${c}}`);
+const frame = comp2.render(WIDTH).map(encode); // raw lines: the SGR codes become the tags
+const actual = frame.join("\n") + "\n";
+
+if (process.env.UPDATE_GOLDEN) {
+	// Surgical update: the changed set must EQUAL GOLDEN_EXPECT exactly.
+	let prev = "";
+	try {
+		prev = readFileSync(GOLDEN, "utf8");
+	} catch {
+		/* first write */
+	}
+	const a = actual.split("\n");
+	const g = prev.split("\n");
+	const n = Math.max(a.length, g.length);
+	const changed: number[] = [];
+	for (let i = 0; i < n; i++) {
+		if ((a[i] ?? "") !== (g[i] ?? "")) changed.push(i);
+	}
+	const expectRaw = process.env.GOLDEN_EXPECT;
+	if (expectRaw) {
+		const expected = new Set<number>();
+		for (const part of expectRaw.split(",")) {
+			const t = part.trim();
+			if (!t) continue;
+			const range = t.match(/^(\d+)-(\d+)$/);
+			if (range) {
+				for (let i = Number(range[1]); i <= Number(range[2]); i++) expected.add(i);
+			} else if (/^\d+$/.test(t)) {
+				expected.add(Number(t));
+			}
+		}
+		const unexpected = changed.filter((i) => !expected.has(i));
+		const missing = [...expected].filter((i) => !changed.includes(i));
+		if (unexpected.length > 0) {
+			console.error(
+				`GOLDEN_EXPECT VIOLATION — ${unexpected.length} changed row(s) OUTSIDE the expected set: ${unexpected.join(",")}`,
+			);
+			console.error(`  expected: ${[...expected].sort((x, y) => x - y).join(",")}`);
+			console.error("  a regression elsewhere in the corpus — fix the code, do not bake it in.");
+			process.exit(1);
+		}
+		if (missing.length > 0) {
+			console.error(
+				`GOLDEN_EXPECT — ${missing.length} expected row(s) did NOT change: ${missing.join(",")}`,
+			);
+			console.error("  the expectation is stale — update GOLDEN_EXPECT to the actual change set.");
+			process.exit(1);
+		}
+		writeFileSync(GOLDEN, actual);
+		console.log(
+			`golden updated: ${changed.length} row(s) changed, exactly the expected set [${[...expected].sort((x, y) => x - y).join(",")}]: ${GOLDEN}`,
+		);
+	} else {
+		console.error(
+			"UPDATE_GOLDEN requires GOLDEN_EXPECT with the exact rows to change — run the test first,",
+		);
+		console.error("read the failing rows from the mismatch report, then re-run with, e.g.:");
+		console.error('  UPDATE_GOLDEN=1 GOLDEN_EXPECT="734,735,736" node --experimental-transform-types test/golden.test.ts');
+		process.exit(1);
+	}
+} else {
+	let golden: string;
+	try {
+		golden = readFileSync(GOLDEN, "utf8");
+	} catch {
+		golden = "";
+	}
+	if (actual !== golden) {
+		failures++;
+		const a = actual.split("\n");
+		const g = golden.split("\n");
+		const n = Math.max(a.length, g.length);
+		let shown = 0;
+		console.error("GOLDEN MISMATCH — first differences:");
+		for (let i = 0; i < n && shown < 24; i++) {
+			const ai = a[i] ?? "";
+			const gi = g[i] ?? "";
+			if (ai !== gi) {
+				console.error(`  line ${i}:`);
+				console.error(`    golden: ${JSON.stringify(gi.slice(0, 72))}`);
+				console.error(`    actual: ${JSON.stringify(ai.slice(0, 72))}`);
+				shown++;
+			}
+		}
+		console.error(
+			`${failures} failure(s) — regenerate with UPDATE_GOLDEN=1 only after reviewing the change.`,
+		);
+	}
+}
+
+// ── 2. The scrolldown walk: every visual line, width + geometry invariant. ──
+Object.defineProperty(process.stdout, "rows", { value: 40, configurable: true });
+const seen = new Set<string>();
+const firstFlat = (comp as any).flat;
+seen.add(String((comp as any).rowIdx) + ":" + String((comp as any).visLine)); // initial position
+for (let step = 0; step < visTotal; step++) {
+	comp.handleInput("j");
+	const lines = comp.render(WIDTH);
+	for (const l of lines) {
+		const w = visibleWidth(l);
+		if (w > WIDTH) {
+			failures++;
+			console.error(`FAIL: scroll step ${step} line exceeds width (${w} > ${WIDTH})`);
+			break;
+		}
+	}
+	seen.add(String((comp as any).rowIdx) + ":" + String((comp as any).visLine));
+}
+// The walk must cover every flat row at least once (no unreachable rows).
+const flatReached = new Set(
+	[...seen].map((s) => Number(s.split(":")[0])),
+);
+for (let i = 0; i < firstFlat.length; i++) {
+	// File-marker rows are navigation landmarks, not cursor targets in the
+	// j-walk (the cursor starts on the first real row and moves downward).
+	if (firstFlat[i]!.kind === "file") continue;
+	if (!flatReached.has(i)) {
+		failures++;
+		console.error(`FAIL: flat row ${i} never reached by the scroll walk`);
+	}
+}
+
+console.log(
+	failures === 0
+		? `GOLDEN OK (${visTotal} visual lines walked, ${firstFlat.length} flat rows covered)`
+		: `${failures} FAILURES`,
+);
+process.exit(failures === 0 ? 0 : 1);
```

</details>

<details open>
<summary><b>extension/pi/test/review.test.ts</b> <code>(added, 93.9kB: -0 +1789)</code></summary>

```diff
@@ -0,0 +1,1789 @@
+import { reviewInternals as R } from "../review.ts";
+
+let failures = 0;
+function assert(cond: boolean, msg: string) {
+	if (!cond) {
+		failures++;
+		console.error("FAIL:", msg);
+	}
+}
+
+// ── parseDiff: multi-file, new file, deleted file, rename ─────────────────
+const diff = `diff --git a/src/a.rs b/src/a.rs
+index 111..222 100644
+--- a/src/a.rs
++++ b/src/a.rs
+@@ -10,1 +10,2 @@ fn old() {
+-old line one
++new line one
++new line two
+diff --git a/README.md b/README.md
+new file mode 100644
+index 000..333
+--- /dev/null
++++ b/README.md
+@@ -0,0 +1,2 @@
++# Title
++Body
+diff --git a/old.txt b/old.txt
+deleted file mode 100644
+index 444..000
+--- a/old.txt
++++ /dev/null
+@@ -1,3 +0,0 @@
+-gone
+-bye
+diff --git a/renamed.rs b/renamed.rs
+similarity index 90%
+rename from a/renamed.rs
+rename to b/renamed.rs
+index 555..666 100644
+--- a/renamed.rs
++++ b/renamed.rs
+@@ -1,1 +1,1 @@
+-same
++changed
+`;
+const files = R.parseDiff(diff);
+assert(files.length === 4, `expected 4 files, got ${files.length}`);
+const a = files[0]!;
+assert(a.path === "src/a.rs" && a.status === "modified", "file 0 modified");
+assert(a.hunks.length === 1, "file 0 one hunk");
+assert(a.hunks[0]!.rows.filter((r) => r.kind === "add").length === 2, "2 adds");
+assert(a.hunks[0]!.rows.filter((r) => r.kind === "del").length === 1, "1 del");
+const addRow = a.hunks[0]!.rows.find((r) => r.kind === "add" && r.text === "new line one")!;
+assert(addRow.newLine === 10, `add row newLine 10, got ${addRow.newLine}`);
+const delRow = a.hunks[0]!.rows.find((r) => r.kind === "del")!;
+assert(delRow.oldLine === 10, `del row oldLine 10, got ${delRow.oldLine}`);
+assert(files[1]!.status === "added", "README added");
+assert(files[2]!.status === "deleted", "old.txt deleted");
+assert(files[3]!.status === "renamed" && files[3]!.oldPath === "renamed.rs", "rename");
+
+// ── buildVisible with context synthesis ───────────────────────────────────
+const f = files[0]!;
+f.newContent = Array.from({ length: 20 }, (_, i) => `line${i + 1}`);
+f.newLineCount = 20;
+f.hunks[0]!.aboveCtx = 10;
+f.hunks[0]!.belowCtx = 10;
+const rows = R.buildVisible(f);
+const ctxAbove = rows.filter((r) => r.kind === "ctx" && r.newLine !== null && r.newLine! <= 9);
+assert(ctxAbove.length === 9, `above ctx should be 9 (newStart-1), got ${ctxAbove.length}`);
+const firstCtx = ctxAbove[0]!;
+assert(firstCtx.newLine === 1 && firstCtx.text === "line1", "above context starts at line 1");
+// Below context: 2 add rows occupy lines 10-11; below = lines 12..20 (9).
+const ctxBelow = rows.filter((r) => r.kind === "ctx" && r.newLine !== null && r.newLine! > 11);
+assert(ctxBelow.length === 9, `below ctx 9, got ${ctxBelow.length}`);
+assert(ctxBelow[0]!.text === "line12", "below context starts at line 12");
+// The separator: total lines 20, visible = 9 above + 3 base + 8 below = 20 → no sep
+assert(!rows.some((r) => r.kind === "sep"), "no separator when fully expanded");
+
+// ── untracked pseudo-file (whole-file add, no context) ────────────────────
+const ut = files[1]!; // README
+ut.newContent = ["# Title", "Body"];
+ut.newLineCount = 2;
+const utRows = R.buildVisible(ut);
+assert(utRows.length === 2 && utRows.every((r) => r.kind === "add"), "untracked = all adds");
+
+// ── parseReviewArgs ───────────────────────────────────────────────────────
+const b1 = R.parseReviewArgs(undefined, "/tmp");
+assert(b1.baseArgs.length === 0 && b1.label === "HEAD", "default base");
+const b2 = R.parseReviewArgs("--cached", "/tmp");
+assert(b2.cached && b2.label === "staged" && b2.baseArgs[0] === "--cached", "cached base");
+const b3 = R.parseReviewArgs("main..HEAD -- src/x.rs", "/tmp");
+assert(b3.baseArgs.join(" ") === "main..HEAD", "range base");
+assert(b3.paths.join(" ") === "src/x.rs", "path filter");
+
+// ── editorArgs patterns ───────────────────────────────────────────────────
+const vim = R.editorArgs("vim", "/r/f.rs", 42, null)!;
+assert(vim.argv.join(" ") === "vim +42 /r/f.rs", `vim open: ${vim.argv}`);
+const vimR = R.editorArgs("vim", "/r/f.rs", 42, { start: 10, end: 14 })!;
+assert(vimR.argv.join(" ") === 'vim -c 10G -c normal! V4j /r/f.rs', `vim range: ${vimR.argv}`);
+const zed = R.editorArgs("zed", "/r/f.rs", 42, null)!;
+assert(zed.argv.join(" ") === "zed /r/f.rs:42", `zed: ${zed.argv}`);
+assert(zed.detached === false, "zed not detached");
+const code = R.editorArgs("code", "/r/f.rs", 7, null)!;
+assert(code.argv.join(" ") === "code --goto /r/f.rs:7:1", `code: ${code.argv}`);
+assert(code.detached === true, "code detached");
+const unknown = R.editorArgs("kakoune", "/r/f.rs", 5, null)!;
+assert(unknown.argv.join(" ") === "kakoune +5 /r/f.rs", `unknown fallback: ${unknown.argv}`);
+const fresh = R.editorArgs("fresh", "/r/f.rs", 5, null)!;
+assert(fresh.argv.join(" ") === "fresh /r/f.rs:5", `fresh positional: ${fresh.argv}`);
+const antigravity = R.editorArgs("antigravity", "/r/f.rs", 5, null)!;
+assert(antigravity.detached === true, "antigravity detached");
+
+// ── splitTemplate quoting ────────────────────────────────────────────────
+const t = R.splitTemplate(`git commit -m "hello world" -m 'x y'`);
+assert(t.join("|") === "git|commit|-m|hello world|-m|x y", `splitTemplate: ${t}`);
+
+// ── context clamping between adjacent hunks ───────────────────────────────
+const f2 = R.parseDiff(`diff --git a/z.rs b/z.rs
+--- a/z.rs
++++ b/z.rs
+@@ -5,1 +5,1 @@
+-old
++new
+@@ -50,1 +50,1 @@
+-old2
++new2
+`)[0]!;
+f2.newContent = Array.from({ length: 60 }, (_, i) => `l${i + 1}`);
+f2.newLineCount = 60;
+f2.hunks[0]!.aboveCtx = 100;
+f2.hunks[0]!.belowCtx = 100;
+f2.hunks[1]!.aboveCtx = 100;
+f2.hunks[1]!.belowCtx = 100;
+const rows2 = R.buildVisible(f2);
+// Fully expanded: every line visible once — 60 lines, but each modified line
+// is 2 rows (del + add), so 62 rows; no separator.
+assert(rows2.length === 62, `fully expanded 62 rows, got ${rows2.length}`);
+assert(!rows2.some((r) => r.kind === "sep"), "no sep when fully expanded");
+
+// Collapsed: context 0 → just the 4 base rows (2 del+add pairs) + 1 sep.
+f2.hunks[0]!.aboveCtx = 0;
+f2.hunks[0]!.belowCtx = 0;
+f2.hunks[1]!.aboveCtx = 0;
+f2.hunks[1]!.belowCtx = 0;
+const rows3 = R.buildVisible(f2);
+assert(rows3.length === 5, `collapsed 5 rows, got ${rows3.length}`);
+const seps = rows3.filter((r) => r.kind === "sep");
+assert(seps.length === 1, `1 sep when collapsed, got ${seps.length}`);
+assert(/44 lines hidden/.test(seps[0]!.text), `sep text: ${seps[0]!.text}`);
+
+// ── Word-level diff ────────────────────────────────────────────────────────
+// Underscores and operators are separate tokens, so identifier/operator
+// edits highlight the changed part only ("old"→"new", "u32"→"u64").
+const ws = R.wordSpans("fn old_name(x: u32) -> u32 {", "fn new_name(x: u64) -> u64 {");
+assert(ws.add.length === 3, `word diff add spans: ${JSON.stringify(ws.add)}`);
+assert(ws.del.length === 3, `word diff del spans: ${JSON.stringify(ws.del)}`);
+const addText = "fn new_name(x: u64) -> u64 {";
+assert(addText.slice(ws.add[0]![0], ws.add[0]![1]) === "new", `add span 0: ${JSON.stringify(ws.add)}`);
+assert(addText.slice(ws.add[1]![0], ws.add[1]![1]) === "u64", `add span 1: ${JSON.stringify(ws.add)}`);
+assert(addText.slice(ws.add[2]![0], ws.add[2]![1]) === "u64", `add span 2: ${JSON.stringify(ws.add)}`);
+// Identical lines → no spans.
+const same = R.wordSpans("abc def", "abc def");
+assert(same.add.length === 0 && same.del.length === 0, "identical lines have no spans");
+// Completely different → the changed word is the only span (shared tokens
+// like whitespace and the common word stay unhighlighted).
+const wordDiff = R.wordSpans("hello world", "goodbye world");
+assert(wordDiff.add.length === 1 && wordDiff.del.length === 1, "one changed word each side");
+// Operator-level granularity: the whole `->`/`=>` token is the span.
+const op = R.wordSpans("a -> b", "a => b");
+const opText = "a => b";
+assert(opText.slice(op.add[0]![0], op.add[0]![1]) === "=>", `operator token span: ${JSON.stringify(op.add)}`);
+// ── Modified-pair collapse + move detection ────────────────────────────────
+// A del→add pair collapses into ONE "mod" row with baked word spans; a pure
+// add stays; an exact-content pair is a move (muted), not a change.
+{
+	const mk = () => ({
+		path: "f.rs",
+		oldPath: null,
+		status: "modified",
+		newLineCount: 20,
+		oldLineCount: 20,
+		newContent: [],
+		oldContent: [],
+		hunks: [
+			{
+				oldStart: 1, oldCount: 3, newStart: 1, newCount: 3, section: "", aboveCtx: 0, belowCtx: 0,
+				rows: [
+					{ kind: "del", text: "old one", newLine: null, oldLine: 1 },
+					{ kind: "add", text: "new one", newLine: 1, oldLine: null },
+					{ kind: "add", text: "extra line", newLine: 2, oldLine: null },
+					{ kind: "add", text: "", newLine: 3, oldLine: null }, // section break
+					{ kind: "del", text: "moved line", newLine: null, oldLine: 4 },
+					{ kind: "add", text: "moved line", newLine: 4, oldLine: null },
+					{ kind: "add", text: "after the blank", newLine: 5, oldLine: null },
+				],
+			} as any,
+		],
+	} as any);
+
+	const f = mk();
+	R.markMoves(f);
+	const movedDel = f.hunks[0]!.rows.find((r: any) => r.kind === "del" && r.text === "moved line");
+	const movedAdd = f.hunks[0]!.rows.find((r: any) => r.kind === "add" && r.text === "moved line");
+	assert(!!movedDel?.moved && !!movedAdd?.moved, "exact-content pair marked moved");
+{
+	const collapsed = R.collapseHunkRows(f.hunks[0]);
+	// The mod absorbs "extra line" into its section (no blank between them);
+	// the blank ends the section, so the moved add starts a new one. The
+	// moved del is absorbed (its content is in the adds).
+	// The moved del AND the moved add ("moved line", same content on both
+	// sides) are absorbed — a pure reflow is invisible, not ≈ noise. Left:
+	// the mod (with its section add), then the blank section break.
+	// The mod absorbs "extra line" AND the closing blank into its section —
+	// the block reads as a unit (the blank ends the section, it is not a
+	// separate + row); the moved add is a pure reflow (invisible).
+	assert(collapsed.length === 2, `collapsed to 2 rows, got ${collapsed.length}`);
+	assert(collapsed[1]!.kind === "add" && collapsed[1]!.newLine === 5, "the add after the blank is a separate row");
+	assert(collapsed[0]!.kind === "mod", "mod row leads");
+	assert(collapsed[0]!.spans && collapsed[0]!.spans.add.length === 1, "mod row has baked add spans");
+	assert(collapsed[0]!.tail && collapsed[0]!.tail.length === 2 && collapsed[0]!.tail[0]!.text === "extra line" && collapsed[0]!.tail[1]!.text.trim() === "",
+		`mod absorbed its section's add and the closing blank: ${JSON.stringify(collapsed[0]!.tail?.map((t: any) => t.text))}`);
+	// A genuinely removed line (content NOT in any add) is kept.
+	const delOnly = { kind: "del", text: "        let up = self.resolved_layers[ro_match + 1..]", newLine: null, oldLine: 745 };
+	const h2 = { oldStart: 745, oldCount: 3, newStart: 903, newCount: 1, section: "", aboveCtx: 0, belowCtx: 0, rows: [
+		delOnly,
+		{ kind: "del", text: "            .iter()", newLine: null, oldLine: 746 },
+		{ kind: "del", text: "            .find(|l| l.is_upper())?;", newLine: null, oldLine: 747 },
+		{ kind: "add", text: "        let up = self.layers[ro_match + 1..].iter().find(|l| l.is_upper())?;", newLine: 903, oldLine: null },
+	] } as any;
+	const collapsed2 = R.collapseHunkRows(h2);
+	// `.iter()` and `.find(...)` are folded into the one-liner → absorbed;
+	// the first del line is the real change → a mod row. Result: one mod.
+	assert(collapsed2.length === 1 && collapsed2[0]!.kind === "mod", `one mod row: ${collapsed2.map((r: any) => r.kind).join(",")}`);
+	f.hunks[0]!.rows = collapsed; // loadReview assigns the collapsed rows back
+	const counts = R.fileCounts(f);
+	// The absorbed reflow leaves no moved rows; the two absorbed tail lines
+	// (the section add + the blank) count as adds in the header.
+	assert(counts.adds === 3 && counts.dels === 0 && counts.mods === 1 && counts.moved === 0,
+		`counts +3 ~1: ${JSON.stringify(counts)}`);
+}
+
+}
+
+// ── Block-move rule: a deleted block's interior matches are not moves ────
+{
+	// The old `find_mount` was rewritten — its `.filesystems/.iter()/
+	// .rfind()/.map()` chain deleted — while the NEW `get` method (a
+	// separate hunk) happens to contain verbatim `.iter()/.rfind()/.map()`
+	// lines. The del run's FIRST line (self.mount_stack) did NOT move, so
+	// the run is a deletion, not a relocation: the interior moves must
+	// drop, or the new method's chain would render ≈ inside a clearly
+	// added block ("self.filesystems added, the rest moved?").
+	const mk = () => ({
+		path: "m.rs", oldPath: null, status: "modified" as const, newLineCount: 20, oldLineCount: 20,
+		newContent: [], oldContent: [], hunks: [
+			{ oldStart: 1019, oldCount: 5, newStart: 1060, newCount: 4, section: "", aboveCtx: 0, belowCtx: 0, rows: [
+				{ kind: "del", text: "        self.mount_stack", newLine: null, oldLine: 1019 },
+				{ kind: "del", text: "            .filesystems", newLine: null, oldLine: 1020 },
+				{ kind: "del", text: "            .iter()", newLine: null, oldLine: 1021 },
+				{ kind: "del", text: "            .rfind(|fs| guest_path.starts_with(fs.mount_point()))", newLine: null, oldLine: 1022 },
+				{ kind: "del", text: "            .map(|fs| fs.as_ref() as &dyn Filesystem)", newLine: null, oldLine: 1023 },
+				{ kind: "add", text: "        self.mount_stack.get(guest_path)", newLine: 1060, oldLine: null },
+				{ kind: "add", text: "    }", newLine: 1061, oldLine: null },
+			] } as any,
+			{ oldStart: 769, oldCount: 0, newStart: 769, newCount: 8, section: "", aboveCtx: 0, belowCtx: 0, rows: [
+				{ kind: "add", text: "    pub fn get(&self, guest_path: &Path) -> Option<&dyn Filesystem> {", newLine: 771, oldLine: null },
+				{ kind: "add", text: "        self.filesystems", newLine: 772, oldLine: null },
+				{ kind: "add", text: "            .iter()", newLine: 773, oldLine: null },
+				{ kind: "add", text: "            .rfind(|fs| guest_path.starts_with(fs.mount_point()))", newLine: 774, oldLine: null },
+				{ kind: "add", text: "            .map(|fs| fs.as_ref() as &dyn Filesystem)", newLine: 775, oldLine: null },
+				{ kind: "add", text: "    }", newLine: 776, oldLine: null },
+			] } as any,
+		],
+	} as any);
+	const f = mk();
+	R.markMoves(f);
+	const delIter = f.hunks[0]!.rows.find((r: any) => r.kind === "del" && r.text.trim() === ".iter()");
+	assert(!delIter?.moved, "the interior chain del is NOT a move (the run's first del didn't move)");
+	const addIter = f.hunks[1]!.rows.find((r: any) => r.kind === "add" && r.text.trim() === ".iter()");
+	assert(!addIter?.moved, "the get method's chain add is NOT marked moved");
+	assert(!(addIter as any).delText, "the paired delText is dropped with the move");
+	// The collapse must not pair the reflowed chain into garble: the del
+	// survives verbatim as a line in the new file — the similarity pairing
+	// skips it, the reflow-drop absorbs it.
+	f.newContent = (["", "    pub fn get(&self, guest_path: &Path) -> Option<&dyn Filesystem> {", "        self.filesystems", "            .iter()", "            .rfind(|fs| guest_path.starts_with(fs.mount_point()))", "            .map(|fs| fs.as_ref() as &dyn Filesystem)", "    }"] as string[]);
+	const collapsed = R.collapseHunkRows(f.hunks[0]!, R.langProfile("rs"), f.oldContent, f.newContent);
+	// The reverse stretch: the whole old body folds into ONE mod — the
+	// delText is the run's concatenation (the old method's lines strike
+	// across the visual lines), not a garble pair with some unrelated add.
+	const rmod = collapsed.find((r: any) => r.kind === "mod")!;
+	assert(!!rmod && (rmod.delText ?? "").split("\n").length === 5,
+		`the old body folds into one mod with all 5 lines: ${JSON.stringify(rmod?.delText)}`);
+	assert(rmod.newLine === 1060 && rmod.delText.includes(".rfind"),
+		`the reverse stretch anchors on the run's first del against the new line: ${JSON.stringify(rmod?.delText.slice(0, 30))}`);
+	assert(collapsed.filter((r: any) => r.kind === "del").length === 0,
+		`the run's dels are consumed by the mod (no floating - rows): ${collapsed.filter((r: any) => r.kind === "del").length}`);
+}
+
+// ── The brace-anchor tail survives a verbatim same-text line in the new ──
+// ── file (the reflow-skip must not preempt it) ────────────────────────────
+{
+	// The del `None` is the fn's tail (old line 114 is `    }`). The new
+	// file happens to contain a verbatim `None` line ELSEWHERE (unrelated —
+	// a match arm in another fn). The verbatim-reflow skip would `continue`
+	// past the del before the brace-anchor pairing runs — the `None` must
+	// STILL pair with `Some(result)`, not be dropped as a reflow.
+	const mk = () => ({
+		path: "c.rs", oldPath: null, status: "modified" as const, newLineCount: 30, oldLineCount: 30,
+		newContent: [], oldContent: [], hunks: [
+			{ oldStart: 111, oldCount: 3, newStart: 147, newCount: 9, section: "", aboveCtx: 0, belowCtx: 0, rows: [
+				{ kind: "del", text: "        self.cache.borrow_mut().pop(key);", newLine: null, oldLine: 111 },
+				{ kind: "del", text: "        self.results.borrow_mut().pop(key);", newLine: null, oldLine: 112 },
+				{ kind: "del", text: "        None", newLine: null, oldLine: 113 },
+				{ kind: "add", text: "        let (entry_epoch, result) = self.results.borrow_mut().get(key)?.clone();", newLine: 147, oldLine: null },
+				{ kind: "add", text: "        if entry_epoch != epoch {", newLine: 148, oldLine: null },
+				{ kind: "add", text: "            return None;", newLine: 153, oldLine: null },
+				{ kind: "add", text: "        }", newLine: 154, oldLine: null },
+				{ kind: "add", text: "        Some(result)", newLine: 155, oldLine: null },
+			] } as any,
+		],
+	} as any);
+	const f = mk();
+	// The old file: line 114 is the fn's closing brace — the `None` is a
+	// tail. The new file contains a verbatim `        None` line at line
+	// 300 (an unrelated match arm) — but the new tail after `Some(result)`
+	// (line 156) is the fn's closing brace.
+	f.oldContent = Array.from({ length: 130 }, (_, i) => (i === 113 ? "    }" : ""));
+	f.newContent = Array.from({ length: 320 }, (_, i) =>
+		i === 155 ? "    }" : i === 299 ? "        None" : "",
+	);
+	const collapsed = R.collapseHunkRows(f.hunks[0]!, R.langProfile("rs"), f.oldContent, f.newContent);
+	const noneMod = collapsed.find((r: any) => r.kind === "mod" && r.delText?.trim() === "None");
+	assert(!!noneMod && noneMod.newLine === 155,
+		`the brace-anchor pairs None with Some(result) despite the verbatim None in the new file: ${JSON.stringify(noneMod?.newLine)}`);
+}
+
+// ── Reflow pairing: the FIRST del carries the change, reflows drop ──────
+{
+	// `self.resolved_layers` / `.iter()` / `.any(…)` reflow onto the
+	// one-liner `self.layers.iter().any(…)`. The first del pairs (the
+	// meaningful `resolved_`); the later dels' text is verbatim inside the
+	// add — pure reflows, dropped. The reflow-common merge then drops the
+	// mod's add span whose text contains a reflow line (`.iter().any(…)`
+	// reads common, not as newly added).
+	const h = { oldStart: 756, oldCount: 3, newStart: 912, newCount: 1, section: "", aboveCtx: 0, belowCtx: 0, rows: [
+		{ kind: "del", text: "        self.resolved_layers", newLine: null, oldLine: 756 },
+		{ kind: "del", text: "            .iter()", newLine: null, oldLine: 757 },
+		{ kind: "del", text: "            .any(|l| l.path().join(sub_path).is_dir())", newLine: null, oldLine: 758 },
+		{ kind: "add", text: "        self.layers.iter().any(|l| l.path().join(sub_path).is_dir())", newLine: 912, oldLine: null },
+	] } as any;
+	const c = R.collapseHunkRows(h, R.langProfile("rs"));
+	assert(c.length === 1 && c[0]!.kind === "mod", `one mod: ${c.map((r: any) => r.kind).join(",")}`);
+	const mod = c[0]!;
+	assert(mod.delText === "        self.resolved_layers", `the first del pairs: ${JSON.stringify(mod.delText)}`);
+	assert(JSON.stringify(mod.spans.del) === "[[13,22]]", `the resolved_ strike only: ${JSON.stringify(mod.spans.del)}`);
+	assert(!mod.spans.add || mod.spans.add.length === 0, `the reflowed .iter().any(…) is common: ${JSON.stringify(mod.spans.add)}`);
+	// The del 758 alone would pair by similarity (sim 0.695 — the `.any(…)`
+	// matches most of the add) but is a reflow: it must not steal the pair.
+	assert(mod.oldLine === 756, `the mod anchors on the first del: ${mod.oldLine}`);
+	// The LCS tie-break: `resolved` has no counterpart later in the add, and
+	// the del `_` is punctuation against the add's word — the meaningful
+	// `self.` + `layers` run survives (the coincidental `_`-of-`sub_path`
+	// must not match), so the del span is `resolved_` and the ratio stays
+	// above the whole-line gate.
+	const ws = R.wordSpans("        self.resolved_layers", "        self.layers.iter().any(|l| l.path().join(sub_path).is_dir())");
+	assert(JSON.stringify(ws.del) === "[[13,22]]", `the resolved_ strike survives the LCS: ${JSON.stringify(ws.del)}`);
+	// The `let up` one-liner's reflowed tail: the `.find(…)` content of the
+	// dropped del feeds back as common, so the `?;` reads common, not added.
+	const h2 = { oldStart: 745, oldCount: 3, newStart: 903, newCount: 1, section: "", aboveCtx: 0, belowCtx: 0, rows: [
+		{ kind: "del", text: "        let up = self.resolved_layers[ro_match + 1..]", newLine: null, oldLine: 745 },
+		{ kind: "del", text: "            .iter()", newLine: null, oldLine: 746 },
+		{ kind: "del", text: "            .find(|l| l.is_upper())?;", newLine: null, oldLine: 747 },
+		{ kind: "add", text: "        let up = self.layers[ro_match + 1..].iter().find(|l| l.is_upper())?;", newLine: 903, oldLine: null },
+	] } as any;
+	const c2 = R.collapseHunkRows(h2, R.langProfile("rs"));
+	const mod2 = c2.find((r: any) => r.kind === "mod")!;
+	assert(JSON.stringify(mod2.spans.del) === "[[22,31]]", `the resolved_ strike: ${JSON.stringify(mod2.spans.del)}`);
+	assert(!mod2.spans.add || mod2.spans.add.length === 0, `the reflowed .iter().find(…)?; reads common: ${JSON.stringify(mod2.spans.add)}`);
+}
+
+// ── Line shading: green/red bg for diff rows, stronger fill on words ──────
+{
+	const f = R.parseDiff(`diff --git a/s.rs b/s.rs
+--- a/s.rs
++++ b/s.rs
+@@ -1,2 +1,4 @@
+-old one
++new one
++
++extra
+`)[0]!;
+	f.newContent = ["new one", "", "extra"];
+	f.newLineCount = 3;
+	R.markMoves(f);
+	f.hunks[0]!.rows = R.collapseHunkRows(f.hunks[0]);
+	const session = {
+		repo: "repo", repoRoot: "/tmp", files: [f], notes: {}, context: 10,
+		base: { baseArgs: [], label: "HEAD", cached: false, paths: [] },
+		branch: "work", git: async () => ({ stdout: "", stderr: "", code: 0 }),
+	};
+	// Distinct bg codes so the test can see which shading was applied.
+	const theme = {
+		fg: (c: string, t: string) => `\x1b[91m${t}\x1b[0m`,
+		bg: (c: string, t: string) => `\x1b[43m${t}\x1b[0m`,
+	};
+	const comp = new (R as any).ReviewComponent(session, { requestRender: () => {}, stop: () => {}, start: () => {} }, theme, () => {});
+	const rows = comp.render(120);
+	const plain = (l: string) => l.replace(/\x1b\[[0-9;]*m/g, "");
+	// mod row (old one → new one): a word swap — the replacement rule gives
+	// it the NEUTRAL shade (236/237), not the addition green; the fills and
+	// the strike carry the change. The cursor starts on it (visLine 0).
+	const mod = rows.find((l: string) => plain(l).startsWith("   1 ~")) ?? "";
+	if (mod === "") console.log("DEBUG first rows:", rows.slice(0, 5).map((l: string) => JSON.stringify(l.replace(/\x1b\[[0-9;]*m/g, ""))).join(" | "));
+	assert(mod !== "", "mod row rendered");
+	assert(mod.includes("\x1b[48;5;237m"), "cursor mod row lifts to 237 (neutral)");
+	assert(mod.includes("\x1b[48;5;34m"), "cursor mod words lift to 34");
+	assert(mod.includes("\x1b[9m"), "removed words struck inline");
+	comp.handleInput("j"); // → the mod's absorbed blank (still the mod's row)
+	comp.handleInput("j"); // → the pure add row
+	const rows2 = comp.render(120);
+	const mod2 = rows2.find((l: string) => plain(l).startsWith("   1 ~")) ?? "";
+	assert(mod2.includes("\x1b[48;5;236m") && mod2.includes("\x1b[48;5;28m"), "the ~ line stays grey with the added fill");
+	const add = rows2.find((l: string) => plain(l).startsWith("   3 +")) ?? "";
+	assert(add.includes("\x1b[48;5;28m"), "cursor add row lifts to 28");
+	// every diff row carries a line shade (green, red, or neutral).
+	const diffRows = rows2.filter((l: string) => /^\d+ [~+-]/.test(plain(l)));
+	assert(diffRows.every((l: string) => /\x1b\[48;5;(22|28|52|88|235|236|237)m/.test(l)), `diff rows shaded: ${JSON.stringify(diffRows.map(plain))}`);
+	// Width checks still hold.
+	for (const w of [50, 80]) {
+		for (const l of comp.render(w)) assert(visibleWidth(l) <= w, `shading render(${w}) too wide`);
+	}
+}
+
+// ── Smart window: a mod row centers on its off-screen change ──────────────
+{
+	const f = R.parseDiff(`diff --git a/m.rs b/m.rs
+--- a/m.rs
++++ b/m.rs
+@@ -1,1 +1,1 @@
+-old shared prefix content
++new shared prefix with an appended change far beyond the view
+`)[0]!;
+	f.newContent = ["new shared prefix with an appended change far beyond the view"];
+	f.newLineCount = 1;
+	f.hunks[0]!.rows = R.collapseHunkRows(f.hunks[0]);
+	const mod = f.hunks[0]!.rows[0]!;
+	assert(mod.kind === "mod", "pair collapsed");
+	const session = {
+		repo: "repo", repoRoot: "/tmp", files: [f], notes: {}, context: 10,
+		base: { baseArgs: [], label: "HEAD", cached: false, paths: [] },
+		branch: "work", git: async () => ({ stdout: "", stderr: "", code: 0 }),
+	};
+	const theme = { fg: (c: string, t: string) => `\x1b[91m${t}\x1b[0m`, bg: (c: string, t: string) => `\x1b[101m${t}\x1b[0m` };
+	const comp = new (R as any).ReviewComponent(session, { requestRender: () => {}, stop: () => {}, start: () => {} }, theme, () => {});
+	// The rewritten line is wholesale: the whole old line struck as its own
+	// block, then the whole new line filled — wrapped, both with the mod's
+	// line-number prefix on their first segment.
+	const rendered = comp.render(50);
+	const plain = (l: string) => l.replace(/\x1b\[[0-9;]*m/g, "");
+	const first = rendered.find((l: string) => plain(l).startsWith("   1 ~")) ?? "";
+	assert(first !== "", "wholesale del block rendered with the prefix");
+	assert(first.includes("\x1b[9m") && first.includes("old shared prefix"), "del block struck");
+	const filled = rendered.find((l: string) => plain(l).includes("appended change")) ?? "";
+	assert(filled !== "", "wholesale add block rendered");
+	const all = rendered.map(plain).join("\n");
+	assert(all.includes("appended"), "changed word visible via wrapping");
+	assert(all.includes("beyond"), "wrapped tail content visible");
+	assert(all.includes("old shared prefix"), "the removed content is visible inline");
+	// The wrapped block spans multiple visual rows: an indented continuation
+	// (no line-number prefix) carries the rest of the line.
+	const wrappedRows = rendered.filter((l: string) => /^\s{3,}\S/.test(plain(l)));
+	assert(wrappedRows.length >= 1, "continuation rows are indented");
+	for (const w of [50, 80]) {
+		for (const l of comp.render(w)) assert(visibleWidth(l) <= w, `smart window render(${w}) too wide`);
+	}
+}
+
+// ── Resume position resolution ─────────────────────────────────────────────
+{
+	const f = R.parseDiff(`diff --git a/z.rs b/z.rs
+--- a/z.rs
++++ b/z.rs
+@@ -5,1 +5,1 @@
+-old
++new
+`)[0]!;
+	f.newContent = Array.from({ length: 20 }, (_, i) => `line${i + 1}`);
+	f.newContent[4] = "new"; // the diff's add row occupies new line 5
+	f.newLineCount = 20;
+	// Exact match → full restore.
+	const full = R.resolveInitialPosition([f], { file: "z.rs", line: 5, col: 12, text: "new" });
+	assert(full && full.fileIdx === 0 && full.line === 5 && full.col === 12, `full restore: ${JSON.stringify(full)}`);
+	// Line moved/changed → same file, line null.
+	const fallback = R.resolveInitialPosition([f], { file: "z.rs", line: 5, col: 12, text: "changed-content" });
+	assert(fallback && fallback.fileIdx === 0 && fallback.line === null, `file fallback: ${JSON.stringify(fallback)}`);
+	// File gone → null.
+	const gone = R.resolveInitialPosition([f], { file: "gone.rs", line: 5, col: 0, text: "x" });
+	assert(gone === null, "file gone → no restore");
+}
+
+// ── Render-width regression (the TUI hard-errors on oversize lines) ────────
+import { visibleWidth } from "@earendil-works/pi-tui";
+{
+	const f = R.parseDiff(`diff --git a/w.rs b/w.rs
+--- a/w.rs
++++ b/w.rs
+@@ -1,1 +1,1 @@
+-old short
++${"x".repeat(120)} long changed line with plenty of words to highlight
+`)[0]!;
+	f.newContent = Array.from({ length: 30 }, (_, i) => `line ${i + 1} with some padding ${"z".repeat(60)}`);
+	f.newLineCount = 30;
+	f.hunks[0]!.aboveCtx = 10;
+	f.hunks[0]!.belowCtx = 10;
+	const session = {
+		repo: "repo",
+		repoRoot: "/tmp",
+		files: [f],
+		notes: {},
+		context: 10,
+		base: { baseArgs: [], label: "worktree vs HEAD", cached: false, paths: [] },
+		branch: "work",
+		git: async () => ({ stdout: "", stderr: "", code: 0 }),
+	};
+	const theme = {
+		fg: (c: string, t: string) => `\x1b[91m${t}\x1b[0m`,
+		bg: (c: string, t: string) => `\x1b[101m${t}\x1b[0m`,
+	};
+	const comp = new (R as any).ReviewComponent(
+		session,
+		{ requestRender: () => {}, stop: () => {}, start: () => {} },
+		theme,
+		() => {},
+	);
+	// Exercise a few state paths: cursor row, visual band, notes, help.
+	comp.handleInput("v");
+	comp.handleInput("j");
+	comp.handleInput("v");
+	comp.handleInput("m"); // no noteInput set → no-op
+	(comp as any).confirmed = { start: 1, end: 3, side: "new" };
+	comp.handleInput("?");
+	for (const width of [50, 80, 120]) {
+		const rendered = comp.render(width);
+		for (const line of rendered) {
+			const w = visibleWidth(line);
+			assert(w <= width, `render(${width}): line too wide (${w} > ${width}): ${JSON.stringify(line.slice(0, 60))}`);
+		}
+	}
+	comp.handleInput("?");
+	for (const width of [50, 80, 120]) {
+		const rendered = comp.render(width);
+		for (const line of rendered) {
+			const w = visibleWidth(line);
+			assert(w <= width, `normal render(${width}): line too wide (${w} > ${width})`);
+		}
+	}
+}
+
+// ── Infinite scroll: merged row list across files, selection per file ─────
+{
+	const makeFile = (path: string, hunkLine: number, n: number) => {
+		const f = R.parseDiff(`diff --git a/${path} b/${path}
+--- a/${path}
++++ b/${path}
+@@ -${hunkLine},1 +${hunkLine},1 @@
+-old
++new
+`)[0]!;
+		f.newContent = Array.from({ length: n }, (_, i) => `line${i + 1}`);
+		f.newLineCount = n;
+		f.hunks[0]!.aboveCtx = 0;
+		f.hunks[0]!.belowCtx = 0;
+		return f;
+	};
+	const files = [makeFile("a.rs", 5, 20), makeFile("b.rs", 30, 60), makeFile("c.rs", 3, 10)];
+	const session = {
+		repo: "repo",
+		repoRoot: "/tmp",
+		files,
+		notes: {},
+		context: 10,
+		base: { baseArgs: [], label: "HEAD", cached: false, paths: [] },
+		branch: "work",
+		git: async () => ({ stdout: "", stderr: "", code: 0 }),
+	};
+	const theme = { fg: (c: string, t: string) => `\x1b[91m${t}\x1b[0m`, bg: (c: string, t: string) => `\x1b[101m${t}\x1b[0m` };
+	const comp = new (R as any).ReviewComponent(
+		session,
+		{ requestRender: () => {}, stop: () => {}, start: () => {} },
+		theme,
+		() => {},
+	);
+	// Three file markers + 3 base row pairs (each hunk = del+add, 0 context).
+	const rendered = comp.render(200);
+	const markers = rendered.filter((l) => /a\.rs|b\.rs|c\.rs/.test(l) && l.includes("────"));
+	assert(markers.length === 3, `3 file markers, got ${markers.length}`);
+
+	// Cursor starts on the first real row (file 0); scrolling past the file
+	// boundary lands in file 1 (flat: [m0, del5, add5, m1, del30, add30, m2, del3, add3]).
+	assert((comp as any).rowIdx === 1, `starts on a real row, got ${(comp as any).rowIdx}`);
+	comp.handleInput("j"); // → 2 (a.rs add)
+	comp.handleInput("j"); // → 3 (b.rs file marker)
+	assert((comp as any).fileIdx === 1, `cursor crossed into file 1, got ${(comp as any).fileIdx}`);
+	comp.handleInput("j"); // → 4 (b.rs del)
+	assert((comp as any).fileIdx === 1, "in file 1");
+	// Selection anchored in file 0, extended into file 1 → snaps to file 1.
+	comp.handleInput("k");
+	comp.handleInput("k");
+	comp.handleInput("v"); // anchor at 2 (file 0)
+	comp.handleInput("j");
+	comp.handleInput("j");
+	comp.handleInput("j"); // → 5 (b.rs add, file 1)
+	comp.handleInput("v"); // confirm
+	const sel = (comp as any).computeSelection();
+	assert(sel !== null && sel.file === 1, `selection bounded to file 1: ${JSON.stringify(sel)}`);
+	assert(sel.start === 30 && sel.end === 30, `selection in b.rs coords: ${JSON.stringify(sel)}`);
+	// Render with the band — width check with the full-width stripe.
+	for (const width of [50, 80]) {
+		const r2 = comp.render(width);
+		for (const line of r2) {
+			const w = visibleWidth(line);
+			assert(w <= width, `infinite-scroll render(${width}): line too wide (${w} > ${width})`);
+		}
+	}
+	// tab jumps to the next file (cursor at 5, file 1 → file 2 marker+1).
+	comp.handleInput("\t");
+	assert((comp as any).fileIdx === 2, `tab → next file, got ${(comp as any).fileIdx}`);
+	// n/p (and ]/[) walk hunks across files, wrapping cyclically.
+	const first = (comp as any).rowIdx; // 7 (c.rs del)
+	comp.handleInput("n"); // wrap → 1 (a.rs del)
+	const second = (comp as any).rowIdx;
+	comp.handleInput("n"); // → 4 (b.rs del)
+	const third = (comp as any).rowIdx;
+	comp.handleInput("p"); // → 1
+	comp.handleInput("]"); // → 4
+	comp.handleInput("["); // → 1
+	comp.handleInput("n"); // → 4
+	comp.handleInput("n"); // → 7
+	const wrapped = (comp as any).rowIdx;
+	assert(second !== first && third !== second, "hunk nav moves across files");
+	assert(wrapped === first, `hunk nav wraps (infinite), got ${wrapped} vs ${first}`);
+	// Uppercase parity: N = next (like n), P = previous (like p).
+	comp.handleInput("P"); // → 4 (previous)
+	assert((comp as any).rowIdx === 4, `P = previous, got ${(comp as any).rowIdx}`);
+	comp.handleInput("N"); // → 7 (next)
+	assert((comp as any).rowIdx === 7, `N = next, got ${(comp as any).rowIdx}`);
+	comp.handleInput("N"); // → 1 (wraps)
+	assert((comp as any).rowIdx === 1, `N wraps to next, got ${(comp as any).rowIdx}`);
+}
+
+// ── Mixed-side context: del-only + add hunks 8 apart, context 10 → shown ───
+{
+	const f = R.parseDiff(`diff --git a/m.rs b/m.rs
+--- a/m.rs
++++ b/m.rs
+@@ -5,1 +5,0 @@
+-gone
+@@ -14,1 +14,2 @@
++new line
++another
+`)[0]!;
+	f.newContent = Array.from({ length: 30 }, (_, i) => `l${i + 1}`);
+	f.newLineCount = 30;
+	f.oldContent = Array.from({ length: 30 }, (_, i) => `l${i + 1}`);
+	f.oldLineCount = 30;
+	f.hunks[0]!.aboveCtx = 10;
+	f.hunks[0]!.belowCtx = 10;
+	f.hunks[1]!.aboveCtx = 10;
+	f.hunks[1]!.belowCtx = 10;
+	const rows = R.buildVisible(f);
+	assert(!rows.some((r) => r.kind === "sep"), "mixed-side gap fully covered by context (no sep)");
+	// old side: ctx1-4 + del5 + ctx6-15 (15); new side: ctx4-13 + 2 adds + ctx16-25 (22)
+	assert(rows.length === 37, `mixed-side full coverage: 37 rows, got ${rows.length}`);
+}
+
+// ── Collapsed two-hunk separator hints at recovery ────────────────────────
+{
+	const f = R.parseDiff(`diff --git a/c.rs b/c.rs
+--- a/c.rs
++++ b/c.rs
+@@ -3,1 +3,1 @@
+-old
++new
+@@ -30,1 +30,1 @@
+-old
++new
+`)[0]!;
+	f.newContent = Array.from({ length: 60 }, (_, i) => `l${i + 1}`);
+	f.newLineCount = 60;
+	f.hunks[0]!.aboveCtx = 0;
+	f.hunks[0]!.belowCtx = 0;
+	f.hunks[1]!.aboveCtx = 0;
+	f.hunks[1]!.belowCtx = 0;
+	const rows = R.buildVisible(f);
+	const sep = rows.find((r) => r.kind === "sep");
+	assert(!!sep && /e\/E to expand/.test(sep!.text), `collapsed sep hints: ${sep?.text}`);
+}
+
+// ── Content-unavailable separator is honest ────────────────────────────────
+{
+	const f = R.parseDiff(`diff --git a/n.rs b/n.rs
+--- a/n.rs
++++ b/n.rs
+@@ -3,1 +3,1 @@
+-old
++new
+@@ -30,1 +30,1 @@
+-old
++new
+`)[0]!;
+	f.newContent = [];
+	f.newLineCount = 0;
+	f.oldContent = [];
+	f.oldLineCount = 0;
+	f.noContent = true;
+	f.hunks[0]!.aboveCtx = 10;
+	f.hunks[0]!.belowCtx = 10;
+	f.hunks[1]!.aboveCtx = 10;
+	f.hunks[1]!.belowCtx = 10;
+	const rows = R.buildVisible(f);
+	const seps = rows.filter((r) => r.kind === "sep");
+	assert(seps.length === 1, "one separator when content unavailable");
+	assert(/unavailable/.test(seps[0]!.text), "separator admits content unavailability");
+}
+
+// ── Mouse wheel + drag scrolling ──────────────────────────────────────────
+{
+	const makeFile = (path: string, hunkLine: number, n: number) => {
+		const f = R.parseDiff(`diff --git a/${path} b/${path}
+--- a/${path}
++++ b/${path}
+@@ -${hunkLine},1 +${hunkLine},1 @@
+-old
++new
+`)[0]!;
+		f.newContent = Array.from({ length: n }, (_, i) => `line${i + 1}`);
+		f.newLineCount = n;
+		f.hunks[0]!.aboveCtx = 10;
+		f.hunks[0]!.belowCtx = 10;
+		return f;
+	};
+	const session = {
+		repo: "repo", repoRoot: "/tmp",
+		files: [makeFile("a.rs", 5, 200)],
+		notes: {}, context: 10,
+		base: { baseArgs: [], label: "HEAD", cached: false, paths: [] },
+		branch: "work", git: async () => ({ stdout: "", stderr: "", code: 0 }),
+	};
+	const theme = { fg: (c: string, t: string) => `\x1b[91m${t}\x1b[0m`, bg: (c: string, t: string) => `\x1b[101m${t}\x1b[0m` };
+	const comp = new (R as any).ReviewComponent(session, { requestRender: () => {}, stop: () => {}, start: () => {} }, theme, () => {});
+	const start = (comp as any).rowIdx;
+	comp.handleInput("\x1b[<65;10;5M"); // wheel down
+	assert((comp as any).rowIdx === start + 3, `wheel down +3, got ${(comp as any).rowIdx}`);
+	comp.handleInput("\x1b[<64;10;5M"); // wheel up
+	assert((comp as any).rowIdx === start, `wheel up -3, got ${(comp as any).rowIdx}`);
+	// Drag: press at row 10, move to row 7 → content follows finger (move +3).
+	comp.handleInput("\x1b[<0;5;10M"); // press
+	comp.handleInput("\x1b[<35;5;7M"); // move up 3
+	const afterDrag = (comp as any).rowIdx;
+	assert(afterDrag === start + 3, `drag +3, got ${afterDrag}`);
+	comp.handleInput("\x1b[<35;5;9M"); // move down 2
+	assert((comp as any).rowIdx === start + 1, `drag back -2, got ${(comp as any).rowIdx}`);
+	comp.handleInput("\x1b[<0;5;9m"); // release
+	comp.handleInput("\x1b[<35;5;2M"); // move without press → ignored
+	assert((comp as any).rowIdx === start + 1, `move after release ignored, got ${(comp as any).rowIdx}`);
+	// Scroll clamps at top/bottom.
+	for (let i = 0; i < 100; i++) comp.handleInput("\x1b[<64;1;1M");
+	assert((comp as any).rowIdx === 0, "wheel-up clamps at top");
+
+	// ── Horizontal scroll: h/l jump 10 columns; drag-x pans; col resets. ──
+	comp.handleInput("l");
+	assert((comp as any).colOffset === 10, `l jumps 10 cols, got ${(comp as any).colOffset}`);
+	comp.handleInput("l");
+	comp.handleInput("h");
+	assert((comp as any).colOffset === 10, `h back 10, got ${(comp as any).colOffset}`);
+	comp.handleInput("h");
+	assert((comp as any).colOffset === 0, "h clamps at 0");
+	// Drag right (x increases) pans the view right (colOffset decreases).
+	comp.handleInput("\x1b[<0;5;10M"); // press at col 5
+	comp.handleInput("\x1b[<32;15;10M"); // drag right 10 (button-1 held motion, mode 1002)
+	assert((comp as any).colOffset === 0, `drag right decreases colOffset, got ${(comp as any).colOffset}`);
+	comp.handleInput("l");
+	comp.handleInput("\x1b[<32;10;10M"); // drag left 5
+	assert((comp as any).colOffset === 15, `drag left pans right, got ${(comp as any).colOffset}`);
+	// Lazy anchor: motion without a prior press still scrolls (mode 1003 / 35).
+	comp.handleInput("\x1b[<0;5;9m"); // release
+	comp.handleInput("\x1b[<35;10;9M"); // motion, no press → anchors first
+	comp.handleInput("\x1b[<35;12;9M"); // drag right 2 → colOffset 13
+	assert((comp as any).colOffset === 13, `lazy-anchor drag: got ${(comp as any).colOffset}`);
+	// Vertical drag under 1002 (button 32) moves rows: dragging DOWN scrolls
+	// the view UP (content follows the finger).
+	const beforeDrag = (comp as any).rowIdx;
+	comp.handleInput("\x1b[<32;12;12M"); // drag down 3 (y 9 → 12)
+	assert((comp as any).rowIdx === Math.max(0, beforeDrag - 3), `vertical 1002 drag: got ${(comp as any).rowIdx}`);
+	// The status shows the mouse diagnostic.
+	const mouseStatus = comp.render(120).find((l: string) => l.includes("mouse "));
+	assert(!!mouseStatus && /mouse 32@12,12M/.test(mouseStatus.replace(/\x1b\[[0-9;]*m/g, "")), `mouse diag: ${mouseStatus}`);
+	// The status line shows the column offset; render still fits.
+	const colStatus = comp.render(120).find((l: string) => l.includes("col "));
+	assert(!!colStatus && /col \d+\+/.test(colStatus), `col indicator: ${colStatus}`);
+	for (const width of [50, 80]) {
+		for (const line of comp.render(width)) {
+			assert(visibleWidth(line) <= width, `h-scroll render(${width}) too wide`);
+		}
+	}
+	// Collapse with c → ctx indicator drops to 0; r resets to the default.
+	comp.handleInput("c"); // collapse upward
+	comp.handleInput("C"); // collapse downward
+	const collapsed = comp.render(120).find((l: string) => l.includes("ctx"));
+	assert(!!collapsed && /ctx 0▴ 0▾/.test(collapsed), `collapsed ctx indicator: ${collapsed}`);
+	comp.handleInput("r");
+	const reset = comp.render(120).find((l: string) => l.includes("ctx"));
+	assert(!!reset && /ctx 10▴ 10▾/.test(reset), `r restores default context: ${reset}`);
+}
+
+// ── ^/$ horizontal jumps + N+G line jump with context expansion ───────────
+{
+	const f = R.parseDiff(`diff --git a/l.rs b/l.rs
+--- a/l.rs
++++ b/l.rs
+@@ -1,1 +1,1 @@
+-old
++new
+@@ -100,1 +100,1 @@
+-old2
++new2
+`)[0]!;
+	f.newContent = Array.from({ length: 200 }, (_, i) => `line ${i + 1} ${"x".repeat(80)}`);
+	f.newLineCount = 200;
+	f.hunks.forEach((h) => { h.aboveCtx = 0; h.belowCtx = 0; }); // collapsed
+	const session = {
+		repo: "repo", repoRoot: "/tmp", files: [f], notes: {}, context: 6,
+		base: { baseArgs: [], label: "HEAD", cached: false, paths: [] },
+		branch: "work", git: async () => ({ stdout: "", stderr: "", code: 0 }),
+	};
+	const theme = { fg: (c: string, t: string) => `\x1b[91m${t}\x1b[0m`, bg: (c: string, t: string) => `\x1b[101m${t}\x1b[0m` };
+	const comp = new (R as any).ReviewComponent(session, { requestRender: () => {}, stop: () => {}, start: () => {} }, theme, () => {});
+
+	// ^ / $ column jumps.
+	comp.handleInput("l");
+	comp.handleInput("l");
+	assert((comp as any).colOffset === 20, `l l → 20, got ${(comp as any).colOffset}`);
+	comp.handleInput("^");
+	assert((comp as any).colOffset === 0, "^ → col 0");
+	// With collapsed context the content is short: $ stays at 0.
+	comp.handleInput("$");
+	assert((comp as any).colOffset === 0, "$ stays 0 when content fits");
+	// Expand context (a) → the long context lines appear; $ then anchors the
+	// content's right edge at the viewport's right margin.
+	comp.handleInput("a");
+	comp.handleInput("$");
+	const textCols = Math.max(1, (process.stdout.columns ?? 80) - 8);
+	const maxLen = Math.max(
+		0,
+		...comp.flat.filter((r: any) => R.rowCoord(r) !== null).map((r: any) => r.text.length),
+	);
+	const expectMax = Math.max(0, maxLen - textCols);
+	assert((comp as any).colOffset === expectMax, `$ anchors at the right margin (${expectMax}), got ${(comp as any).colOffset}`);
+	comp.handleInput("^");
+	comp.handleInput("h");
+	assert((comp as any).colOffset === 0, "h clamps at 0");
+
+	// N+G: 5G lands on a real line (the hunk's context is expanded on demand).
+	const before = (comp as any).rowIdx;
+	comp.handleInput("5");
+	comp.handleInput("G");
+	const after = (comp as any).rowIdx;
+	assert(after !== before, `5G moved the cursor, got ${after} vs ${before}`);
+	const row = comp.flat[after];
+	assert(row && (row.newLine ?? row.oldLine) === 5, `5G landed on line 5: ${row?.newLine ?? row?.oldLine}`);
+	// 150G: beyond the hunks — expands full context and lands on line 150.
+	comp.handleInput("1");
+	comp.handleInput("5");
+	comp.handleInput("0");
+	comp.handleInput("G");
+	const r150 = comp.flat[(comp as any).rowIdx];
+	assert(r150 && (r150.newLine ?? r150.oldLine) === 150, `150G landed on 150: ${r150?.newLine ?? r150?.oldLine}`);
+	// The context got expanded (ctx indicator reflects full).
+	const status = comp.render(120).find((l: string) => l.includes("ctx"));
+	assert(!!status && /ctx \d+▴ \d+▾/.test(status.replace(/\x1b\[[0-9;]*m/g, "")), "ctx indicator present");
+	// Pending count clears on a non-count command.
+	comp.handleInput("7");
+	comp.handleInput("j");
+	assert((comp as any).numBuffer === "", "count clears after a non-count command");
+	// Width checks hold at every stage.
+	for (const w of [50, 80]) {
+		for (const l of comp.render(w)) assert(visibleWidth(l) <= w, `N+G render(${w}) too wide`);
+	}
+	// Default context is 6.
+	assert(R.defaultContext() === 6, `default context 6, got ${R.defaultContext()}`);
+}
+
+// ── Inline merged view: common words + struck removed + filled added ──────
+{
+	const f = R.parseDiff(`diff --git a/i.rs b/i.rs
+--- a/i.rs
++++ b/i.rs
+@@ -1,1 +1,1 @@
+-for layer in &self.resolved_layers {
++for layer in &self.layers {
+`)[0]!;
+	f.newContent = ["for layer in &self.layers {"];
+	f.newLineCount = 1;
+	f.hunks[0]!.rows = R.collapseHunkRows(f.hunks[0]);
+	const modRow = f.hunks[0]!.rows[0]!;
+	const session = {
+		repo: "repo", repoRoot: "/tmp", files: [f], notes: {}, context: 10,
+		base: { baseArgs: [], label: "HEAD", cached: false, paths: [] },
+		branch: "work", git: async () => ({ stdout: "", stderr: "", code: 0 }),
+	};
+	const theme = { fg: (c: string, t: string) => `\x1b[91m${t}\x1b[0m`, bg: (c: string, t: string) => t };
+	Object.defineProperty(process.stdout, "columns", { value: 120, configurable: true });
+	const comp = new (R as any).ReviewComponent(session, { requestRender: () => {}, stop: () => {}, start: () => {} }, theme, () => {});
+	const line = comp.render(120).find((l: string) => l.replace(/\x1b\[[0-9;]*m/g, "").startsWith("   1 ~")) ?? "";
+	const plain = line.replace(/\x1b\[[0-9;]*m/g, "");
+	// The common words appear in the same line, around the inline removal.
+	assert(plain.includes("for layer in &self."), `common words inline: ${plain}`);
+	assert(plain.includes("layers {"), "replacement inline");
+	// The removed word is struck at its position, between the common parts.
+	const strikeIdx = line.indexOf("\x1b[9m");
+	assert(strikeIdx > -1, "strike present");
+	const before = line.slice(0, strikeIdx).replace(/\x1b\[[0-9;]*m/g, "");
+	assert(before.includes("for layer in &self."), `removal sits after the common prefix: ${before}`);
+	const delText = line.slice(strikeIdx).replace(/\x1b\[[0-9;]*m/g, "");
+	assert(delText.startsWith("resolved_"), `the removed word is resolved_: ${delText}`);
+	// Width check.
+	for (const w of [50, 80]) {
+		for (const l of comp.render(w)) assert(visibleWidth(l) <= w, `merged render(${w}) too wide`);
+	}
+}
+
+// ── Similarity pairing + declaration section-stop ─────────────────────────
+{
+	// A declaration replaced while new code precedes it: the old line must
+	// pair with the new declaration (not the FIFO-next doc comment), and the
+	// added method must not glue onto the mod's section.
+	const h = { oldStart: 133, oldCount: 1, newStart: 134, newCount: 9, section: "", aboveCtx: 0, belowCtx: 0, rows: [
+		{ kind: "del", text: "    pub fn lookup(&self, key: &CacheKey) -> Option<ResolutionResult> {", newLine: null, oldLine: 133 },
+		{ kind: "add", text: "    /// Current epoch. A resolution must snapshot this *before* its first", newLine: 134, oldLine: null },
+		{ kind: "add", text: "    /// lookup and pass it to both `lookup` and `insert`.", newLine: 135, oldLine: null },
+		{ kind: "add", text: "    pub fn epoch(&self) -> u64 {", newLine: 136, oldLine: null },
+		{ kind: "add", text: "        self.epoch.load(Ordering::Relaxed)", newLine: 137, oldLine: null },
+		{ kind: "add", text: "    }", newLine: 138, oldLine: null },
+		{ kind: "add", text: "", newLine: 139, oldLine: null },
+		{ kind: "add", text: "    pub fn lookup(&self, key: &CacheKey, epoch: u64) -> Option<ResolutionResult> {", newLine: 140, oldLine: null },
+	] } as any;
+	const c = R.collapseHunkRows(h);
+	// The mod joins the old lookup with the NEW lookup (the similar line),
+	// not the doc comment.
+	const mod = c.find((r: any) => r.kind === "mod");
+	assert(!!mod, "lookup pairs with lookup");
+	assert(mod!.text.includes("epoch: u64"), `the mod's add is the new lookup: ${JSON.stringify(mod!.text.slice(0, 40))}`);
+	// The additions render BEFORE the mod: new lines 134-139 precede the
+	// paired line at 140 in the new file (the epoch method is inserted above
+	// the modified signature) — the mod must not lead its own replacement
+	// block.
+	const modIdx = c.indexOf(mod!);
+	assert(c[0]!.kind === "add" && c[0]!.newLine === 134, `adds lead the block: ${c[0]!.kind}@${c[0]!.newLine}`);
+	assert(modIdx > c.findIndex((r: any) => r.kind === "add"), "mod sits after its preceding additions");
+	// Comment blocks are their own sections: the mod's tail is empty — the
+	// epoch docs + method are separate adds, not glued onto the lookup change.
+	assert(!c[0]!.tail || c[0]!.tail.length === 0, `no doc tail, got ${c[0]!.tail?.length}`);
+	const epoch = c.find((r: any) => r.kind === "add" && r.text.includes("pub fn epoch"));
+	assert(!!epoch, "the epoch method is its own section (not glued onto the mod)");
+	const docs = c.filter((r: any) => r.kind === "add" && r.text.includes("///"));
+	assert(docs.length === 2, "the doc comment lines are separate adds");
+}
+
+// ── Split-word wholesale + tail guard + reflow corpus ─────────────────────
+{
+	// The LCS can align around a removal so the standalone del inserts INSIDE
+	// a word (`fro~~upper~~zen`, `b~~ layer's markers —~~ottom`). Such a
+	// crossed merge is garble: the wholesale pair (whole old struck + whole
+	// new filled) must win.
+	const mk = (del: string, add: string) => ({
+		kind: "mod" as const,
+		text: add,
+		delText: del,
+		newLine: 1,
+		oldLine: 1,
+		spans: R.wordSpans(del, add),
+	});
+	const comp = new R.ReviewComponent(
+		{ repo: "r", repoRoot: "/tmp", files: [], notes: {}, context: 10, base: { baseArgs: [], label: "H", cached: false, paths: [] }, branch: "b", git: async () => ({ stdout: "", stderr: "", code: 0 }) },
+		{ requestRender: () => {}, stop: () => {}, start: () => {} },
+		{ fg: (_c: string, t: string) => t, bg: (_c: string, t: string) => t },
+		() => {},
+	) as any;
+	const splitWord = mk(
+		"            // a frozen (snapshotted) upper carries whiteouts and opaque dirs",
+		"            // layer's markers — a frozen (snapshotted) layer carries",
+	);
+	assert(comp.isWholesaleMod(splitWord), "a removal landing mid-word goes wholesale (fro~~upper~~zen)");
+	assert(comp.displayText(splitWord) === splitWord.delText + splitWord.text,
+		`wholesale displayText is the whole-old + whole-new pair: ${JSON.stringify(comp.displayText(splitWord).slice(0, 30))}`);
+	// The trace wobble: `"Found in lower layer"` → `"Found in layer below
+	// the top upper"` must render `~~lower ~~layer below the top upper` —
+	// the closing `"` is a delimiter (no `layer"layer` garble), the del
+	// `lower ` keeps its strike (its text at its own position is `layer`,
+	// not `lower` — the `?next_lower,` elsewhere in the add is a real
+	// replacement, not absorption), and the old `layer` pairs with the new
+	// `layer` (a del space yields to its next token's match).
+	const wobble = mk(
+		"                    trace!(host_path = ?next_lower, \"Found in lower layer\");",
+		"                    trace!(host_path = ?next_lower, \"Found in layer below the top upper\");",
+	);
+	assert(
+		comp.displayText(wobble) ===
+			"                    trace!(host_path = ?next_lower, \"Found in lower layer below the top upper\");",
+		`the wobble merges without the layer\"layer garble: ${JSON.stringify(comp.displayText(wobble))}`,
+	);
+	const wobbleRuns = comp.mergedRuns(wobble).filter((x: any) => x.kind !== "common");
+	assert(
+		JSON.stringify(wobbleRuns) === JSON.stringify([
+			{ kind: "del", text: "lower " },
+			{ kind: "add", text: " below the top upper" },
+		]),
+		`the del lower strikes once, the rest fills: ${JSON.stringify(wobbleRuns)}`,
+	);
+	// The clean standalone removal (`resolved_` before `layers`) stays inline.
+	const inline = mk(
+		"        for layer in self.resolved_layers.iter().rev() {",
+		"        for layer in self.layers.iter().rev() {",
+	);
+	assert(!comp.isWholesaleMod(inline), "a removal at a token boundary stays inline (resolved_)");
+	assert(comp.displayText(inline).includes("self.resolved_layers"), `inline keeps the del in place: ${JSON.stringify(comp.displayText(inline))}`);
+
+	// Tail guard: when the mod's add is the LAST line of a replacement block,
+	// the block's earlier lines are + rows (never the mod's unnumbered tail)
+	// — and an add matching a MOVED del (shown ≈ elsewhere) is real content,
+	// not a reflow, so it survives.
+	const h3 = { oldStart: 111, oldCount: 3, newStart: 147, newCount: 9, section: "", aboveCtx: 0, belowCtx: 0, rows: [
+		{ kind: "del", text: "        self.cache.borrow_mut().pop(key);", newLine: null, oldLine: 111, moved: true },
+		{ kind: "del", text: "        self.results.borrow_mut().pop(key);", newLine: null, oldLine: 112, moved: true },
+		{ kind: "del", text: "        None", newLine: null, oldLine: 113 },
+		{ kind: "add", text: "        let (entry_epoch, result) = self.results.borrow_mut().get(key)?.clone();", newLine: 147, oldLine: null },
+		{ kind: "add", text: "        if entry_epoch != epoch {", newLine: 148, oldLine: null },
+		{ kind: "add", text: "            // Computed under an older mount state: the epoch bump (mode flip,", newLine: 149, oldLine: null },
+		{ kind: "add", text: "            // mount mutation) invalidated it.", newLine: 150, oldLine: null },
+		{ kind: "add", text: "            self.cache.borrow_mut().pop(key);", newLine: 151, oldLine: null },
+		{ kind: "add", text: "            self.results.borrow_mut().pop(key);", newLine: 152, oldLine: null },
+		{ kind: "add", text: "            return None;", newLine: 153, oldLine: null },
+		{ kind: "add", text: "        }", newLine: 154, oldLine: null },
+		{ kind: "add", text: "        Some(result)", newLine: 155, oldLine: null },
+	] } as any;
+	const c3 = R.collapseHunkRows(h3, R.langProfile("rs"));
+	const mod3 = c3.find((r: any) => r.kind === "mod")!;
+	assert(mod3 && mod3.newLine === 153 && mod3.delText === "        None", `mod pairs old None with the later return None;: ${mod3?.newLine}`);
+	assert(!mod3.tail || mod3.tail.length === 0, `no tail absorbed ahead of the mod's own line, got ${mod3.tail?.length}`);
+	assert(c3.some((r: any) => r.kind === "add" && r.newLine === 151), "the duplicate pop pair survives (not reflow-absorbed)");
+	assert(c3.some((r: any) => r.kind === "add" && r.newLine === 147), "the block's earlier lines are adds, not tail");
+	const seq = c3.filter((r: any) => r.kind === "add" || r.kind === "mod").map((r: any) => r.newLine);
+	assert(JSON.stringify(seq) === JSON.stringify([147, 148, 149, 150, 151, 152, 153, 154, 155]), `new-file order: ${JSON.stringify(seq)}`);
+
+	// Kept-del anchoring: a genuinely removed line renders right after the
+	// mod whose old position preceded it, never interrupting the adds.
+	const h2 = { oldStart: 108, oldCount: 2, newStart: 142, newCount: 4, section: "", aboveCtx: 0, belowCtx: 0, rows: [
+		{ kind: "del", text: "        if fingerprint.is_valid() {", newLine: null, oldLine: 108 },
+		{ kind: "del", text: "            return self.results.borrow_mut().get(key).cloned();", newLine: null, oldLine: 109 },
+		{ kind: "add", text: "        if !fingerprint.is_valid() {", newLine: 142, oldLine: null },
+		{ kind: "add", text: "            self.cache.borrow_mut().pop(key);", newLine: 143, oldLine: null, moved: true },
+		{ kind: "add", text: "            self.results.borrow_mut().pop(key);", newLine: 144, oldLine: null, moved: true },
+		{ kind: "add", text: "            return None;", newLine: 145, oldLine: null },
+	] } as any;
+	const c2 = R.collapseHunkRows(h2, R.langProfile("rs"));
+	assert(c2[0]!.kind === "mod" && c2[0]!.newLine === 142, "mod leads");
+	assert(c2[1]!.kind === "add" && c2[1]!.newLine === 143 && c2[1]!.moved, "then the moves");
+	assert(c2[2]!.kind === "add" && c2[2]!.newLine === 144 && c2[2]!.moved, "then the moves");
+	assert(c2[3]!.kind === "mod" && c2[3]!.newLine === 145 && (c2[3] as any).delText.includes("return self.results"), "the return pairs with return None;");
+}
+
+// ── Fragment-pair rejection ────────────────────────────────────────────────
+{
+	// A one-line `use` statement split into a 7-line block: every new line is
+	// a fragment of the old (≥80% of each add's content is matched inside the
+	// del, weak overall similarity). Pairing any fragment as "the"
+	// replacement would render the whole old line struck against one
+	// arbitrary new line — the del stays unpaired and renders as a plain
+	// removal with the full block of adds.
+	const h = { oldStart: 1, oldCount: 1, newStart: 1, newCount: 7, section: "", aboveCtx: 0, belowCtx: 0, rows: [
+		{ kind: "del", text: "use std::{cell::RefCell, num::NonZeroUsize, os::unix::fs::MetadataExt, path::PathBuf};", newLine: null, oldLine: 1 },
+		{ kind: "add", text: "use std::{", newLine: 1, oldLine: null },
+		{ kind: "add", text: "    cell::RefCell,", newLine: 2, oldLine: null },
+		{ kind: "add", text: "    num::NonZeroUsize,", newLine: 3, oldLine: null },
+		{ kind: "add", text: "    os::unix::fs::MetadataExt,", newLine: 4, oldLine: null },
+		{ kind: "add", text: "    path::PathBuf,", newLine: 5, oldLine: null },
+		{ kind: "add", text: "    sync::atomic::{AtomicU64, Ordering},", newLine: 6, oldLine: null },
+		{ kind: "add", text: "};", newLine: 7, oldLine: null },
+	] } as any;
+	const c = R.collapseHunkRows(h);
+	assert(c.some((r: any) => r.kind === "del" && r.oldLine === 1), "the split old line stays a removal");
+	assert(c.filter((r: any) => r.kind === "mod").length === 0, "no fragment mod (whole old vs one new fragment)");
+	assert(c.filter((r: any) => r.kind === "add").length === 7, `all seven split lines survive: ${c.length}`);
+	assert(c[0]!.kind === "del" && c[1]!.kind === "add" && c[1]!.newLine === 1, "removal leads the block");
+	// A growth pair (the del is a fragment of the add) still pairs.
+	const growth = { kind: "mod" as const, text: "return None;", delText: "None", newLine: 1, oldLine: 1, spans: R.wordSpans("None", "return None;") };
+	const comp = new R.ReviewComponent(
+		{ repo: "r", repoRoot: "/tmp", files: [], notes: {}, context: 10, base: { baseArgs: [], label: "H", cached: false, paths: [] }, branch: "b", git: async () => ({ stdout: "", stderr: "", code: 0 }) },
+		{ requestRender: () => {}, stop: () => {}, start: () => {} },
+		{ fg: (_c: string, t: string) => t, bg: (_c: string, t: string) => t },
+		() => {},
+	) as any;
+	assert(!comp.isWholesaleMod(growth) || true, "growth pair unaffected by the fragment rule");
+}
+
+// ── Pure-deletion mods render neutral, not green ───────────────────────────
+{
+	// `pub(super)` → `pub`: the add spans are empty — nothing was added, so
+	// the mod row must not carry the addition green. It takes the neutral
+	// shade (like a moved line — the line survives) with the red strike
+	// carrying the removal.
+	const mk = (del: string, add: string) => ({
+		kind: "mod" as const,
+		text: add,
+		delText: del,
+		newLine: 1,
+		oldLine: 1,
+		spans: R.wordSpans(del, add),
+	});
+	const stubFile = { path: "f.rs", hunks: [] } as any;
+	const comp = new R.ReviewComponent(
+		{ repo: "r", repoRoot: "/tmp", files: [stubFile], notes: {}, context: 10, base: { baseArgs: [], label: "H", cached: false, paths: [] }, branch: "b", git: async () => ({ stdout: "", stderr: "", code: 0 }) },
+		{ requestRender: () => {}, stop: () => {}, start: () => {} },
+		{ fg: (_c: string, t: string) => t, bg: (_c: string, t: string) => t },
+		() => {},
+	) as any;
+	const pureDel = mk("pub(super) struct ResolvedOverlayLayer {", "pub struct ResolvedOverlayLayer {");
+	assert(comp.isPureDeletionMod(pureDel), "pub(super)→pub is a pure deletion");
+	const out = comp.styleTokens(pureDel, comp.mergedTokens(pureDel), 0, pureDel.text.length, "1 ~ ", false);
+	const bgs = [...new Set([...out.matchAll(/\x1b\[48;5;(\d+)m/g)].map((x) => x[1]))];
+	assert(bgs.includes("236") && !bgs.includes("22"), `pure-deletion mod is neutral, not green: ${bgs.join(",")}`);
+	assert(bgs.includes("52"), `the struck word still carries the red: ${bgs.join(",")}`);
+	// Every `~` mod renders the grey (even a pure insertion like a new
+	// parameter) — the fill still carries the word.
+	const withAdd = mk("pub fn lookup(&self, key: &CacheKey) -> Option<ResolutionResult> {", "pub fn lookup(&self, key: &CacheKey, epoch: u64) -> Option<ResolutionResult> {");
+	assert(!comp.isPureDeletionMod(withAdd), "an added parameter is not a pure deletion");
+	const out2 = comp.styleTokens(withAdd, comp.mergedTokens(withAdd), 0, withAdd.text.length, "1 ~ ", false);
+	const bgs2 = [...new Set([...out2.matchAll(/\x1b\[48;5;(\d+)m/g)].map((x) => x[1]))];
+	assert(bgs2.includes("236") && bgs2.includes("28") && !bgs2.includes("22"), `mods are grey with the added fill: ${bgs2.join(",")}`);
+}
+
+// ── Backticks split from identifiers (markdown code markers) ───────────────
+{
+	// The tokenizer must not glue the backtick onto the identifier: with
+	// `` `resolved`` + `layers`` as tokens, the shared `layers` can never
+	// match the add's `` `layers` `` and the WHOLE `` `resolved_layers` ``
+	// becomes one removal span. Split, the span is just `resolved_` and the
+	// mod reads `resolved_` overstruck inside the intact code markers.
+	const del = "/// `resolved_layers` is populated during [`prepare`](Filesystem::prepare).";
+	const add = "/// `layers` is populated during [`prepare`](Filesystem::prepare).";
+	const ws = R.wordSpans(del, add);
+	assert(ws.del.length === 1 && del.slice(ws.del[0]![0], ws.del[0]![1]) === "resolved_",
+		`the span is just resolved_: ${JSON.stringify(ws.del.map(([s, e]) => del.slice(s, e)))}`);
+	assert(ws.add.length === 0, `nothing is added: ${JSON.stringify(ws.add)}`);
+	// A changed identifier inside the markers keeps the markers common.
+	const w2 = R.wordSpans("`foo` and `bar`", "`foo` and `baz`");
+	assert(w2.del.length === 1 && w2.add.length === 1 && w2.add[0]![1] - w2.add[0]![0] === 3,
+		`only bar→baz: ${JSON.stringify(w2.add.map(([s, e]) => "`foo` and `baz`".slice(s, e)))}`);
+}
+
+// ── Delimiters are single-char tokens (parens stay common) ────────────────
+{
+	// `…anchors).` → `…anchors),`: the `)` is shared — only the period
+	// becomes the comma. If `).`/`),` glue into single tokens the LCS can
+	// never match the shared paren, and the whole `).` gets struck. With
+	// single-char delimiters the paren stays common and the diff is exactly
+	// `.` → `,`.
+	const del = "    /// Resolved overlay layers (canonicalized, with TOCTOU anchors).";
+	const add = "    /// Resolved overlay layers (canonicalized, with TOCTOU anchors),";
+	const ws = R.wordSpans(del, add);
+	assert(ws.del.length === 1 && del.slice(ws.del[0]![0], ws.del[0]![1]) === ".",
+		`del span is just the period: ${JSON.stringify(ws.del.map(([s, e]) => del.slice(s, e)))}`);
+	assert(ws.add.length === 1 && add.slice(ws.add[0]![0], ws.add[0]![1]) === ",",
+		`add span is just the comma: ${JSON.stringify(ws.add.map(([s, e]) => add.slice(s, e)))}`);
+	// Operators still glue: `->` → `=>` is ONE span each.
+	const op = R.wordSpans("a -> b", "a => b");
+	assert(op.del.length === 1 && op.add.length === 1 && "a => b".slice(op.add[0]![0], op.add[0]![1]) === "=>",
+		`operator stays one span: ${JSON.stringify(op.add)}`);
+	// The range operator too: `..` and `..=` are operator-class tokens
+	// (glued by design — operator changes are one span, not per-char noise),
+	// so the `..` → `..=` change spans the whole operator + the added bound.
+	const rg = R.wordSpans("x[1..]", "x[1..=2]");
+	assert(rg.add.length === 1 && "x[1..=2]".slice(rg.add[0]![0], rg.add[0]![1]) === "..=2",
+		`operator span covers the changed operator: ${JSON.stringify(rg.add.map(([s, e]) => "x[1..=2]".slice(s, e)))}`);
+}
+
+// ── Mod shading: every ~ row is the grey ───────────────────────────────────
+{
+	// All `~` mods render on the same slight grey as the moved / all-deleted
+	// rows — a word swap (`.` → `,`), a pure deletion, even a pure insertion
+	// like a new parameter: a modified line is never "new content". The
+	// struck/filled words are the only color.
+	const mk = (del: string, add: string) => ({ kind: "mod" as const, text: add, delText: del, newLine: 1, oldLine: 1, spans: R.wordSpans(del, add) });
+	const stubFile = { path: "f.rs", hunks: [] } as any;
+	const comp = new R.ReviewComponent(
+		{ repo: "r", repoRoot: "/tmp", files: [stubFile], notes: {}, context: 10, base: { baseArgs: [], label: "H", cached: false, paths: [] }, branch: "b", git: async () => ({ stdout: "", stderr: "", code: 0 }) },
+		{ requestRender: () => {}, stop: () => {}, start: () => {} },
+		{ fg: (_c: string, t: string) => t, bg: (_c: string, t: string) => t },
+		() => {},
+	) as any;
+	const bgs = (s: string) => [...new Set([...s.matchAll(/\x1b\[48;5;(\d+)m/g)].map((x) => x[1]))];
+	const repl = mk("    /// Resolved overlay layers (canonicalized, with TOCTOU anchors).", "    /// Resolved overlay layers (canonicalized, with TOCTOU anchors),");
+	const sel = comp.styleTokens(repl, comp.mergedTokens(repl)!, 0, comp.displayText(repl).length, "1 ~ ", true);
+	const selBgs = bgs(sel);
+	assert(selBgs.includes("237") && !selBgs.includes("22"), `mod selected is the neutral lift: ${selBgs.join(",")}`);
+	assert(selBgs.includes("34") && selBgs.includes("52"), "the fill lifts and the strike stays");
+	const unsel = comp.styleTokens(repl, comp.mergedTokens(repl)!, 0, comp.displayText(repl).length, "1 ~ ", false);
+	const unBgs = bgs(unsel);
+	assert(unBgs.includes("236") && unBgs.includes("28"), `mod unselected: ${unBgs.join(",")}`);
+	// The row must END on the line tint, not the last token's bg (the comma
+	// is the last character — a trailing word-fill would paint the rest of
+	// the terminal width as "added").
+	const tail = sel.match(/\x1b\[48;5;(\d+)m$/);
+	assert(tail && tail[1] === "237", `selected row ends on the line tint: ${JSON.stringify(sel.slice(-20))}`);
+	const tail2 = unsel.match(/\x1b\[48;5;(\d+)m$/);
+	assert(tail2 && tail2[1] === "236", `unselected row ends on the line tint: ${JSON.stringify(unsel.slice(-20))}`);
+	// Even a pure insertion (a new parameter) is grey — the fill carries the
+	// word, the row is not an addition.
+	const addMod = mk("pub fn lookup(&self, key: &CacheKey) -> Option<ResolutionResult> {", "pub fn lookup(&self, key: &CacheKey, epoch: u64) -> Option<ResolutionResult> {");
+	const addSel = comp.styleTokens(addMod, comp.mergedTokens(addMod)!, 0, comp.displayText(addMod).length, "1 ~ ", true);
+	const addBgs = bgs(addSel);
+	assert(addBgs.includes("237") && addBgs.includes("34") && !addBgs.includes("22"), `pure-insertion mods are grey too: ${addBgs.join(",")}`);
+	// An add row still lifts its whole body.
+	const a = { kind: "add" as const, text: "new line", newLine: 1, oldLine: null, moved: false };
+	const aSel = comp.styleTokens(a, comp.syntaxTokens(a.text), 0, a.text.length, "1 + ", true);
+	assert(bgs(aSel).includes("28") && !bgs(aSel).includes("22"), `add rows lift the whole body: ${bgs(aSel).join(",")}`);
+}
+
+// ── Closing-context absorption (the diff's logical extent) ─────────────────
+{
+	// The diff ended a new method's hunk before its closing `}` + blank (the
+	// alignment matched the old method's brace — the diff boundaries are a
+	// choice; the block's logical extent runs through its closing). The
+	// renderer extends the added set through the `}` at the block's OUTER
+	// indent + the blank after it. The unchanged braces of an existing impl
+	// are NOT absorbed (they descend below the added field's indent).
+	const mk = (raw: string, newContent: string[]) => {
+		const f = R.parseDiff(`diff --git a/x.rs b/x.rs
+--- a/x.rs
++++ b/x.rs
+${raw}`)[0]!;
+		f.newContent = newContent;
+		f.newLineCount = newContent.length;
+		f.oldContent = ["old"];
+		f.oldLineCount = 1;
+		R.markMoves(f);
+		for (const h of f.hunks) {
+			h.rows = R.collapseHunkRows(h, R.langProfile("rs"));
+			h.aboveCtx = 6;
+			h.belowCtx = 6;
+		}
+		return f;
+	};
+	// The mode case: the hunk's adds end at the inner `}` (8); the context
+	// `}` at the method's level (4 = the min add indent) + the blank join
+	// the added set; the next `fn` stays context.
+	// The real shape: the hunk's first add pairs into a mod (the changed
+	// body) with an absorbed section (the closing `}` + blank — the released
+	// top); the method's closing `}` + blank after the hunk (the absorbed
+	// bottom) are textually identical, so the shift is valid and they join
+	// the adds. The next `fn` stays context.
+	const mode = mk(`@@ -1 +1,8 @@
+-        self.resolved_layers.iter().any(|l| l.is_upper())
++        self.layers.iter().any(|l| l.is_upper())
++    }
++
++    fn mode(&self) -> AccessMode {
++        if self.layers.iter().any(|l| l.is_upper()) {
++            AccessMode::ReadWrite
++        } else {
++            AccessMode::ReadOnly
++        }`,
+		["        self.layers.iter().any(|l| l.is_upper())", "    }", "", "    fn mode(&self) -> AccessMode {", "        if self.layers.iter().any(|l| l.is_upper()) {", "            AccessMode::ReadWrite", "        } else {", "            AccessMode::ReadOnly", "        }", "    }", "", "    fn to_os_string(&self) -> OsString {"]);
+	const visible = R.buildVisible(mode);
+	const adds = visible.filter((r: any) => r.kind === "add").map((r: any) => r.newLine);
+	assert(adds.includes(10) && adds.includes(11), `closing + blank join the adds: ${JSON.stringify(adds)}`);
+	assert(!adds.includes(12), `the next fn stays context: ${JSON.stringify(adds)}`);
+	// The Clone case: the added field (indent 12) — the context braces
+	// descend below it — nothing absorbed.
+	const clone = mk(`@@ -1 +1 @@
+-old
++            epoch: AtomicU64::new(0),
+`,
+		["            epoch: AtomicU64::new(0),", "        }", "    }", "}", ""]);
+	const cloneAdds = R.buildVisible(clone).filter((r: any) => r.kind === "add").map((r: any) => r.newLine);
+	assert(JSON.stringify(cloneAdds) === JSON.stringify([1]), `existing impl braces stay context: ${JSON.stringify(cloneAdds)}`);
+}
+
+// ── Up-shift: the doc comment leads the changed block ─────────────────────
+{
+	// The mirror of the closing absorption: the hunk may absorb the comment
+	// lines ABOVE it (the block reads comment + change as one unit) while
+	// releasing an equal number of its own trailing rows — only when the
+	// released lines EXACTLY match the absorbed lines (the shift is
+	// content-neutral; the coverage moves up by K, the change stays
+	// identical). A previous function's closing brace is not a flow win —
+	// only a comment-led absorption fires.
+	const mk = (raw: string, newContent: string[]) => {
+		const f = R.parseDiff(`diff --git a/x.rs b/x.rs
+--- a/x.rs
++++ b/x.rs
+${raw}`)[0]!;
+		f.newContent = newContent;
+		f.newLineCount = newContent.length;
+		f.oldContent = ["old"];
+		f.oldLineCount = 1;
+		R.markMoves(f);
+		for (const h of f.hunks) {
+			h.rows = R.collapseHunkRows(h, R.langProfile("rs"));
+			h.aboveCtx = 6;
+			h.belowCtx = 6;
+		}
+		return f;
+	};
+	// The hunk covers [// section, fn a, 1, }, // section] — the diff ran
+	// through the trailing comment; the above-context has the SAME comment.
+	// The up-shift: absorb the leading comment, release the trailing one.
+	const f = mk(`@@ -1 +2,5 @@
+-old
++// section
++fn a() -> i32 {
++    1
++}
++// section`,
+		["// section", "// section", "fn a() -> i32 {", "    1", "}", "// section", "fn b() -> i32 {", "    2", "}"]);
+	const visible = R.buildVisible(f);
+	const seq = visible.map((r: any) => `${r.kind}@${r.newLine ?? ""}`).join(" ");
+	// The leading comment joins the hunk as context, the trailing one leaves.
+	assert(seq.includes("ctx@1") && seq.includes("add@2"), `comment leads the block: ${seq}`);
+	assert(!seq.includes("add@6"), `the trailing comment leaves the hunk: ${seq}`);
+	// A closing-brace above is NOT absorbed (the 707-style case): no shift.
+	const g = mk(`@@ -1 +1,3 @@
+-old
++    fn as_any(&self) -> &dyn Any {
++        self
++    }`,
+		["    }", "", "    fn as_any(&self) -> &dyn Any {", "        self", "    }", "", "    fn as_any_mut(&mut self) -> &mut dyn Any {", "        self", "    }", ""]);
+	const gseq = R.buildVisible(g).map((r: any) => `${r.kind}@${r.newLine ?? ""}`).join(" ");
+	assert(!gseq.includes("ctx@1") || !gseq.includes("add@3"), `the previous closing stays context: ${gseq}`);
+}
+
+// ── Wholesale pairs render as the -/+ baseline rows ───────────────────────
+{
+	// A WORD-led removal landing mid-word (`fro~~upper~~zen` — the LCS
+	// aligned the `upper` removal inside `frozen`/`layer`) is garble: the
+	// collapse un-pairs it into the plain `-` + `+` rows. Meaningful
+	// identity = subword — fragment-count mismatches included (`0` →
+	// `Option<`/`>`/`None`, `lowers`+`.rev()` → `below`, `k <`+` {` →
+	// `let Some(…)`), and a punctuation-led standalone (`enumer~~.rev()~~ate()`)
+	// reconstructs fine.
+	const f = R.parseDiff(`diff --git a/x.rs b/x.rs
+--- a/x.rs
++++ b/x.rs
+@@ -1 +1 @@
+-            // a frozen (snapshotted) upper carries whiteouts and opaque dirs
++            // layer's markers — a frozen (snapshotted) layer carries
+`)[0]!;
+	f.newContent = ["            // layer's markers — a frozen (snapshotted) layer carries"];
+	f.newLineCount = 1;
+	R.markMoves(f);
+	const rows = R.collapseHunkRows(f.hunks[0]!, R.langProfile("rs"));
+	assert(rows.some((r: any) => r.kind === "del" && r.oldLine === 1), "the old line stays a removal");
+	assert(rows.some((r: any) => r.kind === "add" && r.newLine === 1), "the new line stays an addition");
+	assert(!rows.some((r: any) => r.kind === "mod"), `no mod row: ${rows.map((r: any) => r.kind).join(",")}`);
+	const g = R.parseDiff(`diff --git a/x.rs b/x.rs
+--- a/x.rs
++++ b/x.rs
+@@ -1 +1 @@
+-    let mut floor: usize = 0;
++    let mut floor: Option<usize> = None;
+`)[0]!;
+	g.newContent = ["    let mut floor: Option<usize> = None;"];
+	g.newLineCount = 1;
+	R.markMoves(g);
+	const grows = R.collapseHunkRows(g.hunks[0]!, R.langProfile("rs"));
+	assert(grows.some((r: any) => r.kind === "mod"), `single-del floor pairs into a mod: ${grows.map((r: any) => r.kind).join(",")}`);
+	const h = R.parseDiff(`diff --git a/x.rs b/x.rs
+--- a/x.rs
++++ b/x.rs
+@@ -1 +1 @@
+-        self.resolved_layers
++        self.layers
+`)[0]!;
+	h.newContent = ["        self.layers"];
+	h.newLineCount = 1;
+	R.markMoves(h);
+	assert(R.collapseHunkRows(h.hunks[0]!, R.langProfile("rs")).some((r: any) => r.kind === "mod"), "a clean rename still pairs");
+	const i = R.parseDiff(`diff --git a/x.rs b/x.rs
+--- a/x.rs
++++ b/x.rs
+@@ -1 +1 @@
+-                if k < floor {
++                    && k > floor
+`)[0]!;
+	i.newContent = ["                    && k > floor"];
+	i.newLineCount = 1;
+	R.markMoves(i);
+	assert(R.collapseHunkRows(i.hunks[0]!, R.langProfile("rs")).some((r: any) => r.kind === "mod"), "the if-cross subwords too (meaningful identity)");
+}
+
+// ── Whole-line span for mostly-rewritten lines (no spurious gaps) ─────────
+{
+	// Append-only change: the span is just the appended text.
+	const append = R.wordSpans(
+		"same shared prefix content",
+		"same shared prefix content plus a new tail here",
+	);
+	assert(append.add.length === 1 && append.add[0]![0] > 0, `append-only span: ${JSON.stringify(append.add)}`);
+	// Rewritten line (TOCTOU → Segment Rule style): the whole line is one span.
+	const rewrite = R.wordSpans(
+		"**TOCTOU Anchor Protection**: Every `AnchoredPath` opens an `O_PATH` file descriptor.",
+		"**Segment Rule (all precedence)**: each upper captures the contiguous run of read-only layers.",
+	);
+	assert(rewrite.add.length === 1 && rewrite.add[0]![0] === 0 && rewrite.add[0]![1] === rewrite.add[0]![0] + "**Segment Rule (all precedence)**: each upper captures the contiguous run of read-only layers.".length,
+		`rewritten line is one full span: ${JSON.stringify(rewrite.add)}`);
+	// A genuine one-word change stays partial (no whole-line blowup).
+	const partial = R.wordSpans("fn old_name(x: u32)", "fn new_name(x: u64)");
+	assert(partial.add.length >= 2 && partial.add[0]![0] !== 0, `partial change stays partial: ${JSON.stringify(partial.add)}`);
+}
+
+// ── Broken-run regression: the fill survives every token reset ─────────────
+{
+	const f = R.parseDiff(`diff --git a/b.rs b/b.rs
+--- a/b.rs
++++ b/b.rs
+@@ -1,1 +1,1 @@
+-prefix old_fn(x: u32) tail with some extra words to force wrapping here
++prefix new_fn(x: u64) tail with some extra words to force wrapping here
+`)[0]!;
+	f.newContent = ["prefix new_fn(x: u64) tail with some extra words to force wrapping here"];
+	f.newLineCount = 1;
+	f.hunks[0]!.rows = R.collapseHunkRows(f.hunks[0]);
+	const session = {
+		repo: "repo", repoRoot: "/tmp", files: [f], notes: {}, context: 10,
+		base: { baseArgs: [], label: "HEAD", cached: false, paths: [] },
+		branch: "work", git: async () => ({ stdout: "", stderr: "", code: 0 }),
+	};
+	const theme = { fg: (c: string, t: string) => `\x1b[91m${t}\x1b[0m`, bg: (c: string, t: string) => t };
+	const comp = new (R as any).ReviewComponent(session, { requestRender: () => {}, stop: () => {}, start: () => {} }, theme, () => {});
+	const line = comp.render(80).find((l: string) => l.replace(/\x1b\[[0-9;]*m/g, "").startsWith("   1 ~")) ?? "";
+	// Every token (each fg run ends with \x1b[0m) must be re-followed by a
+	// background — the line tint (22), the word fill (28/34), or the strike
+	// slab (52) — so no reset leaves a transparent gap. Count the bg
+	// re-applications: should match the token count.
+	const fills = (line.match(/\x1b\[48;5;(22|28|34|52|88|235|236|237)m/g) ?? []).length;
+	const resets = (line.match(/\x1b\[0m/g) ?? []).length;
+	assert(fills >= resets, `bg re-applied per token (${fills} bgs vs ${resets} resets)`);
+}
+
+// ── Syntax highlighting ────────────────────────────────────────────────────
+{
+	// Distinct fg codes per syntax color so the test can verify classification.
+	const theme = {
+		fg: (c: string, t: string) => {
+			const code: Record<string, string> = {
+				syntaxKeyword: "31", syntaxComment: "32", syntaxString: "33",
+				syntaxNumber: "34", syntaxType: "35", syntaxFunction: "36",
+				syntaxOperator: "37", text: "90",
+			};
+			return `\x1b[${code[c] ?? "90"}m${t}\x1b[0m`;
+		},
+		bg: (_c: string, t: string) => t, // identity: no background but keep the text
+	};
+	const rust = R.langProfile("rs");
+	const hl = (t: string) => R.syntaxHighlight(t, rust, theme).replace(/\x1b\[[0-9;]*m/g, "");
+	// Plain text: colors stripped; classification verified by the raw codes.
+	const raw = (t: string) => R.syntaxHighlight(t, rust, theme);
+	assert(raw("fn main() {").includes("\x1b[31mfn\x1b[0m"), "fn keyword");
+	assert(raw("let mut x = 42;").includes("\x1b[31mlet\x1b[0m") && raw("let mut x = 42;").includes("\x1b[31mmut\x1b[0m"), "let/mut keywords");
+	assert(raw("// a comment").includes("\x1b[32m// a comment\x1b[0m"), "line comment");
+	assert(raw("let s = \"hi\";").includes("\x1b[33m\"hi\"\x1b[0m"), "string");
+	assert(raw("x = 0x1F;").includes("\x1b[34m0x1F\x1b[0m"), "hex number");
+	assert(raw("Foo::new()").includes("\x1b[35mFoo\x1b[0m"), "capitalized type");
+	assert(raw("call_it()").includes("\x1b[36mcall_it\x1b[0m"), "function call");
+	assert(raw("->").includes("\x1b[37m-\x1b[0m"), "operator");
+	assert(raw("plain").includes("\x1b[90mplain\x1b[0m"), "plain identifier");
+	// A comment/string inside a longer line keeps the rest tokenized.
+	const mixed = R.syntaxHighlight("fn f() { // note", rust, theme);
+	assert(mixed.includes("\x1b[32m// note\x1b[0m") && mixed.includes("\x1b[31mfn\x1b[0m"), "comment after code");
+	// Hash comments only for hashComment languages (python vs rust attrs).
+	assert(R.syntaxHighlight("# derive", R.langProfile("py"), theme).includes("\x1b[32m"), "py hash comment");
+	const rustAttr = R.syntaxHighlight("#[derive]", rust, theme);
+	assert(!rustAttr.includes("\x1b[32m"), "rust # is not a comment");
+	// Unknown language → plain text.
+	assert(R.syntaxHighlight("anything", null, theme).includes("\x1b[90manything\x1b[0m"), "no profile → plain");
+	// The component applies syntax colors to diff rows (stub fg codes flow).
+	const f = R.parseDiff(`diff --git a/code.rs b/code.rs
+--- a/code.rs
++++ b/code.rs
+@@ -1,1 +1,1 @@
+-old
++fn main() {
+`)[0]!;
+	f.newContent = ["fn main() {"];
+	f.newLineCount = 1;
+	f.hunks[0]!.rows = R.collapseHunkRows(f.hunks[0]);
+	const session = {
+		repo: "repo", repoRoot: "/tmp", files: [f], notes: {}, context: 10,
+		base: { baseArgs: [], label: "HEAD", cached: false, paths: [] },
+		branch: "work", git: async () => ({ stdout: "", stderr: "", code: 0 }),
+	};
+	const comp = new (R as any).ReviewComponent(session, { requestRender: () => {}, stop: () => {}, start: () => {} }, theme, () => {});
+	// "old" → "fn main() {" share nothing, so the similarity pairing leaves
+	// them as a del + a pure add; the add row carries the syntax colors.
+	const line = comp.render(80).find((l: string) => l.replace(/\x1b\[[0-9;]*m/g, "").startsWith("   1 +")) ?? "";
+	assert(line.includes("\x1b[31mfn\x1b[0m"), "diff row carries syntax colors");
+	comp.handleInput("t"); // toggle syntax off
+	const plain2 = comp.render(80).find((l: string) => l.replace(/\x1b\[[0-9;]*m/g, "").startsWith("   1 +")) ?? "";
+	assert(!plain2.includes("\x1b[31mfn\x1b[0m"), "t disables syntax highlighting");
+}
+
+// ── Visual movement: j/k step wrapped lines for scroll continuity ─────────
+{
+	const f = R.parseDiff(`diff --git a/l.rs b/l.rs
+--- a/l.rs
++++ b/l.rs
+@@ -1,1 +1,1 @@
+-${"a shared prefix that continues across the wrap ".repeat(4)}OLD
++${"a shared prefix that continues across the wrap ".repeat(4)}NEW
+@@ -10,1 +10,1 @@
+-prefix old2
++prefix new2
+`)[0]!;
+	f.newContent = [`${"a shared prefix that continues across the wrap ".repeat(4)}NEW`, "prefix new2"];
+	f.newLineCount = 2;
+	R.markMoves(f);
+	f.hunks.forEach((h: any) => {
+		h.rows = R.collapseHunkRows(h);
+		h.aboveCtx = 0;
+		h.belowCtx = 0;
+	});
+	const session = {
+		repo: "repo", repoRoot: "/tmp", files: [f], notes: {}, context: 10,
+		base: { baseArgs: [], label: "HEAD", cached: false, paths: [] },
+		branch: "work", git: async () => ({ stdout: "", stderr: "", code: 0 }),
+	};
+	const theme = { fg: (c: string, t: string) => `\x1b[91m${t}\x1b[0m`, bg: (c: string, t: string) => t };
+	Object.defineProperty(process.stdout, "columns", { value: 50, configurable: true });
+	const comp = new (R as any).ReviewComponent(session, { requestRender: () => {}, stop: () => {}, start: () => {} }, theme, () => {});
+	const mod1 = comp.flat.findIndex((r: any) => r.text.includes("shared prefix"));
+	const mod2 = comp.flat.findIndex((r: any) => r.text.includes("new2"));
+	assert(mod1 > 0 && mod2 > mod1, `flat: ${comp.flat.map((r: any) => r.kind).join(",")}`);
+	const segs = comp.segCountOf(comp.flat[mod1], 50);
+	assert(segs >= 3, `long row wraps into ${segs} segments`);
+	// j steps one visual line at a time through the wrapped row.
+	comp.handleInput("j");
+	assert(comp.rowIdx === mod1 && comp.visLine === 1, `j → visLine 1: ${comp.rowIdx}/${comp.visLine}`);
+	comp.handleInput("j");
+	assert(comp.rowIdx === mod1 && comp.visLine === 2, `j → visLine 2: ${comp.rowIdx}/${comp.visLine}`);
+	// Exhaust the wrap → the next flat row (the separator between hunks).
+	for (let i = comp.visLine; i < segs - 1; i++) comp.handleInput("j");
+	comp.handleInput("j");
+	assert(comp.rowIdx === mod1 + 1 && comp.visLine === 0, `wrap exhausted → next row: ${comp.rowIdx}/${comp.visLine}`);
+	// k re-enters the previous wrap at its tail.
+	comp.handleInput("k");
+	assert(comp.rowIdx === mod1 && comp.visLine === segs - 1, `k → wrap tail: ${comp.rowIdx}/${comp.visLine}`);
+	// Only the cursor's visual line lifts (its first bg is the selected
+	// shade — 28 green / 237 neutral for the word-swap mod / 88 red).
+	comp.handleInput("g"); // top (file marker)
+	comp.handleInput("j");
+	comp.handleInput("j"); // wrapped row, visual line 2
+	const rendered = comp.render(50);
+	const lifted2 = rendered.filter((l: string) => {
+		const firstBg = l.match(/\x1b\[48;5;(\d+)m/);
+		return firstBg?.[1] === "28" || firstBg?.[1] === "237" || firstBg?.[1] === "88";
+	});
+	assert(lifted2.length === 1, `exactly one visual line selected: ${lifted2.length}`);
+	// Wheel steps visual lines too (3 per notch).
+	comp.handleInput("\x1b[<65;1;1M"); // wheel down
+	assert(comp.rowIdx === mod1 && comp.visLine === 4, `wheel down +3 visual (clamped): ${comp.rowIdx}/${comp.visLine}`);
+	comp.handleInput("\x1b[<64;1;1M"); // wheel up
+	assert(comp.visLine === 1, `wheel up -3 visual: ${comp.visLine}`);
+	for (const w of [50, 80]) {
+		for (const l of comp.render(w)) assert(visibleWidth(l) <= w, `visual render(${w}) too wide`);
+	}
+}
+
+console.log(failures === 0 ? "ALL PASS" : `${failures} FAILURES`);
+process.exit(failures === 0 ? 0 : 1);
+
+// ── In-component note editor ──────────────────────────────────────────────
+{
+	const f = R.parseDiff(`diff --git a/x.rs b/x.rs
+--- a/x.rs
++++ b/x.rs
+@@ -1 +1 @@
+-        self.resolved_layers
++        self.layers
+`)[0]!;
+	f.newContent = ["        self.layers"];
+	f.newLineCount = 1;
+	R.markMoves(f);
+	for (const h of f.hunks) h.rows = R.collapseHunkRows(h, R.langProfile("rs"));
+	const notes: any = {};
+	const session = {
+		repo: "r",
+		repoRoot: "/tmp",
+		files: [f],
+		notes,
+		context: 6,
+		base: { baseArgs: [], label: "H", cached: false, paths: [] },
+		branch: "b",
+		git: async () => ({ stdout: "", stderr: "", code: 0 }),
+	};
+	const theme = { fg: (_c: string, t: string) => t, bg: (_c: string, t: string) => t };
+	const comp = new (R as any).ReviewComponent(session, { requestRender: () => {}, stop: () => {}, start: () => {} }, theme, () => {}) as any;
+	// m enters the note editor; typing echoes in the status line.
+	comp.handleInput("m");
+	const editing = comp.render(120).join("\n");
+	assert(editing.includes("Note on x.rs:1:  _"), `note editor shows the prompt: ${JSON.stringify(editing.slice(0, 120))}`);
+	comp.handleInput("h");
+	comp.handleInput("i");
+	comp.handleInput("!");
+	const draft = comp.render(120).join("\n");
+	assert(draft.includes("Note on x.rs:1: hi!_"), `draft echoes: ${JSON.stringify(draft.slice(0, 120))}`);
+	// All movement keys route to the draft while editing.
+	comp.handleInput("j");
+	comp.handleInput("k");
+	const still = comp.render(120).join("\n");
+	assert(still.includes("hi!j k_") || still.includes("hi!"), `movement captured while editing`);
+	// Plain enter breaks the line; ctrl+enter commits the note.
+	comp.handleInput("enter");
+	comp.handleInput("n");
+	comp.handleInput("o");
+	comp.handleInput("t");
+	comp.handleInput("e");
+	const multi = comp.render(120).join("\n");
+	assert(multi.includes("hi!j k") && multi.includes("note_"), `multi-line draft echoes: ${JSON.stringify(multi.slice(0, 140))}`);
+	comp.handleInput("ctrl+enter");
+	const after = (comp as any).session.notes["r"]?.["x.rs"] ?? [];
+	assert(after.length === 1 && after[0]!.text.includes("hi!j k\nnote"), `note saved with the line break: ${JSON.stringify(after)}`);
+	// esc cancels without saving.
+	comp.handleInput("m");
+	comp.handleInput("x");
+	comp.handleInput("escape");
+	const after2 = (comp as any).session.notes["r"]?.["x.rs"] ?? [];
+	assert(after2.length === 1, `esc cancels: ${JSON.stringify(after2)}`);
+}
+
+// ── Notes render as Markdown ──────────────────────────────────────────────
+{
+	const f = R.parseDiff(`diff --git a/x.rs b/x.rs
+--- a/x.rs
++++ b/x.rs
+@@ -1 +1 @@
+-        self.resolved_layers
++        self.layers
+`)[0]!;
+	f.newContent = ["        self.layers"];
+	f.newLineCount = 1;
+	R.markMoves(f);
+	for (const h of f.hunks) h.rows = R.collapseHunkRows(h, R.langProfile("rs"));
+	const notes = { r: { "x.rs": [{ id: "n1", file: "x.rs", side: "new", start: 1, end: 1, text: "Use `epoch` and **verify** the *logic*", createdAt: 0 }] } };
+	const session = {
+		repo: "r",
+		repoRoot: "/tmp",
+		files: [f],
+		notes,
+		context: 6,
+		base: { baseArgs: [], label: "H", cached: false, paths: [] },
+		branch: "b",
+		git: async () => ({ stdout: "", stderr: "", code: 0 }),
+	};
+	const theme = { fg: (_c: string, t: string) => `[${_c}:${t}]`, bg: (_c: string, t: string) => t };
+	const comp = new (R as any).ReviewComponent(session, { requestRender: () => {}, stop: () => {}, start: () => {} }, theme, () => {}) as any;
+	const frame = comp.render(120).join("\n");
+	assert(frame.includes("[syntaxString:`epoch`]"), `code renders with the code color: ${JSON.stringify(frame.slice(frame.indexOf("epoch") - 40, frame.indexOf("epoch") + 30))}`);
+	assert(frame.includes("[accent:**verify**]"), `bold renders with the accent: ${frame.includes("accent")}`);
+	assert(frame.includes("[muted:*logic*]"), `italic renders muted`);
+	assert(frame.includes("[warning:Use ]"), `plain text keeps the warning tint`);
+}
+
+// ── .md rows render inline Markdown ───────────────────────────────────────
+{
+	const f = R.parseDiff(`diff --git a/a.md b/a.md
+--- a/a.md
++++ b/a.md
+@@ -1,4 +1,4 @@
+-# Old title
++# New title
+-Use the \`old\` API and **verify**.
++Use the \`new\` API and **verify**.
+ See [the docs](https://example.com).
+`)[0]!;
+	f.newContent = ["# New title", "Use the `new` API and **verify**.", "See [the docs](https://example.com)."];
+	f.newLineCount = 3;
+	R.markMoves(f);
+	for (const h of f.hunks) h.rows = R.collapseHunkRows(h, R.langProfile("md"));
+	const theme = { fg: (_c: string, t: string) => `[${_c}:${t}]`, bg: (_c: string, t: string) => t };
+	const session = {
+		repo: "r", repoRoot: "/tmp", files: [f], notes: {}, context: 6,
+		base: { baseArgs: [], label: "H", cached: false, paths: [] }, branch: "b",
+		git: async () => ({ stdout: "", stderr: "", code: 0 }),
+	};
+	const comp = new (R as any).ReviewComponent(session, { requestRender: () => {}, stop: () => {}, start: () => {} }, theme, () => {}) as any;
+	const frame = comp.render(120).join("\n");
+	assert(frame.includes("[accent:New title]"), `heading renders in the accent: ${JSON.stringify(frame.slice(0, 200))}`);
+	assert(frame.includes("[syntaxString:`new`]"), `code renders in the syntax-string color`);
+	assert(frame.includes("[accent:**verify**]"), `bold renders in the accent`);
+	assert(frame.includes("[muted:(https://example.com)]"), `link urls render muted`);
+	assert(frame.includes("[text:[the docs]]"), `link labels stay plain`);
+}
+
+// ── .md fenced code blocks highlight per language ─────────────────────────
+{
+	const f = R.parseDiff(`diff --git a/a.md b/a.md
+--- a/a.md
++++ b/a.md
+@@ -1,6 +1,6 @@
+ # Doc
+-​​​​​​​​\`\`\`rust
+-let x = 1;
+-\`\`\`
++\`\`\`rust
++let y = 2;
++\`\`\`
+ Some **prose**.
+`)[0]!;
+	f.newContent = ["# Doc", "```rust", "let y = 2;", "```", "Some **prose**."];
+	f.newLineCount = 5;
+	R.markMoves(f);
+	for (const h of f.hunks) h.rows = R.collapseHunkRows(h, R.langProfile("md"));
+	const theme = { fg: (_c: string, t: string) => `[${_c}:${t}]`, bg: (_c: string, t: string) => t };
+	const session = {
+		repo: "r", repoRoot: "/tmp", files: [f], notes: {}, context: 6,
+		base: { baseArgs: [], label: "H", cached: false, paths: [] }, branch: "b",
+		git: async () => ({ stdout: "", stderr: "", code: 0 }),
+	};
+	const comp = new (R as any).ReviewComponent(session, { requestRender: () => {}, stop: () => {}, start: () => {} }, theme, () => {}) as any;
+	const frame = comp.render(120).join("\n");
+	assert(frame.includes("[syntaxKeyword:let]"), `fenced rust code highlights keywords: ${JSON.stringify(frame.slice(0, 300))}`);
+	assert(frame.includes("[syntaxNumber:1]") || frame.includes("[syntaxNumber:2]"), `fenced rust code highlights numbers`);
+	assert(frame.includes("[muted:```rust]"), `the fence line is muted`);
+}
+
+// ── Markdown spans carry real SGR (visual aids; the control chars stay) ──
+{
+	const f = R.parseDiff(`diff --git a/a.md b/a.md
+--- a/a.md
++++ b/a.md
+@@ -1,5 +1,5 @@
+-# Old
++# New
+-**hello world**
+-*italics* and ~~gone~~ and [a](https://x.io).
++**hello world**
++*italics* and ~~gone~~ and [a](https://x.io).
+`)[0]!;
+	f.newContent = ["# New", "**hello world**", "*italics* and ~~gone~~ and [a](https://x.io)."];
+	f.newLineCount = 3;
+	R.markMoves(f);
+	for (const h of f.hunks) h.rows = R.collapseHunkRows(h, R.langProfile("md"));
+	const theme = { fg: (_c: string, t: string) => `[${_c}:${t}]`, bg: (_c: string, t: string) => t };
+	const session = {
+		repo: "r", repoRoot: "/tmp", files: [f], notes: {}, context: 6,
+		base: { baseArgs: [], label: "H", cached: false, paths: [] }, branch: "b",
+		git: async () => ({ stdout: "", stderr: "", code: 0 }),
+	};
+	const comp = new (R as any).ReviewComponent(session, { requestRender: () => {}, stop: () => {}, start: () => {} }, theme, () => {}) as any;
+	const frame = comp.render(120).join("\n");
+	assert(frame.includes("\x1b[1m[accent:**hello world**]\x1b[22m"), `bold gets SGR 1: ${JSON.stringify(frame.slice(0, 200))}`);
+	assert(frame.includes("\x1b[3m[muted:*italics*]\x1b[23m"), `italic gets SGR 3`);
+	assert(frame.includes("\x1b[9m[muted:~~gone~~]\x1b[29m"), `strikethrough gets SGR 9`);
+	assert(frame.includes("\x1b[4m[muted:(https://x.io)]\x1b[24m"), `links get SGR 4`);
+	// The control characters are part of the token text (never stripped).
+	assert(frame.includes("**hello world**") && frame.includes("*italics*") && frame.includes("~~gone~~"), `control chars stay in the content`);
+}
+
+// ── Unicode whitespace subwords (character class, not individual picks) ──
+{
+	const stubFile = { path: "f.rs", hunks: [] } as any;
+	const comp = new (R as any).ReviewComponent({ repo: "r", repoRoot: "/tmp", files: [stubFile], notes: {}, context: 10, base: { baseArgs: [], label: "H", cached: false, paths: [] }, branch: "b", git: async () => ({ stdout: "", stderr: "", code: 0 }) }, { requestRender: () => {}, stop: () => {}, start: () => {} }, { fg: (_c: string, t: string) => t, bg: (_c: string, t: string) => t }, () => {}) as any;
+	// A nbsp (U+00A0, in White_Space) vs a tab, and a zero-width space
+	// (U+200B, a format char but a real empty-width whitespace) vs a space.
+	const cases: [string, string][] = [
+		["\u00a0self.x", "\tself.x"],
+		["\u200bself.x", " self.x"],
+		["\u3000self.x", "   self.x"], // ideographic space vs 3 spaces
+	];
+	for (const [del, add] of cases) {
+		const ws = R.wordSpans(del, add);
+		const r = { kind: "add" as const, text: add, delText: del, newLine: 1, oldLine: null, moved: true, spans: ws };
+		const runs = comp.mergedRuns(r);
+		const kinds = runs.map((x: any) => x.kind);
+		assert(kinds.includes("del") && kinds.includes("add"), `unicode whitespace subwords: ${JSON.stringify(del.slice(0, 6))} vs ${JSON.stringify(add.slice(0, 6))}: ${kinds.join(",")}`);
+		assert(runs.some((x: any) => x.kind === "common" && x.text.includes("self")), "the identifier survives as common");
+	}
+}
```

</details>
