package com.blooddonation.app.service;

import com.blooddonation.app.entity.DonationRequest;
import com.blooddonation.app.entity.DonorProfile;
import com.blooddonation.app.entity.RecipientProfile;
import com.blooddonation.app.repository.DonationRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class DonationRequestService {
    
    @Autowired
    private DonationRequestRepository donationRequestRepository;
    
    @Autowired
    private DonorProfileService donorProfileService;
    
    @Autowired
    private BloodInventoryService bloodInventoryService;
    
    @Autowired
    private DonationHistoryService donationHistoryService;
    
    public DonationRequest createDonationRequest(DonationRequest donationRequest) {
        // Validate that donor is eligible
        if (!donorProfileService.isDonorEligible(donationRequest.getDonor())) {
            throw new RuntimeException("Donor is not eligible to donate (must wait 90 days since last donation)");
        }
        
        DonationRequest savedRequest = donationRequestRepository.save(donationRequest);
        
        // Create history entry
        donationHistoryService.recordRequestCreated(savedRequest);
        
        return savedRequest;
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
    
    public List<DonationRequest> findByDonorIdAndStatus(Long donorId, DonationRequest.Status status) {
        return donationRequestRepository.findByDonorIdAndStatus(donorId, status);
    }
    
    public List<DonationRequest> findByRecipientIdAndStatus(Long recipientId, DonationRequest.Status status) {
        return donationRequestRepository.findByRecipientIdAndStatus(recipientId, status);
    }
    
    public List<DonationRequest> findByUserId(Long userId) {
        // Find requests where user is either donor or recipient
        List<DonationRequest> donorRequests = donationRequestRepository.findByDonorUserId(userId);
        List<DonationRequest> recipientRequests = donationRequestRepository.findByRecipientUserId(userId);
        
        // Combine both lists
        donorRequests.addAll(recipientRequests);
        return donorRequests;
    }
    
    public DonationRequest updateRequestStatus(Long requestId, DonationRequest.Status status, String notes) {
        return donationRequestRepository.findById(requestId)
                .map(request -> {
                    request.setStatus(status);
                    if (notes != null && !notes.isEmpty()) {
                        request.setNotes(notes);
                    }
                    
                    DonationRequest savedRequest = donationRequestRepository.save(request);
                    
                    // Create history entry based on status
                    switch (status) {
                        case ACCEPTED:
                            donationHistoryService.recordRequestAccepted(savedRequest, notes);
                            // Update donor's last donation date and inventory
                            donorProfileService.updateLastDonationDate(
                                request.getDonor().getId(), 
                                LocalDateTime.now().toLocalDate()
                            );
                            // Add blood to inventory
                            bloodInventoryService.addBloodToInventory(request.getDonor().getBloodGroup(), 1);
                            // Record donation completed
                            donationHistoryService.recordDonationCompleted(savedRequest, "Donation completed successfully");
                            break;
                        case REJECTED:
                            donationHistoryService.recordRequestRejected(savedRequest, notes);
                            break;
                    }
                    
                    return savedRequest;
                })
                .orElseThrow(() -> new RuntimeException("Donation request not found with id: " + requestId));
    }
    
    public void deleteDonationRequest(Long id) {
        if (!donationRequestRepository.existsById(id)) {
            throw new RuntimeException("Donation request not found with id: " + id);
        }
        donationRequestRepository.deleteById(id);
    }
    
    public List<DonationRequest> findRequestsInDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return donationRequestRepository.findByRequestDateBetween(startDate, endDate);
    }
    
    public Long getAcceptedDonationsCountByDonor(Long donorId) {
        return donationRequestRepository.countAcceptedDonationsByDonorId(donorId);
    }
    
    public Long getAcceptedRequestsCountByRecipient(Long recipientId) {
        return donationRequestRepository.countAcceptedRequestsByRecipientId(recipientId);
    }
    
    public long getTotalRequestsCount() {
        return donationRequestRepository.count();
    }
    
    public long getPendingRequestsCount() {
        return donationRequestRepository.findPendingRequestsOrderByDate().size();
    }
    
    public long getAcceptedRequestsCount() {
        return donationRequestRepository.findByStatus(DonationRequest.Status.ACCEPTED).size();
    }
    
    public long getRejectedRequestsCount() {
        return donationRequestRepository.findByStatus(DonationRequest.Status.REJECTED).size();
    }
    
    // Find potential donors for a recipient based on blood compatibility
    public List<DonorProfile> findPotentialDonorsForRecipient(Long recipientId) {
        return donationRequestRepository.findById(recipientId)
                .map(request -> {
                    RecipientProfile recipient = request.getRecipient();
                    return donorProfileService.findCompatibleDonors(
                        recipient.getBloodGroup(), 
                        recipient.getLocation()
                    );
                })
                .orElseThrow(() -> new RuntimeException("Donation request not found with id: " + recipientId));
    }
}