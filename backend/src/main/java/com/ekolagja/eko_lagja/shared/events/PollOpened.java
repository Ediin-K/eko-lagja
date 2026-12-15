package com.ekolagja.eko_lagja.shared.events;

import java.time.Instant;
import java.util.UUID;

public record PollOpened(UUID pollId, String question, Instant occurredAt) {}
