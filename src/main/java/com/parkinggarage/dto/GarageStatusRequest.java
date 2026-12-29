package com.parkinggarage.dto;

import com.parkinggarage.enums.GarageStatus;
import jakarta.validation.constraints.NotNull;

public record GarageStatusRequest(@NotNull GarageStatus status) {
}
