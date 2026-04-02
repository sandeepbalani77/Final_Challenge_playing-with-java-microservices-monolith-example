package com.targa.labs.myboutique.service;

import com.targa.labs.myboutique.domain.Customer;
import com.targa.labs.myboutique.exception.ResourceNotFoundException;
import com.targa.labs.myboutique.mapper.CustomerMapper;
import com.targa.labs.myboutique.repository.CustomerRepository;
import com.targa.labs.myboutique.web.dto.CustomerDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerMapper customerMapper;

    @InjectMocks
    private CustomerService customerService;

    private Customer customer;
    private CustomerDto customerDto;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId(1L);
        customer.setFirstName("John");
        customer.setLastName("Doe");
        customer.setEmail("john@example.com");
        customer.setTelephone("1234567890");
        customer.setEnabled(true);

        customerDto = new CustomerDto(1L, "John", "Doe", "john@example.com", "1234567890");
    }

    @Test
    void shouldSoftDeleteCustomer() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);

        customerService.delete(1L);

        assertThat(customer.getEnabled()).isFalse();
        verify(customerRepository).save(customer);
    }

    @Test
    void shouldThrowResourceNotFoundWhenDeletingNonexistentCustomer() {
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.delete(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Customer");
    }

    @Test
    void shouldFindActiveCustomers() {
        when(customerRepository.findAllByEnabled(true)).thenReturn(List.of(customer));
        when(customerMapper.toDto(customer)).thenReturn(customerDto);

        List<CustomerDto> result = customerService.findAllActive();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).firstName()).isEqualTo("John");
    }

    @Test
    void shouldFindInactiveCustomers() {
        customer.setEnabled(false);
        when(customerRepository.findAllByEnabled(false)).thenReturn(List.of(customer));
        when(customerMapper.toDto(customer)).thenReturn(customerDto);

        List<CustomerDto> result = customerService.findAllInactive();

        assertThat(result).hasSize(1);
    }

    @Test
    void shouldCreateCustomer() {
        CustomerDto newCustomerDto = new CustomerDto(null, "Jane", "Doe", "jane@example.com", "0987654321");
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);
        when(customerMapper.toDto(any(Customer.class))).thenReturn(customerDto);

        CustomerDto result = customerService.create(newCustomerDto);

        assertThat(result).isNotNull();
        verify(customerRepository).save(any(Customer.class));
    }
}
