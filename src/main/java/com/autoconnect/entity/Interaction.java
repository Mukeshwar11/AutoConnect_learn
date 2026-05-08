package com.autoconnect.entity;

import com.autoconnect.enums.InteractionChannel;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "interactions")
public class Interaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "interaction_id")
    private Long interactionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "user_id")
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false)
    private InteractionChannel channel;

    @Column(name = "message", columnDefinition = "TEXT")
    private String message;

    @Column(name = "timestamp", nullable = false, updatable = false)
    private LocalDateTime timestamp;

    @Column(name = "outcome")
    private String outcome;

    @Column(name = "visible_to_customer", nullable = false)
    private boolean visibleToCustomer = false;

    public Interaction() {}

    @PrePersist
    public void prePersist() {
        this.timestamp = LocalDateTime.now();
    }

    // ✅ getters & setters
    public Long getInteractionId() { return interactionId; }
    public Customer getCustomer() { return customer; }
    public Long getUserId() { return userId; }
    public InteractionChannel getChannel() { return channel; }
    public String getMessage() { return message; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getOutcome() { return outcome; }
    public boolean isVisibleToCustomer() { return visibleToCustomer; }

    public void setCustomer(Customer customer) { this.customer = customer; }
    public void setUserId(Long userId) { this.userId = userId; }
    public void setChannel(InteractionChannel channel) { this.channel = channel; }
    public void setMessage(String message) { this.message = message; }
    public void setOutcome(String outcome) { this.outcome = outcome; }
    public void setVisibleToCustomer(boolean visibleToCustomer) { this.visibleToCustomer = visibleToCustomer; }
}
