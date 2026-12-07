package com.ekolagja.eko_lagja.complaints.adapter.out.persistence;

import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.IN_PROGRESS;
import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.RECEIVED;
import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.RESOLVED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.groups.Tuple.tuple;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.ekolagja.eko_lagja.complaints.domain.Complaint;
import com.ekolagja.eko_lagja.complaints.domain.OfficialResponse;
import com.ekolagja.eko_lagja.complaints.domain.StatusChange;

class ComplaintMapperTest {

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

	@Test
	void newComplaintBecomesEntityWithEveryField() {
		ComplaintJpaEntity entity = ComplaintMapper.toNewEntity(submitted(LATITUDE, LONGITUDE));

		assertThat(entity.getId()).isNull();
		assertThat(entity.getTitle()).isEqualTo(TITLE);
		assertThat(entity.getDescription()).isEqualTo(DESCRIPTION);
		assertThat(entity.getAddress()).isEqualTo(ADDRESS);
		assertThat(entity.getLatitude()).isEqualTo(LATITUDE);
		assertThat(entity.getLongitude()).isEqualTo(LONGITUDE);
		assertThat(entity.getSubmittedAt()).isEqualTo(SUBMITTED_AT);
		assertThat(entity.getResidentId()).isEqualTo(RESIDENT_ID);
		assertThat(entity.getCategoryId()).isEqualTo(CATEGORY_ID);
		assertThat(entity.getNeighbourhoodId()).isEqualTo(NEIGHBOURHOOD_ID);
		assertThat(entity.getStatus()).isEqualTo(RECEIVED);
		assertThat(entity.getStatusChanges()).isEmpty();
	}

	@Test
	void missingPinStaysEmpty() {
		ComplaintJpaEntity entity = ComplaintMapper.toNewEntity(submitted(null, null));

		assertThat(entity.getLatitude()).isNull();
		assertThat(entity.getLongitude()).isNull();
	}

	@Test
	void statusChangesBecomeRowsInOrder() {
		Complaint complaint = submitted(LATITUDE, LONGITUDE);
		complaint.changeStatus(IN_PROGRESS, null, FIRST_CHANGE_AT);
		complaint.changeStatus(RESOLVED, "Pothole filled", SECOND_CHANGE_AT);

		ComplaintJpaEntity entity = ComplaintMapper.toNewEntity(complaint);

		assertThat(entity.getStatus()).isEqualTo(RESOLVED);
		assertThat(entity.getStatusChanges())
				.extracting(StatusChangeJpaEntity::getFromStatus, StatusChangeJpaEntity::getToStatus,
						StatusChangeJpaEntity::getChangedAt, StatusChangeJpaEntity::getNote)
				.containsExactly(
						tuple(RECEIVED, IN_PROGRESS, FIRST_CHANGE_AT, null),
						tuple(IN_PROGRESS, RESOLVED, SECOND_CHANGE_AT, "Pothole filled"));
		assertThat(entity.getStatusChanges())
				.allSatisfy(row -> assertThat(row.getComplaint()).isSameAs(entity));
	}

	@Test
	void entityBecomesComplaintWithIdAndHistory() {
		ComplaintJpaEntity entity = new ComplaintJpaEntity(TITLE, DESCRIPTION, ADDRESS, LATITUDE, LONGITUDE,
				SUBMITTED_AT, RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, RESOLVED);
		entity.addStatusChange(RECEIVED, IN_PROGRESS, FIRST_CHANGE_AT, null);
		entity.addStatusChange(IN_PROGRESS, RESOLVED, SECOND_CHANGE_AT, "Pothole filled");
		ReflectionTestUtils.setField(entity, "id", 42L);

		Complaint complaint = ComplaintMapper.toDomain(entity);

		assertThat(complaint.getId()).isEqualTo(42L);
		assertThat(complaint.getTitle()).isEqualTo(TITLE);
		assertThat(complaint.getDescription()).isEqualTo(DESCRIPTION);
		assertThat(complaint.getAddress()).isEqualTo(ADDRESS);
		assertThat(complaint.getLatitude()).isEqualTo(LATITUDE);
		assertThat(complaint.getLongitude()).isEqualTo(LONGITUDE);
		assertThat(complaint.getSubmittedAt()).isEqualTo(SUBMITTED_AT);
		assertThat(complaint.getResidentId()).isEqualTo(RESIDENT_ID);
		assertThat(complaint.getCategoryId()).isEqualTo(CATEGORY_ID);
		assertThat(complaint.getNeighbourhoodId()).isEqualTo(NEIGHBOURHOOD_ID);
		assertThat(complaint.getStatus()).isEqualTo(RESOLVED);
		assertThat(complaint.getStatusChanges()).containsExactly(
				new StatusChange(RECEIVED, IN_PROGRESS, FIRST_CHANGE_AT, null),
				new StatusChange(IN_PROGRESS, RESOLVED, SECOND_CHANGE_AT, "Pothole filled"));
	}

	@Test
	void updateAddsOnlyNewStatusChangesAndKeepsStoredRows() {
		ComplaintJpaEntity entity = storedEntityInProgress();
		StatusChangeJpaEntity storedRow = entity.getStatusChanges().get(0);
		Complaint complaint = ComplaintMapper.toDomain(entity);
		complaint.changeStatus(RESOLVED, "Pothole filled", SECOND_CHANGE_AT);

		ComplaintMapper.updateEntity(entity, complaint);

		assertThat(entity.getStatus()).isEqualTo(RESOLVED);
		assertThat(entity.getStatusChanges()).hasSize(2);
		assertThat(entity.getStatusChanges().get(0)).isSameAs(storedRow);
		assertThat(entity.getStatusChanges().get(1).getToStatus()).isEqualTo(RESOLVED);
		assertThat(entity.getStatusChanges().get(1).getNote()).isEqualTo("Pothole filled");
	}

	@Test
	void updateWithoutNewChangesAddsNothing() {
		ComplaintJpaEntity entity = storedEntityInProgress();
		Complaint complaint = ComplaintMapper.toDomain(entity);

		ComplaintMapper.updateEntity(entity, complaint);

		assertThat(entity.getStatus()).isEqualTo(IN_PROGRESS);
		assertThat(entity.getStatusChanges()).hasSize(1);
	}

	@Test
	void updateRefusesHistoryShorterThanStored() {
		ComplaintJpaEntity entity = storedEntityInProgress();
		Complaint older = Complaint.restore(42L, TITLE, DESCRIPTION, ADDRESS, LATITUDE, LONGITUDE,
				SUBMITTED_AT, RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, RECEIVED, List.of(),
				null, null, List.of());

		assertThatIllegalStateException().isThrownBy(() -> ComplaintMapper.updateEntity(entity, older));
		assertThat(entity.getStatus()).isEqualTo(IN_PROGRESS);
		assertThat(entity.getStatusChanges()).hasSize(1);
	}

	@Test
	void updateAddsOnlyNewInternalNotesAndSetsTheOfficialAndResponse() {
		ComplaintJpaEntity entity = storedEntityInProgress();
		entity.addInternalNote("Asphalt ordered", FIRST_CHANGE_AT, 21L);
		Complaint complaint = ComplaintMapper.toDomain(entity);
		complaint.addInternalNote("Crew sent", 22L, FIRST_CHANGE_AT.plusSeconds(60));
		complaint.assignTo(22L);
		complaint.changeStatus(RESOLVED, null, FIRST_CHANGE_AT.plusSeconds(120));
		complaint.respond("Filled.", FIRST_CHANGE_AT.plusSeconds(180));

		ComplaintMapper.updateEntity(entity, complaint);

		assertThat(entity.getInternalNotes()).extracting(InternalNoteJpaEntity::getText)
				.containsExactly("Asphalt ordered", "Crew sent");
		assertThat(entity.getAssignedOfficialId()).isEqualTo(22L);
		assertThat(entity.getResponseText()).isEqualTo("Filled.");
		assertThat(entity.getRespondedAt()).isEqualTo(FIRST_CHANGE_AT.plusSeconds(180));
	}

	@Test
	void updateRefusesFewerInternalNotesThanStored() {
		ComplaintJpaEntity entity = storedEntityInProgress();
		entity.addInternalNote("Asphalt ordered", FIRST_CHANGE_AT, 21L);
		Complaint withoutNotes = Complaint.restore(42L, TITLE, DESCRIPTION, ADDRESS, LATITUDE, LONGITUDE,
				SUBMITTED_AT, RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, IN_PROGRESS,
				List.of(new StatusChange(RECEIVED, IN_PROGRESS, FIRST_CHANGE_AT, null)), null, null, List.of());

		assertThatIllegalStateException().isThrownBy(() -> ComplaintMapper.updateEntity(entity, withoutNotes));
		assertThat(entity.getInternalNotes()).hasSize(1);
	}

	@Test
	void updateNeverChangesAStoredResponse() {
		ComplaintJpaEntity entity = storedEntityInProgress();
		entity.setResponse("Filled.", FIRST_CHANGE_AT);
		Complaint other = Complaint.restore(42L, TITLE, DESCRIPTION, ADDRESS, LATITUDE, LONGITUDE,
				SUBMITTED_AT, RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, IN_PROGRESS,
				List.of(new StatusChange(RECEIVED, IN_PROGRESS, FIRST_CHANGE_AT, null)), null,
				new OfficialResponse("Something else.", FIRST_CHANGE_AT), List.of());

		assertThatIllegalStateException().isThrownBy(() -> ComplaintMapper.updateEntity(entity, other));
		assertThat(entity.getResponseText()).isEqualTo("Filled.");
	}

	private static Complaint submitted(Double latitude, Double longitude) {
		return Complaint.submit(TITLE, DESCRIPTION, ADDRESS, latitude, longitude,
				RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, SUBMITTED_AT);
	}

	private static ComplaintJpaEntity storedEntityInProgress() {
		ComplaintJpaEntity entity = new ComplaintJpaEntity(TITLE, DESCRIPTION, ADDRESS, LATITUDE, LONGITUDE,
				SUBMITTED_AT, RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, IN_PROGRESS);
		entity.addStatusChange(RECEIVED, IN_PROGRESS, FIRST_CHANGE_AT, null);
		ReflectionTestUtils.setField(entity, "id", 42L);
		return entity;
	}
}
