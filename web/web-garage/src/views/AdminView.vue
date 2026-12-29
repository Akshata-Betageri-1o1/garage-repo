<script setup>
import { computed, onMounted, ref } from 'vue'
import { garageApi, getErrorMessage } from '../services/api'

const garages = ref([])
const garageName = ref('')
const garageAddress = ref('')
const garageCity = ref('')
const floorCount = ref(1)
const loading = ref(true)
const submitting = ref(false)
const errorMessage = ref('')
const successMessage = ref('')
const totalSpots = computed(() => garages.value.reduce(
  (total, garage) => total + garage.floors.reduce((floorTotal, floor) => (
    floorTotal + floor.bays.reduce((bayTotal, bay) => bayTotal + bay.spots.length, 0)
  ), 0),
  0,
))

async function loadGarages() {
  loading.value = true
  errorMessage.value = ''
  try {
    garages.value = await garageApi.getGarages()
  } catch (error) {
    errorMessage.value = getErrorMessage(error)
  } finally {
    loading.value = false
  }
}

async function submitGarage() {
  const name = garageName.value.trim()
  const floors = Number(floorCount.value)
  if (!name) {
    errorMessage.value = 'Enter a garage name.'
    return
  }
  if (!Number.isInteger(floors) || floors < 1 || floors > 50) {
    errorMessage.value = 'Choose between 1 and 50 floors.'
    return
  }

  submitting.value = true
  errorMessage.value = ''
  successMessage.value = ''
  try {
    const garage = await garageApi.createGarage(
      name,
      floors,
      garageAddress.value.trim(),
      garageCity.value.trim(),
    )
    garages.value = [...garages.value, garage]
    garageName.value = ''
    garageAddress.value = ''
    garageCity.value = ''
    floorCount.value = 1
    successMessage.value = `${garage.name} was added with ${garage.floors.length} ${garage.floors.length === 1 ? 'floor' : 'floors'} and ${garage.floors.length * 10} parking spots.`
  } catch (error) {
    errorMessage.value = getErrorMessage(error)
  } finally {
    submitting.value = false
  }
}

onMounted(loadGarages)
</script>

<template>
  <section class="view">
    <div class="view-heading">
      <div>
        <p class="eyebrow">CONFIGURATION</p>
        <h1>Garage administration</h1>
        <p class="subheading">Add garages and provision their floors, bays, and parking spots.</p>
      </div>
      <div class="admin-count"><strong>{{ garages.length }}</strong><span>garages configured</span></div>
    </div>

    <div class="admin-layout">
      <section class="panel admin-form-panel">
        <div class="panel-heading">
          <div><h2>Add a garage</h2><p>Every floor is created with the required bay and spot layout.</p></div>
          <span class="step-badge">01</span>
        </div>
        <form @submit.prevent="submitGarage">
          <label class="field-label" for="garage-name">Garage name <span class="required">*</span></label>
          <input id="garage-name" v-model="garageName" class="text-input admin-input" maxlength="100" placeholder="e.g. Downtown Garage" autocomplete="organization" required />

          <label class="field-label floor-count-label" for="garage-address">Address</label>
          <input id="garage-address" v-model="garageAddress" class="text-input admin-input" maxlength="500" placeholder="Street address" autocomplete="street-address" />

          <label class="field-label floor-count-label" for="garage-city">City</label>
          <input id="garage-city" v-model="garageCity" class="text-input admin-input" maxlength="100" placeholder="City" autocomplete="address-level2" />

          <label class="field-label floor-count-label" for="floor-count">Number of floors <span class="required">*</span></label>
          <input id="floor-count" v-model.number="floorCount" class="text-input admin-input floor-count-input" type="number" min="1" max="50" step="1" required />
          <p class="field-hint">Choose at least one floor. The same layout is applied to every floor.</p>

          <div class="layout-preview" aria-label="Layout per floor">
            <div class="layout-preview-heading"><span class="preview-icon">▦</span><strong>Standard floor layout</strong></div>
            <div class="layout-preview-stats">
              <div><strong>2</strong><span>bays per floor</span></div>
              <div><strong>5</strong><span>spots per bay</span></div>
              <div><strong>10</strong><span>spots per floor</span></div>
            </div>
            <p>Bay A and Bay B · five numbered spots in each bay</p>
          </div>

          <p v-if="errorMessage" class="alert alert-error" role="alert">{{ errorMessage }}</p>
          <p v-if="successMessage" class="alert alert-success" role="status">{{ successMessage }}</p>
          <button class="button button-primary form-submit" type="submit" :disabled="submitting">
            {{ submitting ? 'Creating garage…' : '+  Create garage' }}
          </button>
        </form>
      </section>

      <section class="panel garage-list-panel">
        <div class="panel-heading">
          <div><h2>Configured garages</h2><p>{{ totalSpots }} provisioned parking spots in total</p></div>
          <button class="button button-secondary" type="button" :disabled="loading" @click="loadGarages">↻ Refresh</button>
        </div>
        <div v-if="loading && !garages.length" class="loading-panel" role="status">Loading garages…</div>
        <div v-else-if="garages.length" class="garage-list">
          <article v-for="garage in garages" :key="garage.garageId" class="garage-card">
            <div class="garage-card-heading">
              <span class="garage-mark" aria-hidden="true">⌂</span>
              <div><h3>{{ garage.name }}</h3><p>{{ garage.floors.length }} {{ garage.floors.length === 1 ? 'floor' : 'floors' }} · {{ garage.floors.length * 10 }} spots</p></div>
              <span class="garage-status"><i></i> Configured</span>
            </div>
            <div class="garage-floor-list">
              <section v-for="floor in garage.floors" :key="floor.floorNumber" class="garage-floor">
                <div class="garage-floor-heading"><strong>Floor {{ floor.floorNumber }}</strong><span>{{ floor.bays.length }} bays · {{ floor.bays.reduce((sum, bay) => sum + bay.spots.length, 0) }} spots</span></div>
                <div class="garage-bays">
                  <div v-for="bay in floor.bays" :key="bay.bayName" class="garage-bay">
                    <span class="garage-bay-name">Bay {{ bay.bayName }}</span>
                    <div class="garage-spot-list">
                      <span v-for="spot in bay.spots" :key="spot.spotNumber" class="garage-spot">{{ spot.spotNumber }}</span>
                    </div>
                    <span class="garage-bay-count">{{ bay.spots.length }} spots</span>
                  </div>
                </div>
              </section>
            </div>
          </article>
        </div>
        <div v-else-if="!errorMessage" class="empty-state">No garages configured yet. Add one to get started.</div>
      </section>
    </div>
    <p class="admin-note">Every garage is provisioned with the selected floor count, two bays per floor, and five spots per bay.</p>
  </section>
</template>
