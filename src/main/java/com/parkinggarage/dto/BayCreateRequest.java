package com.parkinggarage.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BayCreateRequest(@NotBlank @Size(max = 50) String bayName) {
}
