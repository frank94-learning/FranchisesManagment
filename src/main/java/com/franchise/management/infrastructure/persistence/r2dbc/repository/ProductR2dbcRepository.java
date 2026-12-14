package com.franchise.management.infrastructure.persistence.r2dbc.repository;

import com.franchise.management.infrastructure.persistence.r2dbc.entity.ProductEntity;
import com.franchise.management.infrastructure.persistence.r2dbc.entity.TopStockProductProjection;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface ProductR2dbcRepository extends ReactiveCrudRepository<ProductEntity, UUID> {

	Mono<Boolean> existsByBranchIdAndNameIgnoreCase(UUID branchId, String name);

	Mono<ProductEntity> findByIdAndBranchId(UUID id, UUID branchId);

	@Query("""
			SELECT DISTINCT ON (b.id)
			       b.id AS branch_id,
			       b.name AS branch_name,
			       p.id AS product_id,
			       p.name AS product_name,
			       p.stock AS stock
			FROM branch b
			INNER JOIN product p ON p.branch_id = b.id
			WHERE b.franchise_id = :franchiseId
			ORDER BY b.id, p.stock DESC, p.name ASC
			""")
	Flux<TopStockProductProjection> findTopStockProductsByFranchiseId(UUID franchiseId);
}
