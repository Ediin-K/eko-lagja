package com.ekolagja.eko_lagja.complaints.application.service;

import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.IN_PROGRESS;
import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.REJECTED;
import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.RESOLVED;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.ekolagja.eko_lagja.complaints.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.complaints.domain.Complaint;
import com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus;

class AccessRulesTest {

	private static final Instant NOW = Instant.parse("2026-11-29T10:00:00Z");
	private static final Long RESIDENT_ID = 21L;
	private static final Long OTHER_RESIDENT_ID = 22L;
	private static final Long OFFICIAL_ID = 3L;
	private static final Long ADMINISTRATOR_ID = 1L;
	private static final Long DEPARTMENT_ID = 2L;
	private static final Long OTHER_DEPARTMENT_ID = 1L;

	private final AccessRules rules = new AccessRules();
	private final Complaint complaint = complaint();

	@Test
	void submittingResidentMayViewAndAddPhotos() {
		User resident = User.resident(RESIDENT_ID);

		assertThat(rules.canView(resident, complaint, DEPARTMENT_ID)).isTrue();
		assertThat(rules.canAddPhoto(resident, complaint)).isTrue();
	}

	@Test
	void anotherResidentMayDoNeither() {
		User other = User.resident(OTHER_RESIDENT_ID);

		assertThat(rules.canView(other, complaint, DEPARTMENT_ID)).isFalse();
		assertThat(rules.canAddPhoto(other, complaint)).isFalse();
	}

	@Test
	void officialOfTheHandlingDepartmentMayViewButNotAddPhotos() {
		User official = User.official(OFFICIAL_ID, DEPARTMENT_ID);

		assertThat(rules.canView(official, complaint, DEPARTMENT_ID)).isTrue();
		assertThat(rules.canAddPhoto(official, complaint)).isFalse();
	}

	@Test
	void officialOfAnotherDepartmentMayDoNeither() {
		User official = User.official(OFFICIAL_ID, OTHER_DEPARTMENT_ID);

		assertThat(rules.canView(official, complaint, DEPARTMENT_ID)).isFalse();
		assertThat(rules.canAddPhoto(official, complaint)).isFalse();
	}

	@Test
	void officialWithoutDepartmentOrComplaintWithoutDepartmentGivesNoView() {
		assertThat(rules.canView(User.official(OFFICIAL_ID, null), complaint, DEPARTMENT_ID)).isFalse();
		assertThat(rules.canView(User.official(OFFICIAL_ID, DEPARTMENT_ID), complaint, null)).isFalse();
	}

	@Test
	void officialWithTheResidentsIdIsNotTreatedAsTheResident() {
		User official = User.official(RESIDENT_ID, OTHER_DEPARTMENT_ID);

		assertThat(rules.canView(official, complaint, DEPARTMENT_ID)).isFalse();
		assertThat(rules.canAddPhoto(official, complaint)).isFalse();
	}

	@Test
	void administratorMayDoNeither() {
		User administrator = User.administrator(ADMINISTRATOR_ID);

		assertThat(rules.canView(administrator, complaint, DEPARTMENT_ID)).isFalse();
		assertThat(rules.canAddPhoto(administrator, complaint)).isFalse();
		assertThat(rules.canView(User.administrator(RESIDENT_ID), complaint, DEPARTMENT_ID)).isFalse();
	}

	@Test
	void visitorMayDoNeither() {
		User visitor = User.visitor();

		assertThat(rules.canView(visitor, complaint, DEPARTMENT_ID)).isFalse();
		assertThat(rules.canAddPhoto(visitor, complaint)).isFalse();
	}

	@Test
	void onlyAnOfficialOfTheHandlingDepartmentMayHandle() {
		assertThat(rules.canHandle(User.official(OFFICIAL_ID, DEPARTMENT_ID), DEPARTMENT_ID)).isTrue();
		assertThat(rules.canHandle(User.official(OFFICIAL_ID, OTHER_DEPARTMENT_ID), DEPARTMENT_ID)).isFalse();
		assertThat(rules.canHandle(User.official(OFFICIAL_ID, null), DEPARTMENT_ID)).isFalse();
		assertThat(rules.canHandle(User.official(OFFICIAL_ID, DEPARTMENT_ID), null)).isFalse();
	}

	@Test
	void residentsTheAdministratorAndVisitorsNeverHandle() {
		assertThat(rules.canHandle(User.resident(RESIDENT_ID), DEPARTMENT_ID)).isFalse();
		assertThat(rules.canHandle(new User(RESIDENT_ID, false, false, DEPARTMENT_ID), DEPARTMENT_ID)).isFalse();
		assertThat(rules.canHandle(User.administrator(ADMINISTRATOR_ID), DEPARTMENT_ID)).isFalse();
		assertThat(rules.canHandle(new User(ADMINISTRATOR_ID, false, true, DEPARTMENT_ID), DEPARTMENT_ID)).isFalse();
		assertThat(rules.canHandle(User.visitor(), DEPARTMENT_ID)).isFalse();
	}

	@Test
	void residentStillViewsAClosedComplaintButAddsNoPhotos() {
		User resident = User.resident(RESIDENT_ID);

		for (ComplaintStatus closed : new ComplaintStatus[] { RESOLVED, REJECTED }) {
			Complaint complaint = complaint();
			complaint.changeStatus(IN_PROGRESS, null, NOW);
			complaint.changeStatus(closed, null, NOW);

			assertThat(rules.canView(resident, complaint, DEPARTMENT_ID)).isTrue();
			assertThat(rules.canAddPhoto(resident, complaint)).isFalse();
		}
	}

	@Test
	void residentAddsPhotosWhileTheComplaintIsInProgress() {
		complaint.changeStatus(IN_PROGRESS, null, NOW);

		assertThat(rules.canAddPhoto(User.resident(RESIDENT_ID), complaint)).isTrue();
	}

	private static Complaint complaint() {
		return Complaint.submit("Broken street light", "The light in front of the school does not turn on.",
				"Rruga B 12", 42.6629, 21.1655, RESIDENT_ID, 2L, 5L, NOW);
	}

	private record User(Long userId, boolean official, boolean administrator, Long department)
			implements CurrentUser {

		static User resident(Long id) {
			return new User(id, false, false, null);
		}

		static User official(Long id, Long departmentId) {
			return new User(id, true, false, departmentId);
		}

		static User administrator(Long id) {
			return new User(id, false, true, null);
		}

		static User visitor() {
			return new User(null, false, false, null);
		}

		@Override
		public Optional<Long> id() {
			return Optional.ofNullable(userId);
		}

		@Override
		public boolean isOfficial() {
			return official;
		}

		@Override
		public boolean isAdministrator() {
			return administrator;
		}

		@Override
		public Optional<Long> departmentId() {
			return Optional.ofNullable(department);
		}
	}
}
