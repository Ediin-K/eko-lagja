package com.ekolagja.eko_lagja.complaints.application.port.in;

public class PhotoNotFoundException extends RuntimeException {

	public PhotoNotFoundException(Long photoId) {
		super("photo " + photoId + " not found");
	}
}
