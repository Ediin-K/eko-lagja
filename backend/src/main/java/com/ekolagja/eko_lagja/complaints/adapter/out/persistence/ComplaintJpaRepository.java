package com.ekolagja.eko_lagja.complaints.adapter.out.persistence;

import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus;

interface ComplaintJpaRepository extends JpaRepository<ComplaintJpaEntity, Long> {

	interface Row {

		Long getId();
	}

	interface StatusCount {

		ComplaintStatus getStatus();

		long getTotal();
	}

	List<Row> findRowsByResidentId(Long residentId, Pageable pageable);

	List<Row> findRowsByResidentIdAndStatus(Long residentId, ComplaintStatus status, Pageable pageable);

	List<Row> findRowsByCategoryIdIn(Collection<Long> categoryIds, Pageable pageable);

	List<Row> findRowsByCategoryIdInAndStatus(Collection<Long> categoryIds, ComplaintStatus status,
			Pageable pageable);

	@EntityGraph(attributePaths = "statusChanges")
	List<ComplaintJpaEntity> findByIdInOrderBySubmittedAtDescIdDesc(Collection<Long> ids);

	@Query("""
			select c.status as status, count(c) as total from ComplaintJpaEntity c
			where c.residentId = :residentId group by c.status""")
	List<StatusCount> countStatusesByResidentId(Long residentId);

	@Query("""
			select c.status as status, count(c) as total from ComplaintJpaEntity c
			where c.categoryId in :categoryIds group by c.status""")
	List<StatusCount> countStatusesByCategoryIdIn(Collection<Long> categoryIds);

	boolean existsByCategoryIdAndStatusIn(Long categoryId, Collection<ComplaintStatus> statuses);
}
