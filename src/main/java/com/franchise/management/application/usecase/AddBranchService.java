package com.franchise.management.application.usecase;

import com.franchise.management.domain.exception.DuplicateResourceException;
import com.franchise.management.domain.exception.ResourceNotFoundException;
import com.franchise.management.domain.model.Branch;
import com.franchise.management.domain.port.in.AddBranchUseCase;
import com.franchise.management.domain.port.out.BranchRepositoryPort;
import com.franchise.management.domain.port.out.FranchiseRepositoryPort;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RequiredArgsConstructor
public class AddBranchService implements AddBranchUseCase {

	private final FranchiseRepositoryPort franchiseRepositoryPort;
	private final BranchRepositoryPort branchRepositoryPort;

	@Override
	public Mono<Branch> addBranch(UUID franchiseId, String name) {
		String normalized = name.trim();
		return franchiseRepositoryPort.findById(franchiseId)
				.switchIfEmpty(Mono.error(new ResourceNotFoundException("Franchise not found: " + franchiseId)))
				.flatMap(franchise -> branchRepositoryPort.existsByFranchiseIdAndNameIgnoreCase(franchise.id(), normalized)
						.flatMap(exists -> exists
								? Mono.error(new DuplicateResourceException("Branch already exists in franchise: " + normalized))
								: branchRepositoryPort.save(new Branch(null, franchise.id(), normalized))));
	}
}
