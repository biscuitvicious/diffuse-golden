### Diff Summary

**8 files changed**: **-26** deletions, **+159** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `web/meridian/Makefile` | `197B` | -1 | +1 |
| `web/meridian/README.md` | `0.9kB +87B` | -4 | +4 |
| `web/meridian/archive.html` | `4.6kB +0.6kB` | -5 | +16 |
| `web/meridian/feed.xml` | `1.9kB +431B` | -1 | +9 |
| `web/meridian/index.html` | `6kB +1kB` | -3 | +21 |
| `web/meridian/sitemap.xml` | `492B` | -2 | +2 |
| `web/meridian/styles.css` | `8kB +2kB` | -3 | +99 |
| `web/meridian/assets/emblem.svg` | `1kB +74B` | -7 | +7 |

<details open>
<summary><b>web/meridian/Makefile</b> <code>(197B: -1 +1)</code></summary>

```diff
@@ -1,5 +1,5 @@
-STAGE = 3
+STAGE = 4
 PYTHON ?= python3
 PORT ?= 8080
 
 .PHONY: verify serve clean
```

</details>

<details open>
<summary><b>web/meridian/README.md</b> <code>(0.9kB +87B: -4 +4)</code></summary>

```diff
@@ -3,16 +3,16 @@
 Static HTML5, CSS3, and XML skywatching almanac following `../SPEC.md`.
 
 ## Files
 
-- `index.html` — Primary observation log with hero plate and illustrated cards.
+- `index.html` — Primary observation log with hero plate, three featured entries, and accessibility landmarks.
 - `archive.html` — Ephemeris observation table and collapsible instrument logs.
-- `styles.css` — Design tokens, CSS Grid layout, and responsive `@media` breakpoints.
-- `assets/emblem.svg` — Hand-authored meridian observatory vector emblem.
+- `styles.css` — Dark/light theme tokens, `@supports (color: oklch(...))`, `@keyframes`, and responsive layout.
+- `assets/emblem.svg` — `currentColor`-adaptive meridian observatory vector emblem.
 - `assets/{hero-dome.jpg,lunar-transit.png,comet-plate.jpg}` — Editorial astronomy illustrations.
 - `feed.xml` — Atom 1.0 syndication feed with `<![CDATA[...]]>` summaries.
 - `sitemap.xml` — XML sitemap for site pages.
 - `Makefile` — Verification (`make verify`) and local preview (`make serve`).
 
 ## Current stage
 
-Stage 3 — `archive.html`, responsive breakpoints, and Atom 1.0 syndication feed.
+Stage 4 — dark/light theming, motion with reduced-motion respect, accessibility polish, and Log 043.
```

</details>

<details open>
<summary><b>web/meridian/archive.html</b> <code>(4.6kB +0.6kB: -5 +16)</code></summary>

```diff
@@ -2,14 +2,17 @@
 <html lang="en">
 <head>
   <meta charset="utf-8">
   <meta name="viewport" content="width=device-width, initial-scale=1">
+  <meta name="color-scheme" content="light dark">
   <title>Archive &mdash; Meridian Observatory</title>
   <meta name="description" content="Tabular ephemeris observations and instrument calibration notes.">
   <link rel="alternate" type="application/atom+xml" title="Meridian Observatory Feed" href="feed.xml">
   <link rel="stylesheet" href="styles.css">
 </head>
 <body>
+  <a class="skip-link" href="#content">Skip to main content</a>
+
   <header class="site-header">
     <div class="container header-inner">
       <div class="brand">
         <img class="brand-emblem" src="assets/emblem.svg" alt="Meridian Observatory dome emblem" width="44" height="44">

@@ -20,9 +23,9 @@
       </div>
       <nav aria-label="Primary">
         <ul class="nav-list">
           <li><a href="index.html">Journal</a></li>
-          <li><a href="archive.html">Archive</a></li>
+          <li><a href="archive.html" aria-current="page">Archive</a></li>
           <li><a href="feed.xml">Feed</a></li>
         </ul>
       </nav>
     </div>

@@ -56,28 +59,36 @@
               <th scope="col">Notes</th>
             </tr>
           </thead>
           <tbody>
+            <tr>
+              <td>043</td>
+              <td>Capella / Auriga drift</td>
+              <td><time datetime="2027-01-01">2027-01-01</time></td>
+              <td>23:12</td>
+              <td>1.0&Prime;</td>
+              <td>Thermal equilibrium reached; flat photometry (&plusmn;0.03 mag).</td>
+            </tr>
             <tr>
               <td>042</td>
               <td>Luna (Sinus Iridum)</td>
-              <td>2026-12-28</td>
+              <td><time datetime="2026-12-28">2026-12-28</time></td>
               <td>22:18</td>
               <td>1.2&Prime;</td>
               <td>Oblique terminator shadows crisp across Jura rim.</td>
             </tr>
             <tr>
               <td>041</td>
               <td>C/2026 R4 (Nord)</td>
-              <td>2026-12-21</td>
+              <td><time datetime="2026-12-21">2026-12-21</time></td>
               <td>04:06</td>
               <td>1.4&Prime;</td>
               <td>Ion tail 14&deg; divergent; slight dawn twilight interference.</td>
             </tr>
             <tr>
               <td>040</td>
               <td>NGC 891</td>
-              <td>2026-12-14</td>
+              <td><time datetime="2026-12-14">2026-12-14</time></td>
               <td>21:54</td>
               <td>1.1&Prime;</td>
               <td>Edge-on dust lane resolved cleanly at 180&times;.</td>
             </tr>

@@ -98,9 +109,9 @@
       <details>
         <summary>Meridian Transit Clock Drift</summary>
         <p>
           PPS reference remained within &plusmn;4 ms across the 18-day run; siderostat
-          worm gear received light PTFE relubrication on 2026-12-10.
+          worm gear received light PTFE relubrication on <time datetime="2026-12-10">2026-12-10</time>.
         </p>
       </details>
     </section>
   </main>
```

</details>

<details open>
<summary><b>web/meridian/feed.xml</b> <code>(1.9kB +431B: -1 +9)</code></summary>

```diff
@@ -3,15 +3,23 @@
 <feed xmlns="http://www.w3.org/2005/Atom">
   <title>Meridian Observatory</title>
   <subtitle>Field notes, transit timings, and seasonal observation logs.</subtitle>
   <id>https://meridian.example.org/feed.xml</id>
-  <updated>2026-12-28T22:30:00Z</updated>
+  <updated>2027-01-01T06:00:00Z</updated>
   <link rel="self" type="application/atom+xml" href="https://meridian.example.org/feed.xml"/>
   <link rel="alternate" type="text/html" href="https://meridian.example.org/index.html"/>
   <author>
     <name>Meridian Observatory Staff</name>
   </author>
 
+  <entry>
+    <title>Log 043 — New Year Meridian Run &amp; Dome Thermal Equilibrium</title>
+    <id>urn:meridian:log:043</id>
+    <updated>2027-01-01T06:00:00Z</updated>
+    <link rel="alternate" type="text/html" href="https://meridian.example.org/index.html"/>
+    <summary type="html"><![CDATA[<p>Drift-scan photometry across <em>Auriga</em> held flat to within 0.03 mag at &minus;4&deg;C ambient.</p>]]></summary>
+  </entry>
+
   <entry>
     <title>Log 042 — Waxing Gibbous Lunar Transit &amp; Terminator Relief</title>
     <id>urn:meridian:log:042</id>
     <updated>2026-12-28T22:30:00Z</updated>
```

</details>

<details open>
<summary><b>web/meridian/index.html</b> <code>(6kB +1kB: -3 +21)</code></summary>

```diff
@@ -2,14 +2,17 @@
 <html lang="en">
 <head>
   <meta charset="utf-8">
   <meta name="viewport" content="width=device-width, initial-scale=1">
+  <meta name="color-scheme" content="light dark">
   <title>Meridian Observatory &mdash; Skywatching Almanac</title>
   <meta name="description" content="Field notes, transit timings, and seasonal observation logs from Meridian Observatory.">
   <link rel="alternate" type="application/atom+xml" title="Meridian Observatory Feed" href="feed.xml">
   <link rel="stylesheet" href="styles.css">
 </head>
 <body>
+  <a class="skip-link" href="#content">Skip to main content</a>
+
   <!-- Site masthead and primary navigation -->
   <header class="site-header">
     <div class="container header-inner">
       <div class="brand">

@@ -20,9 +23,9 @@
         </div>
       </div>
       <nav aria-label="Primary">
         <ul class="nav-list">
-          <li><a href="index.html">Journal</a></li>
+          <li><a href="index.html" aria-current="page">Journal</a></li>
           <li><a href="archive.html">Archive</a></li>
           <li><a href="feed.xml">Feed</a></li>
         </ul>
       </nav>

@@ -66,15 +69,30 @@
         <a class="section-link" href="archive.html">View full ephemeris archive</a>
       </div>
 
       <div class="card-grid">
+        <article class="log-card" data-featured="true">
+          <figure class="card-figure">
+            <img src="assets/hero-dome.jpg" alt="Observatory dome illuminated faintly under winter Milky Way" width="1280" height="720">
+            <figcaption>Plate IV &mdash; Zero-cloud transparency window over the east ridge.</figcaption>
+          </figure>
+          <div class="card-body">
+            <p class="meta">Log 043 &middot; <time datetime="2027-01-01">1 January 2027</time></p>
+            <h3>New Year Meridian Run &amp; Dome Thermal Equilibrium</h3>
+            <p>
+              Pre-dawn ambient temperature settled at &minus;4&deg;C with negligible dome
+              currents. Drift-scan photometry across Auriga held flat to within 0.03 mag.
+            </p>
+          </div>
+        </article>
+
         <article class="log-card">
           <figure class="card-figure">
             <img src="assets/lunar-transit.png" alt="Waxing gibbous moon rising above dark ridges with brass astrolabe arcs" width="1200" height="900">
             <figcaption>Plate II &mdash; Terminator elevation at 84% lunar illumination.</figcaption>
           </figure>
           <div class="card-body">
-            <p class="meta">Log 042 &middot; Ridge Station</p>
+            <p class="meta">Log 042 &middot; <time datetime="2026-12-28">28 December 2026</time></p>
             <h3>Waxing Gibbous Lunar Transit &amp; Terminator Relief</h3>
             <p>
               At 84% illumination, oblique light along Sinus Iridum revealed crisp terrace
               walls along the Jura Mountains. Faint haze dissipated shortly before meridian

@@ -88,9 +106,9 @@
             <img src="assets/comet-plate.jpg" alt="Luminous comet with cream dust tail and teal ion tail above dark evergreens" width="1200" height="900">
             <figcaption>Plate III &mdash; Wide-field sketch of dust and ion tail separation.</figcaption>
           </figure>
           <div class="card-body">
-            <p class="meta">Log 041 &middot; Refracting Dome East</p>
+            <p class="meta">Log 041 &middot; <time datetime="2026-12-21">21 December 2026</time></p>
             <h3>Northern Comet Apparition &amp; Ion Tail Separation</h3>
             <p>
               Low above the northern treeline, a pale teal ion tail diverged 14&deg; from
               the broader dust fan. Eight-minute exposures held tracking within 0.8&Prime;
```

</details>

<details open>
<summary><b>web/meridian/sitemap.xml</b> <code>(492B: -2 +2)</code></summary>

```diff
@@ -2,15 +2,15 @@
 <!-- Meridian Observatory sitemap -->
 <urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">
   <url>
     <loc>https://meridian.example.org/index.html</loc>
-    <lastmod>2026-12-28</lastmod>
+    <lastmod>2027-01-01</lastmod>
     <changefreq>weekly</changefreq>
     <priority>1.0</priority>
   </url>
   <url>
     <loc>https://meridian.example.org/archive.html</loc>
-    <lastmod>2026-12-28</lastmod>
+    <lastmod>2027-01-01</lastmod>
     <changefreq>weekly</changefreq>
     <priority>0.8</priority>
   </url>
 </urlset>
```

</details>

<details open>
<summary><b>web/meridian/styles.css</b> <code>(8kB +2kB: -3 +99)</code></summary>

```diff
@@ -1,15 +1,17 @@
-/* Meridian Observatory — Stage 3 responsive layout, tables, and disclosure logs */
+/* Meridian Observatory — Stage 4 semantic tokens, dark theme, motion, and accessibility */
 
 :root {
+  color-scheme: light dark;
   --surface-canvas: #f6f4ee;
   --surface-card: #fffdf8;
   --surface-subtle: #ede9df;
   --ink-primary: #182032;
   --ink-secondary: #3a4559;
   --ink-muted: #5e6a80;
-  --accent-navy: #1d3f66;
+  --accent-primary: #1d3f66;
   --accent-gold: #9a6c22;
+  --focus-ring: #c88d2c;
   --border-subtle: #d7d2c6;
   --font-serif: Georgia, "Times New Roman", serif;
   --font-sans: system-ui, -apple-system, BlinkMacSystemFont, sans-serif;
   --radius-md: 0.75rem;

@@ -19,8 +21,54 @@
   --space-xl: 3.5rem;
   --shadow-card: 0 6px 20px rgba(24, 32, 50, 0.08);
 }
 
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
 *,
 *::before,
 *::after {
   box-sizing: border-box;

@@ -40,16 +88,38 @@
   height: auto;
 }
 
 a {
-  color: var(--accent-navy);
+  color: var(--accent-primary);
   text-underline-offset: 0.18em;
 }
 
 a:hover {
   color: var(--accent-gold);
 }
 
+:focus-visible {
+  outline: 2px solid var(--focus-ring);
+  outline-offset: 3px;
+}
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
 .container {
   max-width: 1040px;
   margin: 0 auto;
   padding: 0 var(--space-md);

@@ -108,12 +178,19 @@
 .nav-list a {
   text-decoration: none;
 }
 
+.nav-list a[aria-current="page"] {
+  color: var(--accent-gold);
+  border-bottom: 2px solid var(--accent-gold);
+  padding-bottom: 0.15rem;
+}
+
 .hero,
 .page-intro {
   padding: var(--space-xl) 0 var(--space-lg);
   border-bottom: 1px solid var(--border-subtle);
+  animation: meridian-rise 420ms ease-out both;
 }
 
 .hero {
   display: grid;

@@ -227,8 +304,17 @@
   border: 1px solid var(--border-subtle);
   border-radius: var(--radius-md);
   overflow: hidden;
   box-shadow: var(--shadow-card);
+  animation: meridian-rise 480ms ease-out both;
+}
+
+.log-card[data-featured="true"] {
+  border-color: var(--accent-gold);
+}
+
+.log-card:has(a:hover) {
+  border-color: var(--accent-primary);
 }
 
 .card-figure img {
   width: 100%;

@@ -343,4 +429,14 @@
     grid-template-columns: 1fr 1.15fr;
     align-items: center;
   }
 }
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
<summary><b>web/meridian/assets/emblem.svg</b> <code>(1kB +74B: -7 +7)</code></summary>

```diff
@@ -1,17 +1,17 @@
 <?xml version="1.0" encoding="UTF-8"?>
-<!-- Hand-authored Meridian Observatory crest emblem -->
+<!-- Hand-authored Meridian Observatory crest emblem (theme-adaptive via currentColor) -->
 <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 64 64" width="64" height="64" role="img" aria-labelledby="emblem-title">
   <title id="emblem-title">Meridian Observatory Emblem</title>
   <defs>
     <linearGradient id="brass-arc" x1="0%" y1="0%" x2="100%" y2="100%">
-      <stop offset="0%" stop-color="#d9a84e"/>
-      <stop offset="100%" stop-color="#8c6423"/>
+      <stop offset="0%" stop-color="#e3b65e"/>
+      <stop offset="100%" stop-color="#9a6c22"/>
     </linearGradient>
   </defs>
   <circle cx="32" cy="32" r="28" fill="none" stroke="url(#brass-arc)" stroke-width="2.5"/>
-  <path d="M32 6 A26 26 0 0 1 32 58" fill="none" stroke="#182032" stroke-width="1.5" stroke-dasharray="3 3"/>
-  <path d="M16 44 C18 28, 46 28, 48 44 Z" fill="#182032"/>
-  <path d="M30 28 L34 28 L34 44 L30 44 Z" fill="#f6f4ee"/>
+  <path d="M32 6 A26 26 0 0 1 32 58" fill="none" stroke="currentColor" stroke-opacity="0.55" stroke-width="1.5" stroke-dasharray="3 3"/>
+  <path d="M16 44 C18 28, 46 28, 48 44 Z" fill="currentColor"/>
+  <path d="M30 28 L34 28 L34 44 L30 44 Z" fill="url(#brass-arc)"/>
   <line x1="12" y1="44" x2="52" y2="44" stroke="url(#brass-arc)" stroke-width="2"/>
-  <circle cx="44" cy="18" r="3" fill="#d9a84e"/>
+  <circle cx="44" cy="18" r="3" fill="#e3b65e"/>
 </svg>
```

</details>
