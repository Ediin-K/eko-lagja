package com.ekolagja.eko_lagja.help.adapter.out.persistence;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import com.ekolagja.eko_lagja.help.domain.HelpResponse;
import com.ekolagja.eko_lagja.help.domain.HelpResponseStatus;

@Entity
@Table(name = "help_responses", uniqueConstraints = @UniqueConstraint(name = "uk_help_responses_post_responder",
		columnNames = {"help_post_id", "responder_id"}))
class HelpResponseJpaEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "help_post_id", nullable = false, updatable = false,
			foreignKey = @ForeignKey(name = "fk_help_responses_post"))
	private HelpPostJpaEntity helpPost;

	@Column(name = "responder_id", nullable = false, updatable = false)
	private Long responderId;

	@Column(nullable = false, updatable = false, columnDefinition = "text")
	private String message;

	@Column(name = "responded_at", nullable = false, updatable = false)
	private Instant respondedAt;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 16)
	private HelpResponseStatus status;

	protected HelpResponseJpaEntity() {
	}

	HelpResponseJpaEntity(HelpPostJpaEntity helpPost, HelpResponse response) {
		this.helpPost = helpPost;
		this.responderId = response.getResponderId();
		this.message = response.getMessage();
		this.respondedAt = response.getRespondedAt();
		this.status = response.getStatus();
	}

	void setStatus(HelpResponseStatus status) {
		this.status = status;
	}

	Long getId() {
		return id;
	}

	Long getResponderId() {
		return responderId;
	}

	String getMessage() {
		return message;
	}

	Instant getRespondedAt() {
		return respondedAt;
	}

	HelpResponseStatus getStatus() {
		return status;
	}
}
