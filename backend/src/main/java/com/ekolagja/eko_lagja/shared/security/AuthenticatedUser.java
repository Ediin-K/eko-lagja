package com.ekolagja.eko_lagja.shared.security;

import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

public record AuthenticatedUser(Long id, String role, Long departmentId) {

	public static final String ROLE_CLAIM = "role";
	public static final String DEPARTMENT_CLAIM = "dept";

	public static Optional<AuthenticatedUser> current() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication != null && authentication.isAuthenticated()
				&& authentication.getPrincipal() instanceof Jwt jwt) {
			return fromToken(jwt);
		}
		return Optional.empty();
	}

	private static Optional<AuthenticatedUser> fromToken(Jwt jwt) {
		try {
			long id = Long.parseLong(jwt.getSubject());
			String role = jwt.getClaimAsString(ROLE_CLAIM);
			Object department = jwt.getClaim(DEPARTMENT_CLAIM);
			Long departmentId = department instanceof Number number ? number.longValue() : null;
			return id > 0 && role != null ? Optional.of(new AuthenticatedUser(id, role, departmentId))
					: Optional.empty();
		} catch (NumberFormatException e) {
			return Optional.empty();
		}
	}

	public boolean hasRole(String expected) {
		return expected.equals(role);
	}
}
