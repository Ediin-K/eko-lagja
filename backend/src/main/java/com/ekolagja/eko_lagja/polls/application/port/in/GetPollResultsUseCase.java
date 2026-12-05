package com.ekolagja.eko_lagja.polls.application.port.in;

import com.ekolagja.eko_lagja.polls.domain.Poll;
import java.util.UUID;

public interface GetPollResultsUseCase {

    Poll getPollResults(UUID pollId);
}