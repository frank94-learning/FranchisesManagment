package com.franchise.management.domain.port.out;

import com.franchise.management.domain.model.Franchise;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface FranchiseRepositoryPort {

	Mono<Franchise> save(Franchise franchise);

	Mono<Franchise> findById(UUID id);

	Flux<Franchise> findAll();

	Mono<Boolean> existsByNameIgnoreCase(String name);
}
