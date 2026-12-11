package com.ekolagja.eko_lagja.help.application.port.in;

public interface RespondToHelpPostUseCase {

	Long respond(Long helpPostId, String message);
}
