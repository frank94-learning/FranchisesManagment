package com.franchise.management.infrastructure.persistence.r2dbc.repository;

import com.franchise.management.infrastructure.persistence.r2dbc.entity.BranchEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface BranchR2dbcRepository extends ReactiveCrudRepository<BranchEntity, UUID> {

	Mono<Boolean> existsByFranchiseIdAndNameIgnoreCase(UUID franchiseId, String name);
}
