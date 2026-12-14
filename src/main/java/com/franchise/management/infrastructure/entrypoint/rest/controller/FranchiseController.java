package com.franchise.management.infrastructure.entrypoint.rest.controller;

import com.franchise.management.domain.port.in.AddBranchUseCase;
import com.franchise.management.domain.port.in.CreateFranchiseUseCase;
import com.franchise.management.domain.port.in.GetFranchisesUseCase;
import com.franchise.management.domain.port.in.GetTopStockProductsUseCase;
import com.franchise.management.domain.port.in.UpdateFranchiseNameUseCase;
import com.franchise.management.infrastructure.entrypoint.rest.dto.BranchResponse;
import com.franchise.management.infrastructure.entrypoint.rest.dto.CreateBranchRequest;
import com.franchise.management.infrastructure.entrypoint.rest.dto.CreateFranchiseRequest;
import com.franchise.management.infrastructure.entrypoint.rest.dto.FranchiseResponse;
import com.franchise.management.infrastructure.entrypoint.rest.dto.TopStockProductResponse;
import com.franchise.management.infrastructure.entrypoint.rest.dto.UpdateNameRequest;
import com.franchise.management.infrastructure.entrypoint.rest.mapper.RestMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/franchises")
@RequiredArgsConstructor
@Tag(name = "Franchises", description = "Operations on franchises")
public class FranchiseController {

	private final CreateFranchiseUseCase createFranchiseUseCase;
	private final GetFranchisesUseCase getFranchisesUseCase;
	private final AddBranchUseCase addBranchUseCase;
	private final GetTopStockProductsUseCase getTopStockProductsUseCase;
	private final UpdateFranchiseNameUseCase updateFranchiseNameUseCase;

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Create a new franchise")
	public Mono<FranchiseResponse> create(@Valid @RequestBody CreateFranchiseRequest request) {
		return createFranchiseUseCase.create(request.name())
				.map(RestMapper::toResponse);
	}

	@GetMapping
	@Operation(summary = "List all franchises")
	public Flux<FranchiseResponse> getAll() {
		return getFranchisesUseCase.getAll()
				.map(RestMapper::toResponse);
	}

	@PostMapping("/{franchiseId}/branches")
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Add a new branch to a franchise")
	public Mono<BranchResponse> addBranch(
			@PathVariable UUID franchiseId,
			@Valid @RequestBody CreateBranchRequest request
	) {
		return addBranchUseCase.addBranch(franchiseId, request.name())
				.map(RestMapper::toResponse);
	}

	@GetMapping("/{franchiseId}/top-stock-products")
	@Operation(summary = "Get the product with the highest stock per branch for a franchise")
	public Flux<TopStockProductResponse> getTopStockProducts(@PathVariable UUID franchiseId) {
		return getTopStockProductsUseCase.getTopStockProducts(franchiseId)
				.map(RestMapper::toResponse);
	}

	@PatchMapping("/{franchiseId}/name")
	@Operation(summary = "Update the name of a franchise")
	public Mono<FranchiseResponse> updateName(
			@PathVariable UUID franchiseId,
			@Valid @RequestBody UpdateNameRequest request
	) {
		return updateFranchiseNameUseCase.updateName(franchiseId, request.name())
				.map(RestMapper::toResponse);
	}
}
