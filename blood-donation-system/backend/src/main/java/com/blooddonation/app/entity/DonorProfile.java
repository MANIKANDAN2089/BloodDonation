package com.blooddonation.app.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import java.util.List;

@Entity
@Table(name = "donor_profiles")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class DonorProfile {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    @NotNull(message = "User is required")
    @JsonIgnoreProperties({"password", "role", "donorProfile"})
    private User user;
    
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Blood group is required")
    @Column(name = "blood_group", nullable = false)
    private BloodGroup bloodGroup;
    
    @NotBlank(message = "Location is required")
    @Column(nullable = false)
    private String location;
    
    @Column(name = "last_donation_date")
    private LocalDate lastDonationDate;
    
    // Relationships
    @OneToMany(mappedBy = "donor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"donor"})
    private List<DonationRequest> donationRequestsAsDonor;
    
    @OneToMany(mappedBy = "donor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"donor"})
    private List<DonationHistory> donationHistories;
    
    // Constructors
    public DonorProfile() {}
    
    public DonorProfile(User user, BloodGroup bloodGroup, String location, LocalDate lastDonationDate) {
        this.user = user;
        this.bloodGroup = bloodGroup;
        this.location = location;
        this.lastDonationDate = lastDonationDate;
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
    
    public BloodGroup getBloodGroup() {
        return bloodGroup;
    }
    
    public void setBloodGroup(BloodGroup bloodGroup) {
        this.bloodGroup = bloodGroup;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public LocalDate getLastDonationDate() {
        return lastDonationDate;
    }
    
    public void setLastDonationDate(LocalDate lastDonationDate) {
        this.lastDonationDate = lastDonationDate;
    }
    
    public List<DonationRequest> getDonationRequestsAsDonor() {
        return donationRequestsAsDonor;
    }
    
    public void setDonationRequestsAsDonor(List<DonationRequest> donationRequestsAsDonor) {
        this.donationRequestsAsDonor = donationRequestsAsDonor;
    }
    
    public List<DonationHistory> getDonationHistories() {
        return donationHistories;
    }
    
    public void setDonationHistories(List<DonationHistory> donationHistories) {
        this.donationHistories = donationHistories;
    }
    
    @Override
    public String toString() {
        return "DonorProfile{" +
                "id=" + id +
                ", user=" + user +
                ", bloodGroup=" + bloodGroup +
                ", location='" + location + '\'' +
                ", lastDonationDate=" + lastDonationDate +
                '}';
    }
    
    public enum BloodGroup {
        A_POSITIVE("A+"),
        A_NEGATIVE("A-"),
        B_POSITIVE("B+"),
        B_NEGATIVE("B-"),
        AB_POSITIVE("AB+"),
        AB_NEGATIVE("AB-"),
        O_POSITIVE("O+"),
        O_NEGATIVE("O-");
        
        private final String value;
        
        BloodGroup(String value) {
            this.value = value;
        }
        
        public String getValue() {
            return value;
        }
    }
}