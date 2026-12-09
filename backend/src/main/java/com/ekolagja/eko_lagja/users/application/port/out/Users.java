package com.ekolagja.eko_lagja.users.application.port.out;

import java.util.List;
import java.util.Optional;

import com.ekolagja.eko_lagja.users.domain.User;
import com.ekolagja.eko_lagja.users.domain.UserRole;

public interface Users {

	Optional<User> findByEmail(String email);

	Optional<User> findById(Long id);

	User save(User user);

	List<User> findByRole(UserRole role);
}
