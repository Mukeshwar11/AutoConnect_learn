package com.autoconnect.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import com.autoconnect.enums.PriceRuleStatus;

@Entity
@Table(name = "price_rule")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PriceRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long priceRuleId;

    @Column(nullable = false, unique = true)
    private String name;   // e.g., "Spring Discount"

    @Column(columnDefinition = "TEXT")
    private String conditionsJSON;   // JSON defining conditions (e.g., {"make":"Honda","condition":"USED"})

    @Column(columnDefinition = "TEXT")
    private String adjustmentExpressionJSON; // JSON defining adjustment (e.g., {"expression":"basePrice * 0.90"})

    private LocalDateTime effectiveFrom;
    private LocalDateTime effectiveTo;

    private Integer priority;   // Higher priority rules override lower ones

    @Enumerated(EnumType.STRING)
    private PriceRuleStatus status;   // ACTIVE, INACTIVE, EXPIRED

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}