package com.franchise.management.infrastructure.persistence.r2dbc.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table("franchise")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FranchiseEntity {

	@Id
	private UUID id;
	private String name;
}
