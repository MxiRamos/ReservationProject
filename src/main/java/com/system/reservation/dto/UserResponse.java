package com.system.reservation.dto;

import com.system.reservation.model.User.Role;

public record UserResponse(
    Long id,
    String name,
    String email,
    Role role
) {}
