package com.ekolagja.eko_lagja.complaints.adapter.out.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.ekolagja.eko_lagja.complaints.application.port.out.ComplaintCategories;
import com.ekolagja.eko_lagja.complaints.domain.ComplaintCategory;

@Component
class CategoryPersistenceAdapter implements ComplaintCategories {

	private final ComplaintCategoryJpaRepository repository;

	CategoryPersistenceAdapter(ComplaintCategoryJpaRepository repository) {
		this.repository = repository;
	}

	@Override
	@Transactional
	public ComplaintCategory save(ComplaintCategory category) {
		ComplaintCategoryJpaEntity entity;
		if (category.id() == null) {
			entity = ComplaintCategoryJpaEntity.from(category);
		} else {
			entity = repository.findById(category.id())
					.orElseThrow(() -> new IllegalArgumentException(
							"category " + category.id() + " does not exist"));
			entity.copy(category);
		}
		return repository.saveAndFlush(entity).toDomain();
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<ComplaintCategory> findById(Long id) {
		return Optional.ofNullable(id)
				.flatMap(repository::findById)
				.map(ComplaintCategoryJpaEntity::toDomain);
	}

	@Override
	@Transactional(readOnly = true)
	public List<ComplaintCategory> findAll() {
		return repository.findAllByOrderById().stream().map(ComplaintCategoryJpaEntity::toDomain).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<ComplaintCategory> findByDepartment(Long departmentId) {
		if (departmentId == null) {
			return List.of();
		}
		return repository.findByDepartmentIdOrderById(departmentId).stream()
				.map(ComplaintCategoryJpaEntity::toDomain)
				.toList();
	}
}
