<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { garageApi, getErrorMessage } from '../services/api'
import GarageSelector from '../components/GarageSelector.vue'
import { garages, loadGarages, selectedGarageId } from '../services/garageContext'

const route = useRoute()
const router = useRouter()
const spots = ref([])
const loading = ref(true)
const errorMessage = ref('')
const ready = ref(false)
const floorSelection = ref(String(route.query.floor || '1'))
const baySelection = ref('all')
const statusSelection = ref('all')
const floors = computed(() => [...new Set(spots.value.map((spot) => spot.floorNumber))].sort((a, b) => a - b))
const bays = computed(() => [...new Set(spots.value.filter((spot) => String(spot.floorNumber) === floorSelection.value).map((spot) => spot.bayName))].sort())
const visibleSpots = computed(() => spots.value.filter((spot) =>
  String(spot.floorNumber) === floorSelection.value
  && (baySelection.value === 'all' || spot.bayName === baySelection.value)
  && (statusSelection.value === 'all' || spot.status === statusSelection.value),
))
const availableCount = computed(() => visibleSpots.value.filter((spot) => spot.status === 'AVAILABLE').length)

async function loadSpots() {
  loading.value = true
  errorMessage.value = ''
  if (!selectedGarageId.value) {
    spots.value = []
    loading.value = false
    return
  }
  try {
    spots.value = await garageApi.getSpots(selectedGarageId.value)
    if (floors.value.length && !floors.value.includes(Number(floorSelection.value))) {
      floorSelection.value = String(floors.value[0])
    }
  } catch (error) {
    errorMessage.value = getErrorMessage(error)
  } finally {
    loading.value = false
  }
}

async function initialize() {
  try {
    await loadGarages()
    ready.value = true
    await loadSpots()
  } catch (error) {
    errorMessage.value = getErrorMessage(error)
    loading.value = false
  }
}

watch(floorSelection, () => {
  baySelection.value = 'all'
  router.replace({ query: { ...route.query, floor: floorSelection.value } })
})
watch(selectedGarageId, () => {
  if (ready.value) loadSpots()
})
onMounted(initialize)
</script>

<template>
  <section class="view">
    <div class="view-heading">
      <div><p class="eyebrow">GARAGE INVENTORY</p><h1>Parking spots</h1><p class="subheading">Find an open spot or check current occupancy.</p></div>
      <div class="view-actions">
        <GarageSelector v-model="selectedGarageId" :garages="garages" />
        <button class="button button-secondary" type="button" :disabled="loading" @click="loadSpots"><span aria-hidden="true">↻</span> Refresh</button>
      </div>
    </div>
    <p v-if="errorMessage" class="alert alert-error" role="alert">{{ errorMessage }}</p>

    <section v-if="!loading && !garages.length && !errorMessage" class="panel empty-state">
      No garage configured. <RouterLink to="/admin">Add a garage</RouterLink> to get started.
    </section>
    <section v-else class="panel inventory-panel">
      <div class="inventory-toolbar">
        <div class="filter-group">
          <label>Floor
            <select v-model="floorSelection" class="select-control">
              <option v-for="floor in floors" :key="floor" :value="String(floor)">Floor {{ floor }}</option>
            </select>
          </label>
          <label>Bay
            <select v-model="baySelection" class="select-control">
              <option value="all">All bays</option>
              <option v-for="bay in bays" :key="bay" :value="bay">Bay {{ bay }}</option>
            </select>
          </label>
        </div>
        <div class="inventory-status">
          <span><i class="legend-dot dot-green"></i>{{ availableCount }} available</span>
          <span><i class="legend-dot dot-red"></i>{{ visibleSpots.length - availableCount }} occupied</span>
        </div>
      </div>

      <div class="status-tabs" aria-label="Filter by availability">
        <button v-for="filter in [{ value: 'all', label: 'All spots' }, { value: 'AVAILABLE', label: 'Available' }, { value: 'OCCUPIED', label: 'Occupied' }]"
          :key="filter.value" type="button" :class="{ selected: statusSelection === filter.value }" @click="statusSelection = filter.value">
          {{ filter.label }}
        </button>
      </div>

      <div v-if="loading && !spots.length" class="loading-panel" role="status">Loading parking spots…</div>
      <div v-else-if="visibleSpots.length" class="spot-grid">
        <article v-for="spot in visibleSpots" :key="spot.spotId" class="spot-card" :class="spot.status === 'AVAILABLE' ? 'spot-available' : 'spot-occupied'">
          <span class="car-icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" fill="none"><path d="m4 14 1.2-5A2 2 0 0 1 7.1 7.5h9.8A2 2 0 0 1 18.8 9l1.2 5v4h-3v-1.5H7V18H4v-4Z" /><path d="M5 13h14M7.5 17h.01M16.5 17h.01M7 7.5l1-2h8l1 2" /></svg>
          </span>
          <strong class="spot-number">{{ spot.bayName }}{{ spot.spotNumber }}</strong>
          <span class="spot-state">{{ spot.status === 'AVAILABLE' ? 'Available' : 'Occupied' }}</span>
          <span v-if="spot.licensePlate" class="spot-plate">{{ spot.licensePlate }}</span>
        </article>
      </div>
      <div v-else-if="!errorMessage" class="empty-state">No spots match these filters.</div>
      <div v-if="!loading && !spots.length && !errorMessage" class="empty-state">No parking spots have been configured yet.</div>
    </section>
  </section>
</template>
