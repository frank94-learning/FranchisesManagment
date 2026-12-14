package com.franchise.management.application.usecase;

import com.franchise.management.domain.model.Franchise;
import com.franchise.management.domain.port.out.FranchiseRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.util.UUID;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetFranchisesServiceTest {

	@Mock
	private FranchiseRepositoryPort franchiseRepository;

	@InjectMocks
	private GetFranchisesService service;

	@Test
	void getAll_shouldReturnAllFranchises() {
		Franchise f1 = new Franchise(UUID.randomUUID(), "Burger King");
		Franchise f2 = new Franchise(UUID.randomUUID(), "Coffee House");
		when(franchiseRepository.findAll()).thenReturn(Flux.just(f1, f2));

		StepVerifier.create(service.getAll())
				.expectNext(f1, f2)
				.verifyComplete();
	}
}
