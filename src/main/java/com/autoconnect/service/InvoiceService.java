package com.autoconnect.service;

import com.autoconnect.entity.Deal;
import com.autoconnect.entity.Invoice;
import com.autoconnect.enums.DealStatus;
import com.autoconnect.repository.DealRepository;
import com.autoconnect.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; // <-- Added Logger Import
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j // <-- Added Logger Annotation
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final DealRepository dealRepository;

    /**
     * ✅ Generate invoice for an APPROVED deal
     */
    public Invoice generateInvoice(Long dealId) {
        log.info("Attempting to generate invoice for Deal ID: {}", dealId);

        Deal deal = dealRepository.findById(dealId)
                .orElseThrow(() -> {
                    log.error("Invoice generation failed: Deal ID {} not found", dealId);
                    return new RuntimeException("Deal not found with id: " + dealId);
                });

        if (deal.getStatus() != DealStatus.APPROVED) {
            log.warn("Invoice generation rejected: Deal ID {} is in status {}, but must be APPROVED", dealId, deal.getStatus());
            throw new IllegalStateException(
                    "Invoice can be generated only for APPROVED deals"
            );
        }

        Invoice invoice = new Invoice();
        invoice.setCustomerId(deal.getCustomerId());
        invoice.setRelatedEntityId(deal.getDealId());
        invoice.setSubtotal(deal.getFinalPrice());
        invoice.setTaxes(0.0); // TODO: Integrate with Tax Service later
        invoice.setTotalAmount(deal.getFinalPrice());
        invoice.setIssuedAt(LocalDateTime.now());
        invoice.setDueDate(LocalDateTime.now().plusDays(7));
        invoice.setStatus("GENERATED");

        Invoice savedInvoice = invoiceRepository.save(invoice);

        log.info("Successfully generated Invoice ID: {} for Deal ID: {}. Amount Due: {}",
                savedInvoice.getInvoiceId(), dealId, savedInvoice.getTotalAmount());

        return savedInvoice;
    }

    /**
     * ✅ Fetch invoice by ID (required for Postman verification)
     */
    public Invoice getInvoiceById(Long invoiceId) {
        log.info("Fetching details for Invoice ID: {}", invoiceId);

        return invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> {
                    log.error("Fetch failed: Invoice ID {} not found", invoiceId);
                    return new RuntimeException("Invoice not found with id: " + invoiceId);
                });
    }
}