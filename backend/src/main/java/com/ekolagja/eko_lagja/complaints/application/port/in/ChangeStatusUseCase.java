package com.ekolagja.eko_lagja.complaints.application.port.in;

import com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus;

public interface ChangeStatusUseCase {

	void changeStatus(Long complaintId, ComplaintStatus newStatus, String note);
}
