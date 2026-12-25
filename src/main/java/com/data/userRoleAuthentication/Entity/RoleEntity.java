package com.data.userRoleAuthentication.Entity;

import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "roles")
public class RoleEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;

	@NotBlank(message = "Role name must not be blank")
	@Column(nullable = false, unique = true)
	private String name;

	@JsonIgnore
	@ManyToMany(mappedBy = "role")
	private Set<UserEntity> user = new HashSet<>();

	@JsonCreator
	public RoleEntity() {
	}

	public RoleEntity(int id, String name, Set<UserEntity> user) {
		this.id = id;
		this.name = name;
		this.user = user != null ? user : new HashSet<>();
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Set<UserEntity> getUser() {
		return user;
	}

	public void setUser(Set<UserEntity> user) {
		this.user = user != null ? user : new HashSet<>();
	}
}
