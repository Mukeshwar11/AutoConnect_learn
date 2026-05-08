package com.autoconnect.service;

import com.autoconnect.requestdto.LeadCreateRequestDTO;
import com.autoconnect.requestdto.LeadUpdateRequestDTO;
import com.autoconnect.responsedto.LeadResponseDTO;

import java.util.List;

public interface LeadService {
    LeadResponseDTO createLead(LeadCreateRequestDTO request);
    LeadResponseDTO getLeadById(Long leadId);
    List<LeadResponseDTO> getLeadsByCustomerId(Long customerId);
    LeadResponseDTO updateLead(Long leadId, LeadUpdateRequestDTO request);
}