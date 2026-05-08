package com.autoconnect.requestdto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class WorkOrderRequestDTO {
    private Long appointmentId;
    private Long vehicleId;
    private Long technicianId;

    // CHANGE THESE FROM STRING TO LIST
    private List<String> reportedIssuesJSON;
    private List<Map<String, Object>> partsRequiredJSON;

    private Double estimatedHours;
    private String status;
}