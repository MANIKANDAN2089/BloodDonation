package com.blooddonation.app.repository;

import com.blooddonation.app.entity.DonorProfile;
import com.blooddonation.app.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DonorProfileRepository extends JpaRepository<DonorProfile, Long> {
    
    @Query("SELECT dp FROM DonorProfile dp WHERE dp.user = :user")
    Optional<DonorProfile> findByUser(@Param("user") User user);
    
    @Query("SELECT dp FROM DonorProfile dp WHERE dp.user.id = :userId")
    Optional<DonorProfile> findByUserId(@Param("userId") Long userId);
    
    List<DonorProfile> findByBloodGroup(DonorProfile.BloodGroup bloodGroup);
    
    List<DonorProfile> findByLocation(String location);
    
    @Query("SELECT dp FROM DonorProfile dp WHERE dp.bloodGroup = :bloodGroup AND dp.location LIKE %:location%")
    List<DonorProfile> findByBloodGroupAndLocationContaining(@Param("bloodGroup") DonorProfile.BloodGroup bloodGroup, 
                                                             @Param("location") String location);
    
    @Query("SELECT dp FROM DonorProfile dp WHERE dp.location LIKE %:location%")
    List<DonorProfile> findByLocationContaining(@Param("location") String location);
    
    @Query("SELECT dp FROM DonorProfile dp WHERE dp.lastDonationDate IS NULL OR dp.lastDonationDate <= CURRENT_DATE - 90")
    List<DonorProfile> findEligibleDonors();
}