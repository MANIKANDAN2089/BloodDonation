package com.blooddonation.app.repository;

import com.blooddonation.app.entity.BloodInventory;
import com.blooddonation.app.entity.DonorProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BloodInventoryRepository extends JpaRepository<BloodInventory, Long> {
    
    Optional<BloodInventory> findByBloodGroup(DonorProfile.BloodGroup bloodGroup);
    
    @Query("SELECT bi FROM BloodInventory bi WHERE bi.quantity > 0")
    List<BloodInventory> findAvailableInventory();
    
    @Query("SELECT bi FROM BloodInventory bi WHERE bi.quantity <= :threshold")
    List<BloodInventory> findLowStockInventory(@Param("threshold") Integer threshold);
    
    @Query("SELECT bi FROM BloodInventory bi WHERE bi.quantity = 0")
    List<BloodInventory> findOutOfStockInventory();
    
    @Query("SELECT bi FROM BloodInventory bi WHERE bi.bloodGroup = :bloodGroup AND bi.quantity >= :requiredQuantity")
    Optional<BloodInventory> findByBloodGroupWithSufficientQuantity(@Param("bloodGroup") DonorProfile.BloodGroup bloodGroup, 
                                                                   @Param("requiredQuantity") Integer requiredQuantity);
    
    @Query("SELECT SUM(bi.quantity) FROM BloodInventory bi")
    Long getTotalInventoryQuantity();
    
    @Query("SELECT COUNT(bi) FROM BloodInventory bi WHERE bi.quantity > 0")
    Long getAvailableBloodGroupCount();
}