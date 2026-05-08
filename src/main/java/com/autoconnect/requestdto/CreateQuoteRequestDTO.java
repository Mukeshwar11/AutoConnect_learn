package com.autoconnect.requestdto;

import java.time.LocalDateTime;

public class CreateQuoteRequestDTO {

    private Long customerId;
    private Long vehicleId;

    private String tradeInDetailsJson;
    private String optionsJson;
    private String taxesJson;
    private String feesJson;

    // ✅ base price sent from UI / inventory
    private Double basePrice;

    private LocalDateTime expiresAt;
    private Long createdBy;

    // ✅ Getters and Setters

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

    public Double getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(Double basePrice) {
        this.basePrice = basePrice;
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
}