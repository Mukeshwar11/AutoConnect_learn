package com.autoconnect.controller;

import com.autoconnect.requestdto.PartConsumptionRequestDTO;
import com.autoconnect.responsedto.PartConsumptionResponseDTO;
import com.autoconnect.service.PartConsumptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; // <-- Added Import
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/consumptions")
@RequiredArgsConstructor
@Slf4j // <-- Added Logger Annotation
public class PartConsumptionController {

    private final PartConsumptionService consumptionService;

    // ✅ CREATE: Technicians log the parts they pull from the inventory for a repair
    @PostMapping
    @PreAuthorize("hasRole('TECHNICIAN')")
    public PartConsumptionResponseDTO consume(
            @RequestBody PartConsumptionRequestDTO request) {

        // You can upgrade this log to print exact IDs if your DTO has them!
        // Example: log.info("API Hit: POST /consumptions - Technician consuming Part ID: {} for Work Order ID: {}", request.getPartId(), request.getWorkOrderId());
        log.info("API Hit: POST /consumptions - Technician is logging a new part consumption");

        return consumptionService.consume(request);
    }
}