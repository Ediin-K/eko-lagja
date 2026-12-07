package com.ekolagja.eko_lagja.polls.adapter.out.shared;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.polls.application.port.out.CurrentUser;

@Component("pollsStubCurrentUser")
public class StubCurrentUser implements CurrentUser {

    @Override
    public String getCurrentResidentId() {
        return "resident-1";
    }
}