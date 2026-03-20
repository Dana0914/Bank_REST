package com.example.bankcards.mapper;

import com.example.bankcards.dto.SignUpRequest;
import com.example.bankcards.dto.SignUpResponse;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import org.springframework.stereotype.Component;


@Component
public class UserMapper {

    public SignUpResponse toUserResponse(User user) {
        return new SignUpResponse(
                user.getId(),
                user.getUsername(),
                user.getRole());
    }

    public User toEntity(SignUpRequest userRequest) {
        User user = new User();
        user.setUsername(userRequest.getUsername());
        user.setPassword(userRequest.getPassword());
        user.setRole(Role.USER);
        return user;
    }
}
