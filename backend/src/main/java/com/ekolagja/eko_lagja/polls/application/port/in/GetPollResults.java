
package com.ekolagja.eko_lagja.polls.application.port.in;

import java.util.UUID;

import com.ekolagja.eko_lagja.polls.application.port.in.dto.PollResults;

public interface GetPollResults {

    PollResults getPollResults(UUID pollId);
}
