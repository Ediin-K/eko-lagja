package com.ekolagja.eko_lagja.shared.events;

import java.time.LocalDateTime;
import java.util.UUID;

public record PollOpened(
        UUID pollId,
        String question,
        LocalDateTime occurredAt
) {
}