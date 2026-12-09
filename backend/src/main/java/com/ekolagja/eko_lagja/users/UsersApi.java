package com.ekolagja.eko_lagja.users;

import java.util.Optional;

public interface UsersApi {

	Optional<String> fullNameOf(Long userId);

	boolean isResident(Long userId);
}
