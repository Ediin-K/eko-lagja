package com.ekolagja.eko_lagja.complaints.application.port.in;

public interface RemoveComplaintPhotoUseCase {

	void removePhoto(Long complaintId, Long photoId);
}
