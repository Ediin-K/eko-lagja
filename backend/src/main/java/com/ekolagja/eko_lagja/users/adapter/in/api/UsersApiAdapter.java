package com.ekolagja.eko_lagja.users.adapter.in.api;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.users.UsersApi;
import com.ekolagja.eko_lagja.users.application.port.in.DepartmentView;
import com.ekolagja.eko_lagja.users.application.port.out.Departments;
import com.ekolagja.eko_lagja.users.application.port.out.Neighbourhoods;
import com.ekolagja.eko_lagja.users.application.port.out.Officials;
import com.ekolagja.eko_lagja.users.application.port.out.Residents;
import com.ekolagja.eko_lagja.users.application.port.out.Users;
import com.ekolagja.eko_lagja.users.domain.User;
import com.ekolagja.eko_lagja.users.domain.UserRole;

@Component("usersApiAdapter")
class UsersApiAdapter implements UsersApi {

	private final Users users;
	private final Residents residents;
	private final Neighbourhoods neighbourhoods;
	private final Departments departments;
	private final Officials officials;

	UsersApiAdapter(Users users, Residents residents, Neighbourhoods neighbourhoods,
			Departments departments, Officials officials) {
		this.users = users;
		this.residents = residents;
		this.neighbourhoods = neighbourhoods;
		this.departments = departments;
		this.officials = officials;
	}

	@Override
	public Optional<String> fullNameOf(Long userId) {
		return users.findById(userId).map(User::getFullName);
	}

	@Override
	public boolean isResident(Long userId) {
		return users.findById(userId).map(user -> user.getRole() == UserRole.RESIDENT).orElse(false);
	}

	@Override
	public Optional<Long> neighbourhoodOf(Long residentId) {
		return users.findById(residentId).filter(user -> user.getRole() == UserRole.RESIDENT)
				.map(User::getNeighbourhoodId);
	}

	@Override
	public Set<Long> residentIds() {
		return residents.allIds();
	}

	@Override
	public Set<Long> residentIdsIn(Set<Long> neighbourhoodIds) {
		return residents.idsIn(neighbourhoodIds);
	}

	@Override
	public boolean neighbourhoodsExist(Set<Long> neighbourhoodIds) {
		return neighbourhoodIds.stream().allMatch(neighbourhoods::exists);
	}

	@Override
	public boolean departmentExists(Long departmentId) {
		return departments.exists(departmentId);
	}

	@Override
	public List<Long> departmentIds() {
		return departments.all().stream().map(DepartmentView::id).sorted().toList();
	}

	@Override
	public Optional<String> departmentNameOf(Long departmentId) {
		return departments.nameOf(departmentId);
	}

	@Override
	public Set<Long> officialIdsFor(Long departmentId, Long neighbourhoodId) {
		return officials.idsFor(departmentId, neighbourhoodId);
	}
}
