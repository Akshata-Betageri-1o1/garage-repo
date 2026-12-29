package com.parkinggarage.dto;

import java.time.Instant;

public record HistoryItemResponse(
        Long sessionId,
        Long garageId,
        String garageName,
        String licensePlate,
        Integer floorNumber,
        String bayName,
        String spotNumber,
        Instant checkInTime,
        Instant checkOutTime,
        Long durationMinutes) {
}
