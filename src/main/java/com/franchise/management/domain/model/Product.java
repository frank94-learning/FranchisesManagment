package com.franchise.management.domain.model;

import com.franchise.management.domain.exception.BusinessRuleException;

import java.util.UUID;

public record Product(UUID id, UUID branchId, String name, int stock) {

	public Product {
		if (stock < 0) {
			throw new BusinessRuleException("Product stock cannot be negative");
		}
	}

	public Product withStock(int newStock) {
		return new Product(id, branchId, name, newStock);
	}

	public Product withName(String newName) {
		return new Product(id, branchId, newName, stock);
	}
}
