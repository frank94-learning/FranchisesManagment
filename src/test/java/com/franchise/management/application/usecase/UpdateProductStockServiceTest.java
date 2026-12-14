package com.franchise.management.application.usecase;

import com.franchise.management.domain.exception.BusinessRuleException;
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
class UpdateProductStockServiceTest {

	@Mock
	private ProductRepositoryPort productRepository;

	@InjectMocks
	private UpdateProductStockService service;

	@Test
	void updateStock_shouldSaveNewStock() {
		UUID productId = UUID.randomUUID();
		UUID branchId = UUID.randomUUID();
		Product existing = new Product(productId, branchId, "Whopper", 10);
		Product updated = new Product(productId, branchId, "Whopper", 99);

		when(productRepository.findById(productId)).thenReturn(Mono.just(existing));
		when(productRepository.save(updated)).thenReturn(Mono.just(updated));

		StepVerifier.create(service.updateStock(productId, 99))
				.expectNext(updated)
				.verifyComplete();
	}

	@Test
	void updateStock_shouldFailWhenProductNotFound() {
		UUID productId = UUID.randomUUID();
		when(productRepository.findById(productId)).thenReturn(Mono.empty());

		StepVerifier.create(service.updateStock(productId, 10))
				.expectError(ResourceNotFoundException.class)
				.verify();

		verify(productRepository, never()).save(any());
	}

	@Test
	void updateStock_shouldFailWhenStockIsNegative() {
		UUID productId = UUID.randomUUID();
		UUID branchId = UUID.randomUUID();
		when(productRepository.findById(productId))
				.thenReturn(Mono.just(new Product(productId, branchId, "Whopper", 10)));

		StepVerifier.create(service.updateStock(productId, -5))
				.expectError(BusinessRuleException.class)
				.verify();

		verify(productRepository, never()).save(any());
	}
}
