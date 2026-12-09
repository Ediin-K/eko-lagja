package com.ekolagja.eko_lagja.users.application.port.in;

public class NotAllowedException extends RuntimeException {

	public NotAllowedException() {
		super("only the administrator can manage officials");
	}
}
