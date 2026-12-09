package com.ekolagja.eko_lagja.complaints.adapter.in.web;

import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.IN_PROGRESS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import com.ekolagja.eko_lagja.complaints.application.port.out.Complaints;
import com.ekolagja.eko_lagja.complaints.domain.Complaint;
import com.ekolagja.eko_lagja.complaints.domain.StatusChange;
import com.ekolagja.eko_lagja.shared.events.ComplaintStatusChanged;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@RecordApplicationEvents
class ConcurrentStatusChangeTest {

	private static final HttpHeaders OFFICIAL_A = official(3);
	private static final HttpHeaders OFFICIAL_B = official(4);

	@Autowired
	private MockMvc mvc;

	@Autowired
	private Complaints complaints;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private ApplicationEvents events;

	private Long complaintId;

	@BeforeEach
	void storeComplaint() {
		complaintId = complaints.save(Complaint.submit("Broken street light",
				"The light in front of the school does not turn on.", "Rruga B 12", null, null,
				21L, 2L, 5L, Instant.parse("2026-12-06T09:00:00Z"))).getId();
	}

	@AfterEach
	void removeComplaint() {
		jdbc.update("delete from complaint_status_changes where complaint_id = ?", complaintId);
		jdbc.update("delete from complaints where id = ?", complaintId);
		jdbc.update("delete from notifications where type = 'COMPLAINT_STATUS_CHANGED' and item_id = ?", complaintId);
	}

	@Test
	void secondOfTwoOfficialsChangingAtOnceGetsAConflictAndChangesNothing() {
		TransactionTemplate requestOfA = new TransactionTemplate(transactionManager);
		TransactionTemplate requestOfB = new TransactionTemplate(transactionManager);
		requestOfB.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

		requestOfA.executeWithoutResult(transaction -> {
			complaints.findById(complaintId).orElseThrow();
			requestOfB.executeWithoutResult(inner -> changeStatus(OFFICIAL_B, "IN_PROGRESS",
					status().isNoContent()));
			changeStatus(OFFICIAL_A, "REJECTED",
					status().isConflict(), jsonPath("$.error").value("CONFLICT"));
			transaction.setRollbackOnly();
		});

		Complaint stored = complaints.findById(complaintId).orElseThrow();
		assertThat(stored.getStatus()).isEqualTo(IN_PROGRESS);
		assertThat(stored.getStatusChanges()).extracting(StatusChange::toStatus).containsExactly(IN_PROGRESS);
		assertThat(events.stream(ComplaintStatusChanged.class))
				.extracting(ComplaintStatusChanged::toStatus)
				.containsExactly("IN_PROGRESS");
	}

	private void changeStatus(HttpHeaders official, String status, ResultMatcher... expected) {
		try {
			mvc.perform(patch("/api/complaints/{id}/status", complaintId)
					.headers(official)
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"status\": \"" + status + "\"}"))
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
