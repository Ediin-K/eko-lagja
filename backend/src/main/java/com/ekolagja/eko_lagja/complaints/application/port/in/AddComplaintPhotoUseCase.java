package com.ekolagja.eko_lagja.complaints.application.port.in;

public interface AddComplaintPhotoUseCase {

	int MAX_PHOTOS = 5;

	Long addPhoto(Long complaintId, PhotoFile photo);
}
