package com.franchise.management.application.usecase;

import com.franchise.management.domain.exception.ResourceNotFoundException;
import com.franchise.management.domain.model.Product;
import com.franchise.management.domain.port.in.UpdateProductStockUseCase;
import com.franchise.management.domain.port.out.ProductRepositoryPort;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RequiredArgsConstructor
public class UpdateProductStockService implements UpdateProductStockUseCase {

	private final ProductRepositoryPort productRepositoryPort;

	@Override
	public Mono<Product> updateStock(UUID productId, int stock) {
		return productRepositoryPort.findById(productId)
				.switchIfEmpty(Mono.error(new ResourceNotFoundException("Product not found: " + productId)))
				.flatMap(product -> productRepositoryPort.save(product.withStock(stock)));
	}
}
