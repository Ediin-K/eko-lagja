package com.ekolagja.eko_lagja.help.adapter.out.users;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.help.application.port.out.ResidentDirectory;
import com.ekolagja.eko_lagja.users.UsersApi;

@Component("helpUsersResidentDirectory")
class UsersResidentDirectory implements ResidentDirectory {

	private final UsersApi users;

	UsersResidentDirectory(UsersApi users) {
		this.users = users;
	}

	@Override
	public Optional<Long> neighbourhoodOf(Long residentId) {
		return users.neighbourhoodOf(residentId);
	}

	@Override
	public String nameOf(Long residentId) {
		return residentId == null ? null : users.fullNameOf(residentId).orElse(null);
	}
}
