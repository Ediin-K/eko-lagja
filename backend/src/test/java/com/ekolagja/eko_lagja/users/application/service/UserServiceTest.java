package com.ekolagja.eko_lagja.users.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.ekolagja.eko_lagja.users.application.port.in.AuthSession;
import com.ekolagja.eko_lagja.users.application.port.in.EmailTakenException;
import com.ekolagja.eko_lagja.users.application.port.in.InvalidCredentialsException;
import com.ekolagja.eko_lagja.users.application.port.in.LoginCommand;
import com.ekolagja.eko_lagja.users.application.port.in.RegisterCommand;
import com.ekolagja.eko_lagja.users.application.port.in.TooManyAttemptsException;
import com.ekolagja.eko_lagja.users.application.port.out.PasswordHasher;
import com.ekolagja.eko_lagja.users.application.port.out.TokenIssuer;
import com.ekolagja.eko_lagja.users.application.port.out.Users;
import com.ekolagja.eko_lagja.users.domain.InvalidUserException;
import com.ekolagja.eko_lagja.users.domain.User;
import com.ekolagja.eko_lagja.users.domain.UserRole;

class UserServiceTest {

	private final Map<String, User> byEmail = new HashMap<>();
	private UserService service;

	@BeforeEach
	void setUp() {
		Users users = new Users() {
			private long next = 100;

			@Override
			public Optional<User> findByEmail(String email) {
				return Optional.ofNullable(byEmail.get(email));
			}

			@Override
			public Optional<User> findById(Long id) {
				return byEmail.values().stream().filter(user -> id.equals(user.getId())).findFirst();
			}

			@Override
			public User save(User user) {
				User saved = User.restore(next++, user.getFullName(), user.getEmail(), user.getRole(),
						user.getNeighbourhoodId(), user.getDepartmentId(), user.getPasswordHash());
				byEmail.put(saved.getEmail(), saved);
				return saved;
			}

			@Override
			public java.util.List<User> findByRole(com.ekolagja.eko_lagja.users.domain.UserRole role) {
				return byEmail.values().stream().filter(user -> user.getRole() == role).toList();
			}
		};
		PasswordHasher hasher = new PasswordHasher() {
			@Override
			public String hash(String password) {
				return "hash:" + password;
			}

			@Override
			public boolean matches(String password, String hash) {
				return hash.equals("hash:" + password);
			}
		};
		TokenIssuer tokens = user -> "token-" + user.getId();
		service = new UserService(users, id -> id == 1L, hasher, tokens, new LoginThrottle(Clock.systemUTC()));
	}

	private AuthSession register(String email, String password) {
		return service.register(new RegisterCommand("Arta Krasniqi", email, password, 1L));
	}

	@Test
	void registersAResidentWithANormalisedEmailAndNoPasswordInTheAnswer() {
		AuthSession session = register("  Arta@Example.TEST ", "longenough");

		assertThat(session.token()).isEqualTo("token-100");
		assertThat(session.user().email()).isEqualTo("arta@example.test");
		assertThat(session.user().role()).isEqualTo("RESIDENT");
		assertThat(byEmail.get("arta@example.test").getPasswordHash()).isEqualTo("hash:longenough");
		assertThat(byEmail.get("arta@example.test").getRole()).isEqualTo(UserRole.RESIDENT);
	}

	@Test
	void refusesATakenEmailInAnyCase() {
		register("arta@example.test", "longenough");

		assertThatThrownBy(() -> register("ARTA@example.test", "longenough")).isInstanceOf(EmailTakenException.class);
	}

	@Test
	void refusesBadInput() {
		assertThat(reason(() -> register("arta@example.test", null))).isEqualTo("password:MISSING");
		assertThat(reason(() -> register("arta@example.test", "short"))).isEqualTo("password:TOO_SHORT");
		assertThat(reason(() -> register("arta@example.test", "x".repeat(73)))).isEqualTo("password:TOO_LONG");
		assertThat(reason(() -> register("not-an-email", "longenough"))).isEqualTo("email:INVALID");
		assertThat(reason(() -> register(" ", "longenough"))).isEqualTo("email:MISSING");
		assertThat(reason(() -> service.register(new RegisterCommand(" ", "a@b.test", "longenough", 1L))))
				.isEqualTo("fullName:MISSING");
		assertThat(reason(() -> service.register(new RegisterCommand("Arta", "a@b.test", "longenough", 9L))))
				.isEqualTo("neighbourhoodId:INVALID");
		assertThat(reason(() -> service.register(new RegisterCommand("Arta", "a@b.test", "longenough", null))))
				.isEqualTo("neighbourhoodId:MISSING");
	}

	@Test
	void logsInWithTheRightPasswordOnly() {
		register("arta@example.test", "longenough");

		assertThat(service.login(new LoginCommand("Arta@example.test", "longenough")).token()).isEqualTo("token-100");
		assertThatThrownBy(() -> service.login(new LoginCommand("arta@example.test", "wrong-password")))
				.isInstanceOf(InvalidCredentialsException.class);
		assertThatThrownBy(() -> service.login(new LoginCommand("nobody@example.test", "longenough")))
				.isInstanceOf(InvalidCredentialsException.class);
		assertThatThrownBy(() -> service.login(new LoginCommand(null, null)))
				.isInstanceOf(InvalidCredentialsException.class);
	}

	@Test
	void anAccountWithoutAPasswordCannotLogIn() {
		byEmail.put("staff@example.test", User.restore(5L, "Staff", "staff@example.test", UserRole.OFFICIAL, null, 1L,
				null));

		assertThatThrownBy(() -> service.login(new LoginCommand("staff@example.test", "anything-at-all")))
				.isInstanceOf(InvalidCredentialsException.class);
	}

	@Test
	void locksAnEmailAfterFiveWrongPasswords() {
		register("arta@example.test", "longenough");
		for (int i = 0; i < 5; i++) {
			assertThatThrownBy(() -> service.login(new LoginCommand("arta@example.test", "wrong-password")))
					.isInstanceOf(InvalidCredentialsException.class);
		}

		assertThatThrownBy(() -> service.login(new LoginCommand("arta@example.test", "longenough")))
				.isInstanceOf(TooManyAttemptsException.class);
	}

	private static String reason(Runnable action) {
		try {
			action.run();
		} catch (InvalidUserException e) {
			return e.getField() + ":" + e.getReason();
		}
		return "none";
	}
}
