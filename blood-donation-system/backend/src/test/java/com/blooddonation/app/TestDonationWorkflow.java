package com.blooddonation.app;

import com.blooddonation.app.entity.*;
import com.blooddonation.app.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class TestDonationWorkflow {

    @Autowired
    private UserService userService;

    @Autowired
    private DonorProfileService donorProfileService;

    @Autowired
    private RecipientProfileService recipientProfileService;

    @Autowired
    private DonationRequestService donationRequestService;

    @Test
    public void testCompleteWorkflow() {
        // Create a recipient user and profile
        User recipientUser = new User("John Doe", "john@example.com", "1234567890", "password123", User.Role.RECIPIENT);
        User savedRecipientUser = userService.registerUser(recipientUser);

        RecipientProfile recipientProfile = new RecipientProfile(
            savedRecipientUser, 
            DonorProfile.BloodGroup.A_POSITIVE, 
            "City Hospital", 
            LocalDate.now().plusDays(7)
        );
        RecipientProfile savedRecipientProfile = recipientProfileService.createRecipientProfile(recipientProfile);

        // Create a donor user and profile
        User donorUser = new User("Jane Smith", "jane@example.com", "9876543210", "password456", User.Role.DONOR);
        User savedDonorUser = userService.registerUser(donorUser);

        DonorProfile donorProfile = new DonorProfile(
            savedDonorUser, 
            DonorProfile.BloodGroup.A_POSITIVE, 
            "Downtown Clinic", 
            null // No previous donation
        );
        DonorProfile savedDonorProfile = donorProfileService.createDonorProfile(donorProfile);

        // Test 1: Create a donation request by recipient
        DonationRequest request = new DonationRequest(savedRecipientProfile, "Urgent blood needed for surgery");
        DonationRequest savedRequest = donationRequestService.createDonationRequestByRecipient(request);

        assertNotNull(savedRequest.getId());
        assertEquals(DonationRequest.Status.PENDING, savedRequest.getStatus());
        assertNull(savedRequest.getDonor()); // No donor assigned initially
        assertEquals(savedRecipientProfile.getId(), savedRequest.getRecipient().getId());

        // Test 2: Verify request can be fetched
        List<DonationRequest> availableRequests = donationRequestService.findAvailableRequestsForDonors();
        assertTrue(availableRequests.contains(savedRequest));

        // Test 3: Donor accepts the request
        DonationRequest acceptedRequest = donationRequestService.acceptRequestByDonor(
            savedRequest.getId(), 
            savedDonorProfile, 
            "Happy to help!"
        );

        assertEquals(DonationRequest.Status.ACCEPTED, acceptedRequest.getStatus());
        assertEquals(savedDonorProfile.getId(), acceptedRequest.getDonor().getId());
        assertTrue(acceptedRequest.getNotes().contains("Happy to help!"));

        // Test 4: Verify request is no longer available for other donors
        List<DonationRequest> updatedAvailableRequests = donationRequestService.findAvailableRequestsForDonors();
        assertFalse(updatedAvailableRequests.contains(acceptedRequest));

        // Test 5: Verify recipient can see their accepted request
        List<DonationRequest> recipientRequests = donationRequestService.findByRecipient(savedRecipientProfile);
        assertTrue(recipientRequests.contains(acceptedRequest));

        System.out.println("✅ All workflow tests passed!");
        System.out.println("Request ID: " + acceptedRequest.getId());
        System.out.println("Status: " + acceptedRequest.getStatus());
        System.out.println("Donor: " + acceptedRequest.getDonor().getUser().getName());
        System.out.println("Recipient: " + acceptedRequest.getRecipient().getUser().getName());
    }

    @Test
    public void testBloodCompatibility() {
        // Create donor and recipient with incompatible blood types
        User recipientUser = new User("Bob Wilson", "bob@example.com", "5555555555", "password", User.Role.RECIPIENT);
        User savedRecipientUser = userService.registerUser(recipientUser);

        RecipientProfile recipientProfile = new RecipientProfile(
            savedRecipientUser, 
            DonorProfile.BloodGroup.A_POSITIVE, // A+ recipient
            "Hospital", 
            LocalDate.now().plusDays(3)
        );
        RecipientProfile savedRecipientProfile = recipientProfileService.createRecipientProfile(recipientProfile);

        User donorUser = new User("Alice Johnson", "alice@example.com", "7777777777", "password", User.Role.DONOR);
        User savedDonorUser = userService.registerUser(donorUser);

        DonorProfile donorProfile = new DonorProfile(
            savedDonorUser, 
            DonorProfile.BloodGroup.B_POSITIVE, // B+ donor (incompatible with A+)
            "Clinic", 
            null
        );
        DonorProfile savedDonorProfile = donorProfileService.createDonorProfile(donorProfile);

        // Create request
        DonationRequest request = new DonationRequest(savedRecipientProfile, "Blood needed");
        DonationRequest savedRequest = donationRequestService.createDonationRequestByRecipient(request);

        // Try to accept with incompatible blood type - should fail
        assertThrows(RuntimeException.class, () -> {
            donationRequestService.acceptRequestByDonor(
                savedRequest.getId(), 
                savedDonorProfile, 
                "Trying to help"
            );
        });

        System.out.println("✅ Blood compatibility test passed!");
    }
}