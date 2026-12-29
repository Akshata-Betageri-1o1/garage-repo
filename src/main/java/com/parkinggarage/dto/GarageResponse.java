package com.parkinggarage.dto;

import com.parkinggarage.enums.GarageStatus;

import java.util.List;

public record GarageResponse(
        Long garageId,
        String code,
        String name,
        String address,
        String city,
        GarageStatus status,
        List<FloorResponse> floors) {
}
