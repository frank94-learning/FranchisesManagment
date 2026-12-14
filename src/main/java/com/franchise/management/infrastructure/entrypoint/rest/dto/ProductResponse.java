package com.franchise.management.infrastructure.entrypoint.rest.dto;

import java.util.UUID;

public record ProductResponse(UUID id, UUID branchId, String name, int stock) {
}
