package com.data.userRoleAuthentication.Dto;

import java.time.Instant;
import java.util.Set;

public class AuthResponse {

	private String message;
	private String username;
	private String email;
	private Set<String> roles;
	private Instant timestamp;

	public AuthResponse() {
	}

	public AuthResponse(String message, String username, String email, Set<String> roles, Instant timestamp) {
		this.message = message;
		this.username = username;
		this.email = email;
		this.roles = roles;
		this.timestamp = timestamp;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public Set<String> getRoles() {
		return roles;
	}

	public void setRoles(Set<String> roles) {
		this.roles = roles;
	}

	public Instant getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(Instant timestamp) {
		this.timestamp = timestamp;
	}
}
