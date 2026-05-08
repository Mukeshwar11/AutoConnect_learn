package com.autoconnect.service;

import com.autoconnect.entity.Part; // <-- Added this
import com.autoconnect.entity.ServiceAppointment;
import com.autoconnect.entity.User;
import com.autoconnect.entity.WorkOrder;
import com.autoconnect.exception.InventoryException;
import com.autoconnect.exception.ResourceNotFoundException;
import com.autoconnect.repository.PartRepository; // <-- Added this
import com.autoconnect.repository.ServiceAppointmentRepository;
import com.autoconnect.repository.UserRepository;
import com.autoconnect.repository.WorkOrderRepository;
import com.autoconnect.requestdto.WorkOrderRequestDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class WorkOrderServiceImpl {

    @Autowired
    private WorkOrderRepository workOrderRepo;

    @Autowired
    private ServiceAppointmentRepository appointmentRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private PartRepository partRepository; // <-- Needed to find ID by Name!

    @Autowired
    private PartInventoryService inventoryService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional
    public WorkOrder createWorkOrder(WorkOrderRequestDTO dto, Long advisorId) {
        log.info("Starting Work Order creation for Appointment: {}", dto.getAppointmentId());

        // 1. Validate appointment
        ServiceAppointment appointment = appointmentRepo.findById(dto.getAppointmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));

        // 2. Validate advisor
        User advisor = userRepo.findById(advisorId)
                .orElseThrow(() -> new ResourceNotFoundException("Advisor not found"));

        // 3. Handle Technician
        User technician = (dto.getTechnicianId() != null) ?
                userRepo.findById(dto.getTechnicianId()).orElse(null) : null;

        try {
            // 4. FIX: Convert DTO Lists/Objects to JSON Strings for the Entity
            String issuesJson = objectMapper.writeValueAsString(dto.getReportedIssuesJSON());
            String partsJson = objectMapper.writeValueAsString(dto.getPartsRequiredJSON());

            // 5. Build and Save
            WorkOrder workOrder = WorkOrder.builder()
                    .appointment(appointment)
                    .advisor(advisor)
                    .vehicle(appointment.getVehicle())
                    .assignedTechnician(technician)
                    .reportedIssuesJSON(issuesJson) // SAVED AS STRING
                    .partsRequiredJSON(partsJson)   // SAVED AS STRING
                    .estimatedHours(dto.getEstimatedHours())
                    .status("PENDING")
                    .build();

            WorkOrder savedOrder = workOrderRepo.save(workOrder);

            // 6. Update Appointment
            appointment.setStatus("IN_SHOP");
            appointmentRepo.save(appointment);

            // 7. Reserve Inventory (Passing the String we just created)
            reserveInventoryFromWorkOrder(partsJson);

            return savedOrder;

        } catch (JsonProcessingException e) {
            log.error("JSON Mapping failed: {}", e.getMessage());
            throw new RuntimeException("Internal Server Error: JSON Conversion failed");
        }
    }

    private void reserveInventoryFromWorkOrder(String partsRequiredJSON) {
        if (partsRequiredJSON == null || partsRequiredJSON.equals("[]")) return;

        try {
            // Parse into a list of maps
            List<Map<String, Object>> items = objectMapper.readValue(
                    partsRequiredJSON, new TypeReference<List<Map<String, Object>>>() {});

            for (Map<String, Object> item : items) {
                // FIX: Get partNumber instead of partId to match Postman
                String partNumber = (String) item.get("partNumber");
                int quantity = Integer.parseInt(item.get("quantity").toString());

                // Lookup the Part in the DB to get its real ID
                Part truePart = partRepository.findByPartNumber(partNumber)
                        .orElseThrow(() -> new InventoryException("Part not found in catalog: " + partNumber));

                log.info("Reserving {} units of Part: {}", quantity, partNumber);
                inventoryService.reserveStock(truePart.getPartId(), quantity);
            }
        } catch (Exception e) {
            log.error("Inventory Reservation Failed: {}", e.getMessage());
            throw new InventoryException("Inventory Error: " + e.getMessage());
        }
    }

    @Transactional
    public WorkOrder completeWorkOrder(Long workOrderId) {
        WorkOrder workOrder = workOrderRepo.findById(workOrderId)
                .orElseThrow(() -> new ResourceNotFoundException("Work Order not found"));

        workOrder.setStatus("COMPLETED");
        return workOrderRepo.save(workOrder);
    }

    public List<WorkOrder> getTechJobs(Long technicianId) {
        return workOrderRepo.findByAssignedTechnician_UserId(technicianId);
    }
}