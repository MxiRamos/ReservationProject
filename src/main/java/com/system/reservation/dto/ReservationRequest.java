package com.system.reservation.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.NotNull;

public record ReservationRequest(
    @NotNull(message = "Date is required")
    LocalDate date,
    @NotNull(message = "Time is required")
    LocalTime time
) {}
