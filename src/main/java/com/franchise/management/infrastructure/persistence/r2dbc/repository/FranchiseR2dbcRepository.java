package com.franchise.management.infrastructure.persistence.r2dbc.repository;

import com.franchise.management.infrastructure.persistence.r2dbc.entity.FranchiseEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface FranchiseR2dbcRepository extends ReactiveCrudRepository<FranchiseEntity, UUID> {

	Mono<Boolean> existsByNameIgnoreCase(String name);
}
