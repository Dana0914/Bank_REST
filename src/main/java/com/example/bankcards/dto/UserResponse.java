package com.example.bankcards.dto;

import com.example.bankcards.entity.Role;
import lombok.*;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String username;
    private Role role;

}
