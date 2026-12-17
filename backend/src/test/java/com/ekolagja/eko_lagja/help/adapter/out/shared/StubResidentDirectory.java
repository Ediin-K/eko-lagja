package com.ekolagja.eko_lagja.help.adapter.out.shared;

import java.util.Map;
import java.util.Optional;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.help.application.port.out.ResidentDirectory;

@Component("helpStubResidentDirectory")
@Primary
@Profile("dev & !prod")
class StubResidentDirectory implements ResidentDirectory {

	private static final Map<Long, Long> NEIGHBOURHOODS = Map.of(1L, 1L, 2L, 1L, 3L, 2L, 4L, 1L, 5L, 2L);

	@Override
	public String nameOf(Long residentId) {
		return NEIGHBOURHOODS.containsKey(residentId) ? "Resident " + residentId : null;
	}

	@Override
	public Optional<Long> neighbourhoodOf(Long residentId) {
		return Optional.ofNullable(NEIGHBOURHOODS.get(residentId));
	}
}
