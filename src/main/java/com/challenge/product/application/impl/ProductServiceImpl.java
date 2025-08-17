package com.challenge.product.application.impl;

import com.challenge.product.application.ProductService;
import com.challenge.product.domain.entity.Product;
import com.challenge.product.domain.exception.ProductNotFoundException;
import com.challenge.product.web.dto.ProductRequestDto;
import com.challenge.product.web.dto.ProductResponseDto;
import com.challenge.product.web.mapper.ProductMapper;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@Log4j2
@Service
public class ProductServiceImpl implements ProductService {

    private final CopyOnWriteArrayList<Product> products = new CopyOnWriteArrayList<>();
    private final ProductMapper productMapper;
    private final AtomicLong counter = new AtomicLong(1);

    public ProductServiceImpl(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    @Override
    public Mono<ProductResponseDto> create(ProductRequestDto request) {
        return Mono.fromSupplier(() -> Optional.ofNullable(productMapper.toEntity(request))
                        .map(product -> {
                            product.setId(String.valueOf(counter.getAndIncrement()));
                            products.add(product);
                            return productMapper.toResponseDto(product);
                        })
                        .orElseThrow(() -> new RuntimeException("Failed to map product")))
                .onErrorResume(ex -> {
                    log.error("Error creating product: {}", ex.getMessage());
                    return Mono.error(new RuntimeException("Error creating product"));
                });
    }

    @Override
    public Flux<ProductResponseDto> findAll() {
        return Flux.fromIterable(products)
                .filter(p -> p != null)
                .map(productMapper::toResponseDto)
                .switchIfEmpty(Flux.error(new RuntimeException("No products found")));
    }

    @Override
    public Mono<ProductResponseDto> findById(String id) {
        return Flux.fromIterable(products)
                .filter(p -> p != null && p.getId().equals(id))
                .next()
                .map(productMapper::toResponseDto)
                .switchIfEmpty(Mono.error(
                        new ProductNotFoundException("Product not found with id: " + id)
                ));
    }

    @Override
    public Mono<ProductResponseDto> update(String id, ProductRequestDto request) {
        return findById(id)
                .flatMap(existingDto -> Flux.fromIterable(products)
                        .filter(p -> p.getId().equals(id))
                        .next()
                        .map(product -> {
                            product.setName(request.name());
                            product.setPrice(request.price());
                            return productMapper.toResponseDto(product);
                        })
                        .switchIfEmpty(Mono.error(new ProductNotFoundException("Product not found for update")))
                );
    }

    @Override
    public Mono<Void> delete(String id) {
        return Mono.defer(() -> {
            boolean removed = products.removeIf(p -> p != null && p.getId().equals(id));
            return removed ? Mono.<Void>empty() :
                    Mono.error(new ProductNotFoundException("Product not found for delete"));
        });
    }
}
