
package com.ekolagja.eko_lagja.polls.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Poll {

    public enum Status {
        DRAFT,
        OPEN,
        CLOSED
    }

    private final UUID id;
    private final String question;
    private final String description;
    private final LocalDateTime startDate;
    private final LocalDateTime endDate;
    private final boolean anonymous;
    private final List<PollOption> options;
    private final List<Vote> votes;

    private Status status;

    // Krijimi i sondazhit të ri
    public Poll(
            String question,
            String description,
            LocalDateTime startDate,
            LocalDateTime endDate,
            boolean anonymous,
            List<PollOption> options
    ) {
        this(
                UUID.randomUUID(),
                question,
                description,
                startDate,
                endDate,
                anonymous,
                options,
                new ArrayList<>(),
                Status.DRAFT
        );
    }

    // Rikthimi i sondazhit nga databaza
    public Poll(
            UUID id,
            String question,
            String description,
            LocalDateTime startDate,
            LocalDateTime endDate,
            boolean anonymous,
            List<PollOption> options,
            List<Vote> votes,
            Status status
    ) {
        if (id == null) {
            throw new IllegalArgumentException("Poll ID cannot be null.");
        }

        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("Poll question cannot be empty.");
        }

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Poll dates cannot be null.");
        }

        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("End date must be after start date.");
        }

        if (options == null || options.size() < 2) {
            throw new IllegalArgumentException("Poll must have at least two options.");
        }

        if (votes == null || status == null) {
            throw new IllegalArgumentException("Votes and status cannot be null.");
        }

        this.id = id;
        this.question = question.trim();
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.anonymous = anonymous;
        this.options = new ArrayList<>(options);
        this.votes = new ArrayList<>(votes);
        this.status = status;
    }

    // Hapja e sondazhit
    public void open(LocalDateTime now) {
        if (now == null) {
            throw new IllegalArgumentException("Current date cannot be null.");
        }

        if (status != Status.DRAFT) {
            throw new IllegalStateException("Only draft polls can be opened.");
        }

        if (now.isBefore(startDate) || !now.isBefore(endDate)) {
            throw new IllegalStateException(
                    "Poll cannot be opened outside its scheduled period."
            );
        }

        status = Status.OPEN;
    }

    // Mbyllja e sondazhit
    public void close(LocalDateTime now) {
        if (now == null) {
            throw new IllegalArgumentException("Current date cannot be null.");
        }

        if (status != Status.OPEN) {
            throw new IllegalStateException("Only open polls can be closed.");
        }

        status = Status.CLOSED;
    }

    // Regjistrimi i votës
    public Vote castVote(UUID optionId, String residentId, LocalDateTime now) {

        if (residentId == null || residentId.isBlank()) {
            throw new IllegalArgumentException("Resident ID cannot be empty.");
        }

        if (optionId == null) {
            throw new IllegalArgumentException("Option ID cannot be null.");
        }

        if (now == null) {
            throw new IllegalArgumentException("Current date cannot be null.");
        }

        if (!isOpen(now)) {
            throw new IllegalStateException("Poll is not open for voting.");
        }

        boolean optionExists = options.stream()
                .anyMatch(option -> option.getId().equals(optionId));

        if (!optionExists) {
            throw new IllegalArgumentException("Option does not belong to this poll.");
        }

        boolean alreadyVoted = votes.stream()
                .anyMatch(vote -> vote.getResidentId().equals(residentId));

        if (alreadyVoted) {
            throw new IllegalStateException("Resident has already voted.");
        }

        Vote vote = new Vote(id, optionId, residentId, now);
        votes.add(vote);

        return vote;
    }

    public boolean isOpen(LocalDateTime now) {
        return status == Status.OPEN
                && !now.isBefore(startDate)
                && now.isBefore(endDate);
    }

    public int getVoteCountForOption(UUID optionId) {
        return (int) votes.stream()
                .filter(vote -> vote.getOptionId().equals(optionId))
                .count();
    }

    public UUID getId() {
        return id;
    }

    public String getQuestion() {
        return question;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public boolean isAnonymous() {
        return anonymous;
    }

    public Status getStatus() {
        return status;
    }

    public List<PollOption> getOptions() {
        return Collections.unmodifiableList(options);
    }

    public List<Vote> getVotes() {
        return Collections.unmodifiableList(votes);
    }
}
