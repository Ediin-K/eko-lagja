package com.ekolagja.eko_lagja.complaints.application.port.in;

public class CategoryNotFoundException extends RuntimeException {

	public CategoryNotFoundException(Long categoryId) {
		super("category " + categoryId + " not found");
	}
}
