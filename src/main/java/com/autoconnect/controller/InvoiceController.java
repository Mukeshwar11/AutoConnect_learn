package com.autoconnect.controller;

import com.autoconnect.entity.Invoice;
import com.autoconnect.service.InvoiceServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/invoices")
@Slf4j
public class InvoiceController {
    @Autowired
    private InvoiceServiceImpl invoiceService;



    @PostMapping("/generate/{workOrderId}")
    @PreAuthorize("hasAnyRole('SERVICE_ADVISOR', 'ADMIN')")
    public ResponseEntity<Invoice> generateInvoice(@PathVariable Long workOrderId) {
        log.info("Request received to generate invoice for Work Order ID: {}", workOrderId);
        Invoice invoice = invoiceService.generateServiceInvoice(workOrderId);
        return new ResponseEntity<>(invoice, HttpStatus.CREATED);
    }
    // ✅ ADDED: Endpoint to trigger the payment and close the job
    @PutMapping("/{invoiceId}/pay")
    @PreAuthorize("hasAnyRole('SERVICE_ADVISOR', 'ADMIN')")
    public ResponseEntity<Invoice> payInvoice(@PathVariable Long invoiceId) {
        log.info("API Hit: PUT /api/invoices/{}/pay - Processing customer payment", invoiceId);

        Invoice paidInvoice = invoiceService.processPayment(invoiceId);

        return ResponseEntity.ok(paidInvoice);
    }
}