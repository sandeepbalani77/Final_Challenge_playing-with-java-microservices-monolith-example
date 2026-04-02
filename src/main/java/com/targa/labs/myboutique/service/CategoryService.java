package com.targa.labs.myboutique.service;

import com.targa.labs.myboutique.domain.Category;
import com.targa.labs.myboutique.exception.ResourceNotFoundException;
import com.targa.labs.myboutique.mapper.CategoryMapper;
import com.targa.labs.myboutique.repository.CategoryRepository;
import com.targa.labs.myboutique.web.dto.CategoryDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;

@Service
@Transactional
public class CategoryService {

    private final Logger log = LoggerFactory.getLogger(CategoryService.class);

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    public CategoryService(CategoryRepository categoryRepository, CategoryMapper categoryMapper) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
    }

    public Page<CategoryDto> findAll(Pageable pageable) {
        log.debug("Request to get all Categories");
        return this.categoryRepository.findAll(pageable)
                .map(categoryMapper::toDto);
    }

    @Transactional(readOnly = true)
    public CategoryDto findById(Long id) {
        log.debug("Request to get Category : {}", id);
        return this.categoryRepository.findById(id).map(categoryMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
    }

    public CategoryDto create(CategoryDto categoryDto) {
        log.debug("Request to create Category : {}", categoryDto);
        return categoryMapper.toDto(this.categoryRepository.save(
                new Category(
                        categoryDto.name(),
                        categoryDto.description(),
                        Collections.emptySet()
                )
        ));
    }

    public void delete(Long id) {
        log.debug("Request to delete Category : {}", id);
        this.categoryRepository.deleteById(id);
    }
}
