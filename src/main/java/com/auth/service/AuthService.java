package com.auth.service;

import com.auth.dto.ApiResponse;
import com.auth.dto.LoginRequest;
import com.auth.dto.LoginResponse;
import com.auth.dto.RefreshTokenRequest;
import com.auth.dto.RegisterRequest;

public interface AuthService {

	ApiResponse<Object> register(RegisterRequest request);

	ApiResponse<LoginResponse> login(LoginRequest request);

	ApiResponse<LoginResponse> refreshToken(RefreshTokenRequest request);

	ApiResponse<Object> logout(String refreshToken);

}