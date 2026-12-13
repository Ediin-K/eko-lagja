package com.ekolagja.eko_lagja.notices.adapter.out.users;

import java.util.Set;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.notices.application.port.out.NeighbourhoodDirectory;
import com.ekolagja.eko_lagja.users.UsersApi;

@Component("noticesUsersNeighbourhoodDirectory")
class UsersNeighbourhoodDirectory implements NeighbourhoodDirectory {

	private final UsersApi users;

	UsersNeighbourhoodDirectory(UsersApi users) {
		this.users = users;
	}

	@Override
	public boolean allExist(Set<Long> neighbourhoodIds) {
		return users.neighbourhoodsExist(neighbourhoodIds);
	}
}
