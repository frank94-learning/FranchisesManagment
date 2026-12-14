package com.franchise.management.application.usecase;

import com.franchise.management.domain.exception.DuplicateResourceException;
import com.franchise.management.domain.model.Franchise;
import com.franchise.management.domain.port.in.CreateFranchiseUseCase;
import com.franchise.management.domain.port.out.FranchiseRepositoryPort;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class CreateFranchiseService implements CreateFranchiseUseCase {

	private final FranchiseRepositoryPort franchiseRepositoryPort;

	@Override
	public Mono<Franchise> create(String name) {
		String normalized = name.trim();
		return franchiseRepositoryPort.existsByNameIgnoreCase(normalized)
				.flatMap(exists -> exists
						? Mono.error(new DuplicateResourceException("Franchise already exists: " + normalized))
						: franchiseRepositoryPort.save(new Franchise(null, normalized)));
	}
}
