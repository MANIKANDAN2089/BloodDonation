package com.blooddonation.app.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "blood_inventory")
public class BloodInventory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Blood group is required")
    @Column(name = "blood_group", unique = true, nullable = false)
    private DonorProfile.BloodGroup bloodGroup;
    
    @Min(value = 0, message = "Quantity cannot be negative")
    @Column(nullable = false)
    private Integer quantity = 0;
    
    @Column(name = "unit_type")
    private String unitType = "units"; // units, ml, etc.
    
    // Constructors
    public BloodInventory() {}
    
    public BloodInventory(DonorProfile.BloodGroup bloodGroup, Integer quantity) {
        this.bloodGroup = bloodGroup;
        this.quantity = quantity;
    }
    
    public BloodInventory(DonorProfile.BloodGroup bloodGroup, Integer quantity, String unitType) {
        this.bloodGroup = bloodGroup;
        this.quantity = quantity;
        this.unitType = unitType;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public DonorProfile.BloodGroup getBloodGroup() {
        return bloodGroup;
    }
    
    public void setBloodGroup(DonorProfile.BloodGroup bloodGroup) {
        this.bloodGroup = bloodGroup;
    }
    
    public Integer getQuantity() {
        return quantity;
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
    
    public String getUnitType() {
        return unitType;
    }
    
    public void setUnitType(String unitType) {
        this.unitType = unitType;
    }
    
    // Helper methods
    public void addQuantity(Integer amount) {
        this.quantity += amount;
    }
    
    public boolean removeQuantity(Integer amount) {
        if (this.quantity >= amount) {
            this.quantity -= amount;
            return true;
        }
        return false;
    }
    
    public boolean hasAvailableQuantity(Integer requestedAmount) {
        return this.quantity >= requestedAmount;
    }
    
    @Override
    public String toString() {
        return "BloodInventory{" +
                "id=" + id +
                ", bloodGroup=" + bloodGroup +
                ", quantity=" + quantity +
                ", unitType='" + unitType + '\'' +
                '}';
    }
}