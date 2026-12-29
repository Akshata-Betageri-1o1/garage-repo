package com.parkinggarage.dto;

import com.parkinggarage.enums.ParkingSpotStatus;

import java.time.Instant;

public record ParkingSpotResponse(
        Long spotId,
        Integer floorNumber,
        String bayName,
        String spotNumber,
        ParkingSpotStatus status,
        String licensePlate,
        Instant checkInTime) {
}
