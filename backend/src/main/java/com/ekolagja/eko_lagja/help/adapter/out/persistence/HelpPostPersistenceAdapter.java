package com.ekolagja.eko_lagja.help.adapter.out.persistence;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ekolagja.eko_lagja.help.application.port.in.HelpPostFilter;
import com.ekolagja.eko_lagja.help.application.port.out.HelpPosts;
import com.ekolagja.eko_lagja.help.domain.HelpPost;

@Repository
class HelpPostPersistenceAdapter implements HelpPosts {

	private final HelpPostJpaRepository repository;
	private final EntityManager entityManager;

	HelpPostPersistenceAdapter(HelpPostJpaRepository repository, EntityManager entityManager) {
		this.repository = repository;
		this.entityManager = entityManager;
	}

	@Override
	@Transactional
	public HelpPost save(HelpPost post) {
		if (post.getId() == null) {
			return HelpPostMapper.toDomain(repository.saveAndFlush(HelpPostMapper.toNewEntity(post)));
		}

		// The application's transaction keeps the version from findById in the persistence context.
		HelpPostJpaEntity entity = repository.findById(post.getId())
				.orElseThrow(() -> new IllegalArgumentException("Cannot update a missing help post"));
		if (entity.getStatus() == post.getStatus()) {
			// Inserts and status changes on responses alone do not dirty the parent row.
			entityManager.lock(entity, LockModeType.OPTIMISTIC_FORCE_INCREMENT);
		}

		HelpPostMapper.updateEntity(entity, post);
		repository.flush();
		return HelpPostMapper.toDomain(entity);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<HelpPost> findById(Long id) {
		return repository.findById(id).map(HelpPostMapper::toDomain);
	}

	@Override
	@Transactional(readOnly = true)
	public List<HelpPost> findIn(Long neighbourhoodId, HelpPostFilter filter) {
		PageRequest page = PageRequest.of(filter.page(), filter.size());
		List<Long> ids = filter.type() == null
				? repository.findPageIds(neighbourhoodId, filter.status(), page)
				: repository.findPageIdsByType(neighbourhoodId, filter.status(), filter.type(), page);
		if (ids.isEmpty()) {
			return List.of();
		}
		return repository.findByIdInOrderByPublishedAtDescIdDesc(ids).stream().map(HelpPostMapper::toDomain).toList();
	}
}
