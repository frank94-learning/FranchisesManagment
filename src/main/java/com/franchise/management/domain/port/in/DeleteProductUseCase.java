package com.franchise.management.domain.port.in;

import reactor.core.publisher.Mono;

import java.util.UUID;

public interface DeleteProductUseCase {

	Mono<Void> deleteProduct(UUID branchId, UUID productId);
}
