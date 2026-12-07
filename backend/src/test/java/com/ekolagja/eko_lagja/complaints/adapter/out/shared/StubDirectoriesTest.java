package com.ekolagja.eko_lagja.complaints.adapter.out.shared;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.ekolagja.eko_lagja.complaints.domain.ComplaintCategory;

class StubDirectoriesTest {

	private final StubComplaintCategories categories = new StubComplaintCategories();
	private final StubNeighbourhoodDirectory neighbourhoods = new StubNeighbourhoodDirectory();
	private final StubResidentDirectory residents = new StubResidentDirectory();
	private final StubResponsibleStaff staff = new StubResponsibleStaff();

	@Test
	void theThreeSampleCategoriesExistWithTheirDepartment() {
		for (long id = 1; id <= 3; id++) {
			long categoryId = id;
			assertThat(categories.findById(id)).as("category %d", id).hasValueSatisfying(category -> {
				assertThat(category.id()).isEqualTo(categoryId);
				assertThat(category.departmentId()).isEqualTo(categoryId);
			});
		}
	}

	@Test
	void otherCategoriesDoNotExist() {
		assertThat(categories.findById(4L)).isEmpty();
		assertThat(categories.findById(0L)).isEmpty();
		assertThat(categories.findById(null)).isEmpty();
	}

	@Test
	void eachSampleDepartmentHandlesItsOwnCategory() {
		for (long id = 1; id <= 3; id++) {
			assertThat(categories.findByDepartment(id)).extracting(ComplaintCategory::id).containsExactly(id);
		}
		assertThat(categories.findByDepartment(4L)).isEmpty();
		assertThat(categories.findByDepartment(null)).isEmpty();
	}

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
	void sampleOfficialsHaveNames() {
		assertThat(staff.nameOf(21L)).isEqualTo("Mimoza Kelmendi");
		assertThat(staff.nameOf(33L)).isEqualTo("Ilir Sopi");
		assertThat(staff.nameOf(3L)).isNull();
		assertThat(staff.nameOf(null)).isNull();
	}
}
