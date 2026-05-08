package com.autoconnect.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import com.autoconnect.enums.VehicleCondition;
import lombok.*;

@Entity
@Table(name = "vehicle")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long vehicleId;

    @Column(unique = true, nullable = false, length = 17)
    private String vin;

    private String stockNumber;
    private String make;
    private String model;
    private int year;
    private String trim;
    private String color;
    private long mileage;

    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_condition")
    private VehicleCondition condition; // Enum

    private String locationId;
    private String status; // String (AVAILABLE, RESERVED, SOLD, IN_TRANSIT)

    private Double basePrice;
    private Double msrp;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
}