package com.ekolagja.eko_lagja.help.application.port.in;

import java.time.Instant;

import com.ekolagja.eko_lagja.help.domain.HelpPostStatus;
import com.ekolagja.eko_lagja.help.domain.HelpPostType;

public record HelpPostSummary(Long id, HelpPostType type, String title, HelpPostStatus status, Instant publishedAt,
		int responseCount) {
}
