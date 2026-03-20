package com.example.bankcards.controller;

import com.example.bankcards.dto.SignUpRequest;
import com.example.bankcards.dto.SignUpResponse;
import com.example.bankcards.service.AuthService;
import com.example.bankcards.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    private final AuthService authService;

    public UserController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @PostMapping
    public ResponseEntity<SignUpResponse> createUser(@Valid @RequestBody SignUpRequest userRequest) {
        SignUpResponse user = userService.createUser(userRequest);
        return new ResponseEntity<>(user, HttpStatus.CREATED);
    }

    @PutMapping
    public ResponseEntity<SignUpResponse> updateUser(@Valid @RequestBody SignUpRequest userRequest) {
        SignUpResponse user = userService.updateUser(userRequest);
        return new ResponseEntity<>(user, HttpStatus.OK);
    }

    @GetMapping("/me")
    public ResponseEntity<SignUpResponse> getCurrentUser() {
        SignUpResponse currentUser = authService.getCurrentUser();
        return new ResponseEntity<>(currentUser, HttpStatus.OK);
    }

//    @GetMapping
//    public ResponseEntity<SignUpResponse> getUser() {
//        SignUpResponse user = userService.findUserById();
//        return new ResponseEntity<>(user, HttpStatus.OK);
//    }

    @GetMapping
    public ResponseEntity<Page<SignUpResponse>> getUsers(
            @RequestParam int page,
            @RequestParam int size,
            Sort sort) {

        Page<SignUpResponse> allUsers = userService.getAllUsers(
                PageRequest.of(page, size, sort)
        );
        return new ResponseEntity<>(allUsers, HttpStatus.OK);
    }


}
