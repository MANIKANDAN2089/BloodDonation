package com.blooddonation.app.repository;

import com.blooddonation.app.entity.DonationRequest;
import com.blooddonation.app.entity.DonorProfile;
import com.blooddonation.app.entity.RecipientProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DonationRequestRepository extends JpaRepository<DonationRequest, Long> {
    
    @Query("SELECT dr FROM DonationRequest dr WHERE dr.donor = :donor")
    List<DonationRequest> findByDonor(@Param("donor") DonorProfile donor);
    
    @Query("SELECT dr FROM DonationRequest dr WHERE dr.recipient = :recipient")
    List<DonationRequest> findByRecipient(@Param("recipient") RecipientProfile recipient);
    
    @Query("SELECT dr FROM DonationRequest dr WHERE dr.status = :status")
    List<DonationRequest> findByStatus(@Param("status") DonationRequest.Status status);
    
    @Query("SELECT dr FROM DonationRequest dr WHERE dr.donor = :donor AND dr.status = :status")
    List<DonationRequest> findByDonorAndStatus(@Param("donor") DonorProfile donor, @Param("status") DonationRequest.Status status);
    
    @Query("SELECT dr FROM DonationRequest dr WHERE dr.recipient = :recipient AND dr.status = :status")
    List<DonationRequest> findByRecipientAndStatus(@Param("recipient") RecipientProfile recipient, @Param("status") DonationRequest.Status status);
    
    @Query("SELECT dr FROM DonationRequest dr WHERE dr.requestDate BETWEEN :startDate AND :endDate")
    List<DonationRequest> findByRequestDateBetween(@Param("startDate") LocalDateTime startDate, 
                                                   @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT dr FROM DonationRequest dr WHERE dr.donor.id = :donorId AND dr.status = :status")
    List<DonationRequest> findByDonorIdAndStatus(@Param("donorId") Long donorId, 
                                                 @Param("status") DonationRequest.Status status);
    
    @Query("SELECT dr FROM DonationRequest dr WHERE dr.recipient.id = :recipientId AND dr.status = :status")
    List<DonationRequest> findByRecipientIdAndStatus(@Param("recipientId") Long recipientId, 
                                                     @Param("status") DonationRequest.Status status);
    
    @Query("SELECT dr FROM DonationRequest dr ORDER BY dr.requestDate DESC")
    List<DonationRequest> findAllOrderByRequestDateDesc();
    
    @Query("SELECT dr FROM DonationRequest dr WHERE dr.status = 'PENDING' ORDER BY dr.requestDate ASC")
    List<DonationRequest> findPendingRequestsOrderByDate();
    
    @Query("SELECT dr FROM DonationRequest dr WHERE dr.status = 'PENDING' AND dr.donor IS NULL ORDER BY dr.requestDate ASC")
    List<DonationRequest> findAvailableRequestsForDonors();
    
    @Query("SELECT COUNT(dr) FROM DonationRequest dr WHERE dr.donor.id = :donorId AND dr.status = 'ACCEPTED'")
    Long countAcceptedDonationsByDonorId(@Param("donorId") Long donorId);
    
    @Query("SELECT COUNT(dr) FROM DonationRequest dr WHERE dr.recipient.id = :recipientId AND dr.status = 'ACCEPTED'")
    Long countAcceptedRequestsByRecipientId(@Param("recipientId") Long recipientId);
    
    @Query("SELECT dr FROM DonationRequest dr WHERE dr.donor.user.id = :userId")
    List<DonationRequest> findByDonorUserId(@Param("userId") Long userId);
    
    @Query("SELECT dr FROM DonationRequest dr WHERE dr.recipient.user.id = :userId")
    List<DonationRequest> findByRecipientUserId(@Param("userId") Long userId);
}