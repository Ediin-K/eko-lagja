package com.ekolagja.eko_lagja.notices.adapter.out.users;

import java.util.Set;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.notices.application.port.out.ResidentDirectory;
import com.ekolagja.eko_lagja.users.UsersApi;

@Component("noticesUsersResidentDirectory")
class UsersResidentDirectory implements ResidentDirectory {

	private final UsersApi users;

	UsersResidentDirectory(UsersApi users) {
		this.users = users;
	}

	@Override
	public Set<Long> residentIdsIn(Set<Long> neighbourhoodIds) {
		return neighbourhoodIds.isEmpty() ? users.residentIds() : users.residentIdsIn(neighbourhoodIds);
	}
}
