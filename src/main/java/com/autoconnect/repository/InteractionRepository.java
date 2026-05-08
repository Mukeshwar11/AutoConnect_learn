package com.autoconnect.repository;

import com.autoconnect.entity.Interaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InteractionRepository extends JpaRepository<Interaction, Long> {

    List<Interaction> findByCustomer_CustomerId(Long customerId);

    List<Interaction> findByCustomer_CustomerIdAndVisibleToCustomerTrue(Long customerId);
}
