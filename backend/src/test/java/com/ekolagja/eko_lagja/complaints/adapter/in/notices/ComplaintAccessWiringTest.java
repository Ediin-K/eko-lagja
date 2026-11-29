package com.ekolagja.eko_lagja.complaints.adapter.in.notices;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.ekolagja.eko_lagja.complaints.application.port.out.Complaints;
import com.ekolagja.eko_lagja.complaints.domain.Complaint;
import com.ekolagja.eko_lagja.notices.application.port.out.ComplaintAccess;

@SpringBootTest
@ActiveProfiles("dev")
@Transactional
class ComplaintAccessWiringTest {

	private static final Long RESIDENT_ID = 21L;
	private static final Long STREET_LIGHTS_CATEGORY_ID = 2L;

	@Autowired
	private ComplaintAccess complaintAccess;

	@Autowired
	private Complaints complaints;

	private Long complaintId;

	@BeforeEach
	void saveComplaint() {
		complaintId = complaints.save(Complaint.submit("Broken street light",
				"The light in front of the school does not turn on.", "Rruga B 12", 42.6629, 21.1655,
				RESIDENT_ID, STREET_LIGHTS_CATEGORY_ID, 5L, Instant.now())).getId();
	}

	@AfterEach
	void signOut() {
		RequestContextHolder.resetRequestAttributes();
	}

	@Test
	void noticesGetsTheComplaintsAdapter() {
		assertThat(complaintAccess).isInstanceOf(ComplaintAccessAdapter.class);
	}

	@Test
	void residentAndHandlingOfficialAreRecognisedFromTheRequest() {
		signIn(RESIDENT_ID, "RESIDENT", null);
		assertThat(complaintAccess.canView(RESIDENT_ID, complaintId)).isTrue();
		assertThat(complaintAccess.canAddPhoto(RESIDENT_ID, complaintId)).isTrue();

		signIn(3L, "OFFICIAL", 2L);
		assertThat(complaintAccess.canView(3L, complaintId)).isTrue();
		assertThat(complaintAccess.canAddPhoto(3L, complaintId)).isFalse();

		signIn(4L, "OFFICIAL", 1L);
		assertThat(complaintAccess.canView(4L, complaintId)).isFalse();
	}

	@Test
	void withoutARequestNobodyGetsAccess() {
		assertThat(complaintAccess.canView(RESIDENT_ID, complaintId)).isFalse();
		assertThat(complaintAccess.canAddPhoto(RESIDENT_ID, complaintId)).isFalse();
	}

	private static void signIn(Long id, String role, Long departmentId) {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.addHeader("X-Stub-User-Id", id.toString());
		request.addHeader("X-Stub-Role", role);
		if (departmentId != null) {
			request.addHeader("X-Stub-Department-Id", departmentId.toString());
		}
		RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
	}
}
