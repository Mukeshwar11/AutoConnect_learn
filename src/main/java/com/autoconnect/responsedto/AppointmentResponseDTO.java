package com.autoconnect.responsedto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class AppointmentResponseDTO {
    private UUID appointmentId;
    private String vehicleId;
    private LocalDateTime scheduledAt;
    private String status;
    private String confirmationMessage;
}