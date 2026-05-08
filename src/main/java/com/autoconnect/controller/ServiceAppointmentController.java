package com.autoconnect.controller;

import com.autoconnect.entity.ServiceAppointment;
import com.autoconnect.requestdto.AppointmentRequestDTO;
import com.autoconnect.security.CustomUserDetails;
import com.autoconnect.service.ServiceAppointmentServiceImpl;
import lombok.extern.slf4j.Slf4j; // <-- The Logger!
import org.springframework.beans.factory.annotation.Autowired; // <-- Kept your Autowired!
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal; // <-- NPE fix
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "*")
@Slf4j
public class ServiceAppointmentController {

    @Autowired // <-- We brought it back!
    private ServiceAppointmentServiceImpl appointmentService;

    // ✅ CREATE: Service Advisor books a customer's vehicle into the garage
    @PostMapping("/book")
    @PreAuthorize("hasAnyRole('SERVICE_ADVISOR', 'ADMIN')")
    public ResponseEntity<ServiceAppointment> bookAppointment(
            @RequestBody AppointmentRequestDTO requestDto,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        Long advisorId = userDetails.getUserId();

        log.info("API Hit: POST /api/appointments/book - Service Advisor ID: {} is booking a new appointment", advisorId);

        return ResponseEntity.ok(appointmentService.bookAppointment(requestDto, advisorId));
    }

    // ✅ READ: View a customer's appointment history
    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasAnyRole('SERVICE_ADVISOR', 'ADMIN', 'SALES_CONSULTANT')")
    public ResponseEntity<List<ServiceAppointment>> getAppointments(@PathVariable Long customerId) {

        log.info("API Hit: GET /api/appointments/customer/{} - Fetching appointment history", customerId);

        return ResponseEntity.ok(appointmentService.getCustomerAppointments(customerId));
    }
}