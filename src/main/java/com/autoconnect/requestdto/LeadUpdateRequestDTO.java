package com.autoconnect.requestdto;

import com.autoconnect.enums.LeadStatus;
import lombok.Data;

@Data
public class LeadUpdateRequestDTO {
    private LeadStatus status;
    private Long assignedToUserId;
    private String notes;
}