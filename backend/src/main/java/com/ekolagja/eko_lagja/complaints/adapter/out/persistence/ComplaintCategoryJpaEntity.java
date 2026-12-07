package com.ekolagja.eko_lagja.complaints.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import com.ekolagja.eko_lagja.complaints.domain.ComplaintCategory;

@Entity
@Table(name = "complaint_categories", indexes = {
		@Index(name = "idx_complaint_categories_department_id", columnList = "department_id") })
class ComplaintCategoryJpaEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "name", nullable = false, length = ComplaintCategory.NAME_MAX_LENGTH)
	private String name;

	@Column(name = "description", nullable = false, length = ComplaintCategory.DESCRIPTION_MAX_LENGTH)
	private String description;

	@Column(name = "department_id", nullable = false)
	private Long departmentId;

	protected ComplaintCategoryJpaEntity() {
	}

	static ComplaintCategoryJpaEntity from(ComplaintCategory category) {
		ComplaintCategoryJpaEntity entity = new ComplaintCategoryJpaEntity();
		entity.copy(category);
		return entity;
	}

	void copy(ComplaintCategory category) {
		this.name = category.name();
		this.description = category.description();
		this.departmentId = category.departmentId();
	}

	ComplaintCategory toDomain() {
		return new ComplaintCategory(id, name, description, departmentId);
	}
}
