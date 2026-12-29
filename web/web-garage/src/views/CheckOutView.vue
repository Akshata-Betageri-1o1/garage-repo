<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { garageApi, getErrorMessage } from '../services/api'
import GarageSelector from '../components/GarageSelector.vue'
import { garages, loadGarages, selectedGarageId } from '../services/garageContext'

const licensePlate = ref('')
const activeSession = ref(null)
const errorMessage = ref('')
const successMessage = ref('')
const loading = ref(false)
const submitting = ref(false)
const garageReady = ref(false)
const normalizedPlate = computed(() => licensePlate.value.trim().toUpperCase())

async function findVehicle() {
  if (!normalizedPlate.value) {
    errorMessage.value = 'Enter a vehicle registration number to search.'
    return
  }
  loading.value = true
  errorMessage.value = ''
  successMessage.value = ''
  activeSession.value = null
  try {
    if (!garageReady.value || !selectedGarageId.value) {
      throw new Error('Select a configured garage before searching for a vehicle.')
    }
    const sessions = await garageApi.getActiveSessions(selectedGarageId.value)
    activeSession.value = sessions.find((session) => session.licensePlate.toUpperCase() === normalizedPlate.value) || null
    if (!activeSession.value) errorMessage.value = `No active parking session was found for ${normalizedPlate.value}.`
  } catch (error) {
    errorMessage.value = getErrorMessage(error)
  } finally {
    loading.value = false
  }
}

async function confirmCheckOut() {
  submitting.value = true
  errorMessage.value = ''
  try {
    const checkedOut = await garageApi.checkOut(activeSession.value.licensePlate, selectedGarageId.value)
    successMessage.value = `${checkedOut.licensePlate} has been checked out. Spot ${checkedOut.spot.spotNumber} is now available.`
    activeSession.value = null
    licensePlate.value = ''
  } catch (error) {
    errorMessage.value = getErrorMessage(error)
  } finally {
    submitting.value = false
  }
}

async function initialize() {
  try {
    await loadGarages()
    garageReady.value = true
  } catch (error) {
    errorMessage.value = getErrorMessage(error)
  }
}

watch(selectedGarageId, () => {
  activeSession.value = null
  successMessage.value = ''
  errorMessage.value = ''
})

function formatDate(value) {
  return new Intl.DateTimeFormat('en', { dateStyle: 'medium', timeStyle: 'short' }).format(new Date(value))
}

onMounted(initialize)
</script>

<template>
  <section class="view">
    <div class="view-heading">
      <div><p class="eyebrow">PARKING OPERATIONS</p><h1>Check out</h1><p class="subheading">Find an active session and release its assigned spot.</p></div>
      <GarageSelector v-model="selectedGarageId" :garages="garages" />
    </div>
    <div v-if="garageReady && !garages.length" class="panel empty-state">
      No garage configured. <RouterLink to="/admin">Add a garage</RouterLink> to get started.
    </div>
    <div v-else class="workflow-grid checkout-grid">
      <section class="panel form-panel">
        <div class="panel-heading"><div><h2>Find a vehicle</h2><p>Look up the active parking session.</p></div><span class="step-badge">01</span></div>
        <form @submit.prevent="findVehicle">
          <label class="field-label" for="checkout-plate">Vehicle registration number <span class="required">*</span></label>
          <div class="input-with-icon"><span aria-hidden="true">▱</span><input id="checkout-plate" v-model="licensePlate" class="text-input" maxlength="20" placeholder="e.g. KA03AB1234" autocomplete="off" required /></div>
          <button class="button button-primary form-submit find-button" type="submit" :disabled="loading">{{ loading ? 'Searching…' : '⌕  Find vehicle' }}</button>
        </form>
        <p v-if="errorMessage" class="alert alert-error" role="alert">{{ errorMessage }}</p>
        <p v-if="successMessage" class="alert alert-success" role="status">{{ successMessage }}</p>
      </section>
      <section class="panel session-panel">
        <div class="panel-heading"><div><h2>Active parking session</h2><p>Review details before completing check-out.</p></div></div>
        <template v-if="activeSession">
          <div class="session-vehicle">
            <span class="vehicle-circle" aria-hidden="true">▣</span>
            <div><span>Vehicle registration</span><strong>{{ activeSession.licensePlate }}</strong></div>
          </div>
          <div class="session-details">
            <div><span>Parking spot</span><strong>Floor {{ activeSession.spot.floorNumber }} · Bay {{ activeSession.spot.bayName }} · {{ activeSession.spot.spotNumber }}</strong></div>
            <div><span>Check-in time</span><strong>{{ formatDate(activeSession.checkInTime) }}</strong></div>
          </div>
          <button class="button button-green form-submit" type="button" :disabled="submitting" @click="confirmCheckOut">{{ submitting ? 'Checking out…' : '✓  Confirm check-out' }}</button>
        </template>
        <div v-else class="session-empty"><div class="empty-result-art small-art" aria-hidden="true"><span>⌕</span></div><strong>Search for a vehicle</strong><p>Its active parking details will appear here.</p></div>
      </section>
    </div>
  </section>
</template>
