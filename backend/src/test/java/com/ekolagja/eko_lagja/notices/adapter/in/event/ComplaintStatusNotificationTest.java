package com.ekolagja.eko_lagja.notices.adapter.in.event;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.ekolagja.eko_lagja.shared.events.ComplaintStatusChanged;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class ComplaintStatusNotificationTest {

	private static final long RESIDENT_ID = 901L;
	private static final ComplaintStatusChanged STATUS_CHANGED = new ComplaintStatusChanged(42L, RESIDENT_ID,
			"RECEIVED", "IN_PROGRESS", Instant.parse("2026-12-07T10:00:00Z"));

	@Autowired
	private MockMvc mvc;

	@Autowired
	private ApplicationEventPublisher events;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@Autowired
	private JdbcTemplate jdbc;

	@AfterEach
	void removeTheResidentsNotifications() {
		jdbc.update("delete from notifications where recipient_id = ?", RESIDENT_ID);
	}

	@Test
	void residentGetsABellNotificationOnceTheStatusChangeIsSaved() throws Exception {
		new TransactionTemplate(transactionManager).executeWithoutResult(status -> events.publishEvent(STATUS_CHANGED));

		mvc.perform(get("/api/notifications").headers(resident()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items.length()").value(1))
				.andExpect(jsonPath("$.items[0].type").value("COMPLAINT_STATUS_CHANGED"))
				.andExpect(jsonPath("$.items[0].itemId").value(42))
				.andExpect(jsonPath("$.unreadCount").value(1));
	}

	@Test
	void noNotificationWhenTheStatusChangeIsRolledBack() throws Exception {
		new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
			events.publishEvent(STATUS_CHANGED);
			status.setRollbackOnly();
		});

		mvc.perform(get("/api/notifications").headers(resident()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items.length()").value(0));
	}

	@Test
	void eventPublishedOutsideATransactionStillNotifies() throws Exception {
		events.publishEvent(STATUS_CHANGED);

		mvc.perform(get("/api/notifications").headers(resident()))
				.andExpect(jsonPath("$.items.length()").value(1));
	}

	private static HttpHeaders resident() {
		HttpHeaders headers = new HttpHeaders();
		headers.add("X-Stub-User-Id", String.valueOf(RESIDENT_ID));
		headers.add("X-Stub-Role", "RESIDENT");
		return headers;
	}
}
