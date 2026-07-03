package com.auth.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.auth.dto.JwtResponse;
import com.auth.dto.LoginRequest;
import com.auth.dto.RefreshTokenRequest;
import com.auth.dto.RegisterRequest;
import com.auth.dto.UserResponse;
import com.auth.entity.RefreshToken;
import com.auth.service.AuthService;
import com.auth.service.JwtService;
import com.auth.service.RefreshTokenService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

	private final AuthService authService;
	private final RefreshTokenService refreshTokenService;
	private final JwtService jwtService;

	@PostMapping("/register")
	public String register(@Valid @RequestBody RegisterRequest request) {

		return authService.register(request);
	}

	@PostMapping("/login")
	public JwtResponse login(@Valid @RequestBody LoginRequest request) {

		return authService.login(request);
	}

	@PostMapping("/refresh")
	public JwtResponse refreshToken(@RequestBody RefreshTokenRequest request) {

		RefreshToken refreshToken = refreshTokenService.verifyRefreshToken(request.getRefreshToken());

		String accessToken = jwtService.generateToken(refreshToken.getUser().getEmail());

		return new JwtResponse(accessToken, refreshToken.getToken(), "Bearer");
	}

	@PostMapping("/logout")
	public String logout(@RequestBody RefreshTokenRequest request) {

		refreshTokenService.revokeToken(request.getRefreshToken());

		return "Logout Successful";
	}

	@GetMapping("/validate")
	public ResponseEntity<UserResponse> validateToken(@RequestHeader("Authorization") String authHeader) {

		return ResponseEntity.ok(authService.validateToken(authHeader));
	}

	@GetMapping("/users")
	@PreAuthorize("hasRole('ADMIN')")
	public List<UserResponse> getAllUsers() {

		return authService.getAllUsers();
	}

	@GetMapping("/users/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public UserResponse getUser(@PathVariable String id) {

		return authService.getUserById(id);
	}

	@GetMapping("/profile")
	public String profile() {
		return "Profile";
	}

	@DeleteMapping("/users/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public String deleteUser(@PathVariable String id) {

		authService.deleteUser(id);

		return "User Deleted";
	}

	@PutMapping("/users/{id}/role/{role}")
	@PreAuthorize("hasRole('ADMIN')")
	public UserResponse updateRole(@PathVariable String id, @PathVariable String role) {

		return authService.updateRole(id, role);
	}

}