package com.ekolagja.eko_lagja.users.application.port.in;

public interface LoginUseCase {

	AuthSession login(LoginCommand command);
}
