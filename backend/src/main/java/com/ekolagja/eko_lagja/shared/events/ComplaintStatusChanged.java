package com.ekolagja.eko_lagja.shared.events;

import java.time.Instant;

public record ComplaintStatusChanged(
		Long complaintId,
		Long residentId,
		String fromStatus,
		String toStatus,
		Instant changedAt) {
}
