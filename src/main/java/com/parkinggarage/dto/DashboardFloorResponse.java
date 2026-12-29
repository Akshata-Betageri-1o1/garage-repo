package com.parkinggarage.dto;

import java.util.List;

public record DashboardFloorResponse(
        Integer floorNumber,
        long totalSpots,
        long occupiedSpots,
        long availableSpots,
        List<DashboardBayResponse> bays) {
}
