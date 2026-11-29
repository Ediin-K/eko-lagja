package com.ekolagja.eko_lagja.complaints.adapter.out.persistence;

import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.ekolagja.eko_lagja.complaints.application.port.out.Complaints;
import com.ekolagja.eko_lagja.complaints.domain.Complaint;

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
		return ComplaintMapper.toDomain(repository.save(entity));
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Complaint> findById(Long id) {
		return repository.findById(id).map(ComplaintMapper::toDomain);
	}
}
