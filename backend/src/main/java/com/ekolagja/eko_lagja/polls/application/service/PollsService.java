
package com.ekolagja.eko_lagja.polls.application.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.ekolagja.eko_lagja.polls.application.port.in.CastVote;
import com.ekolagja.eko_lagja.polls.application.port.in.ClosePoll;
import com.ekolagja.eko_lagja.polls.application.port.in.CreatePoll;
import com.ekolagja.eko_lagja.polls.application.port.in.GetPollResults;
import com.ekolagja.eko_lagja.polls.application.port.in.OpenPoll;
import com.ekolagja.eko_lagja.polls.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.polls.application.port.out.Polls;
import com.ekolagja.eko_lagja.polls.application.port.out.ResidentDirectory;
import com.ekolagja.eko_lagja.polls.domain.Poll;
import com.ekolagja.eko_lagja.polls.domain.PollOption;
import com.ekolagja.eko_lagja.polls.domain.Vote;

@Service
public class PollsService implements CreatePoll, OpenPoll, ClosePoll, CastVote, GetPollResults {

    private final Polls polls;
    private final CurrentUser currentUser;
    private final ResidentDirectory residentDirectory;

    public PollsService(
            Polls polls,
            CurrentUser currentUser,
            ResidentDirectory residentDirectory
    ) {
        this.polls = polls;
        this.currentUser = currentUser;
        this.residentDirectory = residentDirectory;
    }

    @Override
    public Poll createPoll(
            String question,
            String description,
            LocalDateTime startDate,
            LocalDateTime endDate,
            boolean anonymous,
            List<String> options
    ) {
        List<PollOption> pollOptions = options.stream()
                .map(PollOption::new)
                .toList();

        Poll poll = new Poll(
                question,
                description,
                startDate,
                endDate,
                anonymous,
                pollOptions
        );

        return polls.save(poll);
    }

    @Override
    public Poll openPoll(UUID pollId) {
        Poll poll = findPoll(pollId);
        poll.open(LocalDateTime.now());
        return polls.save(poll);
    }

    @Override
    public Poll closePoll(UUID pollId) {
        Poll poll = findPoll(pollId);
        poll.close(LocalDateTime.now());
        return polls.save(poll);
    }

    @Override
    public Vote castVote(UUID pollId, UUID optionId) {
        Poll poll = findPoll(pollId);

        String residentId = currentUser.getCurrentResidentId();

        if (!residentDirectory.residentExists(residentId)) {
            throw new IllegalArgumentException("Resident does not exist.");
        }

        Vote vote = poll.castVote(
                optionId,
                residentId,
                LocalDateTime.now()
        );

        polls.save(poll);
        return vote;
    }

    @Override
    public Poll getPollResults(UUID pollId) {
        Poll poll = findPoll(pollId);

        if (poll.getStatus() == Poll.Status.OPEN
                && !LocalDateTime.now().isBefore(poll.getEndDate())) {
            poll.close(LocalDateTime.now());
            polls.save(poll);
        }

        if (poll.getStatus() != Poll.Status.CLOSED) {
            throw new IllegalStateException(
                    "Poll results are not available yet."
            );
        }

        return poll;
    }

    private Poll findPoll(UUID pollId) {
        return polls.findById(pollId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Poll not found.")
                );
    }
}
