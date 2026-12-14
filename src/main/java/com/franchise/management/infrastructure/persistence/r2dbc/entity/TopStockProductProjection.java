package com.franchise.management.infrastructure.persistence.r2dbc.entity;

import java.util.UUID;

public record TopStockProductProjection(
		UUID branchId,
		String branchName,
		UUID productId,
		String productName,
		int stock
) {
}
