package com.ekolagja.eko_lagja.polls.adapter.in.web;

import java.time.LocalDateTime;
import java.util.List;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreatePollRequest {

    @NotBlank
    @Size(max = 255)
    private String question;
    @Size(max = 255)
    private String description;
    @NotNull
    private LocalDateTime startDate;
    @NotNull
    private LocalDateTime endDate;
    private boolean anonymous;
    @NotNull
    @Size(min = 2)
    private List<@NotBlank @Size(max = 255) String> options;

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
