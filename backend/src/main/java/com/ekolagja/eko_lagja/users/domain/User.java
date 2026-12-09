package com.ekolagja.eko_lagja.users.domain;

import java.util.Locale;
import java.util.regex.Pattern;

public class User {

	public static final int NAME_MIN_LENGTH = 2;
	public static final int NAME_MAX_LENGTH = 150;
	public static final int EMAIL_MAX_LENGTH = 255;

	private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

	private final Long id;
	private final String fullName;
	private final String email;
	private final UserRole role;
	private final Long neighbourhoodId;
	private final Long departmentId;
	private final String passwordHash;

	private User(Long id, String fullName, String email, UserRole role, Long neighbourhoodId, Long departmentId,
			String passwordHash) {
		this.id = id;
		this.fullName = fullName;
		this.email = email;
		this.role = role;
		this.neighbourhoodId = neighbourhoodId;
		this.departmentId = departmentId;
		this.passwordHash = passwordHash;
	}

	public static User registerResident(String fullName, String email, Long neighbourhoodId, String passwordHash) {
		String name = validName(fullName);
		String normalizedEmail = validEmail(email);
		if (neighbourhoodId == null) {
			throw new InvalidUserException("neighbourhoodId", InvalidUserException.Reason.MISSING);
		}
		return new User(null, name, normalizedEmail, UserRole.RESIDENT, neighbourhoodId, null, passwordHash);
	}

	public static User createOfficial(String fullName, String email, Long departmentId, String passwordHash) {
		String name = validName(fullName);
		String normalizedEmail = validEmail(email);
		if (departmentId == null) {
			throw new InvalidUserException("departmentId", InvalidUserException.Reason.MISSING);
		}
		return new User(null, name, normalizedEmail, UserRole.OFFICIAL, null, departmentId, passwordHash);
	}

	private static String validName(String fullName) {
		String name = requireText(fullName, "fullName");
		if (name.length() < NAME_MIN_LENGTH) {
			throw new InvalidUserException("fullName", InvalidUserException.Reason.TOO_SHORT);
		}
		if (name.length() > NAME_MAX_LENGTH) {
			throw new InvalidUserException("fullName", InvalidUserException.Reason.TOO_LONG);
		}
		return name;
	}

	private static String validEmail(String email) {
		String normalizedEmail = normalizeEmail(email);
		if (normalizedEmail == null || normalizedEmail.isEmpty()) {
			throw new InvalidUserException("email", InvalidUserException.Reason.MISSING);
		}
		if (normalizedEmail.length() > EMAIL_MAX_LENGTH) {
			throw new InvalidUserException("email", InvalidUserException.Reason.TOO_LONG);
		}
		if (!EMAIL.matcher(normalizedEmail).matches()) {
			throw new InvalidUserException("email", InvalidUserException.Reason.INVALID);
		}
		return normalizedEmail;
	}

	public static User restore(Long id, String fullName, String email, UserRole role, Long neighbourhoodId,
			Long departmentId, String passwordHash) {
		return new User(id, fullName, email, role, neighbourhoodId, departmentId, passwordHash);
	}

	public static String normalizeEmail(String email) {
		return email == null ? null : email.strip().toLowerCase(Locale.ROOT);
	}

	private static String requireText(String value, String field) {
		if (value == null || value.isBlank()) {
			throw new InvalidUserException(field, InvalidUserException.Reason.MISSING);
		}
		return value.strip();
	}

	public Long getId() {
		return id;
	}

	public String getFullName() {
		return fullName;
	}

	public String getEmail() {
		return email;
	}

	public UserRole getRole() {
		return role;
	}

	public Long getNeighbourhoodId() {
		return neighbourhoodId;
	}

	public Long getDepartmentId() {
		return departmentId;
	}

	public String getPasswordHash() {
		return passwordHash;
	}
}
