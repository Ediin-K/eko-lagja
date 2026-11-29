package com.ekolagja.eko_lagja.complaints.adapter.out.persistence;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import com.ekolagja.eko_lagja.complaints.domain.Complaint;
import com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus;

@Entity
@Table(name = "complaints")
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

	@Column(name = "neighbourhood_id", nullable = false)
	private Long neighbourhoodId;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 20)
	private ComplaintStatus status;

	@OneToMany(mappedBy = "complaint", cascade = CascadeType.ALL)
	@OrderBy("id")
	private List<StatusChangeJpaEntity> statusChanges = new ArrayList<>();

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

	ComplaintStatus getStatus() {
		return status;
	}

	void setStatus(ComplaintStatus status) {
		this.status = status;
	}

	List<StatusChangeJpaEntity> getStatusChanges() {
		return List.copyOf(statusChanges);
	}
}
