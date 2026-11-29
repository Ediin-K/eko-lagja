package com.ekolagja.eko_lagja.complaints.adapter.out.shared;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

class StubCurrentUserTest {

	private final StubCurrentUser currentUser = new StubCurrentUser();

	@AfterEach
	void forgetRequest() {
		RequestContextHolder.resetRequestAttributes();
	}

	@Test
	void withoutARequestNobodyIsLoggedIn() {
		assertThat(currentUser.id()).isEmpty();
		assertThat(currentUser.isOfficial()).isFalse();
		assertThat(currentUser.isAdministrator()).isFalse();
		assertThat(currentUser.departmentId()).isEmpty();
	}

	@Test
	void residentHasAnIdAndNoStaffRole() {
		request("21", "RESIDENT", null);

		assertThat(currentUser.id()).contains(21L);
		assertThat(currentUser.isOfficial()).isFalse();
		assertThat(currentUser.isAdministrator()).isFalse();
	}

	@Test
	void officialHasADepartment() {
		request("3", "official", "4");

		assertThat(currentUser.id()).contains(3L);
		assertThat(currentUser.isOfficial()).isTrue();
		assertThat(currentUser.isAdministrator()).isFalse();
		assertThat(currentUser.departmentId()).contains(4L);
	}

	@Test
	void administratorIsNotAnOfficialAndHasNoDepartment() {
		request("1", "ADMINISTRATOR", "4");

		assertThat(currentUser.isAdministrator()).isTrue();
		assertThat(currentUser.isOfficial()).isFalse();
		assertThat(currentUser.departmentId()).isEmpty();
	}

	@Test
	void roleWithoutAValidUserCountsForNothing() {
		for (String id : new String[] { null, "", "abc", "0", "-5" }) {
			request(id, "OFFICIAL", "4");

			assertThat(currentUser.id()).as("id %s", id).isEmpty();
			assertThat(currentUser.isOfficial()).as("id %s", id).isFalse();
			assertThat(currentUser.departmentId()).as("id %s", id).isEmpty();
		}
	}

	private static void request(String userId, String role, String departmentId) {
		MockHttpServletRequest request = new MockHttpServletRequest();
		if (userId != null) {
			request.addHeader(StubCurrentUser.USER_ID_HEADER, userId);
		}
		request.addHeader(StubCurrentUser.ROLE_HEADER, role);
		if (departmentId != null) {
			request.addHeader(StubCurrentUser.DEPARTMENT_ID_HEADER, departmentId);
		}
		RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
	}
}
