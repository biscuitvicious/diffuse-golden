### Diff Summary

**7 files changed**: **-12** deletions, **+320** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `web/meridian/Makefile` | `197B` | -1 | +1 |
| `web/meridian/README.md` | `0.8kB +137B` | -2 | +4 |
| `web/meridian/index.html` | `4.5kB +0.8kB` | -1 | +22 |
| `web/meridian/sitemap.xml` | `492B +173B` | -1 | +7 |
| `web/meridian/styles.css` | `6kB +2.4kB` | -7 | +142 |
| `web/meridian/archive.html` | `added, +4kB` | -0 | +115 |
| `web/meridian/feed.xml` | `added, +1.4kB` | -0 | +29 |

<details open>
<summary><b>web/meridian/Makefile</b> <code>(197B: -1 +1)</code></summary>

```diff
@@ -1,5 +1,5 @@
-STAGE = 2
+STAGE = 3
 PYTHON ?= python3
 PORT ?= 8080
 
 .PHONY: verify serve clean
```

</details>

<details open>
<summary><b>web/meridian/README.md</b> <code>(0.8kB +137B: -2 +4)</code></summary>

```diff
@@ -4,13 +4,15 @@
 
 ## Files
 
 - `index.html` — Primary observation log with hero plate and illustrated cards.
-- `styles.css` — Design tokens (`:root`), fluid typography, and CSS Grid layout.
+- `archive.html` — Ephemeris observation table and collapsible instrument logs.
+- `styles.css` — Design tokens, CSS Grid layout, and responsive `@media` breakpoints.
 - `assets/emblem.svg` — Hand-authored meridian observatory vector emblem.
 - `assets/{hero-dome.jpg,lunar-transit.png,comet-plate.jpg}` — Editorial astronomy illustrations.
+- `feed.xml` — Atom 1.0 syndication feed with `<![CDATA[...]]>` summaries.
 - `sitemap.xml` — XML sitemap for site pages.
 - `Makefile` — Verification (`make verify`) and local preview (`make serve`).
 
 ## Current stage
 
-Stage 2 — design tokens, CSS Grid card layout, SVG emblem, and `<figure>`/`<figcaption>` editorial artwork.
+Stage 3 — `archive.html`, responsive breakpoints, and Atom 1.0 syndication feed.
```

</details>

<details open>
<summary><b>web/meridian/index.html</b> <code>(4.5kB +0.8kB: -1 +22)</code></summary>

```diff
@@ -4,8 +4,9 @@
   <meta charset="utf-8">
   <meta name="viewport" content="width=device-width, initial-scale=1">
   <title>Meridian Observatory &mdash; Skywatching Almanac</title>
   <meta name="description" content="Field notes, transit timings, and seasonal observation logs from Meridian Observatory.">
+  <link rel="alternate" type="application/atom+xml" title="Meridian Observatory Feed" href="feed.xml">
   <link rel="stylesheet" href="styles.css">
 </head>
 <body>
   <!-- Site masthead and primary navigation -->

@@ -20,8 +21,10 @@
       </div>
       <nav aria-label="Primary">
         <ul class="nav-list">
           <li><a href="index.html">Journal</a></li>
+          <li><a href="archive.html">Archive</a></li>
+          <li><a href="feed.xml">Feed</a></li>
         </ul>
       </nav>
     </div>
   </header>

@@ -34,8 +37,22 @@
         <p class="lead">
           Dispatch logs compiled from our hillside 14-inch refractor, recording lunar
           occultations, deep-sky drift scans, and transient comet apparitions.
         </p>
+        <dl class="station-stats">
+          <div>
+            <dt>Elevation</dt>
+            <dd>642 m</dd>
+          </div>
+          <div>
+            <dt>Primary Optics</dt>
+            <dd>356 mm f/11</dd>
+          </div>
+          <div>
+            <dt>Median Seeing</dt>
+            <dd>1.3&Prime;</dd>
+          </div>
+        </dl>
       </div>
       <figure class="hero-figure">
         <img src="assets/hero-dome.jpg" alt="Hillside observatory dome silhouetted beneath the Milky Way and gold meridian lines" width="1280" height="720">
         <figcaption>Plate I &mdash; East dome slit open toward Auriga during a calm January inversion.</figcaption>

@@ -43,9 +60,12 @@
     </section>
 
     <!-- Featured observation entries -->
     <section class="logs" aria-labelledby="logs-heading">
-      <h2 id="logs-heading">Recent Observation Logs</h2>
+      <div class="section-heading">
+        <h2 id="logs-heading">Recent Observation Logs</h2>
+        <a class="section-link" href="archive.html">View full ephemeris archive</a>
+      </div>
 
       <div class="card-grid">
         <article class="log-card">
           <figure class="card-figure">

@@ -82,10 +102,11 @@
     </section>
   </main>
 
   <footer class="site-footer">
-    <div class="container">
+    <div class="container footer-inner">
       <p>&copy; 2027 Meridian Observatory &mdash; Maintained in plain HTML, CSS, and XML.</p>
+      <p><a href="feed.xml">Atom Feed</a> &middot; <a href="sitemap.xml">Sitemap</a></p>
     </div>
   </footer>
 </body>
 </html>
```

</details>

<details open>
<summary><b>web/meridian/sitemap.xml</b> <code>(492B +173B: -1 +7)</code></summary>

```diff
@@ -2,9 +2,15 @@
 <!-- Meridian Observatory sitemap -->
 <urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">
   <url>
     <loc>https://meridian.example.org/index.html</loc>
-    <lastmod>2027-01-01</lastmod>
+    <lastmod>2026-12-28</lastmod>
     <changefreq>weekly</changefreq>
     <priority>1.0</priority>
   </url>
+  <url>
+    <loc>https://meridian.example.org/archive.html</loc>
+    <lastmod>2026-12-28</lastmod>
+    <changefreq>weekly</changefreq>
+    <priority>0.8</priority>
+  </url>
 </urlset>
```

</details>

<details open>
<summary><b>web/meridian/styles.css</b> <code>(6kB +2.4kB: -7 +142)</code></summary>

```diff
@@ -1,9 +1,10 @@
-/* Meridian Observatory — Stage 2 design tokens and CSS Grid layout */
+/* Meridian Observatory — Stage 3 responsive layout, tables, and disclosure logs */
 
 :root {
   --surface-canvas: #f6f4ee;
   --surface-card: #fffdf8;
+  --surface-subtle: #ede9df;
   --ink-primary: #182032;
   --ink-secondary: #3a4559;
   --ink-muted: #5e6a80;
   --accent-navy: #1d3f66;

@@ -40,8 +41,13 @@
 }
 
 a {
   color: var(--accent-navy);
+  text-underline-offset: 0.18em;
+}
+
+a:hover {
+  color: var(--accent-gold);
 }
 
 .container {
   max-width: 1040px;

@@ -102,16 +108,21 @@
 .nav-list a {
   text-decoration: none;
 }
 
-.hero {
-  display: grid;
-  gap: var(--space-lg);
+.hero,
+.page-intro {
   padding: var(--space-xl) 0 var(--space-lg);
   border-bottom: 1px solid var(--border-subtle);
 }
 
-.hero h1 {
+.hero {
+  display: grid;
+  gap: var(--space-lg);
+}
+
+.hero h1,
+.page-intro h1 {
   margin: 0.4rem 0 var(--space-sm);
   font-size: clamp(1.9rem, 4vw, 2.9rem);
   line-height: 1.15;
 }

@@ -132,8 +143,32 @@
   font-size: clamp(1rem, 1.8vw, 1.18rem);
   color: var(--ink-secondary);
 }
 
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
 .hero-figure,
 .card-figure {
   margin: 0;
 }

@@ -150,17 +185,38 @@
   font-size: 0.8rem;
   color: var(--ink-muted);
 }
 
-.logs {
-  padding: var(--space-lg) 0 var(--space-xl);
+.logs,
+.archive-section {
+  padding: var(--space-lg) 0;
 }
 
-.logs h2 {
-  margin: 0 0 var(--space-md);
+.section-heading {
+  display: flex;
+  flex-wrap: wrap;
+  align-items: baseline;
+  justify-content: space-between;
+  gap: var(--space-sm);
+  margin-bottom: var(--space-md);
+}
+
+.section-heading h2,
+.archive-section h2 {
+  margin: 0 0 var(--space-sm);
   font-size: clamp(1.35rem, 2.5vw, 1.75rem);
 }
 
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
 .card-grid {
   display: grid;
   grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
   gap: var(--space-lg);

@@ -201,11 +257,90 @@
   font-weight: 600;
   color: var(--accent-gold);
 }
 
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
 .site-footer {
+  margin-top: var(--space-lg);
   border-top: 1px solid var(--border-subtle);
   padding: var(--space-md) 0;
   font-family: var(--font-sans);
   font-size: 0.85rem;
   color: var(--ink-muted);
 }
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
<summary><b>web/meridian/archive.html</b> <code>(added, +4kB: -0 +115)</code></summary>

```diff
@@ -1,0 +1,115 @@
+<!DOCTYPE html>
+<html lang="en">
+<head>
+  <meta charset="utf-8">
+  <meta name="viewport" content="width=device-width, initial-scale=1">
+  <title>Archive &mdash; Meridian Observatory</title>
+  <meta name="description" content="Tabular ephemeris observations and instrument calibration notes.">
+  <link rel="alternate" type="application/atom+xml" title="Meridian Observatory Feed" href="feed.xml">
+  <link rel="stylesheet" href="styles.css">
+</head>
+<body>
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
+          <li><a href="feed.xml">Feed</a></li>
+        </ul>
+      </nav>
+    </div>
+  </header>
+
+  <main id="content" class="container">
+    <section class="page-intro">
+      <p class="eyebrow">Observation Ledger</p>
+      <h1>Winter Ephemeris Archive</h1>
+      <p class="lead">
+        Reduced transit measurements, atmospheric transparency ratings, and notes
+        from seasonal dome maintenance.
+      </p>
+    </section>
+
+    <!--
+      Transit timings are reported in UTC and rounded to the nearest minute.
+      Seeing follows the standard Pickering scale (1 poor .. 10 excellent).
+    -->
+    <section class="archive-section" aria-labelledby="table-heading">
+      <h2 id="table-heading">Recorded Transits</h2>
+      <div class="table-wrap">
+        <table class="data-table">
+          <thead>
+            <tr>
+              <th scope="col">Log</th>
+              <th scope="col">Target</th>
+              <th scope="col">Date (UTC)</th>
+              <th scope="col">Transit</th>
+              <th scope="col">Seeing</th>
+              <th scope="col">Notes</th>
+            </tr>
+          </thead>
+          <tbody>
+            <tr>
+              <td>042</td>
+              <td>Luna (Sinus Iridum)</td>
+              <td>2026-12-28</td>
+              <td>22:18</td>
+              <td>1.2&Prime;</td>
+              <td>Oblique terminator shadows crisp across Jura rim.</td>
+            </tr>
+            <tr>
+              <td>041</td>
+              <td>C/2026 R4 (Nord)</td>
+              <td>2026-12-21</td>
+              <td>04:06</td>
+              <td>1.4&Prime;</td>
+              <td>Ion tail 14&deg; divergent; slight dawn twilight interference.</td>
+            </tr>
+            <tr>
+              <td>040</td>
+              <td>NGC 891</td>
+              <td>2026-12-14</td>
+              <td>21:54</td>
+              <td>1.1&Prime;</td>
+              <td>Edge-on dust lane resolved cleanly at 180&times;.</td>
+            </tr>
+          </tbody>
+        </table>
+      </div>
+    </section>
+
+    <section class="archive-section" aria-labelledby="notes-heading">
+      <h2 id="notes-heading">Instrument Notes</h2>
+      <details open>
+        <summary>14-inch Refractor &mdash; Winter Collimation</summary>
+        <p>
+          Objective cell retained alignment within 0.2 mm after the December frost.
+          No chromatic wedge observed on Sirius at elevation 28&deg;.
+        </p>
+      </details>
+      <details>
+        <summary>Meridian Transit Clock Drift</summary>
+        <p>
+          PPS reference remained within &plusmn;4 ms across the 18-day run; siderostat
+          worm gear received light PTFE relubrication on 2026-12-10.
+        </p>
+      </details>
+    </section>
+  </main>
+
+  <footer class="site-footer">
+    <div class="container footer-inner">
+      <p>&copy; 2027 Meridian Observatory &mdash; Maintained in plain HTML, CSS, and XML.</p>
+      <p><a href="feed.xml">Atom Feed</a> &middot; <a href="sitemap.xml">Sitemap</a></p>
+    </div>
+  </footer>
+</body>
+</html>
```

</details>

<details open>
<summary><b>web/meridian/feed.xml</b> <code>(added, +1.4kB: -0 +29)</code></summary>

```diff
@@ -1,0 +1,29 @@
+<?xml version="1.0" encoding="UTF-8"?>
+<!-- Atom 1.0 syndication feed for Meridian Observatory -->
+<feed xmlns="http://www.w3.org/2005/Atom">
+  <title>Meridian Observatory</title>
+  <subtitle>Field notes, transit timings, and seasonal observation logs.</subtitle>
+  <id>https://meridian.example.org/feed.xml</id>
+  <updated>2026-12-28T22:30:00Z</updated>
+  <link rel="self" type="application/atom+xml" href="https://meridian.example.org/feed.xml"/>
+  <link rel="alternate" type="text/html" href="https://meridian.example.org/index.html"/>
+  <author>
+    <name>Meridian Observatory Staff</name>
+  </author>
+
+  <entry>
+    <title>Log 042 — Waxing Gibbous Lunar Transit &amp; Terminator Relief</title>
+    <id>urn:meridian:log:042</id>
+    <updated>2026-12-28T22:30:00Z</updated>
+    <link rel="alternate" type="text/html" href="https://meridian.example.org/index.html"/>
+    <summary type="html"><![CDATA[<p>Oblique light along <strong>Sinus Iridum</strong> revealed crisp terrace walls along the Jura Mountains at 22:18 UTC.</p>]]></summary>
+  </entry>
+
+  <entry>
+    <title>Log 041 — Northern Comet Apparition &amp; Ion Tail Separation</title>
+    <id>urn:meridian:log:041</id>
+    <updated>2026-12-21T05:10:00Z</updated>
+    <link rel="alternate" type="text/html" href="https://meridian.example.org/index.html"/>
+    <summary type="html"><![CDATA[<p>A pale teal ion tail diverged 14&deg; from the cream dust fan above the northern horizon.</p>]]></summary>
+  </entry>
+</feed>
```

</details>
