package com.autoconnect.responsedto;

import java.time.LocalDateTime;

public class CustomerResponseDTO {

    private Long customerId;
    private Long userId;
    private String name;
    private String contactInfoJson;
    private Long preferredDealerId;
    private String vehicleOwnershipJson;
    private String status;
    private String loyaltyTier;
    private LocalDateTime createdAt;

    // getters & setters
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getContactInfoJson() { return contactInfoJson; }
    public void setContactInfoJson(String contactInfoJson) { this.contactInfoJson = contactInfoJson; }

    public Long getPreferredDealerId() { return preferredDealerId; }
    public void setPreferredDealerId(Long preferredDealerId) { this.preferredDealerId = preferredDealerId; }

    public String getVehicleOwnershipJson() { return vehicleOwnershipJson; }
    public void setVehicleOwnershipJson(String vehicleOwnershipJson) { this.vehicleOwnershipJson = vehicleOwnershipJson; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getLoyaltyTier() { return loyaltyTier; }
    public void setLoyaltyTier(String loyaltyTier) { this.loyaltyTier = loyaltyTier; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}