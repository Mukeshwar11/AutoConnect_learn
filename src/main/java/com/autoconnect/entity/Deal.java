package com.autoconnect.entity;

import com.autoconnect.enums.DealStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "deals")
public class Deal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "deal_id")
    private Long dealId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "quote_id", nullable = false)
    private Quote quote;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "sales_person_id", nullable = false)
    private Long salesPersonId;

    @Column(name = "final_price", nullable = false)
    private Double finalPrice;

    @Column(name = "finance_offer_json", columnDefinition = "TEXT")
    private String financeOfferJson;

    @Column(name = "deal_documents_uri_json", columnDefinition = "TEXT")
    private String dealDocumentsUriJson;

    @Column(name = "approved_by")
    private Long approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DealStatus status;

    // -------- Getters and Setters --------

    public Long getDealId() {
        return dealId;
    }

    public void setDealId(Long dealId) {
        this.dealId = dealId;
    }

    public Quote getQuote() {
        return quote;
    }

    public void setQuote(Quote quote) {
        this.quote = quote;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getSalesPersonId() {
        return salesPersonId;
    }

    public void setSalesPersonId(Long salesPersonId) {
        this.salesPersonId = salesPersonId;
    }

    public Double getFinalPrice() {
        return finalPrice;
    }

    public void setFinalPrice(Double finalPrice) {
        this.finalPrice = finalPrice;
    }

    public String getFinanceOfferJson() {
        return financeOfferJson;
    }

    public void setFinanceOfferJson(String financeOfferJson) {
        this.financeOfferJson = financeOfferJson;
    }

    public String getDealDocumentsUriJson() {
        return dealDocumentsUriJson;
    }

    public void setDealDocumentsUriJson(String dealDocumentsUriJson) {
        this.dealDocumentsUriJson = dealDocumentsUriJson;
    }

    public Long getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(Long approvedBy) {
        this.approvedBy = approvedBy;
    }

    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }

    public void setApprovedAt(LocalDateTime approvedAt) {
        this.approvedAt = approvedAt;
    }

    public DealStatus getStatus() {
        return status;
    }

    public void setStatus(DealStatus status) {
        this.status = status;
    }
}