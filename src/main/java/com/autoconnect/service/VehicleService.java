package com.autoconnect.service;

import com.autoconnect.entity.Vehicle;
import com.autoconnect.repository.VehicleRepository;
import com.autoconnect.requestdto.VehicleRequestDTO;
import com.autoconnect.responsedto.VehicleResponseDTO;
import lombok.extern.slf4j.Slf4j; // Added Lombok logging
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j // Added class-level annotation
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    // Create
    public VehicleResponseDTO createVehicle(VehicleRequestDTO dto) {
        log.info("Starting creation of a new Vehicle record...");
        
        Vehicle vehicle = mapToEntity(dto);
        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        
        log.info("Successfully created Vehicle with ID: {}", savedVehicle.getVehicleId());
        return mapToResponse(savedVehicle);
    }

    // Read all
    public List<VehicleResponseDTO> getAllVehicles() {
        log.info("Fetching all vehicles from the inventory.");
        return vehicleRepository.findAll()
                .stream().map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Read by ID
    public VehicleResponseDTO getVehicleById(Long id) {
        log.info("Fetching Vehicle details for ID: {}", id);
        
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Fetch failed: Vehicle ID {} not found in database.", id);
                    return new RuntimeException("Vehicle not found");
                });
                
        return mapToResponse(vehicle);
    }

    // Read by VIN
    public VehicleResponseDTO getVehicleByVin(String vin) {
        log.info("Fetching Vehicle details for VIN: {}", vin);
        
        Vehicle vehicle = vehicleRepository.findByVin(vin)
                .orElseThrow(() -> {
                    log.error("Fetch failed: Vehicle with VIN {} not found in database.", vin);
                    return new RuntimeException("Vehicle not found");
                });
                
        return mapToResponse(vehicle);
    }

    // Read by Status
    public List<VehicleResponseDTO> getVehiclesByStatus(String status) {
        log.info("Fetching all vehicles with status: {}", status);
        return vehicleRepository.findByStatus(status)
                .stream().map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Update
    public VehicleResponseDTO updateVehicle(Long id, VehicleRequestDTO dto) {
        log.info("Starting update process for Vehicle ID: {}", id);
        
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Update failed: Vehicle ID {} not found in database.", id);
                    return new RuntimeException("Vehicle not found");
                });

        vehicle.setVin(dto.getVin());
        vehicle.setStockNumber(dto.getStockNumber());
        vehicle.setMake(dto.getMake());
        vehicle.setModel(dto.getModel());
        vehicle.setYear(dto.getYear());
        vehicle.setTrim(dto.getTrim());
        vehicle.setColor(dto.getColor());
        vehicle.setMileage(dto.getMileage());
        vehicle.setCondition(dto.getCondition());
        vehicle.setLocationId(dto.getLocationId());
        vehicle.setStatus(dto.getStatus());
        vehicle.setBasePrice(dto.getBasePrice());
        vehicle.setMsrp(dto.getMsrp());

        Vehicle updatedVehicle = vehicleRepository.save(vehicle);
        log.info("Successfully updated Vehicle ID: {}", id);
        
        return mapToResponse(updatedVehicle);
    }

    // Delete
    public void deleteVehicle(Long id) {
        log.info("Executing deletion for Vehicle ID: {}", id);
        vehicleRepository.deleteById(id);
        log.info("Successfully deleted Vehicle ID: {}", id);
    }

    // Mapping helpers (No logs needed here to prevent over-logging)
    private Vehicle mapToEntity(VehicleRequestDTO dto) {
        return Vehicle.builder()
                .vin(dto.getVin())
                .stockNumber(dto.getStockNumber())
                .make(dto.getMake())
                .model(dto.getModel())
                .year(dto.getYear())
                .trim(dto.getTrim())
                .color(dto.getColor())
                .mileage(dto.getMileage())
                .condition(dto.getCondition())
                .locationId(dto.getLocationId())
                .status(dto.getStatus())
                .basePrice(dto.getBasePrice())
                .msrp(dto.getMsrp())
                .build();
    }

    private VehicleResponseDTO mapToResponse(Vehicle vehicle) {
        return VehicleResponseDTO.builder()
                .vehicleId(vehicle.getVehicleId())
                .vin(vehicle.getVin())
                .stockNumber(vehicle.getStockNumber())
                .make(vehicle.getMake())
                .model(vehicle.getModel())
                .year(vehicle.getYear())
                .trim(vehicle.getTrim())
                .color(vehicle.getColor())
                .mileage(vehicle.getMileage())
                .condition(vehicle.getCondition())
                .locationId(vehicle.getLocationId())
                .status(vehicle.getStatus())
                .basePrice(vehicle.getBasePrice())
                .msrp(vehicle.getMsrp())
                .build();
    }
}