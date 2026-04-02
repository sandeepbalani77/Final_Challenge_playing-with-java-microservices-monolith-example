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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CartService {

    private final Logger log = LoggerFactory.getLogger(CartService.class);

    private final CartRepository cartRepository;
    private final CustomerRepository customerRepository;
    private final CartMapper cartMapper;

    public CartService(CartRepository cartRepository, CustomerRepository customerRepository, CartMapper cartMapper) {
        this.cartRepository = cartRepository;
        this.customerRepository = customerRepository;
        this.cartMapper = cartMapper;
    }

    public Page<CartDto> findAll(Pageable pageable) {
        log.debug("Request to get all Carts");
        return this.cartRepository.findAll(pageable)
                .map(cartMapper::toDto);
    }

    public List<CartDto> findAllActiveCarts() {
        return this.cartRepository.findByStatus(CartStatus.NEW)
                .stream()
                .map(cartMapper::toDto)
                .collect(Collectors.toList());
    }

    public Cart create(Long customerId) {
        if (this.getActiveCart(customerId) == null) {
            Customer customer = this.customerRepository.findById(customerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Customer", customerId));

            Cart cart = new Cart(
                    customer,
                    CartStatus.NEW
            );

            return this.cartRepository.save(cart);
        } else {
            throw new BusinessRuleException("Customer already has an active cart");
        }
    }

    public CartDto createDto(Long customerId) {
        return cartMapper.toDto(this.create(customerId));
    }

    @Transactional(readOnly = true)
    public CartDto findById(Long id) {
        log.debug("Request to get Cart : {}", id);
        return this.cartRepository.findById(id).map(cartMapper::toDto).orElse(null);
    }

    public void delete(Long id) {
        log.debug("Request to delete Cart : {}", id);
        Cart cart = this.cartRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", id));

        cart.setStatus(CartStatus.CANCELED);

        this.cartRepository.save(cart);
    }

    public CartDto getActiveCart(Long customerId) {
        List<Cart> carts = this.cartRepository
                .findByStatusAndCustomerId(CartStatus.NEW, customerId);
        if (carts != null) {

            if (carts.size() == 1) {
                return cartMapper.toDto(carts.get(0));
            }
            if (carts.size() > 1) {
                throw new BusinessRuleException("Many active carts detected");
            }
        }

        return null;
    }
}
