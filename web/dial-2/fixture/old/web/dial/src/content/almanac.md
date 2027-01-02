---
title: Solar Dial Almanac
updated: 2027-01-02
author: Meridian Editorial
draft: false
tags:
  - solar
  - astro
  - islands
---

# Solar Dial Almanac

The clock dial combines a Vue elevation display with a Svelte station selector
hosted inside a static Astro page.

```ts
export function solarDeclination(dayOfYear: number): number {
  return 23.44 * Math.sin(((2 * Math.PI) / 365) * (dayOfYear - 81));
}
```
