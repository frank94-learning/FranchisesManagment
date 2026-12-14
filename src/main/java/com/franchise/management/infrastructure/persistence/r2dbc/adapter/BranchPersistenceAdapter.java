package com.franchise.management.infrastructure.persistence.r2dbc.adapter;

import com.franchise.management.domain.exception.DuplicateResourceException;
import com.franchise.management.domain.model.Branch;
import com.franchise.management.domain.port.out.BranchRepositoryPort;
import com.franchise.management.infrastructure.persistence.r2dbc.mapper.PersistenceMapper;
import com.franchise.management.infrastructure.persistence.r2dbc.repository.BranchR2dbcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class BranchPersistenceAdapter implements BranchRepositoryPort {

	private final BranchR2dbcRepository repository;

	@Override
	public Mono<Branch> save(Branch branch) {
		return repository.save(PersistenceMapper.toEntity(branch))
				.map(PersistenceMapper::toDomain)
				.onErrorMap(DataIntegrityViolationException.class,
						ex -> new DuplicateResourceException("Branch already exists in franchise: " + branch.name()));
	}

	@Override
	public Mono<Branch> findById(UUID id) {
		return repository.findById(id).map(PersistenceMapper::toDomain);
	}

	@Override
	public Mono<Boolean> existsByFranchiseIdAndNameIgnoreCase(UUID franchiseId, String name) {
		return repository.existsByFranchiseIdAndNameIgnoreCase(franchiseId, name);
	}
}
