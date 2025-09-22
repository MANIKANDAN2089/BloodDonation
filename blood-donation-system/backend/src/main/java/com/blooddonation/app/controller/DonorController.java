package com.blooddonation.app.controller;

import com.blooddonation.app.entity.DonorProfile;
import com.blooddonation.app.entity.User;
import com.blooddonation.app.service.DonorProfileService;
import com.blooddonation.app.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/donors")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class DonorController {
    
    @Autowired
    private DonorProfileService donorProfileService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping
    public ResponseEntity<?> getAllDonors() {
        try {
            List<DonorProfile> donors = donorProfileService.findAll();
            return ResponseEntity.ok(donors);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch donors: " + e.getMessage()));
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getDonorById(@PathVariable Long id) {
        try {
            Optional<DonorProfile> donor = donorProfileService.findById(id);
            if (donor.isPresent()) {
                return ResponseEntity.ok(donor.get());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch donor: " + e.getMessage()));
        }
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getDonorByUserId(@PathVariable Long userId) {
        try {
            Optional<DonorProfile> donor = donorProfileService.findByUserId(userId);
            if (donor.isPresent()) {
                return ResponseEntity.ok(donor.get());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch donor: " + e.getMessage()));
        }
    }
    
    @GetMapping("/blood-group/{bloodGroup}")
    public ResponseEntity<?> getDonorsByBloodGroup(@PathVariable DonorProfile.BloodGroup bloodGroup) {
        try {
            List<DonorProfile> donors = donorProfileService.findByBloodGroup(bloodGroup);
            return ResponseEntity.ok(donors);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch donors by blood group: " + e.getMessage()));
        }
    }
    
    @GetMapping("/location/{location}")
    public ResponseEntity<?> getDonorsByLocation(@PathVariable String location) {
        try {
            List<DonorProfile> donors = donorProfileService.findByLocation(location);
            return ResponseEntity.ok(donors);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch donors by location: " + e.getMessage()));
        }
    }
    
    @GetMapping("/eligible")
    public ResponseEntity<?> getEligibleDonors() {
        try {
            List<DonorProfile> donors = donorProfileService.findEligibleDonors();
            return ResponseEntity.ok(donors);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch eligible donors: " + e.getMessage()));
        }
    }
    
    @GetMapping("/compatible")
    public ResponseEntity<?> getCompatibleDonors(
            @RequestParam DonorProfile.BloodGroup bloodGroup,
            @RequestParam(required = false) String location) {
        try {
            List<DonorProfile> donors = donorProfileService.findCompatibleDonors(bloodGroup, location);
            return ResponseEntity.ok(donors);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch compatible donors: " + e.getMessage()));
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createDonorProfile(@Valid @RequestBody DonorProfileDto donorDto) {
        try {
            Optional<User> user = userService.findById(donorDto.getUserId());
            if (user.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "User not found"));
            }
            
            DonorProfile donorProfile = new DonorProfile(
                user.get(),
                donorDto.getBloodGroup(),
                donorDto.getLocation(),
                donorDto.getLastDonationDate()
            );
            
            DonorProfile savedProfile = donorProfileService.createDonorProfile(donorProfile);
            
            return ResponseEntity.ok(Map.of(
                "message", "Donor profile created successfully",
                "donorId", savedProfile.getId()
            ));
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to create donor profile: " + e.getMessage()));
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateDonorProfile(
            @PathVariable Long id,
            @Valid @RequestBody DonorProfileDto donorDto) {
        try {
            DonorProfile donorProfile = new DonorProfile();
            donorProfile.setBloodGroup(donorDto.getBloodGroup());
            donorProfile.setLocation(donorDto.getLocation());
            donorProfile.setLastDonationDate(donorDto.getLastDonationDate());
            
            DonorProfile updatedProfile = donorProfileService.updateDonorProfile(id, donorProfile);
            
            return ResponseEntity.ok(Map.of(
                "message", "Donor profile updated successfully",
                "donor", updatedProfile
            ));
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to update donor profile: " + e.getMessage()));
        }
    }
    
    @PutMapping("/{id}/last-donation")
    public ResponseEntity<?> updateLastDonationDate(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            LocalDate donationDate = LocalDate.parse(request.get("donationDate"));
            donorProfileService.updateLastDonationDate(id, donationDate);
            
            return ResponseEntity.ok(Map.of("message", "Last donation date updated successfully"));
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to update last donation date: " + e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDonorProfile(@PathVariable Long id) {
        try {
            donorProfileService.deleteDonorProfile(id);
            return ResponseEntity.ok(Map.of("message", "Donor profile deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to delete donor profile: " + e.getMessage()));
        }
    }
    
    @GetMapping("/{id}/eligibility")
    public ResponseEntity<?> checkDonorEligibility(@PathVariable Long id) {
        try {
            Optional<DonorProfile> donor = donorProfileService.findById(id);
            if (donor.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            boolean isEligible = donorProfileService.isDonorEligible(donor.get());
            
            return ResponseEntity.ok(Map.of(
                "eligible", isEligible,
                "lastDonationDate", donor.get().getLastDonationDate()
            ));
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to check donor eligibility: " + e.getMessage()));
        }
    }
    
    // DTO class
    public static class DonorProfileDto {
        private Long userId;
        private DonorProfile.BloodGroup bloodGroup;
        private String location;
        private LocalDate lastDonationDate;
        
        // Getters and setters
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        
        public DonorProfile.BloodGroup getBloodGroup() { return bloodGroup; }
        public void setBloodGroup(DonorProfile.BloodGroup bloodGroup) { this.bloodGroup = bloodGroup; }
        
        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }
        
        public LocalDate getLastDonationDate() { return lastDonationDate; }
        public void setLastDonationDate(LocalDate lastDonationDate) { this.lastDonationDate = lastDonationDate; }
    }
}