package com.ekolagja.eko_lagja.complaints.application.port.in;

public interface RespondToComplaintUseCase {

	void respondToComplaint(Long complaintId, String text);
}
