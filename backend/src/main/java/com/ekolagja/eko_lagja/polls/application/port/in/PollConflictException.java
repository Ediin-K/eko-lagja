package com.ekolagja.eko_lagja.polls.application.port.in;

public class PollConflictException extends RuntimeException {
    private final String code;

    public PollConflictException(String code) { this.code = code; }

    public String code() { return code; }
}
