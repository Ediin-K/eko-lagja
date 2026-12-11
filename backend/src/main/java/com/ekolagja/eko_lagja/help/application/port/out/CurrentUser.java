package com.ekolagja.eko_lagja.help.application.port.out;

import java.util.Optional;

public interface CurrentUser {

	// The authenticated identity, or empty for a visitor.
	Optional<Long> id();
}
