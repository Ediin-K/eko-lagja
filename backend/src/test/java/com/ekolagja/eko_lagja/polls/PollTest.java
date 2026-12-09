
package com.ekolagja.eko_lagja.polls;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import com.ekolagja.eko_lagja.polls.domain.Poll;
import com.ekolagja.eko_lagja.polls.domain.PollOption;

class PollTest {

    @Test
    void pollMustHaveAtLeastTwoOptions() {
        LocalDateTime startDate = LocalDateTime.now();
        LocalDateTime endDate = startDate.plusDays(1);

        List<PollOption> options = List.of(
                new PollOption("Po")
        );

        assertThrows(IllegalArgumentException.class, () ->
                new Poll(
                        "A jeni dakord?",
                        "Test sondazhi",
                        startDate,
                        endDate,
                        false,
                        options
                )
        );
    }

    @Test
    void residentCannotVoteTwiceInSamePoll() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startDate = now.minusHours(1);
        LocalDateTime endDate = now.plusDays(1);

        PollOption option1 = new PollOption("Po");
        PollOption option2 = new PollOption("Jo");

        Poll poll = new Poll(
                "A jeni dakord?",
                "Test sondazhi",
                startDate,
                endDate,
                false,
                List.of(option1, option2)
        );

        poll.open(now);

        String residentId = "resident-123";

        poll.castVote(option1.getId(), residentId, now);

        assertThrows(IllegalStateException.class, () ->
                poll.castVote(option2.getId(), residentId, LocalDateTime.now())
        );
    }

    @Test
    void votingIsNotAllowedOutsidePollPeriod() {
        LocalDateTime now = LocalDateTime.now();

        PollOption option1 = new PollOption("Po");
        PollOption option2 = new PollOption("Jo");

        Poll pollNotStarted = new Poll(
                "A jeni dakord?",
                "Test sondazhi",
                now.plusDays(1),
                now.plusDays(2),
                false,
                List.of(option1, option2)
        );

        assertThrows(IllegalStateException.class, () ->
                pollNotStarted.castVote(
                        option1.getId(),
                        "resident-123",
                        now
                )
        );

        Poll pollEnded = new Poll(
                "A jeni dakord?",
                "Test sondazhi",
                now.minusDays(2),
                now.minusDays(1),
                false,
                List.of(option1, option2)
        );

        assertThrows(IllegalStateException.class, () ->
                pollEnded.castVote(
                        option1.getId(),
                        "resident-456",
                        now
                )
        );
    }

    @Test
    void residentCannotVoteForOptionThatDoesNotBelongToPoll() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startDate = now.minusHours(1);
        LocalDateTime endDate = now.plusDays(1);

        PollOption option1 = new PollOption("Po");
        PollOption option2 = new PollOption("Jo");

        Poll poll = new Poll(
                "A jeni dakord?",
                "Test sondazhi",
                startDate,
                endDate,
                false,
                List.of(option1, option2)
        );

        poll.open(now);

        PollOption foreignOption = new PollOption("Ndoshta");

        assertThrows(IllegalArgumentException.class, () ->
                poll.castVote(
                        foreignOption.getId(),
                        "resident-123",
                        LocalDateTime.now()
                )
        );
    }
}
