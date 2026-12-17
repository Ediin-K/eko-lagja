package com.ekolagja.eko_lagja.complaints.adapter.in.web;

import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.IN_PROGRESS;
import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.RECEIVED;
import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.RESOLVED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.ekolagja.eko_lagja.complaints.application.port.out.Complaints;
import com.ekolagja.eko_lagja.complaints.domain.Complaint;
import com.ekolagja.eko_lagja.complaints.domain.StatusChange;
import com.ekolagja.eko_lagja.shared.events.ComplaintStatusChanged;
import com.ekolagja.eko_lagja.complaints.adapter.out.users.ComplaintsStaffFixture;
import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
@RecordApplicationEvents
class ComplaintControllerTest {

	private static final String VALID = """
			{"title": "Broken street light",
			 "description": "The light in front of the school does not turn on.",
			 "address": "Rruga B 12",
			 "latitude": 42.6629,
			 "longitude": 21.1655,
			 "categoryId": 2,
			 "neighbourhoodId": 5}
			""";
	private static final HttpHeaders RESIDENT = user(21, "RESIDENT");
	private static final HttpHeaders OFFICIAL = user(3, "OFFICIAL");
	private static final HttpHeaders ADMINISTRATOR = user(1, "ADMINISTRATOR");
	private static final HttpHeaders OTHER_RESIDENT = user(22, "RESIDENT");
	private static final HttpHeaders HANDLING_OFFICIAL = official(3, 2);
	private static final HttpHeaders OTHER_OFFICIAL = official(4, 1);
	private static final HttpHeaders LISTING_RESIDENT = user(31, "RESIDENT");
	private static final HttpHeaders OTHER_LISTING_RESIDENT = user(32, "RESIDENT");
	private static final HttpHeaders WASTE_OFFICIAL = official(5, 3);
	private static final String WASTE = VALID.replace("\"categoryId\": 2", "\"categoryId\": 3");
	private static final String IN_NEIGHBOURHOOD_1 = VALID.replace("\"neighbourhoodId\": 5", "\"neighbourhoodId\": 1");
	private static final HttpHeaders MIMOZA = official(21, 2);
	private static final String SECRET_NOTE = "Contractor owes us a favour - internal only";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@BeforeEach
	void addStaff() {
		ComplaintsStaffFixture.insert(jdbc);
	}

	@Autowired
	private Complaints complaints;

	@Autowired
	private ApplicationEvents events;

	@PersistenceContext
	private EntityManager entityManager;

	@Test
	void aLoggedInUserGetsTheSampleCategories() throws Exception {
		mvc.perform(get("/api/complaint-categories").headers(RESIDENT))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(1))
				.andExpect(jsonPath("$[0].name").value("Rrugët dhe trotuaret"))
				.andExpect(jsonPath("$[1].departmentId").value(2))
				.andExpect(jsonPath("$[2].description").isNotEmpty());
		mvc.perform(get("/api/complaint-categories"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.error").value("NOT_ALLOWED"));
	}

	@Test
	void administratorAddsACategoryThatResidentsCanUse() throws Exception {
		String body = mvc.perform(post("/api/complaint-categories")
				.headers(ADMINISTRATOR)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\": \"Water\", \"description\": \"Leaks\", \"departmentId\": 1}"))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		Long id = ((Number) JsonPath.read(body, "$.id")).longValue();

		submit(RESIDENT, VALID.replace("\"categoryId\": 2", "\"categoryId\": " + id))
				.andExpect(status().isCreated());
	}

	@Test
	void administratorMovesACategoryToAnotherDepartment() throws Exception {
		Long complaintId = submittedComplaintId();
		changeStatus(HANDLING_OFFICIAL, complaintId, statusOnly("REJECTED")).andExpect(status().isNoContent());

		updateCategory(ADMINISTRATOR, "2",
				"{\"name\": \"Lights\", \"description\": \"Dark streets\", \"departmentId\": 1}")
				.andExpect(status().isNoContent());

		mvc.perform(get("/api/complaints/{id}", complaintId).headers(OTHER_OFFICIAL))
				.andExpect(status().isOk());
		mvc.perform(get("/api/complaints/{id}", complaintId).headers(HANDLING_OFFICIAL))
				.andExpect(status().isNotFound());
	}

	@Test
	void aCategoryWithOpenComplaintsCannotMove() throws Exception {
		Long complaintId = submittedComplaintId();

		updateCategory(ADMINISTRATOR, "2",
				"{\"name\": \"Lights\", \"description\": \"Dark streets\", \"departmentId\": 1}")
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.error").value("CATEGORY_HAS_OPEN_COMPLAINTS"))
				.andExpect(jsonPath("$.field").value("departmentId"));

		mvc.perform(get("/api/complaints/{id}", complaintId).headers(HANDLING_OFFICIAL))
				.andExpect(status().isOk());
		mvc.perform(get("/api/complaints/{id}", complaintId).headers(OTHER_OFFICIAL))
				.andExpect(status().isNotFound());
	}

	@Test
	void aNewComplaintIsAssignedToACoveringOfficial() throws Exception {
		Long id = submittedComplaintId(RESIDENT, IN_NEIGHBOURHOOD_1);

		getComplaint(RESIDENT, id.toString())
				.andExpect(jsonPath("$.status").value("RECEIVED"))
				.andExpect(jsonPath("$.assignedOfficial.id").value(21));
	}

	@Test
	void listsArePagedAndCountEveryStatus() throws Exception {
		Long oldest = submittedComplaintId(LISTING_RESIDENT, VALID);
		Long middle = submittedComplaintId(LISTING_RESIDENT, VALID);
		Long newest = submittedComplaintId(LISTING_RESIDENT, VALID);
		changeStatus(HANDLING_OFFICIAL, middle, statusOnly("IN_PROGRESS")).andExpect(status().isNoContent());

		assertThat(listedIds(LISTING_RESIDENT, "?size=2")).containsExactly(newest, middle);
		listComplaints(LISTING_RESIDENT, "?size=2&page=1")
				.andExpect(jsonPath("$.items[0].id").value(oldest))
				.andExpect(jsonPath("$.page").value(1))
				.andExpect(jsonPath("$.size").value(2))
				.andExpect(jsonPath("$.totalItems").value(3))
				.andExpect(jsonPath("$.totalPages").value(2))
				.andExpect(jsonPath("$.statusCounts.RECEIVED").value(2))
				.andExpect(jsonPath("$.statusCounts.IN_PROGRESS").value(1))
				.andExpect(jsonPath("$.statusCounts.RESOLVED").value(0))
				.andExpect(jsonPath("$.statusCounts.REJECTED").value(0));
		listComplaints(LISTING_RESIDENT, "?status=RECEIVED&size=1&page=1")
				.andExpect(jsonPath("$.items[0].id").value(oldest))
				.andExpect(jsonPath("$.totalItems").value(2))
				.andExpect(jsonPath("$.statusCounts.IN_PROGRESS").value(1));
		listComplaints(LISTING_RESIDENT, "")
				.andExpect(jsonPath("$.size").value(10));
	}

	@Test
	void badPageParametersNameTheField() throws Exception {
		for (String[] wrong : new String[][] { { "?page=-1", "page" }, { "?page=two", "page" },
				{ "?size=0", "size" }, { "?size=51", "size" }, { "?size=99999999999", "size" } }) {
			listComplaints(LISTING_RESIDENT, wrong[0])
					.andExpect(status().isBadRequest())
					.andExpect(jsonPath("$.error").value("INVALID_COMPLAINT"))
					.andExpect(jsonPath("$.field").value(wrong[1]))
					.andExpect(jsonPath("$.reason").value("INVALID"));
		}
	}

	@Test
	void othersCannotManageCategories() throws Exception {
		for (HttpHeaders caller : List.of(new HttpHeaders(), RESIDENT, HANDLING_OFFICIAL)) {
			updateCategory(caller, "2", "{\"name\": \"X\", \"description\": \"Y\", \"departmentId\": 1}")
					.andExpect(status().isForbidden());
			mvc.perform(post("/api/complaint-categories")
					.headers(caller)
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"name\": \"X\", \"description\": \"Y\", \"departmentId\": 1}"))
					.andExpect(status().isForbidden());
			mvc.perform(get("/api/complaint-categories/departments").headers(caller))
					.andExpect(status().isForbidden());
		}
	}

	@Test
	void invalidOrUnknownCategoriesAnswerWithCodes() throws Exception {
		updateCategory(ADMINISTRATOR, "2", "{\"name\": \" \", \"description\": \"Y\", \"departmentId\": 1}")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("INVALID_COMPLAINT"))
				.andExpect(jsonPath("$.field").value("name"))
				.andExpect(jsonPath("$.reason").value("MISSING"));
		updateCategory(ADMINISTRATOR, "2", "{\"name\": \"X\", \"description\": \"Y\", \"departmentId\": 99}")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.field").value("departmentId"))
				.andExpect(jsonPath("$.reason").value("UNKNOWN"));
		updateCategory(ADMINISTRATOR, "999999", "{\"name\": \"X\", \"description\": \"Y\", \"departmentId\": 1}")
				.andExpect(status().isNotFound());
		updateCategory(ADMINISTRATOR, "abc", "{\"name\": \"X\", \"description\": \"Y\", \"departmentId\": 1}")
				.andExpect(status().isNotFound());
	}

	@Test
	void administratorGetsTheDepartments() throws Exception {
		mvc.perform(get("/api/complaint-categories/departments").headers(ADMINISTRATOR))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].id").value(contains(1, 2, 3)))
				.andExpect(jsonPath("$[0].name").isNotEmpty());
	}

	private ResultActions updateCategory(HttpHeaders caller, String id, String body) throws Exception {
		return mvc.perform(put("/api/complaint-categories/{id}", id)
				.headers(caller)
				.contentType(MediaType.APPLICATION_JSON)
				.content(body));
	}

	@Test
	void residentSubmitsAndTheComplaintIsStored() throws Exception {
		String body = submit(RESIDENT, VALID)
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andReturn().getResponse().getContentAsString();
		Long id = ((Number) JsonPath.read(body, "$.id")).longValue();

		Complaint stored = complaints.findById(id).orElseThrow();
		assertThat(stored.getTitle()).isEqualTo("Broken street light");
		assertThat(stored.getResidentId()).isEqualTo(21L);
		assertThat(stored.getCategoryId()).isEqualTo(2L);
		assertThat(stored.getNeighbourhoodId()).isEqualTo(5L);
		assertThat(stored.getStatus()).isEqualTo(RECEIVED);
		assertThat(stored.getSubmittedAt()).isNotNull();
	}

	@Test
	void visitorIsNotAllowed() throws Exception {
		submit(new HttpHeaders(), VALID)
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.error").value("NOT_ALLOWED"))
				.andExpect(jsonPath("$.field").doesNotExist());
	}

	@Test
	void staffCannotSubmit() throws Exception {
		submit(OFFICIAL, VALID).andExpect(status().isForbidden());
		submit(ADMINISTRATOR, VALID).andExpect(status().isForbidden());
	}

	@Test
	void blankTitleNamesTheField() throws Exception {
		expectInvalid(VALID.replace("\"Broken street light\"", "\"  \""), "title", "MISSING");
	}

	@Test
	void tooLongDescriptionNamesTheField() throws Exception {
		expectInvalid(VALID.replace("The light in front of the school does not turn on.", "d".repeat(4001)),
				"description", "TOO_LONG");
	}

	@Test
	void halfAMapPinIsInvalid() throws Exception {
		expectInvalid(VALID.replace("\"longitude\": 21.1655,", ""), "location", "INVALID");
	}

	@Test
	void unknownCategoryOrNeighbourhoodIsRefused() throws Exception {
		expectInvalid(VALID.replace("\"categoryId\": 2", "\"categoryId\": 99"), "categoryId", "UNKNOWN");
		expectInvalid(VALID.replace("\"neighbourhoodId\": 5", "\"neighbourhoodId\": 0"), "neighbourhoodId", "UNKNOWN");
	}

	@Test
	void officialOfTheHandlingDepartmentChangesTheStatus() throws Exception {
		Long id = submittedComplaintId();

		changeStatus(HANDLING_OFFICIAL, id, """
				{"status": "IN_PROGRESS", "note": "A crew is on its way"}
				""")
				.andExpect(status().isNoContent())
				.andExpect(content().string(""));
		entityManager.flush();
		entityManager.clear();

		Complaint stored = complaints.findById(id).orElseThrow();
		assertThat(stored.getStatus()).isEqualTo(IN_PROGRESS);
		assertThat(stored.getStatusChanges()).hasSize(1);
		StatusChange change = stored.getStatusChanges().get(0);
		assertThat(change.fromStatus()).isEqualTo(RECEIVED);
		assertThat(change.toStatus()).isEqualTo(IN_PROGRESS);
		assertThat(change.note()).isEqualTo("A crew is on its way");
		assertThat(events.stream(ComplaintStatusChanged.class)).containsExactly(
				new ComplaintStatusChanged(id, 21L, "RECEIVED", "IN_PROGRESS", change.changedAt()));
	}

	@Test
	void officialReopensWithANote() throws Exception {
		Long id = submittedComplaintId();
		changeStatus(HANDLING_OFFICIAL, id, statusOnly("IN_PROGRESS")).andExpect(status().isNoContent());
		changeStatus(HANDLING_OFFICIAL, id, statusOnly("RESOLVED")).andExpect(status().isNoContent());

		changeStatus(HANDLING_OFFICIAL, id, """
				{"status": "IN_PROGRESS", "note": "The light went out again"}
				""")
				.andExpect(status().isNoContent());

		assertThat(complaints.findById(id).orElseThrow().getStatus()).isEqualTo(IN_PROGRESS);
		assertThat(events.stream(ComplaintStatusChanged.class))
				.extracting(ComplaintStatusChanged::toStatus)
				.containsExactly("IN_PROGRESS", "RESOLVED", "IN_PROGRESS");
	}

	@Test
	void forbiddenChangeIsRefused() throws Exception {
		Long id = submittedComplaintId();

		changeStatus(HANDLING_OFFICIAL, id, statusOnly("RESOLVED"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.error").value("STATUS_CHANGE_NOT_ALLOWED"));

		assertThat(complaints.findById(id).orElseThrow().getStatus()).isEqualTo(RECEIVED);
		assertThat(events.stream(ComplaintStatusChanged.class)).isEmpty();
	}

	@Test
	void reopeningWithoutNoteIsRefused() throws Exception {
		Long id = submittedComplaintId();
		changeStatus(HANDLING_OFFICIAL, id, statusOnly("IN_PROGRESS")).andExpect(status().isNoContent());
		changeStatus(HANDLING_OFFICIAL, id, statusOnly("RESOLVED")).andExpect(status().isNoContent());

		changeStatus(HANDLING_OFFICIAL, id, """
				{"status": "IN_PROGRESS", "note": "   "}
				""")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("NOTE_REQUIRED"))
				.andExpect(jsonPath("$.field").value("note"));

		assertThat(complaints.findById(id).orElseThrow().getStatus()).isEqualTo(RESOLVED);
		assertThat(events.stream(ComplaintStatusChanged.class)).hasSize(2);
	}

	@Test
	void tooLongNoteNamesTheField() throws Exception {
		Long id = submittedComplaintId();

		changeStatus(HANDLING_OFFICIAL, id, "{\"status\": \"IN_PROGRESS\", \"note\": \"" + "n".repeat(1001) + "\"}")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("INVALID_COMPLAINT"))
				.andExpect(jsonPath("$.field").value("note"))
				.andExpect(jsonPath("$.reason").value("TOO_LONG"));

		assertThat(events.stream(ComplaintStatusChanged.class)).isEmpty();
	}

	@Test
	void missingOrUnknownStatusNamesTheField() throws Exception {
		Long id = submittedComplaintId();

		changeStatus(HANDLING_OFFICIAL, id, statusOnly("DONE"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("INVALID_COMPLAINT"))
				.andExpect(jsonPath("$.field").value("status"))
				.andExpect(jsonPath("$.reason").value("UNKNOWN"));
		changeStatus(HANDLING_OFFICIAL, id, "{\"note\": \"Crew sent\"}")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.field").value("status"))
				.andExpect(jsonPath("$.reason").value("MISSING"));

		assertThat(events.stream(ComplaintStatusChanged.class)).isEmpty();
	}

	@Test
	void submittingResidentMayNotChangeTheStatus() throws Exception {
		Long id = submittedComplaintId();

		changeStatus(RESIDENT, id, statusOnly("IN_PROGRESS"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.error").value("NOT_ALLOWED"));

		assertThat(complaints.findById(id).orElseThrow().getStatus()).isEqualTo(RECEIVED);
		assertThat(events.stream(ComplaintStatusChanged.class)).isEmpty();
	}

	@Test
	void whoMayNotSeeTheComplaintGetsNotFound() throws Exception {
		Long id = submittedComplaintId();

		for (HttpHeaders caller : new HttpHeaders[] { OTHER_RESIDENT, OTHER_OFFICIAL, OFFICIAL, ADMINISTRATOR,
				new HttpHeaders() }) {
			changeStatus(caller, id, statusOnly("IN_PROGRESS"))
					.andExpect(status().isNotFound())
					.andExpect(jsonPath("$.error").value("NOT_FOUND"));
		}

		assertThat(complaints.findById(id).orElseThrow().getStatus()).isEqualTo(RECEIVED);
		assertThat(events.stream(ComplaintStatusChanged.class)).isEmpty();
	}

	@Test
	void unknownComplaintIsNotFound() throws Exception {
		changeStatus(HANDLING_OFFICIAL, 999_999L, statusOnly("IN_PROGRESS"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.error").value("NOT_FOUND"));
	}

	@Test
	void residentListsOnlyTheirOwnComplaintsNewestFirst() throws Exception {
		Long older = submittedComplaintId(LISTING_RESIDENT, VALID);
		Long newer = submittedComplaintId(LISTING_RESIDENT, WASTE);
		submittedComplaintId(OTHER_LISTING_RESIDENT, VALID);

		listComplaints(LISTING_RESIDENT, "")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items.length()").value(2))
				.andExpect(jsonPath("$.items[0].id").value(newer))
				.andExpect(jsonPath("$.items[0].title").value("Broken street light"))
				.andExpect(jsonPath("$.items[0].status").value("RECEIVED"))
				.andExpect(jsonPath("$.items[0].categoryId").value(3))
				.andExpect(jsonPath("$.items[0].address").value("Rruga B 12"))
				.andExpect(jsonPath("$.items[0].submittedAt").isString())
				.andExpect(jsonPath("$.items[0].description").doesNotExist())
				.andExpect(jsonPath("$.items[0].residentId").doesNotExist())
				.andExpect(jsonPath("$.items[1].id").value(older));
	}

	@Test
	void statusFilterKeepsOnlyThatStatus() throws Exception {
		Long received = submittedComplaintId(LISTING_RESIDENT, VALID);
		Long inProgress = submittedComplaintId(LISTING_RESIDENT, VALID);
		changeStatus(HANDLING_OFFICIAL, inProgress, statusOnly("IN_PROGRESS")).andExpect(status().isNoContent());

		assertThat(listedIds(LISTING_RESIDENT, "?status=IN_PROGRESS")).containsExactly(inProgress);
		assertThat(listedIds(LISTING_RESIDENT, "?status=RECEIVED")).containsExactly(received);
		assertThat(listedIds(LISTING_RESIDENT, "?status=")).containsExactly(inProgress, received);
	}

	@Test
	void unknownStatusFilterNamesTheField() throws Exception {
		listComplaints(LISTING_RESIDENT, "?status=DONE")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("INVALID_COMPLAINT"))
				.andExpect(jsonPath("$.field").value("status"))
				.andExpect(jsonPath("$.reason").value("UNKNOWN"));
	}

	@Test
	void officialListsOnlyTheQueueOfTheirDepartment() throws Exception {
		Long lights = submittedComplaintId(LISTING_RESIDENT, VALID);
		Long waste = submittedComplaintId(OTHER_LISTING_RESIDENT, WASTE);
		Long moreLights = submittedComplaintId(OTHER_LISTING_RESIDENT, VALID);

		assertThat(listedIds(HANDLING_OFFICIAL, "")).containsSubsequence(moreLights, lights).doesNotContain(waste);
		assertThat(listedIds(WASTE_OFFICIAL, "")).contains(waste).doesNotContain(lights, moreLights);
	}

	@Test
	void visitorsTheAdministratorAndOfficialsWithoutDepartmentMayNotList() throws Exception {
		submittedComplaintId();

		for (HttpHeaders caller : new HttpHeaders[] { new HttpHeaders(), ADMINISTRATOR, OFFICIAL }) {
			listComplaints(caller, "")
					.andExpect(status().isForbidden())
					.andExpect(jsonPath("$.error").value("NOT_ALLOWED"));
		}
	}

	@Test
	void residentGetsTheDetailsAndHistoryButNoStaffData() throws Exception {
		Long id = submittedComplaintId();
		changeStatus(HANDLING_OFFICIAL, id, """
				{"status": "IN_PROGRESS", "note": "A crew is on its way"}
				""").andExpect(status().isNoContent());
		entityManager.flush();
		entityManager.clear();
		Complaint stored = complaints.findById(id).orElseThrow();

		String body = getComplaint(RESIDENT, id.toString())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(id))
				.andExpect(jsonPath("$.title").value("Broken street light"))
				.andExpect(jsonPath("$.description").value("The light in front of the school does not turn on."))
				.andExpect(jsonPath("$.status").value("IN_PROGRESS"))
				.andExpect(jsonPath("$.categoryId").value(2))
				.andExpect(jsonPath("$.neighbourhoodId").value(5))
				.andExpect(jsonPath("$.address").value("Rruga B 12"))
				.andExpect(jsonPath("$.latitude").value(42.6629))
				.andExpect(jsonPath("$.longitude").value(21.1655))
				.andExpect(jsonPath("$.statusChanges.length()").value(1))
				.andExpect(jsonPath("$.statusChanges[0].fromStatus").value("RECEIVED"))
				.andExpect(jsonPath("$.statusChanges[0].toStatus").value("IN_PROGRESS"))
				.andExpect(jsonPath("$.statusChanges[0].note").value("A crew is on its way"))
				.andExpect(jsonPath("$.staff").doesNotExist())
				.andExpect(jsonPath("$.residentId").doesNotExist())
				.andReturn().getResponse().getContentAsString();

		assertThat(Instant.parse(JsonPath.read(body, "$.submittedAt"))).isEqualTo(stored.getSubmittedAt());
		assertThat(Instant.parse(JsonPath.read(body, "$.statusChanges[0].changedAt")))
				.isEqualTo(stored.getStatusChanges().get(0).changedAt());
	}

	@Test
	void complaintWithoutPinOrNotesLeavesThemOut() throws Exception {
		Long id = submittedComplaintId(RESIDENT, VALID.replace("\"latitude\": 42.6629,", "")
				.replace("\"longitude\": 21.1655,", ""));
		changeStatus(HANDLING_OFFICIAL, id, statusOnly("IN_PROGRESS")).andExpect(status().isNoContent());

		getComplaint(RESIDENT, id.toString())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.latitude").doesNotExist())
				.andExpect(jsonPath("$.longitude").doesNotExist())
				.andExpect(jsonPath("$.statusChanges[0].note").doesNotExist());
	}

	@Test
	void officialOfTheHandlingDepartmentAlsoSeesTheResidentsName() throws Exception {
		Long id = submittedComplaintId();

		getComplaint(HANDLING_OFFICIAL, id.toString())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("RECEIVED"))
				.andExpect(jsonPath("$.statusChanges").isEmpty())
				.andExpect(jsonPath("$.staff.residentName").isNotEmpty())
				.andExpect(jsonPath("$.residentId").doesNotExist());
	}

	@Test
	void whoMayNotSeeTheDetailsGetsNotFound() throws Exception {
		Long id = submittedComplaintId();

		for (HttpHeaders caller : new HttpHeaders[] { OTHER_RESIDENT, OTHER_OFFICIAL, OFFICIAL, ADMINISTRATOR,
				new HttpHeaders() }) {
			getComplaint(caller, id.toString())
					.andExpect(status().isNotFound())
					.andExpect(jsonPath("$.error").value("NOT_FOUND"))
					.andExpect(jsonPath("$.title").doesNotExist());
		}
	}

	@Test
	void unknownOrMalformedComplaintIdIsNotFound() throws Exception {
		getComplaint(HANDLING_OFFICIAL, "999999")
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.error").value("NOT_FOUND"));
		getComplaint(RESIDENT, "abc")
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.error").value("NOT_FOUND"));
	}

	@Test
	void handlingOfficialAssignsAColleagueWhoCoversTheNeighbourhood() throws Exception {
		Long id = submittedComplaintId(RESIDENT, IN_NEIGHBOURHOOD_1);

		assign(MIMOZA, id, "{\"officialId\": 22}").andExpect(status().isNoContent());
		assign(HANDLING_OFFICIAL, id, "{\"officialId\": 21}").andExpect(status().isNoContent());

		getComplaint(RESIDENT, id.toString())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("RECEIVED"))
				.andExpect(jsonPath("$.statusChanges").isEmpty())
				.andExpect(jsonPath("$.assignedOfficial.id").value(21))
				.andExpect(jsonPath("$.assignedOfficial.name").value("Mimoza Kelmendi"));
		assertThat(events.stream(ComplaintStatusChanged.class)).isEmpty();
	}

	@Test
	void assigningAnOfficialWhoDoesNotCoverTheComplaintNamesTheField() throws Exception {
		Long id = submittedComplaintId(RESIDENT, IN_NEIGHBOURHOOD_1);

		for (String body : new String[] { "{\"officialId\": 23}", "{\"officialId\": 11}",
				"{\"officialId\": 999}" }) {
			expectInvalidOfficial(assign(MIMOZA, id, body), "INVALID");
		}
		expectInvalidOfficial(assign(MIMOZA, id, "{}"), "MISSING");

		getComplaint(MIMOZA, id.toString()).andExpect(jsonPath("$.assignedOfficial.id").value(21));
	}

	@Test
	void handlingOfficialGivesTheFinalResponseOnce() throws Exception {
		Long id = submittedComplaintId();
		changeStatus(HANDLING_OFFICIAL, id, statusOnly("REJECTED")).andExpect(status().isNoContent());

		respond(HANDLING_OFFICIAL, id, "{\"text\": \"  Outside the municipality's responsibility.  \"}")
				.andExpect(status().isNoContent());
		respond(HANDLING_OFFICIAL, id, "{\"text\": \"A second answer\"}")
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.error").value("RESPONSE_NOT_ALLOWED"))
				.andExpect(jsonPath("$.reason").value("ALREADY_RESPONDED"));
		entityManager.flush();
		entityManager.clear();

		String body = getComplaint(RESIDENT, id.toString())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("REJECTED"))
				.andExpect(jsonPath("$.officialResponse.text").value("Outside the municipality's responsibility."))
				.andReturn().getResponse().getContentAsString();
		assertThat(Instant.parse(JsonPath.read(body, "$.officialResponse.respondedAt")))
				.isEqualTo(complaints.findById(id).orElseThrow().getOfficialResponse().respondedAt());
		assertThat(events.stream(ComplaintStatusChanged.class)).hasSize(1);
	}

	@Test
	void responseToAnOpenComplaintOrWithoutTextIsRefused() throws Exception {
		Long open = submittedComplaintId();
		respond(HANDLING_OFFICIAL, open, "{\"text\": \"Too early\"}")
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.error").value("RESPONSE_NOT_ALLOWED"))
				.andExpect(jsonPath("$.reason").value("NOT_CLOSED"));

		changeStatus(HANDLING_OFFICIAL, open, statusOnly("REJECTED")).andExpect(status().isNoContent());
		respond(HANDLING_OFFICIAL, open, "{\"text\": \" \"}")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("INVALID_COMPLAINT"))
				.andExpect(jsonPath("$.field").value("text"))
				.andExpect(jsonPath("$.reason").value("MISSING"));
		respond(HANDLING_OFFICIAL, open, "{\"text\": \"" + "r".repeat(4001) + "\"}")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.reason").value("TOO_LONG"));

		getComplaint(RESIDENT, open.toString()).andExpect(jsonPath("$.officialResponse").doesNotExist());
	}

	@Test
	void handlingStaffSeeInternalNotesWithTheirAuthorAndWhoCanBeAssigned() throws Exception {
		Long id = submittedComplaintId(RESIDENT, IN_NEIGHBOURHOOD_1);

		addNote(MIMOZA, id, "{\"text\": \"Called the contractor\"}").andExpect(status().isNoContent());
		addNote(HANDLING_OFFICIAL, id, "{\"text\": \"Contractor comes Monday\"}").andExpect(status().isNoContent());

		getComplaint(HANDLING_OFFICIAL, id.toString())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("RECEIVED"))
				.andExpect(jsonPath("$.staff.internalNotes.length()").value(2))
				.andExpect(jsonPath("$.staff.internalNotes[0].text").value("Called the contractor"))
				.andExpect(jsonPath("$.staff.internalNotes[0].author.id").value(21))
				.andExpect(jsonPath("$.staff.internalNotes[0].author.name").value("Mimoza Kelmendi"))
				.andExpect(jsonPath("$.staff.internalNotes[0].createdAt").isNotEmpty())
				.andExpect(jsonPath("$.staff.internalNotes[1].author.id").value(3))
				.andExpect(jsonPath("$.staff.internalNotes[1].author.name").doesNotExist())
				.andExpect(jsonPath("$.staff.assignableOfficials[*].id").value(contains(21, 22)))
				.andExpect(jsonPath("$.staff.assignableOfficials[0].name").value("Mimoza Kelmendi"));
		assertThat(events.stream(ComplaintStatusChanged.class)).isEmpty();
	}

	@Test
	void internalNoteWithoutTextNamesTheField() throws Exception {
		Long id = submittedComplaintId();

		addNote(HANDLING_OFFICIAL, id, "{}")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("INVALID_COMPLAINT"))
				.andExpect(jsonPath("$.field").value("text"))
				.andExpect(jsonPath("$.reason").value("MISSING"));
		addNote(HANDLING_OFFICIAL, id, "{\"text\": \"" + "n".repeat(1001) + "\"}")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.reason").value("TOO_LONG"));
	}

	@Test
	void residentNeverReceivesInternalNotes() throws Exception {
		Long id = submittedComplaintId(RESIDENT, IN_NEIGHBOURHOOD_1);
		addNote(MIMOZA, id, "{\"text\": \"" + SECRET_NOTE + "\"}").andExpect(status().isNoContent());
		changeStatus(MIMOZA, id, statusOnly("REJECTED")).andExpect(status().isNoContent());
		respond(MIMOZA, id, "{\"text\": \"Not our responsibility.\"}").andExpect(status().isNoContent());
		assign(MIMOZA, id, "{\"officialId\": 22}").andExpect(status().isNoContent());
		entityManager.flush();
		entityManager.clear();

		String detail = getComplaint(RESIDENT, id.toString())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.officialResponse.text").value("Not our responsibility."))
				.andExpect(jsonPath("$.assignedOfficial.name").value("Fatos Hasani"))
				.andExpect(jsonPath("$.staff").doesNotExist())
				.andReturn().getResponse().getContentAsString();
		String list = listComplaints(RESIDENT, "").andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();

		for (String body : List.of(detail, list)) {
			assertThat(body).doesNotContain(SECRET_NOTE)
					.doesNotContain("internalNotes")
					.doesNotContain("assignableOfficials")
					.doesNotContain("residentName");
		}
		getComplaint(MIMOZA, id.toString()).andExpect(jsonPath("$.staff.internalNotes[0].text").value(SECRET_NOTE));
	}

	@Test
	void submittingResidentMayNotAssignRespondOrWriteNotes() throws Exception {
		Long id = submittedComplaintId(RESIDENT, IN_NEIGHBOURHOOD_1);
		changeStatus(MIMOZA, id, statusOnly("REJECTED")).andExpect(status().isNoContent());

		for (ResultActions answer : List.of(assign(RESIDENT, id, "{\"officialId\": 21}"),
				respond(RESIDENT, id, "{\"text\": \"Thanks\"}"),
				addNote(RESIDENT, id, "{\"text\": \"Note\"}"))) {
			answer.andExpect(status().isForbidden()).andExpect(jsonPath("$.error").value("NOT_ALLOWED"));
		}

		getComplaint(MIMOZA, id.toString())
				.andExpect(jsonPath("$.assignedOfficial.id").value(21))
				.andExpect(jsonPath("$.officialResponse").doesNotExist())
				.andExpect(jsonPath("$.staff.internalNotes").isEmpty());
	}

	@Test
	void whoMayNotSeeTheComplaintGetsNotFoundForEveryStaffAction() throws Exception {
		Long id = submittedComplaintId(RESIDENT, IN_NEIGHBOURHOOD_1);
		changeStatus(MIMOZA, id, statusOnly("REJECTED")).andExpect(status().isNoContent());

		for (HttpHeaders caller : new HttpHeaders[] { OTHER_RESIDENT, OTHER_OFFICIAL, OFFICIAL, ADMINISTRATOR,
				new HttpHeaders() }) {
			for (ResultActions answer : List.of(assign(caller, id, "{\"officialId\": 21}"),
					respond(caller, id, "{\"text\": \"Answer\"}"),
					addNote(caller, id, "{\"text\": \"Note\"}"))) {
				answer.andExpect(status().isNotFound()).andExpect(jsonPath("$.error").value("NOT_FOUND"));
			}
		}
		for (String unknown : new String[] { "999999", "abc" }) {
			mvc.perform(post("/api/complaints/" + unknown + "/notes").headers(MIMOZA)
					.contentType(MediaType.APPLICATION_JSON).content("{\"text\": \"Note\"}"))
					.andExpect(status().isNotFound());
		}

		getComplaint(MIMOZA, id.toString())
				.andExpect(jsonPath("$.assignedOfficial.id").value(21))
				.andExpect(jsonPath("$.officialResponse").doesNotExist())
				.andExpect(jsonPath("$.staff.internalNotes").isEmpty());
	}

	private void expectInvalidOfficial(ResultActions answer, String reason) throws Exception {
		answer.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("INVALID_COMPLAINT"))
				.andExpect(jsonPath("$.field").value("officialId"))
				.andExpect(jsonPath("$.reason").value(reason));
	}

	private ResultActions assign(HttpHeaders headers, Long id, String json) throws Exception {
		return mvc.perform(put("/api/complaints/{id}/official", id)
				.headers(headers)
				.contentType(MediaType.APPLICATION_JSON)
				.content(json));
	}

	private ResultActions respond(HttpHeaders headers, Long id, String json) throws Exception {
		return mvc.perform(post("/api/complaints/{id}/response", id)
				.headers(headers)
				.contentType(MediaType.APPLICATION_JSON)
				.content(json));
	}

	private ResultActions addNote(HttpHeaders headers, Long id, String json) throws Exception {
		return mvc.perform(post("/api/complaints/{id}/notes", id)
				.headers(headers)
				.contentType(MediaType.APPLICATION_JSON)
				.content(json));
	}

	private List<Long> listedIds(HttpHeaders headers, String query) throws Exception {
		String body = listComplaints(headers, query)
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		List<Number> ids = JsonPath.read(body, "$.items[*].id");
		return ids.stream().map(Number::longValue).toList();
	}

	private ResultActions listComplaints(HttpHeaders headers, String query) throws Exception {
		return mvc.perform(get("/api/complaints" + query).headers(headers));
	}

	private ResultActions getComplaint(HttpHeaders headers, String id) throws Exception {
		return mvc.perform(get("/api/complaints/" + id).headers(headers));
	}

	private void expectInvalid(String json, String field, String reason) throws Exception {
		submit(RESIDENT, json)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("INVALID_COMPLAINT"))
				.andExpect(jsonPath("$.field").value(field))
				.andExpect(jsonPath("$.reason").value(reason));
	}

	private Long submittedComplaintId() throws Exception {
		return submittedComplaintId(RESIDENT, VALID);
	}

	private Long submittedComplaintId(HttpHeaders resident, String json) throws Exception {
		String body = submit(resident, json)
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return ((Number) JsonPath.read(body, "$.id")).longValue();
	}

	private ResultActions submit(HttpHeaders headers, String json) throws Exception {
		return mvc.perform(post("/api/complaints")
				.headers(headers)
				.contentType(MediaType.APPLICATION_JSON)
				.content(json));
	}

	private ResultActions changeStatus(HttpHeaders headers, Long id, String json) throws Exception {
		return mvc.perform(patch("/api/complaints/{id}/status", id)
				.headers(headers)
				.contentType(MediaType.APPLICATION_JSON)
				.content(json));
	}

	private static String statusOnly(String status) {
		return "{\"status\": \"" + status + "\"}";
	}

	private static HttpHeaders user(long id, String role) {
		HttpHeaders headers = new HttpHeaders();
		headers.add("X-Stub-User-Id", Long.toString(id));
		headers.add("X-Stub-Role", role);
		return headers;
	}

	private static HttpHeaders official(long id, long departmentId) {
		HttpHeaders headers = user(id, "OFFICIAL");
		headers.add("X-Stub-Department-Id", Long.toString(departmentId));
		return headers;
	}
}
