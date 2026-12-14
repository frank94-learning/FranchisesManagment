package com.franchise.management.domain.port.in;

import com.franchise.management.domain.model.Franchise;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface UpdateFranchiseNameUseCase {

	Mono<Franchise> updateName(UUID franchiseId, String name);
}
