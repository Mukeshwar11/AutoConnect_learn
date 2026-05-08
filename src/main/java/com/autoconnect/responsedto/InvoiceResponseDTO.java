package com.autoconnect.responsedto;

import java.time.LocalDateTime;

public class InvoiceResponseDTO {

    private Long invoiceId;
    private Long customerId;
    private Long dealId;
    private Double subtotal;
    private Double taxes;
    private Double totalAmount;
    private String status;      // GENERATED, PAID
    private LocalDateTime issuedAt;
    private LocalDateTime dueDate;
//    private String invoiceURI;

    // Getters & Setters
    public Long getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(Long invoiceId) {
        this.invoiceId = invoiceId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getDealId() {
        return dealId;
    }

    public void setDealId(Long dealId) {
        this.dealId = dealId;
    }

    public Double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(Double subtotal) {
        this.subtotal = subtotal;
    }

    public Double getTaxes() {
        return taxes;
    }

    public void setTaxes(Double taxes) {
        this.taxes = taxes;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(LocalDateTime issuedAt) {
        this.issuedAt = issuedAt;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;

    }
}

//    public String getInvoiceURI() {
//        return invoiceURI;
//    }
//
//    public void setInvoiceURI(String invoiceURI) {
//        this.invoiceURI = invoiceURI;
//    }
//}
