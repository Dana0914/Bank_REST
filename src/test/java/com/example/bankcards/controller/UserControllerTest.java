package com.example.bankcards.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.bankcards.dto.SignUpRequest;
import com.example.bankcards.dto.SignUpResponse;
import com.example.bankcards.service.AuthService;
import com.example.bankcards.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private AuthService authService;

    @InjectMocks
    private UserController userController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
    }

    @Test
    void createUser_success() throws Exception {
        SignUpRequest request = new SignUpRequest();
        request.setUsername("johndoe");
        request.setPassword("password123");

        SignUpResponse response = new SignUpResponse();
        response.setId(1L);
        response.setUsername("johndoe");

        when(userService.createUser(any(SignUpRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("johndoe"));

        verify(userService).createUser(any(SignUpRequest.class));
    }

    @Test
    void updateUser_success() throws Exception {
        SignUpRequest request = new SignUpRequest();
        request.setUsername("johnny");
        request.setPassword("newpassword");

        SignUpResponse response = new SignUpResponse();
        response.setId(1L);
        response.setUsername("johnny");

        when(userService.updateUser(any(SignUpRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("johnny"));

        verify(userService).updateUser(any(SignUpRequest.class));
    }

    @Test
    void getCurrentUser_success() throws Exception {
        SignUpResponse response = new SignUpResponse();
        response.setId(1L);
        response.setUsername("johndoe");

        when(authService.getCurrentUser()).thenReturn(response);

        mockMvc.perform(get("/api/users/me")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("johndoe"));

        verify(authService).getCurrentUser();
    }

    @Test
    void getUser_success() throws Exception {
        SignUpResponse response = new SignUpResponse();
        response.setId(1L);
        response.setUsername("johndoe");

        when(userService.findUserById()).thenReturn(response);

        mockMvc.perform(get("/api/users")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("johndoe"));

        verify(userService).findUserById();
    }
}

