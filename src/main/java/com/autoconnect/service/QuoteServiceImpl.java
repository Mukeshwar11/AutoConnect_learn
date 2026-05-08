package com.autoconnect.service;

import com.autoconnect.entity.Customer;
import com.autoconnect.entity.Lead;
import com.autoconnect.entity.Quote;
import com.autoconnect.entity.User;
import com.autoconnect.entity.Vehicle;
import com.autoconnect.enums.LeadStatus;
import com.autoconnect.enums.QuoteStatus;
import com.autoconnect.exception.ResourceNotFoundException;
import com.autoconnect.repository.LeadRepository;
import com.autoconnect.repository.QuoteRepository;
import com.autoconnect.repository.VehicleRepository;
import com.autoconnect.responsedto.QuoteResponseDTO;
import com.autoconnect.security.CustomUserDetails;
import com.autoconnect.requestdto.CreateQuoteRequestDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class QuoteServiceImpl implements QuoteService {

    private final QuoteRepository quoteRepository;
    private final LeadRepository leadRepository;
    private final VehicleRepository vehicleRepository;

    public QuoteServiceImpl(
            QuoteRepository quoteRepository,
            LeadRepository leadRepository,
            VehicleRepository vehicleRepository
    ) {
        this.quoteRepository = quoteRepository;
        this.leadRepository = leadRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @Override
    @Transactional
    public QuoteResponseDTO createQuoteFromLead(Long leadId) {

        log.info("Starting Quote generation for Lead ID: {}", leadId);

        // 1️⃣ Fetch Lead
        Lead lead = leadRepository.findById(leadId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Lead not found with id: " + leadId));

        if (lead.getStatus() == LeadStatus.CLOSED || lead.getStatus() == LeadStatus.LOST) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot create quote for CLOSED or LOST lead"
            );
        }

        // 2️⃣ Get assigned Sales Consultant
        User salesConsultant = lead.getAssignedTo();
        if (salesConsultant == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Lead is not assigned to a sales consultant"
            );
        }

        // ✅ SECURITY CHECK (IMPORTANT)
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }

        CustomUserDetails currentUser = (CustomUserDetails) authentication.getPrincipal();

        if (!salesConsultant.getUserId().equals(currentUser.getUserId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only the assigned sales consultant can create a quote for this lead"
            );
        }

        Long createdByUserId = salesConsultant.getUserId();

        // 3️⃣ Fetch Vehicle
        Vehicle vehicle = lead.getVehicle();
        if (vehicle == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No vehicle linked to lead");
        }

        if (!"AVAILABLE".equalsIgnoreCase(vehicle.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Vehicle is already reserved and cannot be quoted again"
            );
        }

        // 4️⃣ Fetch Customer
        Customer customer = lead.getCustomer();
        if (customer == null) {
            throw new ResourceNotFoundException("Customer not found for lead");
        }

        // 5️⃣ Pricing
        double finalPrice = vehicle.getBasePrice();

        // 6️⃣ Create Quote
        Quote quote = new Quote();
        quote.setCustomerId(customer.getCustomerId());
        quote.setVehicleId(vehicle.getVehicleId());
        quote.setTotalPrice(finalPrice);
        quote.setExpiresAt(LocalDateTime.now().plusDays(7));
        quote.setCreatedBy(createdByUserId);
        quote.setStatus(QuoteStatus.CREATED);

        quote.setTradeInDetailsJson("{}");
        quote.setOptionsJson("{}");
        quote.setTaxesJson("{}");
        quote.setFeesJson("{}");

        // 7️⃣ Update states
        vehicle.setStatus("RESERVED");
        lead.setStatus(LeadStatus.QUALIFIED);

        vehicleRepository.save(vehicle);
        leadRepository.save(lead);

        Quote savedQuote = quoteRepository.save(quote);

        log.info("✅ Quote created successfully. Quote ID: {}", savedQuote.getQuoteId());

        return mapToDto(savedQuote);
    }

    @Override
    public QuoteResponseDTO getQuoteById(Long quoteId) {
        Quote quote = quoteRepository.findById(quoteId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Quote not found with id: " + quoteId));
        return mapToDto(quote);
    }

    @Override
    public List<QuoteResponseDTO> getQuotesByCustomer(Long customerId) {
        return quoteRepository.findByCustomerId(customerId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public QuoteResponseDTO approveQuote(Long quoteId) {

        Quote quote = quoteRepository.findById(quoteId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Quote not found with id: " + quoteId));

        if (quote.getStatus() != QuoteStatus.CREATED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only CREATED quotes can be approved"
            );
        }

        quote.setStatus(QuoteStatus.ACCEPTED);
        Quote approvedQuote = quoteRepository.save(quote);

        return mapToDto(approvedQuote);
    }
    @Override
    @Transactional
    public QuoteResponseDTO updateQuoteDetails(Long quoteId, CreateQuoteRequestDTO request) {

        Quote quote = quoteRepository.findById(quoteId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Quote not found with id: " + quoteId));

        // ✅ Only CREATED quotes can be updated
        if (quote.getStatus() != QuoteStatus.CREATED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only CREATED quotes can be updated"
            );
        }

        if (request.getTradeInDetailsJson() != null) {
            quote.setTradeInDetailsJson(request.getTradeInDetailsJson());
        }

        if (request.getOptionsJson() != null) {
            quote.setOptionsJson(request.getOptionsJson());
        }

        if (request.getTaxesJson() != null) {
            quote.setTaxesJson(request.getTaxesJson());
        }

        if (request.getFeesJson() != null) {
            quote.setFeesJson(request.getFeesJson());
        }

        // ✅ Optional: update expiry
        if (request.getExpiresAt() != null) {
            quote.setExpiresAt(request.getExpiresAt());
        }

        Quote updatedQuote = quoteRepository.save(quote);
        log.info("✅ Quote ID {} updated successfully", quoteId);

        return mapToDto(updatedQuote);
    }


    private QuoteResponseDTO mapToDto(Quote quote) {

        QuoteResponseDTO dto = new QuoteResponseDTO();
        dto.setQuoteId(quote.getQuoteId());
        dto.setCustomerId(quote.getCustomerId());
        dto.setVehicleId(quote.getVehicleId());

        dto.setTradeInDetailsJson(quote.getTradeInDetailsJson());
        dto.setOptionsJson(quote.getOptionsJson());
        dto.setTaxesJson(quote.getTaxesJson());
        dto.setFeesJson(quote.getFeesJson());

        dto.setTotalPrice(quote.getTotalPrice());
        dto.setExpiresAt(quote.getExpiresAt());
        dto.setCreatedBy(quote.getCreatedBy());
        dto.setStatus(quote.getStatus());

        return dto;
    }

}
