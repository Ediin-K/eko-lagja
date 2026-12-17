package com.ekolagja.eko_lagja.help.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.ekolagja.eko_lagja.help.application.port.out.HelpPosts;
import com.ekolagja.eko_lagja.help.domain.HelpPost;
import com.ekolagja.eko_lagja.help.domain.HelpPostStatus;
import com.ekolagja.eko_lagja.help.domain.HelpPostType;
import com.ekolagja.eko_lagja.help.domain.HelpResponse;
import com.ekolagja.eko_lagja.help.domain.HelpResponseStatus;
import com.ekolagja.eko_lagja.shared.events.HelpPostResponseCreated;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:help-rest")
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class HelpPostControllerTest {

	private static final String API = "/api/help-posts";
	private static final HttpHeaders AUTHOR = account("1", "RESIDENT");
	private static final HttpHeaders NEIGHBOUR = account("2", "RESIDENT");
	private static final HttpHeaders OUTSIDE = account("3", "RESIDENT");
	private static final HttpHeaders OTHER_NEIGHBOUR = account("4", "RESIDENT");
	private static final HttpHeaders OFFICIAL = account("1", "OFFICIAL");
	private static final String REQUEST = """
			{"type":"REQUEST","title":"Groceries","description":"Carry two bags","category":"Errands"}
			""";
	private static final String OFFER = """
			{"type":"OFFER","title":"Tools available","description":"Lend a drill","category":"Repairs"}
			""";
	private static final String MESSAGE = """
			{"message":"I can help"}
			""";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private HelpPosts posts;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@Autowired
	private ApplicationEventPublisher events;

	private final List<Long> postIds = new ArrayList<>();

	@AfterEach
	void removePosts() {
		for (Long id : postIds) {
			jdbc.update("delete from notifications where type = 'HELP_RESPONSE' and item_id = ?", id);
			jdbc.update("delete from help_responses where help_post_id = ?", id);
			jdbc.update("delete from help_posts where id = ?", id);
		}
	}

	@Test
	void publishesUsingTheSessionIdentityAndReturnsThePostLocation() throws Exception {
		String forgedIdentity = """
				{"type":"REQUEST","title":"Groceries","description":"Carry bags","category":"Errands",
				"authorId":3,"neighbourhoodId":2}
				""";
		long id = publish(AUTHOR, forgedIdentity);
		HelpPost post = posts.findById(id).orElseThrow();
		assertThat(post.getAuthorId()).isEqualTo(1L);
		assertThat(post.getNeighbourhoodId()).isEqualTo(1L);

		mvc.perform(get(API + "/{id}", id).headers(AUTHOR))
				.andExpectAll(status().isOk(), header().string("Cache-Control", "no-store"),
						jsonPath("$.id").value(id), jsonPath("$.type").value("REQUEST"),
						jsonPath("$.description").value("Carry bags"), jsonPath("$.status").value("OPEN"),
						jsonPath("$.ownPost").value(true), jsonPath("$.responses").isEmpty());
		mvc.perform(get(API + "/{id}", id).headers(OUTSIDE))
				.andExpectAll(status().isNotFound(), jsonPath("$.error").value("NOT_FOUND"));
	}

	@Test
	void listsTheResidentsOpenPostsAndAppliesStatusTypeAndPageFilters() throws Exception {
		long requestId = publish(AUTHOR, REQUEST);
		long offerId = publish(AUTHOR, OFFER);
		long closedId = publish(AUTHOR, REQUEST);
		publish(OUTSIDE, OFFER);
		mvc.perform(post(API + "/{id}/close", closedId).headers(AUTHOR)).andExpect(status().isNoContent());

		mvc.perform(get(API).headers(NEIGHBOUR))
				.andExpectAll(status().isOk(), header().string("Cache-Control", "no-store"),
						jsonPath("$.length()").value(2), jsonPath("$[0].id").value(offerId),
						jsonPath("$[1].id").value(requestId), jsonPath("$[0].responses").doesNotExist(),
						jsonPath("$[0].responseCount").value(0));
		mvc.perform(get(API).headers(NEIGHBOUR).param("type", "OFFER"))
				.andExpectAll(status().isOk(), jsonPath("$.length()").value(1), jsonPath("$[0].id").value(offerId));
		mvc.perform(get(API).headers(NEIGHBOUR).param("status", "CLOSED"))
				.andExpectAll(status().isOk(), jsonPath("$.length()").value(1), jsonPath("$[0].id").value(closedId));
		mvc.perform(get(API).headers(NEIGHBOUR).param("size", "1").param("page", "1"))
				.andExpectAll(status().isOk(), jsonPath("$.length()").value(1), jsonPath("$[0].id").value(requestId));
	}

	@Test
	void respondsUsingTheSessionIdentityAndFiltersPrivateMessages() throws Exception {
		long postId = publish(AUTHOR, REQUEST);
		long first = respond(postId, NEIGHBOUR, """
				{"message":"First private reply","responderId":4}
				""");
		long second = respond(postId, OTHER_NEIGHBOUR, """
				{"message":"Second private reply"}
				""");
		assertThat(posts.findById(postId).orElseThrow().getResponses()).extracting(HelpResponse::getResponderId)
				.containsExactly(2L, 4L);

		mvc.perform(get(API + "/{id}", postId).headers(AUTHOR))
				.andExpectAll(status().isOk(), jsonPath("$.responses.length()").value(2),
						jsonPath("$.responses[0].id").value(first), jsonPath("$.responses[1].id").value(second),
						jsonPath("$.responses[0].message").value("First private reply"),
						jsonPath("$.responses[0].responderId").doesNotExist(),
						jsonPath("$.address").doesNotExist(), jsonPath("$.phone").doesNotExist());
		mvc.perform(get(API + "/{id}", postId).headers(NEIGHBOUR))
				.andExpectAll(status().isOk(), jsonPath("$.ownPost").value(false),
						jsonPath("$.responses.length()").value(1), jsonPath("$.responses[0].id").value(first));
		mvc.perform(post(API + "/{id}/responses", postId).headers(OUTSIDE)
						.contentType(MediaType.APPLICATION_JSON).content(MESSAGE))
				.andExpectAll(status().isNotFound(), jsonPath("$.error").value("NOT_FOUND"));
	}

	@Test
	void onlyTheAuthorCanDecideOnResponsesAndCloseThePost() throws Exception {
		long id = publish(AUTHOR, REQUEST);
		long first = respond(id, NEIGHBOUR, MESSAGE);
		long second = respond(id, OTHER_NEIGHBOUR, MESSAGE);

		mvc.perform(post(API + "/{id}/responses/{responseId}/accept", id, first).headers(NEIGHBOUR))
				.andExpectAll(status().isForbidden(), jsonPath("$.error").value("NOT_ALLOWED"));
		mvc.perform(post(API + "/{id}/responses/{responseId}/decline", id, second).headers(OUTSIDE))
				.andExpectAll(status().isNotFound(), jsonPath("$.error").value("NOT_FOUND"));
		mvc.perform(post(API + "/{id}/close", id).headers(NEIGHBOUR))
				.andExpectAll(status().isForbidden(), jsonPath("$.error").value("NOT_ALLOWED"));

		mvc.perform(post(API + "/{id}/responses/{responseId}/decline", id, second).headers(AUTHOR))
				.andExpect(status().isNoContent());
		mvc.perform(post(API + "/{id}/responses/{responseId}/accept", id, second).headers(AUTHOR))
				.andExpectAll(status().isConflict(), jsonPath("$.error").value("RESPONSE_NOT_OFFERED"));
		mvc.perform(post(API + "/{id}/responses/{responseId}/accept", id, first).headers(AUTHOR))
				.andExpect(status().isNoContent());
		mvc.perform(post(API + "/{id}/responses/{responseId}/accept", id, second).headers(AUTHOR))
				.andExpectAll(status().isConflict(), jsonPath("$.error").value("HELP_POST_NOT_OPEN"));
		mvc.perform(post(API + "/{id}/close", id).headers(AUTHOR)).andExpect(status().isNoContent());
		mvc.perform(get(API + "/{id}", id).headers(AUTHOR))
				.andExpectAll(status().isOk(), jsonPath("$.status").value("CLOSED"),
						jsonPath("$.responses[0].status").value("ACCEPTED"),
						jsonPath("$.responses[1].status").value("DECLINED"));
	}

	@Test
	void blocksSelfResponsesDuplicatesAndResponsesAfterClosure() throws Exception {
		long id = publish(AUTHOR, OFFER);
		mvc.perform(post(API + "/{id}/responses", id).headers(AUTHOR)
						.contentType(MediaType.APPLICATION_JSON).content(MESSAGE))
				.andExpectAll(status().isConflict(), jsonPath("$.error").value("RESPONSE_NOT_ALLOWED"));
		respond(id, NEIGHBOUR, MESSAGE);
		mvc.perform(post(API + "/{id}/responses", id).headers(NEIGHBOUR)
						.contentType(MediaType.APPLICATION_JSON).content(MESSAGE))
				.andExpectAll(status().isConflict(), jsonPath("$.error").value("RESPONSE_NOT_ALLOWED"));
		mvc.perform(post(API + "/{id}/close", id).headers(AUTHOR)).andExpect(status().isNoContent());
		mvc.perform(post(API + "/{id}/responses", id).headers(OTHER_NEIGHBOUR)
						.contentType(MediaType.APPLICATION_JSON).content(MESSAGE))
				.andExpectAll(status().isConflict(), jsonPath("$.error").value("HELP_POST_NOT_OPEN"));
		mvc.perform(get(API + "/{id}", id).headers(NEIGHBOUR))
				.andExpectAll(status().isOk(), jsonPath("$.responses[0].status").value("DECLINED"));
	}

	@Test
	void deniesVisitorsStaffAndUnknownResidents() throws Exception {
		for (HttpHeaders user : List.of(new HttpHeaders(), OFFICIAL, account("90", "ADMINISTRATOR"),
				account("11", "RESIDENT"), account("bad-id", "RESIDENT"))) {
			mvc.perform(get(API).headers(user))
					.andExpectAll(status().isForbidden(), jsonPath("$.error").value("NOT_ALLOWED"));
			mvc.perform(post(API).headers(user).contentType(MediaType.APPLICATION_JSON).content(REQUEST))
					.andExpectAll(status().isForbidden(), jsonPath("$.error").value("NOT_ALLOWED"));
		}
	}

	@Test
	void returnsMachineReadableCodesForInvalidInputAndMissingPosts() throws Exception {
		mvc.perform(post(API).headers(AUTHOR).contentType(MediaType.APPLICATION_JSON)
						.content(REQUEST.replace("Groceries", " ")))
				.andExpectAll(status().isBadRequest(), jsonPath("$.error").value("INVALID_HELP_POST"),
						jsonPath("$.field").value("title"));
		mvc.perform(post(API).headers(AUTHOR).contentType(MediaType.APPLICATION_JSON).content("{"))
				.andExpectAll(status().isBadRequest(), jsonPath("$.error").value("INVALID_REQUEST"));
		mvc.perform(get(API).headers(AUTHOR).param("type", "other"))
				.andExpectAll(status().isBadRequest(), jsonPath("$.error").value("INVALID_REQUEST"),
						jsonPath("$.field").value("type"));
		mvc.perform(get(API).headers(AUTHOR).param("size", "51"))
				.andExpectAll(status().isBadRequest(), jsonPath("$.error").value("INVALID_REQUEST"));
		mvc.perform(get(API + "/missing").headers(AUTHOR))
				.andExpectAll(status().isNotFound(), jsonPath("$.error").value("NOT_FOUND"));
		mvc.perform(get(API + "/{id}", Long.MAX_VALUE).headers(AUTHOR))
				.andExpectAll(status().isNotFound(), jsonPath("$.error").value("NOT_FOUND"));
	}

	@Test
	void aSavedResponseCreatesOneUnreadNotificationForTheAuthor() throws Exception {
		long id = publish(AUTHOR, REQUEST);
		respond(id, NEIGHBOUR, MESSAGE);
		mvc.perform(post(API + "/{id}/responses", id).headers(NEIGHBOUR)
						.contentType(MediaType.APPLICATION_JSON).content(MESSAGE))
				.andExpect(status().isConflict());

		mvc.perform(get("/api/notifications"))
				.andExpectAll(status().isForbidden(), jsonPath("$.error").value("NOT_ALLOWED"));

		MvcResult result = mvc.perform(get("/api/notifications").headers(AUTHOR))
				.andExpectAll(status().isOk(), header().string("Cache-Control", "no-store"),
						jsonPath("$.items.length()").value(1),
						jsonPath("$.items[0].type").value("HELP_RESPONSE"), jsonPath("$.items[0].itemId").value(id),
						jsonPath("$.items[0].read").value(false), jsonPath("$.unreadCount").value(1))
				.andReturn();
		Number notificationId = JsonPath.read(result.getResponse().getContentAsString(), "$.items[0].id");
		mvc.perform(get("/api/notifications").headers(NEIGHBOUR))
				.andExpectAll(status().isOk(), jsonPath("$.items").isEmpty());
		mvc.perform(post("/api/notifications/{id}/read", notificationId).headers(NEIGHBOUR))
				.andExpect(status().isNotFound());
		mvc.perform(post("/api/notifications/{id}/read", notificationId).headers(AUTHOR))
				.andExpect(status().isNoContent());
		mvc.perform(get("/api/notifications").headers(AUTHOR))
				.andExpectAll(status().isOk(), jsonPath("$.items[0].read").value(true), jsonPath("$.unreadCount").value(0));
	}

	@Test
	void rolledBackResponseDoesNotLeaveANotification() throws Exception {
		long id = publish(AUTHOR, REQUEST);
		new TransactionTemplate(transactionManager).executeWithoutResult(transaction -> {
			try {
				respond(id, NEIGHBOUR, MESSAGE);
			} catch (Exception ex) {
				throw new IllegalStateException("Could not create the response within the test transaction", ex);
			}
			assertThat(jdbc.queryForObject("select count(*) from notifications where item_id = ?",
					Long.class, id)).isZero();
			transaction.setRollbackOnly();
		});
		assertThat(posts.findById(id).orElseThrow().getResponses()).isEmpty();
		mvc.perform(get("/api/notifications").headers(AUTHOR))
				.andExpectAll(status().isOk(), jsonPath("$.items").isEmpty());
	}

	@Test
	void helpEventOutsideAResponseTransactionDoesNotNotify() throws Exception {
		long id = publish(AUTHOR, REQUEST);

		events.publishEvent(new HelpPostResponseCreated(id, 1L));

		mvc.perform(get("/api/notifications").headers(AUTHOR))
				.andExpectAll(status().isOk(), jsonPath("$.items").isEmpty());
	}

	@Test
	void onlyOneAcceptanceCommitsInEachOfOneHundredConcurrentTrials() throws Exception {
		ExecutorService clients = Executors.newFixedThreadPool(2);
		try {
			for (int trial = 0; trial < 100; trial++) {
				HelpPost post = seedPostWithTwoResponses();
				Long first = post.getResponses().get(0).getId();
				Long second = post.getResponses().get(1).getId();

				// Both requests use the same version so every trial exercises optimistic locking.
				CyclicBarrier loaded = new CyclicBarrier(2);
				Future<MvcResult> left = clients.submit(() -> acceptFromSameVersion(post.getId(), first, loaded));
				Future<MvcResult> right = clients.submit(() -> acceptFromSameVersion(post.getId(), second, loaded));
				MvcResult leftResult = left.get(15, TimeUnit.SECONDS);
				MvcResult rightResult = right.get(15, TimeUnit.SECONDS);

				assertThat(List.of(leftResult.getResponse().getStatus(), rightResult.getResponse().getStatus()))
						.as("trial %s", trial + 1).containsExactlyInAnyOrder(204, 409);
				boolean leftWon = leftResult.getResponse().getStatus() == 204;
				MvcResult loser = leftWon ? rightResult : leftResult;
				assertThat(loser.getResolvedException()).isInstanceOf(ConcurrencyFailureException.class);
				jsonPath("$.error").value("CONFLICT").match(loser);

				HelpPost stored = posts.findById(post.getId()).orElseThrow();
				assertThat(stored.getStatus()).isEqualTo(HelpPostStatus.IN_PROGRESS);
				assertThat(stored.getResponses()).extracting(HelpResponse::getStatus)
						.containsExactlyInAnyOrder(HelpResponseStatus.ACCEPTED, HelpResponseStatus.DECLINED);
				assertThat(stored.acceptedResponse()).get().extracting(HelpResponse::getId)
						.isEqualTo(leftWon ? first : second);
			}
		} finally {
			clients.shutdownNow();
		}
	}

	private HelpPost seedPostWithTwoResponses() {
		Instant now = Instant.now();
		HelpPost post = HelpPost.publish(1L, 1L, HelpPostType.REQUEST, "Title", "Description", "Category", now);
		post.respond(2L, "First", now);
		post.respond(4L, "Second", now);
		HelpPost saved = posts.save(post);
		postIds.add(saved.getId());
		return saved;
	}

	private MvcResult acceptFromSameVersion(Long id, Long responseId, CyclicBarrier loaded) {
		TransactionTemplate transaction = new TransactionTemplate(transactionManager);
		return transaction.execute(current -> {
			posts.findById(id).orElseThrow();
			try {
				loaded.await(10, TimeUnit.SECONDS);
				MvcResult result = mvc.perform(post(API + "/{id}/responses/{responseId}/accept", id, responseId)
						.headers(AUTHOR)).andReturn();
				if (result.getResponse().getStatus() != 204) {
					current.setRollbackOnly();
				}
				return result;
			} catch (Exception ex) {
				throw new IllegalStateException("Concurrent acceptance trial did not finish", ex);
			}
		});
	}

	private long publish(HttpHeaders user, String body) throws Exception {
		MvcResult result = mvc.perform(post(API).headers(user).contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isCreated()).andReturn();
		long id = idOf(result);
		postIds.add(id);
		header().string("Location", API + "/" + id).match(result);
		return id;
	}

	private long respond(long postId, HttpHeaders user, String body) throws Exception {
		MvcResult result = mvc.perform(post(API + "/{id}/responses", postId).headers(user)
						.contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isCreated()).andReturn();
		return idOf(result);
	}

	private static long idOf(MvcResult result) throws Exception {
		Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
		return id.longValue();
	}

	private static HttpHeaders account(String id, String role) {
		HttpHeaders headers = new HttpHeaders();
		headers.set("X-Stub-User-Id", id);
		headers.set("X-Stub-Role", role);
		return headers;
	}
}
