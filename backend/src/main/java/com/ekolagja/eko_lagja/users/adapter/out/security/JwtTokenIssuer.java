package com.ekolagja.eko_lagja.users.adapter.out.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.shared.security.AuthenticatedUser;
import com.ekolagja.eko_lagja.users.application.port.out.TokenIssuer;
import com.ekolagja.eko_lagja.users.domain.User;

@Component("usersTokenIssuer")
class JwtTokenIssuer implements TokenIssuer {

	private final JwtEncoder encoder;
	private final Duration ttl;
	private final Clock clock = Clock.systemUTC();

	JwtTokenIssuer(JwtEncoder encoder, @Value("${app.jwt.ttl:8h}") Duration ttl) {
		this.encoder = encoder;
		this.ttl = ttl;
	}

	@Override
	public String issue(User user) {
		Instant now = clock.instant();
		JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
				.subject(String.valueOf(user.getId()))
				.issuedAt(now)
				.expiresAt(now.plus(ttl))
				.claim(AuthenticatedUser.ROLE_CLAIM, user.getRole().name());
		if (user.getDepartmentId() != null) {
			claims.claim(AuthenticatedUser.DEPARTMENT_CLAIM, user.getDepartmentId());
		}
		return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims.build()))
				.getTokenValue();
	}
}
