package com.ekolagja.eko_lagja.notices.application.port.in;

import java.util.List;

public interface ListComplaintPhotosUseCase {

	List<Long> complaintPhotoIds(Long complaintId);
}
