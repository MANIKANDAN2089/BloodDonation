package com.blooddonation.app.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@Entity
@Table(name = "recipient_profiles")
public class RecipientProfile {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    @NotNull(message = "User is required")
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