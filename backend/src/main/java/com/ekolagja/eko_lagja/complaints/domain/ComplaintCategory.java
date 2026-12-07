package com.ekolagja.eko_lagja.complaints.domain;

import java.util.Objects;

import com.ekolagja.eko_lagja.complaints.domain.InvalidComplaintException.Reason;

public final class ComplaintCategory {

	public static final int NAME_MAX_LENGTH = 100;
	public static final int DESCRIPTION_MAX_LENGTH = 500;

	private final Long id;
	private String name;
	private String description;
	private Long departmentId;

	public ComplaintCategory(Long id, String name, String description, Long departmentId) {
		this.id = id;
		this.name = requiredText(name, "name", NAME_MAX_LENGTH);
		this.description = requiredText(description, "description", DESCRIPTION_MAX_LENGTH);
		this.departmentId = Objects.requireNonNull(departmentId, "departmentId");
	}

	public static ComplaintCategory create(String name, String description, Long departmentId) {
		return new ComplaintCategory(null, name, description, requiredDepartment(departmentId));
	}

	public void update(String name, String description, Long departmentId) {
		String newName = requiredText(name, "name", NAME_MAX_LENGTH);
		String newDescription = requiredText(description, "description", DESCRIPTION_MAX_LENGTH);
		this.departmentId = requiredDepartment(departmentId);
		this.name = newName;
		this.description = newDescription;
	}

	public Long id() {
		return id;
	}

	public String name() {
		return name;
	}

	public String description() {
		return description;
	}

	public Long departmentId() {
		return departmentId;
	}

	private static String requiredText(String text, String field, int maxLength) {
		if (text == null || text.isBlank()) {
			throw new InvalidComplaintException(field, Reason.MISSING);
		}
		String stripped = text.strip();
		if (stripped.length() > maxLength) {
			throw new InvalidComplaintException(field, Reason.TOO_LONG);
		}
		return stripped;
	}

	private static Long requiredDepartment(Long departmentId) {
		if (departmentId == null) {
			throw new InvalidComplaintException("departmentId", Reason.MISSING);
		}
		return departmentId;
	}
}
