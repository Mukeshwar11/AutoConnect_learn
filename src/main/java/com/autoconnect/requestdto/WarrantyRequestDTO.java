package com.autoconnect.requestdto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class WarrantyRequestDTO {
    private Long vehicleId;
    private String policyCode;
    private String coverageJSON;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
}