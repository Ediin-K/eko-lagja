package com.ekolagja.eko_lagja.complaints.adapter.out.persistence;

import java.util.List;

import com.ekolagja.eko_lagja.complaints.domain.Complaint;
import com.ekolagja.eko_lagja.complaints.domain.StatusChange;

final class ComplaintMapper {

	private ComplaintMapper() {
	}

	static Complaint toDomain(ComplaintJpaEntity entity) {
		List<StatusChange> history = entity.getStatusChanges().stream()
				.map(ComplaintMapper::toDomain)
				.toList();
		return Complaint.restore(entity.getId(), entity.getTitle(), entity.getDescription(),
				entity.getAddress(), entity.getLatitude(), entity.getLongitude(),
				entity.getSubmittedAt(), entity.getResidentId(), entity.getCategoryId(),
				entity.getNeighbourhoodId(), entity.getStatus(), history);
	}

	static ComplaintJpaEntity toNewEntity(Complaint complaint) {
		ComplaintJpaEntity entity = new ComplaintJpaEntity(complaint.getTitle(),
				complaint.getDescription(), complaint.getAddress(), complaint.getLatitude(),
				complaint.getLongitude(), complaint.getSubmittedAt(), complaint.getResidentId(),
				complaint.getCategoryId(), complaint.getNeighbourhoodId(), complaint.getStatus());
		complaint.getStatusChanges().forEach(change -> addStatusChange(entity, change));
		return entity;
	}

	static void updateEntity(ComplaintJpaEntity entity, Complaint complaint) {
		List<StatusChange> history = complaint.getStatusChanges();
		int stored = entity.getStatusChanges().size();
		if (history.size() < stored) {
			throw new IllegalStateException("complaint " + complaint.getId()
					+ " has fewer status changes than the database");
		}
		history.subList(stored, history.size()).forEach(change -> addStatusChange(entity, change));
		entity.setStatus(complaint.getStatus());
	}

	private static StatusChange toDomain(StatusChangeJpaEntity row) {
		return new StatusChange(row.getFromStatus(), row.getToStatus(), row.getChangedAt(), row.getNote());
	}

	private static void addStatusChange(ComplaintJpaEntity entity, StatusChange change) {
		entity.addStatusChange(change.fromStatus(), change.toStatus(), change.changedAt(), change.note());
	}
}
