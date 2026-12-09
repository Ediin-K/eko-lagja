package com.ekolagja.eko_lagja.help.domain;

public class ResponseNotAllowedException extends IllegalStateException {

	public ResponseNotAllowedException(String message) {
		super(message);
	}
}
