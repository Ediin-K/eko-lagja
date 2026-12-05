package com.ekolagja.eko_lagja.polls.adapter.out.persistence;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.polls.application.port.out.CurrentUser;

@Component
public class CurrentUserAdapter implements CurrentUser {

    @Override
    public String getCurrentResidentId() {
        return "resident-1";
    }
}