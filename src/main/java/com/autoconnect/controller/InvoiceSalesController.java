package com.autoconnect.controller;

import com.autoconnect.responsedto.InvoiceSalesResponseDTO;
import com.autoconnect.service.InvoiceSalesService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/invoices/sales")
@Slf4j
public class InvoiceSalesController {

    private final InvoiceSalesService service;

    public InvoiceSalesController(InvoiceSalesService service) {
        this.service = service;
    }

    @PostMapping("/deal/{dealId}")
    @PreAuthorize("hasAnyRole('FINANCE_OFFICER', 'ADMIN')")
    public ResponseEntity<InvoiceSalesResponseDTO> generateInvoice(
            @PathVariable Long dealId) {

        return new ResponseEntity<>(
                service.generateInvoiceFromDeal(dealId),
                HttpStatus.CREATED);
    }

    @PutMapping("/{invoiceId}/pay")
    @PreAuthorize("hasAnyRole('FINANCE_OFFICER', 'ADMIN')")
    public ResponseEntity<InvoiceSalesResponseDTO> payInvoice(
            @PathVariable Long invoiceId) {

        return ResponseEntity.ok(service.payInvoice(invoiceId));
    }
}
