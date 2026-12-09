package com.ekolagja.eko_lagja.users.adapter.in.api;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.users.UsersApi;
import com.ekolagja.eko_lagja.users.application.port.out.Users;
import com.ekolagja.eko_lagja.users.domain.User;
import com.ekolagja.eko_lagja.users.domain.UserRole;

@Component("usersApiAdapter")
class UsersApiAdapter implements UsersApi {

	private final Users users;

	UsersApiAdapter(Users users) {
		this.users = users;
	}

	@Override
	public Optional<String> fullNameOf(Long userId) {
		return users.findById(userId).map(User::getFullName);
	}

	@Override
	public boolean isResident(Long userId) {
		return users.findById(userId).map(user -> user.getRole() == UserRole.RESIDENT).orElse(false);
	}
}
