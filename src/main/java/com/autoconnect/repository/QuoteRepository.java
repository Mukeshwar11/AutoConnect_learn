package com.autoconnect.repository;

import com.autoconnect.entity.Quote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuoteRepository extends JpaRepository<Quote, Long> {

    List<Quote> findByCustomerId(Long customerId);

    List<Quote> findByCreatedBy(Long createdBy);
}