<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { garageApi, getErrorMessage } from '../services/api'
import GarageSelector from '../components/GarageSelector.vue'
import { garages, loadGarages, selectedGarageId } from '../services/garageContext'

const licensePlate = ref('')
const submitting = ref(false)
const errorMessage = ref('')
const success = ref(null)
const garageReady = ref(false)
const normalizedPlate = computed(() => licensePlate.value.trim().toUpperCase())

async function initialize() {
  try {
    await loadGarages()
    garageReady.value = true
  } catch (error) {
    errorMessage.value = getErrorMessage(error)
  }
}

async function submitCheckIn() {
  if (!normalizedPlate.value) {
    errorMessage.value = 'Enter a vehicle registration number.'
    return
  }
  submitting.value = true
  errorMessage.value = ''
  success.value = null
  try {
    if (!garageReady.value || !selectedGarageId.value) {
      throw new Error('Select a configured garage before checking in a vehicle.')
    }
    success.value = await garageApi.checkIn(normalizedPlate.value, selectedGarageId.value)
    licensePlate.value = ''
  } catch (error) {
    errorMessage.value = getErrorMessage(error)
  } finally {
    submitting.value = false
  }
}

watch(selectedGarageId, () => {
  success.value = null
  errorMessage.value = ''
})

onMounted(initialize)
</script>

<template>
  <section class="view">
    <div class="view-heading">
      <div><p class="eyebrow">PARKING OPERATIONS</p><h1>Check in</h1><p class="subheading">Register an arriving vehicle and assign it an available spot.</p></div>
      <GarageSelector v-model="selectedGarageId" :garages="garages" />
    </div>
    <div v-if="garageReady && !garages.length" class="panel empty-state">
      No garage configured. <RouterLink to="/admin">Add a garage</RouterLink> to get started.
    </div>
    <div v-else class="workflow-grid">
      <section class="panel form-panel">
        <div class="panel-heading"><div><h2>Vehicle information</h2><p>Enter the registration shown on the vehicle.</p></div><span class="step-badge">01</span></div>
        <form @submit.prevent="submitCheckIn">
          <label class="field-label" for="checkin-plate">Vehicle registration number <span class="required">*</span></label>
          <div class="input-with-icon">
            <span aria-hidden="true">▱</span>
            <input id="checkin-plate" v-model="licensePlate" class="text-input" maxlength="20" placeholder="e.g. KA03AB1234" autocomplete="off" required />
          </div>
          <p class="field-hint">Letters and numbers are accepted. Registration is saved in uppercase.</p>
          <div class="assignment-note"><span class="note-icon">✦</span><div><strong>Automatic spot assignment</strong><p>The system will select the next available spot for this vehicle.</p></div></div>
          <p v-if="errorMessage" class="alert alert-error" role="alert">{{ errorMessage }}</p>
          <button class="button button-primary form-submit" type="submit" :disabled="submitting">{{ submitting ? 'Checking in…' : '✓  Confirm check-in' }}</button>
        </form>
      </section>
      <aside class="panel result-panel">
        <template v-if="success">
          <div class="result-icon success-icon">✓</div>
          <p class="eyebrow">CHECK-IN COMPLETE</p>
          <h2>{{ success.licensePlate }}</h2>
          <p class="result-description">The vehicle has been assigned a parking spot.</p>
          <div class="assigned-spot">
            <span class="assigned-pin">P</span>
            <div><span>Assigned spot</span><strong>Floor {{ success.spot.floorNumber }} · Bay {{ success.spot.bayName }} · {{ success.spot.spotNumber }}</strong></div>
          </div>
          <div class="result-actions"><RouterLink class="button button-secondary" to="/spots">View spot</RouterLink><RouterLink class="button button-primary" to="/check-in">Check in next</RouterLink></div>
        </template>
        <template v-else>
          <div class="empty-result-art" aria-hidden="true"><span>↗</span><div class="art-parking">P</div></div>
          <h2>Ready for a new arrival?</h2>
          <p>Enter a registration number and we’ll find the next open space in your garage.</p>
          <ul class="workflow-hints"><li><span>1</span> Enter vehicle registration</li><li><span>2</span> System finds an available spot</li><li><span>3</span> Confirm and you’re all set</li></ul>
        </template>
      </aside>
    </div>
  </section>
</template>
