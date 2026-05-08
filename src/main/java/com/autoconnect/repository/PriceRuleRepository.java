package com.autoconnect.repository;

import com.autoconnect.entity.PriceRule;
import com.autoconnect.enums.PriceRuleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface PriceRuleRepository extends JpaRepository<PriceRule, Long> {

    @Query("SELECT p FROM PriceRule p " +
            "WHERE p.status = :status " +
            "AND (p.effectiveFrom IS NULL OR p.effectiveFrom <= :now) " +
            "AND (p.effectiveTo IS NULL OR p.effectiveTo >= :now)")
    List<PriceRule> findActiveRules(@Param("status") PriceRuleStatus status,
                                    @Param("now") LocalDateTime now);
}