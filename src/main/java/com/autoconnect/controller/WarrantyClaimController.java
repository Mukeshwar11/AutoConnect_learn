package com.autoconnect.controller;

import com.autoconnect.requestdto.WarrantyClaimRequestDTO;
import com.autoconnect.responsedto.WarrantyClaimResponseDTO;
import com.autoconnect.service.WarrantyClaimService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/warranty/claims")
@Slf4j
public class WarrantyClaimController {

    @Autowired
    private WarrantyClaimService claimService;

    @PostMapping("/submit")
    @PreAuthorize("hasAnyRole('SERVICE_ADVISOR', 'ADMIN')")
    public ResponseEntity<WarrantyClaimResponseDTO> submitClaim(@RequestBody WarrantyClaimRequestDTO dto) {
        log.info("API Hit: POST /api/warranty/claims/submit for Work Order: {}", dto.getWorkOrderId());

        WarrantyClaimResponseDTO response = claimService.submitClaim(dto);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{claimId}/oem-response")
    @PreAuthorize("hasAnyRole('ADMIN','FINANCE_OFFICER')")
    public ResponseEntity<WarrantyClaimResponseDTO> updateOemResponse(
            @PathVariable Long claimId,
            @RequestBody java.util.Map<String, Object> payload) { // Use @RequestBody Map here

        // Extract the values from the JSON body using the keys you'll use in Postman
        String newStatus = (String) payload.get("newStatus");
        String responseJSON = (String) payload.get("responseJSON");

        log.info("API Hit: PUT /api/warranty/claims/{}/oem-response - Status: {}", claimId, newStatus);

        // Call the service with the extracted data
        WarrantyClaimResponseDTO response = claimService.updateOEMResponse(claimId, responseJSON, newStatus);

        return ResponseEntity.ok(response);
    }

}