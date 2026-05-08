package com.autoconnect.responsedto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class WarrantyResponseDTO {
    private Long warrantyId;
    private Long vehicleId;
    private String policyCode;
    private String coverageJSON;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private String status;
}