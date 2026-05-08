package com.autoconnect.service;

import com.autoconnect.entity.Deal;
import com.autoconnect.entity.Quote;
import com.autoconnect.enums.DealStatus;
import com.autoconnect.enums.QuoteStatus;
import com.autoconnect.repository.DealRepository;
import com.autoconnect.repository.QuoteRepository;
import com.autoconnect.requestdto.ApproveDealRequestDTO;
import com.autoconnect.responsedto.DealResponseDTO;
import lombok.extern.slf4j.Slf4j; // <-- Added Logger Import
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j // <-- Added Logger Annotation
public class DealServiceImpl implements DealService {

    private final DealRepository dealRepository;
    private final QuoteRepository quoteRepository;

    public DealServiceImpl(DealRepository dealRepository,
                           QuoteRepository quoteRepository) {
        this.dealRepository = dealRepository;
        this.quoteRepository = quoteRepository;
    }

    @Override
    @Transactional // Added this to ensure atomic creation/check
    public DealResponseDTO createDeal(Long quoteId, Long salesPersonId) {
        log.info("Attempting to create Deal from Quote ID: {} for Sales Person ID: {}", quoteId, salesPersonId);

        Quote quote = quoteRepository.findById(quoteId)
                .orElseThrow(() -> {
                    log.error("Deal creation failed: Quote ID {} not found", quoteId);
                    return new RuntimeException("Quote not found");
                });

        if (quote.getStatus() != QuoteStatus.ACCEPTED) {
            log.warn("Deal creation rejected: Quote ID {} is currently {}, but must be ACCEPTED", quoteId, quote.getStatus());
            throw new IllegalStateException(
                    "Deal can be created only from ACCEPTED quote");
        }

        if (dealRepository.findByQuote_QuoteId(quoteId) != null) {
            log.warn("Deal creation rejected: A Deal already exists for Quote ID: {}", quoteId);
            throw new IllegalStateException(
                    "Deal already exists for this quote");
        }

        Deal deal = new Deal();
        deal.setQuote(quote);
        deal.setCustomerId(quote.getCustomerId());
        deal.setSalesPersonId(salesPersonId);
        deal.setFinalPrice(quote.getTotalPrice());

        // ✅ IMPORTANT: initial status MUST be set
        deal.setStatus(DealStatus.PENDING_APPROVAL);

        Deal savedDeal = dealRepository.save(deal);
        log.info("Successfully created Deal ID: {} with status PENDING_APPROVAL", savedDeal.getDealId());

        return mapToDto(savedDeal);
    }

    @Override
    @Transactional
    public DealResponseDTO approveDeal(Long dealId,
                                       ApproveDealRequestDTO request) {
        log.info("Approval Request: Finance Officer ID {} is processing Deal ID: {}", request.getApprovedBy(), dealId);

        Deal deal = dealRepository.findById(dealId)
                .orElseThrow(() -> {
                    log.error("Approval failed: Deal ID {} not found", dealId);
                    return new RuntimeException("Deal not found");
                });

        if (deal.getStatus() != DealStatus.PENDING_APPROVAL) {
            log.warn("Approval rejected: Deal ID {} is in status {} (Required: PENDING_APPROVAL)", dealId, deal.getStatus());
            throw new IllegalStateException(
                    "Only PENDING_APPROVAL deals can be approved");
        }

        // ✅ FIX: NEVER take status from request
        deal.setStatus(DealStatus.APPROVED);
        deal.setApprovedBy(request.getApprovedBy());
        deal.setApprovedAt(LocalDateTime.now());

        Deal updatedDeal = dealRepository.save(deal);
        log.info("Deal ID: {} has been successfully APPROVED", dealId);

        return mapToDto(updatedDeal);
    }

    @Override
    public DealResponseDTO getDealById(Long dealId) {
        log.info("Fetching details for Deal ID: {}", dealId);
        return dealRepository.findById(dealId)
                .map(deal -> {
                    log.debug("Found Deal ID: {}", dealId);
                    return mapToDto(deal);
                })
                .orElseThrow(() -> {
                    log.error("Fetch failed: Deal ID {} not found", dealId);
                    return new RuntimeException("Deal not found");
                });
    }

    @Override
    public List<DealResponseDTO> getDealsBySalesPerson(Long salesPersonId) {
        log.info("Fetching all deals for Sales Person ID: {}", salesPersonId);
        List<Deal> deals = dealRepository.findBySalesPersonId(salesPersonId);
        log.info("Found {} deals for Sales Person ID: {}", deals.size(), salesPersonId);
        return deals.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<DealResponseDTO> getDealsByStatus(String status) {
        log.info("Fetching all deals with status: {}", status);
        try {
            DealStatus dealStatus = DealStatus.valueOf(status.toUpperCase());
            List<Deal> deals = dealRepository.findByStatus(dealStatus);
            log.info("Found {} deals with status: {}", deals.size(), dealStatus);
            return deals.stream()
                    .map(this::mapToDto)
                    .collect(Collectors.toList());
        } catch (IllegalArgumentException e) {
            log.error("Invalid Status requested: '{}'. Failed to parse Enum.", status);
            throw e;
        }
    }

    private DealResponseDTO mapToDto(Deal deal) {
        DealResponseDTO dto = new DealResponseDTO();
        dto.setDealId(deal.getDealId());
        dto.setStatus(deal.getStatus());
        dto.setApprovedBy(deal.getApprovedBy());
        dto.setApprovedAt(deal.getApprovedAt());
        return dto;
    }
}