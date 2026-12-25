package com.data.userRoleAuthentication.Dto;

import java.util.Set;
import java.util.stream.Collectors;

import com.data.userRoleAuthentication.Entity.RoleEntity;
import com.data.userRoleAuthentication.Entity.UserEntity;

public class UserResponse {

	private int id;
	private String username;
	private String email;
	private boolean enabled;
	private Set<String> roles;

	public UserResponse() {
	}

	public UserResponse(int id, String username, String email, boolean enabled, Set<String> roles) {
		this.id = id;
		this.username = username;
		this.email = email;
		this.enabled = enabled;
		this.roles = roles;
	}

	public static UserResponse fromEntity(UserEntity user) {
		Set<String> roleNames = user.getRole()
				.stream()
				.map(RoleEntity::getName)
				.collect(Collectors.toSet());
		boolean isEnabled = user.getEnabled() == null || user.getEnabled();
		return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), isEnabled, roleNames);
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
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

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public Set<String> getRoles() {
		return roles;
	}

	public void setRoles(Set<String> roles) {
		this.roles = roles;
	}
}
