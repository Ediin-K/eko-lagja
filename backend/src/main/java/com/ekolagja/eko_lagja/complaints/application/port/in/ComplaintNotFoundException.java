package com.ekolagja.eko_lagja.complaints.application.port.in;

public class ComplaintNotFoundException extends RuntimeException {

	public ComplaintNotFoundException(Long complaintId) {
		super("complaint " + complaintId + " not found");
	}
}
