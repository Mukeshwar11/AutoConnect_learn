package com.autoconnect.controller;

import com.autoconnect.entity.WorkOrder;
import com.autoconnect.requestdto.WorkOrderRequestDTO;
import com.autoconnect.security.CustomUserDetails;
import com.autoconnect.service.WorkOrderServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal; // <-- NEW IMPORT!
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/work-orders")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Slf4j
public class WorkOrderController {

    private final WorkOrderServiceImpl workOrderService;

    // ✅ CREATE: Service Advisor writes up the repair ticket
    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('SERVICE_ADVISOR', 'ADMIN')")
    public ResponseEntity<WorkOrder> createWorkOrder(
            @RequestBody WorkOrderRequestDTO requestDto,
            @AuthenticationPrincipal CustomUserDetails userDetails) { // <-- IDE Warning Fixed!

        Long advisorId = userDetails.getUserId();

        log.info("API Hit: POST /api/work-orders/create - Service Advisor ID: {} is creating a new Work Order", advisorId);

        return ResponseEntity.ok(workOrderService.createWorkOrder(requestDto, advisorId));
    }

    // ✅ READ: Technicians pull their daily task list
    @GetMapping("/my-jobs")
    @PreAuthorize("hasRole('TECHNICIAN')")
    public ResponseEntity<List<WorkOrder>> getMyJobs(
            @AuthenticationPrincipal CustomUserDetails userDetails) { // <-- IDE Warning Fixed!

        Long techId = userDetails.getUserId();

        log.info("API Hit: GET /api/work-orders/my-jobs - Technician ID: {} is fetching their assigned jobs", techId);

        return ResponseEntity.ok(workOrderService.getTechJobs(techId));
    }

    @PutMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('TECHNICIAN', 'SERVICE_ADVISOR')")
    public ResponseEntity<WorkOrder> markAsCompleted(@PathVariable Long id) {
        return ResponseEntity.ok(workOrderService.completeWorkOrder(id));
    }

}