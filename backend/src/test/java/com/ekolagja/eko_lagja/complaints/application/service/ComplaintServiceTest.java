package com.ekolagja.eko_lagja.complaints.application.service;

import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.IN_PROGRESS;
import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.RECEIVED;
import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.REJECTED;
import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.RESOLVED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;

import com.ekolagja.eko_lagja.complaints.application.port.in.ComplaintDetails;
import com.ekolagja.eko_lagja.complaints.application.port.in.ComplaintDetails.InternalNoteDetails;
import com.ekolagja.eko_lagja.complaints.application.port.in.ComplaintDetails.Official;
import com.ekolagja.eko_lagja.complaints.application.port.in.ComplaintDetails.StaffDetails;
import com.ekolagja.eko_lagja.complaints.application.port.in.CategoryHasOpenComplaintsException;
import com.ekolagja.eko_lagja.complaints.application.port.in.CategoryNotFoundException;
import com.ekolagja.eko_lagja.complaints.application.port.in.ComplaintNotFoundException;
import com.ekolagja.eko_lagja.complaints.application.port.in.ComplaintPage;
import com.ekolagja.eko_lagja.complaints.application.port.in.ComplaintSummary;
import com.ekolagja.eko_lagja.complaints.application.port.in.NotAllowedException;
import com.ekolagja.eko_lagja.complaints.application.port.in.SubmitComplaintCommand;
import com.ekolagja.eko_lagja.complaints.application.port.out.ComplaintCategories;
import com.ekolagja.eko_lagja.complaints.application.port.out.Complaints;
import com.ekolagja.eko_lagja.complaints.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.complaints.application.port.out.DepartmentDirectory;
import com.ekolagja.eko_lagja.complaints.application.port.out.ResponsibleStaff;
import com.ekolagja.eko_lagja.complaints.domain.Complaint;
import com.ekolagja.eko_lagja.complaints.domain.ComplaintCategory;
import com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus;
import com.ekolagja.eko_lagja.complaints.domain.InternalNote;
import com.ekolagja.eko_lagja.complaints.domain.InvalidComplaintException;
import com.ekolagja.eko_lagja.complaints.domain.InvalidComplaintException.Reason;
import com.ekolagja.eko_lagja.complaints.domain.OfficialResponse;
import com.ekolagja.eko_lagja.complaints.domain.ReopenNoteRequiredException;
import com.ekolagja.eko_lagja.complaints.domain.ResponseNotAllowedException;
import com.ekolagja.eko_lagja.complaints.domain.StatusChange;
import com.ekolagja.eko_lagja.complaints.domain.StatusChangeNotAllowedException;
import com.ekolagja.eko_lagja.shared.events.ComplaintStatusChanged;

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
	private static final Long DEPARTMENT_ID = 4L;
	private static final Long OTHER_DEPARTMENT_ID = 7L;
	private static final Long OFFICIAL_ID = 3L;
	private static final Long OTHER_RESIDENT_ID = 22L;
	private static final Long ADMINISTRATOR_ID = 1L;
	private static final Long SECOND_CATEGORY_ID = 3L;
	private static final Long OTHER_CATEGORY_ID = 6L;
	private static final Long EMPTY_DEPARTMENT_ID = 9L;
	private static final String RESIDENT_NAME = "Arta Krasniqi";
	private static final String OFFICIAL_NAME = "Mimoza Kelmendi";
	private static final Long OTHER_OFFICIAL_ID = 8L;
	private static final String OTHER_OFFICIAL_NAME = "Fatos Hasani";
	private static final Long FAR_OFFICIAL_ID = 12L;
	private static final Long OTHER_DEPARTMENT_OFFICIAL_ID = 13L;
	private static final String NOTE = "Called the contractor";
	private static final String RESPONSE = "The light was replaced on Monday.";
	private static final Instant TWO_DAYS_AGO = NOW.minusSeconds(2 * 24 * 3600);
	private static final Instant YESTERDAY = NOW.minusSeconds(24 * 3600);
	private static final Map<Long, ComplaintCategory> CATEGORIES = Map.of(
			CATEGORY_ID, new ComplaintCategory(CATEGORY_ID, "Street lights", "Lights that do not work",
					DEPARTMENT_ID),
			SECOND_CATEGORY_ID, new ComplaintCategory(SECOND_CATEGORY_ID, "Pavements", "Broken pavements",
					DEPARTMENT_ID),
			OTHER_CATEGORY_ID, new ComplaintCategory(OTHER_CATEGORY_ID, "Waste", "Full bins",
					OTHER_DEPARTMENT_ID));

	private final InMemoryComplaints complaints = new InMemoryComplaints();
	private final FakeCurrentUser currentUser = new FakeCurrentUser();
	private final List<Object> published = new ArrayList<>();
	private final FakeCategories categories = new FakeCategories();
	private final FakeResponsibleStaff responsibleStaff = new FakeResponsibleStaff();
	private final ComplaintService service = service(Clock.fixed(NOW, ZoneOffset.UTC));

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

	@Test
	void officialOfTheHandlingDepartmentChangesTheStatus() {
		Long id = storedComplaint();
		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);

		service.changeStatus(id, IN_PROGRESS, "  A crew is on its way ");

		Complaint saved = complaints.findById(id).orElseThrow();
		assertThat(saved.getStatus()).isEqualTo(IN_PROGRESS);
		assertThat(saved.getStatusChanges()).containsExactly(
				new StatusChange(RECEIVED, IN_PROGRESS, NOW, "A crew is on its way"));
		assertThat(published).containsExactly(
				new ComplaintStatusChanged(id, RESIDENT_ID, "RECEIVED", "IN_PROGRESS", NOW));
	}

	@Test
	void officialReopensAResolvedComplaintWithANote() {
		Long id = storedComplaint(IN_PROGRESS, RESOLVED);
		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);

		service.changeStatus(id, IN_PROGRESS, "The light went out again");

		Complaint saved = complaints.findById(id).orElseThrow();
		assertThat(saved.getStatus()).isEqualTo(IN_PROGRESS);
		assertThat(saved.getStatusChanges()).hasSize(3)
				.last().isEqualTo(new StatusChange(RESOLVED, IN_PROGRESS, NOW, "The light went out again"));
		assertThat(published).containsExactly(
				new ComplaintStatusChanged(id, RESIDENT_ID, "RESOLVED", "IN_PROGRESS", NOW));
	}

	@Test
	void forbiddenChangeSavesNothingAndPublishesNothing() {
		Long id = storedComplaint();
		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);
		int savesBefore = complaints.saved.size();

		assertThatThrownBy(() -> service.changeStatus(id, RESOLVED, null))
				.isInstanceOf(StatusChangeNotAllowedException.class);

		assertNothingChanged(id, RECEIVED, savesBefore);
	}

	@Test
	void reopeningWithoutNoteSavesNothingAndPublishesNothing() {
		Long id = storedComplaint(REJECTED);
		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);
		int savesBefore = complaints.saved.size();

		assertThatThrownBy(() -> service.changeStatus(id, IN_PROGRESS, "  "))
				.isInstanceOf(ReopenNoteRequiredException.class);

		assertNothingChanged(id, REJECTED, savesBefore);
	}

	@Test
	void tooLongNoteSavesNothingAndPublishesNothing() {
		Long id = storedComplaint();
		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);
		int savesBefore = complaints.saved.size();

		assertInvalid("note", Reason.TOO_LONG,
				() -> service.changeStatus(id, IN_PROGRESS, "n".repeat(StatusChange.NOTE_MAX_LENGTH + 1)));

		assertNothingChanged(id, RECEIVED, savesBefore);
	}

	@Test
	void submittingResidentSeesTheComplaintButNeverChangesOrReopensIt() {
		Long id = storedComplaint(IN_PROGRESS, RESOLVED);
		currentUser.signIn(RESIDENT_ID, "RESIDENT");
		int savesBefore = complaints.saved.size();

		assertThatThrownBy(() -> service.changeStatus(id, IN_PROGRESS, "Still broken"))
				.isInstanceOf(NotAllowedException.class);

		assertNothingChanged(id, RESOLVED, savesBefore);
	}

	@Test
	void whoMayNotSeeTheComplaintGetsNotFound() {
		Long id = storedComplaint();
		int savesBefore = complaints.saved.size();

		currentUser.signIn(OTHER_RESIDENT_ID, "RESIDENT");
		assertNotFound(id);

		currentUser.signInAsOfficial(OFFICIAL_ID, OTHER_DEPARTMENT_ID);
		assertNotFound(id);

		currentUser.signInAsOfficial(OFFICIAL_ID, null);
		assertNotFound(id);

		currentUser.signIn(ADMINISTRATOR_ID, "ADMINISTRATOR");
		assertNotFound(id);

		currentUser.signOut();
		assertNotFound(id);

		assertNothingChanged(id, RECEIVED, savesBefore);
	}

	@Test
	void unknownComplaintIsNotFound() {
		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);

		assertNotFound(UNKNOWN_ID);
		assertNotFound(null);

		assertThat(complaints.saved).isEmpty();
		assertThat(published).isEmpty();
	}

	@Test
	void timesAreKeptToTheMicrosecond() {
		Instant precise = Instant.parse("2026-11-29T10:00:00.123456789Z");
		Instant micros = Instant.parse("2026-11-29T10:00:00.123456Z");
		ComplaintService preciseService = service(Clock.fixed(precise, ZoneOffset.UTC));
		currentUser.signIn(RESIDENT_ID, "RESIDENT");
		Long id = preciseService.submitComplaint(command(CATEGORY_ID, NEIGHBOURHOOD_ID));
		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);

		preciseService.changeStatus(id, IN_PROGRESS, null);

		Complaint saved = complaints.findById(id).orElseThrow();
		assertThat(saved.getSubmittedAt()).isEqualTo(micros);
		assertThat(saved.getStatusChanges().get(0).changedAt()).isEqualTo(micros);
		assertThat(published).containsExactly(
				new ComplaintStatusChanged(id, RESIDENT_ID, "RECEIVED", "IN_PROGRESS", micros));
	}

	@Test
	void residentListsOnlyTheirOwnComplaintsNewestFirst() {
		Long older = storedComplaint(RESIDENT_ID, CATEGORY_ID, TWO_DAYS_AGO);
		Long newer = storedComplaint(RESIDENT_ID, OTHER_CATEGORY_ID, YESTERDAY, IN_PROGRESS);
		storedComplaint(OTHER_RESIDENT_ID, CATEGORY_ID, NOW);
		currentUser.signIn(RESIDENT_ID, "RESIDENT");
		int savesBefore = complaints.saved.size();

		List<ComplaintSummary> list = listed(null);

		assertThat(list).containsExactly(
				new ComplaintSummary(newer, TITLE, IN_PROGRESS, OTHER_CATEGORY_ID, ADDRESS, YESTERDAY),
				new ComplaintSummary(older, TITLE, RECEIVED, CATEGORY_ID, ADDRESS, TWO_DAYS_AGO));
		assertThat(complaints.saved).hasSize(savesBefore);
		assertThat(published).isEmpty();
	}

	@Test
	void statusFilterKeepsOnlyComplaintsWithThatStatus() {
		storedComplaint(RESIDENT_ID, CATEGORY_ID, TWO_DAYS_AGO);
		Long inProgress = storedComplaint(RESIDENT_ID, CATEGORY_ID, YESTERDAY, IN_PROGRESS);
		storedComplaint(RESIDENT_ID, CATEGORY_ID, NOW, IN_PROGRESS, RESOLVED);
		currentUser.signIn(RESIDENT_ID, "RESIDENT");

		assertThat(listed(IN_PROGRESS)).extracting(ComplaintSummary::id).containsExactly(inProgress);
		assertThat(listed(REJECTED)).isEmpty();
		assertThat(listed(null)).hasSize(3);
	}

	@Test
	void officialListsTheComplaintsInTheCategoriesOfTheirDepartment() {
		Long first = storedComplaint(RESIDENT_ID, CATEGORY_ID, TWO_DAYS_AGO);
		Long second = storedComplaint(OTHER_RESIDENT_ID, SECOND_CATEGORY_ID, YESTERDAY, IN_PROGRESS);
		Long otherDepartments = storedComplaint(RESIDENT_ID, OTHER_CATEGORY_ID, NOW);

		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);
		assertThat(listed(null)).extracting(ComplaintSummary::id).containsExactly(second, first);
		assertThat(listed(RECEIVED)).extracting(ComplaintSummary::id).containsExactly(first);

		currentUser.signInAsOfficial(OFFICIAL_ID, OTHER_DEPARTMENT_ID);
		assertThat(listed(null)).extracting(ComplaintSummary::id).containsExactly(otherDepartments);
	}

	@Test
	void officialOfADepartmentWithoutCategoriesGetsAnEmptyList() {
		storedComplaint();
		currentUser.signInAsOfficial(OFFICIAL_ID, EMPTY_DEPARTMENT_ID);

		assertThat(listed(null)).isEmpty();
	}

	@Test
	void visitorsTheAdministratorAndOfficialsWithoutDepartmentMayNotList() {
		storedComplaint();

		assertNotAllowedToList();

		currentUser.signIn(ADMINISTRATOR_ID, "ADMINISTRATOR");
		assertNotAllowedToList();

		currentUser.signInAsOfficial(OFFICIAL_ID, null);
		assertNotAllowedToList();
	}

	@Test
	void submittingResidentGetsTheDetailsWithoutStaffData() {
		Long id = storedComplaint(IN_PROGRESS, RESOLVED);
		currentUser.signIn(RESIDENT_ID, "RESIDENT");
		int savesBefore = complaints.saved.size();

		ComplaintDetails details = service.getComplaint(id);

		assertThat(details).isEqualTo(new ComplaintDetails(id, TITLE, DESCRIPTION, RESOLVED, CATEGORY_ID,
				NEIGHBOURHOOD_ID, ADDRESS, LATITUDE, LONGITUDE, NOW,
				List.of(new StatusChange(RECEIVED, IN_PROGRESS, NOW, null),
						new StatusChange(IN_PROGRESS, RESOLVED, NOW, null)),
				null, null, null));
		assertThat(complaints.saved).hasSize(savesBefore);
		assertThat(published).isEmpty();
	}

	@Test
	void officialOfTheHandlingDepartmentAlsoGetsTheResidentsName() {
		Long id = storedComplaint();
		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);

		ComplaintDetails details = service.getComplaint(id);

		assertThat(details.id()).isEqualTo(id);
		assertThat(details.status()).isEqualTo(RECEIVED);
		assertThat(details.statusChanges()).isEmpty();
		assertThat(details.staff()).isEqualTo(new StaffDetails(RESIDENT_NAME, List.of(),
				List.of(new Official(OFFICIAL_ID, OFFICIAL_NAME), new Official(OTHER_OFFICIAL_ID, OTHER_OFFICIAL_NAME))));
	}

	@Test
	void whoMayNotSeeTheDetailsGetsNotFound() {
		Long id = storedComplaint();

		currentUser.signIn(OTHER_RESIDENT_ID, "RESIDENT");
		assertDetailsNotFound(id);

		currentUser.signInAsOfficial(OFFICIAL_ID, OTHER_DEPARTMENT_ID);
		assertDetailsNotFound(id);

		currentUser.signInAsOfficial(OFFICIAL_ID, null);
		assertDetailsNotFound(id);

		currentUser.signIn(ADMINISTRATOR_ID, "ADMINISTRATOR");
		assertDetailsNotFound(id);

		currentUser.signOut();
		assertDetailsNotFound(id);

		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);
		assertDetailsNotFound(UNKNOWN_ID);
		assertDetailsNotFound(null);
	}

	@Test
	void officialAssignsAColleagueWhoCoversTheNeighbourhood() {
		Long id = storedComplaint(IN_PROGRESS);
		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);

		service.assignComplaint(id, OTHER_OFFICIAL_ID);
		assertThat(complaints.findById(id).orElseThrow().getAssignedOfficialId()).isEqualTo(OTHER_OFFICIAL_ID);

		service.assignComplaint(id, OFFICIAL_ID);
		Complaint saved = complaints.findById(id).orElseThrow();
		assertThat(saved.getAssignedOfficialId()).isEqualTo(OFFICIAL_ID);
		assertThat(saved.getStatus()).isEqualTo(IN_PROGRESS);
		assertThat(saved.getStatusChanges()).hasSize(1);
		assertThat(published).isEmpty();
	}

	@Test
	void assigningAnOfficialWhoDoesNotCoverTheComplaintSavesNothing() {
		Long id = storedComplaint();
		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);
		int savesBefore = complaints.saved.size();

		assertInvalid("officialId", Reason.INVALID, () -> service.assignComplaint(id, FAR_OFFICIAL_ID));
		assertInvalid("officialId", Reason.INVALID, () -> service.assignComplaint(id, OTHER_DEPARTMENT_OFFICIAL_ID));
		assertInvalid("officialId", Reason.INVALID, () -> service.assignComplaint(id, UNKNOWN_ID));
		assertInvalid("officialId", Reason.MISSING, () -> service.assignComplaint(id, null));

		assertNothingChanged(id, RECEIVED, savesBefore);
		assertThat(complaints.findById(id).orElseThrow().getAssignedOfficialId()).isNull();
	}

	@Test
	void officialGivesTheFinalResponseToAClosedComplaint() {
		Long id = storedComplaint(IN_PROGRESS, RESOLVED);
		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);

		service.respondToComplaint(id, "  " + RESPONSE + "  ");

		Complaint saved = complaints.findById(id).orElseThrow();
		assertThat(saved.getOfficialResponse()).isEqualTo(new OfficialResponse(RESPONSE, NOW));
		assertThat(saved.getStatus()).isEqualTo(RESOLVED);
		assertThat(saved.getStatusChanges()).hasSize(2);
		assertThat(published).isEmpty();
	}

	@Test
	void refusedResponseSavesNothing() {
		Long open = storedComplaint(IN_PROGRESS);
		Long closed = storedComplaint(REJECTED);
		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);
		service.respondToComplaint(closed, RESPONSE);
		int savesBefore = complaints.saved.size();

		assertResponseNotAllowed(ResponseNotAllowedException.Reason.NOT_CLOSED,
				() -> service.respondToComplaint(open, RESPONSE));
		assertResponseNotAllowed(ResponseNotAllowedException.Reason.ALREADY_RESPONDED,
				() -> service.respondToComplaint(closed, "A second answer"));

		assertThat(complaints.saved).hasSize(savesBefore);
		assertThat(complaints.findById(open).orElseThrow().getOfficialResponse()).isNull();
		assertThat(complaints.findById(closed).orElseThrow().getOfficialResponse().text()).isEqualTo(RESPONSE);
	}

	@Test
	void invalidResponseTextSavesNothing() {
		Long id = storedComplaint(REJECTED);
		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);
		int savesBefore = complaints.saved.size();

		assertInvalid("text", Reason.MISSING, () -> service.respondToComplaint(id, " "));
		assertInvalid("text", Reason.TOO_LONG,
				() -> service.respondToComplaint(id, "r".repeat(OfficialResponse.TEXT_MAX_LENGTH + 1)));

		assertNothingChanged(id, REJECTED, savesBefore);
	}

	@Test
	void officialAddsInternalNotesAsTheirAuthor() {
		Long id = storedComplaint();
		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);

		service.addInternalNote(id, NOTE);
		currentUser.signInAsOfficial(OTHER_OFFICIAL_ID, DEPARTMENT_ID);
		service.addInternalNote(id, "Contractor comes Monday");

		Complaint saved = complaints.findById(id).orElseThrow();
		assertThat(saved.getInternalNotes()).containsExactly(
				new InternalNote(NOTE, NOW, OFFICIAL_ID),
				new InternalNote("Contractor comes Monday", NOW, OTHER_OFFICIAL_ID));
		assertThat(saved.getStatus()).isEqualTo(RECEIVED);
		assertThat(published).isEmpty();
	}

	@Test
	void invalidInternalNoteSavesNothing() {
		Long id = storedComplaint();
		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);
		int savesBefore = complaints.saved.size();

		assertInvalid("text", Reason.MISSING, () -> service.addInternalNote(id, null));
		assertInvalid("text", Reason.TOO_LONG,
				() -> service.addInternalNote(id, "n".repeat(InternalNote.TEXT_MAX_LENGTH + 1)));

		assertNothingChanged(id, RECEIVED, savesBefore);
		assertThat(complaints.findById(id).orElseThrow().getInternalNotes()).isEmpty();
	}

	@Test
	void submittingResidentMayNotAssignRespondOrWriteNotes() {
		Long id = storedComplaint(IN_PROGRESS, RESOLVED);
		currentUser.signIn(RESIDENT_ID, "RESIDENT");
		int savesBefore = complaints.saved.size();

		assertThatThrownBy(() -> service.assignComplaint(id, OFFICIAL_ID)).isInstanceOf(NotAllowedException.class);
		assertThatThrownBy(() -> service.respondToComplaint(id, RESPONSE)).isInstanceOf(NotAllowedException.class);
		assertThatThrownBy(() -> service.addInternalNote(id, NOTE)).isInstanceOf(NotAllowedException.class);

		assertNothingChanged(id, RESOLVED, savesBefore);
	}

	@Test
	void whoMayNotSeeTheComplaintGetsNotFoundForEveryStaffAction() {
		Long id = storedComplaint(IN_PROGRESS, RESOLVED);
		int savesBefore = complaints.saved.size();

		currentUser.signIn(OTHER_RESIDENT_ID, "RESIDENT");
		assertStaffActionsNotFound(id);

		currentUser.signInAsOfficial(OTHER_DEPARTMENT_OFFICIAL_ID, OTHER_DEPARTMENT_ID);
		assertStaffActionsNotFound(id);

		currentUser.signInAsOfficial(OFFICIAL_ID, null);
		assertStaffActionsNotFound(id);

		currentUser.signIn(ADMINISTRATOR_ID, "ADMINISTRATOR");
		assertStaffActionsNotFound(id);

		currentUser.signOut();
		assertStaffActionsNotFound(id);

		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);
		assertStaffActionsNotFound(UNKNOWN_ID);
		assertStaffActionsNotFound(null);

		assertNothingChanged(id, RESOLVED, savesBefore);
	}

	@Test
	void staffActionTimesAreKeptToTheMicrosecond() {
		Instant precise = Instant.parse("2026-11-29T10:00:00.123456789Z");
		Instant micros = Instant.parse("2026-11-29T10:00:00.123456Z");
		ComplaintService preciseService = service(Clock.fixed(precise, ZoneOffset.UTC));
		Long id = storedComplaint(REJECTED);
		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);

		preciseService.respondToComplaint(id, RESPONSE);
		preciseService.addInternalNote(id, NOTE);

		Complaint saved = complaints.findById(id).orElseThrow();
		assertThat(saved.getOfficialResponse().respondedAt()).isEqualTo(micros);
		assertThat(saved.getInternalNotes().get(0).createdAt()).isEqualTo(micros);
	}

	@Test
	void staffOfTheHandlingDepartmentGetNotesAndAssignableOfficials() {
		Long id = storedComplaint(IN_PROGRESS, RESOLVED);
		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);
		service.assignComplaint(id, OTHER_OFFICIAL_ID);
		service.respondToComplaint(id, RESPONSE);
		service.addInternalNote(id, NOTE);

		ComplaintDetails details = service.getComplaint(id);

		assertThat(details.assignedOfficial()).isEqualTo(new Official(OTHER_OFFICIAL_ID, OTHER_OFFICIAL_NAME));
		assertThat(details.officialResponse()).isEqualTo(new OfficialResponse(RESPONSE, NOW));
		assertThat(details.staff()).isEqualTo(new StaffDetails(RESIDENT_NAME,
				List.of(new InternalNoteDetails(NOTE, NOW, new Official(OFFICIAL_ID, OFFICIAL_NAME))),
				List.of(new Official(OFFICIAL_ID, OFFICIAL_NAME),
						new Official(OTHER_OFFICIAL_ID, OTHER_OFFICIAL_NAME))));
	}

	@Test
	void residentSeesTheOfficialAndTheResponseButNeverTheInternalNotes() {
		Long id = storedComplaint(IN_PROGRESS, RESOLVED);
		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);
		service.assignComplaint(id, OFFICIAL_ID);
		service.respondToComplaint(id, RESPONSE);
		service.addInternalNote(id, NOTE);
		currentUser.signIn(RESIDENT_ID, "RESIDENT");

		ComplaintDetails details = service.getComplaint(id);

		assertThat(details.assignedOfficial()).isEqualTo(new Official(OFFICIAL_ID, OFFICIAL_NAME));
		assertThat(details.officialResponse()).isEqualTo(new OfficialResponse(RESPONSE, NOW));
		assertThat(details.staff()).isNull();
		assertThat(details.toString()).doesNotContain(NOTE);
	}

	private void assertStaffActionsNotFound(Long id) {
		assertThatThrownBy(() -> service.assignComplaint(id, OFFICIAL_ID))
				.isInstanceOf(ComplaintNotFoundException.class);
		assertThatThrownBy(() -> service.respondToComplaint(id, RESPONSE))
				.isInstanceOf(ComplaintNotFoundException.class);
		assertThatThrownBy(() -> service.addInternalNote(id, NOTE))
				.isInstanceOf(ComplaintNotFoundException.class);
	}

	private static void assertResponseNotAllowed(ResponseNotAllowedException.Reason reason, ThrowingCallable call) {
		assertThatThrownBy(call).isInstanceOfSatisfying(ResponseNotAllowedException.class,
				exception -> assertThat(exception.getReason()).isEqualTo(reason));
	}

	private void assertNotAllowedToList() {
		assertThatThrownBy(() -> listed(null)).isInstanceOf(NotAllowedException.class);
	}

	private void assertDetailsNotFound(Long id) {
		assertThatThrownBy(() -> service.getComplaint(id)).isInstanceOf(ComplaintNotFoundException.class);
	}

	@Test
	void administratorCreatesACategory() {
		currentUser.signIn(1L, "ADMINISTRATOR");

		Long id = service.createCategory("  Water  ", "Leaks and no water", DEPARTMENT_ID);

		ComplaintCategory stored = categories.findById(id).orElseThrow();
		assertThat(stored.name()).isEqualTo("Water");
		assertThat(stored.description()).isEqualTo("Leaks and no water");
		assertThat(stored.departmentId()).isEqualTo(DEPARTMENT_ID);
	}

	@Test
	void onlyTheAdministratorManagesCategories() {
		assertCategoryManagementNotAllowed();

		currentUser.signIn(RESIDENT_ID, "RESIDENT");
		assertCategoryManagementNotAllowed();

		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);
		assertCategoryManagementNotAllowed();

		assertThat(categories.findAll()).hasSize(CATEGORIES.size());
		assertThat(categories.findById(CATEGORY_ID).orElseThrow().name()).isEqualTo("Street lights");
	}

	@Test
	void everyLoggedInUserListsTheCategoriesButAVisitorDoesNot() {
		assertThatThrownBy(() -> service.listCategories()).isInstanceOf(NotAllowedException.class);

		currentUser.signIn(RESIDENT_ID, "RESIDENT");
		assertThat(service.listCategories()).hasSize(CATEGORIES.size());
		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);
		assertThat(service.listCategories()).hasSize(CATEGORIES.size());
		currentUser.signIn(1L, "ADMINISTRATOR");
		assertThat(service.listCategories()).hasSize(CATEGORIES.size());
	}

	@Test
	void aCategoryNeedsNameDescriptionAndAKnownDepartment() {
		currentUser.signIn(1L, "ADMINISTRATOR");

		assertInvalid("name", Reason.MISSING, () -> service.createCategory(" ", "Leaks", DEPARTMENT_ID));
		assertInvalid("description", Reason.MISSING, () -> service.createCategory("Water", null, DEPARTMENT_ID));
		assertInvalid("departmentId", Reason.MISSING, () -> service.createCategory("Water", "Leaks", null));
		assertInvalid("departmentId", Reason.UNKNOWN, () -> service.createCategory("Water", "Leaks", 999L));
		assertInvalid("departmentId", Reason.UNKNOWN,
				() -> service.updateCategory(CATEGORY_ID, "Water", "Leaks", 999L));

		assertThat(categories.findAll()).hasSize(CATEGORIES.size());
		assertThat(categories.findById(CATEGORY_ID).orElseThrow().name()).isEqualTo("Street lights");
	}

	@Test
	void updatingAnUnknownCategoryIsNotFound() {
		currentUser.signIn(1L, "ADMINISTRATOR");

		assertThatThrownBy(() -> service.updateCategory(999L, "Water", "Leaks", DEPARTMENT_ID))
				.isInstanceOf(CategoryNotFoundException.class);
	}

	@Test
	void movingACategoryMovesItsClosedComplaintsToTheNewDepartmentsQueue() {
		Long id = storedComplaint(IN_PROGRESS, RESOLVED);
		currentUser.signIn(1L, "ADMINISTRATOR");

		service.updateCategory(CATEGORY_ID, "Street lights", "Lights that do not work", OTHER_DEPARTMENT_ID);

		currentUser.signInAsOfficial(OTHER_DEPARTMENT_OFFICIAL_ID, OTHER_DEPARTMENT_ID);
		assertThat(listed(null)).extracting(ComplaintSummary::id).contains(id);
		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);
		assertThat(listed(null)).extracting(ComplaintSummary::id).doesNotContain(id);
		assertThatThrownBy(() -> service.getComplaint(id)).isInstanceOf(ComplaintNotFoundException.class);
	}

	@Test
	void aCategoryWithOpenComplaintsKeepsItsDepartment() {
		for (ComplaintStatus[] steps : new ComplaintStatus[][] { {}, { IN_PROGRESS } }) {
			complaints.stored.clear();
			storedComplaint(steps);
			currentUser.signIn(ADMINISTRATOR_ID, "ADMINISTRATOR");

			assertThatThrownBy(() -> service.updateCategory(CATEGORY_ID, "Water", "Leaks", OTHER_DEPARTMENT_ID))
					.isInstanceOf(CategoryHasOpenComplaintsException.class);

			assertThat(categories.findById(CATEGORY_ID).orElseThrow())
					.extracting(ComplaintCategory::name, ComplaintCategory::departmentId)
					.containsExactly("Street lights", DEPARTMENT_ID);
		}
	}

	@Test
	void aCategoryWithOpenComplaintsCanStillBeRenamed() {
		storedComplaint();
		currentUser.signIn(ADMINISTRATOR_ID, "ADMINISTRATOR");

		service.updateCategory(CATEGORY_ID, "Water", "Leaks", DEPARTMENT_ID);

		assertThat(categories.findById(CATEGORY_ID).orElseThrow().name()).isEqualTo("Water");
	}

	@Test
	void aNewComplaintGoesToTheCoveringOfficialWithTheLowestId() {
		currentUser.signIn(RESIDENT_ID, "RESIDENT");

		Long id = service.submitComplaint(command(CATEGORY_ID, NEIGHBOURHOOD_ID));

		Complaint complaint = complaints.findById(id).orElseThrow();
		assertThat(complaint.getAssignedOfficialId()).isEqualTo(OFFICIAL_ID);
		assertThat(complaint.getStatus()).isEqualTo(RECEIVED);
		assertThat(complaint.getStatusChanges()).isEmpty();
		assertThat(published).isEmpty();
	}

	@Test
	void aNewComplaintStaysUnassignedWhenNobodyCoversIt() {
		responsibleStaff.nobody = true;
		currentUser.signIn(RESIDENT_ID, "RESIDENT");

		Long id = service.submitComplaint(command(CATEGORY_ID, NEIGHBOURHOOD_ID));

		assertThat(complaints.findById(id).orElseThrow().getAssignedOfficialId()).isNull();
	}

	@Test
	void aClosedComplaintKeepsItsOfficialWhenItsCategoryMovesAndGetsANewOneOnReopening() {
		Long id = storedComplaint(IN_PROGRESS, RESOLVED);
		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);
		service.assignComplaint(id, OTHER_OFFICIAL_ID);
		currentUser.signIn(ADMINISTRATOR_ID, "ADMINISTRATOR");

		service.updateCategory(CATEGORY_ID, "Street lights", "Lights that do not work", OTHER_DEPARTMENT_ID);

		assertThat(complaints.findById(id).orElseThrow().getAssignedOfficialId()).isEqualTo(OTHER_OFFICIAL_ID);

		currentUser.signInAsOfficial(OTHER_DEPARTMENT_OFFICIAL_ID, OTHER_DEPARTMENT_ID);
		service.changeStatus(id, IN_PROGRESS, "Broken again");

		assertThat(complaints.findById(id).orElseThrow().getAssignedOfficialId())
				.isEqualTo(OTHER_DEPARTMENT_OFFICIAL_ID);
	}

	@Test
	void reopeningClearsAnOfficialWhoNoLongerCoversWhenNobodyElseDoes() {
		Long id = storedComplaint(IN_PROGRESS, RESOLVED);
		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);
		service.assignComplaint(id, OTHER_OFFICIAL_ID);
		responsibleStaff.nobody = true;

		service.changeStatus(id, IN_PROGRESS, "Broken again");

		assertThat(complaints.findById(id).orElseThrow().getAssignedOfficialId()).isNull();
	}

	@Test
	void reopeningKeepsAnOfficialWhoStillCovers() {
		Long id = storedComplaint(IN_PROGRESS, RESOLVED);
		currentUser.signInAsOfficial(OFFICIAL_ID, DEPARTMENT_ID);
		service.assignComplaint(id, OTHER_OFFICIAL_ID);

		service.changeStatus(id, IN_PROGRESS, "Broken again");

		assertThat(complaints.findById(id).orElseThrow().getAssignedOfficialId()).isEqualTo(OTHER_OFFICIAL_ID);
	}

	@Test
	void eachPageCarriesTheTotalsAndTheCountsOfTheWholeList() {
		Long oldest = storedComplaint(RESIDENT_ID, CATEGORY_ID, TWO_DAYS_AGO);
		storedComplaint(RESIDENT_ID, CATEGORY_ID, YESTERDAY, IN_PROGRESS);
		storedComplaint(RESIDENT_ID, CATEGORY_ID, NOW);
		storedComplaint(OTHER_RESIDENT_ID, CATEGORY_ID, NOW);
		currentUser.signIn(RESIDENT_ID, "RESIDENT");
		Map<ComplaintStatus, Long> counts = Map.of(RECEIVED, 2L, IN_PROGRESS, 1L, RESOLVED, 0L, REJECTED, 0L);

		ComplaintPage second = service.listComplaints(null, 1, 2);
		ComplaintPage received = service.listComplaints(RECEIVED, 1, 1);
		ComplaintPage beyond = service.listComplaints(null, Integer.MAX_VALUE, 50);

		assertThat(second.items()).extracting(ComplaintSummary::id).containsExactly(oldest);
		assertThat(second).extracting(ComplaintPage::page, ComplaintPage::size, ComplaintPage::totalItems,
				ComplaintPage::totalPages).containsExactly(1, 2, 3L, 2);
		assertThat(second.statusCounts()).isEqualTo(counts);
		assertThat(received.items()).extracting(ComplaintSummary::id).containsExactly(oldest);
		assertThat(received).extracting(ComplaintPage::totalItems, ComplaintPage::totalPages).containsExactly(2L, 2);
		assertThat(received.statusCounts()).isEqualTo(counts);
		assertThat(beyond.items()).isEmpty();
		assertThat(beyond.totalItems()).isEqualTo(3);
	}

	@Test
	void pagesOutsideTheLimitsNameTheField() {
		currentUser.signIn(RESIDENT_ID, "RESIDENT");

		assertInvalid("page", Reason.INVALID, () -> service.listComplaints(null, -1, 10));
		assertInvalid("size", Reason.INVALID, () -> service.listComplaints(null, 0, 0));
		assertInvalid("size", Reason.INVALID, () -> service.listComplaints(null, 0, 51));
	}

	@Test
	void onlyTheAdministratorGetsTheDepartments() {
		currentUser.signIn(1L, "ADMINISTRATOR");

		assertThat(service.listDepartments()).extracting("id").containsExactly(DEPARTMENT_ID, OTHER_DEPARTMENT_ID);
	}

	private void assertCategoryManagementNotAllowed() {
		assertThatThrownBy(() -> service.createCategory("Water", "Leaks", DEPARTMENT_ID))
				.isInstanceOf(NotAllowedException.class);
		assertThatThrownBy(() -> service.updateCategory(CATEGORY_ID, "Water", "Leaks", DEPARTMENT_ID))
				.isInstanceOf(NotAllowedException.class);
		assertThatThrownBy(() -> service.listDepartments()).isInstanceOf(NotAllowedException.class);
	}

	private List<ComplaintSummary> listed(ComplaintStatus status) {
		return service.listComplaints(status, 0, 50).items();
	}

	private ComplaintService service(Clock clock) {
		return new ComplaintService(complaints,
				categories,
				NEIGHBOURHOOD_ID::equals,
				id -> RESIDENT_ID.equals(id) ? RESIDENT_NAME : null,
				responsibleStaff,
				new FakeDepartments(),
				currentUser,
				new AccessRules(),
				published::add,
				clock);
	}

	private Long storedComplaint(ComplaintStatus... steps) {
		return storedComplaint(RESIDENT_ID, CATEGORY_ID, NOW, steps);
	}

	private Long storedComplaint(Long residentId, Long categoryId, Instant submittedAt, ComplaintStatus... steps) {
		Complaint complaint = Complaint.submit(TITLE, DESCRIPTION, ADDRESS, LATITUDE, LONGITUDE,
				residentId, categoryId, NEIGHBOURHOOD_ID, submittedAt);
		for (ComplaintStatus step : steps) {
			complaint.changeStatus(step, null, NOW);
		}
		return complaints.save(complaint).getId();
	}

	private void assertNothingChanged(Long id, ComplaintStatus status, int savesBefore) {
		assertThat(complaints.saved).hasSize(savesBefore);
		assertThat(complaints.findById(id).orElseThrow().getStatus()).isEqualTo(status);
		assertThat(published).isEmpty();
	}

	private void assertNotFound(Long id) {
		assertThatThrownBy(() -> service.changeStatus(id, IN_PROGRESS, "Note"))
				.isInstanceOf(ComplaintNotFoundException.class);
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
		private final Map<Long, Complaint> stored = new HashMap<>();

		@Override
		public Complaint save(Complaint complaint) {
			Long id = complaint.getId() != null ? complaint.getId() : (long) stored.size() + 1;
			Complaint copy = copy(id, complaint);
			saved.add(copy);
			stored.put(id, copy);
			return copy(id, copy);
		}

		@Override
		public Optional<Complaint> findById(Long id) {
			return Optional.ofNullable(stored.get(id)).map(complaint -> copy(id, complaint));
		}

		@Override
		public List<Complaint> findByResident(Long residentId, ComplaintStatus status, int page, int size) {
			return page(matching(complaint -> complaint.getResidentId().equals(residentId), status), page, size);
		}

		@Override
		public List<Complaint> findByCategories(Collection<Long> categoryIds, ComplaintStatus status, int page,
				int size) {
			return page(matching(complaint -> categoryIds.contains(complaint.getCategoryId()), status), page, size);
		}

		@Override
		public Map<ComplaintStatus, Long> countByResident(Long residentId) {
			return counted(complaint -> complaint.getResidentId().equals(residentId));
		}

		@Override
		public Map<ComplaintStatus, Long> countByCategories(Collection<Long> categoryIds) {
			return counted(complaint -> categoryIds.contains(complaint.getCategoryId()));
		}

		@Override
		public boolean hasOpenInCategory(Long categoryId) {
			return stored.values().stream()
					.anyMatch(complaint -> complaint.getCategoryId().equals(categoryId)
							&& !complaint.getStatus().isClosed());
		}

		private static List<Complaint> page(List<Complaint> found, int page, int size) {
			return found.stream().skip((long) page * size).limit(size).toList();
		}

		private Map<ComplaintStatus, Long> counted(Predicate<Complaint> filter) {
			return matching(filter, null).stream()
					.collect(Collectors.groupingBy(Complaint::getStatus, Collectors.counting()));
		}

		private List<Complaint> matching(Predicate<Complaint> filter, ComplaintStatus status) {
			return stored.values().stream()
					.filter(filter)
					.filter(complaint -> status == null || complaint.getStatus() == status)
					.sorted(Comparator.comparing(Complaint::getSubmittedAt)
							.thenComparing(Complaint::getId)
							.reversed())
					.map(complaint -> copy(complaint.getId(), complaint))
					.toList();
		}

		private static Complaint copy(Long id, Complaint complaint) {
			return Complaint.restore(id, complaint.getTitle(), complaint.getDescription(),
					complaint.getAddress(), complaint.getLatitude(), complaint.getLongitude(),
					complaint.getSubmittedAt(), complaint.getResidentId(), complaint.getCategoryId(),
					complaint.getNeighbourhoodId(), complaint.getStatus(), complaint.getStatusChanges(),
					complaint.getAssignedOfficialId(), complaint.getOfficialResponse(),
					complaint.getInternalNotes());
		}
	}

	private static final class FakeCategories implements ComplaintCategories {

		private final Map<Long, ComplaintCategory> stored = new HashMap<>(CATEGORIES);

		@Override
		public ComplaintCategory save(ComplaintCategory category) {
			Long id = category.id() != null ? category.id()
					: stored.keySet().stream().mapToLong(Long::longValue).max().orElse(0) + 1;
			stored.put(id, copy(id, category));
			return copy(id, category);
		}

		@Override
		public Optional<ComplaintCategory> findById(Long id) {
			return Optional.ofNullable(id).map(stored::get).map(category -> copy(category.id(), category));
		}

		@Override
		public List<ComplaintCategory> findAll() {
			return stored.values().stream()
					.sorted(Comparator.comparing(ComplaintCategory::id))
					.map(category -> copy(category.id(), category))
					.toList();
		}

		@Override
		public List<ComplaintCategory> findByDepartment(Long departmentId) {
			return findAll().stream()
					.filter(category -> category.departmentId().equals(departmentId))
					.toList();
		}

		private static ComplaintCategory copy(Long id, ComplaintCategory category) {
			return new ComplaintCategory(id, category.name(), category.description(), category.departmentId());
		}
	}

	private static final class FakeDepartments implements DepartmentDirectory {

		@Override
		public boolean exists(Long departmentId) {
			return ids().contains(departmentId);
		}

		@Override
		public List<Long> ids() {
			return List.of(DEPARTMENT_ID, OTHER_DEPARTMENT_ID);
		}

		@Override
		public String nameOf(Long departmentId) {
			return "Department " + departmentId;
		}
	}

	private static final class FakeResponsibleStaff implements ResponsibleStaff {

		private static final Map<Long, String> NAMES = Map.of(
				OFFICIAL_ID, OFFICIAL_NAME,
				OTHER_OFFICIAL_ID, OTHER_OFFICIAL_NAME,
				FAR_OFFICIAL_ID, "Lirie Bytyqi",
				OTHER_DEPARTMENT_OFFICIAL_ID, "Agron Dervishi");

		private boolean nobody;

		@Override
		public boolean covers(Long officialId, Long departmentId, Long neighbourhoodId) {
			return officialsFor(departmentId, neighbourhoodId).contains(officialId);
		}

		@Override
		public Set<Long> officialsFor(Long departmentId, Long neighbourhoodId) {
			Set<Long> officials = new TreeSet<>();
			if (nobody) {
				return officials;
			}
			if (DEPARTMENT_ID.equals(departmentId) && NEIGHBOURHOOD_ID.equals(neighbourhoodId)) {
				officials.add(OTHER_OFFICIAL_ID);
				officials.add(OFFICIAL_ID);
			}
			if (OTHER_DEPARTMENT_ID.equals(departmentId) && NEIGHBOURHOOD_ID.equals(neighbourhoodId)) {
				officials.add(OTHER_DEPARTMENT_OFFICIAL_ID);
			}
			return officials;
		}

		@Override
		public String nameOf(Long officialId) {
			return NAMES.get(officialId);
		}
	}

	private static final class FakeCurrentUser implements CurrentUser {

		private Long id;
		private String role;
		private Long departmentId;

		void signIn(Long id, String role) {
			this.id = id;
			this.role = role;
			this.departmentId = null;
		}

		void signInAsOfficial(Long id, Long departmentId) {
			signIn(id, "OFFICIAL");
			this.departmentId = departmentId;
		}

		void signOut() {
			signIn(null, null);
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
			return Optional.ofNullable(departmentId);
		}
	}
}
