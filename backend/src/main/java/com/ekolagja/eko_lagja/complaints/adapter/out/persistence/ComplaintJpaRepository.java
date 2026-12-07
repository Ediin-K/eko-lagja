package com.ekolagja.eko_lagja.complaints.adapter.out.persistence;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus;

interface ComplaintJpaRepository extends JpaRepository<ComplaintJpaEntity, Long> {

	@EntityGraph(attributePaths = "statusChanges")
	List<ComplaintJpaEntity> findByResidentIdOrderBySubmittedAtDescIdDesc(Long residentId);

	@EntityGraph(attributePaths = "statusChanges")
	List<ComplaintJpaEntity> findByResidentIdAndStatusOrderBySubmittedAtDescIdDesc(Long residentId,
			ComplaintStatus status);

	@EntityGraph(attributePaths = "statusChanges")
	List<ComplaintJpaEntity> findByCategoryIdInOrderBySubmittedAtDescIdDesc(Collection<Long> categoryIds);

	@EntityGraph(attributePaths = "statusChanges")
	List<ComplaintJpaEntity> findByCategoryIdInAndStatusOrderBySubmittedAtDescIdDesc(Collection<Long> categoryIds,
			ComplaintStatus status);
}
