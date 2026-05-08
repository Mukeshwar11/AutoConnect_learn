package com.autoconnect.service;

import com.autoconnect.entity.Customer;
import com.autoconnect.entity.Lead;
import com.autoconnect.entity.User;
import com.autoconnect.entity.Vehicle;
import com.autoconnect.exception.CustomerNotFoundException;
import com.autoconnect.exception.LeadNotFoundException;
import com.autoconnect.exception.ResourceNotFoundException;
import com.autoconnect.repository.CustomerRepository;
import com.autoconnect.repository.LeadRepository;
import com.autoconnect.repository.UserRepository;
import com.autoconnect.repository.VehicleRepository;
import com.autoconnect.requestdto.LeadCreateRequestDTO;
import com.autoconnect.requestdto.LeadUpdateRequestDTO;
import com.autoconnect.responsedto.LeadResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class LeadServiceImpl implements LeadService {

    private final LeadRepository leadRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;

    public LeadServiceImpl(LeadRepository leadRepository,
                           CustomerRepository customerRepository,
                           UserRepository userRepository,
                           VehicleRepository vehicleRepository) {
        this.leadRepository = leadRepository;
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @Override
    public LeadResponseDTO createLead(LeadCreateRequestDTO request) {
        log.info("Initiating lead creation for Customer ID: {} assigned to Sales Rep ID: {}",
                request.getCustomerId(), request.getAssignedToUserId());

        // 1. Fetch the Customer
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with id: " + request.getCustomerId()));

        // 2. Fetch the Sales Consultant
        User salesRep = userRepository.findById(request.getAssignedToUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Sales Rep not found with id: " + request.getAssignedToUserId()));

        // 3. Fetch the Vehicle
        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + request.getVehicleId()));

        // 4. Build and Save the Lead
        Lead lead = new Lead();
        lead.setCustomer(customer);
        lead.setAssignedTo(salesRep);
        lead.setVehicle(vehicle); // ✅ The crucial link!
        lead.setSource(request.getSource());
        lead.setInterestedModel(vehicle.getModel()); // Grab model from actual vehicle
        lead.setNotes(request.getNotes());

        Lead savedLead = leadRepository.save(lead);
        log.info("Successfully created Lead ID: {} for Vehicle ID: {}", savedLead.getLeadId(), vehicle.getVehicleId());

        return mapToDto(savedLead);
    }

    @Override
    public LeadResponseDTO getLeadById(Long leadId) {
        log.info("Fetching details for Lead ID: {}", leadId);

        Lead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> {
                    log.warn("Fetch failed: Lead ID {} not found", leadId);
                    return new LeadNotFoundException("Lead not found with id: " + leadId);
                });

        return mapToDto(lead);
    }

    @Override
    public List<LeadResponseDTO> getLeadsByCustomerId(Long customerId) {
        log.info("Fetching all leads for Customer ID: {}", customerId);

        List<Lead> leads = leadRepository.findByCustomer_CustomerId(customerId);
        log.info("Found {} leads for Customer ID: {}", leads.size(), customerId);

        return leads.stream()
                .map(this::mapToDto)
                .toList();
    }

    @Override
    public LeadResponseDTO updateLead(Long leadId, LeadUpdateRequestDTO request) {
        log.info("Attempting to update Lead ID: {}", leadId);

        Lead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> {
                    log.error("Update failed: Lead ID {} not found", leadId);
                    return new LeadNotFoundException("Lead not found with id: " + leadId);
                });

        if (request.getStatus() != null) {
            log.debug("Updating status for Lead ID: {} to {}", leadId, request.getStatus());
            lead.setStatus(request.getStatus());
        }

        if (request.getAssignedToUserId() != null) {
            log.info("Re-assigning Lead ID: {} to new Sales Rep ID: {}", leadId, request.getAssignedToUserId());
            User newSalesRep = userRepository.findById(request.getAssignedToUserId())
                    .orElseThrow(() -> {
                        log.error("Re-assignment failed: New Sales Rep ID {} not found", request.getAssignedToUserId());
                        return new ResourceNotFoundException("Sales Rep not found with id: " + request.getAssignedToUserId());
                    });
            lead.setAssignedTo(newSalesRep);
        }

        if (request.getNotes() != null) {
            lead.setNotes(request.getNotes());
        }

        Lead updatedLead = leadRepository.save(lead);
        log.info("Successfully updated Lead ID: {}", leadId);

        return mapToDto(updatedLead);
    }

    // --- HELPER METHOD ---
    private LeadResponseDTO mapToDto(Lead lead) {
        LeadResponseDTO dto = new LeadResponseDTO();
        dto.setLeadId(lead.getLeadId());
        dto.setCustomerId(lead.getCustomer().getCustomerId());
        dto.setCustomerName(lead.getCustomer().getName());

        if (lead.getVehicle() != null) {
            dto.setVehicleId(lead.getVehicle().getVehicleId());
        }

        dto.setSource(lead.getSource());
        dto.setInterestedModel(lead.getInterestedModel());
        dto.setStatus(lead.getStatus());

        if (lead.getAssignedTo() != null) {
            dto.setAssignedToUserId(lead.getAssignedTo().getUserId());
            dto.setAssignedToName(lead.getAssignedTo().getFullName());
        }

        dto.setCreatedAt(lead.getCreatedAt());
        dto.setNotes(lead.getNotes());

        return dto;
    }
}