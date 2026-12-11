package com.ekolagja.eko_lagja.help.adapter.out.persistence;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import com.ekolagja.eko_lagja.help.domain.HelpPost;
import com.ekolagja.eko_lagja.help.domain.HelpPostStatus;
import com.ekolagja.eko_lagja.help.domain.HelpPostType;
import com.ekolagja.eko_lagja.help.domain.HelpResponse;

@Entity
@Table(name = "help_posts", indexes = @Index(name = "idx_help_posts_neighbourhood_status_newest",
		columnList = "neighbourhood_id, status, published_at DESC, id DESC"))
class HelpPostJpaEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "author_id", nullable = false, updatable = false)
	private Long authorId;

	@Column(name = "neighbourhood_id", nullable = false, updatable = false)
	private Long neighbourhoodId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, updatable = false, length = 10)
	private HelpPostType type;

	@Column(nullable = false, updatable = false, columnDefinition = "text")
	private String title;

	@Column(nullable = false, updatable = false, columnDefinition = "text")
	private String description;

	@Column(nullable = false, updatable = false, columnDefinition = "text")
	private String category;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 16)
	private HelpPostStatus status;

	@Column(name = "published_at", nullable = false, updatable = false)
	private Instant publishedAt;

	@Column(name = "closed_at")
	private Instant closedAt;

	@Version
	@Column(nullable = false)
	private Long version;

	@OneToMany(mappedBy = "helpPost", cascade = CascadeType.PERSIST)
	@OrderBy("id")
	private List<HelpResponseJpaEntity> responses = new ArrayList<>();

	protected HelpPostJpaEntity() {
	}

	HelpPostJpaEntity(HelpPost post) {
		this.authorId = post.getAuthorId();
		this.neighbourhoodId = post.getNeighbourhoodId();
		this.type = post.getType();
		this.title = post.getTitle();
		this.description = post.getDescription();
		this.category = post.getCategory();
		this.publishedAt = post.getPublishedAt();
		updateState(post);
	}

	void updateState(HelpPost post) {
		status = post.getStatus();
		closedAt = post.getClosedAt();
	}

	void addResponse(HelpResponse response) {
		responses.add(new HelpResponseJpaEntity(this, response));
	}

	Long getId() {
		return id;
	}

	Long getAuthorId() {
		return authorId;
	}

	Long getNeighbourhoodId() {
		return neighbourhoodId;
	}

	HelpPostType getType() {
		return type;
	}

	String getTitle() {
		return title;
	}

	String getDescription() {
		return description;
	}

	String getCategory() {
		return category;
	}

	HelpPostStatus getStatus() {
		return status;
	}

	Instant getPublishedAt() {
		return publishedAt;
	}

	Instant getClosedAt() {
		return closedAt;
	}

	List<HelpResponseJpaEntity> getResponses() {
		return List.copyOf(responses);
	}
}
