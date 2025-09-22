package com.blooddonation.app.service;

import com.blooddonation.app.entity.DonorProfile;
import com.blooddonation.app.entity.RecipientProfile;
import com.blooddonation.app.entity.User;
import com.blooddonation.app.repository.RecipientProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class RecipientProfileService {
    
    @Autowired
    private RecipientProfileRepository recipientProfileRepository;
    
    public RecipientProfile createRecipientProfile(RecipientProfile recipientProfile) {
        return recipientProfileRepository.save(recipientProfile);
    }
    
    public Optional<RecipientProfile> findById(Long id) {
        return recipientProfileRepository.findById(id);
    }
    
    public Optional<RecipientProfile> findByUser(User user) {
        return recipientProfileRepository.findByUser(user);
    }
    
    public Optional<RecipientProfile> findByUserId(Long userId) {
        return recipientProfileRepository.findByUserId(userId);
    }
    
    public List<RecipientProfile> findAll() {
        return recipientProfileRepository.findAll();
    }
    
    public List<RecipientProfile> findByBloodGroup(DonorProfile.BloodGroup bloodGroup) {
        return recipientProfileRepository.findByBloodGroup(bloodGroup);
    }
    
    public List<RecipientProfile> findByLocation(String location) {
        return recipientProfileRepository.findByLocationContaining(location);
    }
    


    
    public RecipientProfile updateRecipientProfile(Long id, RecipientProfile updatedProfile) {
        return recipientProfileRepository.findById(id)
                .map(profile -> {
                    profile.setBloodGroup(updatedProfile.getBloodGroup());
                    profile.setLocation(updatedProfile.getLocation());
                    profile.setRequiredDate(updatedProfile.getRequiredDate());
                    return recipientProfileRepository.save(profile);
                })
                .orElseThrow(() -> new RuntimeException("Recipient profile not found with id: " + id));
    }
    
    public void deleteRecipientProfile(Long id) {
        if (!recipientProfileRepository.existsById(id)) {
            throw new RuntimeException("Recipient profile not found with id: " + id);
        }
        recipientProfileRepository.deleteById(id);
    }






}