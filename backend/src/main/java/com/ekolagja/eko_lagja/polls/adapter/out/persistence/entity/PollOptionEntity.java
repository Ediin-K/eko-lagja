package com.ekolagja.eko_lagja.polls.adapter.out.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "poll_options")
public class PollOptionEntity {

    @Id
    private UUID id;

    private String text;

    @ManyToOne
    @JoinColumn(name = "poll_id", nullable = false)
    private PollEntity poll;

    protected PollOptionEntity() {
    }

    public PollOptionEntity(UUID id, String text, PollEntity poll) {
        this.id = id;
        this.text = text;
        this.poll = poll;
    }

    public UUID getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public PollEntity getPoll() {
        return poll;
    }
}