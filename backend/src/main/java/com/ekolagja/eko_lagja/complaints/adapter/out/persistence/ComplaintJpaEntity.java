package com.ekolagja.eko_lagja.complaints.adapter.out.persistence;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import com.ekolagja.eko_lagja.complaints.domain.Complaint;
import com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus;
import com.ekolagja.eko_lagja.complaints.domain.OfficialResponse;

@Entity
@Table(name = "complaints", indexes = {
		@Index(name = "idx_complaints_resident_id", columnList = "resident_id"),
		@Index(name = "idx_complaints_category_id", columnList = "category_id") })
class ComplaintJpaEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "title", nullable = false, length = Complaint.TITLE_MAX_LENGTH)
	private String title;

	@Column(name = "description", nullable = false, length = Complaint.DESCRIPTION_MAX_LENGTH)
	private String description;

	@Column(name = "address", nullable = false, length = Complaint.ADDRESS_MAX_LENGTH)
	private String address;

	@Column(name = "latitude")
	private Double latitude;

	@Column(name = "longitude")
	private Double longitude;

	@Column(name = "submitted_at", nullable = false)
	private Instant submittedAt;

	@Column(name = "resident_id", nullable = false)
	private Long residentId;

	@Column(name = "category_id", nullable = false)
	private Long categoryId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "category_id", insertable = false, updatable = false,
			foreignKey = @ForeignKey(name = "fk_complaints_category"))
	private ComplaintCategoryJpaEntity category;

	@Column(name = "neighbourhood_id", nullable = false)
	private Long neighbourhoodId;

	@Column(name = "assigned_official_id")
	private Long assignedOfficialId;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 20)
	private ComplaintStatus status;

	@Column(name = "response_text", length = OfficialResponse.TEXT_MAX_LENGTH)
	private String responseText;

	@Column(name = "responded_at")
	private Instant respondedAt;

	@Version
	@Column(name = "version", nullable = false)
	private Long version;

	@OneToMany(mappedBy = "complaint", cascade = CascadeType.ALL)
	@OrderBy("id")
	private List<StatusChangeJpaEntity> statusChanges = new ArrayList<>();

	@OneToMany(mappedBy = "complaint", cascade = CascadeType.ALL)
	@OrderBy("id")
	@Fetch(FetchMode.SUBSELECT)
	private List<InternalNoteJpaEntity> internalNotes = new ArrayList<>();

	protected ComplaintJpaEntity() {
	}

	ComplaintJpaEntity(String title, String description, String address,
			Double latitude, Double longitude, Instant submittedAt,
			Long residentId, Long categoryId, Long neighbourhoodId,
			ComplaintStatus status) {
		this.title = title;
		this.description = description;
		this.address = address;
		this.latitude = latitude;
		this.longitude = longitude;
		this.submittedAt = submittedAt;
		this.residentId = residentId;
		this.categoryId = categoryId;
		this.neighbourhoodId = neighbourhoodId;
		this.status = status;
	}

	void addStatusChange(ComplaintStatus fromStatus, ComplaintStatus toStatus,
			Instant changedAt, String note) {
		statusChanges.add(new StatusChangeJpaEntity(this, fromStatus, toStatus, changedAt, note));
	}

	void addInternalNote(String text, Instant createdAt, Long authorId) {
		internalNotes.add(new InternalNoteJpaEntity(this, text, createdAt, authorId));
	}

	Long getId() {
		return id;
	}

	String getTitle() {
		return title;
	}

	String getDescription() {
		return description;
	}

	String getAddress() {
		return address;
	}

	Double getLatitude() {
		return latitude;
	}

	Double getLongitude() {
		return longitude;
	}

	Instant getSubmittedAt() {
		return submittedAt;
	}

	Long getResidentId() {
		return residentId;
	}

	Long getCategoryId() {
		return categoryId;
	}

	Long getNeighbourhoodId() {
		return neighbourhoodId;
	}

	Long getAssignedOfficialId() {
		return assignedOfficialId;
	}

	void setAssignedOfficialId(Long assignedOfficialId) {
		this.assignedOfficialId = assignedOfficialId;
	}

	ComplaintStatus getStatus() {
		return status;
	}

	void setStatus(ComplaintStatus status) {
		this.status = status;
	}

	List<StatusChangeJpaEntity> getStatusChanges() {
		return List.copyOf(statusChanges);
	}

	String getResponseText() {
		return responseText;
	}

	Instant getRespondedAt() {
		return respondedAt;
	}

	void setResponse(String responseText, Instant respondedAt) {
		this.responseText = responseText;
		this.respondedAt = respondedAt;
	}

	List<InternalNoteJpaEntity> getInternalNotes() {
		return List.copyOf(internalNotes);
	}
}
