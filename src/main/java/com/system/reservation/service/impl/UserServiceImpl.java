package com.system.reservation.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.system.reservation.dto.UserRequest;
import com.system.reservation.dto.UserResponse;
import com.system.reservation.exception.ResourceNotFoundException;
import com.system.reservation.model.User;
import com.system.reservation.repository.UserRepository;
import com.system.reservation.service.UserService;

@Service 
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public List<UserResponse> getAllUsers() {
        // Implementation for retrieving all users
        return userRepository.findAll().stream()
                .map(user -> new UserResponse(
                    user.getId(),
                    user.getName(),
                    user.getEmail(),
                    user.getRole()))
                .toList();
    }

    // Fix orElseThrow to throw ResourceNotFoundException when user is not found
    @Override 
    public UserResponse registerUser(UserRequest request) {
        // Implementation for registering a new user
        User user = new User(
            request.name(),
            request.email(),
            request.password()
        );
        User savedUser = userRepository.save(user);
        return new UserResponse(
            savedUser.getId(),
            savedUser.getName(),
            savedUser.getEmail(),
            savedUser.getRole()
        );
    }

    @Override 
    public UserResponse loginUser(UserRequest userRequest) {
        // Implementation for user login
        User user = userRepository.findByEmailAndPassword(userRequest.email(), userRequest.password())
        .orElseThrow(() -> new ResourceNotFoundException(
            "User not found with email: " + userRequest.email()
        ));
        return new UserResponse(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getRole()
        );
    }

    @Override
    public void deleteUser(Long id) {
        // Implementation for deleting a user
        User user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        userRepository.delete(user);
    }
}
