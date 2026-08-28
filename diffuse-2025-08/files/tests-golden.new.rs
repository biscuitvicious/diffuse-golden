//! The golden acceptance — TWO legs over the frozen corpus
//! (`tests/golden/mirage-2025-08.json`), both walking the wire-contract
//! output (PLAN.md §2) and asserting its invariants:
//!
//!   1. **lib leg** — embed the engine, run the full pipeline directly.
//!   2. **bin leg** — spawn the built `diffuse` binary, feed it the same
//!      input, decode its token-stream JSON, run the SAME walk.
//!
//! Both legs must match byte-for-byte — the bin leg pins the wire contract
//! to the engine (a schema change breaks the bin leg even if the engine's
//! semantics are unchanged).
//!
//! The walk asserts the contract is self-consistent over the real corpus:
//! the row-kind/line-number rules, the spans in bounds, the runs
//! concatenating to the display text, the header counts matching a walk of
//! the rows (incl. the mods' absorbed tails), and the two legs'
//! byte-identical canonical JSON.
//!
//! The RENDERED golden (the TUI's colored scrolldown) is walked by the
//! extension's `test/golden.test.ts` — it needs the renderer, which stays
//! in TS. This test proves the engine + the contract; the extension proves
//! the render; they meet at Phase 4's equivalence gate
//! (`REVIEW_BACKEND=rust` renders the byte-identical golden).

use diffuse::bin_pipeline::{OutputRow, PipelineOutput, run_pipeline};
use diffuse::lcs::char_len;
use diffuse::merge::display_text;
use diffuse::parse::{Row, RowKind};
use serde::Deserialize;
use std::collections::HashMap;
use std::process::Command;
use std::sync::OnceLock;

const FIXTURE: &str = concat!(
    env!("CARGO_MANIFEST_DIR"),
    "/tests/golden/mirage-2025-08.json"
);

#[derive(Deserialize, serde::Serialize)]
struct Fixture {
    diff: String,
    contents: HashMap<String, String>,
}

fn load_fixture() -> Fixture {
    let raw = std::fs::read_to_string(FIXTURE).expect("the frozen fixture");
    serde_json::from_str(&raw).expect("fixture JSON")
}

/// Reconstruct a parse::Row from the wire row so the engine's own
/// `display_text` can be the run-concatenation oracle. The wire kinds are
/// validated by the walk before this is called.
fn to_parse_row(r: &OutputRow) -> Row {
    let kind = match r.kind.as_str() {
        "add" => RowKind::Add,
        "del" => RowKind::Del,
        "mod" => RowKind::Mod,
        _ => RowKind::Add, // unreachable — the walk flags invalid kinds
    };
    Row {
        kind,
        text: r.text.clone(),
        new_line: r.new_line,
        old_line: r.old_line,
        spans: Some(r.spans.clone()),
        moved: r.moved,
        del_text: r.del_text.clone(),
        tail: Vec::new(),
    }
}

/// The walk: every invariant over the whole corpus. A failure increments
/// `failures` and prints the exact row; the caller asserts zero at the end.
fn walk_and_assert(out: &PipelineOutput) {
    let mut failures = 0usize;
    macro_rules! check {
        ($cond:expr, $($arg:tt)*) => {
            if !($cond) {
                failures += 1;
                eprintln!("FAIL: {}", format_args!($($arg)*));
            }
        };
    }
    for f in &out.files {
        check!(!f.path.is_empty(), "a file has an empty path");
        // The header counts must equal a re-walk of the rows + their tails
        // (moves are neither added nor removed; mods are one row; a mod's
        // absorbed tail lines count as adds/moves).
        let mut adds = 0usize;
        let mut dels = 0usize;
        let mut mods = 0usize;
        let mut moved = 0usize;
        for h in &f.hunks {
            for r in &h.rows {
                match r.kind.as_str() {
                    "add" if r.moved => moved += 1,
                    "add" => adds += 1,
                    "del" => dels += 1,
                    "mod" => mods += 1,
                    other => check!(false, "{}: invalid row kind {other:?}", f.path),
                }
                // The line-number rules per kind.
                match r.kind.as_str() {
                    "add" => check!(
                        r.new_line.is_some() && r.old_line.is_none(),
                        "{}: add row has newLine {:?} and oldLine {:?}",
                        f.path,
                        r.new_line,
                        r.old_line
                    ),
                    "del" => check!(
                        r.old_line.is_some() && r.new_line.is_none(),
                        "{}: del row has newLine {:?} and oldLine {:?}",
                        f.path,
                        r.new_line,
                        r.old_line
                    ),
                    "mod" => {
                        check!(
                            r.new_line.is_some() && r.old_line.is_some(),
                            "{}: mod row has newLine {:?} and oldLine {:?}",
                            f.path,
                            r.new_line,
                            r.old_line
                        );
                        check!(r.del_text.is_some(), "{}: mod row carries delText", f.path);
                    }
                    _ => {}
                }
                // Spans in bounds (char offsets into their own text).
                let text_chars = char_len(&r.text);
                for &(s, e) in &r.spans.add {
                    check!(
                        s <= e && e <= text_chars,
                        "{}: add span {s}..{e} beyond text len {text_chars}",
                        f.path
                    );
                }
                if let Some(dt) = &r.del_text {
                    let del_chars = char_len(dt);
                    for &(s, e) in &r.spans.del {
                        check!(
                            s <= e && e <= del_chars,
                            "{}: del span {s}..{e} beyond delText len {del_chars}",
                            f.path
                        );
                    }
                } else {
                    check!(
                        r.spans.del.is_empty(),
                        "{}: del spans without delText",
                        f.path
                    );
                }
                // The runs concatenate to the display text; del runs carry
                // no color (the strike is the renderer's), common/add do.
                let concat: String = r.runs.iter().map(|x| x.text.as_str()).collect();
                let expected = display_text(&to_parse_row(r));
                check!(
                    concat == expected,
                    "{}: runs concatenate to the display text ({} chars vs {})",
                    f.path,
                    concat.chars().count(),
                    expected.chars().count()
                );
                for run in &r.runs {
                    match run.kind.as_str() {
                        "del" => check!(
                            run.color.is_none(),
                            "{}: a del run carries no color",
                            f.path
                        ),
                        "common" | "add" => check!(
                            run.color.is_some(),
                            "{}: a {} run carries a semantic color",
                            f.path,
                            run.kind
                        ),
                        other => check!(false, "{}: invalid run kind {other:?}", f.path),
                    }
                }
                for t in &r.tail {
                    if t.moved {
                        moved += 1;
                    } else {
                        adds += 1;
                    }
                }
            }
        }
        check!(
            f.counts.adds == adds
                && f.counts.dels == dels
                && f.counts.mods == mods
                && f.counts.moved == moved,
            "{}: header counts {:?} != walked adds {adds} dels {dels} mods {mods} moved {moved}",
            f.path,
            f.counts
        );
    }
    assert_eq!(
        failures, 0,
        "{failures} golden-walk failure(s) — see the FAIL lines above"
    );
}

/// The lib leg's canonical output, computed once and shared with the bin
/// leg (test ordering is not guaranteed, so the lib walk lives here too).
static LIB_CANONICAL: OnceLock<String> = OnceLock::new();

fn lib_canonical() -> &'static str {
    LIB_CANONICAL.get_or_init(|| {
        let fixture = load_fixture();
        let output = run_pipeline(&fixture.diff, &fixture.contents);
        walk_and_assert(&output);
        serde_json::to_string(&output).expect("canonical JSON")
    })
}

#[test]
fn lib_leg_golden_walk() {
    // Embed the engine, run the full pipeline over the frozen corpus, walk
    // the wire-contract output (invariants + canonical JSON).
    let _ = lib_canonical();
}

#[test]
fn bin_leg_golden_walk() {
    // Spawn the built binary, feed it the same fixture, decode its
    // token-stream JSON, run the SAME walk — and assert the two legs are
    // byte-identical (the wire contract is pinned to the engine).
    let fixture = load_fixture();
    let input = serde_json::to_string(&fixture).expect("fixture JSON");
    let mut child = Command::new(env!("CARGO_BIN_EXE_diffuse"))
        .stdin(std::process::Stdio::piped())
        .stdout(std::process::Stdio::piped())
        .spawn()
        .expect("spawn the diffuse binary");
    {
        use std::io::Write;
        child
            .stdin
            .take()
            .expect("stdin")
            .write_all(input.as_bytes())
            .expect("write the fixture");
    }
    let out = child.wait_with_output().expect("wait for the bin");
    assert!(
        out.status.success(),
        "the bin exited non-zero: {}",
        String::from_utf8_lossy(&out.stderr)
    );
    let decoded: PipelineOutput =
        serde_json::from_slice(&out.stdout).expect("decode the bin's token-stream JSON");
    walk_and_assert(&decoded);
    let canonical = serde_json::to_string(&decoded).expect("canonical JSON");
    assert_eq!(
        canonical,
        lib_canonical(),
        "lib leg and bin leg must be byte-identical — a wire-contract change broke the bin leg"
    );
}
