<script lang="ts">
  export interface Station {
    id: string;
    name: string;
    lat: number;
    tz: string;
  }

  export let stations: Station[] = [];
  export let selected: string = stations[0]?.id ?? "meridian";

  function select(id: string) {
    selected = id;
  }
</script>

<section class="panel">
  <h2>Stations</h2>
  <ul class="station-list">
    {#each stations as st (st.id)}
      <li>
        <button type="button" on:click={() => select(st.id)}>
          <span>{st.name}</span>
          <span class="meta">{st.lat.toFixed(2)}&deg; &middot; {st.tz}</span>
        </button>
      </li>
    {/each}
  </ul>
</section>

<style>
  h2 {
    margin: 0 0 0.75rem;
    font-size: 1.2rem;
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

  .meta {
    color: #64748b;
    font-size: 0.9rem;
  }
</style>
