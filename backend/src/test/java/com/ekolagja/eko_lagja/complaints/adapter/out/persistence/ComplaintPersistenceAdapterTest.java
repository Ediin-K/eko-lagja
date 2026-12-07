package com.ekolagja.eko_lagja.complaints.adapter.out.persistence;

import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.IN_PROGRESS;
import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.RECEIVED;
import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.REJECTED;
import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.RESOLVED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.entry;

import java.time.Instant;
import java.util.List;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import com.ekolagja.eko_lagja.complaints.application.port.out.Complaints;
import com.ekolagja.eko_lagja.complaints.domain.Complaint;
import com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus;
import com.ekolagja.eko_lagja.complaints.domain.InternalNote;
import com.ekolagja.eko_lagja.complaints.domain.OfficialResponse;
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
	private static final Instant THIRD_CHANGE_AT = Instant.parse("2026-11-22T10:00:00Z");
	private static final Long OTHER_RESIDENT_ID = 8L;
	private static final Long OTHER_CATEGORY_ID = 3L;
	private static final Long UNUSED_CATEGORY_ID = 1L;
	private static final Long OFFICIAL_ID = 21L;
	private static final Long OTHER_OFFICIAL_ID = 22L;

	@Autowired
	private Complaints complaints;

	@Autowired
	private ComplaintJpaRepository repository;

	@Autowired
	private TestEntityManager entityManager;

	@BeforeEach
	void storeTheCategoriesTheComplaintsPointTo() {
		for (Long id : List.of(UNUSED_CATEGORY_ID, CATEGORY_ID, OTHER_CATEGORY_ID)) {
			entityManager.getEntityManager()
					.createNativeQuery("insert into complaint_categories (id, name, description, department_id) "
							+ "values (?1, 'Category', 'Description', 1)")
					.setParameter(1, id)
					.executeUpdate();
		}
	}

	@Test
	void databaseRefusesAComplaintWithAnUnknownCategory() {
		Complaint complaint = Complaint.submit(TITLE, DESCRIPTION, ADDRESS, LATITUDE, LONGITUDE,
				RESIDENT_ID, 999L, NEIGHBOURHOOD_ID, SUBMITTED_AT);

		assertThatThrownBy(() -> complaints.save(complaint))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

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
	void residentQueryReturnsOnlyTheirComplaintsNewestFirst() {
		Long older = stored(RESIDENT_ID, CATEGORY_ID, SUBMITTED_AT);
		Long newer = stored(RESIDENT_ID, OTHER_CATEGORY_ID, FIRST_CHANGE_AT);
		stored(OTHER_RESIDENT_ID, CATEGORY_ID, SECOND_CHANGE_AT);
		clearCache();

		assertThat(complaints.findByResident(RESIDENT_ID, null, 0, 50)).extracting(Complaint::getId)
				.containsExactly(newer, older);
		assertThat(complaints.findByResident(999L, null, 0, 50)).isEmpty();
	}

	@Test
	void sameSubmissionTimeIsOrderedByIdNewestFirst() {
		Long first = stored(RESIDENT_ID, CATEGORY_ID, SUBMITTED_AT);
		Long second = stored(RESIDENT_ID, CATEGORY_ID, SUBMITTED_AT);
		clearCache();

		assertThat(complaints.findByResident(RESIDENT_ID, null, 0, 50)).extracting(Complaint::getId)
				.containsExactly(second, first);
		assertThat(complaints.findByCategories(List.of(CATEGORY_ID), null, 0, 50)).extracting(Complaint::getId)
				.containsExactly(second, first);
	}

	@Test
	void residentQueryFiltersByStatus() {
		Long received = stored(RESIDENT_ID, CATEGORY_ID, SUBMITTED_AT);
		Long resolved = stored(RESIDENT_ID, CATEGORY_ID, FIRST_CHANGE_AT, IN_PROGRESS, RESOLVED);
		clearCache();

		assertThat(complaints.findByResident(RESIDENT_ID, RECEIVED, 0, 50)).extracting(Complaint::getId)
				.containsExactly(received);
		assertThat(complaints.findByResident(RESIDENT_ID, RESOLVED, 0, 50)).extracting(Complaint::getId)
				.containsExactly(resolved);
		assertThat(complaints.findByResident(RESIDENT_ID, REJECTED, 0, 50)).isEmpty();
	}

	@Test
	void categoryQueryReturnsTheComplaintsOfTheGivenCategoriesNewestFirst() {
		Long first = stored(RESIDENT_ID, CATEGORY_ID, SUBMITTED_AT);
		Long second = stored(OTHER_RESIDENT_ID, OTHER_CATEGORY_ID, FIRST_CHANGE_AT, IN_PROGRESS);
		Long third = stored(RESIDENT_ID, CATEGORY_ID, SECOND_CHANGE_AT);
		clearCache();

		assertThat(complaints.findByCategories(List.of(CATEGORY_ID, OTHER_CATEGORY_ID), null, 0, 50))
				.extracting(Complaint::getId).containsExactly(third, second, first);
		assertThat(complaints.findByCategories(List.of(OTHER_CATEGORY_ID), null, 0, 50))
				.extracting(Complaint::getId).containsExactly(second);
		assertThat(complaints.findByCategories(List.of(CATEGORY_ID, OTHER_CATEGORY_ID), IN_PROGRESS, 0, 50))
				.extracting(Complaint::getId).containsExactly(second);
		assertThat(complaints.findByCategories(List.of(UNUSED_CATEGORY_ID), null, 0, 50)).isEmpty();
		assertThat(complaints.findByCategories(List.of(), null, 0, 50)).isEmpty();
	}

	@Test
	void pagesSplitTheListNewestFirstWithoutRepeatingOrSkipping() {
		Long oldest = stored(RESIDENT_ID, CATEGORY_ID, SUBMITTED_AT);
		Long middle = stored(RESIDENT_ID, CATEGORY_ID, FIRST_CHANGE_AT, IN_PROGRESS);
		Long sameTime = stored(RESIDENT_ID, CATEGORY_ID, FIRST_CHANGE_AT);
		Long newest = stored(RESIDENT_ID, CATEGORY_ID, SECOND_CHANGE_AT);
		clearCache();

		assertThat(complaints.findByResident(RESIDENT_ID, null, 0, 3)).extracting(Complaint::getId)
				.containsExactly(newest, sameTime, middle);
		assertThat(complaints.findByResident(RESIDENT_ID, null, 1, 3)).extracting(Complaint::getId)
				.containsExactly(oldest);
		assertThat(complaints.findByResident(RESIDENT_ID, null, 2, 3)).isEmpty();
		assertThat(complaints.findByCategories(List.of(CATEGORY_ID), RECEIVED, 1, 2)).extracting(Complaint::getId)
				.containsExactly(oldest);
	}

	@Test
	void countsGroupByStatusWithinTheResidentOrTheCategories() {
		stored(RESIDENT_ID, CATEGORY_ID, SUBMITTED_AT);
		stored(RESIDENT_ID, OTHER_CATEGORY_ID, FIRST_CHANGE_AT, IN_PROGRESS);
		stored(OTHER_RESIDENT_ID, CATEGORY_ID, SECOND_CHANGE_AT);
		clearCache();

		assertThat(complaints.countByResident(RESIDENT_ID))
				.containsOnly(entry(RECEIVED, 1L), entry(IN_PROGRESS, 1L));
		assertThat(complaints.countByCategories(List.of(CATEGORY_ID))).containsOnly(entry(RECEIVED, 2L));
		assertThat(complaints.countByCategories(List.of())).isEmpty();
	}

	@Test
	void aCategoryHasOpenComplaintsOnlyWhileOneIsReceivedOrInProgress() {
		stored(RESIDENT_ID, CATEGORY_ID, SUBMITTED_AT, IN_PROGRESS, RESOLVED);
		stored(RESIDENT_ID, CATEGORY_ID, FIRST_CHANGE_AT, REJECTED);
		stored(RESIDENT_ID, OTHER_CATEGORY_ID, SECOND_CHANGE_AT);
		clearCache();

		assertThat(complaints.hasOpenInCategory(CATEGORY_ID)).isFalse();
		assertThat(complaints.hasOpenInCategory(OTHER_CATEGORY_ID)).isTrue();

		stored(RESIDENT_ID, CATEGORY_ID, THIRD_CHANGE_AT, IN_PROGRESS);

		assertThat(complaints.hasOpenInCategory(CATEGORY_ID)).isTrue();
	}

	@Test
	void listedComplaintsCarryTheirWholeHistoryInOrder() {
		Long reopened = stored(RESIDENT_ID, CATEGORY_ID, SUBMITTED_AT);
		Complaint complaint = complaints.findById(reopened).orElseThrow();
		complaint.changeStatus(IN_PROGRESS, null, FIRST_CHANGE_AT);
		complaint.changeStatus(RESOLVED, "Lamp replaced", SECOND_CHANGE_AT);
		complaint.changeStatus(IN_PROGRESS, "It went out again", THIRD_CHANGE_AT);
		complaints.save(complaint);
		stored(RESIDENT_ID, CATEGORY_ID, FIRST_CHANGE_AT, IN_PROGRESS);
		clearCache();

		List<Complaint> byResident = complaints.findByResident(RESIDENT_ID, null, 0, 50);
		List<Complaint> byCategory = complaints.findByCategories(List.of(CATEGORY_ID), IN_PROGRESS, 0, 50);

		List<StatusChange> expected = List.of(
				new StatusChange(RECEIVED, IN_PROGRESS, FIRST_CHANGE_AT, null),
				new StatusChange(IN_PROGRESS, RESOLVED, SECOND_CHANGE_AT, "Lamp replaced"),
				new StatusChange(RESOLVED, IN_PROGRESS, THIRD_CHANGE_AT, "It went out again"));
		assertThat(byResident).hasSize(2).last().satisfies(found -> {
			assertThat(found.getId()).isEqualTo(reopened);
			assertThat(found.getStatusChanges()).isEqualTo(expected);
		});
		assertThat(byCategory).hasSize(2).last()
				.extracting(Complaint::getStatusChanges).isEqualTo(expected);
	}

	@Test
	void unknownIdIsNotFound() {
		assertThat(complaints.findById(999_999L)).isEmpty();
	}

	@Test
	void savingComplaintWithUnknownIdFails() {
		Complaint unknown = Complaint.restore(999_999L, TITLE, DESCRIPTION, ADDRESS, LATITUDE, LONGITUDE,
				SUBMITTED_AT, RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, RECEIVED, List.of(),
				null, null, List.of());

		assertThatIllegalArgumentException().isThrownBy(() -> complaints.save(unknown));
	}

	@Test
	void databaseRefusesTitleLongerThan200Characters() {
		ComplaintJpaEntity tooLong = new ComplaintJpaEntity("a".repeat(201), DESCRIPTION, ADDRESS, null, null,
				SUBMITTED_AT, RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, RECEIVED);

		assertThatThrownBy(() -> repository.saveAndFlush(tooLong))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void assignmentResponseAndInternalNotesReadBack() {
		Long id = stored(RESIDENT_ID, CATEGORY_ID, SUBMITTED_AT, IN_PROGRESS, RESOLVED);
		clearCache();

		Complaint complaint = complaints.findById(id).orElseThrow();
		complaint.assignTo(OFFICIAL_ID);
		complaint.respond("The pothole was filled.", THIRD_CHANGE_AT);
		complaint.addInternalNote("Asphalt ordered", OFFICIAL_ID, FIRST_CHANGE_AT);
		complaint.addInternalNote("Crew sent", OTHER_OFFICIAL_ID, SECOND_CHANGE_AT);
		complaints.save(complaint);
		clearCache();

		Complaint found = complaints.findById(id).orElseThrow();
		assertThat(found.getAssignedOfficialId()).isEqualTo(OFFICIAL_ID);
		assertThat(found.getOfficialResponse())
				.isEqualTo(new OfficialResponse("The pothole was filled.", THIRD_CHANGE_AT));
		assertThat(found.getInternalNotes()).containsExactly(
				new InternalNote("Asphalt ordered", FIRST_CHANGE_AT, OFFICIAL_ID),
				new InternalNote("Crew sent", SECOND_CHANGE_AT, OTHER_OFFICIAL_ID));
		assertThat(found.getStatus()).isEqualTo(RESOLVED);
		assertThat(found.getStatusChanges()).hasSize(2);
	}

	@Test
	void reassigningReplacesTheOfficial() {
		Long id = stored(RESIDENT_ID, CATEGORY_ID, SUBMITTED_AT);
		Complaint complaint = complaints.findById(id).orElseThrow();
		complaint.assignTo(OFFICIAL_ID);
		complaints.save(complaint);
		clearCache();

		complaint = complaints.findById(id).orElseThrow();
		complaint.assignTo(OTHER_OFFICIAL_ID);
		complaints.save(complaint);
		clearCache();

		assertThat(complaints.findById(id).orElseThrow().getAssignedOfficialId()).isEqualTo(OTHER_OFFICIAL_ID);
	}

	@Test
	void internalNotesAreOnlyAppended() {
		Long id = stored(RESIDENT_ID, CATEGORY_ID, SUBMITTED_AT);
		Complaint complaint = complaints.findById(id).orElseThrow();
		complaint.addInternalNote("First", OFFICIAL_ID, FIRST_CHANGE_AT);
		complaints.save(complaint);
		clearCache();
		List<Long> before = internalNoteRowIds();

		complaint = complaints.findById(id).orElseThrow();
		complaint.addInternalNote("Second", OFFICIAL_ID, SECOND_CHANGE_AT);
		complaints.save(complaint);
		clearCache();

		List<Long> after = internalNoteRowIds();
		assertThat(after).hasSize(2).startsWith(before.toArray(Long[]::new));
	}

	@Test
	void listsLoadTheInternalNotesOfAllComplaintsInOneExtraQuery() {
		for (int i = 0; i < 3; i++) {
			Long id = stored(RESIDENT_ID, CATEGORY_ID, SUBMITTED_AT.plusSeconds(i), IN_PROGRESS);
			Complaint complaint = complaints.findById(id).orElseThrow();
			complaint.addInternalNote("Note " + i, OFFICIAL_ID, FIRST_CHANGE_AT);
			complaints.save(complaint);
		}
		clearCache();
		Statistics statistics = entityManager.getEntityManager().getEntityManagerFactory()
				.unwrap(SessionFactory.class).getStatistics();
		statistics.setStatisticsEnabled(true);
		statistics.clear();

		List<Complaint> found = complaints.findByResident(RESIDENT_ID, null, 0, 50);

		assertThat(found).hasSize(3).allSatisfy(complaint -> {
			assertThat(complaint.getInternalNotes()).hasSize(1);
			assertThat(complaint.getStatusChanges()).hasSize(1);
		});
		assertThat(statistics.getPrepareStatementCount()).isEqualTo(3);
		statistics.setStatisticsEnabled(false);
	}

	@Test
	void databaseRefusesInternalNoteLongerThanTheLimit() {
		ComplaintJpaEntity entity = new ComplaintJpaEntity(TITLE, DESCRIPTION, ADDRESS, null, null,
				SUBMITTED_AT, RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, RECEIVED);
		entity.addInternalNote("n".repeat(InternalNote.TEXT_MAX_LENGTH + 1), FIRST_CHANGE_AT, OFFICIAL_ID);

		assertThatThrownBy(() -> repository.saveAndFlush(entity))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	private List<Long> internalNoteRowIds() {
		return entityManager.getEntityManager()
				.createQuery("select n.id from InternalNoteJpaEntity n order by n.id", Long.class)
				.getResultList();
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

	private Long stored(Long residentId, Long categoryId, Instant submittedAt, ComplaintStatus... steps) {
		Complaint complaint = Complaint.submit(TITLE, DESCRIPTION, ADDRESS, LATITUDE, LONGITUDE,
				residentId, categoryId, NEIGHBOURHOOD_ID, submittedAt);
		for (ComplaintStatus step : steps) {
			complaint.changeStatus(step, null, SECOND_CHANGE_AT);
		}
		return complaints.save(complaint).getId();
	}

	private static Complaint submitted(Double latitude, Double longitude) {
		return Complaint.submit(TITLE, DESCRIPTION, ADDRESS, latitude, longitude,
				RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, SUBMITTED_AT);
	}
}
