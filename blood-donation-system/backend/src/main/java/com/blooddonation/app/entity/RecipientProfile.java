package com.blooddonation.app.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import java.util.List;

@Entity
@Table(name = "recipient_profiles")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class RecipientProfile {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    @NotNull(message = "User is required")
    @JsonIgnoreProperties({"password", "role", "recipientProfile"})
    private User user;
    
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Blood group is required")
    @Column(name = "blood_group", nullable = false)
    private DonorProfile.BloodGroup bloodGroup;
    
    @NotBlank(message = "Location is required")
    @Column(nullable = false)
    private String location;
    
    @Column(name = "required_date")
    private LocalDate requiredDate;
    
    // Relationships
    @OneToMany(mappedBy = "recipient", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"recipient"})
    private List<DonationRequest> donationRequestsAsRecipient;
    
    @OneToMany(mappedBy = "recipient", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"recipient"})
    private List<DonationHistory> donationHistories;
    
    // Constructors
    public RecipientProfile() {}
    
    public RecipientProfile(User user, DonorProfile.BloodGroup bloodGroup, String location, LocalDate requiredDate) {
        this.user = user;
        this.bloodGroup = bloodGroup;
        this.location = location;
        this.requiredDate = requiredDate;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public DonorProfile.BloodGroup getBloodGroup() {
        return bloodGroup;
    }
    
    public void setBloodGroup(DonorProfile.BloodGroup bloodGroup) {
        this.bloodGroup = bloodGroup;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public LocalDate getRequiredDate() {
        return requiredDate;
    }
    
    public void setRequiredDate(LocalDate requiredDate) {
        this.requiredDate = requiredDate;
    }
    
    public List<DonationRequest> getDonationRequestsAsRecipient() {
        return donationRequestsAsRecipient;
    }
    
    public void setDonationRequestsAsRecipient(List<DonationRequest> donationRequestsAsRecipient) {
        this.donationRequestsAsRecipient = donationRequestsAsRecipient;
    }
    
    public List<DonationHistory> getDonationHistories() {
        return donationHistories;
    }
    
    public void setDonationHistories(List<DonationHistory> donationHistories) {
        this.donationHistories = donationHistories;
    }
    
    @Override
    public String toString() {
        return "RecipientProfile{" +
                "id=" + id +
                ", user=" + user +
                ", bloodGroup=" + bloodGroup +
                ", location='" + location + '\'' +
                ", requiredDate=" + requiredDate +
                '}';
    }
}