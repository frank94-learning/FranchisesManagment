package com.franchise.management.application.usecase;

import com.franchise.management.domain.exception.DuplicateResourceException;
import com.franchise.management.domain.exception.ResourceNotFoundException;
import com.franchise.management.domain.model.Franchise;
import com.franchise.management.domain.port.in.UpdateFranchiseNameUseCase;
import com.franchise.management.domain.port.out.FranchiseRepositoryPort;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RequiredArgsConstructor
public class UpdateFranchiseNameService implements UpdateFranchiseNameUseCase {

	private final FranchiseRepositoryPort franchiseRepositoryPort;

	@Override
	public Mono<Franchise> updateName(UUID franchiseId, String name) {
		String normalized = name.trim();
		return franchiseRepositoryPort.findById(franchiseId)
				.switchIfEmpty(Mono.error(new ResourceNotFoundException("Franchise not found: " + franchiseId)))
				.flatMap(franchise -> {
					if (franchise.name().equalsIgnoreCase(normalized)) {
						return franchiseRepositoryPort.save(franchise.withName(normalized));
					}
					return franchiseRepositoryPort.existsByNameIgnoreCase(normalized)
							.flatMap(exists -> exists
									? Mono.error(new DuplicateResourceException("Franchise already exists: " + normalized))
									: franchiseRepositoryPort.save(franchise.withName(normalized)));
				});
	}
}
