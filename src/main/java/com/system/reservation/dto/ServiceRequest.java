package com.system.reservation.dto;

import jakarta.validation.constraints.NotBlank;

public record ServiceRequest(
    @NotBlank(message = "Name is required")
    String name,
    @NotBlank(message = "Description is required")
    String description
) {}
