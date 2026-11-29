package com.ekolagja.eko_lagja.complaints.adapter.out.shared;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.complaints.application.port.out.NeighbourhoodDirectory;

@Component("complaintsStubNeighbourhoodDirectory")
class StubNeighbourhoodDirectory implements NeighbourhoodDirectory {

	@Override
	public boolean exists(Long neighbourhoodId) {
		return neighbourhoodId != null && neighbourhoodId > 0;
	}
}
