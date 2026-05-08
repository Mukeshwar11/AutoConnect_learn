package com.autoconnect.controller;

import com.autoconnect.requestdto.VehicleRequestDTO;
import com.autoconnect.responsedto.VehicleResponseDTO;
import com.autoconnect.service.VehicleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; // Added Lombok logging
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vehicles")
@RequiredArgsConstructor
@Slf4j // Added class-level annotation
public class VehicleController {
    private final VehicleService vehicleService;
    // ✅ Create Vehicle (only Administrator)
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SALES_CONSULTANT','SERVICE_ADVISOR')")
    public ResponseEntity<VehicleResponseDTO> createVehicle(@RequestBody VehicleRequestDTO dto) {
        log.info("Received request to create a new vehicle record in the inventory.");
        return ResponseEntity.ok(vehicleService.createVehicle(dto));
    }

    // ✅ Get Vehicle by ID (Admin, Sales, Service, Finance, Compliance, Customer)
    @GetMapping("/{vehicleId}")
    @PreAuthorize("hasAnyRole('ADMIN','SALES_CONSULTANT','SERVICE_ADVISOR','FINANCE_OFFICER','COMPLIANCE_OFFICER','CUSTOMER')")
    public ResponseEntity<VehicleResponseDTO> getVehicle(@PathVariable Long vehicleId) {
        log.info("Received request to fetch Vehicle ID: {}", vehicleId);
        return ResponseEntity.ok(vehicleService.getVehicleById(vehicleId)); 
    }

    // ✅ Get All Vehicles (Admin, Sales, Service, Finance, Compliance, Customer)
    @GetMapping("/get-all")
    @PreAuthorize("hasAnyRole('ADMIN','SALES_CONSULTANT','SERVICE_ADVISOR','FINANCE_OFFICER','COMPLIANCE_OFFICER','CUSTOMER')")
    public ResponseEntity<List<VehicleResponseDTO>> getAllVehicles() {
        log.info("Received request to fetch the complete vehicle inventory.");
        return ResponseEntity.ok(vehicleService.getAllVehicles());
    }

    // ✅ Update Vehicle (only Administrator)
    @PutMapping("/{vehicleId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VehicleResponseDTO> updateVehicle(@PathVariable Long vehicleId,
                                                            @RequestBody VehicleRequestDTO dto) {
        log.info("Received request to update details for Vehicle ID: {}", vehicleId);
        return ResponseEntity.ok(vehicleService.updateVehicle(vehicleId, dto));
    }

    // ✅ Delete Vehicle (only Administrator)
    @DeleteMapping("/{vehicleId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteVehicle(@PathVariable Long vehicleId) {
        log.info("Received request to delete Vehicle ID: {} from the inventory.", vehicleId);
        vehicleService.deleteVehicle(vehicleId);
        return ResponseEntity.noContent().build();
    }
}