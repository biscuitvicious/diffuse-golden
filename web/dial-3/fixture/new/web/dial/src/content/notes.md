+++
title = "Solar Dial Engineering Notes"
stage = 3
updated = "2027-01-02"

[solar]
obliquity_deg = 23.44
civil_twilight = -6
astronomical_twilight = -18
+++

# Engineering Notes

Notes covering cross-framework props between Astro, Vue, and Svelte islands.

```svelte
{#await ephemerisPromise}
  <p>Loading ephemeris...</p>
{:then data}
  <p>{data.length} stations ready</p>
{/await}
```

```astro
---
const title = "Solar Dial";
---
<Layout title={title} />
```
