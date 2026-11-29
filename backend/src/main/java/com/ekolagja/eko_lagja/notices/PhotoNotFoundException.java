package com.ekolagja.eko_lagja.notices;

public class PhotoNotFoundException extends RuntimeException {

	private final Long photoId;

	public PhotoNotFoundException(Long photoId) {
		super("Photo not found: " + photoId);
		this.photoId = photoId;
	}

	public Long getPhotoId() {
		return photoId;
	}
}
