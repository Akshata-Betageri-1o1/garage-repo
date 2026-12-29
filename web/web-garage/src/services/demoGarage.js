const storageKey = 'parklane-demo-garage-v1'

function buildGarage(name, floorCount, garageId) {
  return {
    garageId,
    name,
    floors: Array.from({ length: floorCount }, (_, floorIndex) => {
      const floorNumber = floorIndex + 1
      return {
        floorNumber,
        bays: ['A', 'B'].map((bayName) => ({
          bayName,
          spots: Array.from({ length: 5 }, (_, spotIndex) => ({
            spotId: `${garageId}-F${floorNumber}-${bayName}${String(spotIndex + 1).padStart(2, '0')}`,
            floorNumber,
            bayName,
            spotNumber: `${bayName}${String(spotIndex + 1).padStart(2, '0')}`,
            status: 'AVAILABLE',
            licensePlate: null,
            checkInTime: null,
          })),
        })),
      }
    }),
  }
}

function seedData() {
  const garage = buildGarage('Central Garage', 2, 'garage-1')
  const parked = [
    [1, 3, 'KA03AB1234', '2026-12-28T20:30:00'],
    [1, 7, 'MH12CD5678', '2026-12-28T19:50:00'],
    [1, 10, 'DL01EF9876', '2026-12-28T18:20:00'],
    [1, 5, 'TN09GH5432', '2026-12-28T17:15:00'],
    [2, 2, 'KA05MN1122', '2026-12-28T16:40:00'],
    [2, 4, 'MH02PQ7890', '2026-12-28T16:10:00'],
    [2, 8, 'DL08RS4567', '2026-12-28T15:45:00'],
    [2, 10, 'TN10UV3344', '2026-12-28T14:30:00'],
  ]
  parked.forEach(([floor, number, plate, checkInTime]) => {
    const bayName = number <= 5 ? 'A' : 'B'
    const spotNumber = `${bayName}${String(number <= 5 ? number : number - 5).padStart(2, '0')}`
    const spot = garage.floors[floor - 1].bays.find((bay) => bay.bayName === bayName)
      .spots.find((item) => item.spotNumber === spotNumber)
    spot.status = 'OCCUPIED'
    spot.licensePlate = plate
    spot.checkInTime = checkInTime
  })

  return {
    garages: [garage],
    nextGarageId: 2,
    sessions: parked.map(([floor, number, plate, checkInTime], index) => {
      const bayName = number <= 5 ? 'A' : 'B'
      const spotNumber = `${bayName}${String(number <= 5 ? number : number - 5).padStart(2, '0')}`
      const spot = garage.floors[floor - 1].bays.find((bay) => bay.bayName === bayName)
        .spots.find((item) => item.spotNumber === spotNumber)
      return {
        sessionId: index + 1,
        garageId: garage.garageId,
        licensePlate: plate,
        spot: { ...spot },
        checkInTime,
        checkOutTime: null,
      }
    }),
    nextSessionId: parked.length + 1,
  }
}

function readState() {
  try {
    const saved = window.localStorage.getItem(storageKey)
    if (!saved) return seedData()
    const parsed = JSON.parse(saved)
    if (!Array.isArray(parsed.sessions)) {
      throw new Error('Saved demo garage data has an invalid shape.')
    }
    const legacySpots = Array.isArray(parsed.spots) ? parsed.spots : null
    let needsSave = false
    if (!Array.isArray(parsed.garages)) {
      if (!legacySpots) throw new Error('Saved demo garage data has an invalid shape.')
      parsed.garages = [buildGarage('Central Garage', 2, 'garage-1')]
      parsed.nextGarageId = 2
      needsSave = true
    }

    parsed.garages.forEach((garage, garageIndex) => {
      if (!Array.isArray(garage.floors)
        || garage.floors.some((floor) => !Array.isArray(floor.bays)
          || floor.bays.some((bay) => !Array.isArray(bay.spots)))) {
        throw new Error('Saved demo garage data has an invalid floor, bay, or spot structure.')
      }
      garage.floors.forEach((floor) => {
        floor.bays.forEach((bay) => {
          bay.spots.forEach((spot, spotIndex) => {
            const spotNumber = spot.spotNumber || `${bay.bayName}${String(spotIndex + 1).padStart(2, '0')}`
            if (!spot.spotId || spot.floorNumber !== floor.floorNumber || spot.bayName !== bay.bayName) needsSave = true
            Object.assign(spot, {
              spotId: spot.spotId || `${garage.garageId || `garage-${garageIndex + 1}`}-F${floor.floorNumber}-${spotNumber}`,
              floorNumber: floor.floorNumber,
              bayName: bay.bayName,
              spotNumber,
              status: spot.status || 'AVAILABLE',
              licensePlate: spot.licensePlate || null,
              checkInTime: spot.checkInTime || null,
            })
          })
        })
      })
    })

    if (legacySpots) {
      const defaultGarage = parsed.garages[0]
      const legacyMapping = new Map()
      legacySpots.forEach((legacySpot) => {
        const oldNumber = Number.parseInt(String(legacySpot.spotNumber || '').match(/\d+$/)?.[0] || '', 10)
        if (!Number.isInteger(oldNumber)) return
        const bayName = oldNumber <= 5 ? 'A' : 'B'
        const localNumber = oldNumber <= 5 ? oldNumber : oldNumber - 5
        const targetNumber = `${bayName}${String(localNumber).padStart(2, '0')}`
        const target = defaultGarage?.floors.find((floor) => floor.floorNumber === legacySpot.floorNumber)
          ?.bays.find((bay) => bay.bayName === bayName)?.spots.find((spot) => spot.spotNumber === targetNumber)
        if (!target) return
        Object.assign(target, {
          status: legacySpot.status,
          licensePlate: legacySpot.licensePlate || null,
          checkInTime: legacySpot.checkInTime || null,
        })
        legacyMapping.set(legacySpot.spotId, target)
      })
      parsed.sessions.forEach((session) => {
        if (!session.garageId) session.garageId = defaultGarage?.garageId
        const mappedSpot = legacyMapping.get(session.spot?.spotId)
        if (mappedSpot) session.spot = { ...mappedSpot }
      })
      delete parsed.spots
      needsSave = true
    } else {
      parsed.sessions.forEach((session) => {
        if (!session.garageId) {
          session.garageId = parsed.garages[0]?.garageId
          needsSave = true
        }
      })
    }

    if (!Number.isInteger(parsed.nextGarageId)) {
      parsed.nextGarageId = parsed.garages.reduce((nextId, garage) => {
        const garageNumber = Number.parseInt(garage.garageId?.replace('garage-', '') || '', 10)
        return Number.isInteger(garageNumber) ? Math.max(nextId, garageNumber + 1) : nextId
      }, 1)
      needsSave = true
    }
    if (needsSave) writeState(parsed)
    return parsed
  } catch (error) {
    if (error instanceof SyntaxError) {
      throw new Error('Saved demo garage data could not be read. Clear this site’s local storage to reset the demo.')
    }
    throw error
  }
}

function writeState(state) {
  window.localStorage.setItem(storageKey, JSON.stringify(state))
}

function formatNow() {
  return new Date().toISOString()
}

function resolveGarageId(state, garageId) {
  const resolvedId = garageId || state.garages[0]?.garageId
  if (!resolvedId || !state.garages.some((garage) => garage.garageId === resolvedId)) {
    throw new Error('Select a configured garage.')
  }
  return resolvedId
}

function getGarageSpots(state, garageId) {
  const garage = state.garages.find((item) => item.garageId === garageId)
  if (!garage) throw new Error(`Garage ${garageId} was not found.`)
  return garage.floors.flatMap((floor) => floor.bays.flatMap((bay) => bay.spots))
}

function findGarageSpot(state, garageId, spotId) {
  const garage = state.garages.find((item) => item.garageId === garageId)
  return garage?.floors.flatMap((floor) => floor.bays.flatMap((bay) => bay.spots))
    .find((spot) => spot.spotId === spotId)
}

function sessionGarageId(session) {
  return session.garageId || 'garage-1'
}

function buildSummary(state, garageId) {
  const garageSpots = getGarageSpots(state, garageId)
  const garageSessions = state.sessions.filter((session) => sessionGarageId(session) === garageId)
  const totalSpots = garageSpots.length
  const occupiedSpots = garageSpots.filter((spot) => spot.status === 'OCCUPIED').length
  const floors = [...new Set(garageSpots.map((spot) => spot.floorNumber))].sort((a, b) => a - b)
  return {
    totalSpots,
    availableSpots: totalSpots - occupiedSpots,
    occupiedSpots,
    occupancyRate: totalSpots ? Math.round((occupiedSpots / totalSpots) * 100) : 0,
    floors: floors.map((floorNumber) => {
      const floorSpots = garageSpots.filter((spot) => spot.floorNumber === floorNumber)
      const floorOccupied = floorSpots.filter((spot) => spot.status === 'OCCUPIED').length
      return {
        floorNumber,
        totalSpots: floorSpots.length,
        occupiedSpots: floorOccupied,
        availableSpots: floorSpots.length - floorOccupied,
        bays: [...new Set(floorSpots.map((spot) => spot.bayName))].map((bayName) => {
          const baySpots = floorSpots.filter((spot) => spot.bayName === bayName)
          return {
            bayName,
            totalSpots: baySpots.length,
            occupiedSpots: baySpots.filter((spot) => spot.status === 'OCCUPIED').length,
          }
        }),
      }
    }),
    recentActivity: [...garageSessions]
      .sort((a, b) => new Date(b.checkInTime) - new Date(a.checkInTime))
      .slice(0, 5)
      .map((session) => ({
        ...session,
        activity: session.checkOutTime ? 'Checked Out' : 'Checked In',
        timestamp: session.checkOutTime || session.checkInTime,
      })),
  }
}

export const demoGarage = {
  async getGarages() {
    return readState().garages
  },
  async createGarage(name, floorCount) {
    const state = readState()
    const normalizedName = name.trim()
    if (!normalizedName) {
      throw new Error('Enter a garage name.')
    }
    if (state.garages.some((garage) => garage.name.toLowerCase() === normalizedName.toLowerCase())) {
      const error = new Error(`A garage named "${normalizedName}" already exists.`)
      error.status = 409
      throw error
    }
    if (!Number.isInteger(floorCount) || floorCount < 1 || floorCount > 50) {
      throw new Error('A garage must have between 1 and 50 floors.')
    }
    const garage = buildGarage(normalizedName, floorCount, `garage-${state.nextGarageId}`)
    state.nextGarageId += 1
    state.garages.push(garage)
    writeState(state)
    return garage
  },
  async getDashboard(garageId) {
    const state = readState()
    return buildSummary(state, resolveGarageId(state, garageId))
  },
  async getSpots(garageId) {
    const state = readState()
    return getGarageSpots(state, resolveGarageId(state, garageId))
  },
  async getActiveSessions(garageId) {
    const state = readState()
    const selectedId = resolveGarageId(state, garageId)
    return state.sessions.filter((session) => sessionGarageId(session) === selectedId && !session.checkOutTime)
  },
  async getHistory(garageId) {
    const state = readState()
    const selectedId = resolveGarageId(state, garageId)
    return state.sessions.filter((session) => sessionGarageId(session) === selectedId)
  },
  async checkIn(licensePlate, garageId) {
    const state = readState()
    const selectedId = resolveGarageId(state, garageId)
    const normalizedPlate = licensePlate.trim().toUpperCase()
    if (state.sessions.some((session) => session.licensePlate === normalizedPlate && !session.checkOutTime)) {
      const error = new Error(`${normalizedPlate} already has an active parking session.`)
      error.status = 409
      throw error
    }
    const spot = getGarageSpots(state, selectedId).find((item) => item.status === 'AVAILABLE')
    if (!spot) {
      const error = new Error('There are no available parking spots right now.')
      error.status = 409
      throw error
    }
    const checkInTime = formatNow()
    const mutableSpot = findGarageSpot(state, selectedId, spot.spotId)
    mutableSpot.status = 'OCCUPIED'
    mutableSpot.licensePlate = normalizedPlate
    mutableSpot.checkInTime = checkInTime
    const session = {
      sessionId: state.nextSessionId,
      garageId: selectedId,
      licensePlate: normalizedPlate,
      spot: { ...mutableSpot },
      checkInTime,
      checkOutTime: null,
    }
    state.nextSessionId += 1
    state.sessions.push(session)
    writeState(state)
    return session
  },
  async checkOut(licensePlate, garageId) {
    const state = readState()
    const selectedId = resolveGarageId(state, garageId)
    const normalizedPlate = licensePlate.trim().toUpperCase()
    const session = state.sessions.find((item) => sessionGarageId(item) === selectedId
      && item.licensePlate === normalizedPlate && !item.checkOutTime)
    if (!session) {
      const error = new Error(`No active parking session was found for ${normalizedPlate}.`)
      error.status = 404
      throw error
    }
    session.checkOutTime = formatNow()
    const spot = findGarageSpot(state, selectedId, session.spot.spotId)
    if (!spot) throw new Error(`The active session references unknown spot ${session.spot.spotId}.`)
    spot.status = 'AVAILABLE'
    spot.licensePlate = null
    spot.checkInTime = null
    writeState(state)
    return session
  },
}
