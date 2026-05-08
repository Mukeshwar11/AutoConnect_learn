package com.autoconnect.repository;

import com.autoconnect.entity.Lead;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeadRepository extends JpaRepository<Lead, Long> {

    List<Lead> findByCustomer_CustomerId(Long customerId);
}
