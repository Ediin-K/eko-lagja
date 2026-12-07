package com.ekolagja.eko_lagja.complaints.adapter.out.persistence;

import java.util.List;
import java.util.Objects;

import com.ekolagja.eko_lagja.complaints.domain.Complaint;
import com.ekolagja.eko_lagja.complaints.domain.InternalNote;
import com.ekolagja.eko_lagja.complaints.domain.OfficialResponse;
import com.ekolagja.eko_lagja.complaints.domain.StatusChange;

final class ComplaintMapper {

	private ComplaintMapper() {
	}

	static Complaint toDomain(ComplaintJpaEntity entity) {
		List<StatusChange> history = entity.getStatusChanges().stream()
				.map(ComplaintMapper::toDomain)
				.toList();
		List<InternalNote> notes = entity.getInternalNotes().stream()
				.map(ComplaintMapper::toDomain)
				.toList();
		OfficialResponse response = entity.getResponseText() == null
				? null
				: new OfficialResponse(entity.getResponseText(), entity.getRespondedAt());
		return Complaint.restore(entity.getId(), entity.getTitle(), entity.getDescription(),
				entity.getAddress(), entity.getLatitude(), entity.getLongitude(),
				entity.getSubmittedAt(), entity.getResidentId(), entity.getCategoryId(),
				entity.getNeighbourhoodId(), entity.getStatus(), history,
				entity.getAssignedOfficialId(), response, notes);
	}

	static ComplaintJpaEntity toNewEntity(Complaint complaint) {
		ComplaintJpaEntity entity = new ComplaintJpaEntity(complaint.getTitle(),
				complaint.getDescription(), complaint.getAddress(), complaint.getLatitude(),
				complaint.getLongitude(), complaint.getSubmittedAt(), complaint.getResidentId(),
				complaint.getCategoryId(), complaint.getNeighbourhoodId(), complaint.getStatus());
		complaint.getStatusChanges().forEach(change -> addStatusChange(entity, change));
		entity.setAssignedOfficialId(complaint.getAssignedOfficialId());
		setResponse(entity, complaint.getOfficialResponse());
		complaint.getInternalNotes().forEach(note -> addInternalNote(entity, note));
		return entity;
	}

	static void updateEntity(ComplaintJpaEntity entity, Complaint complaint) {
		List<StatusChange> history = complaint.getStatusChanges();
		int stored = entity.getStatusChanges().size();
		if (history.size() < stored) {
			throw new IllegalStateException("complaint " + complaint.getId()
					+ " has fewer status changes than the database");
		}
		List<InternalNote> notes = complaint.getInternalNotes();
		int storedNotes = entity.getInternalNotes().size();
		if (notes.size() < storedNotes) {
			throw new IllegalStateException("complaint " + complaint.getId()
					+ " has fewer internal notes than the database");
		}
		OfficialResponse response = complaint.getOfficialResponse();
		if (entity.getResponseText() != null && (response == null
				|| !Objects.equals(response.text(), entity.getResponseText())
				|| !Objects.equals(response.respondedAt(), entity.getRespondedAt()))) {
			throw new IllegalStateException("complaint " + complaint.getId()
					+ " would change its final response");
		}
		history.subList(stored, history.size()).forEach(change -> addStatusChange(entity, change));
		notes.subList(storedNotes, notes.size()).forEach(note -> addInternalNote(entity, note));
		entity.setStatus(complaint.getStatus());
		entity.setAssignedOfficialId(complaint.getAssignedOfficialId());
		setResponse(entity, response);
	}

	private static StatusChange toDomain(StatusChangeJpaEntity row) {
		return new StatusChange(row.getFromStatus(), row.getToStatus(), row.getChangedAt(), row.getNote());
	}

	private static InternalNote toDomain(InternalNoteJpaEntity row) {
		return new InternalNote(row.getText(), row.getCreatedAt(), row.getAuthorId());
	}

	private static void addStatusChange(ComplaintJpaEntity entity, StatusChange change) {
		entity.addStatusChange(change.fromStatus(), change.toStatus(), change.changedAt(), change.note());
	}

	private static void addInternalNote(ComplaintJpaEntity entity, InternalNote note) {
		entity.addInternalNote(note.text(), note.createdAt(), note.authorId());
	}

	private static void setResponse(ComplaintJpaEntity entity, OfficialResponse response) {
		if (response != null) {
			entity.setResponse(response.text(), response.respondedAt());
		}
	}
}
