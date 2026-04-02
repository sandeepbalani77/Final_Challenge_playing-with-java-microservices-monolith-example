package com.targa.labs.myboutique.service;

import com.targa.labs.myboutique.domain.Order;
import com.targa.labs.myboutique.domain.OrderItem;
import com.targa.labs.myboutique.domain.Product;
import com.targa.labs.myboutique.exception.ResourceNotFoundException;
import com.targa.labs.myboutique.mapper.OrderItemMapper;
import com.targa.labs.myboutique.repository.OrderItemRepository;
import com.targa.labs.myboutique.repository.OrderRepository;
import com.targa.labs.myboutique.repository.ProductRepository;
import com.targa.labs.myboutique.web.dto.OrderItemDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class OrderItemService {

    private final Logger log = LoggerFactory.getLogger(OrderItemService.class);

    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OrderItemMapper orderItemMapper;

    public OrderItemService(OrderItemRepository orderItemRepository,
                            OrderRepository orderRepository,
                            ProductRepository productRepository,
                            OrderItemMapper orderItemMapper) {
        this.orderItemRepository = orderItemRepository;
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.orderItemMapper = orderItemMapper;
    }

    public Page<OrderItemDto> findAll(Pageable pageable) {
        log.debug("Request to get all OrderItems");
        return this.orderItemRepository.findAll(pageable)
                .map(orderItemMapper::toDto);
    }

    @Transactional(readOnly = true)
    public OrderItemDto findById(Long id) {
        log.debug("Request to get OrderItem : {}", id);
        return this.orderItemRepository.findById(id).map(orderItemMapper::toDto).orElse(null);
    }

    public OrderItemDto create(OrderItemDto orderItemDto) {
        log.debug("Request to create OrderItem : {}", orderItemDto);
        Order order =
                this.orderRepository
                        .findById(orderItemDto.orderId())
                        .orElseThrow(() -> new ResourceNotFoundException("Order", orderItemDto.orderId()));

        Product product =
                this.productRepository
                        .findById(orderItemDto.productId())
                        .orElseThrow(() -> new ResourceNotFoundException("Product", orderItemDto.productId()));

        OrderItem orderItem = this.orderItemRepository.save(
                new OrderItem(
                        orderItemDto.quantity(),
                        product,
                        order
                ));

        order.setTotalPrice(
                order.getTotalPrice().add(orderItem.getProduct().getPrice())
        );

        this.orderRepository.save(order);

        return orderItemMapper.toDto(orderItem);
    }

    public void delete(Long id) {
        log.debug("Request to delete OrderItem : {}", id);
        this.orderItemRepository.deleteById(id);
    }
}
