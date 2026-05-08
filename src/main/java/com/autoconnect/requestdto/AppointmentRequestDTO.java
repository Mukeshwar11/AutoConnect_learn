package com.autoconnect.requestdto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AppointmentRequestDTO {
    private Long customerId;
    private Long vehicleId;
    private LocalDateTime scheduledAt;
    private int durationMinutes;
    private String serviceType;
}