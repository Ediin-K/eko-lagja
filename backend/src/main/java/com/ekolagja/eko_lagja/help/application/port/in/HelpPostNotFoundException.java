package com.ekolagja.eko_lagja.help.application.port.in;

public class HelpPostNotFoundException extends RuntimeException {

	public HelpPostNotFoundException(Long helpPostId) {
		super("Help post " + helpPostId + " not found");
	}
}
