package com.ekolagja.eko_lagja.polls.application.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ekolagja.eko_lagja.polls.application.port.in.CastVoteUseCase;
import com.ekolagja.eko_lagja.polls.application.port.in.CreatePollUseCase;
import com.ekolagja.eko_lagja.polls.application.port.in.GetPollResultsUseCase;
import com.ekolagja.eko_lagja.polls.application.port.in.ListPollsUseCase;
import com.ekolagja.eko_lagja.polls.application.port.in.NotAllowedException;
import com.ekolagja.eko_lagja.polls.application.port.in.PollConflictException;
import com.ekolagja.eko_lagja.polls.application.port.in.PollNotFoundException;
import com.ekolagja.eko_lagja.polls.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.polls.application.port.out.Polls;
import com.ekolagja.eko_lagja.polls.application.port.out.ResidentDirectory;
import com.ekolagja.eko_lagja.polls.domain.Poll;
import com.ekolagja.eko_lagja.polls.domain.PollOption;
import com.ekolagja.eko_lagja.polls.domain.Vote;
import com.ekolagja.eko_lagja.shared.events.PollOpened;

@Service
public class PollsService implements CreatePollUseCase, CastVoteUseCase, GetPollResultsUseCase, ListPollsUseCase {

    private final Polls polls;
    private final CurrentUser currentUser;
    private final ResidentDirectory residentDirectory;
    private final ApplicationEventPublisher events;

    @Autowired
    public PollsService(
            Polls polls,
            CurrentUser currentUser,
            ResidentDirectory residentDirectory,
            ApplicationEventPublisher events
    ) {
        this.polls = polls;
        this.currentUser = currentUser;
        this.residentDirectory = residentDirectory;
        this.events = events;
    }

    public PollsService(Polls polls, CurrentUser currentUser, ResidentDirectory residentDirectory) {
        this(polls, currentUser, residentDirectory, event -> {});
    }

    @Override
    @Transactional
    public Poll createPoll(
            String question,
            String description,
            LocalDateTime startDate,
            LocalDateTime endDate,
            boolean anonymous,
            List<String> options
    ) {
        if (!currentUser.isOfficial()) {
            throw new NotAllowedException();
        }
        if (options == null) {
            throw new IllegalArgumentException("Poll must have at least two options.");
        }
        List<PollOption> pollOptions = options.stream()
                .map(PollOption::new)
                .toList();

        Poll poll = new Poll(
                question,
                description,
                startDate,
                endDate,
                anonymous,
                pollOptions
        );

        Poll saved = polls.save(poll);
        events.publishEvent(new PollOpened(saved.getId(), saved.getQuestion(), creatorId(), LocalDateTime.now()));
        return saved;
    }

    private Long creatorId() {
        try {
            return Long.valueOf(currentUser.getCurrentResidentId());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    @Transactional
    public Vote castVote(UUID pollId, int optionIndex) {

        if (!currentUser.isAuthenticated()) {
            throw new NotAllowedException();
        }

        Poll poll = polls.findById(pollId)
                .orElseThrow(() ->
                        new PollNotFoundException());

        String residentId = currentUser.getCurrentResidentId();

        if (!residentDirectory.residentExists(residentId)) {
            throw new NotAllowedException();
        }

        if (optionIndex < 0 || optionIndex >= poll.getOptions().size()) {
            throw new IllegalArgumentException("Option index is invalid.");
        }
        UUID optionId = poll.getOptions().get(optionIndex).getId();

        Vote vote;
        try {
            vote = poll.castVote(optionId, residentId, LocalDateTime.now());
        } catch (IllegalStateException exception) {
            if (!poll.isOpen(LocalDateTime.now())) {
                throw new PollConflictException("POLL_CLOSED");
            }
            throw new PollConflictException("ALREADY_VOTED");
        }

        polls.save(poll);

        return vote;
    }

    @Override
    @Transactional(readOnly = true)
    public Poll getPollResults(UUID pollId) {

        Poll poll = polls.findById(pollId)
                .orElseThrow(() ->
                        new PollNotFoundException());

        if (LocalDateTime.now().isBefore(poll.getEndDate())) {
            throw new PollConflictException("RESULTS_NOT_AVAILABLE");
        }

        return poll;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Poll> listPolls() {
        return polls.findAll();
    }
}
