package com.autoconnect.responsedto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class WarrantyClaimResponseDTO {
    private Long claimId;
    private Long workOrderId;
    private Long vehicleId;
    private Long customerId;
    private Double claimAmount;
    private LocalDateTime submittedToOEMAt;
    private String responseJSON;
    private String status;
}