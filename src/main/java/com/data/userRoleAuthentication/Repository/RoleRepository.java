package com.data.userRoleAuthentication.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.data.userRoleAuthentication.Entity.RoleEntity;

@Repository
public interface RoleRepository extends JpaRepository<RoleEntity, Integer> {

	Optional<RoleEntity> findByName(String name);

	boolean existsByName(String name);

	void deleteByName(String name);
}
