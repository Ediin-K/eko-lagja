package com.ekolagja.eko_lagja.users.adapter.out.security;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.shared.security.AuthenticatedUser;
import com.ekolagja.eko_lagja.users.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.users.domain.UserRole;

@Component("usersAuthenticatedCurrentUser")
class AuthenticatedCurrentUser implements CurrentUser {

	@Override
	public boolean isAdministrator() {
		return AuthenticatedUser.current().filter(user -> user.hasRole(UserRole.ADMINISTRATOR.name())).isPresent();
	}
}
