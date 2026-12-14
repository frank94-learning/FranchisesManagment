package com.franchise.management.infrastructure.persistence.r2dbc.adapter;

import com.franchise.management.domain.exception.DuplicateResourceException;
import com.franchise.management.domain.model.Franchise;
import com.franchise.management.domain.port.out.FranchiseRepositoryPort;
import com.franchise.management.infrastructure.persistence.r2dbc.mapper.PersistenceMapper;
import com.franchise.management.infrastructure.persistence.r2dbc.repository.FranchiseR2dbcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class FranchisePersistenceAdapter implements FranchiseRepositoryPort {

	private final FranchiseR2dbcRepository repository;

	@Override
	public Mono<Franchise> save(Franchise franchise) {
		return repository.save(PersistenceMapper.toEntity(franchise))
				.map(PersistenceMapper::toDomain)
				.onErrorMap(DataIntegrityViolationException.class,
						ex -> new DuplicateResourceException("Franchise already exists: " + franchise.name()));
	}

	@Override
	public Mono<Franchise> findById(UUID id) {
		return repository.findById(id).map(PersistenceMapper::toDomain);
	}

	@Override
	public Flux<Franchise> findAll() {
		return repository.findAll().map(PersistenceMapper::toDomain);
	}

	@Override
	public Mono<Boolean> existsByNameIgnoreCase(String name) {
		return repository.existsByNameIgnoreCase(name);
	}
}
