package com.ekolagja.eko_lagja.help.domain;

import static com.ekolagja.eko_lagja.help.domain.InvalidHelpPostException.requireId;
import static com.ekolagja.eko_lagja.help.domain.InvalidHelpPostException.requireText;
import static com.ekolagja.eko_lagja.help.domain.InvalidHelpPostException.requireValue;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class HelpPost {

	private final Long id;
	private final Long authorId;
	private final Long neighbourhoodId;
	private final HelpPostType type;
	private final String title;
	private final String description;
	private final String category;
	private HelpPostStatus status;
	private final Instant publishedAt;
	private Instant closedAt;
	private final List<HelpResponse> responses;

	private HelpPost(Long id, Long authorId, Long neighbourhoodId, HelpPostType type, String title,
			String description, String category, HelpPostStatus status, Instant publishedAt, Instant closedAt,
			List<HelpResponse> responses) {
		this.id = id;
		this.authorId = requireId(authorId, "authorId");
		this.neighbourhoodId = requireId(neighbourhoodId, "neighbourhoodId");
		this.type = requireValue(type, "type");
		this.title = requireText(title, "title");
		this.description = requireText(description, "description");
		this.category = requireText(category, "category");
		this.status = requireValue(status, "status");
		this.publishedAt = requireValue(publishedAt, "publishedAt");
		this.closedAt = closedAt;
		this.responses = responses;
	}

	public static HelpPost publish(Long authorId, Long neighbourhoodId, HelpPostType type, String title,
			String description, String category, Instant now) {
		return new HelpPost(null, authorId, neighbourhoodId, type, title, description, category,
				HelpPostStatus.OPEN, now, null, new ArrayList<>());
	}

	public static HelpPost restore(Long id, Long authorId, Long neighbourhoodId, HelpPostType type, String title,
			String description, String category, HelpPostStatus status, Instant publishedAt, Instant closedAt,
			List<HelpResponse> responses) {
		HelpPost post = new HelpPost(requireId(id, "id"), authorId, neighbourhoodId, type, title, description,
				category, status, publishedAt, closedAt, new ArrayList<>());
		post.restoreResponses(requireValue(responses, "responses"));
		return post;
	}

	public HelpResponse respond(Long responderId, String message, Instant now) {
		requireOpen();
		requireId(responderId, "responderId");
		if (authorId.equals(responderId)
				|| responses.stream().anyMatch(response -> response.getResponderId().equals(responderId))) {
			throw new ResponseNotAllowedException("The author and previous responders cannot respond");
		}
		if (requireValue(now, "respondedAt").isBefore(publishedAt)) {
			throw new InvalidHelpPostException("respondedAt");
		}
		HelpResponse response = HelpResponse.offer(responderId, message, now);
		responses.add(response);
		return response;
	}

	public void accept(Long responseId, Long actorId) {
		requireAuthor(actorId);
		requireOpen();
		responseById(responseId).accept();
		declineOutstandingResponses();
		status = HelpPostStatus.IN_PROGRESS;
	}

	public void decline(Long responseId, Long actorId) {
		requireAuthor(actorId);
		requireOpen();
		responseById(responseId).decline();
	}

	public void close(Long actorId, Instant now) {
		requireAuthor(actorId);
		if (status == HelpPostStatus.CLOSED) {
			throw new HelpPostNotOpenException("The help post is already closed");
		}
		requireValue(now, "closedAt");
		if (now.isBefore(publishedAt)
				|| responses.stream().anyMatch(response -> response.getRespondedAt().isAfter(now))) {
			throw new InvalidHelpPostException("closedAt");
		}
		declineOutstandingResponses();
		closedAt = now;
		status = HelpPostStatus.CLOSED;
	}

	public Optional<HelpResponse> acceptedResponse() {
		return responses.stream().filter(response -> response.getStatus() == HelpResponseStatus.ACCEPTED)
				.findFirst();
	}

	public Long getId() {
		return id;
	}

	public Long getAuthorId() {
		return authorId;
	}

	public Long getNeighbourhoodId() {
		return neighbourhoodId;
	}

	public HelpPostType getType() {
		return type;
	}

	public String getTitle() {
		return title;
	}

	public String getDescription() {
		return description;
	}

	public String getCategory() {
		return category;
	}

	public HelpPostStatus getStatus() {
		return status;
	}

	public Instant getPublishedAt() {
		return publishedAt;
	}

	public Instant getClosedAt() {
		return closedAt;
	}

	public List<HelpResponse> getResponses() {
		return List.copyOf(responses);
	}

	private void requireAuthor(Long actorId) {
		if (!authorId.equals(actorId)) {
			throw new NotPostAuthorException("Only the author may manage the help post");
		}
	}

	private void requireOpen() {
		if (status != HelpPostStatus.OPEN) {
			throw new HelpPostNotOpenException("The help post is not open");
		}
	}

	private HelpResponse responseById(Long responseId) {
		requireId(responseId, "responseId");
		return responses.stream().filter(response -> responseId.equals(response.getId())).findFirst()
				.orElseThrow(() -> new ResponseNotAllowedException("The response does not belong to the help post"));
	}

	private void declineOutstandingResponses() {
		responses.stream().filter(HelpResponse::isOffered).forEach(HelpResponse::decline);
	}

	private void restoreResponses(List<HelpResponse> savedResponses) {
		if ((status == HelpPostStatus.CLOSED) != (closedAt != null)
				|| (closedAt != null && closedAt.isBefore(publishedAt))) {
			throw new InvalidHelpPostException("closedAt");
		}

		Set<Long> ids = new HashSet<>();
		Set<Long> responders = new HashSet<>();
		int acceptedCount = 0;
		for (HelpResponse response : savedResponses) {
			requireValue(response, "responses");
			HelpResponse restored = HelpResponse.restore(response.getId(), response.getResponderId(),
					response.getMessage(), response.getRespondedAt(), response.getStatus());
			if (!ids.add(restored.getId()) || !responders.add(restored.getResponderId())
					|| authorId.equals(restored.getResponderId())) {
				throw new InvalidHelpPostException("responses");
			}
			Instant respondedAt = restored.getRespondedAt();
			if (respondedAt.isBefore(publishedAt) || (closedAt != null && respondedAt.isAfter(closedAt))
					|| (status != HelpPostStatus.OPEN && restored.isOffered())) {
				throw new InvalidHelpPostException("responses");
			}
			if (restored.getStatus() == HelpResponseStatus.ACCEPTED) {
				acceptedCount++;
			}
			responses.add(restored);
		}

		boolean validAcceptedCount = switch (status) {
			case OPEN -> acceptedCount == 0;
			case IN_PROGRESS -> acceptedCount == 1;
			case CLOSED -> acceptedCount <= 1;
		};
		if (!validAcceptedCount) {
			throw new InvalidHelpPostException("responses");
		}
	}
}
