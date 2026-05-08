package com.autoconnect.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "part_inventory")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PartInventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "inv_id")
    private Long invId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "part_id", nullable = false)
    private Part part;

    @Column(name = "location_id", nullable = false, length = 50)
    private String locationId;

    @Column(name = "quantity_on_hand", nullable = false)
    private Integer quantityOnHand = 0; // Initialize to avoid NPE

    @Column(name = "quantity_reserved", nullable = false)
    private Integer quantityReserved = 0; // Initialize to avoid NPE

    @Column(name = "reorder_point", nullable = false)
    private Integer reorderPoint = 5;

    @Column(name = "last_updated_at")
    private LocalDateTime lastUpdatedAt;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        this.lastUpdatedAt = LocalDateTime.now();
    }

    // ✅ ADDED: Validation Helper
    public boolean hasSufficientStock(int requestedQty) {
        return (this.quantityOnHand - this.quantityReserved) >= requestedQty;
    }

    // ✅ FIXED: Better Reservation Logic
    public void reserveStock(int qty) {
        if (!hasSufficientStock(qty)) {
            throw new RuntimeException("Insufficient stock available for reservation. Available: "
                    + (quantityOnHand - quantityReserved));
        }
        this.quantityReserved += qty;
    }

    // ✅ FIXED: Stock Consumption Logic
    public void consumeStock(int qty) {
        if (qty > this.quantityOnHand) {
            throw new RuntimeException("Fatal Error: Attempted to consume more stock than exists on hand.");
        }
        // When we consume, we reduce BOTH total stock and the reserved amount
        this.quantityReserved = Math.max(0, this.quantityReserved - qty);
        this.quantityOnHand -= qty;
    }
}