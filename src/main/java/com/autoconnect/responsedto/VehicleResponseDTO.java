package com.autoconnect.responsedto;

import com.autoconnect.enums.VehicleCondition;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleResponseDTO {
    private Long vehicleId;               // Primary key
    private String vin;
    private String stockNumber;
    private String make;
    private String model;
    private int year;
    private String trim;
    private String color;
    private long mileage;
    private VehicleCondition condition;   // Enum
    private String locationId;
    private String status;                // String
    private Double basePrice;
    private Double msrp;
}