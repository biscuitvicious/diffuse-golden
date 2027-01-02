### Diff Summary

**6 files changed**: **-16** deletions, **+60** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `README.md` | `2.7kB +267B` | -0 | +2 |
| `web/solstice/harness/verify_templates.py` | `4kB +194B` | -4 | +6 |
| `web/solstice/templates/Makefile` | `141B` | -1 | +1 |
| `web/solstice/templates/go/almanac.gohtml` | `1kB +333B` | -2 | +17 |
| `web/solstice/templates/hbs/station_card.hbs` | `0.9kB +256B` | -3 | +14 |
| `web/solstice/templates/jinja/dashboard.html.j2` | `1.4kB +309B` | -6 | +20 |

<details open>
<summary><b>README.md</b> <code>(2.7kB +267B: -0 +2)</code></summary>

```diff
@@ -12,8 +12,9 @@
 | `web/solstice/astro/` | **Solar Dial Islands** multi-framework clock dial | Astro, Vue 3, Svelte 5, Markdown (YAML/TOML frontmatter), YAML |
 | `web/solstice/scss/` | **Solstice Stylesheets** preprocessor showcase | SCSS, Less, HTML5 |
 | `web/solstice/react/` | **Solstice React** solar clock & generic station table | React 19, TypeScript (`.tsx`), JavaScript (`.jsx`), JSON |
 | `web/solstice/php/` | **Solstice PHP** PHP 8.3/8.4 models & hybrid HTML templates | PHP (`.php`, `.phtml`), HTML5, CSS, JS |
+| `web/solstice/templates/` | **Solstice Templates** multi-dialect HTML views | Jinja2 (`.j2`), Handlebars (`.hbs`), Go `html/template` (`.gohtml`) |
 | `data/sql/` | **Observatory Telemetry Ledger** hairy SQL schemas, CTEs & triggers | ANSI SQL, PostgreSQL, PL/pgSQL |
 | `data/graphql/` | **Observatory Federation Graph** SDL, directives, unions & federation v2 | GraphQL (`.graphql`, `.gql`), Apollo Federation v2 |
 
 ## Verification

@@ -24,8 +25,9 @@
 - `web/solstice/astro/`: see `web/solstice/astro/README.md` and run `make -C web/solstice/astro verify`.
 - `web/solstice/scss/`: see `web/solstice/scss/README.md` and run `make -C web/solstice/scss verify`.
 - `web/solstice/react/`: see `web/solstice/react/README.md` and run `make -C web/solstice/react verify`.
 - `web/solstice/php/`: see `web/solstice/php/README.md` and run `make -C web/solstice/php verify`.
+- `web/solstice/templates/`: see `web/solstice/templates/README.md` and run `make -C web/solstice/templates verify`.
 - `data/sql/`: see `data/sql/README.md` and run `make -C data/sql verify`.
 - `data/graphql/`: see `data/graphql/README.md` and run `make -C data/graphql verify`.
 
 ## License
```

</details>

<details open>
<summary><b>web/solstice/harness/verify_templates.py</b> <code>(4kB +194B: -4 +6)</code></summary>

```diff
@@ -24,11 +24,13 @@
     for required in ["{% extends", "{% block", "{% for"]:
         if required not in text:
             raise AssertionError(f"{path}: missing {required!r}")
     if stage >= 2:
-        for required in ["| round(", "| default(", "{% macro", "<option"]:
+        for required in ["| round(", "| default(", "<option"]:
             if required not in text:
                 raise AssertionError(f"{path}: stage {stage} missing {required!r}")
+        if not re.search(r"\{%-?\s*macro\b", text):
+            raise AssertionError(f"{path}: stage {stage} missing macro block")
     if stage >= 3:
         for required in ["{%-", "-%}", "{{-", "-}}", "<style>", "<script>"]:
             if required not in text:
                 raise AssertionError(f"{path}: stage {stage} missing {required!r}")

@@ -41,11 +43,11 @@
     stripped = re.sub(r"\{\{!--.*?--\}\}", "", text, flags=re.S)
     check_balanced(stripped, "{{{", "}}}", "Handlebars raw tags", path)
     no_raw = stripped.replace("{{{", "").replace("}}}", "")
     check_balanced(no_raw, "{{", "}}", "Handlebars tags", path)
-    for required in ["{{#each", "{{/each}}", "{{#if", "{{/if}}"]:
-        if required not in text:
-            raise AssertionError(f"{path}: missing {required!r}")
+    for pat, label in [(r"\{\{~?#each\b", "#each"), (r"\{\{~?/each~?\}\}", "/each"), (r"\{\{~?#if\b", "#if"), (r"\{\{~?/if~?\}\}", "/if")]:
+        if not re.search(pat, text):
+            raise AssertionError(f"{path}: missing {label!r}")
     if stage >= 2:
         for required in ["{{!--", "{{> ", "as |", "(gt ", "@index", "this."]:
             if required not in text:
                 raise AssertionError(f"{path}: stage {stage} missing {required!r}")
```

</details>

<details open>
<summary><b>web/solstice/templates/Makefile</b> <code>(141B: -1 +1)</code></summary>

```diff
@@ -1,5 +1,5 @@
-STAGE = 2
+STAGE = 3
 PYTHON ?= python3
 
 .PHONY: verify clean
 
```

</details>

<details open>
<summary><b>web/solstice/templates/go/almanac.gohtml</b> <code>(1kB +333B: -2 +17)</code></summary>

```diff
@@ -1,17 +1,24 @@
+{{- define "almanac" -}}
 {{/*
   Go html/template almanac view.
   Demonstrates range variables, pipelines, and inline attribute conditions.
 */}}
+<style>
+  .almanac {
+    font-family: system-ui, sans-serif;
+    line-height: 1.5;
+  }
+</style>
 <section class="almanac">
-  <h1>{{.Title}}</h1>
+  <h1>{{- .Title -}}</h1>
   <form method="get">
     <select name="station">
-      {{range .Stations}}
+      {{- range .Stations -}}
       <option value="{{.Code}}" {{if .Selected}}selected{{end}}>
         {{.Name}} ({{.Elev | printf "%.1f"}} m)
       </option>
-      {{end}}
+      {{- end -}}
     </select>
   </form>
   <ul>
     {{range $i, $s := .Stations}}

@@ -24,5 +31,13 @@
       {{end}}
     </li>
     {{end}}
   </ul>
+  {{with .Footer}}
+  {{template "footer" .}}
+  {{end}}
 </section>
+<script>
+  const rows = document.querySelectorAll('.almanac li[data-row]');
+  console.debug('almanac rows:', rows.length);
+</script>
+{{- end -}}
```

</details>

<details open>
<summary><b>web/solstice/templates/hbs/station_card.hbs</b> <code>(0.9kB +256B: -3 +14)</code></summary>

```diff
@@ -1,19 +1,30 @@
 {{!--
   Handlebars station cards partial.
   Handles block params, subexpressions, and {{ raw }} braces inside comments.
 --}}
+<style>
+  .station-cards {
+    display: grid;
+    grid-template-columns: repeat(auto-fit, minmax(14rem, 1fr));
+    gap: 0.75rem;
+  }
+  .card.is-online {
+    border-color: #16a34a;
+  }
+</style>
 <section class="station-cards">
-  {{#each stations as |station|}}
+  {{~#each stations as |station|~}}
   <article class="card {{#if station.active}}is-online{{/if}}" data-index="{{@index}}">
-    <h2>{{this.name}}</h2>
+    <h2>{{~this.name~}}</h2>
     {{> badge label=station.region index=@index}}
+    <div class="notes">{{{ station.summaryHtml }}}</div>
     {{! Inline note: elevation threshold is 1500m }}
     {{#if (gt station.elev 1500)}}
     <p class="highland">Elevation: {{station.elev}} m</p>
     {{else}}
     <p>Elevation: {{station.elev}} m (lowland)</p>
     {{/if}}
     <button type="button" {{#if station.disabled}}disabled{{/if}}>Inspect</button>
   </article>
-  {{/each}}
+  {{~/each~}}
 </section>
```

</details>

<details open>
<summary><b>web/solstice/templates/jinja/dashboard.html.j2</b> <code>(1.4kB +309B: -6 +20)</code></summary>

```diff
@@ -4,22 +4,32 @@
   Solstice Jinja2 observatory dashboard.
   Renders station filters, elevation formatting, and highland badges.
 #}
 
-{% macro status_badge(label, tone='neutral') %}
-<span class="badge badge-{{ tone }}">{{ label }}</span>
-{% endmacro %}
+{%- macro status_badge(label, tone='neutral') -%}
+<span class="badge badge-{{- tone -}}">{{- label -}}</span>
+{%- endmacro -%}
 
 {% block content %}
+<style>
+  .solstice-dashboard {
+    display: grid;
+    gap: 1rem;
+  }
+  .badge-accent {
+    color: #b45309;
+    font-weight: 600;
+  }
+</style>
 <section class="solstice-dashboard">
   <h1>{{ title | default('Solstice Observatory') }}</h1>
   <form method="get">
     <select name="station">
-      {% for s in stations %}
+      {%- for s in stations -%}
       <option value="{{ s.code }}" {% if s.code == selected_code %}selected{% endif %}>
-        {{ s.name }} ({{ s.elev | round(1) | default('n/a') }} m)
+        {{- s.name }} ({{ s.elev | round(1) | default('n/a') }} m)
       </option>
-      {% endfor %}
+      {%- endfor -%}
     </select>
   </form>
   <ul class="station-list">
     {% for station in stations %}

@@ -34,5 +44,9 @@
     </li>
     {% endfor %}
   </ul>
 </section>
+<script>
+  const select = document.querySelector('select[name="station"]');
+  select?.addEventListener('change', () => select.form?.submit());
+</script>
 {% endblock %}
```

</details>
