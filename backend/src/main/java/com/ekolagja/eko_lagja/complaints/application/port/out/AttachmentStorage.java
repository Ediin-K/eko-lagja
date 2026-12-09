package com.ekolagja.eko_lagja.complaints.application.port.out;

import java.util.List;

import com.ekolagja.eko_lagja.complaints.application.port.in.PhotoFile;

public interface AttachmentStorage {

	Long storePhoto(Long complaintId, PhotoFile photo);

	PhotoFile openPhoto(Long complaintId, Long photoId);

	List<Long> photoIds(Long complaintId);

	void deletePhoto(Long complaintId, Long photoId);
}
