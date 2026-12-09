package com.ekolagja.eko_lagja.users.application.service;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.ekolagja.eko_lagja.users.application.port.in.CreateOfficialCommand;
import com.ekolagja.eko_lagja.users.application.port.in.CreateOfficialUseCase;
import com.ekolagja.eko_lagja.users.application.port.in.DepartmentView;
import com.ekolagja.eko_lagja.users.application.port.in.EmailTakenException;
import com.ekolagja.eko_lagja.users.application.port.in.ListOfficialsUseCase;
import com.ekolagja.eko_lagja.users.application.port.in.NotAllowedException;
import com.ekolagja.eko_lagja.users.application.port.in.UserView;
import com.ekolagja.eko_lagja.users.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.users.application.port.out.Departments;
import com.ekolagja.eko_lagja.users.application.port.out.PasswordHasher;
import com.ekolagja.eko_lagja.users.application.port.out.Users;
import com.ekolagja.eko_lagja.users.domain.InvalidUserException;
import com.ekolagja.eko_lagja.users.domain.User;
import com.ekolagja.eko_lagja.users.domain.UserRole;

public class OfficialService implements CreateOfficialUseCase, ListOfficialsUseCase {

	private final Users users;
	private final Departments departments;
	private final PasswordHasher hasher;
	private final CurrentUser currentUser;

	public OfficialService(Users users, Departments departments, PasswordHasher hasher, CurrentUser currentUser) {
		this.users = users;
		this.departments = departments;
		this.hasher = hasher;
		this.currentUser = currentUser;
	}

	@Override
	@Transactional
	public UserView createOfficial(CreateOfficialCommand command) {
		requireAdministrator();
		UserService.requirePassword(command.password());
		User.createOfficial(command.fullName(), command.email(), command.departmentId(), null);
		if (!departments.exists(command.departmentId())) {
			throw new InvalidUserException("departmentId", InvalidUserException.Reason.INVALID);
		}
		if (users.findByEmail(User.normalizeEmail(command.email())).isPresent()) {
			throw new EmailTakenException();
		}
		User saved = users.save(User.createOfficial(command.fullName(), command.email(), command.departmentId(),
				hasher.hash(command.password())));
		return view(saved);
	}

	@Override
	@Transactional(readOnly = true)
	public List<UserView> listOfficials() {
		requireAdministrator();
		return users.findByRole(UserRole.OFFICIAL).stream().map(OfficialService::view).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<DepartmentView> listDepartments() {
		requireAdministrator();
		return departments.all();
	}

	private void requireAdministrator() {
		if (!currentUser.isAdministrator()) {
			throw new NotAllowedException();
		}
	}

	private static UserView view(User user) {
		return new UserView(user.getId(), user.getFullName(), user.getEmail(), user.getRole().name(),
				user.getNeighbourhoodId(), user.getDepartmentId());
	}
}
