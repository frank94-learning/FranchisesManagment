package com.franchise.management.application.usecase;

import com.franchise.management.domain.model.Franchise;
import com.franchise.management.domain.port.in.GetFranchisesUseCase;
import com.franchise.management.domain.port.out.FranchiseRepositoryPort;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;

@RequiredArgsConstructor
public class GetFranchisesService implements GetFranchisesUseCase {

	private final FranchiseRepositoryPort franchiseRepository;

	@Override
	public Flux<Franchise> getAll() {
		return franchiseRepository.findAll();
	}
}
