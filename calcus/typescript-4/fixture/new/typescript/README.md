# calcus (TypeScript)

Zero-dependency erasable TypeScript implementation of `calcus` running directly
on Node.js 22+ following `../SPEC.md`.

## Test

```sh
make test
```

Stage: **4** — Full `Complex` value model with Smith's scaled division,
imaginary literals, principal-branch complex elementary functions (`sqrt`,
`abs`, `exp`, `ln`, `log10`, `^`), `conj`/`re`/`im`/`arg`, and canonical complex
formatting.
