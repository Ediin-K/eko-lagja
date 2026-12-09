package com.ekolagja.eko_lagja.complaints.application.port.in;

public class PhotoRejectedException extends RuntimeException {

	private final String reason;

	public PhotoRejectedException(String reason) {
		super("photo rejected: " + reason);
		this.reason = reason;
	}

	public String getReason() {
		return reason;
	}
}
