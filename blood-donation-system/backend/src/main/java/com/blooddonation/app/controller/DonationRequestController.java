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
import org.springframework.validation.BindingResult;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/donation-requests")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class DonationRequestController {
    
    private static final Logger logger = LoggerFactory.getLogger(DonationRequestController.class);
    
    @Autowired
    private DonationRequestService donationRequestService;
    
    @Autowired
    private DonorProfileService donorProfileService;
    
    @Autowired
    private RecipientProfileService recipientProfileService;
    
    @PostMapping
    public ResponseEntity<?> createDonationRequest(@Valid @RequestBody DonationRequestDto requestDto, BindingResult bindingResult) {
        logger.info("Creating donation request with data: {}", requestDto);
        
        try {
            // Check for validation errors
            if (bindingResult.hasErrors()) {
                logger.error("Validation errors: {}", bindingResult.getAllErrors());
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Validation failed", "details", bindingResult.getAllErrors()));
            }
            
            // Validate input data
            if (requestDto == null) {
                logger.error("Request DTO is null");
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Request data is required"));
            }
            
            // IMPORTANT: Recipients create requests WITHOUT donors - donors are assigned later
            logger.debug("Request DTO: recipientId={}, userId={}, notes={}", 
                        requestDto.getRecipientId(), requestDto.getUserId(), requestDto.getNotes());
            
            // For backward compatibility, support both recipientId and userId
            RecipientProfile recipient = null;
            
            if (requestDto.getRecipientId() != null) {
                // Direct recipient profile ID provided
                logger.debug("Looking up recipient by ID: {}", requestDto.getRecipientId());
                Optional<RecipientProfile> recipientOpt = recipientProfileService.findById(requestDto.getRecipientId());
                if (recipientOpt.isEmpty()) {
                    logger.error("Recipient profile not found with ID: {}", requestDto.getRecipientId());
                    return ResponseEntity.badRequest()
                            .body(Map.of("error", "Recipient profile not found with ID: " + requestDto.getRecipientId()));
                }
                recipient = recipientOpt.get();
                logger.debug("Found recipient profile: {}", recipient.getId());
            } else if (requestDto.getUserId() != null) {
                // User ID provided, find recipient profile
                logger.debug("Looking up recipient by user ID: {}", requestDto.getUserId());
                Optional<RecipientProfile> recipientOpt = recipientProfileService.findByUserId(requestDto.getUserId());
                if (recipientOpt.isPresent()) {
                    recipient = recipientOpt.get();
                    logger.debug("Found recipient profile by user ID: {}", recipient.getId());
                } else {
                    logger.error("Recipient profile not found for user ID: {}", requestDto.getUserId());
                    return ResponseEntity.badRequest()
                            .body(Map.of("error", "Recipient profile not found. Please complete your profile first."));
                }
            } else {
                logger.error("Neither recipientId nor userId provided in request");
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Either recipientId or userId must be provided"));
            }
            
            // Validate recipient profile completeness
            if (recipient.getUser() == null) {
                logger.error("Recipient profile has no associated user: {}", recipient.getId());
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Invalid recipient profile - no associated user"));
            }
            
            if (recipient.getBloodGroup() == null) {
                logger.error("Recipient profile has no blood group: {}", recipient.getId());
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Recipient profile incomplete - blood group is required"));
            }
            
            if (recipient.getLocation() == null || recipient.getLocation().trim().isEmpty()) {
                logger.error("Recipient profile has no location: {}", recipient.getId());
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Recipient profile incomplete - location is required"));
            }
            
            // Create request WITHOUT donor initially - this is correct business logic
            logger.debug("Creating donation request for recipient: {}", recipient.getId());
            DonationRequest donationRequest = new DonationRequest(
                recipient,
                requestDto.getNotes()
            );
            
            // Explicitly ensure donor is null for recipient-created requests
            donationRequest.setDonor(null);
            logger.debug("Donation request created with donor=null, recipient={}, status={}", 
                        donationRequest.getRecipient().getId(), donationRequest.getStatus());
            
            DonationRequest savedRequest = donationRequestService.createDonationRequestByRecipient(donationRequest);
            logger.info("Donation request created successfully with ID: {}", savedRequest.getId());
            
            // Return the saved request with all information
            return ResponseEntity.ok(Map.of(
                "message", "Donation request created successfully",
                "requestId", savedRequest.getId(),
                "request", savedRequest
            ));
            
        } catch (IllegalArgumentException e) {
            logger.error("Validation error creating donation request: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of(
                        "error", "Validation Error",
                        "message", e.getMessage(),
                        "timestamp", System.currentTimeMillis()
                    ));
        } catch (RuntimeException e) {
            logger.error("Runtime error creating donation request", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                        "error", "Business Logic Error",
                        "message", e.getMessage(),
                        "details", e.getClass().getSimpleName(),
                        "timestamp", System.currentTimeMillis()
                    ));
        } catch (Exception e) {
            logger.error("Error creating donation request", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                        "error", "Failed to create donation request: " + e.getMessage(),
                        "details", e.getClass().getSimpleName(),
                        "timestamp", System.currentTimeMillis()
                    ));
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
            // For user-specific requests, we need to determine the user's role
            // For now, we'll return requests where the user is the recipient
            // Donors should use the /available endpoint instead
            List<DonationRequest> requests = donationRequestService.findByRecipientUserId(userId);
            return ResponseEntity.ok(requests);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch donation requests: " + e.getMessage()));
        }
    }
    
    @GetMapping("/user/{userId}/donor")
    public ResponseEntity<?> getDonationRequestsByDonorUserId(@PathVariable Long userId) {
        try {
            List<DonationRequest> requests = donationRequestService.findByDonorUserId(userId);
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
    
    @GetMapping("/available")
    public ResponseEntity<?> getAvailableRequestsForDonors() {
        try {
            List<DonationRequest> requests = donationRequestService.findAvailableRequestsForDonors();
            return ResponseEntity.ok(requests);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch available requests: " + e.getMessage()));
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
    
    @PutMapping("/{id}/accept")
    public ResponseEntity<?> acceptDonationRequest(
            @PathVariable Long id,
            @Valid @RequestBody DonorAcceptanceDto acceptanceDto) {
        try {
            Optional<DonorProfile> donor = donorProfileService.findById(acceptanceDto.getDonorProfileId());
            
            if (donor.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Donor profile not found"));
            }
            
            DonationRequest updatedRequest = donationRequestService.acceptRequestByDonor(
                id, 
                donor.get(),
                acceptanceDto.getNotes()
            );
            
            return ResponseEntity.ok(Map.of(
                "message", "Request accepted successfully",
                "request", updatedRequest
            ));
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to accept request: " + e.getMessage()));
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
        private Long recipientId; // Recipient profile ID
        private Long userId; // User ID for backward compatibility
        
        @jakarta.validation.constraints.Size(max = 500, message = "Notes cannot exceed 500 characters")
        private String notes;
        
        // Default constructor
        public DonationRequestDto() {}
        
        // Constructor for easier testing
        public DonationRequestDto(Long recipientId, Long userId, String notes) {
            this.recipientId = recipientId;
            this.userId = userId;
            this.notes = notes;
        }
        
        // Getters and setters        
        public Long getRecipientId() { return recipientId; }
        public void setRecipientId(Long recipientId) { this.recipientId = recipientId; }
        
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
        
        @Override
        public String toString() {
            return "DonationRequestDto{" +
                    "recipientId=" + recipientId +
                    ", userId=" + userId +
                    ", notes='" + notes + '\'' +
                    '}';
        }
    }
    
    public static class DonorAcceptanceDto {
        private Long donorProfileId;
        private String notes;
        
        // Getters and setters
        public Long getDonorProfileId() { return donorProfileId; }
        public void setDonorProfileId(Long donorProfileId) { this.donorProfileId = donorProfileId; }
        
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }
    
    public static class DonorInitiatedRequestDto {
        @jakarta.validation.constraints.NotNull(message = "Donor ID is required")
        private Long donorId;
        
        @jakarta.validation.constraints.NotNull(message = "Recipient ID is required")
        private Long recipientId;
        
        @jakarta.validation.constraints.Size(max = 500, message = "Notes cannot exceed 500 characters")
        private String notes;
        
        // Getters and setters
        public Long getDonorId() { return donorId; }
        public void setDonorId(Long donorId) { this.donorId = donorId; }
        
        public Long getRecipientId() { return recipientId; }
        public void setRecipientId(Long recipientId) { this.recipientId = recipientId; }
        
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
        
        @Override
        public String toString() {
            return "DonorInitiatedRequestDto{" +
                    "donorId=" + donorId +
                    ", recipientId=" + recipientId +
                    ", notes='" + notes + '\'' +
                    '}';
        }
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