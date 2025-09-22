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

}