package com.franchise.management.application.usecase;

import com.franchise.management.domain.exception.DuplicateResourceException;
import com.franchise.management.domain.model.Franchise;
import com.franchise.management.domain.port.out.FranchiseRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateFranchiseServiceTest {

	@Mock
	private FranchiseRepositoryPort franchiseRepository;

	@InjectMocks
	private CreateFranchiseService service;

	@Test
	void create_shouldTrimAndSaveWhenNameIsUnique() {
		UUID id = UUID.randomUUID();
		when(franchiseRepository.existsByNameIgnoreCase("Burger King")).thenReturn(Mono.just(false));
		when(franchiseRepository.save(new Franchise(null, "Burger King")))
				.thenReturn(Mono.just(new Franchise(id, "Burger King")));

		StepVerifier.create(service.create("  Burger King  "))
				.expectNext(new Franchise(id, "Burger King"))
				.verifyComplete();
	}

	@Test
	void create_shouldFailWithDuplicateWhenNameExists() {
		when(franchiseRepository.existsByNameIgnoreCase("Burger King")).thenReturn(Mono.just(true));

		StepVerifier.create(service.create("Burger King"))
				.expectError(DuplicateResourceException.class)
				.verify();

		verify(franchiseRepository, never()).save(any());
	}
}
