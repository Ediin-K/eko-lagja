
package com.ekolagja.eko_lagja.polls.adapter.out.persistence.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "polls")
public class PollEntity {

    @Id
    private UUID id;

    private String question;
    private String description;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private boolean anonymous;

    private String status = "DRAFT";

    @OneToMany(mappedBy = "poll", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PollOptionEntity> options = new ArrayList<>();

    @OneToMany(mappedBy = "poll", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VoteEntity> votes = new ArrayList<>();

    protected PollEntity() {
    }

    public PollEntity(UUID id, String question, String description,
                      LocalDateTime startDate, LocalDateTime endDate,
                      boolean anonymous) {
        this.id = id;
        this.question = question;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.anonymous = anonymous;
        this.status = "DRAFT";
    }

    public void addOption(PollOptionEntity option) {
        options.add(option);
    }

    public void addVote(VoteEntity vote) {
        votes.add(vote);
    }

    public UUID getId() {
        return id;
    }

    public String getQuestion() {
        return question;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public boolean isAnonymous() {
        return anonymous;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<PollOptionEntity> getOptions() {
        return options;
    }

    public List<VoteEntity> getVotes() {
        return votes;
    }
}
