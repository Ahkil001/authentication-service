package com.auth.service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.auth.dto.JwtResponse;
import com.auth.dto.LoginRequest;
import com.auth.dto.RegisterRequest;
import com.auth.dto.UserResponse;
import com.auth.entity.User;
import com.auth.repo.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

	private final UserRepository userRepository;

	private final PasswordEncoder passwordEncoder;

	private final AuthenticationManager authenticationManager;

	private final JwtService jwtService;

	private final RefreshTokenService refreshTokenService;

	@Override
	public String register(RegisterRequest request) {

		if (userRepository.existsByEmail(request.getEmail())) {
			throw new RuntimeException("Email already exists");
		}

		User user = User.builder().username(request.getUsername()).email(request.getEmail())
				.password(passwordEncoder.encode(request.getPassword())).role(request.getRole()).active("Y").build();

		userRepository.save(user);

		return "User Registered Successfully";
	}

	@Override
	public JwtResponse login(LoginRequest request) {

		authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

		User user = userRepository.findByEmail(request.getEmail()).get();

		String accessToken = jwtService.generateToken(user.getEmail());

		String refreshToken = refreshTokenService.createRefreshToken(user).getToken();

		return new JwtResponse(accessToken, refreshToken, "Bearer");
	}

	@Override
	public UserResponse validateToken(String authHeader) {

		String token = authHeader.replace("Bearer ", "");

		String email = jwtService.extractUsername(token);

		User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));

		if (!jwtService.isTokenValid(token, user.getEmail())) {
			throw new RuntimeException("Invalid Token");
		}

		return UserResponse.builder().id(user.getId()).username(user.getUsername()).email(user.getEmail())
				.role(user.getRole().name()).build();
	}

	@Override
	public List<UserResponse> getAllUsers() {

		return userRepository.findAll().stream().map(user -> UserResponse.builder().id(user.getId())
				.username(user.getUsername()).email(user.getEmail()).role(user.getRole().name()).build())
				.collect(Collectors.toList());
	}

	@Override
	public UserResponse getUserById(String id) {

		User user = userRepository.findById(UUID.fromString(id))
				.orElseThrow(() -> new RuntimeException("User not found"));

		return UserResponse.builder().id(user.getId()).username(user.getUsername()).email(user.getEmail())
				.role(user.getRole().name()).build();
	}

	@Override
	public void deleteUser(String id) {

		userRepository.deleteById(UUID.fromString(id));
	}

	@Override
	public UserResponse updateRole(String id, String role) {

		User user = userRepository.findById(UUID.fromString(id))
				.orElseThrow(() -> new RuntimeException("User not found"));

		user.setRole(com.auth.entity.Role.valueOf(role.toUpperCase()));

		userRepository.save(user);

		return UserResponse.builder().id(user.getId()).username(user.getUsername()).email(user.getEmail())
				.role(user.getRole().name()).build();
	}
}