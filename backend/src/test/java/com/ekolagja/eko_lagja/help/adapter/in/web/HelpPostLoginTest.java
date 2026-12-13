package com.ekolagja.eko_lagja.help.adapter.in.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class HelpPostLoginTest {

	private static final String API = "/api/help-posts";
	private static final String REQUEST = """
			{"type":"REQUEST","title":"Groceries","description":"Carry two bags","category":"Errands"}
			""";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@BeforeEach
	void neighbourhoods() {
		jdbc.update("insert into neighbourhoods (id, name) values (8001, 'Qendra'), (8002, 'Dardania')");
	}

	@Test
	void aRegisteredResidentPublishesAndOnlyNeighboursSeeThePost() throws Exception {
		String author = register("author@example.test", 8001);
		String neighbour = register("neighbour@example.test", 8001);
		String outsider = register("outsider@example.test", 8002);

		mvc.perform(post(API).header("Authorization", author).contentType(MediaType.APPLICATION_JSON)
				.content(REQUEST)).andExpect(status().isCreated());

		mvc.perform(get(API).header("Authorization", neighbour))
				.andExpectAll(status().isOk(), jsonPath("$.length()").value(1));
		mvc.perform(get(API).header("Authorization", outsider))
				.andExpectAll(status().isOk(), jsonPath("$.length()").value(0));
	}

	@Test
	void identityHeadersAreIgnored() throws Exception {
		register("author@example.test", 8001);

		mvc.perform(get(API).header("X-Stub-User-Id", "1").header("X-Stub-Role", "RESIDENT"))
				.andExpectAll(status().isForbidden(), jsonPath("$.error").value("NOT_ALLOWED"));
	}

	private String register(String email, long neighbourhoodId) throws Exception {
		String body = "{\"fullName\":\"Arta Krasniqi\",\"email\":\"" + email
				+ "\",\"password\":\"longenough\",\"neighbourhoodId\":" + neighbourhoodId + "}";
		String session = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isCreated()).andReturn().getResponse()
				.getContentAsString(StandardCharsets.UTF_8);
		return "Bearer " + JsonPath.read(session, "$.token");
	}
}
