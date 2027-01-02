---
title: Solar Dial Almanac
updated: 2027-01-02
author: Meridian Editorial
revision: 2
draft: false
observatory:
  name: Meridian
  hemisphere: north
  latitude: 51.48
tags:
  - solar
  - astro
  - vue
  - svelte
---

# Solar Dial Almanac

The clock dial combines a Vue elevation display with a Svelte station selector
hosted inside a static Astro page.

```ts
export function solarDeclination(dayOfYear: number): number {
  return 23.44 * Math.sin(((2 * Math.PI) / 365) * (dayOfYear - 81));
}
```

```vue
<template>
  <SolarDial :latitude="51.48" @click="setMode('noon')" />
</template>
```
