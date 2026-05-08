package com.autoconnect.repository;

import com.autoconnect.entity.WorkOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long> {
    Optional<WorkOrder> findByAppointment_AppointmentId(Long appointmentId);
    List<WorkOrder> findByAssignedTechnician_UserId(Long technicianId);
}