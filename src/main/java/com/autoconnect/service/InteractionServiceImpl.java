package com.autoconnect.service;

import com.autoconnect.entity.Customer;
import com.autoconnect.entity.Interaction;
import com.autoconnect.exception.InteractionNotFoundException;
import com.autoconnect.repository.CustomerRepository;
import com.autoconnect.repository.InteractionRepository;
import com.autoconnect.requestdto.InteractionCreateRequestDTO;
import com.autoconnect.requestdto.InteractionUpdateRequestDTO;
import com.autoconnect.responsedto.InteractionResponseDTO;
import com.autoconnect.enums.InteractionChannel;
import com.autoconnect.security.CustomUserDetails;
import lombok.extern.slf4j.Slf4j; // <-- Added Logger Import
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j // <-- Added Logger Annotation
public class InteractionServiceImpl implements InteractionService {

    private final InteractionRepository interactionRepository;
    private final CustomerRepository customerRepository;

    public InteractionServiceImpl(InteractionRepository interactionRepository,
                                  CustomerRepository customerRepository) {
        this.interactionRepository = interactionRepository;
        this.customerRepository = customerRepository;
    }

    @Override
    public InteractionResponseDTO createInteraction(Long customerId, InteractionCreateRequestDTO request) {
        log.info("Initiating new interaction log for Customer ID: {}", customerId);

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> {
                    log.error("Interaction creation failed: Customer ID {} not found", customerId);
                    return new RuntimeException("Customer not found");
                });

        if (request.getChannel() == null) {
            log.warn("Interaction rejected: Communication channel is missing in request");
            throw new RuntimeException("channel is required");
        }

        CustomUserDetails user =
                (CustomUserDetails) SecurityContextHolder.getContext()
                        .getAuthentication().getPrincipal();

        Long staffId = user.getUserId();
        log.debug("Staff ID {} is recording a {} interaction", staffId, request.getChannel());

        Interaction interaction = new Interaction();
        interaction.setCustomer(customer);
        interaction.setUserId(staffId);
        interaction.setChannel(request.getChannel());
        interaction.setMessage(request.getMessage());
        interaction.setOutcome(request.getOutcome());

        if (request.getVisibleToCustomer() != null) {
            interaction.setVisibleToCustomer(request.getVisibleToCustomer());
        }

        Interaction savedInteraction = interactionRepository.save(interaction);
        log.info("Successfully saved interaction ID: {} for Customer: {}",
                savedInteraction.getInteractionId(), customer.getName());

        return mapToDto(savedInteraction);
    }

    @Override
    public List<InteractionResponseDTO> getInteractionsByCustomerId(Long customerId) {
        log.info("Fetching communication history for Customer ID: {}", customerId);

        List<Interaction> interactions = interactionRepository.findByCustomer_CustomerId(customerId);

        log.info("Found {} interactions for Customer ID: {}", interactions.size(), customerId);

        return interactions.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public InteractionResponseDTO updateInteraction(Long interactionId, InteractionUpdateRequestDTO request) {
        log.info("Attempting to update Interaction ID: {}", interactionId);

        Interaction interaction = interactionRepository.findById(interactionId)
                .orElseThrow(() -> {
                    log.error("Update failed: Interaction ID {} not found", interactionId);
                    return new InteractionNotFoundException("Interaction not found");
                });

        if (request.getChannel() != null) {
            log.debug("Updating channel to: {}", request.getChannel());
            interaction.setChannel(request.getChannel());
        }
        if (request.getMessage() != null) interaction.setMessage(request.getMessage());
        if (request.getOutcome() != null) interaction.setOutcome(request.getOutcome());
        if (request.getVisibleToCustomer() != null)
            interaction.setVisibleToCustomer(request.getVisibleToCustomer());

        Interaction updatedInteraction = interactionRepository.save(interaction);
        log.info("Successfully updated Interaction ID: {}", interactionId);

        return mapToDto(updatedInteraction);
    }

    private InteractionResponseDTO mapToDto(Interaction interaction) {
        InteractionResponseDTO dto = new InteractionResponseDTO();
        dto.setInteractionId(interaction.getInteractionId());
        dto.setCustomerId(interaction.getCustomer().getCustomerId());
        dto.setCustomerName(interaction.getCustomer().getName());
        dto.setUserId(interaction.getUserId());
        dto.setChannel(interaction.getChannel());
        dto.setMessage(interaction.getMessage());
        dto.setOutcome(interaction.getOutcome());
        dto.setVisibleToCustomer(interaction.isVisibleToCustomer());
        dto.setTimestamp(interaction.getTimestamp());
        return dto;
    }
}