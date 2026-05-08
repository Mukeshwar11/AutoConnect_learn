package com.autoconnect.responsedto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceLineItemDTO {
    private String type;         // "PART" or "LABOR"
    private String description;
    private Integer quantity;
    private Double unitPrice;
    private Double total;
}