package com.ekolagja.eko_lagja.polls.domain;

import java.time.LocalDateTime;
import java.util.UUID;

public class Vote {

    private final UUID id;
    private final UUID pollId;
    private final UUID optionId;
    private final String residentId;
    private final LocalDateTime votedAt;

    // Konstruktor për votë të re
    public Vote(UUID pollId, UUID optionId, String residentId, LocalDateTime votedAt) {

        if (pollId == null) {
            throw new IllegalArgumentException("Poll ID cannot be null.");
        }

        if (optionId == null) {
            throw new IllegalArgumentException("Option ID cannot be null.");
        }

        if (residentId == null || residentId.isBlank()) {
            throw new IllegalArgumentException("Resident ID cannot be empty.");
        }

        if (votedAt == null) {
            throw new IllegalArgumentException("Vote date cannot be null.");
        }

        this.id = UUID.randomUUID();
        this.pollId = pollId;
        this.optionId = optionId;
        this.residentId = residentId;
        this.votedAt = votedAt;
    }

    // Konstruktor për rikthimin e votës nga databaza
    public Vote(UUID id, UUID pollId, UUID optionId,
                String residentId, LocalDateTime votedAt) {

        if (id == null) {
            throw new IllegalArgumentException("Vote ID cannot be null.");
        }

        if (pollId == null) {
            throw new IllegalArgumentException("Poll ID cannot be null.");
        }

        if (optionId == null) {
            throw new IllegalArgumentException("Option ID cannot be null.");
        }

        if (residentId == null || residentId.isBlank()) {
            throw new IllegalArgumentException("Resident ID cannot be empty.");
        }

        if (votedAt == null) {
            throw new IllegalArgumentException("Vote date cannot be null.");
        }

        this.id = id;
        this.pollId = pollId;
        this.optionId = optionId;
        this.residentId = residentId;
        this.votedAt = votedAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getPollId() {
        return pollId;
    }

    public UUID getOptionId() {
        return optionId;
    }

    public String getResidentId() {
        return residentId;
    }

    public LocalDateTime getVotedAt() {
        return votedAt;
    }
}