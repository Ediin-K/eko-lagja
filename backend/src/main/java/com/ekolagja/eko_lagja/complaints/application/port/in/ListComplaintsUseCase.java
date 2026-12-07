package com.ekolagja.eko_lagja.complaints.application.port.in;

import java.util.List;

import com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus;

public interface ListComplaintsUseCase {

	List<ComplaintSummary> listComplaints(ComplaintStatus status);
}
