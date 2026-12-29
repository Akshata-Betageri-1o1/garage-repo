package com.parkinggarage.dto;

import java.time.Instant;

public record ParkingSessionResponse(
        Long sessionId,
        Long garageId,
        String garageName,
        Integer floorNumber,
        String bayName,
        String spotNumber,
        String licensePlate,
        Instant checkInTime,
        Instant checkOutTime,
        Long durationMinutes) {
}
