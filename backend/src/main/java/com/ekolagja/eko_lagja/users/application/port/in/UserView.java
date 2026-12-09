package com.ekolagja.eko_lagja.users.application.port.in;

public record UserView(Long id, String fullName, String email, String role, Long neighbourhoodId,
		Long departmentId) {
}
