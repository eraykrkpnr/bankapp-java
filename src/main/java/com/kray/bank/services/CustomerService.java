package com.kray.bank.services;

import com.kray.bank.dto.CustomerDto;

public interface CustomerService {
    /**
     * @param customerId Müşteri id'si
     * @return CustomerDto Müşteri DTO'su
     */
    CustomerDto getCustomerById(Long customerId);

    /**
     * Yeni bir müşteri oluşturur.
     * @param customerDto Oluşturulacak müşteri bilgileri
     * @return Oluşturulan müşterinin DTO'su (genellikle ID'si atanmış hali)
     */
    CustomerDto createCustomer(CustomerDto customerDto);
}
