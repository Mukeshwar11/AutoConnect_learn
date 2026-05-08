package com.autoconnect.controller;

import com.autoconnect.requestdto.WarrantyRequestDTO;
import com.autoconnect.responsedto.WarrantyResponseDTO;
import com.autoconnect.service.WarrantyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/warranties")
@CrossOrigin(origins = "*")
@Slf4j // This generates the logger automatically
public class WarrantyController {

    @Autowired
    private WarrantyService warrantyService;

    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN') or hasRole('FINANCE_OFFICER')")
    public ResponseEntity<WarrantyResponseDTO> addPolicy(@RequestBody WarrantyRequestDTO dto) {

        // Logger in action: Tracking who is adding a warranty
        log.info("API Hit: POST /api/warranties/add | Request to add warranty for Vehicle ID: {}", dto.getVehicleId());

        return ResponseEntity.ok(warrantyService.addWarrantyToVehicle(dto));
    }

    @GetMapping("/vehicle/{vehicleId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE_ADVISOR', 'FINANCE_OFFICER')")
    public ResponseEntity<List<WarrantyResponseDTO>> getWarrantiesForVehicle(@PathVariable Long vehicleId) {

        // Logger in action: Tracking warranty lookups
        log.info("API Hit: GET /api/warranties/vehicle/{} | Fetching warranties", vehicleId);

        return ResponseEntity.ok(warrantyService.getVehicleWarranties(vehicleId));
    }




}