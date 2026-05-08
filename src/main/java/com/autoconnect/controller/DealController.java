package com.autoconnect.controller;

import com.autoconnect.requestdto.ApproveDealRequestDTO;
import com.autoconnect.responsedto.DealResponseDTO;
import com.autoconnect.service.DealService;
import lombok.extern.slf4j.Slf4j; // <-- Added Logger Import
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/deals")
@Slf4j // <-- Added Logger Annotation
public class DealController {

    private final DealService dealService;

    public DealController(DealService dealService) {
        this.dealService = dealService;
    }

    // ✅ CREATE: Sales Consultants move a customer from "Interested" to "Buying"
    @PostMapping("/quote/{quoteId}")
    @PreAuthorize("hasAnyRole('SALES_CONSULTANT', 'ADMIN')")
    public DealResponseDTO createDeal(
            @PathVariable Long quoteId,
            @RequestParam Long salesPersonId) {

        log.info("API Hit: POST /deals/quote/{} - Sales Consultant ID: {} is initiating a new Deal", quoteId, salesPersonId);
        return dealService.createDeal(quoteId, salesPersonId);
    }

    // ✅ UPDATE: Finance Officers have the final say on the numbers
    @PutMapping("/{dealId}/approve")
    @PreAuthorize("hasAnyRole('FINANCE_OFFICER', 'ADMIN')")
    public DealResponseDTO approveDeal(
            @PathVariable Long dealId,
            @RequestBody ApproveDealRequestDTO request) {

        log.info("API Hit: PUT /deals/{}/approve - Finance Officer ID: {} is processing approval/rejection", dealId, request.getApprovedBy());
        return dealService.approveDeal(dealId, request);
    }

    // ✅ READ: View specific deal details
    @GetMapping("/{dealId}")
    @PreAuthorize("hasAnyRole('SALES_CONSULTANT', 'FINANCE_OFFICER', 'ADMIN', 'AUDITOR')")
    public DealResponseDTO getDeal(@PathVariable Long dealId) {

        log.info("API Hit: GET /deals/{} - Fetching deal details", dealId);
        return dealService.getDealById(dealId);
    }

    // ✅ READ: Performance tracking for Sales Reps
    @GetMapping("/salesperson/{salesPersonId}")
    @PreAuthorize("hasAnyRole('SALES_CONSULTANT', 'ADMIN', 'AUDITOR')")
    public List<DealResponseDTO> getDealsBySalesPerson(
            @PathVariable Long salesPersonId) {

        log.info("API Hit: GET /deals/salesperson/{} - Fetching deals for salesperson performance review", salesPersonId);
        return dealService.getDealsBySalesPerson(salesPersonId);
    }

    // ✅ READ: Pipeline management by Status (PENDING, APPROVED, etc.)
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('FINANCE_OFFICER', 'ADMIN', 'AUDITOR')")
    public List<DealResponseDTO> getDealsByStatus(
            @PathVariable String status) {

        log.info("API Hit: GET /deals/status/{} - Fetching deal pipeline by status", status);
        return dealService.getDealsByStatus(status);
    }
}