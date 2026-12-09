package com.ekolagja.eko_lagja.users.application.port.in;

public interface GetProfileUseCase {

	UserView profile(Long userId);
}
