package com.ekolagja.eko_lagja.complaints.adapter.out.persistence;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

interface ComplaintCategoryJpaRepository extends JpaRepository<ComplaintCategoryJpaEntity, Long> {

	List<ComplaintCategoryJpaEntity> findAllByOrderById();

	List<ComplaintCategoryJpaEntity> findByDepartmentIdOrderById(Long departmentId);
}
