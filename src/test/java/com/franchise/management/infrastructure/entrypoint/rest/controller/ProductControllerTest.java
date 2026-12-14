package com.franchise.management.infrastructure.entrypoint.rest.controller;

import com.franchise.management.domain.model.Product;
import com.franchise.management.domain.port.in.UpdateProductNameUseCase;
import com.franchise.management.domain.port.in.UpdateProductStockUseCase;
import com.franchise.management.infrastructure.entrypoint.rest.error.GlobalErrorHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.UUID;

import static org.mockito.Mockito.when;

@WebFluxTest(controllers = ProductController.class)
@Import(GlobalErrorHandler.class)
class ProductControllerTest {

	@Autowired
	private WebTestClient webTestClient;

	@MockitoBean
	private UpdateProductStockUseCase updateProductStockUseCase;

	@MockitoBean
	private UpdateProductNameUseCase updateProductNameUseCase;

	@Test
	void updateStock_shouldReturn200() {
		UUID productId = UUID.randomUUID();
		UUID branchId = UUID.randomUUID();
		when(updateProductStockUseCase.updateStock(productId, 120))
				.thenReturn(Mono.just(new Product(productId, branchId, "Whopper", 120)));

		webTestClient.patch()
				.uri("/api/v1/products/{id}/stock", productId)
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{"stock": 120}
						""")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.stock").isEqualTo(120);
	}

	@Test
	void updateName_shouldReturn200() {
		UUID productId = UUID.randomUUID();
		UUID branchId = UUID.randomUUID();
		when(updateProductNameUseCase.updateName(productId, "Double Whopper"))
				.thenReturn(Mono.just(new Product(productId, branchId, "Double Whopper", 45)));

		webTestClient.patch()
				.uri("/api/v1/products/{id}/name", productId)
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{"name": "Double Whopper"}
						""")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.name").isEqualTo("Double Whopper");
	}
}
