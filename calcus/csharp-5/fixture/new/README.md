# diffuse-lang

Companion multi-language repository providing progressive, self-contained benchmark projects for *diffuse*. Each subproject evolves across disciplined stages so real-world diffs—refactors, additions, deletions, module splits, and syntax constructs—can be harvested into frozen golden corpora.

## Subprojects

| Directory | Domain | Stack |
| :--- | :--- | :--- |
| `calcus/` | Command-line arithmetic expression calculator | C11, C++20, Go, Python 3.12, TypeScript, JavaScript, Perl v5.40, PHP 8.3, Java 25, Kotlin 2.4, C# 14 |
| `web/meridian/` | **Meridian Observatory** static skywatching almanac | HTML5, CSS3, XML (SVG, Atom 1.0, Sitemap) |
| `web/solstice/html/` | **Solstice** single-page solar clock & daylight calculator | HTML5 with inline CSS, JS, JSON, ES module, event handlers, and SVG assets |
| `web/solstice/astro/` | **Solar Dial Islands** multi-framework clock dial | Astro, Vue 3, Svelte 5, Markdown (YAML/TOML frontmatter), YAML |
| `web/solstice/scss/` | **Solstice Stylesheets** preprocessor showcase | SCSS, Less, HTML5 |
| `web/solstice/react/` | **Solstice React** solar clock & generic station table | React 19, TypeScript (`.tsx`), JavaScript (`.jsx`), JSON |
| `web/solstice/php/` | **Solstice PHP** PHP 8.3/8.4 models & hybrid HTML templates | PHP (`.php`, `.phtml`), HTML5, CSS, JS |
| `web/solstice/templates/` | **Solstice Templates** multi-dialect HTML views | Jinja2 (`.j2`), Handlebars (`.hbs`), Go `html/template` (`.gohtml`) |
| `data/sql/` | **Observatory Telemetry Ledger** hairy SQL schemas, CTEs & triggers | ANSI SQL, PostgreSQL, PL/pgSQL |
| `data/graphql/` | **Observatory Federation Graph** SDL, directives, unions & federation v2 | GraphQL (`.graphql`, `.gql`), Apollo Federation v2 |

## Verification

- `calcus/`: see `calcus/SPEC.md` and each language's `Makefile`.
- `web/meridian/`: see `web/SPEC.md` and run `make -C web/meridian verify`.
- `web/solstice/html/`: see `web/solstice/html/README.md` and run `make -C web/solstice/html verify`.
- `web/solstice/astro/`: see `web/solstice/astro/README.md` and run `make -C web/solstice/astro verify`.
- `web/solstice/scss/`: see `web/solstice/scss/README.md` and run `make -C web/solstice/scss verify`.
- `web/solstice/react/`: see `web/solstice/react/README.md` and run `make -C web/solstice/react verify`.
- `web/solstice/php/`: see `web/solstice/php/README.md` and run `make -C web/solstice/php verify`.
- `web/solstice/templates/`: see `web/solstice/templates/README.md` and run `make -C web/solstice/templates verify`.
- `data/sql/`: see `data/sql/README.md` and run `make -C data/sql verify`.
- `data/graphql/`: see `data/graphql/README.md` and run `make -C data/graphql verify`.

## License

MIT — see `calcus/LICENSE`.
