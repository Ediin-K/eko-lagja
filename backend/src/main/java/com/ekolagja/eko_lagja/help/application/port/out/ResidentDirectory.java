package com.ekolagja.eko_lagja.help.application.port.out;

import java.util.Optional;

public interface ResidentDirectory {

	// Only a user with the resident role and an assigned neighbourhood has an entry.
	Optional<Long> neighbourhoodOf(Long residentId);
}
