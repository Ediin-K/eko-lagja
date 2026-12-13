package com.ekolagja.eko_lagja.help.domain;

public class InvalidHelpPostException extends IllegalArgumentException {

	private final String field;

	public InvalidHelpPostException(String field) {
		super("Invalid " + field);
		this.field = field;
	}

	public String getField() {
		return field;
	}

	static Long requireId(Long value, String field) {
		if (value == null || value <= 0) {
			throw new InvalidHelpPostException(field);
		}
		return value;
	}

	static String requireText(String value, String field) {
		if (value == null || value.isBlank()) {
			throw new InvalidHelpPostException(field);
		}
		return value;
	}

	static <T> T requireValue(T value, String field) {
		if (value == null) {
			throw new InvalidHelpPostException(field);
		}
		return value;
	}
}
