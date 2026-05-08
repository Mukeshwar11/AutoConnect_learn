package com.autoconnect.service;

import com.autoconnect.entity.*;
import com.autoconnect.requestdto.PartJsonDTO;
import com.autoconnect.responsedto.InvoiceLineItemDTO;
import com.autoconnect.repository.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional; // ✅ ADDED: Needed for the warranty check
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class InvoiceServiceImpl {

    private final InvoiceRepository invoiceRepo;
    private final WorkOrderRepository workOrderRepo;
    private final PartRepository partRepo;
    private final ServiceAppointmentRepository appointmentRepo;
    private final WarrantyClaimRepository warrantyClaimRepo; // ✅ ADDED: To check for warranty
    private final ObjectMapper objectMapper;

    private static final double TAX_RATE = 0.18;
    private static final double LABOR_RATE = 300.0;

    @Transactional
    public Invoice generateServiceInvoice(Long workOrderId) {
        log.info("Generating final invoice for Work Order: {}", workOrderId);

        WorkOrder wo = workOrderRepo.findById(workOrderId)
                .orElseThrow(() -> new RuntimeException("Work Order not found"));

        List<InvoiceLineItemDTO> items = new ArrayList<>();
        double partsSubtotal = 0.0;

        // 1. Process Parts from JSON
        try {
            String partsJson = wo.getPartsRequiredJSON();
            if (partsJson != null && !partsJson.equals("[]")) {
                List<PartJsonDTO> requestedParts = objectMapper.readValue(partsJson, new TypeReference<List<PartJsonDTO>>() {});

                for (PartJsonDTO item : requestedParts) {
                    Part part = partRepo.findByPartNumber(item.getPartNumber())
                            .orElseThrow(() -> new RuntimeException("Part not found: " + item.getPartNumber()));

                    double lineTotal = item.getQuantity() * part.getRetailPrice();
                    partsSubtotal += lineTotal;
                    items.add(new InvoiceLineItemDTO("PART", part.getPartNumber(), item.getQuantity(), part.getRetailPrice(), lineTotal));
                }
            }
        } catch (Exception e) {
            log.error("Error parsing parts JSON: {}", e.getMessage());
        }

        // 2. Calculate Labor
        double laborHours = wo.getEstimatedHours() != null ? wo.getEstimatedHours() : 0.0;
        double laborCharge = laborHours * LABOR_RATE;
        items.add(new InvoiceLineItemDTO("LABOR", "Service Labor (" + laborHours + " hrs)", 1, laborCharge, laborCharge));

        // ✅ ADDED: WARRANTY DISCOUNT LOGIC
        double grossSubtotal = partsSubtotal + laborCharge;
        double warrantyDiscount = 0.0;

        Optional<WarrantyClaim> claimOpt = warrantyClaimRepo.findByWorkOrder_WorkOrderId(workOrderId);

        // If a claim exists and OEM approved it, apply the discount
        if (claimOpt.isPresent() && "APPROVED".equalsIgnoreCase(claimOpt.get().getStatus().name())) {
            warrantyDiscount = claimOpt.get().getClaimAmount();
            items.add(new InvoiceLineItemDTO("DISCOUNT", "Approved Warranty Coverage", 1, -warrantyDiscount, -warrantyDiscount));
            log.info("Applied Warranty Discount of ₹{} to Work Order {}", warrantyDiscount, workOrderId);
        }

        // 3. Final Calculations
        double finalSubtotal = Math.max(0.0, grossSubtotal - warrantyDiscount); // ✅ CHANGED: Prevents negative bills
        double taxes = finalSubtotal * TAX_RATE;

        try {
            Invoice invoice = Invoice.builder()
                    .customerId(wo.getAppointment().getCustomer().getUserId())
                    .relatedEntityId(workOrderId)
                    .lineItemsJson(objectMapper.writeValueAsString(items))
                    .subtotal(finalSubtotal) // ✅ CHANGED: Saving the discounted subtotal
                    .taxes(taxes)
                    .totalAmount(finalSubtotal + taxes)
                    .invoiceURI("/api/invoices/download/" + UUID.randomUUID())
                    .build();

            return invoiceRepo.save(invoice);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate invoice JSON snapshot");
        }
    }

    // ✅ Process Payment remains exactly how you had it
    @Transactional
    public Invoice processPayment(Long invoiceId) {
        log.info("Processing payment for Invoice ID: {}", invoiceId);

        // 1. Fetch the Invoice
        Invoice invoice = invoiceRepo.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found with ID: " + invoiceId));

        if ("PAID".equals(invoice.getStatus())) {
            throw new IllegalStateException("This invoice has already been paid!");
        }

        // 2. Mark Invoice as PAID
        invoice.setStatus("PAID");
        Invoice savedInvoice = invoiceRepo.save(invoice);

        // 3. Fetch linked Work Order and mark as COMPLETED
        WorkOrder workOrder = workOrderRepo.findById(invoice.getRelatedEntityId())
                .orElseThrow(() -> new RuntimeException("Linked Work Order not found"));
        workOrder.setStatus("COMPLETED");
        workOrderRepo.save(workOrder);

        // 4. Close the Service Appointment
        ServiceAppointment appointment = workOrder.getAppointment();
        appointment.setStatus("CLOSED");
        appointmentRepo.save(appointment);

        log.info("Payment successful. Work Order {} is now COMPLETED.", workOrder.getWorkOrderId());
        return savedInvoice;
    }
}