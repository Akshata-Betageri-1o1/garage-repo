<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { garageApi, getErrorMessage } from '../services/api'
import GarageSelector from '../components/GarageSelector.vue'
import { garages, loadGarages, selectedGarageId } from '../services/garageContext'

const summary = ref(null)
const loading = ref(true)
const errorMessage = ref('')
const ready = ref(false)
const localHour = new Date().getHours()
const greeting = localHour < 12 ? 'Good morning' : localHour < 16 ? 'Good afternoon' : 'Good evening'
const occupancy = computed(() => summary.value?.occupancyRate || 0)

async function loadDashboard() {
  loading.value = true
  errorMessage.value = ''
  if (!selectedGarageId.value) {
    summary.value = null
    loading.value = false
    return
  }
  try {
    summary.value = await garageApi.getDashboard(selectedGarageId.value)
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
    await loadDashboard()
  } catch (error) {
    errorMessage.value = getErrorMessage(error)
    loading.value = false
  }
}

function formatTime(value) {
  return new Intl.DateTimeFormat('en', { hour: '2-digit', minute: '2-digit', hour12: false }).format(new Date(value))
}

watch(selectedGarageId, () => {
  if (ready.value) loadDashboard()
})
onMounted(initialize)
</script>

<template>
  <section class="view">
    <div class="view-heading">
      <div>
        <p class="eyebrow">OVERVIEW</p>
        <h1>{{ greeting }}, Operator <span class="heading-wave">✦</span></h1>
        <p class="subheading">Here’s what’s happening in your garage today.</p>
      </div>
      <div class="view-actions">
        <GarageSelector v-model="selectedGarageId" :garages="garages" />
        <button class="button button-secondary" type="button" :disabled="loading" @click="loadDashboard">
          <span aria-hidden="true">↻</span> Refresh
        </button>
      </div>
    </div>

    <p v-if="errorMessage" class="alert alert-error" role="alert">{{ errorMessage }}</p>
    <div v-if="!loading && !garages.length && !errorMessage" class="empty-state">
      No garage configured. <RouterLink to="/admin">Add a garage</RouterLink> to get started.
    </div>
    <div v-if="loading && !summary" class="loading-panel" role="status">Loading garage overview…</div>
    <template v-else-if="summary">
      <div class="summary-grid">
        <article class="summary-card">
          <div class="summary-icon icon-blue">▦</div>
          <div><p>Total spots</p><strong>{{ summary.totalSpots }}</strong></div>
          <span class="summary-footnote">Across {{ summary.floors.length }} floors</span>
        </article>
        <article class="summary-card">
          <div class="summary-icon icon-green">✓</div>
          <div><p>Available</p><strong>{{ summary.availableSpots }}</strong></div>
          <span class="summary-footnote positive">Ready to park</span>
        </article>
        <article class="summary-card">
          <div class="summary-icon icon-red">▣</div>
          <div><p>Occupied</p><strong>{{ summary.occupiedSpots }}</strong></div>
          <span class="summary-footnote">Active sessions</span>
        </article>
        <article class="summary-card occupancy-card">
          <div class="donut" :style="{ '--occupancy': `${occupancy}%` }"><span>{{ occupancy }}%</span></div>
          <div><p>Occupancy rate</p><strong class="occupancy-label">{{ occupancy < 50 ? 'Low' : occupancy < 80 ? 'Moderate' : 'High' }}</strong></div>
          <span class="summary-footnote">Live capacity</span>
        </article>
      </div>

      <div class="dashboard-columns">
        <section class="panel floor-panel">
          <div class="panel-heading">
            <div><h2>Garage overview</h2><p>Floor and bay utilization</p></div>
            <RouterLink class="text-link" to="/spots">View spots <span aria-hidden="true">→</span></RouterLink>
          </div>
          <div class="floor-list">
            <article v-for="floor in summary.floors" :key="floor.floorNumber" class="floor-card">
              <div class="floor-card-heading">
                <div><span class="floor-symbol">F{{ floor.floorNumber }}</span><strong>Floor {{ floor.floorNumber }}</strong></div>
                <span class="floor-capacity">{{ floor.occupiedSpots }} / {{ floor.totalSpots }} occupied</span>
              </div>
              <div class="progress-track"><span :style="{ width: `${floor.totalSpots ? (floor.occupiedSpots / floor.totalSpots) * 100 : 0}%` }"></span></div>
              <div v-for="bay in floor.bays" :key="bay.bayName" class="bay-row">
                <span>Bay {{ bay.bayName }}</span>
                <div class="mini-track"><span :style="{ width: `${bay.totalSpots ? (bay.occupiedSpots / bay.totalSpots) * 100 : 0}%` }"></span></div>
                <strong>{{ bay.occupiedSpots }} / {{ bay.totalSpots }}</strong>
              </div>
              <RouterLink class="floor-link" :to="{ name: 'spots', query: { floor: floor.floorNumber } }">Explore floor <span aria-hidden="true">↗</span></RouterLink>
            </article>
          </div>
        </section>

        <section class="panel activity-panel">
          <div class="panel-heading">
            <div><h2>Recent activity</h2><p>Latest vehicle movements</p></div>
            <RouterLink class="text-link" to="/history">View all <span aria-hidden="true">→</span></RouterLink>
          </div>
          <div v-if="summary.recentActivity.length" class="activity-list">
            <article v-for="item in summary.recentActivity" :key="item.sessionId" class="activity-item">
              <span class="activity-dot" :class="item.activity === 'Checked In' ? 'dot-green' : 'dot-blue'">
                {{ item.activity === 'Checked In' ? '↗' : '↙' }}
              </span>
              <div class="activity-copy">
                <strong>{{ item.licensePlate }} <span>{{ item.activity }}</span></strong>
                <p>Floor {{ item.spot.floorNumber }} · Bay {{ item.spot.bayName }} · Spot {{ item.spot.spotNumber }}</p>
              </div>
              <time>{{ formatTime(item.timestamp) }}</time>
            </article>
          </div>
          <div v-else class="empty-state">No recent vehicle activity.</div>
          <RouterLink class="button button-primary full-button" to="/check-in"><span aria-hidden="true">+</span> Check in a vehicle</RouterLink>
        </section>
      </div>
    </template>
    <div v-else-if="!errorMessage && garages.length" class="empty-state">No dashboard data is available.</div>
  </section>
</template>
