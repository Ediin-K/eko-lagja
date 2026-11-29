package com.ekolagja.eko_lagja.complaints.adapter.in.web;

import com.ekolagja.eko_lagja.complaints.application.port.in.SubmitComplaintCommand;

record SubmitComplaintRequest(
		String title,
		String description,
		String address,
		Double latitude,
		Double longitude,
		Long categoryId,
		Long neighbourhoodId) {

	SubmitComplaintCommand toCommand() {
		return new SubmitComplaintCommand(title, description, address, latitude, longitude,
				categoryId, neighbourhoodId);
	}
}
