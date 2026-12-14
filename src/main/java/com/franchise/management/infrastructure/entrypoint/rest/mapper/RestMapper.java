package com.franchise.management.infrastructure.entrypoint.rest.mapper;

import com.franchise.management.domain.model.Branch;
import com.franchise.management.domain.model.Franchise;
import com.franchise.management.domain.model.Product;
import com.franchise.management.domain.model.TopStockProduct;
import com.franchise.management.infrastructure.entrypoint.rest.dto.BranchResponse;
import com.franchise.management.infrastructure.entrypoint.rest.dto.FranchiseResponse;
import com.franchise.management.infrastructure.entrypoint.rest.dto.ProductResponse;
import com.franchise.management.infrastructure.entrypoint.rest.dto.TopStockProductResponse;

public final class RestMapper {

	private RestMapper() {
	}

	public static FranchiseResponse toResponse(Franchise franchise) {
		return new FranchiseResponse(franchise.id(), franchise.name());
	}

	public static BranchResponse toResponse(Branch branch) {
		return new BranchResponse(branch.id(), branch.franchiseId(), branch.name());
	}

	public static ProductResponse toResponse(Product product) {
		return new ProductResponse(product.id(), product.branchId(), product.name(), product.stock());
	}

	public static TopStockProductResponse toResponse(TopStockProduct topStockProduct) {
		return new TopStockProductResponse(
				topStockProduct.branchId(),
				topStockProduct.branchName(),
				topStockProduct.productId(),
				topStockProduct.productName(),
				topStockProduct.stock()
		);
	}
}
