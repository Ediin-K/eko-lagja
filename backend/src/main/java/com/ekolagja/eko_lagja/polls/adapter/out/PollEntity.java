package com.ekolagja.eko_lagja.polls.adapter.out.persistence.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "polls")
public class PollEntity {

    @Id
    private UUID id;

    private String question;

    private String description;

    private LocalDateTime startDate;

    private LocalDateTime endDate;

    private boolean anonymous;

    protected PollEntity() {
    }

    public PollEntity(UUID id, String question, String description,
                      LocalDateTime startDate, LocalDateTime endDate,
                      boolean anonymous) {
        this.id = id;
        this.question = question;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.anonymous = anonymous;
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
}