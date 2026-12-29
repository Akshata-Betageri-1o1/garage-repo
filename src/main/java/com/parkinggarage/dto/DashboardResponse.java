package com.parkinggarage.dto;

import java.util.List;

public record DashboardResponse(
        long totalSpots,
        long availableSpots,
        long occupiedSpots,
        int occupancyRate,
        List<DashboardFloorResponse> floors,
        List<RecentActivityResponse> recentActivity) {
}
