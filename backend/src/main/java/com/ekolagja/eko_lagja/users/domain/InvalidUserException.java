package com.ekolagja.eko_lagja.users.domain;

public class InvalidUserException extends RuntimeException {

	public enum Reason {
		MISSING, TOO_SHORT, TOO_LONG, INVALID
	}

	private final String field;
	private final Reason reason;

	public InvalidUserException(String field, Reason reason) {
		super(field + ": " + reason);
		this.field = field;
		this.reason = reason;
	}

	public String getField() {
		return field;
	}

	public Reason getReason() {
		return reason;
	}
}
