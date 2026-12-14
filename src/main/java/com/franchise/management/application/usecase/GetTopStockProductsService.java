package com.franchise.management.application.usecase;

import com.franchise.management.domain.exception.ResourceNotFoundException;
import com.franchise.management.domain.model.TopStockProduct;
import com.franchise.management.domain.port.in.GetTopStockProductsUseCase;
import com.franchise.management.domain.port.out.FranchiseRepositoryPort;
import com.franchise.management.domain.port.out.ProductRepositoryPort;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RequiredArgsConstructor
public class GetTopStockProductsService implements GetTopStockProductsUseCase {

	private final FranchiseRepositoryPort franchiseRepositoryPort;
	private final ProductRepositoryPort productRepositoryPort;

	@Override
	public Flux<TopStockProduct> getTopStockProducts(UUID franchiseId) {
		return franchiseRepositoryPort.findById(franchiseId)
				.switchIfEmpty(Mono.error(new ResourceNotFoundException("Franchise not found: " + franchiseId)))
				.flatMapMany(franchise -> productRepositoryPort.findTopStockProductsByFranchiseId(franchise.id()));
	}
}
