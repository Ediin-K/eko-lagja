package com.ekolagja.eko_lagja.users.application.port.out;

import java.util.List;

import com.ekolagja.eko_lagja.users.application.port.in.NeighbourhoodView;

public interface NeighbourhoodCatalog {

	List<NeighbourhoodView> all();
}
