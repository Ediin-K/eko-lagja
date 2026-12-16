package com.ekolagja.eko_lagja.polls.adapter.out.shared;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.polls.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.shared.security.AuthenticatedUser;

@Component("pollsCurrentUser")
public class AuthenticatedCurrentUser implements CurrentUser {

    @Override
    public String getCurrentResidentId() {
        return AuthenticatedUser.current().map(user -> String.valueOf(user.id())).orElse(null);
    }

    @Override
    public boolean isAuthenticated() {
        return AuthenticatedUser.current().isPresent();
    }

    @Override
    public boolean isOfficial() {
        return AuthenticatedUser.current().filter(user -> user.hasRole("OFFICIAL")).isPresent();
    }
}
