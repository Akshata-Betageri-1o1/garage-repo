package com.parkinggarage.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ParkingSpotCreateRequest(@NotBlank @Size(max = 30) String spotNumber) {
}
