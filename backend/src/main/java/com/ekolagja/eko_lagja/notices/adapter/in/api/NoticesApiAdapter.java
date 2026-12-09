package com.ekolagja.eko_lagja.notices.adapter.in.api;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.notices.AttachmentFile;
import com.ekolagja.eko_lagja.notices.FileRejectedException;
import com.ekolagja.eko_lagja.notices.NoticesApi;
import com.ekolagja.eko_lagja.notices.PhotoAccessDeniedException;
import com.ekolagja.eko_lagja.notices.PhotoNotFoundException;
import com.ekolagja.eko_lagja.notices.application.port.in.AttachmentNotFoundException;
import com.ekolagja.eko_lagja.notices.application.port.in.CheckAttachmentUseCase;
import com.ekolagja.eko_lagja.notices.application.port.in.FileContent;
import com.ekolagja.eko_lagja.notices.application.port.in.FileUpload;
import com.ekolagja.eko_lagja.notices.application.port.in.ListComplaintPhotosUseCase;
import com.ekolagja.eko_lagja.notices.application.port.in.NotAllowedException;
import com.ekolagja.eko_lagja.notices.application.port.in.OpenAttachmentUseCase;
import com.ekolagja.eko_lagja.notices.application.port.in.StoreAttachmentUseCase;
import com.ekolagja.eko_lagja.notices.domain.AttachmentOwner;
import com.ekolagja.eko_lagja.notices.domain.FileNotAllowedException;

@Component
class NoticesApiAdapter implements NoticesApi {

	private final CheckAttachmentUseCase checkAttachment;
	private final StoreAttachmentUseCase storeAttachment;
	private final OpenAttachmentUseCase openAttachment;
	private final ListComplaintPhotosUseCase listComplaintPhotos;

	NoticesApiAdapter(CheckAttachmentUseCase checkAttachment, StoreAttachmentUseCase storeAttachment,
			OpenAttachmentUseCase openAttachment, ListComplaintPhotosUseCase listComplaintPhotos) {
		this.checkAttachment = checkAttachment;
		this.storeAttachment = storeAttachment;
		this.openAttachment = openAttachment;
		this.listComplaintPhotos = listComplaintPhotos;
	}

	@Override
	public void checkComplaintPhoto(AttachmentFile photo) {
		try {
			checkAttachment.check(uploadOf(photo));
		} catch (FileNotAllowedException e) {
			throw new FileRejectedException(e.getReason().name(), e.getMessage());
		}
	}

	@Override
	public Long storeComplaintPhoto(Long complaintId, AttachmentFile photo) {
		FileUpload upload = uploadOf(photo);
		try {
			return storeAttachment.store(AttachmentOwner.ofComplaint(complaintId), upload);
		} catch (FileNotAllowedException e) {
			throw new FileRejectedException(e.getReason().name(), e.getMessage());
		} catch (NotAllowedException e) {
			throw new PhotoAccessDeniedException(e.getMessage());
		}
	}

	private static FileUpload uploadOf(AttachmentFile photo) {
		Objects.requireNonNull(photo, "photo");
		return new FileUpload(photo.fileName(), photo.contentType(), photo.content());
	}

	@Override
	public AttachmentFile openComplaintPhoto(Long complaintId, Long photoId) {
		try {
			FileContent file = openAttachment.openComplaintPhoto(complaintId, photoId);
			return new AttachmentFile(file.fileName(), file.contentType(), file.content());
		} catch (NotAllowedException e) {
			throw new PhotoAccessDeniedException(e.getMessage());
		} catch (AttachmentNotFoundException e) {
			throw new PhotoNotFoundException(photoId);
		}
	}

	@Override
	public void deleteComplaintPhoto(Long complaintId, Long photoId) {
		try {
			storeAttachment.deleteComplaintPhoto(complaintId, photoId);
		} catch (NotAllowedException e) {
			throw new PhotoAccessDeniedException(e.getMessage());
		} catch (AttachmentNotFoundException e) {
			throw new PhotoNotFoundException(photoId);
		}
	}

	@Override
	public List<Long> complaintPhotoIds(Long complaintId) {
		try {
			return listComplaintPhotos.complaintPhotoIds(complaintId);
		} catch (NotAllowedException e) {
			throw new PhotoAccessDeniedException(e.getMessage());
		}
	}
}
