package com.axity.rentavehiculos.service.impl;

import com.axity.rentavehiculos.dto.CustomerRequest;
import com.axity.rentavehiculos.dto.CustomerResponse;
import com.axity.rentavehiculos.entity.Customer;
import com.axity.rentavehiculos.exception.BusinessException;
import com.axity.rentavehiculos.exception.ResourceNotFoundException;
import com.axity.rentavehiculos.mapper.CustomerMapper;
import com.axity.rentavehiculos.repository.CustomerRepository;
import com.axity.rentavehiculos.repository.RentalRepository;
import com.axity.rentavehiculos.service.CustomerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final RentalRepository rentalRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository, RentalRepository rentalRepository) {
        this.customerRepository = customerRepository;
        this.rentalRepository = rentalRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerResponse> findAll(String search) {
        List<Customer> customers;
        if (search == null || search.isBlank()) {
            customers = customerRepository.findAllByOrderByFullNameAsc();
        } else {
            customers = customerRepository.findByFullNameContainingIgnoreCaseOrderByFullName(search.trim());
        }
        return customers.stream().map(CustomerMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse findById(Long id) {
        return CustomerMapper.toResponse(getCustomer(id));
    }

    @Override
    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        Customer customer = new Customer();
        CustomerMapper.updateEntity(customer, request);
        return CustomerMapper.toResponse(customerRepository.save(customer));
    }

    @Override
    @Transactional
    public CustomerResponse update(Long id, CustomerRequest request) {
        Customer customer = getCustomer(id);
        CustomerMapper.updateEntity(customer, request);
        return CustomerMapper.toResponse(customerRepository.save(customer));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Customer customer = getCustomer(id);
        // No se borra si tiene rentas para no perder el historial
        if (rentalRepository.existsByCustomerId(id)) {
            throw new BusinessException("No se puede eliminar el cliente porque tiene rentas registradas");
        }
        customerRepository.delete(customer);
    }

    private Customer getCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el cliente con id " + id));
    }
}
