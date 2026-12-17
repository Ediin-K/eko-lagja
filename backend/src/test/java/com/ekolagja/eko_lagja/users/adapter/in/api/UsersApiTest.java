package com.ekolagja.eko_lagja.users.adapter.in.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.ekolagja.eko_lagja.complaints.adapter.out.users.ComplaintsStaffFixture;
import com.ekolagja.eko_lagja.users.UsersApi;

@SpringBootTest
@ActiveProfiles("dev")
@Transactional
class UsersApiTest {

	private static final Long CENTER = 9001L;
	private static final Long SUNNY_HILL = 9002L;
	private static final Long EMPTY = 9003L;
	private static final Long ARTA = 9101L;
	private static final Long DRITON = 9102L;
	private static final Long NEWCOMER = 9103L;
	private static final Long OFFICIAL = 9104L;

	@Autowired
	private UsersApi users;

	@Autowired
	private JdbcTemplate jdbc;

	@BeforeEach
	void addPeople() {
		ComplaintsStaffFixture.insert(jdbc);
		addNeighbourhood(CENTER);
		addNeighbourhood(SUNNY_HILL);
		addNeighbourhood(EMPTY);
		addUser(ARTA, "RESIDENT", CENTER);
		addUser(DRITON, "RESIDENT", SUNNY_HILL);
		addUser(NEWCOMER, "RESIDENT", null);
		addUser(OFFICIAL, "OFFICIAL", CENTER);
	}

	@Test
	void findsOnlyTheResidentsOfTheGivenNeighbourhoods() {
		assertThat(users.residentIdsIn(Set.of(CENTER))).containsExactly(ARTA);
		assertThat(users.residentIdsIn(Set.of(CENTER, SUNNY_HILL))).containsExactlyInAnyOrder(ARTA, DRITON);
		assertThat(users.residentIdsIn(Set.of(EMPTY))).isEmpty();
	}

	@Test
	void noNeighbourhoodMeansNobody() {
		assertThat(users.residentIdsIn(Set.of())).isEmpty();
	}

	@Test
	void allResidentsIncludeThoseWithoutANeighbourhoodButNoOfficials() {
		assertThat(users.residentIds()).contains(ARTA, DRITON, NEWCOMER).doesNotContain(OFFICIAL);
	}

	@Test
	void onlyAResidentWithANeighbourhoodHasOne() {
		assertThat(users.neighbourhoodOf(ARTA)).contains(CENTER);
		assertThat(users.neighbourhoodOf(NEWCOMER)).isEmpty();
		assertThat(users.neighbourhoodOf(OFFICIAL)).isEmpty();
		assertThat(users.neighbourhoodOf(9999L)).isEmpty();
	}

	@Test
	void everyNeighbourhoodMustExist() {
		assertThat(users.neighbourhoodsExist(Set.of(CENTER, SUNNY_HILL))).isTrue();
		assertThat(users.neighbourhoodsExist(Set.of(CENTER, 9999L))).isFalse();
	}

	@Test
	void departmentsAreListedAndNamed() {
		assertThat(users.departmentIds()).containsExactly(1L, 2L, 3L);
		assertThat(users.departmentExists(2L)).isTrue();
		assertThat(users.departmentExists(99L)).isFalse();
		assertThat(users.departmentNameOf(1L)).contains("Sektori i rrugëve");
		assertThat(users.departmentNameOf(99L)).isEmpty();
	}

	@Test
	void officialsAreFoundByDepartmentAndNeighbourhood() {
		assertThat(users.officialIdsFor(1L, 1L)).containsExactly(11L, 12L);
		assertThat(users.officialIdsFor(1L, 2L)).containsExactly(11L, 13L);
		assertThat(users.officialIdsFor(99L, 1L)).isEmpty();
		assertThat(users.officialIdsFor(null, 1L)).isEmpty();
	}

	private void addNeighbourhood(Long id) {
		jdbc.update("insert into neighbourhoods (id, name) values (?, ?)", id, "Neighbourhood " + id);
	}

	private void addUser(Long id, String role, Long neighbourhoodId) {
		jdbc.update("insert into users (id, full_name, email, role, neighbourhood_id) values (?, ?, ?, ?, ?)",
				id, "User " + id, "user" + id + "@ekolagja.test", role, neighbourhoodId);
	}
}
