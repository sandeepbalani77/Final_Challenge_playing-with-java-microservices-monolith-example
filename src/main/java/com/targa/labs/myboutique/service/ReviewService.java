package com.targa.labs.myboutique.service;

import com.targa.labs.myboutique.domain.Review;
import com.targa.labs.myboutique.mapper.ReviewMapper;
import com.targa.labs.myboutique.repository.ReviewRepository;
import com.targa.labs.myboutique.web.dto.ReviewDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ReviewService {
    private final Logger log = LoggerFactory.getLogger(ReviewService.class);

    private final ReviewRepository reviewRepository;
    private final ReviewMapper reviewMapper;

    public ReviewService(ReviewRepository reviewRepository, ReviewMapper reviewMapper) {
        this.reviewRepository = reviewRepository;
        this.reviewMapper = reviewMapper;
    }

    public Page<ReviewDto> findAll(Pageable pageable) {
        log.debug("Request to get all Reviews");
        return this.reviewRepository.findAll(pageable)
                .map(reviewMapper::toDto);
    }

    @Transactional(readOnly = true)
    public ReviewDto findById(Long id) {
        log.debug("Request to get Review : {}", id);
        return this.reviewRepository.findById(id).map(reviewMapper::toDto).orElse(null);
    }

    public ReviewDto createDto(ReviewDto reviewDto) {
        log.debug("Request to create Review : {}", reviewDto);
        return reviewMapper.toDto(create(reviewDto));
    }

    public Review create(ReviewDto reviewDto) {
        return this.reviewRepository.save(
                new Review(
                        reviewDto.title(),
                        reviewDto.description(),
                        reviewDto.rating()
                )
        );
    }

    public void delete(Long id) {
        log.debug("Request to delete Review : {}", id);
        this.reviewRepository.deleteById(id);
    }
}
