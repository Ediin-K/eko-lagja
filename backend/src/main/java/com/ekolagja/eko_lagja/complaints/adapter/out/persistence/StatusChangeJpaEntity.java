package com.ekolagja.eko_lagja.complaints.adapter.out.persistence;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus;
import com.ekolagja.eko_lagja.complaints.domain.StatusChange;

@Entity
@Table(name = "complaint_status_changes",
		indexes = @Index(name = "idx_complaint_status_changes_complaint_id", columnList = "complaint_id"))
class StatusChangeJpaEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "complaint_id", nullable = false)
	private ComplaintJpaEntity complaint;

	@Enumerated(EnumType.STRING)
	@Column(name = "from_status", nullable = false, length = 20)
	private ComplaintStatus fromStatus;

	@Enumerated(EnumType.STRING)
	@Column(name = "to_status", nullable = false, length = 20)
	private ComplaintStatus toStatus;

	@Column(name = "changed_at", nullable = false)
	private Instant changedAt;

	@Column(name = "note", length = StatusChange.NOTE_MAX_LENGTH)
	private String note;

	protected StatusChangeJpaEntity() {
	}

	StatusChangeJpaEntity(ComplaintJpaEntity complaint, ComplaintStatus fromStatus,
			ComplaintStatus toStatus, Instant changedAt, String note) {
		this.complaint = complaint;
		this.fromStatus = fromStatus;
		this.toStatus = toStatus;
		this.changedAt = changedAt;
		this.note = note;
	}

	Long getId() {
		return id;
	}

	ComplaintJpaEntity getComplaint() {
		return complaint;
	}

	ComplaintStatus getFromStatus() {
		return fromStatus;
	}

	ComplaintStatus getToStatus() {
		return toStatus;
	}

	Instant getChangedAt() {
		return changedAt;
	}

	String getNote() {
		return note;
	}
}
