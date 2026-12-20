package com.ekolagja.eko_lagja.polls.adapter.in.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDateTime;
import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.ekolagja.eko_lagja.polls.adapter.in.web.PollsExceptionHandler;
import com.ekolagja.eko_lagja.polls.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.polls.application.port.out.Polls;
import com.ekolagja.eko_lagja.polls.application.port.out.ResidentDirectory;
import com.ekolagja.eko_lagja.polls.application.service.PollsService;
import com.ekolagja.eko_lagja.polls.domain.Poll;
import com.ekolagja.eko_lagja.polls.domain.PollOption;

class PollControllerTest {
    private static final class MemoryPolls implements Polls {
        private final Map<UUID, Poll> items = new LinkedHashMap<>();
        @Override public Optional<Poll> findById(UUID id) { return Optional.ofNullable(items.get(id)); }
        @Override public List<Poll> findAll() { return List.copyOf(items.values()); }
        @Override public Poll save(Poll poll) { items.put(poll.getId(), poll); return poll; }
    }

    private static final class User implements CurrentUser {
        private boolean authenticated = true;
        private boolean official;
        @Override public String getCurrentResidentId() { return official ? "official-1" : "resident-1"; }
        @Override public boolean isAuthenticated() { return authenticated; }
        @Override public boolean isOfficial() { return official; }
    }

    private MemoryPolls polls;
    private User user;
    private MockMvc mvc;

    @BeforeEach void setUp() {
        polls = new MemoryPolls();
        user = new User();
        ResidentDirectory directory = id -> "resident-1".equals(id);
        PollsService service = new PollsService(polls, user, directory, event -> {});
        mvc = MockMvcBuilders.standaloneSetup(new PollController(service))
                .setControllerAdvice(new PollsExceptionHandler()).build();
    }

    private Poll closedPoll() {
        Poll poll = new Poll("Choose a park", "Community poll", LocalDateTime.now().minusDays(3),
                LocalDateTime.now().minusDays(1), true,
                List.of(new PollOption("Park A"), new PollOption("Park B")));
        poll.castVote("resident-private-id", poll.getOptions().get(0).getId(), LocalDateTime.now().minusDays(2));
        return polls.save(poll);
    }

    @Test void resultsAndListingExposeOnlyOptionTextAndCounts() throws Exception {
        Poll poll = closedPoll();
        mvc.perform(get("/api/polls/{id}/results", poll.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.options[0].text").value("Park A"))
                .andExpect(jsonPath("$.options[0].voteCount").value(1))
                .andExpect(jsonPath("$.options[0].id").doesNotExist())
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("resident-private-id"))))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("votes"))));

        mvc.perform(get("/api/polls"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].options[0].voteCount").value(1))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("resident-private-id"))));
    }

    @Test void openPollListingHidesCountsAndMarksVotingAvailability() throws Exception {
        Poll poll = polls.save(new Poll("Open", null, LocalDateTime.now().minusHours(1),
                LocalDateTime.now().plusDays(1), false,
                List.of(new PollOption("Yes"), new PollOption("No"))));
        mvc.perform(get("/api/polls"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(poll.getId().toString()))
                .andExpect(jsonPath("$[0].closed").value(false))
                .andExpect(jsonPath("$[0].open").value(true))
                .andExpect(jsonPath("$[0].options[0].voteCount").doesNotExist());
    }

    @Test void apiMapsMissingPollTo404AndEarlyResultsTo409() throws Exception {
        mvc.perform(get("/api/polls/{id}/results", UUID.randomUUID()))
                .andExpect(status().isNotFound());
        Poll open = polls.save(new Poll("Open", null, LocalDateTime.now().minusHours(1),
                LocalDateTime.now().plusDays(1), false,
                List.of(new PollOption("Yes"), new PollOption("No"))));
        mvc.perform(get("/api/polls/{id}/results", open.getId()))
                .andExpect(status().isConflict());
    }

    @Test void apiMapsForbiddenInvalidAndDuplicateVotes() throws Exception {
        user.official = true;
        mvc.perform(post("/api/polls").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"Q?\",\"startDate\":\"2030-01-01T00:00:00\",\"endDate\":\"2030-01-02T00:00:00\",\"options\":[\"A\",\"B\"]}"))
                .andExpect(status().isOk());

        Poll poll = polls.save(new Poll("Open", null, LocalDateTime.now().minusHours(1),
                LocalDateTime.now().plusDays(1), false,
                List.of(new PollOption("Yes"), new PollOption("No"))));
        user.official = false;
        mvc.perform(post("/api/polls").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"Q?\",\"startDate\":\"2030-01-01T00:00:00\",\"endDate\":\"2030-01-02T00:00:00\",\"options\":[\"A\",\"B\"]}"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/polls/{id}/vote", poll.getId()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"optionIndex\":0}"))
                .andExpect(status().isNoContent());
        mvc.perform(post("/api/polls/{id}/vote", poll.getId()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"optionIndex\":1}"))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/polls").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"Q?\",\"startDate\":\"2030-01-01T00:00:00\",\"endDate\":\"2030-01-02T00:00:00\",\"options\":[\"A\"]}"))
                .andExpect(status().isBadRequest());
    }

    @Test void unauthenticatedAndNonResidentUsersCannotVote() throws Exception {
        Poll poll = polls.save(new Poll("Open", null, LocalDateTime.now().minusHours(1),
                LocalDateTime.now().plusDays(1), false,
                List.of(new PollOption("Yes"), new PollOption("No"))));
        user.authenticated = false;
        mvc.perform(post("/api/polls/{id}/vote", poll.getId()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"optionIndex\":0}"))
                .andExpect(status().isForbidden());
        user.authenticated = true;
        user.official = true;
        mvc.perform(post("/api/polls/{id}/vote", poll.getId()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"optionIndex\":0}"))
                .andExpect(status().isForbidden());
    }

    @Test void closedPollVoteReturns409() throws Exception {
        Poll poll = closedPoll();
        mvc.perform(post("/api/polls/{id}/vote", poll.getId()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"optionIndex\":0}"))
                .andExpect(status().isConflict());
    }
}
