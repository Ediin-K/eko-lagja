package com.ekolagja.eko_lagja.help.domain;

import static com.ekolagja.eko_lagja.help.domain.InvalidHelpPostException.requireId;
import static com.ekolagja.eko_lagja.help.domain.InvalidHelpPostException.requireText;
import static com.ekolagja.eko_lagja.help.domain.InvalidHelpPostException.requireValue;

import java.time.Instant;

public final class HelpResponse {

	private final Long id;
	private final Long responderId;
	private final String message;
	private final Instant respondedAt;
	private HelpResponseStatus status;

	private HelpResponse(Long id, Long responderId, String message, Instant respondedAt,
			HelpResponseStatus status) {
		this.id = id;
		this.responderId = requireId(responderId, "responderId");
		this.message = requireText(message, "message");
		this.respondedAt = requireValue(respondedAt, "respondedAt");
		this.status = requireValue(status, "status");
	}

	public static HelpResponse offer(Long responderId, String message, Instant now) {
		return new HelpResponse(null, responderId, message, now, HelpResponseStatus.OFFERED);
	}

	public static HelpResponse restore(Long id, Long responderId, String message, Instant respondedAt,
			HelpResponseStatus status) {
		return new HelpResponse(requireId(id, "id"), responderId, message, respondedAt, status);
	}

	void accept() {
		requireOffered();
		status = HelpResponseStatus.ACCEPTED;
	}

	void decline() {
		requireOffered();
		status = HelpResponseStatus.DECLINED;
	}

	public boolean isOffered() {
		return status == HelpResponseStatus.OFFERED;
	}

	public Long getId() {
		return id;
	}

	public Long getResponderId() {
		return responderId;
	}

	public String getMessage() {
		return message;
	}

	public Instant getRespondedAt() {
		return respondedAt;
	}

	public HelpResponseStatus getStatus() {
		return status;
	}

	private void requireOffered() {
		if (!isOffered()) {
			throw new ResponseNotOfferedException("The response is no longer offered");
		}
	}
}
