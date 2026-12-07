package com.ekolagja.eko_lagja.complaints.adapter.in.web;

import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.IN_PROGRESS;
import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.RESOLVED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import com.ekolagja.eko_lagja.complaints.application.port.out.Complaints;
import com.ekolagja.eko_lagja.complaints.domain.Complaint;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class ConcurrentResponseTest {

	private static final HttpHeaders OFFICIAL_A = official(21);
	private static final HttpHeaders OFFICIAL_B = official(22);
	private static final Instant SUBMITTED_AT = Instant.parse("2026-12-06T09:00:00Z");

	@Autowired
	private MockMvc mvc;

	@Autowired
	private Complaints complaints;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@Autowired
	private JdbcTemplate jdbc;

	private Long complaintId;

	@BeforeEach
	void storeResolvedComplaint() {
		Complaint complaint = Complaint.submit("Broken street light",
				"The light in front of the school does not turn on.", "Rruga B 12", null, null,
				21L, 2L, 1L, SUBMITTED_AT);
		complaint.changeStatus(IN_PROGRESS, null, SUBMITTED_AT.plusSeconds(60));
		complaint.changeStatus(RESOLVED, null, SUBMITTED_AT.plusSeconds(120));
		complaintId = complaints.save(complaint).getId();
	}

	@AfterEach
	void removeComplaint() {
		jdbc.update("delete from complaint_internal_notes where complaint_id = ?", complaintId);
		jdbc.update("delete from complaint_status_changes where complaint_id = ?", complaintId);
		jdbc.update("delete from complaints where id = ?", complaintId);
	}

	@Test
	void secondOfTwoOfficialsRespondingAtOnceGetsAConflictAndTheFirstResponseStays() {
		TransactionTemplate requestOfA = new TransactionTemplate(transactionManager);
		TransactionTemplate requestOfB = new TransactionTemplate(transactionManager);
		requestOfB.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

		requestOfA.executeWithoutResult(transaction -> {
			complaints.findById(complaintId).orElseThrow();
			requestOfB.executeWithoutResult(inner -> respond(OFFICIAL_B, "Answer of B", status().isNoContent()));
			respond(OFFICIAL_A, "Answer of A", status().isConflict(), jsonPath("$.error").value("CONFLICT"));
			transaction.setRollbackOnly();
		});

		Complaint stored = complaints.findById(complaintId).orElseThrow();
		assertThat(stored.getOfficialResponse().text()).isEqualTo("Answer of B");
		assertThat(stored.getStatus()).isEqualTo(RESOLVED);
	}

	private void respond(HttpHeaders official, String text, ResultMatcher... expected) {
		try {
			mvc.perform(post("/api/complaints/{id}/response", complaintId)
					.headers(official)
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"text\": \"" + text + "\"}"))
					.andExpectAll(expected);
		} catch (Exception e) {
			throw new IllegalStateException(e);
		}
	}

	private static HttpHeaders official(long id) {
		HttpHeaders headers = new HttpHeaders();
		headers.add("X-Stub-User-Id", Long.toString(id));
		headers.add("X-Stub-Role", "OFFICIAL");
		headers.add("X-Stub-Department-Id", "2");
		return headers;
	}
}
