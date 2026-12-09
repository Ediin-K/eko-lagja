
package com.ekolagja.eko_lagja.polls.application.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.ekolagja.eko_lagja.polls.application.port.in.CastVote;
import com.ekolagja.eko_lagja.polls.application.port.in.ClosePoll;
import com.ekolagja.eko_lagja.polls.application.port.in.CreatePoll;
import com.ekolagja.eko_lagja.polls.application.port.in.GetActivePolls;
import com.ekolagja.eko_lagja.polls.application.port.in.GetPollResults;
import com.ekolagja.eko_lagja.polls.application.port.in.OpenPoll;
import com.ekolagja.eko_lagja.polls.application.port.in.dto.PollResults;
import com.ekolagja.eko_lagja.polls.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.polls.application.port.out.EventPublisher;
import com.ekolagja.eko_lagja.polls.application.port.out.Polls;
import com.ekolagja.eko_lagja.polls.application.port.out.ResidentDirectory;
import com.ekolagja.eko_lagja.polls.domain.Poll;
import com.ekolagja.eko_lagja.polls.domain.PollOption;
import com.ekolagja.eko_lagja.polls.domain.Vote;
import com.ekolagja.eko_lagja.shared.events.PollClosed;
import com.ekolagja.eko_lagja.shared.events.PollOpened;

@Service
public class PollsService implements CreatePoll, OpenPoll, ClosePoll,
        CastVote, GetPollResults, GetActivePolls {

    private final Polls polls;
    private final CurrentUser currentUser;
    private final ResidentDirectory residentDirectory;
    private final EventPublisher eventPublisher;

    public PollsService(
            Polls polls,
            CurrentUser currentUser,
            ResidentDirectory residentDirectory,
            EventPublisher eventPublisher
    ) {
        this.polls = polls;
        this.currentUser = currentUser;
        this.residentDirectory = residentDirectory;
        this.eventPublisher = eventPublisher;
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

        Poll savedPoll = polls.save(poll);

        eventPublisher.publish(new PollOpened(
                savedPoll.getId(),
                savedPoll.getQuestion(),
                LocalDateTime.now()
        ));

        return savedPoll;
    }

    @Override
    public Poll closePoll(UUID pollId) {
        Poll poll = findPoll(pollId);
        poll.close(LocalDateTime.now());

        Poll savedPoll = polls.save(poll);

        eventPublisher.publish(new PollClosed(
                savedPoll.getId(),
                savedPoll.getQuestion(),
                LocalDateTime.now()
        ));

        return savedPoll;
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
    public PollResults getPollResults(UUID pollId) {
        Poll poll = findPoll(pollId);

        if (poll.getStatus() == Poll.Status.OPEN
                && !LocalDateTime.now().isBefore(poll.getEndDate())) {

            poll.close(LocalDateTime.now());

            Poll savedPoll = polls.save(poll);

            eventPublisher.publish(new PollClosed(
                    savedPoll.getId(),
                    savedPoll.getQuestion(),
                    LocalDateTime.now()
            ));

            poll = savedPoll;
        }

        if (poll.getStatus() != Poll.Status.CLOSED) {
            throw new IllegalStateException(
                    "Poll results are not available yet."
            );
        }

        final Poll closedPoll = poll;

        int totalVotes = closedPoll.getVotes().size();

        List<PollResults.OptionResult> optionResults =
                closedPoll.getOptions().stream()
                        .map(option -> {
                            long optionVotes = closedPoll.getVotes().stream()
                                    .filter(vote -> vote.getOptionId()
                                            .equals(option.getId()))
                                    .count();

                            double percentage = totalVotes == 0
                                    ? 0.0
                                    : (optionVotes * 100.0) / totalVotes;

                            return new PollResults.OptionResult(
                                    option.getId(),
                                    option.getText(),
                                    (int) optionVotes,
                                    percentage
                            );
                        })
                        .toList();

        return new PollResults(
                closedPoll.getId(),
                closedPoll.getQuestion(),
                totalVotes,
                optionResults
        );
    }

    @Override
    public List<Poll> getActivePolls() {
        return polls.findActivePolls(LocalDateTime.now());
    }

    private Poll findPoll(UUID pollId) {
        return polls.findById(pollId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Poll not found.")
                );
    }
}
