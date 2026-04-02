package com.targa.labs.myboutique.service;

import com.targa.labs.myboutique.domain.Address;
import com.targa.labs.myboutique.domain.Cart;
import com.targa.labs.myboutique.domain.Order;
import com.targa.labs.myboutique.domain.enumeration.OrderStatus;
import com.targa.labs.myboutique.mapper.AddressMapper;
import com.targa.labs.myboutique.mapper.OrderMapper;
import com.targa.labs.myboutique.repository.OrderRepository;
import com.targa.labs.myboutique.web.dto.AddressDto;
import com.targa.labs.myboutique.web.dto.OrderDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private AddressMapper addressMapper;

    @InjectMocks
    private OrderService orderService;

    private Order order;
    private OrderDto orderDto;

    @BeforeEach
    void setUp() {
        order = new Order();
        order.setId(1L);
        order.setTotalPrice(BigDecimal.TEN);
        order.setStatus(OrderStatus.CREATION);

        orderDto = new OrderDto(1L, BigDecimal.TEN, "CREATION", null, null, null, Collections.emptySet());
    }

    @Test
    void shouldFindAllOrdersWithPagination() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Order> orderPage = new PageImpl<>(List.of(order));
        when(orderRepository.findAll(pageable)).thenReturn(orderPage);
        when(orderMapper.toDto(order)).thenReturn(orderDto);

        Page<OrderDto> result = orderService.findAll(pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).status()).isEqualTo("CREATION");
    }

    @Test
    void shouldFindOrderById() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderMapper.toDto(order)).thenReturn(orderDto);

        OrderDto result = orderService.findById(1L);

        assertThat(result).isNotNull();
        assertThat(result.totalPrice()).isEqualTo(BigDecimal.TEN);
    }

    @Test
    void shouldCreateOrderWithAddress() {
        Cart cart = new Cart();
        Address address = new Address();

        when(orderRepository.save(any(Order.class))).thenReturn(order);

        Order result = orderService.create(cart, address);

        assertThat(result).isNotNull();
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void shouldDeleteOrder() {
        orderService.delete(1L);
        verify(orderRepository).deleteById(1L);
    }
}
