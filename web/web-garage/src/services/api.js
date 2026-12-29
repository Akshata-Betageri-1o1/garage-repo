import axios from 'axios'
import { apiBaseUrl } from './config'

const http = axios.create({
  baseURL: apiBaseUrl,
  headers: { 'Content-Type': 'application/json' },
  timeout: 10000,
})

function normalizeSession(session) {
  return {
    ...session,
    spot: {
      floorNumber: session.floorNumber,
      bayName: session.bayName,
      spotNumber: session.spotNumber,
    },
  }
}

function garageCodeFromName(name) {
  const code = name.trim().toUpperCase().replace(/[^A-Z0-9]+/g, '-').replace(/^-|-$/g, '').slice(0, 30)
  return code || 'GARAGE'
}

http.interceptors.response.use(
  (response) => response,
  (error) => {
    const message = error.response?.data?.message || error.message || 'The garage service could not be reached.'
    return Promise.reject(new Error(message))
  },
)

export const garageApi = {
  async getGarages() {
    return (await http.get('/garages')).data
  },
  async createGarage(name, floorCount, address, city) {
    return (await http.post('/garages', {
      code: garageCodeFromName(name),
      name,
      floorCount,
      address,
      city,
    })).data
  },
  async getDashboard(garageId) {
    return (await http.get('/dashboard/summary', { params: { garageId } })).data
  },
  async getSpots(garageId) {
    return (await http.get('/spots', { params: { garageId } })).data
  },
  async getActiveSessions(garageId) {
    return (await http.get('/parking/active', { params: { garageId } })).data.map(normalizeSession)
  },
  async getHistory(garageId) {
    return (await http.get('/parking/history', { params: { garageId } })).data.map(normalizeSession)
  },
  async checkIn(licensePlate, garageId) {
    return normalizeSession((await http.post('/parking/check-in', { licensePlate, garageId })).data)
  },
  async checkOut(licensePlate, garageId) {
    return normalizeSession((await http.post('/parking/check-out', { licensePlate, garageId })).data)
  },
}

export function getErrorMessage(error) {
  return error instanceof Error ? error.message : 'Something went wrong. Please try again.'
}
