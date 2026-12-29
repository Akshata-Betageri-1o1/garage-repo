import { ref } from 'vue'
import { garageApi } from './api'

export const garages = ref([])
export const selectedGarageId = ref('')

export async function loadGarages() {
  const result = await garageApi.getGarages()
  if (!Array.isArray(result)) {
    throw new Error('The garage service returned an unexpected garage list.')
  }
  garages.value = result
  if (!result.some((garage) => garage.garageId === selectedGarageId.value)) {
    selectedGarageId.value = result[0]?.garageId || ''
  }
  return result
}
