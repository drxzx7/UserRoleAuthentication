package com.data.userRoleAuthentication.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.data.userRoleAuthentication.Dto.RegisterRequest;
import com.data.userRoleAuthentication.Dto.UserResponse;
import com.data.userRoleAuthentication.Entity.RoleEntity;
import com.data.userRoleAuthentication.Entity.UserEntity;
import com.data.userRoleAuthentication.ExceptionHandling.DuplicateResourceException;
import com.data.userRoleAuthentication.ExceptionHandling.RoleIdNotFoundException;
import com.data.userRoleAuthentication.ExceptionHandling.UserIdNotFoundException;
import com.data.userRoleAuthentication.ExceptionHandling.UserNameNotFoundException;
import com.data.userRoleAuthentication.Repository.RoleRepository;
import com.data.userRoleAuthentication.Repository.UserRepository;

@Service
public class UserService {

	private final UserRepository repo1;
	private final RoleRepository repo2;
	private final PasswordEncoder passwordEncoder;

	public UserService(UserRepository repo1, RoleRepository repo2, PasswordEncoder passwordEncoder) {
		this.repo1 = repo1;
		this.repo2 = repo2;
		this.passwordEncoder = passwordEncoder;
	}

	@Transactional
	public UserResponse registerUser(RegisterRequest request) {
		String username = request.getUsername().trim();
		if (repo1.existsByUsername(username)) {
			throw new DuplicateResourceException("Username already exists: " + username);
		}
		if (request.getEmail() != null && !request.getEmail().isBlank() && repo1.existsByEmail(request.getEmail().trim())) {
			throw new DuplicateResourceException("Email already registered: " + request.getEmail().trim());
		}

		RoleEntity defaultRole = repo2.findByName("USER").orElseGet(() -> {
			RoleEntity role = new RoleEntity();
			role.setName("USER");
			return repo2.save(role);
		});

		UserEntity user = new UserEntity();
		user.setUsername(username);
		user.setPassword(passwordEncoder.encode(request.getPassword()));
		user.setEmail(request.getEmail().trim());
		user.setEnabled(true);
		user.setRole(new HashSet<>(Set.of(defaultRole)));

		UserEntity saved = repo1.save(user);
		return UserResponse.fromEntity(saved);
	}

	@Transactional
	public String createLoginCredentials(UserEntity user) {
		if (user.getUsername() == null || user.getUsername().isBlank()) {
			throw new IllegalArgumentException("Username must not be blank");
		}
		if (user.getPassword() == null || user.getPassword().isBlank()) {
			throw new IllegalArgumentException("Password must not be blank when creating credentials");
		}
		String username = user.getUsername().trim();
		if (repo1.existsByUsername(username)) {
			throw new DuplicateResourceException("Username already exists: " + username);
		}

		user.setUsername(username);
		user.setPassword(passwordEncoder.encode(user.getPassword()));
		if (user.getEnabled() == null) {
			user.setEnabled(true);
		}
		user.setRole(resolveManagedRoles(user.getRole()));

		repo1.save(user);
		return "LOGIN CREDENTIALS CREATED SUCCESSFULLY";
	}

	public List<UserEntity> getAllLoginCredentials() {
		return repo1.findAll();
	}

	public UserEntity getLoginCredentialsById(int id) {
		return repo1.findById(id)
				.orElseThrow(() -> new UserIdNotFoundException("LOGIN CREDENTIALS NOT FOUND FOR ID : " + id));
	}

	public Optional<UserEntity> getLoginCredentialsByName(String username) {
		return repo1.findByUsername(username);
	}

	public UserResponse getProfileByUsername(String username) {
		UserEntity user = repo1.findByUsername(username)
				.orElseThrow(() -> new UserNameNotFoundException("USER NOT FOUND FOR NAME : " + username));
		return UserResponse.fromEntity(user);
	}

	@Transactional
	public String updateById(int id, UserEntity user) {
		UserEntity existing = repo1.findById(id)
				.orElseThrow(() -> new UserIdNotFoundException("LOGIN CREDENTIALS NOT FOUND FOR ID : " + id));

		applyUpdates(existing, user);
		repo1.save(existing);
		return "UPDATED BY USER ID SUCCESSFULLY";
	}

	@Transactional
	public String updateByUserName(String username, UserEntity user) {
		UserEntity existing = repo1.findByUsername(username)
				.orElseThrow(() -> new UserNameNotFoundException("LOGIN CREDENTIALS NOT FOUND FOR NAME : " + username));

		applyUpdates(existing, user);
		repo1.save(existing);
		return "UPDATED BY USER NAME SUCCESSFULLY";
	}

	@Transactional
	public String changePassword(String username, String currentPassword, String newPassword) {
		UserEntity user = repo1.findByUsername(username)
				.orElseThrow(() -> new UserNameNotFoundException("USER NOT FOUND FOR NAME : " + username));
		if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
			throw new BadCredentialsException("Current password is incorrect");
		}
		user.setPassword(passwordEncoder.encode(newPassword));
		repo1.save(user);
		return "PASSWORD UPDATED SUCCESSFULLY";
	}

	@Transactional
	public UserResponse setUserEnabled(int userId, boolean enabled) {
		UserEntity user = repo1.findById(userId)
				.orElseThrow(() -> new UserIdNotFoundException("USER NOT FOUND FOR ID : " + userId));
		user.setEnabled(enabled);
		return UserResponse.fromEntity(repo1.save(user));
	}

	@Transactional
	public String deleteAllLoginInfo() {
		repo1.deleteAll();
		return "DELETED ALL LOGIN INFO SUCCESSFULLY";
	}

	@Transactional
	public String deleteLoginInfoById(int id) {
		if (!repo1.existsById(id)) {
			throw new UserIdNotFoundException("LOGIN CREDENTIALS NOT FOUND FOR ID : " + id);
		}
		repo1.deleteById(id);
		return "DELETED LOGIN INFO BY ID";
	}

	@Transactional
	public String deleteLoginInfoByUserName(String username) {
		if (!repo1.existsByUsername(username)) {
			throw new UserNameNotFoundException("LOGIN CREDENTIALS NOT FOUND FOR NAME : " + username);
		}
		repo1.deleteByUsername(username);
		return "DELETED LOGIN INFO BY USER NAME";
	}

	public Page<UserEntity> getUserInfo(int page, int size) {
		return repo1.findAll(PageRequest.of(page, size));
	}

	public List<UserEntity> sortInfoById() {
		return repo1.findAll(Sort.by("id"));
	}

	public List<UserEntity> sortInfoByUserName() {
		return repo1.findAll(Sort.by("username"));
	}

	@Transactional
	public String assignRoleToUser(int userId, int roleId) {
		UserEntity user = repo1.findById(userId)
				.orElseThrow(() -> new UserIdNotFoundException("USER NOT FOUND FOR ID : " + userId));
		RoleEntity role = repo2.findById(roleId)
				.orElseThrow(() -> new RoleIdNotFoundException("ROLE NOT FOUND FOR ID : " + roleId));

		user.getRole().add(role);
		repo1.save(user);
		return "ROLE ASSIGNED TO USER SUCCESSFULLY";
	}

	@Transactional
	public String removeRoleFromUser(int userId, int roleId) {
		UserEntity user = repo1.findById(userId)
				.orElseThrow(() -> new UserIdNotFoundException("USER NOT FOUND FOR ID : " + userId));
		RoleEntity role = repo2.findById(roleId)
				.orElseThrow(() -> new RoleIdNotFoundException("ROLE NOT FOUND FOR ID : " + roleId));

		boolean removed = user.getRole().removeIf(existingRole -> existingRole.getId() == role.getId());
		if (!removed) {
			throw new IllegalArgumentException("User " + userId + " does not have role " + role.getName());
		}
		repo1.save(user);
		return "ROLE REMOVED FROM USER SUCCESSFULLY";
	}

	private void applyUpdates(UserEntity existing, UserEntity updates) {
		if (updates.getUsername() != null && !updates.getUsername().isBlank()) {
			String nextUsername = updates.getUsername().trim();
			if (!nextUsername.equals(existing.getUsername()) && repo1.existsByUsername(nextUsername)) {
				throw new DuplicateResourceException("Username already exists: " + nextUsername);
			}
			existing.setUsername(nextUsername);
		}
		if (updates.getPassword() != null && !updates.getPassword().isBlank()) {
			existing.setPassword(passwordEncoder.encode(updates.getPassword()));
		}
		if (updates.getEmail() != null) {
			existing.setEmail(updates.getEmail().trim());
		}
		if (updates.getEnabled() != null) {
			existing.setEnabled(updates.getEnabled());
		}
		if (updates.getRole() != null && !updates.getRole().isEmpty()) {
			existing.setRole(resolveManagedRoles(updates.getRole()));
		}
	}

	private Set<RoleEntity> resolveManagedRoles(Set<RoleEntity> requestedRoles) {
		Set<RoleEntity> managedRoles = new HashSet<>();
		if (requestedRoles == null || requestedRoles.isEmpty()) {
			return managedRoles;
		}
		for (RoleEntity role : requestedRoles) {
			if (role.getId() > 0) {
				RoleEntity found = repo2.findById(role.getId())
						.orElseThrow(() -> new RoleIdNotFoundException("ROLE NOT FOUND FOR ID : " + role.getId()));
				managedRoles.add(found);
			} else if (role.getName() != null && !role.getName().isBlank()) {
				String normalized = normalizeRoleName(role.getName());
				RoleEntity found = repo2.findByName(normalized)
						.orElseGet(() -> {
							RoleEntity created = new RoleEntity();
							created.setName(normalized);
							return repo2.save(created);
						});
				managedRoles.add(found);
			}
		}
		return managedRoles;
	}

	private String normalizeRoleName(String rawName) {
		String trimmed = rawName.trim().toUpperCase();
		return trimmed.startsWith("ROLE_") ? trimmed.substring(5) : trimmed;
	}
}
