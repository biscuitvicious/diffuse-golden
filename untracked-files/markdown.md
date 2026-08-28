### Diff Summary

**2 files changed**: **-0** deletions, **+4** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `src/main.rs` | `modified` | -0 | +1 |
| `src/untracked_helper.rs` | `untracked` | -0 | +3 |

<details open>
<summary><b>src/main.rs</b> <code>(modified: -0 +1)</code></summary>

```diff
@@ -1,3 +1,4 @@
 fn main() {
     println!("hello");
+    println!("world");
 }
```

</details>

<details>
<summary><b>src/untracked_helper.rs</b> <code>(untracked: -0 +3)</code></summary>

```diff
@@ -0,0 +1,3 @@
+pub fn helper() -> bool {
+    true
+}
```

</details>
