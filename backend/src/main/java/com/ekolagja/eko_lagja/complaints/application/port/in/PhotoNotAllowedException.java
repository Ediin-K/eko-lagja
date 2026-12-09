package com.ekolagja.eko_lagja.complaints.application.port.in;

public class PhotoNotAllowedException extends RuntimeException {

	public enum Reason {
		COMPLAINT_CLOSED, LIMIT_REACHED
	}

	private final Reason reason;

	public PhotoNotAllowedException(Reason reason) {
		super("photo not allowed: " + reason);
		this.reason = reason;
	}

	public Reason getReason() {
		return reason;
	}
}
