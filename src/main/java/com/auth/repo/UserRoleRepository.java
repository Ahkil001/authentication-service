package com.auth.repo;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.auth.entity.UserRole;
import com.auth.entity.Users;

public interface UserRoleRepository extends JpaRepository<UserRole, UUID> {

	List<UserRole> findByUser(Users user);

	void deleteByUser(Users user);

}