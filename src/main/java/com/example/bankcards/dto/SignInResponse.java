package com.example.bankcards.dto;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SignInResponse {
    private String username;
    @JsonProperty("access_token")
    private String accessToken;
    @JsonProperty("token_type")
    private String tokenType;
    @JsonProperty("expires_in")
    private Long expiresIn;
    @JsonProperty("refresh_token")
    private String refreshToken;
    private String role;

    public SignInResponse(String username,
                          String accessToken,
                          String tokenType,
                          long expiresIn,
                          String refreshToken,
                          Collection<? extends GrantedAuthority> authorities) {
        this.username = username;
        this.accessToken = accessToken;
        this.tokenType = tokenType;
        this.expiresIn = expiresIn;
        this.refreshToken = refreshToken;
        this.role = authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("USER");
    }

    public SignInResponse(String username,
                          String accessToken,
                          String tokenType,
                          long expiresIn,
                          String refreshToken) {
        this.username = username;
        this.accessToken = accessToken;
        this.tokenType = tokenType;
        this.expiresIn = expiresIn;
        this.refreshToken = refreshToken;
    }



}
