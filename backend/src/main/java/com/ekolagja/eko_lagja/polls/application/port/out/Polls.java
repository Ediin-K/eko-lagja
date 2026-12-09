
package com.ekolagja.eko_lagja.polls.application.port.out;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.ekolagja.eko_lagja.polls.domain.Poll;

public interface Polls {

    Optional<Poll> findById(UUID pollId);

    List<Poll> findActivePolls(LocalDateTime now);

    Poll save(Poll poll);
}
