package com.franchise.management.application.usecase;

import com.franchise.management.domain.exception.ResourceNotFoundException;
import com.franchise.management.domain.model.Product;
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
class DeleteProductServiceTest {

	@Mock
	private ProductRepositoryPort productRepository;

	@InjectMocks
	private DeleteProductService service;

	@Test
	void deleteProduct_shouldDeleteWhenFoundInBranch() {
		UUID branchId = UUID.randomUUID();
		UUID productId = UUID.randomUUID();
		when(productRepository.findByIdAndBranchId(productId, branchId))
				.thenReturn(Mono.just(new Product(productId, branchId, "Whopper", 10)));
		when(productRepository.deleteById(productId)).thenReturn(Mono.empty());

		StepVerifier.create(service.deleteProduct(branchId, productId))
				.verifyComplete();

		verify(productRepository).deleteById(productId);
	}

	@Test
	void deleteProduct_shouldFailWhenNotFoundInBranch() {
		UUID branchId = UUID.randomUUID();
		UUID productId = UUID.randomUUID();
		when(productRepository.findByIdAndBranchId(productId, branchId)).thenReturn(Mono.empty());

		StepVerifier.create(service.deleteProduct(branchId, productId))
				.expectError(ResourceNotFoundException.class)
				.verify();

		verify(productRepository, never()).deleteById(any());
	}
}
