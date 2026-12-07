package com.ekolagja.eko_lagja.complaints.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Complaint {

	public static final int TITLE_MAX_LENGTH = 200;
	public static final int DESCRIPTION_MAX_LENGTH = 4000;
	public static final int ADDRESS_MAX_LENGTH = 255;

	private final Long id;
	private final String title;
	private final String description;
	private final String address;
	private final Double latitude;
	private final Double longitude;
	private final Instant submittedAt;
	private final Long residentId;
	private final Long categoryId;
	private final Long neighbourhoodId;
	private Long assignedOfficialId;
	private ComplaintStatus status;
	private final List<StatusChange> statusChanges;
	private OfficialResponse officialResponse;
	private final List<InternalNote> internalNotes;

	private Complaint(Long id, String title, String description, String address,
			Double latitude, Double longitude, Instant submittedAt,
			Long residentId, Long categoryId, Long neighbourhoodId,
			ComplaintStatus status, List<StatusChange> statusChanges,
			Long assignedOfficialId, OfficialResponse officialResponse, List<InternalNote> internalNotes) {
		this.id = id;
		this.title = requireText(title, "title", TITLE_MAX_LENGTH);
		this.description = requireText(description, "description", DESCRIPTION_MAX_LENGTH);
		this.address = requireText(address, "address", ADDRESS_MAX_LENGTH);
		requireValidPin(latitude, longitude);
		this.latitude = latitude;
		this.longitude = longitude;
		this.submittedAt = Objects.requireNonNull(submittedAt, "submittedAt");
		this.residentId = Objects.requireNonNull(residentId, "residentId");
		this.categoryId = Objects.requireNonNull(categoryId, "categoryId");
		this.neighbourhoodId = Objects.requireNonNull(neighbourhoodId, "neighbourhoodId");
		this.status = Objects.requireNonNull(status, "status");
		this.statusChanges = new ArrayList<>(statusChanges);
		this.assignedOfficialId = assignedOfficialId;
		this.officialResponse = officialResponse;
		this.internalNotes = new ArrayList<>(internalNotes);
		this.internalNotes.forEach(note -> Objects.requireNonNull(note, "internalNote"));
	}

	public static Complaint submit(String title, String description, String address,
			Double latitude, Double longitude, Long residentId, Long categoryId,
			Long neighbourhoodId, Instant submittedAt) {
		return new Complaint(null, title, description, address, latitude, longitude,
				submittedAt, residentId, categoryId, neighbourhoodId,
				ComplaintStatus.RECEIVED, List.of(), null, null, List.of());
	}

	public static Complaint restore(Long id, String title, String description, String address,
			Double latitude, Double longitude, Instant submittedAt,
			Long residentId, Long categoryId, Long neighbourhoodId,
			ComplaintStatus status, List<StatusChange> statusChanges,
			Long assignedOfficialId, OfficialResponse officialResponse, List<InternalNote> internalNotes) {
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(status, "status");
		Objects.requireNonNull(statusChanges, "statusChanges");
		Objects.requireNonNull(internalNotes, "internalNotes");
		requireHistoryLeadsTo(status, statusChanges);
		return new Complaint(id, title, description, address, latitude, longitude,
				submittedAt, residentId, categoryId, neighbourhoodId,
				status, statusChanges, assignedOfficialId, officialResponse, internalNotes);
	}

	public void assignTo(Long officialId) {
		if (officialId == null) {
			throw new InvalidComplaintException("officialId", InvalidComplaintException.Reason.MISSING);
		}
		assignedOfficialId = officialId;
	}

	public void unassign() {
		assignedOfficialId = null;
	}

	public StatusChange changeStatus(ComplaintStatus newStatus, String note, Instant changedAt) {
		Objects.requireNonNull(newStatus, "newStatus");
		if (!status.canChangeTo(newStatus)) {
			throw new StatusChangeNotAllowedException(status, newStatus);
		}
		StatusChange change = new StatusChange(status, newStatus, changedAt, note);
		boolean reopening = status.isClosed();
		if (reopening && change.note() == null) {
			throw new ReopenNoteRequiredException(status);
		}
		statusChanges.add(change);
		status = newStatus;
		return change;
	}

	public OfficialResponse respond(String text, Instant respondedAt) {
		if (!status.isClosed()) {
			throw new ResponseNotAllowedException(status, ResponseNotAllowedException.Reason.NOT_CLOSED);
		}
		if (officialResponse != null) {
			throw new ResponseNotAllowedException(status, ResponseNotAllowedException.Reason.ALREADY_RESPONDED);
		}
		officialResponse = new OfficialResponse(text, respondedAt);
		return officialResponse;
	}

	public InternalNote addInternalNote(String text, Long authorId, Instant createdAt) {
		InternalNote note = new InternalNote(text, createdAt, authorId);
		internalNotes.add(note);
		return note;
	}

	public Long getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public String getDescription() {
		return description;
	}

	public String getAddress() {
		return address;
	}

	public Double getLatitude() {
		return latitude;
	}

	public Double getLongitude() {
		return longitude;
	}

	public Instant getSubmittedAt() {
		return submittedAt;
	}

	public Long getResidentId() {
		return residentId;
	}

	public Long getCategoryId() {
		return categoryId;
	}

	public Long getNeighbourhoodId() {
		return neighbourhoodId;
	}

	public Long getAssignedOfficialId() {
		return assignedOfficialId;
	}

	public ComplaintStatus getStatus() {
		return status;
	}

	public List<StatusChange> getStatusChanges() {
		return List.copyOf(statusChanges);
	}

	public OfficialResponse getOfficialResponse() {
		return officialResponse;
	}

	public List<InternalNote> getInternalNotes() {
		return List.copyOf(internalNotes);
	}

	private static String requireText(String value, String name, int maxLength) {
		if (value == null || value.isBlank()) {
			throw new InvalidComplaintException(name, InvalidComplaintException.Reason.MISSING);
		}
		if (value.length() > maxLength) {
			throw new InvalidComplaintException(name, InvalidComplaintException.Reason.TOO_LONG);
		}
		return value;
	}

	private static void requireHistoryLeadsTo(ComplaintStatus status, List<StatusChange> statusChanges) {
		ComplaintStatus current = ComplaintStatus.RECEIVED;
		for (StatusChange change : statusChanges) {
			Objects.requireNonNull(change, "statusChange");
			if (change.fromStatus() != current) {
				throw new IllegalArgumentException("status history does not continue from " + current);
			}
			current = change.toStatus();
		}
		if (current != status) {
			throw new IllegalArgumentException("status " + status + " does not match the history");
		}
	}

	private static void requireValidPin(Double latitude, Double longitude) {
		if (latitude == null && longitude == null) {
			return;
		}
		if (latitude == null || longitude == null
				|| !(latitude >= -90 && latitude <= 90) || !(longitude >= -180 && longitude <= 180)) {
			throw new InvalidComplaintException("location", InvalidComplaintException.Reason.INVALID);
		}
	}
}
