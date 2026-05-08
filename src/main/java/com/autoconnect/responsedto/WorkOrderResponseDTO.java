package com.autoconnect.responsedto;

import lombok.Data;

import java.util.UUID;

@Data
public class WorkOrderResponseDTO {
    private UUID workOrderId;
    private UUID appointmentId;
    private String assignedTechnicianId;
    private String status;
    private String message;
}