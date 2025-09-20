package com.blooddonation.app.service;

import com.blooddonation.app.entity.DonationHistory;
import com.blooddonation.app.entity.DonationRequest;
import com.blooddonation.app.entity.DonorProfile;
import com.blooddonation.app.entity.RecipientProfile;
import com.blooddonation.app.repository.DonationHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class DonationHistoryService {
    
    @Autowired
    private DonationHistoryRepository donationHistoryRepository;
    
    public DonationHistory createHistoryEntry(DonationRequest donationRequest, 
                                             DonationHistory.HistoryAction action, 
                                             String notes) {
        DonationHistory history = new DonationHistory(donationRequest, action, notes);
        return donationHistoryRepository.save(history);
    }
    
    public Optional<DonationHistory> findById(Long id) {
        return donationHistoryRepository.findById(id);
    }
    
    public List<DonationHistory> findAll() {
        return donationHistoryRepository.findAllOrderByActionDateDesc();
    }
    
    public List<DonationHistory> findByDonor(DonorProfile donor) {
        return donationHistoryRepository.findByDonor(donor);
    }
    
    public List<DonationHistory> findByRecipient(RecipientProfile recipient) {
        return donationHistoryRepository.findByRecipient(recipient);
    }
    
    public List<DonationHistory> findByUserId(Long userId) {
        return donationHistoryRepository.findByUserId(userId);
    }
    
    public List<DonationHistory> findByDonorUserId(Long userId) {
        return donationHistoryRepository.findByDonorUserId(userId);
    }
    
    public List<DonationHistory> findByRecipientUserId(Long userId) {
        return donationHistoryRepository.findByRecipientUserId(userId);
    }
    
    public List<DonationHistory> findByAction(DonationHistory.HistoryAction action) {
        return donationHistoryRepository.findByAction(action);
    }
    
    public List<DonationHistory> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return donationHistoryRepository.findByActionDateBetween(startDate, endDate);
    }
    
    public List<DonationHistory> findByDonorIdAndAction(Long donorId, DonationHistory.HistoryAction action) {
        return donationHistoryRepository.findByDonorIdAndAction(donorId, action);
    }
    
    public List<DonationHistory> findByRecipientIdAndAction(Long recipientId, DonationHistory.HistoryAction action) {
        return donationHistoryRepository.findByRecipientIdAndAction(recipientId, action);
    }
    
    public List<DonationHistory> findByBloodGroup(DonorProfile.BloodGroup bloodGroup) {
        return donationHistoryRepository.findByBloodGroup(bloodGroup);
    }
    
    public Long getCompletedDonationsCountByDonor(Long donorId) {
        return donationHistoryRepository.countCompletedDonationsByDonorId(donorId);
    }
    
    public Long getCompletedRequestsCountByRecipient(Long recipientId) {
        return donationHistoryRepository.countCompletedRequestsByRecipientId(recipientId);
    }
    
    public void deleteHistoryEntry(Long id) {
        if (!donationHistoryRepository.existsById(id)) {
            throw new RuntimeException("History entry not found with id: " + id);
        }
        donationHistoryRepository.deleteById(id);
    }
    
    public long getTotalHistoryCount() {
        return donationHistoryRepository.count();
    }
    
    public long getCompletedDonationsCount() {
        return donationHistoryRepository.findByAction(DonationHistory.HistoryAction.DONATION_COMPLETED).size();
    }
    
    // Auto-create history entries when donation request status changes
    public void recordRequestCreated(DonationRequest request) {
        createHistoryEntry(request, DonationHistory.HistoryAction.REQUEST_CREATED, 
                         "New donation request created");
    }
    
    public void recordRequestAccepted(DonationRequest request, String notes) {
        createHistoryEntry(request, DonationHistory.HistoryAction.REQUEST_ACCEPTED, notes);
    }
    
    public void recordRequestRejected(DonationRequest request, String notes) {
        createHistoryEntry(request, DonationHistory.HistoryAction.REQUEST_REJECTED, notes);
    }
    
    public void recordDonationCompleted(DonationRequest request, String notes) {
        createHistoryEntry(request, DonationHistory.HistoryAction.DONATION_COMPLETED, notes);
    }
    
    public void recordRequestCancelled(DonationRequest request, String notes) {
        createHistoryEntry(request, DonationHistory.HistoryAction.REQUEST_CANCELLED, notes);
    }
}