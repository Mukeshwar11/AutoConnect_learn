package com.autoconnect.responsedto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PartConsumptionResponseDTO {

    private Long consumptionId;
    private Long workOrderId;
    private Long partId;
    private Integer quantity;
    private Long consumedByFk;
    private String lotBatch;
    private LocalDateTime consumedAt;
}
