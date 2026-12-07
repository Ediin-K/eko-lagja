package com.ekolagja.eko_lagja.complaints.adapter.out.persistence;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.ekolagja.eko_lagja.complaints.application.port.out.Complaints;
import com.ekolagja.eko_lagja.complaints.domain.Complaint;
import com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus;

@Component
class ComplaintPersistenceAdapter implements Complaints {

	private final ComplaintJpaRepository repository;

	ComplaintPersistenceAdapter(ComplaintJpaRepository repository) {
		this.repository = repository;
	}

	@Override
	@Transactional
	public Complaint save(Complaint complaint) {
		ComplaintJpaEntity entity;
		if (complaint.getId() == null) {
			entity = ComplaintMapper.toNewEntity(complaint);
		} else {
			entity = repository.findById(complaint.getId())
					.orElseThrow(() -> new IllegalArgumentException(
							"complaint " + complaint.getId() + " does not exist"));
			ComplaintMapper.updateEntity(entity, complaint);
		}
		return ComplaintMapper.toDomain(repository.saveAndFlush(entity));
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Complaint> findById(Long id) {
		return repository.findById(id).map(ComplaintMapper::toDomain);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Complaint> findByResident(Long residentId, ComplaintStatus status) {
		Objects.requireNonNull(residentId, "residentId");
		List<ComplaintJpaEntity> rows = status == null
				? repository.findByResidentIdOrderBySubmittedAtDescIdDesc(residentId)
				: repository.findByResidentIdAndStatusOrderBySubmittedAtDescIdDesc(residentId, status);
		return toDomain(rows);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Complaint> findByCategories(Collection<Long> categoryIds, ComplaintStatus status) {
		Objects.requireNonNull(categoryIds, "categoryIds");
		if (categoryIds.isEmpty()) {
			return List.of();
		}
		List<ComplaintJpaEntity> rows = status == null
				? repository.findByCategoryIdInOrderBySubmittedAtDescIdDesc(categoryIds)
				: repository.findByCategoryIdInAndStatusOrderBySubmittedAtDescIdDesc(categoryIds, status);
		return toDomain(rows);
	}

	private static List<Complaint> toDomain(List<ComplaintJpaEntity> rows) {
		return rows.stream().map(ComplaintMapper::toDomain).toList();
	}
}
