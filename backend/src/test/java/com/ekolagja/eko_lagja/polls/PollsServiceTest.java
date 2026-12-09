
package com.ekolagja.eko_lagja.polls;

import java.time.LocalDateTime;
import java.util.ArrayList;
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
import com.ekolagja.eko_lagja.polls.application.port.out.EventPublisher;
import com.ekolagja.eko_lagja.polls.application.port.out.Polls;
import com.ekolagja.eko_lagja.polls.application.port.out.ResidentDirectory;
import com.ekolagja.eko_lagja.polls.application.service.PollsService;
import com.ekolagja.eko_lagja.polls.domain.Poll;
import com.ekolagja.eko_lagja.polls.domain.PollOption;
import com.ekolagja.eko_lagja.polls.domain.Vote;
import com.ekolagja.eko_lagja.shared.events.PollClosed;
import com.ekolagja.eko_lagja.shared.events.PollOpened;

class PollsServiceTest {

    private static class FakePolls implements Polls {

        private final Map<UUID, Poll> storage = new HashMap<>();

        @Override
        public Optional<Poll> findById(UUID pollId) {
            return Optional.ofNullable(storage.get(pollId));
        }

        @Override
        public List<Poll> findActivePolls(LocalDateTime now) {
            return storage.values().stream()
                    .filter(poll -> poll.getStatus() == Poll.Status.OPEN)
                    .filter(poll -> !now.isBefore(poll.getStartDate()))
                    .filter(poll -> !now.isAfter(poll.getEndDate()))
                    .toList();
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
    }

    private static class FakeResidentDirectory implements ResidentDirectory {

        @Override
        public boolean residentExists(String residentId) {
            return "resident-1".equals(residentId);
        }
    }

    private static class FakeEventPublisher implements EventPublisher {

        private final List<Object> events = new ArrayList<>();

        @Override
        public void publish(PollOpened event) {
            events.add(event);
        }

        @Override
        public void publish(PollClosed event) {
            events.add(event);
        }

        public List<Object> getEvents() {
            return events;
        }
    }

    private PollsService createService(
            FakePolls fakePolls,
            FakeEventPublisher fakeEventPublisher
    ) {
        return new PollsService(
                fakePolls,
                new FakeCurrentUser(),
                new FakeResidentDirectory(),
                fakeEventPublisher
        );
    }

    @Test
    void createPollMustSavePollSuccessfully() {

        FakePolls fakePolls = new FakePolls();
        FakeEventPublisher fakeEventPublisher = new FakeEventPublisher();

        PollsService service = createService(fakePolls, fakeEventPublisher);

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
        assertEquals(Poll.Status.DRAFT, poll.getStatus());
        assertTrue(fakePolls.findById(poll.getId()).isPresent());
        assertTrue(fakeEventPublisher.getEvents().isEmpty());
    }

    @Test
    void pollMustOpenSuccessfullyAndPublishEvent() {

        FakePolls fakePolls = new FakePolls();
        FakeEventPublisher fakeEventPublisher = new FakeEventPublisher();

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

        PollsService service = createService(fakePolls, fakeEventPublisher);

        Poll openedPoll = service.openPoll(poll.getId());

        assertEquals(Poll.Status.OPEN, openedPoll.getStatus());
        assertEquals(1, fakeEventPublisher.getEvents().size());
        assertTrue(fakeEventPublisher.getEvents().get(0) instanceof PollOpened);

        PollOpened event = (PollOpened) fakeEventPublisher.getEvents().get(0);
        assertEquals(poll.getId(), event.pollId());
        assertEquals(poll.getQuestion(), event.question());
    }

    @Test
    void pollMustCloseSuccessfullyAndPublishEvent() {

        FakePolls fakePolls = new FakePolls();
        FakeEventPublisher fakeEventPublisher = new FakeEventPublisher();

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

        PollsService service = createService(fakePolls, fakeEventPublisher);

        service.openPoll(poll.getId());
        Poll closedPoll = service.closePoll(poll.getId());

        assertEquals(Poll.Status.CLOSED, closedPoll.getStatus());
        assertEquals(2, fakeEventPublisher.getEvents().size());
        assertTrue(fakeEventPublisher.getEvents().get(1) instanceof PollClosed);

        PollClosed event = (PollClosed) fakeEventPublisher.getEvents().get(1);
        assertEquals(poll.getId(), event.pollId());
        assertEquals(poll.getQuestion(), event.question());
    }

    @Test
    void residentMustBeAbleToVoteSuccessfully() {

        FakePolls fakePolls = new FakePolls();
        FakeEventPublisher fakeEventPublisher = new FakeEventPublisher();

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

        PollsService service = createService(fakePolls, fakeEventPublisher);

        service.openPoll(poll.getId());

        Vote vote = service.castVote(
                poll.getId(),
                poll.getOptions().get(0).getId()
        );

        assertNotNull(vote);
        assertEquals("resident-1", vote.getResidentId());
        assertEquals(1, poll.getVotes().size());
    }

    @Test
    void residentMustNotVoteTwice() {

        FakePolls fakePolls = new FakePolls();
        FakeEventPublisher fakeEventPublisher = new FakeEventPublisher();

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

        PollsService service = createService(fakePolls, fakeEventPublisher);

        service.openPoll(poll.getId());

        UUID optionId = poll.getOptions().get(0).getId();

        service.castVote(poll.getId(), optionId);

        assertThrows(
                IllegalStateException.class,
                () -> service.castVote(poll.getId(), optionId)
        );
    }

    @Test
    void votingMustFailWhenPollDoesNotExist() {

        FakePolls fakePolls = new FakePolls();
        FakeEventPublisher fakeEventPublisher = new FakeEventPublisher();

        PollsService service = createService(fakePolls, fakeEventPublisher);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.castVote(UUID.randomUUID(), UUID.randomUUID())
        );
    }

    @Test
    void votingMustFailWhenResidentDoesNotExist() {

        FakePolls fakePolls = new FakePolls();
        FakeEventPublisher fakeEventPublisher = new FakeEventPublisher();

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

        CurrentUser unknownUser = () -> "unknown-resident";
        ResidentDirectory residentDirectory = residentId -> false;

        PollsService service = new PollsService(
                fakePolls,
                unknownUser,
                residentDirectory,
                fakeEventPublisher
        );

        service.openPoll(poll.getId());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.castVote(
                        poll.getId(),
                        poll.getOptions().get(0).getId()
                )
        );
    }

    @Test
    void resultsMustNotBeAvailableBeforePollCloses() {

        FakePolls fakePolls = new FakePolls();
        FakeEventPublisher fakeEventPublisher = new FakeEventPublisher();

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

        PollsService service = createService(fakePolls, fakeEventPublisher);

        service.openPoll(poll.getId());

        assertThrows(
                IllegalStateException.class,
                () -> service.getPollResults(poll.getId())
        );
    }

    @Test
    void resultsMustBeAvailableAfterPollCloses() {

        FakePolls fakePolls = new FakePolls();
        FakeEventPublisher fakeEventPublisher = new FakeEventPublisher();

        Poll poll = new Poll(
                UUID.randomUUID(),
                "Choose a park",
                null,
                LocalDateTime.now().minusDays(5),
                LocalDateTime.now().minusDays(1),
                false,
                List.of(
                        new PollOption("Park A"),
                        new PollOption("Park B")
                ),
                List.of(),
                Poll.Status.CLOSED
        );

        fakePolls.save(poll);

        PollsService service = createService(fakePolls, fakeEventPublisher);

        var results = service.getPollResults(poll.getId());

        assertNotNull(results);
        assertEquals(poll.getId(), results.pollId());
        assertEquals("Choose a park", results.question());
        assertEquals(0, results.totalVotes());
        assertEquals(2, results.options().size());

        assertEquals("Park A", results.options().get(0).text());
        assertEquals(0, results.options().get(0).votes());
        assertEquals(0.0, results.options().get(0).percentage());

        assertEquals("Park B", results.options().get(1).text());
        assertEquals(0, results.options().get(1).votes());
        assertEquals(0.0, results.options().get(1).percentage());
    }

    @Test
    void resultsMustCalculateVotesAndPercentagesCorrectly() {

        FakePolls fakePolls = new FakePolls();
        FakeEventPublisher fakeEventPublisher = new FakeEventPublisher();

        PollsService service = createService(fakePolls, fakeEventPublisher);

        Poll poll = service.createPoll(
                "Choose a park",
                "Community poll",
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now().plusDays(1),
                false,
                List.of("Park A", "Park B")
        );

        service.openPoll(poll.getId());

        service.castVote(
                poll.getId(),
                poll.getOptions().get(0).getId()
        );

        service.closePoll(poll.getId());

        var results = service.getPollResults(poll.getId());

        assertNotNull(results);
        assertEquals(1, results.totalVotes());
        assertEquals(2, results.options().size());

        assertEquals("Park A", results.options().get(0).text());
        assertEquals(1, results.options().get(0).votes());
        assertEquals(100.0, results.options().get(0).percentage());

        assertEquals("Park B", results.options().get(1).text());
        assertEquals(0, results.options().get(1).votes());
        assertEquals(0.0, results.options().get(1).percentage());
    }

    @Test
    void getActivePollsMustReturnOnlyOpenPolls() {

        FakePolls fakePolls = new FakePolls();
        FakeEventPublisher fakeEventPublisher = new FakeEventPublisher();

        PollsService service = createService(fakePolls, fakeEventPublisher);

        Poll activePoll = service.createPoll(
                "Choose a park",
                "Active poll",
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now().plusDays(1),
                false,
                List.of("Park A", "Park B")
        );

        service.openPoll(activePoll.getId());

        Poll draftPoll = service.createPoll(
                "Choose a library",
                "Draft poll",
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now().plusDays(1),
                false,
                List.of("Library A", "Library B")
        );

        List<Poll> activePolls = service.getActivePolls();

        assertEquals(1, activePolls.size());
        assertEquals(activePoll.getId(), activePolls.get(0).getId());
        assertTrue(activePolls.stream()
                .noneMatch(poll -> poll.getId().equals(draftPoll.getId())));
    }
}
