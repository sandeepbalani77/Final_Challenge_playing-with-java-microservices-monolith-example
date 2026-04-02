package com.targa.labs.myboutique.service;

import com.targa.labs.myboutique.domain.Order;
import com.targa.labs.myboutique.domain.Payment;
import com.targa.labs.myboutique.domain.enumeration.PaymentStatus;
import com.targa.labs.myboutique.exception.ResourceNotFoundException;
import com.targa.labs.myboutique.mapper.PaymentMapper;
import com.targa.labs.myboutique.repository.OrderRepository;
import com.targa.labs.myboutique.repository.PaymentRepository;
import com.targa.labs.myboutique.web.dto.PaymentDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PaymentService {
    private final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final PaymentMapper paymentMapper;

    public PaymentService(PaymentRepository paymentRepository, OrderRepository orderRepository, PaymentMapper paymentMapper) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.paymentMapper = paymentMapper;
    }

    public Page<PaymentDto> findAll(Pageable pageable) {
        log.debug("Request to get all Payments");
        return this.paymentRepository.findAll(pageable)
                .map(paymentMapper::toDto);
    }

    @Transactional(readOnly = true)
    public PaymentDto findById(Long id) {
        log.debug("Request to get Payment : {}", id);
        return this.paymentRepository
                .findById(id)
                .map(paymentMapper::toDto)
                .orElse(null);
    }

    public PaymentDto create(PaymentDto paymentDto) {
        log.debug("Request to create Payment : {}", paymentDto);

        Order order =
                this.orderRepository
                        .findById(paymentDto.orderId())
                        .orElseThrow(() -> new ResourceNotFoundException("Order", paymentDto.orderId()));

        return paymentMapper.toDto(this.paymentRepository.save(
                new Payment(
                        paymentDto.paypalPaymentId(),
                        PaymentStatus.valueOf(paymentDto.status()),
                        order
                )
        ));
    }

    public void delete(Long id) {
        log.debug("Request to delete Payment : {}", id);
        this.paymentRepository.deleteById(id);
    }
}
