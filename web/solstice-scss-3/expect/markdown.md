### Diff Summary

**5 files changed**: **-2** deletions, **+61** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `web/solstice/scss/Makefile` | `136B` | -1 | +1 |
| `web/solstice/scss/README.md` | `0.9kB +120B` | -1 | +2 |
| `web/solstice/scss/legacy-theme.less` | `1kB +353B` | -0 | +17 |
| `web/solstice/scss/main.scss` | `1kB +183B` | -0 | +13 |
| `web/solstice/scss/_themes.scss` | `added, +0.5kB` | -0 | +28 |

<details open>
<summary><b>web/solstice/scss/Makefile</b> <code>(136B: -1 +1)</code></summary>

```diff
@@ -1,5 +1,5 @@
-STAGE = 2
+STAGE = 3
 PYTHON ?= python3
 
 .PHONY: verify clean
 
```

</details>

<details open>
<summary><b>web/solstice/scss/README.md</b> <code>(0.9kB +120B: -1 +2)</code></summary>

```diff
@@ -6,11 +6,12 @@
 
 - `index.html` — Minimal Solstice Solar Clock DOM skeleton.
 - `_tokens.scss` — Shared SCSS palette and spacing variables (`!default`).
 - `_mixins.scss` — SCSS functions (`rem`) and mixins (`clearfix`, `card`, `focus-ring`).
+- `_themes.scss` — SCSS theme map (`@each`), conditional contrast (`@if`/`@else if`), and tick loop (`@for`).
 - `main.scss` — Entry SCSS stylesheet using `@forward`, `@use`, and `@include`.
 - `legacy-theme.less` — Companion Less stylesheet (`@var` variables, `//` comments, `&` nesting).
 - `Makefile` — Verification (`make verify`).
 
 ## Current stage
 
-Stage 2 — modular `@use`/`@forward` split, SCSS mixins/functions/`@if`, and Less `@{...}` interpolation.
+Stage 3 — theme maps (`@each`), tick generation (`@for`), `#{...}` interpolation, `!global`, and `@media print`.
```

</details>

<details open>
<summary><b>web/solstice/scss/legacy-theme.less</b> <code>(1kB +353B: -0 +17)</code></summary>

```diff
@@ -5,8 +5,11 @@
 @sun-amber: #b45309;
 @canvas: #f8f5ef;
 @surface: #ffffff;
 @ink: #1e293b;
+@canvas-dark: #0f172a; // Dark surface token
+@ink-dark: #f1f5f9;
+@accent-dusk: #fb923c;
 @gap: 1rem;
 
 .card-surface(@bg: @surface; @pad: @gap) {
   background-color: @bg;

@@ -44,4 +47,18 @@
   .@{prefix}-legacy {
     padding: @gap * 2;
   }
 }
+
+@media (prefers-color-scheme: dark) {
+  .@{prefix}-legacy {
+    background-color: @canvas-dark; // Automatic dark mode
+    color: @ink-dark;
+  }
+}
+
+@media print {
+  .@{prefix}-legacy {
+    background-color: #ffffff !important;
+    color: #000000 !important;
+  }
+}
```

</details>

<details open>
<summary><b>web/solstice/scss/main.scss</b> <code>(1kB +183B: -0 +13)</code></summary>

```diff
@@ -1,8 +1,9 @@
 // Solstice Solar Clock — Stage 2 modular SCSS entry
 @forward "tokens" with ($gap: 1.25rem);
 @use "tokens" as t;
 @use "mixins" as m;
+@use "themes";
 
 body {
   margin: 0;
   padding: t.$gap * 2;

@@ -47,4 +48,16 @@
   padding: 0;
   display: grid;
   gap: t.$gap * 0.5;
 }
+
+@media print {
+  body {
+    background-color: #ffffff !important;
+    color: #000000 !important;
+    padding: 0;
+  }
+
+  .dial {
+    box-shadow: none !important;
+  }
+}
```

</details>

<details open>
<summary><b>web/solstice/scss/_themes.scss</b> <code>(added, +0.5kB: -0 +28)</code></summary>

```diff
@@ -1,0 +1,28 @@
+// Theme map generation and dial tick loop
+$active-theme: "light" !global;
+
+$themes: (
+  light: #f8f5ef,
+  dark: #0f172a,
+  dusk: #1f1635,
+);
+
+@each $name, $bg in $themes {
+  [data-theme="#{$name}"] {
+    --canvas: #{$bg};
+    @if $name == dark {
+      --ink: #f1f5f9;
+    } @else if $name == dusk {
+      --ink: #fef3c7;
+    } @else {
+      --ink: #1e293b;
+    }
+  }
+}
+
+// Generate 7 degree tick marks around the solar arc
+@for $i from 0 through 6 {
+  .dial__tick--#{$i} {
+    transform: rotate(calc(#{$i} * 30deg));
+  }
+}
```

</details>
