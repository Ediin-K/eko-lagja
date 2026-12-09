package com.ekolagja.eko_lagja.complaints.adapter.out.shared;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.complaints.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.shared.security.AuthenticatedUser;

@Component("complaintsCurrentUser")
class AuthenticatedCurrentUser implements CurrentUser {

	@Override
	public Optional<Long> id() {
		return AuthenticatedUser.current().map(AuthenticatedUser::id);
	}

	@Override
	public boolean isOfficial() {
		return AuthenticatedUser.current().filter(user -> user.hasRole("OFFICIAL")).isPresent();
	}

	@Override
	public boolean isAdministrator() {
		return AuthenticatedUser.current().filter(user -> user.hasRole("ADMINISTRATOR")).isPresent();
	}

	@Override
	public Optional<Long> departmentId() {
		return AuthenticatedUser.current().filter(user -> user.hasRole("OFFICIAL"))
				.map(AuthenticatedUser::departmentId);
	}
}
