package com.targa.labs.myboutique.service;

import com.targa.labs.myboutique.domain.Address;
import com.targa.labs.myboutique.domain.Cart;
import com.targa.labs.myboutique.domain.Order;
import com.targa.labs.myboutique.domain.enumeration.OrderStatus;
import com.targa.labs.myboutique.mapper.AddressMapper;
import com.targa.labs.myboutique.mapper.OrderMapper;
import com.targa.labs.myboutique.repository.OrderRepository;
import com.targa.labs.myboutique.web.dto.OrderDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderService {

    private final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final AddressMapper addressMapper;

    public OrderService(OrderRepository orderRepository, OrderMapper orderMapper, AddressMapper addressMapper) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.addressMapper = addressMapper;
    }

    public Page<OrderDto> findAll(Pageable pageable) {
        log.debug("Request to get all Orders");
        return this.orderRepository.findAll(pageable)
                .map(orderMapper::toDto);
    }

    @Transactional(readOnly = true)
    public OrderDto findById(Long id) {
        log.debug("Request to get Order : {}", id);
        return this.orderRepository.findById(id).map(orderMapper::toDto).orElse(null);
    }

    public List<OrderDto> findAllByUser(Long id) {
        return this.orderRepository.findByCartCustomer_Id(id)
                .stream()
                .map(orderMapper::toDto)
                .collect(Collectors.toList());
    }

    public OrderDto create(OrderDto orderDto) {
        log.debug("Request to create Order : {}", orderDto);
        return orderMapper.toDto(
                this.orderRepository.save(
                        new Order(
                                BigDecimal.ZERO,
                                OrderStatus.CREATION,
                                null,
                                null,
                                addressMapper.toEntity(orderDto.shipmentAddress()),
                                Collections.emptySet(),
                                null
                        )
                )
        );
    }

    public Order create(Cart cart, Address address) {
        log.debug("Request to create Order with a Cart : {}", cart);
        return this.orderRepository.save(
                new Order(
                        BigDecimal.ZERO,
                        OrderStatus.CREATION,
                        null,
                        null,
                        address,
                        Collections.emptySet(),
                        cart
                )
        );
    }

    public void delete(Long id) {
        log.debug("Request to delete Order : {}", id);
        this.orderRepository.deleteById(id);
    }
}
