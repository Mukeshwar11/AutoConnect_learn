package com.autoconnect.responsedto;

import com.autoconnect.enums.PartStatus;
import com.autoconnect.enums.UnitOfMeasure;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PartResponseDTO {
    private Long partId;
    private String partNumber;
    private String description;
    private String manufacturer;
    private UnitOfMeasure unitOfMeasure;
    private Double cost;
    private Double retailPrice;
    private PartStatus status;
}