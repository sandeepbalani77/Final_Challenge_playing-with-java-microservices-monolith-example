package com.targa.labs.myboutique.service;

import com.targa.labs.myboutique.domain.Cart;
import com.targa.labs.myboutique.domain.Customer;
import com.targa.labs.myboutique.domain.enumeration.CartStatus;
import com.targa.labs.myboutique.exception.BusinessRuleException;
import com.targa.labs.myboutique.exception.ResourceNotFoundException;
import com.targa.labs.myboutique.mapper.CartMapper;
import com.targa.labs.myboutique.repository.CartRepository;
import com.targa.labs.myboutique.repository.CustomerRepository;
import com.targa.labs.myboutique.web.dto.CartDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CartMapper cartMapper;

    @InjectMocks
    private CartService cartService;

    private Customer customer;
    private Cart cart;
    private CartDto cartDto;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId(1L);
        customer.setFirstName("John");
        customer.setLastName("Doe");
        customer.setEmail("john@example.com");

        cart = new Cart();
        cart.setId(1L);
        cart.setCustomer(customer);
        cart.setStatus(CartStatus.NEW);

        cartDto = new CartDto(1L, 1L, "NEW");
    }

    @Test
    void shouldCreateCartWhenNoActiveCartExists() {
        when(cartRepository.findByStatusAndCustomerId(CartStatus.NEW, 1L))
                .thenReturn(Collections.emptyList());
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);
        when(cartMapper.toDto(cart)).thenReturn(cartDto);

        CartDto result = cartService.createDto(1L);

        assertThat(result).isNotNull();
        assertThat(result.customerId()).isEqualTo(1L);
        assertThat(result.status()).isEqualTo("NEW");
        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    void shouldThrowBusinessRuleExceptionWhenActiveCartExists() {
        when(cartRepository.findByStatusAndCustomerId(CartStatus.NEW, 1L))
                .thenReturn(List.of(cart));
        when(cartMapper.toDto(cart)).thenReturn(cartDto);

        assertThatThrownBy(() -> cartService.create(1L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("active cart");
    }

    @Test
    void shouldThrowResourceNotFoundWhenCustomerDoesNotExist() {
        when(cartRepository.findByStatusAndCustomerId(CartStatus.NEW, 999L))
                .thenReturn(Collections.emptyList());
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cartService.create(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Customer");
    }

    @Test
    void shouldSoftDeleteCart() {
        when(cartRepository.findById(1L)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        cartService.delete(1L);

        assertThat(cart.getStatus()).isEqualTo(CartStatus.CANCELED);
        verify(cartRepository).save(cart);
    }

    @Test
    void shouldThrowResourceNotFoundWhenDeletingNonexistentCart() {
        when(cartRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cartService.delete(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Cart");
    }

    @Test
    void shouldReturnActiveCart() {
        when(cartRepository.findByStatusAndCustomerId(CartStatus.NEW, 1L))
                .thenReturn(List.of(cart));
        when(cartMapper.toDto(cart)).thenReturn(cartDto);

        CartDto result = cartService.getActiveCart(1L);

        assertThat(result).isNotNull();
        assertThat(result.status()).isEqualTo("NEW");
    }

    @Test
    void shouldReturnNullWhenNoActiveCart() {
        when(cartRepository.findByStatusAndCustomerId(CartStatus.NEW, 1L))
                .thenReturn(Collections.emptyList());

        CartDto result = cartService.getActiveCart(1L);

        assertThat(result).isNull();
    }
}
