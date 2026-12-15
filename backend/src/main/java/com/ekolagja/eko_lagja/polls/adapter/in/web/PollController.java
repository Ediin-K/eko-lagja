package com.ekolagja.eko_lagja.polls.adapter.in.web;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.ekolagja.eko_lagja.polls.application.service.PollsService;
import com.ekolagja.eko_lagja.polls.domain.Poll;
import com.ekolagja.eko_lagja.polls.adapter.in.web.dto.PollOptionResponse;
import com.ekolagja.eko_lagja.polls.adapter.in.web.dto.PollResponse;

@RestController
@RequestMapping("/api/polls")
public class PollController {

    private final PollsService pollsService;

    public PollController(PollsService pollsService) {
        this.pollsService = pollsService;
    }

    @GetMapping
    public List<PollResponse> listPolls() {
        return pollsService.listPolls().stream().map(this::toResponse).toList();
    }

    @PostMapping
    public PollResponse createPoll(@Valid @RequestBody CreatePollRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Poll request is required.");
        }

        return toResponse(pollsService.createPoll(
                request.getQuestion(),
                request.getDescription(),
                request.getStartDate(),
                request.getEndDate(),
                request.isAnonymous(),
                request.getOptions()
        ));
    }

    @PostMapping("/{pollId}/vote")
    public ResponseEntity<Void> castVote(
            @PathVariable UUID pollId,
            @RequestBody VoteRequest request
    ) {
        if (request == null || request.getOptionIndex() == null) {
            throw new IllegalArgumentException("Option index is required.");
        }
        pollsService.castVote(pollId, request.getOptionIndex());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{pollId}/results")
    public PollResponse getPollResults(@PathVariable UUID pollId) {
        return toResponse(pollsService.getPollResults(pollId));
    }

    private PollResponse toResponse(Poll poll) {
        boolean closed = !LocalDateTime.now().isBefore(poll.getEndDate());
        List<PollOptionResponse> options = poll.getOptions().stream()
                .map(option -> new PollOptionResponse(option.getText(),
                        closed ? poll.getVoteCountForOption(option.getId()) : null))
                .toList();
        return new PollResponse(poll.getId(), poll.getQuestion(), poll.getDescription(),
                poll.getStartDate(), poll.getEndDate(), poll.isAnonymous(), closed,
                poll.isOpen(LocalDateTime.now()), options);
    }

}
