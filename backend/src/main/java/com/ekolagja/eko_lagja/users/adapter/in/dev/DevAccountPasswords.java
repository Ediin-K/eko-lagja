package com.ekolagja.eko_lagja.users.adapter.in.dev;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component("usersDevAccountPasswords")
@Profile("dev & !prod")
class DevAccountPasswords implements ApplicationRunner {

	private final JdbcTemplate jdbc;
	private final PasswordEncoder encoder;
	private final String password;

	DevAccountPasswords(JdbcTemplate jdbc, PasswordEncoder encoder,
			@Value("${app.dev-seed-password:}") String password) {
		this.jdbc = jdbc;
		this.encoder = encoder;
		this.password = password;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (password.isBlank()) {
			return;
		}
		jdbc.update("update users set password_hash = ? where password_hash is null", encoder.encode(password));
	}
}
