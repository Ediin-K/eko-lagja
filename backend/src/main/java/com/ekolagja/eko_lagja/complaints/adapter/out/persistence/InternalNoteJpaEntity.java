package com.ekolagja.eko_lagja.complaints.adapter.out.persistence;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import com.ekolagja.eko_lagja.complaints.domain.InternalNote;

@Entity
@Table(name = "complaint_internal_notes",
		indexes = @Index(name = "idx_complaint_internal_notes_complaint_id", columnList = "complaint_id"))
class InternalNoteJpaEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "complaint_id", nullable = false)
	private ComplaintJpaEntity complaint;

	@Column(name = "text", nullable = false, length = InternalNote.TEXT_MAX_LENGTH)
	private String text;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Column(name = "author_id", nullable = false)
	private Long authorId;

	protected InternalNoteJpaEntity() {
	}

	InternalNoteJpaEntity(ComplaintJpaEntity complaint, String text, Instant createdAt, Long authorId) {
		this.complaint = complaint;
		this.text = text;
		this.createdAt = createdAt;
		this.authorId = authorId;
	}

	Long getId() {
		return id;
	}

	ComplaintJpaEntity getComplaint() {
		return complaint;
	}

	String getText() {
		return text;
	}

	Instant getCreatedAt() {
		return createdAt;
	}

	Long getAuthorId() {
		return authorId;
	}
}
