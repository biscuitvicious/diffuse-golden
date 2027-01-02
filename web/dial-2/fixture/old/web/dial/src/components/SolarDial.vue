<script setup lang="ts">
import { computed } from "vue";

interface Props {
  stationName: string;
  latitude: number;
  dayOfYear?: number;
}

const props = withDefaults(defineProps<Props>(), {
  dayOfYear: 1,
});

const declination = computed<number>(() =>
  23.44 * Math.sin(((2 * Math.PI) / 365) * (props.dayOfYear - 81)),
);

const noonElevation = computed<number>(() =>
  Math.max(0, 90 - Math.abs(props.latitude - declination.value)),
);

const markerStyle = computed(() => {
  const angle = Math.PI * (1 - Math.min(1, noonElevation.value / 90));
  return {
    transform: `rotate(${(angle * 180) / Math.PI}deg)`,
  };
});
</script>

<template>
  <section class="panel dial-card">
    <h2>{{ stationName }} Solar Dial</h2>
    <p v-if="noonElevation > 0" class="readout">
      Noon elevation: <strong>{{ noonElevation.toFixed(1) }}&deg;</strong>
    </p>
    <p v-else class="readout">Polar night</p>
    <svg viewBox="0 0 180 100" width="100%" height="120" role="img" aria-label="Solar elevation dial">
      <line x1="12" y1="84" x2="168" y2="84" class="horizon" />
      <path d="M 24 84 A 66 60 0 0 1 156 84" class="arc" />
      <circle cx="118" cy="34" r="8" class="sun" :style="markerStyle" />
    </svg>
  </section>
</template>

<style scoped>
.dial-card h2 {
  margin: 0 0 0.5rem;
  font-size: 1.2rem;
}

.readout {
  margin: 0 0 0.75rem;
  color: #475569;
}

.horizon {
  stroke: #64748b;
  stroke-width: 1.5;
  stroke-dasharray: 4 3;
}

.arc {
  fill: none;
  stroke: #f59e0b;
  stroke-width: 3;
}

.sun {
  fill: #f59e0b;
  stroke: #b45309;
  stroke-width: 1.5;
}
</style>
