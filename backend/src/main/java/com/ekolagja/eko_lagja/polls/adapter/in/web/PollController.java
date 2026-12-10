package com.ekolagja.eko_lagja.polls.adapter.in.web;

import java.util.UUID;
import java.util.List;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.ekolagja.eko_lagja.polls.application.service.PollsService;
import com.ekolagja.eko_lagja.polls.domain.Poll;
import com.ekolagja.eko_lagja.polls.domain.Vote;
import com.ekolagja.eko_lagja.polls.adapter.in.web.dto.PollResponse;
import com.ekolagja.eko_lagja.polls.adapter.in.web.dto.PollOptionResponse;
import com.ekolagja.eko_lagja.polls.adapter.in.web.dto.VoteResponse;

@RestController
@RequestMapping("/api/polls")
public class PollController {

    private final PollsService pollsService;

    public PollController(PollsService pollsService) {
        this.pollsService = pollsService;
    }

    @PostMapping
    public PollResponse createPoll(@RequestBody CreatePollRequest request) {
        Poll poll = pollsService.createPoll(
                request.getQuestion(),
                request.getDescription(),
                request.getStartDate(),
                request.getEndDate(),
                request.isAnonymous(),
                request.getOptions()
        );

        return toPollResponse(poll);
    }

    @PostMapping("/{pollId}/vote")
    public VoteResponse castVote(
            @PathVariable UUID pollId,
            @RequestBody VoteRequest request
    ) {
        Vote vote = pollsService.castVote(pollId, request.getOptionId());

        return toVoteResponse(vote);
    }

    @GetMapping("/{pollId}/results")
    public PollResponse getPollResults(@PathVariable UUID pollId) {
        return toPollResponse(pollsService.getPollResults(pollId));
    }

    private PollResponse toPollResponse(Poll poll) {
        List<PollOptionResponse> options = poll.getOptions().stream()
                .map(option -> new PollOptionResponse(
                        option.getId(),
                        option.getText()
                ))
                .toList();

        List<VoteResponse> votes = poll.getVotes().stream()
                .map(this::toVoteResponse)
                .toList();

        return new PollResponse(
                poll.getId(),
                poll.getQuestion(),
                poll.getDescription(),
                poll.getStartDate(),
                poll.getEndDate(),
                poll.isAnonymous(),
                options,
                votes
        );
    }

    private VoteResponse toVoteResponse(Vote vote) {
        return new VoteResponse(
                vote.getId(),
                vote.getPollId(),
                vote.getOptionId(),
                vote.getVotedAt()
        );
    }
}
