package com.autoconnect.service;

import com.autoconnect.responsedto.QuoteResponseDTO;
import java.util.List;
import com.autoconnect.requestdto.CreateQuoteRequestDTO;


public interface QuoteService {

    QuoteResponseDTO createQuoteFromLead(Long leadId);

    QuoteResponseDTO getQuoteById(Long quoteId);

    List<QuoteResponseDTO> getQuotesByCustomer(Long customerId);

    QuoteResponseDTO approveQuote(Long quoteId);
    QuoteResponseDTO updateQuoteDetails(Long quoteId, CreateQuoteRequestDTO request);

}
