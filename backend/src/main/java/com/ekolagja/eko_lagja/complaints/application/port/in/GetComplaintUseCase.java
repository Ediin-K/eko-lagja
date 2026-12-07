package com.ekolagja.eko_lagja.complaints.application.port.in;

public interface GetComplaintUseCase {

	ComplaintDetails getComplaint(Long complaintId);
}
