package com.ekolagja.eko_lagja.polls.adapter.in.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.ekolagja.eko_lagja.polls.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.polls.application.port.out.Polls;
import com.ekolagja.eko_lagja.polls.application.port.out.ResidentDirectory;
import com.ekolagja.eko_lagja.polls.application.service.PollsService;
import com.ekolagja.eko_lagja.polls.domain.Poll;
import com.ekolagja.eko_lagja.polls.domain.PollOption;
import com.ekolagja.eko_lagja.polls.domain.Vote;

class PollControllerTest {

    @Test
    void anonymousPollResponseMustNotExposeResidentId() throws Exception {
        assertResidentIdIsNotExposed(true);
    }

    @Test
    void nonAnonymousPollResponseMustNotExposeResidentId() throws Exception {
        assertResidentIdIsNotExposed(false);
    }

    private void assertResidentIdIsNotExposed(boolean anonymous) throws Exception {
        UUID pollId = UUID.randomUUID();
        UUID optionId = UUID.randomUUID();

        PollOption option = new PollOption(optionId, "Park A");
        Vote vote = new Vote(
                UUID.randomUUID(),
                pollId,
                optionId,
                "resident-1",
                LocalDateTime.now().minusDays(1)
        );

        Poll poll = new Poll(
                pollId,
                "Which park should be renovated?",
                "Community poll",
                LocalDateTime.now().minusDays(5),
                LocalDateTime.now().minusDays(2),
                anonymous,
                List.of(option, new PollOption("Park B")),
                List.of(vote)
        );

        Polls fakePolls = new Polls() {
            @Override
            public Optional<Poll> findById(UUID id) {
                return pollId.equals(id) ? Optional.of(poll) : Optional.empty();
            }

            @Override
            public Poll save(Poll value) {
                return value;
            }
        };

        CurrentUser currentUser = () -> "resident-1";
        ResidentDirectory residentDirectory = residentId -> true;

        PollsService service = new PollsService(
                fakePolls,
                currentUser,
                residentDirectory
        );

        MockMvc mvc = MockMvcBuilders
                .standaloneSetup(new PollController(service))
                .build();

        mvc.perform(get("/api/polls/{pollId}/results", pollId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.anonymous").value(anonymous))
                .andExpect(jsonPath("$..residentId").doesNotExist());
    }
}
