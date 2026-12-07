package com.ekolagja.eko_lagja.polls.application.port.out;

import java.util.Optional;
import java.util.UUID;

import com.ekolagja.eko_lagja.polls.domain.Poll;

public interface Polls {

    Optional<Poll> findById(UUID pollId);

    Poll save(Poll poll);

}