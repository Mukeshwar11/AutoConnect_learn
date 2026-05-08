package com.autoconnect.requestdto;

import com.autoconnect.enums.PriceRuleStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PriceRuleRequestDTO {
    private String name;
    private String conditionsJSON;           // JSON string defining conditions
    private String adjustmentExpressionJSON; // JSON string defining adjustment
    private LocalDateTime effectiveFrom;
    private LocalDateTime effectiveTo;
    private Integer priority;
    private PriceRuleStatus status;          // Enum: ACTIVE, INACTIVE, EXPIRED
}