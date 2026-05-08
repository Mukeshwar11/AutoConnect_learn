package com.autoconnect.requestdto;

import com.autoconnect.enums.VehicleCondition;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleRequestDTO {
    private String vin;
    private String stockNumber;
    private String make;
    private String model;
    private int year;
    private String trim;
    private String color;
    private long mileage;
    private VehicleCondition condition;   // Enum: NEW or USED
    private String locationId;
    private String status;                // AVAILABLE, RESERVED, SOLD, IN_TRANSIT
    private Double basePrice;
    private Double msrp;
}