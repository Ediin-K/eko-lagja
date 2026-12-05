package com.ekolagja.eko_lagja.polls.application.port.in;

import com.ekolagja.eko_lagja.polls.domain.Poll;
import java.time.LocalDateTime;
import java.util.List;

public interface CreatePollUseCase {

    Poll createPoll(
            String question,
            String description,
            LocalDateTime startDate,
            LocalDateTime endDate,
            boolean anonymous,
            List<String> options
    );
}