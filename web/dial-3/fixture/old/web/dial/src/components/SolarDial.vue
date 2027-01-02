<script setup lang="ts">
import { computed, ref } from "vue";

interface Props {
  stationName: string;
  latitude: number;
  dayOfYear?: number;
}

const props = withDefaults(defineProps<Props>(), {
  dayOfYear: 1,
});

const mode = ref<"noon" | "solstice">("noon");
const degreeTicks = [0, 30, 60, 90, 120, 150, 180];

/**
 * Estimate solar declination in degrees for a 1-indexed day of year.
 * @param doy Day of year (1..365)
 * @returns Declination angle in degrees
 */
function solarDeclination(doy: number): number {
  return 23.44 * Math.sin(((2 * Math.PI) / 365) * (doy - 81));
}

const effectiveDoy = computed<number>(() =>
  mode.value === "solstice" ? 172 : props.dayOfYear,
);

const declination = computed<number>(() => solarDeclination(effectiveDoy.value));

const noonElevation = computed<number>(() =>
  Math.max(0, 90 - Math.abs(props.latitude - declination.value)),
);

const markerStyle = computed(() => {
  const angle = Math.PI * (1 - Math.min(1, noonElevation.value / 90));
  return {
    transform: `rotate(${(angle * 180) / Math.PI}deg)`,
  };
});

function setMode(next: "noon" | "solstice") {
  mode.value = next;
}

function resetDial() {
  mode.value = "noon";
}
</script>

<template>
  <section class="panel dial-card">
    <div class="dial-head">
      <h2>{{ stationName }} Solar Dial</h2>
      <div class="modes">
        <button type="button" :class="{ active: mode === 'noon' }" @click="setMode('noon')">
          Today
        </button>
        <button type="button" :class="{ active: mode === 'solstice' }" @click="setMode('solstice')">
          Solstice
        </button>
        <a href="#reset" @click.prevent="resetDial()">Reset</a>
      </div>
    </div>

    <p v-if="noonElevation > 0" class="readout">
      Noon elevation: <strong>{{ noonElevation.toFixed(1) }}&deg;</strong>
      (DOY {{ effectiveDoy }})
    </p>
    <p v-else class="readout">Polar night</p>

    <svg viewBox="0 0 180 100" width="100%" height="120" role="img" aria-label="Solar elevation dial">
      <line x1="12" y1="84" x2="168" y2="84" class="horizon" />
      <path d="M 24 84 A 66 60 0 0 1 156 84" class="arc" />
      <line
        v-for="tick in degreeTicks"
        :key="tick"
        class="tick"
        :x1="90 + 60 * Math.cos((tick * Math.PI) / 180)"
        :y1="84 - 54 * Math.sin((tick * Math.PI) / 180)"
        :x2="90 + 68 * Math.cos((tick * Math.PI) / 180)"
        :y2="84 - 62 * Math.sin((tick * Math.PI) / 180)"
      />
      <circle cx="118" cy="34" r="8" class="sun" :style="markerStyle" />
    </svg>

    <slot #caption>
      <p class="caption">Mode: {{ mode }}</p>
    </slot>
  </section>
</template>

<style scoped lang="scss">
:root {
  --dial-gold: #f59e0b;
  --dial-amber: #b45309;
}

.dial-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.dial-card h2 {
  margin: 0;
  font-size: 1.2rem;
}

.modes {
  display: flex;
  align-items: center;
  gap: 0.4rem;
}

.modes button.active {
  background-color: var(--dial-gold);
  color: #0f172a;
  border-color: var(--dial-amber);
}

.readout {
  margin: 0.5rem 0 0.75rem;
  color: #475569;
}

.horizon {
  stroke: #64748b;
  stroke-width: 1.5;
  stroke-dasharray: 4 3;
}

.tick {
  stroke: #94a3b8;
  stroke-width: 1.2;
}

.arc {
  fill: none;
  stroke: var(--dial-gold);
  stroke-width: 3;
}

.sun {
  fill: var(--dial-gold);
  stroke: var(--dial-amber);
  stroke-width: 1.5;
}

.caption {
  margin: 0.35rem 0 0;
  font-size: 0.85rem;
  color: #64748b;
}
</style>
