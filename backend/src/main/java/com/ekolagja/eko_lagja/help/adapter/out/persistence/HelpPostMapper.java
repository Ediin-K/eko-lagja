package com.ekolagja.eko_lagja.help.adapter.out.persistence;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.ekolagja.eko_lagja.help.domain.HelpPost;
import com.ekolagja.eko_lagja.help.domain.HelpResponse;

final class HelpPostMapper {

	private HelpPostMapper() {
	}

	static HelpPostJpaEntity toNewEntity(HelpPost post) {
		HelpPostJpaEntity entity = new HelpPostJpaEntity(post);
		post.getResponses().forEach(entity::addResponse);
		return entity;
	}

	static void updateEntity(HelpPostJpaEntity entity, HelpPost post) {
		entity.updateState(post);
		Map<Long, HelpResponseJpaEntity> stored = entity.getResponses().stream()
				.collect(Collectors.toMap(HelpResponseJpaEntity::getId, Function.identity()));
		for (HelpResponse response : post.getResponses()) {
			if (response.getId() == null) {
				entity.addResponse(response);
			} else {
				HelpResponseJpaEntity row = stored.get(response.getId());
				if (row == null) {
					throw new IllegalArgumentException("Saved response does not belong to the help post");
				}
				row.setStatus(response.getStatus());
			}
		}
	}

	static HelpPost toDomain(HelpPostJpaEntity entity) {
		List<HelpResponse> responses = entity.getResponses().stream()
				.map(row -> HelpResponse.restore(row.getId(), row.getResponderId(), row.getMessage(),
						row.getRespondedAt(), row.getStatus()))
				.toList();
		return HelpPost.restore(entity.getId(), entity.getAuthorId(), entity.getNeighbourhoodId(), entity.getType(),
				entity.getTitle(), entity.getDescription(), entity.getCategory(), entity.getStatus(),
				entity.getPublishedAt(), entity.getClosedAt(), responses);
	}
}
