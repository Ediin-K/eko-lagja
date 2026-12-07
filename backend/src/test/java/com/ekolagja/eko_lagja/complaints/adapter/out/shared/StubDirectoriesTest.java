package com.ekolagja.eko_lagja.complaints.adapter.out.shared;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class StubDirectoriesTest {

	private final StubDepartmentDirectory departments = new StubDepartmentDirectory();
	private final StubNeighbourhoodDirectory neighbourhoods = new StubNeighbourhoodDirectory();
	private final StubResidentDirectory residents = new StubResidentDirectory();
	private final StubResponsibleStaff staff = new StubResponsibleStaff();

	@Test
	void everyPositiveResidentIdHasASampleName() {
		assertThat(residents.nameOf(1L)).isEqualTo("Arta Krasniqi");
		assertThat(residents.nameOf(21L)).isNotBlank();
		assertThat(residents.nameOf(0L)).isNull();
		assertThat(residents.nameOf(null)).isNull();
	}

	@Test
	void everyPositiveNeighbourhoodIdExistsUntilTheSharedPartIsReady() {
		assertThat(neighbourhoods.exists(1L)).isTrue();
		assertThat(neighbourhoods.exists(250L)).isTrue();
		assertThat(neighbourhoods.exists(0L)).isFalse();
		assertThat(neighbourhoods.exists(-3L)).isFalse();
		assertThat(neighbourhoods.exists(null)).isFalse();
	}

	@Test
	void eachSampleDepartmentHasOfficialsForItsNeighbourhoods() {
		assertThat(staff.officialsFor(2L, 1L)).containsExactly(21L, 22L);
		assertThat(staff.officialsFor(2L, 3L)).containsExactly(21L, 23L);
		assertThat(staff.officialsFor(2L, 250L)).containsExactly(21L);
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
		assertThat(staff.covers(21L, 2L, 99L)).isTrue();
		assertThat(staff.covers(99L, 2L, 1L)).isFalse();
		assertThat(staff.covers(null, 2L, 1L)).isFalse();
	}

	@Test
	void theThreeSampleDepartmentsExistAndHaveNames() {
		assertThat(departments.ids()).containsExactly(1L, 2L, 3L);
		departments.ids().forEach(id -> {
			assertThat(departments.exists(id)).isTrue();
			assertThat(departments.nameOf(id)).isNotBlank();
		});
		assertThat(departments.exists(4L)).isFalse();
		assertThat(departments.exists(null)).isFalse();
		assertThat(departments.nameOf(null)).isNull();
	}

	@Test
	void sampleOfficialsHaveNames() {
		assertThat(staff.nameOf(21L)).isEqualTo("Mimoza Kelmendi");
		assertThat(staff.nameOf(33L)).isEqualTo("Ilir Sopi");
		assertThat(staff.nameOf(3L)).isNull();
		assertThat(staff.nameOf(null)).isNull();
	}
}
