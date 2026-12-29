package com.parkinggarage.dto;

import java.time.Instant;

public record RecentActivityResponse(
        Long sessionId,
        String licensePlate,
        String activity,
        Instant timestamp,
        SpotLocationResponse spot) {
}
