package com.ekolagja.eko_lagja.complaints.adapter.out.persistence;

import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.IN_PROGRESS;
import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.RECEIVED;
import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.RESOLVED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import com.ekolagja.eko_lagja.complaints.application.port.out.Complaints;
import com.ekolagja.eko_lagja.complaints.domain.Complaint;
import com.ekolagja.eko_lagja.complaints.domain.StatusChange;

@DataJpaTest
@Import(ComplaintPersistenceAdapter.class)
class ComplaintPersistenceAdapterTest {

	private static final String TITLE = "Pothole on Rruga B";
	private static final String DESCRIPTION = "A deep pothole in front of number 12.";
	private static final String ADDRESS = "Rruga B 12";
	private static final Double LATITUDE = 42.6629;
	private static final Double LONGITUDE = 21.1655;
	private static final Long RESIDENT_ID = 7L;
	private static final Long CATEGORY_ID = 2L;
	private static final Long NEIGHBOURHOOD_ID = 5L;
	private static final Instant SUBMITTED_AT = Instant.parse("2026-11-19T09:00:00Z");
	private static final Instant FIRST_CHANGE_AT = Instant.parse("2026-11-20T10:00:00Z");
	private static final Instant SECOND_CHANGE_AT = Instant.parse("2026-11-21T10:00:00Z");

	@Autowired
	private Complaints complaints;

	@Autowired
	private ComplaintJpaRepository repository;

	@Autowired
	private TestEntityManager entityManager;

	@Test
	void savingNewComplaintGivesItAnId() {
		Complaint saved = complaints.save(submitted(LATITUDE, LONGITUDE));

		assertThat(saved.getId()).isNotNull();
		assertThat(saved.getStatus()).isEqualTo(RECEIVED);
		assertThat(saved.getStatusChanges()).isEmpty();
	}

	@Test
	void savedComplaintReadsBackFromTheDatabase() {
		Long id = complaints.save(submitted(LATITUDE, LONGITUDE)).getId();
		clearCache();

		Complaint found = complaints.findById(id).orElseThrow();

		assertThat(found.getId()).isEqualTo(id);
		assertThat(found.getTitle()).isEqualTo(TITLE);
		assertThat(found.getDescription()).isEqualTo(DESCRIPTION);
		assertThat(found.getAddress()).isEqualTo(ADDRESS);
		assertThat(found.getLatitude()).isEqualTo(LATITUDE);
		assertThat(found.getLongitude()).isEqualTo(LONGITUDE);
		assertThat(found.getSubmittedAt()).isEqualTo(SUBMITTED_AT);
		assertThat(found.getResidentId()).isEqualTo(RESIDENT_ID);
		assertThat(found.getCategoryId()).isEqualTo(CATEGORY_ID);
		assertThat(found.getNeighbourhoodId()).isEqualTo(NEIGHBOURHOOD_ID);
		assertThat(found.getStatus()).isEqualTo(RECEIVED);
		assertThat(found.getStatusChanges()).isEmpty();
	}

	@Test
	void complaintWithoutPinReadsBackWithoutPin() {
		Long id = complaints.save(submitted(null, null)).getId();
		clearCache();

		Complaint found = complaints.findById(id).orElseThrow();

		assertThat(found.getLatitude()).isNull();
		assertThat(found.getLongitude()).isNull();
	}

	@Test
	void statusChangesAreStoredInOrder() {
		Long id = complaints.save(submitted(LATITUDE, LONGITUDE)).getId();
		clearCache();

		Complaint complaint = complaints.findById(id).orElseThrow();
		complaint.changeStatus(IN_PROGRESS, null, FIRST_CHANGE_AT);
		complaints.save(complaint);
		clearCache();

		complaint = complaints.findById(id).orElseThrow();
		complaint.changeStatus(RESOLVED, "Pothole filled", SECOND_CHANGE_AT);
		complaints.save(complaint);
		clearCache();

		Complaint found = complaints.findById(id).orElseThrow();
		assertThat(found.getStatus()).isEqualTo(RESOLVED);
		assertThat(found.getStatusChanges()).containsExactly(
				new StatusChange(RECEIVED, IN_PROGRESS, FIRST_CHANGE_AT, null),
				new StatusChange(IN_PROGRESS, RESOLVED, SECOND_CHANGE_AT, "Pothole filled"));
	}

	@Test
	void savingAgainAddsOnlyTheNewRowAndKeepsTheOldOne() {
		Long id = complaints.save(submitted(LATITUDE, LONGITUDE)).getId();
		Complaint complaint = complaints.findById(id).orElseThrow();
		complaint.changeStatus(IN_PROGRESS, null, FIRST_CHANGE_AT);
		complaints.save(complaint);
		clearCache();
		List<Long> rowsBefore = statusChangeRowIds();

		complaint = complaints.findById(id).orElseThrow();
		complaints.save(complaint);
		clearCache();
		List<Long> rowsAfterSavingUnchanged = statusChangeRowIds();

		complaint = complaints.findById(id).orElseThrow();
		complaint.changeStatus(RESOLVED, null, SECOND_CHANGE_AT);
		complaints.save(complaint);
		clearCache();
		List<Long> rowsAfter = statusChangeRowIds();

		assertThat(rowsBefore).hasSize(1);
		assertThat(rowsAfterSavingUnchanged).isEqualTo(rowsBefore);
		assertThat(rowsAfter).hasSize(2).startsWith(rowsBefore.get(0));
	}

	@Test
	void unknownIdIsNotFound() {
		assertThat(complaints.findById(999_999L)).isEmpty();
	}

	@Test
	void savingComplaintWithUnknownIdFails() {
		Complaint unknown = Complaint.restore(999_999L, TITLE, DESCRIPTION, ADDRESS, LATITUDE, LONGITUDE,
				SUBMITTED_AT, RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, RECEIVED, List.of());

		assertThatIllegalArgumentException().isThrownBy(() -> complaints.save(unknown));
	}

	@Test
	void databaseRefusesTitleLongerThan200Characters() {
		ComplaintJpaEntity tooLong = new ComplaintJpaEntity("a".repeat(201), DESCRIPTION, ADDRESS, null, null,
				SUBMITTED_AT, RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, RECEIVED);

		assertThatThrownBy(() -> repository.saveAndFlush(tooLong))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	private void clearCache() {
		entityManager.flush();
		entityManager.clear();
	}

	private List<Long> statusChangeRowIds() {
		return entityManager.getEntityManager()
				.createQuery("select s.id from StatusChangeJpaEntity s order by s.id", Long.class)
				.getResultList();
	}

	private static Complaint submitted(Double latitude, Double longitude) {
		return Complaint.submit(TITLE, DESCRIPTION, ADDRESS, latitude, longitude,
				RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, SUBMITTED_AT);
	}
}
