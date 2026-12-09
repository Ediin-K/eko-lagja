package com.ekolagja.eko_lagja.complaints.adapter.in.web;

import java.io.IOException;
import java.util.List;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ekolagja.eko_lagja.complaints.application.port.in.AddComplaintPhotoUseCase;
import com.ekolagja.eko_lagja.complaints.application.port.in.PhotoFile;
import com.ekolagja.eko_lagja.complaints.application.port.in.PhotoRejectedException;
import com.ekolagja.eko_lagja.complaints.application.port.in.RemoveComplaintPhotoUseCase;
import com.ekolagja.eko_lagja.complaints.application.port.in.ViewComplaintPhotosUseCase;

@RestController
@RequestMapping("/api/complaints/{complaintId}/photos")
class ComplaintPhotoController {

	private final AddComplaintPhotoUseCase addPhoto;
	private final ViewComplaintPhotosUseCase viewPhotos;
	private final RemoveComplaintPhotoUseCase removePhoto;

	ComplaintPhotoController(AddComplaintPhotoUseCase addPhoto, ViewComplaintPhotosUseCase viewPhotos,
			RemoveComplaintPhotoUseCase removePhoto) {
		this.addPhoto = addPhoto;
		this.viewPhotos = viewPhotos;
		this.removePhoto = removePhoto;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	CreatedId add(@PathVariable Long complaintId, @RequestParam(value = "file", required = false) MultipartFile file) {
		return new CreatedId(addPhoto.addPhoto(complaintId, photoOf(file)));
	}

	@GetMapping
	List<PhotoIdResponse> list(@PathVariable Long complaintId) {
		return viewPhotos.listPhotos(complaintId).stream().map(PhotoIdResponse::new).toList();
	}

	@GetMapping("/{photoId}")
	ResponseEntity<byte[]> open(@PathVariable Long complaintId, @PathVariable Long photoId) {
		PhotoFile photo = viewPhotos.openPhoto(complaintId, photoId);
		return ResponseEntity.ok()
				.contentType(MediaType.parseMediaType(photo.contentType()))
				.cacheControl(CacheControl.noStore().cachePrivate())
				.header("X-Content-Type-Options", "nosniff")
				.header(HttpHeaders.CONTENT_DISPOSITION, "inline")
				.body(photo.content());
	}

	@DeleteMapping("/{photoId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void remove(@PathVariable Long complaintId, @PathVariable Long photoId) {
		removePhoto.removePhoto(complaintId, photoId);
	}

	private static PhotoFile photoOf(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new PhotoRejectedException("EMPTY");
		}
		try {
			return new PhotoFile(file.getOriginalFilename(), file.getContentType(), file.getBytes());
		} catch (IOException e) {
			throw new PhotoRejectedException("UNREADABLE");
		}
	}

	record PhotoIdResponse(Long id) {
	}
}
