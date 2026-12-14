package com.franchise.management.domain.port.in;

import com.franchise.management.domain.model.Franchise;
import reactor.core.publisher.Mono;

public interface CreateFranchiseUseCase {

	Mono<Franchise> create(String name);
}
