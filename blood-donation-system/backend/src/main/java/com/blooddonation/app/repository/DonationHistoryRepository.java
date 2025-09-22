package com.blooddonation.app.repository;

import com.blooddonation.app.entity.DonationHistory;
import com.blooddonation.app.entity.DonorProfile;
import com.blooddonation.app.entity.RecipientProfile;
import com.blooddonation.app.entity.DonationRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DonationHistoryRepository extends JpaRepository<DonationHistory, Long> {
    
    @Query("SELECT dh FROM DonationHistory dh WHERE dh.donor = :donor ORDER BY dh.actionDate DESC")
    List<DonationHistory> findByDonor(@Param("donor") DonorProfile donor);
    
    @Query("SELECT dh FROM DonationHistory dh WHERE dh.recipient = :recipient ORDER BY dh.actionDate DESC")
    List<DonationHistory> findByRecipient(@Param("recipient") RecipientProfile recipient);
    
    @Query("SELECT dh FROM DonationHistory dh WHERE dh.action = :action ORDER BY dh.actionDate DESC")
    List<DonationHistory> findByAction(@Param("action") DonationHistory.HistoryAction action);
    
    @Query("SELECT dh FROM DonationHistory dh WHERE dh.donor.user.id = :userId ORDER BY dh.actionDate DESC")
    List<DonationHistory> findByDonorUserId(@Param("userId") Long userId);
    
    @Query("SELECT dh FROM DonationHistory dh WHERE dh.recipient.user.id = :userId ORDER BY dh.actionDate DESC")
    List<DonationHistory> findByRecipientUserId(@Param("userId") Long userId);
    
    @Query("SELECT dh FROM DonationHistory dh WHERE dh.donor.user.id = :userId OR dh.recipient.user.id = :userId ORDER BY dh.actionDate DESC")
    List<DonationHistory> findByUserId(@Param("userId") Long userId);
    
    @Query("SELECT dh FROM DonationHistory dh WHERE dh.actionDate BETWEEN :startDate AND :endDate ORDER BY dh.actionDate DESC")
    List<DonationHistory> findByActionDateBetween(@Param("startDate") LocalDateTime startDate, 
                                                  @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT dh FROM DonationHistory dh WHERE dh.donor.id = :donorId AND dh.action = :action ORDER BY dh.actionDate DESC")
    List<DonationHistory> findByDonorIdAndAction(@Param("donorId") Long donorId, 
                                                 @Param("action") DonationHistory.HistoryAction action);
    
    @Query("SELECT dh FROM DonationHistory dh WHERE dh.recipient.id = :recipientId AND dh.action = :action ORDER BY dh.actionDate DESC")
    List<DonationHistory> findByRecipientIdAndAction(@Param("recipientId") Long recipientId, 
                                                     @Param("action") DonationHistory.HistoryAction action);
    
    @Query("SELECT dh FROM DonationHistory dh ORDER BY dh.actionDate DESC")
    List<DonationHistory> findAllOrderByActionDateDesc();
    
    @Query("SELECT COUNT(dh) FROM DonationHistory dh WHERE dh.donor.id = :donorId AND dh.action = 'DONATION_COMPLETED'")
    Long countCompletedDonationsByDonorId(@Param("donorId") Long donorId);
    
    @Query("SELECT COUNT(dh) FROM DonationHistory dh WHERE dh.recipient.id = :recipientId AND dh.action = 'DONATION_COMPLETED'")
    Long countCompletedRequestsByRecipientId(@Param("recipientId") Long recipientId);
    
    @Query("SELECT dh FROM DonationHistory dh WHERE dh.bloodGroup = :bloodGroup ORDER BY dh.actionDate DESC")
    List<DonationHistory> findByBloodGroup(@Param("bloodGroup") DonorProfile.BloodGroup bloodGroup);
    
    @Query("SELECT COUNT(DISTINCT dh.donationRequest.id) FROM DonationHistory dh")
long countDistinctDonationRequests();


    // New method to find history entries by donation request
    @Query("SELECT dh FROM DonationHistory dh WHERE dh.donationRequest = :donationRequest ORDER BY dh.actionDate DESC")
    List<DonationHistory> findByDonationRequest(@Param("donationRequest") DonationRequest donationRequest);
}