package com.ekolagja.eko_lagja.help.adapter.out.persistence;

import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.ekolagja.eko_lagja.help.domain.HelpPostStatus;
import com.ekolagja.eko_lagja.help.domain.HelpPostType;

interface HelpPostJpaRepository extends JpaRepository<HelpPostJpaEntity, Long> {

	@Query("""
			select p.id from HelpPostJpaEntity p
			where p.neighbourhoodId = :neighbourhoodId and p.status = :status
			order by p.publishedAt desc, p.id desc
			""")
	List<Long> findPageIds(Long neighbourhoodId, HelpPostStatus status, Pageable pageable);

	@Query("""
			select p.id from HelpPostJpaEntity p
			where p.neighbourhoodId = :neighbourhoodId and p.status = :status and p.type = :type
			order by p.publishedAt desc, p.id desc
			""")
	List<Long> findPageIdsByType(Long neighbourhoodId, HelpPostStatus status, HelpPostType type, Pageable pageable);

	@EntityGraph(attributePaths = "responses")
	List<HelpPostJpaEntity> findByIdInOrderByPublishedAtDescIdDesc(Collection<Long> ids);
}
