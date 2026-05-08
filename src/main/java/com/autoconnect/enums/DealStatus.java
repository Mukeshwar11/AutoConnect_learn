package com.autoconnect.enums;

public enum DealStatus {

    CREATED,            // Deal object created internally
    PENDING_APPROVAL,   // Waiting for admin/manager approval
    APPROVED,           // Deal approved
    REJECTED,           // Deal rejected
    COMPLETED           // Deal successfully completed
}