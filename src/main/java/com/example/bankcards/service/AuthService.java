                                                                                                                                            package com.example.bankcards.service;

import com.example.bankcards.dto.*;
import com.example.bankcards.entity.RefreshToken;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.exception.RefreshTokenNotFoundException;
import com.example.bankcards.exception.UnauthorizedException;
import com.example.bankcards.mapper.UserMapper;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.security.CustomUserDetails;
import com.example.bankcards.util.JwtUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;



@Service
public class AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private AuthenticationManager authenticationManager;
    private JwtUtils jwtUtils;
    private UserMapper userMapper;
    private RefreshTokenService refreshTokenService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtUtils jwtUtils,
                       UserMapper userMapper,
                       RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
        this.userMapper = userMapper;
        this.refreshTokenService = refreshTokenService;
    }


    @Transactional
    public SignUpResponse register(SignUpRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            logger.warn("Username already exists: {}", request.getUsername());
            throw new BadRequestException("Username already exists");
        }

        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(Role.ADMIN);

        User saved = userRepository.save(user);
        logger.info("User registered with id {}", saved.getId());

        return userMapper.toUserResponse(saved);
    }
    @Transactional
    public SignUpResponse registerAdmin(SignUpRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username already exists");
        }

        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.ADMIN);

        User saved = userRepository.save(user);

        return userMapper.toUserResponse(saved);
    }

    @Transactional
    public SignInResponse login(SignInRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        String accessToken = jwtUtils.generateJwtToken(userDetails);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetails.getUsername());

        return new SignInResponse(
                userDetails.getUsername(),
                accessToken,
                "Bearer",
                jwtUtils.getExpiresIn(),
                refreshToken.getToken(),
                userDetails.getAuthorities()
        );
    }

    @Transactional(readOnly = true)
    public SignUpResponse getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !(authentication.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw new UnauthorizedException("User not authenticated");
        }

        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new NotFoundException("User not found"));

        return userMapper.toUserResponse(user);
    }

    @Transactional
    public SignInResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenService.findByToken(request.getRefreshTokenRequest())
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

        RefreshToken verified = refreshTokenService.verifyExpiration(refreshToken);

        String username = verified.getUser().getUsername();
        String newAccessToken = jwtUtils.generateAccessToken(username);

        return new SignInResponse(
                username,
                newAccessToken,
                        "Bearer",
               jwtUtils.getExpiresIn(),
                refreshToken.getToken()

        );

    }

    @Transactional
    public String logout(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenService.findByToken(request.getRefreshTokenRequest())
                .orElseThrow(() -> new RefreshTokenNotFoundException("Refresh token not found"));

        refreshTokenService.deleteByUsername(refreshToken.getUser().getUsername());
        return "Logged out successfully!";


    }



}
