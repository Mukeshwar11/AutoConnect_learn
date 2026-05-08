package com.autoconnect.requestdto;

import lombok.Data;

@Data
public class WarrantyClaimRequestDTO {
    private Long workOrderId;
    private Double claimAmount;
    private String repairCategory;
}