package com.blooddonation.app.controller;

import com.blooddonation.app.entity.DonationHistory;
import com.blooddonation.app.service.DonationHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/history")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class DonationHistoryController {
    
    @Autowired
    private DonationHistoryService donationHistoryService;
    
    @GetMapping
    public ResponseEntity<?> getAllHistory() {
        try {
            List<DonationHistory> history = donationHistoryService.findAll();
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch history: " + e.getMessage()));
        }
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getHistoryByUserId(@PathVariable Long userId) {
        try {
            List<DonationHistory> history = donationHistoryService.findByUserId(userId);
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch user history: " + e.getMessage()));
        }
    }
    
    @GetMapping("/donor/{userId}")
    public ResponseEntity<?> getDonorHistory(@PathVariable Long userId) {
        try {
            List<DonationHistory> history = donationHistoryService.findByDonorUserId(userId);
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch donor history: " + e.getMessage()));
        }
    }
    
    @GetMapping("/recipient/{userId}")
    public ResponseEntity<?> getRecipientHistory(@PathVariable Long userId) {
        try {
            List<DonationHistory> history = donationHistoryService.findByRecipientUserId(userId);
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch recipient history: " + e.getMessage()));
        }
    }
    
    @GetMapping("/action/{action}")
    public ResponseEntity<?> getHistoryByAction(@PathVariable DonationHistory.HistoryAction action) {
        try {
            List<DonationHistory> history = donationHistoryService.findByAction(action);
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch history by action: " + e.getMessage()));
        }
    }
    
    @GetMapping("/stats/donor/{donorId}")
    public ResponseEntity<?> getDonorStats(@PathVariable Long donorId) {
        try {
            Long completedDonations = donationHistoryService.getCompletedDonationsCountByDonor(donorId);
            return ResponseEntity.ok(Map.of(
                "donorId", donorId,
                "completedDonations", completedDonations
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch donor stats: " + e.getMessage()));
        }
    }
    
    @GetMapping("/stats/recipient/{recipientId}")
    public ResponseEntity<?> getRecipientStats(@PathVariable Long recipientId) {
        try {
            Long completedRequests = donationHistoryService.getCompletedRequestsCountByRecipient(recipientId);
            return ResponseEntity.ok(Map.of(
                "recipientId", recipientId,
                "completedRequests", completedRequests
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch recipient stats: " + e.getMessage()));
        }
    }
    
    @GetMapping("/stats/summary")
    public ResponseEntity<?> getHistorySummary() {
        try {
            long totalHistory = donationHistoryService.getTotalHistoryCount();
            long completedDonations = donationHistoryService.getCompletedDonationsCount();
            
            return ResponseEntity.ok(Map.of(
                "totalHistoryEntries", totalHistory,
                "completedDonations", completedDonations
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch summary: " + e.getMessage()));
        }
    }
}