package com.ekolagja.eko_lagja.complaints.application.port.in;

import java.util.List;

public interface ViewComplaintPhotosUseCase {

	List<Long> listPhotos(Long complaintId);

	PhotoFile openPhoto(Long complaintId, Long photoId);
}
