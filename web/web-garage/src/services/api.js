import axios from 'axios'
import { demoGarage } from './demoGarage'
import { apiBaseUrl, useDemoData } from './config'

const http = axios.create({
  baseURL: apiBaseUrl,
  headers: { 'Content-Type': 'application/json' },
  timeout: 10000,
})

http.interceptors.response.use(
  (response) => response,
  (error) => {
    const message = error.response?.data?.message || error.message || 'The garage service could not be reached.'
    return Promise.reject(new Error(message))
  },
)

async function requestDemo(method, ...args) {
  if (!useDemoData) return null
  return demoGarage[method](...args)
}

export const garageApi = {
  async getGarages() {
    if (useDemoData) return requestDemo('getGarages')
    return (await http.get('/garages')).data
  },
  async createGarage(name, floorCount) {
    if (useDemoData) return requestDemo('createGarage', name, floorCount)
    return (await http.post('/garages', { name, floorCount })).data
  },
  async getDashboard(garageId) {
    if (useDemoData) return requestDemo('getDashboard', garageId)
    return (await http.get('/dashboard/summary', { params: { garageId } })).data
  },
  async getSpots(garageId) {
    if (useDemoData) return requestDemo('getSpots', garageId)
    return (await http.get('/spots', { params: { garageId } })).data
  },
  async getActiveSessions(garageId) {
    if (useDemoData) return requestDemo('getActiveSessions', garageId)
    return (await http.get('/parking/active', { params: { garageId } })).data
  },
  async getHistory(garageId) {
    if (useDemoData) return requestDemo('getHistory', garageId)
    return (await http.get('/parking/history', { params: { garageId } })).data
  },
  async checkIn(licensePlate, garageId) {
    if (useDemoData) return requestDemo('checkIn', licensePlate, garageId)
    return (await http.post('/parking/check-in', { licensePlate, garageId })).data
  },
  async checkOut(licensePlate, garageId) {
    if (useDemoData) return requestDemo('checkOut', licensePlate, garageId)
    return (await http.post('/parking/check-out', { licensePlate, garageId })).data
  },
}

export function getErrorMessage(error) {
  return error instanceof Error ? error.message : 'Something went wrong. Please try again.'
}
