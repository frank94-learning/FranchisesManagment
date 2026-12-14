package com.franchise.management.domain.port.in;

import com.franchise.management.domain.model.Branch;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface AddBranchUseCase {

	Mono<Branch> addBranch(UUID franchiseId, String name);
}
