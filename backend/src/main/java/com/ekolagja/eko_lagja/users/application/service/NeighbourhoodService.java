package com.ekolagja.eko_lagja.users.application.service;

import java.util.List;

import com.ekolagja.eko_lagja.users.application.port.in.ListNeighbourhoodsUseCase;
import com.ekolagja.eko_lagja.users.application.port.in.NeighbourhoodView;
import com.ekolagja.eko_lagja.users.application.port.out.NeighbourhoodCatalog;

public class NeighbourhoodService implements ListNeighbourhoodsUseCase {

	private final NeighbourhoodCatalog catalog;

	public NeighbourhoodService(NeighbourhoodCatalog catalog) {
		this.catalog = catalog;
	}

	@Override
	public List<NeighbourhoodView> listNeighbourhoods() {
		return catalog.all();
	}
}
