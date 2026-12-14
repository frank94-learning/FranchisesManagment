package com.franchise.management.domain.model;

import java.util.UUID;

public record TopStockProduct(
		UUID branchId,
		String branchName,
		UUID productId,
		String productName,
		int stock
) {
}
