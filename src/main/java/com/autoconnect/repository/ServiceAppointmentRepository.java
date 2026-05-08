package com.autoconnect.repository;

import com.autoconnect.entity.ServiceAppointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceAppointmentRepository extends JpaRepository<ServiceAppointment, Long> {
    List<ServiceAppointment> findByCustomer_CustomerId(Long customerId);
    List<ServiceAppointment> findByVehicle_VehicleId(Long vehicleId);
}