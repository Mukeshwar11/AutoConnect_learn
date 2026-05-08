package com.autoconnect.repository;

import com.autoconnect.entity.PartConsumption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PartConsumptionRepository extends JpaRepository<PartConsumption, Long> {
    List<PartConsumption> findByWorkOrder_WorkOrderId(Long workOrderId);
    List<PartConsumption> findByPart_PartId(Long partId);
    List<PartConsumption> findByConsumedBy_UserId(Long userId);
}