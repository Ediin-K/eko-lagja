package com.ekolagja.eko_lagja.complaints.adapter.in.web;

import java.util.List;
import java.util.Map;

import com.ekolagja.eko_lagja.complaints.application.port.in.ComplaintPage;
import com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus;

record ComplaintPageResponse(
		List<ComplaintSummaryResponse> items,
		int page,
		int size,
		long totalItems,
		int totalPages,
		Map<ComplaintStatus, Long> statusCounts) {

	static ComplaintPageResponse from(ComplaintPage page) {
		return new ComplaintPageResponse(page.items().stream().map(ComplaintSummaryResponse::from).toList(),
				page.page(), page.size(), page.totalItems(), page.totalPages(), page.statusCounts());
	}
}
