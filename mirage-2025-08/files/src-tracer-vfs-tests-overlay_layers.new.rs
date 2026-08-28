use std::{
    fs, io,
    path::{Path, PathBuf},
};

use tempfile::TempDir;

use crate::tracer::vfs::{
    Intent, Links, VFS,
    mount::{Mount, OverlayLayer},
};

/// Scenario 1: `L` - Single Read-Only Lower Layer (No Upper Layer)
#[test]
fn test_layer_stack_l_readonly_only() -> io::Result<()> {
    let mut vfs = VFS::default();
    let lower = TempDir::new()?;

    fs::write(lower.path().join("immutable.txt"), "ro_content")?;

    vfs.mount_stack.push_last(Mount::Overlay {
        mount_point: PathBuf::from("/work"),
        layers: vec![OverlayLayer::Lower {
            path: lower.path().to_path_buf(),
        }],
    });

    // 1. Read succeeds
    let res = vfs.resolve(
        Path::new("/work/immutable.txt"),
        Intent::Read,
        Links::Follow,
        Path::new("/"),
    )?;
    assert_eq!(res.host_path, lower.path().join("immutable.txt"));
    assert_eq!(fs::read_to_string(&res.host_path)?, "ro_content");

    // 2. is_read_only returns Ok(true)
    assert!(
        vfs.is_read_only(Path::new("/work/immutable.txt"), Path::new("/"))
            .unwrap()
    );

    // 3. Write intent fails with EROFS
    let write_res = vfs.resolve(
        Path::new("/work/immutable.txt"),
        Intent::Write,
        Links::Follow,
        Path::new("/"),
    );
    assert!(write_res.is_err());
    assert_eq!(
        write_res.unwrap_err().kind(),
        io::ErrorKind::ReadOnlyFilesystem
    );

    Ok(())
}

/// Scenario 2: `H` - Single Read-Write Upper Layer (No Lower Layer)
#[test]
fn test_layer_stack_h_upper_only() -> io::Result<()> {
    let mut vfs = VFS::default();
    let upper = TempDir::new()?;

    fs::write(upper.path().join("existing.txt"), "upper_content")?;

    vfs.mount_stack.push_last(Mount::Overlay {
        mount_point: PathBuf::from("/work"),
        layers: vec![OverlayLayer::Upper {
            path: upper.path().to_path_buf(),
            work: None,
        }],
    });

    // 1. Read existing upper file
    let res = vfs.resolve(
        Path::new("/work/existing.txt"),
        Intent::Read,
        Links::Follow,
        Path::new("/"),
    )?;
    assert_eq!(res.host_path, upper.path().join("existing.txt"));

    // 2. is_read_only returns Ok(false)
    assert!(
        !vfs.is_read_only(Path::new("/work/existing.txt"), Path::new("/"))
            .unwrap()
    );

    // 3. Write intent succeeds directly in upper
    let write_res = vfs.resolve(
        Path::new("/work/new_file.txt"),
        Intent::Write,
        Links::Follow,
        Path::new("/"),
    )?;
    assert_eq!(write_res.host_path, upper.path().join("new_file.txt"));

    Ok(())
}

/// Scenario 3: `LL` - Dual Read-Only Lower Layers (No Upper Layer)
#[test]
fn test_layer_stack_ll_dual_lower_shadowing() -> io::Result<()> {
    let mut vfs = VFS::default();
    let lower1 = TempDir::new()?;
    let lower2 = TempDir::new()?;

    // File in lower1 and lower2
    fs::write(lower1.path().join("shared.txt"), "bottom_layer1")?;
    fs::write(lower2.path().join("shared.txt"), "top_layer2")?;

    // Unique files
    fs::write(lower1.path().join("only_l1.txt"), "l1_unique")?;
    fs::write(lower2.path().join("only_l2.txt"), "l2_unique")?;

    vfs.mount_stack.push_last(Mount::Overlay {
        mount_point: PathBuf::from("/work"),
        layers: vec![
            OverlayLayer::Lower {
                path: lower1.path().to_path_buf(),
            },
            OverlayLayer::Lower {
                path: lower2.path().to_path_buf(),
            },
        ],
    });

    // 1. shared.txt resolves to topmost lower2 ("top_layer2")
    let res_shared = vfs.resolve(
        Path::new("/work/shared.txt"),
        Intent::Read,
        Links::Follow,
        Path::new("/"),
    )?;
    assert_eq!(res_shared.host_path, lower2.path().join("shared.txt"));
    assert_eq!(fs::read_to_string(&res_shared.host_path)?, "top_layer2");

    // 2. Unique files resolve to their respective lower layers
    let res_l1 = vfs.resolve(
        Path::new("/work/only_l1.txt"),
        Intent::Read,
        Links::Follow,
        Path::new("/"),
    )?;
    assert_eq!(res_l1.host_path, lower1.path().join("only_l1.txt"));

    let res_l2 = vfs.resolve(
        Path::new("/work/only_l2.txt"),
        Intent::Read,
        Links::Follow,
        Path::new("/"),
    )?;
    assert_eq!(res_l2.host_path, lower2.path().join("only_l2.txt"));

    // 3. Write attempts on dual lower fail with EROFS
    let write_res = vfs.resolve(
        Path::new("/work/shared.txt"),
        Intent::Write,
        Links::Follow,
        Path::new("/"),
    );
    assert_eq!(
        write_res.unwrap_err().kind(),
        io::ErrorKind::ReadOnlyFilesystem
    );

    Ok(())
}

/// Scenario 4: `LH` - Standard Overlay (1 Lower + 1 Upper)
#[test]
fn test_layer_stack_lh_standard_overlay() -> io::Result<()> {
    let mut vfs = VFS::default();
    let lower = TempDir::new()?;
    let upper = TempDir::new()?;

    fs::write(lower.path().join("base.txt"), "base_data")?;

    vfs.mount_stack.push_last(Mount::Overlay {
        mount_point: PathBuf::from("/work"),
        layers: vec![
            OverlayLayer::Lower {
                path: lower.path().to_path_buf(),
            },
            OverlayLayer::Upper {
                path: upper.path().to_path_buf(),
                work: None,
            },
        ],
    });

    // 1. Read resolves to lower before copy-up
    let res_read = vfs.resolve(
        Path::new("/work/base.txt"),
        Intent::Read,
        Links::Follow,
        Path::new("/"),
    )?;
    assert_eq!(res_read.host_path, lower.path().join("base.txt"));

    // 2. Write intent plans copy-up mutation, committing applies copy-up to upper
    let res_write = vfs.resolve(
        Path::new("/work/base.txt"),
        Intent::Write,
        Links::Follow,
        Path::new("/"),
    )?;
    vfs.commit(&res_write.mutations)?;
    assert_eq!(res_write.host_path, upper.path().join("base.txt"));
    assert!(upper.path().join("base.txt").exists());

    Ok(())
}

/// Scenario 5: `LLH` - Multi-Lower Overlay (2 Lower + 1 Upper)
#[test]
fn test_layer_stack_llh_multi_lower_upper() -> io::Result<()> {
    let mut vfs = VFS::default();
    let lower1 = TempDir::new()?;
    let lower2 = TempDir::new()?;
    let upper = TempDir::new()?;

    fs::write(lower1.path().join("file.txt"), "ver1")?;
    fs::write(lower2.path().join("file.txt"), "ver2")?;

    vfs.mount_stack.push_last(Mount::Overlay {
        mount_point: PathBuf::from("/work"),
        layers: vec![
            OverlayLayer::Lower {
                path: lower1.path().to_path_buf(),
            },
            OverlayLayer::Lower {
                path: lower2.path().to_path_buf(),
            },
            OverlayLayer::Upper {
                path: upper.path().to_path_buf(),
                work: None,
            },
        ],
    });

    // 1. Read resolves to topmost lower2 ("ver2")
    let res_read = vfs.resolve(
        Path::new("/work/file.txt"),
        Intent::Read,
        Links::Follow,
        Path::new("/"),
    )?;
    assert_eq!(res_read.host_path, lower2.path().join("file.txt"));

    // 2. Write triggers copy-up of lower2 content to upper
    let res_write = vfs.resolve(
        Path::new("/work/file.txt"),
        Intent::Write,
        Links::Follow,
        Path::new("/"),
    )?;
    vfs.commit(&res_write.mutations)?;
    assert_eq!(res_write.host_path, upper.path().join("file.txt"));
    assert_eq!(fs::read_to_string(upper.path().join("file.txt"))?, "ver2");

    // 3. Rename creates whiteout in upper masking lower layers
    vfs.rename(
        Path::new("/"),
        Path::new("/work/file.txt"),
        Path::new("/work/file_renamed.txt"),
    )?;
    assert!(upper.path().join(".wh.file.txt").exists());

    Ok(())
}

/// Scenario 6: `LLLLLLH` - Deep 6-Lower Layer Overlay + 1 Upper
#[test]
fn test_layer_stack_llllllh_deep_lower_stacking() -> io::Result<()> {
    let mut vfs = VFS::default();
    let lowers: Vec<TempDir> = (0..6).map(|_| TempDir::new().unwrap()).collect();
    let upper = TempDir::new()?;

    // Populate shared file across all 6 lower layers with version string
    for (i, low) in lowers.iter().enumerate() {
        fs::write(low.path().join("deep.txt"), format!("version_{}", i + 1))?;
    }

    // Populate unique files in lower1 and lower4
    fs::write(lowers[0].path().join("deep_l1.txt"), "l1_only")?;
    fs::write(lowers[3].path().join("deep_l4.txt"), "l4_only")?;

    let mut layers: Vec<OverlayLayer> = lowers
        .iter()
        .map(|l| OverlayLayer::Lower {
            path: l.path().to_path_buf(),
        })
        .collect();
    layers.push(OverlayLayer::Upper {
        path: upper.path().to_path_buf(),
        work: None,
    });

    vfs.mount_stack.push_last(Mount::Overlay {
        mount_point: PathBuf::from("/work"),
        layers,
    });

    // 1. deep.txt resolves to lower6 (version_6)
    let res_deep = vfs.resolve(
        Path::new("/work/deep.txt"),
        Intent::Read,
        Links::Follow,
        Path::new("/"),
    )?;
    assert_eq!(res_deep.host_path, lowers[5].path().join("deep.txt"));
    assert_eq!(fs::read_to_string(&res_deep.host_path)?, "version_6");

    // 2. Unique files resolve to their exact lower layer
    let res_l1 = vfs.resolve(
        Path::new("/work/deep_l1.txt"),
        Intent::Read,
        Links::Follow,
        Path::new("/"),
    )?;
    assert_eq!(res_l1.host_path, lowers[0].path().join("deep_l1.txt"));

    let res_l4 = vfs.resolve(
        Path::new("/work/deep_l4.txt"),
        Intent::Read,
        Links::Follow,
        Path::new("/"),
    )?;
    assert_eq!(res_l4.host_path, lowers[3].path().join("deep_l4.txt"));

    // 3. Write triggers copy-up from lower6 to upper
    let res_write = vfs.resolve(
        Path::new("/work/deep.txt"),
        Intent::Write,
        Links::Follow,
        Path::new("/"),
    )?;
    vfs.commit(&res_write.mutations)?;
    assert_eq!(res_write.host_path, upper.path().join("deep.txt"));
    assert_eq!(
        fs::read_to_string(upper.path().join("deep.txt"))?,
        "version_6"
    );

    Ok(())
}

/// Scenario 7: `LLHLH` - Interleaved Stacker (Lower1, Lower2, Upper1, Lower3,
/// Upper2)
#[test]
fn test_layer_stack_llhlh_interleaved_stacker() -> io::Result<()> {
    let mut vfs = VFS::default();
    let lower1 = TempDir::new()?;
    let lower2 = TempDir::new()?;
    let upper1 = TempDir::new()?;
    let lower3 = TempDir::new()?;
    let upper2 = TempDir::new()?;

    fs::write(lower1.path().join("file.txt"), "l1")?;
    fs::write(lower2.path().join("file.txt"), "l2")?;
    fs::write(upper1.path().join("file.txt"), "u1")?;
    fs::write(lower3.path().join("file.txt"), "l3")?;

    vfs.mount_stack.push_last(Mount::Overlay {
        mount_point: PathBuf::from("/work"),
        layers: vec![
            OverlayLayer::Lower {
                path: lower1.path().to_path_buf(),
            },
            OverlayLayer::Lower {
                path: lower2.path().to_path_buf(),
            },
            OverlayLayer::Upper {
                path: upper1.path().to_path_buf(),
                work: None,
            },
            OverlayLayer::Lower {
                path: lower3.path().to_path_buf(),
            },
            OverlayLayer::Upper {
                path: upper2.path().to_path_buf(),
                work: None,
            },
        ],
    });

    // 1. Read resolves to topmost lower/upper: lower3 ("l3")
    let res_read = vfs.resolve(
        Path::new("/work/file.txt"),
        Intent::Read,
        Links::Follow,
        Path::new("/"),
    )?;
    assert_eq!(res_read.host_path, lower3.path().join("file.txt"));
    assert_eq!(fs::read_to_string(&res_read.host_path)?, "l3");

    // 2. Write triggers copy-up from lower3 to the topmost writable upper (upper2)
    let res_write = vfs.resolve(
        Path::new("/work/file.txt"),
        Intent::Write,
        Links::Follow,
        Path::new("/"),
    )?;
    vfs.commit(&res_write.mutations)?;
    assert_eq!(res_write.host_path, upper2.path().join("file.txt"));
    assert_eq!(fs::read_to_string(upper2.path().join("file.txt"))?, "l3");

    Ok(())
}

/// Scenario 8: `HL` - Upper Below a Lower (segment with 0 captured lowers).
/// The lower is *uncaptured* (no upper above it): writes to lower-resident
/// files EROFS. The bottom upper still takes in-place writes to its own
/// files and new files.
#[test]
fn test_layer_stack_hl_upper_below_lower() -> io::Result<()> {
    let mut vfs = VFS::default();
    let h = TempDir::new()?;
    let l = TempDir::new()?;
    fs::write(h.path().join("in_h.txt"), "h")?;
    fs::write(l.path().join("in_l.txt"), "l")?;

    vfs.mount_stack.push_last(Mount::Overlay {
        mount_point: PathBuf::from("/work"),
        layers: vec![
            OverlayLayer::Upper {
                path: h.path().to_path_buf(),
                work: None,
            },
            OverlayLayer::Lower {
                path: l.path().to_path_buf(),
            },
        ],
    });

    // 1. Lower-resident file is uncaptured: write EROFS.
    let write_l = vfs.resolve(
        Path::new("/work/in_l.txt"),
        Intent::Write,
        Links::Follow,
        Path::new("/"),
    );
    assert_eq!(
        write_l.unwrap_err().kind(),
        io::ErrorKind::ReadOnlyFilesystem
    );
    // Read of the lower-resident file still resolves to the lower.
    let read_l = vfs.resolve(
        Path::new("/work/in_l.txt"),
        Intent::Read,
        Links::Follow,
        Path::new("/"),
    )?;
    assert_eq!(read_l.host_path, l.path().join("in_l.txt"));

    // 2. Upper-resident file writes in place.
    let write_h = vfs.resolve(
        Path::new("/work/in_h.txt"),
        Intent::Write,
        Links::Follow,
        Path::new("/"),
    )?;
    assert_eq!(write_h.host_path, h.path().join("in_h.txt"));

    // 3. New file lands in the bottom upper.
    let new = vfs.resolve(
        Path::new("/work/new.txt"),
        Intent::Write,
        Links::Follow,
        Path::new("/"),
    )?;
    assert_eq!(new.host_path, h.path().join("new.txt"));
    Ok(())
}

/// Scenario 9: `HLH` - Upper, Lower, Upper (segment boundary).
/// The middle lower belongs to the *top* upper's segment (copy-up goes there,
/// not to the bottom upper). The bottom upper's own files are visible and
/// writable in place.
#[test]
fn test_layer_stack_hlh_segment_boundary() -> io::Result<()> {
    let mut vfs = VFS::default();
    let h_bottom = TempDir::new()?;
    let l = TempDir::new()?;
    let h_top = TempDir::new()?;
    fs::write(h_bottom.path().join("own.txt"), "bottom")?;
    fs::write(l.path().join("mid.txt"), "middle")?;

    vfs.mount_stack.push_last(Mount::Overlay {
        mount_point: PathBuf::from("/work"),
        layers: vec![
            OverlayLayer::Upper {
                path: h_bottom.path().to_path_buf(),
                work: None,
            },
            OverlayLayer::Lower {
                path: l.path().to_path_buf(),
            },
            OverlayLayer::Upper {
                path: h_top.path().to_path_buf(),
                work: None,
            },
        ],
    });

    // 1. Middle-lower file copies up to the TOP upper (its segment's upper).
    let mid = vfs.resolve(
        Path::new("/work/mid.txt"),
        Intent::Write,
        Links::Follow,
        Path::new("/"),
    )?;
    vfs.commit(&mid.mutations)?;
    assert_eq!(mid.host_path, h_top.path().join("mid.txt"));

    // 2. Bottom-upper file is visible and writable in place (not shadowed).
    let own = vfs.resolve(
        Path::new("/work/own.txt"),
        Intent::Write,
        Links::Follow,
        Path::new("/"),
    )?;
    assert_eq!(own.host_path, h_bottom.path().join("own.txt"));

    // 3. New file lands in the topmost upper.
    let new = vfs.resolve(
        Path::new("/work/new.txt"),
        Intent::Write,
        Links::Follow,
        Path::new("/"),
    )?;
    assert_eq!(new.host_path, h_top.path().join("new.txt"));
    Ok(())
}

/// Scenario 10: `LLLHLH` - 3 lowers, upper, lower, upper (deep interleave).
/// U1 captures L1..L3; U2 captures the middle lower. Copy-up from the middle
/// lower goes to U2; from any L1..L3 to U1.
#[test]
fn test_layer_stack_lllhlh_deep_interleave() -> io::Result<()> {
    let mut vfs = VFS::default();
    let l1 = TempDir::new()?;
    let l2 = TempDir::new()?;
    let l3 = TempDir::new()?;
    let u1 = TempDir::new()?;
    let l4 = TempDir::new()?;
    let u2 = TempDir::new()?;

    fs::write(l2.path().join("l2.txt"), "l2")?;
    fs::write(l4.path().join("l4.txt"), "l4")?;

    vfs.mount_stack.push_last(Mount::Overlay {
        mount_point: PathBuf::from("/work"),
        layers: vec![
            OverlayLayer::Lower {
                path: l1.path().to_path_buf(),
            },
            OverlayLayer::Lower {
                path: l2.path().to_path_buf(),
            },
            OverlayLayer::Lower {
                path: l3.path().to_path_buf(),
            },
            OverlayLayer::Upper {
                path: u1.path().to_path_buf(),
                work: None,
            },
            OverlayLayer::Lower {
                path: l4.path().to_path_buf(),
            },
            OverlayLayer::Upper {
                path: u2.path().to_path_buf(),
                work: None,
            },
        ],
    });

    // 1. l2.txt (segment of U1) copies up to U1.
    let l2w = vfs.resolve(
        Path::new("/work/l2.txt"),
        Intent::Write,
        Links::Follow,
        Path::new("/"),
    )?;
    vfs.commit(&l2w.mutations)?;
    assert_eq!(l2w.host_path, u1.path().join("l2.txt"));

    // 2. l4.txt (segment of U2) copies up to U2.
    let l4w = vfs.resolve(
        Path::new("/work/l4.txt"),
        Intent::Write,
        Links::Follow,
        Path::new("/"),
    )?;
    vfs.commit(&l4w.mutations)?;
    assert_eq!(l4w.host_path, u2.path().join("l4.txt"));

    Ok(())
}
