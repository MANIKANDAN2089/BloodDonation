package com.blooddonation.app.repository;

import com.blooddonation.app.entity.DonorProfile;
import com.blooddonation.app.entity.RecipientProfile;
import com.blooddonation.app.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RecipientProfileRepository extends JpaRepository<RecipientProfile, Long> {
    
    @Query("SELECT rp FROM RecipientProfile rp WHERE rp.user = :user")
    Optional<RecipientProfile> findByUser(@Param("user") User user);
    
    @Query("SELECT rp FROM RecipientProfile rp WHERE rp.user.id = :userId")
    Optional<RecipientProfile> findByUserId(@Param("userId") Long userId);
    
    List<RecipientProfile> findByBloodGroup(DonorProfile.BloodGroup bloodGroup);
    
    List<RecipientProfile> findByLocation(String location);
    
    @Query("SELECT rp FROM RecipientProfile rp WHERE rp.bloodGroup = :bloodGroup AND rp.location LIKE %:location%")
    List<RecipientProfile> findByBloodGroupAndLocationContaining(@Param("bloodGroup") DonorProfile.BloodGroup bloodGroup, 
                                                                 @Param("location") String location);
    
    @Query("SELECT rp FROM RecipientProfile rp WHERE rp.location LIKE %:location%")
    List<RecipientProfile> findByLocationContaining(@Param("location") String location);
    
    @Query("SELECT rp FROM RecipientProfile rp WHERE rp.requiredDate BETWEEN :startDate AND :endDate")
    List<RecipientProfile> findByRequiredDateBetween(@Param("startDate") LocalDate startDate, 
                                                     @Param("endDate") LocalDate endDate);
    
    @Query("SELECT rp FROM RecipientProfile rp WHERE rp.requiredDate >= CURRENT_DATE ORDER BY rp.requiredDate ASC")
    List<RecipientProfile> findUpcomingRequests();
}