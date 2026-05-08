package com.autoconnect.service;

import com.autoconnect.entity.Vehicle;
import com.autoconnect.entity.Warranty;
import com.autoconnect.enums.WarrantyStatus;
import com.autoconnect.exception.ResourceNotFoundException;
import com.autoconnect.repository.VehicleRepository;
import com.autoconnect.repository.WarrantyRepository;
import com.autoconnect.requestdto.WarrantyRequestDTO;
import com.autoconnect.responsedto.WarrantyResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class WarrantyService {

    @Autowired private WarrantyRepository warrantyRepo;
    @Autowired private VehicleRepository vehicleRepo;

    @Transactional
    public WarrantyResponseDTO addWarrantyToVehicle(WarrantyRequestDTO dto) {
        log.info("Starting warranty assignment for Vehicle ID: {}", dto.getVehicleId());

        Vehicle vehicle = vehicleRepo.findById(dto.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found: " + dto.getVehicleId()));

        Warranty warranty = Warranty.builder()
                .vehicle(vehicle)
                .policyCode(dto.getPolicyCode())
                .coverageJSON(dto.getCoverageJSON())
                .startAt(dto.getStartAt())
                .endAt(dto.getEndAt())
                .status(WarrantyStatus.ACTIVE)
                .build();

        Warranty savedWarranty = warrantyRepo.save(warranty);
        log.info("Saved Warranty Policy to Vehicle ID: {}", dto.getVehicleId());

        return mapToResponse(savedWarranty);
    }

    public List<WarrantyResponseDTO> getVehicleWarranties(Long vehicleId) {
        if (!vehicleRepo.existsById(vehicleId)) {
            throw new ResourceNotFoundException("Vehicle not found: " + vehicleId);
        }
        return warrantyRepo.findByVehicle_VehicleId(vehicleId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private WarrantyResponseDTO mapToResponse(Warranty warranty) {
        return WarrantyResponseDTO.builder()
                .warrantyId(warranty.getWarrantyId())
                .vehicleId(warranty.getVehicle().getVehicleId())
                .policyCode(warranty.getPolicyCode())
                .coverageJSON(warranty.getCoverageJSON())
                .startAt(warranty.getStartAt())
                .endAt(warranty.getEndAt())
                .status(warranty.getStatus().name())
                .build();
    }
}