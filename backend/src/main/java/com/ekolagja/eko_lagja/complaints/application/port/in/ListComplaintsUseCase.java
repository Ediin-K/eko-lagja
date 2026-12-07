package com.ekolagja.eko_lagja.complaints.application.port.in;

import com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus;

public interface ListComplaintsUseCase {

	int DEFAULT_PAGE_SIZE = 10;
	int MAX_PAGE_SIZE = 50;

	ComplaintPage listComplaints(ComplaintStatus status, int page, int size);
}
