package com.ekolagja.eko_lagja.polls.adapter.in.web.dto;

import java.util.UUID;

public class VoteRequest {

    private UUID optionId;

    public UUID getOptionId() {
        return optionId;
    }

    public void setOptionId(UUID optionId) {
        this.optionId = optionId;
    }
}