package com.ekolagja.eko_lagja.complaints.adapter.out.users;

import java.util.Set;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.complaints.application.port.out.ResponsibleStaff;
import com.ekolagja.eko_lagja.users.UsersApi;

@Component("complaintsUsersResponsibleStaff")
class UsersResponsibleStaff implements ResponsibleStaff {

	private final UsersApi users;

	UsersResponsibleStaff(UsersApi users) {
		this.users = users;
	}

	@Override
	public boolean covers(Long officialId, Long departmentId, Long neighbourhoodId) {
		return officialId != null && officialsFor(departmentId, neighbourhoodId).contains(officialId);
	}

	@Override
	public Set<Long> officialsFor(Long departmentId, Long neighbourhoodId) {
		return users.officialIdsFor(departmentId, neighbourhoodId);
	}

	@Override
	public String nameOf(Long officialId) {
		return officialId == null ? null : users.fullNameOf(officialId).orElse(null);
	}
}
