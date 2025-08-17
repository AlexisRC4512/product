package com.challenge.product.application;

import com.challenge.product.web.dto.ProductRequestDto;
import com.challenge.product.web.dto.ProductResponseDto;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductService {
    Mono<ProductResponseDto> create(ProductRequestDto request);
    Flux<ProductResponseDto> findAll();
    Mono<ProductResponseDto> findById(String id);
    Mono<ProductResponseDto> update(String id, ProductRequestDto request);
    Mono<Void> delete(String id);
}
