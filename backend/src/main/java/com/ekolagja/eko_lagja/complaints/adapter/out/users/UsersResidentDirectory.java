package com.ekolagja.eko_lagja.complaints.adapter.out.users;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.complaints.application.port.out.ResidentDirectory;
import com.ekolagja.eko_lagja.users.UsersApi;

@Component("complaintsUsersResidentDirectory")
class UsersResidentDirectory implements ResidentDirectory {

	private final UsersApi users;

	UsersResidentDirectory(UsersApi users) {
		this.users = users;
	}

	@Override
	public String nameOf(Long residentId) {
		return residentId == null ? null : users.fullNameOf(residentId).orElse(null);
	}
}
