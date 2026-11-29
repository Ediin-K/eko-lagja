package com.ekolagja.eko_lagja.notices;

public class FileRejectedException extends RuntimeException {

	private final String reason;

	public FileRejectedException(String reason, String message) {
		super(message);
		this.reason = reason;
	}

	public String getReason() {
		return reason;
	}
}
