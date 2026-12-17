package com.ekolagja.eko_lagja.help.application.service;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;

import com.ekolagja.eko_lagja.help.application.port.in.AcceptHelpResponseUseCase;
import com.ekolagja.eko_lagja.help.application.port.in.CloseHelpPostUseCase;
import com.ekolagja.eko_lagja.help.application.port.in.DeclineHelpResponseUseCase;
import com.ekolagja.eko_lagja.help.application.port.in.GetHelpPostUseCase;
import com.ekolagja.eko_lagja.help.application.port.in.HelpPostFilter;
import com.ekolagja.eko_lagja.help.application.port.in.HelpPostNotFoundException;
import com.ekolagja.eko_lagja.help.application.port.in.HelpPostSummary;
import com.ekolagja.eko_lagja.help.application.port.in.HelpPostView;
import com.ekolagja.eko_lagja.help.application.port.in.HelpPostView.ResponseView;
import com.ekolagja.eko_lagja.help.application.port.in.ListHelpPostsUseCase;
import com.ekolagja.eko_lagja.help.application.port.in.NotAllowedException;
import com.ekolagja.eko_lagja.help.application.port.in.PublishHelpPostCommand;
import com.ekolagja.eko_lagja.help.application.port.in.PublishHelpPostUseCase;
import com.ekolagja.eko_lagja.help.application.port.in.RespondToHelpPostUseCase;
import com.ekolagja.eko_lagja.help.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.help.application.port.out.HelpPosts;
import com.ekolagja.eko_lagja.help.application.port.out.ResidentDirectory;
import com.ekolagja.eko_lagja.help.domain.HelpPost;
import com.ekolagja.eko_lagja.help.domain.HelpResponse;
import com.ekolagja.eko_lagja.shared.events.HelpPostResponseCreated;

@Transactional
public class HelpPostService implements PublishHelpPostUseCase, ListHelpPostsUseCase, GetHelpPostUseCase,
		RespondToHelpPostUseCase, AcceptHelpResponseUseCase, DeclineHelpResponseUseCase, CloseHelpPostUseCase {

	private final HelpPosts helpPosts;
	private final CurrentUser currentUser;
	private final ResidentDirectory residents;
	private final ApplicationEventPublisher events;
	private final Clock clock;

	public HelpPostService(HelpPosts helpPosts, CurrentUser currentUser, ResidentDirectory residents,
			ApplicationEventPublisher events, Clock clock) {
		this.helpPosts = helpPosts;
		this.currentUser = currentUser;
		this.residents = residents;
		this.events = events;
		this.clock = clock;
	}

	@Override
	public Long publish(PublishHelpPostCommand command) {
		Resident resident = requireResident();
		HelpPost post = HelpPost.publish(resident.id(), resident.neighbourhoodId(), command.type(), command.title(),
				command.description(), command.category(), Instant.now(clock).truncatedTo(ChronoUnit.MICROS));
		return helpPosts.save(post).getId();
	}

	@Override
	@Transactional(readOnly = true)
	public List<HelpPostSummary> list(HelpPostFilter filter) {
		Long neighbourhoodId = requireResident().neighbourhoodId();
		return helpPosts.findIn(neighbourhoodId, filter).stream()
				.filter(post -> neighbourhoodId.equals(post.getNeighbourhoodId()))
				.map(post -> new HelpPostSummary(post.getId(), post.getType(), post.getTitle(), post.getStatus(),
						post.getPublishedAt(), post.getResponses().size()))
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public HelpPostView get(Long helpPostId) {
		Resident resident = requireResident();
		HelpPost post = loadInNeighbourhood(helpPostId, resident.neighbourhoodId());
		boolean ownPost = post.getAuthorId().equals(resident.id());
		List<ResponseView> responses = post.getResponses().stream()
				.filter(response -> ownPost || resident.id().equals(response.getResponderId()))
				.map(response -> new ResponseView(response.getId(), residents.nameOf(response.getResponderId()),
						response.getMessage(), response.getRespondedAt(),
						response.getStatus()))
				.toList();
		return new HelpPostView(post.getId(), post.getType(), post.getTitle(), post.getDescription(),
				post.getCategory(), post.getStatus(), post.getPublishedAt(), responses, ownPost);
	}

	@Override
	public Long respond(Long helpPostId, String message) {
		Resident resident = requireResident();
		HelpPost post = loadInNeighbourhood(helpPostId, resident.neighbourhoodId());
		post.respond(resident.id(), message, Instant.now(clock).truncatedTo(ChronoUnit.MICROS));
		HelpPost saved = helpPosts.save(post);
		Long responseId = saved.getResponses().stream()
				.filter(response -> resident.id().equals(response.getResponderId()))
				.map(HelpResponse::getId)
				.filter(Objects::nonNull)
				.findFirst()
				.orElseThrow(() -> new IllegalStateException("Saved response has no id"));
		events.publishEvent(new HelpPostResponseCreated(saved.getId(), saved.getAuthorId()));
		return responseId;
	}

	@Override
	public void accept(Long helpPostId, Long responseId) {
		Resident resident = requireResident();
		HelpPost post = loadInNeighbourhood(helpPostId, resident.neighbourhoodId());
		post.accept(responseId, resident.id());
		helpPosts.save(post);
	}

	@Override
	public void decline(Long helpPostId, Long responseId) {
		Resident resident = requireResident();
		HelpPost post = loadInNeighbourhood(helpPostId, resident.neighbourhoodId());
		post.decline(responseId, resident.id());
		helpPosts.save(post);
	}

	@Override
	public void close(Long helpPostId) {
		Resident resident = requireResident();
		HelpPost post = loadInNeighbourhood(helpPostId, resident.neighbourhoodId());
		post.close(resident.id(), Instant.now(clock).truncatedTo(ChronoUnit.MICROS));
		helpPosts.save(post);
	}

	private Resident requireResident() {
		Long id = currentUser.id().orElseThrow(() -> new NotAllowedException("A signed-in resident is required"));
		Long neighbourhoodId = residents.neighbourhoodOf(id)
				.orElseThrow(() -> new NotAllowedException("A resident with an assigned neighbourhood is required"));
		return new Resident(id, neighbourhoodId);
	}

	private HelpPost loadInNeighbourhood(Long id, Long neighbourhoodId) {
		return helpPosts.findById(id)
				.filter(post -> neighbourhoodId.equals(post.getNeighbourhoodId()))
				.orElseThrow(() -> new HelpPostNotFoundException(id));
	}

	private record Resident(Long id, Long neighbourhoodId) {
	}
}
