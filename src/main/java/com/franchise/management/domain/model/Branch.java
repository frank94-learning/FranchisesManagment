package com.franchise.management.domain.model;

import java.util.UUID;

public record Branch(UUID id, UUID franchiseId, String name) {

	public Branch withName(String newName) {
		return new Branch(id, franchiseId, newName);
	}
}
