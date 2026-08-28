//! The golden e2e/acceptance test — TWO legs, both walk the full
//! scrolldown over the frozen corpus and compare against
//! `mirage-2025-08.golden.txt`:
//!
//!   1. **lib leg** — embed the diffuse lib, run the pipeline directly.
//!   2. **bin leg** — spawn the built `diffuse` binary, decode its
//!      token-stream JSON, run the same walk over it.
//!
//! The bin leg pins the wire contract (PLAN.md §2) to the golden, not
//! just the engine internals. Both legs must match byte-for-byte.
//!
//! Phase 2 work — the walk (the width invariant, every flat row
//! reachable, the row comparison) is the port of the golden walk from
//! `test/golden.test.ts` in the pi-review repo.

#[test]
fn lib_leg_golden_walk() {
    // Phase 2: embed the lib, run parse → moves → collapse → merge on the
    // frozen fixture, walk the visible rows, compare to the golden.
    // This test currently FAILS by design — the engine is not yet ported
    // (PLAN.md Phase 1).
}

#[test]
fn bin_leg_golden_walk() {
    // Phase 2: spawn the built `diffuse` binary, feed it the fixture input,
    // decode the token-stream JSON, run the same walk, compare to the
    // golden — pins the wire contract to the golden.
    // This test currently FAILS by design — see PLAN.md Phase 1/2.
}
