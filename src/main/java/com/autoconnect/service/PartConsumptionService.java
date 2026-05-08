package com.autoconnect.service;

import com.autoconnect.entity.Part;
import com.autoconnect.entity.PartConsumption;
import com.autoconnect.entity.User;
import com.autoconnect.entity.WorkOrder;
import com.autoconnect.exception.InventoryException;
import com.autoconnect.repository.PartConsumptionRepository;
import com.autoconnect.repository.PartRepository;
import com.autoconnect.repository.UserRepository;
import com.autoconnect.repository.WorkOrderRepository;
import com.autoconnect.requestdto.PartConsumptionRequestDTO;
import com.autoconnect.responsedto.PartConsumptionResponseDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; // <-- Added Logger Import
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j // <-- Added Logger Annotation
public class PartConsumptionService {

    private final WorkOrderRepository workOrderRepository;
    private final PartRepository partRepository;
    private final UserRepository userRepository;
    private final PartConsumptionRepository consumptionRepository;
    private final PartInventoryService inventoryService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * ✅ Consume parts strictly based on WorkOrder.partsRequiredJSON
     */
    @Transactional
    public PartConsumptionResponseDTO consume(PartConsumptionRequestDTO request) {
        log.info("Starting part consumption: Tech ID {} is consuming Part ID {} for Work Order {}",
                request.getConsumedByFk(), request.getPartId(), request.getWorkOrderId());

        // 1️⃣ Validate WorkOrder
        WorkOrder workOrder = workOrderRepository.findById(request.getWorkOrderId())
                .orElseThrow(() -> {
                    log.error("Consumption failed: WorkOrder {} not found", request.getWorkOrderId());
                    return new InventoryException("WorkOrder not found");
                });

        // 2️⃣ Validate Part
        Part part = partRepository.findById(request.getPartId())
                .orElseThrow(() -> {
                    log.error("Consumption failed: Part ID {} not found", request.getPartId());
                    return new InventoryException("Part not found");
                });

        // 3️⃣ Validate Technician
        User technician = userRepository.findById(request.getConsumedByFk())
                .orElseThrow(() -> {
                    log.error("Consumption failed: Technician ID {} not found", request.getConsumedByFk());
                    return new InventoryException("Technician not found");
                });

        // 4️⃣ Extract required quantity from WorkOrder JSON
        int quantityToConsume = extractQuantityFromPartsJSON(workOrder.getPartsRequiredJSON(), part.getPartId());
        log.debug("Authorized quantity to consume for Part {}: {}", part.getPartId(), quantityToConsume);

        // 5️⃣ Consume inventory (only reserved stock)
        inventoryService.consumeStock(part.getPartId(), quantityToConsume);

        // 6️⃣ Save consumption record
        PartConsumption consumption = PartConsumption.builder()
                .workOrder(workOrder)
                .part(part)
                .quantity(quantityToConsume)
                .consumedBy(technician)
                .lotBatch(request.getLotBatch())
                .consumedAt(LocalDateTime.now())
                .build();

        PartConsumption savedConsumption = consumptionRepository.save(consumption);
        log.info("✅ Successfully recorded consumption ID: {}. Part ID {} removed from inventory.",
                savedConsumption.getConsumptionId(), part.getPartId());

        // 7️⃣ Return response
        return PartConsumptionResponseDTO.builder()
                .consumptionId(savedConsumption.getConsumptionId())
                .workOrderId(workOrder.getWorkOrderId())
                .partId(part.getPartId())
                .quantity(quantityToConsume)
                .consumedByFk(technician.getUserId())
                .lotBatch(savedConsumption.getLotBatch())
                .consumedAt(savedConsumption.getConsumedAt())
                .build();
    }

    /**
     * ✅ Extract required quantity for a part from partsRequiredJSON
     */
    private int extractQuantityFromPartsJSON(String partsJson, Long partId) {

        try {
            List<Map<String, Object>> parts =
                    objectMapper.readValue(partsJson, List.class);

            Part part = partRepository.findById(partId)
                    .orElseThrow(() -> new InventoryException("Part not found"));

            String partNumber = part.getPartNumber();

            return parts.stream()
                    .filter(p -> partNumber.equals(p.get("partNumber")))
                    .findFirst()
                    .map(p -> Integer.parseInt(p.get("quantity").toString()))
                    .orElseThrow(() -> new InventoryException(
                            "Part not required for this WorkOrder"));

        } catch (Exception e) {
            log.error("JSON Error: {}", e.getMessage());
            throw new InventoryException("Invalid partsRequiredJSON format");
        }
    }
}