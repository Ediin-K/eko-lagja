package com.ekolagja.eko_lagja.complaints.application.port.in;

import java.time.Instant;

import com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus;

public record ComplaintSummary(
		Long id,
		String title,
		ComplaintStatus status,
		Long categoryId,
		String address,
		Instant submittedAt) {
}
