package com.ekolagja.eko_lagja.help.adapter.out.shared;

import java.util.Optional;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.ekolagja.eko_lagja.help.application.port.out.CurrentUser;

@Component("helpStubCurrentUser")
@Primary
@Profile("dev & !prod")
class StubCurrentUser implements CurrentUser {

	@Override
	public Optional<Long> id() {
		if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
			return Optional.empty();
		}
		String role = attributes.getRequest().getHeader("X-Stub-Role");
		String id = attributes.getRequest().getHeader("X-Stub-User-Id");
		if (role == null || !"RESIDENT".equalsIgnoreCase(role.strip()) || id == null) {
			return Optional.empty();
		}
		try {
			long parsed = Long.parseLong(id.strip());
			return parsed > 0 ? Optional.of(parsed) : Optional.empty();
		} catch (NumberFormatException ex) {
			return Optional.empty();
		}
	}
}
