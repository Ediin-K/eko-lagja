package com.ekolagja.eko_lagja.complaints.adapter.out.users;

import java.util.List;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.complaints.application.port.out.DepartmentDirectory;
import com.ekolagja.eko_lagja.users.UsersApi;

@Component("complaintsUsersDepartmentDirectory")
class UsersDepartmentDirectory implements DepartmentDirectory {

	private final UsersApi users;

	UsersDepartmentDirectory(UsersApi users) {
		this.users = users;
	}

	@Override
	public boolean exists(Long departmentId) {
		return departmentId != null && users.departmentExists(departmentId);
	}

	@Override
	public List<Long> ids() {
		return users.departmentIds();
	}

	@Override
	public String nameOf(Long departmentId) {
		return departmentId == null ? null : users.departmentNameOf(departmentId).orElse(null);
	}
}
