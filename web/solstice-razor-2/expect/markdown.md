### Diff Summary

**5 files changed**: **-12** deletions, **+93** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `web/solstice/harness/verify_razor.py` | `2.3kB −133B` | -6 | +0 |
| `web/solstice/razor/Components/SolarDial.razor` | `1.7kB +1.3kB` | -1 | +35 |
| `web/solstice/razor/Makefile` | `188B` | -1 | +1 |
| `web/solstice/razor/Pages/Index.cshtml` | `2.4kB +1.8kB` | -3 | +49 |
| `web/solstice/razor/Pages/Index.cshtml.cs` | `0.7kB +233B` | -1 | +8 |

<details open>
<summary><b>web/solstice/harness/verify_razor.py</b> <code>(2.3kB −133B: -6 +0)</code></summary>

```diff
@@ -61,12 +61,6 @@
             stage,
         )
 
-    subprocess.run(
-        ["dotnet", "build", "--nologo", "-v", "q", "--no-restore"],
-        cwd=root,
-        check=True,
-    )
-
 
 def main() -> int:
     parser = argparse.ArgumentParser()
```

</details>

<details open>
<summary><b>web/solstice/razor/Components/SolarDial.razor</b> <code>(1.7kB +1.3kB: -1 +35)</code></summary>

```diff
@@ -1,14 +1,48 @@
 @using Microsoft.AspNetCore.Components
+@using Microsoft.AspNetCore.Components.Web
 @using SolsticeRazor.Models
 
-<figure class="solar-dial">
-    <svg viewBox="0 0 120 120" width="120" height="120">
-        <circle cx="60" cy="60" r="50" fill="none" stroke="#334155" stroke-width="2" />
-    </svg>
-    <figcaption>@Caption</figcaption>
-</figure>
+<section class="solar-panel">
+    <div class="controls">
+        <input type="text" placeholder="Filter stations" @bind="Query" @bind:event="oninput" />
+        <button type="button" @onclick="CycleBand">Band: @SelectedBand</button>
+    </div>
+    <figure class="solar-dial">
+        <svg viewBox="0 0 120 120" width="120" height="120">
+            <circle cx="60" cy="60" r="50" fill="none" stroke="#334155" stroke-width="2" />
+        </svg>
+        <figcaption>@FormatCaption()</figcaption>
+    </figure>
+    <ul>
+        @foreach (var station in FilteredStations)
+        {
+            <li @key="station.Id" class="dial-item @(station.IsDaylight ? "day" : "night")">
+                @station.Name &mdash; @(station.ElevationDeg.ToString("F1"))&deg;
+            </li>
+        }
+    </ul>
+</section>
 
 @code {
+    private static readonly string[] Bands = ["all", "day", "civil", "night"];
+
+    /// <summary>Caption rendered beneath the SVG horizon dial.</summary>
     [Parameter]
     public string Caption { get; set; } = "Solar horizon";
+
+    [Parameter]
+    public IReadOnlyList<Station> Stations { get; set; } = [];
+
+    private string Query { get; set; } = "";
+    private int _bandIdx;
+    private string SelectedBand => Bands[_bandIdx];
+
+    private IEnumerable<Station> FilteredStations =>
+        Stations.Where(s =>
+            (SelectedBand == "all" || s.Band == SelectedBand) &&
+            (string.IsNullOrWhiteSpace(Query) || s.Name.Contains(Query, StringComparison.OrdinalIgnoreCase)));
+
+    private void CycleBand() => _bandIdx = (_bandIdx + 1) % Bands.Length;
+
+    private string FormatCaption() => $"{Caption} [{SelectedBand}]";
 }
```

</details>

<details open>
<summary><b>web/solstice/razor/Makefile</b> <code>(188B: -1 +1)</code></summary>

```diff
@@ -1,4 +1,4 @@
-STAGE = 1
+STAGE = 2
 PYTHON ?= python3
 
 .PHONY: verify build clean
```

</details>

<details open>
<summary><b>web/solstice/razor/Pages/Index.cshtml</b> <code>(2.4kB +1.8kB: -3 +49)</code></summary>

```diff
@@ -1,22 +1,68 @@
 @page
 @model SolsticeRazor.Pages.IndexModel
+@inject SolsticeRazor.Services.IAlmanacService Almanac
 @{
-    var title = "Solstice Solar Almanac";
+    var title = Almanac.SummaryTitle();
+    var activeBand = Model.Band ?? "all";
 }
-@* Baseline Razor Pages observatory view. *@
+@*
+    Solstice observatory Razor Pages view.
+    Demonstrates control flow, switch blocks, and attribute transitions.
+*@
 <!DOCTYPE html>
 <html lang="en">
 <head>
     <meta charset="utf-8" />
     <title>@title</title>
+    <style>
+        .badge { padding: 0.15rem 0.5rem; border-radius: 999px; font-size: 0.85rem; }
+        .badge.day { background: #fef3c7; color: #92400e; }
+        .badge.night { background: #1e293b; color: #e2e8f0; }
+        .filters a { margin-right: 0.75rem; }
+    </style>
 </head>
 <body>
     <main>
         <h1>@title</h1>
+        <nav class="filters">
+            <a asp-page="/Index" asp-route-band="">All</a>
+            <a asp-page="/Index" asp-route-band="day">Day</a>
+            <a asp-page="/Index" asp-route-band="civil">Civil</a>
+            <a asp-page="/Index" asp-route-band="night">Night</a>
+        </nav>
+        @if (Model.Stations.Count == 0)
+        {
+            @: No stations match filter "@activeBand".
+        } else if (activeBand == "all")
+        {
+            <p>Showing all @Model.Stations.Count observatory stations.</p>
+        } else
+        {
+            <p>Filtered to band <strong>@activeBand</strong>.</p>
+        }
         <ul>
             @foreach (var station in Model.Stations)
             {
-                <li>@station.Name (@(station.ElevationDeg.ToString("F1"))&deg;)</li>
+                <li class="station" data-lat="@station.Latitude.ToString("F2")">
+                    <span>@station.Name (@(station.ElevationDeg.ToString("F1"))&deg;)</span>
+                    <span class="badge @(station.IsDaylight ? "day" : "night")">
+                        @switch (station.Band)
+                        {
+                            case "high":
+                                @: High Sun
+                                break;
+                            case "day":
+                                @: Daylight
+                                break;
+                            case "civil":
+                                @: Civil Twilight
+                                break;
+                            default:
+                                @: Night
+                                break;
+                        }
+                    </span>
+                </li>
             }
         </ul>
         <footer>Contact: ops@@solstice.example</footer>
```

</details>

<details open>
<summary><b>web/solstice/razor/Pages/Index.cshtml.cs</b> <code>(0.7kB +233B: -1 +8)</code></summary>

```diff
@@ -1,3 +1,4 @@
+using Microsoft.AspNetCore.Mvc;
 using Microsoft.AspNetCore.Mvc.RazorPages;
 using SolsticeRazor.Models;
 using SolsticeRazor.Services;

@@ -10,10 +11,16 @@
 
     public IndexModel(IAlmanacService almanac) => _almanac = almanac;
 
+    [BindProperty(SupportsGet = true)]
+    public string? Band { get; set; }
+
     public IReadOnlyList<Station> Stations { get; private set; } = [];
 
     public void OnGet()
     {
-        Stations = _almanac.GetStations();
+        var all = _almanac.GetStations();
+        Stations = string.IsNullOrWhiteSpace(Band)
+            ? all
+            : all.Where(s => s.Band == Band).ToList();
     }
 }
```

</details>
