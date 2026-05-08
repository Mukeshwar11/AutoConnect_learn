package com.autoconnect.service;

import com.autoconnect.entity.Part;
import com.autoconnect.entity.PartInventory;
import com.autoconnect.exception.InventoryException;
import com.autoconnect.repository.PartInventoryRepository;
import com.autoconnect.repository.PartRepository;
import com.autoconnect.requestdto.PartInventoryRequestDTO;
import com.autoconnect.responsedto.PartInventoryResponseDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; // <-- Added Logger Import
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j // <-- The Logger!
public class PartInventoryService {

    private final PartInventoryRepository inventoryRepository;
    private final PartRepository partRepository;

    private static final int DEFAULT_REORDER_POINT = 3;
    private static final int AUTO_REPLENISH_QTY = 10;

    /* ✅ CREATE INVENTORY */
    public PartInventoryResponseDTO createInventory(PartInventoryRequestDTO request) {
        log.info("Creating initial inventory record for Part ID: {} at Location: {}", request.getPartId(), request.getLocationId());

        Part part = partRepository.findById(request.getPartId())
                .orElseThrow(() -> {
                    log.error("Inventory creation failed: Part ID {} not found in database", request.getPartId());
                    return new InventoryException("Part not found with ID: " + request.getPartId());
                });

        PartInventory inventory = PartInventory.builder()
                .part(part)
                .locationId(request.getLocationId())
                .quantityOnHand(request.getQuantityOnHand())
                .quantityReserved(0)
                .reorderPoint(DEFAULT_REORDER_POINT)
                .lastUpdatedAt(LocalDateTime.now())
                .build();

        PartInventory savedInventory = inventoryRepository.save(inventory);
        log.info("Successfully established inventory for Part ID: {}", request.getPartId());

        return toResponseDTO(savedInventory);
    }

    /* ✅ GET INVENTORY */
    public PartInventoryResponseDTO getInventory(Long partId) {
        log.info("Fetching current stock levels for Part ID: {}", partId);

        PartInventory inventory = inventoryRepository
                .findByPart_PartId(partId)
                .orElseThrow(() -> {
                    log.warn("Inventory fetch failed: No inventory record found for Part ID {}", partId);
                    return new InventoryException("Inventory not found for Part ID: " + partId);
                });

        return toResponseDTO(inventory);
    }

    /* ✅ RESERVE STOCK (called from WorkOrderService) */
    @Transactional
    public void reserveStock(Long partId, int quantity) {
        log.info("Attempting to reserve {} units of Part ID: {}", quantity, partId);

        PartInventory inventory = inventoryRepository
                .findByPart_PartId(partId)
                .orElseThrow(() -> {
                    log.error("Reservation failed: No inventory record found for Part ID {}", partId);
                    return new InventoryException("Inventory not found for Part ID: " + partId);
                });

        int available = inventory.getQuantityOnHand() - inventory.getQuantityReserved();

        if (quantity > available) {
            log.warn("Reservation rejected: Insufficient stock for Part ID: {}. Requested: {}, Available: {}", partId, quantity, available);
            throw new InventoryException("Insufficient stock to reserve for Part ID: " + partId);
        }

        inventory.setQuantityReserved(
                inventory.getQuantityReserved() + quantity
        );
        inventory.setLastUpdatedAt(LocalDateTime.now());

        inventoryRepository.save(inventory);
        log.info("Successfully reserved {} units of Part ID: {}. Total currently reserved: {}", quantity, partId, inventory.getQuantityReserved());
    }

    /* ✅ CONSUME STOCK (called from PartConsumptionService) */
    @Transactional
    public void consumeStock(Long partId, int quantity) {
        log.info("Technician is attempting to consume {} reserved units of Part ID: {}", quantity, partId);

        PartInventory inventory = inventoryRepository
                .findByPart_PartId(partId)
                .orElseThrow(() -> {
                    log.error("Consumption failed: No inventory record found for Part ID {}", partId);
                    return new InventoryException("Inventory not found for Part ID: " + partId);
                });

        if (quantity > inventory.getQuantityReserved()) {
            log.warn("Consumption rejected: Technician tried to consume {} units, but only {} are reserved for Part ID: {}", quantity, inventory.getQuantityReserved(), partId);
            throw new InventoryException("Cannot consume more than reserved for Part ID: " + partId);
        }

        inventory.setQuantityReserved(
                inventory.getQuantityReserved() - quantity
        );
        inventory.setQuantityOnHand(
                inventory.getQuantityOnHand() - quantity
        );

        log.info("Successfully consumed {} units of Part ID: {}. New Stock on Hand: {}", quantity, partId, inventory.getQuantityOnHand());

        /* ✅ AUTO REORDER */
        if (inventory.getQuantityOnHand() <= inventory.getReorderPoint()) {
            log.warn("🚨 STOCK ALERT: Part ID {} has dropped to/below reorder point (Current: {}, Point: {}). Triggering auto-replenish!",
                    partId, inventory.getQuantityOnHand(), inventory.getReorderPoint());

            inventory.setQuantityOnHand(
                    inventory.getQuantityOnHand() + AUTO_REPLENISH_QTY
            );

            log.info("✅ Auto-replenishment complete! Added {} units. New Stock on Hand for Part ID {}: {}",
                    AUTO_REPLENISH_QTY, partId, inventory.getQuantityOnHand());
        }

        inventory.setLastUpdatedAt(LocalDateTime.now());
        inventoryRepository.save(inventory);
    }

    /* ✅ ENTITY → DTO */
    private PartInventoryResponseDTO toResponseDTO(PartInventory inventory) {

        int availableQty =
                inventory.getQuantityOnHand() - inventory.getQuantityReserved();

        return PartInventoryResponseDTO.builder()
                .invId(inventory.getInvId())
                .partId(inventory.getPart().getPartId())
                .partNumber(inventory.getPart().getPartNumber())
                .description(inventory.getPart().getDescription())
                .locationId(inventory.getLocationId())
                .quantityOnHand(inventory.getQuantityOnHand())
                .quantityReserved(inventory.getQuantityReserved())
                .availableQuantity(availableQty)
                .reorderPoint(inventory.getReorderPoint())
                .needsReorder(
                        inventory.getQuantityOnHand() <= inventory.getReorderPoint()
                )
                .lastUpdatedAt(inventory.getLastUpdatedAt())
                .build();
    }
}