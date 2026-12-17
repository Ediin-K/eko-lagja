package com.ekolagja.eko_lagja.help.application.port.out;

import java.util.Optional;

public interface ResidentDirectory {

	Optional<Long> neighbourhoodOf(Long residentId);

	String nameOf(Long residentId);
}
