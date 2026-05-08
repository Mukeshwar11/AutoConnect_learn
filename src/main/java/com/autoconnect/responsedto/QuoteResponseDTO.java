package com.autoconnect.responsedto;

import com.autoconnect.enums.QuoteStatus;

import java.time.LocalDateTime;

/**
 * Full / Detailed Quote Response DTO
 * Used when complete quote data is required (pricing, taxes, fees, etc.)
 *
 * Recommended for:
 *  - GET /quotes/{quoteId}
 *  - Finance review screens
 *  - Audit & reporting
 */
public class QuoteResponseDTO {

    private Long quoteId;
    private Long customerId;
    private Long vehicleId;

    private String tradeInDetailsJson;
    private String optionsJson;
    private String taxesJson;
    private String feesJson;

    private Double totalPrice;
    private LocalDateTime expiresAt;
    private Long createdBy;
    private QuoteStatus status;

    // ---------- GETTERS & SETTERS ----------

    public Long getQuoteId() {
        return quoteId;
    }

    public void setQuoteId(Long quoteId) {
        this.quoteId = quoteId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getTradeInDetailsJson() {
        return tradeInDetailsJson;
    }

    public void setTradeInDetailsJson(String tradeInDetailsJson) {
        this.tradeInDetailsJson = tradeInDetailsJson;
    }

    public String getOptionsJson() {
        return optionsJson;
    }

    public void setOptionsJson(String optionsJson) {
        this.optionsJson = optionsJson;
    }

    public String getTaxesJson() {
        return taxesJson;
    }

    public void setTaxesJson(String taxesJson) {
        this.taxesJson = taxesJson;
    }

    public String getFeesJson() {
        return feesJson;
    }

    public void setFeesJson(String feesJson) {
        this.feesJson = feesJson;
    }

    public Double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public QuoteStatus getStatus() {
        return status;
    }

    public void setStatus(QuoteStatus status) {
        this.status = status;
    }
}
