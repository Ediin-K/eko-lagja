package com.ekolagja.eko_lagja.polls.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

public record PollOptionResponse(String text,
        @JsonInclude(JsonInclude.Include.NON_NULL) Integer voteCount) {}
