package com.ekolagja.eko_lagja.polls.adapter.in.web.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record VoteResponse(
        UUID id,
        UUID pollId,
        UUID optionId,
        LocalDateTime votedAt
) {}
