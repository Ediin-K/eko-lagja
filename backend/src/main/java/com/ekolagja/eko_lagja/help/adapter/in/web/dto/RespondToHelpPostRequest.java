package com.ekolagja.eko_lagja.help.adapter.in.web.dto;

public class RespondToHelpPostRequest {

    private Long residentId;
    private String message;

    public Long getResidentId() {
        return residentId;
    }

    public void setResidentId(Long residentId) {
        this.residentId = residentId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}