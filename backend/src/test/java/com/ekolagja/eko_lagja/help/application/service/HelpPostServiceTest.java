package com.ekolagja.eko_lagja.help.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.context.ApplicationEventPublisher;

import com.ekolagja.eko_lagja.help.application.port.in.HelpPostFilter;
import com.ekolagja.eko_lagja.help.application.port.in.HelpPostNotFoundException;
import com.ekolagja.eko_lagja.help.application.port.in.HelpPostSummary;
import com.ekolagja.eko_lagja.help.application.port.in.HelpPostView.ResponseView;
import com.ekolagja.eko_lagja.help.application.port.in.NotAllowedException;
import com.ekolagja.eko_lagja.help.application.port.in.PublishHelpPostCommand;
import com.ekolagja.eko_lagja.help.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.help.application.port.out.HelpPosts;
import com.ekolagja.eko_lagja.help.application.port.out.ResidentDirectory;
import com.ekolagja.eko_lagja.help.domain.HelpPost;
import com.ekolagja.eko_lagja.help.domain.HelpPostNotOpenException;
import com.ekolagja.eko_lagja.help.domain.HelpPostStatus;
import com.ekolagja.eko_lagja.help.domain.HelpPostType;
import com.ekolagja.eko_lagja.help.domain.HelpResponse;
import com.ekolagja.eko_lagja.help.domain.HelpResponseStatus;
import com.ekolagja.eko_lagja.help.domain.NotPostAuthorException;
import com.ekolagja.eko_lagja.help.domain.ResponseNotAllowedException;
import com.ekolagja.eko_lagja.shared.events.HelpPostResponseCreated;

class HelpPostServiceTest {

	private static final Long POST_ID = 50L;
	private static final Long AUTHOR = 1L;
	private static final Long RESPONDER = 2L;
	private static final Long OTHER_RESPONDER = 3L;
	private static final Long NEIGHBOURHOOD = 10L;
	private static final Instant NOW = Instant.parse("2026-12-09T10:05:00Z");
	private static final Instant PUBLISHED_AT = NOW.minusSeconds(120);
	private static final Instant RESPONDED_AT = NOW.minusSeconds(60);
	private static final PublishHelpPostCommand COMMAND =
			new PublishHelpPostCommand(HelpPostType.REQUEST, "Help with groceries", "Carry two bags", "Errands");
	private static final HelpPostFilter DEFAULT_FILTER = new HelpPostFilter(null, null, 0, 20);

	private final HelpPosts posts = Mockito.mock(HelpPosts.class);
	private final CurrentUser currentUser = Mockito.mock(CurrentUser.class);
	private final ResidentDirectory residents = Mockito.mock(ResidentDirectory.class);
	private final ApplicationEventPublisher events = Mockito.mock(ApplicationEventPublisher.class);
	private final HelpPostService service = new HelpPostService(posts, currentUser, residents, events,
			Clock.fixed(NOW, ZoneOffset.UTC));

	@Test
	void publishesWithTheAuthenticatedResidentAndTheirNeighbourhood() {
		signIn(AUTHOR, NEIGHBOURHOOD);
		when(posts.save(any())).thenReturn(openPost(POST_ID, NEIGHBOURHOOD, List.of()));

		assertThat(service.publish(COMMAND)).isEqualTo(POST_ID);

		ArgumentCaptor<HelpPost> post = ArgumentCaptor.forClass(HelpPost.class);
		verify(posts).save(post.capture());
		assertThat(post.getValue().getId()).isNull();
		assertThat(post.getValue().getAuthorId()).isEqualTo(AUTHOR);
		assertThat(post.getValue().getNeighbourhoodId()).isEqualTo(NEIGHBOURHOOD);
		assertThat(post.getValue().getType()).isEqualTo(COMMAND.type());
		assertThat(post.getValue().getTitle()).isEqualTo(COMMAND.title());
		assertThat(post.getValue().getDescription()).isEqualTo(COMMAND.description());
		assertThat(post.getValue().getCategory()).isEqualTo(COMMAND.category());
		assertThat(post.getValue().getStatus()).isEqualTo(HelpPostStatus.OPEN);
		assertThat(post.getValue().getPublishedAt()).isEqualTo(NOW);
	}

	@Test
	void listDefaultsToOpenAndOnlyReturnsSummariesFromTheResidentsNeighbourhood() {
		signIn(RESPONDER, NEIGHBOURHOOD);
		HelpPost local = openPost(POST_ID, NEIGHBOURHOOD, List.of(response(101L, RESPONDER, "Private reply")));
		HelpPost elsewhere = openPost(51L, 99L, List.of());
		when(posts.findIn(NEIGHBOURHOOD, DEFAULT_FILTER)).thenReturn(List.of(local, elsewhere));

		assertThat(DEFAULT_FILTER.status()).isEqualTo(HelpPostStatus.OPEN);
		assertThat(service.list(DEFAULT_FILTER)).containsExactly(new HelpPostSummary(POST_ID, COMMAND.type(),
				COMMAND.title(), HelpPostStatus.OPEN, PUBLISHED_AT, 1));
	}

	@Test
	void listPassesTheExplicitStatusTypeAndPageToTheRepository() {
		signIn(RESPONDER, NEIGHBOURHOOD);
		HelpPostFilter filter = new HelpPostFilter(HelpPostType.OFFER, HelpPostStatus.CLOSED, 2, 25);
		when(posts.findIn(NEIGHBOURHOOD, filter)).thenReturn(List.of());

		assertThat(service.list(filter)).isEmpty();

		verify(posts).findIn(NEIGHBOURHOOD, filter);
	}

	@ParameterizedTest
	@CsvSource({"-1,20", "0,0", "0,51", "2147483647,2"})
	void rejectsUnsupportedPageBounds(int page, int size) {
		assertThatThrownBy(() -> new HelpPostFilter(null, null, page, size))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void getFiltersResponseMessagesToTheAuthorAndTheirWriters() {
		HelpPost post = openPost(POST_ID, NEIGHBOURHOOD, List.of(
				response(101L, RESPONDER, "First private reply"),
				response(102L, OTHER_RESPONDER, "Second private reply")));
		when(posts.findById(POST_ID)).thenReturn(Optional.of(post));

		signIn(AUTHOR, NEIGHBOURHOOD);
		var authorView = service.get(POST_ID);
		assertThat(authorView.ownPost()).isTrue();
		assertThat(authorView.responses()).extracting(ResponseView::message)
				.containsExactly("First private reply", "Second private reply");

		when(residents.nameOf(RESPONDER)).thenReturn("Responder Name");
		signIn(RESPONDER, NEIGHBOURHOOD);
		var responderView = service.get(POST_ID);
		assertThat(responderView.ownPost()).isFalse();
		assertThat(responderView.responses()).containsExactly(
				new ResponseView(101L, "Responder Name", "First private reply", RESPONDED_AT, HelpResponseStatus.OFFERED));

		signIn(4L, NEIGHBOURHOOD);
		assertThat(service.get(POST_ID).responses()).isEmpty();
	}

	@Test
	void visitorsAreDeniedBeforeAnyRepositoryAccess() {
		when(currentUser.id()).thenReturn(Optional.empty());

		allUseCases().forEach(action -> assertThatThrownBy(() -> action.accept(service))
				.isInstanceOf(NotAllowedException.class));

		verifyNoInteractions(residents, posts);
	}

	@Test
	void authenticatedUsersWithoutAResidentNeighbourhoodAreDenied() {
		when(currentUser.id()).thenReturn(Optional.of(11L));
		when(residents.neighbourhoodOf(11L)).thenReturn(Optional.empty());

		allUseCases().forEach(action -> assertThatThrownBy(() -> action.accept(service))
				.isInstanceOf(NotAllowedException.class));

		verifyNoInteractions(posts);
	}

	@Test
	void individualOperationsTreatOtherNeighbourhoodsAsNotFound() {
		signIn(AUTHOR, NEIGHBOURHOOD);
		when(posts.findById(POST_ID)).thenReturn(Optional.of(
				openPost(POST_ID, 99L, List.of(response(101L, RESPONDER, "Private reply")))));

		postOperations().forEach(action -> assertThatThrownBy(() -> action.accept(service))
				.isInstanceOf(HelpPostNotFoundException.class));

		when(posts.findById(POST_ID)).thenReturn(Optional.empty());
		assertThatThrownBy(() -> service.get(POST_ID)).isInstanceOf(HelpPostNotFoundException.class);

		verify(posts, never()).save(any());
	}

	@Test
	void respondReturnsTheSavedIdForTheAuthenticatedResponder() {
		signIn(RESPONDER, NEIGHBOURHOOD);
		when(posts.findById(POST_ID)).thenReturn(Optional.of(openPost(POST_ID, NEIGHBOURHOOD,
				List.of(response(102L, OTHER_RESPONDER, "Another reply")))));
		when(posts.save(any())).thenAnswer(call -> {
			HelpPost post = call.getArgument(0);
			HelpResponse offered = post.getResponses().get(1);
			assertThat(offered.getId()).isNull();
			assertThat(offered.getResponderId()).isEqualTo(RESPONDER);
			assertThat(offered.getRespondedAt()).isEqualTo(NOW);
			HelpResponse saved = HelpResponse.restore(101L, offered.getResponderId(), offered.getMessage(),
					offered.getRespondedAt(), offered.getStatus());
			return openPost(POST_ID, NEIGHBOURHOOD, List.of(saved, post.getResponses().get(0)));
		});

		assertThat(service.respond(POST_ID, "My reply")).isEqualTo(101L);
		var ordered = Mockito.inOrder(posts, events);
		ordered.verify(posts).save(any());
		ordered.verify(events).publishEvent(new HelpPostResponseCreated(POST_ID, AUTHOR));
	}

	@Test
	void rejectsAnAuthorsResponseAndOtherResidentsManagementActionsWithoutSaving() {
		HelpPost post = openPost(POST_ID, NEIGHBOURHOOD, List.of(response(101L, RESPONDER, "Private reply")));
		when(posts.findById(POST_ID)).thenReturn(Optional.of(post));

		signIn(AUTHOR, NEIGHBOURHOOD);
		assertThatThrownBy(() -> service.respond(POST_ID, "My post")).isInstanceOf(ResponseNotAllowedException.class);

		signIn(RESPONDER, NEIGHBOURHOOD);
		assertThatThrownBy(() -> service.accept(POST_ID, 101L)).isInstanceOf(NotPostAuthorException.class);
		assertThatThrownBy(() -> service.decline(POST_ID, 101L)).isInstanceOf(NotPostAuthorException.class);
		assertThatThrownBy(() -> service.close(POST_ID)).isInstanceOf(NotPostAuthorException.class);
		verify(posts, never()).save(any());
		verifyNoInteractions(events);
	}

	@Test
	void rejectsResponsesToClosedPostsBeforeSaving() {
		signIn(RESPONDER, NEIGHBOURHOOD);
		HelpPost post = openPost(POST_ID, NEIGHBOURHOOD, List.of());
		post.close(AUTHOR, RESPONDED_AT);
		when(posts.findById(POST_ID)).thenReturn(Optional.of(post));

		assertThatThrownBy(() -> service.respond(POST_ID, "A late reply"))
				.isInstanceOf(HelpPostNotOpenException.class);

		verify(posts, never()).save(any());
		assertThat(post.getResponses()).isEmpty();
	}

	@Test
	void savesTheAuthorsDecisionAndClosure() {
		signIn(AUTHOR, NEIGHBOURHOOD);
		HelpPost post = openPost(POST_ID, NEIGHBOURHOOD, List.of(
				response(101L, RESPONDER, "First reply"), response(102L, OTHER_RESPONDER, "Second reply")));
		when(posts.findById(POST_ID)).thenReturn(Optional.of(post));

		service.decline(POST_ID, 102L);
		verify(posts).save(post);
		assertThat(post.getStatus()).isEqualTo(HelpPostStatus.OPEN);
		assertThat(post.getResponses().get(1).getStatus()).isEqualTo(HelpResponseStatus.DECLINED);

		service.accept(POST_ID, 101L);
		assertThat(post.getStatus()).isEqualTo(HelpPostStatus.IN_PROGRESS);

		service.close(POST_ID);
		verify(posts, Mockito.times(3)).save(post);
		assertThat(post.getStatus()).isEqualTo(HelpPostStatus.CLOSED);
		assertThat(post.getClosedAt()).isEqualTo(NOW);
		assertThat(post.acceptedResponse()).get().extracting(HelpResponse::getId).isEqualTo(101L);
	}

	private void signIn(Long id, Long neighbourhoodId) {
		when(currentUser.id()).thenReturn(Optional.of(id));
		when(residents.neighbourhoodOf(id)).thenReturn(Optional.of(neighbourhoodId));
	}

	private static HelpPost openPost(Long id, Long neighbourhoodId, List<HelpResponse> responses) {
		return HelpPost.restore(id, AUTHOR, neighbourhoodId, COMMAND.type(), COMMAND.title(), COMMAND.description(),
				COMMAND.category(), HelpPostStatus.OPEN, PUBLISHED_AT, null, responses);
	}

	private static HelpResponse response(Long id, Long responderId, String message) {
		return HelpResponse.restore(id, responderId, message, RESPONDED_AT, HelpResponseStatus.OFFERED);
	}

	private static List<Consumer<HelpPostService>> postOperations() {
		return List.of(useCases -> useCases.get(POST_ID), useCases -> useCases.respond(POST_ID, "My reply"),
				useCases -> useCases.accept(POST_ID, 101L), useCases -> useCases.decline(POST_ID, 101L),
				useCases -> useCases.close(POST_ID));
	}

	private static List<Consumer<HelpPostService>> allUseCases() {
		List<Consumer<HelpPostService>> actions = new ArrayList<>(postOperations());
		actions.add(useCases -> useCases.publish(COMMAND));
		actions.add(useCases -> useCases.list(DEFAULT_FILTER));
		return actions;
	}
}
