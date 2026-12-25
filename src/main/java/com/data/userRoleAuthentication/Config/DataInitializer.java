package com.data.userRoleAuthentication.Config;

import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.data.userRoleAuthentication.Entity.RoleEntity;
import com.data.userRoleAuthentication.Entity.UserEntity;
import com.data.userRoleAuthentication.Repository.RoleRepository;
import com.data.userRoleAuthentication.Repository.UserRepository;

@Component
public class DataInitializer implements CommandLineRunner {

	private final RoleRepository roleRepository;
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	@Value("${app.bootstrap.admin.enabled:true}")
	private boolean bootstrapAdminEnabled;

	@Value("${app.bootstrap.admin.username:admin}")
	private String adminUsername;

	@Value("${app.bootstrap.admin.password:admin123}")
	private String adminPassword;

	@Value("${app.bootstrap.admin.email:admin@example.com}")
	private String adminEmail;

	public DataInitializer(RoleRepository roleRepository, UserRepository userRepository,
			PasswordEncoder passwordEncoder) {
		this.roleRepository = roleRepository;
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	@Transactional
	public void run(String... args) {
		RoleEntity userRole = ensureRole("USER");
		RoleEntity adminRole = ensureRole("ADMIN");

		if (bootstrapAdminEnabled && !userRepository.existsByUsername(adminUsername)) {
			UserEntity admin = new UserEntity();
			admin.setUsername(adminUsername);
			admin.setPassword(passwordEncoder.encode(adminPassword));
			admin.setEmail(adminEmail);
			admin.setEnabled(true);
			admin.setRole(Set.of(adminRole, userRole));
			userRepository.save(admin);
		}
	}

	private RoleEntity ensureRole(String roleName) {
		return roleRepository.findByName(roleName).orElseGet(() -> {
			RoleEntity role = new RoleEntity();
			role.setName(roleName);
			return roleRepository.save(role);
		});
	}
}
