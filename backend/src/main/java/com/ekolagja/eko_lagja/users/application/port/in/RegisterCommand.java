package com.ekolagja.eko_lagja.users.application.port.in;

public record RegisterCommand(String fullName, String email, String password, Long neighbourhoodId) {
}
