package com.autoconnect.requestdto;

import com.autoconnect.enums.PartStatus;
import com.autoconnect.enums.UnitOfMeasure;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PartRequestDTO {
    private String partNumber;
    private String description;
    private String manufacturer;
    private UnitOfMeasure unitOfMeasure;
    private Double cost;
    private Double retailPrice;
    private PartStatus status;
}