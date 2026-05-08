package com.autoconnect.repository;

import com.autoconnect.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    // Custom query to find a car by its unique VIN
    Optional<Vehicle> findByVin(String vin);

    // Custom query to filter inventory (e.g., all "AVAILABLE" cars)
    List<Vehicle> findByStatus(String status);
}