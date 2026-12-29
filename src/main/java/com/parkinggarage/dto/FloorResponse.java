package com.parkinggarage.dto;

import java.util.List;

public record FloorResponse(Long floorId, Integer floorNumber, String floorName, List<BayResponse> bays) {
}
