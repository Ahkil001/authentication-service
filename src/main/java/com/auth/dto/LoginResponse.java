package com.auth.dto;

import java.util.List;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoginResponse {

    private UUID userId;

    private String username;

    private String email;

    private List<String> roles;

    private String accessToken;

    private String refreshToken;

    private String tokenType;
}