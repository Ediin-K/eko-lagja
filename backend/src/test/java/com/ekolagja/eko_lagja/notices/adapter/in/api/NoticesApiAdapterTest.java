package com.ekolagja.eko_lagja.notices.adapter.in.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.ekolagja.eko_lagja.notices.AttachmentFile;
import com.ekolagja.eko_lagja.notices.FileRejectedException;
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
import com.ekolagja.eko_lagja.notices.domain.FileProblem;

class NoticesApiAdapterTest {

	private static final byte[] JPEG = { (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 16 };
	private static final AttachmentFile PHOTO = new AttachmentFile("pothole.jpg", "image/jpeg", JPEG);

	private final FakeAttachmentUseCases useCases = new FakeAttachmentUseCases();
	private final NoticesApiAdapter api = new NoticesApiAdapter(useCases, useCases, useCases, useCases);

	@Test
	void photoIsCheckedWithItsNameTypeAndContent() {
		api.checkComplaintPhoto(PHOTO);

		assertThat(useCases.checkedUpload.fileName()).isEqualTo("pothole.jpg");
		assertThat(useCases.checkedUpload.contentType()).isEqualTo("image/jpeg");
		assertThat(useCases.checkedUpload.content()).isEqualTo(JPEG);
	}

	@Test
	void photoIsStoredOnItsComplaint() {
		Long id = api.storeComplaintPhoto(42L, PHOTO);

		assertThat(id).isEqualTo(7L);
		assertThat(useCases.storedOwner).isEqualTo(AttachmentOwner.ofComplaint(42L));
		assertThat(useCases.storedUpload.fileName()).isEqualTo("pothole.jpg");
		assertThat(useCases.storedUpload.contentType()).isEqualTo("image/jpeg");
		assertThat(useCases.storedUpload.content()).isEqualTo(JPEG);
	}

	@Test
	void photoIsRequired() {
		assertThatNullPointerException().isThrownBy(() -> api.checkComplaintPhoto(null));
		assertThatNullPointerException().isThrownBy(() -> api.storeComplaintPhoto(42L, null));
	}

	@Test
	void rejectedFileKeepsItsReasonCode() {
		useCases.failWith(new FileNotAllowedException(FileProblem.TOO_LARGE, "too large"));

		assertThatThrownBy(() -> api.checkComplaintPhoto(PHOTO))
				.isInstanceOf(FileRejectedException.class)
				.extracting("reason").isEqualTo("TOO_LARGE");
		assertThatThrownBy(() -> api.storeComplaintPhoto(42L, PHOTO))
				.isInstanceOf(FileRejectedException.class)
				.extracting("reason").isEqualTo("TOO_LARGE");
	}

	@Test
	void refusedAccessBecomesPhotoAccessDenied() {
		useCases.failWith(new NotAllowedException("not allowed"));

		assertThatThrownBy(() -> api.storeComplaintPhoto(42L, PHOTO)).isInstanceOf(PhotoAccessDeniedException.class);
		assertThatThrownBy(() -> api.openComplaintPhoto(42L, 5L)).isInstanceOf(PhotoAccessDeniedException.class);
		assertThatThrownBy(() -> api.complaintPhotoIds(42L)).isInstanceOf(PhotoAccessDeniedException.class);
		assertThatThrownBy(() -> api.deleteComplaintPhoto(42L, 5L)).isInstanceOf(PhotoAccessDeniedException.class);
	}

	@Test
	void photoIsDeletedThroughTheUseCase() {
		api.deleteComplaintPhoto(42L, 5L);

		assertThat(useCases.deletedComplaintId).isEqualTo(42L);
		assertThat(useCases.deletedPhotoId).isEqualTo(5L);
	}

	@Test
	void deletingAPhotoOfAnotherComplaintIsNotFound() {
		useCases.failWith(new AttachmentNotFoundException(5L));

		assertThatThrownBy(() -> api.deleteComplaintPhoto(42L, 5L))
				.isInstanceOf(PhotoNotFoundException.class)
				.extracting("photoId").isEqualTo(5L);
	}

	@Test
	void photoOfAnotherComplaintIsNotFound() {
		useCases.failWith(new AttachmentNotFoundException(5L));

		assertThatThrownBy(() -> api.openComplaintPhoto(42L, 5L))
				.isInstanceOf(PhotoNotFoundException.class)
				.extracting("photoId").isEqualTo(5L);
	}

	@Test
	void photoOpensWithItsNameTypeAndContent() {
		AttachmentFile photo = api.openComplaintPhoto(42L, 5L);

		assertThat(useCases.openedComplaintId).isEqualTo(42L);
		assertThat(useCases.openedPhotoId).isEqualTo(5L);
		assertThat(photo.fileName()).isEqualTo("pothole.jpg");
		assertThat(photo.contentType()).isEqualTo("image/jpeg");
		assertThat(photo.content()).isEqualTo(JPEG);
	}

	@Test
	void photoIdsComeFromTheListUseCase() {
		assertThat(api.complaintPhotoIds(42L)).containsExactly(5L, 6L);
		assertThat(useCases.listedComplaintId).isEqualTo(42L);
	}

	private static class FakeAttachmentUseCases
			implements CheckAttachmentUseCase, StoreAttachmentUseCase, OpenAttachmentUseCase, ListComplaintPhotosUseCase {

		private RuntimeException failure;
		private FileUpload checkedUpload;
		private AttachmentOwner storedOwner;
		private FileUpload storedUpload;
		private Long openedComplaintId;
		private Long openedPhotoId;
		private Long listedComplaintId;
		private Long deletedComplaintId;
		private Long deletedPhotoId;

		void failWith(RuntimeException failure) {
			this.failure = failure;
		}

		@Override
		public void check(FileUpload upload) {
			failIfAsked();
			checkedUpload = upload;
		}

		@Override
		public Long store(AttachmentOwner owner, FileUpload upload) {
			failIfAsked();
			storedOwner = owner;
			storedUpload = upload;
			return 7L;
		}

		@Override
		public FileContent open(Long attachmentId) {
			throw new UnsupportedOperationException("notice files are not part of NoticesApi");
		}

		@Override
		public FileContent openComplaintPhoto(Long complaintId, Long attachmentId) {
			failIfAsked();
			openedComplaintId = complaintId;
			openedPhotoId = attachmentId;
			return new FileContent("pothole.jpg", "image/jpeg", JPEG);
		}

		@Override
		public void deleteComplaintPhoto(Long complaintId, Long attachmentId) {
			failIfAsked();
			deletedComplaintId = complaintId;
			deletedPhotoId = attachmentId;
		}

		@Override
		public List<Long> complaintPhotoIds(Long complaintId) {
			failIfAsked();
			listedComplaintId = complaintId;
			return List.of(5L, 6L);
		}

		private void failIfAsked() {
			if (failure != null) {
				throw failure;
			}
		}
	}
}
