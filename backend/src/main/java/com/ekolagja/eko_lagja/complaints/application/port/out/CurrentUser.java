package com.ekolagja.eko_lagja.complaints.application.port.out;

import java.util.Optional;

public interface CurrentUser {

	Optional<Long> id();

	boolean isOfficial();

	boolean isAdministrator();

	Optional<Long> departmentId();
}
