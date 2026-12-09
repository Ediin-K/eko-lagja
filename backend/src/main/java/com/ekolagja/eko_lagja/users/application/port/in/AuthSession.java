package com.ekolagja.eko_lagja.users.application.port.in;

public record AuthSession(String token, UserView user) {
}
