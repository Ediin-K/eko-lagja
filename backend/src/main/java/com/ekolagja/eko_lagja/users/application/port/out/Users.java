package com.ekolagja.eko_lagja.users.application.port.out;

import java.util.Optional;

import com.ekolagja.eko_lagja.users.domain.User;

public interface Users {

	Optional<User> findByEmail(String email);

	Optional<User> findById(Long id);

	User save(User user);
}
