package com.ekolagja.eko_lagja.help.application.port.in;

import java.time.Instant;
import java.util.List;

import com.ekolagja.eko_lagja.help.domain.HelpPostStatus;
import com.ekolagja.eko_lagja.help.domain.HelpPostType;
import com.ekolagja.eko_lagja.help.domain.HelpResponseStatus;

public record HelpPostView(Long id, HelpPostType type, String title, String description, String category,
		HelpPostStatus status, Instant publishedAt, List<ResponseView> responses, boolean ownPost) {

	public HelpPostView {
		responses = List.copyOf(responses);
	}

	public record ResponseView(Long id, String responderName, String message, Instant respondedAt, HelpResponseStatus status) {
	}
}
