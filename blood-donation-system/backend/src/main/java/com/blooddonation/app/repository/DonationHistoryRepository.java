package com.blooddonation.app.repository;

import com.blooddonation.app.entity.DonationHistory;
import com.blooddonation.app.entity.DonorProfile;
import com.blooddonation.app.entity.RecipientProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DonationHistoryRepository extends JpaRepository<DonationHistory, Long> {
    
    List<DonationHistory> findByDonor(DonorProfile donor);
    
    List<DonationHistory> findByRecipient(RecipientProfile recipient);
    
    List<DonationHistory> findByAction(DonationHistory.HistoryAction action);
    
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
}