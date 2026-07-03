package com.auth.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RoleTestController {

	@GetMapping("/api/admin/dashboard")
	@PreAuthorize("hasRole('ADMIN')")
	public String adminDashboard() {
		return "Welcome Admin";
	}

	@GetMapping("/api/employee/dashboard")
	@PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
	public String employeeDashboard() {
		return "Welcome Employee";
	}
}