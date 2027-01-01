### Diff Summary

**12 files changed**: **-443** deletions, **+675** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `web/meridian/Makefile` | `197B` | -1 | +1 |
| `web/meridian/README.md` | `1kB +141B` | -2 | +4 |
| `web/meridian/archive.html` | `4.6kB +52B` | -0 | +1 |
| `web/meridian/index.html` | `6kB +52B` | -0 | +1 |
| `web/meridian/sitemap.xml` | `0.6kB +173B` | -0 | +6 |
| `web/meridian/styles.css` | `350B −8kB` | -440 | +7 |
| `web/meridian/css/components.css` | `added, +6kB` | -0 | +312 |
| `web/meridian/css/layout.css` | `added, +1.8kB` | -0 | +104 |
| `web/meridian/css/print.css` | `added, +0.6kB` | -0 | +33 |
| `web/meridian/css/reset.css` | `added, +0.7kB` | -0 | +45 |
| `web/meridian/css/tokens.css` | `added, +1.5kB` | -0 | +58 |
| `web/meridian/report.html` | `added, +4.4kB` | -0 | +103 |

<details open>
<summary><b>web/meridian/Makefile</b> <code>(197B: -1 +1)</code></summary>

```diff
@@ -1,5 +1,5 @@
-STAGE = 4
+STAGE = 5
 PYTHON ?= python3
 PORT ?= 8080
 
 .PHONY: verify serve clean
```

</details>

<details open>
<summary><b>web/meridian/README.md</b> <code>(1kB +141B: -2 +4)</code></summary>

```diff
@@ -5,14 +5,16 @@
 ## Files
 
 - `index.html` — Primary observation log with hero plate, three featured entries, and accessibility landmarks.
 - `archive.html` — Ephemeris observation table and collapsible instrument logs.
-- `styles.css` — Dark/light theme tokens, `@supports (color: oklch(...))`, `@keyframes`, and responsive layout.
+- `report.html` — Validated HTML5 observation submission form.
+- `styles.css` — `@layer` and `@import` entry stylesheet loading `css/*.css`.
+- `css/{reset,tokens,layout,components,print}.css` — Modular layered stylesheets including print overrides.
 - `assets/emblem.svg` — `currentColor`-adaptive meridian observatory vector emblem.
 - `assets/{hero-dome.jpg,lunar-transit.png,comet-plate.jpg}` — Editorial astronomy illustrations.
 - `feed.xml` — Atom 1.0 syndication feed with `<![CDATA[...]]>` summaries.
 - `sitemap.xml` — XML sitemap for site pages.
 - `Makefile` — Verification (`make verify`) and local preview (`make serve`).
 
 ## Current stage
 
-Stage 4 — dark/light theming, motion with reduced-motion respect, accessibility polish, and Log 043.
+Stage 5 — modular CSS `@layer` split, print stylesheet, and observation report form (`report.html`).
```

</details>

<details open>
<summary><b>web/meridian/archive.html</b> <code>(4.6kB +52B: -0 +1)</code></summary>

```diff
@@ -24,8 +24,9 @@
       <nav aria-label="Primary">
         <ul class="nav-list">
           <li><a href="index.html">Journal</a></li>
           <li><a href="archive.html" aria-current="page">Archive</a></li>
+          <li><a href="report.html">Report</a></li>
           <li><a href="feed.xml">Feed</a></li>
         </ul>
       </nav>
     </div>
```

</details>

<details open>
<summary><b>web/meridian/index.html</b> <code>(6kB +52B: -0 +1)</code></summary>

```diff
@@ -25,8 +25,9 @@
       <nav aria-label="Primary">
         <ul class="nav-list">
           <li><a href="index.html" aria-current="page">Journal</a></li>
           <li><a href="archive.html">Archive</a></li>
+          <li><a href="report.html">Report</a></li>
           <li><a href="feed.xml">Feed</a></li>
         </ul>
       </nav>
     </div>
```

</details>

<details open>
<summary><b>web/meridian/sitemap.xml</b> <code>(0.6kB +173B: -0 +6)</code></summary>

```diff
@@ -12,5 +12,11 @@
     <lastmod>2027-01-01</lastmod>
     <changefreq>weekly</changefreq>
     <priority>0.8</priority>
   </url>
+  <url>
+    <loc>https://meridian.example.org/report.html</loc>
+    <lastmod>2027-01-01</lastmod>
+    <changefreq>monthly</changefreq>
+    <priority>0.6</priority>
+  </url>
 </urlset>
```

</details>

<details open>
<summary><b>web/meridian/styles.css</b> <code>(350B −8kB: -440 +7)</code></summary>

```diff
@@ -1,442 +1,9 @@
-/* Meridian Observatory — Stage 4 semantic tokens, dark theme, motion, and accessibility */
+/* Meridian Observatory — Stage 5 layered stylesheet entry point */
 
-:root {
-  color-scheme: light dark;
-  --surface-canvas: #f6f4ee;
-  --surface-card: #fffdf8;
-  --surface-subtle: #ede9df;
-  --ink-primary: #182032;
-  --ink-secondary: #3a4559;
-  --ink-muted: #5e6a80;
-  --accent-primary: #1d3f66;
-  --accent-gold: #9a6c22;
-  --focus-ring: #c88d2c;
-  --border-subtle: #d7d2c6;
-  --font-serif: Georgia, "Times New Roman", serif;
-  --font-sans: system-ui, -apple-system, BlinkMacSystemFont, sans-serif;
-  --radius-md: 0.75rem;
-  --space-sm: 0.75rem;
-  --space-md: 1.25rem;
-  --space-lg: 2.25rem;
-  --space-xl: 3.5rem;
-  --shadow-card: 0 6px 20px rgba(24, 32, 50, 0.08);
-}
+@layer reset, tokens, layout, components, print;
 
-@supports (color: oklch(0% 0 0)) {
-  :root {
-    --accent-gold: oklch(57% 0.12 72);
-    --focus-ring: oklch(68% 0.15 76);
-  }
-}
-
-@media (prefers-color-scheme: dark) {
-  :root:not([data-theme="light"]) {
-    --surface-canvas: #0f1422;
-    --surface-card: #161d31;
-    --surface-subtle: #1f2842;
-    --ink-primary: #eef1f7;
-    --ink-secondary: #c5cde0;
-    --ink-muted: #93a0be;
-    --accent-primary: #8eb8ea;
-    --accent-gold: #e3b65e;
-    --border-subtle: #2c385a;
-    --shadow-card: 0 8px 28px rgba(4, 7, 16, 0.45);
-  }
-}
-
-:root[data-theme="dark"] {
-  --surface-canvas: #0f1422;
-  --surface-card: #161d31;
-  --surface-subtle: #1f2842;
-  --ink-primary: #eef1f7;
-  --ink-secondary: #c5cde0;
-  --ink-muted: #93a0be;
-  --accent-primary: #8eb8ea;
-  --accent-gold: #e3b65e;
-  --border-subtle: #2c385a;
-  --shadow-card: 0 8px 28px rgba(4, 7, 16, 0.45);
-}
-
-@keyframes meridian-rise {
-  from {
-    opacity: 0;
-    transform: translateY(10px);
-  }
-  to {
-    opacity: 1;
-    transform: translateY(0);
-  }
-}
-
-*,
-*::before,
-*::after {
-  box-sizing: border-box;
-}
-
-body {
-  margin: 0;
-  font-family: var(--font-serif);
-  line-height: 1.65;
-  color: var(--ink-primary);
-  background-color: var(--surface-canvas);
-}
-
-img {
-  display: block;
-  max-width: 100%;
-  height: auto;
-}
-
-a {
-  color: var(--accent-primary);
-  text-underline-offset: 0.18em;
-}
-
-a:hover {
-  color: var(--accent-gold);
-}
-
-:focus-visible {
-  outline: 2px solid var(--focus-ring);
-  outline-offset: 3px;
-}
-
-.skip-link {
-  position: absolute;
-  left: -9999px;
-  top: 0;
-  padding: 0.6rem 1rem;
-  background-color: var(--ink-primary);
-  color: var(--surface-canvas);
-  font-family: var(--font-sans);
-  font-weight: 600;
-  z-index: 100;
-}
-
-.skip-link:focus {
-  left: 0.75rem;
-  top: 0.75rem;
-}
-
-.container {
-  max-width: 1040px;
-  margin: 0 auto;
-  padding: 0 var(--space-md);
-}
-
-.site-header {
-  border-bottom: 1px solid var(--border-subtle);
-  padding: var(--space-md) 0;
-  background-color: var(--surface-card);
-}
-
-.header-inner {
-  display: flex;
-  flex-wrap: wrap;
-  align-items: center;
-  justify-content: space-between;
-  gap: var(--space-md);
-}
-
-.brand {
-  display: flex;
-  align-items: center;
-  gap: var(--space-sm);
-}
-
-.brand-emblem {
-  width: 44px;
-  height: 44px;
-  flex-shrink: 0;
-}
-
-.brand-name {
-  font-size: 1.35rem;
-  font-weight: 700;
-  text-decoration: none;
-  color: var(--ink-primary);
-}
-
-.brand-tagline {
-  margin: 0.15rem 0 0;
-  font-family: var(--font-sans);
-  font-size: 0.8rem;
-  color: var(--ink-muted);
-}
-
-.nav-list {
-  display: flex;
-  gap: var(--space-md);
-  list-style: none;
-  margin: 0;
-  padding: 0;
-  font-family: var(--font-sans);
-  font-weight: 500;
-}
-
-.nav-list a {
-  text-decoration: none;
-}
-
-.nav-list a[aria-current="page"] {
-  color: var(--accent-gold);
-  border-bottom: 2px solid var(--accent-gold);
-  padding-bottom: 0.15rem;
-}
-
-.hero,
-.page-intro {
-  padding: var(--space-xl) 0 var(--space-lg);
-  border-bottom: 1px solid var(--border-subtle);
-  animation: meridian-rise 420ms ease-out both;
-}
-
-.hero {
-  display: grid;
-  gap: var(--space-lg);
-}
-
-.hero h1,
-.page-intro h1 {
-  margin: 0.4rem 0 var(--space-sm);
-  font-size: clamp(1.9rem, 4vw, 2.9rem);
-  line-height: 1.15;
-}
-
-.eyebrow {
-  margin: 0;
-  font-family: var(--font-sans);
-  font-size: 0.78rem;
-  font-weight: 600;
-  text-transform: uppercase;
-  letter-spacing: 0.1em;
-  color: var(--accent-gold);
-}
-
-.lead {
-  max-width: 62ch;
-  margin: 0;
-  font-size: clamp(1rem, 1.8vw, 1.18rem);
-  color: var(--ink-secondary);
-}
-
-.station-stats {
-  display: flex;
-  flex-wrap: wrap;
-  gap: var(--space-lg);
-  margin: var(--space-md) 0 0;
-  padding-top: var(--space-md);
-  border-top: 1px solid var(--border-subtle);
-  font-family: var(--font-sans);
-}
-
-.station-stats dt {
-  font-size: 0.72rem;
-  text-transform: uppercase;
-  letter-spacing: 0.08em;
-  color: var(--ink-muted);
-}
-
-.station-stats dd {
-  margin: 0.15rem 0 0;
-  font-size: 1.1rem;
-  font-weight: 600;
-  color: var(--ink-primary);
-}
-
-.hero-figure,
-.card-figure {
-  margin: 0;
-}
-
-.hero-figure img {
-  width: 100%;
-  border-radius: var(--radius-md);
-  box-shadow: var(--shadow-card);
-}
-
-figcaption {
-  margin-top: 0.5rem;
-  font-family: var(--font-sans);
-  font-size: 0.8rem;
-  color: var(--ink-muted);
-}
-
-.logs,
-.archive-section {
-  padding: var(--space-lg) 0;
-}
-
-.section-heading {
-  display: flex;
-  flex-wrap: wrap;
-  align-items: baseline;
-  justify-content: space-between;
-  gap: var(--space-sm);
-  margin-bottom: var(--space-md);
-}
-
-.section-heading h2,
-.archive-section h2 {
-  margin: 0 0 var(--space-sm);
-  font-size: clamp(1.35rem, 2.5vw, 1.75rem);
-}
-
-.section-link {
-  font-family: var(--font-sans);
-  font-size: 0.9rem;
-  text-decoration: none;
-}
-
-.section-link::after {
-  content: " \2192";
-}
-
-.card-grid {
-  display: grid;
-  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
-  gap: var(--space-lg);
-}
-
-.log-card {
-  background-color: var(--surface-card);
-  border: 1px solid var(--border-subtle);
-  border-radius: var(--radius-md);
-  overflow: hidden;
-  box-shadow: var(--shadow-card);
-  animation: meridian-rise 480ms ease-out both;
-}
-
-.log-card[data-featured="true"] {
-  border-color: var(--accent-gold);
-}
-
-.log-card:has(a:hover) {
-  border-color: var(--accent-primary);
-}
-
-.card-figure img {
-  width: 100%;
-  aspect-ratio: 4 / 3;
-  object-fit: cover;
-}
-
-.card-figure figcaption {
-  padding: 0 var(--space-md);
-}
-
-.card-body {
-  padding: var(--space-sm) var(--space-md) var(--space-md);
-}
-
-.card-body h3 {
-  margin: 0.35rem 0 0.5rem;
-  font-size: 1.25rem;
-  line-height: 1.3;
-}
-
-.meta {
-  margin: 0;
-  font-family: var(--font-sans);
-  font-size: 0.78rem;
-  font-weight: 600;
-  color: var(--accent-gold);
-}
-
-.table-wrap {
-  overflow-x: auto;
-  border: 1px solid var(--border-subtle);
-  border-radius: var(--radius-md);
-  background-color: var(--surface-card);
-}
-
-.data-table {
-  width: 100%;
-  border-collapse: collapse;
-  font-family: var(--font-sans);
-  font-size: 0.92rem;
-}
-
-.data-table th,
-.data-table td {
-  padding: 0.85rem 1rem;
-  text-align: left;
-  border-bottom: 1px solid var(--border-subtle);
-}
-
-.data-table thead th {
-  background-color: var(--surface-subtle);
-  font-size: 0.78rem;
-  text-transform: uppercase;
-  letter-spacing: 0.06em;
-  color: var(--ink-secondary);
-}
-
-.data-table tbody tr:last-child td {
-  border-bottom: 0;
-}
-
-details {
-  margin-bottom: var(--space-sm);
-  padding: var(--space-sm) var(--space-md);
-  border: 1px solid var(--border-subtle);
-  border-radius: var(--radius-md);
-  background-color: var(--surface-card);
-}
-
-summary {
-  cursor: pointer;
-  font-family: var(--font-sans);
-  font-weight: 600;
-  color: var(--ink-primary);
-}
-
-.site-footer {
-  margin-top: var(--space-lg);
-  border-top: 1px solid var(--border-subtle);
-  padding: var(--space-md) 0;
-  font-family: var(--font-sans);
-  font-size: 0.85rem;
-  color: var(--ink-muted);
-}
-
-.footer-inner {
-  display: flex;
-  flex-wrap: wrap;
-  justify-content: space-between;
-  gap: var(--space-sm);
-}
-
-@media (max-width: 768px) {
-  .hero,
-  .page-intro {
-    padding: var(--space-lg) 0 var(--space-md);
-  }
-
-  .header-inner {
-    flex-direction: column;
-    align-items: flex-start;
-  }
-
-  .station-stats {
-    gap: var(--space-md);
-  }
-}
-
-@media (min-width: 1080px) {
-  .hero {
-    grid-template-columns: 1fr 1.15fr;
-    align-items: center;
-  }
-}
-
-@media (prefers-reduced-motion: reduce) {
-  *,
-  *::before,
-  *::after {
-    animation-duration: 0.01ms !important;
-    animation-iteration-count: 1 !important;
-    transition-duration: 0.01ms !important;
-  }
-}
+@import url("css/reset.css") layer(reset);
+@import url("css/tokens.css") layer(tokens);
+@import url("css/layout.css") layer(layout);
+@import url("css/components.css") layer(components);
+@import url("css/print.css") layer(print);
```

</details>

<details open>
<summary><b>web/meridian/css/components.css</b> <code>(added, +6kB: -0 +312)</code></summary>

```diff
@@ -1,0 +1,312 @@
+/* Brand header, cards, data tables, disclosures, and observation report form */
+
+.skip-link {
+  position: absolute;
+  left: -9999px;
+  top: 0;
+  padding: 0.6rem 1rem;
+  background-color: var(--ink-primary);
+  color: var(--surface-canvas);
+  font-family: var(--font-sans);
+  font-weight: 600;
+  z-index: 100;
+}
+
+.skip-link:focus {
+  left: 0.75rem;
+  top: 0.75rem;
+}
+
+.brand {
+  display: flex;
+  align-items: center;
+  gap: var(--space-sm);
+}
+
+.brand-emblem {
+  width: 44px;
+  height: 44px;
+  flex-shrink: 0;
+}
+
+.brand-name {
+  font-size: 1.35rem;
+  font-weight: 700;
+  text-decoration: none;
+  color: var(--ink-primary);
+}
+
+.brand-tagline {
+  margin: 0.15rem 0 0;
+  font-family: var(--font-sans);
+  font-size: 0.8rem;
+  color: var(--ink-muted);
+}
+
+.nav-list {
+  display: flex;
+  gap: var(--space-md);
+  list-style: none;
+  margin: 0;
+  padding: 0;
+  font-family: var(--font-sans);
+  font-weight: 500;
+}
+
+.nav-list a {
+  text-decoration: none;
+}
+
+.nav-list a[aria-current="page"] {
+  color: var(--accent-gold);
+  border-bottom: 2px solid var(--accent-gold);
+  padding-bottom: 0.15rem;
+}
+
+.hero h1,
+.page-intro h1 {
+  margin: 0.4rem 0 var(--space-sm);
+  font-size: clamp(1.9rem, 4vw, 2.9rem);
+  line-height: 1.15;
+}
+
+.eyebrow {
+  margin: 0;
+  font-family: var(--font-sans);
+  font-size: 0.78rem;
+  font-weight: 600;
+  text-transform: uppercase;
+  letter-spacing: 0.1em;
+  color: var(--accent-gold);
+}
+
+.lead {
+  max-width: 62ch;
+  margin: 0;
+  font-size: clamp(1rem, 1.8vw, 1.18rem);
+  color: var(--ink-secondary);
+}
+
+.station-stats {
+  display: flex;
+  flex-wrap: wrap;
+  gap: var(--space-lg);
+  margin: var(--space-md) 0 0;
+  padding-top: var(--space-md);
+  border-top: 1px solid var(--border-subtle);
+  font-family: var(--font-sans);
+}
+
+.station-stats dt {
+  font-size: 0.72rem;
+  text-transform: uppercase;
+  letter-spacing: 0.08em;
+  color: var(--ink-muted);
+}
+
+.station-stats dd {
+  margin: 0.15rem 0 0;
+  font-size: 1.1rem;
+  font-weight: 600;
+  color: var(--ink-primary);
+}
+
+.hero-figure,
+.card-figure {
+  margin: 0;
+}
+
+.hero-figure img {
+  width: 100%;
+  border-radius: var(--radius-md);
+  box-shadow: var(--shadow-card);
+}
+
+figcaption {
+  margin-top: 0.5rem;
+  font-family: var(--font-sans);
+  font-size: 0.8rem;
+  color: var(--ink-muted);
+}
+
+.section-heading h2,
+.archive-section h2,
+.report-section h2 {
+  margin: 0 0 var(--space-sm);
+  font-size: clamp(1.35rem, 2.5vw, 1.75rem);
+}
+
+.section-link {
+  font-family: var(--font-sans);
+  font-size: 0.9rem;
+  text-decoration: none;
+}
+
+.section-link::after {
+  content: " \2192";
+}
+
+.log-card {
+  background-color: var(--surface-card);
+  border: 1px solid var(--border-subtle);
+  border-radius: var(--radius-md);
+  overflow: hidden;
+  box-shadow: var(--shadow-card);
+  animation: meridian-rise 480ms ease-out both;
+}
+
+.log-card[data-featured="true"] {
+  border-color: var(--accent-gold);
+}
+
+.log-card:has(a:hover) {
+  border-color: var(--accent-primary);
+}
+
+.card-figure img {
+  width: 100%;
+  aspect-ratio: 4 / 3;
+  object-fit: cover;
+}
+
+.card-figure figcaption {
+  padding: 0 var(--space-md);
+}
+
+.card-body {
+  padding: var(--space-sm) var(--space-md) var(--space-md);
+}
+
+.card-body h3 {
+  margin: 0.35rem 0 0.5rem;
+  font-size: 1.25rem;
+  line-height: 1.3;
+}
+
+.meta {
+  margin: 0;
+  font-family: var(--font-sans);
+  font-size: 0.78rem;
+  font-weight: 600;
+  color: var(--accent-gold);
+}
+
+.table-wrap {
+  overflow-x: auto;
+  border: 1px solid var(--border-subtle);
+  border-radius: var(--radius-md);
+  background-color: var(--surface-card);
+}
+
+.data-table {
+  width: 100%;
+  border-collapse: collapse;
+  font-family: var(--font-sans);
+  font-size: 0.92rem;
+}
+
+.data-table th,
+.data-table td {
+  padding: 0.85rem 1rem;
+  text-align: left;
+  border-bottom: 1px solid var(--border-subtle);
+}
+
+.data-table thead th {
+  background-color: var(--surface-subtle);
+  font-size: 0.78rem;
+  text-transform: uppercase;
+  letter-spacing: 0.06em;
+  color: var(--ink-secondary);
+}
+
+.data-table tbody tr:last-child td {
+  border-bottom: 0;
+}
+
+details {
+  margin-bottom: var(--space-sm);
+  padding: var(--space-sm) var(--space-md);
+  border: 1px solid var(--border-subtle);
+  border-radius: var(--radius-md);
+  background-color: var(--surface-card);
+}
+
+summary {
+  cursor: pointer;
+  font-family: var(--font-sans);
+  font-weight: 600;
+  color: var(--ink-primary);
+}
+
+.report-form {
+  max-width: 680px;
+  display: grid;
+  gap: var(--space-md);
+}
+
+.report-form fieldset {
+  margin: 0;
+  padding: var(--space-md);
+  border: 1px solid var(--border-subtle);
+  border-radius: var(--radius-md);
+  background-color: var(--surface-card);
+  display: grid;
+  gap: var(--space-sm);
+}
+
+.report-form legend {
+  padding: 0 0.4rem;
+  font-family: var(--font-sans);
+  font-weight: 600;
+  color: var(--accent-gold);
+}
+
+.field {
+  display: grid;
+  gap: 0.3rem;
+}
+
+.field label {
+  font-family: var(--font-sans);
+  font-size: 0.88rem;
+  font-weight: 600;
+  color: var(--ink-primary);
+}
+
+.field input,
+.field select,
+.field textarea {
+  width: 100%;
+  padding: 0.6rem 0.75rem;
+  border: 1px solid var(--border-subtle);
+  border-radius: 0.45rem;
+  font-family: var(--font-sans);
+  font-size: 0.95rem;
+  color: var(--ink-primary);
+  background-color: var(--surface-canvas);
+}
+
+.field-hint {
+  margin: 0;
+  font-family: var(--font-sans);
+  font-size: 0.78rem;
+  color: var(--ink-muted);
+}
+
+.btn-primary {
+  justify-self: start;
+  padding: 0.7rem 1.35rem;
+  border: 0;
+  border-radius: 0.5rem;
+  font-family: var(--font-sans);
+  font-size: 0.95rem;
+  font-weight: 600;
+  color: var(--surface-canvas);
+  background-color: var(--accent-primary);
+  cursor: pointer;
+}
+
+.btn-primary:hover {
+  background-color: var(--accent-gold);
+}
```

</details>

<details open>
<summary><b>web/meridian/css/layout.css</b> <code>(added, +1.8kB: -0 +104)</code></summary>

```diff
@@ -1,0 +1,104 @@
+/* Page framing, responsive grid layout, and entrance keyframes */
+
+@keyframes meridian-rise {
+  from {
+    opacity: 0;
+    transform: translateY(10px);
+  }
+  to {
+    opacity: 1;
+    transform: translateY(0);
+  }
+}
+
+.container {
+  max-width: 1040px;
+  margin: 0 auto;
+  padding: 0 var(--space-md);
+}
+
+.site-header {
+  border-bottom: 1px solid var(--border-subtle);
+  padding: var(--space-md) 0;
+  background-color: var(--surface-card);
+}
+
+.header-inner {
+  display: flex;
+  flex-wrap: wrap;
+  align-items: center;
+  justify-content: space-between;
+  gap: var(--space-md);
+}
+
+.hero,
+.page-intro {
+  padding: var(--space-xl) 0 var(--space-lg);
+  border-bottom: 1px solid var(--border-subtle);
+  animation: meridian-rise 420ms ease-out both;
+}
+
+.hero {
+  display: grid;
+  gap: var(--space-lg);
+}
+
+.logs,
+.archive-section,
+.report-section {
+  padding: var(--space-lg) 0;
+}
+
+.section-heading {
+  display: flex;
+  flex-wrap: wrap;
+  align-items: baseline;
+  justify-content: space-between;
+  gap: var(--space-sm);
+  margin-bottom: var(--space-md);
+}
+
+.card-grid {
+  display: grid;
+  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
+  gap: var(--space-lg);
+}
+
+.site-footer {
+  margin-top: var(--space-lg);
+  border-top: 1px solid var(--border-subtle);
+  padding: var(--space-md) 0;
+  font-family: var(--font-sans);
+  font-size: 0.85rem;
+  color: var(--ink-muted);
+}
+
+.footer-inner {
+  display: flex;
+  flex-wrap: wrap;
+  justify-content: space-between;
+  gap: var(--space-sm);
+}
+
+@media (max-width: 768px) {
+  .hero,
+  .page-intro {
+    padding: var(--space-lg) 0 var(--space-md);
+  }
+
+  .header-inner {
+    flex-direction: column;
+    align-items: flex-start;
+  }
+
+  .station-stats {
+    gap: var(--space-md);
+  }
+}
+
+@media (min-width: 1080px) {
+  .hero {
+    grid-template-columns: 1fr 1.15fr;
+    align-items: center;
+  }
+}
```

</details>

<details open>
<summary><b>web/meridian/css/print.css</b> <code>(added, +0.6kB: -0 +33)</code></summary>

```diff
@@ -1,0 +1,33 @@
+/* Print stylesheet for archival almanac handouts */
+
+@media print {
+  :root {
+    --surface-canvas: #ffffff !important;
+    --surface-card: #ffffff !important;
+    --ink-primary: #000000 !important;
+    --ink-secondary: #222222 !important;
+    --ink-muted: #444444 !important;
+    --border-subtle: #999999 !important;
+  }
+
+  .skip-link,
+  .nav-list,
+  .btn-primary {
+    display: none !important;
+  }
+
+  body {
+    font-size: 11pt;
+  }
+
+  .log-card,
+  .hero-figure img {
+    box-shadow: none !important;
+    break-inside: avoid;
+  }
+
+  a[href^="http"]::after {
+    content: " (" attr(href) ")";
+    font-size: 0.85em;
+  }
+}
```

</details>

<details open>
<summary><b>web/meridian/css/reset.css</b> <code>(added, +0.7kB: -0 +45)</code></summary>

```diff
@@ -1,0 +1,45 @@
+/* Base element reset and reduced-motion safeguards */
+
+*,
+*::before,
+*::after {
+  box-sizing: border-box;
+}
+
+body {
+  margin: 0;
+  font-family: var(--font-serif);
+  line-height: 1.65;
+  color: var(--ink-primary);
+  background-color: var(--surface-canvas);
+}
+
+img {
+  display: block;
+  max-width: 100%;
+  height: auto;
+}
+
+a {
+  color: var(--accent-primary);
+  text-underline-offset: 0.18em;
+}
+
+a:hover {
+  color: var(--accent-gold);
+}
+
+:focus-visible {
+  outline: 2px solid var(--focus-ring);
+  outline-offset: 3px;
+}
+
+@media (prefers-reduced-motion: reduce) {
+  *,
+  *::before,
+  *::after {
+    animation-duration: 0.01ms !important;
+    animation-iteration-count: 1 !important;
+    transition-duration: 0.01ms !important;
+  }
+}
```

</details>

<details open>
<summary><b>web/meridian/css/tokens.css</b> <code>(added, +1.5kB: -0 +58)</code></summary>

```diff
@@ -1,0 +1,58 @@
+/* Semantic design tokens and light/dark color-scheme overrides */
+
+:root {
+  color-scheme: light dark;
+  --surface-canvas: #f6f4ee;
+  --surface-card: #fffdf8;
+  --surface-subtle: #ede9df;
+  --ink-primary: #182032;
+  --ink-secondary: #3a4559;
+  --ink-muted: #5e6a80;
+  --accent-primary: #1d3f66;
+  --accent-gold: #9a6c22;
+  --focus-ring: #c88d2c;
+  --border-subtle: #d7d2c6;
+  --font-serif: Georgia, "Times New Roman", serif;
+  --font-sans: system-ui, -apple-system, BlinkMacSystemFont, sans-serif;
+  --radius-md: 0.75rem;
+  --space-sm: 0.75rem;
+  --space-md: 1.25rem;
+  --space-lg: 2.25rem;
+  --space-xl: 3.5rem;
+  --shadow-card: 0 6px 20px rgba(24, 32, 50, 0.08);
+}
+
+@supports (color: oklch(0% 0 0)) {
+  :root {
+    --accent-gold: oklch(57% 0.12 72);
+    --focus-ring: oklch(68% 0.15 76);
+  }
+}
+
+@media (prefers-color-scheme: dark) {
+  :root:not([data-theme="light"]) {
+    --surface-canvas: #0f1422;
+    --surface-card: #161d31;
+    --surface-subtle: #1f2842;
+    --ink-primary: #eef1f7;
+    --ink-secondary: #c5cde0;
+    --ink-muted: #93a0be;
+    --accent-primary: #8eb8ea;
+    --accent-gold: #e3b65e;
+    --border-subtle: #2c385a;
+    --shadow-card: 0 8px 28px rgba(4, 7, 16, 0.45);
+  }
+}
+
+:root[data-theme="dark"] {
+  --surface-canvas: #0f1422;
+  --surface-card: #161d31;
+  --surface-subtle: #1f2842;
+  --ink-primary: #eef1f7;
+  --ink-secondary: #c5cde0;
+  --ink-muted: #93a0be;
+  --accent-primary: #8eb8ea;
+  --accent-gold: #e3b65e;
+  --border-subtle: #2c385a;
+  --shadow-card: 0 8px 28px rgba(4, 7, 16, 0.45);
+}
```

</details>

<details open>
<summary><b>web/meridian/report.html</b> <code>(added, +4.4kB: -0 +103)</code></summary>

```diff
@@ -1,0 +1,103 @@
+<!DOCTYPE html>
+<html lang="en">
+<head>
+  <meta charset="utf-8">
+  <meta name="viewport" content="width=device-width, initial-scale=1">
+  <meta name="color-scheme" content="light dark">
+  <title>Submit Report &mdash; Meridian Observatory</title>
+  <meta name="description" content="Submit an amateur transit, seeing, or comet observation report to Meridian Observatory.">
+  <link rel="alternate" type="application/atom+xml" title="Meridian Observatory Feed" href="feed.xml">
+  <link rel="stylesheet" href="styles.css">
+</head>
+<body>
+  <a class="skip-link" href="#content">Skip to main content</a>
+
+  <header class="site-header">
+    <div class="container header-inner">
+      <div class="brand">
+        <img class="brand-emblem" src="assets/emblem.svg" alt="Meridian Observatory dome emblem" width="44" height="44">
+        <div>
+          <a class="brand-name" href="index.html">Meridian Observatory</a>
+          <p class="brand-tagline">47&deg;36&prime;N &middot; Seasonal Skywatching Almanac</p>
+        </div>
+      </div>
+      <nav aria-label="Primary">
+        <ul class="nav-list">
+          <li><a href="index.html">Journal</a></li>
+          <li><a href="archive.html">Archive</a></li>
+          <li><a href="report.html" aria-current="page">Report</a></li>
+          <li><a href="feed.xml">Feed</a></li>
+        </ul>
+      </nav>
+    </div>
+  </header>
+
+  <main id="content" class="container">
+    <section class="page-intro">
+      <p class="eyebrow">Observer Dispatch</p>
+      <h1>Submit an Observation Report</h1>
+      <p class="lead">
+        Log a visual transit, occultation timing, or transient sky note for inclusion
+        in the seasonal almanac ledger.
+      </p>
+    </section>
+
+    <section class="report-section" aria-labelledby="form-heading">
+      <h2 id="form-heading">Observation Form</h2>
+      <form class="report-form" action="report.html" method="get">
+        <fieldset>
+          <legend>Observer Details</legend>
+          <div class="field">
+            <label for="observer-name">Observer name</label>
+            <input id="observer-name" name="name" type="text" required autocomplete="name">
+          </div>
+          <div class="field">
+            <label for="observer-email">Contact email</label>
+            <input id="observer-email" name="email" type="email" required autocomplete="email" aria-describedby="email-hint">
+            <p id="email-hint" class="field-hint">Used only to verify ambiguous transit timings.</p>
+          </div>
+        </fieldset>
+
+        <fieldset>
+          <legend>Target &amp; Conditions</legend>
+          <div class="field">
+            <label for="target-name">Target designation</label>
+            <input id="target-name" name="target" type="text" required placeholder="e.g. C/2026 R4 or NGC 891">
+          </div>
+          <div class="field">
+            <label for="obs-date">Observation date (UTC)</label>
+            <input id="obs-date" name="date" type="date" required>
+          </div>
+          <div class="field">
+            <label for="obs-time">Transit time (HH:MM UTC)</label>
+            <input id="obs-time" name="time" type="text" pattern="[0-2][0-9]:[0-5][0-9]" placeholder="22:18" aria-describedby="time-hint">
+            <p id="time-hint" class="field-hint">24-hour UTC format, rounded to the nearest minute.</p>
+          </div>
+          <div class="field">
+            <label for="seeing-scale">Seeing rating</label>
+            <select id="seeing-scale" name="seeing">
+              <option value="excellent">Excellent (&le; 1.0&Prime;)</option>
+              <option value="good" selected>Good (1.1&Prime;&ndash;1.8&Prime;)</option>
+              <option value="fair">Fair (1.9&Prime;&ndash;2.8&Prime;)</option>
+              <option value="poor">Poor (&gt; 2.8&Prime;)</option>
+            </select>
+          </div>
+          <div class="field">
+            <label for="obs-notes">Field notes</label>
+            <textarea id="obs-notes" name="notes" rows="5" placeholder="Eyepiece, transparency, terminator or tail remarks..."></textarea>
+          </div>
+        </fieldset>
+
+        <button class="btn-primary" type="submit">Log Report</button>
+      </form>
+    </section>
+  </main>
+
+  <footer class="site-footer">
+    <div class="container footer-inner">
+      <p>&copy; <time datetime="2027">2027</time> Meridian Observatory &mdash; Maintained in plain HTML, CSS, and XML.</p>
+      <p><a href="feed.xml">Atom Feed</a> &middot; <a href="sitemap.xml">Sitemap</a></p>
+    </div>
+  </footer>
+</body>
+</html>
```

</details>
