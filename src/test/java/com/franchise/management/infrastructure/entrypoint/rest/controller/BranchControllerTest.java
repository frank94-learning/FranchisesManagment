package com.franchise.management.infrastructure.entrypoint.rest.controller;

import com.franchise.management.domain.model.Branch;
import com.franchise.management.domain.model.Product;
import com.franchise.management.domain.port.in.AddProductUseCase;
import com.franchise.management.domain.port.in.DeleteProductUseCase;
import com.franchise.management.domain.port.in.UpdateBranchNameUseCase;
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

@WebFluxTest(controllers = BranchController.class)
@Import(GlobalErrorHandler.class)
class BranchControllerTest {

	@Autowired
	private WebTestClient webTestClient;

	@MockitoBean
	private AddProductUseCase addProductUseCase;

	@MockitoBean
	private DeleteProductUseCase deleteProductUseCase;

	@MockitoBean
	private UpdateBranchNameUseCase updateBranchNameUseCase;

	@Test
	void addProduct_shouldReturn201() {
		UUID branchId = UUID.randomUUID();
		UUID productId = UUID.randomUUID();
		when(addProductUseCase.addProduct(branchId, "Whopper", 45))
				.thenReturn(Mono.just(new Product(productId, branchId, "Whopper", 45)));

		webTestClient.post()
				.uri("/api/v1/branches/{id}/products", branchId)
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{"name": "Whopper", "stock": 45}
						""")
				.exchange()
				.expectStatus().isCreated()
				.expectBody()
				.jsonPath("$.id").isEqualTo(productId.toString())
				.jsonPath("$.stock").isEqualTo(45);
	}

	@Test
	void addProduct_shouldReturn400WhenStockNegative() {
		webTestClient.post()
				.uri("/api/v1/branches/{id}/products", UUID.randomUUID())
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{"name": "Whopper", "stock": -1}
						""")
				.exchange()
				.expectStatus().isBadRequest()
				.expectBody()
				.jsonPath("$.validationErrors.stock").exists();
	}

	@Test
	void deleteProduct_shouldReturn204() {
		UUID branchId = UUID.randomUUID();
		UUID productId = UUID.randomUUID();
		when(deleteProductUseCase.deleteProduct(branchId, productId)).thenReturn(Mono.empty());

		webTestClient.delete()
				.uri("/api/v1/branches/{branchId}/products/{productId}", branchId, productId)
				.exchange()
				.expectStatus().isNoContent();
	}

	@Test
	void updateName_shouldReturn200() {
		UUID franchiseId = UUID.randomUUID();
		UUID branchId = UUID.randomUUID();
		when(updateBranchNameUseCase.updateName(branchId, "Sede Norte"))
				.thenReturn(Mono.just(new Branch(branchId, franchiseId, "Sede Norte")));

		webTestClient.patch()
				.uri("/api/v1/branches/{id}/name", branchId)
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{"name": "Sede Norte"}
						""")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.name").isEqualTo("Sede Norte");
	}
}
