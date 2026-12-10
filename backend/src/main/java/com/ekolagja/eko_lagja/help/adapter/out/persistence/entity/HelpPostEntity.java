package com.ekolagja.eko_lagja.help.adapter.out.persistence.entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import com.ekolagja.eko_lagja.help.domain.HelpPostStatus;
import com.ekolagja.eko_lagja.help.domain.HelpPostType;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "help_posts")
public class HelpPostEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long authorId;
    private Long neighbourhoodId;

    @Enumerated(EnumType.STRING)
    private HelpPostType type;

    private String title;
    private String description;
    private String category;

    @Enumerated(EnumType.STRING)
    private HelpPostStatus status;

    private Instant publishedAt;
    private Instant closedAt;

    @OneToMany(mappedBy = "helpPost", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HelpResponseEntity> responses = new ArrayList<>();

    protected HelpPostEntity() {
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

    public List<HelpResponseEntity> getResponses() {
        return responses;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public void setNeighbourhoodId(Long neighbourhoodId) {
        this.neighbourhoodId = neighbourhoodId;
    }

    public void setType(HelpPostType type) {
        this.type = type;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setStatus(HelpPostStatus status) {
        this.status = status;
    }

    public void setPublishedAt(Instant publishedAt) {
        this.publishedAt = publishedAt;
    }

    public void setClosedAt(Instant closedAt) {
        this.closedAt = closedAt;
    }

    public void addResponse(HelpResponseEntity response) {
        responses.add(response);
        response.setHelpPost(this);
    }
}