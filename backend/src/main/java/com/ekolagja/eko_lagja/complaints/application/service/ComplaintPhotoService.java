package com.ekolagja.eko_lagja.complaints.application.service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import com.ekolagja.eko_lagja.complaints.application.port.in.AddComplaintPhotoUseCase;
import com.ekolagja.eko_lagja.complaints.application.port.in.ComplaintNotFoundException;
import com.ekolagja.eko_lagja.complaints.application.port.in.NotAllowedException;
import com.ekolagja.eko_lagja.complaints.application.port.in.PhotoFile;
import com.ekolagja.eko_lagja.complaints.application.port.in.PhotoNotAllowedException;
import com.ekolagja.eko_lagja.complaints.application.port.in.PhotoNotAllowedException.Reason;
import com.ekolagja.eko_lagja.complaints.application.port.in.PhotoRejectedException;
import com.ekolagja.eko_lagja.complaints.application.port.in.RemoveComplaintPhotoUseCase;
import com.ekolagja.eko_lagja.complaints.application.port.in.ViewComplaintPhotosUseCase;
import com.ekolagja.eko_lagja.complaints.application.port.out.AttachmentStorage;
import com.ekolagja.eko_lagja.complaints.application.port.out.ComplaintCategories;
import com.ekolagja.eko_lagja.complaints.application.port.out.Complaints;
import com.ekolagja.eko_lagja.complaints.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.complaints.domain.Complaint;
import com.ekolagja.eko_lagja.complaints.domain.ComplaintCategory;

public class ComplaintPhotoService implements AddComplaintPhotoUseCase, ViewComplaintPhotosUseCase, RemoveComplaintPhotoUseCase {

	private static final Set<String> IMAGE_TYPES = Set.of("image/jpeg", "image/png");

	private final Complaints complaints;
	private final ComplaintCategories categories;
	private final AttachmentStorage storage;
	private final CurrentUser currentUser;
	private final AccessRules rules;

	public ComplaintPhotoService(Complaints complaints, ComplaintCategories categories, AttachmentStorage storage,
			CurrentUser currentUser, AccessRules rules) {
		this.complaints = complaints;
		this.categories = categories;
		this.storage = storage;
		this.currentUser = currentUser;
		this.rules = rules;
	}

	@Override
	public Long addPhoto(Long complaintId, PhotoFile photo) {
		Complaint complaint = viewableComplaint(complaintId);
		if (!rules.canAddPhoto(currentUser, complaint)) {
			if (rules.canHandle(currentUser, departmentOf(complaint))) {
				throw new NotAllowedException("only the resident who submitted the complaint can add photos");
			}
			throw new PhotoNotAllowedException(Reason.COMPLAINT_CLOSED);
		}
		requireImage(photo);
		if (storage.photoIds(complaintId).size() >= MAX_PHOTOS) {
			throw new PhotoNotAllowedException(Reason.LIMIT_REACHED);
		}
		return storage.storePhoto(complaintId, photo);
	}

	@Override
	public void removePhoto(Long complaintId, Long photoId) {
		Complaint complaint = viewableComplaint(complaintId);
		if (!rules.canAddPhoto(currentUser, complaint)) {
			if (rules.canHandle(currentUser, departmentOf(complaint))) {
				throw new NotAllowedException("only the resident who submitted the complaint can remove photos");
			}
			throw new PhotoNotAllowedException(Reason.COMPLAINT_CLOSED);
		}
		storage.deletePhoto(complaintId, photoId);
	}

	@Override
	public List<Long> listPhotos(Long complaintId) {
		viewableComplaint(complaintId);
		return storage.photoIds(complaintId);
	}

	@Override
	public PhotoFile openPhoto(Long complaintId, Long photoId) {
		viewableComplaint(complaintId);
		return storage.openPhoto(complaintId, photoId);
	}

	private Complaint viewableComplaint(Long complaintId) {
		Complaint complaint = Optional.ofNullable(complaintId)
				.flatMap(complaints::findById)
				.orElseThrow(() -> new ComplaintNotFoundException(complaintId));
		if (!rules.canView(currentUser, complaint, departmentOf(complaint))) {
			throw new ComplaintNotFoundException(complaintId);
		}
		return complaint;
	}

	private Long departmentOf(Complaint complaint) {
		return categories.findById(complaint.getCategoryId())
				.map(ComplaintCategory::departmentId)
				.orElse(null);
	}

	private static void requireImage(PhotoFile photo) {
		if (photo == null || photo.content() == null || photo.content().length == 0) {
			throw new PhotoRejectedException("EMPTY");
		}
		String type = photo.contentType() == null ? "" : photo.contentType().strip().toLowerCase(Locale.ROOT);
		if (!IMAGE_TYPES.contains(type)) {
			throw new PhotoRejectedException("TYPE_NOT_ALLOWED");
		}
	}
}
