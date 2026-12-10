package com.ekolagja.eko_lagja.help.adapter.in.web.dto;

import com.ekolagja.eko_lagja.help.domain.HelpPostType;

public class CreateHelpPostRequest {

    private Long authorId;
    private Long neighbourhoodId;
    private HelpPostType type;
    private String title;
    private String description;
    private String category;

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public Long getNeighbourhoodId() {
        return neighbourhoodId;
    }

    public void setNeighbourhoodId(Long neighbourhoodId) {
        this.neighbourhoodId = neighbourhoodId;
    }

    public HelpPostType getType() {
        return type;
    }

    public void setType(HelpPostType type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}