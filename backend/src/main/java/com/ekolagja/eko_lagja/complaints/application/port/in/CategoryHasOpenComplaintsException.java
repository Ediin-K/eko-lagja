package com.ekolagja.eko_lagja.complaints.application.port.in;

public class CategoryHasOpenComplaintsException extends RuntimeException {

	public CategoryHasOpenComplaintsException(Long categoryId) {
		super("category " + categoryId + " has open complaints, so its department cannot change");
	}
}
