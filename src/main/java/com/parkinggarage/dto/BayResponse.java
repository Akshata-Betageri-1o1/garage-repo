package com.parkinggarage.dto;

import java.util.List;

public record BayResponse(Long bayId, String bayName, List<ParkingSpotResponse> spots) {
}
