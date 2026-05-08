package com.autoconnect.controller;

import com.autoconnect.requestdto.InteractionCreateRequestDTO;
import com.autoconnect.requestdto.InteractionUpdateRequestDTO;
import com.autoconnect.responsedto.InteractionResponseDTO;
import com.autoconnect.service.InteractionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/customers")
@Slf4j // <-- The Logger!
public class InteractionController {

    private final InteractionService interactionService;

    public InteractionController(InteractionService interactionService) {
        this.interactionService = interactionService;
    }

    // ✅ CREATE: Sales and Service staff log their calls and emails here
    @PostMapping("/{customerId}/interactions")
    @PreAuthorize("hasAnyRole('SALES_CONSULTANT', 'SERVICE_ADVISOR', 'ADMIN')")
    public InteractionResponseDTO createInteraction(
            @PathVariable Long customerId,
            @RequestBody InteractionCreateRequestDTO request) {

        log.info("API Hit: POST /customers/{}/interactions - Logging new communication", customerId);
        return interactionService.createInteraction(customerId, request);
    }

    // ✅ READ: Sales, Service, Admins, and Auditors can view the history
    @GetMapping("/{customerId}/interactions")
    @PreAuthorize("hasAnyRole('SALES_CONSULTANT', 'SERVICE_ADVISOR', 'ADMIN', 'AUDITOR')")
    public List<InteractionResponseDTO> getInteractions(
            @PathVariable Long customerId) {

        log.info("API Hit: GET /customers/{}/interactions - Fetching communication history", customerId);
        return interactionService.getInteractionsByCustomerId(customerId);
    }

    // ✅ UPDATE: Fix typos or hide notes
    @PatchMapping("/interactions/{interactionId}")
    @PreAuthorize("hasAnyRole('SALES_CONSULTANT', 'SERVICE_ADVISOR', 'ADMIN')")
    public InteractionResponseDTO updateInteraction(
            @PathVariable Long interactionId,
            @RequestBody InteractionUpdateRequestDTO request) {

        log.info("API Hit: PATCH /customers/interactions/{} - Updating interaction record", interactionId);
        return interactionService.updateInteraction(interactionId, request);
    }
}