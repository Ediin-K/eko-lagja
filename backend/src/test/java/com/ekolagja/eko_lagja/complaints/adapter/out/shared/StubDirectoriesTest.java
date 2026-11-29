package com.ekolagja.eko_lagja.complaints.adapter.out.shared;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class StubDirectoriesTest {

	private final StubComplaintCategories categories = new StubComplaintCategories();
	private final StubNeighbourhoodDirectory neighbourhoods = new StubNeighbourhoodDirectory();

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
	void everyPositiveNeighbourhoodIdExistsUntilTheSharedPartIsReady() {
		assertThat(neighbourhoods.exists(1L)).isTrue();
		assertThat(neighbourhoods.exists(250L)).isTrue();
		assertThat(neighbourhoods.exists(0L)).isFalse();
		assertThat(neighbourhoods.exists(-3L)).isFalse();
		assertThat(neighbourhoods.exists(null)).isFalse();
	}
}
