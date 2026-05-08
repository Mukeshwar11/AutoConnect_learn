package com.autoconnect.responsedto;

import com.autoconnect.enums.InteractionChannel;
import java.time.LocalDateTime;

public class InteractionResponseDTO {

    private Long interactionId;
    private Long customerId;
    private String customerName;
    private Long userId;
    private InteractionChannel channel;
    private String message;
    private String outcome;
    private boolean visibleToCustomer;
    private LocalDateTime timestamp;

    // getters & setters
    public Long getInteractionId() { return interactionId; }
    public void setInteractionId(Long interactionId) { this.interactionId = interactionId; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public InteractionChannel getChannel() { return channel; }
    public void setChannel(InteractionChannel channel) { this.channel = channel; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getOutcome() { return outcome; }
    public void setOutcome(String outcome) { this.outcome = outcome; }

    public boolean isVisibleToCustomer() { return visibleToCustomer; }
    public void setVisibleToCustomer(boolean visibleToCustomer) { this.visibleToCustomer = visibleToCustomer; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}