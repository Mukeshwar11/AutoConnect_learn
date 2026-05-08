package com.autoconnect.requestdto;

import java.util.List;

public class CustomerUpdateRequestDTO {

    private Long preferredDealerId;
    private List<Long> vehicleIds;   // ✅ REQUIRED
    private String vehicleOwnerShipJson;

    public Long getPreferredDealerId() {
        return preferredDealerId;
    }
    public void setPreferredDealerId(Long preferredDealerId) {
        this.preferredDealerId = preferredDealerId;
    }
    public List<Long> getVehicleIds() {
        return vehicleIds;
    }
    public void setVehicleIds(List<Long> vehicleIds) {
        this.vehicleIds = vehicleIds;
    }
    public  String getVehicleOwnerShipJson(){
        return vehicleOwnerShipJson;
    }

    public void setVehicleOwnerShipJson(String vehicleOwnerShipJson) {
        this.vehicleOwnerShipJson = vehicleOwnerShipJson;
    }
}