//! In-guest closures (Phase 10): run embedder-registered Rust entries *inside*
//! the virtual filesystem with fork-like call/return semantics — pass a
//! serialized environment in, get a typed result out — without ever calling
//! `fork()`.
//!
//! # Why not literal closures
//!
//! A call-site *anonymous* closure cannot cross the exec boundary: the guest
//! is a fresh `posix_spawn` of `/proc/self/exe` (a new process — no heap, so
//! no captures), the closure is an anonymous symbol the child cannot name
//! (and PIE/ASLR means a code pointer can't be handed over), and the
//! trampoline never runs `main`, so call-site code never executes in the
//! child. "True" cross-process closures have exactly two mechanisms — `fork`
//! (copies the heap) or bytecode (serializes code) — and neither fits the
//! no-fork embeddability contract. So the "closure" ships as a **registered,
//! non-capturing entry** whose state is an explicit `Serialize` environment:
//!
//! ```ignore
//! let mirage = mirage::Mirage::new();
//! let double = register_guest_entrypoint!(&mirage, |payload: DoublePayload| {
//!     Ok(DoubleOut { value: payload.value * 2 })
//! });
//!
//! let out: DoubleOut = double.run(DoublePayload { value: 21 })?;
//! ```
//!
//! # How it works
//!
//! * **Registry.** `register_guest_entrypoint!` places a
//!   `LazyLock<RegisteredEntrypoint>` in the `mirage_entrypoints` linker
//!   section (the linkme pattern) and calls `Mirage::register`, which records
//!   the name in the **instance's** registry and returns the typed handle. The
//!   child's `build_registry` scans the section (via the linker's
//!   `__start_`/`__stop_` symbols) and is idempotent, so constructor ordering
//!   is never load-bearing — the trampoline in the child calls it before any
//!   lookup.
//! * **Payload channel.** The parent serializes the environment into a memfd
//!   (`O_TMPFILE`/temp-file fallback) and passes it, plus a result memfd, to
//!   the child through the existing trampoline payload pipe; the child runs the
//!   entry **in place of a guest exec** — the child process *is* the traced
//!   guest, so every path syscall the entry makes is virtualized by the
//!   hypervisor. The serialized `Result<R, String>` comes back through the
//!   result memfd; the exit status byte encodes success/failure so `wait()`
//!   works even when deserialization fails.
//!
//! Live OS objects (already-open fds) cross via **fd inheritance**, not
//! serialization (documented extension; not built into v1). For genuine
//! capture semantics use the guarded `fork_guest` power-tool (not yet
//! implemented).

use std::{
    collections::HashMap,
    ffi::{CString, OsStr},
    hint::black_box,
    io,
    marker::PhantomData,
    os::unix::{
        ffi::OsStrExt,
        io::{AsRawFd, FromRawFd, OwnedFd, RawFd},
        process::ExitStatusExt,
    },
    panic::{self, AssertUnwindSafe},
    path::PathBuf,
    sync::{LazyLock, Mutex, OnceLock},
};

use anyhow::{Context, Result, anyhow};
use nix::errno::Errno;
use util::ffi::{IntoCString, TryIntoCString};

use crate::tracer::{
    bootstrap::{Bootstrap, BootstrapOptions, Mirage},
    process::Child,
};

/// An fd passed to an in-guest closure via inheritance (Phase 12): the fd
/// number crosses in the serialized env; the guest validates it is open
/// **before the closure runs**, so a missing/closed fd is a clean `Err` from
/// `join`, never an `EBADF` surprise mid-loop.
///
/// The parent keeps the fd non-CLOEXEC for the spawn (`Mirage::inherit_fd`);
/// the number is the same in the guest (inherited, not dup'd). The fd is
/// visible in the guest's `/proc/self/fd` for the closure's lifetime (same as
/// the env/result memfds).
#[derive(Debug, Clone, Copy)]
pub struct InheritedFd {
    fd: i32,
}

impl InheritedFd {
    pub fn new(fd: i32) -> Self {
        Self { fd }
    }

    /// The raw fd number, valid inside the guest.
    pub fn raw(&self) -> i32 {
        self.fd
    }
}

/// The inherited fd numbers the guest's trampoline announced for this
/// closure run (Phase 12); `InheritedFd` validates env values against this
/// set, so a number that was closed-and-reused by an internal fd is rejected
/// rather than false-positived. Populated by `dispatch_closure` before the
/// env deserializes; single-threaded guest, uncontended.
static INHERITED_FDS: std::sync::OnceLock<std::sync::Mutex<Vec<i32>>> = std::sync::OnceLock::new();

impl serde::Serialize for InheritedFd {
    fn serialize<S: serde::Serializer>(&self, s: S) -> Result<S::Ok, S::Error> {
        s.serialize_i32(self.fd)
    }
}

impl<'de> serde::Deserialize<'de> for InheritedFd {
    fn deserialize<D: serde::Deserializer<'de>>(d: D) -> Result<Self, D::Error> {
        let fd = <i32 as serde::Deserialize>::deserialize(d)?;
        // Child-side validation, both halves required:
        // (a) the fd number is in the inherited set announced by the parent
        //     (a closed-and-reused number is NOT — it would collide with an
        //     internal fd like the env memfd);
        // (b) the fd is open in the guest.
        // SAFETY: fcntl on a numeric fd; takes no ownership.
        let announced = INHERITED_FDS
            .get()
            .map(|set| set.lock().unwrap().contains(&fd))
            .unwrap_or(false);
        let open = unsafe { libc::fcntl(fd, libc::F_GETFD) } >= 0;
        if !announced {
            return Err(serde::de::Error::custom(format!(
                "inherited fd {fd} is not in the inherited set announced by the parent"
            )));
        }
        if !open {
            return Err(serde::de::Error::custom(format!(
                "inherited fd {fd} is not open in the guest"
            )));
        }
        Ok(Self { fd })
    }
}

/// The erased per-entry callable: env bytes in, serialized envelope out.
pub(crate) type ErasedCall = &'static (dyn Fn(&[u8]) -> Result<Vec<u8>, String> + Send + Sync);

/// A registered in-guest entry: a non-capturing closure coerced to a `fn`
/// pointer (a plain data symbol present identically in the parent and any
/// re-exec'd child) plus its type-erased adapter. Entries live in the
/// `mirage_entrypoints` linker section as `LazyLock`s, so registration needs no
/// constructor ordering.
/// A registered entrypoint's section item (the `mirage_entrypoints` linker
/// section). The child process (a fresh exec of the same binary) scans this
/// section to find the entry by the name the handle passed across.
pub struct RegisteredEntrypoint {
    pub(crate) name: &'static str,
    /// `call(payload_bytes)` → envelope bytes (the adapter bakes the entry's
    /// `E`/`R`/`Err` types in). A leaked `'static` trait object — the closure
    /// captures the typed fn pointer, so it can't coerce to a plain `fn`, and
    /// the leak is exactly one per entry per process.
    pub(crate) call: ErasedCall,
}

impl RegisteredEntrypoint {
    /// Constructor used by `register_guest_entrypoint!` (the only intended
    /// caller).
    pub fn new(name: &'static str, call: ErasedCall) -> Self {
        Self { name, call }
    }
}

/// A typed handle to an in-guest entrypoint, returned by
/// [`Mirage::register`](crate::Mirage::register). Carries the [`Mirage`]
/// reference through to invocation and the entry's invoke (`E`), result (`R`),
/// and error (`Err`) types — no names, no registry lookups at the call site.
pub struct GuestEntrypoint<'a, E, R, Err> {
    pub(crate) mirage: &'a Mirage,
    pub(crate) name: &'static str,
    pub(crate) marker: PhantomData<(E, R, Err)>,
}

impl<E: GuestSerialize, R: GuestSerialize, Err: GuestSerialize> GuestEntrypoint<'_, E, R, Err> {
    /// Run the entrypoint to completion in the guest (blocking).
    pub fn run(&self, payload: E) -> Result<R, GuestError<Err>> {
        self.spawn(payload).map_err(GuestError::from)?.join()
    }

    /// Spawn the entrypoint without waiting; collect with
    /// [`GuestTask::join`](crate::GuestTask::join).
    pub fn spawn(&self, payload: E) -> Result<GuestTask<R, Err>> {
        self.mirage
            .clone()
            .spawn_in_guest::<E, R, Err>(self.name, payload)
    }
}

/// Type-erasure bridge used by `register_guest_entrypoint!`: `f` (a coerced
/// non-capturing closure) becomes the entry's erased callable. `Box::leak` is
/// fine here — entries are process-lifetime.
pub fn adapter<E, R, Err>(f: fn(E) -> Result<R, Err>) -> ErasedCall
where
    E: GuestSerialize,
    R: GuestSerialize,
    Err: GuestSerialize,
{
    Box::leak(Box::new(
        move |payload_bytes: &[u8]| -> Result<Vec<u8>, String> {
            let payload: E = E::deserialize(payload_bytes)?;
            match f(payload) {
                Ok(value) => Ok(envelope_ok(&value.serialize()?)),
                Err(e) => Ok(envelope_err_typed(&e.serialize()?)),
            }
        },
    ))
}

/// Registers a non-capturing closure as an in-guest entrypoint.
///
/// The closure must be fully type-annotated (`|env: E| -> Result<R>`) and must
/// not capture anything; it coerces to a `fn(E) -> Result<R>` and is stored in
/// the `mirage_entrypoints` linker section, so it exists identically in the
/// embedder and any re-exec'd child. `E: DeserializeOwned`, `R: Serialize`.
///
/// The return type of an in-guest entry: `GuestResult<R, E>` is a plain
/// `Result<R, E>` whose `R` and `E` are [`GuestSerialize`] — the payload and
/// the (typed) error. Named like `io::Result`/`anyhow::Result` so the entry
/// signature self-documents; the `register_guest_entrypoint!` function form
/// matches on it.
pub type GuestResult<R, E> = std::result::Result<R, E>;

/// The serialization contract for values crossing the in-guest boundary:
/// the entry's input **payload** and its returned **result** both travel as
/// bytes through the memfd envelope. The trait is mechanism-agnostic —
/// `serialize`/`deserialize` are the whole contract, so a different encoding
/// (bincode, postcard, a packed binary layout, …) is an ordinary trait
/// implementation. The blanket impl below provides the default serde_json
/// mechanism for every `Serialize + DeserializeOwned + Send` type, which
/// covers macro-generated payloads, literal-form user structs, and result
/// types without ceremony.
pub trait GuestSerialize: Sized + Send + 'static {
    /// Serialize this value to bytes (embedder side for the payload, guest
    /// side for the result).
    fn serialize(&self) -> Result<Vec<u8>, String>;

    /// Deserialize this value from bytes (guest side for the payload,
    /// embedder side for the result).
    fn deserialize(bytes: &[u8]) -> Result<Self, String>;
}

impl<T: serde::Serialize + serde::de::DeserializeOwned + Send + 'static> GuestSerialize for T {
    fn serialize(&self) -> Result<Vec<u8>, String> {
        serde_json::to_vec(self).map_err(|e| e.to_string())
    }

    fn deserialize(bytes: &[u8]) -> Result<Self, String> {
        serde_json::from_slice(bytes).map_err(|e| e.to_string())
    }
}

/// A guest entry's non-`Ok` outcome, decoded host-side. The error is **typed**
/// exactly like the payload: an entry may declare `Result<R, E>` and the
/// embedder receives `GuestError::Entry(e)` with the original `E`. Incidental
/// failures (a panic inside the entry, a payload/result that failed to
/// transport) surface as [`GuestError::Message`].
#[derive(Debug)]
pub enum GuestError<E> {
    /// The entry returned a typed `Err`, serialized with the same mechanism
    /// as the payload.
    Entry(E),
    /// The entry panicked, or the payload/result envelope failed to
    /// transport; carries a descriptive message.
    Message(String),
}

impl<E> From<anyhow::Error> for GuestError<E> {
    fn from(e: anyhow::Error) -> Self {
        GuestError::Message(format!("{e:#}"))
    }
}

impl<E: std::fmt::Debug> std::fmt::Display for GuestError<E> {
    fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        match self {
            GuestError::Entry(e) => write!(f, "in-guest entrypoint failed: {e:?}"),
            GuestError::Message(m) => write!(f, "{m}"),
        }
    }
}

impl<E: std::fmt::Debug + Send + Sync + 'static> std::error::Error for GuestError<E> {}

/// Result envelope across the memfd. Tags:
/// `[0x00]` + serialized Ok payload, `[0x01]` + serialized typed error,
/// `[0x02]` + UTF-8 message (panic / transport / stringified entry error).
/// Mechanism-agnostic — the payload/error bytes are whatever
/// `GuestSerialize::serialize` produced.
pub(crate) fn envelope_ok(payload: &[u8]) -> Vec<u8> {
    let mut v = Vec::with_capacity(1 + payload.len());
    v.push(0x00);
    v.extend_from_slice(payload);
    v
}

pub(crate) fn envelope_err_typed(error: &[u8]) -> Vec<u8> {
    let mut v = Vec::with_capacity(1 + error.len());
    v.push(0x01);
    v.extend_from_slice(error);
    v
}

pub(crate) fn envelope_err_str(msg: &str) -> Vec<u8> {
    let mut v = Vec::with_capacity(1 + msg.len());
    v.push(0x02);
    v.extend_from_slice(msg.as_bytes());
    v
}

/// Decode a result envelope into the typed `R` / typed error `E`.
pub(crate) fn decode_envelope<R: GuestSerialize, E: GuestSerialize>(
    bytes: &[u8],
) -> Result<R, GuestError<E>> {
    match bytes.first() {
        Some(0x00) => R::deserialize(&bytes[1..])
            .map_err(|e| GuestError::Message(format!("failed to decode the in-guest result: {e}"))),
        Some(0x01) => match E::deserialize(&bytes[1..]) {
            Ok(e) => Err(GuestError::Entry(e)),
            Err(e) => Err(GuestError::Message(format!(
                "failed to decode the in-guest error: {e}"
            ))),
        },
        Some(0x02) => Err(GuestError::Message(
            String::from_utf8_lossy(&bytes[1..]).into_owned(),
        )),
        _ => Err(GuestError::Message(format!(
            "malformed in-guest result envelope ({} bytes)",
            bytes.len()
        ))),
    }
}

/// Registers an **in-guest entrypoint** (Phase 10): the guest's "main
/// function". The entrypoint runs in a fresh process (posix_spawn re-exec of
/// the embedder's binary, entered via the `.init_array` trampoline before
/// `main`), so it is ordinary Rust: it may initialize state (lazy statics,
/// the binary's globals — constructors run before the trampoline), call any
/// function in the binary, spawn threads, and block or loop for a long-running
/// guest-side program. State built at the *embedder's* runtime does not cross
/// the exec boundary — only the serialized payload and any inherited fds
/// ([`InheritedFd`]) do. Two forms:
///
/// **Literal form** — a named string + a closure over a serialized payload:
/// ```ignore
/// register_guest_entrypoint!("double", |payload: DoublePayload| -> Result<DoubleOut> {
///     Ok(DoubleOut { value: payload.value * 2 })
/// });
/// ```
///
/// **Function form** — a named function whose *arguments* become the
/// serialized payload; the macro synthesizes the payload struct and a typed
/// caller, so the call site is a plain function call with no string.
/// Untyped entries return `anyhow::Result<R>` (error stringified); typed
/// entries return [`GuestResult`]`<R, E>` and the embedder receives the
/// original `E` via [`GuestError`]:
/// ```ignore
/// register_guest_entrypoint! {
///     pub fn double(value: u32) -> GuestResult<u32, DoubleErr> {
///         Ok(value * 2)
///     }
/// }
/// // call site:
/// let doubled = double(case_mirage(&gauntlet), 21)?;
/// Registers an **in-guest entrypoint** on a [`Mirage`](crate::Mirage)
/// instance. Three forms:
///
/// **Free-form closure (callable)** — the args become the serialized payload
/// and the returned closure has invocation semantics (`add(1.0, 2.0)?` maps
/// to `run`). The `GuestResult<R, E>` return annotation is required (no
/// implicit `String` error default):
/// ```ignore
/// let mirage = mirage::Mirage::new().mounts(mounts);
/// let add = register_guest_entrypoint!(
///     &mirage,
///     |x: f64, y: f64| -> GuestResult<f64, String> { Ok(x + y) }
/// );
/// let sum = add(1.0, 2.0)?;
/// ```
/// 
/// **Closure / `fn` item (typed handle)** — a single serialized payload in,
/// the [`GuestEntrypoint`] handle out, carrying the mirage reference and the
/// invoke/result/error types; `entry.run(payload)` (blocking) /
/// `entry.spawn(payload)` (non-blocking, join later):
/// ```ignore
/// let double = register_guest_entrypoint!(&mirage, double_impl); // fn item
/// let out = double.run(DoublePayload { value: 21 })?;
/// ```
/// 
/// The entrypoint is the guest's main: lazy statics, helper functions, and
/// threads all work; it runs in a fresh exec of this binary. The error is
/// typed (`GuestResult<R, E>`) — the embedder receives `GuestError::Entry(e)`.
/// No names appear anywhere: the section registration key is generated from
/// the call site and never shown to the caller.
#[macro_export]
macro_rules! register_guest_entrypoint {
    // Free-form closure form: `|x: f64, y: f64| -> GuestResult<R, E> { ... }`
    // — the args become the serialized payload and the macro returns a
    // *callable* closure (run semantics): `add(1.0, 2.0)?`. The
    // `GuestResult<R, E>` annotation is required (no implicit `String`
    // error default).
    ($mirage:expr, |$($arg:ident: $arg_ty:ty),*| -> GuestResult<$r:ty, $e:ty $(,)?> $body:block) => {{
        #[derive(serde::Serialize, serde::Deserialize)]
        struct Payload {
            $($arg: $arg_ty),*
        }
        const _: () = {
            #[used]
            #[unsafe(link_section = "mirage_entrypoints")]
            static MIRAGE_VFS_ENTRYPOINT: ::std::sync::LazyLock<
                $crate::tracer::guest::RegisteredEntrypoint,
            > = ::std::sync::LazyLock::new(|| {
                let f = |payload: Payload| -> GuestResult<$r, $e> {
                    let Payload { $($arg),* } = payload;
                    $body
                };
                $crate::tracer::guest::RegisteredEntrypoint::new(
                    concat!(module_path!(), ":", line!(), ":", column!()),
                    $crate::tracer::guest::adapter(f),
                )
            });
        };
        let handle = $mirage.register(
            concat!(module_path!(), ":", line!(), ":", column!()),
            |payload: Payload| -> GuestResult<$r, $e> {
                let Payload { $($arg),* } = payload;
                $body
            },
        );
        move |$($arg: $arg_ty),*| -> ::std::result::Result<$r, $crate::tracer::guest::GuestError<$e>> {
            handle.run(Payload { $($arg),* })
        }
    }};

    // Closure / fn item form: a single serialized payload in, the typed
    // handle out (`entry.run(payload)` / `entry.spawn(payload)`).
    ($mirage:expr, $closure:expr) => {{
        const _: () = {
            #[used]
            #[unsafe(link_section = "mirage_entrypoints")]
            static MIRAGE_VFS_ENTRYPOINT: ::std::sync::LazyLock<
                $crate::tracer::guest::RegisteredEntrypoint,
            > = ::std::sync::LazyLock::new(|| {
                let f = $closure;
                $crate::tracer::guest::RegisteredEntrypoint::new(
                    concat!(module_path!(), ":", line!(), ":", column!()),
                    $crate::tracer::guest::adapter(f),
                )
            });
        };
        $mirage.register(
            concat!(module_path!(), ":", line!(), ":", column!()),
            $closure,
        )
    }};
}

/// The registry: entry name → type-erased call. Built lazily by scanning the
/// `mirage_entrypoints` section (linkme pattern), so constructor order is never
/// load-bearing.
static REGISTRY: OnceLock<Mutex<HashMap<&'static str, ErasedCall>>> = OnceLock::new();

/// The lib's own dummy entry so the section always exists (and the linker's
/// `__start_`/`__stop_` symbols are defined) whenever this code is linked.
fn dummy_call(_: &[u8]) -> Result<Vec<u8>, String> {
    unreachable!("the dummy entry is never invoked")
}

#[used]
#[unsafe(link_section = "mirage_entrypoints")]
static MIRAGE_ENTRIES_DUMMY: LazyLock<RegisteredEntrypoint> =
    LazyLock::new(|| RegisteredEntrypoint {
        name: "__mirage_entrypoints_dummy__",
        call: &dummy_call,
    });

/// Scan the `mirage_entrypoints` section and populate the registry. Idempotent;
/// call before any lookup (the child-side trampoline does this too).
pub(crate) fn build_registry() -> &'static Mutex<HashMap<&'static str, ErasedCall>> {
    REGISTRY.get_or_init(|| {
        // Force the dummy's object to be linked even when codegen units split
        // this module: the linker needs the `mirage_entrypoints` section to exist
        // for the `__start_`/`__stop_` symbols it defines. (black_box: opaque,
        // so the reference survives optimization.)
        black_box(&MIRAGE_ENTRIES_DUMMY);
        // SAFETY: the linker defines these symbols for the `mirage_entrypoints`
        // section (GNU ld and lld); the dummy above guarantees the section
        // exists whenever this code is linked. All elements are the same type
        // (same size/alignment), so the section scans as a contiguous slice.
        #[allow(improper_ctypes)]
        unsafe extern "C" {
            #[link_name = "__start_mirage_entrypoints"]
            static START: LazyLock<RegisteredEntrypoint>;
            #[link_name = "__stop_mirage_entrypoints"]
            static STOP: LazyLock<RegisteredEntrypoint>;
        }
        let start = std::ptr::addr_of!(START) as usize;
        let stop = std::ptr::addr_of!(STOP) as usize;
        let count = (stop - start) / std::mem::size_of::<LazyLock<RegisteredEntrypoint>>();
        let entries: &[LazyLock<RegisteredEntrypoint>] =
            unsafe { std::slice::from_raw_parts(start as *const _, count) };

        let mut map = HashMap::new();
        for entry in entries {
            let entry = LazyLock::force(entry);
            if !entry.name.starts_with("__mirage_") {
                map.insert(entry.name, entry.call);
            }
        }
        Mutex::new(map)
    })
}

/// The child-side payload: everything the trampoline needs to run an entry
/// instead of exec'ing a guest binary. Serialized over the payload pipe (same
/// framing as `TrampolinePayload`).
pub(crate) struct ClosurePayload {
    pub(crate) write_error_fd: i32,
    pub(crate) sync_pipe_read: i32,
    pub(crate) host_workdir: PathBuf,
    pub(crate) name: CString,
    pub(crate) env_fd: i32,
    pub(crate) result_fd: i32,
    /// The inherited fd numbers (Phase 12); the child validates
    /// `InheritedFd` env values against this set before running the closure.
    pub(crate) inherit_fds: Vec<i32>,
    pub(crate) seccomp: bool,
}

impl ClosurePayload {
    pub(crate) fn serialize(&self) -> Vec<u8> {
        let mut buf = Vec::new();
        buf.extend_from_slice(&self.write_error_fd.to_le_bytes());
        buf.extend_from_slice(&self.sync_pipe_read.to_le_bytes());
        buf.extend_from_slice(&self.env_fd.to_le_bytes());
        buf.extend_from_slice(&self.result_fd.to_le_bytes());
        buf.push(self.seccomp as u8);

        let workdir_bytes = self.host_workdir.as_os_str().as_bytes();
        buf.extend_from_slice(&(workdir_bytes.len() as u32).to_le_bytes());
        buf.extend_from_slice(workdir_bytes);

        let name_bytes = self.name.as_bytes_with_nul();
        buf.extend_from_slice(&(name_bytes.len() as u32).to_le_bytes());
        buf.extend_from_slice(name_bytes);

        buf.extend_from_slice(&(self.inherit_fds.len() as u32).to_le_bytes());
        for fd in &self.inherit_fds {
            buf.extend_from_slice(&fd.to_le_bytes());
        }

        buf
    }

    pub(crate) fn read_from_fd(fd: i32) -> Result<Self> {
        let data = read_fd_to_end(fd)?;
        let mut cursor = 0usize;

        let write_error_fd = read_i32(&data, &mut cursor)?;
        let sync_pipe_read = read_i32(&data, &mut cursor)?;
        let env_fd = read_i32(&data, &mut cursor)?;
        let result_fd = read_i32(&data, &mut cursor)?;
        let seccomp = read_u8(&data, &mut cursor)? != 0;

        let workdir_len = read_u32(&data, &mut cursor)? as usize;
        let workdir = OsStr::from_bytes(take(&data, &mut cursor, workdir_len)?).to_os_string();

        let name_len = read_u32(&data, &mut cursor)? as usize;
        let name_bytes = take(&data, &mut cursor, name_len)?;
        let name = name_bytes[..name_bytes.len().saturating_sub(1)]
            .try_into_cstring()
            .map_err(|_| anyhow!("entry name contains a NUL"))?;

        let inherit_len = read_u32(&data, &mut cursor)? as usize;
        let mut inherit_fds = Vec::with_capacity(inherit_len);
        for _ in 0..inherit_len {
            inherit_fds.push(read_i32(&data, &mut cursor)?);
        }

        Ok(Self {
            write_error_fd,
            sync_pipe_read,
            host_workdir: PathBuf::from(workdir),
            name,
            env_fd,
            result_fd,
            inherit_fds,
            seccomp,
        })
    }
}

fn take<'a>(data: &'a [u8], cursor: &mut usize, n: usize) -> Result<&'a [u8]> {
    if *cursor + n > data.len() {
        anyhow::bail!("ClosurePayload underflow");
    }
    let s = &data[*cursor..*cursor + n];
    *cursor += n;
    Ok(s)
}

fn read_i32(data: &[u8], cursor: &mut usize) -> Result<i32> {
    Ok(i32::from_le_bytes(take(data, cursor, 4)?.try_into()?))
}

fn read_u32(data: &[u8], cursor: &mut usize) -> Result<u32> {
    Ok(u32::from_le_bytes(take(data, cursor, 4)?.try_into()?))
}

fn read_u8(data: &[u8], cursor: &mut usize) -> Result<u8> {
    Ok(take(data, cursor, 1)?[0])
}

/// Child-side dispatch (runs in the trampoline, in the traced child): mirror
/// the guest bootstrap protocol — seize barrier / traceme, chdir, seccomp
/// install — then run the entry **in place of the guest exec**. The serialized
/// `Result<R, String>` is written to the result memfd; `_exit(0)` on success,
/// `_exit(1)` on failure (so `wait()` always works).
pub(crate) fn dispatch_closure(payload: ClosurePayload) {
    // std::thread semantics for uncaught panics: the default panic hook prints
    // the message to the guest's stderr, then a panic that escapes the dispatch
    // path (e.g. on a spawned thread) aborts the whole guest with SIGABRT —
    // there is no fabricated envelope for a process death; `join` reports the
    // signal (see `GuestTask::join`). The main entry is the only contained
    // region (`catch_unwind` below surfaces its panics via the envelope).
    unsafe {
        libc::fcntl(payload.write_error_fd, libc::F_SETFD, libc::FD_CLOEXEC);
    }

    let outcome = (|| -> Result<()> {
        if payload.seccomp {
            crate::tracer::bootstrap::await_parent_seize(payload.sync_pipe_read)
                .map_err(|e| anyhow!("await parent seize: {e}"))?;
        } else {
            nix::sys::ptrace::traceme().map_err(|e| anyhow!("traceme: {e}"))?;
            nix::sys::signal::raise(nix::sys::signal::Signal::SIGSTOP)
                .map_err(|e| anyhow!("raise SIGSTOP: {e}"))?;
        }
        unsafe { libc::close(payload.sync_pipe_read) };

        if !payload.host_workdir.as_os_str().is_empty() {
            // chdir *before* the seccomp filter install (same rationale as the
            // guest path: the host-path chdir must never be VFS-rewritten).
            nix::unistd::chdir(payload.host_workdir.as_path())
                .map_err(|e| anyhow!("chdir: {e}"))?;
        }
        if payload.seccomp {
            crate::tracer::seccomp::set_no_new_privs()
                .map_err(|e| anyhow!("set_no_new_privs: {e}"))?;
            crate::tracer::seccomp::install_filter().map_err(|e| anyhow!("install_filter: {e}"))?;
        }
        // Bootstrap protocol done; the error pipe is no longer needed.
        unsafe { libc::close(payload.write_error_fd) };

        // There is no re-exec for closures, so no execve-stop fires; the
        // parent's setup wait (ForkParent::wait_for_closure_setup_stop) blocks
        // on this SIGSTOP. The stop is consumed by the parent and the
        // hypervisor resumes us — a clean, dispatch-free handover point.
        nix::sys::signal::raise(nix::sys::signal::Signal::SIGSTOP)
            .map_err(|e| anyhow!("raise SIGSTOP: {e}"))?;

        // Announce the inherited fds before the env deserializes, so
        // `InheritedFd` values validate against the parent's list.
        INHERITED_FDS.get_or_init(|| std::sync::Mutex::new(payload.inherit_fds.clone()));

        // Read + deserialize the environment.
        let env_bytes = {
            // The env memfd's cursor is wherever the parent left it.
            unsafe { libc::lseek(payload.env_fd, 0, libc::SEEK_SET) };
            read_fd_to_end(payload.env_fd)?
        };
        unsafe { libc::close(payload.env_fd) };

        // Look up the entry and run it.
        let call = build_registry()
            .lock()
            .unwrap()
            .get(
                payload
                    .name
                    .to_str()
                    .map_err(|_| anyhow!("name not UTF-8"))?,
            )
            .copied()
            .ok_or_else(|| anyhow!("no in-guest entrypoint {:?} registered", payload.name))?;

        let envelope: Vec<u8> = match panic::catch_unwind(AssertUnwindSafe(|| call(&env_bytes))) {
            Ok(Ok(bytes)) => bytes,
            Ok(Err(e)) => {
                // Adapter-level failure (payload decode): write a message
                // envelope so the parent still surfaces the error.
                envelope_err_str(&e)
            }
            Err(panic) => {
                // A panic inside the entry must not abort the guest silently:
                // surface it as an Err envelope.
                let msg = panic
                    .downcast_ref::<&str>()
                    .map(|s| s.to_string())
                    .or_else(|| panic.downcast_ref::<String>().cloned())
                    .unwrap_or_else(|| "entry panicked".to_string());
                envelope_err_str(&format!("in-guest entry panicked: {msg}"))
            }
        };

        // Write the result (overwriting whatever the memfd held).
        unsafe { libc::lseek(payload.result_fd, 0, libc::SEEK_SET) };
        write_fd_all(payload.result_fd, &envelope)?;
        unsafe { libc::close(payload.result_fd) };
        Ok(())
    })();

    match outcome {
        Ok(()) => unsafe { libc::_exit(0) },
        Err(e) => {
            // Best-effort: write an Err envelope so `join` surfaces the
            // failure, then exit 1.
            let envelope = envelope_err_str(&format!("{e:#}"));
            unsafe {
                libc::lseek(payload.result_fd, 0, libc::SEEK_SET);
                let _ = libc::write(
                    payload.result_fd,
                    envelope.as_ptr() as *const libc::c_void,
                    envelope.len(),
                );
                libc::_exit(1);
            }
        }
    }
}

/// A live in-guest task: the running closure guest plus the result memfd.
/// The piped stdio ends are reachable through [`GuestTask::child`] while it
/// runs. Dropping the task does **not** kill the guest (standard `Child`
/// semantics); `join` reaps it.
pub struct GuestTask<R, E> {
    /// The underlying guest handle (hypervisor thread, piped ends).
    pub child: Child,
    result_fd: OwnedFd,
    marker: PhantomData<(R, E)>,
}

impl<R, E> std::fmt::Debug for GuestTask<R, E> {
    fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        f.debug_struct("GuestTask")
            .field("child", &self.child)
            .finish()
    }
}

impl<R: GuestSerialize, E: GuestSerialize> GuestTask<R, E> {
    /// Block until the entry finishes and return its typed result. The error
    /// type is carried by the task itself (set at spawn: `String` for the
    /// untyped [`Mirage::spawn_in_guest`](crate::Mirage::spawn_in_guest),
    /// the entry's own type via
    /// [`Mirage::spawn_in_guest_typed`](crate::Mirage::spawn_in_guest_typed)),
    /// so `join` needs no qualification.
    pub fn join(self) -> Result<R, GuestError<E>> {
        // The exit status is only the success/failure byte; the real payload
        // is the result memfd. Wait first so the memfd is fully written.
        let status = self.child.wait().map_err(GuestError::from)?;
        // std::thread semantics: an uncaught panic on a spawned thread aborts
        // the guest (SIGABRT) after the default hook prints to the guest's
        // stderr — there is no envelope for a process death. Report the signal
        // instead of failing on the empty memfd decode.
        if let Some(sig) = status.signal() {
            let name = nix::sys::signal::Signal::try_from(sig)
                .map(|s| format!("{s}"))
                .unwrap_or_else(|_| format!("signal {sig}"));
            return Err(GuestError::Message(format!(
                "guest was killed by {name} before writing a result — \
                 an uncaught panic (see the guest's stderr) or a crash"
            )));
        }
        let bytes = {
            unsafe { libc::lseek(self.result_fd.as_raw_fd(), 0, libc::SEEK_SET) };
            read_fd_to_end(self.result_fd.as_raw_fd()).map_err(GuestError::from)?
        };
        // `decode_envelope` already yields the guest's error text or a
        // descriptive decode failure — no extra context layer (anyhow's
        // Display would hide it).
        decode_envelope::<R, E>(&bytes)
    }

    /// Non-blocking probe for the guest's exit status ([`Child::exit_code`]).
    pub fn exit_code(&mut self) -> Option<std::process::ExitStatus> {
        self.child.exit_code()
    }
}

/// Parent-side spawn: serialize the env into a memfd, build the closure
/// bootstrap, and start the guest (thread-per-guest hypervisor, same as
/// `Mirage::start`).
pub(crate) fn spawn_closure<E: GuestSerialize, R: GuestSerialize, Err: GuestSerialize>(
    opts: BootstrapOptions,
    name: &str,
    payload: &E,
) -> Result<GuestTask<R, Err>> {
    // Fail fast on unknown entries (before forking any guest).
    let registry = build_registry();
    if registry.lock().unwrap().get(name).is_none() {
        return Err(anyhow!(
            "no in-guest entry {name:?} is registered — use mirage::register_guest_entrypoint! \
             in the binary that calls run_in_guest/spawn_in_guest"
        ));
    }

    let payload_bytes = payload
        .serialize()
        .map_err(|e| anyhow!("failed to serialize the in-guest payload: {e}"))?;
    let env_fd = create_secret_fd("mirage-guest-env")?;
    write_fd_all(env_fd.as_raw_fd(), &payload_bytes)?;

    let result_fd = create_secret_fd("mirage-guest-result")?;

    let inherit_fds = opts.inherit_fds.clone();
    let init = match Bootstrap::new_closure(
        opts,
        crate::tracer::bootstrap::ClosureSpec {
            name: name
                .try_into_cstring()
                .map_err(|_| anyhow!("entry name contains a NUL"))?,
            env_fd: env_fd.as_raw_fd(),
            result_fd: result_fd.as_raw_fd(),
            inherit_fds,
        },
    )? {
        Bootstrap::Init(init) => init,
        _ => unreachable!("Bootstrap::new_closure must produce Bootstrap::Init"),
    };
    let child = Child::spawn(init)?;

    // The child inherited its own copies of the fds at posix_spawn; the
    // parent's env copy is no longer needed (closing it does not affect the
    // child's table entry). Mark both CLOEXEC for hygiene.
    drop(env_fd);
    unsafe {
        libc::fcntl(result_fd.as_raw_fd(), libc::F_SETFD, libc::FD_CLOEXEC);
    }

    Ok(GuestTask {
        child,
        result_fd,
        marker: PhantomData,
    })
}

/// A private file for payloads: `memfd_create` (Linux 3.17+), falling back to
/// an unlinked temp file (portable, incl. old Android/Termux kernels). Not
/// CLOEXEC — the child inherits these fds through posix_spawn's exec.
fn create_secret_fd(name: &str) -> Result<OwnedFd> {
    #[cfg(any(target_arch = "x86_64", target_arch = "aarch64"))]
    const SYS_MEMFD_CREATE: libc::c_long = if cfg!(target_arch = "x86_64") {
        319
    } else {
        385
    };
    #[cfg(not(any(target_arch = "x86_64", target_arch = "aarch64")))]
    const SYS_MEMFD_CREATE: libc::c_long = -1;

    let c_name = name.into_cstring(); // fixed names: no NUL possible
    let fd = unsafe { libc::syscall(SYS_MEMFD_CREATE, c_name.as_ptr(), 0) };
    if fd >= 0 {
        // SAFETY: fresh fd from the kernel, exclusively ours.
        return Ok(unsafe { OwnedFd::from_raw_fd(fd as RawFd) });
    }

    // Fallback: an unlinked temp file (O_TMPFILE when available).
    let dir = std::env::temp_dir();
    let path = dir.join(format!(
        ".mirage-guest-{}-{:?}",
        std::process::id(),
        std::thread::current().id()
    ));
    let file = std::fs::OpenOptions::new()
        .read(true)
        .write(true)
        .create_new(true)
        .open(&path)
        .with_context(|| {
            format!(
                "failed to create the in-guest payload file at {}",
                path.display()
            )
        })?;
    let _ = std::fs::remove_file(&path); // unlinked: the fd stays valid
    Ok(file.into())
}

fn read_fd_to_end(fd: i32) -> Result<Vec<u8>> {
    let mut data = Vec::new();
    let mut chunk = [0u8; 4096];
    loop {
        let n = unsafe { libc::read(fd, chunk.as_mut_ptr() as *mut libc::c_void, chunk.len()) };
        if n > 0 {
            data.extend_from_slice(&chunk[..n as usize]);
        } else if n == 0 {
            break;
        } else {
            let err = Errno::last();
            if err == Errno::EINTR {
                continue;
            }
            anyhow::bail!("read from in-guest payload fd failed: {err}");
        }
    }
    Ok(data)
}

fn write_fd_all(fd: i32, bytes: &[u8]) -> Result<()> {
    let mut written = 0usize;
    while written < bytes.len() {
        let n = unsafe {
            libc::write(
                fd,
                bytes[written..].as_ptr() as *const libc::c_void,
                bytes.len() - written,
            )
        };
        if n > 0 {
            written += n as usize;
        } else if n == -1 && Errno::last() == Errno::EINTR {
            continue;
        } else {
            anyhow::bail!(
                "write to in-guest payload fd failed: {}",
                io::Error::last_os_error()
            );
        }
    }
    Ok(())
}

#[cfg(test)]
mod tests {
    use super::*;
    use serde::{Deserialize, Serialize};

    #[derive(Serialize, Deserialize, PartialEq, Debug)]
    struct TestEnv {
        n: i64,
    }
    #[derive(Serialize, Deserialize, PartialEq, Debug)]
    struct TestOut {
        doubled: i64,
    }

    fn double(env: TestEnv) -> Result<TestOut, String> {
        Ok(TestOut { doubled: env.n * 2 })
    }

    /// The adapter erases a typed entry into the envelope channel and back.
    #[test]
    fn test_adapter_roundtrip() {
        let call = adapter::<TestEnv, TestOut, String>(double);
        let env = GuestSerialize::serialize(&TestEnv { n: 21 }).unwrap();
        let envelope = call(&env).unwrap();
        let result = decode_envelope::<TestOut, String>(&envelope).unwrap();
        assert_eq!(result, TestOut { doubled: 42 });
    }

    /// A typed error round-trips through the envelope as `GuestError::Entry`.
    #[test]
    fn test_adapter_typed_error_roundtrip() {
        fn failing(env: TestEnv) -> Result<TestOut, String> {
            Err(format!("boom for {}", env.n))
        }
        let call = adapter::<TestEnv, TestOut, String>(failing);
        let env = GuestSerialize::serialize(&TestEnv { n: 21 }).unwrap();
        let envelope = call(&env).unwrap();
        match decode_envelope::<TestOut, String>(&envelope) {
            Err(GuestError::Entry(e)) => assert_eq!(e, "boom for 21"),
            other => panic!("expected a typed Entry error, got {other:?}"),
        }
    }

    /// An environment that fails to decode surfaces as an Err envelope
    /// (before the entry is ever called).
    #[test]
    fn test_adapter_env_decode_error() {
        let call = adapter::<TestEnv, TestOut, String>(double);
        let err = call(b"not-json").unwrap_err();
        assert!(!err.is_empty(), "expected a decode error message");
    }

    /// `build_registry` scans the section and filters the lib's own dummy;
    /// only macro-registered entries reach the map.
    #[test]
    fn test_build_registry_filters_dummy() {
        register_unit_test_entry();
        let reg = build_registry();
        let map = reg.lock().unwrap();
        assert_eq!(map.len(), 1, "only the macro-registered test entry");
        assert!(
            map.keys().all(|k| !k.starts_with("__mirage_")),
            "reserved names never reach the map"
        );
    }

    /// A macro-registered entry appears in the registry via the section scan
    /// and actually runs (macro → section → scan → LazyLock force → call).
    #[test]
    fn test_registry_finds_and_runs_registered_entry() {
        let reg = build_registry();
        let map = reg.lock().unwrap();
        let call = *map
            .values()
            .next()
            .expect("the macro-registered entry must be in the registry");
        drop(map);
        let env = GuestSerialize::serialize(&UnitTestEnv { n: 3 }).unwrap();
        let envelope = call(&env).unwrap();
        let result = decode_envelope::<UnitTestOut, String>(&envelope).unwrap();
        assert_eq!(result, UnitTestOut { doubled: 6 });
    }

    /// The payload fds (memfd, with a temp-file fallback) round-trip bytes.
    #[test]
    fn test_secret_fd_roundtrip() {
        let fd = create_secret_fd("mirage-vfs-test").unwrap();
        write_fd_all(fd.as_raw_fd(), b"payload").unwrap();
        unsafe { libc::lseek(fd.as_raw_fd(), 0, libc::SEEK_SET) };
        let data = read_fd_to_end(fd.as_raw_fd()).unwrap();
        assert_eq!(data, b"payload");
    }

    #[derive(serde::Serialize, serde::Deserialize)]
    struct UnitTestEnv {
        n: i64,
    }
    #[derive(serde::Serialize, serde::Deserialize, PartialEq, Debug)]
    struct UnitTestOut {
        doubled: i64,
    }

    /// A real entry registered through the macro, for the in-process registry
    /// tests below: the section scan must find it (and run it) in this test
    /// binary. The section registration is compile-time (the `const _` block
    /// is linked regardless of this fn running); the temporary `Mirage` is
    /// only for the handle.
    fn register_unit_test_entry() {
        // fn-item form (single payload type — no synthesized wrapper), so the
        // registry tests can serialize `UnitTestEnv` directly.
        fn unit_test_entry(payload: UnitTestEnv) -> GuestResult<UnitTestOut, String> {
            Ok(UnitTestOut {
                doubled: payload.n * 2,
            })
        }
        let mirage = crate::Mirage::new();
        let _ = crate::register_guest_entrypoint!(&mirage, unit_test_entry);
    }
}
