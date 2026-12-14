package com.franchise.management.infrastructure.entrypoint.rest.controller;

import com.franchise.management.domain.port.in.AddProductUseCase;
import com.franchise.management.domain.port.in.DeleteProductUseCase;
import com.franchise.management.domain.port.in.UpdateBranchNameUseCase;
import com.franchise.management.infrastructure.entrypoint.rest.dto.BranchResponse;
import com.franchise.management.infrastructure.entrypoint.rest.dto.CreateProductRequest;
import com.franchise.management.infrastructure.entrypoint.rest.dto.ProductResponse;
import com.franchise.management.infrastructure.entrypoint.rest.dto.UpdateNameRequest;
import com.franchise.management.infrastructure.entrypoint.rest.mapper.RestMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/branches")
@RequiredArgsConstructor
@Tag(name = "Branches", description = "Operations on branches and their products")
public class BranchController {

	private final AddProductUseCase addProductUseCase;
	private final DeleteProductUseCase deleteProductUseCase;
	private final UpdateBranchNameUseCase updateBranchNameUseCase;

	@PostMapping("/{branchId}/products")
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Add a new product to a branch")
	public Mono<ProductResponse> addProduct(
			@PathVariable UUID branchId,
			@Valid @RequestBody CreateProductRequest request
	) {
		return addProductUseCase.addProduct(branchId, request.name(), request.stock())
				.map(RestMapper::toResponse);
	}

	@DeleteMapping("/{branchId}/products/{productId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Delete a product from a branch")
	public Mono<Void> deleteProduct(
			@PathVariable UUID branchId,
			@PathVariable UUID productId
	) {
		return deleteProductUseCase.deleteProduct(branchId, productId);
	}

	@PatchMapping("/{branchId}/name")
	@Operation(summary = "Update the name of a branch")
	public Mono<BranchResponse> updateName(
			@PathVariable UUID branchId,
			@Valid @RequestBody UpdateNameRequest request
	) {
		return updateBranchNameUseCase.updateName(branchId, request.name())
				.map(RestMapper::toResponse);
	}
}
