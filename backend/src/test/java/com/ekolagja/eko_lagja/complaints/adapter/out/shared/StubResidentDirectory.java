package com.ekolagja.eko_lagja.complaints.adapter.out.shared;

import java.util.List;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.complaints.application.port.out.ResidentDirectory;

@Component("complaintsStubResidentDirectory")
@Primary
class StubResidentDirectory implements ResidentDirectory {

	private static final List<String> NAMES = List.of(
			"Arta Krasniqi",
			"Driton Berisha",
			"Vjosa Gashi",
			"Blerim Hoxha",
			"Teuta Morina");

	@Override
	public String nameOf(Long residentId) {
		if (residentId == null || residentId <= 0) {
			return null;
		}
		return NAMES.get((int) ((residentId - 1) % NAMES.size()));
	}
}
