package com.autoconnect.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "invoices")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long invoiceId;

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false)
    private Long relatedEntityId; // This is your WorkOrderId

    @Column(columnDefinition = "TEXT")
    private String lineItemsJson;

    private Double subtotal;
    private Double taxes;

    @Column(columnDefinition = "TEXT")
    private String discountsJson;

    @Column(nullable = false)
    private Double totalAmount;

    private LocalDateTime issuedAt;
    private LocalDateTime dueDate;

    @Column(nullable = false)
    private String status; // GENERATED, PAID

    private String invoiceURI;

    @PrePersist
    protected void onCreate() {
        this.issuedAt = LocalDateTime.now();
        this.dueDate = LocalDateTime.now().plusDays(15);
        this.status = "GENERATED";
        this.discountsJson = "[]";
    }
}