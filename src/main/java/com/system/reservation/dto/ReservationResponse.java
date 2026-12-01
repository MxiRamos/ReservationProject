package com.system.reservation.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import com.system.reservation.model.Reservation.Status;

public record ReservationResponse(
    Long id,
    LocalDate date,
    LocalTime time,
    Status status
) {}
