package com.autoconnect.service;

import com.autoconnect.requestdto.ApproveDealRequestDTO;
import com.autoconnect.responsedto.DealResponseDTO;

import java.util.List;

public interface DealService {

    DealResponseDTO createDeal(Long quoteId, Long salesPersonId);

    DealResponseDTO approveDeal(Long dealId, ApproveDealRequestDTO request);

    DealResponseDTO getDealById(Long dealId);

    List<DealResponseDTO> getDealsBySalesPerson(Long salesPersonId);

    List<DealResponseDTO> getDealsByStatus(String status);
}
