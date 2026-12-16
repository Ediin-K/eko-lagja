package com.ekolagja.eko_lagja.polls.domain;

import java.util.UUID;

public class PollOption {

    private final UUID id;
    private final String text;

    // Konstruktor për opsion të ri
    public PollOption(String text) {

        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Option text cannot be empty.");
        }
        if (text.trim().length() > 255) {
            throw new IllegalArgumentException("Option text is too long.");
        }

        this.id = UUID.randomUUID();
        this.text = text.trim();
    }

    // Konstruktor për rikthimin nga databaza
    public PollOption(UUID id, String text) {

        if (id == null) {
            throw new IllegalArgumentException("Option ID cannot be null.");
        }

        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Option text cannot be empty.");
        }
        if (text.trim().length() > 255) {
            throw new IllegalArgumentException("Option text is too long.");
        }

        this.id = id;
        this.text = text.trim();
    }

    public UUID getId() {
        return id;
    }

    public String getText() {
        return text;
    }
}
