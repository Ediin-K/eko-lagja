package com.ekolagja.eko_lagja.complaints.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Path;
import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.ekolagja.eko_lagja.complaints.adapter.out.users.ComplaintsStaffFixture;
import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class ComplaintPhotoControllerTest {

	private static final String VALID = """
			{"title": "Broken street light",
			 "description": "The light in front of the school does not turn on.",
			 "address": "Rruga B 12",
			 "categoryId": 2,
			 "neighbourhoodId": 5}
			""";
	private static final HttpHeaders RESIDENT = user(21, "RESIDENT");
	private static final HttpHeaders OTHER_RESIDENT = user(22, "RESIDENT");
	private static final HttpHeaders ADMINISTRATOR = user(1, "ADMINISTRATOR");
	private static final HttpHeaders HANDLING_OFFICIAL = official(3, 2);
	private static final HttpHeaders OTHER_OFFICIAL = official(4, 1);
	private static final HttpHeaders VISITOR = new HttpHeaders();
	private static final byte[] JPEG = jpeg(200);
	private static final byte[] PNG = bytes(new byte[] { (byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n' }, 50);

	@TempDir
	static Path filesFolder;

	@Autowired
	private MockMvc mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@BeforeEach
	void addStaff() {
		ComplaintsStaffFixture.insert(jdbc);
	}

	@DynamicPropertySource
	static void filesFolder(DynamicPropertyRegistry registry) {
		registry.add("app.notices.files-dir", () -> filesFolder.toString());
	}

	@Test
	void residentAddsAPhotoAndSeesItAgain() throws Exception {
		Long complaintId = submittedComplaintId();

		Long photoId = upload(RESIDENT, complaintId, "light.jpg", "image/jpeg", JPEG)
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString().transform(ComplaintPhotoControllerTest::idOf);

		mvc.perform(get("/api/complaints/{id}/photos", complaintId).headers(RESIDENT))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(photoId))
				.andExpect(jsonPath("$[0].fileName").doesNotExist());
		byte[] served = mvc.perform(get("/api/complaints/{id}/photos/{photoId}", complaintId, photoId)
				.headers(RESIDENT))
				.andExpect(status().isOk())
				.andExpect(content().contentType("image/jpeg"))
				.andExpect(header().string("X-Content-Type-Options", "nosniff"))
				.andExpect(header().string("Cache-Control", "no-store, private"))
				.andReturn().getResponse().getContentAsByteArray();
		assertThat(served).isEqualTo(JPEG);
	}

	@Test
	void aPngPhotoIsAccepted() throws Exception {
		Long complaintId = submittedComplaintId();

		upload(RESIDENT, complaintId, "light.png", "image/png", PNG).andExpect(status().isCreated());
	}

	@Test
	void staffOfTheHandlingDepartmentSeeTheirPhotosButCannotAddOne() throws Exception {
		Long complaintId = submittedComplaintId();
		Long photoId = uploaded(RESIDENT, complaintId);

		mvc.perform(get("/api/complaints/{id}/photos", complaintId).headers(HANDLING_OFFICIAL))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(photoId));
		mvc.perform(get("/api/complaints/{id}/photos/{photoId}", complaintId, photoId).headers(HANDLING_OFFICIAL))
				.andExpect(status().isOk());
		upload(HANDLING_OFFICIAL, complaintId, "x.jpg", "image/jpeg", JPEG)
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.error").value("NOT_ALLOWED"));
	}

	@Test
	void nobodyElseSeesOrAddsPhotos() throws Exception {
		Long complaintId = submittedComplaintId();
		Long photoId = uploaded(RESIDENT, complaintId);

		for (HttpHeaders stranger : new HttpHeaders[] { OTHER_RESIDENT, OTHER_OFFICIAL, ADMINISTRATOR, VISITOR }) {
			mvc.perform(get("/api/complaints/{id}/photos", complaintId).headers(stranger))
					.andExpect(status().isNotFound())
					.andExpect(jsonPath("$.error").value("NOT_FOUND"));
			mvc.perform(get("/api/complaints/{id}/photos/{photoId}", complaintId, photoId).headers(stranger))
					.andExpect(status().isNotFound());
			upload(stranger, complaintId, "x.jpg", "image/jpeg", JPEG).andExpect(status().isNotFound());
		}
	}

	@Test
	void aPhotoIsNotReachableThroughAnotherComplaint() throws Exception {
		Long first = submittedComplaintId();
		Long second = submittedComplaintId();
		Long photoId = uploaded(RESIDENT, first);

		mvc.perform(get("/api/complaints/{id}/photos/{photoId}", second, photoId).headers(RESIDENT))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.error").value("NOT_FOUND"));
	}

	@Test
	void unknownComplaintAndUnknownPhotoAreNotFound() throws Exception {
		Long complaintId = submittedComplaintId();

		mvc.perform(get("/api/complaints/{id}/photos", 99999).headers(RESIDENT)).andExpect(status().isNotFound());
		mvc.perform(get("/api/complaints/{id}/photos/{photoId}", complaintId, 99999).headers(RESIDENT))
				.andExpect(status().isNotFound());
	}

	@Test
	void documentsAndFakeImagesAreRejectedWithACode() throws Exception {
		Long complaintId = submittedComplaintId();
		byte[] pdf = bytes(new byte[] { '%', 'P', 'D', 'F', '-' }, 50);

		upload(RESIDENT, complaintId, "a.pdf", "application/pdf", pdf)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("PHOTO_REJECTED"))
				.andExpect(jsonPath("$.reason").value("TYPE_NOT_ALLOWED"));
		upload(RESIDENT, complaintId, "a.exe", "text/plain", new byte[] { 'M', 'Z', 1, 2 })
				.andExpect(jsonPath("$.reason").value("TYPE_NOT_ALLOWED"));
		upload(RESIDENT, complaintId, "a.jpg", "image/jpeg", new byte[] { 'M', 'Z', 1, 2, 3, 4 })
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.reason").value("CONTENT_MISMATCH"));
		upload(RESIDENT, complaintId, "a.jpg", "image/jpeg", new byte[0])
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.reason").value("EMPTY"));
		mvc.perform(multipart("/api/complaints/{id}/photos", complaintId).headers(RESIDENT))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.reason").value("EMPTY"));
		mvc.perform(get("/api/complaints/{id}/photos", complaintId).headers(RESIDENT))
				.andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	void aPhotoOverTenMegabytesIsRejected() throws Exception {
		Long complaintId = submittedComplaintId();

		upload(RESIDENT, complaintId, "big.jpg", "image/jpeg", jpeg(10 * 1024 * 1024 + 1))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("PHOTO_REJECTED"))
				.andExpect(jsonPath("$.reason").value("TOO_LARGE"));
	}

	@Test
	void aComplaintTakesAtMostFivePhotos() throws Exception {
		Long complaintId = submittedComplaintId();
		for (int i = 0; i < 5; i++) {
			uploaded(RESIDENT, complaintId);
		}

		upload(RESIDENT, complaintId, "six.jpg", "image/jpeg", JPEG)
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.error").value("PHOTO_NOT_ALLOWED"))
				.andExpect(jsonPath("$.reason").value("LIMIT_REACHED"));
	}

	@Test
	void noPhotoCanBeAddedToAClosedComplaintButItsPhotosStayVisible() throws Exception {
		Long complaintId = submittedComplaintId();
		Long photoId = uploaded(RESIDENT, complaintId);
		changeStatus(complaintId, "{\"status\": \"IN_PROGRESS\"}");
		changeStatus(complaintId, "{\"status\": \"RESOLVED\"}");

		upload(RESIDENT, complaintId, "late.jpg", "image/jpeg", JPEG)
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.error").value("PHOTO_NOT_ALLOWED"))
				.andExpect(jsonPath("$.reason").value("COMPLAINT_CLOSED"));
		mvc.perform(get("/api/complaints/{id}/photos/{photoId}", complaintId, photoId).headers(RESIDENT))
				.andExpect(status().isOk());
	}

	@Test
	void residentRemovesAPhotoOfAnOpenComplaint() throws Exception {
		Long complaintId = submittedComplaintId();
		Long removed = uploaded(RESIDENT, complaintId);
		Long kept = uploaded(RESIDENT, complaintId);

		mvc.perform(delete("/api/complaints/{id}/photos/{photoId}", complaintId, removed).headers(RESIDENT))
				.andExpect(status().isNoContent());

		mvc.perform(get("/api/complaints/{id}/photos", complaintId).headers(RESIDENT))
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(kept));
		mvc.perform(get("/api/complaints/{id}/photos/{photoId}", complaintId, removed).headers(RESIDENT))
				.andExpect(status().isNotFound());
		mvc.perform(delete("/api/complaints/{id}/photos/{photoId}", complaintId, removed).headers(RESIDENT))
				.andExpect(status().isNotFound());
	}

	@Test
	void staffCannotRemoveAPhoto() throws Exception {
		Long complaintId = submittedComplaintId();
		Long photoId = uploaded(RESIDENT, complaintId);

		mvc.perform(delete("/api/complaints/{id}/photos/{photoId}", complaintId, photoId)
				.headers(HANDLING_OFFICIAL))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.error").value("NOT_ALLOWED"));
		mvc.perform(get("/api/complaints/{id}/photos", complaintId).headers(RESIDENT))
				.andExpect(jsonPath("$.length()").value(1));
	}

	@Test
	void peopleWhoMustNotKnowTheComplaintGetNotFoundWhenRemoving() throws Exception {
		Long complaintId = submittedComplaintId();
		Long photoId = uploaded(RESIDENT, complaintId);

		for (HttpHeaders stranger : new HttpHeaders[] { OTHER_RESIDENT, OTHER_OFFICIAL, ADMINISTRATOR, VISITOR }) {
			mvc.perform(delete("/api/complaints/{id}/photos/{photoId}", complaintId, photoId).headers(stranger))
					.andExpect(status().isNotFound())
					.andExpect(jsonPath("$.error").value("NOT_FOUND"));
		}
		mvc.perform(get("/api/complaints/{id}/photos", complaintId).headers(RESIDENT))
				.andExpect(jsonPath("$.length()").value(1));
	}

	@Test
	void aPhotoCannotBeRemovedThroughAnotherComplaint() throws Exception {
		Long first = submittedComplaintId();
		Long second = submittedComplaintId();
		Long photoId = uploaded(RESIDENT, first);

		mvc.perform(delete("/api/complaints/{id}/photos/{photoId}", second, photoId).headers(RESIDENT))
				.andExpect(status().isNotFound());
		mvc.perform(delete("/api/complaints/{id}/photos/{photoId}", second, 99999).headers(RESIDENT))
				.andExpect(status().isNotFound());
		mvc.perform(get("/api/complaints/{id}/photos", first).headers(RESIDENT))
				.andExpect(jsonPath("$.length()").value(1));
	}

	@Test
	void noPhotoCanBeRemovedFromAClosedComplaint() throws Exception {
		Long complaintId = submittedComplaintId();
		Long photoId = uploaded(RESIDENT, complaintId);
		changeStatus(complaintId, "{\"status\": \"IN_PROGRESS\"}");
		changeStatus(complaintId, "{\"status\": \"REJECTED\"}");

		mvc.perform(delete("/api/complaints/{id}/photos/{photoId}", complaintId, photoId).headers(RESIDENT))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.error").value("PHOTO_NOT_ALLOWED"))
				.andExpect(jsonPath("$.reason").value("COMPLAINT_CLOSED"));
		mvc.perform(get("/api/complaints/{id}/photos", complaintId).headers(RESIDENT))
				.andExpect(jsonPath("$.length()").value(1));
	}

	private void changeStatus(Long complaintId, String json) throws Exception {
		mvc.perform(patch("/api/complaints/{id}/status", complaintId)
				.headers(HANDLING_OFFICIAL)
				.contentType(MediaType.APPLICATION_JSON)
				.content(json))
				.andExpect(status().isNoContent());
	}

	private Long uploaded(HttpHeaders headers, Long complaintId) throws Exception {
		return upload(headers, complaintId, "light.jpg", "image/jpeg", JPEG)
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString().transform(ComplaintPhotoControllerTest::idOf);
	}

	private ResultActions upload(HttpHeaders headers, Long complaintId, String name, String type, byte[] content)
			throws Exception {
		return mvc.perform(multipart("/api/complaints/{id}/photos", complaintId)
				.file(new MockMultipartFile("file", name, type, content))
				.headers(headers));
	}

	private Long submittedComplaintId() throws Exception {
		String body = mvc.perform(post("/api/complaints")
				.headers(RESIDENT)
				.contentType(MediaType.APPLICATION_JSON)
				.content(VALID))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return idOf(body);
	}

	private static Long idOf(String body) {
		return ((Number) JsonPath.read(body, "$.id")).longValue();
	}

	private static byte[] jpeg(int size) {
		return bytes(new byte[] { (byte) 0xFF, (byte) 0xD8, (byte) 0xFF }, size);
	}

	private static byte[] bytes(byte[] signature, int size) {
		byte[] content = Arrays.copyOf(signature, size);
		Arrays.fill(content, signature.length, size, (byte) 7);
		return content;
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
