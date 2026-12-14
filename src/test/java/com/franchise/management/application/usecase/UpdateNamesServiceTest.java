package com.franchise.management.application.usecase;

import com.franchise.management.domain.exception.DuplicateResourceException;
import com.franchise.management.domain.exception.ResourceNotFoundException;
import com.franchise.management.domain.model.Branch;
import com.franchise.management.domain.model.Franchise;
import com.franchise.management.domain.model.Product;
import com.franchise.management.domain.port.out.BranchRepositoryPort;
import com.franchise.management.domain.port.out.FranchiseRepositoryPort;
import com.franchise.management.domain.port.out.ProductRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
class UpdateNamesServiceTest {

	@Mock
	private FranchiseRepositoryPort franchiseRepository;

	@Mock
	private BranchRepositoryPort branchRepository;

	@Mock
	private ProductRepositoryPort productRepository;

	@Test
	void updateFranchiseName_shouldRenameWhenUnique() {
		UpdateFranchiseNameService service = new UpdateFranchiseNameService(franchiseRepository);
		UUID id = UUID.randomUUID();
		when(franchiseRepository.findById(id)).thenReturn(Mono.just(new Franchise(id, "Old")));
		when(franchiseRepository.existsByNameIgnoreCase("New")).thenReturn(Mono.just(false));
		when(franchiseRepository.save(new Franchise(id, "New"))).thenReturn(Mono.just(new Franchise(id, "New")));

		StepVerifier.create(service.updateName(id, " New "))
				.expectNext(new Franchise(id, "New"))
				.verifyComplete();
	}

	@Test
	void updateFranchiseName_shouldFailWhenDuplicate() {
		UpdateFranchiseNameService service = new UpdateFranchiseNameService(franchiseRepository);
		UUID id = UUID.randomUUID();
		when(franchiseRepository.findById(id)).thenReturn(Mono.just(new Franchise(id, "Old")));
		when(franchiseRepository.existsByNameIgnoreCase("Taken")).thenReturn(Mono.just(true));

		StepVerifier.create(service.updateName(id, "Taken"))
				.expectError(DuplicateResourceException.class)
				.verify();

		verify(franchiseRepository, never()).save(any());
	}

	@Test
	void updateBranchName_shouldFailWhenNotFound() {
		UpdateBranchNameService service = new UpdateBranchNameService(branchRepository);
		UUID id = UUID.randomUUID();
		when(branchRepository.findById(id)).thenReturn(Mono.empty());

		StepVerifier.create(service.updateName(id, "New"))
				.expectError(ResourceNotFoundException.class)
				.verify();
	}

	@Test
	void updateBranchName_shouldRenameWhenUniqueInFranchise() {
		UpdateBranchNameService service = new UpdateBranchNameService(branchRepository);
		UUID id = UUID.randomUUID();
		UUID franchiseId = UUID.randomUUID();
		when(branchRepository.findById(id)).thenReturn(Mono.just(new Branch(id, franchiseId, "Old")));
		when(branchRepository.existsByFranchiseIdAndNameIgnoreCase(franchiseId, "New")).thenReturn(Mono.just(false));
		when(branchRepository.save(new Branch(id, franchiseId, "New")))
				.thenReturn(Mono.just(new Branch(id, franchiseId, "New")));

		StepVerifier.create(service.updateName(id, "New"))
				.expectNext(new Branch(id, franchiseId, "New"))
				.verifyComplete();
	}

	@Test
	void updateProductName_shouldRenameWhenUniqueInBranch() {
		UpdateProductNameService service = new UpdateProductNameService(productRepository);
		UUID id = UUID.randomUUID();
		UUID branchId = UUID.randomUUID();
		when(productRepository.findById(id)).thenReturn(Mono.just(new Product(id, branchId, "Old", 5)));
		when(productRepository.existsByBranchIdAndNameIgnoreCase(branchId, "New")).thenReturn(Mono.just(false));
		when(productRepository.save(new Product(id, branchId, "New", 5)))
				.thenReturn(Mono.just(new Product(id, branchId, "New", 5)));

		StepVerifier.create(service.updateName(id, "New"))
				.expectNext(new Product(id, branchId, "New", 5))
				.verifyComplete();
	}
}
