package com.parkinggarage.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CheckOutRequest(
        Long garageId,
        @NotBlank @Size(max = 30) String licensePlate) {
}
