
package com.ekolagja.eko_lagja.polls;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import com.ekolagja.eko_lagja.polls.domain.Vote;

class VoteTest {

    @Test
    void voteMustHavePollId() {
        UUID optionId = UUID.randomUUID();

        assertThrows(IllegalArgumentException.class, () ->
                new Vote(
                        null,
                        optionId,
                        "resident-123",
                        LocalDateTime.now()
                )
        );
    }

    @Test
    void voteMustHaveOptionId() {
        UUID pollId = UUID.randomUUID();

        assertThrows(IllegalArgumentException.class, () ->
                new Vote(
                        pollId,
                        null,
                        "resident-123",
                        LocalDateTime.now()
                )
        );
    }

    @Test
    void voteMustHaveResidentId() {
        UUID pollId = UUID.randomUUID();
        UUID optionId = UUID.randomUUID();

        assertThrows(IllegalArgumentException.class, () ->
                new Vote(
                        pollId,
                        optionId,
                        "",
                        LocalDateTime.now()
                )
        );
    }

    @Test
    void voteMustNotHaveBlankResidentId() {
        UUID pollId = UUID.randomUUID();
        UUID optionId = UUID.randomUUID();

        assertThrows(IllegalArgumentException.class, () ->
                new Vote(
                        pollId,
                        optionId,
                        "   ",
                        LocalDateTime.now()
                )
        );
    }

    @Test
    void voteMustHaveVotedAt() {
        UUID pollId = UUID.randomUUID();
        UUID optionId = UUID.randomUUID();

        assertThrows(IllegalArgumentException.class, () ->
                new Vote(
                        pollId,
                        optionId,
                        "resident-123",
                        null
                )
        );
    }

    @Test
    void validVoteMustBeCreatedSuccessfully() {
        UUID pollId = UUID.randomUUID();
        UUID optionId = UUID.randomUUID();
        String residentId = "resident-123";
        LocalDateTime votedAt = LocalDateTime.now();

        Vote vote = new Vote(
                pollId,
                optionId,
                residentId,
                votedAt
        );

        assertNotNull(vote);
        assertNotNull(vote.getId());
        assertEquals(pollId, vote.getPollId());
        assertEquals(optionId, vote.getOptionId());
        assertEquals(residentId, vote.getResidentId());
        assertEquals(votedAt, vote.getVotedAt());
    }
}
