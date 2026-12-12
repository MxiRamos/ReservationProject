package com.system.reservation.service;

import java.util.List;

import com.system.reservation.dto.UserRequest;
import com.system.reservation.dto.UserResponse;

import org.springframework.transaction.annotation.Transactional;

public interface UserService {

    @Transactional(readOnly = true)
    List<UserResponse> getAllUsers();
    @Transactional
    UserResponse registerUser(UserRequest userRequest);
    @Transactional
    UserResponse loginUser(UserRequest userRequest);
    @Transactional
    UserResponse updateUser(Long id, UserRequest userRequest);
    @Transactional 
    void deleteUser(Long id);
}
