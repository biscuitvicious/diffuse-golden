<script context="module" lang="ts">
  export const DEFAULT_LAT = 51.48;
</script>

<script lang="ts">
  export interface Station {
    id: string;
    name: string;
    lat: number;
    tz: string;
    hemisphere?: "north" | "south";
  }

  export let stations: Station[] = [];
  export let selected: string = stations[0]?.id ?? "meridian";

  let query = "";
  let hemisphere: "all" | "north" | "south" = "all";
  let latitude = stations[0]?.lat ?? DEFAULT_LAT;
  let disabled = false;

  $: filtered = stations.filter((st) => {
    if (hemisphere !== "all" && st.hemisphere !== hemisphere) return false;
    return st.name.toLowerCase().includes(query.trim().toLowerCase());
  });

  $: ephemerisPromise = Promise.resolve(
    filtered.map((st) => ({ id: st.id, daylight: computeDaylight(st.lat) })),
  );

  function select(id: string) {
    const match = stations.find((st) => st.id === id);
    if (!match) return;
    selected = match.id;
    latitude = match.lat;
  }

  function handleInput(event: Event) {
    const target = event.currentTarget as HTMLInputElement;
    latitude = Number(target.value);
  }

  function computeDaylight(latDeg: number): string {
    const rad = (latDeg * Math.PI) / 180;
    const decl = (23.44 * Math.sin(((2 * Math.PI) / 365) * -80) * Math.PI) / 180;
    const cosH = Math.max(-1, Math.min(1, -Math.tan(rad) * Math.tan(decl)));
    return ((2 * Math.acos(cosH) * 12) / Math.PI).toFixed(1);
  }

  function formatTzBadge(tz: string): string {
    return `<code>${tz}</code>`;
  }
</script>

<section class="panel">
  <h2>Stations</h2>
  <div class="controls">
    <input type="search" placeholder="Filter stations..." bind:value={query} {disabled} />
    <select bind:value={hemisphere} aria-label="Hemisphere">
      <option value="all">All hemispheres</option>
      <option value="north">North</option>
      <option value="south">South</option>
    </select>
    <label>
      Lat ({latitude.toFixed(1)}&deg;)
      <input type="range" min="-66" max="66" step="0.5" value={latitude} on:input={handleInput} />
    </label>
  </div>

  {#await ephemerisPromise}
    <p class="empty">Computing ephemeris&hellip;</p>
  {:then rows}
    {#key selected}
      <p class="empty">{rows.length} station(s) ready &middot; active: {selected}</p>
    {/key}
  {:catch err}
    <p class="empty">Error: {err.message}</p>
  {/await}

  {#if filtered.length > 0}
    <ul class="station-list">
      {#each filtered as st (st.id)}
        {@const daylight = computeDaylight(st.lat)}
        <li>
          <button
            type="button"
            class:active={st.id === selected}
            on:click={() => select(st.id)}
          >
            <span>{st.name}</span>
            <span class="meta">{daylight}h &middot; {@html formatTzBadge(st.tz)}</span>
          </button>
        </li>
      {/each}
    </ul>
  {:else if query.length > 0}
    <p class="empty">No stations match "{query}".</p>
  {:else}
    <p class="empty">No stations loaded.</p>
  {/if}
</section>

<style lang="scss">
  h2 {
    margin: 0 0 0.75rem;
    font-size: 1.2rem;
  }

  .controls {
    display: flex;
    flex-direction: column;
    gap: 0.5rem;
    margin-bottom: 0.75rem;
  }

  .station-list {
    list-style: none;
    margin: 0;
    padding: 0;
    display: grid;
    gap: 0.45rem;
  }

  button {
    width: 100%;
    display: flex;
    justify-content: space-between;
    padding: 0.5rem 0.7rem;
    border: 1px solid #cbd5e1;
    border-radius: 0.35rem;
    background-color: #ffffff;
    cursor: pointer;
  }

  button.active {
    border-color: #d97706;
    background-color: #fef3c7;
  }

  button:focus-visible {
    outline: 2px solid #b45309;
    outline-offset: 2px;
  }

  .meta {
    color: #64748b;
    font-size: 0.9rem;
  }

  .empty {
    margin: 0.5rem 0 0;
    color: #64748b;
    font-style: italic;
  }
</style>
