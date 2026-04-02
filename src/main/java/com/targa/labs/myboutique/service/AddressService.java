package com.targa.labs.myboutique.service;

import com.targa.labs.myboutique.mapper.AddressMapper;
import org.springframework.stereotype.Service;

@Service
public class AddressService {

    private final AddressMapper addressMapper;

    public AddressService(AddressMapper addressMapper) {
        this.addressMapper = addressMapper;
    }
}
