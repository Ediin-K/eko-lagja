package com.ekolagja.eko_lagja.notices;

import java.util.List;

public interface NoticesApi {

	Long storeComplaintPhoto(Long complaintId, AttachmentFile photo);

	AttachmentFile openComplaintPhoto(Long complaintId, Long photoId);

	List<Long> complaintPhotoIds(Long complaintId);
}
