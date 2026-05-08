package com.autoconnect.responsedto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PartInventoryResponseDTO {

    private Long invId;
    private Long partId;
    private String partNumber;
    private String description;
    private String locationId;

    private Integer quantityOnHand;
    private Integer quantityReserved;
    private Integer availableQuantity;

    private Integer reorderPoint;
    private Boolean needsReorder;
    private LocalDateTime lastUpdatedAt;
}
