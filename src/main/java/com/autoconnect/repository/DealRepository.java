package com.autoconnect.repository;

import com.autoconnect.entity.Deal;
import com.autoconnect.enums.DealStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DealRepository extends JpaRepository<Deal, Long> {

    /**
     * Find Deal by Quote ID (one Quote -> one Deal)
     */
    Deal findByQuote_QuoteId(Long quoteId);

    /**
     * Find all Deals handled by a Sales Person
     */
    List<Deal> findBySalesPersonId(Long salesPersonId);

    /**
     * Find all Deals by status
     */
    List<Deal> findByStatus(DealStatus status);
}