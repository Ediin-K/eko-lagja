package com.ekolagja.eko_lagja.polls.adapter.in.web;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.ekolagja.eko_lagja.polls.service.PollsService;
import com.ekolagja.eko_lagja.polls.dto.CreatePollRequest;
import com.ekolagja.eko_lagja.polls.domain.Poll;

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

}