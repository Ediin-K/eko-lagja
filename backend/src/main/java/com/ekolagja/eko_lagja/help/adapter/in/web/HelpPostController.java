package com.ekolagja.eko_lagja.help.adapter.in.web;

import java.net.URI;
import java.util.List;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ekolagja.eko_lagja.help.application.port.in.AcceptHelpResponseUseCase;
import com.ekolagja.eko_lagja.help.application.port.in.CloseHelpPostUseCase;
import com.ekolagja.eko_lagja.help.application.port.in.DeclineHelpResponseUseCase;
import com.ekolagja.eko_lagja.help.application.port.in.GetHelpPostUseCase;
import com.ekolagja.eko_lagja.help.application.port.in.HelpPostFilter;
import com.ekolagja.eko_lagja.help.application.port.in.HelpPostSummary;
import com.ekolagja.eko_lagja.help.application.port.in.HelpPostView;
import com.ekolagja.eko_lagja.help.application.port.in.ListHelpPostsUseCase;
import com.ekolagja.eko_lagja.help.application.port.in.PublishHelpPostCommand;
import com.ekolagja.eko_lagja.help.application.port.in.PublishHelpPostUseCase;
import com.ekolagja.eko_lagja.help.application.port.in.RespondToHelpPostUseCase;
import com.ekolagja.eko_lagja.help.domain.HelpPostStatus;
import com.ekolagja.eko_lagja.help.domain.HelpPostType;

@RestController
@RequestMapping(HelpPostController.PATH)
class HelpPostController {

	static final String PATH = "/api/help-posts";

	private final PublishHelpPostUseCase publishHelpPost;
	private final ListHelpPostsUseCase listHelpPosts;
	private final GetHelpPostUseCase getHelpPost;
	private final RespondToHelpPostUseCase respondToHelpPost;
	private final AcceptHelpResponseUseCase acceptHelpResponse;
	private final DeclineHelpResponseUseCase declineHelpResponse;
	private final CloseHelpPostUseCase closeHelpPost;

	HelpPostController(PublishHelpPostUseCase publishHelpPost, ListHelpPostsUseCase listHelpPosts,
			GetHelpPostUseCase getHelpPost, RespondToHelpPostUseCase respondToHelpPost,
			AcceptHelpResponseUseCase acceptHelpResponse, DeclineHelpResponseUseCase declineHelpResponse,
			CloseHelpPostUseCase closeHelpPost) {
		this.publishHelpPost = publishHelpPost;
		this.listHelpPosts = listHelpPosts;
		this.getHelpPost = getHelpPost;
		this.respondToHelpPost = respondToHelpPost;
		this.acceptHelpResponse = acceptHelpResponse;
		this.declineHelpResponse = declineHelpResponse;
		this.closeHelpPost = closeHelpPost;
	}

	@PostMapping
	ResponseEntity<CreatedId> publish(@RequestBody PublishHelpPostCommand command) {
		Long id = publishHelpPost.publish(command);
		return ResponseEntity.created(URI.create(PATH + "/" + id)).body(new CreatedId(id));
	}

	@GetMapping
	ResponseEntity<List<HelpPostSummary>> list(@RequestParam(required = false) HelpPostType type,
			@RequestParam(required = false) HelpPostStatus status, @RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		HelpPostFilter filter = new HelpPostFilter(type, status, page, size);
		return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(listHelpPosts.list(filter));
	}

	@GetMapping("/{id}")
	ResponseEntity<HelpPostView> get(@PathVariable Long id) {
		return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(getHelpPost.get(id));
	}

	@PostMapping("/{id}/responses")
	@ResponseStatus(HttpStatus.CREATED)
	CreatedId respond(@PathVariable Long id, @RequestBody RespondRequest request) {
		return new CreatedId(respondToHelpPost.respond(id, request.message()));
	}

	@PostMapping("/{id}/responses/{responseId}/accept")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void accept(@PathVariable Long id, @PathVariable Long responseId) {
		acceptHelpResponse.accept(id, responseId);
	}

	@PostMapping("/{id}/responses/{responseId}/decline")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void decline(@PathVariable Long id, @PathVariable Long responseId) {
		declineHelpResponse.decline(id, responseId);
	}

	@PostMapping("/{id}/close")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void close(@PathVariable Long id) {
		closeHelpPost.close(id);
	}

	record RespondRequest(String message) {
	}

	record CreatedId(Long id) {
	}
}
