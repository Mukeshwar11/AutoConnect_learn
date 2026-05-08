package com.autoconnect.service;

import com.autoconnect.entity.Deal;
import com.autoconnect.entity.Invoice;
import com.autoconnect.entity.Payment;
import com.autoconnect.enums.DealStatus;
import com.autoconnect.repository.DealRepository;
import com.autoconnect.repository.InvoiceRepository;
import com.autoconnect.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; // <-- Added Logger Import
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j // <-- Added Logger Annotation
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final DealRepository dealRepository;

    @Transactional
    public Payment makePayment(Long invoiceId, Payment paymentRequest) {
        // Updated log to remove the non-existent method call
        log.info("Processing payment for Invoice ID: {}", invoiceId);

        // ... rest of your code remains the same
        // 1. Validate Invoice
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> {
                    log.error("Payment failed: Invoice ID {} not found in database", invoiceId);
                    return new RuntimeException("Invoice not found");
                });

        // 2. Process and Save Payment
        paymentRequest.setInvoiceId(invoiceId);
        paymentRequest.setCustomerId(invoice.getCustomerId());
        paymentRequest.setAmount(invoice.getTotalAmount()); // ✅ Fixed mapping
        paymentRequest.setStatus("SUCCESS");
        paymentRequest.setPaidAt(LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(paymentRequest);
        log.info("Payment SUCCESS: Transaction ID: {} recorded for Invoice: {}", savedPayment.getPaymentId(), invoiceId);

        // 3. Update Invoice Status
        invoice.setStatus("PAID");
        invoiceRepository.save(invoice);
        log.debug("Invoice ID: {} status updated to PAID", invoiceId);

        // 4. Close the Deal
        Deal deal = dealRepository.findById(invoice.getRelatedEntityId())
                .orElseThrow(() -> {
                    log.error("Critical Inconsistency: Payment processed for Invoice {}, but related Deal ID {} not found",
                            invoiceId, invoice.getRelatedEntityId());
                    return new RuntimeException("Deal not found");
                });

        deal.setStatus(DealStatus.COMPLETED);
        dealRepository.save(deal);

        log.info("✅ Deal Closed: Deal ID {} marked as COMPLETED following successful payment", deal.getDealId());

        return savedPayment;
    }
}