package com.ekolagja.eko_lagja.complaints.application.port.in;

import java.util.List;
import java.util.Map;

import com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus;

public record ComplaintPage(
		List<ComplaintSummary> items,
		int page,
		int size,
		long totalItems,
		int totalPages,
		Map<ComplaintStatus, Long> statusCounts) {
}
