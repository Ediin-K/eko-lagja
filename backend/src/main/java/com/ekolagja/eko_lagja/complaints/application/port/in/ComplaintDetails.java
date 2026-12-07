package com.ekolagja.eko_lagja.complaints.application.port.in;

import java.time.Instant;
import java.util.List;

import com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus;
import com.ekolagja.eko_lagja.complaints.domain.OfficialResponse;
import com.ekolagja.eko_lagja.complaints.domain.StatusChange;

public record ComplaintDetails(
		Long id,
		String title,
		String description,
		ComplaintStatus status,
		Long categoryId,
		Long neighbourhoodId,
		String address,
		Double latitude,
		Double longitude,
		Instant submittedAt,
		List<StatusChange> statusChanges,
		Official assignedOfficial,
		OfficialResponse officialResponse,
		StaffDetails staff) {

	public ComplaintDetails {
		statusChanges = List.copyOf(statusChanges);
	}

	public record Official(Long id, String name) {
	}

	public record InternalNoteDetails(String text, Instant createdAt, Official author) {
	}

	public record StaffDetails(
			String residentName,
			List<InternalNoteDetails> internalNotes,
			List<Official> assignableOfficials) {

		public StaffDetails {
			internalNotes = List.copyOf(internalNotes);
			assignableOfficials = List.copyOf(assignableOfficials);
		}
	}
}
