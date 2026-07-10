package com.auth.service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.auth.dto.ApiResponse;
import com.auth.dto.LoginRequest;
import com.auth.dto.LoginResponse;
import com.auth.dto.RefreshTokenRequest;
import com.auth.dto.RegisterRequest;
import com.auth.entity.RefreshToken;
import com.auth.entity.Role;
import com.auth.entity.UserRole;
import com.auth.entity.Users;
import com.auth.repo.RoleRepository;
import com.auth.repo.UserRepository;
import com.auth.repo.UserRoleRepository;
import com.auth.security.UserPrincipal;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {

	private final UserRepository userRepository;
	private final RoleRepository roleRepository;
	private final UserRoleRepository userRoleRepository;
	private final RefreshTokenService refreshTokenService;
	private final com.auth.security.JwtService jwtService;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;

	@Override
	public ApiResponse<Object> register(RegisterRequest request) {

		if (userRepository.existsByUsername(request.getUsername())) {
			throw new RuntimeException("Username already exists.");
		}

		if (userRepository.existsByEmail(request.getEmail())) {
			throw new RuntimeException("Email already exists.");
		}

		Users user = Users.builder().username(request.getUsername()).email(request.getEmail())
				.password(passwordEncoder.encode(request.getPassword())).active("Y").createdAt(LocalDateTime.now())
				.updatedAt(LocalDateTime.now()).build();

		user = userRepository.save(user);

		List<Role> roles = roleRepository.findAllById(request.getRoleIds());

		if (roles.isEmpty()) {
			throw new RuntimeException("Invalid role.");
		}

		for (Role role : roles) {

			UserRole userRole = UserRole.builder().user(user).role(role)
					.createdAt(Timestamp.valueOf(LocalDateTime.now())).build();

			userRoleRepository.save(userRole);

		}

		return ApiResponse.builder().success(true).message("User registered successfully.").build();
	}

	@Override
	public ApiResponse<LoginResponse> login(LoginRequest request) {

		authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(request.getUsernameOrEmail(), request.getPassword()));

		Users user = userRepository.findByUsername(request.getUsernameOrEmail())
				.or(() -> userRepository.findByEmail(request.getUsernameOrEmail()))
				.orElseThrow(() -> new RuntimeException("Invalid username or password"));

		UserPrincipal userPrincipal = new UserPrincipal(user);

		List<String> roles = new ArrayList<String>();
		for (UserRole ur : user.getUserRoles()) {
			roles.add(ur.getRole().getRoleName());
		}

		Map<String, Object> claims = new HashMap<>();
		claims.put("roles", roles);

		String accessToken = jwtService.generateToken(claims, userPrincipal);

		RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

		LoginResponse response = LoginResponse.builder().userId(user.getId()).username(user.getUsername())
				.email(user.getEmail()).roles(roles).accessToken(accessToken).refreshToken(refreshToken.getToken())
				.tokenType("Bearer").build();

		return ApiResponse.<LoginResponse>builder().success(true).message("Login successful").data(response).build();

	}

	@Override
	public ApiResponse<LoginResponse> refreshToken(RefreshTokenRequest request) {

		RefreshToken refreshToken = refreshTokenService.verifyRefreshToken(request.getRefreshToken());

		Users user = refreshToken.getUser();

		List<String> roles = user.getUserRoles().stream().map(userRole -> userRole.getRole().getRoleName())
				.collect(Collectors.toList());

		UserPrincipal userPrincipal = new UserPrincipal(user);

		Map<String, Object> claims = new HashMap<>();
		claims.put("roles", roles);

		String accessToken = jwtService.generateToken(claims, userPrincipal);

		LoginResponse response = LoginResponse.builder().userId(user.getId()).username(user.getUsername())
				.email(user.getEmail()).roles(roles).accessToken(accessToken).refreshToken(refreshToken.getToken())
				.tokenType("Bearer").build();

		return ApiResponse.<LoginResponse>builder().success(true).message("Access token generated successfully.")
				.data(response).build();
	}

	@Override
	public ApiResponse<Object> logout(String refreshToken) {

		refreshTokenService.revokeRefreshToken(refreshToken);

		return ApiResponse.<Object>builder().success(true).message("Logout successful").build();
	}
}