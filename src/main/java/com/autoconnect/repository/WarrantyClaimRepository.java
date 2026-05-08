package com.autoconnect.repository;

import com.autoconnect.entity.WarrantyClaim;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WarrantyClaimRepository extends JpaRepository<WarrantyClaim, Long> {
    // Crucial for the Fraud Check!
    Optional<WarrantyClaim> findByWorkOrder_WorkOrderId(Long workOrderId);
}