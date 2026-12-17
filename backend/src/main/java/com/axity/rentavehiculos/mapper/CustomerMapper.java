package com.axity.rentavehiculos.mapper;

import com.axity.rentavehiculos.dto.CustomerRequest;
import com.axity.rentavehiculos.dto.CustomerResponse;
import com.axity.rentavehiculos.entity.Customer;

/**
 * Convierte entre la entidad Customer y sus DTOs.
 */
public class CustomerMapper {

    private CustomerMapper() {
    }

    public static CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFullName(),
                customer.getAddress(),
                customer.getBirthDate(),
                customer.getPhone()
        );
    }

    public static void updateEntity(Customer customer, CustomerRequest request) {
        customer.setFullName(request.fullName().trim());
        customer.setAddress(request.address().trim());
        customer.setBirthDate(request.birthDate());
        customer.setPhone(request.phone());
    }
}
