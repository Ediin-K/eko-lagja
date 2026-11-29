package com.ekolagja.eko_lagja.complaints.application.service;

import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.RECEIVED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;

import com.ekolagja.eko_lagja.complaints.application.port.in.NotAllowedException;
import com.ekolagja.eko_lagja.complaints.application.port.in.SubmitComplaintCommand;
import com.ekolagja.eko_lagja.complaints.application.port.out.Complaints;
import com.ekolagja.eko_lagja.complaints.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.complaints.domain.Complaint;
import com.ekolagja.eko_lagja.complaints.domain.ComplaintCategory;
import com.ekolagja.eko_lagja.complaints.domain.InvalidComplaintException;
import com.ekolagja.eko_lagja.complaints.domain.InvalidComplaintException.Reason;

class ComplaintServiceTest {

	private static final Instant NOW = Instant.parse("2026-11-29T10:00:00Z");
	private static final String TITLE = "Broken street light";
	private static final String DESCRIPTION = "The light in front of the school does not turn on.";
	private static final String ADDRESS = "Rruga B 12";
	private static final Double LATITUDE = 42.6629;
	private static final Double LONGITUDE = 21.1655;
	private static final Long RESIDENT_ID = 21L;
	private static final Long CATEGORY_ID = 2L;
	private static final Long NEIGHBOURHOOD_ID = 5L;
	private static final Long UNKNOWN_ID = 99L;

	private final InMemoryComplaints complaints = new InMemoryComplaints();
	private final FakeCurrentUser currentUser = new FakeCurrentUser();
	private final ComplaintService service = new ComplaintService(complaints,
			id -> CATEGORY_ID.equals(id)
					? Optional.of(new ComplaintCategory(CATEGORY_ID, "Street lights", "Lights that do not work", 4L))
					: Optional.empty(),
			NEIGHBOURHOOD_ID::equals,
			currentUser,
			Clock.fixed(NOW, ZoneOffset.UTC));

	@Test
	void residentSubmitsAComplaint() {
		currentUser.signIn(RESIDENT_ID, "RESIDENT");

		Long id = service.submitComplaint(command(CATEGORY_ID, NEIGHBOURHOOD_ID));

		assertThat(id).isNotNull();
		Complaint saved = complaints.findById(id).orElseThrow();
		assertThat(saved.getTitle()).isEqualTo(TITLE);
		assertThat(saved.getDescription()).isEqualTo(DESCRIPTION);
		assertThat(saved.getAddress()).isEqualTo(ADDRESS);
		assertThat(saved.getLatitude()).isEqualTo(LATITUDE);
		assertThat(saved.getLongitude()).isEqualTo(LONGITUDE);
		assertThat(saved.getCategoryId()).isEqualTo(CATEGORY_ID);
		assertThat(saved.getNeighbourhoodId()).isEqualTo(NEIGHBOURHOOD_ID);
		assertThat(saved.getResidentId()).isEqualTo(RESIDENT_ID);
		assertThat(saved.getSubmittedAt()).isEqualTo(NOW);
		assertThat(saved.getStatus()).isEqualTo(RECEIVED);
		assertThat(saved.getStatusChanges()).isEmpty();
	}

	@Test
	void visitorsOfficialsAndTheAdministratorCannotSubmit() {
		assertNotAllowed();

		currentUser.signIn(3L, "OFFICIAL");
		assertNotAllowed();

		currentUser.signIn(1L, "ADMINISTRATOR");
		assertNotAllowed();

		assertThat(complaints.saved).isEmpty();
	}

	@Test
	void callerIsCheckedBeforeTheInput() {
		assertThatThrownBy(() -> service.submitComplaint(new SubmitComplaintCommand(" ", DESCRIPTION, ADDRESS,
				null, null, UNKNOWN_ID, UNKNOWN_ID)))
				.isInstanceOf(NotAllowedException.class);
	}

	@Test
	void missingCategoryOrNeighbourhoodNamesTheField() {
		currentUser.signIn(RESIDENT_ID, "RESIDENT");

		assertInvalid("categoryId", Reason.MISSING, () -> service.submitComplaint(command(null, NEIGHBOURHOOD_ID)));
		assertInvalid("neighbourhoodId", Reason.MISSING, () -> service.submitComplaint(command(CATEGORY_ID, null)));
		assertThat(complaints.saved).isEmpty();
	}

	@Test
	void unknownCategoryOrNeighbourhoodIsRefused() {
		currentUser.signIn(RESIDENT_ID, "RESIDENT");

		assertInvalid("categoryId", Reason.UNKNOWN, () -> service.submitComplaint(command(UNKNOWN_ID, NEIGHBOURHOOD_ID)));
		assertInvalid("neighbourhoodId", Reason.UNKNOWN, () -> service.submitComplaint(command(CATEGORY_ID, UNKNOWN_ID)));
		assertThat(complaints.saved).isEmpty();
	}

	@Test
	void invalidTextIsRefusedAndNothingIsSaved() {
		currentUser.signIn(RESIDENT_ID, "RESIDENT");

		assertInvalid("title", Reason.MISSING, () -> service.submitComplaint(new SubmitComplaintCommand(" ", DESCRIPTION,
				ADDRESS, null, null, CATEGORY_ID, NEIGHBOURHOOD_ID)));
		assertThat(complaints.saved).isEmpty();
	}

	private void assertNotAllowed() {
		assertThatThrownBy(() -> service.submitComplaint(command(CATEGORY_ID, NEIGHBOURHOOD_ID)))
				.isInstanceOf(NotAllowedException.class);
	}

	private static void assertInvalid(String field, Reason reason, ThrowingCallable call) {
		assertThatThrownBy(call).isInstanceOfSatisfying(InvalidComplaintException.class, exception -> {
			assertThat(exception.getField()).isEqualTo(field);
			assertThat(exception.getReason()).isEqualTo(reason);
		});
	}

	private static SubmitComplaintCommand command(Long categoryId, Long neighbourhoodId) {
		return new SubmitComplaintCommand(TITLE, DESCRIPTION, ADDRESS, LATITUDE, LONGITUDE,
				categoryId, neighbourhoodId);
	}

	private static final class InMemoryComplaints implements Complaints {

		private final List<Complaint> saved = new ArrayList<>();

		@Override
		public Complaint save(Complaint complaint) {
			Complaint stored = Complaint.restore((long) saved.size() + 1, complaint.getTitle(),
					complaint.getDescription(), complaint.getAddress(), complaint.getLatitude(),
					complaint.getLongitude(), complaint.getSubmittedAt(), complaint.getResidentId(),
					complaint.getCategoryId(), complaint.getNeighbourhoodId(), complaint.getStatus(),
					complaint.getStatusChanges());
			saved.add(stored);
			return stored;
		}

		@Override
		public Optional<Complaint> findById(Long id) {
			return saved.stream().filter(complaint -> complaint.getId().equals(id)).findFirst();
		}
	}

	private static final class FakeCurrentUser implements CurrentUser {

		private Long id;
		private String role;

		void signIn(Long id, String role) {
			this.id = id;
			this.role = role;
		}

		@Override
		public Optional<Long> id() {
			return Optional.ofNullable(id);
		}

		@Override
		public boolean isOfficial() {
			return "OFFICIAL".equals(role);
		}

		@Override
		public boolean isAdministrator() {
			return "ADMINISTRATOR".equals(role);
		}

		@Override
		public Optional<Long> departmentId() {
			return Optional.empty();
		}
	}
}
