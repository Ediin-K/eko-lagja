package com.ekolagja.eko_lagja.help.adapter.in.web;

import java.util.List;
import java.util.Optional;

import org.springframework.web.bind.annotation.*;

import com.ekolagja.eko_lagja.help.adapter.in.web.dto.CreateHelpPostRequest;
import com.ekolagja.eko_lagja.help.adapter.in.web.dto.ManageHelpResponseRequest;
import com.ekolagja.eko_lagja.help.adapter.in.web.dto.RespondToHelpPostRequest;
import com.ekolagja.eko_lagja.help.application.port.in.*;
import com.ekolagja.eko_lagja.help.domain.HelpPost;
import com.ekolagja.eko_lagja.help.domain.HelpResponse;

@RestController
@RequestMapping("/api/help")
public class HelpController {

    private final PublishHelpPost publishHelpPost;
    private final RespondToHelpPost respondToHelpPost;
    private final AcceptHelpResponse acceptHelpResponse;
    private final DeclineHelpResponse declineHelpResponse;
    private final CloseHelpPost closeHelpPost;
    private final GetHelpPost getHelpPost;
    private final ListHelpPosts listHelpPosts;

    public HelpController(
            PublishHelpPost publishHelpPost,
            RespondToHelpPost respondToHelpPost,
            AcceptHelpResponse acceptHelpResponse,
            DeclineHelpResponse declineHelpResponse,
            CloseHelpPost closeHelpPost,
            GetHelpPost getHelpPost,
            ListHelpPosts listHelpPosts) {
        this.publishHelpPost = publishHelpPost;
        this.respondToHelpPost = respondToHelpPost;
        this.acceptHelpResponse = acceptHelpResponse;
        this.declineHelpResponse = declineHelpResponse;
        this.closeHelpPost = closeHelpPost;
        this.getHelpPost = getHelpPost;
        this.listHelpPosts = listHelpPosts;
    }

    @PostMapping
    public HelpPost publish(@RequestBody CreateHelpPostRequest request) {
        return publishHelpPost.publish(
                request.getAuthorId(),
                request.getNeighbourhoodId(),
                request.getType(),
                request.getTitle(),
                request.getDescription(),
                request.getCategory());
    }

    @PostMapping("/{helpPostId}/responses")
    public HelpResponse respond(
            @PathVariable Long helpPostId,
            @RequestBody RespondToHelpPostRequest request) {
        return respondToHelpPost.respond(
                helpPostId,
                request.getResidentId(),
                request.getMessage());
    }

    @PostMapping("/{helpPostId}/responses/{responseId}/accept")
    public HelpPost accept(
            @PathVariable Long helpPostId,
            @PathVariable Long responseId,
            @RequestBody ManageHelpResponseRequest request) {
        return acceptHelpResponse.accept(
                helpPostId, responseId, request.getAuthorId());
    }

    @PostMapping("/{helpPostId}/responses/{responseId}/decline")
    public HelpPost decline(
            @PathVariable Long helpPostId,
            @PathVariable Long responseId,
            @RequestBody ManageHelpResponseRequest request) {
        return declineHelpResponse.decline(
                helpPostId, responseId, request.getAuthorId());
    }

    @PostMapping("/{helpPostId}/close")
    public HelpPost close(
            @PathVariable Long helpPostId,
            @RequestBody ManageHelpResponseRequest request) {
        return closeHelpPost.close(helpPostId, request.getAuthorId());
    }

    @GetMapping("/{helpPostId}")
    public Optional<HelpPost> getById(@PathVariable Long helpPostId) {
        return getHelpPost.getById(helpPostId);
    }

    @GetMapping
    public List<HelpPost> listAll() {
        return listHelpPosts.listAll();
    }
}