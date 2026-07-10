package com.auth.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.auth.entity.Users;
import com.auth.repo.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

	private final UserRepository userRepository;

	@Override
	public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {

		Users user = userRepository.findByUsername(usernameOrEmail)
				.or(() -> userRepository.findByEmail(usernameOrEmail))
				.orElseThrow(() -> new UsernameNotFoundException("User not found : " + usernameOrEmail));

		return new UserPrincipal(user);
	}

}