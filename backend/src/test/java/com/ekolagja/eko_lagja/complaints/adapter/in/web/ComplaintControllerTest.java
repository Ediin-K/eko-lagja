package com.ekolagja.eko_lagja.complaints.adapter.in.web;

import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.RECEIVED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.ekolagja.eko_lagja.complaints.application.port.out.Complaints;
import com.ekolagja.eko_lagja.complaints.domain.Complaint;
import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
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

	@Autowired
	private MockMvc mvc;

	@Autowired
	private Complaints complaints;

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

	private void expectInvalid(String json, String field, String reason) throws Exception {
		submit(RESIDENT, json)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("INVALID_COMPLAINT"))
				.andExpect(jsonPath("$.field").value(field))
				.andExpect(jsonPath("$.reason").value(reason));
	}

	private ResultActions submit(HttpHeaders headers, String json) throws Exception {
		return mvc.perform(post("/api/complaints")
				.headers(headers)
				.contentType(MediaType.APPLICATION_JSON)
				.content(json));
	}

	private static HttpHeaders user(long id, String role) {
		HttpHeaders headers = new HttpHeaders();
		headers.add("X-Stub-User-Id", Long.toString(id));
		headers.add("X-Stub-Role", role);
		return headers;
	}
}
