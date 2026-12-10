package com.ekolagja.eko_lagja.help.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;

import org.junit.jupiter.api.Test;

class HelpResponseTest {

	private static final Instant NOW = Instant.parse("2026-12-09T10:01:00Z");

	@Test
	void offerRequiresAResidentMessageAndTimestamp() {
		assertThatThrownBy(() -> HelpResponse.offer(-1L, "I can help", NOW))
				.isInstanceOf(InvalidHelpPostException.class);
		assertThatThrownBy(() -> HelpResponse.offer(3L, null, NOW))
				.isInstanceOf(InvalidHelpPostException.class);
		assertThatThrownBy(() -> HelpResponse.offer(3L, "I can help", null))
				.isInstanceOf(InvalidHelpPostException.class);
	}

	@Test
	void acceptedAndDeclinedAreTerminalStates() {
		HelpResponse accepted = HelpResponse.offer(3L, "I can help", NOW);
		HelpResponse declined = HelpResponse.offer(4L, "So can I", NOW);

		accepted.accept();
		declined.decline();

		assertThatThrownBy(accepted::decline).isInstanceOf(ResponseNotOfferedException.class);
		assertThatThrownBy(declined::accept).isInstanceOf(ResponseNotOfferedException.class);
		assertThat(accepted.getStatus()).isEqualTo(HelpResponseStatus.ACCEPTED);
		assertThat(declined.getStatus()).isEqualTo(HelpResponseStatus.DECLINED);
	}
}
