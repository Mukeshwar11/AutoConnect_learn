package com.autoconnect.controller;

import com.autoconnect.responsedto.QuoteResponseDTO;
import com.autoconnect.service.QuoteService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.autoconnect.requestdto.CreateQuoteRequestDTO;
import java.util.List;

@RestController
@RequestMapping("/quotes")
@Slf4j
public class QuoteController {

    private final QuoteService quoteService;

    public QuoteController(QuoteService quoteService) {
        this.quoteService = quoteService;
    }

    // =============================================================
    // ✅ CREATE QUOTE FROM LEAD (SUMMARY RESPONSE)
    // =============================================================
    @PostMapping("/from-lead/{leadId}")
    @PreAuthorize("hasAnyRole('SALES_CONSULTANT', 'ADMIN')")
    public QuoteResponseDTO createQuoteFromLead(@PathVariable Long leadId) {

        log.info("POST /quotes/from-lead/{} - Creating quote from lead", leadId);
        return quoteService.createQuoteFromLead(leadId);
    }

    // =============================================================
    // ✅ GET QUOTE BY ID (SUMMARY)
    // =============================================================
    @GetMapping("/{quoteId}")
    @PreAuthorize("hasAnyRole('SALES_CONSULTANT', 'FINANCE_OFFICER', 'ADMIN')")
    public QuoteResponseDTO getQuoteById(@PathVariable Long quoteId) {

        log.info("GET /quotes/{} - Fetching quote summary", quoteId);
        return quoteService.getQuoteById(quoteId);
    }

    // =============================================================
    // ✅ GET ALL QUOTES FOR A CUSTOMER
    // =============================================================
    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasAnyRole('SALES_CONSULTANT', 'FINANCE_OFFICER', 'ADMIN')")
    public List<QuoteResponseDTO> getQuotesByCustomer(@PathVariable Long customerId) {

        log.info("GET /quotes/customer/{} - Fetching customer quotes", customerId);
        return quoteService.getQuotesByCustomer(customerId);
    }

    // =============================================================
    // ✅ APPROVE QUOTE
    // =============================================================
    @PutMapping("/{quoteId}/approve")
    @PreAuthorize("hasAnyRole('SALES_CONSULTANT', 'FINANCE_OFFICER', 'ADMIN')")
    public QuoteResponseDTO approveQuote(@PathVariable Long quoteId) {

        log.info("PUT /quotes/{}/approve - Approving quote", quoteId);
        return quoteService.approveQuote(quoteId);
    }
    // =============================================================
// ✅ UPDATE QUOTE DETAILS (STEP 1)
// =============================================================
    @PutMapping("/{quoteId}")
    @PreAuthorize("hasAnyRole('SALES_CONSULTANT', 'FINANCE_OFFICER', 'ADMIN')")
    public QuoteResponseDTO updateQuote(
            @PathVariable Long quoteId,
            @RequestBody CreateQuoteRequestDTO request) {

        log.info("PUT /quotes/{} - Updating quote pricing details", quoteId);


        return quoteService.updateQuoteDetails(quoteId, request);
    }


}