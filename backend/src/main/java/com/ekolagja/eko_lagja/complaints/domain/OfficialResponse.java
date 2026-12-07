package com.ekolagja.eko_lagja.complaints.domain;

import java.time.Instant;
import java.util.Objects;

public record OfficialResponse(
		String text,
		Instant respondedAt) {

	public static final int TEXT_MAX_LENGTH = 4000;

	public OfficialResponse {
		if (text == null || text.isBlank()) {
			throw new InvalidComplaintException("text", InvalidComplaintException.Reason.MISSING);
		}
		text = text.strip();
		if (text.length() > TEXT_MAX_LENGTH) {
			throw new InvalidComplaintException("text", InvalidComplaintException.Reason.TOO_LONG);
		}
		Objects.requireNonNull(respondedAt, "respondedAt");
	}
}
