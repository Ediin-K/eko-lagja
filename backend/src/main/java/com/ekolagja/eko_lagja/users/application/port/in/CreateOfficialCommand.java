package com.ekolagja.eko_lagja.users.application.port.in;

public record CreateOfficialCommand(String fullName, String email, String password, Long departmentId) {
}
