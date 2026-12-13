package com.ekolagja.eko_lagja.help.adapter.out.shared;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

class AuthenticatedCurrentUserTest {

	private final AuthenticatedCurrentUser currentUser = new AuthenticatedCurrentUser();

	@AfterEach
	void signOut() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void aVisitorHasNoIdentity() {
		assertThat(currentUser.id()).isEmpty();
	}

	@Test
	void aSignedInResidentIsIdentifiedByTheToken() {
		signIn("7", "RESIDENT");

		assertThat(currentUser.id()).contains(7L);
	}

	@Test
	void staffAreNotResidents() {
		signIn("11", "OFFICIAL");
		assertThat(currentUser.id()).isEmpty();

		signIn("90", "ADMINISTRATOR");
		assertThat(currentUser.id()).isEmpty();
	}

	private static void signIn(String subject, String role) {
		Jwt jwt = Jwt.withTokenValue("token").header("alg", "HS256").subject(subject).claim("role", role)
				.issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(60)).build();
		JwtAuthenticationToken token = new JwtAuthenticationToken(jwt);
		token.setAuthenticated(true);
		SecurityContextHolder.getContext().setAuthentication(token);
	}
}
