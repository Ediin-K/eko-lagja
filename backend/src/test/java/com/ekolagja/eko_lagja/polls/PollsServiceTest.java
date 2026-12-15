package com.ekolagja.eko_lagja.polls;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.ekolagja.eko_lagja.polls.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.polls.application.port.out.Polls;
import com.ekolagja.eko_lagja.polls.application.port.out.ResidentDirectory;
import com.ekolagja.eko_lagja.polls.application.port.in.NotAllowedException;
import com.ekolagja.eko_lagja.polls.application.port.in.PollConflictException;
import com.ekolagja.eko_lagja.polls.application.port.in.PollNotFoundException;
import com.ekolagja.eko_lagja.polls.domain.Poll;
import com.ekolagja.eko_lagja.polls.domain.PollOption;
import com.ekolagja.eko_lagja.polls.domain.Vote;
import com.ekolagja.eko_lagja.polls.application.service.PollsService;

class PollsServiceTest {

    private static class FakePolls implements Polls {
        private final Map<UUID, Poll> storage = new HashMap<>();

        @Override
        public Optional<Poll> findById(UUID pollId) {
            return Optional.ofNullable(storage.get(pollId));
        }

        @Override
        public List<Poll> findAll() {
            return List.copyOf(storage.values());
        }

        @Override
        public Poll save(Poll poll) {
            storage.put(poll.getId(), poll);
            return poll;
        }
    }

    private static class FakeCurrentUser implements CurrentUser {
        @Override
        public String getCurrentResidentId() {
            return "resident-1";
        }

        @Override
        public boolean isAuthenticated() { return true; }

        @Override
        public boolean isOfficial() { return true; }
    }

    private static class FakeResidentDirectory implements ResidentDirectory {
        @Override
        public boolean residentExists(String residentId) {
            return "resident-1".equals(residentId);
        }
    }

    @Test
    void createPollMustSavePollSuccessfully() {
        FakePolls fakePolls = new FakePolls();

        PollsService service = new PollsService(
                fakePolls,
                new FakeCurrentUser(),
                new FakeResidentDirectory()
        );

        Poll poll = service.createPoll(
                "Which park should be renovated?",
                "Community poll",
                LocalDateTime.now(),
                LocalDateTime.now().plusDays(5),
                false,
                List.of("Park A", "Park B")
        );

        assertNotNull(poll);
        assertEquals("Which park should be renovated?", poll.getQuestion());
        assertEquals(2, poll.getOptions().size());
        assertTrue(fakePolls.findById(poll.getId()).isPresent());
    }

    @Test
    void residentMustBeAbleToVoteSuccessfully() {
        FakePolls fakePolls = new FakePolls();

        Poll poll = new Poll(
                "Choose a park",
                null,
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now().plusDays(1),
                false,
                List.of(
                        new PollOption("Park A"),
                        new PollOption("Park B")
                )
        );

        fakePolls.save(poll);

        PollsService service = new PollsService(
                fakePolls,
                new FakeCurrentUser(),
                new FakeResidentDirectory()
        );

        Vote vote = service.castVote(
                poll.getId(),
                0
        );

        assertNotNull(vote);
        assertEquals("resident-1", vote.getResidentId());
        assertEquals(1, poll.getVotes().size());
    }

    @Test
    void votingMustFailWhenPollDoesNotExist() {
        FakePolls fakePolls = new FakePolls();

        PollsService service = new PollsService(
                fakePolls,
                new FakeCurrentUser(),
                new FakeResidentDirectory()
        );

        assertThrows(
                PollNotFoundException.class,
                () -> service.castVote(UUID.randomUUID(), 0)
        );
    }

    @Test
    void votingMustFailWhenResidentDoesNotExist() {
        FakePolls fakePolls = new FakePolls();

        Poll poll = new Poll(
                "Choose a park",
                null,
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now().plusDays(1),
                false,
                List.of(
                        new PollOption("Park A"),
                        new PollOption("Park B")
                )
        );

        fakePolls.save(poll);

        CurrentUser unknownUser = new CurrentUser() {
            @Override
            public String getCurrentResidentId() { return "unknown-resident"; }

            @Override
            public boolean isAuthenticated() { return true; }

            @Override
            public boolean isOfficial() { return false; }
        };

        ResidentDirectory residentDirectory = residentId -> false;

        PollsService service = new PollsService(
                fakePolls,
                unknownUser,
                residentDirectory
        );

        assertThrows(
                NotAllowedException.class,
                () -> service.castVote(
                        poll.getId(),
                        0
                )
        );
    }

    @Test
    void resultsMustNotBeAvailableBeforePollEnds() {
        FakePolls fakePolls = new FakePolls();

        Poll poll = new Poll(
                "Choose a park",
                null,
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now().plusDays(1),
                false,
                List.of(
                        new PollOption("Park A"),
                        new PollOption("Park B")
                )
        );

        fakePolls.save(poll);

        PollsService service = new PollsService(
                fakePolls,
                new FakeCurrentUser(),
                new FakeResidentDirectory()
        );

        assertThrows(
                PollConflictException.class,
                () -> service.getPollResults(poll.getId())
        );
    }

    @Test
    void resultsMustBeAvailableAfterPollEnds() {
        FakePolls fakePolls = new FakePolls();

        Poll poll = new Poll(
                "Choose a park",
                null,
                LocalDateTime.now().minusDays(5),
                LocalDateTime.now().minusDays(1),
                false,
                List.of(
                        new PollOption("Park A"),
                        new PollOption("Park B")
                )
        );

        fakePolls.save(poll);

        PollsService service = new PollsService(
                fakePolls,
                new FakeCurrentUser(),
                new FakeResidentDirectory()
        );

        Poll results = service.getPollResults(poll.getId());

        assertNotNull(results);
        assertEquals(poll.getId(), results.getId());
    }
}
