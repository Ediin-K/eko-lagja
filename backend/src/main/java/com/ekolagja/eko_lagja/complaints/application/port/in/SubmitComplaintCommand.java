package com.ekolagja.eko_lagja.complaints.application.port.in;

public record SubmitComplaintCommand(
		String title,
		String description,
		String address,
		Double latitude,
		Double longitude,
		Long categoryId,
		Long neighbourhoodId) {
}
