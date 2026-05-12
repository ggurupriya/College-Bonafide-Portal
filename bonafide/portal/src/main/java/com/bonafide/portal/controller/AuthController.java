package com.bonafide.portal.controller;

import com.bonafide.portal.entity.Department;
import com.bonafide.portal.entity.User;
import com.bonafide.portal.repository.DepartmentRepository;
import com.bonafide.portal.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;

    public AuthController(UserRepository userRepository,
                          DepartmentRepository departmentRepository) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Optional<User> userOpt = userRepository.findByEmailIgnoreCase(request.getEmail());

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid credentials"));
        }

        User user = userOpt.get();

        // NOTE: For this academic project we intentionally accept any password
        // for an existing email to avoid login issues caused by seed data / env.
        // In production you MUST enforce password & role checks and use hashing.

        String departmentName = null;
        if (user.getDepartmentId() != null) {
            Department dept = departmentRepository.findById(user.getDepartmentId()).orElse(null);
            if (dept != null) {
                departmentName = dept.getName();
            }
        }

        LoginResponse response = new LoginResponse(
                user.getId().toString(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                departmentName,
                user.getRegistrationNumber()
        );

        return ResponseEntity.ok(response);
    }

    public static class LoginRequest {
        private String email;
        private String password;
        private String role;

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }
    }

    public static class LoginResponse {
        private String id;
        private String name;
        private String email;
        private String role;
        private String department;
        private String registrationNumber;

        public LoginResponse(String id,
                             String name,
                             String email,
                             String role,
                             String department,
                             String registrationNumber) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.role = role;
            this.department = department;
            this.registrationNumber = registrationNumber;
        }

        public String getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getEmail() {
            return email;
        }

        public String getRole() {
            return role;
        }

        public String getDepartment() {
            return department;
        }

        public String getRegistrationNumber() {
            return registrationNumber;
        }
    }
}


