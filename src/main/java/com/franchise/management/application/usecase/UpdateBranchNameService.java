package com.franchise.management.application.usecase;

import com.franchise.management.domain.exception.DuplicateResourceException;
import com.franchise.management.domain.exception.ResourceNotFoundException;
import com.franchise.management.domain.model.Branch;
import com.franchise.management.domain.port.in.UpdateBranchNameUseCase;
import com.franchise.management.domain.port.out.BranchRepositoryPort;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RequiredArgsConstructor
public class UpdateBranchNameService implements UpdateBranchNameUseCase {

	private final BranchRepositoryPort branchRepositoryPort;

	@Override
	public Mono<Branch> updateName(UUID branchId, String name) {
		String normalized = name.trim();
		return branchRepositoryPort.findById(branchId)
				.switchIfEmpty(Mono.error(new ResourceNotFoundException("Branch not found: " + branchId)))
				.flatMap(branch -> {
					if (branch.name().equalsIgnoreCase(normalized)) {
						return branchRepositoryPort.save(branch.withName(normalized));
					}
					return branchRepositoryPort.existsByFranchiseIdAndNameIgnoreCase(branch.franchiseId(), normalized)
							.flatMap(exists -> exists
									? Mono.error(new DuplicateResourceException("Branch already exists in franchise: " + normalized))
									: branchRepositoryPort.save(branch.withName(normalized)));
				});
	}
}
