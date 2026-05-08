package com.autoconnect.requestdto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PartInventoryRequestDTO {

    private Long partId;
    private String locationId;

    // Used during inventory creation
    private Integer quantityOnHand;

    // Used during reservation
    private Integer reserveQuantity;
}
