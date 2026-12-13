package com.ekolagja.eko_lagja.notices.adapter.in.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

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
import org.springframework.transaction.annotation.Transactional;

import com.ekolagja.eko_lagja.notices.domain.Notice;
import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class UrgentNoticeBellTest {

	private static final long CENTER = 9001;
	private static final long SUNNY_HILL = 9002;
	private static final long ARTA = 9101;
	private static final long DRITON = 9102;
	private static final long OFFICIAL = 9104;

	@Autowired
	private MockMvc mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@BeforeEach
	void addPeople() {
		jdbc.update("insert into neighbourhoods (id, name) values (?, 'Center'), (?, 'Sunny Hill')", CENTER, SUNNY_HILL);
		addUser(ARTA, "RESIDENT", CENTER);
		addUser(DRITON, "RESIDENT", SUNNY_HILL);
		addUser(OFFICIAL, "OFFICIAL", null);
	}

	@Test
	void urgentNoticeRingsTheBellOnlyInItsNeighbourhood() throws Exception {
		long noticeId = publish("[" + CENTER + "]", true);

		mvc.perform(get("/api/notifications").headers(user(ARTA, "RESIDENT")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.unreadCount").value(1))
				.andExpect(jsonPath("$.items[0].type").value("NEW_NOTICE"))
				.andExpect(jsonPath("$.items[0].itemId").value(noticeId));
		expectQuietBell(DRITON, "RESIDENT");
		expectQuietBell(OFFICIAL, "OFFICIAL");
	}

	@Test
	void urgentNoticeForTheWholeMunicipalityRingsEveryResidentsBell() throws Exception {
		publish("[]", true);

		for (long resident : new long[] { ARTA, DRITON }) {
			mvc.perform(get("/api/notifications").headers(user(resident, "RESIDENT")))
					.andExpect(jsonPath("$.unreadCount").value(1));
		}
		expectQuietBell(OFFICIAL, "OFFICIAL");
	}

	@Test
	void normalNoticeStaysQuiet() throws Exception {
		publish("[" + CENTER + "]", false);

		expectQuietBell(ARTA, "RESIDENT");
	}

	@Test
	void unknownNeighbourhoodIsRefused() throws Exception {
		mvc.perform(post("/api/notices").headers(user(OFFICIAL, "OFFICIAL")).contentType(MediaType.APPLICATION_JSON)
				.content(noticeJson("[" + CENTER + ", 9999]", true)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("INVALID_NOTICE"))
				.andExpect(jsonPath("$.field").value("neighbourhoodIds"));
		expectQuietBell(ARTA, "RESIDENT");
	}

	private long publish(String neighbourhoodIds, boolean urgent) throws Exception {
		String body = mvc.perform(post("/api/notices").headers(user(OFFICIAL, "OFFICIAL"))
				.contentType(MediaType.APPLICATION_JSON).content(noticeJson(neighbourhoodIds, urgent)))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
		return ((Number) JsonPath.read(body, "$.id")).longValue();
	}

	private void expectQuietBell(long userId, String role) throws Exception {
		mvc.perform(get("/api/notifications").headers(user(userId, role)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items").isEmpty());
	}

	private void addUser(long id, String role, Long neighbourhoodId) {
		jdbc.update("insert into users (id, full_name, email, role, neighbourhood_id) values (?, ?, ?, ?, ?)",
				id, "User " + id, "user" + id + "@ekolagja.test", role, neighbourhoodId);
	}

	private static String noticeJson(String neighbourhoodIds, boolean urgent) {
		return """
				{"title": "Water cut", "content": "No water from 08:00 to 14:00.", "category": "WATER",
				 "neighbourhoodIds": %s, "urgent": %s, "expiresOn": "%s"}
				""".formatted(neighbourhoodIds, urgent, LocalDate.now(Notice.MUNICIPALITY_ZONE).plusDays(7));
	}

	private static HttpHeaders user(long id, String role) {
		HttpHeaders headers = new HttpHeaders();
		headers.add("X-Stub-User-Id", String.valueOf(id));
		headers.add("X-Stub-Role", role);
		return headers;
	}
}
