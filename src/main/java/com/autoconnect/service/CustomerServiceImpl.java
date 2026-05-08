package com.autoconnect.service;

import com.autoconnect.entity.Customer;
import com.autoconnect.entity.User;
import com.autoconnect.entity.Vehicle;
import com.autoconnect.exception.CustomerNotFoundException;
import com.autoconnect.repository.CustomerRepository;
import com.autoconnect.repository.UserRepository;
import com.autoconnect.repository.VehicleRepository;
import com.autoconnect.requestdto.CustomerCreateRequestDTO;
import com.autoconnect.requestdto.CustomerUpdateRequestDTO;
import com.autoconnect.responsedto.CustomerResponseDTO;
import com.autoconnect.security.CustomUserDetails;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j; // <-- ADDED IMPORT
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j // <-- ADDED ANNOTATION
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;

    private final ObjectMapper objectMapper;

    public CustomerServiceImpl(CustomerRepository customerRepository,
                               UserRepository userRepository,
                               VehicleRepository vehicleRepository,
                               ObjectMapper objectMapper) {
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public CustomerResponseDTO createCustomer(CustomerCreateRequestDTO request) {
        log.info("Starting customer profile creation process...");

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        Long userId = userDetails.getUserId();
        log.debug("Extracted User ID: {} from Security Context", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.error("Failed to create customer: User ID {} not found in database", userId);
                    return new RuntimeException("User not found");
                });

        Customer customer = new Customer();
        customer.setUserId(userId);
        customer.setName(user.getFullName());

        String contactInfoJson = String.format(
                "{\"email\":\"%s\",\"phoneNo\":\"%s\"}",
                user.getEmail(),
                user.getPhoneNo()
        );

        customer.setContactInfoJson(contactInfoJson);
        customer.setPreferredDealerId(request.getPreferredDealerId());

        if (request.getVehicleIds() != null && !request.getVehicleIds().isEmpty()) {
            log.info("Processing {} vehicle IDs for new customer", request.getVehicleIds().size());
            customer.setVehicleOwnershipJson(
                    buildVehicleOwnershipJsonFromIds(request.getVehicleIds())
            );
        } else {
            log.info("No vehicle IDs provided. Setting empty vehicle ownership list.");
            customer.setVehicleOwnershipJson("[]");
        }

        Customer savedCustomer = customerRepository.save(customer);
        log.info("Successfully created customer profile with ID: {}", savedCustomer.getCustomerId());

        return mapToResponse(savedCustomer);
    }

    @Override
    public CustomerResponseDTO getCustomerById(Long customerId) {
        log.info("Fetching customer details for ID: {}", customerId);

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> {
                    log.warn("Customer fetch failed. ID {} not found", customerId);
                    return new CustomerNotFoundException("Customer not found with id: " + customerId);
                });

        log.debug("Successfully retrieved customer ID: {}", customerId);
        return mapToResponse(customer);
    }

    @Override
    public List<CustomerResponseDTO> searchCustomerByName(String name) {
        log.info("Executing search for customers by name (Input obfuscated for PII protection)");

        List<Customer> results = customerRepository.findByNameContainingIgnoreCase(name);

        log.info("Search completed. Found {} matching customers.", results.size());

        return results.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public CustomerResponseDTO updateCustomer(Long customerId,
                                              CustomerUpdateRequestDTO request) {
        log.info("Attempting to update customer profile for ID: {}", customerId);

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> {
                    log.warn("Customer update failed. ID {} not found", customerId);
                    return new CustomerNotFoundException("Customer not found with id: " + customerId);
                });

        // Replaced System.out.println with proper logging!
        log.debug("Incoming vehicleIds payload = {}", request.getVehicleIds());

        if (request.getPreferredDealerId() != null) {
            log.info("Updating preferred dealer ID to: {}", request.getPreferredDealerId());
            customer.setPreferredDealerId(request.getPreferredDealerId());
        }

        if (request.getVehicleIds() != null) {
            log.info("Updating vehicle ownership JSON with {} vehicles", request.getVehicleIds().size());
            customer.setVehicleOwnershipJson(
                    buildVehicleOwnershipJsonFromIds(request.getVehicleIds())
            );
        }

        Customer updatedCustomer = customerRepository.save(customer);
        log.info("Successfully updated customer profile for ID: {}", customerId);

        return mapToResponse(updatedCustomer);
    }

    private String buildVehicleOwnershipJsonFromIds(List<Long> vehicleIds) {
        log.debug("Building Vehicle Ownership JSON for IDs: {}", vehicleIds);

        List<Long> orderedUniqueIds = vehicleIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (orderedUniqueIds.isEmpty()) {
            log.debug("Filtered vehicle list is empty. Returning blank JSON array.");
            return "[]";
        }

        List<Vehicle> vehicles = vehicleRepository.findAllById(orderedUniqueIds);

        Set<Long> foundIds = vehicles.stream()
                .map(Vehicle::getVehicleId)
                .collect(Collectors.toSet());

        List<Long> missing = orderedUniqueIds.stream()
                .filter(id -> !foundIds.contains(id))
                .toList();

        if (!missing.isEmpty()) {
            log.error("Data Integrity Error: Vehicles not found in database for IDs: {}", missing);
            throw new RuntimeException("Vehicle not found for IDs: " + missing);
        }

        Map<Long, Vehicle> vehicleMap = vehicles.stream()
                .collect(Collectors.toMap(Vehicle::getVehicleId, v -> v));

        List<VehicleJsonItem> payload = orderedUniqueIds.stream()
                .map(vehicleMap::get)
                .map(v -> new VehicleJsonItem(
                        v.getVehicleId(),
                        v.getMake(),
                        v.getModel(),
                        v.getYear(),
                        v.getColor(),
                        v.getMileage(),
                        v.getCondition() != null ? v.getCondition().name() : null,
                        v.getStatus(),
                        v.getBasePrice(),
                        v.getMsrp()
                ))
                .toList();

        try {
            String jsonResult = objectMapper.writeValueAsString(payload);
            log.debug("Successfully generated JSON payload for vehicles");
            return jsonResult;
        } catch (JsonProcessingException e) {
            log.error("Fatal Error: Failed to serialize vehicle ownership to JSON", e);
            throw new RuntimeException("Failed to create vehicle ownership JSON", e);
        }
    }

    private CustomerResponseDTO mapToResponse(Customer customer) {
        CustomerResponseDTO dto = new CustomerResponseDTO();

        dto.setCustomerId(customer.getCustomerId());
        dto.setUserId(customer.getUserId());
        dto.setName(customer.getName());
        dto.setContactInfoJson(customer.getContactInfoJson());
        dto.setPreferredDealerId(customer.getPreferredDealerId());
        dto.setVehicleOwnershipJson(customer.getVehicleOwnershipJson());

        if (customer.getStatus() != null) {
            dto.setStatus(customer.getStatus().name());
        }

        if (customer.getLoyaltyTier() != null) {
            dto.setLoyaltyTier(customer.getLoyaltyTier().name());
        }

        dto.setCreatedAt(customer.getCreatedAt());

        return dto;
    }

    private static class VehicleJsonItem {

        public Long vehicleId;
        public String make;
        public String model;
        public int year;
        public String color;
        public long mileage;
        public String condition;
        public String status;
        public Double basePrice;
        public Double msrp;

        public VehicleJsonItem(Long vehicleId,
                               String make,
                               String model,
                               int year,
                               String color,
                               long mileage,
                               String condition,
                               String status,
                               Double basePrice,
                               Double msrp) {
            this.vehicleId = vehicleId;
            this.make = make;
            this.model = model;
            this.year = year;
            this.color = color;
            this.mileage = mileage;
            this.condition = condition;
            this.status = status;
            this.basePrice = basePrice;
            this.msrp = msrp;
        }
    }
}