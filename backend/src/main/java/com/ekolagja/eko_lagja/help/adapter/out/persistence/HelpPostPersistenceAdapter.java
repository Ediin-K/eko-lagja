package com.ekolagja.eko_lagja.help.adapter.out.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.ekolagja.eko_lagja.help.adapter.out.persistence.entity.HelpPostEntity;
import com.ekolagja.eko_lagja.help.adapter.out.persistence.entity.HelpResponseEntity;
import com.ekolagja.eko_lagja.help.application.port.out.HelpPostPersistencePort;
import com.ekolagja.eko_lagja.help.domain.HelpPost;
import com.ekolagja.eko_lagja.help.domain.HelpResponse;

@Component
@Transactional
public class HelpPostPersistenceAdapter implements HelpPostPersistencePort {

    private final HelpPostRepository repository;

    public HelpPostPersistenceAdapter(HelpPostRepository repository) {
        this.repository = repository;
    }

    @Override
    public HelpPost save(HelpPost helpPost) {
        HelpPostEntity entity;

        if (helpPost.getId() == null) {
            entity = new HelpPostEntity();
        } else {
            entity = repository.findById(helpPost.getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Help post not found: " + helpPost.getId()));
        }

        entity.setAuthorId(helpPost.getAuthorId());
        entity.setNeighbourhoodId(helpPost.getNeighbourhoodId());
        entity.setType(helpPost.getType());
        entity.setTitle(helpPost.getTitle());
        entity.setDescription(helpPost.getDescription());
        entity.setCategory(helpPost.getCategory());
        entity.setStatus(helpPost.getStatus());
        entity.setPublishedAt(helpPost.getPublishedAt());
        entity.setClosedAt(helpPost.getClosedAt());

        for (HelpResponse response : helpPost.getResponses()) {
            HelpResponseEntity responseEntity = entity.getResponses().stream()
                    .filter(existing -> response.getId() != null
                            && response.getId().equals(existing.getId()))
                    .findFirst()
                    .orElseGet(() -> {
                        if (response.getId() != null) {
                            throw new IllegalStateException(
                                    "Help response not found: " + response.getId());
                        }
                        HelpResponseEntity newResponse = new HelpResponseEntity();
                        entity.addResponse(newResponse);
                        return newResponse;
                    });

            responseEntity.setResponderId(response.getResponderId());
            responseEntity.setMessage(response.getMessage());
            responseEntity.setRespondedAt(response.getRespondedAt());
            responseEntity.setStatus(response.getStatus());
        }

        return toDomain(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<HelpPost> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HelpPost> findAll() {
        return repository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    private HelpPost toDomain(HelpPostEntity entity) {
        List<HelpResponse> responses = entity.getResponses().stream()
                .map(response -> HelpResponse.restore(
                        response.getId(),
                        response.getResponderId(),
                        response.getMessage(),
                        response.getRespondedAt(),
                        response.getStatus()))
                .toList();

        return HelpPost.restore(
                entity.getId(),
                entity.getAuthorId(),
                entity.getNeighbourhoodId(),
                entity.getType(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getCategory(),
                entity.getStatus(),
                entity.getPublishedAt(),
                entity.getClosedAt(),
                responses);
    }
}
