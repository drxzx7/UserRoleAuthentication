package com.data.userRoleAuthentication.Controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.data.userRoleAuthentication.Dto.ChangePasswordRequest;
import com.data.userRoleAuthentication.Dto.UserResponse;
import com.data.userRoleAuthentication.Service.RoleService;
import com.data.userRoleAuthentication.Service.UserService;

import jakarta.validation.Valid;

@RestController
public class RoleAccessController {

	private final UserService userService;
	private final RoleService roleService;

	public RoleAccessController(UserService userService, RoleService roleService) {
		this.userService = userService;
		this.roleService = roleService;
	}

	@GetMapping("/user/profile")
	public ResponseEntity<UserResponse> getUserProfile(Authentication authentication) {
		return ResponseEntity.ok(userService.getProfileByUsername(authentication.getName()));
	}

	@PutMapping("/user/change-password")
	public ResponseEntity<Map<String, String>> changePassword(Authentication authentication,
			@Valid @RequestBody ChangePasswordRequest request) {
		String message = userService.changePassword(
				authentication.getName(),
				request.getCurrentPassword(),
				request.getNewPassword()
		);
		return ResponseEntity.ok(Map.of("message", message));
	}

	@GetMapping("/admin/dashboard")
	public ResponseEntity<Map<String, Object>> getAdminDashboard(Authentication authentication) {
		return ResponseEntity.ok(roleService.getDashboardSummary(authentication.getName()));
	}

	@PutMapping("/admin/users/{userId}/status")
	public ResponseEntity<UserResponse> updateUserStatus(@PathVariable int userId,
			@RequestParam boolean enabled) {
		return ResponseEntity.ok(userService.setUserEnabled(userId, enabled));
	}
}
