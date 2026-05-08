package com.autoconnect.repository;

import com.autoconnect.entity.Customer;
import com.autoconnect.enums.CustomerStatus;
import com.autoconnect.enums.LoyaltyTier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByUserId(Long userId);

    List<Customer> findByNameContainingIgnoreCase(String name);

    List<Customer> findByStatus(CustomerStatus status);

    List<Customer> findByLoyaltyTier(LoyaltyTier loyaltyTier);
}