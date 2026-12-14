package com.franchise.management.infrastructure.persistence.r2dbc.mapper;

import com.franchise.management.domain.model.Branch;
import com.franchise.management.domain.model.Franchise;
import com.franchise.management.domain.model.Product;
import com.franchise.management.domain.model.TopStockProduct;
import com.franchise.management.infrastructure.persistence.r2dbc.entity.BranchEntity;
import com.franchise.management.infrastructure.persistence.r2dbc.entity.FranchiseEntity;
import com.franchise.management.infrastructure.persistence.r2dbc.entity.ProductEntity;
import com.franchise.management.infrastructure.persistence.r2dbc.entity.TopStockProductProjection;

public final class PersistenceMapper {

	private PersistenceMapper() {
	}

	public static Franchise toDomain(FranchiseEntity entity) {
		return new Franchise(entity.getId(), entity.getName());
	}

	public static FranchiseEntity toEntity(Franchise domain) {
		return new FranchiseEntity(domain.id(), domain.name());
	}

	public static Branch toDomain(BranchEntity entity) {
		return new Branch(entity.getId(), entity.getFranchiseId(), entity.getName());
	}

	public static BranchEntity toEntity(Branch domain) {
		return new BranchEntity(domain.id(), domain.franchiseId(), domain.name());
	}

	public static Product toDomain(ProductEntity entity) {
		return new Product(entity.getId(), entity.getBranchId(), entity.getName(), entity.getStock());
	}

	public static ProductEntity toEntity(Product domain) {
		return new ProductEntity(domain.id(), domain.branchId(), domain.name(), domain.stock());
	}

	public static TopStockProduct toDomain(TopStockProductProjection projection) {
		return new TopStockProduct(
				projection.branchId(),
				projection.branchName(),
				projection.productId(),
				projection.productName(),
				projection.stock()
		);
	}
}
