### Diff Summary

**4 files changed**: **-16** deletions, **+55** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `web/solstice/templates/Makefile` | `141B` | -1 | +1 |
| `web/solstice/templates/go/almanac.gohtml` | `0.7kB +431B` | -5 | +18 |
| `web/solstice/templates/hbs/station_card.hbs` | `0.7kB +465B` | -6 | +13 |
| `web/solstice/templates/jinja/dashboard.html.j2` | `1.1kB +0.7kB` | -4 | +23 |

<details open>
<summary><b>web/solstice/templates/Makefile</b> <code>(141B: -1 +1)</code></summary>

```diff
@@ -1,5 +1,5 @@
-STAGE = 1
+STAGE = 2
 PYTHON ?= python3
 
 .PHONY: verify clean
 
```

</details>

<details open>
<summary><b>web/solstice/templates/go/almanac.gohtml</b> <code>(0.7kB +431B: -5 +18)</code></summary>

```diff
@@ -1,12 +1,25 @@
+{{/*
+  Go html/template almanac view.
+  Demonstrates range variables, pipelines, and inline attribute conditions.
+*/}}
 <section class="almanac">
   <h1>{{.Title}}</h1>
+  <form method="get">
+    <select name="station">
+      {{range .Stations}}
+      <option value="{{.Code}}" {{if .Selected}}selected{{end}}>
+        {{.Name}} ({{.Elev | printf "%.1f"}} m)
+      </option>
+      {{end}}
+    </select>
+  </form>
   <ul>
-    {{range .Stations}}
-    <li>
-      <strong>{{.Name}}</strong>
-      {{if .Active}}
-      <span>{{.Elev}} m</span>
+    {{range $i, $s := .Stations}}
+    <li data-row="{{$i}}">
+      <strong>{{$s.Name}}</strong>
+      {{if and $s.Active (gt $s.Elev 0)}}
+      <span>{{$s.Elev | printf "%.1f"}} m</span>
       {{else}}
       <span>offline</span>
       {{end}}
     </li>
```

</details>

<details open>
<summary><b>web/solstice/templates/hbs/station_card.hbs</b> <code>(0.7kB +465B: -6 +13)</code></summary>

```diff
@@ -1,12 +1,19 @@
+{{!--
+  Handlebars station cards partial.
+  Handles block params, subexpressions, and {{ raw }} braces inside comments.
+--}}
 <section class="station-cards">
-  {{#each stations}}
-  <article class="card">
-    <h2>{{name}}</h2>
-    {{#if active}}
-    <p>Elevation: {{elev}} m</p>
+  {{#each stations as |station|}}
+  <article class="card {{#if station.active}}is-online{{/if}}" data-index="{{@index}}">
+    <h2>{{this.name}}</h2>
+    {{> badge label=station.region index=@index}}
+    {{! Inline note: elevation threshold is 1500m }}
+    {{#if (gt station.elev 1500)}}
+    <p class="highland">Elevation: {{station.elev}} m</p>
     {{else}}
-    <p>Standby</p>
+    <p>Elevation: {{station.elev}} m (lowland)</p>
     {{/if}}
+    <button type="button" {{#if station.disabled}}disabled{{/if}}>Inspect</button>
   </article>
   {{/each}}
 </section>
```

</details>

<details open>
<summary><b>web/solstice/templates/jinja/dashboard.html.j2</b> <code>(1.1kB +0.7kB: -4 +23)</code></summary>

```diff
@@ -1,17 +1,36 @@
 {% extends 'base.html' %}
 
+{#
+  Solstice Jinja2 observatory dashboard.
+  Renders station filters, elevation formatting, and highland badges.
+#}
+
+{% macro status_badge(label, tone='neutral') %}
+<span class="badge badge-{{ tone }}">{{ label }}</span>
+{% endmacro %}
+
 {% block content %}
 <section class="solstice-dashboard">
-  <h1>{{ title }}</h1>
+  <h1>{{ title | default('Solstice Observatory') }}</h1>
+  <form method="get">
+    <select name="station">
+      {% for s in stations %}
+      <option value="{{ s.code }}" {% if s.code == selected_code %}selected{% endif %}>
+        {{ s.name }} ({{ s.elev | round(1) | default('n/a') }} m)
+      </option>
+      {% endfor %}
+    </select>
+  </form>
   <ul class="station-list">
     {% for station in stations %}
-    <li>
+    <li class="station {% if station.active %}is-active{% endif %}">
       <strong>{{ station.name }}</strong>
       {% if station.elev > 1500 and not station.hidden %}
-      <span>{{ station.elev }} m</span>
+      {{ status_badge('highland', 'accent') }}
+      <span>{{ station.elev | round(1) }} m</span>
       {% else %}
-      <span>lowland</span>
+      {{ status_badge('lowland') }}
       {% endif %}
     </li>
     {% endfor %}
   </ul>
```

</details>
