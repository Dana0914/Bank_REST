package com.example.bankcards.service;



import com.example.bankcards.dto.SignUpRequest;
import com.example.bankcards.dto.SignUpResponse;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.mapper.UserMapper;
import com.example.bankcards.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;



@Service
public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private UserRepository userRepository;
    private UserMapper userMapper;
    private PasswordEncoder passwordEncoder;
    private AuthService authService;

    public UserService(UserRepository userRepository,
                       UserMapper userMapper,
                       PasswordEncoder passwordEncoder, AuthService authService) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.authService = authService;
    }

    @Transactional
    public SignUpResponse createUser(SignUpRequest userRequest) {
        if (userRepository.existsByUsername(userRequest.getUsername())) {
            logger.warn("Username already exists: {}", userRequest.getUsername());
            throw new BadRequestException("Username already exists");
        }
        User user = userMapper.toEntity(userRequest);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(Role.USER);

        User savedUser = userRepository.save(user);
        logger.info("User created successfully with id {}", savedUser.getId());
        return userMapper.toUserResponse(savedUser);
    }


    @Transactional
    public void deleteUserById() {
        Long currentUserId = authService.getCurrentUser().getId();
        try {
            userRepository.deleteById(currentUserId);
            logger.info("User deleted with id {}", currentUserId);
        } catch (EmptyResultDataAccessException e) {
            logger.warn("Attempt to delete non-existing user with id {}", currentUserId);
            throw new NotFoundException("User not found");
        }
    }


    public Page<SignUpResponse> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(userMapper::toUserResponse);
    }



    @Transactional
    public SignUpResponse updateUser(SignUpRequest userRequest) {
        Long currentUserId = authService.getCurrentUser().getId();
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> {
                    logger.warn("User not found with id {}", currentUserId);
                    return new NotFoundException("User not found");
                });

        if (userRequest.getUsername() != null && !user.getUsername().equals(userRequest.getUsername())) {
            if (userRepository.existsByUsername(userRequest.getUsername())) {
                logger.warn("Username already exists: {}", userRequest.getUsername());
                throw new RuntimeException("Username already exists");
            }
            user.setUsername(userRequest.getUsername());
        }

        if (userRequest.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        }

        User saved = userRepository.save(user);
        logger.info("User {} updated successfully", saved.getId());

        return userMapper.toUserResponse(saved);
    }

    public SignUpResponse findUserById() {
        Long currentUserId = authService.getCurrentUser().getId();
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new NotFoundException("User not found with id " + currentUserId));
        return userMapper.toUserResponse(user);
    }




}
