package com.franchise.management.application.usecase;

import com.franchise.management.domain.exception.ResourceNotFoundException;
import com.franchise.management.domain.port.in.DeleteProductUseCase;
import com.franchise.management.domain.port.out.ProductRepositoryPort;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RequiredArgsConstructor
public class DeleteProductService implements DeleteProductUseCase {

	private final ProductRepositoryPort productRepositoryPort;

	@Override
	public Mono<Void> deleteProduct(UUID branchId, UUID productId) {
		return productRepositoryPort.findByIdAndBranchId(productId, branchId)
				.switchIfEmpty(Mono.error(new ResourceNotFoundException(
						"Product " + productId + " not found in branch " + branchId)))
				.flatMap(product -> productRepositoryPort.deleteById(product.id()));
	}
}
