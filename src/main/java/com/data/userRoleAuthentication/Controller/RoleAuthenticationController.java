package com.data.userRoleAuthentication.Controller;

import java.util.List;
import java.util.Optional;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.data.userRoleAuthentication.Entity.RoleEntity;
import com.data.userRoleAuthentication.Service.RoleService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/roles")
public class RoleAuthenticationController {

	private final RoleService service2;

	public RoleAuthenticationController(RoleService service2) {
		this.service2 = service2;
	}

	@PostMapping("/createroleinfo")
	public String createRoleInfo(@Valid @RequestBody RoleEntity roleEnt) {
		return service2.createRoleInfo(roleEnt);
	}

	@GetMapping("/getallroleinfo")
	public List<RoleEntity> getAllRoleInfo() {
		return service2.getAllRoleInfo();
	}

	@GetMapping("/getroleinfobyid/{id}")
	public RoleEntity getRoleInfoById(@PathVariable int id) {
		return service2.getRoleInfoById(id);
	}

	@GetMapping("/getroleinfobyname/{name}")
	public Optional<RoleEntity> getRoleInfoByName(@PathVariable String name) {
		return service2.getRoleInfoByName(name);
	}

	@PutMapping("/updateinfobyid/{id}")
	public String updateInfoById(@PathVariable int id, @Valid @RequestBody RoleEntity roleEnt) {
		return service2.updateInfoById(id, roleEnt);
	}

	@PutMapping("/updateinfobyname/{name}")
	public String updateInfoByName(@PathVariable String name, @Valid @RequestBody RoleEntity roleEnt) {
		return service2.updateInfoByName(name, roleEnt);
	}

	@DeleteMapping("/deleteallroleinfo")
	public String deleteAllRoleInfo() {
		return service2.deleteAllRoleInfo();
	}

	@DeleteMapping("/deleteroleinfobyid/{id}")
	public String deleteRoleInfoById(@PathVariable int id) {
		return service2.deleteRoleInfoById(id);
	}

	@DeleteMapping("/deleteinfobyname/{name}")
	public String deleteInfoByName(@PathVariable String name) {
		return service2.deleteInfoByName(name);
	}
}
