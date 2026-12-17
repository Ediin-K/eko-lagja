package com.ekolagja.eko_lagja.complaints.adapter.out.users;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("dev")
@Transactional
class UsersDirectoriesTest {

	@Autowired
	private UsersResponsibleStaff staff;

	@Autowired
	private UsersNeighbourhoodDirectory neighbourhoods;

	@Autowired
	private UsersDepartmentDirectory departments;

	@Autowired
	private JdbcTemplate jdbc;

	@BeforeEach
	void addStaff() {
		ComplaintsStaffFixture.insert(jdbc);
	}

	@Test
	void onlyExistingNeighbourhoodsExist() {
		assertThat(neighbourhoods.exists(1L)).isTrue();
		assertThat(neighbourhoods.exists(250L)).isFalse();
		assertThat(neighbourhoods.exists(0L)).isFalse();
		assertThat(neighbourhoods.exists(null)).isFalse();
	}

	@Test
	void seededDepartmentsExistAndHaveNames() {
		assertThat(departments.ids()).containsExactly(1L, 2L, 3L);
		departments.ids().forEach(id -> {
			assertThat(departments.exists(id)).isTrue();
			assertThat(departments.nameOf(id)).isNotBlank();
		});
		assertThat(departments.exists(4L)).isFalse();
		assertThat(departments.exists(null)).isFalse();
		assertThat(departments.nameOf(4L)).isNull();
		assertThat(departments.nameOf(null)).isNull();
	}

	@Test
	void seededOfficialsAreFoundByDepartmentAndNeighbourhood() {
		assertThat(staff.officialsFor(2L, 1L)).containsExactly(21L, 22L);
		assertThat(staff.officialsFor(2L, 3L)).containsExactly(21L, 23L);
		assertThat(staff.officialsFor(1L, 1L)).containsExactly(11L, 12L);
		assertThat(staff.officialsFor(3L, 2L)).containsExactly(31L, 33L);
		assertThat(staff.officialsFor(4L, 1L)).isEmpty();
		assertThat(staff.officialsFor(null, 1L)).isEmpty();
		assertThat(staff.officialsFor(2L, null)).isEmpty();
	}

	@Test
	void anOfficialCoversOnlyTheirDepartmentAndNeighbourhoods() {
		assertThat(staff.covers(22L, 2L, 1L)).isTrue();
		assertThat(staff.covers(22L, 2L, 2L)).isFalse();
		assertThat(staff.covers(22L, 1L, 1L)).isFalse();
		assertThat(staff.covers(1L, 2L, 1L)).isFalse();
		assertThat(staff.covers(null, 2L, 1L)).isFalse();
	}

	@Test
	void seededOfficialsHaveNames() {
		assertThat(staff.nameOf(21L)).isEqualTo("Mimoza Kelmendi");
		assertThat(staff.nameOf(33L)).isEqualTo("Ilir Sopi");
		assertThat(staff.nameOf(9999L)).isNull();
		assertThat(staff.nameOf(null)).isNull();
	}

	@Test
	void aNewOfficialWithoutNeighbourhoodsCoversTheWholeDepartment() {
		jdbc.update("insert into users (id, full_name, email, role, department_id) values (?, ?, ?, 'OFFICIAL', ?)",
				9500L, "Official 9500", "official9500@ekolagja.test", 3L);
		assertThat(staff.officialsFor(3L, 1L)).contains(9500L);
		assertThat(staff.officialsFor(3L, 3L)).contains(9500L);
		assertThat(staff.officialsFor(2L, 1L)).doesNotContain(9500L);
		assertThat(staff.covers(9500L, 3L, 2L)).isTrue();
		assertThat(staff.nameOf(9500L)).isEqualTo("Official 9500");
	}
}
