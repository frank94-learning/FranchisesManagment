package com.franchise.management.application.usecase;

import com.franchise.management.domain.exception.ResourceNotFoundException;
import com.franchise.management.domain.model.Franchise;
import com.franchise.management.domain.model.TopStockProduct;
import com.franchise.management.domain.port.out.FranchiseRepositoryPort;
import com.franchise.management.domain.port.out.ProductRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetTopStockProductsServiceTest {

	@Mock
	private FranchiseRepositoryPort franchiseRepository;

	@Mock
	private ProductRepositoryPort productRepository;

	@InjectMocks
	private GetTopStockProductsService service;

	@Test
	void getTopStockProducts_shouldReturnFluxWhenFranchiseExists() {
		UUID franchiseId = UUID.randomUUID();
		TopStockProduct item = new TopStockProduct(
				UUID.randomUUID(), "Centro", UUID.randomUUID(), "Papas Grandes", 80
		);
		when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.just(new Franchise(franchiseId, "BK")));
		when(productRepository.findTopStockProductsByFranchiseId(franchiseId)).thenReturn(Flux.just(item));

		StepVerifier.create(service.getTopStockProducts(franchiseId))
				.expectNext(item)
				.verifyComplete();
	}

	@Test
	void getTopStockProducts_shouldFailWhenFranchiseDoesNotExist() {
		UUID franchiseId = UUID.randomUUID();
		when(franchiseRepository.findById(franchiseId)).thenReturn(Mono.empty());

		StepVerifier.create(service.getTopStockProducts(franchiseId))
				.expectError(ResourceNotFoundException.class)
				.verify();

		verify(productRepository, never()).findTopStockProductsByFranchiseId(any());
	}
}
