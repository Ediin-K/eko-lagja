package com.ekolagja.eko_lagja.help.application.port.in;

public interface DeclineHelpResponseUseCase {

	void decline(Long helpPostId, Long responseId);
}
