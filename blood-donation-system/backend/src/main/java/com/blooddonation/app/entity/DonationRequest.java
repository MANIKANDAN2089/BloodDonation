package com.blooddonation.app.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "donation_requests")
public class DonationRequest {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "donor_id", referencedColumnName = "id")
    @NotNull(message = "Donor is required")
    private DonorProfile donor;
    
    @ManyToOne
    @JoinColumn(name = "recipient_id", referencedColumnName = "id")
    @NotNull(message = "Recipient is required")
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
    
    // Constructors
    public DonationRequest() {
        this.requestDate = LocalDateTime.now();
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