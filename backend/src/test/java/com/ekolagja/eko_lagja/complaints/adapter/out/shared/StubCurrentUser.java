package com.ekolagja.eko_lagja.complaints.adapter.out.shared;

import java.util.Optional;

import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.ekolagja.eko_lagja.complaints.application.port.out.CurrentUser;

@Component("complaintsStubCurrentUser")
@Primary
@Profile("dev & !prod")
class StubCurrentUser implements CurrentUser {

	static final String USER_ID_HEADER = "X-Stub-User-Id";
	static final String ROLE_HEADER = "X-Stub-Role";
	static final String DEPARTMENT_ID_HEADER = "X-Stub-Department-Id";

	@Override
	public Optional<Long> id() {
		return header(USER_ID_HEADER).flatMap(StubCurrentUser::parseId);
	}

	@Override
	public boolean isOfficial() {
		return hasRole("OFFICIAL");
	}

	@Override
	public boolean isAdministrator() {
		return hasRole("ADMINISTRATOR");
	}

	@Override
	public Optional<Long> departmentId() {
		if (!isOfficial()) {
			return Optional.empty();
		}
		return header(DEPARTMENT_ID_HEADER).flatMap(StubCurrentUser::parseId);
	}

	private boolean hasRole(String role) {
		return id().isPresent() && header(ROLE_HEADER).map(role::equalsIgnoreCase).orElse(false);
	}

	private static Optional<Long> parseId(String value) {
		try {
			long id = Long.parseLong(value);
			return id > 0 ? Optional.of(id) : Optional.empty();
		} catch (NumberFormatException e) {
			return Optional.empty();
		}
	}

	private static Optional<String> header(String name) {
		RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
		if (attributes instanceof ServletRequestAttributes servlet) {
			return Optional.ofNullable(servlet.getRequest().getHeader(name))
					.map(String::strip)
					.filter(value -> !value.isEmpty());
		}
		return Optional.empty();
	}
}
