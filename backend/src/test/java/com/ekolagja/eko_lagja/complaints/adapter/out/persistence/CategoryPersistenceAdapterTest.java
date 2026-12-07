package com.ekolagja.eko_lagja.complaints.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import com.ekolagja.eko_lagja.complaints.application.port.out.ComplaintCategories;
import com.ekolagja.eko_lagja.complaints.domain.ComplaintCategory;

@DataJpaTest
@Import(CategoryPersistenceAdapter.class)
class CategoryPersistenceAdapterTest {

	@Autowired
	private ComplaintCategories categories;

	@Autowired
	private ComplaintCategoryJpaRepository repository;

	@Autowired
	private TestEntityManager entityManager;

	@Test
	void savedCategoryReadsBackAndUpdatesInPlace() {
		Long id = categories.save(ComplaintCategory.create("Roads", "Potholes", 1L)).id();
		clearCache();
		ComplaintCategory stored = categories.findById(id).orElseThrow();
		assertThat(stored.name()).isEqualTo("Roads");

		stored.update("Streets", "Damaged streets", 2L);
		categories.save(stored);
		clearCache();

		ComplaintCategory updated = categories.findById(id).orElseThrow();
		assertThat(updated.name()).isEqualTo("Streets");
		assertThat(updated.description()).isEqualTo("Damaged streets");
		assertThat(updated.departmentId()).isEqualTo(2L);
		assertThat(repository.count()).isEqualTo(1);
	}

	@Test
	void categoriesAreListedInTheOrderTheyWereAddedAndByDepartment() {
		Long roads = categories.save(ComplaintCategory.create("Roads", "Potholes", 1L)).id();
		Long lights = categories.save(ComplaintCategory.create("Lights", "Dark streets", 2L)).id();
		Long pavements = categories.save(ComplaintCategory.create("Pavements", "Broken", 1L)).id();

		assertThat(categories.findAll()).extracting(ComplaintCategory::id).containsExactly(roads, lights, pavements);
		assertThat(categories.findByDepartment(1L)).extracting(ComplaintCategory::id)
				.containsExactly(roads, pavements);
		assertThat(categories.findByDepartment(3L)).isEmpty();
		assertThat(categories.findByDepartment(null)).isEmpty();
		assertThat(categories.findById(null)).isEmpty();
	}

	@Test
	void sampleCategoriesAreAddedOnlyToAnEmptyTable() {
		SampleCategories samples = new SampleCategories(repository);

		samples.run(null);
		samples.run(null);

		assertThat(categories.findAll()).extracting(ComplaintCategory::departmentId).containsExactly(1L, 2L, 3L);
	}

	private void clearCache() {
		entityManager.flush();
		entityManager.clear();
	}
}
