package com.example.bankcards.controller;



import com.example.bankcards.dto.SignUpRequest;
import com.example.bankcards.dto.SignUpResponse;
import com.example.bankcards.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth/admin")
public class TestController {
    private final AuthService authService;

    public TestController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<SignUpResponse> registerAdmin(@RequestBody @Valid SignUpRequest request) {
        SignUpResponse response = authService.register(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
