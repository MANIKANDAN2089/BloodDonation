package com.blooddonation.app.controller;

import com.blooddonation.app.entity.DonorProfile;
import com.blooddonation.app.entity.RecipientProfile;
import com.blooddonation.app.entity.User;
import com.blooddonation.app.service.DonorProfileService;
import com.blooddonation.app.service.RecipientProfileService;
import com.blooddonation.app.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private DonorProfileService donorProfileService;
    
    @Autowired
    private RecipientProfileService recipientProfileService;
    
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegistrationRequest request) {
        try {
            // Check if email already exists
            if (userService.existsByEmail(request.getEmail())) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Email already exists"));
            }
            
            // Create user
            User user = new User(
                request.getName(),
                request.getEmail(),
                request.getPhone(),
                request.getPassword(),
                request.getRole()
            );
            
            User savedUser = userService.registerUser(user);
            
            // Create profile based on role
            if (request.getRole() == User.Role.DONOR) {
                DonorProfile donorProfile = new DonorProfile(
                    savedUser,
                    request.getBloodGroup(),
                    request.getLocation(),
                    null
                );
                donorProfileService.createDonorProfile(donorProfile);
            } else if (request.getRole() == User.Role.RECIPIENT) {
                RecipientProfile recipientProfile = new RecipientProfile(
                    savedUser,
                    request.getBloodGroup(),
                    request.getLocation(),
                    request.getRequiredDate()
                );
                recipientProfileService.createRecipientProfile(recipientProfile);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "User registered successfully");
            response.put("user", Map.of(
                "id", savedUser.getId(),
                "name", savedUser.getName(),
                "email", savedUser.getEmail(),
                "role", savedUser.getRole()
            ));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Registration failed: " + e.getMessage()));
        }
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@Valid @RequestBody LoginRequest request) {
        try {
            Optional<User> userOpt = userService.loginUser(request.getEmail(), request.getPassword());
            
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                
                Map<String, Object> response = new HashMap<>();
                response.put("message", "Login successful");
                response.put("user", Map.of(
                    "id", user.getId(),
                    "name", user.getName(),
                    "email", user.getEmail(),
                    "role", user.getRole()
                ));
                
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Invalid email or password"));
            }
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Login failed: " + e.getMessage()));
        }
    }
    
    @GetMapping("/user/{id}")
    public ResponseEntity<?> getCurrentUser(@PathVariable Long id) {
        try {
            Optional<User> userOpt = userService.findById(id);
            
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                
                Map<String, Object> response = new HashMap<>();
                response.put("id", user.getId());
                response.put("name", user.getName());
                response.put("email", user.getEmail());
                response.put("phone", user.getPhone());
                response.put("role", user.getRole());
                
                // Add profile information based on role
                if (user.getRole() == User.Role.DONOR) {
                    Optional<DonorProfile> profile = donorProfileService.findByUser(user);
                    profile.ifPresent(donorProfile -> {
                        response.put("profile", Map.of(
                            "id", donorProfile.getId(),
                            "bloodGroup", donorProfile.getBloodGroup(),
                            "location", donorProfile.getLocation(),
                            "lastDonationDate", donorProfile.getLastDonationDate()
                        ));
                    });
                } else if (user.getRole() == User.Role.RECIPIENT) {
                    Optional<RecipientProfile> profile = recipientProfileService.findByUser(user);
                    profile.ifPresent(recipientProfile -> {
                        response.put("profile", Map.of(
                            "id", recipientProfile.getId(),
                            "bloodGroup", recipientProfile.getBloodGroup(),
                            "location", recipientProfile.getLocation(),
                            "requiredDate", recipientProfile.getRequiredDate()
                        ));
                    });
                }
                
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch user: " + e.getMessage()));
        }
    }
    
    // DTO classes
    public static class RegistrationRequest {
        @Valid
        private String name;
        private String email;
        private String phone;
        private String password;
        private User.Role role;
        private DonorProfile.BloodGroup bloodGroup;
        private String location;
        private java.time.LocalDate requiredDate;
        
        // Getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        
        public User.Role getRole() { return role; }
        public void setRole(User.Role role) { this.role = role; }
        
        public DonorProfile.BloodGroup getBloodGroup() { return bloodGroup; }
        public void setBloodGroup(DonorProfile.BloodGroup bloodGroup) { this.bloodGroup = bloodGroup; }
        
        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }
        
        public java.time.LocalDate getRequiredDate() { return requiredDate; }
        public void setRequiredDate(java.time.LocalDate requiredDate) { this.requiredDate = requiredDate; }
    }
    
    public static class LoginRequest {
        private String email;
        private String password;
        
        // Getters and setters
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }
}