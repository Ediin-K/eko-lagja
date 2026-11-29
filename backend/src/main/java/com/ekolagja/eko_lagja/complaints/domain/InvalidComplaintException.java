package com.ekolagja.eko_lagja.complaints.domain;

public class InvalidComplaintException extends IllegalArgumentException {

	public enum Reason {
		MISSING,
		TOO_LONG,
		INVALID,
		UNKNOWN
	}

	private final String field;
	private final Reason reason;

	public InvalidComplaintException(String field, Reason reason) {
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
