package com.autoconnect.service;

import com.autoconnect.entity.PriceRule;
import com.autoconnect.enums.PriceRuleStatus;
import com.autoconnect.repository.PriceRuleRepository;
import com.autoconnect.requestdto.PriceRuleRequestDTO;
import com.autoconnect.responsedto.PriceRuleResponseDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; // <-- Added Logger Import
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j // <-- Added Logger Annotation
public class PriceRuleService {

    private final PriceRuleRepository priceRuleRepository;

    // Create a new rule
    public PriceRuleResponseDTO createRule(PriceRuleRequestDTO dto) {
        log.info("Creating new Price Rule: '{}'. Status: {}, Priority: {}", dto.getName(), dto.getStatus(), dto.getPriority());

        PriceRule rule = PriceRule.builder()
                .name(dto.getName())
                .conditionsJSON(dto.getConditionsJSON())
                .adjustmentExpressionJSON(dto.getAdjustmentExpressionJSON())
                .effectiveFrom(dto.getEffectiveFrom())
                .effectiveTo(dto.getEffectiveTo())
                .priority(dto.getPriority())
                .status(dto.getStatus())
                .build();

        PriceRule saved = priceRuleRepository.save(rule);
        log.info("Successfully saved Price Rule ID: {}", saved.getPriceRuleId());

        return mapToResponse(saved);
    }

    // Get all active rules at current time
    public List<PriceRuleResponseDTO> getActiveRules() {
        log.info("Fetching all active Price Rules for current timestamp: {}", LocalDateTime.now());

        List<PriceRule> rules = priceRuleRepository.findActiveRules(PriceRuleStatus.ACTIVE, LocalDateTime.now());

        log.info("Found {} active pricing rules", rules.size());
        return rules.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // Get all rules
    public List<PriceRuleResponseDTO> getAllRules() {
        log.info("Fetching full Price Rule history (including INACTIVE)");
        return priceRuleRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ✅ Update Rule
    public PriceRuleResponseDTO updateRule(Long ruleId, PriceRuleRequestDTO dto) {
        log.info("Attempting to update Price Rule ID: {} ('{}')", ruleId, dto.getName());

        PriceRule rule = priceRuleRepository.findById(ruleId)
                .orElseThrow(() -> {
                    log.error("Update failed: Price Rule ID {} not found", ruleId);
                    return new IllegalArgumentException("Price Rule not found with id: " + ruleId);
                });

        rule.setName(dto.getName());
        rule.setConditionsJSON(dto.getConditionsJSON());
        rule.setAdjustmentExpressionJSON(dto.getAdjustmentExpressionJSON());
        rule.setEffectiveFrom(dto.getEffectiveFrom());
        rule.setEffectiveTo(dto.getEffectiveTo());
        rule.setPriority(dto.getPriority());
        rule.setStatus(dto.getStatus());

        PriceRule updated = priceRuleRepository.save(rule);
        log.info("Successfully updated Price Rule ID: {}. New Status: {}", ruleId, updated.getStatus());

        return mapToResponse(updated);
    }

    // ✅ Delete Rule
    public void deleteRule(Long ruleId) {
        log.info("Hard-deleting Price Rule ID: {}", ruleId);

        if (!priceRuleRepository.existsById(ruleId)) {
            log.warn("Delete failed: Price Rule ID {} does not exist", ruleId);
            throw new IllegalArgumentException("Price Rule not found with id: " + ruleId);
        }

        priceRuleRepository.deleteById(ruleId);
        log.info("Price Rule ID: {} has been permanently removed", ruleId);
    }

    // Map entity to response DTO
    private PriceRuleResponseDTO mapToResponse(PriceRule rule) {
        return PriceRuleResponseDTO.builder()
                .priceRuleId(rule.getPriceRuleId())
                .name(rule.getName())
                .conditionsJSON(rule.getConditionsJSON())
                .adjustmentExpressionJSON(rule.getAdjustmentExpressionJSON())
                .effectiveFrom(rule.getEffectiveFrom())
                .effectiveTo(rule.getEffectiveTo())
                .priority(rule.getPriority())
                .status(rule.getStatus())
                .createdAt(rule.getCreatedAt())
                .build();
    }
}