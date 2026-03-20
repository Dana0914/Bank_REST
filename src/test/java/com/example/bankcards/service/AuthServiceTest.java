package com.example.bankcards.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.bankcards.dto.SignUpRequest;
import com.example.bankcards.dto.SignUpResponse;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.mapper.UserMapper;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;



class AuthServiceTest {
    @InjectMocks
    private AuthService authService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private UserMapper userMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void register_success() {
        SignUpRequest request = new SignUpRequest();
        request.setUsername("johndoe");
        request.setPassword("password123");

        when(userRepository.existsByUsername("johndoe")).thenReturn(false);

        User userEntity = new User();
        userEntity.setUsername("johndoe");
        userEntity.setPassword("password123");
        when(userMapper.toEntity(request)).thenReturn(userEntity);

        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setUsername("johndoe");
        when(userRepository.save(userEntity)).thenReturn(savedUser);

        SignUpResponse response = new SignUpResponse();
        response.setId(1L);
        response.setUsername("johndoe");
        when(userMapper.toUserResponse(savedUser)).thenReturn(response);

        SignUpResponse result = authService.register(request);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("johndoe", result.getUsername());

        verify(userRepository).existsByUsername("johndoe");
        verify(userRepository).save(userEntity);
        verify(passwordEncoder).encode("password123");
        verify(userMapper).toUserResponse(savedUser);
    }

    @Test
    void register_usernameExists_throwsBadRequestException() {
        SignUpRequest request = new SignUpRequest();
        request.setUsername("johndoe");

        when(userRepository.existsByUsername("johndoe")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> authService.register(request));
        verify(userRepository).existsByUsername("johndoe");
        verifyNoMoreInteractions(userRepository);
    }
}

