package com.targa.labs.myboutique.web;

import com.targa.labs.myboutique.service.PaymentService;
import com.targa.labs.myboutique.web.dto.PaymentDto;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import static com.targa.labs.myboutique.common.Web.API;

@RestController
@RequestMapping(API + "/payments")
public class PaymentResource {

    private final PaymentService paymentService;

    public PaymentResource(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    public Page<PaymentDto> findAll(Pageable pageable) {
        return this.paymentService.findAll(pageable);
    }

    @GetMapping("/{id}")
    public PaymentDto findById(@PathVariable Long id) {
        return this.paymentService.findById(id);
    }

    @PostMapping
    public PaymentDto create(@Valid @RequestBody PaymentDto paymentDto) {
        return this.paymentService.create(paymentDto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        this.paymentService.delete(id);
    }
}
