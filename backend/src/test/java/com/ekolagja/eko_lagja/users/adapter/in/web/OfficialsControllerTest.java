package com.ekolagja.eko_lagja.users.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class OfficialsControllerTest {

	private static final String ROADS = "{\"fullName\":\"Lirim Gashi\",\"email\":\"Lirim.Gashi@Example.test\","
			+ "\"password\":\"temporary-pass\",\"departmentId\":1}";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private JwtEncoder encoder;

	@BeforeEach
	void data() {
		jdbc.update("insert into departments (id, name) values (1, 'Roads')");
		jdbc.update("insert into departments (id, name) values (2, 'Lighting')");
		jdbc.update("insert into neighbourhoods (id, name) values (1, 'Qendra')");
		jdbc.update("insert into users (id, full_name, email, role, neighbourhood_id, department_id) "
				+ "values (900, 'Admin', 'admin@example.test', 'ADMINISTRATOR', null, null)");
		jdbc.update("insert into users (id, full_name, email, role, neighbourhood_id, department_id) "
				+ "values (901, 'Resident', 'resident@example.test', 'RESIDENT', 1, null)");
		jdbc.update("insert into users (id, full_name, email, role, neighbourhood_id, department_id) "
				+ "values (902, 'Official', 'official@example.test', 'OFFICIAL', null, 2)");
	}

	@Test
	void administratorCreatesAnOfficialWhoCanThenLogIn() throws Exception {
		create(admin(), ROADS)
				.andExpect(status().isCreated())
				.andExpect(header().string("Cache-Control", "no-store"))
				.andExpect(jsonPath("$.role").value("OFFICIAL"))
				.andExpect(jsonPath("$.fullName").value("Lirim Gashi"))
				.andExpect(jsonPath("$.email").value("lirim.gashi@example.test"))
				.andExpect(jsonPath("$.departmentId").value(1))
				.andExpect(jsonPath("$.password").doesNotExist())
				.andExpect(jsonPath("$.passwordHash").doesNotExist());

		mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"lirim.gashi@example.test\",\"password\":\"temporary-pass\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.user.role").value("OFFICIAL"))
				.andExpect(jsonPath("$.user.departmentId").value(1));
	}

	@Test
	void passwordIsStoredHashedAndNeverReturnedInTheList() throws Exception {
		create(admin(), ROADS).andExpect(status().isCreated());

		String stored = jdbc.queryForObject("select password_hash from users where email = 'lirim.gashi@example.test'",
				String.class);
		assertThat(stored).startsWith("$2").doesNotContain("temporary-pass");
		mvc.perform(get("/api/admin/officials").header("Authorization", admin()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].fullName").value("Lirim Gashi"))
				.andExpect(jsonPath("$[*].passwordHash").doesNotExist())
				.andExpect(jsonPath("$[*].role").value(org.hamcrest.Matchers.everyItem(
						org.hamcrest.Matchers.is("OFFICIAL"))));
	}

	@Test
	void everyoneButTheAdministratorIsRefused() throws Exception {
		String[] others = { null, token(901, "RESIDENT", null), token(902, "OFFICIAL", 2L) };
		for (String authorization : others) {
			create(authorization, ROADS)
					.andExpect(status().isForbidden())
					.andExpect(jsonPath("$.error").value("NOT_ALLOWED"));
			ResultActions list = authorization == null ? mvc.perform(get("/api/admin/officials"))
					: mvc.perform(get("/api/admin/officials").header("Authorization", authorization));
			list.andExpect(status().isForbidden());
			ResultActions departments = authorization == null ? mvc.perform(get("/api/admin/departments"))
					: mvc.perform(get("/api/admin/departments").header("Authorization", authorization));
			departments.andExpect(status().isForbidden());
		}
		Integer count = jdbc.queryForObject("select count(*) from users where email = 'lirim.gashi@example.test'",
				Integer.class);
		assertThat(count).isZero();
	}

	@Test
	void aTokenClaimingAdministratorWithoutTheRightKeyIsRefused() throws Exception {
		String forged = token(900, "ADMINISTRATOR", null);
		String[] parts = forged.substring("Bearer ".length()).split("\\.");

		create("Bearer " + parts[0] + "." + parts[1] + "." + "A".repeat(parts[2].length()), ROADS)
				.andExpect(status().isUnauthorized());
	}

	@Test
	void takenEmailIsRefusedWithACodeWhateverTheCase() throws Exception {
		create(admin(), ROADS).andExpect(status().isCreated());

		create(admin(), ROADS.replace("Lirim.Gashi@Example.test", "LIRIM.GASHI@example.test"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.error").value("EMAIL_TAKEN"));
		create(admin(), ROADS.replace("Lirim.Gashi@Example.test", "resident@example.test"))
				.andExpect(status().isConflict());
	}

	@Test
	void badInputIsRefusedWithACodeAndAField() throws Exception {
		create(admin(), ROADS.replace("Lirim Gashi", " "))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("INVALID_OFFICIAL"))
				.andExpect(jsonPath("$.field").value("fullName"))
				.andExpect(jsonPath("$.reason").value("MISSING"));
		create(admin(), ROADS.replace("Lirim.Gashi@Example.test", "not-an-email"))
				.andExpect(jsonPath("$.field").value("email"))
				.andExpect(jsonPath("$.reason").value("INVALID"));
		create(admin(), ROADS.replace("temporary-pass", "short"))
				.andExpect(jsonPath("$.field").value("password"))
				.andExpect(jsonPath("$.reason").value("TOO_SHORT"));
		create(admin(), ROADS.replace("\"departmentId\":1", "\"departmentId\":99"))
				.andExpect(jsonPath("$.field").value("departmentId"))
				.andExpect(jsonPath("$.reason").value("INVALID"));
		create(admin(), ROADS.replace(",\"departmentId\":1", ""))
				.andExpect(jsonPath("$.field").value("departmentId"))
				.andExpect(jsonPath("$.reason").value("MISSING"));
		create(admin(), "not json").andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
		Integer count = jdbc.queryForObject("select count(*) from users where role = 'OFFICIAL'", Integer.class);
		assertThat(count).isEqualTo(1);
	}

	@Test
	void administratorSeesTheDepartmentsToChooseFrom() throws Exception {
		mvc.perform(get("/api/admin/departments").header("Authorization", admin()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].name").value("Lighting"))
				.andExpect(jsonPath("$[1].id").value(1));
	}

	private ResultActions create(String authorization, String body) throws Exception {
		var request = post("/api/admin/officials").contentType(MediaType.APPLICATION_JSON).content(body);
		if (authorization != null) {
			request = request.header("Authorization", authorization);
		}
		return mvc.perform(request);
	}

	private String admin() {
		return token(900, "ADMINISTRATOR", null);
	}

	private String token(long id, String role, Long departmentId) {
		Instant now = Instant.now();
		JwtClaimsSet.Builder claims = JwtClaimsSet.builder().subject(Long.toString(id)).claim("role", role)
				.issuedAt(now).expiresAt(now.plusSeconds(3600));
		if (departmentId != null) {
			claims.claim("dept", departmentId);
		}
		return "Bearer " + encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),
				claims.build())).getTokenValue();
	}
}
