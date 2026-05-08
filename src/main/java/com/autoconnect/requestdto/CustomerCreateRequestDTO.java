package com.autoconnect.requestdto;

import java.util.List;

public class CustomerCreateRequestDTO {

    // ✅ NEW: Customer can send multiple vehicle IDs
    private List<Long> vehicleIds;

    private Long preferredDealerId;

    // (Optional) Keep old fields if you still need them, but not mandatory now
    private String vehicleModel;
    private String vehicleVariant;
    private Integer vehicleYear;
    private String vehicleRegNo;

    public List<Long> getVehicleIds() {
        return vehicleIds;
    }

    public void setVehicleIds(List<Long> vehicleIds) {
        this.vehicleIds = vehicleIds;
    }

    public Long getPreferredDealerId() {
        return preferredDealerId;
    }

    public void setPreferredDealerId(Long preferredDealerId) {
        this.preferredDealerId = preferredDealerId;
    }

    // old getters/setters (if you keep them)
    public String getVehicleModel() { return vehicleModel; }
    public void setVehicleModel(String vehicleModel) { this.vehicleModel = vehicleModel; }

    public String getVehicleVariant() { return vehicleVariant; }
    public void setVehicleVariant(String vehicleVariant) { this.vehicleVariant = vehicleVariant; }

    public Integer getVehicleYear() { return vehicleYear; }
    public void setVehicleYear(Integer vehicleYear) { this.vehicleYear = vehicleYear; }

    public String getVehicleRegNo() { return vehicleRegNo; }
    public void setVehicleRegNo(String vehicleRegNo) { this.vehicleRegNo = vehicleRegNo; }
}