package com.autoconnect.service;

import com.autoconnect.entity.Customer;
import com.autoconnect.entity.ServiceAppointment;
import com.autoconnect.entity.User;
import com.autoconnect.entity.Vehicle;
import com.autoconnect.exception.ResourceNotFoundException;
import com.autoconnect.repository.CustomerRepository;
import com.autoconnect.repository.ServiceAppointmentRepository;
import com.autoconnect.repository.UserRepository;
import com.autoconnect.repository.VehicleRepository;
import com.autoconnect.requestdto.AppointmentRequestDTO;
import lombok.extern.slf4j.Slf4j; // <-- Added Logger Import
import org.springframework.beans.factory.annotation.Autowired; // <-- Kept your Autowired!
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j // <-- Added Logger Annotation
public class ServiceAppointmentServiceImpl {

    @Autowired private ServiceAppointmentRepository appointmentRepo;
    @Autowired private CustomerRepository customerRepo;
    @Autowired private VehicleRepository vehicleRepo;
    @Autowired private UserRepository userRepo;

    @Transactional
    public ServiceAppointment bookAppointment(AppointmentRequestDTO dto, Long advisorId) {
        log.info("Starting appointment booking process for Customer ID: {} by Advisor ID: {}", dto.getCustomerId(), advisorId);

        Customer customer = customerRepo.findById(dto.getCustomerId())
                .orElseThrow(() -> {
                    log.error("Booking failed: Customer ID {} not found in database", dto.getCustomerId());
                    return new ResourceNotFoundException("Customer not found");
                });

        Vehicle vehicle = vehicleRepo.findById(dto.getVehicleId())
                .orElseThrow(() -> {
                    log.error("Booking failed: Vehicle ID {} not found in database", dto.getVehicleId());
                    return new ResourceNotFoundException("Vehicle not found");
                });

        User advisor = userRepo.findById(advisorId)
                .orElseThrow(() -> {
                    log.error("Booking failed: Advisor ID {} not found in database", advisorId);
                    return new ResourceNotFoundException("Advisor not found");
                });

        ServiceAppointment appointment = ServiceAppointment.builder()
                .customer(customer)
                .vehicle(vehicle)
                .advisor(advisor)
                .scheduledAt(dto.getScheduledAt())
                .durationMinutes(dto.getDurationMinutes())
                .serviceType(dto.getServiceType())
                .status("SCHEDULED")
                .build();

        ServiceAppointment savedAppointment = appointmentRepo.save(appointment);
        log.info("Successfully booked Service Appointment ID: {} for Customer ID: {}. Scheduled at: {}",
                savedAppointment.getAppointmentId(), dto.getCustomerId(), dto.getScheduledAt());

        return savedAppointment;
    }

    public List<ServiceAppointment> getCustomerAppointments(Long customerId) {
        log.info("Fetching all service appointments for Customer ID: {}", customerId);

        List<ServiceAppointment> appointments = appointmentRepo.findByCustomer_CustomerId(customerId);

        log.info("Found {} service appointments for Customer ID: {}", appointments.size(), customerId);

        return appointments;
    }
}