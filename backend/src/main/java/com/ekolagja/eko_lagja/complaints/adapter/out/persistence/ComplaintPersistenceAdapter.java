package com.ekolagja.eko_lagja.complaints.adapter.out.persistence;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
	public List<Complaint> findByResident(Long residentId, ComplaintStatus status, int page, int size) {
		Objects.requireNonNull(residentId, "residentId");
		Pageable pageable = newestFirst(page, size);
		return load(status == null
				? repository.findRowsByResidentId(residentId, pageable)
				: repository.findRowsByResidentIdAndStatus(residentId, status, pageable));
	}

	@Override
	@Transactional(readOnly = true)
	public List<Complaint> findByCategories(Collection<Long> categoryIds, ComplaintStatus status, int page,
			int size) {
		Objects.requireNonNull(categoryIds, "categoryIds");
		if (categoryIds.isEmpty()) {
			return List.of();
		}
		Pageable pageable = newestFirst(page, size);
		return load(status == null
				? repository.findRowsByCategoryIdIn(categoryIds, pageable)
				: repository.findRowsByCategoryIdInAndStatus(categoryIds, status, pageable));
	}

	@Override
	@Transactional(readOnly = true)
	public Map<ComplaintStatus, Long> countByResident(Long residentId) {
		Objects.requireNonNull(residentId, "residentId");
		return toMap(repository.countStatusesByResidentId(residentId));
	}

	@Override
	@Transactional(readOnly = true)
	public Map<ComplaintStatus, Long> countByCategories(Collection<Long> categoryIds) {
		Objects.requireNonNull(categoryIds, "categoryIds");
		if (categoryIds.isEmpty()) {
			return Map.of();
		}
		return toMap(repository.countStatusesByCategoryIdIn(categoryIds));
	}

	@Override
	@Transactional(readOnly = true)
	public boolean hasOpenInCategory(Long categoryId) {
		Objects.requireNonNull(categoryId, "categoryId");
		List<ComplaintStatus> open = Arrays.stream(ComplaintStatus.values())
				.filter(status -> !status.isClosed())
				.toList();
		return repository.existsByCategoryIdAndStatusIn(categoryId, open);
	}

	private static Pageable newestFirst(int page, int size) {
		return PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "submittedAt", "id"));
	}

	private List<Complaint> load(List<ComplaintJpaRepository.Row> rows) {
		if (rows.isEmpty()) {
			return List.of();
		}
		List<Long> ids = rows.stream().map(ComplaintJpaRepository.Row::getId).toList();
		return repository.findByIdInOrderBySubmittedAtDescIdDesc(ids).stream()
				.map(ComplaintMapper::toDomain)
				.toList();
	}

	private static Map<ComplaintStatus, Long> toMap(List<ComplaintJpaRepository.StatusCount> counts) {
		return counts.stream().collect(Collectors.toMap(ComplaintJpaRepository.StatusCount::getStatus,
				ComplaintJpaRepository.StatusCount::getTotal));
	}
}
