package com.ekolagja.eko_lagja.users.adapter.in.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthControllerTest {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private JwtEncoder encoder;

	@BeforeEach
	void neighbourhood() {
		jdbc.update("insert into neighbourhoods (id, name) values (1, 'Qendra')");
	}

	private static String registerBody(String email, String password) {
		return "{\"fullName\":\"Arta Krasniqi\",\"email\":\"" + email + "\",\"password\":\"" + password
				+ "\",\"neighbourhoodId\":1}";
	}

	private String registerAndGetToken(String email) throws Exception {
		String body = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
				.content(registerBody(email, "longenough")))
				.andExpect(status().isCreated())
				.andExpect(header().string("Cache-Control", "no-store"))
				.andExpect(jsonPath("$.user.role").value("RESIDENT"))
				.andExpect(jsonPath("$.user.password").doesNotExist())
				.andExpect(jsonPath("$.user.passwordHash").doesNotExist())
				.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
		return JsonPath.read(body, "$.token");
	}

	@Test
	void registerThenUseTheTokenOnMe() throws Exception {
		String token = registerAndGetToken("arta@example.test");

		mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("arta@example.test"))
				.andExpect(jsonPath("$.fullName").value("Arta Krasniqi"))
				.andExpect(jsonPath("$.role").value("RESIDENT"));
	}

	@Test
	void passwordIsStoredHashed() throws Exception {
		registerAndGetToken("arta@example.test");

		String stored = jdbc.queryForObject("select password_hash from users where email = 'arta@example.test'",
				String.class);
		assertThat(stored).startsWith("$2").doesNotContain("longenough");
	}

	@Test
	void loginGivesATokenAndWrongCredentialsLookTheSame() throws Exception {
		registerAndGetToken("arta@example.test");

		mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"ARTA@example.test\",\"password\":\"longenough\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").isNotEmpty());
		mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"arta@example.test\",\"password\":\"wrong-password\"}"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.error").value("INVALID_CREDENTIALS"));
		mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"nobody@example.test\",\"password\":\"longenough\"}"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.error").value("INVALID_CREDENTIALS"));
	}

	@Test
	void registerRejectsDuplicatesAndBadInput() throws Exception {
		registerAndGetToken("arta@example.test");

		mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
				.content(registerBody("arta@example.test", "longenough")))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.error").value("EMAIL_TAKEN"));
		mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
				.content(registerBody("other@example.test", "short")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("INVALID_REGISTRATION"))
				.andExpect(jsonPath("$.field").value("password"))
				.andExpect(jsonPath("$.reason").value("TOO_SHORT"));
		mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("not json"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void meNeedsAValidToken() throws Exception {
		mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
		mvc.perform(get("/api/auth/me").header("Authorization", "Bearer not.a.token"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.error").value("UNAUTHENTICATED"));
	}

	@Test
	void anExpiredTokenIsRefused() throws Exception {
		Instant past = Instant.now().minusSeconds(7200);
		String expired = encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),
				JwtClaimsSet.builder().subject("1").claim("role", "RESIDENT").issuedAt(past.minusSeconds(60))
						.expiresAt(past).build())).getTokenValue();

		mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + expired))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void aTokenSignedWithAnotherKeyIsRefused() throws Exception {
		String token = registerAndGetToken("arta@example.test");
		String[] parts = token.split("\\.");
		String forged = parts[0] + "." + parts[1] + "." + "A".repeat(parts[2].length());

		mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + forged))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void theTokenIsUsedByTheOtherModules() throws Exception {
		String token = registerAndGetToken("arta@example.test");

		mvc.perform(get("/api/complaint-categories")).andExpect(status().isForbidden());
		mvc.perform(get("/api/complaint-categories").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk());
	}

	@Test
	void stubHeadersAreIgnoredWithoutTheTestStub() throws Exception {
		mvc.perform(get("/api/complaint-categories").header("X-Stub-User-Id", "90")
				.header("X-Stub-Role", "ADMINISTRATOR"))
				.andExpect(status().isForbidden());
	}

	@Test
	void neighbourhoodsArePublicForTheRegisterForm() throws Exception {
		mvc.perform(get("/api/neighbourhoods"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(1))
				.andExpect(jsonPath("$[0].name").value("Qendra"));
	}
}
