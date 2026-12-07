package com.ekolagja.eko_lagja.complaints.domain;

public class ResponseNotAllowedException extends RuntimeException {

	public enum Reason {
		NOT_CLOSED,
		ALREADY_RESPONDED
	}

	private final ComplaintStatus status;
	private final Reason reason;

	public ResponseNotAllowedException(ComplaintStatus status, Reason reason) {
		super("Final response not allowed (" + reason + ") for a " + status + " complaint");
		this.status = status;
		this.reason = reason;
	}

	public ComplaintStatus getStatus() {
		return status;
	}

	public Reason getReason() {
		return reason;
	}
}
