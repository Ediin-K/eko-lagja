package com.ekolagja.eko_lagja.help.application.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ekolagja.eko_lagja.help.application.port.in.*;
import com.ekolagja.eko_lagja.help.application.port.out.HelpPostPersistencePort;
import com.ekolagja.eko_lagja.help.application.port.out.TimeProvider;
import com.ekolagja.eko_lagja.help.domain.HelpPost;
import com.ekolagja.eko_lagja.help.domain.HelpPostType;
import com.ekolagja.eko_lagja.help.domain.HelpResponse;

@Service
@Transactional
public class HelpService implements
        PublishHelpPost,
        RespondToHelpPost,
        AcceptHelpResponse,
        DeclineHelpResponse,
        CloseHelpPost,
        GetHelpPost,
        ListHelpPosts {

    private final HelpPostPersistencePort persistencePort;
    private final TimeProvider timeProvider;

    public HelpService(
            HelpPostPersistencePort persistencePort,
            TimeProvider timeProvider) {
        this.persistencePort = persistencePort;
        this.timeProvider = timeProvider;
    }

    @Override
    public HelpPost publish(
            Long authorId,
            Long neighbourhoodId,
            HelpPostType type,
            String title,
            String description,
            String category) {

        HelpPost post = HelpPost.publish(
                authorId,
                neighbourhoodId,
                type,
                title,
                description,
                category,
                timeProvider.now());

        return persistencePort.save(post);
    }

    @Override
    public HelpResponse respond(
            Long helpPostId,
            Long residentId,
            String message) {

        HelpPost post = findPostOrThrow(helpPostId);
        post.respond(residentId, message, timeProvider.now());

        HelpPost savedPost = persistencePort.save(post);

        return savedPost.getResponses().stream()
                .filter(response -> response.getResponderId().equals(residentId))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Saved help response not found"));
    }

    @Override
    public HelpPost accept(
            Long helpPostId,
            Long responseId,
            Long authorId) {

        HelpPost post = findPostOrThrow(helpPostId);
        post.accept(responseId, authorId);

        return persistencePort.save(post);
    }

    @Override
    public HelpPost decline(
            Long helpPostId,
            Long responseId,
            Long authorId) {

        HelpPost post = findPostOrThrow(helpPostId);
        post.decline(responseId, authorId);

        return persistencePort.save(post);
    }

    @Override
    public HelpPost close(
            Long helpPostId,
            Long authorId) {

        HelpPost post = findPostOrThrow(helpPostId);
        post.close(authorId, timeProvider.now());

        return persistencePort.save(post);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<HelpPost> getById(Long helpPostId) {
        return persistencePort.findById(helpPostId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HelpPost> listAll() {
        return persistencePort.findAll();
    }

    private HelpPost findPostOrThrow(Long helpPostId) {
        return persistencePort.findById(helpPostId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Help post not found: " + helpPostId));
    }
}