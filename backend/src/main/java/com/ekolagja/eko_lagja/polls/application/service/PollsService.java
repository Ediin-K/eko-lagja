package com.ekolagja.eko_lagja.polls.application.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.ekolagja.eko_lagja.polls.application.port.in.CastVote;
import com.ekolagja.eko_lagja.polls.application.port.in.CreatePoll;
import com.ekolagja.eko_lagja.polls.application.port.in.GetPollResults;
import com.ekolagja.eko_lagja.polls.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.polls.application.port.out.Polls;
import com.ekolagja.eko_lagja.polls.application.port.out.ResidentDirectory;
import com.ekolagja.eko_lagja.polls.domain.Poll;
import com.ekolagja.eko_lagja.polls.domain.PollOption;
import com.ekolagja.eko_lagja.polls.domain.Vote;

@Service
public class PollsService implements CreatePoll, CastVote, GetPollResults {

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
    public Vote castVote(UUID pollId, UUID optionId) {

        Poll poll = polls.findById(pollId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Poll not found."));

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

        Poll poll = polls.findById(pollId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Poll not found."));

        if (LocalDateTime.now().isBefore(poll.getEndDate())) {
            throw new IllegalStateException(
                    "Poll results are not available yet.");
        }

        return poll;
    }
}