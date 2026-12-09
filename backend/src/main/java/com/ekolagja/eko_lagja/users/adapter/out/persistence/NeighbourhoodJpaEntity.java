package com.ekolagja.eko_lagja.users.adapter.out.persistence;

import com.ekolagja.eko_lagja.users.application.port.in.NeighbourhoodView;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "neighbourhoods")
class NeighbourhoodJpaEntity {

	@Id
	private Long id;

	@Column(name = "name", nullable = false, length = 100)
	private String name;

	protected NeighbourhoodJpaEntity() {
	}

	NeighbourhoodView toView() {
		return new NeighbourhoodView(id, name);
	}
}
