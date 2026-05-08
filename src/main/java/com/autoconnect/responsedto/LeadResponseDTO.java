package com.autoconnect.responsedto;

import com.autoconnect.enums.LeadStatus;
import lombok.Data;
import java.time.LocalDateTime;

@Data // Assuming you are using Lombok. If not, generate your Getters/Setters!
public class LeadResponseDTO {
    private Long leadId;
    private Long customerId;
    private String customerName;

    // ✅ ADD THIS LINE
    private Long vehicleId;

    private Long assignedToUserId;
    private String assignedToName;
    private String source;
    private String interestedModel;
    private LeadStatus status;
    private LocalDateTime createdAt;
    private String notes;
}