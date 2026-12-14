package com.franchise.management.infrastructure.entrypoint.rest.controller;

import com.franchise.management.domain.port.in.UpdateProductNameUseCase;
import com.franchise.management.domain.port.in.UpdateProductStockUseCase;
import com.franchise.management.infrastructure.entrypoint.rest.dto.ProductResponse;
import com.franchise.management.infrastructure.entrypoint.rest.dto.UpdateNameRequest;
import com.franchise.management.infrastructure.entrypoint.rest.dto.UpdateStockRequest;
import com.franchise.management.infrastructure.entrypoint.rest.mapper.RestMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Operations on products")
public class ProductController {

	private final UpdateProductStockUseCase updateProductStockUseCase;
	private final UpdateProductNameUseCase updateProductNameUseCase;

	@PatchMapping("/{productId}/stock")
	@Operation(summary = "Update the stock of a product")
	public Mono<ProductResponse> updateStock(
			@PathVariable UUID productId,
			@Valid @RequestBody UpdateStockRequest request
	) {
		return updateProductStockUseCase.updateStock(productId, request.stock())
				.map(RestMapper::toResponse);
	}

	@PatchMapping("/{productId}/name")
	@Operation(summary = "Update the name of a product")
	public Mono<ProductResponse> updateName(
			@PathVariable UUID productId,
			@Valid @RequestBody UpdateNameRequest request
	) {
		return updateProductNameUseCase.updateName(productId, request.name())
				.map(RestMapper::toResponse);
	}
}
