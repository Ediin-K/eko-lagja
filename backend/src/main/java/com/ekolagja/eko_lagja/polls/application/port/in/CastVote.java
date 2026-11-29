package com.ekolagja.eko_lagja.polls.application.port.in;

import com.ekolagja.eko_lagja.polls.domain.Vote;
import java.util.UUID;

public interface CastVote {

    Vote castVote(
            UUID pollId,
            UUID optionId,
            String residentId
    );
}