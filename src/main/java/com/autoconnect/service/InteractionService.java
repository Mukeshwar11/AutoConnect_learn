package com.autoconnect.service;

import com.autoconnect.requestdto.InteractionCreateRequestDTO;
import com.autoconnect.requestdto.InteractionUpdateRequestDTO;
import com.autoconnect.responsedto.InteractionResponseDTO;

import java.util.List;

public interface InteractionService {

    InteractionResponseDTO createInteraction(Long customerId, InteractionCreateRequestDTO request);

    List<InteractionResponseDTO> getInteractionsByCustomerId(Long customerId);

    InteractionResponseDTO updateInteraction(Long interactionId, InteractionUpdateRequestDTO request);
}