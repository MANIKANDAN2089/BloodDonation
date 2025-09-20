package com.blooddonation.app.service;

import com.blooddonation.app.entity.BloodInventory;
import com.blooddonation.app.entity.DonorProfile;
import com.blooddonation.app.repository.BloodInventoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class BloodInventoryService {
    
    @Autowired
    private BloodInventoryRepository bloodInventoryRepository;
    
    public BloodInventory createOrUpdateInventory(BloodInventory bloodInventory) {
        Optional<BloodInventory> existing = bloodInventoryRepository.findByBloodGroup(bloodInventory.getBloodGroup());
        
        if (existing.isPresent()) {
            BloodInventory existingInventory = existing.get();
            existingInventory.setQuantity(bloodInventory.getQuantity());
            existingInventory.setUnitType(bloodInventory.getUnitType());
            return bloodInventoryRepository.save(existingInventory);
        } else {
            return bloodInventoryRepository.save(bloodInventory);
        }
    }
    
    public Optional<BloodInventory> findById(Long id) {
        return bloodInventoryRepository.findById(id);
    }
    
    public Optional<BloodInventory> findByBloodGroup(DonorProfile.BloodGroup bloodGroup) {
        return bloodInventoryRepository.findByBloodGroup(bloodGroup);
    }
    
    public List<BloodInventory> findAll() {
        return bloodInventoryRepository.findAll();
    }
    
    public List<BloodInventory> findAvailableInventory() {
        return bloodInventoryRepository.findAvailableInventory();
    }
    
    public List<BloodInventory> findLowStockInventory(Integer threshold) {
        return bloodInventoryRepository.findLowStockInventory(threshold);
    }
    
    public List<BloodInventory> findOutOfStockInventory() {
        return bloodInventoryRepository.findOutOfStockInventory();
    }
    
    public BloodInventory updateInventory(Long id, BloodInventory updatedInventory) {
        return bloodInventoryRepository.findById(id)
                .map(inventory -> {
                    inventory.setQuantity(updatedInventory.getQuantity());
                    inventory.setUnitType(updatedInventory.getUnitType());
                    return bloodInventoryRepository.save(inventory);
                })
                .orElseThrow(() -> new RuntimeException("Blood inventory not found with id: " + id));
    }
    
    public void deleteInventory(Long id) {
        if (!bloodInventoryRepository.existsById(id)) {
            throw new RuntimeException("Blood inventory not found with id: " + id);
        }
        bloodInventoryRepository.deleteById(id);
    }
    
    public boolean addBloodToInventory(DonorProfile.BloodGroup bloodGroup, Integer quantity) {
        Optional<BloodInventory> inventory = bloodInventoryRepository.findByBloodGroup(bloodGroup);
        
        if (inventory.isPresent()) {
            BloodInventory existingInventory = inventory.get();
            existingInventory.addQuantity(quantity);
            bloodInventoryRepository.save(existingInventory);
            return true;
        } else {
            // Create new inventory entry
            BloodInventory newInventory = new BloodInventory(bloodGroup, quantity);
            bloodInventoryRepository.save(newInventory);
            return true;
        }
    }
    
    public boolean removeBloodFromInventory(DonorProfile.BloodGroup bloodGroup, Integer quantity) {
        Optional<BloodInventory> inventory = bloodInventoryRepository.findByBloodGroup(bloodGroup);
        
        if (inventory.isPresent()) {
            BloodInventory existingInventory = inventory.get();
            if (existingInventory.removeQuantity(quantity)) {
                bloodInventoryRepository.save(existingInventory);
                return true;
            }
        }
        return false;
    }
    
    public boolean hasAvailableQuantity(DonorProfile.BloodGroup bloodGroup, Integer requiredQuantity) {
        return bloodInventoryRepository.findByBloodGroupWithSufficientQuantity(bloodGroup, requiredQuantity)
                .isPresent();
    }
    
    public Integer getAvailableQuantity(DonorProfile.BloodGroup bloodGroup) {
        return bloodInventoryRepository.findByBloodGroup(bloodGroup)
                .map(BloodInventory::getQuantity)
                .orElse(0);
    }
    
    public void initializeInventoryForAllBloodGroups() {
        Arrays.stream(DonorProfile.BloodGroup.values())
                .forEach(bloodGroup -> {
                    if (bloodInventoryRepository.findByBloodGroup(bloodGroup).isEmpty()) {
                        BloodInventory inventory = new BloodInventory(bloodGroup, 0);
                        bloodInventoryRepository.save(inventory);
                    }
                });
    }
    
    public Long getTotalInventoryQuantity() {
        return bloodInventoryRepository.getTotalInventoryQuantity();
    }
    
    public Long getAvailableBloodGroupCount() {
        return bloodInventoryRepository.getAvailableBloodGroupCount();
    }
    
    public boolean isLowStock(DonorProfile.BloodGroup bloodGroup, Integer threshold) {
        Integer currentQuantity = getAvailableQuantity(bloodGroup);
        return currentQuantity <= threshold;
    }
    
    public boolean isOutOfStock(DonorProfile.BloodGroup bloodGroup) {
        Integer currentQuantity = getAvailableQuantity(bloodGroup);
        return currentQuantity == 0;
    }
}