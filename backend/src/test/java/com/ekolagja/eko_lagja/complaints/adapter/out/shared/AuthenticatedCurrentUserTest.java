package com.ekolagja.eko_lagja.complaints.adapter.out.shared;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

class AuthenticatedCurrentUserTest {

	private final AuthenticatedCurrentUser currentUser = new AuthenticatedCurrentUser();

	@AfterEach
	void clear() {
		SecurityContextHolder.clearContext();
	}

	private static void login(Map<String, Object> claims) {
		Jwt jwt = new Jwt("t", Instant.now(), Instant.now().plusSeconds(60), Map.of("alg", "HS256"), claims);
		SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt, List.of()));
	}

	@Test
	void visitorHasNothing() {
		assertThat(currentUser.id()).isEmpty();
		assertThat(currentUser.isOfficial()).isFalse();
		assertThat(currentUser.isAdministrator()).isFalse();
		assertThat(currentUser.departmentId()).isEmpty();
	}

	@Test
	void officialHasTheDepartmentFromTheToken() {
		login(Map.of("sub", "11", "role", "OFFICIAL", "dept", 1L));

		assertThat(currentUser.id()).contains(11L);
		assertThat(currentUser.isOfficial()).isTrue();
		assertThat(currentUser.isAdministrator()).isFalse();
		assertThat(currentUser.departmentId()).contains(1L);
	}

	@Test
	void administratorAndResidentHaveNoDepartment() {
		login(Map.of("sub", "90", "role", "ADMINISTRATOR", "dept", 2L));
		assertThat(currentUser.isAdministrator()).isTrue();
		assertThat(currentUser.isOfficial()).isFalse();
		assertThat(currentUser.departmentId()).isEmpty();

		login(Map.of("sub", "1", "role", "RESIDENT"));
		assertThat(currentUser.id()).contains(1L);
		assertThat(currentUser.isOfficial()).isFalse();
		assertThat(currentUser.departmentId()).isEmpty();
	}
}
