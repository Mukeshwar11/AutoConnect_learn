package com.autoconnect.service;

import com.autoconnect.requestdto.PartRequestDTO;
import com.autoconnect.responsedto.PartResponseDTO;
import com.autoconnect.entity.Part;
import com.autoconnect.enums.PartStatus;
import com.autoconnect.exception.ResourceNotFoundException; // <-- Upgraded Exception!
import com.autoconnect.repository.PartRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; // <-- Added Logger Import
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j // <-- The Logger!
public class PartService {

    private final PartRepository partRepository;

    // ✅ Create Part
    public PartResponseDTO createPart(PartRequestDTO request) {
        log.info("Creating new Part in catalog with Part Number: {}", request.getPartNumber());

        Part part = Part.builder()
                .partNumber(request.getPartNumber())
                .description(request.getDescription())
                .manufacturer(request.getManufacturer())
                .unitOfMeasure(request.getUnitOfMeasure())
                .cost(request.getCost())
                .retailPrice(request.getRetailPrice())
                .status(request.getStatus() != null ? request.getStatus() : PartStatus.ACTIVE)
                .build();

        Part savedPart = partRepository.save(part);
        log.info("Successfully created Part ID: {} ({})", savedPart.getPartId(), savedPart.getPartNumber());

        return mapToResponse(savedPart);
    }

    // ✅ Get Part by ID
    public PartResponseDTO getPart(Long partId) {
        log.info("Fetching details for Part ID: {}", partId);

        Part part = partRepository.findById(partId)
                .orElseThrow(() -> {
                    log.error("Fetch failed: Part ID {} not found in database", partId);
                    return new ResourceNotFoundException("Part not found with id: " + partId);
                });

        log.debug("Successfully retrieved Part ID: {}", partId);
        return mapToResponse(part);
    }

    // ✅ Update Part
    public PartResponseDTO updatePart(Long partId, PartRequestDTO request) {
        log.info("Attempting to update details for Part ID: {}", partId);

        Part part = partRepository.findById(partId)
                .orElseThrow(() -> {
                    log.error("Update failed: Part ID {} not found in database", partId);
                    return new ResourceNotFoundException("Part not found with id: " + partId);
                });

        part.setPartNumber(request.getPartNumber());
        part.setDescription(request.getDescription());
        part.setManufacturer(request.getManufacturer());
        part.setUnitOfMeasure(request.getUnitOfMeasure());
        part.setCost(request.getCost());
        part.setRetailPrice(request.getRetailPrice());
        part.setStatus(request.getStatus());

        Part updatedPart = partRepository.save(part);
        log.info("Successfully updated Part ID: {}", partId);

        return mapToResponse(updatedPart);
    }

    // ✅ Delete Part (soft delete)
    public void deletePart(Long partId) {
        log.info("Attempting to soft-delete Part ID: {}", partId);

        Part part = partRepository.findById(partId)
                .orElseThrow(() -> {
                    log.error("Delete failed: Part ID {} not found in database", partId);
                    return new ResourceNotFoundException("Part not found with id: " + partId);
                });

        part.setStatus(PartStatus.INACTIVE);
        partRepository.save(part);

        log.info("Successfully soft-deleted Part ID: {} (Status set to INACTIVE)", partId);
    }

    // ✅ Mapper
    private PartResponseDTO mapToResponse(Part part) {
        return PartResponseDTO.builder()
                .partId(part.getPartId())
                .partNumber(part.getPartNumber())
                .description(part.getDescription())
                .manufacturer(part.getManufacturer())
                .unitOfMeasure(part.getUnitOfMeasure())
                .cost(part.getCost())
                .retailPrice(part.getRetailPrice())
                .status(part.getStatus())
                .build();
    }
}