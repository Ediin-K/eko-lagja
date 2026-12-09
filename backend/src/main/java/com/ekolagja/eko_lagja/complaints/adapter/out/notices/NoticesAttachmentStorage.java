package com.ekolagja.eko_lagja.complaints.adapter.out.notices;

import java.util.List;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.complaints.application.port.in.NotAllowedException;
import com.ekolagja.eko_lagja.complaints.application.port.in.PhotoFile;
import com.ekolagja.eko_lagja.complaints.application.port.in.PhotoNotFoundException;
import com.ekolagja.eko_lagja.complaints.application.port.in.PhotoRejectedException;
import com.ekolagja.eko_lagja.complaints.application.port.out.AttachmentStorage;
import com.ekolagja.eko_lagja.notices.AttachmentFile;
import com.ekolagja.eko_lagja.notices.FileRejectedException;
import com.ekolagja.eko_lagja.notices.NoticesApi;
import com.ekolagja.eko_lagja.notices.PhotoAccessDeniedException;

@Component
class NoticesAttachmentStorage implements AttachmentStorage {

	private final NoticesApi notices;

	NoticesAttachmentStorage(NoticesApi notices) {
		this.notices = notices;
	}

	@Override
	public Long storePhoto(Long complaintId, PhotoFile photo) {
		try {
			return notices.storeComplaintPhoto(complaintId,
					new AttachmentFile(photo.fileName(), photo.contentType(), photo.content()));
		} catch (FileRejectedException e) {
			throw new PhotoRejectedException(e.getReason());
		} catch (PhotoAccessDeniedException e) {
			throw new NotAllowedException(e.getMessage());
		}
	}

	@Override
	public PhotoFile openPhoto(Long complaintId, Long photoId) {
		try {
			AttachmentFile file = notices.openComplaintPhoto(complaintId, photoId);
			return new PhotoFile(file.fileName(), file.contentType(), file.content());
		} catch (com.ekolagja.eko_lagja.notices.PhotoNotFoundException e) {
			throw new PhotoNotFoundException(photoId);
		} catch (PhotoAccessDeniedException e) {
			throw new NotAllowedException(e.getMessage());
		}
	}

	@Override
	public void deletePhoto(Long complaintId, Long photoId) {
		try {
			notices.deleteComplaintPhoto(complaintId, photoId);
		} catch (com.ekolagja.eko_lagja.notices.PhotoNotFoundException e) {
			throw new PhotoNotFoundException(photoId);
		} catch (PhotoAccessDeniedException e) {
			throw new NotAllowedException(e.getMessage());
		}
	}

	@Override
	public List<Long> photoIds(Long complaintId) {
		try {
			return notices.complaintPhotoIds(complaintId);
		} catch (PhotoAccessDeniedException e) {
			throw new NotAllowedException(e.getMessage());
		}
	}
}
