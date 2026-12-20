

package com.ekolagja.eko_lagja.polls;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
        LocalDateTime startDate = LocalDateTime.now().minusHours(1);
        LocalDateTime endDate = LocalDateTime.now().plusDays(1);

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

        String residentId = "resident-123";

        poll.castVote(residentId, option1.getId(), LocalDateTime.now());

        assertThrows(IllegalStateException.class, () ->
                poll.castVote(residentId, option2.getId(), LocalDateTime.now())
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
                        "resident-123",
                        option1.getId(),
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
                        "resident-456",
                        option1.getId(),
                        now
                )
        );
    }

    @Test
    void residentCannotVoteForOptionThatDoesNotBelongToPoll() {
        LocalDateTime startDate = LocalDateTime.now().minusHours(1);
        LocalDateTime endDate = LocalDateTime.now().plusDays(1);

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

        PollOption foreignOption = new PollOption("Ndoshta");

        assertThrows(IllegalArgumentException.class, () ->
                poll.castVote(
                        "resident-123",
                        foreignOption.getId(),
                        LocalDateTime.now()
                )
        );
    }

    @Test
    void createBuildsPollWithOptionsAndNoVotes() {
        LocalDateTime start = LocalDateTime.now();

        Poll poll = Poll.create("A jeni dakord?", null, start, start.plusDays(1), false, List.of("Po", "Jo"));

        assertEquals(2, poll.getOptions().size());
        assertEquals("Po", poll.getOptions().get(0).getText());
        assertTrue(poll.getVotes().isEmpty());
    }

    @Test
    void createRejectsFewerThanTwoOptionsOrBlankOptionOrBadDates() {
        LocalDateTime start = LocalDateTime.now();

        assertThrows(IllegalArgumentException.class, () ->
                Poll.create("Pyetje", null, start, start.plusDays(1), false, List.of("Po")));
        assertThrows(IllegalArgumentException.class, () ->
                Poll.create("Pyetje", null, start, start.plusDays(1), false, List.of("Po", " ")));
        assertThrows(IllegalArgumentException.class, () ->
                Poll.create("Pyetje", null, start, start.plusDays(1), false, null));
        assertThrows(IllegalArgumentException.class, () ->
                Poll.create("Pyetje", null, start, start, false, List.of("Po", "Jo")));
    }

    @Test
    void isClosedOnlyFromEndDate() {
        LocalDateTime start = LocalDateTime.now();
        LocalDateTime end = start.plusDays(1);
        Poll poll = Poll.create("Pyetje", null, start, end, false, List.of("Po", "Jo"));

        assertFalse(poll.isClosed(start));
        assertFalse(poll.isClosed(end.minusSeconds(1)));
        assertTrue(poll.isClosed(end));
        assertTrue(poll.isClosed(end.plusDays(1)));
    }

    @Test
    void getResultsCountsVotesPerOptionAfterClose() {
        LocalDateTime start = LocalDateTime.now().minusDays(2);
        LocalDateTime end = start.plusDays(1);
        Poll poll = Poll.create("Pyetje", null, start, end, false, List.of("Po", "Jo", "Ndoshta"));
        PollOption yes = poll.getOptions().get(0);
        PollOption no = poll.getOptions().get(1);
        PollOption maybe = poll.getOptions().get(2);
        poll.castVote("resident-1", yes.getId(), start.plusHours(1));
        poll.castVote("resident-2", yes.getId(), start.plusHours(2));
        poll.castVote("resident-3", no.getId(), start.plusHours(3));

        Map<PollOption, Integer> results = poll.getResults(end);

        assertEquals(3, results.size());
        assertEquals(2, results.get(yes));
        assertEquals(1, results.get(no));
        assertEquals(0, results.get(maybe));
        assertEquals(3, poll.getVotes().size());
    }

    @Test
    void getResultsRejectedBeforeClose() {
        LocalDateTime start = LocalDateTime.now();
        LocalDateTime end = start.plusDays(1);
        Poll poll = Poll.create("Pyetje", null, start, end, false, List.of("Po", "Jo"));

        assertThrows(IllegalStateException.class, () -> poll.getResults(end.minusSeconds(1)));
    }
}
