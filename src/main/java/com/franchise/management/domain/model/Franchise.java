package com.franchise.management.domain.model;

import java.util.UUID;

public record Franchise(UUID id, String name) {

	public Franchise withName(String newName) {
		return new Franchise(id, newName);
	}
}
