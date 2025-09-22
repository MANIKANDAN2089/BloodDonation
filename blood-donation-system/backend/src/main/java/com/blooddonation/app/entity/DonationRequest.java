package com.blooddonation.app.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "donation_requests")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DonationRequest {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "donor_id", referencedColumnName = "id", nullable = true)
    @JsonIgnoreProperties({"lastDonationDate", "donationRequestsAsDonor"})
    private DonorProfile donor; // Optional initially, filled when donor accepts
    
    @ManyToOne
    @JoinColumn(name = "recipient_id", referencedColumnName = "id")
    @NotNull(message = "Recipient is required")
    @JsonIgnoreProperties({"requiredDate", "donationRequestsAsRecipient"})
    private RecipientProfile recipient;
    
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Status is required")
    @Column(nullable = false)
    private Status status = Status.PENDING;
    
    @Column(name = "request_date", nullable = false)
    private LocalDateTime requestDate;
    
    @Column(name = "response_date")
    private LocalDateTime responseDate;
    
    @Column(length = 500)
    private String notes;
    
    // Relationships
    @OneToMany(mappedBy = "donationRequest", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"donationRequest"})
    private List<DonationHistory> donationHistories;
    
    // Constructors
    public DonationRequest() {
        this.requestDate = LocalDateTime.now();
    }
    
    public DonationRequest(RecipientProfile recipient, String notes) {
        this.recipient = recipient;
        this.notes = notes;
        this.requestDate = LocalDateTime.now();
        this.status = Status.PENDING;
        this.donor = null; // Will be filled when a donor accepts
    }
    
    public DonationRequest(DonorProfile donor, RecipientProfile recipient, String notes) {
        this.donor = donor;
        this.recipient = recipient;
        this.notes = notes;
        this.requestDate = LocalDateTime.now();
        this.status = Status.PENDING;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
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
    
    public Status getStatus() {
        return status;
    }
    
    public void setStatus(Status status) {
        this.status = status;
        if (status != Status.PENDING) {
            this.responseDate = LocalDateTime.now();
        }
    }
    
    public LocalDateTime getRequestDate() {
        return requestDate;
    }
    
    public void setRequestDate(LocalDateTime requestDate) {
        this.requestDate = requestDate;
    }
    
    public LocalDateTime getResponseDate() {
        return responseDate;
    }
    
    public void setResponseDate(LocalDateTime responseDate) {
        this.responseDate = responseDate;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    public List<DonationHistory> getDonationHistories() {
        return donationHistories;
    }
    
    public void setDonationHistories(List<DonationHistory> donationHistories) {
        this.donationHistories = donationHistories;
    }
    
    @Override
    public String toString() {
        return "DonationRequest{" +
                "id=" + id +
                ", donor=" + donor +
                ", recipient=" + recipient +
                ", status=" + status +
                ", requestDate=" + requestDate +
                ", responseDate=" + responseDate +
                ", notes='" + notes + '\'' +
                '}';
    }
    
    public enum Status {
        PENDING, ACCEPTED, REJECTED
    }
}