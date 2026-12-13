package com.ekolagja.eko_lagja.help.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import com.ekolagja.eko_lagja.help.application.port.in.HelpPostFilter;
import com.ekolagja.eko_lagja.help.application.port.out.HelpPosts;
import com.ekolagja.eko_lagja.help.domain.HelpPost;
import com.ekolagja.eko_lagja.help.domain.HelpPostStatus;
import com.ekolagja.eko_lagja.help.domain.HelpPostType;
import com.ekolagja.eko_lagja.help.domain.HelpResponse;
import com.ekolagja.eko_lagja.help.domain.HelpResponseStatus;

@DataJpaTest
@Import(HelpPostPersistenceAdapter.class)
class HelpPostPersistenceAdapterTest {

	private static final Long AUTHOR = 1L;
	private static final Long NEIGHBOURHOOD = 10L;
	private static final Long FIRST_RESPONDER = 2L;
	private static final Long SECOND_RESPONDER = 3L;
	private static final Instant PUBLISHED_AT = Instant.parse("2026-12-09T10:00:00Z");
	private static final Instant RESPONDED_AT = PUBLISHED_AT.plusSeconds(60);
	private static final Instant CLOSED_AT = RESPONDED_AT.plusSeconds(60);
	private static final String DESCRIPTION = "Help with groceries. ".repeat(40);

	@Autowired
	private HelpPosts posts;

	@Autowired
	private TestEntityManager entityManager;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@Autowired
	private JdbcTemplate jdbc;

	private final List<Long> committedPostIds = new ArrayList<>();

	@AfterEach
	void removeCommittedFixtures() {
		for (Long id : committedPostIds) {
			jdbc.update("delete from help_responses where help_post_id = ?", id);
			jdbc.update("delete from help_posts where id = ?", id);
		}
	}

	@Test
	void persistsPostsAndResponsesAndRebuildsTheClosedAggregate() {
		HelpPost post = posts.save(publish(NEIGHBOURHOOD, HelpPostType.REQUEST, PUBLISHED_AT));
		assertThat(post.getId()).isPositive();
		post.respond(FIRST_RESPONDER, "I can help", RESPONDED_AT);
		post.respond(SECOND_RESPONDER, "So can I", RESPONDED_AT);
		HelpPost withResponses = posts.save(post);
		List<Long> responseIds = withResponses.getResponses().stream().map(HelpResponse::getId).toList();
		assertThat(responseIds).doesNotContainNull().doesNotHaveDuplicates();
		Long acceptedId = responseIds.get(0);

		entityManager.clear();
		HelpPost persisted = load(post.getId());
		persisted.accept(acceptedId, AUTHOR);
		persisted.close(AUTHOR, CLOSED_AT);
		posts.save(persisted);
		entityManager.clear();

		HelpPost closed = load(post.getId());
		assertThat(closed.getAuthorId()).isEqualTo(AUTHOR);
		assertThat(closed.getNeighbourhoodId()).isEqualTo(NEIGHBOURHOOD);
		assertThat(closed.getType()).isEqualTo(HelpPostType.REQUEST);
		assertThat(closed.getTitle()).isEqualTo("Groceries");
		assertThat(closed.getDescription()).isEqualTo(DESCRIPTION);
		assertThat(closed.getCategory()).isEqualTo("Errands");
		assertThat(closed.getPublishedAt()).isEqualTo(PUBLISHED_AT);
		assertThat(closed.getStatus()).isEqualTo(HelpPostStatus.CLOSED);
		assertThat(closed.getClosedAt()).isEqualTo(CLOSED_AT);
		assertThat(closed.getResponses()).extracting(HelpResponse::getId).containsExactlyElementsOf(responseIds);
		assertThat(closed.getResponses()).extracting(HelpResponse::getStatus)
				.containsExactly(HelpResponseStatus.ACCEPTED, HelpResponseStatus.DECLINED);
		HelpResponse accepted = closed.acceptedResponse().orElseThrow();
		assertThat(accepted.getResponderId()).isEqualTo(FIRST_RESPONDER);
		assertThat(accepted.getMessage()).isEqualTo("I can help");
		assertThat(accepted.getRespondedAt()).isEqualTo(RESPONDED_AT);
	}

	@Test
	void filtersAndPaginatesPostsBeforeLoadingTheirResponses() {
		HelpPost oldest = posts.save(publish(NEIGHBOURHOOD, HelpPostType.REQUEST, PUBLISHED_AT.minusSeconds(60)));
		HelpPost request = posts.save(publish(NEIGHBOURHOOD, HelpPostType.REQUEST, PUBLISHED_AT));
		HelpPost offer = posts.save(publish(NEIGHBOURHOOD, HelpPostType.OFFER, PUBLISHED_AT));
		offer.respond(FIRST_RESPONDER, "First", RESPONDED_AT);
		offer.respond(SECOND_RESPONDER, "Second", RESPONDED_AT);
		posts.save(offer);
		HelpPost closed = posts.save(publish(NEIGHBOURHOOD, HelpPostType.OFFER, PUBLISHED_AT.plusSeconds(30)));
		closed.close(AUTHOR, CLOSED_AT);
		posts.save(closed);
		posts.save(publish(99L, HelpPostType.OFFER, PUBLISHED_AT.plusSeconds(30)));
		entityManager.clear();

		List<HelpPost> firstPage = posts.findIn(NEIGHBOURHOOD, new HelpPostFilter(null, null, 0, 1));
		assertThat(firstPage).extracting(HelpPost::getId).containsExactly(offer.getId());
		assertThat(firstPage.get(0).getResponses()).hasSize(2);
		assertThat(posts.findIn(NEIGHBOURHOOD, new HelpPostFilter(null, null, 1, 1)))
				.extracting(HelpPost::getId).containsExactly(request.getId());
		assertThat(posts.findIn(NEIGHBOURHOOD, new HelpPostFilter(HelpPostType.REQUEST, null, 0, 10)))
				.extracting(HelpPost::getId).containsExactly(request.getId(), oldest.getId());
		assertThat(posts.findIn(NEIGHBOURHOOD, new HelpPostFilter(HelpPostType.OFFER, HelpPostStatus.CLOSED, 0, 10)))
				.extracting(HelpPost::getId).containsExactly(closed.getId());
		assertThat(posts.findIn(NEIGHBOURHOOD, new HelpPostFilter(null, null, 3, 1))).isEmpty();
		assertThat(posts.findById(Long.MAX_VALUE)).isEmpty();
	}

	@Test
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	void addingAndDecliningResponsesEachAdvanceThePostVersion() {
		Long id = createCommittedPost();
		Long initialVersion = versionOf(id);

		updateInNewTransaction(id, post -> post.respond(FIRST_RESPONDER, "I can help", RESPONDED_AT));
		Long versionAfterResponding = versionOf(id);
		assertThat(versionAfterResponding).isGreaterThan(initialVersion);

		Long responseId = load(id).getResponses().get(0).getId();
		updateInNewTransaction(id, post -> post.decline(responseId, AUTHOR));

		assertThat(versionOf(id)).isGreaterThan(versionAfterResponding);
		assertThat(load(id).getResponses()).extracting(HelpResponse::getStatus)
				.containsExactly(HelpResponseStatus.DECLINED);
	}

	@Test
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	void onlyOneAcceptanceFromTheSameOpenVersionCanCommit() {
		Long id = createCommittedPost();
		updateInNewTransaction(id, post -> {
			post.respond(FIRST_RESPONDER, "First", RESPONDED_AT);
			post.respond(SECOND_RESPONDER, "Second", RESPONDED_AT);
		});
		List<Long> responseIds = load(id).getResponses().stream().map(HelpResponse::getId).toList();
		Long winner = responseIds.get(1);

		assertThatThrownBy(() -> newTransaction().executeWithoutResult(status -> {
			HelpPost stale = load(id);
			updateInNewTransaction(id, post -> post.accept(winner, AUTHOR));
			stale.accept(responseIds.get(0), AUTHOR);
			posts.save(stale);
		})).isInstanceOf(OptimisticLockingFailureException.class);

		HelpPost stored = load(id);
		assertThat(stored.getStatus()).isEqualTo(HelpPostStatus.IN_PROGRESS);
		assertThat(stored.getResponses()).extracting(HelpResponse::getStatus)
				.containsExactly(HelpResponseStatus.DECLINED, HelpResponseStatus.ACCEPTED);
		assertThat(stored.acceptedResponse()).get().extracting(HelpResponse::getId).isEqualTo(winner);
	}

	@Test
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	void aConflictingResponseRollsBackAndCanBeRetriedFromTheFreshVersion() {
		Long id = createCommittedPost();

		assertThatThrownBy(() -> newTransaction().executeWithoutResult(status -> {
			HelpPost stale = load(id);
			updateInNewTransaction(id, post -> post.respond(FIRST_RESPONDER, "First", RESPONDED_AT));
			stale.respond(SECOND_RESPONDER, "Second", RESPONDED_AT);
			posts.save(stale);
		})).isInstanceOf(OptimisticLockingFailureException.class);

		assertThat(load(id).getResponses()).extracting(HelpResponse::getResponderId)
				.containsExactly(FIRST_RESPONDER);
		updateInNewTransaction(id, post -> post.respond(SECOND_RESPONDER, "Second", RESPONDED_AT));
		assertThat(load(id).getResponses()).extracting(HelpResponse::getResponderId)
				.containsExactly(FIRST_RESPONDER, SECOND_RESPONDER);
	}

	private Long createCommittedPost() {
		Long id = posts.save(publish(NEIGHBOURHOOD, HelpPostType.REQUEST, PUBLISHED_AT)).getId();
		committedPostIds.add(id);
		return id;
	}

	private Long versionOf(Long id) {
		return jdbc.queryForObject("select version from help_posts where id = ?", Long.class, id);
	}

	private void updateInNewTransaction(Long id, Consumer<HelpPost> change) {
		newTransaction().executeWithoutResult(status -> {
			HelpPost post = load(id);
			change.accept(post);
			posts.save(post);
		});
	}

	private TransactionTemplate newTransaction() {
		TransactionTemplate transaction = new TransactionTemplate(transactionManager);
		transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
		return transaction;
	}

	private HelpPost load(Long id) {
		return posts.findById(id).orElseThrow();
	}

	private static HelpPost publish(Long neighbourhood, HelpPostType type, Instant publishedAt) {
		return HelpPost.publish(AUTHOR, neighbourhood, type, "Groceries", DESCRIPTION, "Errands", publishedAt);
	}
}
