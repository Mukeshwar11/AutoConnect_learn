package com.autoconnect.service;

import com.autoconnect.entity.Deal;
import com.autoconnect.entity.Vehicle;
import com.autoconnect.enums.DealStatus;
import com.autoconnect.exception.ResourceNotFoundException;
import com.autoconnect.entity.InvoiceSales;
import com.autoconnect.repository.InvoiceSalesRepository;
import com.autoconnect.responsedto.InvoiceSalesResponseDTO;
import com.autoconnect.repository.DealRepository;
import com.autoconnect.repository.VehicleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
@Slf4j
public class InvoiceSalesServiceImpl implements InvoiceSalesService {

    private final InvoiceSalesRepository invoiceRepository;
    private final DealRepository dealRepository;
    private final VehicleRepository vehicleRepository;

    public InvoiceSalesServiceImpl(
            InvoiceSalesRepository invoiceRepository,
            DealRepository dealRepository,
            VehicleRepository vehicleRepository) {

        this.invoiceRepository = invoiceRepository;
        this.dealRepository = dealRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @Override
    @Transactional
    public InvoiceSalesResponseDTO generateInvoiceFromDeal(Long dealId) {

        Deal deal = dealRepository.findById(dealId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Deal not found with id: " + dealId));

        if (deal.getStatus() != DealStatus.APPROVED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invoice can be generated only for APPROVED deals"
            );
        }

        InvoiceSales invoice = new InvoiceSales();
        invoice.setDealId(deal.getDealId());
        invoice.setCustomerId(deal.getCustomerId());
        invoice.setSubtotal(deal.getFinalPrice());
        invoice.setTaxes(deal.getFinalPrice() * 0.18);
        invoice.setTotalAmount(invoice.getSubtotal() + invoice.getTaxes());

        return mapToDto(invoiceRepository.save(invoice));
    }

    // ✅ VEHICLE SOLD HERE ✅
    @Override
    @Transactional
    public InvoiceSalesResponseDTO payInvoice(Long invoiceId) {

        InvoiceSales invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Invoice not found with id: " + invoiceId));

        if ("PAID".equals(invoice.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invoice already paid"
            );
        }

        // ✅ Mark invoice as PAID
        invoice.setStatus("PAID");
        invoice.setPaidAt(LocalDateTime.now());

        // ✅ Fetch Deal
        Deal deal = dealRepository.findById(invoice.getDealId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Deal not found"));

        // ✅ Fetch Vehicle THROUGH QUOTE
        Vehicle vehicle = vehicleRepository.findById(
                deal.getQuote().getVehicleId()
        ).orElseThrow(() ->
                new ResourceNotFoundException("Vehicle not found"));

        // ✅ Mark vehicle as SOLD
        vehicle.setStatus("SOLD");
        vehicleRepository.save(vehicle);

        // ✅ Close Deal
        deal.setStatus(DealStatus.COMPLETED);
        dealRepository.save(deal);

        invoiceRepository.save(invoice);

        return mapToDto(invoice);
    }

    private InvoiceSalesResponseDTO mapToDto(InvoiceSales invoice) {

        InvoiceSalesResponseDTO dto = new InvoiceSalesResponseDTO();
        dto.setInvoiceId(invoice.getInvoiceId());
        dto.setDealId(invoice.getDealId());
        dto.setCustomerId(invoice.getCustomerId());
        dto.setTotalAmount(invoice.getTotalAmount());
        dto.setStatus(invoice.getStatus());
        dto.setIssuedAt(invoice.getIssuedAt());
        dto.setPaidAt(invoice.getPaidAt());
        return dto;
    }
}