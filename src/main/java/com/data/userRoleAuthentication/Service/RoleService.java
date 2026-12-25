package com.data.userRoleAuthentication.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.data.userRoleAuthentication.Entity.RoleEntity;
import com.data.userRoleAuthentication.Entity.UserEntity;
import com.data.userRoleAuthentication.ExceptionHandling.DuplicateResourceException;
import com.data.userRoleAuthentication.ExceptionHandling.RoleIdNotFoundException;
import com.data.userRoleAuthentication.ExceptionHandling.RoleNameNotFoundException;
import com.data.userRoleAuthentication.Repository.RoleRepository;
import com.data.userRoleAuthentication.Repository.UserRepository;

@Service
public class RoleService {

	private final RoleRepository repo2;
	private final UserRepository userRepository;

	public RoleService(RoleRepository repo2, UserRepository userRepository) {
		this.repo2 = repo2;
		this.userRepository = userRepository;
	}

	@Transactional
	public String createRoleInfo(RoleEntity roleEnt) {
		if (roleEnt.getName() == null || roleEnt.getName().isBlank()) {
			throw new IllegalArgumentException("Role name must not be blank");
		}
		String normalized = normalizeRoleName(roleEnt.getName());
		if (repo2.existsByName(normalized)) {
			throw new DuplicateResourceException("Role already exists: " + normalized);
		}
		roleEnt.setName(normalized);
		repo2.save(roleEnt);
		return "ROLE INFO CREATED SUCCESSFULLY";
	}

	public List<RoleEntity> getAllRoleInfo() {
		return repo2.findAll();
	}

	public RoleEntity getRoleInfoById(int id) {
		return repo2.findById(id)
				.orElseThrow(() -> new RoleIdNotFoundException("ROLE INFO NOT FOUND FOR ID : " + id));
	}

	public Optional<RoleEntity> getRoleInfoByName(String name) {
		return repo2.findByName(normalizeRoleName(name));
	}

	@Transactional
	public String updateInfoById(int id, RoleEntity roleEnt) {
		RoleEntity existing = repo2.findById(id)
				.orElseThrow(() -> new RoleIdNotFoundException("ROLE INFO NOT FOUND FOR ID : " + id));

		String normalized = normalizeRoleName(roleEnt.getName());
		if (!normalized.equals(existing.getName()) && repo2.existsByName(normalized)) {
			throw new DuplicateResourceException("Role already exists: " + normalized);
		}
		existing.setName(normalized);
		repo2.save(existing);
		return "UPDATED BY ROLE ID SUCCESSFULLY";
	}

	@Transactional
	public String updateInfoByName(String name, RoleEntity roleEnt) {
		String currentName = normalizeRoleName(name);
		RoleEntity existing = repo2.findByName(currentName)
				.orElseThrow(() -> new RoleNameNotFoundException("ROLE INFO NOT FOUND FOR NAME : " + currentName));

		String nextName = normalizeRoleName(roleEnt.getName());
		if (!nextName.equals(existing.getName()) && repo2.existsByName(nextName)) {
			throw new DuplicateResourceException("Role already exists: " + nextName);
		}
		existing.setName(nextName);
		repo2.save(existing);
		return "UPDATED BY ROLE NAME SUCCESSFULLY";
	}

	@Transactional
	public String deleteAllRoleInfo() {
		List<UserEntity> users = userRepository.findAll();
		for (UserEntity user : users) {
			user.getRole().clear();
		}
		userRepository.saveAll(users);
		repo2.deleteAll();
		return "DELETED ALL ROLE INFO SUCCESSFULLY";
	}

	@Transactional
	public String deleteRoleInfoById(int id) {
		RoleEntity role = repo2.findById(id)
				.orElseThrow(() -> new RoleIdNotFoundException("ROLE INFO NOT FOUND FOR ID : " + id));
		detachRoleFromUsers(role);
		repo2.delete(role);
		return "DELETED BY ROLE ID SUCCESSFULLY";
	}

	@Transactional
	public String deleteInfoByName(String name) {
		String normalized = normalizeRoleName(name);
		RoleEntity role = repo2.findByName(normalized)
				.orElseThrow(() -> new RoleNameNotFoundException("ROLE INFO NOT FOUND FOR NAME : " + normalized));
		detachRoleFromUsers(role);
		repo2.delete(role);
		return "DELETED BY NAME SUCCESSFULLY";
	}

	@Transactional(readOnly = true)
	public Map<String, Object> getDashboardSummary(String adminUsername) {
		List<UserEntity> users = userRepository.findAll();
		List<RoleEntity> roles = repo2.findAll();

		Map<String, Integer> roleBreakdown = new LinkedHashMap<>();
		for (RoleEntity role : roles) {
			roleBreakdown.put(role.getName(), role.getUser().size());
		}

		Map<String, Object> summary = new LinkedHashMap<>();
		summary.put("admin", adminUsername);
		summary.put("totalUsers", users.size());
		summary.put("totalRoles", roles.size());
		summary.put("roleBreakdown", roleBreakdown);
		return summary;
	}

	private void detachRoleFromUsers(RoleEntity role) {
		for (UserEntity user : role.getUser()) {
			user.getRole().removeIf(r -> r.getId() == role.getId());
			userRepository.save(user);
		}
	}

	private String normalizeRoleName(String rawName) {
		if (rawName == null || rawName.isBlank()) {
			throw new IllegalArgumentException("Role name must not be blank");
		}
		String trimmed = rawName.trim().toUpperCase();
		return trimmed.startsWith("ROLE_") ? trimmed.substring(5) : trimmed;
	}
}
