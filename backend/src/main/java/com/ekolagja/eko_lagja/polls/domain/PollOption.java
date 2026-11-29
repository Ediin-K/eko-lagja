package com.ekolagja.eko_lagja.polls.domain;

import java.util.UUID;

public class PollOption {

    private final UUID id;
    private final String text;

    public PollOption(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Option text cannot be empty.");
        }

        this.id = UUID.randomUUID();
        this.text = text.trim();
    }

    public UUID getId() {
        return id;
    }

    public String getText() {
        return text;
    }
}