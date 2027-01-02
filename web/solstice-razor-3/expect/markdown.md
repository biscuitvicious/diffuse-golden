### Diff Summary

**4 files changed**: **-13** deletions, **+64** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `web/solstice/razor/Components/SolarDial.razor` | `2.4kB +0.6kB` | -1 | +21 |
| `web/solstice/razor/Makefile` | `188B` | -1 | +1 |
| `web/solstice/razor/Pages/Index.cshtml` | `2.8kB +409B` | -11 | +29 |
| `web/solstice/razor/Pages/Shared/_Layout.cshtml` | `added, +359B` | -0 | +13 |

<details open>
<summary><b>web/solstice/razor/Components/SolarDial.razor</b> <code>(2.4kB +0.6kB: -1 +21)</code></summary>

```diff
@@ -1,11 +1,15 @@
 @using Microsoft.AspNetCore.Components
 @using Microsoft.AspNetCore.Components.Web
+@using static Microsoft.AspNetCore.Components.Web.RenderMode
 @using SolsticeRazor.Models
+@rendermode InteractiveServer
+@attribute [StreamRendering]
 
-<section class="solar-panel">
+<section class="solar-panel @(DarkTheme ? "theme-dark" : "theme-light")">
     <div class="controls">
         <input type="text" placeholder="Filter stations" @bind="Query" @bind:event="oninput" />
         <button type="button" @onclick="CycleBand">Band: @SelectedBand</button>
+        <button type="button" @onclick="() => ToggleTheme()">Theme</button>
     </div>
     <figure class="solar-dial">
         <svg viewBox="0 0 120 120" width="120" height="120">

@@ -21,6 +25,7 @@
             </li>
         }
     </ul>
+    <pre class="export">@ExportJson()</pre>
 </section>
 
 @code {

@@ -35,6 +40,7 @@
 
     private string Query { get; set; } = "";
     private int _bandIdx;
+    private bool DarkTheme { get; set; }
     private string SelectedBand => Bands[_bandIdx];
 
     private IEnumerable<Station> FilteredStations =>

@@ -44,5 +50,19 @@
 
     private void CycleBand() => _bandIdx = (_bandIdx + 1) % Bands.Length;
 
+    private void ToggleTheme() => DarkTheme = !DarkTheme;
+
     private string FormatCaption() => $"{Caption} [{SelectedBand}]";
+
+    private string ExportJson()
+    {
+        var count = FilteredStations.Count();
+        return $$"""
+        {
+          "band": "{{SelectedBand}}",
+          "count": {{count}},
+          "dark": {{(DarkTheme ? "true" : "false")}}
+        }
+        """;
+    }
 }
```

</details>

<details open>
<summary><b>web/solstice/razor/Makefile</b> <code>(188B: -1 +1)</code></summary>

```diff
@@ -1,4 +1,4 @@
-STAGE = 2
+STAGE = 3
 PYTHON ?= python3
 
 .PHONY: verify build clean
```

</details>

<details open>
<summary><b>web/solstice/razor/Pages/Index.cshtml</b> <code>(2.8kB +409B: -11 +29)</code></summary>

```diff
@@ -2,70 +2,88 @@
 @model SolsticeRazor.Pages.IndexModel
 @inject SolsticeRazor.Services.IAlmanacService Almanac
 @{
+    Layout = "_Layout";
     var title = Almanac.SummaryTitle();
+    ViewData["Title"] = title;
     var activeBand = Model.Band ?? "all";
 }
 @*
     Solstice observatory Razor Pages view.
-    Demonstrates control flow, switch blocks, and attribute transitions.
+    Demonstrates control flow, switch blocks, functions, sections, and JSON-LD.
 *@
-<!DOCTYPE html>
-<html lang="en">
-<head>
-    <meta charset="utf-8" />
-    <title>@title</title>
+@section Styles {
     <style>
         .badge { padding: 0.15rem 0.5rem; border-radius: 999px; font-size: 0.85rem; }
         .badge.day { background: #fef3c7; color: #92400e; }
         .badge.night { background: #1e293b; color: #e2e8f0; }
         .filters a { margin-right: 0.75rem; }
+        @@media print {
+            .filters { display: none; }
+            .badge { border: 1px solid #334155; }
+        }
     </style>
-</head>
-<body>
-    <main>
-        <h1>@title</h1>
-        <nav class="filters">
-            <a asp-page="/Index" asp-route-band="">All</a>
-            <a asp-page="/Index" asp-route-band="day">Day</a>
-            <a asp-page="/Index" asp-route-band="civil">Civil</a>
-            <a asp-page="/Index" asp-route-band="night">Night</a>
-        </nav>
-        @if (Model.Stations.Count == 0)
-        {
-            @: No stations match filter "@activeBand".
-        } else if (activeBand == "all")
+}
+<main>
+    <h1>@title</h1>
+    <nav class="filters">
+        <a asp-page="/Index" asp-route-band="">All</a>
+        <a asp-page="/Index" asp-route-band="day">Day</a>
+        <a asp-page="/Index" asp-route-band="civil">Civil</a>
+        <a asp-page="/Index" asp-route-band="night">Night</a>
+    </nav>
+    @if (Model.Stations.Count == 0)
+    {
+        @: No stations match filter "@activeBand".
+    } else if (activeBand == "all")
+    {
+        <p>Showing all @Model.Stations.Count observatory stations.</p>
+    } else
+    {
+        <p>Filtered to band <strong>@activeBand</strong>.</p>
+    }
+    <ul>
+        @foreach (var station in Model.Stations)
         {
-            <p>Showing all @Model.Stations.Count observatory stations.</p>
-        } else
+            <li class="station" data-lat="@station.Latitude.ToString("F2")">
+                <span>@station.Name (@(FormatDeg(station.ElevationDeg)))</span>
+                <span class="badge @(station.IsDaylight ? "day" : "night")">
+                    @switch (station.Band)
+                    {
+                        case "high":
+                            @: High Sun
+                            break;
+                        case "day":
+                            @: Daylight
+                            break;
+                        case "civil":
+                            @: Civil Twilight
+                            break;
+                        default:
+                            @: Night
+                            break;
+                    }
+                </span>
+            </li>
+        }
+    </ul>
+    <footer>Contact: ops@@solstice.example</footer>
+</main>
+
+@functions {
+    private static string FormatDeg(double deg) => $"{deg:F1}°";
+}
+
+@section Scripts {
+    <script type="application/ld+json">
         {
-            <p>Filtered to band <strong>@activeBand</strong>.</p>
+            "@@context": "https://schema.org",
+            "@@type": "Dataset",
+            "name": "Solstice Solar Almanac",
+            "variableMeasured": "Solar Elevation"
         }
-        <ul>
-            @foreach (var station in Model.Stations)
-            {
-                <li class="station" data-lat="@station.Latitude.ToString("F2")">
-                    <span>@station.Name (@(station.ElevationDeg.ToString("F1"))&deg;)</span>
-                    <span class="badge @(station.IsDaylight ? "day" : "night")">
-                        @switch (station.Band)
-                        {
-                            case "high":
-                                @: High Sun
-                                break;
-                            case "day":
-                                @: Daylight
-                                break;
-                            case "civil":
-                                @: Civil Twilight
-                                break;
-                            default:
-                                @: Night
-                                break;
-                        }
-                    </span>
-                </li>
-            }
-        </ul>
-        <footer>Contact: ops@@solstice.example</footer>
-    </main>
-</body>
-</html>
+    </script>
+    <script>
+        const rows = document.querySelectorAll(".station");
+        document.documentElement.dataset.stationCount = String(rows.length);
+    </script>
+}
```

</details>

<details open>
<summary><b>web/solstice/razor/Pages/Shared/_Layout.cshtml</b> <code>(added, +359B: -0 +13)</code></summary>

```diff
@@ -0,0 +1,13 @@
+<!DOCTYPE html>
+<html lang="en">
+<head>
+    <meta charset="utf-8" />
+    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
+    <title>@ViewData["Title"] - Solstice</title>
+    @await RenderSectionAsync("Styles", required: false)
+</head>
+<body>
+    @RenderBody()
+    @await RenderSectionAsync("Scripts", required: false)
+</body>
+</html>
```

</details>
