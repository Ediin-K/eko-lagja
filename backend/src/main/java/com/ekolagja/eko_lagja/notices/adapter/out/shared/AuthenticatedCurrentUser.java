package com.ekolagja.eko_lagja.notices.adapter.out.shared;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.notices.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.shared.security.AuthenticatedUser;

@Component("noticesCurrentUser")
class AuthenticatedCurrentUser implements CurrentUser {

	@Override
	public Optional<Long> id() {
		return AuthenticatedUser.current().map(AuthenticatedUser::id);
	}

	@Override
	public boolean isOfficial() {
		return AuthenticatedUser.current().filter(user -> user.hasRole("OFFICIAL")).isPresent();
	}
}
