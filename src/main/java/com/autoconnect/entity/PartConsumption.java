package com.autoconnect.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "part_consumption")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PartConsumption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long consumptionId;

    // ✅ Proper FK to WorkOrder
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_order_id", nullable = false)
    private WorkOrder workOrder;

    // ✅ Proper FK to Part
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "part_id", nullable = false)
    private Part part;

    private Integer quantity;
    private LocalDateTime consumedAt;

    // ✅ Proper FK to User (technician)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consumed_by", nullable = false)
    private User consumedBy;

    private String lotBatch;
}