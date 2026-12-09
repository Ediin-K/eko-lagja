package com.ekolagja.eko_lagja.shared.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

class AuthenticatedUserTest {

	@AfterEach
	void clear() {
		SecurityContextHolder.clearContext();
	}

	private static void login(Map<String, Object> claims) {
		Jwt jwt = new Jwt("t", Instant.now(), Instant.now().plusSeconds(60), Map.of("alg", "HS256"), claims);
		SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt, List.of()));
	}

	@Test
	void nobodyIsLoggedInByDefault() {
		assertThat(AuthenticatedUser.current()).isEmpty();
	}

	@Test
	void readsIdRoleAndDepartmentFromTheToken() {
		login(Map.of("sub", "11", "role", "OFFICIAL", "dept", 1L));

		assertThat(AuthenticatedUser.current()).contains(new AuthenticatedUser(11L, "OFFICIAL", 1L));
	}

	@Test
	void aResidentHasNoDepartment() {
		login(Map.of("sub", "1", "role", "RESIDENT"));

		assertThat(AuthenticatedUser.current()).contains(new AuthenticatedUser(1L, "RESIDENT", null));
	}

	@Test
	void aTokenWithoutARoleOrWithABadSubjectIsNobody() {
		login(Map.of("sub", "1"));
		assertThat(AuthenticatedUser.current()).isEmpty();
		login(Map.of("sub", "abc", "role", "RESIDENT"));
		assertThat(AuthenticatedUser.current()).isEmpty();
		login(Map.of("sub", "0", "role", "RESIDENT"));
		assertThat(AuthenticatedUser.current()).isEmpty();
	}
}
