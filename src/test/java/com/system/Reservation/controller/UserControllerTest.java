package com.system.reservation.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import com.system.reservation.repository.UserRepository;

import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest
@AutoConfigureMockMvc
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void cleanDatabase(){
        userRepository.deleteAll();
    }

    @Test
    void getAllUsersTest() throws Exception{
        String body1 = """
        {
            "name": "test1",
            "email": "test1@email",
            "password": "passwordTest1"
        }
        """;

        String body2 = """
        {
            "name": "test2",
            "email": "test2@email",
            "password": "passwordTest2"
        }
        """;

        mockMvc.perform(post("/api/users/register")
                .contentType("application/json")
                .content(body1))
            .andExpect(status().isCreated());
        
        mockMvc.perform(post("/api/users/register")
                .contentType("application/json")
                .content(body2))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/api/users"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].name").value("test1"))
            .andExpect(jsonPath("$[1].name").value("test2"));
    }

    @Test
    void registerUserTest() throws Exception{
        String body = """
        {
            "name": "test",
            "email": "test@email",
            "password": "passwordTest"
        }
        """;

        mockMvc.perform(post("/api/users/register")
                .contentType("application/json")
                .content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("test"))
            .andExpect(jsonPath("$.email").value("test@email"));
    }
}
