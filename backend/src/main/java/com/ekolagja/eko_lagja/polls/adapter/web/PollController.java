package com.ekolagja.eko_lagja.polls.adapter.in.web;

import java.util.UUID;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.ekolagja.eko_lagja.polls.service.PollsService;
import com.ekolagja.eko_lagja.polls.dto.CreatePollRequest;
import com.ekolagja.eko_lagja.polls.dto.VoteRequest;
import com.ekolagja.eko_lagja.polls.domain.Poll;
import com.ekolagja.eko_lagja.polls.domain.Vote;

@RestController
@RequestMapping("/api/polls")
public class PollController {

    private final PollsService pollsService;

    public PollController(PollsService pollsService) {
        this.pollsService = pollsService;
    }

    @PostMapping
    public Poll createPoll(@RequestBody CreatePollRequest request) {

        return pollsService.createPoll(
                request.getQuestion(),
                request.getDescription(),
                request.getStartDate(),
                request.getEndDate(),
                request.isAnonymous(),
                request.getOptions()
        );
    }

    @PostMapping("/{pollId}/vote")
    public Vote castVote(
            @PathVariable UUID pollId,
            @RequestBody VoteRequest request
    ) {
        return pollsService.castVote(
                pollId,
                request.getOptionId()
        );
    }

    @GetMapping("/{pollId}/results")
    public Poll getPollResults(@PathVariable UUID pollId) {

        return pollsService.getPollResults(pollId);
    }

}