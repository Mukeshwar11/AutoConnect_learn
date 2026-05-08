package com.autoconnect.responsedto;

import com.autoconnect.enums.PriceRuleStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PriceRuleResponseDTO {
    private Long priceRuleId;
    private String name;
    private String conditionsJSON;
    private String adjustmentExpressionJSON;
    private LocalDateTime effectiveFrom;
    private LocalDateTime effectiveTo;
    private Integer priority;
    private PriceRuleStatus status;          // Enum: ACTIVE, INACTIVE, EXPIRED
    private LocalDateTime createdAt;
}