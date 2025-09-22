package com.blooddonation.app.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "donation_history")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DonationHistory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "donation_request_id", referencedColumnName = "id")
    @NotNull(message = "Donation request is required")
    @JsonIgnoreProperties({"donor", "recipient", "donationHistories"})
    private DonationRequest donationRequest;
    
    @ManyToOne
    @JoinColumn(name = "donor_id", referencedColumnName = "id", nullable = true)
    @JsonIgnoreProperties({"user", "lastDonationDate", "donationRequestsAsDonor", "donationHistories"})
    private DonorProfile donor; // Can be null initially, set when donor accepts request
    
    @ManyToOne
    @JoinColumn(name = "recipient_id", referencedColumnName = "id")
    @NotNull(message = "Recipient is required")
    @JsonIgnoreProperties({"user", "requiredDate", "donationRequestsAsRecipient", "donationHistories"})
    private RecipientProfile recipient;
    
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Action is required")
    @Column(nullable = false)
    private HistoryAction action;
    
    @Column(name = "action_date", nullable = false)
    private LocalDateTime actionDate;
    
    @Column(length = 1000)
    private String notes;
    
    @Column(name = "blood_group", nullable = true)
    @Enumerated(EnumType.STRING)
    private DonorProfile.BloodGroup bloodGroup; // Can be null when donor is not assigned yet
    
    // Constructors
    public DonationHistory() {
        this.actionDate = LocalDateTime.now();
    }
    
    public DonationHistory(DonationRequest donationRequest, HistoryAction action, String notes) {
        this.donationRequest = donationRequest;
        this.donor = donationRequest.getDonor();
        this.recipient = donationRequest.getRecipient();
        this.action = action;
        this.notes = notes;
        // Set blood group from recipient (required blood group) by default
        // If donor is assigned later, it will be updated to donor's blood group
        this.bloodGroup = (donationRequest.getRecipient() != null) ? 
                         donationRequest.getRecipient().getBloodGroup() : null;
        this.actionDate = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public DonationRequest getDonationRequest() {
        return donationRequest;
    }
    
    public void setDonationRequest(DonationRequest donationRequest) {
        this.donationRequest = donationRequest;
    }
    
    public DonorProfile getDonor() {
        return donor;
    }
    
    public void setDonor(DonorProfile donor) {
        this.donor = donor;
    }
    
    public RecipientProfile getRecipient() {
        return recipient;
    }
    
    public void setRecipient(RecipientProfile recipient) {
        this.recipient = recipient;
    }
    
    public HistoryAction getAction() {
        return action;
    }
    
    public void setAction(HistoryAction action) {
        this.action = action;
    }
    
    public LocalDateTime getActionDate() {
        return actionDate;
    }
    
    public void setActionDate(LocalDateTime actionDate) {
        this.actionDate = actionDate;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    public DonorProfile.BloodGroup getBloodGroup() {
        return bloodGroup;
    }
    
    public void setBloodGroup(DonorProfile.BloodGroup bloodGroup) {
        this.bloodGroup = bloodGroup;
    }
    
    @Override
    public String toString() {
        return "DonationHistory{" +
                "id=" + id +
                ", action=" + action +
                ", actionDate=" + actionDate +
                ", bloodGroup=" + bloodGroup +
                ", notes='" + notes + '\'' +
                '}';
    }
    
    public enum HistoryAction {
        REQUEST_CREATED,
        REQUEST_ACCEPTED,
        REQUEST_REJECTED,
        DONATION_COMPLETED,
        REQUEST_CANCELLED
    }
}