
package com.ekolagja.eko_lagja.polls.adapter.in.web;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ekolagja.eko_lagja.polls.adapter.in.web.dto.CreatePollRequest;
import com.ekolagja.eko_lagja.polls.adapter.in.web.dto.VoteRequest;
import com.ekolagja.eko_lagja.polls.application.port.in.CastVote;
import com.ekolagja.eko_lagja.polls.application.port.in.ClosePoll;
import com.ekolagja.eko_lagja.polls.application.port.in.CreatePoll;
import com.ekolagja.eko_lagja.polls.application.port.in.GetActivePolls;
import com.ekolagja.eko_lagja.polls.application.port.in.GetPollResults;
import com.ekolagja.eko_lagja.polls.application.port.in.OpenPoll;
import com.ekolagja.eko_lagja.polls.application.port.in.dto.PollResults;
import com.ekolagja.eko_lagja.polls.domain.Poll;
import com.ekolagja.eko_lagja.polls.domain.Vote;

@RestController
@RequestMapping("/api/polls")
public class PollController {

    private final CreatePoll createPoll;
    private final OpenPoll openPoll;
    private final ClosePoll closePoll;
    private final CastVote castVote;
    private final GetPollResults getPollResults;
    private final GetActivePolls getActivePolls;

    public PollController(
            CreatePoll createPoll,
            OpenPoll openPoll,
            ClosePoll closePoll,
            CastVote castVote,
            GetPollResults getPollResults,
            GetActivePolls getActivePolls
    ) {
        this.createPoll = createPoll;
        this.openPoll = openPoll;
        this.closePoll = closePoll;
        this.castVote = castVote;
        this.getPollResults = getPollResults;
        this.getActivePolls = getActivePolls;
    }

    @PostMapping
    public Poll createPoll(@RequestBody CreatePollRequest request) {
        return createPoll.createPoll(
                request.getQuestion(),
                request.getDescription(),
                request.getStartDate(),
                request.getEndDate(),
                request.isAnonymous(),
                request.getOptions()
        );
    }

    @PostMapping("/{pollId}/open")
    public Poll openPoll(@PathVariable UUID pollId) {
        return openPoll.openPoll(pollId);
    }

    @PostMapping("/{pollId}/close")
    public Poll closePoll(@PathVariable UUID pollId) {
        return closePoll.closePoll(pollId);
    }

    @PostMapping("/{pollId}/vote")
    public Vote castVote(
            @PathVariable UUID pollId,
            @RequestBody VoteRequest request
    ) {
        return castVote.castVote(
                pollId,
                request.getOptionId()
        );
    }

    @GetMapping("/{pollId}/results")
    public PollResults getPollResults(@PathVariable UUID pollId) {
        return getPollResults.getPollResults(pollId);
    }

    @GetMapping("/active")
    public List<Poll> getActivePolls() {
        return getActivePolls.getActivePolls();
    }
}
