package com.ekolagja.eko_lagja.polls.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Poll {

    private final UUID id;
    private final String question;
    private final String description;
    private final LocalDateTime startDate;
    private final LocalDateTime endDate;
    private final boolean anonymous;
    private final List<PollOption> options;
    private final List<Vote> votes;

    // Konstruktor për krijimin e sondazhit të ri
    public Poll(
            String question,
            String description,
            LocalDateTime startDate,
            LocalDateTime endDate,
            boolean anonymous,
            List<PollOption> options
    ) {
        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("Poll question cannot be empty.");
        }
        if (question.trim().length() > 255 || (description != null && description.length() > 255)) {
            throw new IllegalArgumentException("Poll text is too long.");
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

        this.id = UUID.randomUUID();
        this.question = question.trim();
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.anonymous = anonymous;
        this.options = new ArrayList<>(options);
        this.votes = new ArrayList<>();
    }

    public static Poll create(
            String question,
            String description,
            LocalDateTime startDate,
            LocalDateTime endDate,
            boolean anonymous,
            List<String> optionTexts
    ) {
        if (optionTexts == null) {
            throw new IllegalArgumentException("Poll must have at least two options.");
        }
        List<PollOption> options = optionTexts.stream()
                .map(PollOption::new)
                .toList();
        return new Poll(question, description, startDate, endDate, anonymous, options);
    }

    // Konstruktor për rikthimin e sondazhit nga databaza
    public Poll(
            UUID id,
            String question,
            String description,
            LocalDateTime startDate,
            LocalDateTime endDate,
            boolean anonymous,
            List<PollOption> options,
            List<Vote> votes
    ) {
        if (id == null) {
            throw new IllegalArgumentException("Poll ID cannot be null.");
        }

        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("Poll question cannot be empty.");
        }
        if (question.trim().length() > 255 || (description != null && description.length() > 255)) {
            throw new IllegalArgumentException("Poll text is too long.");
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

        this.id = id;
        this.question = question.trim();
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.anonymous = anonymous;
        this.options = new ArrayList<>(options);
        this.votes = new ArrayList<>(votes);
    }

    public Vote castVote(String residentId, UUID optionId, LocalDateTime now) {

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
        return !now.isBefore(startDate) && now.isBefore(endDate);
    }

    public boolean isClosed(LocalDateTime now) {
        return !now.isBefore(endDate);
    }

    public Map<PollOption, Integer> getResults(LocalDateTime now) {
        if (now == null || !isClosed(now)) {
            throw new IllegalStateException("Poll results are not available yet.");
        }
        Map<PollOption, Integer> results = new LinkedHashMap<>();
        for (PollOption option : options) {
            results.put(option, getVoteCountForOption(option.getId()));
        }
        return Collections.unmodifiableMap(results);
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

    public List<PollOption> getOptions() {
        return Collections.unmodifiableList(options);
    }

    public List<Vote> getVotes() {
        return Collections.unmodifiableList(votes);
    }
}
