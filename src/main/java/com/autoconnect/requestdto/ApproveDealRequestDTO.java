package com.autoconnect.requestdto;

import com.autoconnect.enums.DealStatus;

public class ApproveDealRequestDTO {

    private Long approvedBy;
    private DealStatus status;

    public Long getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(Long approvedBy) {
        this.approvedBy = approvedBy;
    }

    public DealStatus getStatus() {
        return status;
    }

    public void setStatus(DealStatus status) {
        this.status = status;
    }
}