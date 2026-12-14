package com.franchise.management.application.usecase;

import com.franchise.management.domain.exception.DuplicateResourceException;
import com.franchise.management.domain.exception.ResourceNotFoundException;
import com.franchise.management.domain.model.Product;
import com.franchise.management.domain.port.in.UpdateProductNameUseCase;
import com.franchise.management.domain.port.out.ProductRepositoryPort;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RequiredArgsConstructor
public class UpdateProductNameService implements UpdateProductNameUseCase {

	private final ProductRepositoryPort productRepositoryPort;

	@Override
	public Mono<Product> updateName(UUID productId, String name) {
		String normalized = name.trim();
		return productRepositoryPort.findById(productId)
				.switchIfEmpty(Mono.error(new ResourceNotFoundException("Product not found: " + productId)))
				.flatMap(product -> {
					if (product.name().equalsIgnoreCase(normalized)) {
						return productRepositoryPort.save(product.withName(normalized));
					}
					return productRepositoryPort.existsByBranchIdAndNameIgnoreCase(product.branchId(), normalized)
							.flatMap(exists -> exists
									? Mono.error(new DuplicateResourceException("Product already exists in branch: " + normalized))
									: productRepositoryPort.save(product.withName(normalized)));
				});
	}
}
