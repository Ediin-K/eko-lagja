package com.ekolagja.eko_lagja.complaints.adapter.in.web;

import java.time.Instant;

import com.ekolagja.eko_lagja.complaints.application.port.in.ComplaintSummary;

record ComplaintSummaryResponse(
		Long id,
		String title,
		String status,
		Long categoryId,
		String address,
		Instant submittedAt) {

	static ComplaintSummaryResponse from(ComplaintSummary summary) {
		return new ComplaintSummaryResponse(summary.id(), summary.title(), summary.status().name(),
				summary.categoryId(), summary.address(), summary.submittedAt());
	}
}
