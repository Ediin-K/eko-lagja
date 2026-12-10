package com.ekolagja.eko_lagja.polls.adapter.in.web.dto;

import java.util.List;
import java.util.UUID;
import java.time.LocalDateTime;

public record PollResponse(
        UUID id,
        String question,
        String description,
        LocalDateTime startDate,
        LocalDateTime endDate,
        boolean anonymous,
        List<PollOptionResponse> options,
        List<VoteResponse> votes
) {}
