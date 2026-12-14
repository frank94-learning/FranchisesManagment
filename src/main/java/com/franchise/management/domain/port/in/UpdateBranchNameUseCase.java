package com.franchise.management.domain.port.in;

import com.franchise.management.domain.model.Branch;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface UpdateBranchNameUseCase {

	Mono<Branch> updateName(UUID branchId, String name);
}
