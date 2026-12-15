package com.ekolagja.eko_lagja.polls.application.port.in;

import java.util.UUID;

import com.ekolagja.eko_lagja.polls.domain.Vote;

public interface CastVoteUseCase {

    Vote castVote(
            UUID pollId,
            int optionIndex
    );
}
