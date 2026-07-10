package com.auth.security;

import java.util.Collection;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.auth.entity.UserRole;
import com.auth.entity.Users;

import lombok.Getter;

@Getter
public class UserPrincipal implements UserDetails {

	private static final long serialVersionUID = 1L;

	private final UUID id;
	private final String username;
	private final String email;
	private final String password;
	private final String active;

	private final Collection<? extends GrantedAuthority> authorities;

	public UserPrincipal(Users user) {

		this.id = user.getId();
		this.username = user.getUsername();
		this.email = user.getEmail();
		this.password = user.getPassword();
		this.active = user.getActive();

		this.authorities = user.getUserRoles().stream().map(UserRole::getRole)
				.map(role -> new SimpleGrantedAuthority(role.getRoleName())).collect(Collectors.toList());

	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return authorities;
	}

	@Override
	public String getPassword() {
		return password;
	}

	@Override
	public String getUsername() {
		return username;
	}

	@Override
	public boolean isEnabled() {
		return "Y".equalsIgnoreCase(active);
	}
}