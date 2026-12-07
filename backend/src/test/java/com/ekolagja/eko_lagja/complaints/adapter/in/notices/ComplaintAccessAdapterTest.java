package com.ekolagja.eko_lagja.complaints.adapter.in.notices;

import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.IN_PROGRESS;
import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.RECEIVED;
import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.RESOLVED;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.ekolagja.eko_lagja.complaints.application.port.out.ComplaintCategories;
import com.ekolagja.eko_lagja.complaints.application.port.out.Complaints;
import com.ekolagja.eko_lagja.complaints.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.complaints.application.service.AccessRules;
import com.ekolagja.eko_lagja.complaints.domain.Complaint;
import com.ekolagja.eko_lagja.complaints.domain.ComplaintCategory;
import com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus;
import com.ekolagja.eko_lagja.complaints.domain.StatusChange;

class ComplaintAccessAdapterTest {

	private static final Instant NOW = Instant.parse("2026-11-29T10:00:00Z");
	private static final Long COMPLAINT_ID = 7L;
	private static final Long CLOSED_COMPLAINT_ID = 8L;
	private static final Long UNCATEGORISED_COMPLAINT_ID = 9L;
	private static final Long UNKNOWN_COMPLAINT_ID = 99L;
	private static final Long RESIDENT_ID = 21L;
	private static final Long OTHER_RESIDENT_ID = 22L;
	private static final Long OFFICIAL_ID = 3L;
	private static final Long CATEGORY_ID = 2L;
	private static final Long UNKNOWN_CATEGORY_ID = 50L;
	private static final Long DEPARTMENT_ID = 4L;

	private final InMemoryComplaints complaints = new InMemoryComplaints();
	private final FakeCurrentUser currentUser = new FakeCurrentUser();
	private final ComplaintAccessAdapter access = new ComplaintAccessAdapter(complaints, new OneCategory(),
			currentUser, new AccessRules());

	ComplaintAccessAdapterTest() {
		complaints.add(complaint(COMPLAINT_ID, CATEGORY_ID, RECEIVED, List.of()));
		complaints.add(complaint(CLOSED_COMPLAINT_ID, CATEGORY_ID, RESOLVED, List.of(
				new StatusChange(RECEIVED, IN_PROGRESS, NOW, null),
				new StatusChange(IN_PROGRESS, RESOLVED, NOW, null))));
		complaints.add(complaint(UNCATEGORISED_COMPLAINT_ID, UNKNOWN_CATEGORY_ID, RECEIVED, List.of()));
	}

	@Test
	void submittingResidentMayViewAndAddPhotos() {
		currentUser.signIn(RESIDENT_ID, false, null);

		assertThat(access.canView(RESIDENT_ID, COMPLAINT_ID)).isTrue();
		assertThat(access.canAddPhoto(RESIDENT_ID, COMPLAINT_ID)).isTrue();
	}

	@Test
	void officialOfTheCategorysDepartmentMayViewOnly() {
		currentUser.signIn(OFFICIAL_ID, true, DEPARTMENT_ID);

		assertThat(access.canView(OFFICIAL_ID, COMPLAINT_ID)).isTrue();
		assertThat(access.canAddPhoto(OFFICIAL_ID, COMPLAINT_ID)).isFalse();
	}

	@Test
	void unknownComplaintGivesFalse() {
		currentUser.signIn(RESIDENT_ID, false, null);

		assertThat(access.canView(RESIDENT_ID, UNKNOWN_COMPLAINT_ID)).isFalse();
		assertThat(access.canAddPhoto(RESIDENT_ID, UNKNOWN_COMPLAINT_ID)).isFalse();
		assertThat(access.canView(RESIDENT_ID, null)).isFalse();
		assertThat(access.canAddPhoto(RESIDENT_ID, null)).isFalse();
	}

	@Test
	void userIdThatIsNotTheCurrentUserGivesFalse() {
		currentUser.signIn(OTHER_RESIDENT_ID, false, null);

		assertThat(access.canView(RESIDENT_ID, COMPLAINT_ID)).isFalse();
		assertThat(access.canAddPhoto(RESIDENT_ID, COMPLAINT_ID)).isFalse();
		assertThat(access.canView(null, COMPLAINT_ID)).isFalse();
		assertThat(access.canAddPhoto(null, COMPLAINT_ID)).isFalse();
	}

	@Test
	void visitorGivesFalseEvenWithTheResidentsId() {
		assertThat(access.canView(RESIDENT_ID, COMPLAINT_ID)).isFalse();
		assertThat(access.canAddPhoto(RESIDENT_ID, COMPLAINT_ID)).isFalse();
	}

	@Test
	void closedComplaintTakesNoMorePhotos() {
		currentUser.signIn(RESIDENT_ID, false, null);

		assertThat(access.canView(RESIDENT_ID, CLOSED_COMPLAINT_ID)).isTrue();
		assertThat(access.canAddPhoto(RESIDENT_ID, CLOSED_COMPLAINT_ID)).isFalse();
	}

	@Test
	void complaintWithUnknownCategoryIsHiddenFromOfficials() {
		currentUser.signIn(OFFICIAL_ID, true, DEPARTMENT_ID);

		assertThat(access.canView(OFFICIAL_ID, UNCATEGORISED_COMPLAINT_ID)).isFalse();
	}

	private static Complaint complaint(Long id, Long categoryId, ComplaintStatus status,
			List<StatusChange> history) {
		return Complaint.restore(id, "Broken street light", "The light in front of the school does not turn on.",
				"Rruga B 12", 42.6629, 21.1655, NOW, RESIDENT_ID, categoryId, 5L, status, history,
				null, null, List.of());
	}

	private static final class InMemoryComplaints implements Complaints {

		private final Map<Long, Complaint> stored = new HashMap<>();

		void add(Complaint complaint) {
			stored.put(complaint.getId(), complaint);
		}

		@Override
		public Complaint save(Complaint complaint) {
			throw new UnsupportedOperationException();
		}

		@Override
		public Optional<Complaint> findById(Long id) {
			return Optional.ofNullable(stored.get(id));
		}

		@Override
		public List<Complaint> findByResident(Long residentId, ComplaintStatus status, int page, int size) {
			throw new UnsupportedOperationException();
		}

		@Override
		public Map<ComplaintStatus, Long> countByResident(Long residentId) {
			throw new UnsupportedOperationException();
		}

		@Override
		public Map<ComplaintStatus, Long> countByCategories(Collection<Long> categoryIds) {
			throw new UnsupportedOperationException();
		}

		@Override
		public boolean hasOpenInCategory(Long categoryId) {
			throw new UnsupportedOperationException();
		}

		@Override
		public List<Complaint> findByCategories(Collection<Long> categoryIds, ComplaintStatus status, int page,
				int size) {
			throw new UnsupportedOperationException();
		}
	}

	private static final class OneCategory implements ComplaintCategories {

		@Override
		public ComplaintCategory save(ComplaintCategory category) {
			throw new UnsupportedOperationException();
		}

		@Override
		public List<ComplaintCategory> findAll() {
			throw new UnsupportedOperationException();
		}

		@Override
		public Optional<ComplaintCategory> findById(Long id) {
			return CATEGORY_ID.equals(id)
					? Optional.of(new ComplaintCategory(CATEGORY_ID, "Street lights", "Lights that do not work",
							DEPARTMENT_ID))
					: Optional.empty();
		}

		@Override
		public List<ComplaintCategory> findByDepartment(Long departmentId) {
			throw new UnsupportedOperationException();
		}
	}

	private static final class FakeCurrentUser implements CurrentUser {

		private Long id;
		private boolean official;
		private Long departmentId;

		void signIn(Long id, boolean official, Long departmentId) {
			this.id = id;
			this.official = official;
			this.departmentId = departmentId;
		}

		@Override
		public Optional<Long> id() {
			return Optional.ofNullable(id);
		}

		@Override
		public boolean isOfficial() {
			return official;
		}

		@Override
		public boolean isAdministrator() {
			return false;
		}

		@Override
		public Optional<Long> departmentId() {
			return Optional.ofNullable(departmentId);
		}
	}
}
