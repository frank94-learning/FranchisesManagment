package com.franchise.management.domain.port.out;

import com.franchise.management.domain.model.Branch;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface BranchRepositoryPort {

	Mono<Branch> save(Branch branch);

	Mono<Branch> findById(UUID id);

	Mono<Boolean> existsByFranchiseIdAndNameIgnoreCase(UUID franchiseId, String name);
}
