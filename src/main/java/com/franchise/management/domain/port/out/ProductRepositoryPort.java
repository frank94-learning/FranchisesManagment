package com.franchise.management.domain.port.out;

import com.franchise.management.domain.model.Product;
import com.franchise.management.domain.model.TopStockProduct;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface ProductRepositoryPort {

	Mono<Product> save(Product product);

	Mono<Product> findById(UUID id);

	Mono<Product> findByIdAndBranchId(UUID id, UUID branchId);

	Mono<Void> deleteById(UUID id);

	Mono<Boolean> existsByBranchIdAndNameIgnoreCase(UUID branchId, String name);

	Flux<TopStockProduct> findTopStockProductsByFranchiseId(UUID franchiseId);
}
