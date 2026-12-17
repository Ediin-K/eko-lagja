package com.ekolagja.eko_lagja.complaints.adapter.out.users;

import java.util.Set;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.complaints.application.port.out.NeighbourhoodDirectory;
import com.ekolagja.eko_lagja.users.UsersApi;

@Component("complaintsUsersNeighbourhoodDirectory")
class UsersNeighbourhoodDirectory implements NeighbourhoodDirectory {

	private final UsersApi users;

	UsersNeighbourhoodDirectory(UsersApi users) {
		this.users = users;
	}

	@Override
	public boolean exists(Long neighbourhoodId) {
		return neighbourhoodId != null && users.neighbourhoodsExist(Set.of(neighbourhoodId));
	}
}
