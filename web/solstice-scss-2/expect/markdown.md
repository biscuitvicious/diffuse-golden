### Diff Summary

**6 files changed**: **-26** deletions, **+95** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `web/solstice/scss/Makefile` | `136B` | -1 | +1 |
| `web/solstice/scss/README.md` | `0.7kB +156B` | -2 | +4 |
| `web/solstice/scss/legacy-theme.less` | `0.7kB +338B` | -1 | +24 |
| `web/solstice/scss/main.scss` | `0.8kB −50B` | -22 | +18 |
| `web/solstice/scss/_mixins.scss` | `added, +0.6kB` | -0 | +32 |
| `web/solstice/scss/_tokens.scss` | `added, +372B` | -0 | +16 |

<details open>
<summary><b>web/solstice/scss/Makefile</b> <code>(136B: -1 +1)</code></summary>

```diff
@@ -1,5 +1,5 @@
-STAGE = 1
+STAGE = 2
 PYTHON ?= python3
 
 .PHONY: verify clean
 
```

</details>

<details open>
<summary><b>web/solstice/scss/README.md</b> <code>(0.7kB +156B: -2 +4)</code></summary>

```diff
@@ -4,11 +4,13 @@
 
 ## Files
 
 - `index.html` — Minimal Solstice Solar Clock DOM skeleton.
-- `main.scss` — Primary SCSS stylesheet (variables, `//` comments, `&` nesting, URL literals).
+- `_tokens.scss` — Shared SCSS palette and spacing variables (`!default`).
+- `_mixins.scss` — SCSS functions (`rem`) and mixins (`clearfix`, `card`, `focus-ring`).
+- `main.scss` — Entry SCSS stylesheet using `@forward`, `@use`, and `@include`.
 - `legacy-theme.less` — Companion Less stylesheet (`@var` variables, `//` comments, `&` nesting).
 - `Makefile` — Verification (`make verify`).
 
 ## Current stage
 
-Stage 1 — baseline SCSS and Less stylesheets with variables, line comments, and nested `&` selectors.
+Stage 2 — modular `@use`/`@forward` split, SCSS mixins/functions/`@if`, and Less `@{...}` interpolation.
```

</details>

<details open>
<summary><b>web/solstice/scss/legacy-theme.less</b> <code>(0.7kB +338B: -1 +24)</code></summary>

```diff
@@ -1,12 +1,21 @@
 // Legacy Less theme for Solstice Solar Clock
+@prefix: solstice;
+@name: light;
 @sun-gold: #f59e0b;
 @sun-amber: #b45309;
 @canvas: #f8f5ef;
+@surface: #ffffff;
 @ink: #1e293b;
 @gap: 1rem;
 
-.solstice-legacy {
+.card-surface(@bg: @surface; @pad: @gap) {
+  background-color: @bg;
+  padding: @pad;
+  border-radius: 0.5rem;
+}
+
+.@{prefix}-legacy {
   background-color: @canvas;
   color: @ink;
   padding: @gap * 1.5;
 

@@ -21,4 +30,18 @@
       outline: 2px solid @sun-amber;
     }
   }
 }
+
+.@{prefix}-dial {
+  .card-surface(@surface; 1.25rem);
+}
+
+.theme-@{name} {
+  color: @ink;
+}
+
+@media (min-width: 48rem) {
+  .@{prefix}-legacy {
+    padding: @gap * 2;
+  }
+}
```

</details>

<details open>
<summary><b>web/solstice/scss/main.scss</b> <code>(0.8kB −50B: -22 +18)</code></summary>

```diff
@@ -1,54 +1,50 @@
-// Solstice Solar Clock — Stage 1 SCSS baseline
-$sun-gold: #f59e0b !default;
-$sun-amber: #b45309 !default;
-$canvas: #f8f5ef !default;
-$surface: #ffffff !default;
-$ink: #1e293b !default;
-$gap: 1rem !default;
+// Solstice Solar Clock — Stage 2 modular SCSS entry
+@forward "tokens" with ($gap: 1.25rem);
+@use "tokens" as t;
+@use "mixins" as m;
 
 body {
   margin: 0;
-  padding: $gap * 2;
-  background-color: $canvas;
-  color: $ink;
+  padding: t.$gap * 2;
+  background-color: t.$canvas;
+  color: t.$ink;
   background-image: url(https://example.com/grid.svg); // URL must stay non-comment
 }
 
 .shell {
   max-width: 56rem;
   margin: 0 auto;
+  @include m.clearfix;
 }
 
 .dial {
-  background-color: $surface;
-  border: 1px solid #cbd5e1;
-  border-radius: 0.5rem;
-  padding: $gap;
+  @include m.card(t.$surface, m.rem(20));
+  @include m.focus-ring(false);
 
   &:hover {
-    border-color: $sun-amber;
+    border-color: t.$sun-amber;
   }
 
   &--active {
-    box-shadow: 0 0 0 2px $sun-gold;
+    box-shadow: 0 0 0 2px t.$sun-gold;
   }
 
   &__ring {
-    width: 10rem;
-    height: 10rem;
+    width: m.rem(160);
+    height: m.rem(160);
     border-radius: 50%;
-    border: 2px solid $ink;
+    border: 2px solid t.$ink;
   }
 
   &__arc {
-    border-top: 3px solid $sun-gold;
+    border-top: 3px solid t.$sun-gold;
   }
 }
 
 .station-list {
   list-style: none;
-  margin: $gap 0 0;
+  margin: t.$gap 0 0;
   padding: 0;
   display: grid;
-  gap: $gap * 0.5;
+  gap: t.$gap * 0.5;
 }
```

</details>

<details open>
<summary><b>web/solstice/scss/_mixins.scss</b> <code>(added, +0.6kB: -0 +32)</code></summary>

```diff
@@ -1,0 +1,32 @@
+// Reusable SCSS functions and mixins for Solstice
+@use "tokens" as t;
+
+@function rem($px) {
+  @return ($px / 16) * 1rem;
+}
+
+@mixin clearfix {
+  &::after {
+    content: "";
+    display: table;
+    clear: both;
+  }
+}
+
+@mixin card($bg: t.$surface, $pad: t.$gap) {
+  background-color: $bg;
+  border: 1px solid t.$border;
+  border-radius: t.$radius;
+  padding: $pad;
+}
+
+@mixin focus-ring($dark: false) {
+  &:focus-visible {
+    @if $dark == true {
+      outline: 2px solid t.$sun-gold;
+    } @else {
+      outline: 2px solid t.$sun-amber;
+    }
+    outline-offset: 2px;
+  }
+}
```

</details>

<details open>
<summary><b>web/solstice/scss/_tokens.scss</b> <code>(added, +372B: -0 +16)</code></summary>

```diff
@@ -1,0 +1,16 @@
+/*
+ * Solstice design tokens (SCSS module).
+ * Override defaults via `@forward "tokens" with (...)` or `@use ... with (...)`.
+ */
+
+// Palette
+$sun-gold: #f59e0b !default;
+$sun-amber: #b45309 !default;
+$canvas: #f8f5ef !default;
+$surface: #ffffff !default;
+$ink: #1e293b !default;
+$border: #cbd5e1 !default;
+
+// Spacing scale
+$gap: 1rem !default;
+$radius: 0.5rem !default;
```

</details>
