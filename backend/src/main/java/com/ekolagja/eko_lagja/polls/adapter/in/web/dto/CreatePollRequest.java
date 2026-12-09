package com.ekolagja.eko_lagja.polls.adapter.in.web.dto;

import java.time.LocalDateTime;
import java.util.List;

public class CreatePollRequest {

    private String question;
    private String description;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private boolean anonymous;
    private List<String> options;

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

    public List<String> getOptions() {
        return options;
    }
}