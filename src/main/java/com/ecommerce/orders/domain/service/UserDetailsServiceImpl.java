package com.ecommerce.orders.domain.service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ecommerce.orders.infrastructure.security.UserPrincipal;

import jakarta.annotation.PostConstruct;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

	private final PasswordEncoder passwordEncoder;
	private Map<String, UserPrincipal> users = new HashMap<>();

	public UserDetailsServiceImpl(PasswordEncoder passwordEncoder) {
		this.passwordEncoder = passwordEncoder;
	}

	@PostConstruct
	public void init() {
		// Usuarios de prueba
		UserPrincipal admin = UserPrincipal.builder().id(1L).username("admin").password(passwordEncoder.encode("admin"))
				.roles(Arrays.asList("ADMIN")).enabled(true).build();

		UserPrincipal user = UserPrincipal.builder().id(2L).username("user").password(passwordEncoder.encode("user"))
				.roles(Arrays.asList("USER")).enabled(true).build();

		users.put("admin", admin);
		users.put("user", user);
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		return users.getOrDefault(username, null);
	}
}