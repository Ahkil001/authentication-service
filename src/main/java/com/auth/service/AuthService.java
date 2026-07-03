package com.auth.service;

import java.util.List;

import com.auth.dto.JwtResponse;
import com.auth.dto.LoginRequest;
import com.auth.dto.RegisterRequest;
import com.auth.dto.UserResponse;

public interface AuthService {

	String register(RegisterRequest request);

	JwtResponse login(LoginRequest request);

	UserResponse validateToken(String authHeader);

	List<UserResponse> getAllUsers();

	UserResponse getUserById(String id);

	void deleteUser(String id);

	UserResponse updateRole(String id, String role);

}