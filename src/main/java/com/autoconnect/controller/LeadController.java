package com.autoconnect.controller;

import com.autoconnect.requestdto.LeadCreateRequestDTO;
import com.autoconnect.requestdto.LeadUpdateRequestDTO;
import com.autoconnect.responsedto.LeadResponseDTO;
import com.autoconnect.service.LeadService;
import lombok.extern.slf4j.Slf4j; // <-- Added Import
import org.springframework.security.access.prepost.PreAuthorize; // <-- Added Import
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/leads")
@Slf4j // <-- Added Logger Annotation
public class LeadController {

    private final LeadService leadService;

    public LeadController(LeadService leadService) {
        this.leadService = leadService;
    }

    // ✅ Create Lead: Sales Reps log new walk-ins or web inquiries
    @PostMapping
    @PreAuthorize("hasAnyRole('SALES_CONSULTANT', 'ADMIN')")
    public LeadResponseDTO createLead(
            @RequestBody LeadCreateRequestDTO request) {

        log.info("API Hit: POST /leads - Creating new lead for Customer ID: {}", request.getCustomerId());
        return leadService.createLead(request);
    }

    // ✅ Get Lead by ID: View specific inquiry details
    @GetMapping("/{leadId}")
    @PreAuthorize("hasAnyRole('SALES_CONSULTANT', 'ADMIN')")
    public LeadResponseDTO getLeadById(
            @PathVariable Long leadId) {

        log.info("API Hit: GET /leads/{} - Fetching lead details", leadId);
        return leadService.getLeadById(leadId);
    }

    // ✅ Get all Leads for a Customer: See a customer's entire inquiry history
    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasAnyRole('SALES_CONSULTANT', 'ADMIN')")
    public List<LeadResponseDTO> getLeadsByCustomer(
            @PathVariable Long customerId) {

        log.info("API Hit: GET /leads/customer/{} - Fetching all leads for customer", customerId);
        return leadService.getLeadsByCustomerId(customerId);
    }

    // ✅ Update Lead: Change status, assign to a new rep, or update notes
    @PatchMapping("/{leadId}")
    @PreAuthorize("hasAnyRole('SALES_CONSULTANT', 'ADMIN')")
    public LeadResponseDTO updateLead(
            @PathVariable Long leadId,
            @RequestBody LeadUpdateRequestDTO request) {

        log.info("API Hit: PATCH /leads/{} - Updating lead record", leadId);
        return leadService.updateLead(leadId, request);
    }
}