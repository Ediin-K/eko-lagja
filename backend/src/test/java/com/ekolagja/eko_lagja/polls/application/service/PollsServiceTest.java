package com.ekolagja.eko_lagja.polls.application.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.*;

import org.junit.jupiter.api.Test;

import com.ekolagja.eko_lagja.polls.application.port.in.NotAllowedException;
import com.ekolagja.eko_lagja.polls.application.port.in.PollConflictException;
import com.ekolagja.eko_lagja.polls.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.polls.application.port.out.Polls;
import com.ekolagja.eko_lagja.polls.application.port.out.ResidentDirectory;
import com.ekolagja.eko_lagja.polls.domain.Poll;
import com.ekolagja.eko_lagja.polls.domain.PollOption;

class PollsServiceTest {
    private static final class MemoryPolls implements Polls {
        private final Map<UUID, Poll> items = new LinkedHashMap<>();
        @Override public Optional<Poll> findById(UUID id) { return Optional.ofNullable(items.get(id)); }
        @Override public List<Poll> findAll() { return List.copyOf(items.values()); }
        @Override public Poll save(Poll poll) { items.put(poll.getId(), poll); return poll; }
    }

    private record User(String residentId, boolean authenticated, boolean official) implements CurrentUser {
        @Override public String getCurrentResidentId() { return residentId; }
        @Override public boolean isAuthenticated() { return authenticated; }
        @Override public boolean isOfficial() { return official; }
    }

    private PollsService service(MemoryPolls polls, User user) {
        ResidentDirectory directory = id -> "resident-1".equals(id);
        return new PollsService(polls, user, directory, event -> {});
    }

    private Poll poll(LocalDateTime start, LocalDateTime end) {
        return new Poll("Choose a park", null, start, end, true,
                List.of(new PollOption("Park A"), new PollOption("Park B")));
    }

    @Test void onlyOfficialsCanCreatePolls() {
        MemoryPolls polls = new MemoryPolls();
        assertThrows(NotAllowedException.class, () -> service(polls,
                new User("resident-1", true, false)).createPoll("Question", null,
                        LocalDateTime.now(), LocalDateTime.now().plusDays(1), false,
                        List.of("A", "B")));
        assertTrue(polls.findAll().isEmpty());
    }

    @Test void creatingAPollPublishesPollOpenedWithTheCreator() {
        List<Object> published = new ArrayList<>();
        PollsService service = new PollsService(new MemoryPolls(), new User("7", true, true),
                id -> true, published::add);
        Poll created = service.createPoll("Question", null, LocalDateTime.now(),
                LocalDateTime.now().plusDays(1), false, List.of("A", "B"));
        assertEquals(1, published.size());
        com.ekolagja.eko_lagja.shared.events.PollOpened event =
                (com.ekolagja.eko_lagja.shared.events.PollOpened) published.get(0);
        assertEquals(created.getId(), event.pollId());
        assertEquals(7L, event.createdBy());
    }

    @Test void creationRequiresAtLeastTwoOptions() {
        assertThrows(IllegalArgumentException.class, () -> service(new MemoryPolls(),
                new User("official-1", true, true)).createPoll("Question", null,
                        LocalDateTime.now(), LocalDateTime.now().plusDays(1), false,
                        List.of("Only one")));
    }

    @Test void authenticatedResidentCanVoteAndOnlyOnce() {
        MemoryPolls polls = new MemoryPolls();
        Poll poll = poll(LocalDateTime.now().minusHours(1), LocalDateTime.now().plusHours(1));
        polls.save(poll);
        PollsService service = service(polls, new User("resident-1", true, false));
        service.castVote(poll.getId(), 0);
        assertEquals(1, poll.getVotes().size());
        PollConflictException error = assertThrows(PollConflictException.class,
                () -> service.castVote(poll.getId(), 1));
        assertEquals("ALREADY_VOTED", error.code());
    }

    @Test void unauthenticatedUserCannotVote() {
        MemoryPolls polls = new MemoryPolls();
        Poll poll = poll(LocalDateTime.now().minusHours(1), LocalDateTime.now().plusHours(1));
        polls.save(poll);
        assertThrows(NotAllowedException.class, () -> service(polls,
                new User(null, false, false)).castVote(poll.getId(), 0));
        assertTrue(poll.getVotes().isEmpty());
    }

    @Test void closedPollRejectsVotesAndAllowsResults() {
        MemoryPolls polls = new MemoryPolls();
        Poll poll = poll(LocalDateTime.now().minusDays(2), LocalDateTime.now().minusDays(1));
        polls.save(poll);
        PollsService service = service(polls, new User("resident-1", true, false));
        PollConflictException error = assertThrows(PollConflictException.class,
                () -> service.castVote(poll.getId(), 0));
        assertEquals("POLL_CLOSED", error.code());
        assertSame(poll, service.getPollResults(poll.getId()));
    }

    @Test void resultsAreUnavailableUntilPollCloses() {
        MemoryPolls polls = new MemoryPolls();
        Poll poll = poll(LocalDateTime.now().minusHours(1), LocalDateTime.now().plusDays(1));
        polls.save(poll);
        PollConflictException error = assertThrows(PollConflictException.class,
                () -> service(polls, new User("resident-1", true, false)).getPollResults(poll.getId()));
        assertEquals("RESULTS_NOT_AVAILABLE", error.code());
    }

    @Test void residentsCanListPolls() {
        MemoryPolls polls = new MemoryPolls();
        Poll poll = poll(LocalDateTime.now().minusHours(1), LocalDateTime.now().plusDays(1));
        polls.save(poll);
        assertEquals(List.of(poll), service(polls, new User("resident-1", true, false)).listPolls());
    }
}
