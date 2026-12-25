package com.data.userRoleAuthentication.Controller;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.data.userRoleAuthentication.Entity.UserEntity;
import com.data.userRoleAuthentication.Service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/users")
public class UserAuthenticationController {

	private final UserService service1;

	public UserAuthenticationController(UserService service1) {
		this.service1 = service1;
	}

	@PostMapping("/createlogincredentials")
	public String createLoginCredentials(@Valid @RequestBody UserEntity user) {
		return service1.createLoginCredentials(user);
	}

	@GetMapping("/getalllogincredentials")
	public List<UserEntity> getAllLoginCredentials() {
		return service1.getAllLoginCredentials();
	}

	@GetMapping("/getlogincredentialsbyid/{id}")
	public UserEntity getLoginCredentialsById(@PathVariable int id) {
		return service1.getLoginCredentialsById(id);
	}

	@GetMapping("/getlogincredentialsbyname/{username}")
	public Optional<UserEntity> getLoginCredentialsByName(@PathVariable String username) {
		return service1.getLoginCredentialsByName(username);
	}

	@GetMapping("/getuserinfo/{page}/{size}")
	public Page<UserEntity> getUserInfo(@PathVariable int page, @PathVariable int size) {
		return service1.getUserInfo(page, size);
	}

	@GetMapping("/sortinfobyid")
	public List<UserEntity> sortInfoById() {
		return service1.sortInfoById();
	}

	@GetMapping("/sortinfobyusername")
	public List<UserEntity> sortInfoByUserName() {
		return service1.sortInfoByUserName();
	}

	@PutMapping("/updatebyid/{id}")
	public String updateById(@PathVariable int id, @Valid @RequestBody UserEntity user) {
		return service1.updateById(id, user);
	}

	@PutMapping("/updatebyusername/{username}")
	public String updateByUserName(@PathVariable String username, @Valid @RequestBody UserEntity user) {
		return service1.updateByUserName(username, user);
	}

	@DeleteMapping("/deletealllogininfo")
	public String deleteAllLoginInfo() {
		return service1.deleteAllLoginInfo();
	}

	@DeleteMapping("/deletelogininfobyid/{id}")
	public String deleteLoginInfoById(@PathVariable int id) {
		return service1.deleteLoginInfoById(id);
	}

	@DeleteMapping("/deletelogininfobyusername/{username}")
	public String deleteLoginInfoByUserName(@PathVariable String username) {
		return service1.deleteLoginInfoByUserName(username);
	}

	@PostMapping("/{userId}/user/{roleId}")
	public String assignRoleToUser(@PathVariable int userId, @PathVariable int roleId) {
		return service1.assignRoleToUser(userId, roleId);
	}

	@DeleteMapping("/{userId}/user/{roleId}")
	public String removeRoleFromUser(@PathVariable int userId, @PathVariable int roleId) {
		return service1.removeRoleFromUser(userId, roleId);
	}
}
