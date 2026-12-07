package com.ekolagja.eko_lagja.complaints.domain;

import java.time.Instant;
import java.util.Objects;

public record InternalNote(
		String text,
		Instant createdAt,
		Long authorId) {

	public static final int TEXT_MAX_LENGTH = 1000;

	public InternalNote {
		if (text == null || text.isBlank()) {
			throw new InvalidComplaintException("text", InvalidComplaintException.Reason.MISSING);
		}
		text = text.strip();
		if (text.length() > TEXT_MAX_LENGTH) {
			throw new InvalidComplaintException("text", InvalidComplaintException.Reason.TOO_LONG);
		}
		Objects.requireNonNull(createdAt, "createdAt");
		Objects.requireNonNull(authorId, "authorId");
	}
}
