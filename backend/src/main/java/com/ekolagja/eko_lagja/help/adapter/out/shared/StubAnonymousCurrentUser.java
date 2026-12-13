package com.ekolagja.eko_lagja.help.adapter.out.shared;

import java.util.Optional;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.help.application.port.out.CurrentUser;

@Component("helpStubAnonymousCurrentUser")
@Profile("!dev | prod")
class StubAnonymousCurrentUser implements CurrentUser {

	@Override
	public Optional<Long> id() {
		return Optional.empty();
	}
}
