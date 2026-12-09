package com.ekolagja.eko_lagja.users.application.service;

import java.nio.charset.StandardCharsets;

import org.springframework.transaction.annotation.Transactional;

import com.ekolagja.eko_lagja.users.application.port.in.AuthSession;
import com.ekolagja.eko_lagja.users.application.port.in.EmailTakenException;
import com.ekolagja.eko_lagja.users.application.port.in.GetProfileUseCase;
import com.ekolagja.eko_lagja.users.application.port.in.InvalidCredentialsException;
import com.ekolagja.eko_lagja.users.application.port.in.LoginCommand;
import com.ekolagja.eko_lagja.users.application.port.in.LoginUseCase;
import com.ekolagja.eko_lagja.users.application.port.in.RegisterCommand;
import com.ekolagja.eko_lagja.users.application.port.in.RegisterResidentUseCase;
import com.ekolagja.eko_lagja.users.application.port.in.TooManyAttemptsException;
import com.ekolagja.eko_lagja.users.application.port.in.UserView;
import com.ekolagja.eko_lagja.users.application.port.out.Neighbourhoods;
import com.ekolagja.eko_lagja.users.application.port.out.PasswordHasher;
import com.ekolagja.eko_lagja.users.application.port.out.TokenIssuer;
import com.ekolagja.eko_lagja.users.application.port.out.Users;
import com.ekolagja.eko_lagja.users.domain.InvalidUserException;
import com.ekolagja.eko_lagja.users.domain.User;

public class UserService implements RegisterResidentUseCase, LoginUseCase, GetProfileUseCase {

	public static final int PASSWORD_MIN_LENGTH = 8;
	public static final int PASSWORD_MAX_BYTES = 72;

	private final Users users;
	private final Neighbourhoods neighbourhoods;
	private final PasswordHasher hasher;
	private final TokenIssuer tokens;
	private final LoginThrottle throttle;
	private volatile String dummyHash;

	public UserService(Users users, Neighbourhoods neighbourhoods, PasswordHasher hasher, TokenIssuer tokens,
			LoginThrottle throttle) {
		this.users = users;
		this.neighbourhoods = neighbourhoods;
		this.hasher = hasher;
		this.tokens = tokens;
		this.throttle = throttle;
	}

	@Override
	@Transactional
	public AuthSession register(RegisterCommand command) {
		requirePassword(command.password());
		User.registerResident(command.fullName(), command.email(), command.neighbourhoodId(), null);
		if (!neighbourhoods.exists(command.neighbourhoodId())) {
			throw new InvalidUserException("neighbourhoodId", InvalidUserException.Reason.INVALID);
		}
		String email = User.normalizeEmail(command.email());
		if (users.findByEmail(email).isPresent()) {
			throw new EmailTakenException();
		}
		User saved = users.save(User.registerResident(command.fullName(), command.email(),
				command.neighbourhoodId(), hasher.hash(command.password())));
		return new AuthSession(tokens.issue(saved), view(saved));
	}

	@Override
	@Transactional(readOnly = true)
	public AuthSession login(LoginCommand command) {
		String email = User.normalizeEmail(command.email());
		String password = command.password();
		if (email == null || email.isEmpty() || password == null || password.isEmpty()) {
			throw new InvalidCredentialsException();
		}
		if (throttle.isLocked(email)) {
			throw new TooManyAttemptsException();
		}
		User user = users.findByEmail(email).orElse(null);
		String hash = user == null || user.getPasswordHash() == null ? dummyHash() : user.getPasswordHash();
		boolean matches = hasher.matches(password, hash);
		if (user == null || user.getPasswordHash() == null || !matches) {
			throttle.failed(email);
			throw new InvalidCredentialsException();
		}
		throttle.succeeded(email);
		return new AuthSession(tokens.issue(user), view(user));
	}

	@Override
	@Transactional(readOnly = true)
	public UserView profile(Long userId) {
		return users.findById(userId).map(UserService::view).orElseThrow(InvalidCredentialsException::new);
	}

	private String dummyHash() {
		if (dummyHash == null) {
			dummyHash = hasher.hash("not-a-real-password");
		}
		return dummyHash;
	}

	private static void requirePassword(String password) {
		if (password == null || password.isEmpty()) {
			throw new InvalidUserException("password", InvalidUserException.Reason.MISSING);
		}
		if (password.length() < PASSWORD_MIN_LENGTH) {
			throw new InvalidUserException("password", InvalidUserException.Reason.TOO_SHORT);
		}
		if (password.getBytes(StandardCharsets.UTF_8).length > PASSWORD_MAX_BYTES) {
			throw new InvalidUserException("password", InvalidUserException.Reason.TOO_LONG);
		}
	}

	private static UserView view(User user) {
		return new UserView(user.getId(), user.getFullName(), user.getEmail(), user.getRole().name(),
				user.getNeighbourhoodId(), user.getDepartmentId());
	}
}
