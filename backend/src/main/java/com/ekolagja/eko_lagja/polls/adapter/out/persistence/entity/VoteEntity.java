package com.ekolagja.eko_lagja.polls.adapter.out.persistence.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "votes",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"poll_id", "resident_id"})
    }
)
public class VoteEntity {

    @Id
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "poll_id", nullable = false)
    private PollEntity poll;

    @ManyToOne
    @JoinColumn(name = "option_id", nullable = false)
    private PollOptionEntity option;

    @Column(name = "resident_id", nullable = false)
    private String residentId;

    private LocalDateTime votedAt;

    protected VoteEntity() {
    }

    public VoteEntity(UUID id, PollEntity poll, PollOptionEntity option,
                      String residentId, LocalDateTime votedAt) {
        this.id = id;
        this.poll = poll;
        this.option = option;
        this.residentId = residentId;
        this.votedAt = votedAt;
    }

    public UUID getId() {
        return id;
    }

    public PollEntity getPoll() {
        return poll;
    }

    public PollOptionEntity getOption() {
        return option;
    }

    public String getResidentId() {
        return residentId;
    }

    public LocalDateTime getVotedAt() {
        return votedAt;
    }
}