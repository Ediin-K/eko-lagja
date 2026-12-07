package com.ekolagja.eko_lagja.complaints.adapter.in.web;

import com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus;
import com.ekolagja.eko_lagja.complaints.domain.InvalidComplaintException;
import com.ekolagja.eko_lagja.complaints.domain.InvalidComplaintException.Reason;

record ChangeStatusRequest(String status, String note) {

	ComplaintStatus newStatus() {
		if (status == null || status.isBlank()) {
			throw new InvalidComplaintException("status", Reason.MISSING);
		}
		try {
			return ComplaintStatus.valueOf(status);
		} catch (IllegalArgumentException e) {
			throw new InvalidComplaintException("status", Reason.UNKNOWN);
		}
	}
}
