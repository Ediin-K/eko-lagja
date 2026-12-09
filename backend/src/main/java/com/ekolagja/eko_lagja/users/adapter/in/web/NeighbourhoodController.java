package com.ekolagja.eko_lagja.users.adapter.in.web;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ekolagja.eko_lagja.users.application.port.in.ListNeighbourhoodsUseCase;
import com.ekolagja.eko_lagja.users.application.port.in.NeighbourhoodView;

@RestController
@RequestMapping("/api/neighbourhoods")
class NeighbourhoodController {

	private final ListNeighbourhoodsUseCase neighbourhoods;

	NeighbourhoodController(ListNeighbourhoodsUseCase neighbourhoods) {
		this.neighbourhoods = neighbourhoods;
	}

	@GetMapping
	List<NeighbourhoodView> list() {
		return neighbourhoods.listNeighbourhoods();
	}
}
