package com.franchise.management.application.usecase;

import com.franchise.management.domain.exception.DuplicateResourceException;
import com.franchise.management.domain.exception.ResourceNotFoundException;
import com.franchise.management.domain.model.Branch;
import com.franchise.management.domain.model.Franchise;
import com.franchise.management.domain.port.out.BranchRepositoryPort;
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
class AddBranchServiceTest {

	@Mock
	private FranchiseRepositoryPort franchiseRepository;

	@Mock
	private BranchRepositoryPort branchRepository;

	@InjectMocks
	private AddBranchService service;

	@Test
	void addBranch_shouldSaveWhenFranchiseExistsAndNameIsUnique() {
		UUID franchiseId = UUID.randomUUID();
		UUID branchId = UUID.randomUUID();
		when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(new Franchise(franchiseId, "BK")));
		when(branchRepository.existsByFranchiseIdAndNameIgnoreCase(franchiseId, "Centro")).thenReturn(Mono.just(false));
		when(branchRepository.save(new Branch(null, franchiseId, "Centro")))
				.thenReturn(Mono.just(new Branch(branchId, franchiseId, "Centro")));

		StepVerifier.create(service.addBranch(franchiseId, " Centro "))
				.expectNext(new Branch(branchId, franchiseId, "Centro"))
				.verifyComplete();
	}

	@Test
	void addBranch_shouldFailWhenFranchiseDoesNotExist() {
		UUID franchiseId = UUID.randomUUID();
		when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.empty());

		StepVerifier.create(service.addBranch(franchiseId, "Centro"))
				.expectError(ResourceNotFoundException.class)
				.verify();

		verify(branchRepository, never()).save(any());
	}

	@Test
	void addBranch_shouldFailWhenBranchNameAlreadyExistsInFranchise() {
		UUID franchiseId = UUID.randomUUID();
		when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(new Franchise(franchiseId, "BK")));
		when(branchRepository.existsByFranchiseIdAndNameIgnoreCase(franchiseId, "Centro")).thenReturn(Mono.just(true));

		StepVerifier.create(service.addBranch(franchiseId, "Centro"))
				.expectError(DuplicateResourceException.class)
				.verify();

		verify(branchRepository, never()).save(any());
	}
}
