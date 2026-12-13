package com.ekolagja.eko_lagja.help.adapter.out.shared;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.help.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.shared.security.AuthenticatedUser;

@Component("helpCurrentUser")
class AuthenticatedCurrentUser implements CurrentUser {

	@Override
	public Optional<Long> id() {
		return AuthenticatedUser.current().filter(user -> user.hasRole("RESIDENT")).map(AuthenticatedUser::id);
	}
}
