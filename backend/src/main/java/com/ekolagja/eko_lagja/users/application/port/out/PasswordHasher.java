package com.ekolagja.eko_lagja.users.application.port.out;

public interface PasswordHasher {

	String hash(String password);

	boolean matches(String password, String hash);
}
