package com.ekolagja.eko_lagja.notices;

import java.util.List;

public interface NoticesApi {

	void checkComplaintPhoto(AttachmentFile photo);

	Long storeComplaintPhoto(Long complaintId, AttachmentFile photo);

	AttachmentFile openComplaintPhoto(Long complaintId, Long photoId);

	List<Long> complaintPhotoIds(Long complaintId);

	void deleteComplaintPhoto(Long complaintId, Long photoId);
}
