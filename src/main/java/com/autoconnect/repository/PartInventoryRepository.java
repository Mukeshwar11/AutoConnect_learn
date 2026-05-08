package com.autoconnect.repository;

import com.autoconnect.entity.PartInventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PartInventoryRepository extends JpaRepository<PartInventory, Long> {
    Optional<PartInventory> findByPart_PartId(Long partId);
}