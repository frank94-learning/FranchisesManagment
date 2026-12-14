package com.franchise.management.domain.port.in;

import com.franchise.management.domain.model.Franchise;
import reactor.core.publisher.Flux;

public interface GetFranchisesUseCase {

	Flux<Franchise> getAll();
}
