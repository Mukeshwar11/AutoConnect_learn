package com.autoconnect.controller;

import com.autoconnect.requestdto.PriceRuleRequestDTO;
import com.autoconnect.responsedto.PriceRuleResponseDTO;
import com.autoconnect.service.PriceRuleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; // <-- Added Logger Import
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pricerules")
@RequiredArgsConstructor
@Slf4j // <-- Added Logger Annotation
public class PriceRuleController {

    private final PriceRuleService priceRuleService;

    // ✅ Create Rule (only Administrator)
    // ✅ Create Rule (only Administrator)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PriceRuleResponseDTO> createRule(@RequestBody PriceRuleRequestDTO dto) {
        // Removed .getRuleName() to fix the compilation error
        log.info("API Hit: POST /pricerules - Administrator is creating a new pricing rule");
        return ResponseEntity.ok(priceRuleService.createRule(dto));
    }

    // ✅ Get Active Rules (Sales, Finance, Compliance, Administrator)
    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('SALES_CONSULTANT','FINANCE_OFFICER','COMPLIANCE_OFFICER','ADMIN')")
    public ResponseEntity<List<PriceRuleResponseDTO>> getActiveRules() {
        log.info("API Hit: GET /pricerules/active - Fetching current active pricing rules");
        return ResponseEntity.ok(priceRuleService.getActiveRules());
    }

    // ✅ Get All Rules (Administrator, Compliance Officer)
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','COMPLIANCE_OFFICER')")
    public ResponseEntity<List<PriceRuleResponseDTO>> getAllRules() {
        log.info("API Hit: GET /pricerules - Administrator/Compliance fetching full rule history");
        return ResponseEntity.ok(priceRuleService.getAllRules());
    }

    // ✅ Update Rule (only Administrator)
    @PutMapping("/{ruleId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PriceRuleResponseDTO> updateRule(@PathVariable Long ruleId,
                                                           @RequestBody PriceRuleRequestDTO dto) {
        log.info("API Hit: PUT /pricerules/{} - Administrator is updating pricing rule logic", ruleId);
        return ResponseEntity.ok(priceRuleService.updateRule(ruleId, dto));
    }

    // ✅ Delete Rule (only Administrator)
    @DeleteMapping("/{ruleId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteRule(@PathVariable Long ruleId) {
        log.info("API Hit: DELETE /pricerules/{} - Administrator is removing a pricing rule", ruleId);
        priceRuleService.deleteRule(ruleId);
        return ResponseEntity.noContent().build();
    }
}