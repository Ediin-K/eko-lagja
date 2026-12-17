package com.ekolagja.eko_lagja.complaints.adapter.out.shared;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class StubResidentDirectoryTest {

	private final StubResidentDirectory residents = new StubResidentDirectory();

	@Test
	void everyPositiveResidentIdHasASampleName() {
		assertThat(residents.nameOf(1L)).isEqualTo("Arta Krasniqi");
		assertThat(residents.nameOf(21L)).isNotBlank();
		assertThat(residents.nameOf(0L)).isNull();
		assertThat(residents.nameOf(null)).isNull();
	}
}
