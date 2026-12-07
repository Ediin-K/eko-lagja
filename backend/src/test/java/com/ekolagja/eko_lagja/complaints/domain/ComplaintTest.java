package com.ekolagja.eko_lagja.complaints.domain;

import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.IN_PROGRESS;
import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.RECEIVED;
import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.REJECTED;
import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.RESOLVED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import com.ekolagja.eko_lagja.complaints.domain.InvalidComplaintException.Reason;

class ComplaintTest {

	private static final String TITLE = "Pothole on Rruga B";
	private static final String DESCRIPTION = "A deep pothole in front of number 12.";
	private static final String ADDRESS = "Rruga B 12";
	private static final Double LATITUDE = 42.6629;
	private static final Double LONGITUDE = 21.1655;
	private static final Long RESIDENT_ID = 7L;
	private static final Long CATEGORY_ID = 2L;
	private static final Long NEIGHBOURHOOD_ID = 5L;
	private static final Instant SUBMITTED_AT = Instant.parse("2026-11-19T09:00:00Z");
	private static final Instant SETUP_AT = Instant.parse("2026-11-19T12:00:00Z");
	private static final Instant CHANGED_AT = Instant.parse("2026-11-20T10:30:00Z");
	private static final Long OFFICIAL_ID = 21L;
	private static final Long OTHER_OFFICIAL_ID = 22L;

	@Test
	void newComplaintIsReceivedWithEmptyHistory() {
		Complaint complaint = newComplaint();

		assertThat(complaint.getStatus()).isEqualTo(RECEIVED);
		assertThat(complaint.getStatusChanges()).isEmpty();
		assertThat(complaint.getId()).isNull();
		assertThat(complaint.getTitle()).isEqualTo(TITLE);
		assertThat(complaint.getDescription()).isEqualTo(DESCRIPTION);
		assertThat(complaint.getAddress()).isEqualTo(ADDRESS);
		assertThat(complaint.getLatitude()).isEqualTo(LATITUDE);
		assertThat(complaint.getLongitude()).isEqualTo(LONGITUDE);
		assertThat(complaint.getSubmittedAt()).isEqualTo(SUBMITTED_AT);
		assertThat(complaint.getResidentId()).isEqualTo(RESIDENT_ID);
		assertThat(complaint.getCategoryId()).isEqualTo(CATEGORY_ID);
		assertThat(complaint.getNeighbourhoodId()).isEqualTo(NEIGHBOURHOOD_ID);
	}

	@Test
	void titleDescriptionAndAddressMustNotBeBlank() {
		assertThatIllegalArgumentException().isThrownBy(() -> Complaint.submit(
				" ", DESCRIPTION, ADDRESS, null, null, RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, SUBMITTED_AT));
		assertThatIllegalArgumentException().isThrownBy(() -> Complaint.submit(
				TITLE, null, ADDRESS, null, null, RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, SUBMITTED_AT));
		assertThatIllegalArgumentException().isThrownBy(() -> Complaint.submit(
				TITLE, DESCRIPTION, "", null, null, RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, SUBMITTED_AT));
	}

	@Test
	void residentCategoryNeighbourhoodAndTimeAreRequired() {
		assertThatNullPointerException().isThrownBy(() -> Complaint.submit(
				TITLE, DESCRIPTION, ADDRESS, null, null, null, CATEGORY_ID, NEIGHBOURHOOD_ID, SUBMITTED_AT));
		assertThatNullPointerException().isThrownBy(() -> Complaint.submit(
				TITLE, DESCRIPTION, ADDRESS, null, null, RESIDENT_ID, null, NEIGHBOURHOOD_ID, SUBMITTED_AT));
		assertThatNullPointerException().isThrownBy(() -> Complaint.submit(
				TITLE, DESCRIPTION, ADDRESS, null, null, RESIDENT_ID, CATEGORY_ID, null, SUBMITTED_AT));
		assertThatNullPointerException().isThrownBy(() -> Complaint.submit(
				TITLE, DESCRIPTION, ADDRESS, null, null, RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, null));
	}

	@Test
	void mapPinIsOptional() {
		Complaint complaint = Complaint.submit(
				TITLE, DESCRIPTION, ADDRESS, null, null, RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, SUBMITTED_AT);

		assertThat(complaint.getLatitude()).isNull();
		assertThat(complaint.getLongitude()).isNull();
	}

	@Test
	void latitudeAndLongitudeComeTogether() {
		assertThatIllegalArgumentException().isThrownBy(() -> Complaint.submit(
				TITLE, DESCRIPTION, ADDRESS, LATITUDE, null, RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, SUBMITTED_AT));
		assertThatIllegalArgumentException().isThrownBy(() -> Complaint.submit(
				TITLE, DESCRIPTION, ADDRESS, null, LONGITUDE, RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, SUBMITTED_AT));
	}

	@ParameterizedTest(name = "latitude {0}, longitude {1}")
	@CsvSource({
		"90.1,  21.1655",
		"-90.1, 21.1655",
		"42.66, 180.1",
		"42.66, -180.1",
		"NaN,   21.1655"
	})
	void mapPinMustBeOnTheMap(Double latitude, Double longitude) {
		assertThatIllegalArgumentException().isThrownBy(() -> Complaint.submit(
				TITLE, DESCRIPTION, ADDRESS, latitude, longitude, RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, SUBMITTED_AT));
	}

	@ParameterizedTest(name = "{0} -> {1}")
	@CsvSource({
		"RECEIVED,    IN_PROGRESS",
		"RECEIVED,    REJECTED",
		"IN_PROGRESS, RESOLVED",
		"IN_PROGRESS, REJECTED",
		"RESOLVED,    IN_PROGRESS",
		"REJECTED,    IN_PROGRESS"
	})
	void allowedChangeUpdatesStatusAndRecordsIt(ComplaintStatus from, ComplaintStatus to) {
		Complaint complaint = complaintIn(from);
		int historySizeBefore = complaint.getStatusChanges().size();

		StatusChange change = complaint.changeStatus(to, "Reason", CHANGED_AT);

		assertThat(complaint.getStatus()).isEqualTo(to);
		assertThat(change).isEqualTo(new StatusChange(from, to, CHANGED_AT, "Reason"));
		assertThat(complaint.getStatusChanges())
				.hasSize(historySizeBefore + 1)
				.endsWith(change);
	}

	@ParameterizedTest(name = "{0} -> {1}")
	@CsvSource({
		"RECEIVED,    RECEIVED",
		"RECEIVED,    RESOLVED",
		"IN_PROGRESS, RECEIVED",
		"IN_PROGRESS, IN_PROGRESS",
		"RESOLVED,    RECEIVED",
		"RESOLVED,    RESOLVED",
		"RESOLVED,    REJECTED",
		"REJECTED,    RECEIVED",
		"REJECTED,    RESOLVED",
		"REJECTED,    REJECTED"
	})
	void forbiddenChangeIsRefusedAndChangesNothing(ComplaintStatus from, ComplaintStatus to) {
		Complaint complaint = complaintIn(from);
		List<StatusChange> historyBefore = complaint.getStatusChanges();

		assertThatThrownBy(() -> complaint.changeStatus(to, "Reason", CHANGED_AT))
				.isInstanceOf(StatusChangeNotAllowedException.class)
				.hasFieldOrPropertyWithValue("fromStatus", from)
				.hasFieldOrPropertyWithValue("toStatus", to);

		assertThat(complaint.getStatus()).isEqualTo(from);
		assertThat(complaint.getStatusChanges()).isEqualTo(historyBefore);
	}

	@ParameterizedTest(name = "{0} -> IN_PROGRESS with note [{1}]")
	@CsvSource(value = {
		"RESOLVED, NULL",
		"RESOLVED, ''",
		"RESOLVED, '   '",
		"REJECTED, NULL",
		"REJECTED, ''",
		"REJECTED, '   '"
	}, nullValues = "NULL")
	void reopeningWithoutNoteIsRefusedAndChangesNothing(ComplaintStatus closed, String note) {
		Complaint complaint = complaintIn(closed);
		List<StatusChange> historyBefore = complaint.getStatusChanges();

		assertThatThrownBy(() -> complaint.changeStatus(IN_PROGRESS, note, CHANGED_AT))
				.isInstanceOf(ReopenNoteRequiredException.class)
				.hasFieldOrPropertyWithValue("fromStatus", closed);

		assertThat(complaint.getStatus()).isEqualTo(closed);
		assertThat(complaint.getStatusChanges()).isEqualTo(historyBefore);
	}

	@ParameterizedTest(name = "{0} -> {1}")
	@CsvSource({
		"RECEIVED,    IN_PROGRESS",
		"RECEIVED,    REJECTED",
		"IN_PROGRESS, RESOLVED",
		"IN_PROGRESS, REJECTED"
	})
	void changesOtherThanReopeningNeedNoNote(ComplaintStatus from, ComplaintStatus to) {
		Complaint complaint = complaintIn(from);

		StatusChange change = complaint.changeStatus(to, null, CHANGED_AT);

		assertThat(complaint.getStatus()).isEqualTo(to);
		assertThat(change.note()).isNull();
	}

	@Test
	void tooLongNoteIsRefusedAndChangesNothing() {
		Complaint complaint = complaintIn(RESOLVED);
		List<StatusChange> historyBefore = complaint.getStatusChanges();

		assertInvalid("note", Reason.TOO_LONG,
				() -> complaint.changeStatus(IN_PROGRESS, "n".repeat(StatusChange.NOTE_MAX_LENGTH + 1), CHANGED_AT));

		assertThat(complaint.getStatus()).isEqualTo(RESOLVED);
		assertThat(complaint.getStatusChanges()).isEqualTo(historyBefore);
	}

	@Test
	void historyKeepsEveryChangeInOrder() {
		Complaint complaint = newComplaint();
		Instant first = Instant.parse("2026-11-19T10:00:00Z");
		Instant second = Instant.parse("2026-11-20T10:00:00Z");
		Instant third = Instant.parse("2026-11-21T10:00:00Z");
		Instant fourth = Instant.parse("2026-11-22T10:00:00Z");

		complaint.changeStatus(IN_PROGRESS, null, first);
		complaint.changeStatus(RESOLVED, "Pothole filled", second);
		complaint.changeStatus(IN_PROGRESS, "Closed by mistake, the hole is still there", third);
		complaint.changeStatus(RESOLVED, null, fourth);

		assertThat(complaint.getStatusChanges()).containsExactly(
				new StatusChange(RECEIVED, IN_PROGRESS, first, null),
				new StatusChange(IN_PROGRESS, RESOLVED, second, "Pothole filled"),
				new StatusChange(RESOLVED, IN_PROGRESS, third, "Closed by mistake, the hole is still there"),
				new StatusChange(IN_PROGRESS, RESOLVED, fourth, null));
	}

	@Test
	void historyCannotBeChangedFromOutside() {
		Complaint complaint = newComplaint();
		StatusChange fake = new StatusChange(RECEIVED, RESOLVED, CHANGED_AT, null);

		assertThatThrownBy(() -> complaint.getStatusChanges().add(fake))
				.isInstanceOf(UnsupportedOperationException.class);
		assertThat(complaint.getStatusChanges()).isEmpty();
	}

	@Test
	void restoreKeepsIdStatusAndHistory() {
		List<StatusChange> history = List.of(
				new StatusChange(RECEIVED, IN_PROGRESS, SETUP_AT, null),
				new StatusChange(IN_PROGRESS, RESOLVED, CHANGED_AT, "Pothole filled"));

		Complaint complaint = restore(42L, RESOLVED, history);

		assertThat(complaint.getId()).isEqualTo(42L);
		assertThat(complaint.getStatus()).isEqualTo(RESOLVED);
		assertThat(complaint.getStatusChanges()).isEqualTo(history);
		assertThat(complaint.getTitle()).isEqualTo(TITLE);
		assertThat(complaint.getDescription()).isEqualTo(DESCRIPTION);
		assertThat(complaint.getAddress()).isEqualTo(ADDRESS);
		assertThat(complaint.getLatitude()).isEqualTo(LATITUDE);
		assertThat(complaint.getLongitude()).isEqualTo(LONGITUDE);
		assertThat(complaint.getSubmittedAt()).isEqualTo(SUBMITTED_AT);
		assertThat(complaint.getResidentId()).isEqualTo(RESIDENT_ID);
		assertThat(complaint.getCategoryId()).isEqualTo(CATEGORY_ID);
		assertThat(complaint.getNeighbourhoodId()).isEqualTo(NEIGHBOURHOOD_ID);
	}

	@Test
	void restoredComplaintFollowsTheSameRules() {
		Complaint complaint = restore(42L, RESOLVED, List.of(
				new StatusChange(RECEIVED, IN_PROGRESS, SETUP_AT, null),
				new StatusChange(IN_PROGRESS, RESOLVED, SETUP_AT, null)));

		assertThatThrownBy(() -> complaint.changeStatus(REJECTED, "Reason", CHANGED_AT))
				.isInstanceOf(StatusChangeNotAllowedException.class);
		assertThatThrownBy(() -> complaint.changeStatus(IN_PROGRESS, null, CHANGED_AT))
				.isInstanceOf(ReopenNoteRequiredException.class);

		complaint.changeStatus(IN_PROGRESS, "Not fixed after all", CHANGED_AT);

		assertThat(complaint.getStatus()).isEqualTo(IN_PROGRESS);
		assertThat(complaint.getStatusChanges()).hasSize(3);
	}

	@Test
	void restoreKeepsItsOwnCopyOfTheHistory() {
		List<StatusChange> history = new ArrayList<>(List.of(
				new StatusChange(RECEIVED, IN_PROGRESS, SETUP_AT, null)));
		Complaint complaint = restore(42L, IN_PROGRESS, history);

		history.add(new StatusChange(IN_PROGRESS, RESOLVED, CHANGED_AT, null));

		assertThat(complaint.getStatusChanges()).hasSize(1);
	}

	@Test
	void restoreNeedsIdStatusAndHistory() {
		assertThatNullPointerException().isThrownBy(() -> restore(null, RECEIVED, List.of()));
		assertThatNullPointerException().isThrownBy(() -> restore(42L, null, List.of()));
		assertThatNullPointerException().isThrownBy(() -> restore(42L, RECEIVED, null));
	}

	@Test
	void restoreChecksTheSameFieldsAsSubmit() {
		assertThatIllegalArgumentException().isThrownBy(() -> Complaint.restore(42L,
				" ", DESCRIPTION, ADDRESS, LATITUDE, LONGITUDE, SUBMITTED_AT,
				RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, RECEIVED, List.of(), null, null, List.of()));
		assertThatIllegalArgumentException().isThrownBy(() -> Complaint.restore(42L,
				TITLE, DESCRIPTION, ADDRESS, LATITUDE, null, SUBMITTED_AT,
				RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, RECEIVED, List.of(), null, null, List.of()));
		assertThatNullPointerException().isThrownBy(() -> Complaint.restore(42L,
				TITLE, DESCRIPTION, ADDRESS, LATITUDE, LONGITUDE, SUBMITTED_AT,
				null, CATEGORY_ID, NEIGHBOURHOOD_ID, RECEIVED, List.of(), null, null, List.of()));
	}

	@Test
	void restoreRefusesStatusThatDoesNotMatchTheHistory() {
		assertThatIllegalArgumentException().isThrownBy(() -> restore(42L, IN_PROGRESS, List.of()));
		assertThatIllegalArgumentException().isThrownBy(() -> restore(42L, RESOLVED, List.of(
				new StatusChange(RECEIVED, IN_PROGRESS, SETUP_AT, null))));
	}

	@Test
	void restoreRefusesBrokenHistory() {
		assertThatIllegalArgumentException().isThrownBy(() -> restore(42L, RESOLVED, List.of(
				new StatusChange(IN_PROGRESS, RESOLVED, SETUP_AT, null))));
		assertThatIllegalArgumentException().isThrownBy(() -> restore(42L, RESOLVED, List.of(
				new StatusChange(RECEIVED, IN_PROGRESS, SETUP_AT, null),
				new StatusChange(RECEIVED, REJECTED, SETUP_AT, null),
				new StatusChange(IN_PROGRESS, RESOLVED, CHANGED_AT, null))));
	}

	@Test
	void textUpToTheLimitIsAccepted() {
		Complaint complaint = Complaint.submit("t".repeat(Complaint.TITLE_MAX_LENGTH),
				"d".repeat(Complaint.DESCRIPTION_MAX_LENGTH), "a".repeat(Complaint.ADDRESS_MAX_LENGTH),
				null, null, RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, SUBMITTED_AT);

		assertThat(complaint.getTitle()).hasSize(200);
		assertThat(complaint.getDescription()).hasSize(4000);
		assertThat(complaint.getAddress()).hasSize(255);
	}

	@ParameterizedTest(name = "{0}")
	@CsvSource({
		"title,       201, 1,    1",
		"description, 1,   4001, 1",
		"address,     1,   1,    256"
	})
	void textLongerThanTheLimitNamesItsField(String field, int titleLength, int descriptionLength,
			int addressLength) {
		assertInvalid(field, Reason.TOO_LONG, () -> Complaint.submit("t".repeat(titleLength),
				"d".repeat(descriptionLength), "a".repeat(addressLength), null, null,
				RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, SUBMITTED_AT));
	}

	@Test
	void blankTextNamesTheMissingField() {
		assertInvalid("title", Reason.MISSING, () -> Complaint.submit(
				" ", DESCRIPTION, ADDRESS, null, null, RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, SUBMITTED_AT));
		assertInvalid("description", Reason.MISSING, () -> Complaint.submit(
				TITLE, null, ADDRESS, null, null, RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, SUBMITTED_AT));
		assertInvalid("address", Reason.MISSING, () -> Complaint.submit(
				TITLE, DESCRIPTION, "", null, null, RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, SUBMITTED_AT));
	}

	@Test
	void wrongMapPinNamesTheLocation() {
		assertInvalid("location", Reason.INVALID, () -> Complaint.submit(
				TITLE, DESCRIPTION, ADDRESS, LATITUDE, null, RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, SUBMITTED_AT));
		assertInvalid("location", Reason.INVALID, () -> Complaint.submit(
				TITLE, DESCRIPTION, ADDRESS, 90.1, LONGITUDE, RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, SUBMITTED_AT));
	}

	@Test
	void newComplaintHasNoOfficialNoResponseAndNoNotes() {
		Complaint complaint = newComplaint();

		assertThat(complaint.getAssignedOfficialId()).isNull();
		assertThat(complaint.getOfficialResponse()).isNull();
		assertThat(complaint.getInternalNotes()).isEmpty();
	}

	@Test
	void assignToStoresTheOfficialAndReplacesAnEarlierOne() {
		Complaint complaint = complaintIn(IN_PROGRESS);

		complaint.assignTo(OFFICIAL_ID);
		assertThat(complaint.getAssignedOfficialId()).isEqualTo(OFFICIAL_ID);

		complaint.assignTo(OTHER_OFFICIAL_ID);
		assertThat(complaint.getAssignedOfficialId()).isEqualTo(OTHER_OFFICIAL_ID);
		assertThat(complaint.getStatus()).isEqualTo(IN_PROGRESS);
		assertThat(complaint.getStatusChanges()).hasSize(1);
	}

	@Test
	void assignToNeedsAnOfficialAndKeepsTheEarlierOne() {
		Complaint complaint = newComplaint();
		complaint.assignTo(OFFICIAL_ID);

		assertInvalid("officialId", Reason.MISSING, () -> complaint.assignTo(null));

		assertThat(complaint.getAssignedOfficialId()).isEqualTo(OFFICIAL_ID);
	}

	@ParameterizedTest
	@EnumSource(value = ComplaintStatus.class, names = { "RESOLVED", "REJECTED" })
	void closedComplaintGetsTheFinalResponse(ComplaintStatus status) {
		Complaint complaint = complaintIn(status);

		OfficialResponse response = complaint.respond("  The light was replaced.  ", CHANGED_AT);

		assertThat(response).isEqualTo(new OfficialResponse("The light was replaced.", CHANGED_AT));
		assertThat(complaint.getOfficialResponse()).isEqualTo(response);
		assertThat(complaint.getStatus()).isEqualTo(status);
		assertThat(complaint.getStatusChanges()).hasSize(status == RESOLVED ? 2 : 1);
	}

	@ParameterizedTest
	@EnumSource(value = ComplaintStatus.class, names = { "RECEIVED", "IN_PROGRESS" })
	void openComplaintGetsNoResponse(ComplaintStatus status) {
		Complaint complaint = complaintIn(status);

		assertResponseNotAllowed(ResponseNotAllowedException.Reason.NOT_CLOSED,
				() -> complaint.respond("Too early", CHANGED_AT));
		assertResponseNotAllowed(ResponseNotAllowedException.Reason.NOT_CLOSED,
				() -> complaint.respond(" ", CHANGED_AT));

		assertThat(complaint.getOfficialResponse()).isNull();
		assertThat(complaint.getStatus()).isEqualTo(status);
	}

	@Test
	void secondResponseIsRefusedAndTheFirstStays() {
		Complaint complaint = complaintIn(RESOLVED);
		OfficialResponse first = complaint.respond("Fixed.", SETUP_AT);

		assertResponseNotAllowed(ResponseNotAllowedException.Reason.ALREADY_RESPONDED,
				() -> complaint.respond("Fixed again.", CHANGED_AT));

		assertThat(complaint.getOfficialResponse()).isEqualTo(first);
	}

	@Test
	void responseStaysAfterReopeningAndThereIsNeverASecondOne() {
		Complaint complaint = complaintIn(RESOLVED);
		OfficialResponse first = complaint.respond("Fixed.", SETUP_AT);
		complaint.changeStatus(IN_PROGRESS, "Broken again", CHANGED_AT);

		assertThat(complaint.getOfficialResponse()).isEqualTo(first);
		assertResponseNotAllowed(ResponseNotAllowedException.Reason.NOT_CLOSED,
				() -> complaint.respond("Still working on it", CHANGED_AT));

		complaint.changeStatus(RESOLVED, null, CHANGED_AT);
		assertResponseNotAllowed(ResponseNotAllowedException.Reason.ALREADY_RESPONDED,
				() -> complaint.respond("Fixed for good.", CHANGED_AT));
		assertThat(complaint.getOfficialResponse()).isEqualTo(first);
	}

	@Test
	void invalidResponseTextChangesNothing() {
		Complaint complaint = complaintIn(REJECTED);

		assertInvalid("text", Reason.MISSING, () -> complaint.respond("  ", CHANGED_AT));
		assertInvalid("text", Reason.TOO_LONG,
				() -> complaint.respond("r".repeat(OfficialResponse.TEXT_MAX_LENGTH + 1), CHANGED_AT));
		assertThatNullPointerException().isThrownBy(() -> complaint.respond("Outside our responsibility.", null));

		assertThat(complaint.getOfficialResponse()).isNull();
		assertThat(complaint.respond("Outside our responsibility.", CHANGED_AT)).isNotNull();
	}

	@ParameterizedTest
	@EnumSource(ComplaintStatus.class)
	void internalNotesAreAddedInOrderInEveryStatus(ComplaintStatus status) {
		Complaint complaint = complaintIn(status);

		InternalNote first = complaint.addInternalNote("Called the contractor", OFFICIAL_ID, SETUP_AT);
		InternalNote second = complaint.addInternalNote(" Contractor comes Monday ", OTHER_OFFICIAL_ID, CHANGED_AT);

		assertThat(first).isEqualTo(new InternalNote("Called the contractor", SETUP_AT, OFFICIAL_ID));
		assertThat(complaint.getInternalNotes()).containsExactly(first,
				new InternalNote("Contractor comes Monday", CHANGED_AT, OTHER_OFFICIAL_ID));
		assertThat(second.text()).isEqualTo("Contractor comes Monday");
		assertThat(complaint.getStatus()).isEqualTo(status);
	}

	@Test
	void invalidInternalNoteAddsNothing() {
		Complaint complaint = newComplaint();

		assertInvalid("text", Reason.MISSING, () -> complaint.addInternalNote(null, OFFICIAL_ID, CHANGED_AT));
		assertInvalid("text", Reason.TOO_LONG, () -> complaint.addInternalNote(
				"n".repeat(InternalNote.TEXT_MAX_LENGTH + 1), OFFICIAL_ID, CHANGED_AT));
		assertThatNullPointerException().isThrownBy(() -> complaint.addInternalNote("Note", null, CHANGED_AT));
		assertThatNullPointerException().isThrownBy(() -> complaint.addInternalNote("Note", OFFICIAL_ID, null));

		assertThat(complaint.getInternalNotes()).isEmpty();
	}

	@Test
	void internalNotesCannotBeChangedFromOutside() {
		Complaint complaint = newComplaint();
		complaint.addInternalNote("Called the contractor", OFFICIAL_ID, SETUP_AT);

		assertThatThrownBy(() -> complaint.getInternalNotes().clear())
				.isInstanceOf(UnsupportedOperationException.class);
		assertThat(complaint.getInternalNotes()).hasSize(1);
	}

	@Test
	void restoreKeepsTheOfficialTheResponseAndItsOwnCopyOfTheNotes() {
		OfficialResponse response = new OfficialResponse("Fixed.", CHANGED_AT);
		List<InternalNote> notes = new ArrayList<>(List.of(new InternalNote("Called the contractor", SETUP_AT,
				OFFICIAL_ID)));

		Complaint complaint = Complaint.restore(42L, TITLE, DESCRIPTION, ADDRESS, LATITUDE, LONGITUDE,
				SUBMITTED_AT, RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, IN_PROGRESS,
				List.of(new StatusChange(RECEIVED, IN_PROGRESS, SETUP_AT, null)), OTHER_OFFICIAL_ID, response, notes);
		notes.add(new InternalNote("Later note", CHANGED_AT, OFFICIAL_ID));

		assertThat(complaint.getAssignedOfficialId()).isEqualTo(OTHER_OFFICIAL_ID);
		assertThat(complaint.getOfficialResponse()).isEqualTo(response);
		assertThat(complaint.getInternalNotes()).containsExactly(
				new InternalNote("Called the contractor", SETUP_AT, OFFICIAL_ID));
	}

	@Test
	void restoreNeedsTheNoteList() {
		assertThatNullPointerException().isThrownBy(() -> Complaint.restore(42L, TITLE, DESCRIPTION, ADDRESS,
				LATITUDE, LONGITUDE, SUBMITTED_AT, RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, RECEIVED,
				List.of(), null, null, null));
	}

	private static void assertResponseNotAllowed(ResponseNotAllowedException.Reason reason, ThrowingCallable call) {
		assertThatThrownBy(call).isInstanceOfSatisfying(ResponseNotAllowedException.class,
				exception -> assertThat(exception.getReason()).isEqualTo(reason));
	}

	private static void assertInvalid(String field, Reason reason, ThrowingCallable call) {
		assertThatThrownBy(call).isInstanceOfSatisfying(InvalidComplaintException.class, exception -> {
			assertThat(exception.getField()).isEqualTo(field);
			assertThat(exception.getReason()).isEqualTo(reason);
		});
	}

	private static Complaint restore(Long id, ComplaintStatus status, List<StatusChange> history) {
		return Complaint.restore(id, TITLE, DESCRIPTION, ADDRESS, LATITUDE, LONGITUDE, SUBMITTED_AT,
				RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, status, history, null, null, List.of());
	}

	private static Complaint newComplaint() {
		return Complaint.submit(TITLE, DESCRIPTION, ADDRESS, LATITUDE, LONGITUDE,
				RESIDENT_ID, CATEGORY_ID, NEIGHBOURHOOD_ID, SUBMITTED_AT);
	}

	private static Complaint complaintIn(ComplaintStatus status) {
		Complaint complaint = newComplaint();
		switch (status) {
			case RECEIVED -> { }
			case IN_PROGRESS -> complaint.changeStatus(IN_PROGRESS, null, SETUP_AT);
			case RESOLVED -> {
				complaint.changeStatus(IN_PROGRESS, null, SETUP_AT);
				complaint.changeStatus(RESOLVED, null, SETUP_AT);
			}
			case REJECTED -> complaint.changeStatus(REJECTED, null, SETUP_AT);
		}
		return complaint;
	}
}
