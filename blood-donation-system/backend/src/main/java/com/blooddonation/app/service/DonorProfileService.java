package com.blooddonation.app.service;

import com.blooddonation.app.entity.DonorProfile;
import com.blooddonation.app.entity.User;
import com.blooddonation.app.repository.DonorProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class DonorProfileService {
    
    @Autowired
    private DonorProfileRepository donorProfileRepository;
    
    public DonorProfile createDonorProfile(DonorProfile donorProfile) {
        return donorProfileRepository.save(donorProfile);
    }
    
    public Optional<DonorProfile> findById(Long id) {
        return donorProfileRepository.findById(id);
    }
    
    public Optional<DonorProfile> findByUser(User user) {
        return donorProfileRepository.findByUser(user);
    }
    
    public Optional<DonorProfile> findByUserId(Long userId) {
        return donorProfileRepository.findByUserId(userId);
    }
    
    public List<DonorProfile> findAll() {
        return donorProfileRepository.findAll();
    }
    
    public List<DonorProfile> findByBloodGroup(DonorProfile.BloodGroup bloodGroup) {
        return donorProfileRepository.findByBloodGroup(bloodGroup);
    }
    
    public List<DonorProfile> findByLocation(String location) {
        return donorProfileRepository.findByLocationContaining(location);
    }
    
    public List<DonorProfile> findCompatibleDonors(DonorProfile.BloodGroup requiredBloodGroup, String location) {
        List<DonorProfile.BloodGroup> compatibleBloodGroups = getCompatibleBloodGroups(requiredBloodGroup);
        
        return donorProfileRepository.findAll().stream()
                .filter(donor -> compatibleBloodGroups.contains(donor.getBloodGroup()))
                .filter(donor -> location == null || donor.getLocation().toLowerCase().contains(location.toLowerCase()))
                .filter(this::isDonorEligible)
                .toList();
    }
    
    public List<DonorProfile> findEligibleDonors() {
        return donorProfileRepository.findEligibleDonors();
    }
    
    public DonorProfile updateDonorProfile(Long id, DonorProfile updatedProfile) {
        return donorProfileRepository.findById(id)
                .map(profile -> {
                    profile.setBloodGroup(updatedProfile.getBloodGroup());
                    profile.setLocation(updatedProfile.getLocation());
                    profile.setLastDonationDate(updatedProfile.getLastDonationDate());
                    return donorProfileRepository.save(profile);
                })
                .orElseThrow(() -> new RuntimeException("Donor profile not found with id: " + id));
    }
    
    public void deleteDonorProfile(Long id) {
        if (!donorProfileRepository.existsById(id)) {
            throw new RuntimeException("Donor profile not found with id: " + id);
        }
        donorProfileRepository.deleteById(id);
    }
    
    public void updateLastDonationDate(Long donorId, LocalDate donationDate) {
        donorProfileRepository.findById(donorId)
                .ifPresentOrElse(
                    donor -> {
                        donor.setLastDonationDate(donationDate);
                        donorProfileRepository.save(donor);
                    },
                    () -> {
                        throw new RuntimeException("Donor profile not found with id: " + donorId);
                    }
                );
    }
    
    public boolean isDonorEligible(DonorProfile donor) {
        if (donor.getLastDonationDate() == null) {
            return true; // Never donated before
        }
        
        LocalDate lastDonation = donor.getLastDonationDate();
        LocalDate eligibleDate = lastDonation.plusDays(90); // 3 months gap required
        return LocalDate.now().isAfter(eligibleDate) || LocalDate.now().isEqual(eligibleDate);
    }
    
    public List<DonorProfile.BloodGroup> getCompatibleBloodGroups(DonorProfile.BloodGroup requiredBloodGroup) {
        return switch (requiredBloodGroup) {
            case A_POSITIVE -> List.of(DonorProfile.BloodGroup.A_POSITIVE, DonorProfile.BloodGroup.A_NEGATIVE, 
                                     DonorProfile.BloodGroup.O_POSITIVE, DonorProfile.BloodGroup.O_NEGATIVE);
            case A_NEGATIVE -> List.of(DonorProfile.BloodGroup.A_NEGATIVE, DonorProfile.BloodGroup.O_NEGATIVE);
            case B_POSITIVE -> List.of(DonorProfile.BloodGroup.B_POSITIVE, DonorProfile.BloodGroup.B_NEGATIVE, 
                                     DonorProfile.BloodGroup.O_POSITIVE, DonorProfile.BloodGroup.O_NEGATIVE);
            case B_NEGATIVE -> List.of(DonorProfile.BloodGroup.B_NEGATIVE, DonorProfile.BloodGroup.O_NEGATIVE);
            case AB_POSITIVE -> List.of(DonorProfile.BloodGroup.values()); // Universal recipient
            case AB_NEGATIVE -> List.of(DonorProfile.BloodGroup.A_NEGATIVE, DonorProfile.BloodGroup.B_NEGATIVE, 
                                      DonorProfile.BloodGroup.AB_NEGATIVE, DonorProfile.BloodGroup.O_NEGATIVE);
            case O_POSITIVE -> List.of(DonorProfile.BloodGroup.O_POSITIVE, DonorProfile.BloodGroup.O_NEGATIVE);
            case O_NEGATIVE -> List.of(DonorProfile.BloodGroup.O_NEGATIVE);
        };
    }
    
    public long getTotalDonorsCount() {
        return donorProfileRepository.count();
    }
    
    public long getEligibleDonorsCount() {
        return donorProfileRepository.findEligibleDonors().size();
    }
}