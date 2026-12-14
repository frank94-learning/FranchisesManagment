package com.franchise.management.infrastructure.entrypoint.rest.controller;

import com.franchise.management.domain.exception.DuplicateResourceException;
import com.franchise.management.domain.exception.ResourceNotFoundException;
import com.franchise.management.domain.model.Branch;
import com.franchise.management.domain.model.Franchise;
import com.franchise.management.domain.model.TopStockProduct;
import com.franchise.management.domain.port.in.AddBranchUseCase;
import com.franchise.management.domain.port.in.CreateFranchiseUseCase;
import com.franchise.management.domain.port.in.GetFranchisesUseCase;
import com.franchise.management.domain.port.in.GetTopStockProductsUseCase;
import com.franchise.management.domain.port.in.UpdateFranchiseNameUseCase;
import com.franchise.management.infrastructure.entrypoint.rest.error.GlobalErrorHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

import static org.mockito.Mockito.when;

@WebFluxTest(controllers = FranchiseController.class)
@Import(GlobalErrorHandler.class)
class FranchiseControllerTest {

	@Autowired
	private WebTestClient webTestClient;

	@MockitoBean
	private CreateFranchiseUseCase createFranchiseUseCase;

	@MockitoBean
	private GetFranchisesUseCase getFranchisesUseCase;

	@MockitoBean
	private AddBranchUseCase addBranchUseCase;

	@MockitoBean
	private GetTopStockProductsUseCase getTopStockProductsUseCase;

	@MockitoBean
	private UpdateFranchiseNameUseCase updateFranchiseNameUseCase;

	@Test
	void getAll_shouldReturn200WithFranchises() {
		UUID id = UUID.randomUUID();
		when(getFranchisesUseCase.getAll())
				.thenReturn(Flux.just(new Franchise(id, "Burger King")));

		webTestClient.get()
				.uri("/api/v1/franchises")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$[0].id").isEqualTo(id.toString())
				.jsonPath("$[0].name").isEqualTo("Burger King");
	}

	@Test
	void create_shouldReturn201() {
		UUID id = UUID.randomUUID();
		when(createFranchiseUseCase.create("Burger King"))
				.thenReturn(Mono.just(new Franchise(id, "Burger King")));

		webTestClient.post()
				.uri("/api/v1/franchises")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{"name": "Burger King"}
						""")
				.exchange()
				.expectStatus().isCreated()
				.expectBody()
				.jsonPath("$.id").isEqualTo(id.toString())
				.jsonPath("$.name").isEqualTo("Burger King");
	}

	@Test
	void create_shouldReturn400WhenNameIsBlank() {
		webTestClient.post()
				.uri("/api/v1/franchises")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{"name": "  "}
						""")
				.exchange()
				.expectStatus().isBadRequest()
				.expectBody()
				.jsonPath("$.validationErrors.name").exists();
	}

	@Test
	void create_shouldReturn409WhenDuplicate() {
		when(createFranchiseUseCase.create("Burger King"))
				.thenReturn(Mono.error(new DuplicateResourceException("Franchise already exists")));

		webTestClient.post()
				.uri("/api/v1/franchises")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{"name": "Burger King"}
						""")
				.exchange()
				.expectStatus().isEqualTo(409);
	}

	@Test
	void addBranch_shouldReturn201() {
		UUID franchiseId = UUID.randomUUID();
		UUID branchId = UUID.randomUUID();
		when(addBranchUseCase.addBranch(franchiseId, "Centro"))
				.thenReturn(Mono.just(new Branch(branchId, franchiseId, "Centro")));

		webTestClient.post()
				.uri("/api/v1/franchises/{id}/branches", franchiseId)
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{"name": "Centro"}
						""")
				.exchange()
				.expectStatus().isCreated()
				.expectBody()
				.jsonPath("$.id").isEqualTo(branchId.toString())
				.jsonPath("$.franchiseId").isEqualTo(franchiseId.toString())
				.jsonPath("$.name").isEqualTo("Centro");
	}

	@Test
	void getTopStockProducts_shouldReturn200WithList() {
		UUID franchiseId = UUID.randomUUID();
		UUID branchId = UUID.randomUUID();
		UUID productId = UUID.randomUUID();
		when(getTopStockProductsUseCase.getTopStockProducts(franchiseId))
				.thenReturn(Flux.just(new TopStockProduct(branchId, "Centro", productId, "Papas", 80)));

		webTestClient.get()
				.uri("/api/v1/franchises/{id}/top-stock-products", franchiseId)
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$[0].branchId").isEqualTo(branchId.toString())
				.jsonPath("$[0].branchName").isEqualTo("Centro")
				.jsonPath("$[0].productId").isEqualTo(productId.toString())
				.jsonPath("$[0].productName").isEqualTo("Papas")
				.jsonPath("$[0].stock").isEqualTo(80);
	}

	@Test
	void updateName_shouldReturn404WhenNotFound() {
		UUID franchiseId = UUID.randomUUID();
		when(updateFranchiseNameUseCase.updateName(franchiseId, "New Name"))
				.thenReturn(Mono.error(new ResourceNotFoundException("Franchise not found")));

		webTestClient.patch()
				.uri("/api/v1/franchises/{id}/name", franchiseId)
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{"name": "New Name"}
						""")
				.exchange()
				.expectStatus().isNotFound();
	}
}
