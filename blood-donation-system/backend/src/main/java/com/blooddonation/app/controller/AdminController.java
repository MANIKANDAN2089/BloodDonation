package com.blooddonation.app.controller;

import com.blooddonation.app.entity.DonationRequest;
import com.blooddonation.app.entity.User;
import com.blooddonation.app.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class AdminController {
    
    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private DonationRequestService donationRequestService;
    
    @Autowired
    private DonorProfileService donorProfileService;
    
    @Autowired
    private RecipientProfileService recipientProfileService;
    
    // User Management
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.findAll());
    }
    
    @GetMapping("/users/role/{role}")
    public ResponseEntity<List<User>> getUsersByRole(@PathVariable User.Role role) {
        return ResponseEntity.ok(userService.findByRole(role));
    }
    
    @DeleteMapping("/users/{id}")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok(Map.of("message", "User deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
    
    // Get all users with their profiles
    @GetMapping("/users-with-profiles")
    public ResponseEntity<List<Map<String, Object>>> getAllUsersWithProfiles() {
        try {
            List<User> users = userService.findAll();
            List<Map<String, Object>> usersWithProfiles = users.stream().map(user -> {
                Map<String, Object> userMap = new HashMap<>();
                userMap.put("user", user);
                
                // Add profile information based on role
                if (user.getRole() == User.Role.DONOR) {
                    donorProfileService.findByUser(user).ifPresent(profile -> userMap.put("profile", profile));
                } else if (user.getRole() == User.Role.RECIPIENT) {
                    recipientProfileService.findByUser(user).ifPresent(profile -> userMap.put("profile", profile));
                }
                
                return userMap;
            }).collect(Collectors.toList());
            
            return ResponseEntity.ok(usersWithProfiles);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }
    
    // Donation Request Management
    @GetMapping("/donation-requests")
    public ResponseEntity<List<DonationRequest>> getAllDonationRequests() {
        return ResponseEntity.ok(donationRequestService.findAll());
    }
    
    @PutMapping("/donation-requests/{id}/status")
    public ResponseEntity<Map<String, Object>> updateRequestStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            logger.info("Updating request status for ID: {}, request: {}", id, request);
            
            String statusStr = request.get("status");
            if (statusStr == null || statusStr.trim().isEmpty()) {
                logger.warn("Status is required for request ID: {}", id);
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "Status is required"));
            }
            
            DonationRequest.Status status;
            try {
                status = DonationRequest.Status.valueOf(statusStr.toUpperCase());
                logger.info("Parsed status: {}", status);
            } catch (IllegalArgumentException e) {
                logger.warn("Invalid status value: {} for request ID: {}", statusStr, id);
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid status value: " + statusStr));
            }
            
            String notes = request.get("notes");
            logger.info("Notes: {}", notes);
            
            DonationRequest updated = donationRequestService.updateRequestStatus(id, status, notes);
            logger.info("Successfully updated request ID: {} to status: {}", id, status);
            return ResponseEntity.ok(Map.of("message", "Status updated", "request", updated));
        } catch (Exception e) {
            logger.error("Error updating request status for ID: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}