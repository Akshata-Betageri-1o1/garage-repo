<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { garageApi, getErrorMessage } from '../services/api'
import GarageSelector from '../components/GarageSelector.vue'
import { garages, loadGarages, selectedGarageId } from '../services/garageContext'

const entries = ref([])
const loading = ref(true)
const errorMessage = ref('')
const query = ref('')
const fromDate = ref('')
const toDate = ref('')
const appliedFilters = ref({ query: '', fromDate: '', toDate: '' })
const ready = ref(false)
const filteredEntries = computed(() => entries.value.filter((entry) => {
  const plateMatches = !appliedFilters.value.query || entry.licensePlate.toLowerCase().includes(appliedFilters.value.query.toLowerCase())
  const sessionDate = new Date(entry.checkInTime).toISOString().slice(0, 10)
  const afterFrom = !appliedFilters.value.fromDate || sessionDate >= appliedFilters.value.fromDate
  const beforeTo = !appliedFilters.value.toDate || sessionDate <= appliedFilters.value.toDate
  return plateMatches && afterFrom && beforeTo
}))

async function loadHistory() {
  loading.value = true
  errorMessage.value = ''
  if (!selectedGarageId.value) {
    entries.value = []
    loading.value = false
    return
  }
  try {
    entries.value = await garageApi.getHistory(selectedGarageId.value)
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
    await loadHistory()
  } catch (error) {
    errorMessage.value = getErrorMessage(error)
    loading.value = false
  }
}

function searchHistory() {
  appliedFilters.value = { query: query.value.trim(), fromDate: fromDate.value, toDate: toDate.value }
}

function formatDate(value) {
  if (!value) return '—'
  return new Intl.DateTimeFormat('en', { day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit', hour12: false }).format(new Date(value))
}

function durationLabel(entry) {
  if (!entry.checkOutTime) return 'Active'
  const minutes = Math.max(0, Math.round((new Date(entry.checkOutTime) - new Date(entry.checkInTime)) / 60000))
  if (minutes < 60) return `${minutes} min`
  const hours = Math.floor(minutes / 60)
  const remaining = minutes % 60
  return remaining ? `${hours} hr ${remaining} min` : `${hours} hr`
}

watch(selectedGarageId, () => {
  if (ready.value) loadHistory()
})
onMounted(initialize)
</script>

<template>
  <section class="view">
    <div class="view-heading">
      <div><p class="eyebrow">GARAGE RECORDS</p><h1>Parking history</h1><p class="subheading">Search vehicle visits and review their parking sessions.</p></div>
      <div class="view-actions">
        <GarageSelector v-model="selectedGarageId" :garages="garages" />
        <button class="button button-secondary" type="button" :disabled="loading" @click="loadHistory"><span aria-hidden="true">↻</span> Refresh</button>
      </div>
    </div>
    <p v-if="errorMessage" class="alert alert-error" role="alert">{{ errorMessage }}</p>
    <section v-if="!loading && !garages.length && !errorMessage" class="panel empty-state">
      No garage configured. <RouterLink to="/admin">Add a garage</RouterLink> to get started.
    </section>
    <section v-else class="panel history-panel">
      <form class="history-filters" @submit.prevent="searchHistory">
        <label class="search-field"><span aria-hidden="true">⌕</span><input v-model="query" type="search" placeholder="Search by vehicle number…" aria-label="Search by vehicle number" /></label>
        <label class="date-field"><span>From</span><input v-model="fromDate" type="date" aria-label="From date" /></label>
        <label class="date-field"><span>To</span><input v-model="toDate" type="date" aria-label="To date" /></label>
        <button class="button button-primary search-button" type="submit">⌕ <span>Search</span></button>
      </form>
      <div class="table-wrap">
        <table class="history-table">
          <thead><tr><th>#</th><th>Vehicle registration</th><th>Floor</th><th>Bay</th><th>Spot</th><th>Check-in time</th><th>Check-out time</th><th>Duration</th></tr></thead>
          <tbody>
            <tr v-for="(entry, index) in filteredEntries" :key="entry.sessionId">
              <td>{{ index + 1 }}</td><td><strong class="plate-value">{{ entry.licensePlate }}</strong></td><td>{{ entry.spot.floorNumber }}</td><td>{{ entry.spot.bayName }}</td><td>{{ entry.spot.spotNumber }}</td><td>{{ formatDate(entry.checkInTime) }}</td><td>{{ formatDate(entry.checkOutTime) }}</td><td><span :class="{ 'active-label': !entry.checkOutTime }">{{ durationLabel(entry) }}</span></td>
            </tr>
            <tr v-if="!loading && filteredEntries.length === 0"><td colspan="8" class="table-empty">{{ entries.length ? 'No sessions match your search.' : 'No parking sessions recorded yet.' }}</td></tr>
            <tr v-if="loading && entries.length === 0"><td colspan="8" class="table-empty">Loading parking history…</td></tr>
          </tbody>
        </table>
      </div>
      <div class="table-footer"><span>Showing <strong>{{ filteredEntries.length }}</strong> of {{ entries.length }} sessions</span><span>Times shown in your local timezone</span></div>
    </section>
  </section>
</template>
