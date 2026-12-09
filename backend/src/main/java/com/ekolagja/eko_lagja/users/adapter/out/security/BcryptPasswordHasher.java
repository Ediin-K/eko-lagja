package com.ekolagja.eko_lagja.users.adapter.out.security;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.users.application.port.out.PasswordHasher;

@Component("usersPasswordHasher")
class BcryptPasswordHasher implements PasswordHasher {

	private final PasswordEncoder encoder;

	BcryptPasswordHasher(PasswordEncoder encoder) {
		this.encoder = encoder;
	}

	@Override
	public String hash(String password) {
		return encoder.encode(password);
	}

	@Override
	public boolean matches(String password, String hash) {
		return encoder.matches(password, hash);
	}
}
