package com.ekolagja.eko_lagja.polls.adapter.in.web.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record PollResponse(UUID id, String question, String description,
        LocalDateTime startDate, LocalDateTime endDate, boolean anonymous, boolean closed, boolean open,
        List<PollOptionResponse> options) {}
