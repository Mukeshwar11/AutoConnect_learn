package com.autoconnect.service;

import com.autoconnect.requestdto.CustomerCreateRequestDTO;
import com.autoconnect.requestdto.CustomerUpdateRequestDTO;
import com.autoconnect.responsedto.CustomerResponseDTO;

import java.util.List;

public interface CustomerService {

    CustomerResponseDTO createCustomer(CustomerCreateRequestDTO request);

    CustomerResponseDTO getCustomerById(Long customerId);

    List<CustomerResponseDTO> searchCustomerByName(String name);

    CustomerResponseDTO updateCustomer(Long customerId, CustomerUpdateRequestDTO request);
}
