package com.data.userRoleAuthentication;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.data.userRoleAuthentication.Entity.RoleEntity;
import com.data.userRoleAuthentication.Entity.UserEntity;
import com.data.userRoleAuthentication.Repository.RoleRepository;
import com.data.userRoleAuthentication.Repository.UserRepository;

import jakarta.servlet.Filter;

@SpringBootTest
class UserRoleAuthenticationApplicationTests {

	@Autowired
	private WebApplicationContext webApplicationContext;

	@Autowired
	private Filter springSecurityFilterChain;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private RoleRepository roleRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
				.addFilters(springSecurityFilterChain)
				.build();

		userRepository.deleteAll();
		roleRepository.deleteAll();

		RoleEntity userRole = new RoleEntity();
		userRole.setName("USER");
		userRole = roleRepository.save(userRole);

		RoleEntity adminRole = new RoleEntity();
		adminRole.setName("ADMIN");
		adminRole = roleRepository.save(adminRole);

		UserEntity admin = new UserEntity();
		admin.setUsername("admin");
		admin.setPassword(passwordEncoder.encode("admin123"));
		admin.setEmail("admin@example.com");
		admin.setEnabled(true);
		admin.setRole(Set.of(adminRole, userRole));
		userRepository.save(admin);
	}

	private String basicAuth(String username, String password) {
		String token = Base64.getEncoder().encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8));
		return "Basic " + token;
	}

	@Test
	void contextLoads() {
	}

	@Test
	void registerLoginAndRoleBasedAccessFlowWorks() throws Exception {
		// Register new user (public endpoint)
		mockMvc.perform(post("/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "username": "alice",
						  "password": "secret123",
						  "email": "alice@example.com"
						}
						"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.username").value("alice"))
				.andExpect(jsonPath("$.email").value("alice@example.com"))
				.andExpect(jsonPath("$.roles", hasItem("USER")))
				.andExpect(content().string(not(containsString("secret123"))));

		// Duplicate registration returns 409 Conflict
		mockMvc.perform(post("/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "username": "alice",
						  "password": "secret123",
						  "email": "alice2@example.com"
						}
						"""))
				.andExpect(status().isConflict());

		// Login with valid credentials
		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "username": "alice",
						  "password": "secret123"
						}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value("alice"))
				.andExpect(jsonPath("$.roles", hasItem("ROLE_USER")));

		// Login with invalid credentials returns 401
		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "username": "alice",
						  "password": "wrongpassword"
						}
						"""))
				.andExpect(status().isUnauthorized());

		// Unauthenticated access to /user/profile fails with 401
		mockMvc.perform(get("/user/profile"))
				.andExpect(status().isUnauthorized());

		// USER can access /user/profile
		mockMvc.perform(get("/user/profile")
				.header("Authorization", basicAuth("alice", "secret123")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value("alice"));

		// USER is forbidden from /admin/dashboard
		mockMvc.perform(get("/admin/dashboard")
				.header("Authorization", basicAuth("alice", "secret123")))
				.andExpect(status().isForbidden());

		// ADMIN can access /admin/dashboard
		mockMvc.perform(get("/admin/dashboard")
				.header("Authorization", basicAuth("admin", "admin123")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.admin").value("admin"))
				.andExpect(jsonPath("$.totalUsers").value(2));
	}

	@Test
	void userAndRoleCrudAndRoleAssignmentWorkWithoutErrors() throws Exception {
		String adminAuth = basicAuth("admin", "admin123");

		// Create role
		mockMvc.perform(post("/roles/createroleinfo")
				.header("Authorization", adminAuth)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "name": "MANAGER" }
						"""))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("CREATED")));

		// Update role by name (previously broken)
		mockMvc.perform(put("/roles/updateinfobyname/MANAGER")
				.header("Authorization", adminAuth)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{ "name": "SUPERVISOR" }
						"""))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("UPDATED BY ROLE NAME")));

		// Create user via /users/createlogincredentials
		mockMvc.perform(post("/users/createlogincredentials")
				.header("Authorization", adminAuth)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "username": "bob",
						  "password": "bobpass",
						  "email": "bob@example.com"
						}
						"""))
				.andExpect(status().isOk());

		UserEntity bob = userRepository.findByUsername("bob").orElseThrow();
		RoleEntity supervisor = roleRepository.findByName("SUPERVISOR").orElseThrow();

		// Assign role to user
		mockMvc.perform(post("/users/" + bob.getId() + "/user/" + supervisor.getId())
				.header("Authorization", adminAuth))
				.andExpect(status().isOk());

		// Remove role from user
		mockMvc.perform(delete("/users/" + bob.getId() + "/user/" + supervisor.getId())
				.header("Authorization", adminAuth))
				.andExpect(status().isOk());

		// Delete role by name (requires @Transactional)
		mockMvc.perform(delete("/roles/deleteinfobyname/SUPERVISOR")
				.header("Authorization", adminAuth))
				.andExpect(status().isOk());

		// Delete user by username (requires @Transactional)
		mockMvc.perform(delete("/users/deletelogininfobyusername/bob")
				.header("Authorization", adminAuth))
				.andExpect(status().isOk());

		// Fetching deleted user by id returns 404
		mockMvc.perform(get("/users/getlogincredentialsbyid/" + bob.getId())
				.header("Authorization", adminAuth))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void changePasswordAndAdminEnableDisableWork() throws Exception {
		// Register carol
		mockMvc.perform(post("/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "username": "carol",
						  "password": "oldpass123",
						  "email": "carol@example.com"
						}
						"""))
				.andExpect(status().isCreated());

		// Change password
		mockMvc.perform(put("/user/change-password")
				.header("Authorization", basicAuth("carol", "oldpass123"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "currentPassword": "oldpass123",
						  "newPassword": "newpass456"
						}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.message").value("PASSWORD UPDATED SUCCESSFULLY"));

		// Verify /auth/me works with new password
		mockMvc.perform(get("/auth/me")
				.header("Authorization", basicAuth("carol", "newpass456")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value("carol"));

		// Admin disables carol
		UserEntity carol = userRepository.findByUsername("carol").orElseThrow();
		mockMvc.perform(put("/admin/users/" + carol.getId() + "/status?enabled=false")
				.header("Authorization", basicAuth("admin", "admin123")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.enabled").value(false));

		// Disabled user cannot authenticate
		mockMvc.perform(get("/user/profile")
				.header("Authorization", basicAuth("carol", "newpass456")))
				.andExpect(status().isUnauthorized());
	}
}
