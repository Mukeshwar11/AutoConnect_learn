package com.autoconnect.service;

import com.autoconnect.responsedto.InvoiceSalesResponseDTO;

public interface InvoiceSalesService {

    InvoiceSalesResponseDTO generateInvoiceFromDeal(Long dealId);

    InvoiceSalesResponseDTO payInvoice(Long invoiceId);
}