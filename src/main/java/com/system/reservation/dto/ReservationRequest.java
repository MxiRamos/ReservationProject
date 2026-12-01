package com.system.reservation.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import com.system.reservation.model.Reservation.Status;

import jakarta.validation.constraints.NotBlank;

public record ReservationRequest(
    @NotBlank(message = "Date is required")
    LocalDate date,
    @NotBlank(message = "Time is required")
    LocalTime time
) {}
