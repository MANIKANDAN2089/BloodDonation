package com.blooddonation.app.controller;

import com.blooddonation.app.entity.BloodInventory;
import com.blooddonation.app.entity.DonationRequest;
import com.blooddonation.app.entity.User;
import com.blooddonation.app.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:3000")
public class AdminController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private DonationRequestService donationRequestService;
    
    @Autowired
    private BloodInventoryService bloodInventoryService;
    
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
            DonationRequest.Status status = DonationRequest.Status.valueOf(request.get("status"));
            String notes = request.get("notes");
            
            DonationRequest updated = donationRequestService.updateRequestStatus(id, status, notes);
            return ResponseEntity.ok(Map.of("message", "Status updated", "request", updated));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
    
    // Blood Inventory Management
    @GetMapping("/inventory")
    public ResponseEntity<List<BloodInventory>> getAllInventory() {
        return ResponseEntity.ok(bloodInventoryService.findAll());
    }
    
    @PostMapping("/inventory")
    public ResponseEntity<Map<String, Object>> createOrUpdateInventory(@RequestBody BloodInventory inventory) {
        try {
            BloodInventory saved = bloodInventoryService.createOrUpdateInventory(inventory);
            return ResponseEntity.ok(Map.of("message", "Inventory updated", "inventory", saved));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
    
    @PutMapping("/inventory/{id}")
    public ResponseEntity<Map<String, Object>> updateInventory(
            @PathVariable Long id, @RequestBody BloodInventory inventory) {
        try {
            BloodInventory updated = bloodInventoryService.updateInventory(id, inventory);
            return ResponseEntity.ok(Map.of("message", "Inventory updated", "inventory", updated));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
    
    @DeleteMapping("/inventory/{id}")
    public ResponseEntity<Map<String, String>> deleteInventory(@PathVariable Long id) {
        try {
            bloodInventoryService.deleteInventory(id);
            return ResponseEntity.ok(Map.of("message", "Inventory deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
    
    // Dashboard Statistics
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalUsers", userService.getTotalUsersCount());
        stats.put("totalDonors", donorProfileService.getTotalDonorsCount());
        stats.put("totalRecipients", recipientProfileService.getTotalRecipientsCount());
        stats.put("eligibleDonors", donorProfileService.getEligibleDonorsCount());
        stats.put("totalRequests", donationRequestService.getTotalRequestsCount());
        stats.put("pendingRequests", donationRequestService.getPendingRequestsCount());
        stats.put("acceptedRequests", donationRequestService.getAcceptedRequestsCount());
        stats.put("totalInventory", bloodInventoryService.getTotalInventoryQuantity());
        
        return ResponseEntity.ok(stats);
    }
}