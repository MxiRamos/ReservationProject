package com.system.reservation.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.system.reservation.dto.UserRequest;
import com.system.reservation.dto.UserResponse;
import com.system.reservation.exception.ResourceNotFoundException;
import com.system.reservation.model.User;
import com.system.reservation.repository.UserRepository;
import com.system.reservation.service.impl.UserServiceImpl;

import static org.assertj.core.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {

    @Mock 
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userServiceImpl;

    @Test 
    void getAllUsersTest(){
        List<User> users = List.of(
            User.builder()
            .id(0L)
            .name("UserName")
            .email("EmailUser")
            .password("PasswordUser")
            .build(),

            User.builder()
            .id(1L)
            .name("UserName2")
            .email("EmailUser2")
            .password("PasswordUser2")
            .build()
        );

        when(userRepository.findAll()).thenReturn(users);

        List<UserResponse> userResponses = userServiceImpl.getAllUsers();

        assertThat(userResponses).hasSize(2);

        assertThat(userResponses.get(0).id()).isEqualTo(0L);
        assertThat(userResponses.get(0).name()).isEqualTo("UserName");

        assertThat(userResponses.get(1).id()).isEqualTo(1L);
        assertThat(userResponses.get(1).name()).isEqualTo("UserName2");

        verify(userRepository).findAll();
    }

    @Test 
    void getAllUsersEmpty(){
        when(userRepository.findAll()).thenReturn(List.of());

        List<UserResponse> userResponses = userServiceImpl.getAllUsers();

        assertThat(userResponses).isEmpty();

        verify(userRepository).findAll();
    }

    @Test
    void registerUserTest(){
        UserRequest userRequest = new UserRequest(
            "UserNameTest",
            "EmailTest",
            "PasswordTest"
        );

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            savedUser.setId(1L);
            return savedUser;
        });

        UserResponse userResponse = userServiceImpl.registerUser(userRequest);

        assertThat(userResponse.id()).isEqualTo(1L);
        assertThat(userResponse.name()).isEqualTo("UserNameTest");
        assertThat(userResponse.email()).isEqualTo("EmailTest");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());

        assertThat(captor.getValue().getName()).isEqualTo("UserNameTest");
        assertThat(captor.getValue().getEmail()).isEqualTo("EmailTest");
    }

    @Test 
    void loginUserTest(){
        UserRequest userRequest = new UserRequest(
            "UserNameTest",
            "EmailTest",
            "PasswordTest"
        );

        User user = User.builder()
            .id(1L)
            .name("UserNameTest")
            .email("EmailTest")
            .password("PasswordTest")
            .build();

        when(userRepository.findByEmailAndPassword("EmailTest", "PasswordTest")).thenReturn(Optional.of(user));

        UserResponse userResponse = userServiceImpl.loginUser(userRequest);

        assertThat(userResponse.id()).isEqualTo(1L);
        assertThat(userResponse.name()).isEqualTo("UserNameTest");
        assertThat(userResponse.email()).isEqualTo("EmailTest");

        verify(userRepository).findByEmailAndPassword("EmailTest", "PasswordTest");
    }

    @Test 
    void loginUserNotFoundTest(){
        UserRequest userRequest = new UserRequest(
            "UserNameTest",
            "EmailTest",
            "PasswordTest"
        );

        when(userRepository.findByEmailAndPassword("EmailTest", "PasswordTest")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userServiceImpl.loginUser(userRequest))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("User not found with email: EmailTest");

        verify(userRepository).findByEmailAndPassword("EmailTest", "PasswordTest");
    }

    @Test 
    void deleteUserTest(){
        User user = User.builder()
            .id(1L)
            .name("UsernameTest")
            .email("EmailTest")
            .password("PasswordTest")
            .build();
        
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userServiceImpl.deleteUser(1L);

        verify(userRepository).findById(1L);
        verify(userRepository).delete(user);
    }

    @Test 
    void deleteUserNotFoundTest(){
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userServiceImpl.deleteUser(99L))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("User not found with id: 99");

        verify(userRepository).findById(99L);
    }
}
