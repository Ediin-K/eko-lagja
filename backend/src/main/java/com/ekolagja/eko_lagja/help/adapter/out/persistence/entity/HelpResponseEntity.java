package com.ekolagja.eko_lagja.help.adapter.out.persistence.entity;

import java.time.Instant;

import com.ekolagja.eko_lagja.help.domain.HelpResponseStatus;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "help_responses")
public class HelpResponseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long responderId;
    private String message;
    private Instant respondedAt;

    @Enumerated(EnumType.STRING)
    private HelpResponseStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "help_post_id", nullable = false)
    private HelpPostEntity helpPost;

    protected HelpResponseEntity() {
    }

    public Long getId() {
        return id;
    }

    public Long getResponderId() {
        return responderId;
    }

    public String getMessage() {
        return message;
    }

    public Instant getRespondedAt() {
        return respondedAt;
    }

    public HelpResponseStatus getStatus() {
        return status;
    }

    public HelpPostEntity getHelpPost() {
        return helpPost;
    }

    public void setResponderId(Long responderId) {
        this.responderId = responderId;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setRespondedAt(Instant respondedAt) {
        this.respondedAt = respondedAt;
    }

    public void setStatus(HelpResponseStatus status) {
        this.status = status;
    }

    public void setHelpPost(HelpPostEntity helpPost) {
        this.helpPost = helpPost;
    }
}