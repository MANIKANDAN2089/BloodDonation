package com.blooddonation.app.controller;

import com.blooddonation.app.entity.DonationRequest;
import com.blooddonation.app.entity.DonorProfile;
import com.blooddonation.app.entity.RecipientProfile;
import com.blooddonation.app.service.DonationRequestService;
import com.blooddonation.app.service.DonorProfileService;
import com.blooddonation.app.service.RecipientProfileService;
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
@RequestMapping("/api/donation-requests")
@CrossOrigin(origins = "http://localhost:3000")
public class DonationRequestController {
    
    @Autowired
    private DonationRequestService donationRequestService;
    
    @Autowired
    private DonorProfileService donorProfileService;
    
    @Autowired
    private RecipientProfileService recipientProfileService;
    
    @PostMapping
    public ResponseEntity<?> createDonationRequest(@Valid @RequestBody DonationRequestDto requestDto) {
        try {
            Optional<DonorProfile> donor = donorProfileService.findById(requestDto.getDonorId());
            Optional<RecipientProfile> recipient = recipientProfileService.findById(requestDto.getRecipientId());
            
            if (donor.isEmpty() || recipient.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Donor or recipient not found"));
            }
            
            DonationRequest donationRequest = new DonationRequest(
                donor.get(),
                recipient.get(),
                requestDto.getNotes()
            );
            
            DonationRequest savedRequest = donationRequestService.createDonationRequest(donationRequest);
            
            return ResponseEntity.ok(Map.of(
                "message", "Donation request created successfully",
                "requestId", savedRequest.getId()
            ));
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to create donation request: " + e.getMessage()));
        }
    }
    
    @GetMapping
    public ResponseEntity<?> getAllDonationRequests() {
        try {
            List<DonationRequest> requests = donationRequestService.findAll();
            return ResponseEntity.ok(requests);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch donation requests: " + e.getMessage()));
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getDonationRequestById(@PathVariable Long id) {
        try {
            Optional<DonationRequest> request = donationRequestService.findById(id);
            if (request.isPresent()) {
                return ResponseEntity.ok(request.get());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch donation request: " + e.getMessage()));
        }
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getDonationRequestsByUserId(@PathVariable Long userId) {
        try {
            List<DonationRequest> requests = donationRequestService.findByUserId(userId);
            return ResponseEntity.ok(requests);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch donation requests: " + e.getMessage()));
        }
    }
    
    @GetMapping("/donor/{donorId}")
    public ResponseEntity<?> getDonationRequestsByDonor(@PathVariable Long donorId) {
        try {
            Optional<DonorProfile> donor = donorProfileService.findById(donorId);
            if (donor.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            List<DonationRequest> requests = donationRequestService.findByDonor(donor.get());
            return ResponseEntity.ok(requests);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch donation requests: " + e.getMessage()));
        }
    }
    
    @GetMapping("/recipient/{recipientId}")
    public ResponseEntity<?> getDonationRequestsByRecipient(@PathVariable Long recipientId) {
        try {
            Optional<RecipientProfile> recipient = recipientProfileService.findById(recipientId);
            if (recipient.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            List<DonationRequest> requests = donationRequestService.findByRecipient(recipient.get());
            return ResponseEntity.ok(requests);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch donation requests: " + e.getMessage()));
        }
    }
    
    @GetMapping("/donor/{donorId}/status/{status}")
    public ResponseEntity<?> getDonationRequestsByDonorAndStatus(
            @PathVariable Long donorId, 
            @PathVariable DonationRequest.Status status) {
        try {
            List<DonationRequest> requests = donationRequestService.findByDonorIdAndStatus(donorId, status);
            return ResponseEntity.ok(requests);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch donation requests: " + e.getMessage()));
        }
    }
    
    @GetMapping("/pending")
    public ResponseEntity<?> getPendingDonationRequests() {
        try {
            List<DonationRequest> requests = donationRequestService.findPendingRequests();
            return ResponseEntity.ok(requests);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch pending requests: " + e.getMessage()));
        }
    }
    
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateDonationRequestStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateDto statusUpdate) {
        try {
            DonationRequest updatedRequest = donationRequestService.updateRequestStatus(
                id, 
                statusUpdate.getStatus(), 
                statusUpdate.getNotes()
            );
            
            return ResponseEntity.ok(Map.of(
                "message", "Request status updated successfully",
                "request", updatedRequest
            ));
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to update request status: " + e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDonationRequest(@PathVariable Long id) {
        try {
            donationRequestService.deleteDonationRequest(id);
            return ResponseEntity.ok(Map.of("message", "Donation request deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to delete donation request: " + e.getMessage()));
        }
    }
    
    // DTO classes
    public static class DonationRequestDto {
        private Long donorId;
        private Long recipientId;
        private String notes;
        
        // Getters and setters
        public Long getDonorId() { return donorId; }
        public void setDonorId(Long donorId) { this.donorId = donorId; }
        
        public Long getRecipientId() { return recipientId; }
        public void setRecipientId(Long recipientId) { this.recipientId = recipientId; }
        
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }
    
    public static class StatusUpdateDto {
        private DonationRequest.Status status;
        private String notes;
        
        // Getters and setters
        public DonationRequest.Status getStatus() { return status; }
        public void setStatus(DonationRequest.Status status) { this.status = status; }
        
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }
}