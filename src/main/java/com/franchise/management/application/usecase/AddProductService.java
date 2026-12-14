package com.franchise.management.application.usecase;

import com.franchise.management.domain.exception.DuplicateResourceException;
import com.franchise.management.domain.exception.ResourceNotFoundException;
import com.franchise.management.domain.model.Product;
import com.franchise.management.domain.port.in.AddProductUseCase;
import com.franchise.management.domain.port.out.BranchRepositoryPort;
import com.franchise.management.domain.port.out.ProductRepositoryPort;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RequiredArgsConstructor
public class AddProductService implements AddProductUseCase {

	private final BranchRepositoryPort branchRepositoryPort;
	private final ProductRepositoryPort productRepositoryPort;

	@Override
	public Mono<Product> addProduct(UUID branchId, String name, int stock) {
		String normalized = name.trim();
		return branchRepositoryPort.findById(branchId)
				.switchIfEmpty(Mono.error(new ResourceNotFoundException("Branch not found: " + branchId)))
				.flatMap(branch -> productRepositoryPort.existsByBranchIdAndNameIgnoreCase(branch.id(), normalized)
						.flatMap(exists -> exists
								? Mono.error(new DuplicateResourceException("Product already exists in branch: " + normalized))
								: productRepositoryPort.save(new Product(null, branch.id(), normalized, stock))));
	}
}
