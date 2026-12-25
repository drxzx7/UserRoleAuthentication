package com.data.userRoleAuthentication.Controller;

import java.time.Instant;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.data.userRoleAuthentication.Dto.AuthResponse;
import com.data.userRoleAuthentication.Dto.LoginRequest;
import com.data.userRoleAuthentication.Dto.RegisterRequest;
import com.data.userRoleAuthentication.Dto.UserResponse;
import com.data.userRoleAuthentication.Service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

	private final UserService userService;
	private final AuthenticationManager authenticationManager;

	public AuthController(UserService userService, AuthenticationManager authenticationManager) {
		this.userService = userService;
		this.authenticationManager = authenticationManager;
	}

	@PostMapping("/register")
	public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
		UserResponse created = userService.registerUser(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(created);
	}

	@PostMapping("/login")
	public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
		);

		UserResponse profile = userService.getProfileByUsername(authentication.getName());
		Set<String> roles = authentication.getAuthorities()
				.stream()
				.map(GrantedAuthority::getAuthority)
				.collect(Collectors.toSet());

		AuthResponse response = new AuthResponse(
				"Login successful",
				profile.getUsername(),
				profile.getEmail(),
				roles,
				Instant.now()
		);
		return ResponseEntity.ok(response);
	}

	@GetMapping("/me")
	public ResponseEntity<UserResponse> currentUser(Authentication authentication) {
		return ResponseEntity.ok(userService.getProfileByUsername(authentication.getName()));
	}
}
