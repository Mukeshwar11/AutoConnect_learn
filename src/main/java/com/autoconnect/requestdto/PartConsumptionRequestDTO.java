package com.autoconnect.requestdto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PartConsumptionRequestDTO {

    private Long workOrderId;
    private Long partId;
    private Long consumedByFk;
    private String lotBatch;
}
