package com.targa.labs.myboutique.service;

import com.targa.labs.myboutique.domain.Product;
import com.targa.labs.myboutique.domain.Review;
import com.targa.labs.myboutique.domain.enumeration.ProductStatus;
import com.targa.labs.myboutique.exception.ResourceNotFoundException;
import com.targa.labs.myboutique.mapper.ProductMapper;
import com.targa.labs.myboutique.repository.CategoryRepository;
import com.targa.labs.myboutique.repository.ProductRepository;
import com.targa.labs.myboutique.web.dto.ProductDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;

@Service
@Transactional
public class ProductService {
    private final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.productMapper = productMapper;
    }

    public Page<ProductDto> findAll(Pageable pageable) {
        log.debug("Request to get all Products");
        return this.productRepository.findAll(pageable)
                .map(productMapper::toDto);
    }

    @Transactional(readOnly = true)
    public ProductDto findById(Long id) {
        log.debug("Request to get Product : {}", id);
        return this.productRepository.findById(id).map(productMapper::toDto).orElse(null);
    }

    public ProductDto create(ProductDto productDto) {
        log.debug("Request to create Product : {}", productDto);

        return productMapper.toDto(this.productRepository.save(
                new Product(
                        productDto.name(),
                        productDto.description(),
                        productDto.price(),
                        ProductStatus.valueOf(productDto.status()),
                        productDto.salesCounter(),
                        Collections.emptySet(),
                        categoryRepository.findById(productDto.categoryId()).orElse(null)
                )));
    }

    public ProductDto addReview(Long productId, Review review) {
        Product product = this.productRepository
                .findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", productId));
        product.getReviews().add(review);
        this.productRepository.saveAndFlush(product);
        return productMapper.toDto(product);
    }

    public void delete(Long id) {
        log.debug("Request to delete Product : {}", id);
        this.productRepository.deleteById(id);
    }
}
