package com.autoconnect.requestdto;

import lombok.Data;

@Data
public class LeadCreateRequestDTO {
    private Long customerId;
    private Long assignedToUserId;

    // ✅ ADD THIS LINE HERE TOO
    private Long vehicleId;

    private String source;
    private String interestedModel;
    private String notes;
}