package com.targa.labs.myboutique.service;

import com.targa.labs.myboutique.domain.Customer;
import com.targa.labs.myboutique.exception.ResourceNotFoundException;
import com.targa.labs.myboutique.mapper.CustomerMapper;
import com.targa.labs.myboutique.repository.CustomerRepository;
import com.targa.labs.myboutique.web.dto.CustomerDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CustomerService {
    private final Logger log = LoggerFactory.getLogger(CustomerService.class);

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    public CustomerService(CustomerRepository customerRepository, CustomerMapper customerMapper) {
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
    }

    public CustomerDto create(CustomerDto customerDto) {
        log.debug("Request to create Customer : {}", customerDto);
        return customerMapper.toDto(
                this.customerRepository.save(
                        new Customer(
                                customerDto.firstName(),
                                customerDto.lastName(),
                                customerDto.email(),
                                customerDto.telephone(),
                                Collections.emptySet(),
                                Boolean.TRUE
                        )
                )
        );
    }

    public Page<CustomerDto> findAll(Pageable pageable) {
        log.debug("Request to get all Customers");
        return this.customerRepository.findAll(pageable)
                .map(customerMapper::toDto);
    }

    @Transactional(readOnly = true)
    public CustomerDto findById(Long id) {
        log.debug("Request to get Customer : {}", id);
        return this.customerRepository.findById(id).map(customerMapper::toDto).orElse(null);
    }

    public List<CustomerDto> findAllActive() {
        log.debug("Request to get all active Customers");
        return this.customerRepository.findAllByEnabled(true)
                .stream()
                .map(customerMapper::toDto)
                .collect(Collectors.toList());
    }

    public List<CustomerDto> findAllInactive() {
        log.debug("Request to get all inactive Customers");
        return this.customerRepository.findAllByEnabled(false)
                .stream()
                .map(customerMapper::toDto)
                .collect(Collectors.toList());
    }

    public void delete(Long id) {
        log.debug("Request to delete Customer : {}", id);

        Customer customer = this.customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));

        customer.setEnabled(false);
        this.customerRepository.save(customer);
    }
}
