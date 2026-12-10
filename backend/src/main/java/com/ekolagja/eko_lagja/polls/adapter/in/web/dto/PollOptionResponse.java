package com.ekolagja.eko_lagja.polls.adapter.in.web.dto;

import java.util.UUID;

public record PollOptionResponse(
        UUID id,
        String text
) {}
