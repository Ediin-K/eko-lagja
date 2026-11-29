package com.ekolagja.eko_lagja.complaints.adapter.out.shared;

import java.util.Optional;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.complaints.application.port.out.CurrentUser;

@Component("complaintsStubAnonymousCurrentUser")
@Profile("!dev | prod")
class StubAnonymousCurrentUser implements CurrentUser {

	@Override
	public Optional<Long> id() {
		return Optional.empty();
	}

	@Override
	public boolean isOfficial() {
		return false;
	}

	@Override
	public boolean isAdministrator() {
		return false;
	}

	@Override
	public Optional<Long> departmentId() {
		return Optional.empty();
	}
}
