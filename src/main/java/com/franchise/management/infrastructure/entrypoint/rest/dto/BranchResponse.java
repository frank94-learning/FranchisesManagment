package com.franchise.management.infrastructure.entrypoint.rest.dto;

import java.util.UUID;

public record BranchResponse(UUID id, UUID franchiseId, String name) {
}
