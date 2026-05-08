package com.autoconnect.entity;

import com.autoconnect.enums.CustomerStatus;
import com.autoconnect.enums.LoyaltyTier;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "user_id", unique = true, nullable = false)
    private Long userId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "contact_info_json", columnDefinition = "TEXT")
    private String contactInfoJson;

    @Column(name = "preferred_dealer_id")
    private Long preferredDealerId;

    @Column(name = "vehicle_ownership_json", columnDefinition = "TEXT")
    private String vehicleOwnershipJson;

    @Enumerated(EnumType.STRING)
    @Column(name = "loyalty_tier", nullable = false, length = 20)
    private LoyaltyTier loyaltyTier;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private CustomerStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Relations (already used by Lead & Interaction)
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL)
    private List<Lead> leads = new ArrayList<>();

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL)
    private List<Interaction> interactions = new ArrayList<>();

    public Customer() {}

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = CustomerStatus.ACTIVE;
        }
        if (this.loyaltyTier == null) {
            this.loyaltyTier = LoyaltyTier.REGULAR;
        }
    }

    // Getters & Setters
    public Long getCustomerId() { return customerId; }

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

    public LoyaltyTier getLoyaltyTier() { return loyaltyTier; }
    public CustomerStatus getStatus() { return status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
