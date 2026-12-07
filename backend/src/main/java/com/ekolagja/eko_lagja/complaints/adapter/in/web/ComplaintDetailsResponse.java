package com.ekolagja.eko_lagja.complaints.adapter.in.web;

import java.time.Instant;
import java.util.List;

import com.ekolagja.eko_lagja.complaints.application.port.in.ComplaintDetails;
import com.ekolagja.eko_lagja.complaints.application.port.in.ComplaintDetails.InternalNoteDetails;
import com.ekolagja.eko_lagja.complaints.application.port.in.ComplaintDetails.Official;
import com.ekolagja.eko_lagja.complaints.application.port.in.ComplaintDetails.StaffDetails;
import com.ekolagja.eko_lagja.complaints.domain.OfficialResponse;
import com.ekolagja.eko_lagja.complaints.domain.StatusChange;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
record ComplaintDetailsResponse(
		Long id,
		String title,
		String description,
		String status,
		Long categoryId,
		Long neighbourhoodId,
		String address,
		Double latitude,
		Double longitude,
		Instant submittedAt,
		List<StatusChangeResponse> statusChanges,
		StaffMemberResponse assignedOfficial,
		FinalResponse officialResponse,
		StaffResponse staff) {

	static ComplaintDetailsResponse from(ComplaintDetails details) {
		return new ComplaintDetailsResponse(details.id(), details.title(), details.description(),
				details.status().name(), details.categoryId(), details.neighbourhoodId(), details.address(),
				details.latitude(), details.longitude(), details.submittedAt(),
				details.statusChanges().stream().map(StatusChangeResponse::from).toList(),
				StaffMemberResponse.from(details.assignedOfficial()),
				FinalResponse.from(details.officialResponse()),
				StaffResponse.from(details.staff()));
	}

	@JsonInclude(JsonInclude.Include.NON_NULL)
	record StatusChangeResponse(String fromStatus, String toStatus, Instant changedAt, String note) {

		static StatusChangeResponse from(StatusChange change) {
			return new StatusChangeResponse(change.fromStatus().name(), change.toStatus().name(),
					change.changedAt(), change.note());
		}
	}

	@JsonInclude(JsonInclude.Include.NON_NULL)
	record StaffMemberResponse(Long id, String name) {

		static StaffMemberResponse from(Official official) {
			return official == null ? null : new StaffMemberResponse(official.id(), official.name());
		}
	}

	record FinalResponse(String text, Instant respondedAt) {

		static FinalResponse from(OfficialResponse response) {
			return response == null ? null : new FinalResponse(response.text(), response.respondedAt());
		}
	}

	@JsonInclude(JsonInclude.Include.NON_NULL)
	record InternalNoteResponse(String text, Instant createdAt, StaffMemberResponse author) {

		static InternalNoteResponse from(InternalNoteDetails note) {
			return new InternalNoteResponse(note.text(), note.createdAt(), StaffMemberResponse.from(note.author()));
		}
	}

	@JsonInclude(JsonInclude.Include.NON_NULL)
	record StaffResponse(
			String residentName,
			List<InternalNoteResponse> internalNotes,
			List<StaffMemberResponse> assignableOfficials) {

		static StaffResponse from(StaffDetails staff) {
			if (staff == null) {
				return null;
			}
			return new StaffResponse(staff.residentName(),
					staff.internalNotes().stream().map(InternalNoteResponse::from).toList(),
					staff.assignableOfficials().stream().map(StaffMemberResponse::from).toList());
		}
	}
}
