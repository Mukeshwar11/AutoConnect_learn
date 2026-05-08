package com.autoconnect.service;

import com.autoconnect.entity.Warranty;
import com.autoconnect.entity.WarrantyClaim;
import com.autoconnect.entity.WorkOrder;
import com.autoconnect.enums.ClaimStatus;
import com.autoconnect.enums.WarrantyStatus;
import com.autoconnect.exception.ResourceNotFoundException;
import com.autoconnect.repository.WarrantyClaimRepository;
import com.autoconnect.repository.WarrantyRepository;
import com.autoconnect.repository.WorkOrderRepository;
import com.autoconnect.requestdto.WarrantyClaimRequestDTO;
import com.autoconnect.responsedto.WarrantyClaimResponseDTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class WarrantyClaimService {

    @Autowired private WarrantyClaimRepository claimRepo;
    @Autowired private WorkOrderRepository workOrderRepo;
    @Autowired private WarrantyRepository warrantyRepo;

    @Transactional
    public WarrantyClaimResponseDTO submitClaim(WarrantyClaimRequestDTO dto) {
        log.info("Starting claim submission for Work Order ID: {}", dto.getWorkOrderId());

        WorkOrder workOrder = workOrderRepo.findById(dto.getWorkOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Work Order not found: " + dto.getWorkOrderId()));

        // FRAUD CHECK
        Optional<WarrantyClaim> existingClaim = claimRepo.findByWorkOrder_WorkOrderId(dto.getWorkOrderId());
        if (existingClaim.isPresent()) {
            throw new IllegalStateException("Claim already submitted for this Work Order.");
        }

        // EXPIRATION CHECK
        Long vehicleId = workOrder.getVehicle().getVehicleId();
        List<Warranty> vehicleWarranties = warrantyRepo.findByVehicle_VehicleId(vehicleId);

        Warranty activeWarranty = vehicleWarranties.stream()
                .filter(w -> w.getStatus() == WarrantyStatus.ACTIVE && w.getEndAt().isAfter(LocalDateTime.now()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Vehicle has no active warranty."));

        // BILL SPLIT MATH
        String category = dto.getRepairCategory() != null ? dto.getRepairCategory() : "default";
        double approvedClaimAmount = calculateApprovedClaimAmount(activeWarranty.getCoverageJSON(), category, dto.getClaimAmount());

        WarrantyClaim claim = WarrantyClaim.builder()
                .workOrder(workOrder)
                .vehicle(workOrder.getVehicle())
                .customer(workOrder.getAppointment().getCustomer())
                .warranty(activeWarranty) // ✅ ADDED THIS EXACT LINE
                .claimAmount(approvedClaimAmount)
                .submittedToOEMAt(LocalDateTime.now())
                .status(ClaimStatus.SUBMITTED)
                .build();

        WarrantyClaim savedClaim = claimRepo.save(claim);
        log.info("Submitted Claim ID: {}", savedClaim.getClaimId());

        return mapToResponse(savedClaim);
    }

    @Transactional
    public WarrantyClaimResponseDTO updateOEMResponse(Long claimId, String responseJSON, String newStatus) {
        WarrantyClaim claim = claimRepo.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found: " + claimId));

        claim.setResponseJSON(responseJSON);
        claim.setStatus(ClaimStatus.valueOf(newStatus.toUpperCase()));

        return mapToResponse(claimRepo.save(claim));
    }

    private double calculateApprovedClaimAmount(String coverageJSON, String partCategory, double totalAmount) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(coverageJSON);
            double coveragePercentage = rootNode.path(partCategory).asDouble(0.0);
            return totalAmount * coveragePercentage;
        } catch (Exception e) {
            log.error("Failed to parse JSON: {}", e.getMessage());
            return 0.0;
        }
    }

    private WarrantyClaimResponseDTO mapToResponse(WarrantyClaim claim) {
        return WarrantyClaimResponseDTO.builder()
                .claimId(claim.getClaimId())
                .workOrderId(claim.getWorkOrder().getWorkOrderId())
                .vehicleId(claim.getVehicle().getVehicleId())
                .customerId(claim.getCustomer().getCustomerId())
                .claimAmount(claim.getClaimAmount())
                .submittedToOEMAt(claim.getSubmittedToOEMAt())
                .responseJSON(claim.getResponseJSON())
                .status(claim.getStatus().name())
                .build();
    }
}