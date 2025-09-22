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
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/profiles")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class ProfileController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private DonorProfileService donorProfileService;
    
    @Autowired
    private RecipientProfileService recipientProfileService;
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserProfile(@PathVariable Long userId) {
        try {
            Optional<User> userOpt = userService.findById(userId);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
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
                    Map<String, Object> profileData = new HashMap<>();
                    profileData.put("id", donorProfile.getId());
                    profileData.put("bloodGroup", donorProfile.getBloodGroup());
                    profileData.put("location", donorProfile.getLocation());
                    profileData.put("lastDonationDate", donorProfile.getLastDonationDate());
                    response.put("profile", profileData);
                });
            } else if (user.getRole() == User.Role.RECIPIENT) {
                Optional<RecipientProfile> profile = recipientProfileService.findByUser(user);
                profile.ifPresent(recipientProfile -> {
                    Map<String, Object> profileData = new HashMap<>();
                    profileData.put("id", recipientProfile.getId());
                    profileData.put("bloodGroup", recipientProfile.getBloodGroup());
                    profileData.put("location", recipientProfile.getLocation());
                    profileData.put("requiredDate", recipientProfile.getRequiredDate());
                    response.put("profile", profileData);
                });
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch profile: " + e.getMessage()));
        }
    }
    
    @PutMapping("/donor/{donorId}")
    public ResponseEntity<?> updateDonorProfile(
            @PathVariable Long donorId,
            @Valid @RequestBody DonorProfileUpdateDto updateDto) {
        try {
            Optional<DonorProfile> profileOpt = donorProfileService.findById(donorId);
            
            if (profileOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            DonorProfile profile = profileOpt.get();
            
            // Update profile fields
            if (updateDto.getLocation() != null) {
                profile.setLocation(updateDto.getLocation());
            }
            if (updateDto.getLastDonationDate() != null) {
                profile.setLastDonationDate(updateDto.getLastDonationDate());
            }
            
            // Update user fields
            User user = profile.getUser();
            if (updateDto.getName() != null) {
                user.setName(updateDto.getName());
            }
            if (updateDto.getPhone() != null) {
                user.setPhone(updateDto.getPhone());
            }
            
            userService.updateUser(user.getId(), user);
            DonorProfile updatedProfile = donorProfileService.updateDonorProfile(profile.getId(), profile);
            
            return ResponseEntity.ok(Map.of(
                "message", "Profile updated successfully",
                "profile", updatedProfile
            ));
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to update profile: " + e.getMessage()));
        }
    }
    
    @PutMapping("/recipient/{recipientId}")
    public ResponseEntity<?> updateRecipientProfile(
            @PathVariable Long recipientId,
            @Valid @RequestBody RecipientProfileUpdateDto updateDto) {
        try {
            Optional<RecipientProfile> profileOpt = recipientProfileService.findById(recipientId);
            
            if (profileOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            RecipientProfile profile = profileOpt.get();
            
            // Update profile fields
            if (updateDto.getLocation() != null) {
                profile.setLocation(updateDto.getLocation());
            }
            if (updateDto.getRequiredDate() != null) {
                profile.setRequiredDate(updateDto.getRequiredDate());
            }
            
            // Update user fields
            User user = profile.getUser();
            if (updateDto.getName() != null) {
                user.setName(updateDto.getName());
            }
            if (updateDto.getPhone() != null) {
                user.setPhone(updateDto.getPhone());
            }
            
            userService.updateUser(user.getId(), user);
            RecipientProfile updatedProfile = recipientProfileService.updateRecipientProfile(profile.getId(), profile);
            
            return ResponseEntity.ok(Map.of(
                "message", "Profile updated successfully",
                "profile", updatedProfile
            ));
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to update profile: " + e.getMessage()));
        }
    }
    
    @GetMapping("/donors")
    public ResponseEntity<?> getAllDonors() {
        try {
            List<DonorProfile> donors = donorProfileService.findAll();
            return ResponseEntity.ok(donors);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch donors: " + e.getMessage()));
        }
    }
    
    @GetMapping("/recipients")
    public ResponseEntity<?> getAllRecipients() {
        try {
            List<RecipientProfile> recipients = recipientProfileService.findAll();
            return ResponseEntity.ok(recipients);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch recipients: " + e.getMessage()));
        }
    }
    
    // DTO classes
    public static class DonorProfileUpdateDto {
        private String name;
        private String phone;
        private String location;
        private java.time.LocalDate lastDonationDate;
        
        // Getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        
        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }
        
        public java.time.LocalDate getLastDonationDate() { return lastDonationDate; }
        public void setLastDonationDate(java.time.LocalDate lastDonationDate) { 
            this.lastDonationDate = lastDonationDate; 
        }
    }
    
    public static class RecipientProfileUpdateDto {
        private String name;
        private String phone;
        private String location;
        private java.time.LocalDate requiredDate;
        
        // Getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        
        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }
        
        public java.time.LocalDate getRequiredDate() { return requiredDate; }
        public void setRequiredDate(java.time.LocalDate requiredDate) { 
            this.requiredDate = requiredDate; 
        }
    }
}