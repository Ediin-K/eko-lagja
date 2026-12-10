package com.ekolagja.eko_lagja.help.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class HelpPostTest {

	private static final Long AUTHOR = 1L;
	private static final Instant PUBLISHED_AT = Instant.parse("2026-12-09T10:00:00Z");
	private static final Instant RESPONDED_AT = PUBLISHED_AT.plusSeconds(60);
	private static final Instant CLOSED_AT = RESPONDED_AT.plusSeconds(60);

	@ParameterizedTest
	@EnumSource(HelpPostType.class)
	void publishesAnOpenPost(HelpPostType type) {
		HelpPost post = HelpPost.publish(AUTHOR, 2L, type, "Title", "Description", "Category", PUBLISHED_AT);

		assertThat(post.getId()).isNull();
		assertThat(post.getAuthorId()).isEqualTo(AUTHOR);
		assertThat(post.getNeighbourhoodId()).isEqualTo(2L);
		assertThat(post.getType()).isEqualTo(type);
		assertThat(post.getTitle()).isEqualTo("Title");
		assertThat(post.getDescription()).isEqualTo("Description");
		assertThat(post.getCategory()).isEqualTo("Category");
		assertThat(post.getStatus()).isEqualTo(HelpPostStatus.OPEN);
		assertThat(post.getPublishedAt()).isEqualTo(PUBLISHED_AT);
		assertThat(post.getClosedAt()).isNull();
		assertThat(post.getResponses()).isEmpty();
		assertThat(post.acceptedResponse()).isEmpty();
	}

	@Test
	void rejectsMissingOrInvalidPublicationFields() {
		assertThatThrownBy(() -> HelpPost.publish(0L, 2L, HelpPostType.REQUEST, "Title",
				"Description", "Category", PUBLISHED_AT)).isInstanceOf(InvalidHelpPostException.class);
		assertThatThrownBy(() -> HelpPost.publish(AUTHOR, null, HelpPostType.REQUEST, "Title",
				"Description", "Category", PUBLISHED_AT)).isInstanceOf(InvalidHelpPostException.class);
		assertThatThrownBy(() -> HelpPost.publish(AUTHOR, 2L, null, "Title",
				"Description", "Category", PUBLISHED_AT)).isInstanceOf(InvalidHelpPostException.class);
		assertThatThrownBy(() -> HelpPost.publish(AUTHOR, 2L, HelpPostType.REQUEST, " ",
				"Description", "Category", PUBLISHED_AT)).isInstanceOf(InvalidHelpPostException.class);
		assertThatThrownBy(() -> HelpPost.publish(AUTHOR, 2L, HelpPostType.REQUEST, "Title",
				"", "Category", PUBLISHED_AT)).isInstanceOf(InvalidHelpPostException.class);
		assertThatThrownBy(() -> HelpPost.publish(AUTHOR, 2L, HelpPostType.REQUEST, "Title",
				"Description", "", PUBLISHED_AT)).isInstanceOf(InvalidHelpPostException.class);
		assertThatThrownBy(() -> HelpPost.publish(AUTHOR, 2L, HelpPostType.REQUEST, "Title",
				"Description", "Category", null)).isInstanceOf(InvalidHelpPostException.class);
	}

	@Test
	void onlyAddsOneResponsePerNeighbourAndKeepsThePostOpen() {
		HelpPost post = restoreOpen(List.of());

		HelpResponse response = post.respond(3L, "I can help", RESPONDED_AT);

		assertThat(response.getId()).isNull();
		assertThat(response.getResponderId()).isEqualTo(3L);
		assertThat(response.getMessage()).isEqualTo("I can help");
		assertThat(response.getRespondedAt()).isEqualTo(RESPONDED_AT);
		assertThat(response.isOffered()).isTrue();
		assertThatThrownBy(() -> post.respond(AUTHOR, "My own post", RESPONDED_AT))
				.isInstanceOf(ResponseNotAllowedException.class);
		assertThatThrownBy(() -> post.respond(3L, "Another offer", RESPONDED_AT))
				.isInstanceOf(ResponseNotAllowedException.class);
		assertThatThrownBy(() -> post.respond(4L, "  ", RESPONDED_AT))
				.isInstanceOf(InvalidHelpPostException.class);
		assertThat(post.getResponses()).containsExactly(response);
		assertThat(post.getStatus()).isEqualTo(HelpPostStatus.OPEN);
	}

	@Test
	void onlyTheAuthorCanAcceptDeclineOrClose() {
		HelpPost post = restoreOpen(List.of(offered(10L, 3L)));

		assertThatThrownBy(() -> post.accept(10L, 3L)).isInstanceOf(NotPostAuthorException.class);
		assertThatThrownBy(() -> post.decline(10L, 3L)).isInstanceOf(NotPostAuthorException.class);
		assertThatThrownBy(() -> post.close(3L, CLOSED_AT)).isInstanceOf(NotPostAuthorException.class);

		assertThat(post.getStatus()).isEqualTo(HelpPostStatus.OPEN);
		assertThat(post.getResponses()).extracting(HelpResponse::getStatus).containsExactly(HelpResponseStatus.OFFERED);
		assertThat(post.getClosedAt()).isNull();
	}

	@Test
	void acceptingOneResponseDeclinesOtherOffersAndStopsResponseActions() {
		HelpPost post = restoreOpen(List.of(offered(10L, 3L), offered(11L, 4L)));

		post.accept(10L, AUTHOR);

		assertThat(post.getStatus()).isEqualTo(HelpPostStatus.IN_PROGRESS);
		assertThat(post.getResponses()).extracting(HelpResponse::getStatus)
				.containsExactly(HelpResponseStatus.ACCEPTED, HelpResponseStatus.DECLINED);
		assertThat(post.acceptedResponse()).get().extracting(HelpResponse::getId).isEqualTo(10L);
		assertThatThrownBy(() -> post.accept(11L, AUTHOR)).isInstanceOf(HelpPostNotOpenException.class);
		assertThatThrownBy(() -> post.decline(11L, AUTHOR)).isInstanceOf(HelpPostNotOpenException.class);
		assertThatThrownBy(() -> post.respond(5L, "Too late", RESPONDED_AT)).isInstanceOf(HelpPostNotOpenException.class);
	}

	@Test
	void decliningKeepsThePostOpenButPreventsTheSameResidentFromRespondingAgain() {
		HelpPost post = restoreOpen(List.of(offered(10L, 3L), offered(11L, 4L)));

		post.decline(10L, AUTHOR);

		assertThat(post.getStatus()).isEqualTo(HelpPostStatus.OPEN);
		assertThat(post.getResponses()).extracting(HelpResponse::getStatus)
				.containsExactly(HelpResponseStatus.DECLINED, HelpResponseStatus.OFFERED);
		assertThatThrownBy(() -> post.accept(10L, AUTHOR)).isInstanceOf(ResponseNotOfferedException.class);
		assertThatThrownBy(() -> post.decline(10L, AUTHOR)).isInstanceOf(ResponseNotOfferedException.class);
		assertThatThrownBy(() -> post.respond(3L, "Another offer", RESPONDED_AT))
				.isInstanceOf(ResponseNotAllowedException.class);
		assertThat(post.respond(5L, "A new offer", RESPONDED_AT).isOffered()).isTrue();
	}

	@Test
	void rejectsUnknownResponseIdsWithoutChangingThePost() {
		HelpPost post = restoreOpen(List.of(offered(10L, 3L)));

		assertThatThrownBy(() -> post.accept(99L, AUTHOR)).isInstanceOf(ResponseNotAllowedException.class);
		assertThatThrownBy(() -> post.decline(99L, AUTHOR)).isInstanceOf(ResponseNotAllowedException.class);

		assertThat(post.getStatus()).isEqualTo(HelpPostStatus.OPEN);
		assertThat(post.getResponses().get(0).isOffered()).isTrue();
	}

	@Test
	void closingAnOpenPostDeclinesPendingResponses() {
		HelpPost post = restoreOpen(List.of(offered(10L, 3L)));

		assertThatThrownBy(() -> post.close(AUTHOR, PUBLISHED_AT)).isInstanceOf(InvalidHelpPostException.class);
		assertThat(post.getStatus()).isEqualTo(HelpPostStatus.OPEN);
		assertThat(post.getResponses().get(0).isOffered()).isTrue();

		post.close(AUTHOR, CLOSED_AT);

		assertThat(post.getStatus()).isEqualTo(HelpPostStatus.CLOSED);
		assertThat(post.getClosedAt()).isEqualTo(CLOSED_AT);
		assertThat(post.getResponses()).extracting(HelpResponse::getStatus).containsExactly(HelpResponseStatus.DECLINED);
		assertThat(post.acceptedResponse()).isEmpty();
		assertThatThrownBy(() -> post.respond(4L, "Too late", CLOSED_AT)).isInstanceOf(HelpPostNotOpenException.class);
		assertThatThrownBy(() -> post.close(AUTHOR, CLOSED_AT.plusSeconds(5)))
				.isInstanceOf(HelpPostNotOpenException.class);
		assertThat(post.getClosedAt()).isEqualTo(CLOSED_AT);
	}

	@Test
	void closingAnInProgressPostPreservesTheAcceptedResponse() {
		HelpPost post = restoreOpen(List.of(offered(10L, 3L)));
		post.accept(10L, AUTHOR);

		post.close(AUTHOR, CLOSED_AT);

		assertThat(post.getStatus()).isEqualTo(HelpPostStatus.CLOSED);
		assertThat(post.getClosedAt()).isEqualTo(CLOSED_AT);
		assertThat(post.acceptedResponse()).get().extracting(HelpResponse::getId).isEqualTo(10L);
	}

	@Test
	void restoresTheSavedSnapshotAndOwnsItsResponses() {
		List<HelpResponse> saved = new ArrayList<>(List.of(offered(10L, 3L)));
		HelpPost post = restoreOpen(saved);
		HelpPost other = restoreOpen(saved);
		saved.clear();

		assertThat(post.getId()).isEqualTo(20L);
		assertThat(post.getResponses()).hasSize(1);
		assertThatThrownBy(() -> post.getResponses().clear()).isInstanceOf(UnsupportedOperationException.class);

		post.accept(10L, AUTHOR);

		assertThat(other.getResponses().get(0).isOffered()).isTrue();
		HelpPost closed = HelpPost.restore(20L, AUTHOR, 2L, HelpPostType.REQUEST, "Title", "Description",
				"Category", HelpPostStatus.CLOSED, PUBLISHED_AT, CLOSED_AT, post.getResponses());
		assertThat(closed.getStatus()).isEqualTo(HelpPostStatus.CLOSED);
		assertThat(closed.getClosedAt()).isEqualTo(CLOSED_AT);
		assertThat(closed.acceptedResponse()).get().extracting(HelpResponse::getId).isEqualTo(10L);
	}

	@Test
	void refusesInconsistentSavedSnapshots() {
		assertThatThrownBy(() -> restoreOpen(List.of(offered(10L, 3L), offered(11L, 3L))))
				.isInstanceOf(InvalidHelpPostException.class);
		assertThatThrownBy(() -> HelpPost.restore(20L, AUTHOR, 2L, HelpPostType.REQUEST, "Title", "Description",
				"Category", HelpPostStatus.IN_PROGRESS, PUBLISHED_AT, null, List.of()))
				.isInstanceOf(InvalidHelpPostException.class);
		assertThatThrownBy(() -> HelpPost.restore(20L, AUTHOR, 2L, HelpPostType.REQUEST, "Title", "Description",
				"Category", HelpPostStatus.CLOSED, PUBLISHED_AT, CLOSED_AT, List.of(offered(10L, 3L))))
				.isInstanceOf(InvalidHelpPostException.class);
	}

	private static HelpPost restoreOpen(List<HelpResponse> responses) {
		return HelpPost.restore(20L, AUTHOR, 2L, HelpPostType.REQUEST, "Title", "Description", "Category",
				HelpPostStatus.OPEN, PUBLISHED_AT, null, responses);
	}

	private static HelpResponse offered(Long id, Long responderId) {
		return HelpResponse.restore(id, responderId, "I can help", RESPONDED_AT, HelpResponseStatus.OFFERED);
	}
}
