package com.autoconnect.requestdto;

import com.autoconnect.enums.InteractionChannel;

public class InteractionCreateRequestDTO {

    private InteractionChannel channel; // required
    private String message;
    private String outcome;
    private Boolean visibleToCustomer;

    public InteractionChannel getChannel() { return channel; }
    public void setChannel(InteractionChannel channel) { this.channel = channel; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getOutcome() { return outcome; }
    public void setOutcome(String outcome) { this.outcome = outcome; }

    public Boolean getVisibleToCustomer() { return visibleToCustomer; }
    public void setVisibleToCustomer(Boolean visibleToCustomer) { this.visibleToCustomer = visibleToCustomer; }
}
