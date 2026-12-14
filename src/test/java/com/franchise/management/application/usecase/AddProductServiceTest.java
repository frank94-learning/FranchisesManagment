package com.franchise.management.application.usecase;

import com.franchise.management.domain.exception.BusinessRuleException;
import com.franchise.management.domain.exception.DuplicateResourceException;
import com.franchise.management.domain.exception.ResourceNotFoundException;
import com.franchise.management.domain.model.Branch;
import com.franchise.management.domain.model.Product;
import com.franchise.management.domain.port.out.BranchRepositoryPort;
import com.franchise.management.domain.port.out.ProductRepositoryPort;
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
class AddProductServiceTest {

	@Mock
	private BranchRepositoryPort branchRepository;

	@Mock
	private ProductRepositoryPort productRepository;

	@InjectMocks
	private AddProductService service;

	@Test
	void addProduct_shouldSaveWhenBranchExistsAndNameIsUnique() {
		UUID branchId = UUID.randomUUID();
		UUID productId = UUID.randomUUID();
		when(branchRepository.findById(branchId)).thenReturn(Mono.just(new Branch(branchId, UUID.randomUUID(), "Centro")));
		when(productRepository.existsByBranchIdAndNameIgnoreCase(branchId, "Whopper")).thenReturn(Mono.just(false));
		when(productRepository.save(new Product(null, branchId, "Whopper", 25)))
				.thenReturn(Mono.just(new Product(productId, branchId, "Whopper", 25)));

		StepVerifier.create(service.addProduct(branchId, " Whopper ", 25))
				.expectNext(new Product(productId, branchId, "Whopper", 25))
				.verifyComplete();
	}

	@Test
	void addProduct_shouldFailWhenBranchDoesNotExist() {
		UUID branchId = UUID.randomUUID();
		when(branchRepository.findById(branchId)).thenReturn(Mono.empty());

		StepVerifier.create(service.addProduct(branchId, "Whopper", 10))
				.expectError(ResourceNotFoundException.class)
				.verify();

		verify(productRepository, never()).save(any());
	}

	@Test
	void addProduct_shouldFailWhenProductNameExistsInBranch() {
		UUID branchId = UUID.randomUUID();
		when(branchRepository.findById(branchId)).thenReturn(Mono.just(new Branch(branchId, UUID.randomUUID(), "Centro")));
		when(productRepository.existsByBranchIdAndNameIgnoreCase(branchId, "Whopper")).thenReturn(Mono.just(true));

		StepVerifier.create(service.addProduct(branchId, "Whopper", 10))
				.expectError(DuplicateResourceException.class)
				.verify();

		verify(productRepository, never()).save(any());
	}

	@Test
	void addProduct_shouldFailWhenStockIsNegative() {
		UUID branchId = UUID.randomUUID();
		when(branchRepository.findById(branchId)).thenReturn(Mono.just(new Branch(branchId, UUID.randomUUID(), "Centro")));
		when(productRepository.existsByBranchIdAndNameIgnoreCase(branchId, "Whopper")).thenReturn(Mono.just(false));

		StepVerifier.create(service.addProduct(branchId, "Whopper", -1))
				.expectError(BusinessRuleException.class)
				.verify();

		verify(productRepository, never()).save(any());
	}
}
