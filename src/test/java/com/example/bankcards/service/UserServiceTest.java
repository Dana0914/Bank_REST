package com.example.bankcards.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import com.example.bankcards.dto.SignUpRequest;
import com.example.bankcards.dto.SignUpResponse;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.mapper.UserMapper;
import com.example.bankcards.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;

class UserServiceTest {

    @InjectMocks
    private UserService userService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthService authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createUser_success() {
        SignUpRequest request = new SignUpRequest();
        request.setUsername("johndoe");
        request.setPassword("password");

        User userEntity = new User();
        userEntity.setUsername(request.getUsername());
        userEntity.setPassword(request.getPassword());

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setUsername("johndoe");

        SignUpResponse response = new SignUpResponse();
        response.setId(1L);
        response.setUsername("johndoe");

        when(userRepository.existsByUsername("johndoe")).thenReturn(false);
        when(userMapper.toEntity(request)).thenReturn(userEntity);
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
        when(userRepository.save(userEntity)).thenReturn(savedUser);
        when(userMapper.toUserResponse(savedUser)).thenReturn(response);

        SignUpResponse result = userService.createUser(request);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("johndoe", result.getUsername());
        verify(userRepository).save(userEntity);
    }

    @Test
    void createUser_usernameExists_throwsBadRequestException() {
        SignUpRequest request = new SignUpRequest();
        request.setUsername("johndoe");

        when(userRepository.existsByUsername("johndoe")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> userService.createUser(request));
    }

    @Test
    void deleteUserById_success() {
        SignUpResponse currentUser = new SignUpResponse();
        currentUser.setId(1L);
        when(authService.getCurrentUser()).thenReturn(currentUser);

        doNothing().when(userRepository).deleteById(1L);

        assertDoesNotThrow(() -> userService.deleteUserById());
        verify(userRepository).deleteById(1L);
    }

    @Test
    void deleteUserById_userNotFound_throwsNotFoundException() {
        SignUpResponse currentUser = new SignUpResponse();
        currentUser.setId(1L);
        when(authService.getCurrentUser()).thenReturn(currentUser);

        doThrow(new EmptyResultDataAccessException(1)).when(userRepository).deleteById(1L);

        assertThrows(NotFoundException.class, () -> userService.deleteUserById());
    }

    @Test
    void getAllUsers_success() {
        User user = new User();
        user.setId(1L);
        SignUpResponse response = new SignUpResponse();
        response.setId(1L);

        Page<User> page = new PageImpl<>(List.of(user));
        when(userRepository.findAll(PageRequest.of(0, 10))).thenReturn(page);
        when(userMapper.toUserResponse(user)).thenReturn(response);

        Page<SignUpResponse> result = userService.getAllUsers(PageRequest.of(0, 10));

        assertEquals(1, result.getTotalElements());
        assertEquals(1L, result.getContent().get(0).getId());
    }

    @Test
    void updateUser_success() {
        SignUpResponse currentUserResponse = new SignUpResponse();
        currentUserResponse.setId(1L);
        when(authService.getCurrentUser()).thenReturn(currentUserResponse);

        User user = new User();
        user.setId(1L);
        user.setUsername("oldUsername");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.existsByUsername("newUsername")).thenReturn(false);
        when(passwordEncoder.encode("newPass")).thenReturn("encodedNewPass");

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setUsername("newUsername");

        SignUpRequest request = new SignUpRequest();
        request.setUsername("newUsername");
        request.setPassword("newPass");

        when(userRepository.save(user)).thenReturn(savedUser);

        SignUpResponse response = new SignUpResponse();
        response.setId(1L);
        response.setUsername("newUsername");
        when(userMapper.toUserResponse(savedUser)).thenReturn(response);

        SignUpResponse result = userService.updateUser(request);

        assertNotNull(result);
        assertEquals("newUsername", result.getUsername());
        verify(userRepository).save(user);
    }

    @Test
    void findUserById_success() {
        SignUpResponse currentUser = new SignUpResponse();
        currentUser.setId(1L);
        when(authService.getCurrentUser()).thenReturn(currentUser);

        User user = new User();
        user.setId(1L);

        SignUpResponse response = new SignUpResponse();
        response.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userMapper.toUserResponse(user)).thenReturn(response);

        SignUpResponse result = userService.findUserById();

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void findUserById_notFound_throwsNotFoundException() {
        SignUpResponse currentUser = new SignUpResponse();
        currentUser.setId(1L);
        when(authService.getCurrentUser()).thenReturn(currentUser);

        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> userService.findUserById());
    }
}

