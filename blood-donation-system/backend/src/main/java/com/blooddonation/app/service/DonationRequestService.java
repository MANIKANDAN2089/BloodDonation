package com.blooddonation.app.service;

import com.blooddonation.app.entity.DonationRequest;
import com.blooddonation.app.entity.DonorProfile;
import com.blooddonation.app.entity.RecipientProfile;
import com.blooddonation.app.repository.DonationRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class DonationRequestService {
    
    private static final Logger logger = LoggerFactory.getLogger(DonationRequestService.class);
    
    @Autowired
    private DonationRequestRepository donationRequestRepository;
    
    @Autowired
    private DonorProfileService donorProfileService;
    
    @Autowired
    private BloodInventoryService bloodInventoryService;
    
    @Autowired
    private DonationHistoryService donationHistoryService;
    
    public DonationRequest createDonationRequestByRecipient(DonationRequest donationRequest) {
        try {
            logger.info("Creating donation request for recipient: {}", 
                       donationRequest.getRecipient() != null ? donationRequest.getRecipient().getId() : "null");
            
            // Validate recipient exists
            if (donationRequest.getRecipient() == null) {
                logger.error("Recipient profile is null");
                throw new IllegalArgumentException("Recipient profile is required");
            }
            
            // Validate recipient has required fields
            RecipientProfile recipient = donationRequest.getRecipient();
            if (recipient.getUser() == null) {
                logger.error("Recipient has no associated user: {}", recipient.getId());
                throw new IllegalArgumentException("Recipient profile must have an associated user");
            }
            
            if (recipient.getBloodGroup() == null) {
                logger.error("Recipient has no blood group: {}", recipient.getId());
                throw new IllegalArgumentException("Recipient profile must have a blood group");
            }
            
            if (recipient.getLocation() == null || recipient.getLocation().trim().isEmpty()) {
                logger.error("Recipient has no location: {}", recipient.getId());
                throw new IllegalArgumentException("Recipient profile must have a location");
            }
            
            // Set default values
            if (donationRequest.getRequestDate() == null) {
                donationRequest.setRequestDate(LocalDateTime.now());
            }
            
            if (donationRequest.getStatus() == null) {
                donationRequest.setStatus(DonationRequest.Status.PENDING);
            }
            
            // Explicitly ensure donor is null for recipient-created requests
            donationRequest.setDonor(null);
            logger.debug("Request prepared: donor=null, recipient={}, status={}", 
                        donationRequest.getRecipient().getId(), donationRequest.getStatus());
            
            // For recipient-created requests, no donor validation needed initially
            logger.debug("Saving donation request to database");
            DonationRequest savedRequest = donationRequestRepository.save(donationRequest);
            logger.info("Donation request saved with ID: {}", savedRequest.getId());
            
            // Create history entry
            logger.debug("Creating history entry for request: {}", savedRequest.getId());
            donationHistoryService.recordRequestCreated(savedRequest);
            
            return savedRequest;
        } catch (Exception e) {
            logger.error("Failed to create donation request", e);
            throw new RuntimeException("Failed to create donation request: " + e.getMessage(), e);
        }
    }
    
    public DonationRequest acceptRequestByDonor(Long requestId, DonorProfile donor, String notes) {
        return donationRequestRepository.findById(requestId)
                .map(request -> {
                    // Validate request is still pending
                    if (request.getStatus() != DonationRequest.Status.PENDING) {
                        throw new RuntimeException("Request is not available for acceptance (Status: " + request.getStatus() + ")");
                    }
                    
                    // Validate donor is eligible
                    if (!donorProfileService.isDonorEligible(donor)) {
                        throw new RuntimeException("Donor is not eligible to donate. Must wait 90 days since last donation.");
                    }
                    
                    // Check blood compatibility
                    if (!isBloodCompatible(donor.getBloodGroup(), request.getRecipient().getBloodGroup())) {
                        throw new RuntimeException("Blood types are not compatible. Donor: " + 
                            donor.getBloodGroup() + ", Recipient: " + request.getRecipient().getBloodGroup());
                    }
                    
                    // Assign donor and update status
                    request.setDonor(donor);
                    request.setStatus(DonationRequest.Status.ACCEPTED);
                    if (notes != null && !notes.isEmpty()) {
                        request.setNotes((request.getNotes() != null ? request.getNotes() + "; " : "") + notes);
                    }
                    
                    DonationRequest savedRequest = donationRequestRepository.save(request);
                    
                    // Create history entry
                    donationHistoryService.recordRequestAccepted(savedRequest, notes);
                    
                    // Update donor's last donation date and inventory
                    donorProfileService.updateLastDonationDate(
                        donor.getId(), 
                        LocalDateTime.now().toLocalDate()
                    );
                    
                    // Add blood to inventory
                    bloodInventoryService.addBloodToInventory(donor.getBloodGroup(), 1);
                    
                    // Record donation completed
                    donationHistoryService.recordDonationCompleted(savedRequest, "Donation completed successfully");
                    
                    // Update all history entries with donor information
                    donationHistoryService.updateHistoryWithDonorInfo(savedRequest);
                    
                    return savedRequest;
                })
                .orElseThrow(() -> new RuntimeException("Donation request not found with id: " + requestId));
    }
    
    private boolean isBloodCompatible(DonorProfile.BloodGroup donorBlood, DonorProfile.BloodGroup recipientBlood) {
        // O- is universal donor
        if (donorBlood == DonorProfile.BloodGroup.O_NEGATIVE) {
            return true;
        }
        
        // AB+ is universal recipient
        if (recipientBlood == DonorProfile.BloodGroup.AB_POSITIVE) {
            return true;
        }
        
        // Same blood type is always compatible
        if (donorBlood == recipientBlood) {
            return true;
        }
        
        // Additional compatibility rules
        switch (recipientBlood) {
            case A_POSITIVE:
                return donorBlood == DonorProfile.BloodGroup.A_NEGATIVE || 
                       donorBlood == DonorProfile.BloodGroup.O_POSITIVE;
            case A_NEGATIVE:
                return donorBlood == DonorProfile.BloodGroup.O_NEGATIVE;
            case B_POSITIVE:
                return donorBlood == DonorProfile.BloodGroup.B_NEGATIVE || 
                       donorBlood == DonorProfile.BloodGroup.O_POSITIVE;
            case B_NEGATIVE:
                return donorBlood == DonorProfile.BloodGroup.O_NEGATIVE;
            case AB_NEGATIVE:
                return donorBlood == DonorProfile.BloodGroup.A_NEGATIVE || 
                       donorBlood == DonorProfile.BloodGroup.B_NEGATIVE;
            case O_POSITIVE:
                return donorBlood == DonorProfile.BloodGroup.O_NEGATIVE;
            case O_NEGATIVE:
                return false; // Only O- can donate to O-
        }
        
        return false;
    }
    
    public Optional<DonationRequest> findById(Long id) {
        return donationRequestRepository.findById(id);
    }
    
    public List<DonationRequest> findAll() {
        return donationRequestRepository.findAllOrderByRequestDateDesc();
    }
    
    public List<DonationRequest> findByDonor(DonorProfile donor) {
        return donationRequestRepository.findByDonor(donor);
    }
    
    public List<DonationRequest> findByRecipient(RecipientProfile recipient) {
        return donationRequestRepository.findByRecipient(recipient);
    }
    
    public List<DonationRequest> findByStatus(DonationRequest.Status status) {
        return donationRequestRepository.findByStatus(status);
    }
    
    public List<DonationRequest> findPendingRequests() {
        return donationRequestRepository.findPendingRequestsOrderByDate();
    }
    
    public List<DonationRequest> findAvailableRequestsForDonors() {
        return donationRequestRepository.findAvailableRequestsForDonors();
    }
    
    public List<DonationRequest> findByDonorIdAndStatus(Long donorId, DonationRequest.Status status) {
        return donationRequestRepository.findByDonorIdAndStatus(donorId, status);
    }
    
    public List<DonationRequest> findByRecipientIdAndStatus(Long recipientId, DonationRequest.Status status) {
        return donationRequestRepository.findByRecipientIdAndStatus(recipientId, status);
    }
    
    public List<DonationRequest> findByRecipientUserId(Long userId) {
        return donationRequestRepository.findByRecipientUserId(userId);
    }
    
    public List<DonationRequest> findByDonorUserId(Long userId) {
        return donationRequestRepository.findByDonorUserId(userId);
    }
    
    public DonationRequest updateRequestStatus(Long requestId, DonationRequest.Status status, String notes) {
        logger.info("Updating request status for ID: {}, status: {}, notes: {}", requestId, status, notes);
        
        return donationRequestRepository.findById(requestId)
                .map(request -> {
                    logger.info("Found request ID: {} with current status: {}, donor assigned: {}", 
                               requestId, request.getStatus(), request.getDonor() != null);
                    
                    request.setStatus(status);
                    if (notes != null && !notes.isEmpty()) {
                        request.setNotes(notes);
                    }
                    
                    DonationRequest savedRequest = donationRequestRepository.save(request);
                    logger.info("Saved request ID: {} with new status: {}", requestId, status);
                    
                    // Create history entry based on status
                    switch (status) {
                        case ACCEPTED:
                            logger.info("Recording ACCEPTED status for request ID: {}", requestId);
                            donationHistoryService.recordRequestAccepted(savedRequest, notes);
                            // Only update donor info if donor exists
                            if (request.getDonor() != null) {
                                logger.info("Donor exists for request ID: {}, performing donor-specific actions", requestId);
                                // Update donor's last donation date and inventory
                                donorProfileService.updateLastDonationDate(
                                    request.getDonor().getId(), 
                                    LocalDateTime.now().toLocalDate()
                                );
                                // Add blood to inventory
                                bloodInventoryService.addBloodToInventory(request.getDonor().getBloodGroup(), 1);
                                // Record donation completed
                                donationHistoryService.recordDonationCompleted(savedRequest, "Donation completed successfully");
                                // Update all history entries with donor information
                                donationHistoryService.updateHistoryWithDonorInfo(savedRequest);
                            } else {
                                logger.info("No donor assigned for request ID: {}, skipping donor-specific actions", requestId);
                            }
                            break;
                        case REJECTED:
                            logger.info("Recording REJECTED status for request ID: {}", requestId);
                            donationHistoryService.recordRequestRejected(savedRequest, notes);
                            break;
                        default:
                            logger.info("No specific history action for status: {} on request ID: {}", status, requestId);
                            break;
                    }
                    
                    return savedRequest;
                })
                .orElseThrow(() -> {
                    logger.error("Donation request not found with id: {}", requestId);
                    return new RuntimeException("Donation request not found with id: " + requestId);
                });
    }
    
    public void deleteDonationRequest(Long id) {
        if (!donationRequestRepository.existsById(id)) {
            throw new RuntimeException("Donation request not found with id: " + id);
        }
        donationRequestRepository.deleteById(id);
    }

}