package com.parkinggarage.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record FloorCreateRequest(
        @NotNull @Min(1) @Max(99999) Integer floorNumber,
        @Size(max = 50) String floorName) {
}
