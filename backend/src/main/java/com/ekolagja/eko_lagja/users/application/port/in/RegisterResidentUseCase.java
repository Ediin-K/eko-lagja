package com.ekolagja.eko_lagja.users.application.port.in;

public interface RegisterResidentUseCase {

	AuthSession register(RegisterCommand command);
}
