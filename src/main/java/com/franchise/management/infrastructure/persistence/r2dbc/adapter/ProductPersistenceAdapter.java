package com.franchise.management.infrastructure.persistence.r2dbc.adapter;

import com.franchise.management.domain.exception.DuplicateResourceException;
import com.franchise.management.domain.model.Product;
import com.franchise.management.domain.model.TopStockProduct;
import com.franchise.management.domain.port.out.ProductRepositoryPort;
import com.franchise.management.infrastructure.persistence.r2dbc.mapper.PersistenceMapper;
import com.franchise.management.infrastructure.persistence.r2dbc.repository.ProductR2dbcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ProductPersistenceAdapter implements ProductRepositoryPort {

	private final ProductR2dbcRepository repository;

	@Override
	public Mono<Product> save(Product product) {
		return repository.save(PersistenceMapper.toEntity(product))
				.map(PersistenceMapper::toDomain)
				.onErrorMap(DataIntegrityViolationException.class,
						ex -> new DuplicateResourceException("Product already exists in branch: " + product.name()));
	}

	@Override
	public Mono<Product> findById(UUID id) {
		return repository.findById(id).map(PersistenceMapper::toDomain);
	}

	@Override
	public Mono<Product> findByIdAndBranchId(UUID id, UUID branchId) {
		return repository.findByIdAndBranchId(id, branchId).map(PersistenceMapper::toDomain);
	}

	@Override
	public Mono<Void> deleteById(UUID id) {
		return repository.deleteById(id);
	}

	@Override
	public Mono<Boolean> existsByBranchIdAndNameIgnoreCase(UUID branchId, String name) {
		return repository.existsByBranchIdAndNameIgnoreCase(branchId, name);
	}

	@Override
	public Flux<TopStockProduct> findTopStockProductsByFranchiseId(UUID franchiseId) {
		return repository.findTopStockProductsByFranchiseId(franchiseId)
				.map(PersistenceMapper::toDomain);
	}
}
